/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteSettingsDialog.java
// Java / Android API 26+ / Full Aurora X0R v6.0 Control Hub for Facebook Lite (strict isApplied gating)

package app.zaxor.extension.fblite;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;
import java.util.Map;

import app.zaxor.aurora.AuroraGeometry;
import app.zaxor.aurora.AuroraHookHealth;
import app.zaxor.aurora.AuroraTextSafety;

public final class FbLiteSettingsDialog {

    private static final int FB_BLUE = 0xFF1877F2;
    private static final int FB_CYAN = 0xFF00C6FF;

    private FbLiteSettingsDialog() {}

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = FbLiteSettings.isVietnamese();
        final float dp = activity.getResources().getDisplayMetrics().density;

        final Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(0xFF060911));
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            win.setStatusBarColor(0xFF060911);
            win.setNavigationBarColor(0xFF060911);
        }

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF070E1C, 0xFF060911, 0xFF000000}
        ));

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int padH = Math.round(16 * dp);
        int padV = Math.round(16 * dp);
        AuroraGeometry.applySafeAreaInsets(root, padH, padV, padH, Math.round(24 * dp));
        scroll.addView(root);

        // Top Header Bar
        LinearLayout topBar = new LinearLayout(activity);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(0, 0, 0, Math.round(12 * dp));

        topBar.addView(makePill(activity, "X0R", FB_BLUE, Color.WHITE, dp));

        TextView headerTitle = new TextView(activity);
        headerTitle.setText("Facebook Lite X0R • Aurora v6.0");
        headerTitle.setTextColor(0xFFF8FAFC);
        headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        headerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        AuroraTextSafety.configureTitle(headerTitle, 2);
        LinearLayout.LayoutParams hLp = AuroraTextSafety.createWeightedTextColumnParams(activity, 8);
        hLp.setMarginStart(Math.round(10 * dp));
        topBar.addView(headerTitle, hLp);

        TextView closeBtn = makePill(activity, vi ? "Đóng" : "Close", 0xFF1E293B, 0xFFE2E8F0, dp);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        topBar.addView(closeBtn);
        root.addView(topBar);

        // Summary Banner
        TextView stats = new TextView(activity);
        stats.setText((vi ? "Đang bật: " : "Active: ")
                + FbLiteSettings.activeCount() + "/" + FbLiteSettings.appliedCount()
                + " • v" + BuildConfig.BUNDLE_VERSION
                + " • Hook hits: " + AuroraHookHealth.totalHookHits());
        stats.setTextColor(0xFF94A3B8);
        stats.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        stats.setPadding(0, 0, 0, Math.round(10 * dp));
        root.addView(stats);

        // Search box
        final EditText search = new EditText(activity);
        search.setHint(vi ? "Tìm tính năng..." : "Search features...");
        search.setTextColor(0xFFF8FAFC);
        search.setHintTextColor(0xFF64748B);
        search.setSingleLine(true);
        search.setPadding(Math.round(14 * dp), Math.round(10 * dp), Math.round(14 * dp), Math.round(10 * dp));
        search.setBackground(makeCardBg(0xFF0F172A, 0xFF1E293B, dp));
        root.addView(search);

        // Core Controls Card: Master Pause + Opt-in Floating Pill (Default OFF) + Quick Actions
        LinearLayout coreCard = makeCard(activity, dp);
        coreCard.addView(makeSwitchRow(
                activity,
                vi ? "Tạm dừng toàn bộ (Safe Mode)" : "Master Safe Mode Pause",
                vi ? "Tắt tạm thời mọi hook mà không mất cấu hình." : "Temporarily pause all hooks without losing settings.",
                FbLiteSettings.isMasterPaused(),
                checked -> FbLiteSettings.setMasterPaused(checked),
                dp
        ));
        coreCard.addView(makeSwitchRow(
                activity,
                vi ? "Nút nổi X0R (Mặc định TẮT)" : "Floating X0R Quick Pill (Default OFF)",
                vi ? "Bật nút nổi để mở nhanh Aurora Hub trên màn hình chính." : "Opt-in floating pill to open Aurora Hub quickly.",
                FbLiteSettings.isFloatingPillEnabled(),
                checked -> {
                    FbLiteSettings.setFloatingPillEnabled(checked);
                    FbLiteRuntime.syncFloatingPill(activity);
                },
                dp
        ));

        // Quick Action Row
        LinearLayout actionRow = new LinearLayout(activity);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setPadding(0, Math.round(8 * dp), 0, 0);

        TextView exportBtn = makePill(activity, vi ? "Sao lưu JSON" : "Export Profile", 0xFF1E293B, 0xFFE2E8F0, dp);
        exportBtn.setOnClickListener(v -> copyToClipboard(activity, "Facebook Lite X0R Profile", FbLiteSettings.exportProfileJson(),
                vi ? "Đã sao chép cấu hình .kxprof!" : "Profile JSON copied to clipboard!"));
        actionRow.addView(exportBtn);

        if (FbLiteSettings.isApplied(FbLitePatchFeature.COLDSTART_DEV_LAB)) {
            TextView labBtn = makePill(activity, vi ? "Cờ Cold-Start" : "Cold-Start Lab", FB_BLUE, Color.WHITE, dp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginStart(Math.round(8 * dp));
            labBtn.setOnClickListener(v -> showColdStartLab(activity, vi));
            actionRow.addView(labBtn, lp);
        }

        if (FbLiteSettings.isApplied(FbLitePatchFeature.BIOMETRIC_APP_LOCK)) {
            TextView pinBtn = makePill(activity, vi ? "Đặt mã PIN" : "Set PIN", 0xFF1E293B, 0xFF38BDF8, dp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginStart(Math.round(8 * dp));
            pinBtn.setOnClickListener(v -> showPinSetup(activity, vi));
            actionRow.addView(pinBtn, lp);
        }

        if (FbLiteSettings.isApplied(FbLitePatchFeature.AUTO_CACHE_CLEANER)) {
            TextView cacheBtn = makePill(activity, vi ? "Dọn Cache" : "Clean Cache", 0xFF1E293B, 0xFF34D399, dp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginStart(Math.round(8 * dp));
            cacheBtn.setOnClickListener(v -> {
                long freed = FbLiteSurfaceEngine.cleanCacheIfNeeded(activity, true);
                long kb = Math.max(0L, freed / 1024L);
                Toast.makeText(activity,
                        vi ? ("Đã dọn " + kb + " KB bộ nhớ đệm!") : ("Cleared " + kb + " KB of cache!"),
                        Toast.LENGTH_SHORT).show();
            });
            actionRow.addView(cacheBtn, lp);
        }

        if (FbLiteSettings.isApplied(FbLitePatchFeature.RECALLED_MESSAGE_VAULT)) {
            TextView vaultBtn = makePill(activity, vi ? "Kho Tin" : "Msg Vault", 0xFF1E293B, 0xFFF59E0B, dp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginStart(Math.round(8 * dp));
            vaultBtn.setOnClickListener(v -> FbLiteApexVaultAndGuardEngine.showVaultDialog(activity));
            actionRow.addView(vaultBtn, lp);
        }

        coreCard.addView(actionRow);
        root.addView(coreCard);

        // Feature list container (strictly isApplied-gated!)
        final LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(listContainer);

        final Runnable renderFeatures = () -> {
            listContainer.removeAllViews();
            String q = search.getText() != null ? search.getText().toString().trim().toLowerCase(Locale.ROOT) : "";
            for (FbLitePatchFeature.Section section : FbLitePatchFeature.Section.values()) {
                LinearLayout sectionCard = makeCard(activity, dp);
                TextView secTitle = new TextView(activity);
                secTitle.setText(vi ? section.titleVi : section.titleEn);
                secTitle.setTextColor(FB_CYAN);
                secTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                secTitle.setTypeface(Typeface.DEFAULT_BOLD);
                secTitle.setPadding(0, 0, 0, Math.round(6 * dp));
                sectionCard.addView(secTitle);

                int added = 0;
                for (final FbLitePatchFeature feat : FbLitePatchFeature.values()) {
                    if (feat.section != section) continue;
                    if (!FbLiteSettings.isApplied(feat)) continue; // Zero Dead Hub Controls invariant
                    if (feat == FbLitePatchFeature.SETTINGS_HUB) continue;

                    String title = vi ? feat.titleVi : feat.titleEn;
                    String desc = vi ? feat.descVi : feat.descEn;
                    if (!q.isEmpty() && !title.toLowerCase(Locale.ROOT).contains(q)
                            && !desc.toLowerCase(Locale.ROOT).contains(q)
                            && !feat.id.toLowerCase(Locale.ROOT).contains(q)) {
                        continue;
                    }
                    sectionCard.addView(makeSwitchRow(
                            activity,
                            title,
                            desc,
                            FbLiteSettings.isFeatureEnabled(feat),
                            checked -> FbLiteSettings.setFeatureEnabled(feat, checked),
                            dp
                    ));
                    added++;
                }
                if (added > 0) {
                    listContainer.addView(sectionCard);
                }
            }
        };

        renderFeatures.run();
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { renderFeatures.run(); }
        });

        dialog.setContentView(scroll);
        dialog.setOnDismissListener(d -> {
            if (onDismiss != null) onDismiss.run();
        });
        dialog.show();
    }

    private static void showColdStartLab(Activity activity, boolean vi) {
        try {
            SharedPreferences sp = activity.getSharedPreferences("primary_dex_features", Context.MODE_PRIVATE);
            Map<String, ?> all = sp.getAll();
            StringBuilder sb = new StringBuilder();
            sb.append(vi ? "Tổng số cờ primary_dex_features: " : "Total primary_dex_features flags: ")
                    .append(all.size()).append("\n\n");
            for (Map.Entry<String, ?> e : all.entrySet()) {
                sb.append("• ").append(e.getKey()).append(" = ").append(e.getValue()).append("\n");
            }
            if (all.isEmpty()) {
                sb.append(vi ? "(Chưa có cờ khởi động nào được ghi)" : "(No cold-start flags persisted yet)");
            }
            new AlertDialog.Builder(activity)
                    .setTitle(vi ? "Phòng thí nghiệm Cold-Start" : "Cold-Start Developer Lab")
                    .setMessage(sb.toString())
                    .setPositiveButton("OK", null)
                    .show();
        } catch (Throwable ignored) {
        }
    }

    private static void showPinSetup(Activity activity, boolean vi) {
        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint(vi ? "Để trống để xóa PIN" : "Leave empty to clear PIN");
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Thiết lập mã PIN" : "Configure App Lock PIN")
                .setView(input)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    String val = input.getText() != null ? input.getText().toString().trim() : "";
                    FbLiteSettings.setLockPin(val);
                    Toast.makeText(activity,
                            val.isEmpty() ? (vi ? "Đã xóa mã PIN" : "PIN cleared") : (vi ? "Đã lưu mã PIN" : "PIN saved"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    private static void copyToClipboard(Context ctx, String label, String text, String toast) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label, text));
                Toast.makeText(ctx, toast, Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
        }
    }

    private static LinearLayout makeCard(Context ctx, float dp) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        int p = Math.round(14 * dp);
        card.setPadding(p, p, p, p);
        card.setBackground(makeCardBg(0xFF0B1220, 0xFF1E293B, dp));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Math.round(12 * dp);
        card.setLayoutParams(lp);
        return card;
    }

    private static GradientDrawable makeCardBg(int fill, int stroke, float dp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fill);
        bg.setCornerRadius(16 * dp);
        bg.setStroke(Math.max(1, Math.round(1 * dp)), stroke);
        return bg;
    }

    private static TextView makePill(Context ctx, String text, int bgColor, int textColor, float dp) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(Math.round(12 * dp), Math.round(6 * dp), Math.round(12 * dp), Math.round(6 * dp));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(14 * dp);
        tv.setBackground(bg);
        return tv;
    }

    private static View makeSwitchRow(
            Context ctx,
            String title,
            String subtitle,
            boolean checked,
            final OnToggle listener,
            float dp
    ) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, Math.round(8 * dp), 0, Math.round(8 * dp));

        LinearLayout textCol = new LinearLayout(ctx);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        colLp.setMarginEnd(Math.round(10 * dp));

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(0xFFF1F5F9);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(t);

        TextView sub = new TextView(ctx);
        sub.setText(subtitle);
        sub.setTextColor(0xFF94A3B8);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        textCol.addView(sub);

        row.addView(textCol, colLp);

        Switch sw = new Switch(ctx);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener((btn, isChecked) -> {
            if (listener != null) listener.onChanged(isChecked);
        });
        row.addView(sw);
        return row;
    }

    private interface OnToggle {
        void onChanged(boolean checked);
    }
}
