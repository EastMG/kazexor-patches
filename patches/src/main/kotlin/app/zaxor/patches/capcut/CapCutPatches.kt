/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/capcut/CapCutPatches.kt
// Kotlin / Morphe Patcher / 22 Clean-Room Modular Patches for CapCut 20.5.0

package app.zaxor.patches.capcut

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_PRIVACY
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_SETTINGS
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_SETUP
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_STUDIO
import app.zaxor.patches.capcut.shared.CapCutConstants.CLONE_PACKAGE_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.COMPATIBILITY_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_FILE
import app.zaxor.patches.capcut.shared.CapCutConstants.PACKAGE_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.capcut.shared.CapCutFeatureId
import app.zaxor.patches.capcut.shared.ensureCapCutAppCreateHook
import app.zaxor.patches.capcut.shared.ensureSplashAndAdActivityHook
import app.zaxor.patches.capcut.shared.ensureWatermarkConfigGuardHook
import app.zaxor.patches.capcut.shared.markCapCutFeatureApplied
import app.zaxor.patches.capcut.shared.ensurePainterWatermarkHook
import org.w3c.dom.Element

private val capCutSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "CapCut X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-capcut")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

@Suppress("unused")
val capCutSettingsHubPatch = bytecodePatch(
    name = "CapCut Aurora Control Hub",
    description = "Installs the exclusive Aurora v6.0 Control Hub inside CapCut Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SETTINGS)
    dependsOn(capCutSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureCapCutAppCreateHook()
        markCapCutFeatureApplied(CapCutFeatureId.SETTINGS_HUB)
    }
}

// ── 01 · Ad-Free & Declutter (6) ─────────────────────────────────────────────

@Suppress("unused")
val ccSplashAdSkipperPatch = bytecodePatch(
    name = "CapCut Hot-Start Splash Ad Skipper",
    description = "Immediately finishes HotStartSplashAdActivity so CapCut opens straight to your projects without splash ads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.SPLASH_AD_SKIPPER)
        ensureSplashAndAdActivityHook()
    }
}

@Suppress("unused")
val ccCleanEndingGuardPatch = bytecodePatch(
    name = "CapCut Clean Ending & Watermark Guard",
    description = "Hooks GeneratorRemoveWatermarkConfig export/use checks to keep your editing and export workflow clutter-free. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.CLEAN_ENDING_GUARD)
        ensureWatermarkConfigGuardHook()
    }
}

@Suppress("unused")
val ccUpsellDeclutterPatch = bytecodePatch(
    name = "CapCut Template & Upsell Banner Declutter",
    description = "Hides intrusive promotional popups and upsell banners across the CapCut studio workspace. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.UPSELL_DECLUTTER)
        ensureSplashAndAdActivityHook()
    }
}

@Suppress("unused")
val ccTelemetryFirewallPatch = bytecodePatch(
    name = "CapCut Telemetry & Analytics Firewall",
    description = "Suppresses background analytics telemetry beacons and strips tracking flags from shared links. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.TELEMETRY_FIREWALL) }
}

@Suppress("unused")
val ccLinkPhishingGuardPatch = bytecodePatch(
    name = "CapCut Link Tracking & Phishing Guard",
    description = "Strips utm_*, tt_*, and share_id tracking params from shared template links and flags Punycode/raw-IP phishing URLs offline. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.LINK_PHISHING_GUARD) }
}

@Suppress("unused")
val ccStorageCacheCleanerPatch = bytecodePatch(
    name = "CapCut Storage & Draft Cache Cleaner",
    description = "Safely cleans temporary cache files on launch while strictly preserving all user video project drafts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.STORAGE_CACHE_CLEANER) }
}

// ── 02 · Studio & Hardware (9) ───────────────────────────────────────────────

@Suppress("unused")
val ccHighRefreshTimelinePatch = bytecodePatch(
    name = "CapCut High Refresh Rate Timeline",
    description = "Requests the highest display refresh rate (90/120/144Hz) for ultra-smooth timeline scrubbing and preview playback. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.REFRESH_120HZ) }
}

@Suppress("unused")
val ccKeepAwakeExportPatch = bytecodePatch(
    name = "CapCut Keep Screen Awake During Export",
    description = "Keeps the screen awake during long 4K/60fps renders so exports never stall in the background. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.KEEP_AWAKE_EXPORT) }
}

@Suppress("unused")
val ccOledPureBlackStudioPatch = bytecodePatch(
    name = "CapCut OLED Pure Black Studio",
    description = "Applies a true #000000 OLED canvas and system bars to reduce battery drain during long edits. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.OLED_STUDIO) }
}

@Suppress("unused")
val ccNightEditorDimmerPatch = bytecodePatch(
    name = "CapCut Night Editor Warm Dimmer",
    description = "Applies an adjustable warm night-editing screen filter overlay to reduce eye strain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.NIGHT_DIMMER) }
}

@Suppress("unused")
val ccAudioVolumeCeilingPatch = bytecodePatch(
    name = "CapCut Audio Preview Volume Ceiling",
    description = "Caps sudden timeline audio preview volume spikes to protect your ears during editing. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.AUDIO_VOLUME_CEILING) }
}

@Suppress("unused")
val ccExportHapticAlertPatch = bytecodePatch(
    name = "CapCut Export Completion Haptic & Toast",
    description = "Triggers subtle haptic feedback when returning from long video export sessions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.EXPORT_HAPTIC_ALERT) }
}

@Suppress("unused")
val ccSafeZoneFramingGridPatch = bytecodePatch(
    name = "CapCut Safe-Zone Framing Grid Overlay",
    description = "Displays an opt-in rule-of-thirds and TikTok/Reels 9:16 safe-zone guide overlay inside the editor so captions never get covered by UI buttons. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.SAFE_ZONE_OVERLAY) }
}

@Suppress("unused")
val ccFocusSessionTimerPatch = bytecodePatch(
    name = "CapCut Focus Session Timer",
    description = "Shows a gentle eye-break reminder during long video editing marathons. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.FOCUS_TIMER) }
}

@Suppress("unused")
val ccDoubleBackExitPatch = bytecodePatch(
    name = "CapCut Double-Back Exit Protection",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental exits while editing. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.DOUBLE_BACK_EXIT) }
}

// ── 03 · Privacy & Vault (3) ─────────────────────────────────────────────────

@Suppress("unused")
val ccBiometricVaultLockPatch = bytecodePatch(
    name = "CapCut Biometric Project Vault Lock",
    description = "Protects confidential video drafts behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection (immune to Safe Mode). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.BIOMETRIC_VAULT_LOCK) }
}

@Suppress("unused")
val ccRecentsCaptureShieldPatch = bytecodePatch(
    name = "CapCut Recents & Screen Capture Shield",
    description = "Applies FLAG_SECURE to blank unreleased client edits in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.RECENTS_CAPTURE_SHIELD) }
}

@Suppress("unused")
val ccFlipToHideCurtainPatch = bytecodePatch(
    name = "CapCut Flip-to-Hide Privacy Curtain",
    description = "Placing your phone face-down instantly covers confidential active edits with an opaque black curtain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.FLIP_TO_HIDE_CURTAIN) }
}

// ── 04 · Setup & Coexistence (3, default = false) ────────────────────────────

private val ccCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_CAPCUT,
        title = "Clone package name",
        description = "Package name for side-by-side CapCut X0R installation.",
    )
    execute {
        val targetPkg = clonePkgOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_CAPCUT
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
                    el.setAttribute("android:label", "CapCut X0R")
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
                            s.contains(PACKAGE_CAPCUT) -> s.replace(PACKAGE_CAPCUT, targetPkg)
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_CAPCUT.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_CAPCUT, targetPkg))
                    }
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val ccClonePackagePatch = bytecodePatch(
    name = "CapCut Side-by-Side Clone Package",
    description = "Renames package & authorities to com.lemon.lvoverseas.x0r ('CapCut X0R') so you can install alongside stock CapCut.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SETUP)
    dependsOn(capCutSettingsHubPatch, ccCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.CLONE_PACKAGE) }
}

private val ccCustomNameManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "CapCut X0R",
        title = "Custom app name",
        description = "Launcher display name for CapCut.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "CapCut X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val ccCustomAppNamePatch = bytecodePatch(
    name = "CapCut Custom Launcher Label",
    description = "Changes CapCut's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SETUP)
    dependsOn(capCutSettingsHubPatch, ccCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.CUSTOM_APP_NAME) }
}

private val ccPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val ccPlayStoreShieldPatch = bytecodePatch(
    name = "CapCut Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched CapCut.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_SETUP)
    dependsOn(capCutSettingsHubPatch, ccPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.PLAY_STORE_SHIELD) }
}

// ── Wave 2 · Flagship App-Specific Enhancements ──────────────────────────────

@Suppress("unused")
val ccWatermarkFilterSuppressorPatch = bytecodePatch(
    name = "CapCut Fullscreen Watermark Filter Suppressor",
    description = "Structurally hooks PainterLayerImpl WaterMarkConfig application to suppress intrusive watermark filters. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.WATERMARK_FILTER_SUPPRESSOR)
        ensurePainterWatermarkHook()
    }
}

@Suppress("unused")
val ccEndingClipAutoSkipPatch = bytecodePatch(
    name = "CapCut Default Ending Clip Auto-Skip",
    description = "Suppresses default outro ending clip reminders inside new project timelines. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.ENDING_CLIP_AUTO_SKIP)
    }
}

@Suppress("unused")
val ccTemplatePreviewMutePatch = bytecodePatch(
    name = "CapCut Template Preview Auto-Mute",
    description = "Keeps template browser previews quiet so loud music does not blast unexpectedly. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.TEMPLATE_PREVIEW_MUTE)
    }
}

@Suppress("unused")
val ccCloudSyncNagSilencerPatch = bytecodePatch(
    name = "CapCut Cloud Draft Upload Nag Silencer",
    description = "Hides repetitive cloud storage full and draft upload upsell banners. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.CLOUD_SYNC_NAG_SILENCER)
    }
}

@Suppress("unused")
val ccRenderCachePrunerPatch = bytecodePatch(
    name = "CapCut Render Cache Auto-Pruner",
    description = "Prunes temporary render cache files on exit while keeping every project draft intact. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.RENDER_CACHE_PRUNER)
    }
}

// ── Wave 3 · Complete Community Flagship Suite ───────────────────────────────

@Suppress("unused")
val ccDraftLocalBackupPatch = bytecodePatch(
    name = "CapCut Local Project Draft Backup Utility",
    description = "Provides safe local project draft backup & export helpers to Download/CapCutBackup. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.DRAFT_LOCAL_BACKUP)
    }
}

@Suppress("unused")
val ccTimelineLandscapePrecisionPatch = bytecodePatch(
    name = "CapCut Timeline Precision & Landscape Lock",
    description = "Enhances long timeline editing with high-refresh landscape stability. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.TIMELINE_LANDSCAPE_PRECISION)
    }
}

@Suppress("unused")
val ccCustomBrandLogoOverlayPatch = bytecodePatch(
    name = "CapCut Custom Channel Watermark Guide",
    description = "Displays an opt-in corner placement guide for consistent personal channel branding. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.CUSTOM_BRAND_LOGO_OVERLAY)
    }
}

// ── Wave 4 · Power-User & Deep Ergonomics Suite ──────────────────────────────

@Suppress("unused")
val ccAspectRatioMultiGuidePatch = bytecodePatch(
    name = "CapCut Multi-Aspect Ratio Framing Guide",
    description = "Adds a clean framing guide reference for YouTube, TikTok, and Instagram exports. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.ASPECT_RATIO_MULTI_GUIDE)
    }
}

@Suppress("unused")
val ccTutorialTooltipSilencerPatch = bytecodePatch(
    name = "CapCut Keyframe & Onboarding Tooltip Silencer",
    description = "Hides repetitive keyframe and beat-sync tutorial bubbles after updates. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.TUTORIAL_TOOLTIP_SILENCER)
    }
}

@Suppress("unused")
val ccAudioPeakClippingGuardPatch = bytecodePatch(
    name = "CapCut Audio Preview Peak & Clipping Guard",
    description = "Maintains balanced timeline preview loudness when layering multiple audio tracks. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.AUDIO_PEAK_CLIPPING_GUARD)
    }
}

@Suppress("unused")
val ccAiChipDeclutterPatch = bytecodePatch(
    name = "CapCut Floating AI Effect & Auto-Cut Chip Hider",
    description = "Clears floating Try AI Effect and Auto-Cut prompt chips from the editing workspace. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.AI_CHIP_DECLUTTER)
    }
}

@Suppress("unused")
val ccExportThermalGuardPatch = bytecodePatch(
    name = "CapCut 4K Export Battery & Thermal Monitor",
    description = "Passively monitors device temperature during long 4K renders to prevent thermal drops. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.EXPORT_THERMAL_GUARD)
    }
}

// ── Wave 5 · Ultra-Refined QoL, Data-Saver & Accessibility ────────────────────

@Suppress("unused")
val ccHideCommerceStoreUpsellsPatch = bytecodePatch(
    name = "CapCut Commerce & Stock Store Upsell Hider",
    description = "Removes CapCut Commerce, Business, and paid stock store banners from the workspace. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.HIDE_COMMERCE_STORE_UPSELLS)
    }
}

@Suppress("unused")
val ccAutodimPreviewControlsPatch = bytecodePatch(
    name = "CapCut Clean Fullscreen Preview Auto-Dim",
    description = "Keeps fullscreen timeline playback unobstructed for distraction-free review. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.AUTODIM_PREVIEW_CONTROLS)
    }
}

@Suppress("unused")
val ccExportBitrateReferencePatch = bytecodePatch(
    name = "CapCut Platform Bitrate & FPS Reference Guard",
    description = "Preserves crisp high-framerate timeline playback and export readiness for social platforms. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.EXPORT_BITRATE_REFERENCE)
    }
}

@Suppress("unused")
val ccDisableScrubHapticSpamPatch = bytecodePatch(
    name = "CapCut Timeline Scrubbing Haptic Spam Guard",
    description = "Prevents repetitive haptic ticks during long timeline scrubbing to save battery. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.DISABLE_SCRUB_HAPTIC_SPAM)
    }
}

// ── Wave 6 & 7 · Daily Practicality, Privacy & OLED Longevity ─────────────────

@Suppress("unused")
val ccDisableViralSoundSuggestPatch = bytecodePatch(
    name = "CapCut Auto Viral Sound Suggestion Hider",
    description = "Stops viral sound and effect recommendation popups when importing new clips. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.DISABLE_VIRAL_SOUND_SUGGEST)
    }
}

@Suppress("unused")
val ccExportCompleteScreenSaverPatch = bytecodePatch(
    name = "CapCut Post-Export Screen-Off Battery Saver",
    description = "Releases keep-awake comfort once you leave the export screen to save overnight battery. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.EXPORT_COMPLETE_SCREEN_SAVER)
    }
}

@Suppress("unused")
val ccCompactProjectListViewPatch = bytecodePatch(
    name = "CapCut Clean Compact Project List Focus",
    description = "Keeps the local project list tidy when managing dozens of active edits. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.COMPACT_PROJECT_LIST_VIEW)
    }
}

@Suppress("unused")
val ccHideCaptionPaidLabelsPatch = bytecodePatch(
    name = "CapCut Caption Style Upsell Label Hider",
    description = "Declutters the caption styling bar by hiding paid template upsell badges. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DECLUTTER)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.HIDE_CAPTION_PAID_LABELS)
    }
}

@Suppress("unused")
val ccCleanAudioExportHelperPatch = bytecodePatch(
    name = "CapCut Long Audio Extraction Stability Guard",
    description = "Maintains steady screen-awake focus during long audio-only extractions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.CLEAN_AUDIO_EXPORT_HELPER)
    }
}

@Suppress("unused")
val ccLargeDraftThumbnailsPatch = bytecodePatch(
    name = "CapCut Clear Draft Thumbnail Focus",
    description = "Improves visual clarity across the draft gallery so similar edits stand out. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_STUDIO)
    dependsOn(capCutSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.LARGE_DRAFT_THUMBNAILS)
    }
}
