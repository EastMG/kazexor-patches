/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramPatchFeature.java
// Java / Android API 26+ / 105-feature registry synced 1:1 with Kotlin InstagramFeatureId

package app.zaxor.extension.instagram;

public enum InstagramPatchFeature {
    SETTINGS_HUB("ig_settings_hub", "Settings", "Instagram X0R Aurora Hub", "Trung tâm cài đặt Instagram X0R", true),
    GHOST_STORY_VIEWER("ig_ghost_story_viewer", "Privacy", "Ghost Story Viewer", "Xem Story ẩn danh (chặn đã xem)", false),
    GHOST_DM_READ_RECEIPT("ig_ghost_dm_read_receipt", "Privacy", "Ghost DM Read-Receipt", "Chặn báo Đã Xem tin nhắn DM", false),
    STEALTH_DM_TYPING("ig_stealth_dm_typing", "Privacy", "Stealth DM Typing", "Ẩn trạng thái đang gõ tin nhắn", false),
    EPHEMERAL_SCREENSHOT_SHIELD("ig_ephemeral_screenshot_shield", "Privacy", "Screenshot Alert Shield", "Chặn báo chụp màn hình tin nhắn tự hủy", false),
    SPONSORED_FEED_REELS("ig_sponsored_feed_reels", "Ads & Feed", "Sponsored Feed & Reels Stripper", "Lọc bài quảng cáo Feed & Reels", true),
    META_AI_PURGE("ig_meta_ai_purge", "Ads & Feed", "Meta AI Surface Purge", "Ẩn Meta AI, nút nổi & gợi ý AI", true),
    THREADS_SUPPRESSOR("ig_threads_suppressor", "Ads & Feed", "Threads Cross-Promo Suppressor", "Ẩn gợi ý & quảng cáo chéo Threads", true),
    SUGGESTED_FOLLOW_HIDER("ig_suggested_follow_hider", "Ads & Feed", "Suggested Posts & Follow Hider", "Ẩn bài gợi ý & nút Theo dõi thừa", false),
    REELS_TAB_DECLUTTER("ig_reels_tab_declutter", "Ads & Feed", "Reels Tab Declutter", "Ẩn tab Reels & giảm xao nhãng", false),
    CLEAN_SHARE_URLS("ig_clean_share_urls", "Privacy", "Clean Share Tracking URLs", "Tẩy tham số igsh/utm khỏi link chia sẻ", true),
    ZERO_AD_ID_TELEMETRY("ig_zero_ad_id_telemetry", "Privacy", "Zero Ad ID & Telemetry", "Chặn Advertising ID & telemetry", true),
    TRUE_BLACK_OLED("ig_true_black_oled", "Appearance", "True Black OLED Surface", "Nền đen tuyệt đối #000000 OLED", false),
    OLED_BEDTIME_VEIL("ig_oled_bedtime_veil", "Appearance", "OLED Bedtime Veil", "Lớp phủ dịu mắt ban đêm OLED", false),
    REFRESH_120HZ("ig_refresh_120hz", "Appearance", "120Hz Smooth Scroll Lock", "Khóa tần số quét 120Hz mượt mà", true),
    CUSTOM_FONT_SCALE("ig_custom_font_scale", "Appearance", "Custom Font Scale Studio", "Tùy chỉnh cỡ chữ & tỷ lệ hiển thị", false),
    KEEP_SCREEN_AWAKE("ig_keep_screen_awake", "Playback", "Keep Screen Awake", "Giữ sáng màn hình khi xem Reels/Story", false),
    DOUBLE_BACK_EXIT("ig_double_back_exit", "Playback", "Double-Back Exit Guard", "Chống thoát nhầm (nhấn Back 2 lần)", false),
    MUTE_UI_HAPTICS("ig_mute_ui_haptics", "Playback", "Mute Heart & UI Haptics", "Tắt rung phản hồi khi thả tim/chạm", false),
    REELS_TOUCH_LOCK_VOL("ig_reels_touch_lock_vol", "Playback", "Reels Touch Lock & Vol Controls", "Khóa cảm ứng Reels & nút âm lượng", false),
    AUDIO_CLARITY_EQ("ig_audio_clarity_eq", "Audio & Focus", "Audio Clarity 5-Band EQ", "Cân bằng âm thanh 5 băng tần & tăng âm", false),
    EAR_HEALTH_CEILING("ig_ear_health_ceiling", "Audio & Focus", "Ear Health Volume Ceiling", "Giới hạn âm lượng bảo vệ thính giác", false),
    NOISY_AUTO_PAUSE("ig_noisy_auto_pause", "Audio & Focus", "Noisy Disconnect Auto-Pause", "Tự dừng phát khi rút tai nghe/Bluetooth", false),
    DOOMSCROLL_CURFEW("ig_doomscroll_curfew", "Audio & Focus", "Doomscroll Timer & Curfew", "Nhắc nghỉ cuộn Reels & giới nghiêm đêm", false),
    CAPTION_HASHTAG_VAULT("ig_caption_hashtag_vault", "Studios", "Offline Caption & Hashtag Vault", "Kho lưu Caption & Hashtag ngoại tuyến", true),
    BIOMETRIC_PIN_LOCK("ig_biometric_pin_lock", "Security", "Biometric & PBKDF2 PIN Lock", "Khóa ứng dụng bằng mã PIN PBKDF2", false),
    RECENTS_PRIVACY_SHIELD("ig_recents_privacy_shield", "Security", "Recents Thumbnail Shield", "Ẩn nội dung màn hình đa nhiệm", false),
    PROXY_ROUTER("ig_proxy_router", "Security", "Per-App HTTP & SOCKS5 Proxy", "Định tuyến Proxy HTTP/SOCKS5 riêng", false),
    CLONE_PACKAGE("ig_clone_package", "Setup", "Side-by-Side Clone Package", "Cài song song (com.instagram.android.x0r)", false),
    CUSTOM_APP_NAME("ig_custom_app_name", "Setup", "Custom Instagram App Name", "Đổi tên hiển thị ứng dụng Instagram", false),
    PLAY_STORE_UPDATE_SHIELD("ig_play_store_update_shield", "Setup", "Play Store Update Shield", "Chặn Google Play tự ghi đè bản vá", false),
    MOBILECONFIG_DEV_LAB("ig_mobileconfig_dev_lab", "Settings", "MobileConfig & Internal Dev Lab", "Phòng Lab MobileConfig & Cờ Ẩn Dev", false),
    HD_MEDIA_AVATAR_SAVER("ig_hd_media_avatar_saver", "Studios", "HD Media, Reels, Story & Avatar Saver", "Tải Ảnh, Reels, Story & Avatar HD", false),
    REELS_SPEED_STORY_FREEZE("ig_reels_speed_story_freeze", "Playback", "Reels Speed (0.5x–2.5x) & Story Freeze", "Tốc độ Reels & Đóng băng Story", false),
    ACCIDENTAL_ACTION_GUARD("ig_accidental_action_guard", "Privacy", "Accidental Like, Follow & Call Guard", "Khiên chống bấm nhầm Tim/Follow/Gọi", false),
    COPY_TRANSLATE_STUDIO("ig_copy_translate_studio", "Studios", "Bio, Comment Copy & Inline Translator", "Sao chép Bio/Comment & Dịch nhanh", false),
    RECALLED_DM_VIEWONCE_VAULT("ig_recalled_dm_viewonce_vault", "Privacy", "Recalled DM Vault & View-Once Archive", "Kho DM Thu hồi & Lưu View-Once", false),
    REELS_AUTO_MUTE("ig_reels_auto_mute", "Playback", "Reels Auto-Mute & Volume Guard", "Tự tắt tiếng Reels khi mới mở", false),
    HIGH_RES_UPLOAD_BOOST("ig_high_res_upload_boost", "Studios", "High-Res Media Upload Enabler", "Bật tải lên Reels/Story độ nét cao", false),
    CLIPBOARD_LINK_SANITIZER("ig_clipboard_link_sanitizer", "Privacy", "Clipboard Link Auto-Sanitizer", "Tự tẩy tracking khi copy link IG", false),
    EXPLORE_SEARCH_PURGE("ig_explore_search_purge", "Ads & Feed", "Explore & Search History Purge", "Dọn rác Explore & chặn lịch sử tìm kiếm", false),
    HARDWARE_AV1_DECODE("ig_hardware_av1_decode", "Playback", "Hardware AV1/HEVC Reels Decode", "Ưu tiên giải mã phần cứng AV1/HEVC", false),
    ANONYMOUS_LIVE_INSTANTS("ig_anonymous_live_instants", "Privacy", "Anonymous Live & Instants Shield", "Xem Live & Instants ẩn danh", false),
    STEALTH_ACTIVE_STATUS("ig_stealth_active_status", "Privacy", "Stealth Active Status & Online Ledger", "Ẩn trạng thái Online & nhật ký hoạt động", false),
    WATCH_FEED_HISTORY_BLOCKER("ig_watch_feed_history_blocker", "Privacy", "Watch & Feed History Blocker", "Chặn gửi lịch sử xem Reels/Feed/Blend", false),
    MANUAL_POST_REPLY_SEEN("ig_manual_post_reply_seen", "Privacy", "Manual & Post-Reply Read Receipts", "Chỉ báo đã xem sau khi trả lời/thủ công", false),
    GHOST_MODE_ACTION_LOCK("ig_ghost_mode_action_lock", "Privacy", "Ghost Mode Accidental Action Lock", "Khóa bấm nhầm Tim/Reply khi bật Ghost", false),
    ALLOW_SCREENSHOTS_UNLOCK("ig_allow_screenshots_unlock", "Security", "Screenshot & Flag-Secure Unlocker", "Gỡ chặn chụp màn hình (FLAG_SECURE)", false),
    INBOX_LOCK_HIDDEN_THREADS("ig_inbox_lock_hidden_threads", "Security", "Inbox-Only Lock & Hidden Threads", "Khóa riêng hộp thư DM & ẩn đoạn chat", false),
    DM_VOICE_AND_MEDIA_SAVER("ig_dm_voice_and_media_saver", "Studios", "DM Voice Speed & Media Saver", "Tốc độ Voice DM & tải Voice/Ảnh/Video DM", false),
    DM_MACROS_AND_BOOKMARKS("ig_dm_macros_and_bookmarks", "Studios", "DM Quick-Reply Macros & Bookmarks", "Lệnh tắt /macro, ghim chat & lưu tin DM", false),
    DM_ANTIPHISH_CALL_BLOCKER("ig_dm_antiphish_call_blocker", "Security", "DM Anti-Phishing & Call Blocker", "Chống link lừa đảo, chặn gọi & Vanish", false),
    FORCE_SDR_ANTI_HDR("ig_force_sdr_anti_hdr", "Appearance", "Force SDR & Anti-HDR Brightness Guard", "Ép SDR & chặn tự đẩy max sáng HDR", false),
    PINCH_ZOOM_FULLRES_VIEWER("ig_pinch_zoom_fullres_viewer", "Studios", "Pinch-to-Zoom & Full-Res Viewer", "Zoom ảnh/Reels/Avatar & xem nét gốc", false),
    SMART_NAMING_BATCH_SAVER("ig_smart_naming_batch_saver", "Studios", "Smart Naming & Batch Carousel Saver", "Tải hàng loạt Carousel & đặt tên @user", false),
    REELS_SEEK_FEED_2X_HOLD("ig_reels_seek_feed_2x_hold", "Playback", "Reels Double-Tap Seek & Feed 2x Hold", "Chạm đúp tua Reels & nhấn giữ 2x Feed", false),
    REELS_SCROLL_LOCK_QUOTA("ig_reels_scroll_lock_quota", "Audio & Focus", "Reels Scroll Lock & Session Quota", "Khóa cuộn Reels, hạn mức & Conscious Gate", false),
    BACKGROUND_AUDIO_LIVE_PIP("ig_background_audio_live_pip", "Playback", "Background Audio & Clean Live PiP", "Phát tiếng chạy nền, Clean Live & PiP", false),
    START_WITH_SOUND_AUTOSCROLL("ig_start_with_sound_autoscroll", "Playback", "Start With Sound & Auto-Scroll", "Mặc định bật tiếng, tắt lặp & tự cuộn", false),
    REELS_AUDIO_CAPTION_EXTRACTOR("ig_reels_audio_caption_extractor", "Studios", "Reels Audio & Caption Extractor", "Tách nhạc Reels & sao chép phụ đề", false),
    STORY_LOOP_MENTIONS_LEDGER("ig_story_loop_mentions_ledger", "Playback", "Story Loop, Mentions & Viewer Ledger", "Lặp Story, soi tag ẩn & nhật ký người xem", false),
    UPLOAD_EXIF_STRIPPER_HDR("ig_upload_exif_stripper_hdr", "Studios", "Upload EXIF Stripper & HDR Studio", "Tẩy GPS/EXIF trước khi up & xem lưới 3x3", false),
    FOLLOWING_FIRST_STARTUP_TAB("ig_following_first_startup_tab", "Ads & Feed", "Following-First & Custom Startup Tab", "Mở thẳng tab Đang theo dõi hoặc DM", false),
    KEYWORD_BOT_COMMENT_FILTER("ig_keyword_bot_comment_filter", "Ads & Feed", "Smart Keyword & Bot Comment Filter", "Lọc bài/Reels theo từ khóa & chặn bot spam", false),
    EXACT_TIMESTAMPS_HIDDEN_LIKES("ig_exact_timestamps_hidden_likes", "Ads & Feed", "Exact Timestamps & Hidden Likes", "Hiện ngày giờ đăng chuẩn & số like bị ẩn", false),
    PASSIVE_FRIENDSHIP_SNAPSHOT("ig_passive_friendship_snapshot", "Studios", "Passive Friendship & Unfollower Diff", "Huy hiệu follow lại & soi unfollow offline", false),
    GESTURE_GUARDS_NO_DOUBLETAP("ig_gesture_guards_no_doubletap", "Privacy", "Gesture Guards & Double-Tap Blocker", "Tắt chạm đúp tim, vuốt camera & reply nhầm", false),
    EXTERNAL_BROWSER_SHARE_DOMAIN("ig_external_browser_share_domain", "Privacy", "External Browser & Share Domain", "Mở trình duyệt ngoài & đổi domain vxinsta", false),
    NAVBAR_NOTES_CUSTOMIZER("ig_navbar_notes_customizer", "Appearance", "Nav Bar & Notes Tray Customizer", "Ẩn Notes/Instants & tùy biến thanh tab", false),
    LIQUID_GLASS_M3_THEME("ig_liquid_glass_m3_theme", "Appearance", "Liquid Glass & Material 3 Theme", "Kính mờ Liquid Glass, M3 & nền xám OLED", false),
    CLOSE_FRIENDS_GUARD_QUIET_ALERTS("ig_close_friends_guard_quiet_alerts", "Security", "Close-Friends Guard & Quiet Alerts", "Cảnh báo đăng Story công khai & che TB", false),
    AUTO_ECO_CACHE_PRO_HUD("ig_auto_eco_cache_pro_hud", "Studios", "Auto Eco, Cache Cleaner & Pro HUD", "Tiết kiệm 4G/pin, dọn cache, lắc mở Hub", false),
    STRIP_UNUSED_PERMISSIONS("ig_strip_unused_permissions", "Setup", "Strip Unused Manifest Permissions", "Gỡ quyền quảng cáo & cảm biến thừa", false),
    CUSTOM_VERSION_CODE("ig_custom_version_code", "Setup", "Custom Version Code Override", "Tùy chỉnh mã versionCode chống ghi đè", false),
    NOTIFICATION_CHANNEL_CUSTOMIZER("ig_notification_channel_customizer", "Setup", "Notification Channel Customizer", "Tùy biến kênh & gom nhóm thông báo", false),
    VIRTUAL_GPS_SPOOFER("ig_virtual_gps_spoofer", "Privacy", "Virtual GPS Location Spoofer", "Giả lập tọa độ GPS không cần Root", false),
    CUSTOM_FONT_APPLE_EMOJI("ig_custom_font_apple_emoji", "Appearance", "Custom Typeface & Apple Emoji Pack", "Font chữ tùy chỉnh & bộ Emoji Apple iOS", false),
    MICROG_SIGNATURE_TRUST_BRIDGE("ig_microg_signature_trust_bridge", "Security", "MicroG & Signature Trust Bridge", "Hỗ trợ MicroG/GmsCore & tin cậy chữ ký", false),
    AR_EFFECTS_ASSET_SLIMMER("ig_ar_effects_asset_slimmer", "Setup", "AR Effects & Asset Slimmer", "Chặn tải rác AR Effects & đánh thức nền", false),
    CHAT_ONLY_MINIMALIST("ig_chat_only_minimalist", "Privacy", "Chat-Only Minimalist Mode", "Chế độ chỉ nhắn tin DM, ẩn MXH", false),
    LONG_PRESS_CHAT_PREVIEWER("ig_long_press_chat_previewer", "Privacy", "Long-Press Chat Previewer", "Xem trước phòng chat không báo đã xem", false),
    LOCAL_VOICE_CALL_RECORDER("ig_local_voice_call_recorder", "Studios", "Local Voice Call Recorder", "Ghi âm cuộc gọi Instagram ngoại tuyến", false),
    KEYBOARD_GIFS_PRIMARY_GENERAL("ig_keyboard_gifs_primary_general", "Studios", "Keyboard GIFs & Primary-General Inbox", "Gửi GIF bàn phím & tách hộp thư Chính/Chung", false),
    DM_SCROLL_ANCHOR_GALLERY("ig_dm_scroll_anchor_gallery", "Studios", "DM Scroll Anchor & Media Gallery", "Giữ vị trí cuộn DM & vuốt album chat", false),
    CHAT_BUBBLES_COMPOSER_UI("ig_chat_bubbles_composer_ui", "Appearance", "Chat Bubbles & Composer Customizer", "Tùy biến bong bóng chat & thanh nhập DM", false),
    PROFILE_REELS_SORT_DATE_JUMP("ig_profile_reels_sort_date_jump", "Studios", "Profile Reels Sorter & Date Jumper", "Sắp xếp Reels, nhảy bài theo ngày & list", false),
    CAROUSEL_ARROWS_QUICK_SAVE("ig_carousel_arrows_quick_save", "Ads & Feed", "Carousel Arrows & Quick Save", "Mũi tên Carousel & lưu thẳng bỏ qua bảng", false),
    COMMENT_SEARCH_EXPAND_QUIET("ig_comment_search_expand_quiet", "Ads & Feed", "Comment Search & Quiet Keyboard", "Tìm comment, mở rộng caption, tắt bàn phím", false),
    SEARCH_MAP_RECENTS_ACTIVITY("ig_search_map_recents_activity", "Studios", "Search Map, Recents & Select-All", "Nút Bản đồ, đủ lịch sử & chọn tất cả", false),
    PROFILE_MENU_SWIPE_NAV("ig_profile_menu_swipe_nav", "Ads & Feed", "Profile 3-Dot & Swipe Navigation", "Mở rộng menu 3 chấm & vuốt mở trang cá nhân", false),
    INSTANTS_GALLERY_SAVER_UPLOADER("ig_instants_gallery_saver_uploader", "Studios", "Instants Gallery Saver & Uploader", "Lưu & tải lên Instants từ thư viện ảnh", false),
    VP9_CODEC_QUALITY_LOCK("ig_vp9_codec_quality_lock", "Playback", "VP9 Codec & Playback Quality Lock", "Ưu tiên VP9, khóa độ nét & Data Saver", false),
    REELS_MINIPLAYER_RESUME_SLEEP("ig_reels_miniplayer_resume_sleep", "Playback", "Reels Mini-Player, Resume & Sleep", "Điều khiển mini Reels, nhớ vị trí & tắt màn", false),
    STORY_BAR_RING_LAYOUT_STUDIO("ig_story_bar_ring_layout_studio", "Appearance", "Story Bar, Ring Size & Layout Studio", "Thanh Story dày, vòng Story & nút dưới đáy", false),
    STORY_PRIORITY_ZOOM_PLAYBACK("ig_story_priority_zoom_playback", "Playback", "Story Priority Queue & Zoom Playback", "Ghim Story VIP lên đầu & chạy khi zoom", false),
    REELS_AMBIENT_GLOW_BLUR("ig_reels_ambient_glow_blur", "Appearance", "Reels Ambient Glow & Blur Borders", "Ánh sáng viền Ambient & làm mờ viền Reels", false),
    TABLET_LAYOUT_PERSISTENT_BARS("ig_tablet_layout_persistent_bars", "Appearance", "Tablet Phone-Layout & Persistent Bars", "Bố cục điện thoại & giữ thanh Top/Tab Bar", false),
    CUSTOM_BRANDING_LIKE_FX_IOS("ig_custom_branding_like_fx_ios", "Appearance", "Custom Branding, Like FX & iOS Share", "Đổi chữ Home, hiệu ứng tim & kiểu share iOS", false),
    GRANULAR_SURFACE_HIDER("ig_granular_surface_hider", "Ads & Feed", "Granular Feed, Story & Profile Hider", "Ẩn lẻ Story, Feed, Explore, Highlights, Count", false),
    GRANULAR_BUTTON_SETTINGS_HIDER("ig_granular_button_settings_hider", "Ads & Feed", "Granular Button & Settings Row Hider", "Ẩn lẻ nút Tim/Lưu/Share/Repost & mục Cài đặt", false),
    FLIP_TO_HIDE_PANIC("ig_flip_to_hide_panic", "Security", "Flip-to-Hide Panic Shield", "Úp máy xuống bàn tắt tiếng + che đen + khóa PIN", false),
    DM_CONTACT_CRM_NOTES("ig_dm_contact_crm_notes", "Studios", "Offline DM Contact Notes & Tags", "Ghi chú & gắn nhãn riêng cho từng @username", false),
    CREATOR_SAFE_ZONE_GUIDE("ig_creator_safe_zone_guide", "Studios", "Creator 9:16 Safe-Zone Guide", "Lưới căn khung 9:16 Story/Reels không bị che chữ", false),
    CIRCADIAN_WARM_BURN_IN_GUARD("ig_circadian_warm_burn_in_guard", "Appearance", "Circadian Eye Shield & OLED Shift", "Tự dịu mắt theo giờ đêm & chống ám màn OLED", false),
    MEDIA_FORENSIC_QUOTE_INSPECTOR("ig_media_forensic_quote_inspector", "Studios", "Media Forensic & Quote Inspector", "Soi CDN/URL gốc sạch & lưu trích dẫn 1 chạm", false);

    public final String id;
    public final String category;
    public final String titleEn;
    public final String titleVi;
    public final boolean defaultEnabled;

    InstagramPatchFeature(String id, String category, String titleEn, String titleVi, boolean defaultEnabled) {
        this.id = id;
        this.category = category;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.defaultEnabled = defaultEnabled;
    }

    public static InstagramPatchFeature byId(String id) {
        if (id == null) return null;
        for (InstagramPatchFeature f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }
}
