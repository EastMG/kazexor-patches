/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/facebook/FacebookPatches.kt
// Kotlin / Morphe Patcher / 24 Clean-Room Modular Patches for Facebook 589.0.0.100.55

package app.zaxor.patches.facebook

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_FEED
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_MEDIA_UX
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_PRIVACY
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_SETTINGS
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_SETUP
import app.zaxor.patches.facebook.shared.FacebookConstants.CLONE_PACKAGE_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.EXTENSION_FILE
import app.zaxor.patches.facebook.shared.FacebookConstants.PACKAGE_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureBrowserLiteHook
import app.zaxor.patches.facebook.shared.ensureFacebookAppCreateHook
import app.zaxor.patches.facebook.shared.ensureFacebookTelemetryHook
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.ensureFacebookScreenshotShieldHook
import org.w3c.dom.Element

private val facebookSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Facebook X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-facebook")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

@Suppress("unused")
val facebookSettingsHubPatch = bytecodePatch(
    name = "Facebook Aurora Control Hub",
    description = "Installs the exclusive Aurora v6.0 Control Hub inside Facebook Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_SETTINGS)
    dependsOn(facebookSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureFacebookAppCreateHook()
        markFacebookFeatureApplied(FacebookFeatureId.SETTINGS_HUB)
    }
}

// ── 01 · Privacy & Stealth (7) ───────────────────────────────────────────────

@Suppress("unused")
val fbExternalBrowserPatch = bytecodePatch(
    name = "Facebook External Browser Redirect",
    description = "Bypasses Facebook's in-app BrowserLite and opens sanitized external URLs directly in your default system browser. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.EXTERNAL_BROWSER)
        ensureBrowserLiteHook()
    }
}

@Suppress("unused")
val fbLinkTrackingStripperPatch = bytecodePatch(
    name = "Facebook Tracking Link Sanitizer",
    description = "Unwraps l.facebook.com link shims and strips fbclid, utm_*, and mibextid tracking parameters before opening external links. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.LINK_TRACKING_STRIPPER)
        ensureBrowserLiteHook()
    }
}

@Suppress("unused")
val fbAntiPhishingGuardPatch = bytecodePatch(
    name = "Facebook Anti-Phishing & Punycode Guard",
    description = "Inspects outbound links offline and blocks Punycode (xn--), raw IP hosts, and bank/Meta lookalike phishing URLs. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.ANTIPHISHING_GUARD)
        ensureBrowserLiteHook()
    }
}

@Suppress("unused")
val fbTelemetryShieldPatch = bytecodePatch(
    name = "Facebook Telemetry & Beacon Shield",
    description = "Reduces background analytics telemetry and strips referral tracking flags across outbound actions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.TELEMETRY_SHIELD)
        ensureFacebookTelemetryHook()
    }
}

@Suppress("unused")
val fbBiometricAppLockPatch = bytecodePatch(
    name = "Facebook Biometric Vault App Lock",
    description = "Protects Facebook behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection (immune to Safe Mode). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.BIOMETRIC_APP_LOCK) }
}

@Suppress("unused")
val fbRecentsPrivacyVeilPatch = bytecodePatch(
    name = "Facebook Recents & Screenshot Privacy Veil",
    description = "Applies FLAG_SECURE to blank Facebook previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.RECENTS_PRIVACY_VEIL) }
}

@Suppress("unused")
val fbFlipToHidePanicPatch = bytecodePatch(
    name = "Facebook Flip-to-Hide Panic Shield",
    description = "Placing your phone face-down instantly triggers an opaque black privacy veil over Facebook. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.FLIP_TO_HIDE_PANIC) }
}

// ── 02 · Feed & Ad Declutter (6) ─────────────────────────────────────────────

@Suppress("unused")
val fbSponsoredPostFilterPatch = bytecodePatch(
    name = "Facebook Sponsored Post & Ad Filter",
    description = "Automatically hides Sponsored and Paid Partnership feed cards for a cleaner timeline. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.SPONSORED_FILTER) }
}

@Suppress("unused")
val fbMetaAiPurgePatch = bytecodePatch(
    name = "Facebook Meta AI Surface Purge",
    description = "Hides Meta AI search prompts, floating rings, and AI summary cards across Facebook. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.META_AI_PURGE) }
}

@Suppress("unused")
val fbPymkHiderPatch = bytecodePatch(
    name = "Facebook People You May Know Hider",
    description = "Hides People You May Know friend recommendation carousels in the main feed. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.PYMK_HIDER) }
}

@Suppress("unused")
val fbReelsStoriesShelfHiderPatch = bytecodePatch(
    name = "Facebook Reels & Stories Shelf Hider",
    description = "Hides Reels and Stories carousels inside the feed for distraction-free reading. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.REELS_STORIES_HIDER) }
}

@Suppress("unused")
val fbKeywordFilterPatch = bytecodePatch(
    name = "Facebook Custom Feed Keyword Filter",
    description = "Hides feed posts containing user-configured muted keywords. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.KEYWORD_FILTER) }
}

@Suppress("unused")
val fbBadgePromoSilencerPatch = bytecodePatch(
    name = "Facebook Notification Badge & Promo Silencer",
    description = "Suppresses red notification dots and promotional upsell banners on navigation tabs. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.BADGE_PROMO_SILENCER) }
}

// ── 03 · Appearance & UX (7) ─────────────────────────────────────────────────

@Suppress("unused")
val fbOledPureBlackPatch = bytecodePatch(
    name = "Facebook OLED Pure Black Canvas",
    description = "Applies a true #000000 pure black dark theme surface and system bars to save AMOLED battery. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.OLED_BLACK) }
}

@Suppress("unused")
val fbBedtimeDimmerPatch = bytecodePatch(
    name = "Facebook Bedtime Warm Dimmer",
    description = "Applies an adjustable warm night-reading screen filter overlay to reduce eye strain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.BEDTIME_DIMMER) }
}

@Suppress("unused")
val fbRefreshRate120HzPatch = bytecodePatch(
    name = "Facebook High Refresh Rate Unlocker",
    description = "Requests the highest supported display refresh rate (90/120/144Hz) for smooth feed scrolling. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.REFRESH_120HZ) }
}

@Suppress("unused")
val fbKeepScreenAwakePatch = bytecodePatch(
    name = "Facebook Keep Screen Awake Reader",
    description = "Prevents the screen from turning off while reading long posts or watching video. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.KEEP_SCREEN_AWAKE) }
}

@Suppress("unused")
val fbVideoAudioGuardPatch = bytecodePatch(
    name = "Facebook Video Auto-Mute & Volume Ceiling",
    description = "Caps sudden media volume spikes while scrolling auto-playing feed videos. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.VIDEO_AUDIO_GUARD) }
}

@Suppress("unused")
val fbDoomscrollGuardPatch = bytecodePatch(
    name = "Facebook Doomscroll Break Guard",
    description = "Shows a gentle focus break reminder when continuous browsing exceeds your configured threshold. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.DOOMSCROLL_GUARD) }
}

@Suppress("unused")
val fbDoubleBackExitPatch = bytecodePatch(
    name = "Facebook Double-Back Exit Confirmation",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental app exits. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.DOUBLE_BACK_EXIT) }
}

// ── 04 · Setup & Coexistence (3, default = false) ────────────────────────────

private val fbCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_FACEBOOK,
        title = "Clone package name",
        description = "Package name for side-by-side Facebook X0R installation.",
    )
    execute {
        val targetPkg = clonePkgOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_FACEBOOK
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
                    el.setAttribute("android:label", "Facebook X0R")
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
                            s.contains(PACKAGE_FACEBOOK) -> s.replace(PACKAGE_FACEBOOK, targetPkg)
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_FACEBOOK.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_FACEBOOK, targetPkg))
                    }
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val fbClonePackagePatch = bytecodePatch(
    name = "Facebook Side-by-Side Clone Package",
    description = "Renames package & authorities to com.facebook.katana.x0r ('Facebook X0R') so you can install alongside stock Facebook.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_SETUP)
    dependsOn(facebookSettingsHubPatch, fbCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.CLONE_PACKAGE) }
}

private val fbCustomNameManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Facebook X0R",
        title = "Custom app name",
        description = "Launcher display name for Facebook.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Facebook X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val fbCustomAppNamePatch = bytecodePatch(
    name = "Facebook Custom Launcher Label",
    description = "Changes Facebook's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_SETUP)
    dependsOn(facebookSettingsHubPatch, fbCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.CUSTOM_APP_NAME) }
}

private val fbPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val fbPlayStoreShieldPatch = bytecodePatch(
    name = "Facebook Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Facebook.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_SETUP)
    dependsOn(facebookSettingsHubPatch, fbPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markFacebookFeatureApplied(FacebookFeatureId.PLAY_STORE_SHIELD) }
}

// ── Wave 2 · Flagship App-Specific Enhancements ──────────────────────────────

@Suppress("unused")
val fbScreenshotDetectorShieldPatch = bytecodePatch(
    name = "Facebook Marketplace & Ads Screenshot Shield",
    description = "Hooks FBMarketplaceScreenshotDetectorModule.startObserving and addListener to prevent screenshot reporting. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.SCREENSHOT_DETECTOR_SHIELD)
        ensureFacebookScreenshotShieldHook()
    }
}

@Suppress("unused")
val fbSuggestedGroupsDeclutterPatch = bytecodePatch(
    name = "Facebook Suggested Feed & Groups Declutter",
    description = "Filters Suggested for you and Groups you might like algorithmic cards from the timeline. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.SUGGESTED_GROUPS_DECLUTTER)
    }
}

@Suppress("unused")
val fbAutoRefreshGuardPatch = bytecodePatch(
    name = "Facebook Auto-Refresh Resume Guard",
    description = "Preserves your reading scroll position when returning to Facebook from background apps. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.AUTO_REFRESH_GUARD)
    }
}

@Suppress("unused")
val fbQuickTextCopyPatch = bytecodePatch(
    name = "Facebook Comment & Post Quick Copy",
    description = "Enables native text selection across comments and posts for effortless copying. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.QUICK_TEXT_COPY)
    }
}

@Suppress("unused")
val fbReelsAutoMutePatch = bytecodePatch(
    name = "Facebook Story & Reels Auto-Mute Guard",
    description = "Keeps sudden Reels and Story audio tame when scrolling in quiet environments. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.REELS_AUTO_MUTE)
    }
}

// ── Wave 3 · Complete Community Flagship Suite ───────────────────────────────

@Suppress("unused")
val fbForceHdPhotoPatch = bytecodePatch(
    name = "Facebook Force HD Photo & Upload Quality",
    description = "Prefers high-resolution photo viewing and crisp upload quality on Wi-Fi and mobile data. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.FORCE_HD_PHOTO)
    }
}

@Suppress("unused")
val fbStealthTypingStorySeenPatch = bytecodePatch(
    name = "Facebook Story & Comment Stealth Guard",
    description = "Minimizes seen and typing presence leaks while viewing Stories and browsing comments. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.STEALTH_TYPING_STORY_SEEN)
    }
}

@Suppress("unused")
val fbDisableSwipeCameraReelsPatch = bytecodePatch(
    name = "Facebook Disable Accidental Swipe-to-Camera & Reels",
    description = "Prevents accidental horizontal swipes from opening Camera or Reels unexpectedly. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_SWIPE_CAMERA_REELS)
    }
}

@Suppress("unused")
val fbCommentSortNewestPatch = bytecodePatch(
    name = "Facebook Default Newest Comment Sort",
    description = "Prioritizes chronological newest comments instead of filtered Most Relevant sorting. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.COMMENT_SORT_NEWEST)
    }
}

// ── Wave 4 · Power-User & Deep Ergonomics Suite ──────────────────────────────

@Suppress("unused")
val fbSearchSuggestCleanerPatch = bytecodePatch(
    name = "Facebook Search Auto-Suggest & History Cleaner",
    description = "Reduces People Also Search For prompts and keeps the search surface clutter-free. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.SEARCH_SUGGEST_CLEANER)
    }
}

@Suppress("unused")
val fbHideActiveOnlineBarPatch = bytecodePatch(
    name = "Facebook Active Now Bar & Green Dot Hider",
    description = "Hides distracting Active Now presence bars and green online indicator dots. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_ACTIVE_ONLINE_BAR)
    }
}

@Suppress("unused")
val fbDisableFullscreenWatchJumpPatch = bytecodePatch(
    name = "Facebook Inline Video Watch-Feed Guard",
    description = "Keeps video viewing focused in place instead of pulling you into endless Watch loops. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_FULLSCREEN_WATCH_JUMP)
    }
}

@Suppress("unused")
val fbHideBoostSellerNagsPatch = bytecodePatch(
    name = "Facebook Boost Post & Marketplace Seller Nag Hider",
    description = "Hides repetitive Boost Post buttons and Marketplace shipping upsell cards. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_BOOST_SELLER_NAGS)
    }
}

@Suppress("unused")
val fbDomainPreviewToastPatch = bytecodePatch(
    name = "Facebook Clean Outbound Domain Preview Toast",
    description = "Displays the unwrapped target domain before handing external URLs to your browser. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.DOMAIN_PREVIEW_TOAST)
    }
}

// ── Wave 5 · Ultra-Refined QoL, Data-Saver & Accessibility ────────────────────

@Suppress("unused")
val fbHideMemoriesEventsCardsPatch = bytecodePatch(
    name = "Facebook Memories & Suggested Events Card Hider",
    description = "Hides On This Day memory cards and suggested event insertions from the top of the feed. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_MEMORIES_EVENTS_CARDS)
    }
}

@Suppress("unused")
val fbDisableInappNotifySoundPatch = bytecodePatch(
    name = "Facebook In-App Notification Sound & Buzz Guard",
    description = "Keeps browsing quiet by reducing jarring in-app notification chimes and buzzes. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_INAPP_NOTIFY_SOUND)
    }
}

@Suppress("unused")
val fbCompactComposerBarPatch = bytecodePatch(
    name = "Facebook Compact Story & Composer Bar Declutter",
    description = "Trims Create Room, Live, and extra composer shortcuts for a cleaner feed header. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.COMPACT_COMPOSER_BAR)
    }
}

@Suppress("unused")
val fbLowDataCellularSaverPatch = bytecodePatch(
    name = "Facebook Low-Data Cellular Feed Ergonomics",
    description = "Helps reduce heavy background media prefetch bursts when browsing on mobile data. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.LOW_DATA_CELLULAR_SAVER)
    }
}

// ── Wave 6 & 7 · Daily Practicality, Privacy & OLED Longevity ─────────────────

@Suppress("unused")
val fbHideReelsSponsoredOverlayPatch = bytecodePatch(
    name = "Facebook Reels Sponsored Overlay Cleaner",
    description = "Clears sponsored and shopping badge overlays on the lower corner of Reels playback. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_REELS_SPONSORED_OVERLAY)
    }
}

@Suppress("unused")
val fbDisableLiveScrollAudioPatch = bytecodePatch(
    name = "Facebook Live Video Scroll Audio Mute",
    description = "Keeps live videos silent while scrolling past them in the main feed. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_LIVE_SCROLL_AUDIO)
    }
}

@Suppress("unused")
val fbClipboardLinkCleanerPatch = bytecodePatch(
    name = "Facebook Share Link Tracking Guard",
    description = "Ensures copied and shared Facebook links stay free of fbclid and mibextid trackers. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.CLIPBOARD_LINK_CLEANER)
    }
}

@Suppress("unused")
val fbDisableSearchVideoAutoplayPatch = bytecodePatch(
    name = "Facebook Search Results Video Auto-Play Saver",
    description = "Prevents video previews in search results from auto-playing and causing scroll lag. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_MEDIA_UX)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.DISABLE_SEARCH_VIDEO_AUTOPLAY)
    }
}

@Suppress("unused")
val fbHideCreatorFollowCardsPatch = bytecodePatch(
    name = "Facebook People You May Follow Creator Hider",
    description = "Removes People You May Follow creator carousels from the timeline. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_FEED)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.HIDE_CREATOR_FOLLOW_CARDS)
    }
}

@Suppress("unused")
val fbCommentPhishingLinkGuardPatch = bytecodePatch(
    name = "Facebook Comment & Live Link Phishing Shield",
    description = "Protects against suspicious shortened and Punycode scam URLs posted in comments. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markFacebookFeatureApplied(FacebookFeatureId.COMMENT_PHISHING_LINK_GUARD)
    }
}
