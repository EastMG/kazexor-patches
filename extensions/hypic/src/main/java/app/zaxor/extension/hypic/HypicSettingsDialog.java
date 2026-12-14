/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/hypic/src/main/java/app/zaxor/extension/hypic/HypicSettingsDialog.java

package app.zaxor.extension.hypic;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

public final class HypicSettingsDialog {

    private HypicSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = HypicSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism với công tắc trực tiếp & lọc isApplied tuyệt đối",
                        "10 bản vá Clean-Room cho Hypic 10.4.0 (Mở khóa Pro cục bộ, Ẩn quảng bá/Paywall, Gỡ popup cài lại, GmsCore)",
                        "Kho phòng Lab ẩn (Dev Debug, Model Lab, Export Format/JPEG Slider, B/C Switch, Clipboard, Haptics)",
                        "Nền đen thuần OLED, 120Hz, Khóa sinh trắc học & hỗ trợ cài song song Hypic X0R"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Control Hub with live toggles & strict isApplied gating",
                        "10 Clean-Room modular patches for Hypic 10.4.0 (Pro Unlocker, Promo/Paywall Suppressor, Reinstall Guard, GmsCore)",
                        "Built-in Hidden Labs launcher (Dev Debug, Model Lab, Export Format & JPEG Quality, B/C Switch, Clipboard, Haptics)",
                        "OLED Pure Black, Bedtime Dimmer, 120Hz, Biometric App Lock & Side-by-Side Clone coexistence"
                };
        return new AuroraTokens.BrandSpec(
                "Hypic X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFFFF2D87,
                0xFF8B5CF6,
                0xFF06B6D4,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        HypicSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = HypicSettings.isVietnamese();

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, AuroraI18n.getActiveLanguageMode());
        dialog.setContentView(host);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 16);
        content.setPadding(pad, pad, pad, pad * 2);
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        host.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        int appliedCount = HypicSettings.getAppliedCount();
        int activeCount = 0;
        for (HypicPatchFeature f : HypicPatchFeature.values()) {
            if (HypicSettings.isActive(f)) activeCount++;
        }

        View hero = AuroraHubChrome.buildHeroDashboard(
                activity, brand, cfg, p,
                activeCount, appliedCount, vi,
                () -> {
                    dialog.dismiss();
                    show(activity, onDismiss);
                },
                dialog::dismiss
        );
        content.addView(hero);

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Chế độ An toàn (Tạm dừng mọi bản vá)" : "Safe Mode (Pause all tweaks)",
                vi ? "Tạm tắt nhanh mọi bản vá trừ Khóa ứng dụng sinh trắc học." : "Temporarily pauses all tweaks except Biometric App Lock.",
                HypicSettings.isSafeMode(),
                (sw, checked) -> {
                    HypicSettings.setSafeMode(checked);
                    HypicRuntime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub bất cứ lúc nào." : "Shows a compact corner X0R pill for one-tap Hub access.",
                HypicSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    HypicSettings.setFloatingPillEnabled(checked);
                    HypicRuntime.syncFloatingPill(activity);
                }));

        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                vi ? "Phòng Lab & Cài đặt Ẩn Hypic" : "Hidden Hypic Labs & Deep Settings"));

        addHiddenLabButton(activity, content, p, vi,
                vi ? "🎛️ Định dạng & Thanh trượt chất lượng JPEG" : "🎛️ Export Format & JPEG Quality Slider",
                "com.xt.retouch.settings.export.ExportFormatSettingsActivity");
        addHiddenLabButton(activity, content, p, vi,
                vi ? "🛠️ Menu Dev Debug Tổng (ByteDance)" : "🛠️ Hypic Internal Dev Debug Menu",
                "com.xt.retouch.debug.DevDebugActivity");
        addHiddenLabButton(activity, content, p, vi,
                vi ? "🧠 Phòng Lab Model AI Cục Bộ" : "🧠 Local AI & Beauty Model Lab",
                "com.xt.retouch.debug.DevModelActivity");
        addHiddenLabButton(activity, content, p, vi,
                vi ? "🧩 Trình Debug Template JSON" : "🧩 Template Config Debugger",
                "com.xt.retouch.debug.TemplateDebugActivity");
        addHiddenLabButton(activity, content, p, vi,
                vi ? "🧪 Phòng Lab Lynx Debug" : "🧪 Hypic Lynx Debug Lab",
                "com.lm.components.lynx.debug.DebugToolActivity");
        addHiddenLabButton(activity, content, p, vi,
                vi ? "🌐 Debug Cache Web/Lynx Offline" : "🌐 Web/Lynx Offline Cache Debugger",
                "com.xt.retouch.debug.web.WebOfflineDebugActivity");
        addHiddenLabButton(activity, content, p, vi,
                vi ? "🔀 Công tắc B/C Nội bộ" : "🔀 Internal B/C Feature Switch",
                "com.xt.retouch.settings.bcswitch.BCSwitchActivity");
        addHiddenLabButton(activity, content, p, vi,
                vi ? "📋 Cài đặt Quyền đọc Clipboard" : "📋 Clipboard Privacy Settings",
                "com.xt.retouch.settings.clipboard.ClipboardSettingsActivity");
        addHiddenLabButton(activity, content, p, vi,
                vi ? "📳 Cài đặt Rung Phản Hồi (Haptics)" : "📳 Editor Haptic Feedback Settings",
                "com.xt.retouch.settings.haptic.HapticFeedbackPreferenceActivity");

        for (HypicPatchFeature.Section sec : HypicPatchFeature.Section.values()) {
            List<HypicPatchFeature> secFeatures = new ArrayList<>();
            for (HypicPatchFeature f : HypicPatchFeature.values()) {
                if (f.section == sec && f != HypicPatchFeature.SETTINGS_HUB && HypicSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, vi ? sec.vi : sec.en);
            content.addView(header);
            for (final HypicPatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        HypicSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            HypicSettings.setFeatureEnabled(f, checked);
                            HypicRuntime.applyPolicies(activity);
                            Toast.makeText(activity,
                                    f.title(vi) + (checked ? (vi ? ": BẬT" : ": ON") : (vi ? ": TẮT" : ": OFF")),
                                    Toast.LENGTH_SHORT).show();
                        }));
            }
        }

        if (onDismiss != null) {
            dialog.setOnDismissListener(d -> onDismiss.run());
        }
        dialog.show();
    }

    private static void addHiddenLabButton(
            final Activity activity,
            LinearLayout content,
            AuroraTokens.AuroraPalette p,
            final boolean vi,
            String label,
            final String targetClassName
    ) {
        content.addView(AuroraComponents.makeButton(activity, p, label, 1, v -> {
            try {
                Intent i = new Intent();
                i.setClassName(activity.getPackageName(), targetClassName);
                activity.startActivity(i);
            } catch (Throwable ignored) {
                Toast.makeText(
                        activity,
                        vi ? "Màn hình ẩn bị hạn chế trên bản build này" : "Hidden screen restricted on this build",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }));
    }
}
