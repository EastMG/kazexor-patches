# Locket · Chuyển bài đã xem vào bản nháp nhạc

## Phạm vi trước triển khai

Nền 82918ebb, báo cáo #269. Trên cả 684 và 688, trình vẽ gọi hàm phân loại MusicCaptionState trước khi lấy MusicCaptionSong. Bộ tạo MusicCaptionDraft đọc cùng trường từ trạng thái trong luồng dữ liệu. Các hàm tạo có cùng chữ ký sau khi thay tên lớp. Trên 688, theo thứ tự trường của bộ đọc phản hồi qua hàm tạo trung gian, sáu chuỗi là tên bài, nghệ sĩ, liên kết, ảnh, nghe thử và ISRC. Không tạo liên kết, ảnh, mã hoặc nhà cung cấp giả.

- Chỉ đưa bài đã được người dùng chọn từ mục Đang phát vào phần xem trước còn trống. Không sửa trạng thái gốc hoặc thay bài đã chọn trong Locket.
- Giữ lựa chọn trong bộ nhớ tối đa hai phút. Chỉ cho phép bản nháp của cùng trạng thái đã xem trước lấy đúng bài đó một lần. Xóa khi tạm dừng, tắt tính năng hoặc hủy lựa chọn.
- Không đọc phiên phát khi dựng giao diện, không tự đăng, không thay đổi bộ lọc URL. Kiểm tra ràng buộc trên cả hai APK, loại bản vá, thử với dữ liệu tự tạo và kiểm tra các giới hạn trước khi kết luận.

## Thực hiện

Tìm ba mô hình bằng chuỗi mô tả lớp của ứng dụng. Xác nhận chữ ký hàm tạo, thứ tự ghi bảy trường trạng thái, hàm phân loại, bộ vẽ và hàm tạo bản nháp. Tạo hai hàm có kiểu cụ thể trong lớp trạng thái tại thời điểm vá. Hàm đầu dựng bản sao để trình vẽ sử dụng, hàm thứ hai trả bài cho bản nháp. Chỉ bước người dùng bấm Dùng cho chú thích nhạc tiếp theo mới lưu lựa chọn. Không tự lấy nhạc khi chuyển màn hình. Hết hạn, hủy, tắt hoặc tạm dừng đều làm lựa chọn mất hiệu lực. Không thay đổi trạng thái kết nối nhà cung cấp.

Bản đầu so sánh tên lệnh với chữ in hoa nên không khớp trên Morphe. Chuyển sang so sánh trực tiếp ba giá trị Opcode. Dựng lại rồi chạy lại toàn bộ sáu cấu hình từ cùng một gói.

## Bằng chứng

- PASS 839 kiểm thử Gradle, không bỏ qua, dựng Android và kiểm tra API 26. PASS 31 lệnh Python, kiểm tra nguồn gốc nghiêm ngặt trên 506 tệp và 115 bản vá, không cảnh báo. Gói kazexor-pr368-music-draft.mpp SHA-256 ADC2C7DF95DE9484B82C8B437BDB6965F79C8BE00EBA6D7C23048C6648DA964C.
- PASS Morphe --validate từng tên khớp danh mục. Zalo 26.12.02 đạt 60/60 và 65/65, Locket 684 và 688 mỗi bản 48/48 và 50/50. Bỏ chọn Locket Music Captions trên 688 còn 47, không có khai báo dịch vụ truy cập nhạc hoặc hai hàm chuyển bài trong DEX.
- Máy ảo Android 17 API 37 Google Play x86_64 riêng không đăng nhập. Hai APK giữ tên gói gốc, căn chỉnh và xác minh chữ ký thử v3. SHA-256 bản 688 là 39CE6457C5AA1E60136DD6127FE8A1ED2173FCA87A9D5A0B01B80699919D1632, bản 684 là 7162D961FC89D42EDC3020C3637713A3428B5B76007A026B454D85DF792BB46F. Kiểm tra DEX của từng bản thấy đúng một lời gọi kxMusicPreview trong hàm vẽ và một lời gọi kxMusicDraft trong đường tạo bản nháp.
- Trên 688, trước cấp quyền có lời giải thích và không đọc được phiên. Chỉ cấp quyền trên máy ảo không có tài khoản. YouTube Music 9.10.52 phát KazeFixture.wav tự tạo, im lặng, 7 phút, qua Device files only. Android báo PLAYING. Bấm ô Now playing rồi Use for next music caption bằng giao diện trợ năng. Tìm thấy tên tệp trong hộp xem trước. Trên 684 đưa tên bài và nghệ sĩ mẫu vào hàm chọn, không cấp quyền phiên.
- Cả hai bản dùng ứng dụng kiểm thử cùng khóa ký gọi trực tiếp hai hàm vừa chèn trên trạng thái trống của Locket, sau đó gọi hàm tạo MusicCaptionDraft thật. Hàm phân loại đổi trạng thái, tên bài chứa KazeFixture, bản gốc vẫn trống, bản nháp dùng đúng đối tượng đã xem. Đọc trước khi xem, đọc từ trạng thái khác và đọc lần thứ hai đều trả rỗng. Bài có sẵn giữ nguyên. Đã đối chiếu mã băm trước khi gỡ APK và dọn máy ảo.
- Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Không ghi đè bản Locket đã có. Bản nhân bản Zalo khởi động 1238 ms, cùng tiến trình trong sáu lần đo qua 30 giây, đối chiếu SHA-256 7D7013827BC0FAA2CF2D2FC430E944B3D6B712A6DBF8E07C9BC1BE234A6CC240 rồi gỡ.

REAL_DEVICE_TEST_REQUIRED cho màn hình soạn sau đăng nhập, Samsung Android 17, Spotify, phát trực tuyến và kết quả gửi nhận. Bài thử gọi mô hình gốc trực tiếp nên chưa chứng minh giao diện thực giữ nguyên đối tượng trạng thái từ xem tới gửi. Nếu đối tượng bị thay thế, bản vá bỏ qua lựa chọn để tránh dùng nhầm bài. Chưa xác minh máy chủ chấp nhận bản nháp không có liên kết hoặc ảnh bìa. Giữ #269 mở. Quay lui bằng cách hoàn tác commit này và dựng lại từ 82918ebb.
