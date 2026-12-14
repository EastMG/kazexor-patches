/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/cockpit/MapsApexExpansionPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 100% Clean-Room KazeXor Google Maps 13-Patch Apex Expansion Suite

package app.zaxor.patches.maps.cockpit

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.maps.settings.mapsAuroraHubSuitePatch
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_COCKPIT
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_DISPLAY
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_PRIVACY
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_SYSTEM
import app.zaxor.patches.maps.shared.MapsConstants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_FILE
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureDeviceCertificationGuardInstalled
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsLifecycleHooked
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsLocationManagerHooked
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsMaterial3ThemeBridged
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsTtsSpeechBridged
import app.zaxor.patches.maps.shared.MapsPatchKernel.markMapsPatched
import app.zaxor.patches.maps.shared.mapsEl
import org.w3c.dom.Element

// -----------------------------------------------------------------------------
// 1. Collapsed Search Sheet & Elevated Nav Controls
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsNavLayoutPolishPatch = patch(
    name = "Collapsed Search Sheet & Elevated Nav Controls",
    description = "Starts Maps with the bottom search sheet cleanly collapsed, elevates right-side navigation buttons for easier reach, and hides redundant Assistant triggers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("navLayoutPolishPatched")
    }
}

// -----------------------------------------------------------------------------
// 2. Full Map POI Icons, 3D Buildings & Search Review Badges
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsPoiDiscoveryPatch = patch(
    name = "Full Map POI Icons, 3D Buildings & Search Review Badges",
    description = "Keeps 3D buildings and map POI icons visible during navigation, surfaces saved Label quick-suggestion chips, and formats navigation search review badges.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("mapPoiDiscoveryPatched")
    }
}

// -----------------------------------------------------------------------------
// 3. Universal Nav Vehicle Avatar & Smooth Tunnel Arrow
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsUniversalVehicleAvatarPatch = patch(
    name = "Universal Nav Vehicle Avatar & Smooth Tunnel Arrow",
    description = "Unlocks custom navigation vehicle avatars (Smooth Arrow, Coupe, Moto GP, Ditto) across all travel modes with 60/120Hz heading smoothing and tunnel rhythm pulse.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("vehicleAvatarPatched")
    }
}

// -----------------------------------------------------------------------------
// 4. Hybrid Dark-Menu Light-Map Theme, Freeform & Status Strip
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsHybridThemeAndFreeformPatch = patch(
    name = "Hybrid Dark-Menu Light-Map Theme, Freeform & Status Strip",
    description = "Adds Hybrid Theme (AMOLED dark menus with crisp daylight map), 1-tap Floating Freeform Maps Window launcher, live Battery % icon, and Speed-Limit sign badge.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsMaterial3ThemeBridged()
        markMapsPatched("hybridAndStatusPatched")
    }
}

// -----------------------------------------------------------------------------
// 5. Native Media Panel Unlocker & Morphe YTM Bridge
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsUniversalMediaPanelPatch = patch(
    name = "Native Media Panel Unlocker & Morphe YTM Bridge",
    description = "Adds package visibility for Morphe/ReVanced YouTube Music & third-party music apps and renders a closable Live Now-Playing media card inside Maps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement ?: return@use
            val queriesNodes = root.getElementsByTagName("queries")
            val queriesEl: Element = if (queriesNodes.length > 0) {
                queriesNodes.item(0) as Element
            } else {
                manifest.createElement("queries").also { root.appendChild(it) }
            }
            val existingPkgs = mutableSetOf<String>()
            val pkgNodes = queriesEl.getElementsByTagName("package")
            for (i in 0 until pkgNodes.length) {
                val el = pkgNodes.item(i) as? Element ?: continue
                existingPkgs += el.getAttribute("android:name")
            }
            val mediaPkgs = listOf(
                "app.morphe.android.apps.youtube.music",
                "app.revanced.android.apps.youtube.music",
                "com.spotify.music",
                "com.apple.android.music",
                "com.aspiro.tidal",
                "com.maxmpz.audioplayer",
            )
            for (pkg in mediaPkgs) {
                if (pkg !in existingPkgs) {
                    queriesEl.appendChild(manifest.mapsEl("package", "android:name" to pkg))
                }
            }
        }
        markMapsPatched("universalMediaPanelPatched")
    }
}

// -----------------------------------------------------------------------------
// 6. Account Sheet Trimmer, Multi-Account & Map Data Vault
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsAccountVaultAndSendToCarPatch = patch(
    name = "Account Sheet Trimmer, Multi-Account & Map Data Vault",
    description = "Deeply trims Google account sheet bloat, adds a 1-tap Google/MicroG Account Switcher, offline Map Data Backup/Restore Vault, and Send-to-Car location handoff.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("accountVaultPatched")
    }
}

// -----------------------------------------------------------------------------
// 7. Manifest Permission Trimmer & Background Position Priority
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsPermissionTrimmerAndPriorityPatch = patch(
    name = "Manifest Permission Trimmer & Background Position Priority",
    description = "Opt-in static Manifest trimmer removing non-essential Ad-ID/activity-recognition permissions plus live GPS Position Priority & background location keep-alive.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsLocationManagerHooked()
        val trimPermissions = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "com.google.android.gms.permission.ACTIVITY_RECOGNITION",
            "android.permission.ACTIVITY_RECOGNITION",
        )
        document("AndroidManifest.xml").use { manifest ->
            val nodes = manifest.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in trimPermissions) {
                    toRemove += el
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }
        markMapsPatched("permissionPriorityPatched")
    }
}

// -----------------------------------------------------------------------------
// 8. Device Certification Bypass & Android 9/10 Legacy Backport
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsLegacyCertBackportPatch = patch(
    name = "Device Certification Bypass & Android 9/10 Legacy Backport",
    description = "Installs standalone Play Protect / UncertifiedDeviceActivity bypass for uncertified head-units & custom ROMs and relaxes manifest minSdk down to Android 9 (API 28).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_SYSTEM)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        ensureDeviceCertificationGuardInstalled()
        document("AndroidManifest.xml").use { manifest ->
            val usesSdkNodes = manifest.getElementsByTagName("uses-sdk")
            if (usesSdkNodes.length > 0) {
                val sdkEl = usesSdkNodes.item(0) as? Element
                val curMin = sdkEl?.getAttribute("android:minSdkVersion")?.toIntOrNull() ?: 29
                if (sdkEl != null && curMin > 28) {
                    sdkEl.setAttribute("android:minSdkVersion", "28")
                }
            }
        }
        markMapsPatched("legacyCertBackportPatched")
    }
}

// -----------------------------------------------------------------------------
// 9. Live Online Speed & Red-Light Cameras (OSM & Blitzer)
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsOnlineCameraFeedsPatch = patch(
    name = "Live Online Speed & Red-Light Cameras (OSM & Blitzer)",
    description = "Fetches nearby OpenStreetMap Overpass fixed speed/red-light cameras and Blitzer-format radar feeds asynchronously with 15-minute spatial caching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("onlineCameraFeedsPatched")
    }
}

// -----------------------------------------------------------------------------
// 10. ElevenLabs AI Navigation Voice Synthesizer
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsElevenLabsVoicePatch = patch(
    name = "ElevenLabs AI Navigation Voice Synthesizer",
    description = "Clean-room BYOK ElevenLabs neural TTS navigation voice engine with local MP3 LRU cache and automatic system TTS fallback when offline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsTtsSpeechBridged()
        markMapsPatched("elevenLabsVoicePatched")
    }
}

// -----------------------------------------------------------------------------
// 11. C5 External Display TBT Bridge & Auto-Catcher Telemetry
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsC5AndAutoCatcherPatch = patch(
    name = "C5 External Display TBT Bridge & Auto-Catcher Telemetry",
    description = "Broadcasts live Turn-by-Turn maneuvers & ETA for C5 external displays/head-units and adds an optional Pokémon GO Auto-Catcher session counter pill.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("c5AndAutoCatcherPatched")
    }
}

// -----------------------------------------------------------------------------
// 12. Android Auto Two-Wheeler, Any Travel Mode & Car Library
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsAndroidAutoProPatch = patch(
    name = "Android Auto Two-Wheeler, Any Travel Mode & Car Library",
    description = "Declares Android Auto Car App Library template metadata and unlocks Two-Wheeler/all travel modes, private car prompt bypass, and Find Hub people on AA.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as? Element ?: return@use
            val metas = app.getElementsByTagName("meta-data")
            var hasCarApiLevel = false
            for (i in 0 until metas.length) {
                val m = metas.item(i) as? Element ?: continue
                if (m.getAttribute("android:name") == "androidx.car.app.minCarApiLevel") {
                    hasCarApiLevel = true
                    break
                }
            }
            if (!hasCarApiLevel) {
                app.appendChild(
                    manifest.mapsEl(
                        "meta-data",
                        "android:name" to "androidx.car.app.minCarApiLevel",
                        "android:value" to "1",
                    ),
                )
            }
        }
        markMapsPatched("androidAutoProPatched")
    }
}

// -----------------------------------------------------------------------------
// 13. BYD DiLink EV Navigation Card, GPS Stability & Audio
// -----------------------------------------------------------------------------

@Suppress("unused")
val mapsBydAutomotiveSuitePatch = patch(
    name = "BYD DiLink EV Navigation Card, GPS Stability & Audio",
    description = "Embeds live BYD/AAOS EV battery % & range pill onto the navigation card, adds BYD GPS anti-flicker & interval stabilizer, and scales BYD nav voice volume.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsLocationManagerHooked()
        ensureMapsTtsSpeechBridged()
        markMapsPatched("bydAutomotivePatched")
    }
}
