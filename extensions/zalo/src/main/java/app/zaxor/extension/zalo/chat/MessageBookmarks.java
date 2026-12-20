/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.LinkedHashMap;
import java.util.Map;

import app.zaxor.extension.zalo.shared.SimpleJson;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Bounded private per-account local message bookmarks (never sent to Zalo servers, no 3-pin
 * cap). Accessible from Message Long-Press Menu, Chat Info, and Zaxor Settings.
 */
public final class MessageBookmarks {
    private static final String TAG = "MessageBookmarks";
    public static final int MENU_ITEM_ID = 0x5A58424D; // "ZXBM"
    public static final int CHAT_INFO_ROW_ID = 0x4e7e;
    public static final int MAX_BOOKMARKS = 2000;
    private static final int MAX_STORE_BYTES = 3_500_000;
    private static final int PAGE_SIZE = 80;
    private static final String FILE_PREFIX = "zaxor_bookmarks_";
    private static final Object LOCK = new Object();
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-bookmarks-io");
        t.setDaemon(true);
        return t;
    });
    // Only unfinished writes and the most recently accessed account stay in memory.
    private static final Map<File, List<Entry>> pending = new LinkedHashMap<>();
    private static File cachedFile;
    private static List<Entry> cachedEntries;

    private MessageBookmarks() { }

    public static final class Entry {
        public final String key;
        public final String convId;
        public final String sender;
        public final String text;
        public final long timestamp;
        public final long savedAt;

        public Entry(String key, String convId, String sender, String text, long timestamp, long savedAt) {
            this.key = key == null ? "" : key;
            this.convId = convId == null ? "" : convId;
            this.sender = sender == null ? "" : sender;
            this.text = text == null ? "" : text;
            this.timestamp = timestamp;
            this.savedAt = savedAt;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> obj = new LinkedHashMap<>();
            obj.put("key", key);
            obj.put("convId", convId);
            obj.put("sender", sender);
            obj.put("text", text);
            obj.put("ts", timestamp);
            obj.put("savedAt", savedAt);
            return obj;
        }

        public static Entry fromMap(Map<?, ?> obj) {
            if (obj == null) return null;
            String key = asString(obj.get("key"));
            String text = asString(obj.get("text"));
            if (key.isEmpty() || text.isEmpty()) return null;
            if ((obj.containsKey("convId") && !(obj.get("convId") instanceof String))
                    || (obj.containsKey("sender") && !(obj.get("sender") instanceof String))
                    || (obj.containsKey("ts") && !(obj.get("ts") instanceof Number))
                    || (obj.containsKey("savedAt") && !(obj.get("savedAt") instanceof Number))) return null;
            return new Entry(key, asString(obj.get("convId")), asString(obj.get("sender")),
                    text, asLong(obj.get("ts")), asLong(obj.get("savedAt")));
        }

        private static String asString(Object v) {
            return v instanceof String ? (String) v : "";
        }

        private static long asLong(Object v) {
            return v instanceof Number ? ((Number) v).longValue() : 0L;
        }
    }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.MESSAGE_BOOKMARKS, true);
    }

    /** Pure JSON serializer/parser helpers for unit tests and SettingsBackup. */
    public static String serializeEntries(List<Entry> entries) {
        List<Object> arr = new ArrayList<>();
        if (entries != null) {
            int limit = Math.min(entries.size(), MAX_BOOKMARKS);
            for (int i = 0; i < limit; i++) {
                arr.add(entries.get(i).toMap());
            }
        }
        return SimpleJson.stringify(arr);
    }

    public static List<Entry> parseEntries(String raw) {
        List<Entry> parsed = validatedEntries(raw);
        return parsed == null ? new ArrayList<>() : parsed;
    }

    // An unreadable snapshot is not an empty vault. Never write back a partially parsed list.
    private static List<Entry> validatedEntries(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        try {
            List<Object> input = SimpleJson.parseArray(raw);
            if (input.size() > MAX_BOOKMARKS) return null;
            List<Entry> parsed = new ArrayList<>(input.size());
            for (Object item : input) {
                if (!(item instanceof Map)) return null;
                Entry entry = Entry.fromMap((Map<?, ?>) item);
                if (entry == null) return null;
                parsed.add(entry);
            }
            return parsed;
        } catch (SimpleJson.ParseException malformed) {
            return null;
        }
    }

    public static List<Entry> filterEntries(List<Entry> all, String convIdFilter, String query) {
        List<Entry> out = new ArrayList<>();
        if (all == null) return out;
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        for (Entry e : all) {
            if (convIdFilter != null && !convIdFilter.isEmpty() && !convIdFilter.equals(e.convId)) continue;
            if (!q.isEmpty()) {
                boolean match = e.text.toLowerCase(Locale.ROOT).contains(q)
                    || e.sender.toLowerCase(Locale.ROOT).contains(q)
                    || e.convId.toLowerCase(Locale.ROOT).contains(q);
                if (!match) continue;
            }
            out.add(e);
        }
        return out;
    }

    private static String accountSuffix() {
        String acct = ZaloEnv.currentAccount(Patch.MESSAGE_BOOKMARKS);
        if (acct == null || "0".equals(acct) || "default".equals(acct) || !acct.matches("[a-zA-Z0-9_-]{1,160}")) return null;
        return acct;
    }

    private static File storeFile(Context context, String suffix) {
        return new File(context.getFilesDir(), FILE_PREFIX + suffix + ".json");
    }

    public static List<Entry> loadAll(Context context) {
        if (context == null) return new ArrayList<>();
        synchronized (LOCK) {
            List<Entry> entries = loadLocked(context, accountSuffix());
            return entries == null ? new ArrayList<>() : entries;
        }
    }

    private static List<Entry> loadLocked(Context context, String suffix) {
        if (suffix == null) return new ArrayList<>();
        File f = storeFile(context, suffix);
        List<Entry> queued = pending.get(f);
        if (queued != null) return new ArrayList<>(queued);
        if (f.equals(cachedFile) && cachedEntries != null) return new ArrayList<>(cachedEntries);
        List<Entry> loaded = new ArrayList<>();
        if (f.exists()) {
            long size = f.length();
            if (!f.isFile() || size <= 0 || size > 8L * 1024L * 1024L) return null;
            try (java.io.DataInputStream in = new java.io.DataInputStream(new FileInputStream(f))) {
                byte[] bytes = new byte[(int) size];
                in.readFully(bytes);
                if (in.read() != -1) return null;
                String raw = StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString();
                loaded = validatedEntries(raw);
                if (loaded == null) return null;
            } catch (java.io.IOException | SecurityException failure) {
                ZaxorLog.w(Patch.MESSAGE_BOOKMARKS, TAG, "bookmark storage unavailable");
                return null;
            }
        }
        cachedFile = f;
        cachedEntries = new ArrayList<>(loaded);
        return loaded;
    }

    public static void saveAll(Context context, List<Entry> entries) {
        if (context == null) return;
        synchronized (LOCK) {
            String suffix = accountSuffix();
            if (suffix != null) saveLocked(storeFile(context, suffix), entries, null);
        }
    }

    private interface Completion { void finish(boolean success); }

    private static boolean saveLocked(File target, List<Entry> entries, Completion completion) {
        if (entries == null || entries.size() > MAX_BOOKMARKS) return false;
        for (Entry entry : entries) {
            if (entry == null || entry.key.isEmpty() || entry.text.isEmpty()
                    || entry.text.length() > MAX_STORE_BYTES) return false;
        }
        List<Entry> snapshot = new ArrayList<>(entries);
        byte[] encoded = serializeEntries(snapshot).getBytes(StandardCharsets.UTF_8);
        if (encoded.length > MAX_STORE_BYTES) return false;
        enqueueLocked(target, snapshot, encoded, completion);
        return true;
    }

    private static void enqueueLocked(File target, List<Entry> snapshot, byte[] bytes, Completion completion) {
        cachedFile = target;
        cachedEntries = snapshot;
        pending.put(target, snapshot);
        // Enqueue under LOCK so disk order always matches the order seen by callers.
        IO_EXECUTOR.execute(() -> {
            boolean success = false;
            try {
                success = bytes == null ? !target.exists() || target.delete() : writeBytesAtomically(target, bytes);
            } catch (RuntimeException failure) {
                ZaxorLog.w(Patch.MESSAGE_BOOKMARKS, TAG, "bookmark storage unavailable");
            } finally {
                synchronized (LOCK) {
                    if (pending.get(target) == snapshot) pending.remove(target);
                    if (!success && cachedEntries == snapshot) {
                        cachedEntries = null;
                        cachedFile = null;
                    }
                }
                if (completion != null) completion.finish(success);
            }
        });
    }

    private static boolean writeBytesAtomically(File target, byte[] bytes) {
        File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
        try {
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(bytes);
                out.getFD().sync();
            }
            java.nio.file.Files.move(tmp.toPath(), target.toPath(),
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (java.io.IOException failure) {
            ZaxorLog.w(Patch.MESSAGE_BOOKMARKS, TAG, "bookmark write failed");
        }
        // Never truncate the last good copy if replacement fails.
        if (tmp.isFile()) tmp.delete();
        return false;
    }

    public static boolean isBookmarked(Context context, String key) {
        return isBookmarked(context, key, null);
    }

    static boolean isBookmarked(Context context, String key, String chat) {
        if (context == null || key == null || key.isEmpty()) return false;
        for (Entry e : loadAll(context)) {
            if (key.equals(e.key) && (chat == null || chat.equals(e.convId))) return true;
        }
        return false;
    }

    public static boolean toggle(Context context, Entry entry) {
        return toggle(context, entry, accountSuffix(), null, null);
    }

    private interface ToggleResult { void finish(boolean success, boolean added, boolean full); }

    private static boolean toggle(Context context, Entry entry, String suffix, Object message, ToggleResult result) {
        if (context == null || entry == null || entry.key.isEmpty() || suffix == null) return false;
        synchronized (LOCK) {
            List<Entry> list = loadLocked(context, suffix);
            if (list == null) {
                if (result != null) result.finish(false, false, false);
                return false;
            }
            String key = message == null ? entry.key : bookmarkKey(list, message, entry.convId, entry.text);
            boolean added = !list.removeIf(e -> key.equals(e.key) && entry.convId.equals(e.convId));
            if (added) list.add(0, key.equals(entry.key) ? entry
                    : new Entry(key, entry.convId, entry.sender, entry.text, entry.timestamp, entry.savedAt));
            boolean queued = saveLocked(storeFile(context, suffix), list, success -> {
                if (result != null) result.finish(success, added, false);
                if (success && added) Hits.messageBookmarks();
            });
            if (!queued && result != null) result.finish(false, added, true);
            return queued && added;
        }
    }

    public static void remove(Context context, String key) {
        remove(context, key, null, accountSuffix(), null);
    }

    private static void remove(Context context, String key, String chat, String suffix, Completion completion) {
        if (context == null || key == null || key.isEmpty() || suffix == null) return;
        synchronized (LOCK) {
            List<Entry> list = loadLocked(context, suffix);
            if (list == null) {
                if (completion != null) completion.finish(false);
                return;
            }
            if (list.removeIf(e -> key.equals(e.key) && (chat == null || chat.equals(e.convId)))) {
                if (!saveLocked(storeFile(context, suffix), list, completion) && completion != null) completion.finish(false);
            }
        }
    }

    public static void clearAll(Context context) {
        if (context == null) return;
        synchronized (LOCK) {
            String suffix = accountSuffix();
            if (suffix != null) enqueueLocked(storeFile(context, suffix), new ArrayList<>(), null, null);
        }
    }

    public static int countForChat(Context context, String convId) {
        if (context == null) return 0;
        return filterEntries(loadAll(context), convId, "").size();
    }

    public static String exportJson(Context context) {
        return serializeEntries(loadAll(context));
    }

    public static void importJson(Context context, String raw) {
        if (context == null || raw == null) return;
        if (raw.length() > MAX_STORE_BYTES) return;
        String owner = accountSuffix();
        if (owner == null) return;
        List<Entry> validated = validatedEntries(raw);
        if (validated == null) return;
        synchronized (LOCK) {
            if (owner.equals(accountSuffix())) saveLocked(storeFile(context, owner), validated, null);
        }
    }

    // Mã cục bộ chỉ phân biệt tin nhắn của cùng người gửi trong một cuộc trò chuyện.
    private static String bookmarkKey(List<Entry> entries, Object message, String chat, String text) {
        String client = MessageMenuRegistry.messageIdPart(message, "a");
        if (client.isEmpty()) return MessageMenuRegistry.extractMessageKey(message);
        String global = MessageMenuRegistry.messageIdPart(message, "b");
        String uid = MessageMenuRegistry.extractSenderUid(message);
        String local = "local:" + uid.length() + ":" + uid + ":" + client;
        String sender = MessageMenuRegistry.extractSenderName(message);
        if (sender.isEmpty()) sender = uid;
        long timestamp = MessageMenuRegistry.extractTimestamp(message);
        String matched = null;
        for (Entry e : entries) {
            if (!chat.equals(e.convId)) continue;
            if (e.key.equals(global)) return global;
            if (e.key.equals(local)) matched = local;
            // Kho cũ lưu mã trần. Chỉ nhận lại khi cả ba thuộc tính đều khớp.
            if (matched == null && e.key.equals(client) && e.timestamp == timestamp
                    && e.sender.equals(sender) && e.text.equals(text.trim())) matched = client;
        }
        if (matched != null) return matched;
        return global.isEmpty() ? local : global;
    }

    public static void registerMessageMenu() {
        MessageMenuRegistry.register(new MessageMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession) {
                if (!isEnabled(context)) return;
                String text = MessageMenuRegistry.extractText(message);
                if (text == null || text.trim().isEmpty()) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_BOOKMARKS, context);
                    String chat = MessageMenuRegistry.extractConvId(message, chatSession);
                    List<Entry> entries = loadAll(context);
                    String key = bookmarkKey(entries, message, chat, text);
                    boolean saved = entries.stream().anyMatch(e -> key.equals(e.key) && chat.equals(e.convId));
                    int icon = MessageMenuRegistry.resolveDrawableId(context,
                        saved ? "zds_ic_star_solid_24" : "zds_ic_star_line_24",
                        "zds_ic_bookmark_line_24", "zds_ic_pin_line_24");
                    String title = saved
                        ? (vi ? "Bỏ đánh dấu tin nhắn" : "Remove bookmark")
                        : (vi ? "Đánh dấu tin nhắn" : "Bookmark message");
                    items.add(MessageMenuRegistry.createItem(menuView, MENU_ITEM_ID, title, icon));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.MESSAGE_BOOKMARKS, TAG, "append bookmark item failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession) {
                if (itemId != MENU_ITEM_ID) return false;
                Context safeCtx = context != null ? context : ZaloEnv.topActivity(null);
                if (safeCtx == null) safeCtx = ZaloEnv.appContext(Patch.MESSAGE_BOOKMARKS);
                if (!isEnabled(safeCtx)) return true;
                if (safeCtx != null) {
                    String text = MessageMenuRegistry.extractText(message);
                    if (text != null && !text.trim().isEmpty()) {
                        String convId = MessageMenuRegistry.extractConvId(message, chatSession);
                        String key = MessageMenuRegistry.extractMessageKey(message);
                        String sender = MessageMenuRegistry.extractSenderName(message);
                        if (sender.isEmpty()) sender = MessageMenuRegistry.extractSenderUid(message);
                        long ts = MessageMenuRegistry.extractTimestamp(message);
                        final Context app = safeCtx.getApplicationContext();
                        final boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_BOOKMARKS, safeCtx);
                        final String suffix = accountSuffix();
                        Handler main = new Handler(Looper.getMainLooper());
                        if (suffix == null || key.isEmpty()) {
                            main.post(() -> Toast.makeText(app, vi ? "Chưa xác định được tài khoản hoặc tin nhắn"
                                    : "Account or message unavailable", Toast.LENGTH_SHORT).show());
                            return true;
                        }
                        Entry entry = new Entry(key, convId, sender, text.trim(), ts, System.currentTimeMillis());
                        toggle(safeCtx, entry, suffix, message, (success, added, full) -> main.post(() -> {
                            if (!suffix.equals(accountSuffix())) return;
                            String msg = full
                                ? (vi ? "Kho đã đầy hoặc tin quá dài. Dấu cũ được giữ nguyên."
                                        : "Vault full or message too long. Existing bookmarks were kept.")
                                : !success
                                ? (vi ? "Không thể cập nhật dấu trang" : "Could not update bookmarks")
                                : added ? (vi ? "Đã lưu vào Kho tin nhắn đánh dấu" : "Saved to Message Bookmarks")
                                : (vi ? "Đã gỡ khỏi Kho tin nhắn đánh dấu" : "Removed from Message Bookmarks");
                            Toast.makeText(app, msg, Toast.LENGTH_SHORT).show();
                        }));
                    } else {
                        ZaxorLog.swallowedOnce(
                            Patch.MESSAGE_BOOKMARKS,
                            TAG,
                            "bookmark click had empty text (msg=" + (message == null ? "null" : message.getClass().getName()) + ")",
                            new IllegalStateException("empty message text")
                        );
                        final Context toastCtx = safeCtx;
                        final boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_BOOKMARKS, toastCtx);
                        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(
                            toastCtx,
                            vi ? "Không đọc được nội dung tin nhắn để đánh dấu" : "Could not read message text to bookmark",
                            Toast.LENGTH_SHORT
                        ).show());
                    }
                }
                return true;
            }
        });
    }

    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.MESSAGE_BOOKMARKS; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.MESSAGE_BOOKMARKS);
                if (!isEnabled(context)) return;
                int count = countForChat(context, chat.uid);
                boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_BOOKMARKS, context);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context, "zds_ic_star_line_24", "zds_ic_bookmark_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                String sub = count > 0
                    ? (vi ? count + " tin nhắn đã đánh dấu cục bộ" : count + " locally bookmarked messages")
                    : (vi ? "Chưa có tin nhắn nào — nhấn giữ tin nhắn để đánh dấu" : "None yet — long-press a message to bookmark");
                rows.add(new ChatInfoRows.Row(CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Tin nhắn đã đánh dấu (Aurora)" : "Bookmarked messages (Aurora)", sub, null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                Activity activity = ZaloEnv.topActivity(null);
                if (activity != null) {
                    boolean dark = ZaloUi.isDarkMode(activity,
                        activity.getWindow() == null ? null : activity.getWindow().getDecorView());
                    boolean vi = ZaloEnv.isVietnamese(Patch.MESSAGE_BOOKMARKS, activity);
                    showVaultPage(activity, dark, vi, chat.uid, chat.name());
                }
                return false;
            }
        });
    }

    /** Opens the full searchable Message Bookmarks viewer page (all chats or filtered to one chat). */
    public static void showVaultPage(Context context, boolean darkMode, boolean vi, String convIdFilter, String chatTitle) {
        showVaultPage(context, darkMode, vi, convIdFilter, chatTitle, null);
    }

    public static void showVaultPage(Context context, boolean darkMode, boolean vi,
            String convIdFilter, String chatTitle, Runnable onDismiss) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null) return;
        String owner = accountSuffix();
        if (owner == null) {
            Toast.makeText(activity, vi ? "Chưa xác định được tài khoản" : "Account unavailable", Toast.LENGTH_SHORT).show();
            return;
        }
        String title = (convIdFilter != null && !convIdFilter.isEmpty())
            ? ((vi ? "Tin đã đánh dấu: " : "Bookmarks: ") + (chatTitle != null && !chatTitle.isEmpty() ? chatTitle : convIdFilter))
            : (vi ? "Kho tin nhắn đã đánh dấu" : "Message Bookmarks");
        Dialog page = ZaloUi.page(activity, title, darkMode);
        if (onDismiss != null) page.setOnDismissListener(d -> onDismiss.run());
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");

        EditText search = new EditText(activity);
        search.setFilters(new InputFilter[] { new InputFilter.LengthFilter(128) });
        search.setHint(vi ? "Tìm trong tin nhắn đã đánh dấu..." : "Search bookmarked messages...");
        search.setTextColor(ZaloUi.primaryText(activity, darkMode));
        search.setHintTextColor(ZaloUi.secondaryText(darkMode));
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setSingleLine(true);
        search.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 10));
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setColor(darkMode ? 0xFF1F2228 : 0xFFF1F3F6);
        searchBg.setCornerRadius(ZaloUi.px(activity, 12));
        search.setBackground(searchBg);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.setMargins(ZaloUi.px(activity, 16), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 16), ZaloUi.px(activity, 10));
        list.addView(search, searchLp);

        LinearLayout results = new LinearLayout(activity);
        results.setOrientation(LinearLayout.VERTICAL);
        list.addView(results, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        Handler debounce = new Handler(Looper.getMainLooper());
        int[] limitRef = { PAGE_SIZE };
        Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            results.removeAllViews();
            if (!owner.equals(accountSuffix())) {
                page.dismiss();
                return;
            }
            List<Entry> snapshot;
            synchronized (LOCK) {
                snapshot = loadLocked(activity, owner);
            }
            if (snapshot == null) {
                results.addView(ZaloUi.text(activity, vi ? "Không đọc được kho. Dữ liệu gốc được giữ nguyên."
                        : "Could not read bookmarks. The original file was kept.", darkMode));
                return;
            }
            List<Entry> items = filterEntries(snapshot, convIdFilter, search.getText().toString());
            if (items.isEmpty()) {
                TextView empty = ZaloUi.text(activity,
                    vi ? "Chưa có tin nhắn nào được đánh dấu.\nNhấn giữ vào bất kỳ tin nhắn nào trong đoạn chat rồi chọn \"Đánh dấu tin nhắn\"."
                        : "No bookmarked messages yet.\nLong-press any chat message and tap \"Bookmark message\".",
                    darkMode);
                empty.setTextColor(ZaloUi.secondaryText(darkMode));
                empty.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 24),
                    ZaloUi.px(activity, 20), ZaloUi.px(activity, 24));
                results.addView(empty);
                return;
            }
            int showCount = Math.min(items.size(), limitRef[0]);
            for (int i = 0; i < showCount; i++) {
                Entry e = items.get(i);
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 12),
                    ZaloUi.px(activity, 14), ZaloUi.px(activity, 12));
                GradientDrawable cbg = new GradientDrawable();
                cbg.setColor(darkMode ? 0xFF1D2026 : 0xFFF7F8FA);
                cbg.setCornerRadius(ZaloUi.px(activity, 12));
                card.setBackground(cbg);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMargins(ZaloUi.px(activity, 16), ZaloUi.px(activity, 4),
                    ZaloUi.px(activity, 16), ZaloUi.px(activity, 6));

                String metaText = (e.sender.isEmpty() ? e.convId : e.sender) + " · "
                    + fmt.format(new Date(e.timestamp > 0 ? e.timestamp : e.savedAt));
                TextView meta = ZaloUi.text(activity, metaText, darkMode);
                meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                meta.setTextColor(ZaloUi.accentColor(darkMode));
                meta.setTypeface(Typeface.DEFAULT_BOLD);
                card.addView(meta);

                TextView body = ZaloUi.text(activity, e.text, darkMode);
                body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                body.setPadding(0, ZaloUi.px(activity, 4), 0, ZaloUi.px(activity, 8));
                card.addView(body);

                LinearLayout rowActions = new LinearLayout(activity);
                rowActions.setOrientation(LinearLayout.HORIZONTAL);
                TextView copy = ZaloUi.text(activity, vi ? "Sao chép" : "Copy", darkMode);
                copy.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                copy.setTypeface(Typeface.DEFAULT_BOLD);
                copy.setTextColor(ZaloUi.accentColor(darkMode));
                copy.setPadding(0, ZaloUi.px(activity, 4), ZaloUi.px(activity, 18), ZaloUi.px(activity, 4));
                copy.setOnClickListener(v -> {
                    if (!owner.equals(accountSuffix())) { page.dismiss(); return; }
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        ClipData clip = ClipData.newPlainText("Zaxor Bookmark", e.text);
                        PersistableBundle extras = new PersistableBundle();
                        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                        clip.getDescription().setExtras(extras);
                        cm.setPrimaryClip(clip);
                        Toast.makeText(activity, vi ? "Đã sao chép" : "Copied", Toast.LENGTH_SHORT).show();
                    }
                });
                TextView del = ZaloUi.text(activity, vi ? "Xóa" : "Delete", darkMode);
                del.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                del.setTypeface(Typeface.DEFAULT_BOLD);
                del.setTextColor(0xFFE53935);
                del.setPadding(0, ZaloUi.px(activity, 4), ZaloUi.px(activity, 12), ZaloUi.px(activity, 4));
                del.setOnClickListener(v -> {
                    if (!owner.equals(accountSuffix())) { page.dismiss(); return; }
                    remove(activity, e.key, e.convId, owner, success -> {
                        if (!success) debounce.post(() -> {
                            if (!page.isShowing() || !owner.equals(accountSuffix())) return;
                            renderRef[0].run();
                            Toast.makeText(activity, vi ? "Không thể xóa dấu trang" : "Could not remove bookmark",
                                    Toast.LENGTH_SHORT).show();
                        });
                    });
                    renderRef[0].run();
                });
                rowActions.addView(copy);
                rowActions.addView(del);
                card.addView(rowActions);
                results.addView(card, lp);
            }
            if (items.size() > showCount) {
                TextView more = ZaloUi.text(activity,
                    vi ? "Tải thêm (" + (items.size() - showCount) + " tin còn lại)"
                        : "Load more (" + (items.size() - showCount) + " remaining)",
                    darkMode);
                more.setTextColor(ZaloUi.accentColor(darkMode));
                more.setTypeface(Typeface.DEFAULT_BOLD);
                more.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 12),
                    ZaloUi.px(activity, 20), ZaloUi.px(activity, 16));
                more.setOnClickListener(v -> {
                    limitRef[0] += PAGE_SIZE;
                    renderRef[0].run();
                });
                results.addView(more);
            }
        };

        Runnable debouncedRender = () -> {
            limitRef[0] = PAGE_SIZE;
            renderRef[0].run();
        };
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                debounce.removeCallbacks(debouncedRender);
                debounce.postDelayed(debouncedRender, 150L);
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        renderRef[0].run();
        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }
}
