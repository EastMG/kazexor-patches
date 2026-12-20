# Zalo · Dung lượng dấu trang và hàng đợi dịch

Nền ce129f41 trên nhánh sửa hướng vào dev. Phạm vi liên quan #314 và #343.

## Tái hiện và tiêu chí

Trước khi sửa, 6 trong 31 kiểm thử tập trung thất bại. Khi thêm mục thứ 2.001, kho bỏ mục cuối. Khi JSON vượt 3.500.000 byte, mã cũ loại từng nhóm mục cho tới khi đủ chỗ, có thể ghi cả danh sách rỗng. Đọc lại từng cắt mã tại 160 và nội dung tại 4.000 đơn vị UTF-16. Một phần tử sai kiểu trong danh sách hợp lệ có thể bị bỏ qua rồi mất khi người dùng thêm dấu. Hai ca còn lại cho thấy tác vụ dịch trong hàng đợi vẫn gọi máy khách sau khi màn hình bị hủy hoặc tính năng bị tắt.

## Thay đổi

- Từ chối thêm nếu vượt một trong hai giới hạn. Giữ nguyên tệp cũ theo từng byte và cho phép gỡ dấu để lấy lại chỗ. Cập nhật mô tả trong cài đặt và danh mục.
- Đọc đủ dữ liệu UTF-8, kiểm tra toàn bộ danh sách trước khi thay đổi. Giữ nguyên tệp lỗi cùng bản sao .bak. Không lưu kết quả đọc lỗi vào bộ nhớ đệm. Giữ nguyên mã và nội dung dài khi mở lại kho.
- Kiểm tra công tắc khi bấm menu, trước khi bắt đầu dịch và khi trả kết quả. Bỏ tác vụ đang chờ nếu màn hình đã kết thúc. Thay đổi này không thu hồi yêu cầu đã gửi.

## Kiểm chứng

Sau sửa, 31/31 ca tập trung đạt. Toàn bộ 845 kiểm thử Gradle đạt, không bỏ qua. Biên dịch Android, AnimalSniffer API 26 và 31 lệnh Python của CI đều đạt. Cổng ghi công kiểm tra 506 tệp nguồn, 202 tệp có ghi nhận sửa đổi và 115 bản vá, không lỗi hoặc cảnh báo.

Gói thử kazexor-pr368-vault-safe.mpp có SHA-256 D6FB1784B5B625D8B68AFCFAE3AB37D05E094F00049FAC6CAD658C3D7A0E261C. Để quay lại hành vi trước thay đổi, xây dựng lại ce129f41. Không hạ phiên bản trên kho thật chưa sao lưu vì mã cũ có thể bỏ dấu trang khi đầy.

- PASS Morphe --validate với Zalo 26.12.02 (60/60 và 65/65), Locket 2.6.2 và 2.6.0 (48/48 và 50/50 mỗi bản). Tên bản vá khớp danh mục ở cả sáu cấu hình.
- PASS khởi động gói thử com.zing.zalo.clone trên Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Đã căn chỉnh, xác minh chữ ký v3 và SHA-256 90292E4B8E3C65904C23B738945F229FFA702ACCBE40499FB64EF17C919D61C9. Khởi động 1.178 ms, cùng tiến trình qua sáu lần đo trong 30 giây. Đã kiểm tra mã băm trên máy và gỡ gói thử.
- MANUAL_TEST_REQUIRED cho thao tác sau đăng nhập, dịch qua dịch vụ thật và khả năng hiển thị các chuỗi mới ngoài tiếng Việt và tiếng Anh. Chưa xác nhận trên điện thoại không root. Giữ #314 và #343 mở.
