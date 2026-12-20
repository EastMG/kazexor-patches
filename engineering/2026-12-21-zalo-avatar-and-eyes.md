# Zalo · Chữ đầu tên và hai nút mắt trên thanh chat

Nền d63922b9, mục 3 và 4 trong #343. Không dùng tài khoản hoặc dữ liệu cá nhân.

## Chữ đầu tên

Ba ca thất bại trước sửa. Bộ dò chuỗi cũ đọc nhầm tên liên hệ trong đối tượng con, dùng mã số thay vì trường tên hợp lệ và chấp nhận JSON chưa đầy đủ. Dùng SimpleJson của dự án, chỉ chọn trường tên trực tiếp có chữ cái Unicode. Không lưu JSON hoặc ghi tên vào nhật ký.

Huy hiệu cũ phụ thuộc tối đa tám lượt dò trong lúc vẽ. Nếu hồ sơ về chậm hoặc màn hình ngừng vẽ, chữ Z có thể giữ nguyên. Nay đọc khi hiện, gắn vào cửa sổ hoặc lấy lại tiêu điểm. Khi thiếu tên, thử lại tối đa bảy lần với khoảng chờ tăng từ 0,5 đến 32 giây. Dừng khi đã lấy được chữ, khi ẩn hoặc tháo huy hiệu. Bốn kiểm thử kiểm tra tải chậm, đổi hồ sơ, ẩn và hiện lại, giới hạn số lượt đọc.

## Nút che mờ

Chương trình kiểm thử trên APK đầu tiên dùng ChatView, ChatViewActionBarButton và trường nút danh sách do bản vá xác định. Gắn thanh thử trước khi đăng ký nội dung cuộc trò chuyện. Sau khi bấm, nhãn che mờ không đổi. Khi ẩn nút danh sách, thanh còn hai phần tử thay vì chỉ còn nút gốc bị ẩn. Hai ca kiểm thử Java thất bại với nhãn cũ và thao tác muộn sau khi tắt tính năng.

Đồng bộ trạng thái hiển thị của thanh với cả hai nút. Cập nhật ngay biểu tượng và nhãn nếu phần nội dung chưa kịp làm mới thanh. Bỏ thao tác trên nút đã tháo hoặc khi tính năng đã tắt. Thêm kiểm thử giữ nguyên nút gốc và loại thao tác trễ khi ẩn thanh. Không thay đổi cách gửi xác nhận đã xem.

## Kiểm chứng trên APK

Máy ảo riêng Android 17 API 37 Google Play x86_64, ngoại tuyến. Chạy chương trình kiểm thử cùng khóa ký với Zalo 26.12.02, lựa chọn khuyến nghị. APK trước sửa nút mắt có SHA-256 EDE17F348586FE858A04E3E805FE69793DB6834AF359A794C9E0F45C17AE474E. Bản cuối có SHA-256 4DB51EA3AA43C11F4A834531C206DE6FBAA45E2968D78ED60F48387B53937CCF.

- Gắn HeaderAvatar vào ZaloLauncherActivity, cấp tên tự tạo sau 5 giây. Huy hiệu bắt đầu ở Z, chuyển sang Đ sau khi có tên Đức, rồi sang A khi ẩn và hiện với tên An.
- Trên thanh thử có một nút gốc, gọi attach hai lần có ba nút. Hai nút mới có nhãn và nhận thao tác. Bấm nút ẩn đã xem đổi tùy chọn. Bấm che mờ đổi nhãn ngay trên bản cuối. Khi ẩn nút gốc còn một phần tử thay vì hai, khi hiện lại có ba, khi tắt cả hai tùy chọn còn một. Đã kiểm tra mã băm và gỡ các gói.
- Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Bản đầy đủ com.zing.zalo.clone căn chỉnh và xác minh chữ ký v3, SHA-256 D508C7950C32E7E516B22D54F6F935D63C4F6532FDA69958BE895A74CD85CEEF. Khởi động 1.274 ms, giữ nguyên tiến trình qua sáu mẫu trong 30 giây. Kiểm tra mã băm rồi gỡ gói thử.
- MANUAL_TEST_REQUIRED trên MagicOS sau đăng nhập với hồ sơ thật, thanh chat đầy đủ và nội dung che mờ. Thử nghiệm không gửi tin nhắn hoặc xác nhận đã xem. Giữ #343 mở.

Đạt 865 kiểm thử Gradle, không bỏ qua, dựng Android, API 26 và 31 lệnh Python. Cổng ghi công đạt 507 nguồn, không cảnh báo. Morphe --validate khớp từng tên trên Zalo 26.12.02 (60 và 65), Locket 684 và 688 (48 và 50 mỗi bản). Gói kazexor-pr368-avatar-profile.mpp có SHA-256 0F139497BE23727883974843A2CC95EEEF9352263642DE8F71CB22052420570F. Nếu có hồi quy, dựng lại d63922b9.
