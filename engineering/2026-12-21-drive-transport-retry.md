# #243 — thử lại Google Drive sau khi đứt kết nối

Nền 74e1facb trên PR #368. Báo cáo ghi NetworkError ở trạng thái 4 trên HONOR Android 17 với hai tài khoản. Chưa biết yêu cầu gốc của người báo có buộc làm mới hay không.

## Nguyên nhân tái hiện được

Đối chiếu DEX Zalo 26.12.02. Hàm khởi tạo yêu cầu nhận lần lượt chuỗi mã, trạng thái, tên tài khoản và cờ buộc làm mới. Khi mã trống, ứng dụng yêu cầu mã qua nhà cung cấp. Khi còn mã và cờ buộc làm mới bật, ứng dụng có đường xóa mã trước khi yêu cầu lại. Đường thử lại khi lỗi mạng từng gửi nguyên đối tượng nên có thể lặp thao tác xóa. SocketException do kết nối bị ngắt cũng chưa được nhận diện khi bọc trong IOException.

Sau sửa, tạo yêu cầu thử lại cùng tài khoản, mã trống và cờ buộc làm mới tắt cho lỗi mạng. Không sửa yêu cầu gốc. Phân biệt hai trường bằng một đối tượng mẫu cục bộ với dữ liệu giả, không dựa vào ký tự @ hoặc thứ tự trường sau khi làm rối. Không gửi đối tượng mẫu. Bỏ qua thử lại khi không xác định được cấu trúc. Giữ cơ chế làm mới bắt buộc cho lỗi xác thực. Không thay đổi thời gian chờ, số lần thử hay luồng cấp quyền.

## Kiểm chứng

- Trước sửa, 2/15 ca DriveAccountResultTest thất bại ở bước kiểm tra cờ buộc làm mới và nhận diện lỗi kết nối. Sau sửa 16/16 đạt, gồm cả kiểm tra trạng thái 4, lỗi xác thực, tài khoản trống và yêu cầu không đúng cấu trúc. Dùng dữ liệu giả, không dùng tài khoản hoặc mã thật.
- Kiểm thử riêng bằng Gradle Java, Robolectric 4.18.1 và JUnit 4.13.2. Biên dịch lại DriveTokenRecovery và lớp kiểm thử từ mã nguồn, dùng các lớp phụ trợ của bản dựng trước. Đạt 31 lệnh Python. Cổng hiệu năng cục bộ chỉ thấy sản phẩm của lần dựng trước.
- BLOCKED khi dựng toàn kho tại máy này do thiếu bộ nhớ đệm app.morphe.patches 2.1.2 và GitHub Packages trả HTTP 401. Xem kết quả dựng Android, kiểm thử toàn kho và AnimalSniffer của đúng commit trên GitHub Actions. NOT_RUN cho Morphe --validate trên gói mới tại máy này. Không gán mã băm của gói cũ cho thay đổi này.
- REAL_DEVICE_TEST_REQUIRED trên HONOR WKL-AN20 Android 17 với Zalo 26.12.01, microG và hai tài khoản thử được phép. Chưa xác minh việc tải ảnh lên Drive. Giữ #243 mở. Khi cần quay lui, dựng lại 74e1facb. Không cần chuyển đổi dữ liệu.
