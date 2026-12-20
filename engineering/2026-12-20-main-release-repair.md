# Khôi phục quy trình phát hành từ main và dev

Mốc gốc là main a476c2e2 và dev c5f2eb3b. Cây tích hợp trùng nội dung dev trước khi sửa. Không thay đổi thẻ hoặc tài sản đã công bố.

## Phát hành

- [Lần chạy 50400342618](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50400342618) dừng khi Git thử đẩy với --dry-run sau 300007 ms. Mã EGITNOPERMISSION cũng xuất hiện khi kết nối hết hạn. Chỉ thử lại một lần nếu có cả mã này và thông báo hết hạn của lần thử đẩy. Kiểm tra lại HEAD và nhánh từ xa trước khi thử lại.
- Kiểm thử npm đạt 9/9, gồm từ chối quyền, lỗi công bố và nhánh đổi commit. Kiểm thử bảo vệ quy trình đạt 5/5. Chưa xác minh lần phát hành thật trên GitHub với mã mới.
- Đối chiếu v1.159.0 với thẻ 57aeaf17, 34513478 byte, SHA-256 ccfdcdca997fc664c22c11bc37744340394a0d35368c1dba0b834db155e5715b và chứng thực GitHub. Sửa bản ghi ổn định cũ. Giữ liên kết tải của dev theo đúng kênh. Quy trình công bố sẽ cập nhật liên kết main sau khi bản ổn định mới có tài sản.
- Nếu cần hoàn tác, dùng git revert trên dev, kiểm tra lại hai kênh và chạy đầy đủ quy trình trước khi gộp qua PR. Không ghi đè gói đã công bố.

## Đối chiếu sau PR #367

Đã tích hợp dev fae09276. Kiểm tra trực tiếp dữ liệu GitHub của bản ổn định v1.159.0 và bản thử v1.159.1-dev.6 đạt. Thêm kiểm tra trước phát hành cho thẻ, commit, thời gian, tên, kích thước, SHA-256 và liên kết tải của kênh đang hoạt động. npm đạt 10/10, bộ kiểm tra worker đạt 11/11. Bản dựng cục bộ trên nền dev.6 không phải tệp đã phát hành.
