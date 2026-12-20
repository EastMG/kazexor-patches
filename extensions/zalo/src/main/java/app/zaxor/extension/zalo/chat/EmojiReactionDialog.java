/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.provider.Settings;
import android.text.InputFilter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Categorized Aurora X0R Unicode emoji reaction studio with category filter pills, per-device
 * JSON-backed Recents bar, 120+ curated emojis, and validated free-form Unicode emoji input
 * (supporting skin tones, ZWJ sequences, regional flags, and keycap emojis).
 */
public final class EmojiReactionDialog {
    private static final int MAX_RECENTS = 18;
    private static final int MAX_EMOJI_UTF16 = 16;
    private static final int GRID_COLUMNS = 6;
    private static final int ALL_TAB = 1;
    /** Barely-there veil so the chat behind stays bright and readable; the theme default (0.6) buried it. */
    private static final float DIM_AMOUNT = 0.1f;

    public interface Callback {
        void onEmojiPicked(String emoji);
    }

    private static final class Category {
        final String labelVi;
        final String labelEn;
        final String[] emojis;

        Category(String labelVi, String labelEn, String[] emojis) {
            this.labelVi = labelVi;
            this.labelEn = labelEn;
            this.emojis = emojis;
        }
    }

    private static final Category[] CATEGORIES = {
        new Category("🔥 Phổ biến", "🔥 Popular", new String[] {
            "🔥", "💀", "😭", "🤣", "🥹", "😍", "🤩", "😎", "🥳", "🤯", "🫡", "🫶",
            "❤️", "💔", "💯", "✨", "⚡", "🎉", "🏆", "👑", "💎", "🌹", "🍀", "👀"
        }),
        new Category("😂 Biểu cảm", "😂 Faces", new String[] {
            "😂", "😊", "😇", "😉", "😏", "😒", "🙄", "😬", "😱", "😡", "🤬", "🤡",
            "🥺", "🫠", "🤭", "🤫", "🤔", "😴", "🤢", "🥶", "🥵", "😈", "👻", "👽"
        }),
        new Category("❤️ Tình cảm", "❤️ Hearts", new String[] {
            "❤️", "🩷", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "❤️‍🔥", "❤️‍🩹", "💖",
            "💘", "💝", "💞", "💕", "💋", "🥰", "😘", "🤗", "🫂", "💐", "🌷", "🌸"
        }),
        new Category("👍 Cử chỉ", "👍 Hands", new String[] {
            "👍", "👎", "👏", "🙌", "🤝", "🙏", "💪", "✌️", "👌", "🤌", "🫰", "🤙",
            "👋", "🫶", "👊", "✊", "🤞", "🤟", "🤘", "🫵", "👀", "🧠", "💃", "🕺"
        }),
        new Category("🐾 Đáng yêu", "🐾 Animals", new String[] {
            "🐱", "🐶", "🦊", "🐼", "🐨", "🐻", "🐸", "🐵", "🦄", "🦋", "🐉", "🦖",
            "🐧", "🐥", "🦆", "🦉", "🐝", "🐙", "🦈", "🐳", "🐢", "🐇", "🐹", "🦦"
        }),
        new Category("☕ Ăn & Chill", "☕ Food & Fun", new String[] {
            "☕", "🧋", "🍺", "🥂", "🍷", "🍕", "🍜", "🍣", "🍔", "🍟", "🎂", "🍰",
            "🍓", "🍉", "🍑", "🥑", "🚀", "🚗", "✈️", "🎵", "🎮", "⚽", "🎯", "🇻🇳"
        })
    };

    private EmojiReactionDialog() { }

    /** Pure helper to record a newly used emoji at the front of the bounded JSON recents array. */
    public static String prependRecent(String existingStored, String emoji) {
        String clean = sanitizeSingleEmoji(emoji);
        if (clean.isEmpty()) return existingStored == null ? "" : existingStored;
        List<String> list = parseRecents(existingStored);
        list.remove(clean);
        list.add(0, clean);
        while (list.size() > MAX_RECENTS) list.remove(list.size() - 1);
        return SimpleJson.stringify(list);
    }

    /** Parses JSON-array recents (with graceful fallback for legacy comma-separated lists). */
    public static List<String> parseRecents(String stored) {
        List<String> out = new ArrayList<>();
        if (stored == null) return out;
        String trimmed = stored.trim();
        if (trimmed.isEmpty()) return out;
        if (trimmed.startsWith("[")) {
            try {
                List<Object> arr = SimpleJson.parseArray(trimmed);
                for (Object elem : arr) {
                    if (!(elem instanceof String)) continue;
                    String clean = sanitizeSingleEmoji((String) elem);
                    if (!clean.isEmpty() && !out.contains(clean)) {
                        out.add(clean);
                        if (out.size() >= MAX_RECENTS) break;
                    }
                }
                return out;
            } catch (SimpleJson.ParseException ignored) {
                return out;
            }
        }
        for (String part : trimmed.split(",")) {
            String clean = sanitizeSingleEmoji(part);
            if (!clean.isEmpty() && !out.contains(clean)) {
                out.add(clean);
                if (out.size() >= MAX_RECENTS) break;
            }
        }
        return out;
    }

    /**
     * Validates and bounds a single Unicode emoji cluster (<= 16 UTF-16 units), rejecting plain
     * ASCII text, commas, Bidi/format overrides, and dangling ZWJ sequences.
     */
    public static String sanitizeSingleEmoji(String raw) {
        if (raw == null) return "";
        String text = raw.trim();
        int end = 0;
        while (end < text.length() && !Character.isWhitespace(text.charAt(end))) {
            if (++end > MAX_EMOJI_UTF16) return "";
        }
        if (end == 0) return "";
        String token = text.substring(0, end);
        int first = token.codePointAt(0);
        if (regional(first)) {
            return end == 4 && regional(token.codePointAt(2)) ? token : "";
        }
        if (first == '#' || first == '*' || (first >= '0' && first <= '9')) {
            return token.endsWith("\u20E3") && (end == 2 || (end == 3 && token.charAt(1) == '\uFE0F'))
                    ? token : "";
        }
        int i = 0;
        while (i < end) {
            int base = token.codePointAt(i);
            if (!emojiBase(base)) return "";
            i += Character.charCount(base);
            if (i < end && (token.charAt(i) == '\uFE0F' || token.charAt(i) == '\uFE0E')) i++;
            if (i < end && skinTone(token.codePointAt(i))) i += 2;
            if (i == end) return token;
            if (token.charAt(i++) != '\u200D') return "";
        }
        return "";
    }

    private static boolean regional(int cp) {
        return cp >= 0x1F1E6 && cp <= 0x1F1FF;
    }

    private static boolean skinTone(int cp) {
        return cp >= 0x1F3FB && cp <= 0x1F3FF;
    }

    private static boolean emojiBase(int cp) {
        if (regional(cp) || skinTone(cp)) return false;
        // Older Android Unicode tables do not yet classify newer pictographs.
        if (cp >= 0x1F300 && cp <= 0x1FAFF) return true;
        return Character.getType(cp) == Character.OTHER_SYMBOL
                || cp == 0x2139 || (cp >= 0x25FB && cp <= 0x25FE)
                || cp == 0x203C || cp == 0x2049 || cp == 0x3030 || cp == 0x303D
                || cp == 0x2194 || cp == 0x2195 || cp == 0x2934 || cp == 0x2935;
    }

    static Activity resolveHostActivity(Context context) {
        Context cur = context;
        for (int i = 0; i < 8 && cur instanceof ContextWrapper; i++) {
            if (cur instanceof Activity) {
                Activity act = (Activity) cur;
                return (!act.isFinishing() && !act.isDestroyed()) ? act : null;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
        }
        return null;
    }

    /** The sheet is fully opaque, so chat text never bleeds under the emojis (issue #252). */
    public static int resolveDialogRootBackgroundColor(int surfaceColor) {
        return surfaceColor | 0xFF000000;
    }

    public static void show(Context context, boolean darkMode, boolean vietnamese, Callback callback) {
        show(context, null, darkMode, vietnamese, callback);
    }

    static void showAnchored(ViewGroup picker, boolean darkMode, boolean vietnamese, Callback callback) {
        show(ReactionControls.dialogContext(picker), picker, darkMode, vietnamese, callback);
    }

    static int accentText(int background) {
        return android.graphics.Color.luminance(background) > 0.179f ? 0xFF000000 : 0xFFFFFFFF;
    }

    private static void show(Context context, View anchor, boolean darkMode, boolean vietnamese, Callback callback) {
        if (context == null || callback == null) return;
        Activity hostActivity = resolveHostActivity(context);
        Context uiContext = hostActivity != null ? hostActivity : context;
        LinearLayout root = new LinearLayout(uiContext);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = ZaloUi.px(uiContext, 16);
        root.setPadding(pad, ZaloUi.px(uiContext, 14), pad, pad);
        AuroraTokens.AuroraPalette palette = ZaloUi.auroraPalette(uiContext, darkMode);
        GradientDrawable rootBg = new GradientDrawable();
        rootBg.setCornerRadius(ZaloUi.px(uiContext, 20));
        // Opaque Aurora surface: any see-through lets chat text bleed under the emojis (issue #252).
        rootBg.setColor(resolveDialogRootBackgroundColor(palette.cardElevated));
        rootBg.setStroke(ZaloUi.px(uiContext, 1), palette.cardBorder);
        root.setBackground(rootBg);

        // Header
        TextView titleView = new TextView(context);
        titleView.setText(vietnamese ? "✨ Thả Emoji Bất Kỳ" : "✨ Pick Any Emoji");
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(ZaloUi.primaryText(context, darkMode));
        root.addView(titleView);

        TextView subView = new TextView(context);
        subView.setText(vietnamese
            ? "Chạm để thả ngay hoặc nhập bất kỳ biểu tượng nào từ bàn phím"
            : "Tap any emoji or enter any Unicode emoji from your keyboard");
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subView.setTextColor(ZaloUi.secondaryText(darkMode));
        subView.setPadding(0, ZaloUi.px(context, 2), 0, ZaloUi.px(context, 10));
        root.addView(subView);

        // Custom input row
        LinearLayout inputRow = new LinearLayout(context);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setCornerRadius(ZaloUi.px(context, 14));
        inputBg.setColor(darkMode ? 0xFF1D2433 : 0xFFF3F6FC);
        inputBg.setStroke(ZaloUi.px(context, 1), darkMode ? 0xFF303F5C : 0xFFD4E0F5);
        inputRow.setBackground(inputBg);
        inputRow.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 4), ZaloUi.px(context, 6), ZaloUi.px(context, 4));

        EditText customInput = new EditText(context);
        customInput.setSingleLine(true);
        customInput.setBackground(null);
        customInput.setFilters(new InputFilter[] { (source, start, end, dest, dstart, dend) ->
            dest.length() - (dend - dstart) + (end - start) <= MAX_EMOJI_UTF16
                    ? null : dest.subSequence(dstart, dend) });
        customInput.setHint(vietnamese ? "Nhập emoji bất kỳ..." : "Type any emoji...");
        customInput.setTextColor(ZaloUi.primaryText(context, darkMode));
        customInput.setHintTextColor(ZaloUi.secondaryText(darkMode));
        customInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        inputRow.addView(customInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView sendBtn = new TextView(context);
        sendBtn.setText(vietnamese ? "Thả ngay" : "React");
        sendBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sendBtn.setTypeface(Typeface.DEFAULT_BOLD);
        sendBtn.setTextColor(accentText(ZaloUi.accentColor(darkMode)));
        GradientDrawable sendBg = new GradientDrawable();
        sendBg.setCornerRadius(ZaloUi.px(context, 11));
        sendBg.setColor(ZaloUi.accentColor(darkMode));
        sendBtn.setBackground(sendBg);
        sendBtn.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 8), ZaloUi.px(context, 14), ZaloUi.px(context, 8));
        inputRow.addView(sendBtn);
        root.addView(inputRow);

        // Category tab chips
        HorizontalScrollView tabScroll = new HorizontalScrollView(context);
        tabScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tabRow = new LinearLayout(context);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        tabRow.setPadding(0, ZaloUi.px(context, 10), 0, ZaloUi.px(context, 6));
        tabScroll.addView(tabRow);
        root.addView(tabScroll);

        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 280), 1f);
        scrollLp.topMargin = ZaloUi.px(context, 4);
        root.addView(scroll, scrollLp);

        // Close button
        TextView closeBtn = new TextView(context);
        closeBtn.setText(vietnamese ? "Đóng" : "Close");
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        closeBtn.setTypeface(Typeface.DEFAULT_BOLD);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setTextColor(ZaloUi.secondaryText(darkMode));
        closeBtn.setPadding(0, ZaloUi.px(context, 10), 0, ZaloUi.px(context, 2));
        root.addView(closeBtn);

        int dialogTheme = darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        AlertDialog dialog = new AlertDialog.Builder(uiContext, dialogTheme)
            .setView(root)
            .create();
        Window preWin = dialog.getWindow();
        if (preWin != null) {
            preWin.setBackgroundDrawableResource(android.R.color.transparent);
            applyLightBackdrop(preWin);
            if (hostActivity == null && anchor != null && anchor.getWindowToken() != null) {
                // A bubble can have a window token even when its context has no Activity.
                WindowManager.LayoutParams attrs = preWin.getAttributes();
                attrs.type = WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
                attrs.token = anchor.getWindowToken();
                preWin.setAttributes(attrs);
            } else if (hostActivity == null && Build.VERSION.SDK_INT >= 26 && Settings.canDrawOverlays(uiContext)) {
                preWin.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
            }
        }
        closeBtn.setOnClickListener(v -> dialog.dismiss());

        // Thanh cảm xúc có thể ẩn ngay sau khi mở bảng. Theo dõi cửa sổ chứa nó.
        View owner = anchor != null && anchor.isAttachedToWindow() ? anchor.getRootView() : null;
        Callback dispatch = chosen -> {
            if (!dialog.isShowing() || (owner != null && !owner.isAttachedToWindow())) return;
            String clean = sanitizeSingleEmoji(chosen);
            if (clean.isEmpty()) {
                Toast.makeText(context, vietnamese ? "Hãy nhập 1 emoji hợp lệ" : "Enter a valid emoji",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            String prev = ZaxorPrefs.of(context).getString(ZaxorPrefs.CUSTOM_EMOJI_RECENTS, "");
            ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.CUSTOM_EMOJI_RECENTS, prependRecent(prev, clean)).apply();
            dialog.dismiss();
            callback.onEmojiPicked(clean);
        };

        sendBtn.setOnClickListener(v -> dispatch.onEmojiPicked(
            customInput.getText() == null ? "" : customInput.getText().toString()));

        List<String> recents = parseRecents(ZaxorPrefs.of(context).getString(ZaxorPrefs.CUSTOM_EMOJI_RECENTS, ""));
        final int[] activeTab = { 0 };
        final int[] renderGeneration = { 0 };
        final List<TextView> tabChips = new ArrayList<>();

        Runnable renderGrid = () -> {
            int generation = ++renderGeneration[0];
            content.removeAllViews();
            if (activeTab[0] == ALL_TAB) {
                appendAllGroup(dialog, content, context, darkMode, vietnamese, dispatch, 0, generation, renderGeneration);
            } else {
                if (activeTab[0] == 0 && !recents.isEmpty()) {
                    addSection(content, context, darkMode, vietnamese ? "Gần đây" : "Recent", recents, dispatch);
                }
                Category cat = categoryForTab(activeTab[0]);
                addSection(content, context, darkMode, vietnamese ? cat.labelVi : cat.labelEn,
                    Arrays.asList(cat.emojis), dispatch);
            }
            scroll.scrollTo(0, 0);
            for (int idx = 0; idx < tabChips.size(); idx++) {
                styleTabChip(tabChips.get(idx), context, darkMode, idx == activeTab[0]);
            }
        };

        for (int idx = 0; idx < CATEGORIES.length + 1; idx++) {
            final int tabIdx = idx;
            TextView chip = new TextView(context);
            if (idx == ALL_TAB) {
                chip.setText(vietnamese ? "😀 Tất cả" : "😀 All");
            } else {
                Category cat = categoryForTab(idx);
                chip.setText(vietnamese ? cat.labelVi : cat.labelEn);
            }
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 6), ZaloUi.px(context, 12), ZaloUi.px(context, 6));
            chip.setOnClickListener(v -> {
                activeTab[0] = tabIdx;
                renderGrid.run();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (idx > 0) clp.leftMargin = ZaloUi.px(context, 6);
            tabRow.addView(chip, clp);
            tabChips.add(chip);
        }

        renderGrid.run();
        dialog.show();
        if (owner != null) {
            View.OnAttachStateChangeListener cleanup = new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View view) { }
                @Override public void onViewDetachedFromWindow(View view) {
                    view.removeOnAttachStateChangeListener(this);
                    if (dialog.isShowing()) dialog.dismiss();
                }
            };
            owner.addOnAttachStateChangeListener(cleanup);
            dialog.setOnDismissListener(ignored -> owner.removeOnAttachStateChangeListener(cleanup));
        }
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawableResource(android.R.color.transparent);
            // Again after show(): the dialog theme sets its own dim and blur when the window is laid out.
            applyLightBackdrop(win);
        }
    }

    /** No blur (HyperOS tints it dark, leaving the chat murky) and a light dim instead of the theme's 0.6. */
    private static void applyLightBackdrop(Window win) {
        win.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        win.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        win.setDimAmount(DIM_AMOUNT);
    }

    /** Tab 0 is Popular, then "All", then the remaining curated categories. */
    private static Category categoryForTab(int tab) {
        return CATEGORIES[tab == 0 ? 0 : tab - 1];
    }

    /**
     * Adds one Unicode group of the "All" tab, then queues the next one for the following frame,
     * so the ~1,900 emojis never block the tab switch. A newer tab render cancels the chain.
     */
    private static void appendAllGroup(AlertDialog dialog, LinearLayout content, Context context, boolean darkMode,
            boolean vietnamese, Callback onPick, int index, int generation, int[] currentGeneration) {
        if (!dialog.isShowing() || generation != currentGeneration[0]) return;
        List<EmojiCatalog.Group> groups = EmojiCatalog.groups();
        if (index >= groups.size()) return;
        EmojiCatalog.Group group = groups.get(index);
        List<String> shown = renderable(group.emojis);
        if (!shown.isEmpty()) {
            addSection(content, context, darkMode, vietnamese ? group.labelVi : group.labelEn, shown, onPick);
        }
        content.post(() -> appendAllGroup(dialog, content, context, darkMode, vietnamese, onPick,
            index + 1, generation, currentGeneration));
    }

    /** Drops emojis this device's fonts cannot draw as one glyph (newer Unicode on older Android). */
    private static List<String> renderable(String[] emojis) {
        Paint paint = new Paint();
        // If even a 2010 emoji reports no glyph, the check itself is unusable here: keep everything.
        if (!paint.hasGlyph("😀")) return Arrays.asList(emojis);
        List<String> out = new ArrayList<>(emojis.length);
        for (String emoji : emojis) {
            if (paint.hasGlyph(emoji)) out.add(emoji);
        }
        return out;
    }

    private static void styleTabChip(TextView chip, Context context, boolean darkMode, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 14));
        if (active) {
            bg.setColor(ZaloUi.accentColor(darkMode));
            chip.setTextColor(accentText(ZaloUi.accentColor(darkMode)));
        } else {
            bg.setColor(darkMode ? 0xFF1F2737 : 0xFFEEF3FA);
            chip.setTextColor(ZaloUi.secondaryText(darkMode));
        }
        chip.setBackground(bg);
    }

    static void addSection(LinearLayout parent, Context context, boolean darkMode,
            String title, List<String> emojis, Callback onPick) {
        TextView hdr = new TextView(context);
        hdr.setText(title);
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setTextColor(ZaloUi.secondaryText(darkMode));
        hdr.setPadding(ZaloUi.px(context, 4), ZaloUi.px(context, 8), 0, ZaloUi.px(context, 6));
        parent.addView(hdr);

        int cellSize = ZaloUi.px(context, 46);
        ViewGroup grid = new ViewGroup(context) {
            private int columns;
            private int edge(int column, int available) {
                return column * available / columns;
            }

            @Override protected void onMeasure(int widthSpec, int heightSpec) {
                int available = resolveSize(GRID_COLUMNS * cellSize, widthSpec);
                columns = Math.max(1, Math.min(GRID_COLUMNS, available / cellSize));
                int rows = (getChildCount() + columns - 1) / columns;
                int h = MeasureSpec.makeMeasureSpec(cellSize, MeasureSpec.EXACTLY);
                for (int i = 0; i < getChildCount(); i++) {
                    int column = i % columns;
                    int width = edge(column + 1, available) - edge(column, available);
                    getChildAt(i).measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), h);
                }
                setMeasuredDimension(available, resolveSize(rows * cellSize, heightSpec));
            }

            @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
                for (int i = 0; i < getChildCount(); i++) {
                    int width = getChildAt(i).getMeasuredWidth();
                    int x = edge(i % columns, getWidth());
                    if (rtl) x = getWidth() - width - x;
                    int y = (i / columns) * cellSize;
                    getChildAt(i).layout(x, y, x + width, y + cellSize);
                }
            }
        };
        for (String emoji : emojis) {
            TextView cell = new TextView(context);
            cell.setText(emoji);
            cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 23);
            // Opaque colour: colour emojis inherit the text alpha, and the theme default (~70%) faded them.
            cell.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF000000);
            cell.setGravity(Gravity.CENTER);
            cell.setOnClickListener(v -> onPick.onEmojiPicked(emoji));
            grid.addView(cell, cellSize, cellSize);
        }
        parent.addView(grid, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }
}
