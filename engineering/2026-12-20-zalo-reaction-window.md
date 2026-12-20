# Kiểm tra cửa sổ emoji Zalo và công cụ đối chiếu APK

Ngày 20-12-2026, trên nền dev 2aafbcda, liên quan #252.

- Robolectric API 35 tái hiện lỗi trước sửa. Sau khi tạo hai khung ở hai Activity, thao tác từ khung đầu mở hộp thoại trên Activity thứ hai. Loại bỏ biến toàn cục giữ khung cuối. Truyền thẳng khung nhận thao tác và tìm Activity trên cây giao diện khi khung dùng ngữ cảnh ứng dụng. Hai kiểm thử đạt, gồm trường hợp tách khỏi khung cha.
- DEX gốc Zalo 26.12.02 có một lần gọi mở rộng trong onTouchEvent. DEX sau vá ở cả hai cấu hình truyền v8 (khung nhận thao tác), v5 (trình lắng nghe), v4 (nguồn) vào phương thức mới. Không thay quyền hiển thị lớp phủ.
- Khi chuyển hướng đầu ra trên Windows, cảnh báo tiếng Việt từng làm dừng xác minh với UnicodeEncodeError ở cp1252. Tách cảnh báo sang stderr sau khi đối chiếu thành công, dùng UTF-8 cho dòng lệnh, xử lý CRLF và từ chối SEVERE. Cả 5 ca kiểm thử đạt với cp1252. Đã đối chiếu ba nhật ký mặc định thực tế.
- Gradle, API 26 và 773 kiểm thử đạt, không bỏ qua. 30 lệnh Python đạt sau khi chạy lại kiểm thử bị lỗi. Morphe --validate --unsigned đạt Zalo 60/60 và 65/65, Locket 2.6.0 và 2.6.2 đều 48/48 và 50/50. SHA-256 gói thử cục bộ 3195c71d0b5f5025a07d49a7c7a05c2606ac0e6c3c2c23ca5a2c7a3595036287.
- Xiaomi 22081212G API 35 arm64-v8a có root, không dùng quyền root. Bản com.zing.zalo.clone đã căn chỉnh 4 byte, ký thử và xác minh v3. Khởi động 1570 ms, cùng tiến trình qua 6 mẫu trong 30 giây, đã đối chiếu SHA-256 trước khi gỡ. Không tác động ứng dụng chính.
- MANUAL_TEST_REQUIRED cho dấu cộng, màu nền và thao tác chọn emoji trong bong bóng trên Android 17 HyperOS 4 không root. Chưa xác nhận đây là nguyên nhân duy nhất của #252. Nếu có hồi quy, hoàn tác đồng thời mã chèn và mã chạy trong ứng dụng rồi dựng lại gói.
