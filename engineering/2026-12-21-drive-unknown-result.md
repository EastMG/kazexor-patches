# Drive — kết quả không đọc được sau khi thử lại

Nền `d0892a35`, liên quan #243. Khi lần đầu trả trạng thái 1 và lần thử lại không có trường trạng thái duy nhất, `intField` trả -1. Vòng lặp cũ dùng giá trị đó để tạo yêu cầu thứ ba với cờ buộc làm mới. Lần đầu gặp trạng thái âm vốn không thử lại. Áp dụng cùng nguyên tắc cho kết quả trong vòng lặp, trả nguyên đối tượng và tránh gửi yêu cầu hay thông báo lỗi xác thực dựa trên dữ liệu không xác định.

`unreadableRetryResultDoesNotTriggerForcedRefresh` thất bại trước sửa do nhận kết quả lần thứ ba. Sau sửa nhận đúng đối tượng thứ hai và số lần gọi bằng hai. `DriveAccountResultTest` đạt 17/17, không bỏ qua, trong môi trường Gradle riêng mô tả tại [mốc thử lại Drive](2026-12-21-drive-transport-retry.md). Cổng ghi công nghiêm ngặt đạt 508 nguồn, không cảnh báo. Xem kiểm tra toàn kho và mã băm gói mới trong PR #368. Gói `a606b37c` chưa chứa sửa đổi này.

Dữ liệu kiểm thử là giả lập. Chưa ghi nhận trạng thái âm trên thiết bị báo lỗi. `REAL_DEVICE_TEST_REQUIRED` cho tải ảnh trên HONOR Android 17. Có thể quay lui bằng cách dựng lại `d0892a35` mà không chuyển đổi dữ liệu.
