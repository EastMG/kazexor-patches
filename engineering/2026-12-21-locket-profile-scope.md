# Locket – nhập và xuất cấu hình theo bản vá đã cài

Nền a23f0edf. Khi rà #348 đã tái hiện tình trạng báo nhập thành công dù không có mục nào dùng được. Báo cáo gốc có 48 bản vá và không nêu thao tác nhập, nên chưa thể quy toàn bộ lỗi cho cấu hình.

## Thay đổi

Sau khi kiểm tra tính hợp lệ của toàn bộ tệp, lọc các mục JPEG, cỡ chữ, tần số quét, chu kỳ tiện ích, mức thu phóng và bộ lọc phim theo bản vá đã cài. Dùng cùng bộ lọc khi xuất. Tệp chỉ chứa các trường tương thích cũ về màu, thu phóng hoặc phim không còn được coi là có thay đổi áp dụng được. Giữ hộp thoại mở để sửa nếu không có mục phù hợp. Không xóa lựa chọn lưu trên máy cho các bản vá vắng mặt. Kiểm thử khôi phục tần số quét đặt đúng điều kiện cài bản vá tần số ở cả bên xuất và bên nhập.

## Đối chứng Android 17

Máy ảo riêng Google Play API 37 x86_64 ngoại tuyến. APK tối giản chọn riêng JPEG, tự kèm Hub. APK đề xuất có 48 bản vá. Đặt sẵn 90 Hz, chữ 105% và chu kỳ 45 phút. Thử nhập riêng 60 Hz rồi nhập tệp có thêm JPEG 97, chữ 120% và chu kỳ 80 phút. Đọc kết quả từ kho cấu hình và hàm chọn chất lượng JPEG trong APK.

| Bản | Nhập riêng 60 Hz | Sau nhập hỗn hợp, Hz / % / phút | Xuất Hz | JPEG áp dụng |
| --- | --- | --- | --- | --- |
| 684 tối giản trước sửa | Nhận sai | 60 / 120 / 80 | Có | 97 |
| 684 tối giản sau sửa | Từ chối | 90 / 105 / 45 | Không | 97 |
| 688 tối giản sau sửa | Từ chối | 90 / 105 / 45 | Không | 97 |
| 684 đề xuất sau sửa | Nhận | 60 / 120 / 80 | Có | 97 |

Hai kiểm thử hồi quy thất bại trước sửa. PASS 55 ca LocketWindowPreferencesTest, tổng 930 kiểm thử Gradle không bỏ qua, biên dịch Android, AnimalSniffer API 26 và 31 lệnh Python. Ghi công nghiêm ngặt trên 508 nguồn và 115 bản vá không cảnh báo. PASS Morphe --validate đối chiếu từng tên ở Zalo 26.12.02 đạt 60/60 và 65/65, Locket 684 và 688 mỗi bản 48/48 và 50/50. Hai APK tối giản sau sửa cũng qua --validate.

## SHA-256 và quay lui

- 684 tối giản trước sửa 530EEF7D6D63597E2A00082A1746C4125EC45236B982F2C6FB2745620D82DCCD
- 684 tối giản sau sửa D793FE2736F238C8DF3A46D9933CF0A1157221967C41C6C88E91919CF16541A3
- 688 tối giản sau sửa 9918801CF209642209F4F2420E4636E53A81C62504E917BA4143C55D0E90FED1
- 684 đề xuất sau sửa 4043D3B17A8EB5A9F407462141F6A0210DB1B90AC2BB3FF7B6A8D9F357BA3001
- kazexor-pr368-profile-scope.mpp DBC7AB9C1CDF47253314BE7741C66A530A86967E5126D711E4CFA412F5D369EA

Đã căn chỉnh, xác minh chữ ký thử v3 và đối chiếu mã băm trước khi gỡ. REAL_DEVICE_TEST_REQUIRED trên realme Android 16. Giữ #348 mở. Khi cần quay lui, dựng lại a23f0edf và dùng bản sao cấu hình cùng tập bản vá.
