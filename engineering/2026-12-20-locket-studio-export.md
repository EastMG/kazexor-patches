# Locket Studio · Bảo vệ ảnh nguồn khi lưu bản sao

Trên nền 81622516, thử nghiệm Robolectric API 35 dùng bộ cung cấp luồng giả và ảnh PNG tự tạo 32 × 21. Khi trả lại đúng URI nguồn cho thao tác lưu JPEG, mã cũ mở luồng ghi một lần. Không dùng ảnh thật. Đây là lỗi xuất bản sao cục bộ, chưa có bằng chứng liên hệ với lỗi đăng ảnh #278 hoặc #321.

Trong một phiên Studio, ghi nhớ địa chỉ của ảnh chính, ảnh ghép, bảng màu và video. Từ chối xuất JPEG hoặc video vào các địa chỉ này trước khi mở tệp, kể cả khi chỉ thay tham số truy vấn hoặc đoạn sau dấu thăng. Giữ ảnh, địa chỉ video và danh sách nguồn trong bộ nhớ khi Android tạo lại màn hình do đổi cấu hình. Không ghi ảnh vào Bundle hoặc tạo bản nháp tự động.

## Kiểm chứng

- PASS bài thử exportProtectsOriginalAndSurvivesRotation. Không mở luồng ghi vào nguồn trước hoặc sau khi tạo lại màn hình. Ghi sang địa chỉ khác, giải mã lại JPEG được 32 × 21.
- PASS 831 kiểm thử Gradle, không lỗi hoặc bỏ qua, dựng Android, kiểm tra API 26 và 31 lệnh Python. Kiểm tra nguồn gốc nghiêm ngặt đạt trên 505 tệp nguồn, 115 bản vá, không cảnh báo.
- SHA-256 của kazexor-pr368-studio368.mpp là 34E2C949B338D0EE6AF364F8FF07C2447BAA937B7F0A52001426DA482FCD481A.
- PASS Morphe --validate, từng tên khớp danh mục. Zalo 26.12.02 đạt 60/60 và 65/65. Locket 684 và 688 mỗi bản đạt 48/48 và 50/50.
- PASS bản nhân bản Zalo trên Xiaomi 22081212G Android 15 API 35 arm64-v8a có root, không dùng quyền root. Khởi động 1194 ms và giữ cùng tiến trình qua sáu lần đo trong 30 giây. Đối chiếu SHA-256 A4E9AF33FBD001EBF9280C4EACA16028D996E9EDD021BE15B0E377C2335BA901 trước khi gỡ.
- BLOCKED Locket trên Xiaomi. Cấu hình toàn bộ giữ tên gói gốc, đã chặn trước khi cài. Dựng riêng chế độ diagnostic với tên gói com.locket.Locket.x0r, phát hiện tên gói đã có trên máy nên không cài đè hoặc gỡ.
- PASS bản Locket diagnostic 2.6.2 (688) trên máy ảo riêng Android 17 API 37 Google Play x86_64 bản user. Căn chỉnh và xác minh chữ ký v3. Khởi động 2003 ms, cùng tiến trình qua sáu lần đo trong 30 giây. Đối chiếu SHA-256 A673C305201392C8DAF8807AD17D3B776CE41B1E7C535A1773F86696B16EE69C rồi gỡ. Không đăng nhập hoặc đăng ảnh.

## Giới hạn

Không bảo đảm khôi phục sau khi hệ điều hành kết thúc tiến trình. Các đường dẫn khác nhau cùng trỏ tới một tệp vật lý có thể không được nhận diện. Chưa thử xuất video khi xoay trên thiết bị thật. Quay lui bằng cách hoàn tác commit chứa mốc này và dựng lại từ 81622516.
