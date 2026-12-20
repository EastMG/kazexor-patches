# Zalo 26.12.02 — xử lý thao tác menu, #314 và #343

Đối chiếu APK gốc mã 261202901 với bản dựng từ main a476c2e2 tích hợp dev c5f2eb3b. Không đọc nội dung cuộc trò chuyện.

- Trước sửa, trình nhận thao tác của giao diện gọi I6(int, message, String) rồi đóng menu. Bản vá lại gắn vào E6(int, message, session, boolean), một hàm phụ không nhận những lần bấm này. Sau sửa, xác định hàm bằng chữ ký, chuỗi và kiểu dữ liệu. Lấy phiên trò chuyện từ trường đúng kiểu của giao diện, giữ nguyên nguồn thao tác để trả về xử lý gốc khi không nhận mục. Giao diện chủ tự đóng menu.
- Biểu tượng cũ đi qua hàm tạo bỏ qua bước tô màu. Bản sửa dùng cùng phương thức và màu của mục Sao chép gốc, dự phòng hàm tạo cũ khi không có thông tin màu.
- Menu cuộc trò chuyện từng phụ thuộc tên ba lớp của phiên bản trước. Xác định trường lựa chọn, trường dòng và phương thức đóng theo cấu trúc, lấy kiểu mục từ trường lựa chọn và xác minh chữ ký hàm tạo. Kiểm thử bao gồm lớp đổi tên, mục gốc, chống lặp thao tác và truyền đúng phiên.
- Gradle và API 26 đạt. 759 kiểm thử, không lỗi, không bỏ qua. Gói cục bộ ef50a46ad099a634d1c63bce802c3faa5a20f90af2b93f383369b5a908914fef đã qua Morphe --validate --unsigned trên bộ APK tách. Zalo 60/60 mặc định và 65/65 chọn tất cả. Locket 684 và 688 đều 48/48 và 50/50. Đối chiếu tên với danh mục và kiểm tra nhật ký. DEX đầu ra dùng phương thức tô màu và trường dữ liệu của phiên bản đang kiểm tra.
- MANUAL_TEST_REQUIRED cho màu sáng/tối, dịch, đánh dấu, menu cuộc trò chuyện, chữ đầu tên và hai nút trên thanh chat. Chưa có xác nhận trên máy Android 17 không root. Giữ nguyên trạng thái báo cáo. Khi có hồi quy, hoàn tác commit sửa menu trên dev rồi dựng và kiểm tra lại cả hai cấu hình.

## Kiểm tra sau khi tích hợp PR #367

- Gói thử trên nền c50ffc33 có SHA-256 47f400ef85a3a84d696c01bc16d182e2927e958d2aa0c1757ad022e15e9bc800. Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Dùng khóa thử cục bộ, zipalign -p 4, apksigner verify v3. Zalo com.zing.zalo.clone khởi động 1379 ms và Locket 688 com.locket.Locket.x0r ở chế độ chẩn đoán 547 ms. Mỗi gói giữ nguyên tiến trình qua 6 mẫu cách nhau 5 giây. Đã kiểm tra SHA-256 trước khi gỡ đúng hai gói thử, giữ nguyên hai ứng dụng chính. Chưa đăng nhập hoặc kiểm tra chức năng trong cuộc trò chuyện.
- Sau khi đồng bộ dữ liệu phát hành fae09276, Gradle và API 26 đạt, tổng 766 kiểm thử không lỗi hoặc bỏ qua. Gói cục bộ 5fe2428a768aa51097c04e77ade3a283485eb3e777822363c2f1e955b4e9e61e đạt đủ sáu cấu hình Morphe như trên. 30 lệnh Python của CI đạt.

## Thanh chat và chữ đầu tên, #343

- Trường cũ của nút mở danh sách trên 26.12.02 là boolean. Mã mới nhận diện trường chứa nút từ lệnh ghi trong hàm làm mới thanh chat. Đồng bộ nút ẩn đã xem và che mờ khi thanh hiện, không phụ thuộc phương thức cũ của thao tác đánh dấu đã xem. Không thay đổi quy tắc gửi xác nhận đã xem.
- Đọc tên hiển thị từ hàm lấy CurrentUserExtendProfile theo tài khoản hiện tại. Không lưu hoặc ghi nhật ký nội dung. Xử lý chữ ngoài mặt phẳng Unicode cơ bản. Lần thử đầu không khớp do thiếu cờ PUBLIC, đã sửa và kiểm tra DEX trong APK đầu ra cho cả trường nút và hàm đọc tên.
- Gói thử 30a9a2ed254f6e7cdc3927223cc30a7591a74cb2d515d45bdd3e56a8473e8204 đạt 766 kiểm thử, API 26, 30 lệnh Python và sáu cấu hình Morphe. Gói Zalo nhân bản ký v3 mở trong 2704 ms trên cùng Xiaomi, giữ nguyên tiến trình đủ sáu mẫu rồi gỡ sau đối chiếu mã băm. Chưa xác minh giao diện bằng tài khoản đã đăng nhập. Chưa xác nhận thao tác đánh dấu đã xem riêng lẻ.
