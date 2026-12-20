# Locket — tinh chỉnh, nút nổi và vòng đời lớp phủ

Ngày 20-12-2026 trên nền 437efa9e của PR #368. Liên quan phản ánh #348 về thao tác không có tác dụng. Chưa có bằng chứng đây là nguyên nhân duy nhất của báo cáo.

## Tái hiện và sửa

- Trước sửa, hộp thoại báo thành công dù dữ liệu sai, tự đóng và có thể lưu các trường khác. Kiểm tra toàn bộ trường hiện có trước khi ghi. Báo lỗi tại ô sai và giữ nội dung để sửa. Thử JPEG, cỡ chữ, tần số quét và giờ im lặng, kể cả cấu hình chỉ có JPEG.
- Trước sửa, bộ đếm vẫn hiện khi tạm dừng bản vá, lớp lưới còn gắn khi Activity tạm dừng. Hủy bộ đếm khi thay thế, tắt, tách hoặc chuyển nền. Tháo lớp phủ để ngắt đăng ký cảm biến và dựng lại theo cài đặt khi tiếp tục. Không tạo lớp phủ camera trên màn hình cài đặt riêng.
- Trước sửa, thao tác kéo đưa nút nổi ra ngoài cửa sổ đến x = -1510 trong thử nghiệm. Giới hạn vị trí trong vùng hiển thị và xử lý performClick để hỗ trợ trợ năng. Giữ mặc định tắt.
- Bốn ca hồi quy thất bại trước sửa, sau sửa cả 13 ca LocketWindowPreferencesTest đạt trên Robolectric API 35. Tổng 778 kiểm thử Gradle không lỗi, không bỏ qua. Dựng Android và AnimalSniffer API 26 đạt. 30 lệnh Python của CI đạt, kiểm tra nguồn gốc nghiêm ngặt đạt 499 nguồn, 202 ghi công, 115 bản vá.

## Kiểm tra tích hợp

Gói thử SHA-256 8392f3d67bbaa6b264d2d9a07582940d63026584f57e445e7e3d7c26b209e141. Morphe --validate --unsigned đối chiếu từng tên mặc định và đầy đủ trên Zalo 26.12.02 (60/60 và 65/65), Locket 2.6.0 và 2.6.2 (48/48 và 50/50 mỗi bản).

Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Chỉ cài bản chẩn đoán com.locket.Locket.x0r 2.6.2 (688) căn chỉnh 4 byte, ký thử và xác minh v3. Khởi động 777 ms, cùng tiến trình qua 6 mẫu cách nhau 5 giây. Mở riêng màn hình cài đặt, chọn Tinh chỉnh Pro, xác nhận bốn trường, lưu giá trị mặc định và kiểm tra đã quay về trang cài đặt. Đối chiếu mã băm trước khi gỡ bản thử.

MANUAL_TEST_REQUIRED cho TalkBack thật, cảm biến trên máy không root, đăng nhập và gửi ảnh. Bản chẩn đoán không hỗ trợ đăng nhập. Chưa đóng báo cáo. Nếu xảy ra hồi quy, hoàn tác thay đổi Locket trong đợt này và dựng lại gói từ nền 437efa9e.

Lần thử bổ sung nhập sai tần số quét trên máy thật bị chặn ở bước cài lại do ADB hết thời gian hai lần. Chỉ xác nhận trường hợp nhập sai bằng Robolectric.
