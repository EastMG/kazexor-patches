# Locket — kiểm tra màn hình đăng nhập và tên gói sau khi vá

Ngày 20-12-2026, mã ứng dụng tại 7f913a24, nền dev 2aafbcda. Liên quan #297. Gói thử SHA-256 8392f3d67bbaa6b264d2d9a07582940d63026584f57e445e7e3d7c26b209e141.

## Kết quả thực nghiệm

Máy ảo riêng Pixel 6 Android 15 API 35, ảnh Google Play x86_64 có hỗ trợ arm64-v8a, bản user, ADB shell không dùng root. Mỗi APK dựng bằng Morphe --validate --unsigned, căn chỉnh 4 byte, ký cùng khóa thử riêng và xác minh v3. Cài mới từng cấu hình, đọc cây giao diện của đúng gói, so SHA-256 trước khi gỡ.

| Phiên bản đầu vào | Cấu hình | Tên gói đầu ra | Đăng nhập email | Chuyển sang điện thoại | Mở đăng ký |
| --- | --- | --- | --- | --- | --- |
| 2.6.0 (684) | Mặc định 48 | com.locket.Locket | Đạt | Đạt | Đạt |
| 2.6.0 (684) | Tất cả 50 | com.locket.Locket | Đạt | Đạt | Đạt |
| 2.6.2 (688) | Mặc định 48 | com.locket.Locket | Đạt | Đạt | Đạt |
| 2.6.2 (688) | Tất cả 50 | com.locket.Locket | Đạt | Đạt | Đạt |
| 2.6.2 (688) | Đổi nhãn 49 | com.locket.Locket | Đạt | Đạt | Đạt |
| 2.6.2 (688) | Chẩn đoán 49 | com.locket.Locket.x0r | Không có nút | Chưa chạy | Chưa chạy |

Hai cấu hình 49 có cùng danh sách bản vá. Bản chẩn đoán hiển thị thông báo không thể đăng nhập. Giữ tên gói gốc khi cần đăng nhập. Hai cấu hình 50 thay mã phiên bản thành 2147483647. Không suy ra lý do từ phía máy chủ. Không nhập email, số điện thoại hoặc OTP, không tạo tài khoản. Chưa xác nhận hoàn tất đăng nhập, đăng ảnh hoặc tái hiện trên bản 2.5.2 .morphe của báo cáo. Giữ #297 mở.

Đã thử thêm màn hình tinh chỉnh Locket 2.6.2 mặc định trên máy ảo. Nhập 1209 Hz và bấm lưu, hộp thoại vẫn mở với dữ liệu đã nhập. Sửa về 120 Hz và lưu thành công. Đã gỡ ứng dụng và xóa máy ảo thử nghiệm.

## Kiểm tra tự động

- Trước sửa, công cụ đọc thông tin APK trả về None với minSdkVersion của aapt2 36.0.0. Sau sửa đọc cả sdkVersion và minSdkVersion. Công cụ scripts/verify_apk_matrix.py tìm aapt2 trong SDK hoặc nhận --aapt2 để đối chiếu manifest đầu ra với gói và phiên bản trong nhật ký. Dùng --device-api để kiểm tra tương thích thiết bị.
- Đạt trên hai APK Locket và Zalo 26.12.02 mặc định cho API 35. Từ chối đúng bản chẩn đoán .x0r khi yêu cầu gói gốc, máy API 31 với 2.6.2 và API 28 với 2.6.0.
- Báo cáo hỗ trợ trước đây ghi 2/2 ngay khi thiếu kết nối và luôn báo Telegram chưa cấu hình. Kiểm thử với mô-đun giả lập và tệp chỉ còn chú thích nay báo 1/3 và thất bại. Cây thật đạt 2/2. Không gửi báo cáo đến bất kỳ kênh nào.
- Nếu có hồi quy, hoàn tác thay đổi công cụ và kiểm thử trong đợt này. Giữ nguyên gói ứng dụng và khóa phát hành.
