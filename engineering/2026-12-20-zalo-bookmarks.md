# Zalo — lưu dấu và phản hồi khi dịch

Nền 6b5951a5. Đối chiếu #314 và #343, APK 26.12.02 (261202901). Chỉ dùng dữ liệu thử tự tạo. Chưa xác nhận thao tác trên hội thoại đã đăng nhập.

- Bốn kiểm thử thất bại trên mã cũ. Hai cuộc trò chuyện có cùng mã cục bộ gỡ nhầm dấu của nhau. Chuyển tài khoản khi ghi chưa xong làm mất trạng thái tạm thời. Không đọc được tài khoản thì dùng chung kho mặc định. Dữ liệu nhập lỗi có thể ghi đè kho bằng danh sách rỗng.
- So khóa trong phạm vi cuộc trò chuyện, bỏ qua mã giữ chỗ 0, gắn mỗi lần ghi với đúng tài khoản. Đợi kết quả thay tệp trước khi báo thành công. Giữ bản đã ghi gần nhất nếu ghi tệp tạm thất bại. Không đọc, ghi hoặc xóa kho mặc định khi thiếu định danh. Không di chuyển dữ liệu cũ giữa tài khoản.
- Tám kiểm thử kho và hai kiểm thử hộp dịch trên Robolectric API 35 đạt. Kiểm thử bấm qua bộ điều phối menu, mô phỏng lỗi ghi, chuyển tài khoản và thứ tự xóa rồi thêm. Dịch dùng hàm giả lập cục bộ, có thể thử lại cùng ngôn ngữ và bỏ qua yêu cầu đang xếp hàng sau khi đóng hộp thoại. Không gửi văn bản ra mạng. Chưa xác nhận dịch vụ dịch thật.

## Xác minh tích hợp

Đồng bộ dev 8e7586a8 (1.160.0-dev.2), giữ lối vào hồ sơ và cập nhật tiện ích Locket từ #372 cùng các bản sửa cửa sổ và bộ nhớ đệm. Gói thử PR có SHA-256 4DF4262E8E38870F30CE1FC27B3A150CC535B637BA8450AA2C558E33C8C1AFA4, khác bản phát hành công khai.

- Gradle 817 kiểm thử đạt, không lỗi, không bỏ qua. Dựng Android, AnimalSniffer API 26 và 31 lệnh Python của CI đạt. Kiểm tra ghi công 505 tệp nguồn và 202 dòng ghi công sửa đổi đạt, không cảnh báo.
- Morphe --validate đối chiếu từng tên bản vá, Zalo 26.12.02 đạt 60/65 và Locket 2.6.0, 2.6.2 mỗi bản 48/50 theo cấu hình đề xuất/đầy đủ. Hai APK Zalo có cả hai hàm đăng ký menu, cờ lựa chọn bật, trường văn bản khớp APK gốc và đường gọi handleClick có nhận phiên trò chuyện.
- Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Bản nhân bản com.zing.zalo.clone cấu hình đầy đủ ký thử v3 và căn chỉnh đạt. Khởi động 1.452 ms, giữ nguyên tiến trình qua sáu lần đo trong 30 giây. Gỡ sau đối chiếu SHA-256, không động đến ứng dụng chính.
- MANUAL_TEST_REQUIRED cho hội thoại sau đăng nhập, dịch vụ dịch trực tuyến và giao diện trên Android 17. Không đóng #314 hoặc #343. Khi cần quay lui, hoàn tác riêng 39bc1dc8 trên nhánh sửa và dựng lại từ nền dev đã đồng bộ. Không thay đổi dữ liệu tài khoản hoặc lịch sử phát hành.
