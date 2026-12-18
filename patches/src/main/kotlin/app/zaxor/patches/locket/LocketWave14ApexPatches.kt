/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Locket Wave 14 Apex Expansion (35 original patches -> 100 total)

package app.zaxor.patches.locket

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

@Suppress("unused")
val locketSyncedLyricsPhotoCardPatch = patch(
    name = "Synced Music Lyrics Photo Card",
    description = "Overlays live synced song lyrics onto captured Locket moments when Apple Music, Spotify, or YouTube Music is playing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SYNCED_LYRICS_PHOTO_CARD)
    }
}

@Suppress("unused")
val locketGalleryVideoCompressorPatch = patch(
    name = "Smart Gallery Video Trimmer & Compressor",
    description = "Trims long gallery videos up to 60 seconds and compresses them under Locket's 6 MiB upload budget automatically.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.GALLERY_VIDEO_COMPRESSOR)
    }
}

@Suppress("unused")
val locketAutoApplyApexFxPatch = patch(
    name = "Auto-Apply Apex Studio FX on Capture",
    description = "Automatically applies your active Apex Studio skin tone, Black Mist glow, and Polaroid frame right after capture.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.AUTO_APPLY_APEX_FX)
    }
}

@Suppress("unused")
val locketLiveFocusPeakingPatch = patch(
    name = "Live Focus Peaking & Sharpness Assist",
    description = "Highlights crisp in-focus edges in the camera viewfinder so close-up and night shots stay razor sharp.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.LIVE_FOCUS_PEAKING)
    }
}

@Suppress("unused")
val locketCinemaAspectMasksPatch = patch(
    name = "Cinema Aspect-Ratio Viewfinder Masks",
    description = "Adds toggleable 2.39:1 Anamorphic, 16:9 Cinema, and 4:5 Portrait framing guides over the square camera preview.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CINEMA_ASPECT_MASKS)
    }
}

@Suppress("unused")
val locketKelvinWhiteBalancePatch = patch(
    name = "Manual Kelvin White-Balance Tuner",
    description = "Fine-tunes camera warmth and coolness continuously from 2500K tungsten to 8500K crisp daylight.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.KELVIN_WHITE_BALANCE)
    }
}

@Suppress("unused")
val locketOrganicFilmGrainPatch = patch(
    name = "Analog 35mm Organic Film Grain Engine",
    description = "Synthesizes natural fine 35mm luminance grain onto captured moments for authentic analog film texture.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.ORGANIC_FILM_GRAIN)
    }
}

@Suppress("unused")
val locketOpticalVignetteGlowPatch = patch(
    name = "Optical Lens Vignette & Soft Edge Glow",
    description = "Applies subtle radial optical lens falloff and soft peripheral glow to draw focus toward the subject.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.OPTICAL_VIGNETTE_GLOW)
    }
}

@Suppress("unused")
val locketWarmRingLightFillPatch = patch(
    name = "Front-Camera Warm Ring-Light Fill",
    description = "Projects a soft peach-warm perimeter ring light around the front viewfinder for flattering low-light selfies.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WARM_RING_LIGHT_FILL)
    }
}

@Suppress("unused")
val locketOneHandedShutterShiftPatch = patch(
    name = "One-Handed Reachability Shutter Shift",
    description = "Shifts the shutter and zoom bar comfortably toward the left or right thumb for effortless one-handed capture.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.ONE_HANDED_SHUTTER_SHIFT)
    }
}

@Suppress("unused")
val locketMoodAuraRingOverlaysPatch = patch(
    name = "Ambient Mood Aura Ring Overlays",
    description = "Frames your captured moment with a customizable pastel or neon mood aura ring before sending.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MOOD_AURA_RING_OVERLAYS)
    }
}

@Suppress("unused")
val locketDailyPhotoPromptSparkPatch = patch(
    name = "Daily Creative Photo Prompt Spark",
    description = "Shows an optional daily bilingual creative photography prompt inside the Hub to inspire fresh moments.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.DAILY_PHOTO_PROMPT_SPARK)
    }
}

@Suppress("unused")
val locketWidgetClockWeatherHudPatch = patch(
    name = "Home Widget Clock & Weather Mini-HUD",
    description = "Renders a compact time and temperature pill in the corner of your Home Screen Locket widget.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_CLOCK_WEATHER_HUD)
    }
}

@Suppress("unused")
val locketWidgetCustomCornerRadiusPatch = patch(
    name = "Custom Home Widget Corner Radius",
    description = "Adjusts the Home Screen Locket widget rounding cleanly between sharp 8dp cards and pill-soft 40dp frames.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_CUSTOM_CORNER_RADIUS)
    }
}

@Suppress("unused")
val locketWidgetAmoledNightDimmerPatch = patch(
    name = "AMOLED Night Dimmer for Home Widgets",
    description = "Gently dims bright white Home Screen Locket photos at night to prevent eye strain on OLED displays.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_AMOLED_NIGHT_DIMMER)
    }
}

@Suppress("unused")
val locketWidgetCustomFrameUploaderPatch = patch(
    name = "Custom Image Widget Frame Uploader",
    description = "Lets you pick any custom PNG or JPG image from your gallery to wrap Locket moments and widget frames.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_CUSTOM_FRAME_UPLOADER)
    }
}

@Suppress("unused")
val locketWidgetNightBatteryGuardPatch = patch(
    name = "Smart Widget Night & Low-Battery Guard",
    description = "Pauses background widget refreshes during sleeping hours (00:00–06:00) or when battery drops below 15%.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_NIGHT_BATTERY_GUARD)
    }
}

@Suppress("unused")
val locketWidgetFriendBorderPalettePatch = patch(
    name = "Per-Friend Custom Widget Border Palette",
    description = "Color-codes your Home Screen Locket widget border automatically based on which friend sent the latest moment.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_FRIEND_BORDER_PALETTE)
    }
}

@Suppress("unused")
val locketPrivateOnlyMePostingPatch = patch(
    name = "Private Only-Me Journal Posting Mode",
    description = "Adds a one-tap Only-Me privacy mode in Apex Studio to keep personal daily photo logs strictly private.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.PRIVATE_ONLY_ME_POSTING)
    }
}

@Suppress("unused")
val locketQuietHoursDndSchedulerPatch = patch(
    name = "Quiet-Hours Notification DND Scheduler",
    description = "Silences non-VIP Locket push chimes automatically during your configured night or study quiet hours.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.QUIET_HOURS_DND_SCHEDULER)
    }
}

@Suppress("unused")
val locketCustomExifModelSignaturePatch = patch(
    name = "Custom EXIF Camera Model Signature",
    description = "Writes a custom camera model tag (e.g. Leica M11, Fujifilm X100VI) into locally exported Locket photos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CUSTOM_EXIF_MODEL_SIGNATURE)
    }
}

@Suppress("unused")
val locketWifiOnlyHdUploadGuardPatch = patch(
    name = "Wi-Fi-Only Deferred HD Upload Guard",
    description = "Automatically steps down cellular upload bitrate on 4G/5G while preserving full HD quality over Wi-Fi.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIFI_ONLY_HD_UPLOAD_GUARD)
    }
}

@Suppress("unused")
val locketThermalVideoBitrateShieldPatch = patch(
    name = "Thermal-Aware Long-Video Bitrate Shield",
    description = "Adapts 30s–60s video encoder bitrate automatically when device temperature rises to prevent frame drops.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.THERMAL_VIDEO_BITRATE_SHIELD)
    }
}

@Suppress("unused")
val locketPocketShutterTouchLockPatch = patch(
    name = "Accidental Pocket-Shutter Touch Lock",
    description = "Requires a deliberate touch confirmation when proximity or orientation indicates the phone is in a pocket.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.POCKET_SHUTTER_TOUCH_LOCK)
    }
}

@Suppress("unused")
val locketSmartStorageAutoCleanerPatch = patch(
    name = "Smart Locket Storage Quota & Auto-Cleaner",
    description = "Prunes stale temporary thumbnails older than 7 days automatically while strictly preserving login and Vaults.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SMART_STORAGE_AUTO_CLEANER)
    }
}
