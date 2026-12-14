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
import app.zaxor.patches.warp1111.shared.ensureWarp1111SslPinningHook
import app.zaxor.patches.warp1111.shared.ensureWarp1111TelemetryHook
import app.zaxor.patches.warp1111.shared.ensureWarp1111UnlimitedUiHook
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
    description = "Installs the exclusive Aurora v6.0 Control Hub inside 1.1.1.1 Settings, direct WireGuard/MASQUE & Local Domain launchers, dynamic shortcut, and opt-in floating pill (default OFF).",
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
    description = "Hooks SplashActivity.onCreate to remove splash transition animations on launch. [Toggle in Settings: Live]",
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
val wpUnlimitedUiPreviewPatch = bytecodePatch(
    name = "1.1.1.1 WARP Unlimited UI Preview Mode",
    description = "Hooks AccountData state locally to render the clean WARP+ Unlimited UI without upgrade banners (local UI only; server-side bandwidth is unchanged). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.UNLIMITED_UI_PREVIEW)
        ensureWarp1111UnlimitedUiHook()
    }
}

@Suppress("unused")
val wpReferralUpsellHiderPatch = bytecodePatch(
    name = "1.1.1.1 WARP Referral & Upsell Banner Hider",
    description = "Hides WARP+ upgrade cards, Zero Trust enterprise prompts, and friend referral banners on the home screen. [Toggle in Settings: Live]",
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
val wpSslPinningBypassPatch = bytecodePatch(
    name = "1.1.1.1 WARP Network Certificate Pinning Guard",
    description = "Hooks OkHttp CertificatePinner checks so developers can inspect HTTPS traffic via local debugging proxies. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.SSL_PINNING_BYPASS)
        ensureWarp1111SslPinningHook()
    }
}

@Suppress("unused")
val wpTelemetryShieldPatch = bytecodePatch(
    name = "1.1.1.1 WARP Telemetry & Analytics Shield",
    description = "Hooks FirebaseAnalytics to suppress background analytics and telemetry tracking signals. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(wpSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markWarp1111FeatureApplied(Warp1111FeatureId.TELEMETRY_SHIELD)
        ensureWarp1111TelemetryHook()
    }
}

@Suppress("unused")
val wpLinkSanitizerPatch = bytecodePatch(
    name = "1.1.1.1 WARP Tracking Link Sanitizer",
    description = "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links. [Toggle in Settings: Live]",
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
    description = "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links. [Toggle in Settings: Live]",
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
    description = "Requests the highest supported display refresh rate (90/120/144Hz). [Toggle in Settings: Live]",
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
    description = "Prevents the display from sleeping while actively configuring 1.1.1.1 WARP. [Toggle in Settings: Live]",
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
