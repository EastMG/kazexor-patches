/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketStudioSheets.java
// Java / Android API 26+ / interactive tuning studios (Camera/Media, Flag Lab, Caption Packs, Profile Import)

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.InputType;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public final class LocketStudioSheets {

    private static final String[] CAPTION_PRESETS_VI = {
            "Chilling nhẹ cuối ngày ✨",
            "Góc quen quen, tâm trạng mới 🌙",
            "Đi trốn deadline một xíu ☕",
            "Hôm nay trời đẹp quá trời 🌤️",
            "Đang nghe nhạc cực chill 🎧",
            "Lưu lại khoảnh khắc này 📸"
    };

    private static final String[] CAPTION_PRESETS_EN = {
            "Golden hour check-in ✨",
            "Late night vibes 🌙",
            "Coffee break mode ☕",
            "Captured on 35mm feel 📸",
            "Currently vibing 🎧",
            "Small moment, big memory 🌤️"
    };

    private LocketStudioSheets() {}

    private static AlertDialog showDialog(AlertDialog.Builder builder) {
        AlertDialog dialog = builder.create();
        if (LocketSettings.isActive(LocketPatchFeature.RECENTS_PUSH)) {
            dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
        dialog.show();
        return dialog;
    }

    public static void showProTuningDialog(final Activity activity, final Runnable onSaved) {
        if (activity == null || activity.isFinishing() || !LocketSettings.hasProTuning()) return;
        final boolean vi = LocketSettings.isVietnamese();

        ScrollView scroll = new ScrollView(activity);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);
        scroll.addView(box);

        final EditText jpegIn = !LocketSettings.isApplied(LocketPatchFeature.HQ_MEDIA) ? null
                : addField(activity, box,
                vi ? "Chất lượng JPEG (75–100%)" : "JPEG Upload Quality (75–100%)",
                String.valueOf(LocketSettings.getJpegQualityPct()),
                InputType.TYPE_CLASS_NUMBER);
        final EditText fontIn = !LocketSettings.isApplied(LocketPatchFeature.CUSTOM_FONT) ? null
                : addField(activity, box,
                vi ? "Tỷ lệ cỡ chữ (80–140%)" : "Font Scale (80–140%)",
                String.valueOf(LocketSettings.getFontScalePct()),
                InputType.TYPE_CLASS_NUMBER);
        final EditText hzIn = !LocketSettings.isApplied(LocketPatchFeature.REFRESH_AWAKE) ? null
                : addField(activity, box,
                vi ? "Tần số quét ưu tiên (60/90/120 Hz)" : "Preferred Refresh Rate (60/90/120 Hz)",
                String.valueOf(LocketSettings.getPreferredRefreshHz()),
                InputType.TYPE_CLASS_NUMBER);
        final EditText dndIn = !LocketSettings.isApplied(LocketPatchFeature.FRIEND_DND) ? null
                : addField(activity, box,
                vi ? "Giờ im lặng DND (vd: 23-7)" : "Quiet DND Hours (e.g. 23-7)",
                LocketSettings.getDndStartHour() + "-" + LocketSettings.getDndEndHour(),
                InputType.TYPE_CLASS_TEXT);

        AlertDialog dialog = showDialog(new AlertDialog.Builder(activity)
                .setTitle(vi ? "Tinh chỉnh Chuyên sâu Locket" : "Locket Pro Tuning Studio")
                .setView(scroll)
                .setPositiveButton(vi ? "Lưu" : "Save", null)
                .setNegativeButton(vi ? "Hủy" : "Cancel", null));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int jpeg = readNumber(jpegIn);
            int font = readNumber(fontIn);
            int hz = readNumber(hzIn);
            if (jpegIn != null && (jpeg < 75 || jpeg > 100)) {
                showError(jpegIn, vi ? "Nhập từ 75 đến 100" : "Enter 75 to 100");
                return;
            }
            if (fontIn != null && (font < 80 || font > 140)) {
                showError(fontIn, vi ? "Nhập từ 80 đến 140" : "Enter 80 to 140");
                return;
            }
            if (hzIn != null && hz != 60 && hz != 90 && hz != 120) {
                showError(hzIn, vi ? "Nhập 60, 90 hoặc 120" : "Enter 60, 90 or 120");
                return;
            }
            if (dndIn != null) {
                String[] parts = dndIn.getText().toString().trim().split("-", -1);
                int start = parts.length == 2 ? parseIntSafe(parts[0], -1) : -1;
                int end = parts.length == 2 ? parseIntSafe(parts[1], -1) : -1;
                if (start < 0 || start > 23 || end < 0 || end > 23) {
                    showError(dndIn, vi ? "Nhập hai giờ từ 0 đến 23, ví dụ 23-7"
                            : "Enter two hours from 0 to 23, e.g. 23-7");
                    return;
                }
                LocketSettings.setDndWindow(start, end);
            }
            if (jpegIn != null) LocketSettings.setJpegQualityPct(jpeg);
            if (fontIn != null) LocketSettings.setFontScalePct(font);
            if (hzIn != null) LocketSettings.setPreferredRefreshHz(hz);
            dialog.dismiss();
            LocketRuntime.applyWindowPreferences(activity);
            Toast.makeText(activity, vi ? "Đã lưu cấu hình tinh chỉnh!" : "Saved Pro Tuning settings!",
                    Toast.LENGTH_SHORT).show();
            if (onSaved != null) onSaved.run();
        });
    }

    private static int readNumber(EditText field) {
        return field == null ? -1 : parseIntSafe(field.getText().toString(), -1);
    }

    private static void showError(EditText field, String message) {
        field.requestFocus();
        field.setError(message);
    }

    static void editReactions(Activity activity, Runnable refresh) {
        boolean vi = LocketSettings.isVietnamese();
        EditText input = new EditText(activity);
        input.setText(LocketSettings.getQuickReactions());
        AlertDialog dialog = showDialog(new AlertDialog.Builder(activity)
                .setTitle(vi ? "Biểu cảm nhanh" : "Quick reactions")
                .setMessage(vi ? "Nhập tối đa 8 emoji, cách nhau bằng dấu phẩy." : "Enter up to 8 emoji separated by commas.")
                .setView(input).setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(vi ? "Lưu" : "Save", null));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String value = input.getText().toString();
            if (!LocketSettings.validReactions(value)) {
                input.setError(vi ? "Kiểm tra emoji trống, trùng hoặc không hợp lệ." : "Check for missing, duplicate or invalid emoji.");
                return;
            }
            LocketSettings.setQuickReactions(value);
            dialog.dismiss();
            refresh.run();
        });
    }

    public static void showFlagLabDialog(final Activity activity) {
        showFlagLabDialog(activity, null);
    }

    static void showFlagLabDialog(Activity activity, Runnable onChange) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || !LocketSettings.isApplied(LocketPatchFeature.FLAG_LAB)) return;
        boolean vi = LocketSettings.isVietnamese();
        Map<String, String> existing = LocketSettings.getRemoteFlagOverrides();
        LocketSettings.UiFlag[] flags = LocketSettings.UiFlag.values();
        String[] rows = new String[flags.length];
        for (int i = 0; i < flags.length; i++) {
            LocketSettings.UiFlag flag = flags[i];
            rows[i] = (vi ? flag.vi : flag.en) + " · "
                    + flagChoices(flag, vi)[flagIndex(existing.get(flag.key))];
        }
        showDialog(new AlertDialog.Builder(activity)
                .setTitle(vi ? "Cờ giao diện Locket" : "Locket display flags")
                .setItems(rows, (dialog, index) -> showFlagChoice(activity, flags[index], onChange))
                .setNegativeButton(vi ? "Đóng" : "Close", null));
    }

    private static int flagIndex(String value) {
        return "true".equals(value) ? 1 : "false".equals(value) ? 2 : 0;
    }

    private static String[] flagChoices(LocketSettings.UiFlag flag, boolean vi) {
        boolean separate = flag.separateSwitch != null && LocketSettings.isApplied(flag.separateSwitch);
        return vi ? new String[]{separate ? "Theo công tắc riêng" : "Theo ứng dụng", "Bật", "Tắt"}
                : new String[]{separate ? "Use separate switch" : "App default", "On", "Off"};
    }

    static void showFlagChoice(Activity activity, LocketSettings.UiFlag flag, Runnable onChange) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || !LocketSettings.isApplied(LocketPatchFeature.FLAG_LAB)) return;
        boolean vi = LocketSettings.isVietnamese();
        int selected = flagIndex(LocketSettings.getRemoteFlagOverrides().get(flag.key));
        showDialog(new AlertDialog.Builder(activity)
                .setTitle(vi ? flag.vi : flag.en)
                .setSingleChoiceItems(flagChoices(flag, vi), selected, (choice, which) -> {
                    LocketSettings.setRemoteFlagOverride(flag.key,
                            which == 0 ? null : Boolean.toString(which == 1));
                    choice.dismiss();
                    if (onChange != null) onChange.run();
                    Toast.makeText(activity, vi
                            ? "Có hiệu lực khi bật Flag Lab và Locket đọc lại cấu hình."
                            : "Takes effect when Flag Lab is on and Locket reloads settings.",
                            Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(android.R.string.cancel, null));
    }

    static String[] captionItems(boolean vi, String now) {
        boolean stamp = LocketSettings.isActive(LocketPatchFeature.TIMESTAMPS_COPY);
        boolean captions = LocketSettings.isActive(LocketPatchFeature.CAPTION_PACKS);
        String[] base = vi ? CAPTION_PRESETS_VI : CAPTION_PRESETS_EN;
        int offset = stamp ? 1 : 0;
        String[] items = new String[offset + (captions ? base.length : 0)];
        if (stamp) items[0] = "◷ " + now;
        if (captions) System.arraycopy(base, 0, items, offset, base.length);
        return items;
    }

    public static void showCaptionPacksDialog(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = LocketSettings.isVietnamese();
        String now = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        final String[] items = captionItems(vi, now);
        if (items.length == 0) return;

        showDialog(new AlertDialog.Builder(activity)
                .setTitle(vi ? "Kho Chú thích & Giờ chính xác" : "Caption Packs & Exact Timestamp")
                .setItems(items, (d, which) -> {
                    try {
                        ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("locket_caption", items[which]));
                            Toast.makeText(activity,
                                    vi ? ("Đã sao chép: " + items[which]) : ("Copied: " + items[which]),
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (Throwable ignored) {
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null));
    }

    public static void showImportProfileDialog(final Activity activity, final Runnable onImported) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = LocketSettings.isVietnamese();
        final EditText input = new EditText(activity);
        input.setHint(vi ? "Dán JSON .kxprof tại đây..." : "Paste .kxprof JSON here...");
        input.setMinLines(4);

        AlertDialog dialog = showDialog(new AlertDialog.Builder(activity)
                .setTitle(vi ? "Nhập cấu hình .kxprof" : "Import .kxprof Profile")
                .setView(input)
                .setPositiveButton(vi ? "Nhập" : "Import", null)
                .setNegativeButton(vi ? "Hủy" : "Cancel", null));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (!LocketSettings.importProfileJson(input.getText().toString())) {
                showError(input, vi ? "Cấu hình không hợp lệ hoặc không có mục áp dụng được."
                        : "Invalid profile or no applicable settings.");
                return;
            }
            dialog.dismiss();
            LocketRuntime.applyWindowPreferences(activity);
            LocketViewfinderOverlay.syncForActivity(activity);
            LocketRuntime.syncFloatingPill(activity);
            if (onImported != null) onImported.run();
            Toast.makeText(activity, vi ? "Đã nhập cấu hình thành công!" : "Imported profile successfully!",
                    Toast.LENGTH_SHORT).show();
        });
    }

    private static EditText addField(Context ctx, LinearLayout parent, String label, String initial, int inputType) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextSize(12.5f);
        parent.addView(tv);

        EditText et = new EditText(ctx);
        et.setText(initial);
        et.setInputType(inputType);
        parent.addView(et);
        return et;
    }

    private static int parseIntSafe(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (Throwable ignored) {
            return fallback;
        }
    }
}
