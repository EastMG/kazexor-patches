# Zalo · Phản ứng trong cửa sổ hẹp

Nền def15287 của PR #368, liên quan #252. Giữ nguyên màu nền và cách gắn cửa sổ đã kiểm chứng trước đó.

## Tái hiện và sửa

- Robolectric API 35, khung 224 dp với vùng lưới 192 px ở mật độ 1. Cạnh phải ô thứ năm ở 230 px. Trong khung cao 340 px, cạnh dưới nút Đóng ở 527 px.
- Bố trí lại theo chiều rộng đo được, tối đa sáu cột, giữ kích thước ô 46 dp khi đủ chỗ. Vùng cuộn co theo phần chiều cao còn lại. Kiểm tra thay đổi chiều rộng 224 → 360 → 300 → 224 dp, tất cả 24 ô trong danh mục đầu nằm trong lưới và nút Đóng nằm trong khung.
- Trước sửa, bộ lọc nhận cả 🔥💀. Sau sửa, từ chối nhiều emoji liền nhau, cờ thiếu thành phần, ký tự nối thừa và chuỗi vượt giới hạn 16 đơn vị UTF-16. Khi dán quá dài, từ chối cả lần thay đổi để tránh gửi một phần. Giữ quy tắc lấy từ đầu tiên khi chuỗi có khoảng trắng. Đây là kiểm tra cấu trúc, không đối chiếu toàn bộ danh sách tổ hợp Unicode.
- Kiểm tra cả 144 ô của sáu danh mục, cờ, phím số, sắc độ da và chuỗi nối. Với ô nhập, 🔥💀 không kích hoạt phản ứng, 👩🏿‍💻 được chuyển nguyên vẹn tới hàm nhận.

## Kiểm chứng

- PASS 834 kiểm thử Gradle, không lỗi hoặc bỏ qua, dựng Android, API 26, 31 lệnh Python. Kiểm tra nguồn gốc nghiêm ngặt trên 505 tệp và 115 bản vá, không cảnh báo.
- SHA-256 của kazexor-pr368-emoji-fit.mpp là ABABDF929CC22C57D978BE07017D1E3A08D8156C801B0EF2A6D89D553BB63A3E.
- PASS Morphe --validate với Zalo 26.12.02 đạt 60/60 và 65/65, Locket 684 và 688 mỗi bản đạt 48/48 và 50/50. Từng tên bản vá khớp danh mục.
- PASS máy ảo riêng Android 17 API 37 Google Play x86_64, Zalo 26.12.02 gói gốc với 60 lựa chọn khuyến nghị. APK ký thử v3 SHA-256 DA175F7E534DE49F1071153FB237DC0AC93DB77E9AFF5A1886AF6044561ADBA0. Màn hình 700 × 1400 px, 420 dpi, khung thử 460 × 680 px. Ô thứ sáu 😍 nằm ở [42,739][163,860] với cả ngữ cảnh ứng dụng và Activity. Trở về 1080 × 2400 px, ô ở [675,1098][796,1219] trong ngữ cảnh ứng dụng. Cả ba lần đều tìm thấy đúng một ô, bấm thành công và có 😍 trong mục gần đây. Đối chiếu mã băm trước khi gỡ APK và ứng dụng kiểm thử.
- PASS khởi động bản nhân bản trên Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Khởi động 1365 ms, giữ cùng tiến trình qua sáu lần đo trong 30 giây. Đối chiếu SHA-256 7D7013827BC0FAA2CF2D2FC430E944B3D6B712A6DBF8E07C9BC1BE234A6CC240 rồi gỡ.

REAL_DEVICE_TEST_REQUIRED trên bong bóng HyperOS 4 và bàn phím thật sau đăng nhập. Không gửi phản ứng qua mạng. Giữ #252 mở. Quay lui bằng cách hoàn tác commit chứa mốc này và dựng lại từ def15287.
