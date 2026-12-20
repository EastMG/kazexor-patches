# Locket — thống nhất kiểm tra PIN khi mở Hub

Nền 2a0ad8ef trên PR #368, dev.3. Khi khóa cục bộ đang hoạt động và phiên đã khóa, mọi yêu cầu mở Hub đều phải qua cùng bước xác nhận. Đưa bước kiểm tra về LocketSettingsDialog.show trước khi dựng danh sách. Hồ sơ dùng chung lối vào này. Giữ kiểm tra khi quay lại màn hình lối tắt vốn có thể đã mở Hub từ trước. Không thay đổi PIN, mặc định hay cách lưu cấu hình.

## Bằng chứng

- Trước sửa, 3 trong 47 kiểm thử cửa sổ thất bại trên API 33, 35 và 36 khi yêu cầu mở trong phiên khóa. Sau sửa 47/47 đạt. Kiểm tra nút nổi và lời gọi mở có hành động khi đóng, bấm lặp, cờ FLAG_SECURE và chỉ dựng Hub sau khi nhập đúng mã. Đây là kiểm tra tại điểm mở, không kết luận về khả năng tương tác qua hộp thoại của Android.
- PASS máy ảo Android 17 API 37 Google Play x86_64, ngoại tuyến, không đăng nhập. Trên APK đề xuất 684 và 688, dùng mã tạm sinh riêng trong tiến trình thử. Gọi mở hai lần cùng lượt. Cả hai APK có 0 Hub trước xác nhận, đúng 1 hộp nhập có FLAG_SECURE và đúng 1 Hub sau xác nhận. Kiểm tra chữ ký thử v3 và đối chiếu mã băm trước khi gỡ.
- PASS 908 kiểm thử Gradle, không bỏ qua, dựng Android, AnimalSniffer API 26, 31 lệnh Python. Cổng ghi công kiểm tra 508 nguồn không cảnh báo. Morphe --validate khớp từng tên trên Zalo 26.12.02 (60 đề xuất, 65 đầy đủ), Locket 684 và 688 (48 và 50 mỗi bản).
- REAL_DEVICE_TEST_REQUIRED cho Hồ sơ sau đăng nhập. ADB không có điện thoại vật lý trong đợt này. Giữ #348 và #329 mở.

## SHA-256 và quay lui

- kazexor-pr368-hub-pin.mpp — EE0B0E37A77299997666B88F72C482F10939841064410879E0EB3A9F3622033C
- APK 684 — C9EAF6B31E29ADFE53119E007629B0CB5A3707941620238E2AAC0447F4147A17
- APK 688 — 5A12C38E294D99305C38866E8278E01FA6F9DFEB93B083B68E8FEB7797079611

Nếu xảy ra hồi quy, dựng lại 2a0ad8ef. Không cần chuyển đổi dữ liệu.
