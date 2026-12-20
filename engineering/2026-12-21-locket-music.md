# Locket · Đọc bài đang phát theo yêu cầu

## Yêu cầu trước triển khai

Báo cáo #269 trên 2.5.1. Kiểm tra độc lập 2.6.2 (688) cho thấy khóa android_music_caption_send_enabled chỉ điều khiển hiển thị. Trình chọn gốc đọc trạng thái kết nối và dữ liệu nhà cung cấp, tạo MusicCaptionSong rồi chuyển sang MusicCaptionDraft. Mã tạo bài có kiểm tra riêng cho tên miền ảnh bìa và âm thanh. Giữ nguyên luồng này và kiểm tra liên kết. Không giả làm Spotify hay Apple Music.

- Chỉ có mục Đang phát khi đã chọn và bật Chú thích nhạc, không tạm dừng. Khi người dùng yêu cầu, lấy tên và nghệ sĩ từ phiên YouTube Music hoặc Spotify đang phát. Không dùng dữ liệu phiên đã dừng.
- Thành phần truy cập phiên mặc định tắt. Giải thích quyền trước khi mở trang hệ thống. Không tự cấp quyền, không xử lý nội dung thông báo, không lấy ảnh bìa, không ghi nhật ký, lưu lịch sử hoặc gửi dữ liệu. Chỉ sao chép sau thao tác riêng. Khi tắt tính năng, vô hiệu hóa thành phần.
- Kiểm tra trường hợp chưa cấp quyền, dừng phát, dữ liệu trống, tắt công tắc, cửa sổ riêng tư, đổi bài và bản vá bị bỏ chọn. Kiểm chứng bằng phiên phát giả trên máy ảo tách biệt. Thao tác trên trình chọn nhạc gốc và máy Samsung có YouTube Music thật vẫn cần kiểm tra riêng.

## Kết quả trên nền 936ee871

- Đường mới chỉ đọc khi mở Đang phát hoặc bấm Cập nhật trong Hub. Người dùng xem trước rồi tự sao chép và dán vào chú thích. Thành phần mặc định tắt, không xuất ra ngoài và được bảo vệ bởi BIND_NOTIFICATION_LISTENER_SERVICE. Chỉ mở cài đặt hệ thống sau khi bấm đồng ý. [Android yêu cầu quyền truy cập phiên](https://developer.android.com/reference/android/media/session/MediaSessionManager#getActiveSessions(android.content.ComponentName)). Quyền truy cập thông báo được cấp cho ứng dụng và có phạm vi rộng hơn nhu cầu của tính năng. Bản vá không xử lý nội dung thông báo. [Khai báo bộ lọc](https://developer.android.com/reference/android/service/notification/NotificationListenerService) loại bốn nhóm thông báo trên các hệ thống hỗ trợ. Tắt công tắc đưa thành phần về trạng thái mặc định. Để thu hồi quyền hệ thống, dùng cài đặt Android.
- PASS 837 kiểm thử Gradle, không bỏ qua, dựng Android, AnimalSniffer API 26, 31 lệnh Python và kiểm tra nguồn gốc nghiêm ngặt trên 506 tệp nguồn không cảnh báo. Robolectric API 35 kiểm tra trạng thái chưa chọn, tạm dừng, hủy cấp quyền, chuyển tới cài đặt, tắt, phiên không hỗ trợ, chuyển bài và trạng thái dừng. Hộp xem trước có FLAG_SECURE.
- PASS Morphe --validate, từng tên khớp danh mục. Zalo 26.12.02 đạt 60/60 và 65/65. Locket 684 và 688 mỗi bản đạt 48/48 và 50/50. Thử thêm Locket 688 bỏ chọn Locket Music Captions, 47 bản vá, không có dịch vụ hoặc quyền liên kết dịch vụ trong manifest.
- Gói kazexor-pr368-music269.mpp SHA-256 50B1C4B39FAF2330D3FC34C926F5D553504F3C02077E7F70633D6E6B84B5937A.

## Thử phiên phát thật trên máy ảo riêng

Android 17 API 37 Google Play x86_64, không đăng nhập. Locket 2.6.2 (688) với 48 lựa chọn khuyến nghị, tên gói gốc, APK căn chỉnh và xác minh chữ ký thử v3, SHA-256 7B977AB1684B0BA20E43174EF8D159727771DD5A0F1777940E7C5E0224DE70EB. Dùng tệp WAV im lặng tự tạo, 8 kHz, một kênh, 5 phút. YouTube Music 9.10.52 mở tệp bằng trình xem nhanh không xuất phiên. Chọn Device files only rồi phát KazeFixture từ thư viện tạo phiên PLAYING.

1. Trước khi cấp quyền, gọi kiểm tra bị Android từ chối, Hub hiện lời giải thích. Bấm Open settings, xác minh thành phần chuyển từ mặc định sang bật. Chỉ cấp quyền trong máy ảo trống dành riêng cho thử nghiệm.
2. Phiên tạm dừng trả rỗng. Phát lại, hàm đọc nhận tên tệp. Lần mở đầu sau khi cấp quyền vẫn ở màn hình Settings của Android, mở lại Locket Hub rồi bấm Now playing hiển thị KazeFixture — Unknown artist và nút Copy.
3. Tạm dừng rồi bấm Refresh, tên cũ biến mất. Tiếp tục phát và bấm Refresh, tên hiện lại. Tắt Chú thích nhạc, thành phần về mặc định và truy vấn dịch vụ không còn kết quả. Đã đối chiếu mã băm trước khi gỡ cả hai APK, xóa máy ảo riêng.
4. Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Không chạm vào Locket vì tên gói chẩn đoán đã có. Bản nhân bản Zalo khởi động 1292 ms, cùng tiến trình qua sáu lần đo trong 30 giây. Đối chiếu SHA-256 7D7013827BC0FAA2CF2D2FC430E944B3D6B712A6DBF8E07C9BC1BE234A6CC240 rồi gỡ.

REAL_DEVICE_TEST_REQUIRED cho Samsung Android 17, Spotify và phát trực tuyến. Chưa xác minh gửi chú thích, chưa tự điền vào trình trang trí nhạc gốc. Giữ #269 mở. Quay lui bằng cách thu hồi quyền trên thiết bị thử rồi hoàn tác commit này và dựng lại từ 936ee871.
