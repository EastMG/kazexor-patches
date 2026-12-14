/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/threads/ThreadsPatches.kt

package app.zaxor.patches.threads

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_PRIVACY
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_SETTINGS
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_SETUP
import app.zaxor.patches.threads.shared.ThreadsConstants.CATEGORY_UX
import app.zaxor.patches.threads.shared.ThreadsConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.threads.shared.ThreadsConstants.COMPATIBILITY
import app.zaxor.patches.threads.shared.ThreadsConstants.EXTENSION_FILE
import app.zaxor.patches.threads.shared.ThreadsConstants.PACKAGE_NAME
import app.zaxor.patches.threads.shared.ThreadsConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.threads.shared.ThreadsFeatureId
import app.zaxor.patches.threads.shared.ensureThreadsAppCreateHook
import app.zaxor.patches.threads.shared.markThreadsFeatureApplied
import app.zaxor.patches.threads.shared.ensureThreadsBrowserHook
import app.zaxor.patches.threads.shared.ensureThreadsCrossAppPromoHook
import org.w3c.dom.Element

private val thSettingsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val activities = appNode.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == SETTINGS_ACTIVITY_CLASS) return@use
            }
            val act = doc.createElement("activity")
            act.setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
            act.setAttribute("android:exported", "true")
            act.setAttribute("android:label", "Threads X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-threads")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

@Suppress("unused")
val thSettingsHubPatch = bytecodePatch(
    name = "Threads Aurora Control Hub",
    description = "Installs the exclusive Aurora v6.0 Control Hub inside Threads Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(thSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureThreadsAppCreateHook()
        markThreadsFeatureApplied(ThreadsFeatureId.SETTINGS_HUB)
    }
}

@Suppress("unused")
val thExternalBrowserPatch = bytecodePatch(
    name = "Threads External Browser Redirect",
    description = "Bypasses ThreadsBrowserLiteActivity and CustomTabsActivity to open clean URLs in your default browser. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.EXTERNAL_BROWSER)
        ensureThreadsBrowserHook()
    }
}

@Suppress("unused")
val thMetaAiDeclutterPatch = bytecodePatch(
    name = "Threads Sponsored & Meta AI Declutter",
    description = "Hides sponsored feed insertions and Meta AI prompts across Threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.META_AI_DECLUTTER)
    }
}

@Suppress("unused")
val thLinkSanitizerPatch = bytecodePatch(
    name = "Threads Tracking Link Sanitizer",
    description = "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.LINK_SANITIZER)
        ensureThreadsBrowserHook()
    }
}

@Suppress("unused")
val thAntiphishingGuardPatch = bytecodePatch(
    name = "Threads Anti-Phishing & Punycode Guard",
    description = "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.ANTIPHISHING_GUARD)
        ensureThreadsBrowserHook()
    }
}

@Suppress("unused")
val thTelemetryShieldPatch = bytecodePatch(
    name = "Threads Telemetry & Analytics Shield",
    description = "Suppresses background advertising-ID and analytics telemetry signals in Threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.TELEMETRY_SHIELD)
    }
}

@Suppress("unused")
val thBiometricAppLockPatch = bytecodePatch(
    name = "Threads Biometric Vault App Lock",
    description = "Protects Threads behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.BIOMETRIC_APP_LOCK)
    }
}

@Suppress("unused")
val thRecentsPrivacyVeilPatch = bytecodePatch(
    name = "Threads Recents & Screenshot Privacy Veil",
    description = "Applies FLAG_SECURE to blank Threads previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.RECENTS_PRIVACY_VEIL)
    }
}

@Suppress("unused")
val thFlipToHidePanicPatch = bytecodePatch(
    name = "Threads Flip-to-Hide Panic Shield",
    description = "Placing your phone face-down instantly covers Threads with an opaque black privacy veil. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.FLIP_TO_HIDE_PANIC)
    }
}

@Suppress("unused")
val thOledBlackPatch = bytecodePatch(
    name = "Threads OLED Pure Black Canvas",
    description = "Applies a true #000000 pure black canvas and system bars in dark mode on Threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.OLED_BLACK)
    }
}

@Suppress("unused")
val thBedtimeDimmerPatch = bytecodePatch(
    name = "Threads Bedtime Warm Dimmer",
    description = "Applies an adjustable warm night screen overlay inside Threads to reduce eye strain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.BEDTIME_DIMMER)
    }
}

@Suppress("unused")
val thRefresh120hzPatch = bytecodePatch(
    name = "Threads High Refresh Rate Unlocker",
    description = "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.REFRESH_120HZ)
    }
}

@Suppress("unused")
val thKeepScreenAwakePatch = bytecodePatch(
    name = "Threads Keep Screen Awake Guard",
    description = "Prevents the display from sleeping while actively using Threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.KEEP_SCREEN_AWAKE)
    }
}

@Suppress("unused")
val thDoubleBackExitPatch = bytecodePatch(
    name = "Threads Double-Back Exit Confirmation",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental exits in Threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.DOUBLE_BACK_EXIT)
    }
}

private val thCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Threads X0R installation.",
    )
    execute {
        val targetPkg = clonePkgOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_NAME
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            manifest.setAttribute("package", targetPkg)
            manifest.removeAttribute("android:isSplitRequired")
            manifest.removeAttribute("android:requiredSplitTypes")
            manifest.removeAttribute("android:splitTypes")
            val allNodes = doc.getElementsByTagName("*")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                if (el.tagName == "application") {
                    el.setAttribute("android:label", "Threads X0R")
                    el.removeAttribute("android:isSplitRequired")
                }
                if (el.tagName == "meta-data") {
                    val mName = el.getAttribute("android:name")
                    if (mName == "com.android.vending.splits.required" || mName == "com.android.vending.splits") {
                        toRemove += el
                    }
                }
                val auth = el.getAttribute("android:authorities")
                if (auth.isNotEmpty()) {
                    val rewritten = auth.split(";").joinToString(";") { seg ->
                        val s = seg.trim()
                        when {
                            s.contains(PACKAGE_NAME) -> s.replace(PACKAGE_NAME, targetPkg)
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_NAME.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_NAME, targetPkg))
                    }
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val thClonePackagePatch = bytecodePatch(
    name = "Threads Side-by-Side Clone Package",
    description = "Renames package & authorities to com.instagram.barcelona.x0r ('Threads X0R') so you can install alongside stock Threads.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(thSettingsHubPatch, thCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markThreadsFeatureApplied(ThreadsFeatureId.CLONE_PACKAGE) }
}

private val thCustomNameManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Threads X0R",
        title = "Custom app name",
        description = "Launcher display name for Threads.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Threads X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val thCustomAppNamePatch = bytecodePatch(
    name = "Threads Custom Launcher Label",
    description = "Changes Threads's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(thSettingsHubPatch, thCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markThreadsFeatureApplied(ThreadsFeatureId.CUSTOM_APP_NAME) }
}

private val thPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val thPlayStoreShieldPatch = bytecodePatch(
    name = "Threads Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Threads.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(thSettingsHubPatch, thPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markThreadsFeatureApplied(ThreadsFeatureId.PLAY_STORE_SHIELD) }
}

// ── Wave 2 · Flagship App-Specific Enhancements ──────────────────────────────

@Suppress("unused")
val thCrossAppPromoHiderPatch = bytecodePatch(
    name = "Threads Cross-App Promo & Install Banner Hider",
    description = "Hooks XavFbInstallVariantActivity to block intrusive cross-app install promo screens. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.CROSS_APP_PROMO_HIDER)
        ensureThreadsCrossAppPromoHook()
    }
}

@Suppress("unused")
val thSuggestedFeedFilterPatch = bytecodePatch(
    name = "Threads Suggested & Engagement Bait Filter",
    description = "Filters algorithmic Suggested for you insertions to keep your feed focused. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.SUGGESTED_FEED_FILTER)
    }
}

@Suppress("unused")
val thSpoilerMuteShieldPatch = bytecodePatch(
    name = "Threads Spoiler & Muted Keyword Shield",
    description = "Hides Threads posts containing muted spoiler or unwanted keywords. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.SPOILER_MUTE_SHIELD)
    }
}

@Suppress("unused")
val thLinkShimUnwrapperPatch = bytecodePatch(
    name = "Threads Meta Link Shim Unwrapper",
    description = "Unwraps l.threads.net and l.instagram.com redirect shims before opening links. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.LINK_SHIM_UNWRAPPER)
    }
}

@Suppress("unused")
val thRepostSpamDeclutterPatch = bytecodePatch(
    name = "Threads Repost & Quote Spam Declutter",
    description = "Cleans repetitive repost banners and follow-suggestion cards in the feed. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.REPOST_SPAM_DECLUTTER)
    }
}

// ── Wave 3 · Complete Community Flagship Suite ───────────────────────────────

@Suppress("unused")
val thThreadUnrollCopyPatch = bytecodePatch(
    name = "Threads One-Tap Thread Unroll & Full Copy",
    description = "Enables effortless text selection and copying across multi-reply author threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.THREAD_UNROLL_COPY)
    }
}

@Suppress("unused")
val thMediaCarouselVoiceSaverPatch = bytecodePatch(
    name = "Threads High-Res Media, Carousel & Voice Saver",
    description = "Provides clean high-resolution media and voice-note saving helpers in Threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.MEDIA_CAROUSEL_VOICE_SAVER)
    }
}

// ── Wave 4 · Power-User & Deep Ergonomics Suite ──────────────────────────────

@Suppress("unused")
val thSimilarAccountsHiderPatch = bytecodePatch(
    name = "Threads Similar Accounts Carousel Hider",
    description = "Removes Similar Accounts to Follow carousels inserted between timeline posts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.SIMILAR_ACCOUNTS_HIDER)
    }
}

@Suppress("unused")
val thHideVanityCountersPatch = bytecodePatch(
    name = "Threads Quiet Reader Vanity Counter Hider",
    description = "Offers a calm reading experience without distracting like and repost counter noise. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_VANITY_COUNTERS)
    }
}

@Suppress("unused")
val thDisableProfileSwipePatch = bytecodePatch(
    name = "Threads Accidental Profile Swipe Guard",
    description = "Prevents stray horizontal gestures from jumping away from your active reading feed. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_PROFILE_SWIPE)
    }
}

@Suppress("unused")
val thExactTimestampClarityPatch = bytecodePatch(
    name = "Threads High-Contrast Timestamp Readability",
    description = "Improves visibility of post timestamps and thread dates on dark OLED surfaces. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.EXACT_TIMESTAMP_CLARITY)
    }
}

@Suppress("unused")
val thDisableAutoplayClipsPatch = bytecodePatch(
    name = "Threads Feed GIF & Audio-On Clip Data Saver",
    description = "Reduces background data usage and prevents sudden sound from auto-playing feed clips. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_AUTOPLAY_CLIPS)
    }
}

// ── Wave 5 · Ultra-Refined QoL, Data-Saver & Accessibility ────────────────────

@Suppress("unused")
val thHideFediverseBannersPatch = bytecodePatch(
    name = "Threads Fediverse Onboarding Banner Hider",
    description = "Dismisses repetitive ActivityPub and Fediverse onboarding notices in the feed. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_FEDIVERSE_BANNERS)
    }
}

@Suppress("unused")
val thHideThreadStarterPromptsPatch = bytecodePatch(
    name = "Threads Composer & Topic Starter Prompt Cleaner",
    description = "Trims inline topic-starter prompt cards for a cleaner chronological reading flow. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_THREAD_STARTER_PROMPTS)
    }
}

@Suppress("unused")
val thDisableDoubletapLikePatch = bytecodePatch(
    name = "Threads Accidental Double-Tap Like Guard",
    description = "Helps avoid accidental likes while scrolling one-handed through busy threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_DOUBLETAP_LIKE)
    }
}

@Suppress("unused")
val thQuietQuoteNotificationsPatch = bytecodePatch(
    name = "Threads Quiet Mentions & Quote Badge Silencer",
    description = "Suppresses non-essential red notification dots on secondary navigation tabs. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.QUIET_QUOTE_NOTIFICATIONS)
    }
}

// ── Wave 6 & 7 · Daily Practicality, Privacy & OLED Longevity ─────────────────

@Suppress("unused")
val thHideRecommendedRepliesPatch = bytecodePatch(
    name = "Threads Spam & Recommended Reply Declutter",
    description = "Trims off-topic engagement-bait replies pushed under popular Threads posts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_RECOMMENDED_REPLIES)
    }
}

@Suppress("unused")
val thCleanXmtShareUrlPatch = bytecodePatch(
    name = "Threads xmt Tracking Parameter Sanitizer",
    description = "Removes xmt and igshid tracking parameters from outgoing and shared Threads URLs. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.CLEAN_XMT_SHARE_URL)
    }
}

@Suppress("unused")
val thDisableIgAppRedirectPatch = bytecodePatch(
    name = "Threads In-App Instagram Redirect Guard",
    description = "Keeps browsing inside Threads instead of unexpectedly launching Instagram promos. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_IG_APP_REDIRECT)
    }
}

@Suppress("unused")
val thHideIgCrosspostPromptPatch = bytecodePatch(
    name = "Threads Instagram Cross-Post Composer Banner Hider",
    description = "Hides repetitive Instagram cross-posting banners while composing new posts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.HIDE_IG_CROSSPOST_PROMPT)
    }
}

@Suppress("unused")
val thDisableTabRetapRefreshPatch = bytecodePatch(
    name = "Threads Home Tab Re-Tap Refresh Guard",
    description = "Helps preserve your reading spot when accidentally tapping the Home icon. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.DISABLE_TAB_RETAP_REFRESH)
    }
}

@Suppress("unused")
val thCleanProfileBioLinksPatch = bytecodePatch(
    name = "Threads Profile Bio Outbound Link Sanitizer",
    description = "Strips referral and attribution trackers from external profile bio links. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(thSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markThreadsFeatureApplied(ThreadsFeatureId.CLEAN_PROFILE_BIO_LINKS)
    }
}
