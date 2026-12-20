# Locket · Ẩn ảnh trên tiện ích và làm mới sau khi tiếp tục

Ngày 20/12/2026, nền ec1da8bb của PR #368. Hai phiên bản 2.6.0 (684) và 2.6.2 (688) cùng khai báo bộ nhận com.locket.Locket.Widget. Mỗi bản có hai nơi cập nhật tiện ích bằng mã số và RemoteViews.

## Hai lỗi đã tái hiện

1. Khi bật ẩn ảnh, nội dung cũ còn nguyên đến lần cập nhật tiếp theo. Kiểm thử trước sửa nhận Photo thay cho Locket. Khi bật hoặc tiếp tục, yêu cầu thay thế ngay từng tiện ích thuộc đúng bộ nhận trong gói đang chạy. Nếu trình khởi chạy chưa cập nhật, ảnh vẫn có thể còn hiện. Lần cập nhật thông thường tiếp theo vẫn được che. Không thu thập ảnh hay nội dung tiện ích.
2. Nếu tạm dừng rồi tiếp tục hoặc tắt rồi bật tiết kiệm pin mà không có lần cập nhật ở giữa, mốc cũ có thể chặn lần làm mới đầu tiên. Kiểm thử thất bại trước sửa. Xóa mốc khi tắt hoặc tạm dừng. Giữ giới hạn cho các lần cập nhật tiếp theo.

## Phạm vi kiểm tra

- PASS Robolectric API 35, 23 ca trong LocketWindowPreferencesTest. Hai tiện ích mục tiêu, một tiện ích khác, chưa chọn bản vá, bật, tạm dừng, tiếp tục, tắt và cập nhật. PASS 821 ca Gradle, không bỏ qua, dựng Android, AnimalSniffer API 26, 31 lệnh Python, kiểm tra ghi công 505 nguồn không cảnh báo.
- PASS Morphe --validate cho Zalo 26.12.02 (60 mặc định và 65 đầy đủ), Locket 684 và 688 (mỗi bản 48 mặc định và 50 đầy đủ). Từng tên khớp danh mục.
- Gói kazexor-pr368-widget-test.mpp có SHA-256 61C3BA4CC8597FEFF20FF9CD866E5E962E6FF5ED9DC82A9233CC5CD8EF2DE95C.
- PASS bản chẩn đoán Locket 688 gồm 49 bản vá, DEX có getAppWidgetIds và hideWidget. APK com.locket.Locket.x0r căn chỉnh, ký thử v3, SHA-256 658e3e39ce7177a0db391c6a5411a017a2f2e51e55c377a3caed2405155a51dc. Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Khởi động 826 ms, cùng tiến trình qua sáu lần đo trong 30 giây. Đã đối chiếu mã băm và gỡ đúng bản thử.
- REAL_DEVICE_TEST_REQUIRED cho tiện ích đã ghim trên trình khởi chạy thật, thiết bị nguyên bản và thao tác sau đăng nhập. Để quay lui, hoàn tác commit chứa tệp này và dựng lại từ nền ec1da8bb.

## Nhạc và báo cáo #269

Trên cả hai APK đầu vào, khóa android_music_caption_send_enabled đi qua hàm đọc boolean. Trên 688 hàm này gọi hàm đọc chuỗi mà bản vá điều chỉnh. Đường chọn nhà cung cấp có tham chiếu Spotify và Apple Music. Bản vá hiện chỉ bật lựa chọn nhạc gốc. Chưa có bằng chứng tự nhập bài từ YouTube Music. Báo cáo ban đầu dùng 2.5.1 trên Android 17, chưa tái hiện trên đúng môi trường. Không yêu cầu quyền đọc thông báo.
