# Locket · Giới hạn dữ liệu giữ lại khi nén thử JPEG

Nền bd93b622, liên quan #278 và #321. Khi người dùng chọn chất lượng cao hơn mức ứng dụng yêu cầu, mã cũ giữ cả ảnh JPEG để kiểm tra ngưỡng 900 KiB rồi mới bỏ kết quả vượt ngưỡng. Trên Robolectric API 35 với bộ nén Android, ảnh nhiễu 1.920 × 1.920 tạo từ Random(368) ở chất lượng 100 giữ tới 5.162.691 byte. Một trong 22 kiểm thử tập trung thất bại trước sửa.

## Thay đổi và giới hạn

Bộ đệm thử bỏ qua phần vượt 921.600 byte và tất cả phần tiếp theo, từ chối ghi kết quả thiếu. Khi quay lại chất lượng gốc, đặt lại bộ đệm và bỏ giới hạn. Ngưỡng chỉ áp dụng cho lượt thử tăng chất lượng khi gửi. Giữ cách xử lý ảnh cục bộ, xóa siêu dữ liệu và tệp gốc. Bộ nén vẫn chạy hết lượt thử. Số liệu dưới đây đo dữ liệu giữ trong bộ đệm, không đo tổng bộ nhớ tiến trình hoặc giới hạn phía máy chủ.

Kiểm thử thêm trường hợp vừa đủ, vượt một byte, ghi cả khối sau khi vượt, chống ghi ảnh thiếu và khôi phục chất lượng gốc. Đối chiếu từng byte với ảnh gốc được nén ở chất lượng 83, cả khi bật và tắt xóa siêu dữ liệu.

## Xác minh

Máy ảo riêng Android 17 API 37 Google Play x86_64 ngoại tuyến. APK theo lựa chọn khuyến nghị, căn chỉnh và xác minh chữ ký thử v3. Chương trình kiểm thử cùng khóa ký gọi trực tiếp bộ đệm và hàm nén gửi trong APK với ảnh tự tạo như trên. Kiểm tra mức chất lượng thực sự đổi từ 83 sang 100 trước khi đo.

| Locket | Dữ liệu lượt thử | JPEG ở mức 83 | Khớp đối chứng khi tắt và bật lọc |
| --- | --- | --- | --- |
| 2.6.0 (684) | 921.600 byte | 2.510.228 byte | Có |
| 2.6.2 (688) | 921.600 byte | 2.510.228 byte | Có |

- SHA-256 APK 684 là 0A6015B4693AA7005A9D479BCA0640AAB3623DB9A22AF3155F3645C45399AD2A. APK 688 là B07A58CB21BBAC1F465CDF7F1D649F5F3D8F9247F2C7A1EDC3776C460B07321B. Đã đối chiếu mã băm trước khi gỡ các gói thử trên máy ảo.
- PASS 849 kiểm thử Gradle, không bỏ qua, biên dịch Android, API 26 và 31 lệnh Python. Morphe --validate khớp tên từng bản vá với Zalo 26.12.02 (60 và 65), Locket 684 và 688 (48 và 50 mỗi bản).
- BLOCKED trên Xiaomi do đã có com.locket.Locket.x0r. Dừng trước khi cài, giữ nguyên gói hiện có. MANUAL_TEST_REQUIRED cho gửi qua tài khoản thử và phản hồi máy chủ. Chưa có APK 2.5.2 của báo cáo gốc. Chưa đủ bằng chứng quy lỗi đăng ảnh cho bộ nhớ.
- Gói thử kazexor-pr368-jpeg-budget.mpp có SHA-256 6B971EE41D4FEB10C0EDB69D175E39EA68FFD33476C050EE0BDC20CDECDE3424. Khi có hồi quy, tắt tăng chất lượng JPEG hoặc dựng lại bd93b622.
