/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/hypic/shared/HypicConstants.kt

package app.zaxor.patches.hypic.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object HypicConstants {
    const val PACKAGE_NAME = "com.xt.retouchoversea"
    const val CLONE_PACKAGE_NAME = "com.xt.retouchoversea.x0r"
    const val EXTENSION_FILE = "extensions/hypic.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/hypic/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}HypicHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.hypic.HypicSettingsActivity"
    const val APP_CLASS = "Lcom/xt/retouch/MainApplication;"

    const val CERT_1 = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"
    const val CERT_2 = "bb3afb81a8a2c4fd8cdb786f09afe378d29859ecbcef82365590bf3787e64a7c"
    const val STOCK_SIGNING_SHA1 = "f325a8d4ed670f0441fd89906f2267427a592a55"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · Ad-Free & Declutter"
    const val CATEGORY_PRIVACY = "02 · Privacy & Stealth"
    const val CATEGORY_UX = "03 · Appearance & Hardware UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY = Compatibility(
        name = "Hypic",
        packageName = PACKAGE_NAME,
        description = "Hypic Photo Editor with KazeXor 14-patch clean-room Aurora suite: Album & Gallery Banner Ad Switch Blocker, OLED Pure Black Studio, 120Hz, Keep Screen Awake, Biometric Vault Lock, and Aurora v6.0 Control Hub.",
        appIconColor = 0xFF2D87,
        signatures = setOf(CERT_1, CERT_2),
        targets = listOf(
            AppTarget(version = "10.4.0", minSdk = 23),
        ),
    )
}

internal object HypicFeatureId {
    const val SETTINGS_HUB = "hp_settings_hub"
    const val BANNER_AD_SWITCH_BLOCKER = "hp_banner_ad_blocker"
    const val LINK_SANITIZER = "hp_link_sanitizer"
    const val ANTIPHISHING_GUARD = "hp_antiphishing_guard"
    const val TELEMETRY_SHIELD = "hp_telemetry_shield"
    const val BIOMETRIC_APP_LOCK = "hp_biometric_lock"
    const val RECENTS_PRIVACY_VEIL = "hp_recents_veil"
    const val FLIP_TO_HIDE_PANIC = "hp_flip_panic"
    const val OLED_BLACK = "hp_oled_black"
    const val BEDTIME_DIMMER = "hp_bedtime_dimmer"
    const val REFRESH_120HZ = "hp_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "hp_keep_awake"
    const val DOUBLE_BACK_EXIT = "hp_double_back_exit"
    const val CLONE_PACKAGE = "hp_clone_package"
    const val CUSTOM_APP_NAME = "hp_custom_app_name"
    const val PLAY_STORE_SHIELD = "hp_play_store_shield"
    const val EXPORT_WATERMARK_GUARD = "hp_export_watermark_guard"
    const val VIP_POPUP_DECLUTTER = "hp_vip_popup_declutter"
    const val EXPORT_CACHE_CLEANER = "hp_export_cache_cleaner"
    const val STUDIO_VOLUME_GUARD = "hp_studio_volume_guard"
    const val EXIF_GPS_PRIVACY_SCRUBBER = "hp_exif_gps_scrubber"
    const val LOSSLESS_EXPORT_QUALITY_LOCK = "hp_lossless_export_lock"
    const val SPLIT_BEFORE_AFTER_COMPARATOR = "hp_split_before_after"
    const val PRESERVE_ORIGINAL_TIMESTAMP = "hp_preserve_timestamp"
    const val HIDE_DISCOVER_COMMUNITY = "hp_hide_discover_community"
    const val GOLDEN_RATIO_CROP_GRID = "hp_golden_ratio_crop_grid"
    const val DUPLICATE_SAVE_GUARD = "hp_duplicate_save_guard"
    const val SRGB_COLOR_DIMMER_BYPASS = "hp_srgb_color_dimmer_bypass"
    const val HIDE_AI_AVATAR_PROMOS = "hp_hide_ai_avatar_promos"
    const val DISABLE_GESTURE_TOOLTIPS = "hp_disable_gesture_tooltips"
    const val CLEAN_EXPORT_FOLDER_GUARD = "hp_clean_export_folder"
    const val LONG_EDIT_EYEBREAK_GUARD = "hp_long_edit_eyebreak"
    const val DISABLE_CLOUD_STICKER_PRELOAD = "hp_disable_sticker_preload"
    const val PORTRAIT_SHARPNESS_FOCUS = "hp_portrait_sharpness_focus"
    const val HIDE_TIKTOK_CAPCUT_CROSSPROMO = "hp_hide_crosspromo_export"
    const val HIDE_TRENDING_LAUNCH_CAROUSEL = "hp_hide_trending_launch"
    const val ASPECT_RATIO_EXPORT_GUARD = "hp_aspect_ratio_export_guard"
    const val UNDO_STACK_RAM_HYGIENE = "hp_undo_stack_ram_hygiene"
    const val UNLOCK_PRO_STUDIO = "hp_unlock_pro_studio"
    const val HIDE_UPGRADE_PROMOTIONS = "hp_hide_upgrade_promos"
    const val REMOVE_REINSTALL_PROMPT = "hp_remove_reinstall_prompt"
    const val GMSCORE_SIGNIN_BRIDGE = "hp_gmscore_bridge"
}
