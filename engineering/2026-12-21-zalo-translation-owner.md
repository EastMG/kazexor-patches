# Zalo 26.12.02 – giữ yêu cầu dịch theo tài khoản

Liên quan #314 và #343. Khi bấm Dịch, ứng dụng giữ văn bản nhưng trước đây chỉ kiểm tra cửa sổ, số thứ tự yêu cầu và công tắc. Ba kiểm thử thất bại trước khi sửa vì đổi tài khoản vẫn chạy tác vụ chờ, đăng xuất vẫn nhận kết quả và đổi ngôn ngữ có thể gửi lại nội dung cũ.

Ghi nhận tài khoản tại thời điểm bấm, so sánh khi mở hộp thoại, chạy tác vụ, nhận kết quả, đếm ngược, lấy lại tiêu điểm và thao tác trên các nút. Đóng hộp thoại nếu phát hiện thay đổi. Không lưu hay ghi nhật ký định danh. Nếu cả hai lần đều không đọc được tài khoản thì vẫn giữ hành vi dịch cũ. Không thể thu hồi yêu cầu đã gửi. Dấu trang chọn tệp trước khi xếp hàng ghi, chưa tái hiện ghi sai tài khoản.

## Bằng chứng

- PASS 12 kiểm thử hộp thoại, gồm bốn ca mới. Toàn bộ 919 kiểm thử Gradle đạt, không bỏ qua. Dựng Android, AnimalSniffer API 26 và 31 lệnh Python đạt. Kiểm tra ghi công nghiêm ngặt trên 508 tệp, 115 bản vá, không lỗi hoặc cảnh báo.
- PASS Morphe CLI 2.7.0 --validate khớp từng tên ở cả sáu cấu hình. Zalo 60/65 bản vá theo hai chế độ, Locket 688 và 684 mỗi bản 48/50.
- PASS máy ảo Android 17 API 37 Google Play x86_64 ngoại tuyến, quyền shell thông thường. Trên ZaloLauncherActivity, mở hộp thoại thật với văn bản tự tạo, giữ tác vụ, thay giá trị tài khoản giả A thành B trong bộ nhớ rồi chạy tác vụ. Cả hai bản đều xếp hàng, tự đóng cửa sổ và gọi bộ dịch giả 0 lần. Đã khôi phục giá trị ban đầu và đối chiếu SHA-256 trước khi gỡ gói thử.
- MANUAL_TEST_REQUIRED cho hội thoại sau đăng nhập và dịch vụ thật. REAL_DEVICE_TEST_REQUIRED cho chuyển tài khoản trên điện thoại. Chưa có máy vật lý kết nối trong lượt này. Giữ báo cáo mở.

## Mã băm SHA-256 và quay lui

| Gói thử | SHA-256 |
| --- | --- |
| kazexor-pr368-translation-owner.mpp | B56B066B2E4C10BCB9EB1473494CB732552F9E5E4569424797C1232AECA550F2 |
| com.zing.zalo đề xuất | 2DC4B42B6DFBF7621C3E86239DA17C209BDD148838FFBFC085CD552CD547FFFA |
| com.zing.zalo.clone đầy đủ | F4106066C0EE7F3F24175B19B7E1B2BE543A4EC6C25D41FC79FECB03CBD05932 |

Khi cần quay lui, dựng lại a0170965 trên nhánh thử. Bản đó chưa kiểm tra tài khoản trước khi dịch. Không thay đổi định dạng dữ liệu.
