# Locket – đếm ngược bằng phím âm lượng khi giao diện bận

Nền e3813813, rà soát #348. Báo cáo không nêu cụ thể phím âm lượng. Đây là lỗi tái hiện độc lập trên đúng bản 684, chưa chứng minh nguyên nhân của toàn bộ phản ánh. Không thay đổi quyền tài khoản hoặc hành vi chụp ảnh.

Trước sửa, bộ đếm giảm một đơn vị mỗi lần Android chạy tác vụ. Khi giao diện bận, thời gian chậm cộng dồn. Hiện bộ đếm lấy mốc kết thúc theo SystemClock.uptimeMillis, dùng cùng đồng hồ với Handler, bỏ qua giây đã trôi qua và hẹn lại theo mốc ban đầu. Giữ cách xử lý phím nhấn lặp và nhả phím. Chuyển ACTION_MULTIPLE cho ứng dụng xử lý vì bộ đếm không dùng sự kiện này.

## Thử nghiệm Android 17

Máy ảo Google Play API 37 x86_64 ngoại tuyến, gói com.locket.Locket đề xuất ký thử v3. Bật công tắc đếm ngược, gọi dispatchKeyEvent trên com.locket.app.MainActivity với lần nhấn đầu, sự kiện lặp và nhả cho từng phím. Chỉ chương trình kiểm thử chặn giao diện 2.200 ms sau khi bắt đầu. Mỗi lần đều bắt đầu ở 3. Bảng ghi hai thời điểm quan sát, không suy ra thời điểm biến mất chính xác.

| Bản | Phím | Lần đo thứ nhất | Lần đo thứ hai |
| --- | --- | --- | --- |
| 684 trước sửa | Tăng | 2.331 ms, số 2 | 3.261 ms, số 1 |
| 684 trước sửa | Giảm | 2.325 ms, số 2 | 3.231 ms, số 2 |
| 684 sau sửa | Tăng | 2.419 ms, số 1 | 3.322 ms, đã ẩn |
| 684 sau sửa | Giảm | 2.316 ms, số 1 | 3.219 ms, đã ẩn |
| 688 sau sửa | Tăng | 2.344 ms, số 1 | 3.248 ms, đã ẩn |
| 688 sau sửa | Giảm | 2.309 ms, số 1 | 3.210 ms, đã ẩn |

## Đối chiếu SHA-256

- 684 trước sửa 5AAA3922B2F555B6C7138AF32F921E86F41EC146C188A0155EFC9C1664B30958
- 684 sau sửa 3F1AA0988F24EAB32BE1B9B194A2F8E38000CF296EB2957529CBFF3ED4D873AC
- 688 sau sửa 1C9C1360644794E868C27FBAAC9D792AD26071DAEA490ECB82D44D843DF7336E
- kazexor-pr368-volume-repeat.mpp A8302F3FFB5EE4C0EF181285D8C023C89C54896BDF05089A9366BF56325C4CB8

Đã đối chiếu mã băm trước khi gỡ các gói thử. Ba ca mới thất bại trước sửa. PASS 53 ca LocketWindowPreferencesTest, 928 ca Gradle toàn kho không bỏ qua, dựng Android, AnimalSniffer API 26, 31 lệnh Python và kiểm tra ghi công nghiêm ngặt trên 508 nguồn, 115 bản vá. PASS Morphe --validate khớp từng tên với Locket 684 và 688 mỗi bản 48/48 và 50/50, Zalo 26.12.02 đạt 60/60 và 65/65.

REAL_DEVICE_TEST_REQUIRED trên realme RMX5555 Android 16. Giữ #348 mở. Khi cần quay lui, tắt công tắc đếm ngược hoặc dựng lại e3813813.
