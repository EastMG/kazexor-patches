# Locket — ghi JPEG sau lọc siêu dữ liệu

Trên nền 33e14089, bộ lọc dừng khi gặp lần quét đầu tiên, để lại chú thích và IPTC giữa các lần quét. Khi ghi lỗi hoặc nén thất bại, mã cũ có thể nén lần thứ hai vào cùng luồng đã ghi một phần. Chưa chứng minh liên quan tới #321 hoặc #278.

- Hai kiểm thử mới thất bại trên mã cũ. Sau sửa bốn kiểm thử JPEG đạt, bao gồm lỗi ghi một phần và dữ liệu thiếu. Khi có lỗi ghi, trả thất bại và không thử ghi lại. Nén một lần rồi lọc tại chỗ trong bộ đệm riêng.
- Dùng ImageIO tạo ảnh JPEG chuẩn và lũy tiến 192 × 128. Chèn APP1, APP13 và chú thích. Sau lọc, hai ảnh khớp từng byte với ảnh gốc 15.410 và 14.094 byte và đều giải mã được.
- Gradle đạt 770 kiểm thử và API 26. Chưa xác nhận gửi ảnh thật bằng tài khoản người dùng. Nếu có hồi quy, tắt mục xóa siêu dữ liệu rồi hoàn tác commit này trên dev và kiểm tra lại trước khi phát hành.

## Kiểm tra bản tích hợp dev.7

Đã đồng bộ 2aafbcda, gồm thay đổi chặn vá chồng của PR #369. Tệp phát hành công khai dev.7 khớp SHA-256 trong hồ sơ và qua gh attestation verify. Gói thử cục bộ của PR #368 có SHA-256 55443ce54df1354f3a1cc1f695be2329f0d0466535e5fae12cc6da03cd58a1d1 và chưa phát hành.

- 771 kiểm thử Gradle đạt, không bỏ qua. API 26 và 30 lệnh Python đều đạt. Morphe --validate --unsigned khớp tên từng bản vá trên Zalo 26.12.02 60/60 và 65/65, Locket 2.6.0 và 2.6.2 mỗi bản 48/48 và 50/50. Thử vá lại đầu ra Locket 688 bị từ chối với mã 1 và không tạo APK.
- Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Căn chỉnh 4 byte và ký thử v3. Locket 688 chẩn đoán khởi động 954 ms, Zalo nhân bản 1981 ms. Mỗi ứng dụng giữ nguyên tiến trình qua 6 lần kiểm tra cách nhau 5 giây. Đã đối chiếu SHA-256 và gỡ hai bản thử. Không thao tác tài khoản, ảnh thật hay hội thoại.
- Cần xác nhận tương tác sau đăng nhập và thử trên thiết bị không root. Các lỗi báo trên Locket 2.5.x và bản WARP cũ chưa được xác nhận trên chính các phiên bản đó.
