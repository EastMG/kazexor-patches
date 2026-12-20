# Zalo – giữ đường trả kết quả cấp quyền Drive

Nền b1035733, liên quan #243. Luồng dự phòng mở màn hình cấp quyền bằng startActivityForResult với mã 1003. Trước sửa, bản sao Intent đã được kiểm tra đích nhưng vẫn mang các cờ mở tác vụ khác hoặc chuyển kết quả. Kiểm thử hồi quy trên Robolectric API 34 nhận 436830208 thay vì 65536.

Chỉ ở bước mở để nhận kết quả trên màn hình hiện tại, loại NEW_TASK, MULTIPLE_TASK, NEW_DOCUMENT, FORWARD_RESULT và CLEAR_TASK khỏi bản sao. Giữ nguyên dữ liệu bổ sung, đích đã xác minh và cờ NO_ANIMATION. Không thay đổi Intent đầu vào, trình chọn tài khoản, cơ chế thông báo hoặc quyền của nhà cung cấp.

## Kiểm chứng

Máy ảo riêng Android 17 API 37 Google Play x86_64 ngoại tuyến. Hai Activity cục bộ thử mã yêu cầu 1003. Màn hình con gọi setResult(RESULT_OK) kèm số 42 rồi đóng.

| Cờ thử | Quan sát |
| --- | --- |
| 436830208 gồm năm cờ xung đột và NO_ANIMATION | AndroidRuntimeException |
| 268500992 gồm NEW_TASK và NO_ANIMATION | RESULT_CANCELED, thiếu dữ liệu |
| 65536 chỉ còn NO_ANIMATION | RESULT_OK, đúng mã 1003 và dữ liệu 42 |

Chương trình kiểm thử cùng khóa ký gọi hàm chuẩn bị Intent trong từng APK Zalo 26.12.02. Cả bản đề xuất và đầy đủ trả 65536, giữ dữ liệu 42, giữ cờ gốc 436830208 trên đầu vào và từ chối đích ngoài danh sách. Dùng cờ đầu ra từng bản để chạy lại hai Activity cục bộ, cả hai nhận RESULT_OK kèm đúng dữ liệu. Không mở OAuth thật hoặc truy cập tài khoản. Đã đối chiếu mã băm và gỡ gói thử.

- PASS 13 ca DriveAccountResultTest trên API 34 và 35, tổng 922 kiểm thử Gradle không bỏ qua. Dựng Android, AnimalSniffer API 26 và 31 lệnh Python đạt. Kiểm tra ghi công nghiêm ngặt trên 508 nguồn và 115 bản vá không lỗi hay cảnh báo.
- PASS Morphe CLI --validate khớp từng tên trên cả sáu cấu hình. Zalo 60/60 và 65/65, Locket 684 và 688 mỗi bản 48/48 và 50/50.
- SHA-256 gói kazexor-pr368-drive-result.mpp là DF3463AA085B8DE7B8EA394CBF6CE7FE164F0B11D97328F255C76BA12216FEB0.
- SHA-256 APK đề xuất là 4C65A6A3440E66DAF8EB1360FA27B68C791494190C025A127DF33727A7305BA3 và APK đầy đủ là AB93215CD3AF700846525E696D02B2D800773DDB1C3699C63410FDF6FB490CF3.
- REAL_DEVICE_TEST_REQUIRED trên HONOR WKL-AN20 với hai tài khoản thử và Zalo 26.12.01. Nhật ký chỉ cho thấy NetworkError, không chứng minh cờ xung đột đã xuất hiện trên máy người báo. Chưa xác minh tải ảnh lên Drive. Giữ #243 mở. Khi cần quay lui, dựng lại b1035733.
