# Locket — ghi JPEG sau lọc siêu dữ liệu

Trên nền 33e14089, bộ lọc dừng khi gặp lần quét đầu tiên, để lại chú thích và IPTC giữa các lần quét. Khi ghi lỗi hoặc nén thất bại, mã cũ có thể nén lần thứ hai vào cùng luồng đã ghi một phần. Chưa chứng minh liên quan tới #321 hoặc #278.

- Hai kiểm thử mới thất bại trên mã cũ. Sau sửa bốn kiểm thử JPEG đạt, bao gồm lỗi ghi một phần và dữ liệu thiếu. Khi có lỗi ghi, trả thất bại và không thử ghi lại. Nén một lần rồi lọc tại chỗ trong bộ đệm riêng.
- Dùng ImageIO tạo ảnh JPEG chuẩn và lũy tiến 192 × 128. Chèn APP1, APP13 và chú thích. Sau lọc, hai ảnh khớp từng byte với ảnh gốc 15.410 và 14.094 byte và đều giải mã được.
- Gradle đạt 770 kiểm thử và API 26. Chưa xác nhận gửi ảnh thật bằng tài khoản người dùng. Nếu có hồi quy, tắt mục xóa siêu dữ liệu rồi hoàn tác commit này trên dev và kiểm tra lại trước khi phát hành.
