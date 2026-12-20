# Kiểm tra Locket và Zalo ngày 20/12/2026

Mốc dev c5f2eb3b, gói đối chứng v1.159.1-dev.5. Dùng Morphe Desktop 2.7.0-dev.5 với --validate trên gói tải về và gói dựng lại sau sửa. Danh sách áp dụng trùng danh mục ở cả sáu cấu hình cho mỗi gói.

| Bộ cài | Mặc định | Đầy đủ |
| --- | --- | --- |
| Locket 2.6.2 (688) | 48/48 | 50/50 |
| Locket 2.6.0 (684) | 48/48 | 50/50 |
| Zalo 26.12.02 | 60/60 | 65/65 |

## Lỗi tái hiện được

Ba kiểm thử Locket thất bại trước sửa. Lối tắt mở cài đặt trước khi kiểm tra PIN, bản sao cấu hình thiếu giờ yên lặng và cờ giao diện, cấu hình sai có thể ghi đè công tắc. Giữ PIN và trạng thái khóa riêng trên thiết bị. Kiểm tra thêm việc đọc lại 17 công tắc sau khi xóa bộ nhớ đệm trong tiến trình thử.

Một kiểm thử Zalo thất bại khi màn hình cũ đang đóng và màn hình mới nằm trong ContextWrapper. Ưu tiên màn hình còn hoạt động khi điều phối menu. Chưa xác nhận đây là nguyên nhân duy nhất của #314 và #343.

Sau sửa, Gradle đạt 37 kiểm thử bản vá, 24 Locket và 702 Zalo, không bỏ qua. Dựng Android và AnimalSniffer API 26 đạt.

## Phạm vi thực nghiệm

Trên Xiaomi 22081212G Android 15 API 35 có root, chạy hai ứng dụng thử riêng không yêu cầu quyền, ký v3 và gỡ sau kiểm tra. Dùng MPE của bản dựng cục bộ. Locket qua 17 chu trình bật, tạm dừng, tiếp tục và tắt, kiểm tra JPEG, thông báo, giờ yên lặng, cờ giao diện, cấu hình sai và loại PIN khỏi bản sao. Zalo dùng dữ liệu giả, thêm và bỏ đánh dấu, mở hộp thoại dịch, điều phối và đóng menu.

Theo [kiểm kê](patch-runtime-review.tsv), Locket có 17 công tắc, 6 mục thao tác hoặc thay đổi tĩnh và 27 mục ẩn. Chưa chứng minh 115 hiệu ứng trong ứng dụng thật. Không bật công tắc thiếu xử lý. Không đóng các báo cáo #348, #329, #314 hoặc #343 từ kết quả mô phỏng.

Đối chiếu tài sản, chứng thực và SHA-256 theo [quy trình phát hành](../docs/RELEASE_CHECKLIST.md). Nếu có hồi quy, giữ bản đối chứng dev.5, sửa trên dev và phát hành lại theo quy trình.
