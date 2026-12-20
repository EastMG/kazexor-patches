# Zalo · Bảng chọn emoji trong cửa sổ không có Activity

Ngày 20/12/2026, nền 008eb5b6 của PR #368, liên quan #252. Máy ảo riêng Android 17 API 37 Google Play x86_64 bản user, Zalo 26.12.02 (261202901) tên gói gốc với 60 bản vá khuyến nghị. Quyền hiển thị trên ứng dụng khác ở trạng thái mặc định, không cấp thêm quyền.

## Tái hiện

Ứng dụng kiểm thử cùng khóa ký gắn một khung thử 460 × 680 px vào trình quản lý cửa sổ của ZaloLauncherActivity. Lần lượt dùng ngữ cảnh ứng dụng và Activity. Gọi điểm xử lý dấu cộng với đối tượng thử không có phương thức gửi, kiểm tra cây trợ năng của cửa sổ đang hoạt động, bấm ô 🔥 rồi kiểm tra danh sách gần đây. Không đăng nhập hay gửi phản ứng.

APK trước sửa có SHA-256 C8DC8AF05ACB5F6C773D964CD31C012310843084F66BBABA09C00677B29C4A51. Cả hai khung đã gắn vào cửa sổ. Khung dùng ngữ cảnh ứng dụng không tìm thấy 🔥 và không ghi nhận lựa chọn. Khung dùng Activity tìm thấy ba mục chứa 🔥, bấm được ô emoji và ghi nhận lựa chọn.

## Thay đổi

- Dùng mã cửa sổ của khung nhận thao tác để mở hộp thoại con khi không tìm thấy Activity. Dỡ hộp thoại khi khung bị tách, bỏ trình lắng nghe khi người dùng đóng. Giữ đường dùng Activity và không yêu cầu thêm quyền.
- Khôi phục nhãn Unicode của nút tiếng Việt và tiếng Anh. Chọn chữ đen hoặc trắng theo độ sáng màu nền của nút gửi và thẻ danh mục đang chọn. Giữ màu nền bảng hiện có.
- Robolectric API 35 xác nhận loại cửa sổ, mã cửa sổ, dỡ khi tách và nhãn nút. Độ tương phản chữ trên năm màu thử đạt ít nhất 4,5 trên 1. Tổng 830 kiểm thử Gradle, không lỗi hay bỏ qua, dựng Android và kiểm tra API 26 đạt.
- SHA-256 của kazexor-pr368-emoji17.mpp là C9A6845B41A060494964925F02B7A0D2D1C73749A85121EF6A8C4520F1A46414.

## Đối chứng sau sửa

- APK đã căn chỉnh và ký thử v3 có SHA-256 E93A348D20894F8B975B5556FB78EEAF8E3C10C822FD39161D7CA15A66492341. Trên cùng máy ảo, cả hai kiểu ngữ cảnh đều cho ba mục chứa 🔥, thao tác trên ô chính xác thành công và mục gần đây ghi nhận 🔥. DEX chứa getWindowToken, loại hộp thoại con và xử lý khi tách. Đã đối chiếu mã băm trước khi gỡ ứng dụng kiểm thử và APK Zalo. Lệnh gỡ Zalo đầu gặp gián đoạn ADB, đã kiểm tra lại gói và gỡ thành công.
- PASS 31 lệnh Python và kiểm tra nguồn gốc nghiêm ngặt, 505 nguồn không cảnh báo. Morphe --validate đạt Zalo 60/60 và 65/65, Locket 684 và 688 mỗi bản 48/48 và 50/50. Từng tên khớp danh mục.
- PASS khởi động bản nhân bản com.zing.zalo.clone đã căn chỉnh, ký thử và xác minh v3 trên Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Khởi động 1382 ms, cùng tiến trình ở sáu lần đo trong 30 giây. Đối chiếu SHA-256 A4E9AF33FBD001EBF9280C4EACA16028D996E9EDD021BE15B0E377C2335BA901 rồi gỡ đúng bản thử.
- REAL_DEVICE_TEST_REQUIRED với bong bóng HyperOS 4 sau đăng nhập. Thử nghiệm không tạo cuộc trò chuyện, không kiểm tra phản ứng đã tới người nhận và không đánh giá sở thích màu nền của người báo lỗi. Giữ #252 mở. Quay lui bằng cách hoàn tác commit chứa mốc này và dựng từ 008eb5b6.
