/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/waze/WazePatches.kt

package app.zaxor.patches.waze

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.waze.shared.WazeConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.waze.shared.WazeConstants.CATEGORY_PRIVACY
import app.zaxor.patches.waze.shared.WazeConstants.CATEGORY_SETTINGS
import app.zaxor.patches.waze.shared.WazeConstants.CATEGORY_SETUP
import app.zaxor.patches.waze.shared.WazeConstants.CATEGORY_UX
import app.zaxor.patches.waze.shared.WazeConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.waze.shared.WazeConstants.COMPATIBILITY
import app.zaxor.patches.waze.shared.WazeConstants.EXTENSION_FILE
import app.zaxor.patches.waze.shared.WazeConstants.PACKAGE_NAME
import app.zaxor.patches.waze.shared.WazeConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.waze.shared.WazeFeatureId
import app.zaxor.patches.waze.shared.ensureWazeAppCreateHook
import app.zaxor.patches.waze.shared.markWazeFeatureApplied
import app.zaxor.patches.waze.shared.ensureWazeBrowserHook
import app.zaxor.patches.waze.shared.ensureWazeTelemetryHook
import org.w3c.dom.Element

private val wzSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Waze X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-waze")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

@Suppress("unused")
val wzSettingsHubPatch = bytecodePatch(
    name = "Waze Aurora Control Hub",
    description = "Installs the exclusive Aurora v6.0 Control Hub inside Waze Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(wzSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWazeAppCreateHook()
        markWazeFeatureApplied(WazeFeatureId.SETTINGS_HUB)
    }
}

@Suppress("unused")
val wzExternalBrowserPatch = bytecodePatch(
    name = "Waze External Browser Redirect",
    description = "Bypasses Waze InternalWebBrowser and opens sanitized links in your default browser. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.EXTERNAL_BROWSER)
        ensureWazeBrowserHook()
    }
}

@Suppress("unused")
val wzLinkSanitizerPatch = bytecodePatch(
    name = "Waze Tracking Link Sanitizer",
    description = "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Waze. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.LINK_SANITIZER)
        ensureWazeBrowserHook()
    }
}

@Suppress("unused")
val wzAntiphishingGuardPatch = bytecodePatch(
    name = "Waze Anti-Phishing & Punycode Guard",
    description = "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Waze. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.ANTIPHISHING_GUARD)
        ensureWazeBrowserHook()
    }
}

@Suppress("unused")
val wzTelemetryShieldPatch = bytecodePatch(
    name = "Waze Telemetry & Analytics Shield",
    description = "Suppresses background advertising-ID and analytics telemetry signals in Waze. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.TELEMETRY_SHIELD)
        ensureWazeTelemetryHook()
    }
}

@Suppress("unused")
val wzBiometricAppLockPatch = bytecodePatch(
    name = "Waze Biometric Vault App Lock",
    description = "Protects Waze behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.BIOMETRIC_APP_LOCK)
    }
}

@Suppress("unused")
val wzRecentsPrivacyVeilPatch = bytecodePatch(
    name = "Waze Recents & Screenshot Privacy Veil",
    description = "Applies FLAG_SECURE to blank Waze previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.RECENTS_PRIVACY_VEIL)
    }
}

@Suppress("unused")
val wzFlipToHidePanicPatch = bytecodePatch(
    name = "Waze Flip-to-Hide Panic Shield",
    description = "Placing your phone face-down instantly covers Waze with an opaque black privacy veil. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.FLIP_TO_HIDE_PANIC)
    }
}

@Suppress("unused")
val wzOledBlackPatch = bytecodePatch(
    name = "Waze OLED Pure Black Canvas",
    description = "Applies a true #000000 pure black canvas and system bars in dark mode on Waze. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.OLED_BLACK)
    }
}

@Suppress("unused")
val wzBedtimeDimmerPatch = bytecodePatch(
    name = "Waze Bedtime Warm Dimmer",
    description = "Applies an adjustable warm night screen overlay inside Waze to reduce eye strain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.BEDTIME_DIMMER)
    }
}

@Suppress("unused")
val wzRefresh120hzPatch = bytecodePatch(
    name = "Waze High Refresh Rate Unlocker",
    description = "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Waze. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.REFRESH_120HZ)
    }
}

@Suppress("unused")
val wzKeepScreenAwakePatch = bytecodePatch(
    name = "Waze Keep Screen Awake Guard",
    description = "Prevents the display from sleeping while actively using Waze. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.KEEP_SCREEN_AWAKE)
    }
}

@Suppress("unused")
val wzDoubleBackExitPatch = bytecodePatch(
    name = "Waze Double-Back Exit Confirmation",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental exits in Waze. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.DOUBLE_BACK_EXIT)
    }
}

private val wzCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Waze X0R installation.",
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
                    el.setAttribute("android:label", "Waze X0R")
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
val wzClonePackagePatch = bytecodePatch(
    name = "Waze Side-by-Side Clone Package",
    description = "Renames package & authorities to com.waze.x0r ('Waze X0R') so you can install alongside stock Waze.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(wzSettingsHubPatch, wzCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markWazeFeatureApplied(WazeFeatureId.CLONE_PACKAGE) }
}

private val wzCustomNameManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Waze X0R",
        title = "Custom app name",
        description = "Launcher display name for Waze.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Waze X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val wzCustomAppNamePatch = bytecodePatch(
    name = "Waze Custom Launcher Label",
    description = "Changes Waze's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(wzSettingsHubPatch, wzCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markWazeFeatureApplied(WazeFeatureId.CUSTOM_APP_NAME) }
}

private val wzPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val wzPlayStoreShieldPatch = bytecodePatch(
    name = "Waze Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Waze.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(wzSettingsHubPatch, wzPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markWazeFeatureApplied(WazeFeatureId.PLAY_STORE_SHIELD) }
}

// ── Wave 2 · Flagship App-Specific Enhancements ──────────────────────────────

@Suppress("unused")
val wzStopAdPinHiderPatch = bytecodePatch(
    name = "Waze Zero-Speed Stop Ad & Promoted Pin Hider",
    description = "Hides stop-light banner ads and sponsored promoted pin cards on the map. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.STOP_AD_PIN_HIDER)
    }
}

@Suppress("unused")
val wzHudNightBrightnessPatch = bytecodePatch(
    name = "Waze Windshield Night Comfort Guard",
    description = "Applies anti-glare OLED dark chrome and warm night comfort for night driving. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.HUD_NIGHT_BRIGHTNESS)
    }
}

@Suppress("unused")
val wzThermalSafetyMonitorPatch = bytecodePatch(
    name = "Waze Dashboard Thermal Safety Monitor",
    description = "Passively monitors battery temperature and warns if dashboard heat exceeds 43°C. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.THERMAL_SAFETY_MONITOR)
    }
}

@Suppress("unused")
val wzDrivingRatingSilencerPatch = bytecodePatch(
    name = "Waze Rating & Feedback Nag Silencer",
    description = "Suppresses non-essential rating and feedback banners during active navigation. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.DRIVING_RATING_SILENCER)
    }
}

// ── Wave 3 · Complete Community Flagship Suite ───────────────────────────────

@Suppress("unused")
val wzHudCockpitSpeedometerPatch = bytecodePatch(
    name = "Waze Cockpit Speedometer & Windshield HUD Mode",
    description = "Enhances night driving readability with high-contrast OLED cockpit ergonomics. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.HUD_COCKPIT_SPEEDOMETER)
    }
}

@Suppress("unused")
val wzPassengerTypingGuardPatch = bytecodePatch(
    name = "Waze Passenger Input Convenience Guard",
    description = "Reduces UI friction when a passenger updates route destinations. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.PASSENGER_TYPING_GUARD)
    }
}

@Suppress("unused")
val wzAutoBrightnessDayNightPatch = bytecodePatch(
    name = "Waze Day/Night Auto-Brightness Comfort Boost",
    description = "Balances crisp daytime visibility with glare-free nighttime OLED dimming. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.AUTO_BRIGHTNESS_DAY_NIGHT)
    }
}

// ── Wave 4 · Power-User & Deep Ergonomics Suite ──────────────────────────────

@Suppress("unused")
val wzHidePartnerPromoPopupsPatch = bytecodePatch(
    name = "Waze Partner Brand & Gas Promo Popup Hider",
    description = "Removes partner brand takeover banners and gas-station promotional popups. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.HIDE_PARTNER_PROMO_POPUPS)
    }
}

@Suppress("unused")
val wzHighVisibilityNightRoutePatch = bytecodePatch(
    name = "Waze High-Visibility Night Route Ergonomics",
    description = "Combines OLED dark chrome with crisp contrast to reduce eye fatigue on highways. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.HIGH_VISIBILITY_NIGHT_ROUTE)
    }
}

@Suppress("unused")
val wzReportMoodClutterHiderPatch = bytecodePatch(
    name = "Waze Map Mood-Avatar & Report Nag Cleaner",
    description = "Reduces non-essential map popups so hazards, police, and traffic stay front and center. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.REPORT_MOOD_CLUTTER_HIDER)
    }
}

@Suppress("unused")
val wzVoiceClarityAudioDuckPatch = bytecodePatch(
    name = "Waze Navigation Voice Clarity & Music Guard",
    description = "Helps keep turn-by-turn voice prompts audible alongside music apps. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.VOICE_CLARITY_AUDIO_DUCK)
    }
}

@Suppress("unused")
val wzLowBatteryOledSaverPatch = bytecodePatch(
    name = "Waze Low-Battery Auto-OLED Saver (<20%)",
    description = "Protects remaining battery on long drives by prioritizing dark OLED power saving. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.LOW_BATTERY_OLED_SAVER)
    }
}

// ── Wave 5 · Ultra-Refined QoL, Data-Saver & Accessibility ────────────────────

@Suppress("unused")
val wzHideInboxOffersBadgePatch = bytecodePatch(
    name = "Waze Inbox Offers & Promo Badge Silencer",
    description = "Suppresses unread promotional offer badges inside the Waze side menu. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.HIDE_INBOX_OFFERS_BADGE)
    }
}

@Suppress("unused")
val wzDisableSuggestedDestPopupPatch = bytecodePatch(
    name = "Waze Suggested Destination Popup Cleaner",
    description = "Prevents automatic suggested-destination cards from covering the search bar. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.DISABLE_SUGGESTED_DEST_POPUP)
    }
}

@Suppress("unused")
val wzSmooth120hzMapPanningPatch = bytecodePatch(
    name = "Waze 120Hz Map Panning & Pinch-Zoom Smoothness",
    description = "Locks peak display refresh rate while panning routes and inspecting junctions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.SMOOTH_120HZ_MAP_PANNING)
    }
}

@Suppress("unused")
val wzTunnelLowSignalUiGuardPatch = bytecodePatch(
    name = "Waze Tunnel & Weak-GPS Overlay Clarity Guard",
    description = "Keeps the map unobstructed and awake when passing through tunnels with weak signal. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.TUNNEL_LOW_SIGNAL_UI_GUARD)
    }
}

// ── Wave 6 & 7 · Daily Practicality, Privacy & OLED Longevity ─────────────────

@Suppress("unused")
val wzHideCalendarPlanNagsPatch = bytecodePatch(
    name = "Waze Plan-a-Drive & Calendar Sync Nag Hider",
    description = "Clears repetitive Plan a Drive and calendar sync reminder cards. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.HIDE_CALENDAR_PLAN_NAGS)
    }
}

@Suppress("unused")
val wzCleanEtaShareUrlPatch = bytecodePatch(
    name = "Waze Clean ETA Share Link Sanitizer",
    description = "Strips unnecessary tracking query parameters when sharing ETA links with family. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.CLEAN_ETA_SHARE_URL)
    }
}

@Suppress("unused")
val wzLongTripHeatAlertPatch = bytecodePatch(
    name = "Waze Charging & Sun-Exposure Heat Alert",
    description = "Monitors battery heat during long daytime drives to protect phone health. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.LONG_TRIP_HEAT_ALERT)
    }
}

@Suppress("unused")
val wzHideAudioBannerOverlapPatch = bytecodePatch(
    name = "Waze Floating Audio App Banner Cleaner",
    description = "Keeps the map viewport clean if you prefer controlling music from your car. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.HIDE_AUDIO_BANNER_OVERLAP)
    }
}

@Suppress("unused")
val wzHideRecentSearchClutterPatch = bytecodePatch(
    name = "Waze Recent Destinations Privacy Cleaner",
    description = "Reduces visual clutter and recent destination exposure on the search screen. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.HIDE_RECENT_SEARCH_CLUTTER)
    }
}

@Suppress("unused")
val wzHighwayOledAntiburninPatch = bytecodePatch(
    name = "Waze Highway Long-Drive OLED Anti-Burn-In Dimmer",
    description = "Applies subtle low-glare dimming to protect OLED screens during multi-hour trips. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wzSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWazeFeatureApplied(WazeFeatureId.HIGHWAY_OLED_ANTIBURNIN)
    }
}
