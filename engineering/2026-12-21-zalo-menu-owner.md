# Zalo · Chọn đúng cửa sổ khi mở menu tin nhắn và hội thoại

Nền cf4c1469, liên quan #314 và #343. Trước sửa 4/31 kiểm thử tập trung thất bại. Hai bộ xử lý cùng lấy Activity đang kết thúc, bỏ qua cửa sổ nằm trong ContextWrapper hoặc lấy trường tĩnh dùng chung. Nay ưu tiên getContext của menu, mở các lớp ContextWrapper, bỏ qua Activity đang đóng hoặc đã hủy và chỉ dò trường của chính đối tượng. Chỉ dùng theo dõi Activity toàn ứng dụng khi không tìm được cửa sổ trong menu.

Sáu kiểm thử mới gồm hai menu có màn hình cũ đang đóng, màn hình đang đóng nằm trong lớp bọc, hai màn hình cùng sống, lớp bọc lồng nhau và trường tĩnh. Không thay đổi hành vi đóng menu gốc hay cài đặt tài khoản.

## Thử trên APK

Android 17 API 37 Google Play x86_64, máy ảo riêng bật chế độ máy bay và tắt Wi-Fi. Zalo 26.12.02 theo cấu hình khuyến nghị, căn chỉnh và xác minh chữ ký thử v3, SHA-256 267FF334F79CA11932C09A2B268097FA626E9A5AECD776DB66FBFC869118ED1F. Dùng chương trình kiểm thử cùng khóa ký trên ZaloLauncherActivity với tin nhắn và mã hội thoại tự tạo.

- Cả hai bộ xử lý lấy đúng Activity qua hai lớp ContextWrapper, kể cả khi có trường Activity tĩnh khác và hàm P5 trả Application.
- Gọi appendAll với tin nhắn thử tạo hai mục đúng mã Dịch và Đánh dấu. Kiểm tra trường tài nguyên trong đối tượng gốc xác nhận hai biểu tượng quả địa cầu và ngôi sao, cùng tham chiếu màu ứng dụng. Cả hai mã được handleClick tiếp nhận. Tìm và bấm Đóng trên hộp thoại dịch. Chưa đăng nhập nên chưa xác nhận ghi dấu vào kho tài khoản.
- Dùng TabMsgContextMenuView cụ thể của thẻ Tin nhắn. Tạo thử một mục và đọc lại đúng mã. Với dòng hội thoại giả lập, appendAll thêm 13 mục, cả 13 có đúng kiểu gốc và mã khác 0. Đã kiểm tra mã băm rồi gỡ ứng dụng cùng gói kiểm thử.
- Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Bản đầy đủ com.zing.zalo.clone căn chỉnh, xác minh chữ ký v3, SHA-256 1A7D8AA20BE90C435E712B02B21D5D8EF8DE5E97F77E73013990B2640744ADA2. Khởi động 1.248 ms, giữ tiến trình qua sáu mẫu trong 30 giây. Đối chiếu mã băm và gỡ gói thử.

MANUAL_TEST_REQUIRED cho thao tác nhấn giữ thật sau đăng nhập, độ tương phản sáng và tối, phản hồi mạng và lưu dấu trên MagicOS. Không kết luận đã giải quyết toàn bộ hai báo cáo.

## Kiểm tra tích hợp

Đạt 855 kiểm thử Gradle, không bỏ qua, dựng Android, API 26 và 31 lệnh Python. Cổng ghi công đạt 507 nguồn, không cảnh báo. Morphe --validate khớp từng tên trên Zalo 26.12.02 (60 và 65), Locket 684 và 688 (48 và 50 mỗi bản). Gói kazexor-pr368-menu-owner.mpp có SHA-256 C0E60A98100F66F214FFEE0B2255EF10C4CBE51FB3ABC6A90EC1BCBF804D0945. Nếu có hồi quy, dựng lại cf4c1469.
