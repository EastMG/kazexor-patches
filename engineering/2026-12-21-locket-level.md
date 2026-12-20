# Locket — thước cân bằng trên màn hình camera

Nền `a8eea83d`, PR #368 vào dev. Liên quan nhóm công tắc #348 và #329. Chưa đủ bằng chứng để quy toàn bộ hai báo cáo cho lỗi này.

Góc ban đầu bằng 0 khiến thước báo xanh khi chưa nhận mẫu. Đổi hướng màn hình không đổi trục cảm biến. Khi tắt lưới mà vẫn bật viền sáng, lớp phủ còn giữ góc cũ. Đã tái hiện 9/9 ca thất bại trước sửa và đạt 9/9 sau sửa trên API 33, 35, 36.

Đọc hướng màn hình khi vẽ theo [quy tắc đổi trục Android](https://developer.android.com/develop/adaptive-apps/guides/foldables/trifolds-and-landscape-foldables). Xóa mẫu khi dừng, bỏ qua sự kiện lúc ngừng nghe và tránh đăng ký lặp. Giữ lưới, ẩn thước khi thiếu dữ liệu, giá trị không hữu hạn hoặc hình chiếu dưới 1 m/s². Đây là ngưỡng chống nhiễu do dự án chọn, chưa hiệu chỉnh trên máy thật.

## Kiểm chứng

- PASS 886 kiểm thử Gradle, không bỏ qua, dựng Android và AnimalSniffer API 26. PASS 31 lệnh Python, gồm kiểm tra ghi công 507 nguồn, 0 cảnh báo.
- PASS Morphe --validate khớp từng tên trên Zalo 26.12.02 (60 đề xuất, 65 toàn bộ), Locket 684 và 688 (48 đề xuất, 50 toàn bộ mỗi bản).
- PASS máy ảo Google Play x86_64 Android 17 API 37. Gắn lớp phủ vào cửa sổ cài đặt qua instrumentation, không đăng nhập. Đọc điểm ảnh tâm Canvas 400 × 400 trên cả hai APK đề xuất. Trước mẫu là trong suốt, (0, 9.8, 0) xanh FF10B981, (4, 8.9, 0) vàng CCFFB800, (0, 0, 9.8) trong suốt. Trên 688 khi đổi mẫu sang (9.8, 0, 0) mà màn hình vẫn ở hướng 0, thước vàng. Cố định hướng máy ảo và xác minh Display trả 1, 2, 3 lần lượt với (9.8, 0, 0), (0, -9.8, 0), (-9.8, 0, 0), cả ba đều xanh.
- BLOCKED Xiaomi 22081212G Android 15 có sẵn com.locket.Locket.x0r. Giữ nguyên gói. REAL_DEVICE_TEST_REQUIRED cho cảm biến vật lý và camera sau đăng nhập.

## SHA-256 và quay lui

- kazexor-pr368-locket-level.mpp — 1C206976AA53481FAF123DDE2B8A262B82086363BDDB8036C7FD5E9A1E368D1F
- APK thử 684 ký v3 — 63B601A6F4441FB165843DEED7F69079C5B12B9E6A950B9BC1EC9CDE3C573B57
- APK thử 688 ký v3 — 61A11BADA0077809E9EA5DF8E285DF4B2CAE6E84BADF3E3D3ABA1040DB44725E

Đã xác minh mã băm trước khi gỡ gói thử. Nếu có hồi quy, dựng lại a8eea83d. Không thay đổi khóa cài đặt hay danh mục bản vá.
