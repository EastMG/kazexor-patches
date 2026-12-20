# Zalo — kết quả chọn tài khoản và thử lại khi lỗi mạng

Ngày 20-12-2026, nền 0e09e0cc của PR #368. Liên quan #243 trên HONOR Android 17 và Zalo 26.12.01. Không sử dụng dữ liệu hoặc tài khoản thật.

## Bằng chứng và bản sửa

- DEX gốc Zalo 26.12.02 (261202901) đọc Intent của kết quả thành công trước khi lấy tên tài khoản. Mã cũ có thể trả lại null cho đường này hoặc tự làm mới khi thiếu tên, bỏ qua xử lý kết quả của ứng dụng. Bản sửa chuẩn hóa dữ liệu, giữ lời gọi lớp cha, kiểm tra tài khoản và xử lý thất bại gốc. Kết quả cho mã yêu cầu khác được giữ nguyên.
- Trước sửa, hai lần chọn liên tiếp gọi lại cả tài khoản cũ và mới. Bấm hủy vẫn làm mới sau 250 ms và yêu cầu gặp lỗi mạng vẫn thử lại sau khi hủy. Bản sửa đánh dấu lần lựa chọn, kiểm tra lại trước khi chạy tác vụ trì hoãn và trước lần thử lại. Dùng thời gian đơn điệu cho thời hạn 5 phút và chỉ dùng một lần tài khoản ghi nhớ cho kết quả thiếu dữ liệu.
- Giới hạn dữ liệu cấp quyền vào từng lần làm mới. Chỉ chuyển tiếp đến nhà cung cấp được phép, loại bỏ quyền đọc và ghi URI. Không chuyển tiếp yêu cầu không xác định được đích. Nhận diện NoRouteToHostException là lỗi mạng, không ghi địa chỉ trong mô tả.
- Trước sửa, năm ca kiểm thử đã thất bại ở các bước tái hiện. Sau sửa cả tám ca DriveAccountResultTest trên Robolectric API 35 đạt. Kiểm tra DEX đã vá cho cả hai cấu hình cho thấy normalizeSyncActivityResult trả lại dữ liệu vào thanh ghi v4, sau đó ứng dụng gọi lớp cha, kiểm tra S6 và chỉ khi hợp lệ mới lên lịch T6. Tên phương thức lấy từ APK khi vá.

## Kiểm chứng

Gói MPP thử SHA-256 257ba274ae1448a98b3525a1882fb2d8ee38f819798b4d07a2e8f1ce01a9dbe7. Dựng Android, AnimalSniffer API 26, 786 kiểm thử Gradle không lỗi hoặc bỏ qua và 31 lệnh Python đạt. Kiểm tra nguồn gốc nghiêm ngặt đạt 499 nguồn và 202 ghi công. Morphe --validate --unsigned đối chiếu chính xác danh sách mặc định và đầy đủ của Zalo 26.12.02 (60/60 và 65/65), Locket 2.6.0 và 2.6.2 (48/48 và 50/50 mỗi bản).

Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Căn chỉnh 4 byte, ký thử, xác minh v3. Bản com.zing.zalo.clone khởi động 1332 ms, tiến trình không đổi qua 6 mẫu cách 5 giây. Đã đối chiếu SHA-256 rồi gỡ đúng bản nhân bản.

REAL_DEVICE_TEST_REQUIRED cho lỗi NetworkError của #243, đồng ý cấp quyền và đối chiếu số ảnh đã tải lên trên HONOR không root. Không có bằng chứng cho thấy lỗi mạng trong báo cáo đã hết hoặc ảnh đã sao lưu đủ. Chưa có bộ cài gốc 26.12.01 trong nhóm đầu vào thử. Không đóng báo cáo. Khi cần hoàn tác, khôi phục đồng thời phần chèn mã và phần mở rộng về 0e09e0cc rồi dựng và kiểm tra lại cả hai cấu hình.
