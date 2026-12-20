# Zalo · Đóng hộp thoại dịch và dùng chữ lớn

Nền bc87c033, liên quan #314 và #343. Hai trong 33 ca kiểm thử tập trung thất bại trước khi sửa và cả 33 đạt sau sửa.

- Hủy hộp thoại rồi chạy ngay tác vụ chờ, trước khi luồng giao diện xử lý thông báo đóng. Mã cũ vẫn gọi bộ dịch. Nay dismiss vô hiệu hóa tác vụ trước khi đóng cửa sổ. Yêu cầu đã bắt đầu gửi không thể bị thu hồi bằng cách này.
- Cửa sổ 220 × 190 dp, chữ 24 sp, bản dịch dài. Hàng nút cố định thiếu chỗ. Nay các nút cao tối thiểu 48 dp, tự xếp dọc theo chiều rộng chữ, đặt trước kết quả và cuộn cùng nội dung.

## Kiểm tra trên APK

Android 17 API 37 Google Play x86_64, máy ảo riêng ngoại tuyến. Dùng bản Zalo 26.12.02 mặc định ký thử SHA-256 7B2993CF9F7929C8C11335D48034015547C77C65873C2876BFA41D42993958F6. Chương trình kiểm thử gọi hộp thoại thật trên ZaloLauncherActivity với văn bản tự tạo, bộ thực thi giữ tác vụ và bộ dịch giả lập đếm lượt gọi. Tìm ba nút trong cửa sổ, bấm Đóng và chạy ngay tác vụ trong cùng lượt xử lý giao diện.

| Phóng chữ | Cửa sổ (px) | Hàng nút | Cao nút Đóng (px) | Đã xếp hàng | Lượt gọi bộ dịch |
| --- | --- | --- | --- | --- | --- |
| 1,8 | 648 × 1087 | Dọc | 146 | Có | 0 |
| 1,0 | 972 × 517 | Ngang | 132 | Có | 0 |

Mật độ 2,75. Đã đối chiếu mã băm và gỡ cả hai gói. MANUAL_TEST_REQUIRED cho menu trong hội thoại sau đăng nhập, dịch vụ thật và nhận xét của người báo lỗi. Không đóng báo cáo dựa vào kiểm thử này.

Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Bản nhân bản đầy đủ com.zing.zalo.clone đã căn chỉnh, xác minh chữ ký v3, SHA-256 F690FCD04384D6DCA01392EA54158E4DA2D39AB7C28F3D27572DF2F1E70AE51B. Khởi động 1.204 ms, cùng tiến trình qua sáu lần đo trong 30 giây. Kiểm tra mã băm rồi gỡ.

## Kiểm tra tích hợp

Đạt 847 kiểm thử Gradle, không bỏ qua, dựng Android, API 26 và 31 lệnh Python của CI. Morphe --validate khớp từng tên bản vá ở sáu cấu hình Zalo 26.12.02 (60 và 65), Locket 2.6.2 và 2.6.0 (48 và 50 mỗi bản). Gói thử kazexor-pr368-translate-window.mpp có SHA-256 72321DA6F1B23654F0306F6D3FAB19F286EB50BA9EBFF39E8F33D3D4B07657B0. Nếu cần hoàn tác, dựng lại bc87c033 và lưu ý lỗi hủy yêu cầu trên bản đó.
