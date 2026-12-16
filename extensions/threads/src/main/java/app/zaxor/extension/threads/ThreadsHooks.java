/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/threads/src/main/java/app/zaxor/extension/threads/ThreadsHooks.java

package app.zaxor.extension.threads;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class ThreadsHooks {

    private static final AtomicBoolean BOOTED = new AtomicBoolean(false);
    private static final String[] BROWSER_URL_EXTRAS = {
            "BrowserLiteIntent.EXTRA_URI",
            "extra_url",
            "url"
    };

    private ThreadsHooks() {}

    public static void onApplicationCreate(Application app) {
        if (app == null) return;
        BOOTED.set(true);
        ThreadsRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        ThreadsSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldSuppressPreciseLocation() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_PRECISE_LOCATION);
    }

    public static boolean shouldInterceptBackPress() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static String extractBrowserTargetUrl(Intent intent) {
        if (intent == null) return null;
        String dataStr = intent.getDataString();
        if (isHttpUrl(dataStr)) return dataStr.trim();
        for (String key : BROWSER_URL_EXTRAS) {
            String val = intent.getStringExtra(key);
            if (isHttpUrl(val)) return val.trim();
            Object rawExtra = intent.getExtras() != null ? intent.getExtras().get(key) : null;
            if (rawExtra instanceof Uri && isHttpUrl(rawExtra.toString())) {
                return rawExtra.toString().trim();
            }
        }
        Bundle extras = intent.getExtras();
        if (extras != null) {
            for (String k : extras.keySet()) {
                if (k == null) continue;
                String kl = k.toLowerCase(Locale.US);
                if (kl.contains("uri") || kl.contains("url")) {
                    Object v = extras.get(k);
                    if (v != null && isHttpUrl(v.toString())) {
                        return v.toString().trim();
                    }
                }
            }
        }
        return null;
    }

    private static boolean isHttpUrl(String candidate) {
        if (candidate == null) return false;
        String s = candidate.trim().toLowerCase(Locale.US);
        return s.startsWith("http://") || s.startsWith("https://");
    }

    public static void interceptInAppBrowserVoid(Activity activity) {
        interceptInAppBrowser(activity);
    }

    public static boolean interceptInAppBrowser(Activity activity) {
        if (activity == null) return false;
        boolean useExt = ThreadsSettings.isActive(ThreadsPatchFeature.EXTERNAL_BROWSER);
        boolean unwrap = ThreadsSettings.isActive(ThreadsPatchFeature.LINK_SHIM_UNWRAPPER);
        boolean sanitize = ThreadsSettings.isActive(ThreadsPatchFeature.LINK_SANITIZER)
                || ThreadsSettings.isActive(ThreadsPatchFeature.CLEAN_XMT_SHARE_URL)
                || ThreadsSettings.isActive(ThreadsPatchFeature.CLEAN_PROFILE_BIO_LINKS);
        boolean phish = ThreadsSettings.isActive(ThreadsPatchFeature.ANTIPHISHING_GUARD);
        boolean blockIgJump = ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_IG_APP_REDIRECT);
        if (!useExt && !unwrap && !sanitize && !phish && !blockIgJump) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            String raw = extractBrowserTargetUrl(intent);
            if (raw == null || raw.isEmpty()) return false;

            if (phish && ThreadsLinkSanitizer.isSuspiciousPhishingUrl(raw)) {
                Toast.makeText(activity,
                        ThreadsSettings.isVietnamese() ? "⚠️ Đã chặn liên kết nghi vấn giả mạo!" : "⚠️ Suspicious phishing link blocked!",
                        Toast.LENGTH_LONG).show();
                activity.finish();
                return true;
            }

            String cleaned;
            if (sanitize) {
                cleaned = ThreadsLinkSanitizer.sanitizeUrl(raw);
            } else if (unwrap) {
                cleaned = ThreadsLinkSanitizer.unwrapLinkShim(raw);
            } else {
                cleaned = raw;
            }

            if (blockIgJump && cleaned.toLowerCase(Locale.US).contains("instagram.com/_n/")) {
                activity.finish();
                return true;
            }

            if (useExt) {
                Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(cleaned));
                ext.addCategory(Intent.CATEGORY_BROWSABLE);
                ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(ext);
                activity.finish();
                return true;
            }

            if (intent != null && !cleaned.equals(raw)) {
                if (intent.getData() != null) {
                    intent.setData(Uri.parse(cleaned));
                }
                if (intent.hasExtra("BrowserLiteIntent.EXTRA_URI")) {
                    intent.putExtra("BrowserLiteIntent.EXTRA_URI", cleaned);
                }
                if (intent.hasExtra("extra_url")) {
                    intent.putExtra("extra_url", cleaned);
                }
                if (intent.hasExtra("url")) {
                    intent.putExtra("url", cleaned);
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void interceptCrossAppPromoVoid(Activity activity) {
        interceptCrossAppPromo(activity);
    }

    public static boolean interceptCrossAppPromo(Activity activity) {
        if (activity == null) return false;
        if (ThreadsSettings.isActive(ThreadsPatchFeature.CROSS_APP_PROMO_HIDER)
                || ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_IG_APP_REDIRECT)) {
            try { activity.finish(); } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static String filterTigonUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return rawUrl;
        ThreadsRuntime.recordObservedMediaUrl(rawUrl);
        String lower = rawUrl.toLowerCase(Locale.ROOT);
        if ((ThreadsSettings.isActive(ThreadsPatchFeature.META_AI_DECLUTTER)
                || ThreadsSettings.isActive(ThreadsPatchFeature.SUGGESTED_FEED_FILTER))
                && lower.contains("/api/v1/feed/text_post_app_injected_media/")) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.TELEMETRY_SHIELD)
                && (lower.contains("igquantumsignals") || lower.contains("logging_client_events"))) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        return rawUrl;
    }

    /**
     * Losslessly strips APP1 (EXIF / GPS / XMP = 0xFFE1) and COM (0xFFFE) metadata segments
     * from a JPEG byte stream without re-encoding image scan data.
     */
    public static byte[] stripJpegExifMetadata(byte[] jpeg) {
        if (jpeg == null || jpeg.length < 4) return jpeg;
        if ((jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) {
            return jpeg;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(jpeg.length);
        out.write(0xFF);
        out.write(0xD8);
        int pos = 2;
        while (pos + 1 < jpeg.length) {
            if ((jpeg[pos] & 0xFF) != 0xFF) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            int marker = jpeg[pos + 1] & 0xFF;
            if (marker == 0xDA || marker == 0xD9) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            if (pos + 3 >= jpeg.length) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            int segLen = ((jpeg[pos + 2] & 0xFF) << 8) | (jpeg[pos + 3] & 0xFF);
            if (segLen < 2 || pos + 2 + segLen > jpeg.length) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            if (marker != 0xE1 && marker != 0xFE) {
                out.write(jpeg, pos, 2 + segLen);
            }
            pos += 2 + segLen;
        }
        return out.toByteArray();
    }
}
