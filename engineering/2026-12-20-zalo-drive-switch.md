# Zalo · Đổi tài khoản và mở lại yêu cầu cấp quyền Drive

Nền 6c467ddd của PR #368. Liên quan #243. Báo cáo gốc trên HONOR WKL-AN20 Android 17 với hai tài khoản microG ghi NetworkError khi xin quyền Drive. Ba lỗi dưới đây tái hiện độc lập và chưa giải thích toàn bộ lỗi mạng của báo cáo.

## Các lỗi tái hiện trước sửa

- Hủy lần cấp quyền đã xếp hàng rồi yêu cầu lần thứ hai ngay. Lần đầu bị hủy nhưng mốc chống mở trùng 10 giây làm mất cả lần sau. Sau sửa chỉ một yêu cầu thứ hai được mở, dù nhận hai tín hiệu giống nhau. Mỗi lượt chọn dùng đồng hồ đơn điệu riêng.
- Trả số nguyên vào trường tên tài khoản. Trước sửa Android đọc thành null rồi dùng nhầm tài khoản ghi nhớ. Sau sửa trả Intent rỗng cho ứng dụng tự kiểm tra. Kết quả thực sự thiếu trường vẫn có thể dùng lựa chọn đã ghi nhớ trong thời hạn.
- Bắt đầu lại cài đặt trong khi có hai thông báo khôi phục. Trước sửa thông báo cũ vẫn còn. Sau sửa chỉ gỡ hai thông báo của tính năng Drive, giữ thông báo đối chứng.

Đồng bộ thao tác đổi lượt với việc ghi và xóa tài khoản chờ. Phản hồi cũ không được ghi đè hoặc kết thúc lượt chọn mới. Kiểm tra lại lượt trước khi hiện lời nhắc mạng và thông báo đang chờ. Không thêm quyền và không ghi tên tài khoản vào nhật ký.

## Kiểm thử

- PASS 12 ca DriveAccountResultTest trên Robolectric API 35. Tổng cộng 827 ca Gradle, không lỗi hay bỏ qua. Dựng Android, kiểm tra API 26 và 31 lệnh Python đạt. Kiểm tra ghi công 505 nguồn, 202 ghi công, không cảnh báo.
- PASS Morphe --validate cho Zalo 26.12.02 (60 và 65), Locket 2.6.0 và 2.6.2 (48 và 50 mỗi bản). Đối chiếu từng tên. DEX Zalo đầy đủ giữ đường chuẩn hóa kết quả, gọi lớp cha, kiểm tra gốc rồi mới lên lịch làm mới.
- Gói kazexor-pr368-drive-switch.mpp có SHA-256 FD9F4216F804521C15F6487FF11F8D36E03BFBB10CA6E0FA83B21F06F47FA727.
- PASS khởi động bản thử com.zing.zalo.clone căn chỉnh và xác minh chữ ký v3, SHA-256 19CB4B36B3494EF358B5C1B744C73B43DD891622EB34015E99E0BEA39D2BDEA9. Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Khởi động 1314 ms, cùng tiến trình qua sáu lần đo trong 30 giây. Đã đối chiếu mã băm và gỡ bản thử.
- PASS trên máy ảo riêng Android 17 API 37 Google Play x86_64 bản user. Dùng ứng dụng kiểm thử cùng khóa ký gọi trực tiếp mã của bản nhân bản Zalo ở trên với dữ liệu tự tạo. Xác nhận chặn yêu cầu trùng, hủy và chọn lại ngay, bỏ thao tác ghi hoặc kết thúc của lượt cũ, loại dữ liệu sai kiểu. Không khởi chạy màn hình OAuth thật. Kiểm tra riêng khởi động 4465 ms, tiến trình ổn định ở sáu lần đo trong 30 giây. Đối chiếu mã băm rồi gỡ cả hai gói thử.
- REAL_DEVICE_TEST_REQUIRED trên HONOR MagicOS với tài khoản thử được phép. Chưa xác nhận hết NetworkError, chưa thử tải ảnh lên Drive và chưa có đầu vào Zalo 26.12.01. Giữ #243 mở. Có thể hoàn tác commit chứa mốc này rồi dựng lại từ 6c467ddd.
