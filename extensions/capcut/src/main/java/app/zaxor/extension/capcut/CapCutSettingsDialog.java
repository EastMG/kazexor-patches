/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutSettingsDialog.java
// Java / Android API 26+ / Aurora v6.0 Control Hub for CapCut X0R (strict isApplied gating)

package app.zaxor.extension.capcut;

import android.app.Activity;
import android.app.AlertDialog;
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

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

public final class CapCutSettingsDialog {

    private static final int CC_CYAN = 0xFF00C2FF;
    private static final int CC_VIOLET = 0xFF7C3AED;
    private static final int CC_PINK = 0xFFEC4899;

    private CapCutSettingsDialog() {}

    static AuroraTokens.BrandSpec brandSpec(Context context) {
        boolean vi = CapCutSettings.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(context);
        String[] changelog = vi
                ? new String[]{
                        "Giao diện Aurora v6.0 Glassmorphism cho CapCut 20.6.0 với kiểm soát isApplied nghiêm ngặt",
                        "Tự tắt đoạn kết mặc định (Epilogue), chặn Splash Ad & HubAd nội bộ, làm sạch link chia sẻ",
                        "Khung căn an toàn đa nền tảng (TikTok/Reels 4:5/Shorts/SMPTE), Timeline 120Hz & Bảo vệ nhiệt 4K",
                        "Sao lưu bản nháp .ZIP cục bộ, Khóa sinh trắc học & Cài song song CapCut X0R không cần Root"
                }
                : new String[]{
                        "Aurora v6.0 Glassmorphism Hub for CapCut 20.6.0 with strict isApplied gating",
                        "Free-Tier Default Ending Epilogue Auto-Off, Hot-Start Splash & HubAd Blocker, Share Link Sanitizer",
                        "Multi-Platform NLE Safe-Zone Studio (TikTok/Reels 4:5/Shorts/SMPTE), 120Hz & Scoped 4K Thermal Guard",
                        "Local Draft .ZIP Snapshot Archiver, Biometric Vault Lock & Side-by-Side Clone (100% non-root)"
                };
        return new AuroraTokens.BrandSpec(
                "CapCut X0R",
                vi ? "Trung tâm điều khiển Aurora v6.0" : "Aurora v6.0 Control Hub",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                CC_CYAN,
                CC_VIOLET,
                CC_PINK,
                "https://github.com/k4z3x0r/kazexor-patches",
                changelog
        );
    }

    public static void show(Activity activity) {
        show(activity, null);
    }

    public static void show(final Activity activity, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        CapCutSettings.init(activity);

        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = CapCutSettings.isVietnamese();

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

        int appliedCount = CapCutSettings.getAppliedCount();
        int activeCount = 0;
        for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
            if (CapCutSettings.isActive(f)) activeCount++;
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
                vi ? "Tạm tắt nhanh mọi bản vá trừ Khóa dự án sinh trắc học." : "Temporarily pauses all tweaks except Biometric Project Vault Lock.",
                CapCutSettings.isSafeMode(),
                (sw, checked) -> {
                    CapCutSettings.setSafeMode(checked);
                    CapCutRuntime.applyPolicies(activity);
                }));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                vi ? "Nút nổi nhanh X0R (Mặc định TẮT)" : "Floating X0R quick-access pill (Default OFF)",
                vi ? "Hiển thị nút X0R nhỏ góc trên phải để mở nhanh Hub trong phòng dựng." : "Shows a compact corner X0R pill for one-tap Hub access inside the editor.",
                CapCutSettings.isFloatingPillEnabled(),
                (sw, checked) -> {
                    CapCutSettings.setFloatingPillEnabled(checked);
                    CapCutRuntime.syncFloatingPill(activity);
                }));

        if (CapCutSettings.isApplied(CapCutPatchFeature.SAFE_ZONE_OVERLAY)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "📐 Chọn khung Safe-Zone (" + formatSafeZoneLabel(CapCutSettings.getSafeZonePreset(), true) + ")"
                            : "📐 Select Safe-Zone Preset (" + formatSafeZoneLabel(CapCutSettings.getSafeZonePreset(), false) + ")",
                    1, v -> showSafeZonePresetPicker(activity, dialog, onDismiss)));
        }

        if (CapCutSettings.isApplied(CapCutPatchFeature.EXPORT_BITRATE_REFERENCE)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "📊 Bảng chuẩn Bitrate & Dung lượng 1080p/2K/4K"
                            : "📊 Social Bitrate & Export Size Reference Studio",
                    1, v -> showBitrateReferenceDialog(activity)));
        }

        if (CapCutSettings.isApplied(CapCutPatchFeature.DRAFT_LOCAL_BACKUP)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "💾 Tạo bản sao lưu Metadata Dự án nháp (.ZIP)"
                            : "💾 Archive Local Draft Metadata Snapshot (.ZIP)",
                    1, v -> {
                        Toast.makeText(activity,
                                vi ? "Đang đóng gói snapshot dự án nháp..." : "Archiving local draft metadata snapshot...",
                                Toast.LENGTH_SHORT).show();
                        new Thread(() -> {
                            final File zip = CapCutRuntime.archiveLocalDraftMetadataZip(activity.getApplicationContext());
                            activity.runOnUiThread(() -> Toast.makeText(activity,
                                    zip != null
                                            ? (vi ? "✅ Đã lưu snapshot: " + zip.getAbsolutePath()
                                            : "✅ Draft snapshot saved: " + zip.getAbsolutePath())
                                            : (vi ? "⚠️ Không thể ghi tệp sao lưu" : "⚠️ Could not write draft archive"),
                                    Toast.LENGTH_LONG).show());
                        }, "zaxor-cc-draft-zip").start();
                    }));
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "🧪 Mở Phòng Chẩn Đoán Nội Bộ CapCut" : "🧪 Open CapCut Native Developer Diagnostics",
                1, v -> {
                    String[] candidates = new String[]{
                            "com.vega.libdeveloper.nativesettings.DeveloperActivity",
                            "com.vega.nativesettings.BaseNewDeveloperActivity",
                            "com.applovin.mediation.MaxDebuggerActivity"
                    };
                    for (String target : candidates) {
                        try {
                            Intent i = new Intent();
                            i.setClassName(activity.getPackageName(), target);
                            activity.startActivity(i);
                            return;
                        } catch (Throwable ignored) {}
                    }
                    Toast.makeText(activity,
                            vi ? "Menu ẩn bị hạn chế trên bản build này" : "Hidden diagnostics restricted on this build",
                            Toast.LENGTH_SHORT).show();
                }));

        for (CapCutPatchFeature.Section sec : CapCutPatchFeature.Section.values()) {
            List<CapCutPatchFeature> secFeatures = new ArrayList<>();
            for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
                if (f.section == sec && f != CapCutPatchFeature.SETTINGS_HUB && CapCutSettings.isApplied(f)) {
                    secFeatures.add(f);
                }
            }
            if (secFeatures.isEmpty()) continue;

            TextView header = AuroraComponents.makeSectionHeading(activity, p, vi ? sec.vi : sec.en);
            content.addView(header);
            for (final CapCutPatchFeature f : secFeatures) {
                content.addView(AuroraComponents.makeSwitchRow(activity, p,
                        f.title(vi), f.description(vi),
                        CapCutSettings.getFeatureEnabled(f),
                        (sw, checked) -> {
                            CapCutSettings.setFeatureEnabled(f, checked);
                            CapCutRuntime.applyPolicies(activity);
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

    private static String formatSafeZoneLabel(String preset, boolean vi) {
        if (CapCutSettings.SAFE_ZONE_REELS.equals(preset)) return "Reels 9:16 + 4:5";
        if (CapCutSettings.SAFE_ZONE_SHORTS.equals(preset)) return "YouTube Shorts";
        if (CapCutSettings.SAFE_ZONE_SMPTE.equals(preset)) return vi ? "Chuẩn SMPTE 90/80%" : "SMPTE 90/80%";
        return "TikTok 9:16";
    }

    private static void showSafeZonePresetPicker(final Activity activity, final Dialog parentDialog, final Runnable onDismiss) {
        final boolean vi = CapCutSettings.isVietnamese();
        final String[] keys = new String[]{
                CapCutSettings.SAFE_ZONE_TIKTOK,
                CapCutSettings.SAFE_ZONE_REELS,
                CapCutSettings.SAFE_ZONE_SHORTS,
                CapCutSettings.SAFE_ZONE_SMPTE
        };
        final String[] labels = new String[]{
                "TikTok 9:16 (Right Icons + Bottom Caption Deck)",
                "Instagram Reels 9:16 + 4:5 Central Profile Crop",
                "YouTube Shorts 9:16 (Engagement Rail + Subscribe Deck)",
                "Broadcast SMPTE RP 2046-2 (90% Action / 80% Title Safe)"
        };
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Chọn khung Safe-Zone phòng dựng" : "Select NLE Safe-Zone Preset")
                .setItems(labels, (d, which) -> {
                    CapCutSettings.setSafeZonePreset(keys[which]);
                    CapCutRuntime.syncSafeZoneOverlay(activity);
                    parentDialog.dismiss();
                    show(activity, onDismiss);
                })
                .show();
    }

    private static void showBitrateReferenceDialog(Activity activity) {
        boolean vi = CapCutSettings.isVietnamese();
        String body = vi
                ? "• TikTok / Reels / Shorts (1080×1920 · 30fps): H.264 12–16 Mbps (~105 MB/phút) chống nén lại\n"
                + "• Reels / TikTok HDR mượt (1080×1920 · 60fps): H.264/HEVC 18–24 Mbps (~150 MB/phút)\n"
                + "• YouTube 2K QHD (2560×1440 · 60fps): HEVC 30–40 Mbps (~260 MB/phút)\n"
                + "• Master Archive 4K UHD (3840×2160 · 60fps): HEVC 55–75 Mbps (~480 MB/phút)\n\n"
                + "Mẹo: Tránh bật làm nét AI quá 15% trước khi tải lên TikTok/Reels để không bị vỡ hạt cạnh chữ."
                : "• TikTok / Reels / Shorts (1080×1920 · 30fps): H.264 12–16 Mbps (~105 MB/min) avoids re-compression blur\n"
                + "• High-Motion Vertical (1080×1920 · 60fps): H.264/HEVC 18–24 Mbps (~150 MB/min)\n"
                + "• YouTube 2K QHD (2560×1440 · 60fps): HEVC 30–40 Mbps (~260 MB/min)\n"
                + "• Master Archive 4K UHD (3840×2160 · 60fps): HEVC 55–75 Mbps (~480 MB/min)\n\n"
                + "Tip: Keep sharpening <= 15% on 9:16 exports to prevent social encoder ringing artifacts.";
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Bảng chuẩn Bitrate & Dung lượng xuất" : "Social Bitrate & Export Reference")
                .setMessage(body)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
