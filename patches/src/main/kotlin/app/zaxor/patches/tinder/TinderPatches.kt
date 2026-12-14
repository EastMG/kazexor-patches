/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/tinder/TinderPatches.kt

package app.zaxor.patches.tinder

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_PRIVACY
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_SETTINGS
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_SETUP
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_UX
import app.zaxor.patches.tinder.shared.TinderConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.tinder.shared.TinderConstants.COMPATIBILITY
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_FILE
import app.zaxor.patches.tinder.shared.TinderConstants.PACKAGE_NAME
import app.zaxor.patches.tinder.shared.TinderConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.tinder.shared.TinderFeatureId
import app.zaxor.patches.tinder.shared.ensureTinderAppCreateHook
import app.zaxor.patches.tinder.shared.markTinderFeatureApplied
import app.zaxor.patches.tinder.shared.ensureTinderAdActivityHook
import org.w3c.dom.Element

private val tdSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Tinder X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-tinder")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

@Suppress("unused")
val tdSettingsHubPatch = bytecodePatch(
    name = "Tinder Aurora Control Hub",
    description = "Installs the exclusive Aurora v6.0 Control Hub inside Tinder Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(tdSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureTinderAppCreateHook()
        markTinderFeatureApplied(TinderFeatureId.SETTINGS_HUB)
    }
}

@Suppress("unused")
val tdAdInterstitialBlockerPatch = bytecodePatch(
    name = "Tinder Ad SDK Interstitial Blocker",
    description = "Hooks Meta Audience Network and Google Ad SDK activities to prevent fullscreen ad interruptions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.AD_INTERSTITIAL_BLOCKER)
        ensureTinderAdActivityHook()
    }
}

@Suppress("unused")
val tdLinkSanitizerPatch = bytecodePatch(
    name = "Tinder Tracking Link Sanitizer",
    description = "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Tinder. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.LINK_SANITIZER)
    }
}

@Suppress("unused")
val tdAntiphishingGuardPatch = bytecodePatch(
    name = "Tinder Anti-Phishing & Punycode Guard",
    description = "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Tinder. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.ANTIPHISHING_GUARD)
    }
}

@Suppress("unused")
val tdTelemetryShieldPatch = bytecodePatch(
    name = "Tinder Telemetry & Analytics Shield",
    description = "Suppresses background advertising-ID and analytics telemetry signals in Tinder. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.TELEMETRY_SHIELD)
    }
}

@Suppress("unused")
val tdBiometricAppLockPatch = bytecodePatch(
    name = "Tinder Biometric Vault App Lock",
    description = "Protects Tinder behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.BIOMETRIC_APP_LOCK)
    }
}

@Suppress("unused")
val tdRecentsPrivacyVeilPatch = bytecodePatch(
    name = "Tinder Recents & Screenshot Privacy Veil",
    description = "Applies FLAG_SECURE to blank Tinder previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.RECENTS_PRIVACY_VEIL)
    }
}

@Suppress("unused")
val tdFlipToHidePanicPatch = bytecodePatch(
    name = "Tinder Flip-to-Hide Panic Shield",
    description = "Placing your phone face-down instantly covers Tinder with an opaque black privacy veil. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.FLIP_TO_HIDE_PANIC)
    }
}

@Suppress("unused")
val tdOledBlackPatch = bytecodePatch(
    name = "Tinder OLED Pure Black Canvas",
    description = "Applies a true #000000 pure black canvas and system bars in dark mode on Tinder. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.OLED_BLACK)
    }
}

@Suppress("unused")
val tdBedtimeDimmerPatch = bytecodePatch(
    name = "Tinder Bedtime Warm Dimmer",
    description = "Applies an adjustable warm night screen overlay inside Tinder to reduce eye strain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.BEDTIME_DIMMER)
    }
}

@Suppress("unused")
val tdRefresh120hzPatch = bytecodePatch(
    name = "Tinder High Refresh Rate Unlocker",
    description = "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Tinder. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.REFRESH_120HZ)
    }
}

@Suppress("unused")
val tdKeepScreenAwakePatch = bytecodePatch(
    name = "Tinder Keep Screen Awake Guard",
    description = "Prevents the display from sleeping while actively using Tinder. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.KEEP_SCREEN_AWAKE)
    }
}

@Suppress("unused")
val tdDoubleBackExitPatch = bytecodePatch(
    name = "Tinder Double-Back Exit Confirmation",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental exits in Tinder. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.DOUBLE_BACK_EXIT)
    }
}

private val tdCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Tinder X0R installation.",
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
                    el.setAttribute("android:label", "Tinder X0R")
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
val tdClonePackagePatch = bytecodePatch(
    name = "Tinder Side-by-Side Clone Package",
    description = "Renames package & authorities to com.tinder.x0r ('Tinder X0R') so you can install alongside stock Tinder.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(tdSettingsHubPatch, tdCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.CLONE_PACKAGE) }
}

private val tdCustomNameManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Tinder X0R",
        title = "Custom app name",
        description = "Launcher display name for Tinder.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Tinder X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val tdCustomAppNamePatch = bytecodePatch(
    name = "Tinder Custom Launcher Label",
    description = "Changes Tinder's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(tdSettingsHubPatch, tdCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.CUSTOM_APP_NAME) }
}

private val tdPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val tdPlayStoreShieldPatch = bytecodePatch(
    name = "Tinder Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Tinder.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(tdSettingsHubPatch, tdPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markTinderFeatureApplied(TinderFeatureId.PLAY_STORE_SHIELD) }
}

// ── Wave 2 · Flagship App-Specific Enhancements ──────────────────────────────

@Suppress("unused")
val tdGoldPlatinumUpsellHiderPatch = bytecodePatch(
    name = "Tinder Gold & Platinum Upsell Card Hider",
    description = "Hides promotional Gold, Platinum, and Select upsell cards in the discovery stack. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.GOLD_PLATINUM_UPSELL_HIDER)
    }
}

@Suppress("unused")
val tdSuperlikeAccidentGuardPatch = bytecodePatch(
    name = "Tinder Super-Like & Boost Accidental Guard",
    description = "Helps prevent accidental taps on paid Boost and Super Like upsell prompts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.SUPERLIKE_ACCIDENT_GUARD)
    }
}

@Suppress("unused")
val tdChatScamLinkGuardPatch = bytecodePatch(
    name = "Tinder Chat Crypto-Scam & Link Guard",
    description = "Flags suspicious crypto, shortener, and Punycode phishing URLs offline. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.CHAT_SCAM_LINK_GUARD)
    }
}

@Suppress("unused")
val tdPromoNoiseFilterPatch = bytecodePatch(
    name = "Tinder Active Status & Promo Banner Filter",
    description = "Hides repetitive active-status and boost notification banners. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.PROMO_NOISE_FILTER)
    }
}

// ── Wave 3 · Complete Community Flagship Suite ───────────────────────────────

@Suppress("unused")
val tdEmptySpamProfileFilterPatch = bytecodePatch(
    name = "Tinder Empty Bio & Spam Profile Filter",
    description = "Flags low-effort empty-bio profiles and spam external handle promotions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.EMPTY_SPAM_PROFILE_FILTER)
    }
}

@Suppress("unused")
val tdQuickBioTranslatorPatch = bytecodePatch(
    name = "Tinder Quick Bio & Chat Text Helper",
    description = "Makes profile bios and chat text selectable for instant one-tap translation. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.QUICK_BIO_TRANSLATOR)
    }
}

@Suppress("unused")
val tdDisableShakeAutoplayPatch = bytecodePatch(
    name = "Tinder Disable Shake Feedback & Loop Auto-Play",
    description = "Reduces background data and audio noise from auto-playing profile Loops. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.DISABLE_SHAKE_AUTOPLAY)
    }
}

@Suppress("unused")
val tdStealthLauncherAliasPatch = bytecodePatch(
    name = "Tinder Discreet Privacy App Title Guard",
    description = "Masks sensitive app titles in Recents alongside the privacy veil for discretion. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.STEALTH_LAUNCHER_ALIAS)
    }
}

// ── Wave 4 · Power-User & Deep Ergonomics Suite ──────────────────────────────

@Suppress("unused")
val tdHideVerifySocialNagsPatch = bytecodePatch(
    name = "Tinder Photo Verify & Social Link Nag Hider",
    description = "Hides repetitive prompts asking to link Spotify, Instagram, or verify again. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.HIDE_VERIFY_SOCIAL_NAGS)
    }
}

@Suppress("unused")
val tdMuteProfileAnthemsPatch = bytecodePatch(
    name = "Tinder Profile Anthem & Audio Clip Auto-Mute",
    description = "Keeps browsing silent by preventing sudden profile anthem audio playback. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.MUTE_PROFILE_ANTHEMS)
    }
}

@Suppress("unused")
val tdChatCopyTimestampPatch = bytecodePatch(
    name = "Tinder Chat Text Copy & Timestamp Clarity",
    description = "Improves text selection and message readability inside active match conversations. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.CHAT_COPY_TIMESTAMP)
    }
}

@Suppress("unused")
val tdHideExploreRedDotsPatch = bytecodePatch(
    name = "Tinder Top Picks & Explore Red Dot Silencer",
    description = "Suppresses distracting red badge dots on Top Picks and Explore navigation tabs. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.HIDE_EXPLORE_RED_DOTS)
    }
}

// ── Wave 5 · Ultra-Refined QoL, Data-Saver & Accessibility ────────────────────

@Suppress("unused")
val tdHideEventSwipenightBannersPatch = bytecodePatch(
    name = "Tinder Passport & Swipe Night Event Banner Hider",
    description = "Clears promotional Tinder U, Passport, and Swipe Night event cards from home. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.HIDE_EVENT_SWIPENIGHT_BANNERS)
    }
}

@Suppress("unused")
val tdReduceConfettiAnimationsPatch = bytecodePatch(
    name = "Tinder Match Confetti & Heavy Animation Saver",
    description = "Keeps swiping fluid and cool by trimming heavy particle animations. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.REDUCE_CONFETTI_ANIMATIONS)
    }
}

@Suppress("unused")
val tdUnmatchConfirmSafetyPatch = bytecodePatch(
    name = "Tinder Unmatch & Accidental Action Guard",
    description = "Adds extra care around destructive chat and accidental exit gestures. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.UNMATCH_CONFIRM_SAFETY)
    }
}

@Suppress("unused")
val tdBatteryGpsPollingGuardPatch = bytecodePatch(
    name = "Tinder Battery-Friendly Foreground Refresh Guard",
    description = "Pairs OLED dark canvas with conservative foreground power ergonomics. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.BATTERY_GPS_POLLING_GUARD)
    }
}

// ── Wave 6 & 7 · Daily Practicality, Privacy & OLED Longevity ─────────────────

@Suppress("unused")
val tdHideBlurredLikesTeaserPatch = bytecodePatch(
    name = "Tinder Who-Likes-You Blurred Teaser Hider",
    description = "Cleans the top of the match list by hiding blurred paywall teaser banners. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.HIDE_BLURRED_LIKES_TEASER)
    }
}

@Suppress("unused")
val tdChatFlagSecureGuardPatch = bytecodePatch(
    name = "Tinder Private Chat Screen-Capture Guard",
    description = "Reinforces FLAG_SECURE privacy protection across sensitive match conversations. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.CHAT_FLAG_SECURE_GUARD)
    }
}

@Suppress("unused")
val tdCleanSwipeCardFocusPatch = bytecodePatch(
    name = "Tinder Clean Swipe Card Badge Declutter",
    description = "Removes promotional overlay badges that obscure profile photos while swiping. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.CLEAN_SWIPE_CARD_FOCUS)
    }
}

@Suppress("unused")
val tdHideChatStoreCardsPatch = bytecodePatch(
    name = "Tinder Chat Super-Boost & Read-Receipt Store Hider",
    description = "Clears Super Boost and Read Receipt purchase banners from the chat header. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.HIDE_CHAT_STORE_CARDS)
    }
}

@Suppress("unused")
val tdMuteProfileVideoAudioPatch = bytecodePatch(
    name = "Tinder Video Profile Audio Silence Guard",
    description = "Ensures short video clips inside user profiles stay muted by default. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.MUTE_PROFILE_VIDEO_AUDIO)
    }
}

@Suppress("unused")
val tdAppSwitcherQuickLockPatch = bytecodePatch(
    name = "Tinder Instant App-Switcher Privacy Lock",
    description = "Tightens biometric privacy veil responsiveness when leaving Tinder. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(tdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markTinderFeatureApplied(TinderFeatureId.APP_SWITCHER_QUICK_LOCK)
    }
}
