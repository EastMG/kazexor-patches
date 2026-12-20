# Locket — bảo toàn tệp đang xử lý và khôi phục bản nháp

Nền d5bcee43 của PR #368, dùng dev 9f80a5c4. Liên quan đường xử lý tệp cục bộ. Chưa đủ bằng chứng quy lỗi gửi ảnh của #278 hoặc #321 cho việc dọn bộ nhớ đệm.

## Tái hiện và thay đổi

- Trước sửa, cả ba ca LocketStorageTest thất bại. Dọn đệ quy làm mất capture.pending.jpg, kể cả khi không có bộ nhớ đệm Coil. Khi chỉ còn bản dự phòng sau gián đoạn thì nút mở bản nháp biến mất.
- Đối chiếu hai APK gốc 684 và 688, Coil dùng thư mục coil3_disk_cache, hai tệp đánh số cho mỗi mục và hậu tố .tmp khi đang ghi. Chỉ dọn cặp tệp thường .0 và .1 cùng khóa 64 ký tự hex viết thường ngay trong thư mục đó. Không duyệt thư mục con, không theo liên kết tượng trưng và không đụng nhật ký, tệp đang ghi có dấu .tmp hoặc tệp xuất ZIP. Chạy trên luồng riêng. Không xóa nơi khác khi không tìm thấy thư mục.
- Đổi tên hiển thị thành Locket Image Cache Cleanup, giữ mã lựa chọn nội bộ. Cấu hình chọn theo tên cũ cần đổi tên khi tái sử dụng. Đã bỏ hai ánh xạ sai về âm thanh và tự phát video. Bản vá không điều khiển Wi-Fi hoặc phát video.
- Đọc qua AtomicFile để khôi phục trước khi giải mã. Tuần tự hóa đọc, ghi và xóa trong ứng dụng. Khi bị gián đoạn trước khi hoàn tất, hủy lượt ghi. Không cập nhật giao diện sau khi đóng màn hình.

## Kiểm chứng

- Robolectric API 35 khôi phục JPEG 32 × 21 từ bản dự phòng, xác nhận ảnh có thể chỉnh sửa. Kiểm thử dọn tệp giữ ảnh đang chờ, tệp ZIP tạm, nhật ký, cặp đang sửa và thư mục con. Lần dọn thứ hai trả về 0 byte.
- 805 kiểm thử Gradle đạt, không lỗi hoặc bỏ qua. Dựng Android, kiểm tra API 26 và 31 lệnh Python đạt. Kiểm tra ghi công đạt 504 tệp, 202 dòng ghi công sửa đổi. Đối chiếu danh mục 115 bản vá và 221 mục nghiên cứu không có cảnh báo.
- Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng root. Bản nhân bản .x0r ký thử v3 và kiểm tra căn chỉnh đạt. Mở cài đặt 1.004 ms, chọn thao tác dọn ảnh và xác nhận trang cài đặt vẫn phản hồi. Không thao tác trên ứng dụng chính. Đối chiếu SHA-256 trước khi gỡ bản thử. Chưa đo dung lượng sau khi tải ảnh bằng tài khoản thật.
- SHA-256 gói thử riêng 1.160.0-dev.1 là 72602745A8022F942A85A5E0B03D4826EE07CA59AFA0C3434FA1A58BE79B7E48. Nếu có hồi quy, hoàn tác thay đổi này rồi dựng lại từ d5bcee43. Không sửa nhãn phát hành.
- Morphe --validate đạt sáu cấu hình, khớp từng tên trong danh mục sau đổi tên. Zalo 26.12.02 đạt 60/65 và hai bản Locket 2.6.0, 2.6.2 đạt 48/50 mỗi bản theo bộ đề xuất/đầy đủ.
