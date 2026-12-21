# Đối chiếu Morphe ngày 21/12/2026

## Kết quả trên nền dev `dc91878a`

Bản ghi này thay thế kết luận về cây làm việc cũ bên dưới. [Bảng đối chiếu](../docs/PROVENANCE_AUDIT.md) bao phủ 115/115 khai báo. Chỉ dùng số thư theo tóm tắt của chủ kho.

| Thư | Kết quả kiểm tra | Giới hạn |
|---|---|---|
| 02 | PASS kiểm kê 50 Locket và 65 Zalo | BLOCKED xác nhận đa số nguyên tác. Có 10 mục có phần bổ sung cụ thể, 8 kết hợp, 34 kế thừa và 63 chưa rõ. |
| 04 | PASS ghi hướng xử lý theo từng nhóm trong bảng | BLOCKED xác nhận mọi phần kế thừa đều được sửa đổi đáng kể. Ưu tiên đưa sửa lỗi dùng chung về nguồn. Không gửi yêu cầu bên ngoài. |
| 08 | PASS đối chiếu từng khai báo với mô-đun, lịch sử hoặc nguồn liên quan | 72 mục có đối chiếu chức năng. Việc trùng tính năng không chứng minh sao chép và việc thiếu đối chiếu không chứng minh độc lập. |
| 10 | PASS giữ nguyên phạm vi hai ứng dụng | BLOCKED kết luận đủ điều kiện niêm yết. Giữ nguyên ghi công, giấy phép và điều khoản tên dự án Morphe. |

- `BLOCKED` trên máy — Gradle dừng khi tải plugin `app.morphe.patches` 2.1.2, HTTP 401. Chưa có bằng chứng kiểm thử, AnimalSniffer API 26 hoặc dựng mới từ lần chạy này.
- `PASS` trên gói phát hành `1.160.0-dev.3` có SHA-256 `654ca2dffb00633670113766d52bba58f207b8b257aa3a669f6d2bc10ddc380d`. Bộ xuất `PatchCatalogExporterKt` trong gói với Morphe Desktop 2.8.0 và Gson 2.14.0 tạo JSON khớp toàn bộ danh mục. Đã kiểm tra CRC và phiên bản manifest. Không có thay đổi nguồn bản vá hoặc phần mở rộng từ thẻ đến mốc kiểm tra.
- `PASS` trên cùng gói — Morphe `--validate --unsigned` áp dụng đúng danh sách mặc định cho Locket 2.6.2 (48/48) và Zalo 26.12.02 (60/60). Không cài lên hai gói chính trên 22081212G API 35. `REAL_DEVICE_TEST_REQUIRED` cho luồng sử dụng trên bản nhân riêng.
- `PASS` — 30 lệnh Python của CI, kiểm tra nội tuyến 115 mục và 115 liên kết khai báo, `node --check`, `npm test` (8/8), kiểm thử ma trận ở cả `cp1252` và UTF-8. Cổng nguồn gốc kiểm tra 506 tệp với 202 ghi công, không lỗi hoặc cảnh báo. Cổng hiệu năng đo gói phát hành 8.278.197 byte.
- Windows từng chuyển bốn thông báo sang CRLF. `.gitattributes` giữ LF để kiểm tra từng byte của thông báo trong MPP. Giữ phép kiểm tra không có bản vá phù hợp khi đưa sửa lỗi đầu ra Windows sang nền mới.
- Bản nháp trả lời giữ riêng trên máy. Không gửi thư. Không thay đổi `main`, thẻ hoặc bản phát hành. Chỉ xem xét chuyển sang `main` qua PR tự động sau 24–48 giờ theo dõi và rà soát.

## Hồ sơ trước khi đồng bộ, chỉ dùng để truy lịch sử

Phạm vi là thư mục làm việc `dev` tại `0292d277` và các thay đổi chưa commit. Số thư theo bản tóm tắt đã lược thông tin riêng tư của chủ kho. `PASS` chỉ xác nhận phần có bằng chứng. Thư 01 và 07 là sự kiện lịch sử do chủ kho cung cấp. Các commit nêu cùng hai thư đó chỉ chứng minh hoạt động trong kho. Không có kết luận về trạng thái niêm yết hiện nay.

| Thư | Kết quả | Bằng chứng và giới hạn |
| --- | --- | --- |
| 01 | PASS | Chủ kho xác nhận lần thêm đầu ngày 06/12. `8f170721` cập nhật `patches-bundle.json` cùng ngày. |
| 02 | BLOCKED | `262b1a14` xóa 144 mục rỗng, `04d76ba6` thu hẹp danh mục. `docs/provenance-registry.json` phân loại theo tệp, chưa chứng minh đa số bản vá là nguyên tác. |
| 03 | PASS | `04d76ba6`, `patches-list.json` và `README.md` cục bộ ghi 2 ứng dụng, nêu rõ phần camera, Aurora X0R và công cụ Zalo do KazeXor phát triển. |
| 04 | BLOCKED | `360a76d5`, `04d76ba6` và `AGENTS.md` quy tắc 9–13. Chưa có đối chiếu mức cải tiến và khả năng đóng góp ngược cho từng bản vá phái sinh. |
| 05 | PASS | `README.md` cục bộ có liên kết trực tiếp. `befa225e` và `.github/workflows/open_pull_request.yml` mở PR từ `dev` sang `main`. `AGENTS.md` quy tắc 27–28 ghi 24–48 giờ. Không có đợt hợp nhất trong lần này để kiểm tra thời gian chờ thực tế. |
| 06 | PASS | `ef7fd346`, `262b1a14`, `scripts/provenance_attribution_gate.py` và sổ cục bộ. Đã kiểm tra 202/202 tệp có dòng `Modified by` ngay sau nguồn. Quy tắc 11 tách nhãn phiên bản khỏi chứng cứ tác quyền. |
| 07 | PASS | Chủ kho xác nhận Morphe từng chấp nhận cách ghi công và xếp hàng. `ef7fd346` ghi nhận thay đổi đầu tệp, sau đó `262b1a14` khôi phục ghi công. |
| 08 | BLOCKED | `04d76ba6` bỏ các ứng dụng khác. `docs/PROVENANCE_AUDIT.md` ghi rõ cả hai ứng dụng còn dùng mã nguồn ngoài. Chưa đủ bằng chứng đánh giá từng bản vá. |
| 09 | PASS | `04d76ba6`, `patches-list.json`, `PATCHES.md` và `README.md` khớp 50 Locket Widget + 65 Zalo, không trùng cặp tên và gói. |
| 10 | BLOCKED | Không thêm ứng dụng trong lần này. `AGENTS.md` quy tắc 5–13 và `04d76ba6` giới hạn phạm vi. Chưa chứng minh toàn bộ phần giữ lại đáp ứng tiêu chí tự phát triển của Morphe. |
| 11 | PASS | `95e71b91` ghi nguồn cảm hứng của `CapCameraPhotoResolutionPatch.kt`, `7fc19aeb` xóa tệp. `c6c4d59e` bỏ điều khoản riêng. `NOTICE` và `docs/PROVENANCE_AUDIT.md` cục bộ khôi phục ghi công và rút tuyên bố độc lập tuyệt đối. Phạm vi là mã hiện tại, các gói cũ chưa thay đổi. |
| 12 | BLOCKED | `README.md`, `NOTICE`, `docs/PROVENANCE_AUDIT.md` và bản nháp ngắn đã có trên máy. Chưa công bố thay đổi, chưa xác nhận bản dựng mới hoặc kết quả xét duyệt. |

## Bằng chứng cục bộ

- Dùng các commit có sẵn ở `origin/dev` làm đối chiếu, không hợp nhất nhánh. `1bf4efab` bổ sung nguồn trung gian Zalo, `969da654` xác định ba tệp Zalo, `d6c2c6c3` xác định bảng tra `LocketPatchFeature.java`. Chỉ thay chú thích đầu bảy tệp, đồng bộ sổ với 201 tệp Zalo và 1 tệp Locket.
- `PASS` — 28 lệnh Python trong `.github/workflows/ci.yml` với `PYTHONUTF8=1`, gồm kiểm toán npm, nguồn gốc nghiêm ngặt và hiệu năng gói có sẵn (8.834.839 byte). Đoạn Python nội tuyến xác nhận 115 mục có mô tả. `node --check scripts/upstream_version_watch.mjs` và `npm test` đạt 8/8. Nhật ký nằm ở `build/local-compliance-20261221/`.
- `PASS` — Không có tệp `NUL`. Bản sửa trong `scripts/verify_apk_matrix.py` và kiểm thử `scripts/test_verify_apk_matrix.py` đã có trước phiên này. Đã kiểm tra lại với `cp1252` và UTF-8.
- `BLOCKED` — `.\gradlew.bat test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --no-daemon --console=plain` dừng tại `settings.gradle.kts` dòng 19 vì không phân giải được `app.morphe.patches` phiên bản `2.1.2`. GitHub Packages trả HTTP 401 khi lấy POM của plugin không kèm xác thực. Cả hai nguồn cấu hình cục bộ đều thiếu cặp thông tin xác thực và không tìm thấy plugin trong bộ nhớ đệm. Chưa chạy tác vụ Gradle, chưa tạo gói mới hoặc kiểm tra thiết bị trong phiên này.
