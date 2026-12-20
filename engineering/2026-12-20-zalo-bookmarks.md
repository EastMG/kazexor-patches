# Zalo — lưu dấu và phản hồi khi dịch

Nền 6b5951a5. Đối chiếu #314 và #343, APK 26.12.02 (261202901). Chỉ dùng dữ liệu thử tự tạo. Chưa xác nhận thao tác trên hội thoại đã đăng nhập.

- Bốn kiểm thử thất bại trên mã cũ. Hai cuộc trò chuyện có cùng mã cục bộ gỡ nhầm dấu của nhau. Chuyển tài khoản khi ghi chưa xong làm mất trạng thái tạm thời. Không đọc được tài khoản thì dùng chung kho mặc định. Dữ liệu nhập lỗi có thể ghi đè kho bằng danh sách rỗng.
- So khóa trong phạm vi cuộc trò chuyện, bỏ qua mã giữ chỗ 0, gắn mỗi lần ghi với đúng tài khoản. Đợi kết quả thay tệp trước khi báo thành công. Giữ bản đã ghi gần nhất nếu ghi tệp tạm thất bại. Không đọc, ghi hoặc xóa kho mặc định khi thiếu định danh. Không di chuyển dữ liệu cũ giữa tài khoản.
- Tám kiểm thử kho và hai kiểm thử hộp dịch trên Robolectric API 35 đạt. Kiểm thử bấm qua bộ điều phối menu, mô phỏng lỗi ghi, chuyển tài khoản và thứ tự xóa rồi thêm. Dịch dùng hàm giả lập cục bộ, có thể thử lại cùng ngôn ngữ và bỏ qua yêu cầu đang xếp hàng sau khi đóng hộp thoại. Không gửi văn bản ra mạng. Chưa xác nhận dịch vụ dịch thật.
