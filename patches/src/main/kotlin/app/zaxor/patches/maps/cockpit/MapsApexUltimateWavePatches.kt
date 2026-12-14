/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/cockpit/MapsApexUltimateWavePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 100% Clean-Room KazeXor Google Maps 8-Patch Apex Ultimate Wave (21 Exclusive Features)

package app.zaxor.patches.maps.cockpit

import app.morphe.patcher.patch.patch
import app.zaxor.patches.maps.settings.mapsAuroraHubSuitePatch
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_COCKPIT
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_DISPLAY
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_PRIVACY
import app.zaxor.patches.maps.shared.MapsConstants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_FILE
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsLifecycleHooked
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsTelephonyRegionBridged
import app.zaxor.patches.maps.shared.MapsPatchKernel.markMapsPatched

@Suppress("unused")
val mapsTimelineRegionUnlockerPatch = patch(
    name = "Timeline Region & SIM Country Unlocker",
    description = "Non-root TelephonyManager SIM/network country spoof unlocking Timeline, Location History, and regional speed-limit features on restricted SIMs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        ensureMapsTelephonyRegionBridged()
        markMapsPatched("timelineRegionUnlockerPatched")
    }
}

@Suppress("unused")
val mapsUltraCleanCanvasPatch = patch(
    name = "Ultra-Clean Full-Bleed Map Canvas & Smart Auto-Recenter",
    description = "Hides bottom navigation bar, search category chips, and Live View AR buttons for a full-bleed map canvas plus timed Smart Auto-Recenter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("ultraCleanCanvasPatched")
    }
}

@Suppress("unused")
val mapsJoystickAndEphemeralPatch = patch(
    name = "Floating GPS Joystick & Ephemeral Privacy Session",
    description = "Adds an interactive on-screen N/S/E/W Virtual GPS Joystick with configurable step speed plus 1-tap Ephemeral Privacy Session auto-purge on exit.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("joystickAndEphemeralPatched")
    }
}

@Suppress("unused")
val mapsSectionControlPatch = patch(
    name = "Average Speed Section Control & Late-Arrival Guard",
    description = "Calculates real-time highway average-speed zone compliance with remaining safe-speed guidance, target-arrival countdown, and high-contrast turn cues.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("sectionControlPatched")
    }
}

@Suppress("unused")
val mapsWeatherAndSunGlarePatch = patch(
    name = "Live Open-Meteo Weather Pill & Sun-Glare Compass",
    description = "Displays a zero-key Open-Meteo live weather & rain pill alongside a pure-math offline solar azimuth & sun-glare warning compass.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("weatherAndSunGlarePatched")
    }
}

@Suppress("unused")
val mapsGloveLockHardwarePatch = patch(
    name = "Rain & Glove Touch Lock with Volume-Key Zoom",
    description = "Blocks stray raindrop touches with a 2-second hold-to-unlock rain shield, adds glove-friendly Volume-Key map zoom, and auto-dims OLED when stationary.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("gloveLockHardwarePatched")
    }
}

@Suppress("unused")
val mapsObdVehicleLedgerPatch = patch(
    name = "Universal OBD-II Car Telemetry & Odometer Maintenance",
    description = "Decodes standard ELM327 OBD-II PIDs (RPM, Coolant, Fuel) for any vehicle, tracks GPS odometer maintenance intervals, and logs Toll/Fuel/Parking expenses.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("obdVehicleLedgerPatched")
    }
}

@Suppress("unused")
val mapsSurveyFieldToolkitPatch = patch(
    name = "Pro Survey Coordinates, Area Ruler, Geo-Voice & Shipper Checklist",
    description = "Converts WGS84 to VN-2000/UTM/DMS, measures multi-point distance & polygon area, encodes compact Convoy Rendezvous codes, and streamlines multi-drop delivery.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("surveyFieldToolkitPatched")
    }
}
