# Third-Party Notices

> 2026-12-20 · See [component notices](docs/MORPHE_NOTICES.md) and the [Locket review](docs/LOCKET_PROVENANCE.md) for the current scope. Earlier assessments do not establish release clearance.

KazeXor Patches is licensed under the **GNU General Public License v3.0 or later** ([`LICENSE`](LICENSE)).  
The current bundle targets **Zalo and Locket Widget**. Entries for other applications document earlier releases. The [historical Locket review](docs/LOCKET_PROVENANCE.md) remains open.

For the full file-level and patch-level provenance audit, see [`docs/PROVENANCE_AUDIT.md`](docs/PROVENANCE_AUDIT.md), [`docs/LICENSE_COMPLIANCE.md`](docs/LICENSE_COMPLIANCE.md), [`docs/UPSTREAM.md`](docs/UPSTREAM.md), and [`NOTICE`](NOTICE).

---

## 1. Morphe GPL-3.0 §7(c) Project Name Restriction

KazeXor Patches is an independent community patch bundle compatible with Morphe. It is **not** affiliated with, endorsed by, or authored by the Morphe project. Per Morphe's GPL-3.0 §7(c) additional terms (preserved verbatim in [`NOTICE`](NOTICE)):

- The name "Morphe" is used solely in a descriptive compatibility context (e.g., "compatible with Morphe").
- This project uses its own distinct name and branding (**KazeXor Patches**).

KazeXor Patches does **not** impose any KazeXor-specific GPL-3.0 §7(b) or §7(c) additional restrictions on downstream recipients.

---

## 2. Third-Party Libraries, Derivative Components & Datasets

### Liquid-Glass-Android (`MIT License` — Active Derivative)
- **Source:** https://github.com/QWEA0/Liquid-Glass-Android
- **Copyright:** Copyright (c) 2025–2026 pandadog
- **Used in:**
  - `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/liquidglass/LiquidGlassView.java`
  - Historical only: `extensions/messenger/src/main/java/app/zaxor/extension/messenger/liquidglass/MessengerLiquidGlassView.java`
- **License Notice:** See the [full MIT notice](licenses/Liquid-Glass-Android-MIT.txt), also included under `META-INF/licenses/` in new builds.

### MicroG-RE (`Apache License 2.0`)
- **Source:** https://github.com/MorpheApp/MicroG-RE
- **Used in:** Side-by-side non-root GmsCore compatibility integration across Google Photos, Google Maps, Spotify, and Zalo Drive/Maps backup.

### ClearURLs Rules (`LGPL-3.0`)
- **Source:** https://github.com/ClearURLs/Rules
- **Used in:** Tracking-parameter reference taxonomy across URL sanitizers.

### Unicode CLDR Data (`Unicode License v3`)
- **Source:** https://www.unicode.org/license.txt
- **Copyright:** Copyright © 1991–2026 Unicode, Inc.
- **Used in:** ISO 639 / BCP 47 language, script, and territory metadata for the Patch Settings localization engine (`shared-ui/` and `docs/l10n/`).

### SponsorBlock API (`CC BY-NC-SA 4.0` / `LGPL-3.0`) & LRCLIB.net (`MIT`)
- **Sources:** https://sponsor.ajay.app · https://lrclib.net
- **Used in:** Optional runtime queries in Spotify podcast segment skipping and synced lyrics lookup.

### Unicode Emoji Data (`Unicode License v3`)
- **Source:** https://unicode.org/Public/emoji/latest/emoji-test.txt (Emoji 18.0) — license: https://www.unicode.org/license.txt
- **Copyright:** Copyright © 1991–2026 Unicode, Inc.
- **Used in:** The emoji list of the Zalo "Pick Any Emoji" reaction sheet's "All" tab (`extensions/zalo/.../chat/EmojiCatalog.java`).

---

## 3. Upstream Open-Source Patch Bundles (`GPL-3.0`)

Portions of KazeXor Patches are derived from or adapted from GPL-3.0 community Morphe and ReVanced patch repositories. Original copyright remains with the respective upstream authors, and all derivative works in this repository are distributed under `GPL-3.0-or-later` with `Modified by https://github.com/k4z3x0r/kazexor-patches` headers in accordance with GPL-3.0 §5(a):

- **Framework:** `MorpheApp/morphe-patcher`, `MorpheApp/morphe-patches`
- **Zalo:** `Nezumi-2711/morphe-patches` (`@cf07fe6f` / `@84c0faae`), `zeldrisho/morphe-patches`, `PATCoder97/morphe-zalo-tp75`, `rustybrozen/anhpan-patches`, `segfawlt/morphe-patches-zalo`, `MrZen287/zensetting-patches`, `mnhqngl/quang-patches`, `ElectroHeavenVN/morphe-patches`, `QWEA0/Liquid-Glass-Android` (MIT)
- **Netflix:** `semicoloncolonel/mobile-morphe-patches`, `ajstrick81/morphe-androidtv-patches`
- **Google Photos:** `Akash-Sriram/morphe-google-photos` (`@bed01b4c`), `bearinmindcat/morphe-patches`, `lokesh-sparrow/loki-patches`, `RookieEnough/De-Vanced`, `rushiforai/morphe-patches`, `hmy0901/GPhotos-MediaScanner`
- **Messenger:** `SysAdminDoc/HushMessenger`, `SysAdminDoc/HushFacebook`, `andrewliang25/morphe-patches`, `mnhqngl/quang-patches`, `RookieEnough/De-Vanced`, `QWEA0/Liquid-Glass-Android` (MIT)
- **Google Maps:** `ShindouAris/morphe-patches` (`@c1c222e`)
- **Spotify:** `spicetify/morphe-patches`, `pablobaro/pablobaro-morphe-patches`, `sircoderin/morphe-patches`
- **SoundCloud:** `Allvoid/arsound`, `longthree1/morphe-patches`

Historical attributions for removed applications are preserved in [`NOTICE`](NOTICE) and [`docs/UPSTREAM.md`](docs/UPSTREAM.md).

## Locket Widget · 2026-12-20

LocketPatchFeature.java retains the feature lookup from
https://github.com/RyuuseiAkira/locket-patches/tree/bf3834302adb351c7352ab0329616a2224202268
Copyright (C) 2026 RyuuseiAkira. Modified by KazeXor contributors on
2026-12-18 through 2026-12-20 for the feature catalog and localization.
Distributed under GNU GPL version 3, without warranty. See LICENSE.
The historical release review is separate from this source attribution.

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

[Upstream GPL](https://github.com/toidicakhia/morphe-app-patches/blob/d7bef8e20202db7e930a3a9f2de481f7b140a549/LICENSE) · [Upstream notices](https://github.com/toidicakhia/morphe-app-patches/blob/d7bef8e20202db7e930a3a9f2de481f7b140a549/NOTICE) · [Holiday captions source](https://github.com/toidicakhia/morphe-app-patches/blob/d7bef8e20202db7e930a3a9f2de481f7b140a549/patches/src/main/kotlin/me/toidicakhia/patches/locket/captions/LocketKeepHolidayCaptionsPatch.kt). The cited file is GPL-3.0-or-later and carries no warranty.

Zalo · 2026-12-20
-----------------

KazeXor credits https://github.com/Nezumi-2711/morphe-patches/tree/10a2e2032c0407a5118af7db40b1a570fe12828f
as an intermediate source for DriveBackupMicroGPatch.kt and ZaloMicroGSupport.java
from zeldrisho/morphe-patches, and for the Java port of LiquidGlassView.java
from QWEA0/Liquid-Glass-Android (MIT, Copyright (c) 2025-2026 pandadog).
