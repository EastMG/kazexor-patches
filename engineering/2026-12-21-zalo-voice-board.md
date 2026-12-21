# #270 — kiểm tra trạng thái bảng thoại Zalo trên Android 17

Mã b4030881, gói [kiểm tra bản đồ](2026-12-21-maps-provider-status.md). Mở rộng [kiểm tra thanh chuyển chế độ](2026-12-21-zalo-voice-layout.md) trên máy ảo Google Play x86_64 API 37 ngoại tuyến. Dùng lớp VoiceBoardView và thanh VoiceRecordSwitchModeView của chính Zalo 26.12.02. Tách thanh khỏi bố cục gốc để hiện trong cửa sổ thử, nối trình nghe của bảng và mô hình trạng thái thật với dữ liệu hội thoại giả. Đọc cờ mà hàm nhận thay đổi của bảng so sánh trước mỗi lần cập nhật. Không thu âm, không gửi tin.

Lần thử đầu thiếu tham chiếu yếu của mô hình đến phía hội thoại, phát sinh ngoại lệ sau khi cập nhật. Hộp thoại System UI không phản hồi cũng che cửa sổ. Sau khi khởi tạo tham chiếu yếu rỗng cho phiên không có hội thoại và chọn chờ System UI, xác nhận cửa sổ thử nhận tiêu điểm. Không thay đổi mã ứng dụng để đạt kết quả.

| Cấu hình | Hai ACTION_CLICK qua UiAutomation | Nút trợ năng | Trạng thái mô hình |
| --- | --- | --- | --- |
| Đề xuất | thành công cả hai | bật → tắt → bật | bật → tắt → bật |
| Đầy đủ | thành công cả hai | bật → tắt → bật | bật → tắt → bật |

Cả hai lần thanh đều có nhãn sau khi xuất hiện muộn. Chỉ tính kết quả khi tìm được nút trong cây trợ năng. Không tính thao tác trực tiếp lên View. MANUAL_TEST_REQUIRED cho TalkBack đọc thành tiếng và luồng ghi âm thực trong cuộc trò chuyện. REAL_DEVICE_TEST_REQUIRED vì ADB không có điện thoại. Giữ #270 mở.

APK ký thử v3, kiểm tra SHA-256 trước khi gỡ cả hai gói và hai bộ thử. Đã tắt máy ảo. Không cần quay lui mã ứng dụng cho mốc kiểm thử này.

- Đề xuất 772A337F9EDC29137B797163C316D1320F8C976932853132226A3C113314F0B2
- Đầy đủ 0BF4F909F11028CCC8E879FF9C3927AAD772C792A55CCF5C6B7EFC1D839DB1EE
