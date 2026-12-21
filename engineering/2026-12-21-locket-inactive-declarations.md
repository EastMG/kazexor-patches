# Locket — loại tám khai báo không thể kích hoạt

Nền `58dd9ff0`, đã đồng bộ dev `254035a3`. Báo cáo #348, #329, #291 và #374 có mô tả tính năng không hoạt động. Không quy mọi triệu chứng cho cùng một lỗi. Gói đã phát hành `v1.160.0-dev.4` vẫn có 115 khai báo. Thay đổi này chỉ nằm trên nhánh sửa, 42 Locket và 65 Zalo. Không thay đổi quyền tài khoản, đăng nhập, mã sản xuất hay bản phát hành cũ.

## Bằng chứng

[Bảng kiểm kê trước sửa](https://github.com/k4z3x0r/kazexor-patches/blob/58dd9ff0/engineering/patch-runtime-review.tsv) xếp tám mục dưới đây vào nhóm ẩn. Kiểm tra `LocketSettings.hasLiveControl` và `isActive` tại mốc đó cho thấy dù chọn bản vá và lưu giá trị bật, cả tám đều trả về không hoạt động. `markLocketFeatureApplied` chỉ đăng ký mã khi khởi động. Bảy khai báo chỉ đăng ký mã bên cạnh phụ thuộc Hub. Riêng TLS còn chèn một nhánh kiểm tra nhưng điều kiện luôn tắt. Không bật các đường xử lý ẩn.

| Mã cũ | Kết quả đối chiếu |
| --- | --- |
| `EMAIL_LOGIN` | Không điều khiển màn hình đăng nhập bằng email. Giữ hành vi gốc của Locket. |
| `UPDATE_BYPASS` | Không loại bỏ yêu cầu cập nhật. Mục đóng gói Play Store riêng vẫn giữ nguyên. |
| `GOLD_SUITE` | Không xác lập quyền Gold hay bảo đảm hiển thị huy hiệu. |
| `RECALL_VAULT` | Không có thao tác lưu trữ nội dung thu hồi được kích hoạt. |
| `SCREENSHOT_PII` | Không có xử lý che email hoặc số điện thoại. Không dựa vào mục này để bảo vệ ảnh chụp. |
| `GHOST_MODE` | Không bảo đảm ẩn trạng thái xem hoặc nhập. |
| `TLS_INTEGRITY` | Bỏ nhánh chèn không hoạt động, giữ nguyên kiểm tra chứng chỉ của ứng dụng. |
| `TORCH_MIC` | Không có thao tác điều khiển đèn và mic từ mục này. |

Giữ 36 công tắc và 6 mục gồm Hub, đổi nhãn, dọn ảnh đệm, đa cửa sổ, ô cài đặt nhanh và tùy chọn đóng gói Play Store. Không đổi mã tùy chọn được giữ. Bỏ qua mã đã rút hoặc không nhận diện khi đếm bản vá. Không xóa dữ liệu đã lưu. Đồng bộ mô tả dọn ảnh đệm với thao tác thủ công. Không coi bước kiểm tra có công tắc là bằng chứng tính năng hoạt động trọn vẹn.

## Kiểm thử và quay lui

Hai ca mới thất bại trên nền cũ. Sau sửa đạt 18/18 `LocketIndependentExtensionTest` trong Gradle riêng với các lớp phụ trợ của bản dựng trước và `org.json:json:20240303` trước Android SDK trên đường dẫn lớp chạy thử. Cổng ghi công đạt 508 nguồn và 202 ghi công, không cảnh báo. Kiểm tra danh mục, gói thực, CI và thiết bị ghi trên PR #368. Khi cần quay lui, dựng lại `58dd9ff0`. Không phục hồi tám mục chỉ dựa trên tên hoặc số lượng. Muốn đưa từng mục trở lại cần chứng minh có xử lý thực, kiểm tra trạng thái bật, tắt, tạm dừng và xác nhận trên ứng dụng tương ứng.

## Đối chiếu sau khi dựng `2caa9aa4`

[Lần chạy 50879848225](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50879848225) tạo gói thử SHA-256 `3932c5073fffc54486f4db2901bea0dbebf271c3aa9a48f283ff297b018b36a4`. Xuất lại JSON bằng `PatchCatalogExporterKt` trong gói và dùng chính tệp xuất để đồng bộ danh mục. Morphe khớp từng tên trên Zalo 26.12.02 (60 đề xuất, 65 đầy đủ), Locket 680, 684, 688 (40 đề xuất, 42 đầy đủ). Kiểm tra ZIP, SHA-256 và giấy phép đạt.

Lặp lại [thử nghiệm Xiaomi](2026-12-21-locket-xiaomi-gallery.md) trên hai bản chẩn đoán. Mỗi bản đọc được 40 mã khi chạy, khôi phục đủ ba tệp JPEG, giữ nguyên nguồn và cho kết quả 83, 98, 83 khi tạm dừng, tiếp tục, tắt. SHA-256 APK 684 là `0e2f4157ab9db45e77bf9d00235156307c68b1726ed88098a2f872b80dde3fdf`, APK 688 là `978bc6bf1b4e4f04781b29c0d48cda6b1e18f4ba8ce14efd9c2a629a731bb375`. Đã gỡ gói thử. Không xác nhận đăng nhập hay gửi ảnh qua mạng.

CI phát hiện 14 liên kết đến tên đã rút, số lượng cũ ở bảng so sánh và kiểm thử tên, cùng gói ngôn ngữ chưa cập nhật. Giữ tiêu chí kiểm tra, sửa danh mục đối chiếu theo hành vi và tạo lại bảng 91 chuỗi × 60 ngôn ngữ. Kiểm thử riêng đạt 18/18 ca chức năng và 3/3 ca ngôn ngữ. Các chuỗi mới chưa được người bản ngữ duyệt. Ma trận Locket còn 13 đối chiếu có hành vi cụ thể, 63 ngoài phạm vi và 33 chưa chứng minh tương đương. Trạng thái BLOCKED được giữ riêng, không tính là đã triển khai. Chưa xác nhận đa số nguyên tác hoặc quyền niêm yết Morphe.
