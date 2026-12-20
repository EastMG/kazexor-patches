# Locket • Lối vào cài đặt khi chuyển màn hình nhanh

Nền 77b538e0. Trong lúc kiểm tra #348, phát hiện bộ theo dõi bỏ qua thay đổi cuối trong khoảng 350 mili giây. Nếu không còn lượt bố cục khác, nút Hub có thể vắng mặt trên màn hình cài đặt hoặc còn trên camera. Lượt kiểm tra đã xếp hàng cũng có thể chạy khi cửa sổ tạm dừng.

Giữ tối đa một lượt chờ trên mỗi cửa sổ, đọc bố cục mới nhất khi đến hạn theo đồng hồ đơn điệu. Gỡ bộ theo dõi và hủy lượt chờ lúc tạm dừng hoặc hủy Activity. Khi trở lại, kiểm tra ngay và đăng ký lại. Tham chiếu yếu tránh giữ Activity qua giá trị trong WeakHashMap.

## Bằng chứng

Bốn ca Robolectric thất bại trước sửa, đạt sau sửa. Ba ca chuyển màn hình trên API 33, 35 và 36. Một ca tạm dừng rồi trở lại trên API 35.

Máy ảo Google Play Android 17 API 37 x86_64 ngoại tuyến, không đăng nhập. Dùng APK đề xuất ký thử v3. Thêm TextView thử vào cửa sổ MainActivity của Locket, đổi tiêu đề hai lần cách nhau khoảng 55 mili giây rồi đọc thẻ của mục cài đặt sau 530 mili giây. Đích lần lượt là cài đặt, camera, cài đặt, camera.

| APK | Nút quan sát được | SHA-256 APK thử |
| --- | --- | --- |
| 684 trước sửa | ẩn, ẩn, ẩn, hiện | 4043D3B17A8EB5A9F407462141F6A0210DB1B90AC2BB3FF7B6A8D9F357BA3001 |
| 684 sau sửa | hiện, ẩn, hiện, ẩn | B3F0A971D645BEF24EE8D99922481B9782F4162006687F48E29DC11B2017B9BA |
| 688 sau sửa | hiện, ẩn, hiện, ẩn | 21BB4FF826420F6D4405F14D4D1C90D31531ED487B606F30CEEA9150BA8B359E |

Đã đối chiếu mã băm và gỡ các gói thử. REAL_DEVICE_TEST_REQUIRED cho giao diện thật sau đăng nhập trên realme Android 16. Chưa xác định nguyên nhân toàn bộ triệu chứng #348.

Đạt 934 kiểm thử Gradle, không bỏ qua, dựng Android, AnimalSniffer API 26 và 31 lệnh Python. Ghi công đạt 508 nguồn không cảnh báo. Morphe --validate khớp từng tên trên Zalo 26.12.02 (60 và 65), Locket 684 và 688 (48 và 50 mỗi bản). Gói kazexor-pr368-settings-watch.mpp có SHA-256 0E08C2422B8C8D33B8F8D55202A06BA886A83FF1FE1FA26CC37F685AFF62F14B. Nếu có hồi quy, dựng lại 77b538e0.
