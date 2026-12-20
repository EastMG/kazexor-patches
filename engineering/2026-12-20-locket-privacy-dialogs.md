# Locket — bảo vệ thông báo, cửa sổ và nhập cấu hình

Nền 70c99b3f của PR #368. Đối chiếu #348, chưa xác định những lỗi này giải thích được toàn bộ báo cáo.

## Tái hiện

Bốn ca mới trong LocketWindowPreferencesTest thất bại trên mã cũ. Sau sửa, 17/17 ca trong lớp đạt trên Robolectric API 35.

- Khi bật chế độ riêng tư, lọc bản sao của thông báo công khai hoặc thông báo riêng có nội dung thay thế công khai. Bỏ bản xem trước công khai trên bản sao. Giữ nguyên thông báo bí mật và đối tượng do ứng dụng quản lý để khi tạm dừng không dùng lại trạng thái do bản vá đã sửa.
- Bảo vệ cửa sổ nhập và đặt PIN trước khi hiển thị. Không lưu trường PIN trong trạng thái giao diện. Xóa phần nhập dở khi chuyển nền, đóng hộp đổi PIN để tránh lưu nhầm giá trị rỗng. Hộp mở khóa vẫn yêu cầu xác thực khi quay lại.
- Áp dụng cờ chặn chụp màn hình theo công tắc cho hộp tinh chỉnh, nhập cấu hình, cờ giao diện và chú thích. Hộp PIN luôn được bảo vệ.
- Cấu hình rỗng, chỉ có mục không hỗ trợ, sai phạm vi hoặc có dữ liệu thừa sau đối tượng không còn báo thành công. Giữ nguyên nội dung để sửa, chỉ gọi lại sau khi nhập thành công.

## Kiểm chứng

- Đạt 794 kiểm thử Gradle, không bỏ qua. Dựng Android, AnimalSniffer API 26 và 31 lệnh Python của CI đạt.
- Morphe --validate đối chiếu đủ tên bản vá Zalo 26.12.02 (60/65) và Locket 2.6.0, 2.6.2 (48/50 mỗi bản) theo bộ đề xuất/đầy đủ. SHA-256 gói thử dev.7 là 505DF6607DCDC5FA82E5F84EA1A7F1421A392687BA24BE474BC71E8D5A142E7D.
- Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng root. Bản chẩn đoán com.locket.Locket.x0r 2.6.2 (688) ký thử v3 và căn chỉnh đạt. Lần đo đầu không lấy được thông tin cửa sổ đang hoạt động. Khi đọc tiêu điểm từ danh sách màn hình và đối chiếu đúng cửa sổ, xác nhận cờ SECURE trên hộp đặt PIN. Chuyển nền rồi mở lại trang cài đặt, không nhập PIN. Gỡ bản thử sau đối chiếu mã băm ở cả hai lần.
- MANUAL_TEST_REQUIRED cho thông báo thật trên màn hình khóa và máy không root. Chưa kiểm tra dữ liệu sau đăng nhập. Nếu có hồi quy, hoàn tác riêng thay đổi này và dựng lại từ 70c99b3f.
