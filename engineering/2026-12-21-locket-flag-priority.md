# Locket — lựa chọn giao diện trùng với công tắc riêng

Nền 2b7ff368, nhánh codex/main-repair, PR #368. Phạm vi liên quan #348 và #329, chưa xác nhận nguyên nhân toàn bộ báo cáo.

## Lỗi và quyết định

Khi công tắc riêng đang bật, resolveUiFlag trả về true trước khi đọc lựa chọn Tắt của Flag Lab cho Xoay camera hoặc Xem nhanh. Kiểm thử hồi quy thất bại trên mã cũ. Số tùy chọn đã lưu chỉ cập nhật sau khi đóng và mở lại màn hình.

Ưu tiên giá trị true hoặc false đã chọn khi Flag Lab được cài và đang hoạt động. Nhãn và bộ đếm tính năng dùng trạng thái có hiệu lực. Chạm dòng đang chịu tác động mở lựa chọn để quay về công tắc riêng. Tắt Flag Lab hoặc xóa giá trị ghi đè khôi phục lựa chọn cũ. Khi tạm dừng toàn bộ, trả nguyên giá trị Locket cung cấp. Không thay khóa, không bật thêm mặc định. Locket phải đọc lại cấu hình để áp dụng vào màn hình gốc.

## Bằng chứng

- PASS 890 kiểm thử Gradle, không bỏ qua, dựng Android, AnimalSniffer API 26, 31 lệnh Python. Kiểm tra ghi công 507 nguồn, không cảnh báo.
- PASS Morphe --validate khớp từng tên trên Zalo 26.12.02 (60 đề xuất, 65 đầy đủ), Locket 684 và 688 (48 đề xuất, 50 đầy đủ mỗi bản).
- PASS kiểm thử giao diện API 33, 35 và 36. Trên máy ảo Android 17 API 37 x86_64 Google Play, dùng instrumentation kiểm tra riêng cả hai dòng trên hai APK đề xuất. Cài công tắc riêng bật và Flag Lab tắt mục tương ứng. Mỗi lần đều thấy OFF, giá trị false, hộp thoại đang chọn dòng 2 tính từ 0. Chạm dùng lại công tắc riêng cho kết quả ON, true, xóa đúng khóa ghi đè, số lựa chọn về 0 và giữ nguyên công tắc đã lưu.
- BLOCKED trên Xiaomi 22081212G Android 15 có sẵn com.locket.Locket.x0r, không cài đè. REAL_DEVICE_TEST_REQUIRED cho camera và lịch sử sau đăng nhập. Chưa xác nhận dịch vụ bên ngoài hay tài khoản thật.

## SHA-256 và quay lui

- kazexor-pr368-locket-flags.mpp — AD0639AB0CDC421463C4E3D89C13DC5BBEB6EA0B11969A93B0688541EED372A8
- APK 684 ký thử v3 — 190678AB88957C7AA258A0B9C2B87D73B2B919DC6FF03472D64715ADBB9FF01A
- APK 688 ký thử v3 — D033ACFD0417332103D192620530C9AA37CB9720736035B947DC2AB86B87F968

Đã đối chiếu mã băm trước khi gỡ. Nếu có hồi quy, dựng lại 2b7ff368. Không cần chuyển đổi dữ liệu cài đặt.
