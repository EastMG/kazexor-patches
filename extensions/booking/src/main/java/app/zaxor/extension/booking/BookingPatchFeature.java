/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingPatchFeature.java

package app.zaxor.extension.booking;

public enum BookingPatchFeature {
    SETTINGS_HUB("bk_settings_hub", "bk_settings_hub_on", Section.SETTINGS, "Booking Aurora Control Hub", "Trung tâm điều khiển Booking X0R", "Installs the exclusive Aurora v6.0 Control Hub inside Booking Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho Booking.", true),
    PROMO_DECLUTTER("bk_promo_declutter", "bk_promo_declutter_on", Section.DECLUTTER, "Booking Travel Promo & Ad Declutter", "Ẩn thẻ quảng cáo du lịch", "Hides sponsored travel banners and intrusive promotional cards during search.", "Ẩn các thẻ khuyến mãi tài trợ và banner quảng cáo khi tìm phòng.", true),
    LINK_SANITIZER("bk_link_sanitizer", "bk_link_sanitizer_on", Section.PRIVACY, "Booking Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Booking.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("bk_antiphishing_guard", "bk_antiphishing_guard_on", Section.PRIVACY, "Booking Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Booking.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    TELEMETRY_SHIELD("bk_telemetry_shield", "bk_telemetry_shield_on", Section.PRIVACY, "Booking Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Suppresses background advertising-ID and analytics telemetry signals in Booking.", "Giảm thiểu gửi tín hiệu theo dõi và phân tích nền.", true),
    BIOMETRIC_APP_LOCK("bk_biometric_lock", "bk_biometric_lock_on", Section.PRIVACY, "Booking Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects Booking behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("bk_recents_veil", "bk_recents_veil_on", Section.PRIVACY, "Booking Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank Booking previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("bk_flip_panic", "bk_flip_panic_on", Section.PRIVACY, "Booking Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers Booking with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("bk_oled_black", "bk_oled_black_on", Section.UX, "Booking OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode on Booking.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("bk_bedtime_dimmer", "bk_bedtime_dimmer_on", Section.UX, "Booking Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay inside Booking to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("bk_refresh_120hz", "bk_refresh_120hz_on", Section.UX, "Booking High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Booking.", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("bk_keep_awake", "bk_keep_awake_on", Section.UX, "Booking Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively using Booking.", "Ngăn màn hình tự tắt khi đang sử dụng ứng dụng.", false),
    DOUBLE_BACK_EXIT("bk_double_back_exit", "bk_double_back_exit_on", Section.UX, "Booking Double-Back Exit Confirmation", "Nhấn Quay lại 2 lần để thoát", "Requires pressing Back twice within 2 seconds to prevent accidental exits in Booking.", "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm.", false),
    CLONE_PACKAGE("bk_clone_package", "bk_clone_package_on", Section.SETUP, "Booking Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.booking.x0r ('Booking X0R') so you can install alongside stock Booking.", "Đổi tên gói sang com.booking.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("bk_custom_app_name", "bk_custom_app_name_on", Section.SETUP, "Booking Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes Booking's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("bk_play_store_shield", "bk_play_store_shield_on", Section.SETUP, "Booking Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Booking.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false);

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

    BookingPatchFeature(String id, String prefKey, Section section,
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
