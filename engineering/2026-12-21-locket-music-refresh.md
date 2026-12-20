# Locket — kiểm tra bài đang phát trước khi chọn cho chú thích

Nền e77f451a, PR #368, liên quan #269. Nút dùng bài giữ tên bài và nghệ sĩ tại lúc mở hộp thoại. Khi nhạc đổi hoặc dừng trước lúc bấm, mã cũ vẫn chọn bài cũ cho bản nháp.

Khi bấm dùng bài, bỏ lựa chọn chờ trước đó và kiểm tra lại phiên phát một lần. Nếu tên bài hoặc nghệ sĩ khác, hiển thị bài mới để xác nhận. Nếu đã dừng, không có bài để chọn. Không tự chuyển bài sau khi người dùng đã xác nhận, không theo dõi nền và không mở rộng quyền. Nút sao chép vẫn sao chép nội dung đang hiển thị.

## Kiểm chứng

- Trước sửa, 3/50 ca kiểm thử cửa sổ thất bại trên API 33, 35 và 36 vì bài A vẫn được chọn sau khi đổi sang B. Sau sửa 50/50 đạt, gồm xác nhận lại, dừng phát và cờ bảo vệ cửa sổ.
- Android 17 API 37 Google Play x86_64 ngoại tuyến, YouTube Music 9.10.52 ở chế độ chỉ tệp trên máy, hai tệp WAV im lặng tự tạo. Trên từng APK đề xuất 684 và 688, trước khi cấp quyền, Android từ chối đọc phiên và Hub hiển thị giải thích. Chỉ cấp quyền truy cập thông báo trên máy ảo thử trống, thu hồi sau thử.
- PASS cả hai APK. Mở Đang phát khi đang phát A, đổi sang B bằng phím đa phương tiện, bấm dùng bài qua UiAutomation. Chưa có bài chờ, hiển thị B. Bấm xác nhận lần hai, gặp đúng B trong hàm xem trước và mô hình MusicCaptionDraft gốc. Đọc lần hai trả rỗng, không thay bài có sẵn. Mở lại khi đang phát B, tạm dừng trước khi bấm dùng bài, không giữ B và không hiện nút dùng bài.
- PASS 915 kiểm thử Gradle không bỏ qua, dựng Android, AnimalSniffer API 26, 31 lệnh Python, kiểm tra ghi công 508 nguồn không cảnh báo. Morphe --validate khớp từng tên trên Zalo 26.12.02 (60 và 65), Locket 684 và 688 (48 và 50 mỗi bản).
- REAL_DEVICE_TEST_REQUIRED trên Samsung Android 17 với Spotify hoặc YouTube Music trực tuyến. ADB không có máy vật lý. Chưa đăng nhập Locket, chưa kiểm tra trang trí gốc trong màn hình soạn hoặc gửi bài qua máy chủ. Giữ #269 mở.

## SHA-256 và quay lui

- kazexor-pr368-music-refresh.mpp — 7A1B9794D852FEF5825B26F76443B9402DF750310469428C9AE3C174B24B5AD6
- APK 684 ký thử v3 — 24C819A172AC79DFF52FBFDBB940DCC9F2AB0DCF5D8A3D95BCC8A1BED368C4DC
- APK 688 ký thử v3 — EB0FA79CFA9780E430A28C0DB45D85BEE723D37ECF950CCC5750595F04CFE8E5

Đối chiếu mã băm trước khi gỡ APK. Nếu có hồi quy, dựng lại e77f451a. Không chuyển đổi dữ liệu lưu trữ.
