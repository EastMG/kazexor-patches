# Drive — kết quả không đọc được sau khi thử lại

Nền `d0892a35`, liên quan #243. Khi lần đầu trả trạng thái 1 và lần thử lại không có trường trạng thái duy nhất, `intField` trả -1. Vòng lặp cũ dùng giá trị đó để tạo yêu cầu thứ ba với cờ buộc làm mới. Lần đầu gặp trạng thái âm vốn không thử lại. Áp dụng cùng nguyên tắc cho kết quả trong vòng lặp, trả nguyên đối tượng và tránh gửi yêu cầu hay thông báo lỗi xác thực dựa trên dữ liệu không xác định.

`unreadableRetryResultDoesNotTriggerForcedRefresh` thất bại trước sửa do nhận kết quả lần thứ ba. Sau sửa nhận đúng đối tượng thứ hai và số lần gọi bằng hai. `DriveAccountResultTest` đạt 17/17, không bỏ qua, trong môi trường Gradle riêng mô tả tại [mốc thử lại Drive](2026-12-21-drive-transport-retry.md). Cổng ghi công nghiêm ngặt đạt 508 nguồn, không cảnh báo. Xem kiểm tra toàn kho và mã băm gói mới trong PR #368. Gói `a606b37c` chưa chứa sửa đổi này.

Dữ liệu kiểm thử là giả lập. Chưa ghi nhận trạng thái âm trên thiết bị báo lỗi. `REAL_DEVICE_TEST_REQUIRED` cho tải ảnh trên HONOR Android 17. Có thể quay lui bằng cách dựng lại `d0892a35` mà không chuyển đổi dữ liệu.

## Đối chứng trên điện thoại Xiaomi

Xiaomi 22081212G, arm64-v8a, Android 15 API 35, OS3.0.3.0.VLFCNXM, bản vá hệ thống 2026-06-01. ADB chạy với UID 2000. Máy có `/system/bin/su`, không dùng lệnh nâng quyền và không suy rộng kết quả thành xác minh môi trường không root.

Ứng dụng thử `local.check.kxdrive368` không khai báo quyền, tự chạy Instrumentation, đưa nguyên `extensions/zalo.mpe` từ mỗi gói vào `classes2.dex`. Dùng cùng một chương trình thử và dữ liệu giả. Lần gọi đầu trả trạng thái 1, lần hai trả đối tượng không có trường trạng thái, lần ba nếu có trả trạng thái 0. Cả hai phiên bản đều giữ tài khoản giả, bỏ mã và tắt cờ buộc làm mới ở lần hai. Đã căn chỉnh, ký thử, xác minh v2/v3, đối chiếu SHA-256 sau khi cài, gỡ từng bản và xác nhận không còn gói thử. Không thay đổi Zalo hay Locket đang cài.

| Mã nguồn | Số lượt gọi | Giữ kết quả lần hai | Buộc làm mới lần ba | SHA-256 APK thử |
| --- | ---: | --- | --- | --- |
| `a606b37c` | 3 | Không | Có | `67058d905ab31a7afaf07c841f7b7a1fbd7ab62b435685f8d3c60cf800b4603f` |
| `8a7a718d` | 2 | Có | Không gọi | `53c12ea3cf908097b70138c3a98e1a726a93130f51944d9da3953748aa8fbf10` |

[GitHub Actions 50873476720](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50873476720) tạo `patches-1.160.0-dev.3.mpp` từ `8a7a718dc3e2431c9ee83923426a894edbd02dcf`, SHA-256 `a3823ae7f614ec3201858b48eba91b68ccb7d49e7359066bca6781893079c2d7`. Đạt 7/7 kiểm tra GitHub, kiểm tra giấy phép và 8/8 cấu hình Morphe như [ma trận trước](2026-12-21-canary-validation.md). Cả hai APK Zalo có nhánh trả về khi trạng thái âm. Chưa thử dịch vụ Drive thật hoặc tài khoản thật.
