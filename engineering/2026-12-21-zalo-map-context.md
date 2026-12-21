# #375 — nhận diện đúng lớp cung cấp tài nguyên bản đồ microG

Nền 92cbba71, PR #368. Tiếp theo [kiểm tra trạng thái nhà cung cấp](2026-12-21-maps-provider-status.md). Không biết phiên bản GmsCore của người báo. Đã tái hiện một nguyên nhân khiến Zalo bỏ qua nhà cung cấp tương thích.

## Bằng chứng và thay đổi

Đối chiếu DEX của hai APK chính thức với hàm nạp bản đồ của Zalo 26.12.02. Cả hai dùng `org.microg.gms.maps.mapbox.utils.MapContext` trong `StylesKt`. Mã cũ chỉ dò hai tên không có `utils`. Bản 250932004 dùng tài nguyên của `com.google.android.gms` qua lớp cha. Bản thử nghiệm 250932006 khai báo `getAssets()` và dùng tài nguyên mô-đun mà `CreatorImpl.initV2` nhận từ Zalo. Kiểm tra tài nguyên đó sau khi khởi tạo, vì trước đó mô-đun chưa nhận được tài nguyên.

Ưu tiên đúng lớp được sử dụng. Chỉ dò tên cũ khi không tìm thấy lớp chính. Kiểm tra hàm công khai, không tĩnh, không trừu tượng và trả về `AssetManager`. Giữ kiểm tra chữ ký, thư viện native, kích thước trang, tài nguyên APK và đường dự phòng. Không đóng gói mã hay tài nguyên của GmsCore.

## Thử ngoại tuyến

Máy ảo Google Play Android 17 API 37 x86_64, trang 4096 byte, chế độ máy bay và tắt Wi-Fi. Kiểm tra SHA-256 của hai APK theo thông tin phát hành, xác minh chữ ký bằng apksigner và đối chiếu chứng thư đã ghim. Chạy instrumentation gọi bộ nạp thật của Zalo, kiểm tra đối tượng tạo bản đồ, ngữ cảnh được lưu và đọc byte đầu của `style-microg-normal-mapbox.json` qua chính MapContext sau khi khởi tạo microG.

| GmsCore | Trước sửa, đề xuất | Sau sửa, đề xuất | Sau sửa, đầy đủ |
| --- | --- | --- | --- |
| [250932004](https://github.com/ReVanced/GmsCore/releases/tag/v0.3.13.2.250932) | GMS hệ thống | GMS hệ thống | GMS hệ thống |
| [250932006](https://github.com/ReVanced/GmsCore/releases/tag/v0.3.13.3.250932) | GMS hệ thống | microG, đọc được tệp | microG, đọc được tệp |

Cả sáu lần đều tạo được đối tượng bản đồ. Không kết luận đã tải được ô bản đồ qua mạng. REAL_DEVICE_TEST_REQUIRED trên Samsung SM-A057F Android 15 với đúng phiên bản của người báo. Chưa thử máy có trang 16 KB. Giữ #375 mở.

Trước sửa thất bại 3/7 ca MapsMicroGTest. Sau sửa đạt 7/7, tổng cộng 946 kiểm thử Gradle không bỏ qua, dựng Android và AnimalSniffer API 26 đạt. 31 lệnh Python đạt, 508 nguồn không cảnh báo. Morphe --validate khớp từng tên Zalo 26.12.02 (60/65) và Locket 680, 684, 688 (48/50 mỗi bản).

## SHA-256 và quay lui

- GmsCore 250932004 — 62119f040d629a9cd3225f280649a464936730c6466cafb5b9dd5ded14269a65
- GmsCore 250932006 — 34dd6509f42d08775b6b19ccb97cebb592e7d18f73c0b7b126f57a16c2eb8d0f
- kazexor-pr368-maps-context.mpp — 7DEEDDD2D14F39854EB3B5A7131683AF3D5CB851D087F606021DA757E60B81CD
- Zalo đề xuất ký thử v3 — f29c935efeda1fe0acd902ac4be3c5baaaba7b7c5711e38093a0e11210964fd6
- Zalo đầy đủ ký thử v3 — f844ce408b4311699feece4e8280f7503f3b13980db9f37cf12b18837b06ac32

Nếu có hồi quy, dựng lại 92cbba71. Không đổi cấu hình đã lưu.
