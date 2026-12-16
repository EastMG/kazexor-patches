/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditSettings.java

package app.zaxor.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

public final class RedditSettings {

    private static final String PREFS_NAME = "zaxor_reddit_prefs";
    public static final String KEY_SAFE_MODE = "rd_safe_mode";
    public static final String KEY_FLOATING_PILL = "rd_floating_pill";
    public static final String KEY_DIMMER_ALPHA = "rd_dimmer_alpha";
    public static final String KEY_MUTED_KEYWORDS = "rd_muted_keywords";
    public static final String KEY_MUTED_SUBREDDITS = "rd_muted_subreddits";
    public static final String KEY_MUTED_FLAIRS = "rd_muted_flairs";
    public static final String KEY_MUTED_DOMAINS = "rd_muted_domains";
    public static final String KEY_LOCAL_USER_TAGS = "rd_local_user_tags";
    public static final String KEY_SHARE_HOST_MODE = "rd_share_host_mode";
    public static final String KEY_BLOCK_SCREENSHOT_POPUP = "rd_block_screenshot_popup";
    public static final String KEY_INCOGNITO_CLIPBOARD = "rd_incognito_clipboard";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static final Set<String> APPLIED_PATCHES = ConcurrentHashMap.newKeySet();

    private RedditSettings() {}

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        if (prefs == null) {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_PATCHES.add(featureId);
        }
    }

    public static boolean isApplied(RedditPatchFeature feature) {
        return feature != null && APPLIED_PATCHES.contains(feature.id);
    }

    public static int getAppliedCount() {
        return APPLIED_PATCHES.size();
    }

    public static Set<String> getAppliedSnapshot() {
        return Collections.unmodifiableSet(APPLIED_PATCHES);
    }

    public static boolean isSafeMode() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_SAFE_MODE, false);
    }

    public static void setSafeMode(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_SAFE_MODE, enabled).apply();
    }

    public static boolean isFloatingPillEnabled() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_FLOATING_PILL, false);
    }

    public static void setFloatingPillEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_FLOATING_PILL, enabled).apply();
    }

    public static boolean getFeatureEnabled(RedditPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) return feature.defaultEnabled;
        return p.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setFeatureEnabled(RedditPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(feature.prefKey, enabled).apply();
    }

    public static boolean isActive(RedditPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (isSafeMode() && feature != RedditPatchFeature.BIOMETRIC_APP_LOCK) return false;
        return getFeatureEnabled(feature);
    }

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AuroraI18n.getActiveLanguageMode());
    }

    public static int getDimmerAlpha() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(10, Math.min(75, p.getInt(KEY_DIMMER_ALPHA, 30))) : 30;
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static String getMutedKeywordsSpec() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_MUTED_KEYWORDS, "") : "";
    }

    public static void setMutedKeywordsSpec(String spec) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_MUTED_KEYWORDS, spec != null ? spec : "").apply();
    }

    public static String getMutedSubredditsSpec() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_MUTED_SUBREDDITS, "") : "";
    }

    public static void setMutedSubredditsSpec(String spec) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_MUTED_SUBREDDITS, spec != null ? spec : "").apply();
    }

    public static String getMutedFlairsSpec() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_MUTED_FLAIRS, "") : "";
    }

    public static void setMutedFlairsSpec(String spec) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_MUTED_FLAIRS, spec != null ? spec : "").apply();
    }

    public static String getMutedDomainsSpec() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_MUTED_DOMAINS, "") : "";
    }

    public static void setMutedDomainsSpec(String spec) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_MUTED_DOMAINS, spec != null ? spec : "").apply();
    }

    public static String getLocalUserTagsSpec() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_LOCAL_USER_TAGS, "") : "";
    }

    public static void setLocalUserTagsSpec(String spec) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_LOCAL_USER_TAGS, spec != null ? spec : "").apply();
    }

    public static String getShareHostRewriteMode() {
        SharedPreferences p = prefs;
        String mode = p != null ? p.getString(KEY_SHARE_HOST_MODE, "off") : "off";
        return mode != null ? mode : "off";
    }

    public static void setShareHostRewriteMode(String mode) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_SHARE_HOST_MODE, mode != null ? mode : "off").apply();
    }

    public static boolean isBlockScreenshotPopupEnabled() {
        SharedPreferences p = prefs;
        if (p != null && p.contains(KEY_BLOCK_SCREENSHOT_POPUP)) {
            return p.getBoolean(KEY_BLOCK_SCREENSHOT_POPUP, false);
        }
        return isActive(RedditPatchFeature.SHAKE_REPORT_SILENCER)
                || isActive(RedditPatchFeature.RECENTS_PRIVACY_VEIL);
    }

    public static void setBlockScreenshotPopupEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_BLOCK_SCREENSHOT_POPUP, enabled).apply();
    }

    public static boolean isIncognitoClipboardEnabled() {
        SharedPreferences p = prefs;
        if (p != null && p.contains(KEY_INCOGNITO_CLIPBOARD)) {
            return p.getBoolean(KEY_INCOGNITO_CLIPBOARD, false);
        }
        return isActive(RedditPatchFeature.ANONYMOUS_BROWSING_TOGGLE);
    }

    public static void setIncognitoClipboardEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_INCOGNITO_CLIPBOARD, enabled).apply();
    }

    static void clearTestState() {
        APPLIED_PATCHES.clear();
        prefs = null;
        appContext = null;
    }
}
