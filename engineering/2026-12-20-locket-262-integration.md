# Locket 2.6.2 (688) và 2.6.0 (684) · bản ghép kiểm tra ngày 20/12/2026

Ghép riêng phần thay đổi Locket đang làm tại cây 0292d277 với nội dung PR #360. Không nhập dữ liệu tài khoản, báo cáo điện thoại riêng tư hoặc thay đổi ngoài Locket. Không thay bản cài trên điện thoại. Trạng thái UNVERIFIED vẫn chặn phát hành.

- Bộ cài gốc 2.6.2 gồm bốn APK khớp SHA-256 ghi từ thiết bị. SHA-256 base.apk là 1b7b2868c935472312e6373013adf2e58762a803b83b8cb4d7a33c2793972c47.
- Hai mục điều khiển mới là đếm ngược bằng phím âm lượng và nhóm chín tùy chọn hiển thị. Chỉ cho phép khóa đã đăng ký, giữ giá trị gốc khi chưa chọn hoặc tạm dừng. Số điều khiển trực tiếp khi áp dụng đủ là 17. Đồng bộ 107 khóa của gói dịch. Các bản dịch chưa được người bản ngữ rà soát toàn bộ.
- Gradle kiểm thử Locket và patches, dựng Android, kiểm tra API 26 và tạo danh mục đạt. SHA-256 MPP thử 42bd14e37d621417f59b92eb08f398b623353aed87a9697508a272931a2b308a.
- Đã chạy Morphe Desktop 2.7.0-dev.5 với --validate --unsigned trên cả hai bộ cài. Mỗi phiên bản áp dụng đúng 48, 49 và 50 bản vá. Chạy riêng cấu hình 49 với clonePackageName và dùng aapt2 xác nhận tên com.locket.Locket.x0r cùng mã tương ứng 688 và 684.
- Máy Xiaomi 22081212G có root, Android 15 API 35. Dùng MPE của bản trên trong ứng dụng kiểm thử tách biệt. Mở màn hình cài đặt và hộp thoại giấy phép Anh và Việt, đọc được hai dòng bản quyền, thông báo Morphe, MIT, liên kết GPL và miễn bảo hành. Đã gỡ gói thử. Chưa thử đăng nhập trên bản ghép. Báo cáo cục bộ của bản thử trước có LOCKET_SIGN_IN_UNAVAILABLE.
- Đã đối chiếu 22 tệp với lịch sử Java/Kotlin của hai kho đối chiếu và cây KazeXor trước lần viết lại. Chuỗi dài nhất gồm năm dòng sau lọc, liên quan đến tạo bảng tra mã tính năng. Trùng ngắn hoặc không trùng không xác nhận nguồn tác giả. Xem [phạm vi rà soát](../docs/LOCKET_PROVENANCE.md).
