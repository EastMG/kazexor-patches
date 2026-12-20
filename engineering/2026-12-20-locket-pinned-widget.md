# Locket · Kiểm tra tiện ích đã ghim và vị trí công tắc

Ngày 20/12/2026, PR #368, nền 38d658ad. Máy ảo riêng Pixel 6, Android 15 API 35 Google Play x86_64 bản user, ADB shell UID 2000. Không đăng nhập, không sử dụng dữ liệu tài khoản hoặc nội dung ảnh thật.

## Kiểm tra trên Pixel Launcher

- Locket 2.6.2 (688), tên gói gốc com.locket.Locket, 48 bản vá khuyến nghị. APK từ nền 38d658ad ký thử có SHA-256 CC769D0CBE7FAF8B009DEC5E17386E8CD3CE71C290EBDED07400CA1DCADD2770.
- Dùng ứng dụng kiểm thử cùng khóa ký để yêu cầu ghim, xác nhận trên Pixel Launcher và kiểm tra đúng một tiện ích com.locket.Locket.Widget. Ghi chữ mẫu KX SAMPLE 368 vào RemoteViews. Thao tác qua giao diện cài đặt Locket. Bật ẩn ảnh rồi về màn hình chính, chữ mẫu được thay bằng Locket. Tạm dừng, đưa lại chữ mẫu rồi tiếp tục và kiểm tra được cùng kết quả. Phân biệt nội dung ở giữa tiện ích với nhãn của ứng dụng trong thanh dưới.
- Không kiểm chứng gửi ảnh, dữ liệu sau đăng nhập, điện thoại nguyên bản hoặc các trình khởi chạy khác.

## Lỗi vị trí danh sách

Ở bản nền, tìm widget rồi nhấn Hide widget photos làm hàng này biến mất khỏi vùng nhìn thấy do giao diện tạo lại ScrollView. Robolectric xác nhận tọa độ dọc của hàng từ 489 thành 1032 trong khung cao 640. Giữ vị trí cuộn sau lần bố trí đầu tiên, bù thay đổi chiều cao của các thao tác nhanh khi đang xem kết quả.

- PASS 24 ca LocketWindowPreferencesTest, 822 ca Gradle không bỏ qua, dựng Android và kiểm tra API 26, 31 lệnh Python. Kiểm tra ghi công bao phủ 505 nguồn, 202 tệp sửa từ nguồn khác, không cảnh báo.
- PASS Morphe --validate, đối chiếu từng tên với danh mục trên Zalo 26.12.02 (60 và 65), Locket 2.6.2 và 2.6.0 (48 và 50 mỗi bản).
- SHA-256 của kazexor-pr368-widget-hub.mpp là 66119C543EA0A0D8151E38A8389E3CCA8D4F59249758AC87494FAD6248D73040.

## Đối chứng sau sửa

Bản thử đầu còn dịch 63 px khi tạo lại giao diện. Chuyển vùng chừa cho thanh hệ thống từ cửa sổ đang mở sang cây giao diện mới. Trên APK cuối đã căn chỉnh và xác minh chữ ký v3 (SHA-256 9EC03E92DF18899FBFF9DF87D2FE590A16BD711B8BB9F164B6C020D331F5B478), tìm widget và cuộn đến cuối. Khi tắt rồi bật lại, nhãn Hide widget photos giữ nguyên khoảng dọc 2095–2147 px cả bốn lần đo trước và sau. Sau khi tắt, đặt lại chữ mẫu, xác nhận mẫu hiển thị rồi bật bảo vệ và xác nhận chữ Locket thay thế. Đã đối chiếu mã băm trước khi gỡ cả hai APK thử.

Quay lui bằng cách hoàn tác commit chứa mốc này và dựng lại từ 38d658ad.
