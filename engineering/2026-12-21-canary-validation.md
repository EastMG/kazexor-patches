# Kiểm chứng gói thử nghiệm ngày 21/12/2026 (UTC)

[GitHub Actions 50870782065](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50870782065) đã tạo `patches-1.160.0-dev.3.mpp` từ `a606b37c30cf3a385576b03826dedbbbec0f031e`, chế độ `canary`. Đã kiểm tra mã nguồn ghi trong gói tải về, chế độ, danh sách SHA-256 và tính toàn vẹn ZIP. SHA-256 của tệp `.mpp` là `5e15470aab857e063b192ee38a5c8e67c4369d46e18a31ae763580e15c026da5`.

## Kiểm tra ứng dụng

`Morphe CLI patch --validate --unsigned` đạt 8/8 cấu hình. Từng lần chạy trả mã 0, tạo APK có dữ liệu và khớp từng tên trong `patches-list.json`, không lặp bản vá.

| Đầu vào | Đề xuất | Tất cả |
| --- | --- | --- |
| Zalo 26.12.02 | 60/60 | 65/65 |
| Locket 680 | 48/48 | 50/50 |
| Locket 684 | 48/48 | 50/50 |
| Locket 688 | 48/48 | 50/50 |

DEX của cả hai APK Zalo có nhánh xử lý `SocketException` và lời gọi `DriveTokenRecovery.retryRequest`. ADB không có thiết bị kết nối. Kiểm tra tải ảnh Drive trên HONOR và bản đồ trực tuyến trên Samsung vẫn ở mức `REAL_DEVICE_TEST_REQUIRED`. Chưa phát hành gói này.

## Giấy phép trên Windows

Với `core.autocrlf=true`, Git đổi bốn tệp giấy phép và thông báo sang CRLF. So sánh từng byte với `git show` xác nhận gói Linux đúng, nhưng `check_locket_credits.py` báo sai khi so với bản làm việc Windows. Đặt `text eol=lf` trong `.gitattributes` cho `LICENSE`, `NOTICE`, `THIRD_PARTY_NOTICES.md` và `licenses/Liquid-Glass-Android-MIT.txt`. Không thay đổi nội dung giấy phép, mã Android hay tiêu chí kiểm tra.

Sau khi xuất lại bằng `git -c core.autocrlf=true checkout-index` vào thư mục riêng, 8/8 tệp tương ứng trong `META-INF` khớp từng byte với Git và bản xuất Windows. `python -X utf8 scripts/check_locket_credits.py` với đường dẫn gói trên đạt, `python -X utf8 scripts/test_check_locket_credits.py` đạt 9/9. Để quay lui, hoàn tác phần `.gitattributes` của thay đổi này và xuất lại bốn tệp trong thư mục sạch. Lỗi so sánh trên Windows có thể xuất hiện lại.
