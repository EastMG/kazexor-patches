# Locket Studio — bảo vệ ảnh nguồn khi một tài liệu có nhiều địa chỉ

Nền 6e578e20, dev.3. Khi lưu bản sao, Studio chỉ bỏ truy vấn và đoạn sau dấu thăng trước khi so sánh địa chỉ. Một tài liệu được chọn trực tiếp rồi chọn lại qua cây thư mục có thể mở luồng ghi vào chính ảnh nguồn. Đây là lỗi lưu cục bộ, chưa chứng minh liên hệ với thao tác gửi trong #278 hoặc #321.

Dùng mã tài liệu theo từng nhà cung cấp để so sánh, theo [DocumentsContract](https://developer.android.com/reference/android/provider/DocumentsContract.Document#COLUMN_DOCUMENT_ID). Giữ nguyên URI do Android trả về cho mọi lần đọc và ghi. Giữ cách so sánh cũ khi địa chỉ không phải dạng tài liệu. Không suy đoán hai nhà cung cấp khác nhau hay hai mã khác nhau cùng trỏ vào một tệp vật lý.

## Bằng chứng

- API 33, 35, 36 với ảnh PNG tự tạo 32 × 21 và luồng giả. Trước sửa cả ba đều mở luồng ghi một lần khi trả về tree/album/document/one cho document/one sau khi tạo lại màn hình. Sau sửa không mở luồng ở cả ba biến thể địa chỉ. Vẫn ghi được bản sao khác và giải mã JPEG đúng 32 × 21. Phân biệt nhà cung cấp, chữ hoa, chữ thường và mã hóa hai lần.
- Máy ảo Android 17 API 37 Google Play x86_64 ngoại tuyến. Dùng instrumentation gửi URI thử không có nhà cung cấp vào trình nhận kết quả chọn tệp của Studio, rồi chọn lại qua cây thư mục. Bản đề xuất 688 trước sửa không hiện cảnh báo. Sau sửa cả 684 và 688 đều yêu cầu chọn tệp khác. Phép thử APK này kiểm tra cảnh báo, không ghi ảnh thật. Đã xác minh chữ ký thử v3 và đối chiếu mã băm trước khi gỡ.
- PASS 905 kiểm thử Gradle, không bỏ qua, dựng Android, AnimalSniffer API 26 và 31 lệnh Python. Cổng ghi công kiểm tra 508 nguồn, không cảnh báo. PASS Morphe --validate khớp từng tên trên Zalo 26.12.02 (60 và 65), Locket 684 và 688 (48 và 50 mỗi bản).
- REAL_DEVICE_TEST_REQUIRED với nhà cung cấp tài liệu trên máy thật. Không có thiết bị vật lý trong danh sách ADB lúc kiểm tra. Chưa đăng nhập hoặc thử đăng ảnh.

## SHA-256 và quay lui

- kazexor-pr368-studio-doc.mpp — 85616E572E7A969270C8158E3DD39CAE5FCF7F5858A26C8CF5C5DFB2349C9CAA
- APK 684 — DC31BCD0930BF6F855770862C312DC463D3214A47FE4577C1A4AF687A52C6343
- APK 688 — DAC4EFA4AC3C7C3F025D75331F7FEEF7733CE5D40D318413075DC9BA7998274C

Nếu có hồi quy, dựng lại 6e578e20. Không thay đổi dữ liệu lưu lâu dài.
