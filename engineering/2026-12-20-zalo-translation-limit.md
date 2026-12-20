# Zalo · Thời gian chờ khi dịch tin nhắn

Một yêu cầu thử duy nhất với câu tự tạo gửi đến Google Dịch nhận HTTP 429 và trang HTML 1.103 byte. Không dùng tin nhắn của người dùng. Kết quả chỉ phản ánh kết nối thử, chưa xác định nguyên nhân của #314.

Hộp dịch tạm khóa thử lại và đổi ngôn ngữ khi nhận 429 hoặc 503 kèm Retry-After. Dùng số giây hoặc ngày HTTP, mặc định 60 giây nếu không đọc được hạn hợp lệ. Trong cùng tiến trình, mở lại hộp thoại và các tác vụ còn trong hàng đợi đều tuân theo hạn. Hết giờ không tự gửi. Cài đặt nêu rõ bên nhận nội dung là Google Dịch.

## Bằng chứng tại nền dev 8e7586a8

- PASS Gradle test, buildAndroid, checkAndroidApi (API 26), generatePatchesList. Báo cáo XML có 819 ca, không lỗi hoặc bỏ qua. Bốn ca hộp dịch dùng dữ liệu giả lập.
- PASS 31 lệnh Python của CI. Kiểm tra ghi công nghiêm ngặt bao phủ 505 nguồn, 202 tệp sửa từ nguồn khác, 115 bản vá, hai ứng dụng, không cảnh báo.
- PASS Morphe --validate cho cấu hình khuyến nghị và toàn bộ. Zalo 60/65, Locket 688 và 684 mỗi bản 48/50. Tập tên khớp danh mục ở cả sáu lượt. DEX Zalo khuyến nghị có đường gọi kiểm tra 429, Retry-After và đồng hồ elapsedRealtime.
- Gói thử cục bộ kazexor-pr368-translation-test.mpp có SHA-256 CBB244CF54C1321C0F4AF91B6B1BAC3C10AA62A1AA2A3B6514EAD5B26EE3FC15.
- PASS khởi động com.zing.zalo.clone ký thử v3, đã kiểm căn chỉnh. Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không sử dụng quyền root. Khởi động 1.538 ms, cùng tiến trình ở sáu lần đo trong 30 giây. Đã đối chiếu SHA-256 d397581d2922011c95366d9add92318886b47fcd386bcbe7afa8ad0a385583e9 và gỡ bản thử.
- MANUAL_TEST_REQUIRED cho thao tác dịch sau đăng nhập. REAL_DEVICE_TEST_REQUIRED trên máy nguyên bản không root.

Để quay lui, dùng git revert cho commit chứa mốc này rồi dựng lại từ trạng thái tương ứng ef3eadb4. Không thay khóa phát hành.
