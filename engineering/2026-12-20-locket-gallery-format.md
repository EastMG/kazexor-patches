# Locket · Bộ nhớ đệm khi chuẩn bị ảnh từ thư viện

Kiểm tra #278 và #321 trên nền 8af43f5f. Hai báo cáo gốc dùng Locket 2.5.2. Bộ cài có sẵn cho đợt này là 2.6.2 (688) và 2.6.0 (684).

## Lỗi đã đo được

Hàm chọn khóa thay tiền tố theo hai tùy chọn JPEG trước khi biết định dạng. Bộ nén thực tế chỉ đổi chất lượng hoặc xóa siêu dữ liệu với JPEG. Trên 688, cùng một ảnh WebP tạo thêm hai tệp khi đổi tùy chọn JPEG. Với dung lượng trống thấp, việc tạo thêm tệp làm tăng nhu cầu lưu trữ. Chưa chứng minh đây là nguyên nhân của hai báo cáo.

Bản sửa lấy trực tiếp định dạng từ tham số mà ứng dụng ghép vào khóa. Kiểm tra chữ ký hàm, thứ tự lệnh và thanh ghi của bộ tạo chuỗi trước khi chèn. Giữ tiền tố gốc cho WebP và định dạng chưa nhận diện. JPEG tiếp tục tách riêng theo chất lượng và trạng thái xóa siêu dữ liệu. Không xóa dữ liệu của ứng dụng.

## Cách kiểm tra

Máy ảo riêng Android 15 API 35 Google Play x86_64, bản user, không dùng quyền root. Cài APK gốc đã vá theo 48 lựa chọn khuyến nghị, giữ tên gói com.locket.Locket, căn chỉnh và xác minh chữ ký thử v3. Ứng dụng kiểm thử cùng khóa ký tạo ảnh nhiễu 1200 × 1100 với hạt giống 368, nén JPEG 95, tạo bản ghi thư viện cục bộ phiên bản 3 với hai UUID riêng, kích thước và mã băm tính bởi ứng dụng. Dùng bộ đọc bản ghi và bộ xử lý ảnh thực trong APK. Không đăng nhập, không gọi thao tác đăng ảnh.

Đặt kích thước 1020 và chất lượng gốc 83. Với mỗi định dạng, chạy lần lượt cả hai tùy chọn tắt, chỉ xóa EXIF, xóa EXIF và chất lượng 92, rồi tắt cả hai. Kiểm tra số tệp tích lũy sau mỗi lượt, không còn tệp .pending, mọi ảnh đều giải mã được ở 1020 × 1020.

| Bản | WebP | JPEG |
| --- | --- | --- |
| 688 trước sửa | 1, 2, 3, 3 | 1, 2, 3, 3 |
| 688 sau sửa | 1, 1, 1, 1 | 1, 2, 3, 3 |
| 684 sau sửa | 1, 1, 1, 1 | 1, 2, 3, 3 |

- SHA-256 của APK 684 sau sửa là 9D80A58914FDC6D86AFA8F800D6812723D6439315813FEA94C9C9A6D248F1FB0.
- SHA-256 của APK 688 trước sửa là 9EC03E92DF18899FBFF9DF87D2FE590A16BD711B8BB9F164B6C020D331F5B478, sau sửa là 0BBE7EDC85762531471324139BBDC2A87DB0BE8A4B446EAF5E4211D38C20E94E.
- SHA-256 của kazexor-pr368-gallery.mpp là 1CE0BCDF09A0212BE40537F38F8F612C84178F33CA41F4FC8D756C63F1295531.
- PASS 823 kiểm thử Gradle, không bỏ qua, kiểm tra API 26, 31 lệnh Python, kiểm tra ghi công 505 nguồn không cảnh báo.
- PASS Morphe --validate với Zalo 26.12.02 (60 và 65), Locket 2.6.0 và 2.6.2 (48 và 50 mỗi bản). Tập tên khớp danh mục ở cả sáu cấu hình. Đã đối chiếu mã băm trước khi gỡ các APK thử.
- MANUAL_TEST_REQUIRED cho bước gửi và phản hồi máy chủ trên tài khoản thử. REAL_DEVICE_TEST_REQUIRED với thiết bị nguyên bản. Để quay lui, hoàn tác commit chứa mốc này rồi dựng lại từ 8af43f5f.
