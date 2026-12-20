# Zalo 26.12.02 • Nhận diện dấu trang khi tin nhắn đồng bộ

Nền 4a5968fd. Khi kiểm tra #314 và #343, đã xác nhận hai trường clientMsgId và globalMsgId qua hàm xuất JSON của MessageId trong APK. Trước sửa, menu chỉ dùng mã máy chủ ngay khi có mã này. Dấu đã lưu bằng mã cục bộ không được nhận ra. Hai người gửi trùng mã cục bộ trong một nhóm còn có thể gỡ nhầm dấu của nhau.

Dùng cùng cách đối chiếu cho nhãn và thao tác bấm. Ưu tiên dấu khớp mã máy chủ trong cuộc trò chuyện. Khi chưa có dấu đó, tìm khóa cục bộ theo mã người gửi và mã trên máy. Chỉ nhận lại khóa cục bộ kiểu cũ nếu người gửi, thời gian và nội dung cùng khớp. Không tự động xóa bản trùng cũ. Nếu mã người gửi bị thiếu ở cả hai tin, không thể dựa vào mã này để phân biệt. Giữ nguyên cách lấy khóa của công cụ ghi âm. Thay tệp bằng Files.move nguyên tử trong cùng thư mục vì File.renameTo không thay được tệp đã tồn tại trên máy Windows chạy kiểm thử.

## Kiểm chứng

Hai ca mới thất bại trước sửa. Sau khi chuẩn hóa thao tác thay tệp, kết quả sai trên Windows trùng với Android. Đạt 15 ca kho dấu gồm kiểm tra khóa cũ, chuyển tài khoản và đọc lại từ đĩa.

Máy ảo Google Play Android 17 API 37 x86_64 ngoại tuyến. Dùng lớp tin nhắn và MessageId thật, mã tài khoản và nội dung tự tạo. Đọc nhãn do appendAll tạo, gọi handleClick rồi chờ hàng đợi ghi hoàn tất. Trong tài khoản A đánh dấu một tin, bổ sung mã máy chủ rồi bấm lại. Trong tài khoản B đánh dấu lần lượt hai tin trùng mã trên máy nhưng khác người gửi, bổ sung mã máy chủ cho tin thứ hai rồi bấm lại.

| APK | Số dấu A | Số dấu B | Nhãn trước 5 lần bấm |
| --- | --- | --- | --- |
| Đề xuất trước sửa | 1 → 2 | 1 → 0 → 1 | Thêm, thêm, thêm, gỡ, thêm |
| Đề xuất sau sửa | 1 → 0 | 1 → 2 → 1 | Thêm, gỡ, thêm, thêm, gỡ |
| Đầy đủ nhân bản sau sửa | 1 → 0 | 1 → 2 → 1 | Thêm, gỡ, thêm, thêm, gỡ |

APK ký thử v3 sau sửa có SHA-256 09DE66308B6F85FCF83DC537E734ACC58C075E0EFACE59E22D6E8332C6A43160 và 66A57BFE2E9F8935A25EE31B3DC74428365EFFFCC11535B20E1E0B2FD339E24E. Đã đối chiếu mã băm trước khi gỡ. REAL_DEVICE_TEST_REQUIRED cho nhấn giữ và đồng bộ sau đăng nhập, nhất là 26.12.01 và MagicOS. Chưa xác định đây là nguyên nhân của toàn bộ báo cáo.

Đạt 940 kiểm thử Gradle, không bỏ qua, dựng Android, AnimalSniffer API 26 và 31 lệnh Python. Ghi công đạt 508 nguồn không cảnh báo. Morphe --validate khớp từng tên trên Zalo 26.12.02 (60 và 65), Locket 684 và 688 (48 và 50 mỗi bản). Gói kazexor-pr368-bookmark-id.mpp có SHA-256 B2FAA39D22C0B93A5AB4352A29400AD08BA85DD6FDD41B262C7A4C4661C9F9E2. Khi cần quay lui, dựng lại 4a5968fd. Bản cũ vẫn đọc được kho nhưng không nhận khóa cục bộ mới từ menu.
