/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/hypic/src/main/java/app/zaxor/extension/hypic/HypicHooks.java

package app.zaxor.extension.hypic;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.Toast;

import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class HypicHooks {

    private HypicHooks() {}

    public static void onApplicationCreate(Application app) {
        HypicRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        HypicSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return HypicSettings.isActive(HypicPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldBlockBannerAdSwitch() {
        return HypicSettings.isActive(HypicPatchFeature.BANNER_AD_SWITCH_BLOCKER);
    }

    public static boolean shouldBlockExportWatermark() {
        return HypicSettings.isActive(HypicPatchFeature.EXPORT_WATERMARK_GUARD);
    }

    public static boolean shouldUnlockPremium() {
        return HypicSettings.isActive(HypicPatchFeature.UNLOCK_PRO_STUDIO);
    }

    public static boolean shouldHideUpgradePromotions() {
        return HypicSettings.isActive(HypicPatchFeature.HIDE_UPGRADE_PROMOTIONS)
                || HypicSettings.isActive(HypicPatchFeature.VIP_POPUP_DECLUTTER);
    }

    public static boolean shouldBlockReinstallPrompt() {
        return HypicSettings.isActive(HypicPatchFeature.REMOVE_REINSTALL_PROMPT);
    }

    public static void hideSubscribeTipIfEnabled(View view) {
        if (view != null && shouldHideUpgradePromotions()) {
            view.setVisibility(View.GONE);
        }
    }

    public static boolean shouldAutoCloseSubscribeActivity(Activity activity) {
        if (activity == null || !shouldHideUpgradePromotions()) return false;
        if (!activity.isFinishing()) {
            activity.finish();
        }
        return true;
    }

    public static List<?> emptyPayList() {
        return Collections.emptyList();
    }
}
