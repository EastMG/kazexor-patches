# Locket • Kiểm tra phần đầu JPEG trước khi dùng lại ảnh đệm

Nền 29ecfa69. Tiếp nối kiểm tra thử lại ảnh trong #278 và #321. Hai báo cáo dùng 2.5.2 (682), chưa có bộ cài này để đối chiếu. Chưa xác định tệp hỏng là nguyên nhân trên máy người báo.

## Tái hiện và sửa

Tạo JPEG rồi giữ nguyên hai dấu đầu và cuối, thay phần giữa bằng byte 0, giữ nguyên kích thước tệp. Android không giải mã được ảnh nhưng hàm kiểm tra đệm trước đây trả về đúng. Ba ca hồi quy thất bại trước sửa và đạt sau sửa trên Robolectric API 33, 35, 36.

Khi có tùy chọn chất lượng JPEG hoặc xóa EXIF đang hoạt động, đọc kích thước và loại ảnh bằng BitmapFactory với inJustDecodeBounds trên cùng tệp đã mở. Nếu không đọc được phần đầu JPEG, trả về trượt bộ đệm để ứng dụng tạo lại từ nguồn. Không cấp phát mảng điểm ảnh, không xóa hoặc sửa tệp khi kiểm tra. Không kiểm tra toàn bộ dữ liệu nén phía sau phần đầu.

## Thử trên ứng dụng

Máy ảo Google Play Android 17 API 37 x86_64, ngoại tuyến, không đăng nhập. Dùng hai bản đề xuất ký thử v3 trước và sau sửa. Tạo ảnh 1200 × 1100 bằng Random(368), JPEG 95. Dùng bộ đọc bản ghi thư viện phiên bản 3 và hàm chuẩn bị ảnh của từng APK với kích thước 1020, chất lượng gốc 83, chọn 92 và bật lọc EXIF. So sánh từng byte sau khi chạy lại với bản chuẩn 779.565 byte.

| Trạng thái tệp | Trước sửa 684 và 688 | Sau sửa 684 và 688 |
| --- | --- | --- |
| Rỗng hoặc còn 389.782 byte | Khôi phục đúng | Khôi phục đúng |
| Chỉ giữ hai dấu JPEG, độ dài không đổi | Trả kết quả nhưng giữ tệp hỏng | Khôi phục đúng |

Mã băm ảnh nguồn không đổi, mỗi thư mục đệm còn đúng một tệp. SHA-256 APK sau sửa của 684 là 3972DAB99C6C76CD0259832212E6821027ACBE694B09698971E44BBE82C63373 và 688 là 952570015E84FFFB20C2F50EC1AE9126C9B069478DB17311E46B7D04E237DA5C. Đã đối chiếu mã băm trước khi gỡ từng gói. REAL_DEVICE_TEST_REQUIRED cho việc gửi và nhận sau đăng nhập.

Đạt 937 kiểm thử Gradle, không bỏ qua, dựng Android, AnimalSniffer API 26 và 31 lệnh Python. Ghi công đạt 508 nguồn không cảnh báo. Morphe --validate khớp từng tên trên Zalo 26.12.02 (60 và 65), Locket 684 và 688 (48 và 50 mỗi bản). Gói kazexor-pr368-jpeg-header.mpp có SHA-256 B366F68373D45FEF0E67B559AF2D5A6F88B17232AC43719A1AF274C2F80CE98A. Nếu có hồi quy, dựng lại 29ecfa69.
