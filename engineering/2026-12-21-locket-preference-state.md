# Locket · Đồng bộ lựa chọn trong ứng dụng

Nền 323ed9dc. Liên quan #348 và phần chẩn đoán trạng thái công tắc trong #329. Báo cáo #348 ghi paused=false. Không coi trạng thái tạm dừng hoặc lỗi đọc đồng thời là nguyên nhân đã xác nhận trên máy người báo cáo.

## Bằng chứng trước sửa

Ba trong 50 kiểm thử tập trung thất bại.

- Giữ kết quả đọc cũ, ghi thay đổi mới rồi trả kết quả cũ. Android có giá trị mới nhưng bộ nhớ đệm riêng trả lại trạng thái tắt cho công tắc JPEG.
- Thay đổi trực tiếp trong SharedPreferences sau khi đọc. Khi tạm dừng, bộ nén vẫn lấy mức 91 thay vì mức gốc 83.
- Màn hình báo 0 tính năng hoạt động nhưng mục đã chọn vẫn ghi ON khi tất cả bản vá đang tạm dừng.

## Thay đổi

Sau khởi tạo, đọc và ghi trực tiếp qua SharedPreferences. Chỉ giữ các chỉnh sửa trước khởi tạo trong bộ nhớ, áp dụng cùng một lượt khi mở được kho. Không đưa giá trị mặc định từ những lần đọc sớm vào kho. Khi người dùng tạm dừng, hiện nhãn tạm dừng trên các mục đã bật, giữ nhãn tắt cho các mục còn lại và đổi hành động thành tiếp tục. Giữ nguyên lựa chọn và phạm vi các bản vá được cài.

Bốn ca mới chạy ở Robolectric API 33, 35, 36. Kiểm tra công tắc, số, chuỗi, giữ chỉnh sửa trước khởi tạo và nhãn khi tạm dừng. Đối chiếu trực tiếp giá trị đã ghi cho 36 công tắc có đường xử lý. Việc giữ lựa chọn không chứng minh mọi chức năng sau đăng nhập hoạt động.

## Kiểm tra APK

Máy ảo Android 17 API 37 Google Play x86_64 ngoại tuyến. Chạy chương trình kiểm thử cùng khóa ký trên bản khuyến nghị. Lần đo đầu quá sớm trả mức gốc 83 trước khi ứng dụng khởi tạo. Chạy lại sau khi xác nhận kho đã mở và có 48 bản vá, dùng cùng kịch bản trên cả hai bản APK. Đọc kết quả từ hàm chọn chất lượng JPEG trong APK, không đăng ảnh.

| Thao tác | Locket 2.6.0 (684) | Locket 2.6.2 (688) |
| --- | --- | --- |
| Bật JPEG ở mức 91 | 91 | 91 |
| Ghi mức 98 và tạm dừng trong kho Android | 83 | 83 |
| Bỏ tạm dừng | 98 | 98 |
| Bấm tạm dừng trên màn hình cài đặt | PAUSED, 83 | PAUSED, 83 |
| Bấm tiếp tục | ON, 98 | ON, 98 |
| Bấm tắt JPEG | OFF, 83 | OFF, 83 |

Xác nhận giá trị tắt được ghi vào kho Android. APK căn chỉnh và ký thử v3, SHA-256 của 684 là 9A8A013D26A4E2D819D01E6AEF22F599DEA9F7CDDEC1B1CAE934971116AE2339 và 688 là 8CF0EF86AA73747BA5CDBC1AFA9CC4ED5108EB1EC67D6F113D3FA372EDD89E35. Đã đối chiếu mã băm trước khi gỡ các gói thử. BLOCKED trên Xiaomi do có sẵn com.locket.Locket.x0r, không cài đè. REAL_DEVICE_TEST_REQUIRED trên realme Android 16 và Xiaomi Android 13. Giữ báo cáo mở.

Đạt 877 kiểm thử Gradle, không bỏ qua, dựng Android, API 26 và 31 lệnh Python. Cổng ghi công kiểm tra 507 nguồn không cảnh báo. Chạy lại Morphe --validate trực tiếp trên gói kazexor-pr368-locket-prefs.mpp SHA-256 981EDE37FDF1A418E8D89286CEC64121F4E153398EE2A123966508E4C65A7FAD. Khớp từng tên với Zalo 26.12.02 (60 và 65), Locket 684 và 688 (48 và 50 mỗi bản). Nếu có hồi quy, dựng lại 323ed9dc. Không đổi tên kho hoặc khóa cài đặt.
