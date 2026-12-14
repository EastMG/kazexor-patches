/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/hypic/src/main/java/app/zaxor/extension/hypic/HypicPatchFeature.java

package app.zaxor.extension.hypic;

public enum HypicPatchFeature {
    SETTINGS_HUB("hp_settings_hub", "hp_settings_hub_on", Section.SETTINGS, "Hypic Aurora Control Hub", "Trung tâm điều khiển Hypic X0R", "Installs the exclusive Aurora v6.0 Control Hub inside Hypic Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho Hypic.", true),
    BANNER_AD_SWITCH_BLOCKER("hp_banner_ad_blocker", "hp_banner_ad_blocker_on", Section.DECLUTTER, "Hypic Album & Gallery Banner Ad Blocker", "Chặn banner quảng cáo Album/Thư viện", "Hooks AlbumBannerAdSwitch and GalleryBannerAdSwitch getters to disable in-gallery banner ads.", "Hook trực tiếp công tắc AlbumBannerAdSwitch và GalleryBannerAdSwitch để tắt banner quảng cáo.", true),
    LINK_SANITIZER("hp_link_sanitizer", "hp_link_sanitizer_on", Section.PRIVACY, "Hypic Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Hypic.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("hp_antiphishing_guard", "hp_antiphishing_guard_on", Section.PRIVACY, "Hypic Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Hypic.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    TELEMETRY_SHIELD("hp_telemetry_shield", "hp_telemetry_shield_on", Section.PRIVACY, "Hypic Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Suppresses background advertising-ID and analytics telemetry signals in Hypic.", "Giảm thiểu gửi tín hiệu theo dõi và phân tích nền.", true),
    BIOMETRIC_APP_LOCK("hp_biometric_lock", "hp_biometric_lock_on", Section.PRIVACY, "Hypic Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects Hypic behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("hp_recents_veil", "hp_recents_veil_on", Section.PRIVACY, "Hypic Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank Hypic previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("hp_flip_panic", "hp_flip_panic_on", Section.PRIVACY, "Hypic Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers Hypic with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("hp_oled_black", "hp_oled_black_on", Section.UX, "Hypic OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode on Hypic.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("hp_bedtime_dimmer", "hp_bedtime_dimmer_on", Section.UX, "Hypic Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay inside Hypic to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("hp_refresh_120hz", "hp_refresh_120hz_on", Section.UX, "Hypic High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Hypic.", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("hp_keep_awake", "hp_keep_awake_on", Section.UX, "Hypic Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively using Hypic.", "Ngăn màn hình tự tắt khi đang sử dụng ứng dụng.", false),
    DOUBLE_BACK_EXIT("hp_double_back_exit", "hp_double_back_exit_on", Section.UX, "Hypic Double-Back Exit Confirmation", "Nhấn Quay lại 2 lần để thoát", "Requires pressing Back twice within 2 seconds to prevent accidental exits in Hypic.", "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm.", false),
    CLONE_PACKAGE("hp_clone_package", "hp_clone_package_on", Section.SETUP, "Hypic Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.xt.retouchoversea.x0r ('Hypic X0R') so you can install alongside stock Hypic.", "Đổi tên gói sang com.xt.retouchoversea.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("hp_custom_app_name", "hp_custom_app_name_on", Section.SETUP, "Hypic Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes Hypic's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("hp_play_store_shield", "hp_play_store_shield_on", Section.SETUP, "Hypic Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Hypic.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false),
    EXPORT_WATERMARK_GUARD("hp_export_watermark_guard", "hp_export_watermark_guard_on", Section.DECLUTTER, "Hypic Export Watermark Guard", "Chặn đóng dấu Watermark khi xuất ảnh", "Hooks VEWatermarkParam entities getter/setter to keep exported photos clean.", "Hook trực tiếp VEWatermarkParam để giữ ảnh xuất ra sạch không dính dấu.", true),
    VIP_POPUP_DECLUTTER("hp_vip_popup_declutter", "hp_vip_popup_declutter_on", Section.DECLUTTER, "Hypic VIP & Template Popup Declutter", "Ẩn pop-up VIP & Mẫu khi mở app", "Hides intrusive VIP subscription and template promo banners in the editor.", "Dọn sạch banner quảng bá VIP và pop-up mẫu khi chỉnh sửa ảnh.", true),
    EXPORT_CACHE_CLEANER("hp_export_cache_cleaner", "hp_export_cache_cleaner_on", Section.UX, "Hypic AI Filter Cache Auto-Cleaner", "Tự dọn cache bộ lọc AI tạm", "Safely trims stale temporary AI filter cache while preserving all user photos.", "Dọn bộ đệm filter AI cũ giúp nhẹ máy mà giữ nguyên toàn bộ ảnh.", false),
    STUDIO_VOLUME_GUARD("hp_studio_volume_guard", "hp_studio_volume_guard_on", Section.UX, "Hypic Studio Night Volume Guard", "Giữ im lặng âm hiệu ứng ban đêm", "Keeps preview sound effects capped while editing photos at night.", "Kiểm soát âm lượng hiệu ứng khi chỉnh sửa ảnh ban đêm.", false),
    EXIF_GPS_PRIVACY_SCRUBBER("hp_exif_gps_scrubber", "hp_exif_gps_scrubber_on", Section.PRIVACY, "Hypic Export EXIF & GPS Privacy Scrubber", "Xóa tọa độ GPS & EXIF khi xuất ảnh", "Protects location privacy by scrubbing sensitive GPS and device tags from exported photos.", "Tự động bảo vệ quyền riêng tư bằng cách loại bỏ GPS/EXIF nhạy cảm.", true),
    LOSSLESS_EXPORT_QUALITY_LOCK("hp_lossless_export_lock", "hp_lossless_export_lock_on", Section.UX, "Hypic High-Quality Export Preset Guard", "Giữ độ nét gốc tối đa khi lưu ảnh", "Prioritizes maximum sharpness and minimal compression when saving portraits.", "Ưu tiên giữ độ nét tối đa và giảm nén mờ khi xuất ảnh chân dung.", true),
    SPLIT_BEFORE_AFTER_COMPARATOR("hp_split_before_after", "hp_split_before_after_on", Section.UX, "Hypic Smooth 120Hz Before/After Comparator", "So sánh Trước/Sau siêu mượt 120Hz", "Keeps the editor canvas locked at peak display refresh rate for crisp comparisons.", "Giữ khung so sánh ảnh trước/sau luôn mượt ở tần số quét cao nhất.", false),
    PRESERVE_ORIGINAL_TIMESTAMP("hp_preserve_timestamp", "hp_preserve_timestamp_on", Section.UX, "Hypic Preserve Original Photo Timestamp", "Giữ nguyên ngày chụp gốc của ảnh", "Helps maintain chronological gallery ordering for edited photos.", "Giữ thứ tự thời gian chụp gốc trong thư viện ảnh sau khi chỉnh sửa.", false),
    HIDE_DISCOVER_COMMUNITY("hp_hide_discover_community", "hp_hide_discover_community_on", Section.DECLUTTER, "Hypic Discover & Community Feed Tab Hider", "Ẩn tab cộng đồng tập trung sửa ảnh", "Keeps Hypic focused 100% on photo editing by hiding distracting community feeds.", "Ẩn tab mạng xã hội gợi ý mẫu để tập trung hoàn toàn vào chỉnh ảnh.", true),
    GOLDEN_RATIO_CROP_GRID("hp_golden_ratio_crop_grid", "hp_golden_ratio_crop_grid_on", Section.UX, "Hypic Rule-of-Thirds & Golden-Ratio Guide", "Khung lưới tỷ lệ vàng nhiếp ảnh", "Adds an opt-in composition overlay to align portraits with studio precision.", "Hiển thị lưới căn bố cục tỷ lệ vàng giúp cắt cúp ảnh chân dung chuẩn.", false),
    DUPLICATE_SAVE_GUARD("hp_duplicate_save_guard", "hp_duplicate_save_guard_on", Section.UX, "Hypic Duplicate Export Copy Guard", "Tránh lưu thừa nhiều bản ảnh trùng", "Prevents gallery clutter from accidental repeated saves of the same edit.", "Hạn chế rác thư viện ảnh do lưu trùng lặp cùng một bức ảnh nhiều lần.", true),
    SRGB_COLOR_DIMMER_BYPASS("hp_srgb_color_dimmer_bypass", "hp_srgb_color_dimmer_bypass_on", Section.UX, "Hypic Color-Accurate sRGB Night Dimmer Bypass", "Tự tắt lọc vàng khi chỉnh màu ảnh", "Temporarily pauses warm screen tint during color grading so tones stay accurate.", "Tạm ngắt màng lọc ánh sáng vàng khi đang chỉnh màu để không lệch tông.", true),
    HIDE_AI_AVATAR_PROMOS("hp_hide_ai_avatar_promos", "hp_hide_ai_avatar_promos_on", Section.DECLUTTER, "Hypic Paid AI Avatar & Yearbook Banner Hider", "Ẩn banner tạo ảnh AI trả phí", "Removes intrusive AI Avatar and Yearbook upsell cards from the launch hub.", "Xóa sạch các thẻ quảng bá tạo ảnh AI trả phí trên màn hình chính.", true),
    DISABLE_GESTURE_TOOLTIPS("hp_disable_gesture_tooltips", "hp_disable_gesture_tooltips_on", Section.DECLUTTER, "Hypic Editor Gesture Hint & Tooltip Silencer", "Tắt thông báo hướng dẫn kéo/chụm", "Hides repetitive pinch-and-drag onboarding tooltips inside the photo editor.", "Tắt các hộp thoại hướng dẫn thao tác lặp lại trong trình sửa ảnh.", true),
    CLEAN_EXPORT_FOLDER_GUARD("hp_clean_export_folder", "hp_clean_export_folder_on", Section.UX, "Hypic Organized Export Gallery Hygiene", "Giữ thư mục ảnh xuất gọn dễ tìm", "Keeps edited exports tidy alongside cache pruning for a clean gallery.", "Giữ ảnh đã xuất gọn gàng kết hợp dọn rác bộ đệm tạm.", false),
    LONG_EDIT_EYEBREAK_GUARD("hp_long_edit_eyebreak", "hp_long_edit_eyebreak_on", Section.UX, "Hypic 30-Minute Eye-Break & OLED Border Saver", "Nhắc nghỉ mắt 30 phút & viền đen OLED", "Reminds you to rest your eyes during detailed retouching sessions.", "Nhắc nghỉ mắt nhẹ nhàng sau 30 phút chỉnh ảnh chi tiết.", false),
    DISABLE_CLOUD_STICKER_PRELOAD("hp_disable_sticker_preload", "hp_disable_sticker_preload_on", Section.PRIVACY, "Hypic Unused Cloud Sticker Preload Saver", "Tránh tải ngầm hàng trăm MB sticker", "Helps minimize unnecessary background asset bloat and keeps storage lean.", "Hạn chế phình bộ nhớ do ứng dụng tự tải trước sticker không dùng tới.", true),
    PORTRAIT_SHARPNESS_FOCUS("hp_portrait_sharpness_focus", "hp_portrait_sharpness_focus_on", Section.UX, "Hypic Portrait 1:1 Sharpness Canvas Focus", "Giữ màn hình sắc nét khi chỉnh chân dung", "Keeps the photo canvas crisp at maximum display refresh rate during fine retouching.", "Giữ giao diện chỉnh da/tóc mượt và sắc nét ở tần số quét cao nhất.", true),
    HIDE_TIKTOK_CAPCUT_CROSSPROMO("hp_hide_crosspromo_export", "hp_hide_crosspromo_export_on", Section.DECLUTTER, "Hypic Export TikTok & CapCut Cross-Promo Hider", "Ẩn bảng mời chuyển TikTok/CapCut khi lưu", "Removes post-export cross-promotion banners so saved photos finish cleanly.", "Xuất ảnh xong lưu gọn về máy, không hiện bảng quảng bá sang app khác.", true),
    HIDE_TRENDING_LAUNCH_CAROUSEL("hp_hide_trending_launch", "hp_hide_trending_launch_on", Section.DECLUTTER, "Hypic Launch Trending Templates Carousel Hider", "Bỏ băng chuyền mẫu hot lúc mở app", "Trims trending template carousels on launch so you reach your gallery faster.", "Giảm nhiễu băng chuyền mẫu hot để vào thẳng thư viện chỉnh ảnh.", true),
    ASPECT_RATIO_EXPORT_GUARD("hp_aspect_ratio_export_guard", "hp_aspect_ratio_export_guard_on", Section.UX, "Hypic Original Aspect-Ratio Export Guard", "Giữ nguyên tỷ lệ khung ảnh gốc khi xuất", "Supports clean framing without accidental social auto-crop surprises.", "Giữ nguyên tỷ lệ khung hình ảnh gốc không bị tự cắt mất góc.", false),
    UNDO_STACK_RAM_HYGIENE("hp_undo_stack_ram_hygiene", "hp_undo_stack_ram_hygiene_on", Section.UX, "Hypic High-Res Multi-Layer Memory Hygiene", "Dọn bộ nhớ tạm khi chỉnh nhiều lớp ảnh", "Pairs cache hygiene with smooth high-refresh responsiveness on large photos.", "Giúp ứng dụng mượt mà ổn định hơn khi chỉnh ảnh độ phân giải cao.", false),
    UNLOCK_PRO_STUDIO("hp_unlock_pro_studio", "hp_unlock_pro_studio_on", Section.UX, "Hypic Pro Studio & Entitlement Unlocker", "Mở khóa Pro (Filter, Hiệu ứng, Mẫu, Công cụ)", "Unlocks local Pro filters, effects, templates, and editing tools. Server-credit AI tools remain server-side.", "Mở khóa cục bộ bộ lọc, hiệu ứng, mẫu và công cụ Pro (không mở khóa tính năng AI tốn credit máy chủ).", true),
    HIDE_UPGRADE_PROMOTIONS("hp_hide_upgrade_promos", "hp_hide_upgrade_promos_on", Section.DECLUTTER, "Hypic Upgrade Banner & Paywall Suppressor", "Ẩn quảng bá Pro, dùng thử & tự đóng Paywall", "Hides Home Pro button, Me tab Pro banners, editor/export free trial tips, Plans & billing in Settings, and auto-closes subscription pages.", "Ẩn nút Pro trang chủ, banner Pro tab Tôi, mẹo dùng thử khi sửa/xuất ảnh, Gói & thanh toán trong Cài đặt và tự đóng trang đăng ký.", true),
    REMOVE_REINSTALL_PROMPT("hp_remove_reinstall_prompt", "hp_remove_reinstall_prompt_on", Section.PRIVACY, "Hypic Reinstall & Integrity Prompt Remover", "Gỡ hộp thoại bắt cài lại bản gốc", "Disables the anti-crack reinstall prompt while keeping all saved projects and app data intact.", "Chặn hộp thoại ép tải lại bản chính thức mà vẫn giữ nguyên toàn bộ dữ liệu ứng dụng.", true),
    GMSCORE_SIGNIN_BRIDGE("hp_gmscore_bridge", "hp_gmscore_bridge_on", Section.SETUP, "Hypic GmsCore Sign-In Bridge", "Đăng nhập Google qua GmsCore / MicroG", "Routes Google Sign-In and Play Services checks through GmsCore / MicroG-RE without requiring root.", "Định tuyến đăng nhập Google qua GmsCore / MicroG-RE thay cho Google Play Services.", false);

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

    HypicPatchFeature(String id, String prefKey, Section section,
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
