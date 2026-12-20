# Zalo – vòng đời bảng emoji trong bong bóng

Nền b5814b44, liên quan #252. Trong ngữ cảnh ứng dụng, hộp thoại gắn với thanh cảm xúc nên việc ẩn thanh có thể đóng cả bảng. Trong ngữ cảnh Activity, bảng có thể còn mở khi cửa sổ bong bóng đã đóng. Lượt bấm đến sau khi đóng vẫn cập nhật mục gần đây và gọi hàm xử lý thêm một lần.

Theo dõi cửa sổ gốc của thanh cảm xúc tại lúc mở bảng. Bỏ qua lựa chọn sau khi bảng đóng hoặc cửa sổ bị tách. Không thay đổi màu, quyền lớp phủ, danh mục hoặc cách gửi phản ứng.

## Đối chứng Android 17

Máy ảo Google Play API 37 x86_64 ngoại tuyến. Bản Zalo 26.12.02 đề xuất, căn chỉnh và ký thử v3. Chương trình kiểm thử mở cửa sổ riêng 460 × 680 px trên ZaloLauncherActivity rồi gọi điểm xử lý dấu cộng với trình lắng nghe giả. Sau khi bảng hiện, gỡ thanh con. Thử cả hai trường hợp chọn 😍 hoặc không chọn, đóng cửa sổ, rồi gọi lại thao tác bấm 🔥 trên ô đã giữ từ trước.

| Tình huống | Trước sửa | Sau sửa |
| --- | --- | --- |
| Ngữ cảnh ứng dụng, ẩn thanh | Bảng đóng sớm | Bảng vẫn mở |
| Ngữ cảnh Activity, đóng cửa sổ khi chưa chọn | Bảng vẫn mở | Bảng đóng |
| Bấm muộn khi chưa chọn | Mục gần đây thay đổi | Mục gần đây trống |
| Chọn 😍 rồi bấm muộn | Mục gần đây thay đổi | Chỉ có 😍 |

Cả bốn lượt sau sửa xác nhận bảng hiện, còn mở khi ẩn thanh, đóng khi kết thúc và mục gần đây chính xác. Đã đối chiếu mã băm trước khi gỡ gói thử. Không gửi phản ứng qua mạng.

- APK trước sửa có SHA-256 4C65A6A3440E66DAF8EB1360FA27B68C791494190C025A127DF33727A7305BA3.
- APK sau sửa có SHA-256 92D5EE99535EA5D9A49644665F14C5A4B939B1AFBE64FEEA07AE85E8E8081F0F.
- Gói kazexor-pr368-emoji-lifetime.mpp dùng kiểm thử có SHA-256 B8ABA613065C7CCE672201EE1EC8C7A3F98517D5734F5148B631A15B9A395BD1. Dựng lại sau khi thêm ca kiểm thử thứ ba, đối chiếu 1.097 mục trong gói, chỉ khác Timestamp trong META-INF/MANIFEST.MF.
- PASS Morphe --validate khớp từng tên trên Zalo 60/60 và 65/65, Locket 684 và 688 mỗi bản 48/48 và 50/50. Hai ca hồi quy thất bại trước sửa, cả 10 ca ReactionWindowTest đạt sau sửa. Dựng Android và kiểm tra API 26 đạt.
- REAL_DEVICE_TEST_REQUIRED cho HyperOS 4 sau đăng nhập. Chưa xác nhận banner zStyle hay độ sáng trên máy người báo. Giữ #252 mở. Nếu cần quay lui, dựng lại b5814b44.
- PASS 925 kiểm thử Gradle, không bỏ qua, và 31 lệnh Python của CI. Kiểm tra ghi công nghiêm ngặt trên 508 tệp nguồn và 115 bản vá không lỗi hoặc cảnh báo.
