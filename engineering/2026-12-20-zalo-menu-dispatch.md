# Zalo 26.12.02 — xử lý thao tác menu, #314 và #343

Đối chiếu APK gốc mã 261202901 với bản dựng từ main a476c2e2 tích hợp dev c5f2eb3b. Không đọc nội dung cuộc trò chuyện.

- Trước sửa, trình nhận thao tác của giao diện gọi I6(int, message, String) rồi đóng menu. Bản vá lại gắn vào E6(int, message, session, boolean), một hàm phụ không nhận những lần bấm này. Sau sửa, xác định hàm bằng chữ ký, chuỗi và kiểu dữ liệu. Lấy phiên trò chuyện từ trường đúng kiểu của giao diện, giữ nguyên nguồn thao tác để trả về xử lý gốc khi không nhận mục. Giao diện chủ tự đóng menu.
- Biểu tượng cũ đi qua hàm tạo bỏ qua bước tô màu. Bản sửa dùng cùng phương thức và màu của mục Sao chép gốc, dự phòng hàm tạo cũ khi không có thông tin màu.
- Menu cuộc trò chuyện từng phụ thuộc tên ba lớp của phiên bản trước. Xác định trường lựa chọn, trường dòng và phương thức đóng theo cấu trúc, lấy kiểu mục từ trường lựa chọn và xác minh chữ ký hàm tạo. Kiểm thử bao gồm lớp đổi tên, mục gốc, chống lặp thao tác và truyền đúng phiên.
- Gradle và API 26 đạt. 759 kiểm thử, không lỗi, không bỏ qua. Gói cục bộ ef50a46ad099a634d1c63bce802c3faa5a20f90af2b93f383369b5a908914fef đã qua Morphe --validate --unsigned trên bộ APK tách. Zalo 60/60 mặc định và 65/65 chọn tất cả. Locket 684 và 688 đều 48/48 và 50/50. Đối chiếu tên với danh mục và kiểm tra nhật ký. DEX đầu ra dùng phương thức tô màu và trường dữ liệu của phiên bản đang kiểm tra.
- MANUAL_TEST_REQUIRED cho màu sáng/tối, dịch, đánh dấu, menu cuộc trò chuyện, chữ đầu tên và hai nút trên thanh chat. Chưa có xác nhận trên máy Android 17 không root. Giữ nguyên trạng thái báo cáo. Khi có hồi quy, hoàn tác commit sửa menu trên dev rồi dựng và kiểm tra lại cả hai cấu hình.
