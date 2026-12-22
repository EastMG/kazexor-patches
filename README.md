<a id="kazexor-patches"></a>

<div align="center">

![KazeXor Patches](.github/brand/banner.png)

<details>
<summary>Aurora X0R</summary>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/kazexor-banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset=".github/assets/kazexor-banner-light.svg">
  <img alt="KazeXor Patches — Non-Root Android Patch Suite" src=".github/assets/kazexor-banner-dark.svg" width="100%">
</picture>

</details>

<br/>

[![Add to Morphe](https://img.shields.io/badge/ADD_TO_MORPHE-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0-or-later](https://img.shields.io/badge/License-GPL--3.0--or--later-1F6FEB?style=for-the-badge)](LICENSE)
![85 patches · 3 apps](https://img.shields.io/badge/85_patches-3_apps-10B981?style=for-the-badge)

**Non-root Android patch suite compatible with Morphe · Three candidate applications · Transparent GPL-3.0 provenance**

[Tiếng Việt](#tieng-viet) · [English](#english) · [Patch Catalog](PATCHES.md) · [Research KB](research/INDEX.md) · [Discussions](https://github.com/k4z3x0r/kazexor-patches/discussions)

</div>

---

<a id="tieng-viet"></a>

## Tiếng Việt

[Tra cứu bản vá](https://k4z3x0r.github.io/#android) · [Lộ trình](ROADMAP.md) · [Tài liệu](https://k4z3x0r.github.io/#docs)

**KazeXor Patches** là bộ bản vá Android không cần root tương thích Morphe, kết hợp các tính năng phát triển riêng của KazeXor với các bản vá phái sinh GPL-3.0/MIT từ cộng đồng, đi kèm trung tâm cấu hình **Aurora X0R** tích hợp ngay trong cài đặt từng ứng dụng.

Bản thử nghiệm gồm Aurora, công cụ chỉnh ảnh Locket, kho tin nhắn Zalo và công cụ EXIF của Photos. Netflix đang cách ly vì bản sao tự thoát trên Android 15.

### Tình trạng phát hành

[Đối chiếu nguồn](docs/PROVENANCE_AUDIT.md) ghi riêng 200 mục cũ và 85 mục đang xét. Đã cách ly hai mục đổi tên và biểu tượng của Zalo và Photos để rà soát phần kế thừa từ Nezumi. Chưa phát hành gói này.

[Bảng tra tính năng Locket](engineering/2026-12-20-locket-current-lineage.md) kế thừa mã của RyuuseiAkira theo GPLv3. Tra cứu [mã nguồn và SHA-256 theo từng phiên bản](engineering/release-source-inventory.tsv). Các bản đã công bố vẫn giữ nguyên tệp tải về.

Đối chiếu tên gói và phiên bản APK trong [bảng tương thích](#ung-dung-ho-tro), sau đó [kiểm tra tệp tải về](docs/PATCHES.md).

- [Phiên bản APK dùng để đối chiếu](docs/compatibility/app-baseline.json)
- [Thử trên điện thoại](engineering/physical-review.json) xác nhận bản Locket chẩn đoán mở được Hub và nút nổi chuyển TẮT → BẬT → TẮT. Chưa kiểm tra đăng nhập.
- **Kho tri thức nghiên cứu lâu dài:** Tài liệu kiến trúc, lịch sử phiên bản và báo cáo tương thích được lưu trữ tích lũy tại [`research/INDEX.md`](research/INDEX.md).

<a id="huong-dan-cai-dat"></a>

### Cài đặt để kiểm thử

1. [Thêm nguồn vào Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) (hoặc **Sources → + → Remote** → `https://github.com/k4z3x0r/kazexor-patches`).
2. Chuẩn bị APK gốc khớp chính xác **tên gói** và **phiên bản mục tiêu** trong bảng dưới.
3. Chọn các bản vá **Recommended**, bấm **Patch** và cài đặt.

[Danh mục chi tiết](PATCHES.md) · [Xác minh gói tải về](docs/PATCHES.md) · [Báo lỗi](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose)

<a id="ung-dung-ho-tro"></a>

### Danh sách ứng dụng

[Locket 2.6.2](engineering/2026-12-20-locket-262-integration.md) cần giữ tên gói gốc để hiện biểu mẫu đăng nhập trong thử nghiệm. Bản .x0r chỉ dành cho kiểm tra giao diện. APK ký khác khóa không thể cập nhật bản Play Store.

Đã gỡ hai mục Locket chỉ đăng ký tên và cách ly sáu mục không có công tắc hoạt động.

<!-- PATCHES_START_VI -->
> **[Danh mục mã nguồn](patches-list.json)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**85 bản vá** trên **3 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Danh mục đầy đủ](PATCHES.md)

| # | Ứng dụng | Bản vá | Phiên bản mục tiêu | Trạng thái | Tên gói |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 17 | `8.4.0.1038368332` | `Mục tiêu` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 2 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 42 | `2.6.2` | `Mục tiêu` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 3 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 26 | `26.12.02` | `Mục tiêu` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

Gói Locket chẩn đoán không hỗ trợ đăng nhập. Google Photos 8.4 yêu cầu API 32 dù danh mục v1.160.0 ghi 26.

---

<a id="english"></a>

## English

**KazeXor Patches** is a non-root Android patch suite compatible with Morphe, combining original KazeXor engineering with GPL-3.0 and MIT community-derived patches, featuring the **Aurora X0R** in-app settings hub.

- [APK baselines and declared versions](docs/compatibility/app-baseline.json)
- [Phone observations](engineering/physical-review.json) confirm the Locket diagnostic launcher, Hub and floating switch (off → on → off) on rooted Android 15. Zalo and Photos observations are from earlier builds.
- **Cumulative Research Archive:** Cross-version architecture maps, historical version records, and compatibility audits live permanently in [`research/INDEX.md`](research/INDEX.md).

KazeXor maintains Aurora, Locket studio, the Zalo recall vault and Photos EXIF tools. The maintainer reports permission with attribution for Google Photos. Credits below include quarantined and historical code.

### Release status

The [review](docs/PROVENANCE_AUDIT.md) tracks the 200-entry baseline and the 85-entry development candidate. Netflix is excluded after a reproducible Android 15 exit. The Photos and Zalo launcher edits are withheld after tracing shared manifest logic to [Nezumi](https://github.com/Nezumi-2711/morphe-patches). No candidate release has been published.

The [Locket feature lookup](engineering/2026-12-20-locket-current-lineage.md) retains code from RyuuseiAkira under GPLv3. The [release inventory](engineering/release-source-inventory.tsv) links each published package to its source revision and SHA-256. Existing downloads are unchanged.

Check the package and APK version in the [compatibility table](#supported-applications) and [verify your download](docs/PATCHES.md).

<a id="installation"></a>

### Test installation

1. [Add source to Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) (or paste `https://github.com/k4z3x0r/kazexor-patches` in **Sources → + → Remote**).
2. Match your stock APK **package name** and **target version** to the table below.
3. Select **Recommended** patches, tap **Patch**, and install.

[Full Patch Catalog](PATCHES.md) · [Verify Downloads](docs/PATCHES.md) · [Support](.github/SUPPORT.md) · [Security](.github/SECURITY.md)

<a id="supported-applications"></a>

### Supported Applications

[Earlier Locket releases remain under review](docs/LOCKET_PROVENANCE.md). [Locket 2.6.2 tests](engineering/2026-12-20-locket-262-integration.md) reached the sign-in form with the original package name. The .x0r variant is for UI diagnostics only. An APK signed with another key cannot update the Play Store installation.

Two registration-only Locket entries were removed. Six more with unreachable switches are quarantined.

<!-- PATCHES_START -->
> **[Source catalog](patches-list.json)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**85 patches** across **3 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full catalog](PATCHES.md)

| # | App | Patches | Target Version | Status | Package |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 17 | `8.4.0.1038368332` | `Target` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 2 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 42 | `2.6.2` | `Target` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 3 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 26 | `26.12.02` | `Target` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

Locket diagnostic mode does not support sign-in. Google Photos 8.4 requires API 32 despite the API 26 label in v1.160.0.

---

<a id="license"></a>

## License, Attribution & Acknowledgements

Copyright © 2026 [k4z3x0r](https://github.com/k4z3x0r/kazexor-patches) and respective upstream contributors. Licensed under [GNU GPL-3.0-or-later](LICENSE) (see [component notices](docs/MORPHE_NOTICES.md) and [NOTICE](NOTICE) for the applicable upstream terms). See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), [docs/PROVENANCE_AUDIT.md](docs/PROVENANCE_AUDIT.md), [docs/LICENSE_COMPLIANCE.md](docs/LICENSE_COMPLIANCE.md), [docs/REMEDIATION_REPORT.md](docs/REMEDIATION_REPORT.md), and [docs/UPSTREAM.md](docs/UPSTREAM.md).

Google Photos — [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos), [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches), [lokesh-sparrow/loki-patches](https://github.com/lokesh-sparrow/loki-patches), [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches), [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced), [hmy0901/GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner), [MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)

Netflix — [semicoloncolonel/mobile-morphe-patches](https://github.com/semicoloncolonel/mobile-morphe-patches), [ajstrick81/morphe-androidtv-patches](https://github.com/ajstrick81/morphe-androidtv-patches)

### Community Acknowledgements & Feature Inspiration

Thank you to the **Morphe Admins & Maintainers** and the open-source Android community authors below for ecosystem guidance and high-level feature inspiration. See [contributing](.github/CONTRIBUTING.md).

<details>
<summary>Community projects · Các dự án cộng đồng</summary>

- [**@SysAdminDoc**](https://github.com/SysAdminDoc/HushMessenger) · [**HushFacebook**](https://github.com/SysAdminDoc/HushFacebook) · [**HushGram**](https://github.com/SysAdminDoc/HushGram)
- [**@anhtuan1402**](https://github.com/anhtuan1402/aqua-patches) · [**@RookieEnough**](https://github.com/RookieEnough/De-Vanced) · [**@Just-a-lurker**](https://github.com/Just-a-lurker/messenger-morphe-patches) · [**@rushiforai**](https://github.com/rushiforai/morphe-patches)
- [**@Prophet1218**](https://github.com/Prophet1218/Facebook-patches) · [**@mnhqngl**](https://github.com/mnhqngl/quang-patches) · [**@andrewliang25**](https://github.com/andrewliang25/morphe-patches) · [**@meridianfresco**](https://github.com/meridianfresco/morphe-meta-patches)
- [**@crimera**](https://github.com/crimera/piko) · [**@aic0d3r**](https://github.com/aic0d3r/oxbow) · [**@Sayan201**](https://github.com/Sayan201/jellyfinsta-morphe) · [**@brosssh**](https://github.com/brosssh/morphe-patches)
- [**@southstar21dev**](https://github.com/southstar21dev/southstar21-patches) · [**@ineednotitle**](https://github.com/ineednotitle/Proteus-Patches) · [**@xboyrex**](https://github.com/xboyrex/rex-ig-lite) · [**@hemk651**](https://github.com/hemk651/meta-patches)
- [**@iAmGodKiller**](https://github.com/iAmGodKiller/M3-Redesign) · [**@FoxxoOwO**](https://github.com/FoxxoOwO/foxxo-patches) · [**@WaggBR**](https://github.com/WaggBR/Wagg13Patch_Morphe) · [**@SoCuul**](https://github.com/SoCuul/SCInsta)
- [**@bearinmindcat**](https://github.com/bearinmindcat/morphe-patches) · [**@fangkampanat**](https://github.com/fangkampanat/google-maps-automotive-patches) · [**@ShindouAris**](https://github.com/ShindouAris/morphe-patches) · [**@v1rtu0s**](https://github.com/v1rtu0s/morphe-googlemaps-blitzer)
- [**@svenit**](https://github.com/svenit/duoauto-patches) · [**@kennyric**](https://github.com/kennyric/byd-maps-patches) · [**@thititongumpun**](https://github.com/thititongumpun/c5-patches) · [**@Dan1elTheMan1el**](https://github.com/Dan1elTheMan1el/Morphe-Patches)
- [**@shuili1013**](https://github.com/shuili1013/Maps-AA-AnyMode-Morphe) · [**@Johnnycyan**](https://github.com/Johnnycyan/waze-morphe-patches) · [**@selim-durmus**](https://github.com/selim-durmus/ungoogled-maps-local-enhancements) · [**@darkfakinaway69**](https://github.com/darkfakinaway69/byd-app-morphe-patches)
- [**@bartlomiejfornalczyk**](https://github.com/bartlomiejfornalczyk/morphe-patches) · [**@richomeless**](https://github.com/richomeless/x-swipe-patch) · [**@rhubarbshoelaces**](https://github.com/rhubarbshoelaces/morphe-patches) · [**@hyperstown**](https://github.com/hyperstown/maps-patches)
- [**@Akash-Sriram**](https://github.com/Akash-Sriram/morphe-google-photos) · [**@lokesh-sparrow**](https://github.com/lokesh-sparrow/loki-patches) · [**@kasimeka**](https://github.com/kasimeka/morphe-patches) · [**@mjyoke1111**](https://github.com/mjyoke1111/gphotos-ultimate)
- [**@hmy0901**](https://github.com/hmy0901/GPhotos-MediaScanner) · [**@Nezumi-2711**](https://github.com/Nezumi-2711/morphe-patches) · [**@MrZen287**](https://github.com/MrZen287/zensetting-patches) · [**@zeldrisho**](https://github.com/zeldrisho/morphe-patches)
- [**@ElectroHeavenVN**](https://github.com/ElectroHeavenVN/morphe-patches) · [**@rustybrozen**](https://github.com/rustybrozen/anhpan-patches) · [**@segfawlt**](https://github.com/segfawlt/morphe-patches-zalo) · [**@amarinne**](https://github.com/amarinne/zalo-patch)
- [**@longkrichamp-sketch**](https://github.com/longkrichamp-sketch/ZaloX) · [**@ncdai**](https://github.com/ncdai/zadark)

</details>

## Historical Locket attribution (2026-12-19)

Earlier KazeXor Locket releases drew on work from
https://github.com/toidicakhia/morphe-app-patches (Copyright (C) 2026 toidicakhia)
and https://github.com/RyuuseiAkira/locket-patches (Copyright (C) 2026 RyuuseiAkira).
KazeXor contributors modified the Locket implementation. This revision restores historical credits
and permits upstream names in source notices. Earlier downloads are unchanged. Prior claims of complete independence should
not be relied on. The scope of reuse in individual releases remains under review.
See the upstream notices, the GNU GPL in LICENSE and the historical record at
https://github.com/k4z3x0r/kazexor-patches/commit/262b1a14.
[Locket review and dated changes](docs/LOCKET_PROVENANCE.md).
