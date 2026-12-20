# Zalo 26.12.02 • Kiểm tra menu hội thoại gốc cho #343

Đã thử dbab53ba trên máy ảo Google Play Android 17 API 37 x86_64, chế độ máy bay, Wi-Fi tắt, không đăng nhập và không dùng quyền root. Dùng dữ liệu giả lập trong lớp Conversation của Zalo. Gói đầu vào có SHA-256 6BAE059559930448A72307116176AEE27A4778DC6363EDA55B1392EBBF1D9A75. Gói Morphe có SHA-256 DBC7AB9C1CDF47253314BE7741C66A530A86967E5126D711E4CFA412F5D369EA.

## Cách kiểm tra

1. Chạy Morphe --validate trên hai cấu hình. Căn chỉnh và ký từng APK bằng khóa thử, xác minh chữ ký v3. Chạy kiểm thử trong tiến trình ZaloLauncherActivity.
2. Tạo Conversation bằng hàm dựng nhận một chuỗi mã giả. Bọc bằng lớp dòng hội thoại mà TabMsgContextMenuView xử lý. Kiểm tra extractConvId trả đúng mã thử.
3. Dùng đối tượng thay thế cho giao diện cung cấp cửa sổ, trả về Activity đang mở khi Zalo gọi getContext. Khi thiếu đối tượng này, chính hàm dựng danh sách gốc lỗi lúc đọc chuỗi. Đây là hạn chế của môi trường thử.
4. Đếm danh sách gốc, kiểm tra riêng 13 mục bổ sung có kiểu gốc và mã khác 0. Sau đó gọi độc lập hàm dựng popover của ứng dụng với dòng trên, đọc danh sách mà bộ hiển thị nhận được. Kiểm tra hai biểu tượng tin nhắn với tên gói đang chạy.

| Cấu hình | Morphe | Mục gốc | Mục trong bộ hiển thị | SHA-256 APK thử |
| --- | --- | --- | --- | --- |
| Đề xuất | 60/60 | 8 | 21 | 92D5EE99535EA5D9A49644665F14C5A4B939B1AFBE64FEEA07AE85E8E8081F0F |
| Đầy đủ, nhân bản | 65/65 | 8 | 21 | 9150FCE4CC1AE6304FE6BE02BD086F7C0AFD4F6574C0AFBA2DFEAF6E6F67A29F |

PASS cho hai cấu hình. Cả hai đều dựng được popover và tìm đúng tài nguyên màu của hai biểu tượng. Bản nhân bản cần tra màu theo tên gói nhân bản như mã hiện tại. Đã đối chiếu SHA-256 trước khi gỡ gói thử.

REAL_DEVICE_TEST_REQUIRED cho thao tác nhấn giữ trong phiên đăng nhập trên MagicOS. Chưa xác nhận vùng chạm, độ tương phản, kết quả dịch trực tuyến hay lưu dấu sau khi khởi động lại. Giữ #343 và #314 mở. Mốc này chỉ thêm bằng chứng, mã ứng dụng giữ nguyên ở dbab53ba.
