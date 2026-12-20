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
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.extension.zalo.shared.SimpleJson;

import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Inline message translator triggered from Zalo's message long-press menu. Uses HTTPS-only
 * client-side Google Translate GTX endpoint with strict timeouts, zero API keys, target language
 * selector, and 1-tap copy.
 */
public final class MessageTranslator {
    private static final String TAG = "MessageTranslator";
    public static final int MENU_ITEM_ID = 0x5A585452; // "ZXTR"
    private static final int MAX_INPUT_CHARS = 3500;
    private static final int CONNECT_TIMEOUT_MS = 6000;
    private static final int READ_TIMEOUT_MS = 8000;
    private static final long DEFAULT_WAIT_MS = 60_000L;
    // Only the single translation worker writes this deadline. No message data is retained.
    private static volatile long retryAt;

    public static final String[] LANG_CODES = { "vi", "en", "zh-CN", "ja", "ko", "fr", "de", "th" };
    public static final String[] LANG_LABELS = {
        "Tiếng Việt (VI)", "English (EN)", "中文 (ZH)", "日本語 (JA)",
        "한국어 (KO)", "Français (FR)", "Deutsch (DE)", "ภาษาไทย (TH)",
    };

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-translator");
        t.setDaemon(true);
        return t;
    });

    private MessageTranslator() { }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.INLINE_TRANSLATOR, true);
    }

    public static String normalizeLang(String code) {
        if (code == null || code.trim().isEmpty()) return "vi";
        String trimmed = code.trim();
        for (String c : LANG_CODES) {
            if (c.equalsIgnoreCase(trimmed)) return c;
        }
        return "vi";
    }

    public static String targetLang(Context context) {
        if (context == null) return "vi";
        return normalizeLang(ZaxorPrefs.of(context).getString(ZaxorPrefs.INLINE_TRANSLATOR_LANG, "vi"));
    }

    public static void setTargetLang(Context context, String code) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.INLINE_TRANSLATOR_LANG, normalizeLang(code)).apply();
    }

    public static String langDisplayLabel(String code) {
        String norm = normalizeLang(code);
        for (int i = 0; i < LANG_CODES.length; i++) {
            if (LANG_CODES[i].equals(norm)) return LANG_LABELS[i];
        }
        return LANG_LABELS[0];
    }

    public static boolean isTranslatableText(String text) {
        if (text == null) return false;
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return false;
        if (trimmed.length() >= 4 && trimmed.startsWith("{") && trimmed.endsWith("}") && trimmed.contains("\":")) {
            return false;
        }
        return true;
    }

    /** Pure JSON response parser for Google Translate GTX response arrays (unit-tested directly). */
    public static TranslationResult parseGtxResponse(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        try {
            List<Object> root = SimpleJson.parseArray(json);
            if (root.isEmpty() || !(root.get(0) instanceof List)) return null;
            List<?> segments = (List<?>) root.get(0);
            if (segments.isEmpty()) return null;
            StringBuilder out = new StringBuilder();
            for (Object item : segments) {
                if (item instanceof List) {
                    List<?> seg = (List<?>) item;
                    if (!seg.isEmpty() && seg.get(0) instanceof String) {
                        String piece = (String) seg.get(0);
                        if (!piece.isEmpty()) out.append(piece);
                    }
                }
            }
            String translated = out.toString().trim();
            if (translated.isEmpty()) return null;
            String detected = "auto";
            if (root.size() > 2 && root.get(2) instanceof String) {
                String d = ((String) root.get(2)).trim();
                if (!d.isEmpty()) detected = d;
            }
            return new TranslationResult(translated, detected);
        } catch (Exception ignored) {
            return null;
        }
    }

    public static final class TranslationResult {
        public final String text;
        public final String detectedSource;

        public TranslationResult(String text, String detectedSource) {
            this.text = text;
            this.detectedSource = detectedSource == null ? "auto" : detectedSource;
        }
    }

    public static void registerMessageMenu() {
        MessageMenuRegistry.register(new MessageMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession) {
                if (!isEnabled(context)) return;
                String text = MessageMenuRegistry.extractText(message);
                if (!isTranslatableText(text)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.INLINE_MESSAGE_TRANSLATOR, context);
                    int icon = MessageMenuRegistry.resolveDrawableId(context,
                        "zds_ic_translate_line_24", "zds_ic_language_line_24", "zds_ic_globe_line_24", "zds_ic_search_line_24");
                    items.add(MessageMenuRegistry.createItem(menuView, MENU_ITEM_ID,
                        vi ? "Dịch tin nhắn" : "Translate", icon));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.INLINE_MESSAGE_TRANSLATOR, TAG, "append translate item failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession) {
                if (itemId != MENU_ITEM_ID) return false;
                String owner = translationAccount();
                String text = MessageMenuRegistry.extractText(message);
                Context safeCtx = context != null ? context : ZaloEnv.topActivity(null);
                if (safeCtx == null) safeCtx = ZaloEnv.appContext(Patch.INLINE_MESSAGE_TRANSLATOR);
                if (!isEnabled(safeCtx)) return true;
                if (safeCtx != null && isTranslatableText(text)) {
                    Hits.inlineMessageTranslator();
                    final Context dialogCtx = safeCtx;
                    final String dialogText = text;
                    Runnable open = () -> showDialog(dialogCtx, dialogText, EXECUTOR, MessageTranslator::fetchTranslation, owner);
                    if (Looper.myLooper() == Looper.getMainLooper()) {
                        open.run();
                    } else {
                        new Handler(Looper.getMainLooper()).post(open);
                    }
                } else if (safeCtx != null) {
                    ZaxorLog.swallowedOnce(
                        Patch.INLINE_MESSAGE_TRANSLATOR,
                        TAG,
                        "translate click had empty text (msg=" + (message == null ? "null" : message.getClass().getName()) + ")",
                        new IllegalStateException("empty message text")
                    );
                    final Context toastCtx = safeCtx;
                    final boolean vi = ZaloEnv.isVietnamese(Patch.INLINE_MESSAGE_TRANSLATOR, toastCtx);
                    new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(
                        toastCtx,
                        vi ? "Không đọc được nội dung tin nhắn để dịch" : "Could not read message text to translate",
                        Toast.LENGTH_SHORT
                    ).show());
                }
                return true;
            }
        });
    }

    interface TranslationClient {
        TranslationResult translate(String text, String language);
    }

    public static void showDialog(Context context, String rawText) {
        showDialog(context, rawText, EXECUTOR, MessageTranslator::fetchTranslation);
    }

    static void showDialog(Context context, String rawText, Executor executor, TranslationClient client) {
        showDialog(context, rawText, executor, client, translationAccount());
    }

    private static String translationAccount() {
        return ZaloEnv.currentAccount(Patch.INLINE_MESSAGE_TRANSLATOR);
    }

    private static boolean stillActive(Context context, String owner) {
        return isEnabled(context) && java.util.Objects.equals(owner, translationAccount());
    }

    private static void showDialog(Context context, String rawText, Executor executor,
            TranslationClient client, String owner) {
        if (!stillActive(context, owner) || !isTranslatableText(rawText)) return;
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String text = rawText.trim();
        if (text.length() > MAX_INPUT_CHARS) {
            int end = MAX_INPUT_CHARS;
            if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
            text = text.substring(0, end);
        }
        final String sourceText = text;
        final boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        final boolean vi = ZaloEnv.isVietnamese(Patch.INLINE_MESSAGE_TRANSLATOR, activity);

        AtomicInteger requestSeq = new AtomicInteger(0);
        Dialog dialog = new Dialog(activity) {
            @Override public void onWindowFocusChanged(boolean hasFocus) {
                super.onWindowFocusChanged(hasFocus);
                if (hasFocus && !stillActive(activity, owner)) dismiss();
            }

            @Override public void dismiss() {
                // OnDismissListener is posted later. Invalidate queued work before closing.
                requestSeq.incrementAndGet();
                super.dismiss();
            }
        };
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 16));
        box.setBackground(bg);

        final String[] currentLang = { targetLang(activity) };
        final String[] latestResult = { null };

        TextView header = ZaloUi.text(activity, vi ? "Dịch tin nhắn" : "Translate message", darkMode);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(header);

        TextView langBadge = ZaloUi.text(activity, "", darkMode);
        langBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        langBadge.setTextColor(ZaloUi.accentColor(darkMode));
        langBadge.setPadding(0, ZaloUi.px(activity, 4), 0, ZaloUi.px(activity, 10));
        box.addView(langBadge);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(darkMode ? 0xFF1F2228 : 0xFFF3F5F8);
        cardBg.setCornerRadius(ZaloUi.px(activity, 12));
        TextView resultView = ZaloUi.text(activity, vi ? "Đang dịch..." : "Translating...", darkMode);
        resultView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        resultView.setLineSpacing(0f, 1.28f);
        resultView.setTextIsSelectable(true);
        resultView.setBackground(cardBg);
        resultView.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 12),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 12));

        LinearLayout actions = new LinearLayout(activity) {
            @Override protected void onMeasure(int widthSpec, int heightSpec) {
                int required = 0;
                for (int i = 0; i < getChildCount(); i++) {
                    TextView button = (TextView) getChildAt(i);
                    required += (int) Math.ceil(button.getPaint().measureText(button.getText().toString()))
                            + button.getCompoundPaddingLeft() + button.getCompoundPaddingRight();
                }
                setOrientation(View.MeasureSpec.getMode(widthSpec) != View.MeasureSpec.UNSPECIFIED
                        && required > View.MeasureSpec.getSize(widthSpec) ? VERTICAL : HORIZONTAL);
                super.onMeasure(widthSpec, heightSpec);
            }
        };
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.bottomMargin = ZaloUi.px(activity, 10);

        TextView switchLangBtn = makeActionBtn(activity, vi ? "Đổi ngôn ngữ" : "Language",
            ZaloUi.secondaryText(darkMode));
        TextView copyBtn = makeActionBtn(activity, vi ? "Sao chép" : "Copy", ZaloUi.accentColor(darkMode));
        TextView closeBtn = makeActionBtn(activity, vi ? "Đóng" : "Close", ZaloUi.secondaryText(darkMode));

        Handler main = new Handler(Looper.getMainLooper());
        Runnable showWait = new Runnable() {
            @Override public void run() {
                if (!dialog.isShowing() || activity.isFinishing() || activity.isDestroyed()) return;
                if (!stillActive(activity, owner)) { dialog.dismiss(); return; }
                long remaining = retryAt - SystemClock.elapsedRealtime();
                boolean ready = remaining <= 0;
                copyBtn.setText(vi ? "Thử lại" : "Retry");
                copyBtn.setEnabled(ready);
                switchLangBtn.setEnabled(ready);
                if (ready) {
                    resultView.setText(vi ? "Có thể thử dịch lại." : "You can retry the translation.");
                    return;
                }
                long seconds = 1 + (remaining - 1) / 1000;
                resultView.setText(vi ? "Dịch vụ dịch đang giới hạn yêu cầu. Thử lại sau " + seconds + " giây."
                        : "Translation requests are limited. Retry in " + seconds + " seconds.");
                main.postDelayed(this, Math.min(remaining, 1000L));
            }
        };
        Runnable runTranslate = new Runnable() {
            @Override
            public void run() {
                final int seq = requestSeq.incrementAndGet();
                String tl = currentLang[0];
                latestResult[0] = null;
                copyBtn.setEnabled(false);
                copyBtn.setText(vi ? "Sao chép" : "Copy");
                langBadge.setText((vi ? "Đích: " : "Target: ") + langDisplayLabel(tl));
                if (retryAt > SystemClock.elapsedRealtime()) {
                    showWait.run();
                    return;
                }
                resultView.setText(vi ? "Đang dịch..." : "Translating...");
                executor.execute(() -> {
                    if (requestSeq.get() != seq || activity.isFinishing() || activity.isDestroyed()) return;
                    if (!stillActive(activity, owner)) {
                        main.post(dialog::dismiss);
                        return;
                    }
                    // A prior request may have been limited while this one was queued.
                    TranslationResult res = retryAt > SystemClock.elapsedRealtime()
                            ? null : client.translate(sourceText, tl);
                    main.post(() -> {
                        if (requestSeq.get() != seq) return;
                        if (!dialog.isShowing() || activity.isFinishing() || activity.isDestroyed()) return;
                        if (!stillActive(activity, owner)) {
                            dialog.dismiss();
                            return;
                        }
                        copyBtn.setEnabled(true);
                        if (res != null) {
                            latestResult[0] = res.text;
                            langBadge.setText(res.detectedSource.toUpperCase(Locale.ROOT) + " → " + langDisplayLabel(tl));
                            resultView.setText(res.text);
                        } else if (retryAt > SystemClock.elapsedRealtime()) {
                            showWait.run();
                        } else {
                            copyBtn.setText(vi ? "Thử lại" : "Retry");
                            resultView.setText(vi
                                ? "Không thể kết nối máy chủ dịch. Kiểm tra mạng và thử lại."
                                : "Translation failed. Check network connection and retry.");
                        }
                    });
                });
            }
        };

        switchLangBtn.setOnClickListener(v -> {
            if (!stillActive(activity, owner)) { dialog.dismiss(); return; }
            int next = 0;
            for (int i = 0; i < LANG_CODES.length; i++) {
                if (LANG_CODES[i].equals(currentLang[0])) {
                    next = (i + 1) % LANG_CODES.length;
                    break;
                }
            }
            currentLang[0] = LANG_CODES[next];
            setTargetLang(activity, currentLang[0]);
            runTranslate.run();
        });

        copyBtn.setOnClickListener(v -> {
            if (!stillActive(activity, owner)) { dialog.dismiss(); return; }
            String out = latestResult[0];
            if (out == null) {
                runTranslate.run();
                return;
            }
            try {
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    ClipData clip = ClipData.newPlainText("Zaxor Translation", out);
                    if (android.os.Build.VERSION.SDK_INT >= 24) {
                        android.os.PersistableBundle extras = new android.os.PersistableBundle();
                        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                        clip.getDescription().setExtras(extras);
                    }
                    cm.setPrimaryClip(clip);
                    Toast.makeText(activity, vi ? "Đã sao chép bản dịch" : "Translation copied", Toast.LENGTH_SHORT).show();
                }
            } catch (RuntimeException ignored) { }
            dialog.dismiss();
        });
        closeBtn.setOnClickListener(v -> dialog.dismiss());

        actions.addView(switchLangBtn);
        actions.addView(copyBtn);
        actions.addView(closeBtn);
        box.addView(actions, actLp);

        box.addView(resultView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        // Keep actions before long results and allow the entire dialog to scroll in split screen.
        ScrollView viewport = new ScrollView(activity);
        viewport.addView(box, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.setContentView(viewport);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.setOnDismissListener(ignored -> main.removeCallbacks(showWait));
        dialog.show();
        runTranslate.run();
    }

    private static TextView makeActionBtn(Context ctx, String text, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setMinHeight(ZaloUi.px(ctx, 48));
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(color);
        tv.setPadding(ZaloUi.px(ctx, 12), ZaloUi.px(ctx, 10), ZaloUi.px(ctx, 12), ZaloUi.px(ctx, 10));
        return tv;
    }

    static boolean acceptResponse(HttpURLConnection connection) throws java.io.IOException {
        int code = connection.getResponseCode();
        if (code == 429 || (code == 503 && connection.getHeaderField("Retry-After") != null)) {
            long wait = retryDelay(connection, System.currentTimeMillis());
            retryAt = SystemClock.elapsedRealtime() + wait;
        }
        return code == 200;
    }

    static long retryDelay(HttpURLConnection connection, long now) {
        int seconds = connection.getHeaderFieldInt("Retry-After", -1);
        if (seconds >= 0) return Math.max(1000L, seconds * 1000L);
        long date = connection.getHeaderFieldDate("Retry-After", -1L);
        if (date <= now) return DEFAULT_WAIT_MS;
        return date - now;
    }

    private static TranslationResult fetchTranslation(String text, String targetLang) {
        HttpURLConnection conn = null;
        try {
            String urlStr = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl="
                + URLEncoder.encode(normalizeLang(targetLang), "UTF-8") + "&dt=t";
            byte[] bodyBytes = ("q=" + URLEncoder.encode(text, "UTF-8")).getBytes(StandardCharsets.UTF_8);
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            conn.setFixedLengthStreamingMode(bodyBytes.length);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(bodyBytes);
            }
            if (!acceptResponse(conn)) return null;
            StringBuilder sb = new StringBuilder();
            try (Reader reader = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) {
                char[] chunk = new char[4096];
                int n;
                while ((n = reader.read(chunk)) >= 0) {
                    int remaining = 65536 - sb.length();
                    if (remaining <= 0) break;
                    sb.append(chunk, 0, Math.min(n, remaining));
                }
            }
            return parseGtxResponse(sb.toString());
        } catch (Exception failure) {
            ZaxorLog.w(Patch.INLINE_MESSAGE_TRANSLATOR, TAG, "translation request failed: " + failure.getClass().getSimpleName());
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}
