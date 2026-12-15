# Kiểm tra riêng tư và hồi quy ngày 15/12/2026

Mốc đối chiếu ban đầu là dev.7. Đã đồng bộ thêm thay đổi đến aed4a63f. Không sửa khóa ký hay nhánh ổn định.

- Messenger #245 và #246 cần kiểm tra trên máy báo lỗi. Dùng dữ liệu giả để thử khóa hội thoại trống, quá dài, đổi hội thoại, số chưa đọc về 0 và 900 hội thoại liên tiếp. Giới hạn bộ nhớ tạm không phải là kết quả đo RAM trên máy.
- Zalo #244 cần đối chiếu độ tương phản trên cả hai giao diện. Thử ghi nhật ký khi tắt và bật, mở ghi chú phát hành dài và chọn phông từ ứng dụng Tệp.
- Kiểm tra đường dẫn video, nguồn tài liệu và dữ liệu nhật ký. Chỉ dùng mã truy cập giả khi thử chuyển hướng HTTP.
- Kiểm thử trên máy phát triển không xác nhận mức tiêu thụ pin, thời gian khởi động hoặc hết treo trên thiết bị khác. Giữ các báo lỗi mở.
- Đối chiếu kết quả CodeQL với 87 cảnh báo trước đợt này sau khi GitHub quét xong. Không tắt quy tắc. Nếu có hồi quy, hoàn tác commit trên dev, chạy lại CI và đối chiếu chữ ký cùng SHA-256 trước khi dùng gói đã phát hành.
