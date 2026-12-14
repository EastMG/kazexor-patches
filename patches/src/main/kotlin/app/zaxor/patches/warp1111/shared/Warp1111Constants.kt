/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/warp1111/shared/Warp1111Constants.kt

package app.zaxor.patches.warp1111.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Warp1111Constants {
    const val PACKAGE_NAME = "com.cloudflare.onedotonedotonedotone"
    const val CLONE_PACKAGE_NAME = "com.cloudflare.onedotonedotonedotone.x0r"
    const val EXTENSION_FILE = "extensions/warp1111.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/warp1111/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}Warp1111Hooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.warp1111.Warp1111SettingsActivity"
    const val APP_CLASS = "Lcom/cloudflare/app/App;"

    const val CERT_1 = "273a3a5e09dc720d3b3945162e724d9a69b21fc542bed7457f115966b145e8bc"
    const val CERT_2 = "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_DECLUTTER = "01 · Ad-Free & Declutter"
    const val CATEGORY_PRIVACY = "02 · Privacy & Stealth"
    const val CATEGORY_UX = "03 · Appearance & Hardware UX"
    const val CATEGORY_SETUP = "04 · Setup & Coexistence"

    val COMPATIBILITY = Compatibility(
        name = "1.1.1.1 WARP",
        packageName = PACKAGE_NAME,
        description = "Cloudflare 1.1.1.1 WARP with KazeXor 13-patch clean-room Aurora suite: Fast Splash Bypass, Upsell Banner Declutter, OLED Pure Black, 120Hz, Biometric App Lock, and Aurora v6.0 Control Hub.",
        appIconColor = 0xF38020,
        signatures = setOf(CERT_1, CERT_2),
        targets = listOf(
            AppTarget(version = "6.38.12", minSdk = 24),
        ),
    )
}

internal object Warp1111FeatureId {
    const val SETTINGS_HUB = "wp_settings_hub"
    const val FAST_SPLASH_BYPASS = "wp_fast_splash"
    const val LINK_SANITIZER = "wp_link_sanitizer"
    const val ANTIPHISHING_GUARD = "wp_antiphishing_guard"
    const val TELEMETRY_SHIELD = "wp_telemetry_shield"
    const val BIOMETRIC_APP_LOCK = "wp_biometric_lock"
    const val RECENTS_PRIVACY_VEIL = "wp_recents_veil"
    const val FLIP_TO_HIDE_PANIC = "wp_flip_panic"
    const val OLED_BLACK = "wp_oled_black"
    const val BEDTIME_DIMMER = "wp_bedtime_dimmer"
    const val REFRESH_120HZ = "wp_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "wp_keep_awake"
    const val DOUBLE_BACK_EXIT = "wp_double_back_exit"
    const val CLONE_PACKAGE = "wp_clone_package"
    const val CUSTOM_APP_NAME = "wp_custom_app_name"
    const val PLAY_STORE_SHIELD = "wp_play_store_shield"
    const val REFERRAL_UPSELL_HIDER = "wp_referral_upsell_hider"
    const val CRASHLYTICS_TELEMETRY_TRIM = "wp_crashlytics_trim"
    const val DNS_QUICK_ACCESS = "wp_dns_quick_access"
    const val TUNNEL_AWAKE_GUARD = "wp_tunnel_awake_guard"
    const val AUTO_CONNECT_HELPER = "wp_auto_connect_helper"
    const val LIVE_LATENCY_REGION_PILL = "wp_live_latency_region_pill"
    const val SPLIT_TUNNEL_VN_PRESET = "wp_split_tunnel_vn_preset"
    const val DNS_LEAK_QUICK_CHECK = "wp_dns_leak_quick_check"
    const val HIDE_ZERO_TRUST_UPSELL = "wp_hide_zero_trust_upsell"
    const val PROTOCOL_SWITCH_SHORTCUT = "wp_protocol_switch_shortcut"
    const val CAPTIVE_PORTAL_REMINDER = "wp_captive_portal_reminder"
    const val NETWORK_HANDOFF_STABILITY = "wp_network_handoff_stability"
    const val HIDE_EARN_GB_SHARE_CARDS = "wp_hide_earn_gb_cards"
    const val WARP_ADVANCED_SETTINGS_JUMP = "wp_advanced_settings_jump"
    const val MINIMAL_SINGLE_SWITCH_UI = "wp_minimal_single_switch"
    const val DISABLE_DISCONNECT_SURVEY = "wp_disable_disconnect_survey"
    const val LOCAL_DOMAIN_FALLBACK_JUMP = "wp_local_domain_fallback"
    const val CLEAN_STATUS_NOTIFICATION = "wp_clean_status_notif"
    const val IPV6_EDGE_POP_VERIFY = "wp_ipv6_edge_pop_verify"
    const val LEGAL_DIAGNOSTICS_SHORTCUT = "wp_legal_diagnostics_shortcut"
    const val DISABLE_PROMO_NOTIF_NAGS = "wp_disable_promo_notifs"
    const val AIRPLANE_RECONNECT_GUARD = "wp_airplane_reconnect_guard"
}
