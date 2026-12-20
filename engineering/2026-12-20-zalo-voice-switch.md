# TalkBack và thanh chuyển chế độ thoại Zalo, #270

Trên bộ cài Zalo 26.12.02 (261202901), VoiceRecordSwitchModeView vẽ thanh trượt và tự nhận thao tác chạm. Chạm giữa thanh có thể chọn lại chế độ hiện tại. Mã cũ cũng có thể chuyển sự kiện cho phần tử cha. Đã xác minh setChecked(boolean) cập nhật trạng thái và gọi hàm xử lý của VoiceBoardView. Bản vá lấy trường boolean từ lệnh ghi trong chính hàm này rồi kiểm tra lại trạng thái sau khi đổi. Không gửi thao tác sang nút ghi âm hoặc gửi tin nhắn.

Kiểm thử Robolectric API 35 với thanh trượt rộng, không có trình nghe nhấn, thất bại trước sửa và đạt sau sửa. Kiểm tra đổi hai chiều, bỏ qua khi bị vô hiệu hóa và không nhấn phần tử cha. Đã kiểm tra DEX gói mặc định có tên trường trùng trường được ghi trong setChecked. Không dùng mic hoặc gửi tin nhắn.

- 767 kiểm thử Gradle không lỗi hoặc bỏ qua. API 26 đạt. 30 lệnh Python của CI đạt. Nguồn gốc 499 tệp, 202 tệp có ghi nhận sửa đổi, không cảnh báo. Bản địa hóa đạt 50.592 chuỗi.
- Gói thử cục bộ ecc34f9624815490136e6cb8553546c37c65bd8f588a079094ad921d10ef15bc. Morphe --validate --unsigned khớp từng tên trên Zalo 60/60 và 65/65, Locket 684 và 688 đều 48/48 và 50/50.
- Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Gói com.zing.zalo.clone ký thử v3 khởi động trong 1935 ms, tiến trình ổn định qua sáu mẫu trong 30 giây. Đã đối chiếu SHA-256 và gỡ gói nhân bản. MANUAL_TEST_REQUIRED cho TalkBack trong cuộc trò chuyện thật. Không đóng #270. Nếu có hồi quy, hoàn tác commit này trên dev và chạy lại ma trận trước phát hành.
