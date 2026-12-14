/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderPatchFeature.java

package app.zaxor.extension.tinder;

public enum TinderPatchFeature {
    SETTINGS_HUB("td_settings_hub", "td_settings_hub_on", Section.SETTINGS, "Tinder Aurora Control Hub", "Trung tâm điều khiển Tinder X0R", "Installs the exclusive Aurora v6.0 Control Hub inside Tinder Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho Tinder.", true),
    AD_INTERSTITIAL_BLOCKER("td_ad_blocker", "td_ad_blocker_on", Section.DECLUTTER, "Tinder Ad SDK Interstitial Blocker", "Chặn quảng cáo toàn màn hình", "Hooks Meta Audience Network and Google Ad SDK activities to prevent fullscreen ad interruptions.", "Chặn trực tiếp các màn hình quảng cáo Meta Audience Network và Google Ad SDK.", true),
    LINK_SANITIZER("td_link_sanitizer", "td_link_sanitizer_on", Section.PRIVACY, "Tinder Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Tinder.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("td_antiphishing_guard", "td_antiphishing_guard_on", Section.PRIVACY, "Tinder Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Tinder.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    TELEMETRY_SHIELD("td_telemetry_shield", "td_telemetry_shield_on", Section.PRIVACY, "Tinder Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Suppresses background advertising-ID and analytics telemetry signals in Tinder.", "Giảm thiểu gửi tín hiệu theo dõi và phân tích nền.", true),
    BIOMETRIC_APP_LOCK("td_biometric_lock", "td_biometric_lock_on", Section.PRIVACY, "Tinder Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects Tinder behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("td_recents_veil", "td_recents_veil_on", Section.PRIVACY, "Tinder Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank Tinder previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("td_flip_panic", "td_flip_panic_on", Section.PRIVACY, "Tinder Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers Tinder with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("td_oled_black", "td_oled_black_on", Section.UX, "Tinder OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode on Tinder.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("td_bedtime_dimmer", "td_bedtime_dimmer_on", Section.UX, "Tinder Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay inside Tinder to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("td_refresh_120hz", "td_refresh_120hz_on", Section.UX, "Tinder High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Tinder.", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("td_keep_awake", "td_keep_awake_on", Section.UX, "Tinder Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively using Tinder.", "Ngăn màn hình tự tắt khi đang sử dụng ứng dụng.", false),
    DOUBLE_BACK_EXIT("td_double_back_exit", "td_double_back_exit_on", Section.UX, "Tinder Double-Back Exit Confirmation", "Nhấn Quay lại 2 lần để thoát", "Requires pressing Back twice within 2 seconds to prevent accidental exits in Tinder.", "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm.", false),
    CLONE_PACKAGE("td_clone_package", "td_clone_package_on", Section.SETUP, "Tinder Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.tinder.x0r ('Tinder X0R') so you can install alongside stock Tinder.", "Đổi tên gói sang com.tinder.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("td_custom_app_name", "td_custom_app_name_on", Section.SETUP, "Tinder Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes Tinder's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("td_play_store_shield", "td_play_store_shield_on", Section.SETUP, "Tinder Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Tinder.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false),
    GOLD_PLATINUM_UPSELL_HIDER("td_gold_upsell_hider", "td_gold_upsell_hider_on", Section.DECLUTTER, "Tinder Gold & Platinum Upsell Card Hider", "Ẩn thẻ mời nâng cấp Gold/Platinum", "Hides promotional Gold, Platinum, and Select upsell cards in the discovery stack.", "Dọn sạch thẻ quảng bá nâng cấp Gold/Platinum chen giữa danh sách quẹt.", true),
    SUPERLIKE_ACCIDENT_GUARD("td_superlike_guard", "td_superlike_guard_on", Section.UX, "Tinder Super-Like & Boost Accidental Guard", "Cảnh báo tránh bấm nhầm Super Like", "Helps prevent accidental taps on paid Boost and Super Like upsell prompts.", "Hạn chế thao tác bấm nhầm vào các nút quảng bá Super Like & Boost.", true),
    CHAT_SCAM_LINK_GUARD("td_chat_scam_guard", "td_chat_scam_guard_on", Section.PRIVACY, "Tinder Chat Crypto-Scam & Link Guard", "Cảnh báo link lừa đảo trong chat", "Flags suspicious crypto, shortener, and Punycode phishing URLs offline.", "Phát hiện ngoại tuyến các liên kết giả mạo, tiền ảo hoặc Punycode.", true),
    PROMO_NOISE_FILTER("td_promo_noise_filter", "td_promo_noise_filter_on", Section.DECLUTTER, "Tinder Active Status & Promo Banner Filter", "Ẩn banner nhắc trạng thái & quảng bá", "Hides repetitive active-status and boost notification banners.", "Ẩn các thanh thông báo nhắc bật trạng thái hoạt động và khuyến mãi.", true);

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

    TinderPatchFeature(String id, String prefKey, Section section,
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
