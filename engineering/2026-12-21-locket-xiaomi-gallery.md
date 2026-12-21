# Locket trên Xiaomi Android 15 — ảnh đệm và trạng thái công tắc

Đối chứng #278, #321, #282, #348 và #374 trên Xiaomi 22081212G arm64-v8a, Android 15 API 35, OS3.0.3.0.VLFCNXM, tiếng Việt. Thử bằng ADB shell, không dùng quyền root. Máy có `su`, chưa xác nhận môi trường không root. Không đăng nhập hoặc thay thế Locket chính.

Dùng gói `8a7a718d` từ [lần chạy 50873476720](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50873476720) với SHA-256 `a3823ae7f614ec3201858b48eba91b68ccb7d49e7359066bca6781893079c2d7`. Morphe `--validate` khớp tên 48 bản vá mặc định và `Locket Custom Launcher Label` ở chế độ `diagnostic` trên từng bản. Cài riêng `com.locket.Locket.x0r`. Căn chỉnh 4 byte, ký thử và kiểm tra v3, đối chiếu SHA-256 trên máy rồi gỡ từng APK thử.

| APK | SHA-256 |
| --- | --- |
| 2.6.0 (684) | `58ef46c13bff916caa4846463802dd2f03ae10c9c88cefcde661040336d15ffb` |
| 2.6.2 (688) | `fc0fba20633bc702c7e50be5910a026629c0232b15fd971f8fac08d771820525` |
| Instrumentation kiểm tra hai bản | `274259aa90077dbb794604d95dc8eb219c2d985a15537521348b11dab0bb4b9f` |

## Kết quả ở cả hai bản

- Lặp lại [phép thử ảnh đệm](2026-12-21-locket-jpeg-header.md) với ảnh giả 1200 × 1100, Random(368), chất lượng nguồn 95. Gọi hàm chuẩn bị ảnh của ứng dụng với kích thước 1020, chất lượng 92 và bật lọc EXIF. Sau khi thay tệp bằng tệp rỗng, tệp cắt còn 389.782 byte hoặc tệp 779.565 byte mất nội dung giữa hai dấu JPEG, cả ba lần đều phục hồi đúng từng byte. Mã băm nguồn không đổi và thư mục đệm còn một tệp.
- Mở trực tiếp `LocketSettingsActivity` của gói thử bằng ADB. Đọc được 48 tính năng. Khi sửa tùy chọn qua SharedPreferences, mức nén lần lượt là 91, 83 khi tạm dừng và 98 khi tiếp tục. Gọi `performClick` trên các nút tiếng Việt, quan sát nhãn Chất lượng JPEG đổi từ BẬT sang TẠM DỪNG, BẬT rồi TẮT. Mức nén tương ứng sau ba lần bấm là 83, 98, 83. Đọc lại tùy chọn đã tắt trong kho của tiến trình thử.
- Lần chạy công cụ đầu tiên dùng sai tên lớp của 688 trên 684 và không tìm thấy cửa sổ khi khởi chạy từ nền. Đã dùng lớp tương ứng từng bản và mở màn hình bằng lệnh `am start -W` trước khi lấy các kết quả trên. Không thay đổi mã ứng dụng.

`REAL_DEVICE_TEST_REQUIRED` cho gửi và nhận ảnh trên bản 682, phiên người dùng trên realme Android 16 và bản 2.6.2-ob1 trên Xiaomi Android 14. Chưa kiểm tra máy chủ, đăng nhập hoặc lối vào từ hồ sơ. Giữ các báo cáo mở. Không có thay đổi cần quay lui trên thiết bị.
