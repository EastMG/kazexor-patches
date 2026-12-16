/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutHooks.java
// Java / Android API 26+ / Clean-room Section-22-compliant bytecode hook entrypoints for CapCut 20.6.0

package app.zaxor.extension.capcut;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class CapCutHooks {

    private static final AtomicBoolean HOOKS_READY = new AtomicBoolean(true);

    private CapCutHooks() {}

    public static void onApplicationCreate(Application app) {
        CapCutRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        CapCutSettings.markApplied(featureId);
    }

    public static boolean shouldSkipSplashAd() {
        return CapCutSettings.isActive(CapCutPatchFeature.SPLASH_AD_SKIPPER);
    }

    public static boolean shouldInterceptBackPress() {
        return CapCutSettings.isActive(CapCutPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean interceptSplashOrFullscreenAd(Activity activity) {
        if (activity == null) return false;
        String name = activity.getClass().getName();
        boolean isSplash = name.contains("SplashAd");
        boolean shouldBlock = isSplash
                ? CapCutSettings.isActive(CapCutPatchFeature.SPLASH_AD_SKIPPER)
                : (CapCutSettings.isActive(CapCutPatchFeature.SPLASH_AD_SKIPPER)
                        || CapCutSettings.isActive(CapCutPatchFeature.UPSELL_DECLUTTER));
        if (shouldBlock) {
            try {
                activity.finish();
                activity.overridePendingTransition(0, 0);
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void interceptSplashOrFullscreenAdFallback(Activity activity) {
        interceptSplashOrFullscreenAd(activity);
    }

    /** Free-tier Default Ending ("Epilogue") auto-disable predicate. */
    public static boolean shouldDisableDefaultEpilogue() {
        return CapCutSettings.isActive(CapCutPatchFeature.CLEAN_ENDING_GUARD)
                || CapCutSettings.isActive(CapCutPatchFeature.ENDING_CLIP_AUTO_SKIP);
    }

    /** Preserved alias delegating strictly to free-tier Epilogue auto-disable. */
    public static boolean shouldBypassWatermarkCheck() {
        return shouldDisableDefaultEpilogue();
    }

    public static boolean filterEpilogueEnabled(boolean requested) {
        if (!requested) return false;
        return !shouldDisableDefaultEpilogue();
    }

    public static boolean shouldSuppressDeleteEpilogueDialog() {
        return shouldDisableDefaultEpilogue()
                || CapCutSettings.isActive(CapCutPatchFeature.WATERMARK_FILTER_SUPPRESSOR);
    }

    public static boolean shouldSuppressTelemetry() {
        return CapCutSettings.isActive(CapCutPatchFeature.TELEMETRY_FIREWALL);
    }

    public static boolean shouldBlockInternalAds() {
        return CapCutSettings.isActive(CapCutPatchFeature.SPLASH_AD_SKIPPER)
                || CapCutSettings.isActive(CapCutPatchFeature.UPSELL_DECLUTTER)
                || CapCutSettings.isActive(CapCutPatchFeature.HIDE_COMMERCE_STORE_UPSELLS);
    }

    public static void onHomeBannerViewCreated(View view) {
        if (view == null) return;
        if (CapCutSettings.isActive(CapCutPatchFeature.UPSELL_DECLUTTER)
                || CapCutSettings.isActive(CapCutPatchFeature.HIDE_COMMERCE_STORE_UPSELLS)) {
            collapseBannerView(view);
        }
    }

    public static void onCloudBackupBannerCreated(View view) {
        if (view == null) return;
        if (CapCutSettings.isActive(CapCutPatchFeature.CLOUD_SYNC_NAG_SILENCER)
                || CapCutSettings.isActive(CapCutPatchFeature.UPSELL_DECLUTTER)) {
            collapseBannerView(view);
        }
    }

    private static void collapseBannerView(View view) {
        try {
            view.setVisibility(View.GONE);
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp != null) {
                lp.height = 0;
                view.setLayoutParams(lp);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean shouldSuppressTutorialTooltips() {
        return CapCutSettings.isActive(CapCutPatchFeature.TUTORIAL_TOOLTIP_SILENCER)
                || CapCutSettings.isActive(CapCutPatchFeature.AI_CHIP_DECLUTTER)
                || CapCutSettings.isActive(CapCutPatchFeature.DISABLE_VIRAL_SOUND_SUGGEST);
    }

    public static boolean shouldSuppressScrubHaptics() {
        return CapCutSettings.isActive(CapCutPatchFeature.DISABLE_SCRUB_HAPTIC_SPAM)
                && CapCutRuntime.isEditorActivityActive();
    }

    public static boolean filterTemplateMuted(boolean requestedMuted) {
        if (requestedMuted) return true;
        if (!CapCutSettings.isActive(CapCutPatchFeature.TEMPLATE_PREVIEW_MUTE)) {
            return false;
        }
        if (CapCutRuntime.isEditorActivityActive()) {
            return false;
        }
        if (CapCutRuntime.wasRecentUserTap(550L)) {
            return false;
        }
        return true;
    }

    public static void sanitizeShareIntent(Intent intent) {
        if (intent == null) return;
        if (!CapCutSettings.isActive(CapCutPatchFeature.LINK_PHISHING_GUARD)
                && !CapCutSettings.isActive(CapCutPatchFeature.TELEMETRY_FIREWALL)) {
            return;
        }
        try {
            Uri data = intent.getData();
            if (data != null) {
                String clean = CapCutLinkSanitizer.sanitizeUrl(data.toString());
                if (clean != null && !clean.equals(data.toString())) {
                    intent.setData(Uri.parse(clean));
                }
            }
            String extraText = intent.getStringExtra(Intent.EXTRA_TEXT);
            if (extraText != null && !extraText.isEmpty()) {
                intent.putExtra(Intent.EXTRA_TEXT, CapCutLinkSanitizer.sanitizeUrlsInText(extraText));
            }
            Intent nested = intent.getParcelableExtra(Intent.EXTRA_INTENT);
            if (nested != null) {
                sanitizeShareIntent(nested);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean interceptWebActivityOnCreate(Activity activity) {
        if (activity == null) return false;
        boolean cleanLinks = CapCutSettings.isActive(CapCutPatchFeature.LINK_PHISHING_GUARD)
                || CapCutSettings.isActive(CapCutPatchFeature.TELEMETRY_FIREWALL);
        boolean phishingGuard = CapCutSettings.isActive(CapCutPatchFeature.LINK_PHISHING_GUARD);
        if (!cleanLinks && !phishingGuard) return false;
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            String inspectedUrl = null;
            Uri data = intent.getData();
            if (data != null) {
                inspectedUrl = data.toString();
                if (cleanLinks) {
                    String clean = CapCutLinkSanitizer.sanitizeUrl(inspectedUrl);
                    if (clean != null && !clean.equals(inspectedUrl)) {
                        intent.setData(Uri.parse(clean));
                        inspectedUrl = clean;
                    }
                }
            }
            Bundle extras = intent.getExtras();
            if (extras != null) {
                for (String key : new String[]{"url", "target_url", "web_url", "load_url", "schema"}) {
                    String val = intent.getStringExtra(key);
                    if (val != null && (val.startsWith("http://") || val.startsWith("https://"))) {
                        if (inspectedUrl == null) inspectedUrl = val;
                        if (cleanLinks) {
                            String clean = CapCutLinkSanitizer.sanitizeUrl(val);
                            if (clean != null && !clean.equals(val)) {
                                intent.putExtra(key, clean);
                                inspectedUrl = clean;
                            }
                        }
                    }
                }
            }
            if (phishingGuard && inspectedUrl != null && CapCutLinkSanitizer.isSuspiciousPhishingUrl(inspectedUrl)) {
                boolean vi = CapCutSettings.isVietnamese();
                Toast.makeText(
                        activity,
                        vi ? "⚠️ CapCut X0R đã chặn liên kết đáng ngờ (Punycode/IP)"
                                : "⚠️ CapCut X0R blocked suspicious Punycode/raw-IP link",
                        Toast.LENGTH_LONG
                ).show();
                activity.finish();
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void sanitizeWebActivityIntent(Activity activity) {
        interceptWebActivityOnCreate(activity);
    }

    public static void onExportStateChanged(Activity activity, Object exportState) {
        CapCutRuntime.onExportStateChanged(activity, exportState);
    }

    public static boolean shouldBlockInAppUpdate() {
        return CapCutSettings.isActive(CapCutPatchFeature.IN_APP_UPDATE_BLOCKER);
    }

    public static boolean shouldBlockLoginPrompts() {
        return CapCutSettings.isActive(CapCutPatchFeature.LOGIN_PROMPT_BLOCKER);
    }

    public static boolean interceptFirstLoginActivity(Activity activity) {
        if (activity == null || !shouldBlockLoginPrompts()) return false;
        try {
            activity.finish();
            activity.overridePendingTransition(0, 0);
            return true;
        } catch (Throwable ignored) {}
        return false;
    }

    public static void interceptFirstLoginActivityFallback(Activity activity) {
        interceptFirstLoginActivity(activity);
    }

    public static boolean shouldBlockUnsafePackageModal() {
        return CapCutSettings.isActive(CapCutPatchFeature.UNSAFE_PACKAGE_MODAL_BLOCKER);
    }

    public static boolean interceptLynxActivityOnCreate(Activity activity) {
        if (activity == null || !shouldBlockUnsafePackageModal()) return false;
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            String data = intent.getDataString();
            if (isUnsafePackageModalTarget(data)) {
                activity.finish();
                activity.overridePendingTransition(0, 0);
                return true;
            }
            Bundle extras = intent.getExtras();
            if (extras != null) {
                for (String key : new String[]{"channel", "url", "schema", "target_url"}) {
                    Object val = extras.get(key);
                    if (val instanceof String && isUnsafePackageModalTarget((String) val)) {
                        activity.finish();
                        activity.overridePendingTransition(0, 0);
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void interceptLynxActivityOnCreateFallback(Activity activity) {
        interceptLynxActivityOnCreate(activity);
    }

    private static boolean isUnsafePackageModalTarget(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.contains("unsafe_pkg_modal") || s.contains("image_lynx_global_unsafe_pkg_modal");
    }

    public static boolean shouldAllowFunctionalHost(String domain) {
        if (domain == null || domain.isEmpty()) return false;
        if (!CapCutSettings.isActive(CapCutPatchFeature.FUNCTIONAL_HOSTS_ALLOWLIST)) return false;
        String d = domain.toLowerCase(java.util.Locale.ROOT);
        for (String suffix : new String[]{
                "capcutapi.com",
                "capcut.com",
                "capcutstatic.com",
                "byteoversea.com",
                "ibytedtos.com",
                "ibyteimg.com",
                "byteimg.com",
                "byteeffecttos-g.com",
                "byteeffecttos.com",
                "bytegecko.com",
                "tiktokcdn.com",
                "tiktokv.com",
                "lemon8cdn.com",
                "snssdk.com",
                "isnssdk.com",
                "bytedance.com"
        }) {
            if (d.equals(suffix) || d.endsWith("." + suffix)) {
                return true;
            }
        }
        return false;
    }

    public static boolean filterNetworkTransport(android.net.NetworkCapabilities nc, int transport) {
        if (nc == null) return false;
        if (CapCutSettings.isActive(CapCutPatchFeature.VPN_PROXY_COMPATIBILITY)
                && transport == android.net.NetworkCapabilities.TRANSPORT_VPN) {
            return false;
        }
        return nc.hasTransport(transport);
    }

    public static String filterProxySystemProperty(String key) {
        if (key == null) return null;
        if (CapCutSettings.isActive(CapCutPatchFeature.VPN_PROXY_COMPATIBILITY)
                && ("http.proxyHost".equals(key)
                || "https.proxyHost".equals(key)
                || "http.proxyPort".equals(key)
                || "https.proxyPort".equals(key))) {
            return null;
        }
        return System.getProperty(key);
    }
}
