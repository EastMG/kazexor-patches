# Đối chiếu 13 báo cáo còn mở trên PR #368

Mã ứng dụng 76497b61. Kiểm tra phân trang ngày 21/12/2026. 8 báo cáo Locket, 5 báo cáo Zalo. Chưa có điện thoại trong danh sách ADB khi đối chiếu. Không thay đổi nhãn hoặc trạng thái của báo cáo trên GitHub.

## Phân loại sai

Quy trình cũ quét cả nhật ký. #269 chọn Locket nhưng còn có nhãn Instagram, Spotify và Photos. #282 chọn WARP trong biểu mẫu cũ, trong khi phiên bản APK, mô tả và phản hồi của người báo đều nói về tải ảnh Locket 2.5.2. Bình luận sau cùng còn mô tả phải mở lại cài đặt sau khi thoát. Không có bằng chứng về lỗi khởi động WARP trong báo cáo này.

Ưu tiên ứng dụng đã chọn trong biểu mẫu hiện hành và trường App của báo cáo trong ứng dụng. Với lựa chọn cũ ngoài danh mục, chỉ đổi đích khi cả trường phiên bản và mô tả cùng xác định một ứng dụng duy nhất. Giữ khả năng nhận nhiều nhãn cho báo cáo tự do. Quy trình chỉ thêm nhãn còn thiếu, không tự xóa nhãn do người khác đặt. Giữ quyền ghi vấn đề, đọc mã từ nhánh mặc định để nạp bộ phân loại, tắt lưu thông tin xác thực khi lấy mã.

Trước sửa 5/6 ca ban đầu thất bại. Sau sửa 9/9 ca đạt. Chạy cục bộ trên 13 báo cáo qua API cho đúng một ứng dụng mỗi báo cáo. Kiểm tra riêng bốn tình huống của bước GitHub với API giả lập gồm mở mới, chỉnh sửa có nhãn, chỉnh sửa thiếu nhãn và bỏ qua PR. Đạt 10 kiểm thử phát hành và 5 kiểm thử bảo vệ workflow. Chưa chạy tác vụ ghi trên báo cáo thật. Có thể hoàn tác phần phân loại về 76497b61 mà không cần đổi gói Android.

## Phần còn phải xác minh

Các liên kết dưới đây ghi phiên bản thực tế đã thử tại từng mốc. Không suy rộng kết quả mô phỏng thành kết quả trên thiết bị người báo.

| Báo cáo | Bằng chứng hiện có | Điều kiện xác nhận còn thiếu |
| --- | --- | --- |
| #348 | [Công tắc và trạng thái](2026-12-21-locket-preference-state.md), [lối vào Hub](2026-12-21-locket-settings-watch.md) | 684 trên realme Android 16, xác định công tắc và tác động cụ thể sau đăng nhập |
| #329, #291 | [Cấu hình Locket](2026-12-21-locket-flag-priority.md), hai báo cáo nhắc Gold | Xác minh hiển thị với tài khoản có quyền hợp lệ và phiên bản tương ứng. Không giả quyền, không kết luận từ số lần gọi hook |
| #278, #321, #282 | [Phục hồi ảnh đệm](2026-12-21-locket-jpeg-header.md), [thử lại](2026-12-21-locket-upload-retry.md) trên 684 và 688 | 682, kiểm tra chọn ảnh sau khi mở lại ứng dụng, gửi và nhận ảnh thử có quyền sử dụng |
| #297 | [Đăng nhập](2026-12-20-locket-signin-matrix.md) trên 684 và 688, khác biệt khi đổi tên gói | 682 trên Samsung Android 17, đối chiếu tên gói, hoàn tất đăng nhập hoặc đăng ký |
| #269 | [Đổi bài và cập nhật bản nháp](2026-12-21-locket-music-refresh.md) trên 684 và 688, [YouTube Music trên 680](2026-12-21-locket-251-music.md) | Samsung Android 17, phiên phát trực tuyến và màn hình soạn sau đăng nhập |
| #343, #314 | [Menu](2026-12-21-zalo-native-conversation.md), [dấu trang](2026-12-21-zalo-bookmark-id.md), [dịch](2026-12-21-zalo-translation-owner.md), [ảnh đại diện và nút mắt](2026-12-21-zalo-avatar-and-eyes.md) | 26.12.01 và 26.12.02, nhấn giữ, dịch trực tuyến và đồng bộ thật, kiểm tra cả MagicOS |
| #270 | [Thanh chuyển chế độ thoại](2026-12-21-zalo-voice-layout.md) | TalkBack và kết quả ghi âm thực tế trong hội thoại |
| #252 | [Bảng emoji](2026-12-21-zalo-emoji-lifetime.md) | Bong bóng thật trên HyperOS 4, độ tương phản và chọn phản ứng |
| #243 | [Trả kết quả Drive](2026-12-21-zalo-drive-result.md) | 26.12.01 trên HONOR không root, xác nhận cấp quyền và đối chiếu số ảnh sao lưu |

Gói Android tại mốc 76497b61 có SHA-256 B2FAA39D22C0B93A5AB4352A29400AD08BA85DD6FDD41B262C7A4C4661C9F9E2. Các kiểm tra trên ứng dụng và hướng quay lui nằm trong [mốc 76497b61](2026-12-21-zalo-bookmark-id.md).
