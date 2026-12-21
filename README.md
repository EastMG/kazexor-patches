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
![107 patches · 2 apps](https://img.shields.io/badge/107_patches-2_apps-10B981?style=for-the-badge)

**Non-root Android patch suite compatible with Morphe · Single-target APK baseline · Transparent GPL-3.0 provenance**

[Tiếng Việt](#tieng-viet) · [English](#english) · [Patch Catalog](PATCHES.md) · [Research KB](research/INDEX.md) · [Discussions](https://github.com/k4z3x0r/kazexor-patches/discussions)

</div>

---

<a id="tieng-viet"></a>

## Tiếng Việt

[Tra cứu bản vá](https://k4z3x0r.github.io/#android) · [Lộ trình](ROADMAP.md) · [Tài liệu](https://k4z3x0r.github.io/#docs)

**KazeXor Patches** là bộ bản vá Android không cần root tương thích Morphe, kết hợp các tính năng phát triển riêng của KazeXor với các bản vá phái sinh GPL-3.0/MIT từ cộng đồng, đi kèm trung tâm cấu hình **Aurora X0R** tích hợp ngay trong cài đặt từng ứng dụng.

### Tình trạng phát hành

[Bảng tra tính năng Locket](engineering/2026-12-20-locket-current-lineage.md) kế thừa mã của RyuuseiAkira theo GPLv3. Tra cứu [mã nguồn và SHA-256 theo từng phiên bản](engineering/release-source-inventory.tsv). Các bản đã công bố vẫn giữ nguyên tệp tải về.

Đối chiếu tên gói và phiên bản APK trong [bảng tương thích](#ung-dung-ho-tro), sau đó [kiểm tra tệp tải về](docs/PATCHES.md). Chỉ những dòng ghi **Đã kiểm thử** mới xác nhận đã thử trên thiết bị thật.

- **Một phiên bản mục tiêu / ứng dụng:** Toàn bộ bảng phiên bản, `patches-list.json`, `PATCHES.md` và metadata kiểm thử được đồng bộ tự động từ một nguồn sự thật duy nhất ([`docs/compatibility/app-baseline.json`](docs/compatibility/app-baseline.json)).
- **Minh bạch trạng thái kiểm thử:** Cột **Trạng thái** tách biệt rõ **Phiên bản mục tiêu (`Mục tiêu · REA`)** đã xác minh APK gốc & chỉ mục tĩnh với **Phiên bản đã kiểm thử thiết bị thực (`Đã kiểm thử`)**.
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

Nhánh sửa đã [rút tám mục không thể kích hoạt](engineering/2026-12-21-locket-inactive-declarations.md). Số lượng bên dưới phản ánh mã trên nhánh này. Gói đã phát hành có thể khác. Bản rà soát Locket hiển thị 36 công tắc và 6 mục thao tác hoặc đóng gói. [Bảng kiểm tra 107 bản vá](engineering/patch-runtime-review.tsv) ghi rõ phạm vi từng mục. Xem [kết quả kiểm thử](engineering/2026-12-20-locket-profile.md) để biết phạm vi đã xác minh và các chức năng cần kiểm tra thêm, bao gồm đăng ảnh từ thư viện. Phòng ảnh lưu bản sao trên máy. Lưu hàng loạt cần tệp ZIP chứa ảnh hoặc video.

Khi bật hoặc tiếp tục ẩn ảnh, Locket yêu cầu che ngay các tiện ích hiện có. Nếu trình khởi chạy chưa cập nhật, ảnh có thể còn hiện đến lần làm mới tiếp theo.

Bật **Chú thích nhạc** rồi mở **Đang phát** trong Hub để xem và sao chép tên bài từ YouTube Music hoặc Spotify. Android yêu cầu quyền truy cập thông báo cho Locket. Đây là quyền rộng, chỉ cấp nếu bạn tin tưởng bản cài đặt. Có thể thu hồi trong cài đặt Android. [Cách kiểm tra](engineering/2026-12-21-locket-music.md) dùng phiên phát theo yêu cầu. Chọn **Dùng cho chú thích nhạc tiếp theo** rồi mở chú thích nhạc còn trống trong vòng hai phút. [Bản thử](engineering/2026-12-21-locket-music-draft.md) chỉ chuyển tên bài và nghệ sĩ, không kèm ảnh bìa hoặc liên kết. Mở lại **Đang phát** để bỏ lựa chọn.

<!-- PATCHES_START_VI -->
> **[v1.160.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.160.0-dev.4)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**107 bản vá** trên **2 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Danh mục đầy đủ](PATCHES.md)

| # | Ứng dụng | Bản vá | Phiên bản mục tiêu | Trạng thái | Tên gói |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 42 | `2.6.2` | `Mục tiêu · REA` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 2 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 65 | `26.12.02` | `Mục tiêu · REA` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

> **Ghi chú trạng thái:** `Mục tiêu · REA` = APK gốc đã xác minh SHA-256 & lập chỉ mục tĩnh REA; kiểm thử runtime trên thiết bị Android thực được ghi nhận riêng theo từng đợt phát hành tại [`research/apps/`](research/INDEX.md).

---

<a id="english"></a>

## English

**KazeXor Patches** is a non-root Android patch suite compatible with Morphe, combining original KazeXor engineering with GPL-3.0 and MIT community-derived patches, featuring the **Aurora X0R** in-app settings hub.

- **Single Target Baseline:** Every app maintains one active target APK version, automatically synchronized from a single source of truth ([`docs/compatibility/app-baseline.json`](docs/compatibility/app-baseline.json)) into `patches-list.json`, `PATCHES.md`, and this README.
- **Honest Compatibility Status:** Target versions verified via stock APK + static REA (`Target · REA`) are explicitly distinguished from physical-device verified builds (`Verified`).
- **Cumulative Research Archive:** Cross-version architecture maps, historical version records, and compatibility audits live permanently in [`research/INDEX.md`](research/INDEX.md).

### Release status

The [Locket feature lookup](engineering/2026-12-20-locket-current-lineage.md) retains code from RyuuseiAkira under GPLv3. The [release inventory](engineering/release-source-inventory.tsv) links each published package to its source revision and SHA-256. Existing downloads are unchanged.

Check the package and APK version in the [compatibility table](#supported-applications) and [verify your download](docs/PATCHES.md). Only rows marked **Verified** indicate physical-device testing.

<a id="installation"></a>

### Test installation

1. [Add source to Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) (or paste `https://github.com/k4z3x0r/kazexor-patches` in **Sources → + → Remote**).
2. Match your stock APK **package name** and **target version** to the table below.
3. Select **Recommended** patches, tap **Patch**, and install.

[Full Patch Catalog](PATCHES.md) · [Verify Downloads](docs/PATCHES.md) · [Support](.github/SUPPORT.md) · [Security](.github/SECURITY.md)

<a id="supported-applications"></a>

### Supported Applications

[Earlier Locket releases remain under review](docs/LOCKET_PROVENANCE.md). [Locket 2.6.2 tests](engineering/2026-12-20-locket-262-integration.md) reached the sign-in form with the original package name. The .x0r variant is for UI diagnostics only. An APK signed with another key cannot update the Play Store installation.

This branch [removes eight inactive entries](engineering/2026-12-21-locket-inactive-declarations.md). Counts below refer to this source tree and may differ from the published bundle. The Locket review build exposes 36 switches and six standalone actions or packaging changes. The [107-patch review](engineering/patch-runtime-review.tsv) separates live controls, standalone actions and packaging changes. A successful build does not establish that each switch works on a device. See the [device checks](engineering/2026-12-20-locket-profile.md) for known gaps, including posting from the gallery. Studio edits local copies. Bulk save requires a ZIP containing media files.

Enabling or resuming widget privacy requests an immediate replacement of existing Locket widgets. Photos may remain visible until the launcher refreshes.

Enable **Music captions** and open **Now playing** in the Hub to preview and copy a track from YouTube Music or Spotify. Android requires notification access for Locket. This is a broad permission. Grant it only to a build you trust and revoke it in Android settings. [Session lookup](engineering/2026-12-21-locket-music.md) runs on request. Select **Use for next music caption** and open an empty music caption within two minutes. The [experimental handoff](engineering/2026-12-21-locket-music-draft.md) includes the title and artist only. Reopen **Now playing** to clear your choice.

<!-- PATCHES_START -->
> **[v1.160.0-dev.4](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.160.0-dev.4)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**107 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full catalog](PATCHES.md)

| # | App | Patches | Target Version | Status | Package |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 42 | `2.6.2` | `Target · REA` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 2 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 65 | `26.12.02` | `Target · REA` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

> **Status legend:** `Target · REA` = stock APK SHA-256 & static REA baseline verified; physical non-root Android device verification is tracked independently per release in [`research/INDEX.md`](research/INDEX.md).

---

<a id="license"></a>

## License, Attribution & Acknowledgements

Copyright © 2026 [k4z3x0r](https://github.com/k4z3x0r/kazexor-patches) and respective upstream contributors. Licensed under [GNU GPL-3.0-or-later](LICENSE) (see [component notices](docs/MORPHE_NOTICES.md) and [NOTICE](NOTICE) for the applicable upstream terms). See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), [docs/PROVENANCE_AUDIT.md](docs/PROVENANCE_AUDIT.md), [docs/LICENSE_COMPLIANCE.md](docs/LICENSE_COMPLIANCE.md), [docs/REMEDIATION_REPORT.md](docs/REMEDIATION_REPORT.md), and [docs/UPSTREAM.md](docs/UPSTREAM.md).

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
