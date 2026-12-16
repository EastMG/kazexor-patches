/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/main/java/app/zaxor/extension/waze/WazeHooks.java

package app.zaxor.extension.waze;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.media.AudioManager;
import android.net.Uri;
import android.widget.Toast;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class WazeHooks {

    private WazeHooks() {}

    public static void onApplicationCreate(Application app) {
        WazeRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        WazeSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return WazeSettings.isActive(WazePatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldSuppressTakeoverAds() {
        return WazeSettings.isActive(WazePatchFeature.STOP_AD_PIN_HIDER)
                || WazeSettings.isActive(WazePatchFeature.HIDE_PARTNER_PROMO_POPUPS);
    }

    public static boolean shouldInterceptBackPress() {
        return WazeSettings.isActive(WazePatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        return activity != null && WazeSettings.isActive(WazePatchFeature.DOUBLE_BACK_EXIT);
    }

    @SuppressWarnings("deprecation")
    public static int interceptRequestAudioFocus(
            AudioManager audioManager,
            AudioManager.OnAudioFocusChangeListener listener,
            int streamType,
            int durationHint) {
        if (audioManager == null) return AudioManager.AUDIOFOCUS_REQUEST_FAILED;
        int effectiveHint = durationHint;
        if (WazeSettings.isActive(WazePatchFeature.VOICE_CLARITY_AUDIO_DUCK)
                && durationHint == AudioManager.AUDIOFOCUS_GAIN_TRANSIENT) {
            effectiveHint = AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK;
        }
        return audioManager.requestAudioFocus(listener, streamType, effectiveHint);
    }

    public static boolean interceptInAppBrowser(Activity activity) {
        if (activity == null) return false;
        boolean useExt = WazeSettings.isActive(WazePatchFeature.EXTERNAL_BROWSER);
        boolean sanitize = WazeSettings.isActive(WazePatchFeature.LINK_SANITIZER)
                || WazeSettings.isActive(WazePatchFeature.CLEAN_ETA_SHARE_URL);
        boolean toGeo = WazeSettings.isActive(WazePatchFeature.GEO_URI_SHARE_CONVERTER);
        boolean antiPhish = WazeSettings.isActive(WazePatchFeature.ANTIPHISHING_GUARD);
        if (!useExt && !sanitize && !toGeo && !antiPhish) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            Uri data = intent.getData();
            String raw = data != null ? data.toString() : intent.getStringExtra("url");
            if (raw == null || raw.isEmpty()) {
                raw = intent.getStringExtra(" extra_url");
            }
            if (raw == null || raw.isEmpty()) return false;

            boolean vi = WazeSettings.isVietnamese();
            String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
            if (antiPhish && WazeLinkSanitizer.isSuspiciousPhishingUrl(raw)) {
                Toast.makeText(activity,
                        AuroraI18n.localize(langMode,
                                "⚠️ Suspicious phishing link blocked!",
                                "⚠️ Đã chặn liên kết nghi vấn giả mạo!"),
                        Toast.LENGTH_LONG).show();
                activity.finish();
                return true;
            }

            String cleaned = (sanitize || toGeo)
                    ? WazeLinkSanitizer.convertWazeUrlOrSanitize(raw, toGeo)
                    : raw;
            if (!raw.equals(cleaned)) {
                if (data != null && !cleaned.startsWith("geo:")) {
                    intent.setData(Uri.parse(cleaned));
                } else if (intent.hasExtra("url") && !cleaned.startsWith("geo:")) {
                    intent.putExtra("url", cleaned);
                }
            }
            if (useExt || cleaned.startsWith("geo:")) {
                Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(cleaned));
                ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(ext);
                activity.finish();
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void onInAppBrowserCreated(Activity activity) {
        interceptInAppBrowser(activity);
    }
}
