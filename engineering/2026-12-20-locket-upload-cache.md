# Locket — bộ nhớ đệm và dung lượng JPEG khi gửi

Liên quan #278 và #321. Hai báo cáo dùng bản cũ. Chưa xác nhận đường gửi từ album hoặc kết quả máy chủ trên tài khoản thật. Không đóng báo cáo.

## Bằng chứng và phạm vi

- Trên Locket 2.6.0 (684) và 2.6.2 (688), ứng dụng tính khóa từ phiên bản, định dạng, kích thước và chất lượng gốc trước khi tìm tệp. Bản vá cũ chỉ thay chất lượng ở bước nén sau đó. Vì vậy ảnh đã lưu có thể được dùng lại sau khi đổi chất lượng hoặc cách xóa EXIF.
- Nhận diện hàm nén qua tiền tố v2, tệp tạm, thao tác nén và đồng bộ tệp. Khóa mới phân biệt mức chất lượng đang bật và trạng thái xóa EXIF. Tạm dừng hoặc tắt cả hai trả lại tiền tố gốc. Không xóa dữ liệu của ứng dụng.
- Chất lượng tùy chỉnh mặc định tắt khi cài mới. Morphe vẫn chọn bản vá trong bộ đề xuất. Giữ lựa chọn đã lưu của người dùng.
- Thử bằng bộ nén Android qua Robolectric API 35 với ảnh nhiễu 1020 × 1020, hạt giống 368. Trước sửa, mức 100 cho 1.469.108 byte so với 714.817 byte ở mức 83. Sau sửa, kết quả khớp từng byte với mức gốc và giải mã được.
- Chỉ khi tăng chất lượng ảnh JPEG gửi và vượt 900 KiB, nén lại một lần trong bộ nhớ ở mức gốc trước khi ghi. Đây là ngưỡng dự phòng cục bộ, chưa xác nhận giới hạn máy chủ. Ảnh gốc vẫn có thể vượt ngưỡng. Không giảm kích thước ảnh. Giữ nguyên PNG, WebP và đường nén cục bộ. Lỗi ghi không được thử lại trên cùng luồng.

## Kiểm chứng

- Đạt 790 kiểm thử Gradle, kiểm tra API 26 và 31 lệnh Python trong quy trình tích hợp. Bốn kiểm thử mới gồm ảnh nhiều chi tiết, ảnh nhỏ và định dạng khác, lỗi ghi, thay đổi khóa và tạm dừng.
- Morphe 2.7.0 trên 2.6.2 khi chỉ chọn JPEG, chỉ chọn EXIF hoặc chọn cả hai với gói chẩn đoán đều có đúng một lần gọi tạo tiền tố và một lần gọi nén ảnh gửi trong cùng hàm.
- Gói thử cục bộ dev.7 có SHA-256 BEA81B827AF394AEB5A1B7751B9CE2BC699F7284EAD1123FEB0C2149693DB316. Chưa phát hành.
- Morphe --validate đạt trên Zalo 60/65 và cả hai bản Locket 48/50 theo bộ đề xuất/đầy đủ. Đối chiếu từng tên bản vá. Cả bốn APK Locket đều gọi đúng một lần mỗi hàm mới trong cùng phương thức.
- Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Gói chẩn đoán .x0r ký thử v3, kiểm tra căn chỉnh và chữ ký đạt. Khởi động 652 ms, giữ tiến trình qua sáu lần đo trong 30 giây và gỡ sau đối chiếu SHA-256. Chưa thử trên máy nguyên bản không root.
