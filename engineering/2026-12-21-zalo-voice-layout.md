# Zalo — nhận diện thanh chuyển chế độ thoại xuất hiện muộn

Nền d00f0ed5, PR #368, liên quan #270. Lần quét trước có thể diễn ra ngay trước khi Zalo thêm thanh vào bảng thoại. Mã cũ bỏ các thay đổi trong 400 ms mà không hẹn quét lại. Nếu không còn lượt bố trí giao diện tiếp theo, thanh thiếu nhãn và thao tác trợ năng. Giá trị trong bảng khóa yếu cũng giữ tham chiếu ngược đến cửa sổ qua trình lắng nghe.

## Thay đổi

Gộp các lượt bố trí liên tiếp thành một lượt quét bù khi hết khoảng chờ. Khi tách khung, gỡ trình lắng nghe và hủy công việc đang chờ. Khi gắn lại, quét ngay và theo dõi cây mới. Bảng khóa yếu chỉ đánh dấu khung đã đăng ký. Không thay cách chọn chế độ, không dùng mic, không gửi tin.

## Kiểm chứng

- Trước sửa, 4/10 ca tập trung thất bại gồm thanh xuất hiện muộn trên API 33, 35, 36 và khung tách rồi gắn lại trên API 35. Sau sửa đạt 10/10. Kiểm tra thao tác trợ năng sau khi chờ 450 ms mà không yêu cầu thêm một lần bố trí.
- Máy ảo Google Play x86_64 Android 17 API 37 ngoại tuyến. Dùng instrumentation tạo cửa sổ thử riêng, gắn lớp VoiceRecordSwitchModeView từ chính APK Zalo 26.12.02 sau lần quét đầu. Trên cả hai cấu hình, lúc thêm chưa có nhãn, sau một giây có nhãn. UiAutomation tìm thấy nút chuyển có thể đánh dấu và hai ACTION_CLICK thành công, trạng thái nút lần lượt false, true, false.
- MANUAL_TEST_REQUIRED với TalkBack đọc thành tiếng và VoiceBoardView trong cuộc trò chuyện có đăng nhập. Chỉ kiểm tra thanh gốc biệt lập, chưa xác nhận chế độ thực sự dùng khi ghi âm. REAL_DEVICE_TEST_REQUIRED do ADB không có điện thoại vật lý. Giữ #270 mở.
- PASS 912 kiểm thử Gradle, không bỏ qua, dựng Android, AnimalSniffer API 26 và 31 lệnh Python. Cổng ghi công 508 nguồn không cảnh báo. Morphe --validate khớp từng tên Zalo 26.12.02 (60 đề xuất và 65 đầy đủ), Locket 684 và 688 (48 và 50 mỗi bản).

## SHA-256 và quay lui

- kazexor-pr368-voice-late.mpp — 39AD4C4924523BD248872434C4BE4AE38C6754B7686844517F6AB44DE8A68519
- Zalo đề xuất com.zing.zalo ký thử v3 — 7DE28359A8477141FC79C2BE2FD18A2C389B2D8B939B74BA9766148A1E1BCD0E
- Zalo đầy đủ com.zing.zalo.clone ký thử v3 — 079D13ACB7590F4B217C8DFA09ADB91B465047AA685067820D9DF3CF9C589B4B

Đối chiếu mã băm trước khi gỡ các gói thử. Nếu có hồi quy, dựng lại d00f0ed5. Không thay cấu hình đã lưu.
