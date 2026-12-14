/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramConstants.kt
// Kotlin / Morphe Patcher / Clean-Room Instagram Aurora constants & 105-feature IDs

package app.zaxor.patches.instagram.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object InstagramConstants {
    const val PACKAGE_INSTAGRAM = "com.instagram.android"
    const val CLONE_PACKAGE_INSTAGRAM = "com.instagram.android.x0r"
    const val EXTENSION_FILE = "extensions/instagram.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/instagram/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}InstagramHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.instagram.InstagramSettingsActivity"
    const val APP_SHELL_TYPE = "Lcom/instagram/app/InstagramAppShell;"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PRIVACY = "Privacy"
    const val CATEGORY_ADS_FEED = "Ads & Feed"
    const val CATEGORY_APPEARANCE = "Appearance"
    const val CATEGORY_PLAYBACK = "Playback"
    const val CATEGORY_AUDIO_FOCUS = "Audio & Focus"
    const val CATEGORY_STUDIOS = "Studios"
    const val CATEGORY_SECURITY = "Security"
    const val CATEGORY_SETUP = "Setup"

    val COMPATIBILITY_INSTAGRAM = Compatibility(
        name = "Instagram",
        packageName = PACKAGE_INSTAGRAM,
        appIconColor = 0xE1306C,
        targets = listOf(
            AppTarget(version = "458.0.0.58.163", minSdk = 28),
        ),
    )
}

internal object InstagramFeatureId {
    const val SETTINGS_HUB = "ig_settings_hub"
    const val GHOST_STORY_VIEWER = "ig_ghost_story_viewer"
    const val GHOST_DM_READ_RECEIPT = "ig_ghost_dm_read_receipt"
    const val STEALTH_DM_TYPING = "ig_stealth_dm_typing"
    const val EPHEMERAL_SCREENSHOT_SHIELD = "ig_ephemeral_screenshot_shield"
    const val SPONSORED_FEED_REELS = "ig_sponsored_feed_reels"
    const val META_AI_PURGE = "ig_meta_ai_purge"
    const val THREADS_SUPPRESSOR = "ig_threads_suppressor"
    const val SUGGESTED_FOLLOW_HIDER = "ig_suggested_follow_hider"
    const val REELS_TAB_DECLUTTER = "ig_reels_tab_declutter"
    const val CLEAN_SHARE_URLS = "ig_clean_share_urls"
    const val ZERO_AD_ID_TELEMETRY = "ig_zero_ad_id_telemetry"
    const val TRUE_BLACK_OLED = "ig_true_black_oled"
    const val OLED_BEDTIME_VEIL = "ig_oled_bedtime_veil"
    const val REFRESH_120HZ = "ig_refresh_120hz"
    const val CUSTOM_FONT_SCALE = "ig_custom_font_scale"
    const val KEEP_SCREEN_AWAKE = "ig_keep_screen_awake"
    const val DOUBLE_BACK_EXIT = "ig_double_back_exit"
    const val MUTE_UI_HAPTICS = "ig_mute_ui_haptics"
    const val REELS_TOUCH_LOCK_VOL = "ig_reels_touch_lock_vol"
    const val AUDIO_CLARITY_EQ = "ig_audio_clarity_eq"
    const val EAR_HEALTH_CEILING = "ig_ear_health_ceiling"
    const val NOISY_AUTO_PAUSE = "ig_noisy_auto_pause"
    const val DOOMSCROLL_CURFEW = "ig_doomscroll_curfew"
    const val CAPTION_HASHTAG_VAULT = "ig_caption_hashtag_vault"
    const val BIOMETRIC_PIN_LOCK = "ig_biometric_pin_lock"
    const val RECENTS_PRIVACY_SHIELD = "ig_recents_privacy_shield"
    const val PROXY_ROUTER = "ig_proxy_router"
    const val CLONE_PACKAGE = "ig_clone_package"
    const val CUSTOM_APP_NAME = "ig_custom_app_name"
    const val PLAY_STORE_UPDATE_SHIELD = "ig_play_store_update_shield"
    const val MOBILECONFIG_DEV_LAB = "ig_mobileconfig_dev_lab"
    const val HD_MEDIA_AVATAR_SAVER = "ig_hd_media_avatar_saver"
    const val REELS_SPEED_STORY_FREEZE = "ig_reels_speed_story_freeze"
    const val ACCIDENTAL_ACTION_GUARD = "ig_accidental_action_guard"
    const val COPY_TRANSLATE_STUDIO = "ig_copy_translate_studio"
    const val RECALLED_DM_VIEWONCE_VAULT = "ig_recalled_dm_viewonce_vault"
    const val REELS_AUTO_MUTE = "ig_reels_auto_mute"
    const val HIGH_RES_UPLOAD_BOOST = "ig_high_res_upload_boost"
    const val CLIPBOARD_LINK_SANITIZER = "ig_clipboard_link_sanitizer"
    const val EXPLORE_SEARCH_PURGE = "ig_explore_search_purge"
    const val HARDWARE_AV1_DECODE = "ig_hardware_av1_decode"
    // Wave 3 & Wave 4 Apex Clean-Room Suite (30 modular patches -> 72 total)
    const val ANONYMOUS_LIVE_INSTANTS = "ig_anonymous_live_instants"
    const val STEALTH_ACTIVE_STATUS = "ig_stealth_active_status"
    const val WATCH_FEED_HISTORY_BLOCKER = "ig_watch_feed_history_blocker"
    const val MANUAL_POST_REPLY_SEEN = "ig_manual_post_reply_seen"
    const val GHOST_MODE_ACTION_LOCK = "ig_ghost_mode_action_lock"
    const val ALLOW_SCREENSHOTS_UNLOCK = "ig_allow_screenshots_unlock"
    const val INBOX_LOCK_HIDDEN_THREADS = "ig_inbox_lock_hidden_threads"
    const val DM_VOICE_AND_MEDIA_SAVER = "ig_dm_voice_and_media_saver"
    const val DM_MACROS_AND_BOOKMARKS = "ig_dm_macros_and_bookmarks"
    const val DM_ANTIPHISH_CALL_BLOCKER = "ig_dm_antiphish_call_blocker"
    const val FORCE_SDR_ANTI_HDR = "ig_force_sdr_anti_hdr"
    const val PINCH_ZOOM_FULLRES_VIEWER = "ig_pinch_zoom_fullres_viewer"
    const val SMART_NAMING_BATCH_SAVER = "ig_smart_naming_batch_saver"
    const val REELS_SEEK_FEED_2X_HOLD = "ig_reels_seek_feed_2x_hold"
    const val REELS_SCROLL_LOCK_QUOTA = "ig_reels_scroll_lock_quota"
    const val BACKGROUND_AUDIO_LIVE_PIP = "ig_background_audio_live_pip"
    const val START_WITH_SOUND_AUTOSCROLL = "ig_start_with_sound_autoscroll"
    const val REELS_AUDIO_CAPTION_EXTRACTOR = "ig_reels_audio_caption_extractor"
    const val STORY_LOOP_MENTIONS_LEDGER = "ig_story_loop_mentions_ledger"
    const val UPLOAD_EXIF_STRIPPER_HDR = "ig_upload_exif_stripper_hdr"
    const val FOLLOWING_FIRST_STARTUP_TAB = "ig_following_first_startup_tab"
    const val KEYWORD_BOT_COMMENT_FILTER = "ig_keyword_bot_comment_filter"
    const val EXACT_TIMESTAMPS_HIDDEN_LIKES = "ig_exact_timestamps_hidden_likes"
    const val PASSIVE_FRIENDSHIP_SNAPSHOT = "ig_passive_friendship_snapshot"
    const val GESTURE_GUARDS_NO_DOUBLETAP = "ig_gesture_guards_no_doubletap"
    const val EXTERNAL_BROWSER_SHARE_DOMAIN = "ig_external_browser_share_domain"
    const val NAVBAR_NOTES_CUSTOMIZER = "ig_navbar_notes_customizer"
    const val LIQUID_GLASS_M3_THEME = "ig_liquid_glass_m3_theme"
    const val CLOSE_FRIENDS_GUARD_QUIET_ALERTS = "ig_close_friends_guard_quiet_alerts"
    const val AUTO_ECO_CACHE_PRO_HUD = "ig_auto_eco_cache_pro_hud"
    // Wave 4 Complete Parity Apex Suite (28 modular patches -> 100 total)
    const val STRIP_UNUSED_PERMISSIONS = "ig_strip_unused_permissions"
    const val CUSTOM_VERSION_CODE = "ig_custom_version_code"
    const val NOTIFICATION_CHANNEL_CUSTOMIZER = "ig_notification_channel_customizer"
    const val VIRTUAL_GPS_SPOOFER = "ig_virtual_gps_spoofer"
    const val CUSTOM_FONT_APPLE_EMOJI = "ig_custom_font_apple_emoji"
    const val MICROG_SIGNATURE_TRUST_BRIDGE = "ig_microg_signature_trust_bridge"
    const val AR_EFFECTS_ASSET_SLIMMER = "ig_ar_effects_asset_slimmer"
    const val CHAT_ONLY_MINIMALIST = "ig_chat_only_minimalist"
    const val LONG_PRESS_CHAT_PREVIEWER = "ig_long_press_chat_previewer"
    const val LOCAL_VOICE_CALL_RECORDER = "ig_local_voice_call_recorder"
    const val KEYBOARD_GIFS_PRIMARY_GENERAL = "ig_keyboard_gifs_primary_general"
    const val DM_SCROLL_ANCHOR_GALLERY = "ig_dm_scroll_anchor_gallery"
    const val CHAT_BUBBLES_COMPOSER_UI = "ig_chat_bubbles_composer_ui"
    const val PROFILE_REELS_SORT_DATE_JUMP = "ig_profile_reels_sort_date_jump"
    const val CAROUSEL_ARROWS_QUICK_SAVE = "ig_carousel_arrows_quick_save"
    const val COMMENT_SEARCH_EXPAND_QUIET = "ig_comment_search_expand_quiet"
    const val SEARCH_MAP_RECENTS_ACTIVITY = "ig_search_map_recents_activity"
    const val PROFILE_MENU_SWIPE_NAV = "ig_profile_menu_swipe_nav"
    const val INSTANTS_GALLERY_SAVER_UPLOADER = "ig_instants_gallery_saver_uploader"
    const val VP9_CODEC_QUALITY_LOCK = "ig_vp9_codec_quality_lock"
    const val REELS_MINIPLAYER_RESUME_SLEEP = "ig_reels_miniplayer_resume_sleep"
    const val STORY_BAR_RING_LAYOUT_STUDIO = "ig_story_bar_ring_layout_studio"
    const val STORY_PRIORITY_ZOOM_PLAYBACK = "ig_story_priority_zoom_playback"
    const val REELS_AMBIENT_GLOW_BLUR = "ig_reels_ambient_glow_blur"
    const val TABLET_LAYOUT_PERSISTENT_BARS = "ig_tablet_layout_persistent_bars"
    const val CUSTOM_BRANDING_LIKE_FX_IOS = "ig_custom_branding_like_fx_ios"
    const val GRANULAR_SURFACE_HIDER = "ig_granular_surface_hider"
    const val GRANULAR_BUTTON_SETTINGS_HIDER = "ig_granular_button_settings_hider"
    // Wave 5 Signature KazeXor Exclusive Suite (5 real-hardware original patches -> 105 total)
    const val FLIP_TO_HIDE_PANIC = "ig_flip_to_hide_panic"
    const val DM_CONTACT_CRM_NOTES = "ig_dm_contact_crm_notes"
    const val CREATOR_SAFE_ZONE_GUIDE = "ig_creator_safe_zone_guide"
    const val CIRCADIAN_WARM_BURN_IN_GUARD = "ig_circadian_warm_burn_in_guard"
    const val MEDIA_FORENSIC_QUOTE_INSPECTOR = "ig_media_forensic_quote_inspector"

    val ALL: List<String> = listOf(
        SETTINGS_HUB,
        GHOST_STORY_VIEWER,
        GHOST_DM_READ_RECEIPT,
        STEALTH_DM_TYPING,
        EPHEMERAL_SCREENSHOT_SHIELD,
        SPONSORED_FEED_REELS,
        META_AI_PURGE,
        THREADS_SUPPRESSOR,
        SUGGESTED_FOLLOW_HIDER,
        REELS_TAB_DECLUTTER,
        CLEAN_SHARE_URLS,
        ZERO_AD_ID_TELEMETRY,
        TRUE_BLACK_OLED,
        OLED_BEDTIME_VEIL,
        REFRESH_120HZ,
        CUSTOM_FONT_SCALE,
        KEEP_SCREEN_AWAKE,
        DOUBLE_BACK_EXIT,
        MUTE_UI_HAPTICS,
        REELS_TOUCH_LOCK_VOL,
        AUDIO_CLARITY_EQ,
        EAR_HEALTH_CEILING,
        NOISY_AUTO_PAUSE,
        DOOMSCROLL_CURFEW,
        CAPTION_HASHTAG_VAULT,
        BIOMETRIC_PIN_LOCK,
        RECENTS_PRIVACY_SHIELD,
        PROXY_ROUTER,
        CLONE_PACKAGE,
        CUSTOM_APP_NAME,
        PLAY_STORE_UPDATE_SHIELD,
        MOBILECONFIG_DEV_LAB,
        HD_MEDIA_AVATAR_SAVER,
        REELS_SPEED_STORY_FREEZE,
        ACCIDENTAL_ACTION_GUARD,
        COPY_TRANSLATE_STUDIO,
        RECALLED_DM_VIEWONCE_VAULT,
        REELS_AUTO_MUTE,
        HIGH_RES_UPLOAD_BOOST,
        CLIPBOARD_LINK_SANITIZER,
        EXPLORE_SEARCH_PURGE,
        HARDWARE_AV1_DECODE,
        ANONYMOUS_LIVE_INSTANTS,
        STEALTH_ACTIVE_STATUS,
        WATCH_FEED_HISTORY_BLOCKER,
        MANUAL_POST_REPLY_SEEN,
        GHOST_MODE_ACTION_LOCK,
        ALLOW_SCREENSHOTS_UNLOCK,
        INBOX_LOCK_HIDDEN_THREADS,
        DM_VOICE_AND_MEDIA_SAVER,
        DM_MACROS_AND_BOOKMARKS,
        DM_ANTIPHISH_CALL_BLOCKER,
        FORCE_SDR_ANTI_HDR,
        PINCH_ZOOM_FULLRES_VIEWER,
        SMART_NAMING_BATCH_SAVER,
        REELS_SEEK_FEED_2X_HOLD,
        REELS_SCROLL_LOCK_QUOTA,
        BACKGROUND_AUDIO_LIVE_PIP,
        START_WITH_SOUND_AUTOSCROLL,
        REELS_AUDIO_CAPTION_EXTRACTOR,
        STORY_LOOP_MENTIONS_LEDGER,
        UPLOAD_EXIF_STRIPPER_HDR,
        FOLLOWING_FIRST_STARTUP_TAB,
        KEYWORD_BOT_COMMENT_FILTER,
        EXACT_TIMESTAMPS_HIDDEN_LIKES,
        PASSIVE_FRIENDSHIP_SNAPSHOT,
        GESTURE_GUARDS_NO_DOUBLETAP,
        EXTERNAL_BROWSER_SHARE_DOMAIN,
        NAVBAR_NOTES_CUSTOMIZER,
        LIQUID_GLASS_M3_THEME,
        CLOSE_FRIENDS_GUARD_QUIET_ALERTS,
        AUTO_ECO_CACHE_PRO_HUD,
        STRIP_UNUSED_PERMISSIONS,
        CUSTOM_VERSION_CODE,
        NOTIFICATION_CHANNEL_CUSTOMIZER,
        VIRTUAL_GPS_SPOOFER,
        CUSTOM_FONT_APPLE_EMOJI,
        MICROG_SIGNATURE_TRUST_BRIDGE,
        AR_EFFECTS_ASSET_SLIMMER,
        CHAT_ONLY_MINIMALIST,
        LONG_PRESS_CHAT_PREVIEWER,
        LOCAL_VOICE_CALL_RECORDER,
        KEYBOARD_GIFS_PRIMARY_GENERAL,
        DM_SCROLL_ANCHOR_GALLERY,
        CHAT_BUBBLES_COMPOSER_UI,
        PROFILE_REELS_SORT_DATE_JUMP,
        CAROUSEL_ARROWS_QUICK_SAVE,
        COMMENT_SEARCH_EXPAND_QUIET,
        SEARCH_MAP_RECENTS_ACTIVITY,
        PROFILE_MENU_SWIPE_NAV,
        INSTANTS_GALLERY_SAVER_UPLOADER,
        VP9_CODEC_QUALITY_LOCK,
        REELS_MINIPLAYER_RESUME_SLEEP,
        STORY_BAR_RING_LAYOUT_STUDIO,
        STORY_PRIORITY_ZOOM_PLAYBACK,
        REELS_AMBIENT_GLOW_BLUR,
        TABLET_LAYOUT_PERSISTENT_BARS,
        CUSTOM_BRANDING_LIKE_FX_IOS,
        GRANULAR_SURFACE_HIDER,
        GRANULAR_BUTTON_SETTINGS_HIDER,
        FLIP_TO_HIDE_PANIC,
        DM_CONTACT_CRM_NOTES,
        CREATOR_SAFE_ZONE_GUIDE,
        CIRCADIAN_WARM_BURN_IN_GUARD,
        MEDIA_FORENSIC_QUOTE_INSPECTOR,
    )
}
