/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/setup/InstagramWave4SystemAndApkPatches.kt
// Kotlin / Morphe Patcher / 7 Clean-Room Instagram System, Manifest, GPS, Font/Emoji & Slimmer patches

package app.zaxor.patches.instagram.setup

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SECURITY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SETUP
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramLocationSpoofHook
import app.zaxor.patches.instagram.shared.ensureInstagramTigonFilterHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import org.w3c.dom.Element

private val STRIPPABLE_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.ACTIVITY_RECOGNITION",
    "android.permission.BODY_SENSORS",
)

private val stripPermissionsResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in STRIPPABLE_PERMISSIONS) {
                    toRemove += el
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }
    }
}

@Suppress("unused")
val instagramStripUnusedPermissionsPatch = bytecodePatch(
    name = "Instagram Strip Unused Manifest Permissions",
    description = "Removes unnecessary ad-ID, ad-services, and sensor permissions from AndroidManifest.xml at patch time for tighter privacy.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch, stripPermissionsResourcePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STRIP_UNUSED_PERMISSIONS)
    }
}

private val customVersionCodeOpt = stringOption(
    key = "customVersionCode",
    default = "999999999",
    title = "Custom Android Version Code",
    description = "Numeric android:versionCode written to AndroidManifest.xml to prevent unintended store overwrites.",
)

private val customVersionCodeResourcePatch = resourcePatch {
    execute {
        val code = (customVersionCodeOpt.value ?: "999999999").trim().filter { it.isDigit() }
            .ifEmpty { "999999999" }
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement ?: return@use
            manifest.setAttribute("android:versionCode", code)
        }
    }
}

@Suppress("unused")
val instagramCustomVersionCodePatch = bytecodePatch(
    name = "Instagram Custom Version Code Override",
    description = "Overrides android:versionCode inside AndroidManifest.xml so patched builds stay protected from unintended Play Store updates.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch, customVersionCodeResourcePatch)
    extendWith(EXTENSION_FILE)
    customVersionCodeOpt()
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_VERSION_CODE)
    }
}

@Suppress("unused")
val instagramNotificationChannelCustomizerPatch = bytecodePatch(
    name = "Instagram Notification Channel Customizer",
    description = "Customizes Instagram Android notification channel names, priority tiers, and smart notification grouping cleanly at runtime. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.NOTIFICATION_CHANNEL_CUSTOMIZER)
    }
}

@Suppress("unused")
val instagramVirtualGpsSpooferPatch = bytecodePatch(
    name = "Instagram Virtual GPS Location Spoofer",
    description = "Provides an offline coordinate preset & custom latitude/longitude spoofer studio for Instagram location tagging without root or mock-location flags. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.VIRTUAL_GPS_SPOOFER)
        ensureInstagramLocationSpoofHook()
    }
}

@Suppress("unused")
val instagramCustomFontAppleEmojiPatch = bytecodePatch(
    name = "Instagram Custom Typeface & Apple Emoji Pack",
    description = "Enables custom TTF font profiles, Story typography presets, and iOS-style emoji rendering preferences across Instagram text surfaces. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_FONT_APPLE_EMOJI)
    }
}

@Suppress("unused")
val instagramMicrogSignatureTrustBridgePatch = bytecodePatch(
    name = "Instagram MicroG & Signature Trust Bridge",
    description = "Improves GmsCore/MicroG compatibility, suppresses re-signed build integrity nags, and handles x86/ARM compatibility telemetry cleanly. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SECURITY)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MICROG_SIGNATURE_TRUST_BRIDGE)
        ensureInstagramTigonFilterHook()
    }
}

@Suppress("unused")
val instagramArEffectsAssetSlimmerPatch = bytecodePatch(
    name = "Instagram AR Effects & Asset Slimmer",
    description = "Blocks heavy Spark AR effect pre-fetching and background wake-up sync pings to keep storage, RAM, and battery lean. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.AR_EFFECTS_ASSET_SLIMMER)
        ensureInstagramTigonFilterHook()
    }
}
