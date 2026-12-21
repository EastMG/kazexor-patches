# Zalo Maps và ba báo cáo mới ngày 21/12/2026 (UTC)

Nền 3b4c4de2, PR #368 vào dev. Đã đọc lại danh sách phân trang, 16 báo cáo mở. Ba báo cáo mới chưa có bình luận. Không đưa dữ liệu liên lạc hoặc nhật ký đầy đủ vào kho.

## #375 — Zalo 26.12.02, Samsung Android 15

Nhật ký cho thấy cầu nối Maps được gọi. Trình cung cấp bị bỏ qua vì MapContext không cung cấp getAssets() riêng và phía Zalo không mở được style-microg-normal-mapbox.json. Zalo chuyển sang thử GMS hệ thống. Nhật ký chưa chứng minh lý do bản đồ hệ thống không hiển thị. Giữ kiểm tra tài nguyên để tránh lỗi khi tải bản đồ, giữ kiểm tra chữ ký và căn lề thư viện.

Hai kiểm thử Robolectric API 35 thất bại trước sửa và đạt sau sửa. Phần cài đặt nay phân biệt đã chọn nhưng chưa kiểm tra, đã kết nối và không khả dụng trong phiên. Kiểm thử dùng môi trường không có trình cung cấp để đi đến cùng trạng thái dự phòng. Khi gói có khóa Maps riêng và chưa chọn thủ công, công tắc và lời nhắc khởi động lại cùng mặc định tắt microG như đường xử lý bản đồ. Không ghi đè lựa chọn đã lưu. REAL_DEVICE_TEST_REQUIRED trên SM-A057F với đúng phiên bản microG và cấu hình bản đồ. Chưa xác nhận bản đồ hiển thị.

## #374 — Locket

Thẻ v1.159.0-dev.2 chỉ khai báo AppTarget 2.6.0. Báo cáo ghi 2.6.2-ob1 với mã phiên bản 2147483647, không thể đồng nhất với bộ cài 688. Có 40 lần gọi hook và không có ngoại lệ trong đoạn trích. Cần kiểm tra một tính năng cụ thể trên đúng bộ cài và Xiaomi Android 14. Xem [kiểm tra trạng thái](2026-12-21-locket-preference-state.md). Không khẳng định mọi tính năng hoạt động dựa trên số lần gọi.

## #376 — Spotify

Trong v1.159.0-dev.2, evaluateDayNightScheduler ghi bật OLED_NIGHT_VEIL khi bộ lập lịch đang bật từ 22 giờ đến trước 6 giờ theo giờ máy. Không có nhánh khôi phục lúc sáng. Đây là một đường tự bật có thật, chưa biết người báo có bật lịch hay không. Có thể thử tắt lịch ngày đêm trước, tắt màn lọc OLED rồi mở lại ứng dụng. dev đã loại Spotify tại 04d76ba6. Không đưa lại mô-đun đã gỡ vào bản sửa này.
## Kiểm tra và quay lui

PASS 943 kiểm thử Gradle, không bỏ qua, dựng Android, AnimalSniffer API 26, 31 lệnh Python, 508 nguồn không cảnh báo. Morphe --validate khớp từng tên trên Zalo 26.12.02 (60/65) và Locket 680, 684, 688 (48/50 mỗi bản), lần lượt theo cấu hình đề xuất và đầy đủ. SHA-256 của kazexor-pr368-maps375.mpp là 75E69A69FF39D0B6D922E410B57F2630351A256086410D9066B4F361FB82D1FC. Nếu có hồi quy, dựng lại 3b4c4de2. Không cần chuyển đổi dữ liệu.
