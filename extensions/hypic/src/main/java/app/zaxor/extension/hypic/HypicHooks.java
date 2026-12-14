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
import android.widget.Toast;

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
}
