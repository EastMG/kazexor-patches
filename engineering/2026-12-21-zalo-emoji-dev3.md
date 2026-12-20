# Zalo — tích hợp danh mục emoji từ dev vào PR #368

Nền 7bfa6b49, nhận PR #373 qua fc8a4fb5, giải quyết xung đột tại e3d1c496 và cập nhật bản phát triển a210aa27. Giữ tác giả, danh mục và ghi công Unicode của #373. Giữ cách gắn vào đúng cửa sổ, kiểm tra chuỗi nhập và tự xuống dòng trên cửa sổ hẹp của #368.

## Lỗi phát hiện khi ghép

Bốn trong 21 kiểm thử ban đầu thất bại. Lưới chiếm 276 trong 1.000 px, cột thứ tư kết thúc ở 184 thay vì 800 trong 1.200 px, bộ lọc từ chối ℹ️ ◼️ ◻️ ◾ ◽ và phép đếm cũ tính thêm nhóm đầu của thẻ Tất cả. Chia đều chiều rộng theo số cột vừa khung, giữ tối đa sáu cột và căn phải khi dùng RTL. Bổ sung đúng năm ký tự cơ sở. Kiểm tra riêng 144 lựa chọn cũ và toàn bộ chín nhóm Unicode. Dừng nạp nhóm khi đổi thẻ hoặc đóng hộp thoại.

## Kết quả trên nền 1.160.0-dev.3

- PASS 23 kiểm thử tập trung, 902 kiểm thử Gradle toàn kho, không bỏ qua. PASS dựng Android, AnimalSniffer API 26, 31 lệnh Python. Kiểm tra ghi công 508 nguồn, không cảnh báo.
- PASS Morphe --validate trên gói thử kazexor-pr368-emoji-dev3.mpp SHA-256 620E44B5F5BF610B16A3343B092466665B3136CDF3CFE9EDFA50CAB388213C5C. Khớp từng tên Zalo 26.12.02 (60 đề xuất và 65 đầy đủ), Locket 684 và 688 (48 và 50 mỗi bản).
- PASS Android 17 API 37 x86_64 Google Play ngoại tuyến, Zalo đề xuất ký thử v3 SHA-256 6135A8C1BD2603AD135A9716B5350985F28DAB50559228434786D9BDA59B9A49. Dùng instrumentation tạo cửa sổ thử trên ZaloLauncherActivity, gọi điểm mở của thanh cảm xúc, chọn Tất cả rồi bấm ℹ️ với ngữ cảnh ứng dụng và 🇻🇳 với ngữ cảnh Activity. Cả hai đều có trong danh mục và từng lựa chọn được lưu vào mục gần đây. Đối chiếu mã băm trước khi gỡ.
- REAL_DEVICE_TEST_REQUIRED cho bong bóng HyperOS 4 sau đăng nhập, gửi phản ứng và độ sáng trên thiết bị thật. ADB không còn máy vật lý khi thử. Giữ #252 mở.

Đối chiếu GitHub cho thấy bản ổn định v1.159.0 và bản thử v1.160.0-dev.3. Giữ hai giá trị và mã băm công bố trong RELEASE_STATE.json, tách biệt gói thử PR. Nếu cần quay lui phần tích hợp, dựng lại 7bfa6b49 trên nền dev.2. Không thay đổi nhánh phát hành.
