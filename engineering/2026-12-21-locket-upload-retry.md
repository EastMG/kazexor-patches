# Locket – phục hồi JPEG đệm bị cắt khi thử lại

Nền f6d7dc8c, liên quan #278 và #321. Hai báo cáo dùng 2.5.2 (682). Chưa có bộ cài phiên bản này trong các đầu vào cục bộ. Không xác định được từ nhật ký rằng bộ đệm bị hỏng trên máy của người báo.

## Tái hiện và sửa

Trên 2.6.0 (684) và 2.6.2 (688), hàm chuẩn bị ảnh kiểm tra File.exists() rồi bỏ qua bước nén. Nếu tệp rỗng, bước đọc thất bại ở mỗi lần thử lại. Với tệp chỉ còn nửa đầu, hàm trả về kết quả dù ảnh chưa đủ dữ liệu. Bản sửa kiểm tra dấu bắt đầu và kết thúc JPEG trong tệp .jpg của bộ đệm gửi khi có tùy chọn chất lượng JPEG hoặc xóa siêu dữ liệu đang hoạt động. Nếu thiếu dấu, Locket tạo lại từ ảnh nguồn, đồng bộ rồi thay tệp bằng ATOMIC_MOVE theo quy trình sẵn có.

Chỉ thay lời gọi kiểm tra tệp vừa tạo từ thư mục và tên đệm trong hàm đã nhận diện. Không xóa tệp tại thời điểm kiểm tra. Giữ nguyên WebP và hành vi khi tạm dừng hoặc tắt cả hai tùy chọn. Cách kiểm tra này không phát hiện hỏng dữ liệu ở giữa nếu hai dấu vẫn nguyên vẹn.

## Kiểm thử ngoại tuyến

Máy ảo riêng Android 17 API 37 Google Play x86_64. Căn chỉnh và ký thử v3 hai bản khuyến nghị trước và sau sửa. Tạo JPEG 1200 × 1100, Random(368), chất lượng 95, bản ghi thư viện phiên bản 3. Gọi bộ đọc và hàm chuẩn bị ảnh thật của từng APK với kích thước 1020, chất lượng gốc 83, chọn 92 và bật lọc EXIF. Giữ bản chuẩn 779.565 byte, lần lượt cắt tệp đệm và thử lại cùng bản ghi.

| Tệp đệm | Trước sửa trên cả 684 và 688 | Sau sửa trên cả 684 và 688 |
| --- | --- | --- |
| 0 byte | Ném ngoại lệ, tệp vẫn rỗng | Khôi phục đúng từng byte |
| 389.782 byte | Trả kết quả với tệp thiếu | Khôi phục đúng từng byte |

Mỗi lần kiểm tra đều còn đúng một tệp trong thư mục đệm, mã băm ảnh nguồn không đổi. Đã đối chiếu mã băm trước khi gỡ các gói thử. Đã kiểm tra mã DEX của cả bốn bản Locket khuyến nghị và đầy đủ, mỗi hàm chuẩn bị ảnh có đúng một lời gọi kiểm tra tệp đệm mới.

## SHA-256

| Gói | SHA-256 |
| --- | --- |
| 684 trước | 24C819A172AC79DFF52FBFDBB940DCC9F2AB0DCF5D8A3D95BCC8A1BED368C4DC |
| 684 sau | 5AAA3922B2F555B6C7138AF32F921E86F41EC146C188A0155EFC9C1664B30958 |
| 688 trước | EB0FA79CFA9780E430A28C0DB45D85BEE723D37ECF950CCC5750595F04CFE8E5 |
| 688 sau | 4DB957CD3457E93A9A85C449357B37979A3BC7E4C095BC17F0A8718922FEC928 |
| kazexor-pr368-upload-failure.mpp | 911A685EE9221BFAE24CFE5C2DEDD78B5E7251EBAA67F8D43D24397C513E5C6E |

PASS 921 kiểm thử Gradle, không bỏ qua, biên dịch Android, API 26 và 31 lệnh Python. Kiểm tra ghi công nghiêm ngặt trên 508 nguồn và 115 bản vá không lỗi hay cảnh báo.

MANUAL_TEST_REQUIRED cho đăng ảnh trên tài khoản thử. REAL_DEVICE_TEST_REQUIRED trên điện thoại. Không đăng nhập hoặc gửi ảnh tới máy chủ. Giữ hai báo cáo mở. Khi cần quay lui, tắt hai tùy chọn JPEG hoặc dựng lại f6d7dc8c.

PASS Morphe CLI --validate khớp từng tên bản vá trên sáu cấu hình. Locket 684 và 688 mỗi bản đạt 48/48 và 50/50, Zalo 26.12.02 đạt 60/60 và 65/65.
