# Rà soát PR #355 ngày 20/12/2026

- Mốc rà soát ban đầu là 1bf4efab, nền dev 0292d277. Không thay đổi thẻ, tài sản, nội dung ghi chú phát hành hoặc trạng thái quy trình Release.
- Tái tạo bảng 375 phiên bản từ 373 tệp MPP lưu trong bộ nhớ đệm và hai gói dev.1, dev.2 của 1.159.1. Đối chiếu mã băm MPP và Locket MPE, sau đó kiểm tra GitHub, từng cây nguồn và các mục giấy phép trong [bảng đối chiếu](release-source-inventory.tsv).
- Đối chiếu lại 11 tệp cũ và 22 tệp hiện tại với bản lưu d7bef8e2. Cập nhật bốn dòng thống kê sau PR #356. Phép so khớp dòng không xác định tác giả.
- Gói cũ thiếu META-INF/LICENSE khi chạy kiểm tra mới. Sau thay đổi đóng gói, bốn kiểm thử thông báo và kiểm tra trực tiếp gói dựng đạt. Kiểm tra xuất bản nghiêm ngặt tiếp tục chặn Locket vì UNVERIFIED.
- Báo cáo #314 và #343 được người dùng xác nhận còn lỗi trên v1.159.1-dev.2. Không xem nhãn fixed-in-dev là bằng chứng khắc phục.
- Xem [phương pháp và giới hạn](../docs/LOCKET_PROVENANCE.md). Cần kiểm tra các đường xử lý tính năng, khả năng dựng lại và ghi công hiển thị trên thiết bị trước khi xem xét xuất bản.
