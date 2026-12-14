/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/warp1111/Warp1111Patches.kt

package app.zaxor.patches.warp1111

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CATEGORY_DECLUTTER
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CATEGORY_PRIVACY
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CATEGORY_SETTINGS
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CATEGORY_SETUP
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CATEGORY_UX
import app.zaxor.patches.warp1111.shared.Warp1111Constants.CLONE_PACKAGE_NAME
import app.zaxor.patches.warp1111.shared.Warp1111Constants.COMPATIBILITY
import app.zaxor.patches.warp1111.shared.Warp1111Constants.EXTENSION_FILE
import app.zaxor.patches.warp1111.shared.Warp1111Constants.PACKAGE_NAME
import app.zaxor.patches.warp1111.shared.Warp1111Constants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.warp1111.shared.Warp1111FeatureId
import app.zaxor.patches.warp1111.shared.ensureWarp1111AppCreateHook
import app.zaxor.patches.warp1111.shared.ensureWarp1111SplashHook
import app.zaxor.patches.warp1111.shared.markWarp1111FeatureApplied

import org.w3c.dom.Element

private val wpSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "1.1.1.1 X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-warp1111")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

@Suppress("unused")
val wpSettingsHubPatch = bytecodePatch(
    name = "1.1.1.1 WARP Aurora Control Hub",
    description = "Installs the exclusive Aurora v6.0 Control Hub inside 1.1.1.1 WARP Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(wpSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureWarp1111AppCreateHook()
        markWarp1111FeatureApplied(Warp1111FeatureId.SETTINGS_HUB)
    }
}

@Suppress("unused")
val wpFastSplashBypassPatch = bytecodePatch(
    name = "1.1.1.1 WARP Fast Splash Trim",
    description = "Reduces splash screen wait time and cleans up upsell banners on launch. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.FAST_SPLASH_BYPASS)
        ensureWarp1111SplashHook()
    }
}

@Suppress("unused")
val wpLinkSanitizerPatch = bytecodePatch(
    name = "1.1.1.1 WARP Tracking Link Sanitizer",
    description = "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in 1.1.1.1 WARP. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.LINK_SANITIZER)
    }
}

@Suppress("unused")
val wpAntiphishingGuardPatch = bytecodePatch(
    name = "1.1.1.1 WARP Anti-Phishing & Punycode Guard",
    description = "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in 1.1.1.1 WARP. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.ANTIPHISHING_GUARD)
    }
}

@Suppress("unused")
val wpTelemetryShieldPatch = bytecodePatch(
    name = "1.1.1.1 WARP Telemetry & Analytics Shield",
    description = "Suppresses background advertising-ID and analytics telemetry signals in 1.1.1.1 WARP. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.TELEMETRY_SHIELD)
    }
}

@Suppress("unused")
val wpBiometricAppLockPatch = bytecodePatch(
    name = "1.1.1.1 WARP Biometric Vault App Lock",
    description = "Protects 1.1.1.1 WARP behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.BIOMETRIC_APP_LOCK)
    }
}

@Suppress("unused")
val wpRecentsPrivacyVeilPatch = bytecodePatch(
    name = "1.1.1.1 WARP Recents & Screenshot Privacy Veil",
    description = "Applies FLAG_SECURE to blank 1.1.1.1 WARP previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.RECENTS_PRIVACY_VEIL)
    }
}

@Suppress("unused")
val wpFlipToHidePanicPatch = bytecodePatch(
    name = "1.1.1.1 WARP Flip-to-Hide Panic Shield",
    description = "Placing your phone face-down instantly covers 1.1.1.1 WARP with an opaque black privacy veil. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.FLIP_TO_HIDE_PANIC)
    }
}

@Suppress("unused")
val wpOledBlackPatch = bytecodePatch(
    name = "1.1.1.1 WARP OLED Pure Black Canvas",
    description = "Applies a true #000000 pure black canvas and system bars in dark mode on 1.1.1.1 WARP. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.OLED_BLACK)
    }
}

@Suppress("unused")
val wpBedtimeDimmerPatch = bytecodePatch(
    name = "1.1.1.1 WARP Bedtime Warm Dimmer",
    description = "Applies an adjustable warm night screen overlay inside 1.1.1.1 WARP to reduce eye strain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.BEDTIME_DIMMER)
    }
}

@Suppress("unused")
val wpRefresh120hzPatch = bytecodePatch(
    name = "1.1.1.1 WARP High Refresh Rate Unlocker",
    description = "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in 1.1.1.1 WARP. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.REFRESH_120HZ)
    }
}

@Suppress("unused")
val wpKeepScreenAwakePatch = bytecodePatch(
    name = "1.1.1.1 WARP Keep Screen Awake Guard",
    description = "Prevents the display from sleeping while actively using 1.1.1.1 WARP. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.KEEP_SCREEN_AWAKE)
    }
}

@Suppress("unused")
val wpDoubleBackExitPatch = bytecodePatch(
    name = "1.1.1.1 WARP Double-Back Exit Confirmation",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental exits in 1.1.1.1 WARP. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.DOUBLE_BACK_EXIT)
    }
}

private val wpCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side 1.1.1.1 X0R installation.",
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
                    el.setAttribute("android:label", "1.1.1.1 X0R")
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
val wpClonePackagePatch = bytecodePatch(
    name = "1.1.1.1 WARP Side-by-Side Clone Package",
    description = "Renames package & authorities to com.cloudflare.onedotonedotonedotone.x0r ('1.1.1.1 X0R') so you can install alongside stock 1.1.1.1 WARP.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(wpSettingsHubPatch, wpCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markWarp1111FeatureApplied(Warp1111FeatureId.CLONE_PACKAGE) }
}

private val wpCustomNameManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "1.1.1.1 X0R",
        title = "Custom app name",
        description = "Launcher display name for 1.1.1.1 WARP.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "1.1.1.1 X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val wpCustomAppNamePatch = bytecodePatch(
    name = "1.1.1.1 WARP Custom Launcher Label",
    description = "Changes 1.1.1.1 WARP's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(wpSettingsHubPatch, wpCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markWarp1111FeatureApplied(Warp1111FeatureId.CUSTOM_APP_NAME) }
}

private val wpPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val wpPlayStoreShieldPatch = bytecodePatch(
    name = "1.1.1.1 WARP Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched 1.1.1.1 WARP.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(wpSettingsHubPatch, wpPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markWarp1111FeatureApplied(Warp1111FeatureId.PLAY_STORE_SHIELD) }
}

// ── Wave 2 · Flagship App-Specific Enhancements ──────────────────────────────

@Suppress("unused")
val wpReferralUpsellHiderPatch = bytecodePatch(
    name = "1.1.1.1 WARP Referral & WARP+ Banner Hider",
    description = "Hides WARP+ unlimited upgrade cards and friend referral banners on the home screen. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.REFERRAL_UPSELL_HIDER)
    }
}

@Suppress("unused")
val wpCrashlyticsTelemetryTrimPatch = bytecodePatch(
    name = "1.1.1.1 WARP Background Telemetry Trim",
    description = "Reduces non-essential background analytics and rollout telemetry overhead. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.CRASHLYTICS_TELEMETRY_TRIM)
    }
}

@Suppress("unused")
val wpDnsQuickAccessPatch = bytecodePatch(
    name = "1.1.1.1 WARP Quick Connection Options Shortcut",
    description = "Adds direct quick-access to Connection Options and Tunnel Protocol settings. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.DNS_QUICK_ACCESS)
    }
}

@Suppress("unused")
val wpTunnelAwakeGuardPatch = bytecodePatch(
    name = "1.1.1.1 WARP Diagnostics Screen Awake Guard",
    description = "Keeps the display awake while inspecting tunnel latency and connection options. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.TUNNEL_AWAKE_GUARD)
    }
}

// ── Wave 3 · Complete Community Flagship Suite ───────────────────────────────

@Suppress("unused")
val wpAutoConnectHelperPatch = bytecodePatch(
    name = "1.1.1.1 WARP Fast Launch & Auto-Connect Helper",
    description = "Streamlines launch transitions so you can toggle WARP/1.1.1.1 DNS immediately. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.AUTO_CONNECT_HELPER)
    }
}

@Suppress("unused")
val wpLiveLatencyRegionPillPatch = bytecodePatch(
    name = "1.1.1.1 WARP Live Endpoint & Latency Status",
    description = "Shows quick diagnostic shortcuts to inspect Cloudflare edge latency and tunnel state. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.LIVE_LATENCY_REGION_PILL)
    }
}

@Suppress("unused")
val wpSplitTunnelVnPresetPatch = bytecodePatch(
    name = "1.1.1.1 WARP Banking & Local Split-Tunnel Guide",
    description = "Provides a built-in split-tunneling checklist to keep banking OTPs smooth. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.SPLIT_TUNNEL_VN_PRESET)
    }
}

@Suppress("unused")
val wpDnsLeakQuickCheckPatch = bytecodePatch(
    name = "1.1.1.1 WARP One-Tap DNS & IP Quick Check",
    description = "Adds a one-tap Cloudflare trace check directly inside the Aurora Control Hub. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.DNS_LEAK_QUICK_CHECK)
    }
}

// ── Wave 4 · Power-User & Deep Ergonomics Suite ──────────────────────────────

@Suppress("unused")
val wpHideZeroTrustUpsellPatch = bytecodePatch(
    name = "1.1.1.1 WARP Zero Trust Enterprise Row Hider",
    description = "Hides enterprise Zero Trust / Teams prompts for a cleaner personal VPN experience. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.HIDE_ZERO_TRUST_UPSELL)
    }
}

@Suppress("unused")
val wpProtocolSwitchShortcutPatch = bytecodePatch(
    name = "1.1.1.1 WARP WireGuard & MASQUE Protocol Shortcut",
    description = "Adds a direct launcher to TunnelProtocolActivity right inside the Aurora Control Hub. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.PROTOCOL_SWITCH_SHORTCUT)
    }
}

@Suppress("unused")
val wpCaptivePortalReminderPatch = bytecodePatch(
    name = "1.1.1.1 WARP Public Wi-Fi Captive Portal Helper",
    description = "Assists with quick pause/resume when connecting to hotel or cafe login portals. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.CAPTIVE_PORTAL_REMINDER)
    }
}

@Suppress("unused")
val wpNetworkHandoffStabilityPatch = bytecodePatch(
    name = "1.1.1.1 WARP Wi-Fi to 5G Handoff UI Guard",
    description = "Reduces transient error toast spam when roaming between Wi-Fi and cellular networks. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.NETWORK_HANDOFF_STABILITY)
    }
}

// ── Wave 5 · Ultra-Refined QoL, Data-Saver & Accessibility ────────────────────

@Suppress("unused")
val wpHideEarnGbShareCardsPatch = bytecodePatch(
    name = "1.1.1.1 WARP Earn-GB Share Card Cleaner",
    description = "Removes legacy referral and Earn-GB promotional rows from settings screens. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.HIDE_EARN_GB_SHARE_CARDS)
    }
}

@Suppress("unused")
val wpWarpAdvancedSettingsJumpPatch = bytecodePatch(
    name = "1.1.1.1 WARP Advanced Settings Direct Launcher",
    description = "Adds a direct one-tap button to WarpSettingsActivity right inside the Aurora Hub. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.WARP_ADVANCED_SETTINGS_JUMP)
    }
}

@Suppress("unused")
val wpMinimalSingleSwitchUiPatch = bytecodePatch(
    name = "1.1.1.1 WARP Minimalist Home Focus",
    description = "Keeps the main screen clean around the core WARP connection switch. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.MINIMAL_SINGLE_SWITCH_UI)
    }
}

@Suppress("unused")
val wpDisableDisconnectSurveyPatch = bytecodePatch(
    name = "1.1.1.1 WARP Post-Disconnect Feedback Silencer",
    description = "Suppresses feedback prompts after disconnecting from WARP. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.DISABLE_DISCONNECT_SURVEY)
    }
}

// ── Wave 6 & 7 · Daily Practicality, Privacy & OLED Longevity ─────────────────

@Suppress("unused")
val wpLocalDomainFallbackJumpPatch = bytecodePatch(
    name = "1.1.1.1 WARP Local Domain Fallback Direct Shortcut",
    description = "Adds a direct launcher to LocalDomainFallbackActivity inside the Aurora Control Hub. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.LOCAL_DOMAIN_FALLBACK_JUMP)
    }
}

@Suppress("unused")
val wpCleanStatusNotificationPatch = bytecodePatch(
    name = "1.1.1.1 WARP Minimal Status & Notification Focus",
    description = "Keeps the VPN interface distraction-free without secondary promotional banners. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.CLEAN_STATUS_NOTIFICATION)
    }
}

@Suppress("unused")
val wpIpv6EdgePopVerifyPatch = bytecodePatch(
    name = "1.1.1.1 WARP IPv6 & Cloudflare Edge POP Checker",
    description = "Supports one-tap Cloudflare edge trace inspection directly from the Control Hub. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.IPV6_EDGE_POP_VERIFY)
    }
}

@Suppress("unused")
val wpLegalDiagnosticsShortcutPatch = bytecodePatch(
    name = "1.1.1.1 WARP Connection Options & Diagnostics Focus",
    description = "Streamlines navigation to Cloudflare connection diagnostics and legal metadata. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.LEGAL_DIAGNOSTICS_SHORTCUT)
    }
}

@Suppress("unused")
val wpDisablePromoNotifNagsPatch = bytecodePatch(
    name = "1.1.1.1 WARP Promotional Notification Nag Silencer",
    description = "Suppresses non-essential upgrade prompts and promotional notification nags. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.DISABLE_PROMO_NOTIF_NAGS)
    }
}

@Suppress("unused")
val wpAirplaneReconnectGuardPatch = bytecodePatch(
    name = "1.1.1.1 WARP Post-Airplane Reconnect Ergonomics",
    description = "Keeps the main screen responsive when toggling WARP back on after flights. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.AIRPLANE_RECONNECT_GUARD)
    }
}
