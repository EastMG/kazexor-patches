/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoHooks.java

package app.zaxor.extension.duolingo;

import android.app.Activity;
import android.app.Application;
import android.media.MediaPlayer;

@SuppressWarnings("unused")
public final class DuolingoHooks {

    private DuolingoHooks() {}

    public static void onApplicationCreate(Application app) {
        DuolingoRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        DuolingoSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.TELEMETRY_SHIELD)
                || DuolingoSettings.isActive(DuolingoPatchFeature.ADJUST_TELEMETRY_BLOCKER);
    }

    public static boolean shouldSuppressUpdateWall() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.UPDATE_WALL_SILENCER);
    }

    public static boolean shouldReduceMascotAnimations() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.REDUCE_MASCOT_ANIMATIONS);
    }

    public static boolean shouldInterceptBackPress() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        return activity != null && DuolingoSettings.isActive(DuolingoPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean interceptAdActivity(Activity activity) {
        if (activity == null) return false;
        if (DuolingoSettings.isActive(DuolingoPatchFeature.SILENCE_POST_LESSON_ADS)
                || DuolingoSettings.isActive(DuolingoPatchFeature.PANGLE_AD_BLOCKER)) {
            try {
                activity.finish();
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void onAdActivityCreated(Activity activity) {
        interceptAdActivity(activity);
    }

    public static boolean interceptPromoUpsellActivity(Activity activity) {
        if (activity == null) return false;
        if (DuolingoSettings.isActive(DuolingoPatchFeature.HIDE_SUPER_MAX_PROMOS)
                || DuolingoSettings.isActive(DuolingoPatchFeature.POST_LESSON_NAG_HIDER)) {
            try {
                activity.finish();
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void onPromoUpsellActivityCreated(Activity activity) {
        interceptPromoUpsellActivity(activity);
    }

    public static boolean resolveInputModeToggle(boolean canRequireUserToType, boolean currentShowInputModeToggle) {
        if (canRequireUserToType && DuolingoSettings.isActive(DuolingoPatchFeature.AUTO_FOCUS_KEYBOARD_STUDY)) {
            return true;
        }
        return currentShowInputModeToggle;
    }

    public static void interceptMediaPlayerStart(MediaPlayer player) {
        if (player == null) return;
        try {
            DuolingoStudyStudio.prepareMediaPlayerAudio(player);
        } catch (Throwable ignored) {}
        player.start();
    }
}
