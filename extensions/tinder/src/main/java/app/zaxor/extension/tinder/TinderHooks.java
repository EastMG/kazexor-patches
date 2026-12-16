/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderHooks.java

package app.zaxor.extension.tinder;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.view.View;

import java.lang.reflect.Method;

import app.zaxor.aurora.AuroraReflectCache;

@SuppressWarnings("unused")
public final class TinderHooks {

    private static final String EXTRA_IS_SENSITIVE_KEY = "android.content.extra.IS_SENSITIVE";

    private TinderHooks() {}

    public static void onApplicationCreate(Application app) {
        TinderRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        TinderSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return TinderSettings.isActive(TinderPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldInterceptBackPress() {
        return TinderSettings.isActive(TinderPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldDisableShakeFeedback() {
        return TinderSettings.isActive(TinderPatchFeature.DISABLE_SHAKE_AUTOPLAY);
    }

    public static boolean interceptAdActivity(Activity activity) {
        if (activity == null) return false;
        if (TinderSettings.isActive(TinderPatchFeature.AD_INTERSTITIAL_BLOCKER)) {
            try { activity.finish(); } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void interceptAdActivityVoid(Activity activity) {
        interceptAdActivity(activity);
    }

    public static boolean interceptUpsellActivity(Activity activity) {
        if (activity == null) return false;
        if (TinderSettings.isActive(TinderPatchFeature.GOLD_PLATINUM_UPSELL_HIDER)
                || TinderSettings.isActive(TinderPatchFeature.HIDE_CHAT_STORE_CARDS)) {
            try { activity.finish(); } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void interceptUpsellActivityVoid(Activity activity) {
        interceptUpsellActivity(activity);
    }

    public static boolean interceptSponsoredMessageActivity(Activity activity) {
        if (activity == null) return false;
        if (TinderSettings.isActive(TinderPatchFeature.AD_INTERSTITIAL_BLOCKER)
                || TinderSettings.isActive(TinderPatchFeature.PROMO_NOISE_FILTER)) {
            try { activity.finish(); } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void interceptSponsoredMessageActivityVoid(Activity activity) {
        interceptSponsoredMessageActivity(activity);
    }

    public static void onSecretAdmirerUpsellCreated(Object fragment) {
        if (fragment == null || !TinderSettings.isActive(TinderPatchFeature.GOLD_PLATINUM_UPSELL_HIDER)) {
            return;
        }
        try {
            Method dismiss = AuroraReflectCache.findPublicMethod(fragment.getClass(), "dismissAllowingStateLoss");
            if (dismiss != null) {
                dismiss.invoke(fragment);
            }
        } catch (Throwable ignored) {}
    }

    public static void onPlatinumUpsellViewCreated(View view) {
        if (view == null) return;
        if (TinderSettings.isActive(TinderPatchFeature.GOLD_PLATINUM_UPSELL_HIDER)) {
            view.setVisibility(View.GONE);
        }
    }

    public static Boolean filterSuperLikeUpsellFlag(Boolean stockFlag) {
        if (Boolean.TRUE.equals(stockFlag)
                && (TinderSettings.isActive(TinderPatchFeature.GOLD_PLATINUM_UPSELL_HIDER)
                        || TinderSettings.isActive(TinderPatchFeature.PROMO_NOISE_FILTER))) {
            return Boolean.FALSE;
        }
        return stockFlag;
    }

    public static void onShareProfileActivityCreated(Activity activity) {
        if (activity == null || !TinderSettings.isActive(TinderPatchFeature.LINK_SANITIZER)) return;
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return;
            sanitizeOutgoingShareIntent(intent);
            Uri data = intent.getData();
            if (data != null) {
                String raw = data.toString();
                String cleaned = TinderLinkSanitizer.sanitizeUrl(raw);
                if (!raw.equals(cleaned)) {
                    intent.setData(Uri.parse(cleaned));
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void sanitizeOutgoingShareIntent(Intent intent) {
        if (intent == null || !TinderSettings.isActive(TinderPatchFeature.LINK_SANITIZER)) return;
        try {
            Bundle extras = intent.getExtras();
            if (extras == null) return;
            for (String key : extras.keySet()) {
                Object val = extras.get(key);
                if (val instanceof String) {
                    String s = (String) val;
                    if (s.contains("http")) {
                        String cleaned = TinderLinkSanitizer.sanitizeTextContainingUrls(s);
                        if (!s.equals(cleaned)) {
                            intent.putExtra(key, cleaned);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    public static ClipData sanitizeOutgoingClipData(ClipData clip) {
        if (clip == null || clip.getItemCount() == 0) return clip;
        boolean cleanUrls = TinderSettings.isActive(TinderPatchFeature.LINK_SANITIZER);
        boolean sensitive = TinderSettings.isIncognitoClipboardEnabled();
        if (!cleanUrls && !sensitive) return clip;
        try {
            ClipData out = clip;
            if (cleanUrls) {
                CharSequence cs = clip.getItemAt(0).getText();
                if (cs != null) {
                    String raw = cs.toString();
                    String cleaned = TinderLinkSanitizer.sanitizeTextContainingUrls(raw);
                    if (!raw.equals(cleaned)) {
                        CharSequence label = clip.getDescription() != null ? clip.getDescription().getLabel() : "url";
                        out = ClipData.newPlainText(label != null ? label : "url", cleaned);
                    }
                }
            }
            if (sensitive && Build.VERSION.SDK_INT >= 33) {
                ClipDescription desc = out.getDescription();
                if (desc != null) {
                    PersistableBundle extras = desc.getExtras();
                    PersistableBundle copy = extras != null ? new PersistableBundle(extras) : new PersistableBundle();
                    copy.putBoolean(EXTRA_IS_SENSITIVE_KEY, true);
                    desc.setExtras(copy);
                }
            }
            return out;
        } catch (Throwable ignored) {
            return clip;
        }
    }

    public static void onSuperLikeButtonCreated(View view) {
        TinderRuntime.attachActionConfirmationGuard(view, TinderRuntime.ACTION_SUPER_LIKE);
    }

    public static void onBoostButtonCreated(View view) {
        TinderRuntime.attachActionConfirmationGuard(view, TinderRuntime.ACTION_BOOST);
    }

    public static View.OnClickListener wrapBoostClickListener(View view, View.OnClickListener listener) {
        return TinderRuntime.wrapActionClickListener(view, listener, TinderRuntime.ACTION_BOOST);
    }

    public static void onPassButtonCreated(View view) {
        TinderRuntime.attachActionConfirmationGuard(view, TinderRuntime.ACTION_PASS);
    }

    public static void onLikeButtonCreated(View view) {
        TinderRuntime.attachActionConfirmationGuard(view, TinderRuntime.ACTION_LIKE);
    }

    public static void onUnmatchActivityCreated(Activity activity) {
        TinderRuntime.onUnmatchScreenOpened(activity);
    }

    public static void onProfileDetailViewAttached(View view) {
        TinderRuntime.enhanceProfileViewHierarchy(view);
    }
}
