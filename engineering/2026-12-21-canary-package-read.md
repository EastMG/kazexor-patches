# Khôi phục quy trình dựng gói thử và gói quay lui

Nền 199445e6, PR #368. [Lần chạy 50870418117](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50870418117) thất bại khi phân giải app.morphe.patches 2.1.2. Quy trình không cấp quyền đọc GitHub Packages và không chuyển GITHUB_TOKEN vào bước Gradle như CI. Cùng lúc, máy cục bộ thiếu phụ thuộc và nhận HTTP 401.

Chỉ cấp quyền đọc nội dung và gói. Biến môi trường xác thực chỉ đặt cho bước dựng. Giữ checkout theo mã commit của lần chạy, không lưu thông tin xác thực, tắt bộ nhớ đệm Gradle của tác vụ. Không dùng khóa ký sản xuất. Không tạo thẻ hoặc bản phát hành.

Gói thử chỉ lấy tệp patches-<phiên bản>.mpp đúng phiên bản trong gradle.properties. Loại tệp nguồn, tài liệu và phiên bản cũ. Từ chối tệp thiếu, rỗng hoặc phiên bản không hợp lệ. Tạo SHA256SUMS với đường dẫn tương đối ngay trong thư mục tải về, bao gồm cả source-commit.txt và mode.txt. Sau khi tải cần đối chiếu mã commit với nhánh đã chọn, kiểm tra chế độ và chạy `sha256sum --check SHA256SUMS` trong thư mục giải nén. Mã băm không thay thế chữ ký phát hành.

Trước sửa 2/7 kiểm thử quy trình thất bại. Sau sửa 7/7 đạt. Chạy trực tiếp đoạn đóng gói bằng Git Bash với dữ liệu giả, đạt năm tình huống gồm canary, rollback, tệp rỗng, tệp thiếu và phiên bản sai. Đối chiếu độc lập cả ba mã băm. Xem PR để tra kết quả chạy thực và kiểm tra Morphe sau khi đẩy. Nếu có hồi quy, hoàn tác thay đổi quy trình trên nhánh sửa, không đổi lịch sử main hoặc thẻ phát hành.
