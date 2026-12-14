/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/hypic/HypicPatches.kt

package app.zaxor.patches.hypic

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.hypic.shared.HypicConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.hypic.shared.HypicConstants.CATEGORY_PRIVACY
import app.zaxor.patches.hypic.shared.HypicConstants.CATEGORY_SETTINGS
import app.zaxor.patches.hypic.shared.HypicConstants.CATEGORY_SETUP
import app.zaxor.patches.hypic.shared.HypicConstants.CATEGORY_UX
import app.zaxor.patches.hypic.shared.HypicConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.hypic.shared.HypicConstants.COMPATIBILITY
import app.zaxor.patches.hypic.shared.HypicConstants.EXTENSION_FILE
import app.zaxor.patches.hypic.shared.HypicConstants.PACKAGE_NAME
import app.zaxor.patches.hypic.shared.HypicConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.hypic.shared.HypicFeatureId
import app.zaxor.patches.hypic.shared.ensureHypicAppCreateHook
import app.zaxor.patches.hypic.shared.markHypicFeatureApplied
import app.zaxor.patches.hypic.shared.ensureHypicBannerAdSwitchHook
import app.zaxor.patches.hypic.shared.ensureHypicWatermarkHook
import org.w3c.dom.Element

private val hpSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Hypic X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-hypic")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

@Suppress("unused")
val hpSettingsHubPatch = bytecodePatch(
    name = "Hypic Aurora Control Hub",
    description = "Installs the exclusive Aurora v6.0 Control Hub inside Hypic Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(hpSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureHypicAppCreateHook()
        markHypicFeatureApplied(HypicFeatureId.SETTINGS_HUB)
    }
}

@Suppress("unused")
val hpBannerAdSwitchBlockerPatch = bytecodePatch(
    name = "Hypic Album & Gallery Banner Ad Blocker",
    description = "Hooks AlbumBannerAdSwitch and GalleryBannerAdSwitch getters to disable in-gallery banner ads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.BANNER_AD_SWITCH_BLOCKER)
        ensureHypicBannerAdSwitchHook()
    }
}

@Suppress("unused")
val hpLinkSanitizerPatch = bytecodePatch(
    name = "Hypic Tracking Link Sanitizer",
    description = "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Hypic. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.LINK_SANITIZER)
    }
}

@Suppress("unused")
val hpAntiphishingGuardPatch = bytecodePatch(
    name = "Hypic Anti-Phishing & Punycode Guard",
    description = "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Hypic. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.ANTIPHISHING_GUARD)
    }
}

@Suppress("unused")
val hpTelemetryShieldPatch = bytecodePatch(
    name = "Hypic Telemetry & Analytics Shield",
    description = "Suppresses background advertising-ID and analytics telemetry signals in Hypic. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.TELEMETRY_SHIELD)
    }
}

@Suppress("unused")
val hpBiometricAppLockPatch = bytecodePatch(
    name = "Hypic Biometric Vault App Lock",
    description = "Protects Hypic behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.BIOMETRIC_APP_LOCK)
    }
}

@Suppress("unused")
val hpRecentsPrivacyVeilPatch = bytecodePatch(
    name = "Hypic Recents & Screenshot Privacy Veil",
    description = "Applies FLAG_SECURE to blank Hypic previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.RECENTS_PRIVACY_VEIL)
    }
}

@Suppress("unused")
val hpFlipToHidePanicPatch = bytecodePatch(
    name = "Hypic Flip-to-Hide Panic Shield",
    description = "Placing your phone face-down instantly covers Hypic with an opaque black privacy veil. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.FLIP_TO_HIDE_PANIC)
    }
}

@Suppress("unused")
val hpOledBlackPatch = bytecodePatch(
    name = "Hypic OLED Pure Black Canvas",
    description = "Applies a true #000000 pure black canvas and system bars in dark mode on Hypic. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.OLED_BLACK)
    }
}

@Suppress("unused")
val hpBedtimeDimmerPatch = bytecodePatch(
    name = "Hypic Bedtime Warm Dimmer",
    description = "Applies an adjustable warm night screen overlay inside Hypic to reduce eye strain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.BEDTIME_DIMMER)
    }
}

@Suppress("unused")
val hpRefresh120hzPatch = bytecodePatch(
    name = "Hypic High Refresh Rate Unlocker",
    description = "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Hypic. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.REFRESH_120HZ)
    }
}

@Suppress("unused")
val hpKeepScreenAwakePatch = bytecodePatch(
    name = "Hypic Keep Screen Awake Guard",
    description = "Prevents the display from sleeping while actively using Hypic. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.KEEP_SCREEN_AWAKE)
    }
}

@Suppress("unused")
val hpDoubleBackExitPatch = bytecodePatch(
    name = "Hypic Double-Back Exit Confirmation",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental exits in Hypic. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.DOUBLE_BACK_EXIT)
    }
}

private val hpCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Hypic X0R installation.",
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
                    el.setAttribute("android:label", "Hypic X0R")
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
val hpClonePackagePatch = bytecodePatch(
    name = "Hypic Side-by-Side Clone Package",
    description = "Renames package & authorities to com.xt.retouchoversea.x0r ('Hypic X0R') so you can install alongside stock Hypic.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(hpSettingsHubPatch, hpCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markHypicFeatureApplied(HypicFeatureId.CLONE_PACKAGE) }
}

private val hpCustomNameManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Hypic X0R",
        title = "Custom app name",
        description = "Launcher display name for Hypic.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Hypic X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val hpCustomAppNamePatch = bytecodePatch(
    name = "Hypic Custom Launcher Label",
    description = "Changes Hypic's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(hpSettingsHubPatch, hpCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markHypicFeatureApplied(HypicFeatureId.CUSTOM_APP_NAME) }
}

private val hpPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val hpPlayStoreShieldPatch = bytecodePatch(
    name = "Hypic Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Hypic.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(hpSettingsHubPatch, hpPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markHypicFeatureApplied(HypicFeatureId.PLAY_STORE_SHIELD) }
}

// ── Wave 2 · Flagship App-Specific Enhancements ──────────────────────────────

@Suppress("unused")
val hpExportWatermarkGuardPatch = bytecodePatch(
    name = "Hypic Export Watermark Guard",
    description = "Hooks VEWatermarkParam entities getter/setter to keep exported photos clean. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.EXPORT_WATERMARK_GUARD)
        ensureHypicWatermarkHook()
    }
}

@Suppress("unused")
val hpVipPopupDeclutterPatch = bytecodePatch(
    name = "Hypic VIP & Template Popup Declutter",
    description = "Hides intrusive VIP subscription and template promo banners in the editor. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.VIP_POPUP_DECLUTTER)
    }
}

@Suppress("unused")
val hpExportCacheCleanerPatch = bytecodePatch(
    name = "Hypic AI Filter Cache Auto-Cleaner",
    description = "Safely trims stale temporary AI filter cache while preserving all user photos. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.EXPORT_CACHE_CLEANER)
    }
}

@Suppress("unused")
val hpStudioVolumeGuardPatch = bytecodePatch(
    name = "Hypic Studio Night Volume Guard",
    description = "Keeps preview sound effects capped while editing photos at night. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.STUDIO_VOLUME_GUARD)
    }
}

// ── Wave 3 · Complete Community Flagship Suite ───────────────────────────────

@Suppress("unused")
val hpExifGpsPrivacyScrubberPatch = bytecodePatch(
    name = "Hypic Export EXIF & GPS Privacy Scrubber",
    description = "Protects location privacy by scrubbing sensitive GPS and device tags from exported photos. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.EXIF_GPS_PRIVACY_SCRUBBER)
    }
}

@Suppress("unused")
val hpLosslessExportQualityLockPatch = bytecodePatch(
    name = "Hypic High-Quality Export Preset Guard",
    description = "Prioritizes maximum sharpness and minimal compression when saving portraits. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.LOSSLESS_EXPORT_QUALITY_LOCK)
    }
}

@Suppress("unused")
val hpSplitBeforeAfterComparatorPatch = bytecodePatch(
    name = "Hypic Smooth 120Hz Before/After Comparator",
    description = "Keeps the editor canvas locked at peak display refresh rate for crisp comparisons. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.SPLIT_BEFORE_AFTER_COMPARATOR)
    }
}

@Suppress("unused")
val hpPreserveOriginalTimestampPatch = bytecodePatch(
    name = "Hypic Preserve Original Photo Timestamp",
    description = "Helps maintain chronological gallery ordering for edited photos. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.PRESERVE_ORIGINAL_TIMESTAMP)
    }
}

// ── Wave 4 · Power-User & Deep Ergonomics Suite ──────────────────────────────

@Suppress("unused")
val hpHideDiscoverCommunityPatch = bytecodePatch(
    name = "Hypic Discover & Community Feed Tab Hider",
    description = "Keeps Hypic focused 100% on photo editing by hiding distracting community feeds. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.HIDE_DISCOVER_COMMUNITY)
    }
}

@Suppress("unused")
val hpGoldenRatioCropGridPatch = bytecodePatch(
    name = "Hypic Rule-of-Thirds & Golden-Ratio Guide",
    description = "Adds an opt-in composition overlay to align portraits with studio precision. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.GOLDEN_RATIO_CROP_GRID)
    }
}

@Suppress("unused")
val hpDuplicateSaveGuardPatch = bytecodePatch(
    name = "Hypic Duplicate Export Copy Guard",
    description = "Prevents gallery clutter from accidental repeated saves of the same edit. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.DUPLICATE_SAVE_GUARD)
    }
}

@Suppress("unused")
val hpSrgbColorDimmerBypassPatch = bytecodePatch(
    name = "Hypic Color-Accurate sRGB Night Dimmer Bypass",
    description = "Temporarily pauses warm screen tint during color grading so tones stay accurate. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.SRGB_COLOR_DIMMER_BYPASS)
    }
}

// ── Wave 5 · Ultra-Refined QoL, Data-Saver & Accessibility ────────────────────

@Suppress("unused")
val hpHideAiAvatarPromosPatch = bytecodePatch(
    name = "Hypic Paid AI Avatar & Yearbook Banner Hider",
    description = "Removes intrusive AI Avatar and Yearbook upsell cards from the launch hub. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.HIDE_AI_AVATAR_PROMOS)
    }
}

@Suppress("unused")
val hpDisableGestureTooltipsPatch = bytecodePatch(
    name = "Hypic Editor Gesture Hint & Tooltip Silencer",
    description = "Hides repetitive pinch-and-drag onboarding tooltips inside the photo editor. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.DISABLE_GESTURE_TOOLTIPS)
    }
}

@Suppress("unused")
val hpCleanExportFolderGuardPatch = bytecodePatch(
    name = "Hypic Organized Export Gallery Hygiene",
    description = "Keeps edited exports tidy alongside cache pruning for a clean gallery. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.CLEAN_EXPORT_FOLDER_GUARD)
    }
}

@Suppress("unused")
val hpLongEditEyebreakGuardPatch = bytecodePatch(
    name = "Hypic 30-Minute Eye-Break & OLED Border Saver",
    description = "Reminds you to rest your eyes during detailed retouching sessions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.LONG_EDIT_EYEBREAK_GUARD)
    }
}

// ── Wave 6 & 7 · Daily Practicality, Privacy & OLED Longevity ─────────────────

@Suppress("unused")
val hpDisableCloudStickerPreloadPatch = bytecodePatch(
    name = "Hypic Unused Cloud Sticker Preload Saver",
    description = "Helps minimize unnecessary background asset bloat and keeps storage lean. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.DISABLE_CLOUD_STICKER_PRELOAD)
    }
}

@Suppress("unused")
val hpPortraitSharpnessFocusPatch = bytecodePatch(
    name = "Hypic Portrait 1:1 Sharpness Canvas Focus",
    description = "Keeps the photo canvas crisp at maximum display refresh rate during fine retouching. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.PORTRAIT_SHARPNESS_FOCUS)
    }
}

@Suppress("unused")
val hpHideTiktokCapcutCrosspromoPatch = bytecodePatch(
    name = "Hypic Export TikTok & CapCut Cross-Promo Hider",
    description = "Removes post-export cross-promotion banners so saved photos finish cleanly. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.HIDE_TIKTOK_CAPCUT_CROSSPROMO)
    }
}

@Suppress("unused")
val hpHideTrendingLaunchCarouselPatch = bytecodePatch(
    name = "Hypic Launch Trending Templates Carousel Hider",
    description = "Trims trending template carousels on launch so you reach your gallery faster. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.HIDE_TRENDING_LAUNCH_CAROUSEL)
    }
}

@Suppress("unused")
val hpAspectRatioExportGuardPatch = bytecodePatch(
    name = "Hypic Original Aspect-Ratio Export Guard",
    description = "Supports clean framing without accidental social auto-crop surprises. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.ASPECT_RATIO_EXPORT_GUARD)
    }
}

@Suppress("unused")
val hpUndoStackRamHygienePatch = bytecodePatch(
    name = "Hypic High-Res Multi-Layer Memory Hygiene",
    description = "Pairs cache hygiene with smooth high-refresh responsiveness on large photos. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.UNDO_STACK_RAM_HYGIENE)
    }
}
