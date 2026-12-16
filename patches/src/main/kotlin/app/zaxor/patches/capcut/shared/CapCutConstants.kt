/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/capcut/shared/CapCutConstants.kt
// Kotlin / Morphe Patcher / Clean-Room CapCut 20.6.0 constants & 45 feature IDs

package app.zaxor.patches.capcut.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object CapCutConstants {
    const val PACKAGE_CAPCUT = "com.lemon.lvoverseas"
    const val CLONE_PACKAGE_CAPCUT = "com.lemon.lvoverseas.x0r"
    const val EXTENSION_FILE = "extensions/capcut.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/capcut/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}CapCutHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.capcut.CapCutSettingsActivity"
    const val APP_CLASS = "Lcom/vega/launcher/ScaffoldApplication;"
    const val SPLASH_AD_ACTIVITY = "Lcom/vega/business/ad/view/HotStartSplashAdActivity;"
    const val APPLOVIN_FULLSCREEN_ACTIVITY = "Lcom/applovin/adview/AppLovinFullscreenActivity;"
    const val APPLOVIN_IMMERSIVE_ACTIVITY = "Lcom/applovin/adview/AppLovinFullscreenImmersiveActivity;"

    // Verified CapCut 20.6.0 free-tier Epilogue, Ad, Haptic, Share, Web & Export targets
    const val MULTI_TRACK_LAYOUT_CLASS = "Lcom/vega/edit/video/view/MultiTrackLayout;"
    const val ITEM_TRACK_LAYOUT_CLASS = "Lcom/vega/edit/video/view/ItemTrackLayout;"
    const val DELETE_EPILOGUE_DIALOG_CLASS = "Lcom/vega/nativesettings/DeleteEpilogueTipDialog;"
    const val HUB_NATIVE_AD_LOADER_CLASS = "Lcn/capcut/ad/adapter/hubad/banner/HubNativeAdLoader;"
    const val HUB_INTERSTITIAL_AD_LOADER_CLASS = "Lcn/capcut/ad/adapter/hubad/interstitial/HubInterstitialAdLoader;"
    const val HUB_MIX_NATIVE_AD_LOADER_CLASS = "Lcn/capcut/ad/adapter/hubad/mixnative/HubMixNativeAdLoader;"
    const val BUSINESS_AD_LOADER_CLASS = "Lcom/vega/ad/impl/BusinessAdLoaferImpl;"
    const val HOME_BOT_BANNER_FRAGMENT_CLASS = "Lcom/vega/main/home/banner/HomeBotBannerFragment;"
    const val VIBRATE_UTIL_CLASS = "Lcom/vega/util/VibrateUtil;"
    const val WEB_ACTIVITY_CLASS = "Lcom/vega/web/WebActivity;"
    const val TRANS_WEB_ACTIVITY_CLASS = "Lcom/vega/web/TransWebActivity;"
    const val RESEARCH_WEB_ACTIVITY_CLASS = "Lcom/vega/web/ResearchActivity;"
    const val INTENT_SHARE_COMPONENT_CLASS = "Lcom/vega/share/IntentShareComponent;"
    const val EXPORT_ACTIVITY_CLASS = "Lcom/vega/export/edit/view/ExportActivity;"
    const val IMAGE_EXPORT_ACTIVITY_CLASS = "Lcom/vega/export/edit/view/ImageExportActivity;"
    const val AUTO_BACKUP_BANNER_CLASS = "Lcom/vega/cloud/autobackup/view/AutoBackupBannerView;"
    const val AUTO_BACKUP_BANNER_V2_CLASS = "Lcom/vega/cloud/autobackup/view/AutoBackupBannerViewV2;"
    const val AI_CLIPPER_GUIDE_POPUP_CLASS = "Lcom/vega/edit/aiclipper/components/AiClipperGuidePopup;"
    const val AI_VOICE_GUIDE_POPUP_CLASS = "Lcom/vega/edit/aiclipper/components/AiVoiceGuidePopup;"
    const val NATIVE_SIMPLE_VIDEO_PLAYER_CLASS = "Lcom/vega/feedx/nativefeed/video/NativeSimpleVideoPlayerView;"
    const val LYNX_VIDEO_GUI_DOCKER_CLASS = "Lcom/vega/feedx/lynx/widget/LynxVideoGUIDocker;"
    const val LYNX_VIDEO_DOCKER_CLASS = "Lcom/lm/components/lynx/view/videodocker/LynxVideoDocker;"
    const val VIDEO_HOST_PROXY_CLASS = "Lcom/vega/feedx/nativefeed/video/proxy/VideoHostProxy;"
    const val MAIN_APP_UPGRADE_DIALOG_CLASS = "Lcom/vega/main/dialog/AppUpgradeDialog;"
    const val CUTSAME_APP_UPGRADE_DIALOG_CLASS = "Lcom/vega/libcutsame/view/AppUpgradeDialog;"
    const val AIEFFECT_APP_UPGRADE_DIALOG_CLASS = "Lcom/vega/cutsameedit/biz/edit/aieffect/AppUpgradeDialog;"
    const val VERSION_UPDATE_TASK_CLASS = "Lcom/vega/launcher/start/schedule/tasks/VersionUpdateTask;"
    const val VERSION_UPDATE_SERVICE_CLASS = "Lcom/vega/main/update/VersionUpdateService;"
    const val FIRST_LOGIN_ACTIVITY_CLASS = "Lcom/lemon/neoaccount/impl/process/firstlogin/FirstLoginActivity;"
    const val REFERRAL_LOGIN_GUIDE_DIALOG_CLASS = "Lcom/lemon/vega/ug/ui/CampaignGlobalReferralLoginGuideDialog;"
    const val VIP_LOGIN_GUIDE_DIALOG_CLASS = "Lcom/vega/main/widget/CampaignAnchorVipLoginGuideDialog;"
    const val GET_LOGIN_GUIDE_JOB_CLASS = "Lcom/bytedance/sdk/account/job/GetLoginGuideStrategyJob;"
    const val TRANS_LYNX_ACTIVITY_CLASS = "Lcom/vega/main/TransLynxActivity;"
    const val MAIN_LYNX_ACTIVITY_CLASS = "Lcom/vega/main/LynxActivity;"
    const val HELIOS_VALID_DOMAIN_MANAGER_CLASS = "Lcom/bytedance/helios/network/pipeline/ValidDomainManager;"

    const val CERT_BYTEDANCE = "6f33fd446f6e83a767d4fff9c19cecf76059814ea6a7ea71df1d0def2d75db31"
    const val CERT_PLAY_LINEAGE = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · Ad-Free & Declutter"
    const val CATEGORY_STUDIO = "02 · Studio & Hardware"
    const val CATEGORY_PRIVACY = "03 · Privacy & Vault"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY_CAPCUT = Compatibility(
        name = "CapCut",
        packageName = PACKAGE_CAPCUT,
        description = "ByteDance CapCut 20.6.0 with KazeXor clean-room Aurora NLE studio suite: Hot-Start Splash & HubAd Blocker, Free-Tier Default Ending Epilogue Auto-Off, Multi-Platform SMPTE/TikTok/Reels/Shorts Safe-Zone Studio, 120Hz Timeline, Scoped 4K Export Thermal & Keep-Awake Guardian, OLED Studio, Biometric Project Vault Lock, and Aurora v6.0 Control Hub.",
        appIconColor = 0x00C2FF,
        signatures = setOf(CERT_BYTEDANCE, CERT_PLAY_LINEAGE),
        targets = listOf(
            AppTarget(version = "20.6.0", minSdk = 23),
        ),
    )
}

internal object CapCutFeatureId {
    const val SETTINGS_HUB = "cc_settings_hub"
    const val SPLASH_AD_SKIPPER = "cc_splash_ad_skipper"
    const val CLEAN_ENDING_GUARD = "cc_clean_ending_guard"
    const val UPSELL_DECLUTTER = "cc_upsell_declutter"
    const val TELEMETRY_FIREWALL = "cc_telemetry_firewall"
    const val LINK_PHISHING_GUARD = "cc_link_phishing_guard"
    const val STORAGE_CACHE_CLEANER = "cc_storage_cache_cleaner"
    const val REFRESH_120HZ = "cc_refresh_120hz"
    const val KEEP_AWAKE_EXPORT = "cc_keep_awake_export"
    const val OLED_STUDIO = "cc_oled_studio"
    const val NIGHT_DIMMER = "cc_night_dimmer"
    const val AUDIO_VOLUME_CEILING = "cc_audio_volume_ceiling"
    const val EXPORT_HAPTIC_ALERT = "cc_export_haptic_alert"
    const val SAFE_ZONE_OVERLAY = "cc_safe_zone_overlay"
    const val FOCUS_TIMER = "cc_focus_timer"
    const val DOUBLE_BACK_EXIT = "cc_double_back_exit"
    const val BIOMETRIC_VAULT_LOCK = "cc_biometric_vault_lock"
    const val RECENTS_CAPTURE_SHIELD = "cc_recents_capture_shield"
    const val FLIP_TO_HIDE_CURTAIN = "cc_flip_to_hide_curtain"
    const val CLONE_PACKAGE = "cc_clone_package"
    const val CUSTOM_APP_NAME = "cc_custom_app_name"
    const val PLAY_STORE_SHIELD = "cc_play_store_shield"
    const val WATERMARK_FILTER_SUPPRESSOR = "cc_watermark_filter_suppressor"
    const val ENDING_CLIP_AUTO_SKIP = "cc_ending_clip_auto_skip"
    const val TEMPLATE_PREVIEW_MUTE = "cc_template_preview_mute"
    const val CLOUD_SYNC_NAG_SILENCER = "cc_cloud_sync_nag_silencer"
    const val RENDER_CACHE_PRUNER = "cc_render_cache_pruner"
    const val DRAFT_LOCAL_BACKUP = "cc_draft_local_backup"
    const val TIMELINE_LANDSCAPE_PRECISION = "cc_timeline_landscape_precision"
    const val CUSTOM_BRAND_LOGO_OVERLAY = "cc_custom_brand_logo_overlay"
    const val ASPECT_RATIO_MULTI_GUIDE = "cc_aspect_ratio_multi_guide"
    const val TUTORIAL_TOOLTIP_SILENCER = "cc_tutorial_tooltip_silencer"
    const val AUDIO_PEAK_CLIPPING_GUARD = "cc_audio_peak_clipping_guard"
    const val AI_CHIP_DECLUTTER = "cc_ai_chip_declutter"
    const val EXPORT_THERMAL_GUARD = "cc_export_thermal_guard"
    const val HIDE_COMMERCE_STORE_UPSELLS = "cc_hide_commerce_upsells"
    const val AUTODIM_PREVIEW_CONTROLS = "cc_autodim_preview_controls"
    const val EXPORT_BITRATE_REFERENCE = "cc_export_bitrate_reference"
    const val DISABLE_SCRUB_HAPTIC_SPAM = "cc_disable_scrub_haptic"
    const val DISABLE_VIRAL_SOUND_SUGGEST = "cc_disable_viral_sound_suggest"
    const val EXPORT_COMPLETE_SCREEN_SAVER = "cc_export_complete_screen_saver"
    const val COMPACT_PROJECT_LIST_VIEW = "cc_compact_project_list"
    const val HIDE_CAPTION_PAID_LABELS = "cc_hide_caption_paid_labels"
    const val CLEAN_AUDIO_EXPORT_HELPER = "cc_clean_audio_export_helper"
    const val LARGE_DRAFT_THUMBNAILS = "cc_large_draft_thumbnails"
    const val IN_APP_UPDATE_BLOCKER = "cc_in_app_update_blocker"
    const val LOGIN_PROMPT_BLOCKER = "cc_login_prompt_blocker"
    const val VPN_PROXY_COMPATIBILITY = "cc_vpn_proxy_compatibility"
    const val LOCALE_ASSETS_SLIMMER = "cc_locale_assets_slimmer"
    const val UNUSED_NATIVE_LIBS_SLIMMER = "cc_unused_native_libs_slimmer"
    const val UNSAFE_PACKAGE_MODAL_BLOCKER = "cc_unsafe_package_modal_blocker"
    const val FUNCTIONAL_HOSTS_ALLOWLIST = "cc_functional_hosts_allowlist"
}
