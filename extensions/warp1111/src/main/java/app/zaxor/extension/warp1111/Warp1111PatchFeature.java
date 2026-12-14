/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/warp1111/src/main/java/app/zaxor/extension/warp1111/Warp1111PatchFeature.java

package app.zaxor.extension.warp1111;

public enum Warp1111PatchFeature {
    SETTINGS_HUB("wp_settings_hub", "wp_settings_hub_on", Section.SETTINGS, "1.1.1.1 WARP Aurora Control Hub", "Trung tâm điều khiển 1.1.1.1 X0R", "Installs the exclusive Aurora v6.0 Control Hub inside 1.1.1.1 WARP Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho 1.1.1.1 WARP.", true),
    FAST_SPLASH_BYPASS("wp_fast_splash", "wp_fast_splash_on", Section.DECLUTTER, "1.1.1.1 WARP Fast Splash Trim", "Tăng tốc màn hình khởi động", "Reduces splash screen wait time and cleans up upsell banners on launch.", "Rút gọn màn hình chờ khởi động và dọn dẹp banner quảng bá WARP+.", true),
    LINK_SANITIZER("wp_link_sanitizer", "wp_link_sanitizer_on", Section.PRIVACY, "1.1.1.1 WARP Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in 1.1.1.1 WARP.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("wp_antiphishing_guard", "wp_antiphishing_guard_on", Section.PRIVACY, "1.1.1.1 WARP Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in 1.1.1.1 WARP.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    TELEMETRY_SHIELD("wp_telemetry_shield", "wp_telemetry_shield_on", Section.PRIVACY, "1.1.1.1 WARP Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Suppresses background advertising-ID and analytics telemetry signals in 1.1.1.1 WARP.", "Giảm thiểu gửi tín hiệu theo dõi và phân tích nền.", true),
    BIOMETRIC_APP_LOCK("wp_biometric_lock", "wp_biometric_lock_on", Section.PRIVACY, "1.1.1.1 WARP Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects 1.1.1.1 WARP behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("wp_recents_veil", "wp_recents_veil_on", Section.PRIVACY, "1.1.1.1 WARP Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank 1.1.1.1 WARP previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("wp_flip_panic", "wp_flip_panic_on", Section.PRIVACY, "1.1.1.1 WARP Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers 1.1.1.1 WARP with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("wp_oled_black", "wp_oled_black_on", Section.UX, "1.1.1.1 WARP OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode on 1.1.1.1 WARP.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("wp_bedtime_dimmer", "wp_bedtime_dimmer_on", Section.UX, "1.1.1.1 WARP Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay inside 1.1.1.1 WARP to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("wp_refresh_120hz", "wp_refresh_120hz_on", Section.UX, "1.1.1.1 WARP High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in 1.1.1.1 WARP.", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("wp_keep_awake", "wp_keep_awake_on", Section.UX, "1.1.1.1 WARP Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively using 1.1.1.1 WARP.", "Ngăn màn hình tự tắt khi đang sử dụng ứng dụng.", false),
    DOUBLE_BACK_EXIT("wp_double_back_exit", "wp_double_back_exit_on", Section.UX, "1.1.1.1 WARP Double-Back Exit Confirmation", "Nhấn Quay lại 2 lần để thoát", "Requires pressing Back twice within 2 seconds to prevent accidental exits in 1.1.1.1 WARP.", "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm.", false),
    CLONE_PACKAGE("wp_clone_package", "wp_clone_package_on", Section.SETUP, "1.1.1.1 WARP Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.cloudflare.onedotonedotonedotone.x0r ('1.1.1.1 X0R') so you can install alongside stock 1.1.1.1 WARP.", "Đổi tên gói sang com.cloudflare.onedotonedotonedotone.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("wp_custom_app_name", "wp_custom_app_name_on", Section.SETUP, "1.1.1.1 WARP Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes 1.1.1.1 WARP's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("wp_play_store_shield", "wp_play_store_shield_on", Section.SETUP, "1.1.1.1 WARP Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched 1.1.1.1 WARP.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false),
    REFERRAL_UPSELL_HIDER("wp_referral_upsell_hider", "wp_referral_upsell_hider_on", Section.DECLUTTER, "1.1.1.1 WARP Referral & WARP+ Banner Hider", "Ẩn banner giới thiệu & WARP+", "Hides WARP+ unlimited upgrade cards and friend referral banners on the home screen.", "Ẩn các thẻ mời mua WARP+ và giới thiệu bạn bè trên màn hình chính.", true),
    CRASHLYTICS_TELEMETRY_TRIM("wp_crashlytics_trim", "wp_crashlytics_trim_on", Section.PRIVACY, "1.1.1.1 WARP Background Telemetry Trim", "Giảm thiểu telemetry nền", "Reduces non-essential background analytics and rollout telemetry overhead.", "Cắt giảm tín hiệu phân tích nền giúp tiết kiệm pin hơn.", true),
    DNS_QUICK_ACCESS("wp_dns_quick_access", "wp_dns_quick_access_on", Section.UX, "1.1.1.1 WARP Quick Connection Options Shortcut", "Mở nhanh cấu hình DNS & Tunnel", "Adds direct quick-access to Connection Options and Tunnel Protocol settings.", "Thêm lối tắt mở nhanh trang Tùy chọn kết nối và Giao thức Tunnel.", true),
    TUNNEL_AWAKE_GUARD("wp_tunnel_awake_guard", "wp_tunnel_awake_guard_on", Section.UX, "1.1.1.1 WARP Diagnostics Screen Awake Guard", "Giữ sáng khi kiểm tra mạng", "Keeps the display awake while inspecting tunnel latency and connection options.", "Giữ màn hình luôn sáng khi theo dõi kết nối và cấu hình DNS.", false),
    AUTO_CONNECT_HELPER("wp_auto_connect_helper", "wp_auto_connect_helper_on", Section.UX, "1.1.1.1 WARP Fast Launch & Auto-Connect Helper", "Mở nhanh & kết nối WARP tức thì", "Streamlines launch transitions so you can toggle WARP/1.1.1.1 DNS immediately.", "Tối ưu tốc độ mở app giúp bật kết nối WARP/DNS ngay lập tức.", true),
    LIVE_LATENCY_REGION_PILL("wp_live_latency_region_pill", "wp_live_latency_region_pill_on", Section.UX, "1.1.1.1 WARP Live Endpoint & Latency Status", "Hiển thị trạng thái máy chủ & độ trễ", "Shows quick diagnostic shortcuts to inspect Cloudflare edge latency and tunnel state.", "Hiển thị lối tắt kiểm tra nhanh độ trễ ping và cụm máy chủ Cloudflare.", false),
    SPLIT_TUNNEL_VN_PRESET("wp_split_tunnel_vn_preset", "wp_split_tunnel_vn_preset_on", Section.UX, "1.1.1.1 WARP Banking & Local Split-Tunnel Guide", "Gợi ý loại trừ app ngân hàng khỏi VPN", "Provides a built-in split-tunneling checklist to keep banking OTPs smooth.", "Cung cấp danh sách gợi ý loại trừ app ngân hàng/nội địa tránh lỗi OTP.", true),
    DNS_LEAK_QUICK_CHECK("wp_dns_leak_quick_check", "wp_dns_leak_quick_check_on", Section.PRIVACY, "1.1.1.1 WARP One-Tap DNS & IP Quick Check", "Kiểm tra nhanh IP & rò rỉ DNS", "Adds a one-tap Cloudflare trace check directly inside the Aurora Control Hub.", "Thêm nút kiểm tra nhanh IP/WARP/DNS ngay trong trung tâm điều khiển.", true),
    HIDE_ZERO_TRUST_UPSELL("wp_hide_zero_trust_upsell", "wp_hide_zero_trust_upsell_on", Section.DECLUTTER, "1.1.1.1 WARP Zero Trust Enterprise Row Hider", "Ẩn mục Zero Trust doanh nghiệp thừa", "Hides enterprise Zero Trust / Teams prompts for a cleaner personal VPN experience.", "Ẩn các mục cấu hình doanh nghiệp thừa thãi cho người dùng cá nhân.", true),
    PROTOCOL_SWITCH_SHORTCUT("wp_protocol_switch_shortcut", "wp_protocol_switch_shortcut_on", Section.UX, "1.1.1.1 WARP WireGuard & MASQUE Protocol Shortcut", "Mở nhanh chuyển giao thức WireGuard/MASQUE", "Adds a direct launcher to TunnelProtocolActivity right inside the Aurora Control Hub.", "Thêm nút mở trực tiếp màn hình chọn giao thức WireGuard/MASQUE trong Hub.", true),
    CAPTIVE_PORTAL_REMINDER("wp_captive_portal_reminder", "wp_captive_portal_reminder_on", Section.UX, "1.1.1.1 WARP Public Wi-Fi Captive Portal Helper", "Hỗ trợ đăng nhập Wi-Fi sân bay/cafe", "Assists with quick pause/resume when connecting to hotel or cafe login portals.", "Hỗ trợ tạm dừng nhanh WARP khi cần đăng nhập Wi-Fi công cộng.", false),
    NETWORK_HANDOFF_STABILITY("wp_network_handoff_stability", "wp_network_handoff_stability_on", Section.UX, "1.1.1.1 WARP Wi-Fi to 5G Handoff UI Guard", "Giữ ổn định giao diện khi đổi Wi-Fi/5G", "Reduces transient error toast spam when roaming between Wi-Fi and cellular networks.", "Giảm thông báo lỗi chớp nhoáng khi chuyển đổi giữa Wi-Fi và 5G.", true),
    HIDE_EARN_GB_SHARE_CARDS("wp_hide_earn_gb_cards", "wp_hide_earn_gb_cards_on", Section.DECLUTTER, "1.1.1.1 WARP Earn-GB Share Card Cleaner", "Ẩn thẻ chia sẻ nhận dung lượng cũ", "Removes legacy referral and Earn-GB promotional rows from settings screens.", "Dọn sạch hoàn toàn các thẻ chia sẻ giới thiệu cũ trong cài đặt.", true),
    WARP_ADVANCED_SETTINGS_JUMP("wp_advanced_settings_jump", "wp_advanced_settings_jump_on", Section.UX, "1.1.1.1 WARP Advanced Settings Direct Launcher", "Mở thẳng trang cấu hình WARP nâng cao", "Adds a direct one-tap button to WarpSettingsActivity right inside the Aurora Hub.", "Thêm nút mở nhanh trực tiếp trang cấu hình WARP nâng cao từ Hub.", true),
    MINIMAL_SINGLE_SWITCH_UI("wp_minimal_single_switch", "wp_minimal_single_switch_on", Section.UX, "1.1.1.1 WARP Minimalist Home Focus", "Giao diện màn hình chính siêu tối giản", "Keeps the main screen clean around the core WARP connection switch.", "Giữ màn hình chính gọn sạch xoay quanh công tắc bật/tắt WARP.", false),
    DISABLE_DISCONNECT_SURVEY("wp_disable_disconnect_survey", "wp_disable_disconnect_survey_on", Section.DECLUTTER, "1.1.1.1 WARP Post-Disconnect Feedback Silencer", "Tắt hộp thoại hỏi lý do ngắt VPN", "Suppresses feedback prompts after disconnecting from WARP.", "Tắt thông báo khảo sát phiền phức mỗi khi ngắt kết nối VPN.", true),
    LOCAL_DOMAIN_FALLBACK_JUMP("wp_local_domain_fallback", "wp_local_domain_fallback_on", Section.UX, "1.1.1.1 WARP Local Domain Fallback Direct Shortcut", "Mở thẳng ngoại lệ tên miền nội bộ", "Adds a direct launcher to LocalDomainFallbackActivity inside the Aurora Control Hub.", "Thêm nút mở nhanh trang ngoại lệ tên miền mạng công ty/trường học.", true),
    CLEAN_STATUS_NOTIFICATION("wp_clean_status_notif", "wp_clean_status_notif_on", Section.DECLUTTER, "1.1.1.1 WARP Minimal Status & Notification Focus", "Giao diện kết nối tối giản không rác", "Keeps the VPN interface distraction-free without secondary promotional banners.", "Giữ màn hình trạng thái gọn sạch, không hiện thông báo phụ thừa thãi.", true),
    IPV6_EDGE_POP_VERIFY("wp_ipv6_edge_pop_verify", "wp_ipv6_edge_pop_verify_on", Section.UX, "1.1.1.1 WARP IPv6 & Cloudflare Edge POP Checker", "Kiểm tra nhanh IPv6 & máy chủ gần nhất", "Supports one-tap Cloudflare edge trace inspection directly from the Control Hub.", "Kiểm tra nhanh trạng thái IPv6 và nút máy chủ Cloudflare đang kết nối.", true),
    LEGAL_DIAGNOSTICS_SHORTCUT("wp_legal_diagnostics_shortcut", "wp_legal_diagnostics_shortcut_on", Section.UX, "1.1.1.1 WARP Connection Options & Diagnostics Focus", "Lối tắt kiểm tra thông số kết nối", "Streamlines navigation to Cloudflare connection diagnostics and legal metadata.", "Rút gọn thao tác mở trang thông số kết nối và phiên bản ứng dụng.", false),
    DISABLE_PROMO_NOTIF_NAGS("wp_disable_promo_notifs", "wp_disable_promo_notifs_on", Section.DECLUTTER, "1.1.1.1 WARP Promotional Notification Nag Silencer", "Tắt thông báo quảng bá không cần thiết", "Suppresses non-essential upgrade prompts and promotional notification nags.", "Tắt các thông báo quảng bá tính năng trả phí không cần thiết.", true),
    AIRPLANE_RECONNECT_GUARD("wp_airplane_reconnect_guard", "wp_airplane_reconnect_guard_on", Section.UX, "1.1.1.1 WARP Post-Airplane Reconnect Ergonomics", "Ổn định kết nối lại sau chế độ máy bay", "Keeps the main screen responsive when toggling WARP back on after flights.", "Giữ giao diện mượt mà khi bật lại WARP sau khi tắt chế độ máy bay.", true);

    public enum Section {
        SETTINGS("Core Control Hub", "Trung tâm điều khiển"),
        DECLUTTER("Ad-Free & Declutter", "Chặn quảng cáo & Dọn giao diện"),
        PRIVACY("Privacy & Stealth", "Quyền riêng tư & Bảo mật"),
        UX("Appearance & Hardware UX", "Hiển thị & Phần cứng"),
        SETUP("Setup & Coexistence", "Cài đặt & Tương thích");

        public final String en;
        public final String vi;

        Section(String en, String vi) {
            this.en = en;
            this.vi = vi;
        }
    }

    public final String id;
    public final String prefKey;
    public final Section section;
    private final String titleEn;
    private final String titleVi;
    private final String descEn;
    private final String descVi;
    public final boolean defaultEnabled;

    Warp1111PatchFeature(String id, String prefKey, Section section,
            String titleEn, String titleVi, String descEn, String descVi, boolean defaultEnabled) {
        this.id = id;
        this.prefKey = prefKey;
        this.section = section;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
        this.defaultEnabled = defaultEnabled;
    }

    public String title(boolean vi) { return vi ? titleVi : titleEn; }
    public String description(boolean vi) { return vi ? descVi : descEn; }
}
