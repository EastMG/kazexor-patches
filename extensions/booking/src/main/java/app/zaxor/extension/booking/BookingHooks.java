/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingHooks.java

package app.zaxor.extension.booking;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;

@SuppressWarnings("unused")
public final class BookingHooks {

    private BookingHooks() {}

    public static void onApplicationCreate(Application app) {
        BookingRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        BookingSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return BookingSettings.isActive(BookingPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldBlockScreenshotDetector() {
        return BookingSettings.isActive(BookingPatchFeature.SCREENSHOT_DETECTOR_SILENCER);
    }

    public static boolean shouldInterceptBackPress() {
        return BookingSettings.isActive(BookingPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null) return false;
        if (BookingRuntime.isPaymentOrSecurityProtectedActivity(activity)) return false;
        String cls = activity.getClass().getName();
        if (cls.contains("BookingStageActivity")
                && BookingSettings.isActive(BookingPatchFeature.CHECKOUT_ACCIDENTAL_BACK)) {
            return true;
        }
        return BookingSettings.isActive(BookingPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean interceptSurveyActivity(Activity activity) {
        if (activity == null) return false;
        if (BookingRuntime.isPaymentOrSecurityProtectedActivity(activity)) return false;
        if (BookingSettings.isActive(BookingPatchFeature.INAPP_SURVEY_SILENCER)
                || BookingSettings.isActive(BookingPatchFeature.RATING_NAG_SILENCER)) {
            try {
                activity.finish();
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void onSurveyActivityCreated(Activity activity) {
        interceptSurveyActivity(activity);
    }

    public static boolean interceptMinimalistShareActivity(Activity activity) {
        if (activity == null) return false;
        if (!BookingSettings.isActive(BookingPatchFeature.CLEAN_HOTEL_SHARE_URL)
                && !BookingSettings.isActive(BookingPatchFeature.LINK_SANITIZER)) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            if (intent != null) {
                sanitizeShareIntentInPlace(intent);
            }
        } catch (Throwable ignored) {}
        // Return false so MinimalistShareActivity continues rendering with sanitized extras.
        return false;
    }

    public static void onMinimalistShareCreated(Activity activity) {
        interceptMinimalistShareActivity(activity);
    }

    public static void sanitizeShareIntentInPlace(Intent intent) {
        if (intent == null) return;
        String extraText = intent.getStringExtra(Intent.EXTRA_TEXT);
        if (extraText != null && !extraText.isEmpty()) {
            String cleaned = BookingLinkSanitizer.sanitizeTextPayload(extraText);
            if (!extraText.equals(cleaned)) {
                intent.putExtra(Intent.EXTRA_TEXT, cleaned);
            }
        }
        Uri data = intent.getData();
        if (data != null) {
            String raw = data.toString();
            String cleaned = BookingLinkSanitizer.sanitizeUrl(raw);
            if (!raw.equals(cleaned)) {
                intent.setData(Uri.parse(cleaned));
            }
        }
    }
}
