# Messenger `590.0.0.61.199` Engineering Checkpoint & Release Package (`v3`)

- **Date:** `2026-12-13`
- **Repository / Branch:** `k4z3x0r/kazexor-patches` · branch `dev` (uncommitted working tree; zero external push/release performed)
- **Target Application:** Meta Messenger (`com.facebook.orca`) **`590.0.0.61.199`** (`versionCode 348023597`, `arm64-v8a`, `minSdk 28`, `targetSdk 37`)
- **Overall Classification:** **ROOT VERIFIED** (`22` patches live-verified on physical Android 15 device + `51` additional applied patches cold-start/stability/reboot verified + `10` opt-in patches `BUILD PASSED`) · **Non-Root: PARTIALLY VERIFIED** (static zero-root compliance 100% PASS; unrooted runtime **BLOCKED** by missing host hypervisor for x86_64 AVD and QEMU2 ARM64 host restriction).
- **Full 12-Column Implementation Matrix:** [`docs/messenger/IMPLEMENTATION_MATRIX_590_61_199.md`](../docs/messenger/IMPLEMENTATION_MATRIX_590_61_199.md)

---

## 1. Reproducible Artifact Inventory & SHA-256 Checksums

All test artifacts were built locally under `%TEMP%\mres\` using **Morphe Desktop CLI `2.7.0`** (`morphe-desktop-2.7.0-all.jar`), `zipalign -p 4` (`build-tools 36.0.0`), and `apksigner` with an isolated local test keystore outside Git (`CN=x0r-test`, cert SHA-256 `761398dcf878e88bbe3103abf5338730e577e8982d68eea5072fc62383de627f`; production `MORPHE_SIGNING_KEY` untouched).

| Artifact | Path (Local Scratch) | Size (Bytes) | Patch Count | SHA-256 Checksum |
| :--- | :--- | ---: | :--- | :--- |
| **Stock Reference APK** | `%TEMP%\mres\orca590.apk` | `103,975,840` | Stock (`com.facebook.orca`) | `027E3DCA7F743B93AC6DE42FB101056731B9A357381350FEEEDB9A422DA0FA72` |
| **Compiled Patch Bundle (`v3`)** | `%TEMP%\mres\patches-1.119.0-dev.1-messenger-v3.mpp` | `17,862,283` | `83` Messenger patches (`72` default + `11` opt-in incl. Clone) | `7B39A2CFB6970BF568C4218D5E8CE462F94BE76C1ADFA30CE0811BB6F23604C9` |
| **Clone Test APK (`v3`, signed)** | `%TEMP%\mres\orca590-clone-v3.apk` | `113,814,756` | `73 / 73` applied, `0` failed (`com.facebook.orca.x0r`) | `AC66C2885AB7EDB12270A270092CF7B00CD8EE86F1661CE5F0D5E497B9779DFB` |
| **Standard Test APK (`v3`, signed)** | `%TEMP%\mres\orca590-std-v3.apk` | `113,810,660` | `72 / 72` applied, `0` failed (`com.facebook.orca`) | `A7303634CC305E95441BA81E7D7D8C2DEF7F7A28E3FC15DC3FC45E893DD5DFC4` |

---

## 2. Build, Signing, Installation & Rollback Instructions

### A. Build & Gate Verification
```powershell
# 1. Run Messenger unit tests, 83-patch sync/hygiene contract, API 26 check, and build .mpp bundle
.\gradlew.bat :extensions:messenger:test :patches:test --tests '*Messenger*' :patches:checkAndroidApi :patches:buildAndroid --console=plain

# 2. Enforce strict GPL-3.0 / provenance attribution gate (must report errors=0, warnings=0)
python scripts/provenance_attribution_gate.py --strict
```

### B. Patching & Cryptographic Signing (Standard & Clone)
```powershell
# Standard (com.facebook.orca — 72/72 default patches)
java -Xmx4g -jar morphe-desktop-2.7.0-all.jar patch -p patches-1.119.0-dev.1-messenger-v3.mpp -o orca590-std-raw.apk orca590.apk
zipalign -f -p 4 orca590-std-raw.apk orca590-std-aligned.apk
apksigner sign --ks <local-keystore> --out orca590-std-signed.apk orca590-std-aligned.apk
apksigner verify --print-certs orca590-std-signed.apk

# Clone (com.facebook.orca.x0r — 73/73 patches, installs beside stock Meta apps)
java -Xmx4g -jar morphe-desktop-2.7.0-all.jar patch -p patches-1.119.0-dev.1-messenger-v3.mpp -e "Clone install" -o orca590-clone-raw.apk orca590.apk
zipalign -f -p 4 orca590-clone-raw.apk orca590-clone-aligned.apk
apksigner sign --ks <local-keystore> --out orca590-clone-signed.apk orca590-clone-aligned.apk
apksigner verify --print-certs orca590-clone-signed.apk
```

### C. Installation & Rollback Procedure
- **Install / In-Place Upgrade (preserves login & Vault):**
  - Clone: `adb install -r orca590-clone-signed.apk` (`com.facebook.orca.x0r`)
  - Standard (after removing Meta-signed stock if replacing): `adb install -r orca590-std-signed.apk` (`com.facebook.orca`)
- **Open Settings Hub:** Long-press `"Messenger"` header wordmark, tap floating `"X0R"` pill, or run `adb shell am start -a android.intent.action.VIEW -d zaxor-messenger://settings <pkg>`.
- **Rollback to Stock:**
  1. Export settings/vault via Aurora X0R Hub (`Xuất JSON` / `Xuất TXT`) if desired.
  2. Remove patched package: `adb uninstall com.facebook.orca.x0r` (Clone) or `adb uninstall com.facebook.orca` (Standard).
  3. Reinstall stock Meta-signed `orca590.apk`: `adb install orca590.apk`.

---

## 3. Changelog (`590.0.0.61.199` Engineering Cycle)

1. **Restored & Ported 82-Patch Curated Messenger Suite to `590.0.0.61.199`:**
   - Added `AppTarget(version = "590.0.0.61.199", minSdk = 28)` in `MessengerConstants.kt` and KazeXor GPL-3.0 provenance headers across all Messenger source files.
   - Fixed 2 `590.0.0.61.199` fingerprint drifts structurally: `UnsendSeveralMessagesPatch.kt` (`callsUnsendExecutor` structural matcher) and `ShowRecoveryCodePatch.kt` (dynamic FRSC resource-ID pair resolution).
2. **Engineered Clean-Room 4-Layer Recalled Message Vault (`83rd Patch`, `v1 -> v3`):**
   - Created `RecalledMessageVaultPatch.kt`, `MessengerRecalledVaultStore.java`, `MessengerRecalledMessageKeeper.java`, `MessengerRecalledVaultStudio.java`, and 6 JVM tests in `MessengerRecalledVaultTest.java`.
   - **Layer 1 (`MailboxMessageListAdapter`):** Structural zero-hardcoded-obfuscation resolution of `T6M`/`T6N` copy pairs, all 9 `Vsb` subclasses, `Photo` 9-field item builder, `VideoAttachment` + `VideoDataSource` (`X.6Qs` / `X.6Qu`) native reconstruction, `AudioMessage` native reconstruction, and `Spannable` crimson `[Đã thu hồi]` metadata.
   - **Layer 2 (`FbnDeleteMessageDeltaApplicator`):** Multi-hop subtype resolver (`LX/7B9; -> LX/7K1; -> LX/BxA;`) hooking `X.Dl2.CcT` + exact bytecode extraction of `deltaThreadMapField=A01`, `deltaMsgMapField=A02`, `deltaPayloadField=A00`, `deltaReplacementField=A02`, `deltaThreadField=A07`, `deltaMsgIdField=A04`, `deltaSenderField=A06`.
   - **Layer 3 (`LastMessageSnippetImpl`):** Live inbox snippet cache & crimson `[Đã thu hồi]` tombstone rewrite.
   - **Layer 4 (`NewMessageNotification`):** Background push message snapshot capture.
   - **Vault Studio & Archiver:** Confined 150 MB LRU local media archiver (25 MB/file cap, canonical containment, magic-byte sniffing, sidecar `.thumb.jpg` video poster generation via API-26-safe `MediaMetadataRetriever`), fullscreen `VideoView` + `MediaController` playback, inline `MediaPlayer` voice playback, diacritic-insensitive search, category chips, `EXTRA_IS_SENSITIVE` clipboard copy, and non-root `MediaStore` save/export to `Download/Zaxor/MessengerRecalled/`.
3. **Resolved Defects Found During Autonomous Debugging Loops:**
   - **D-001 (`Mark chats read locally`):** Added `OpaqueParcelable` bundle unwrapping in `MessengerInboxAndChatHelpers.extractThreadKeyFromBundle`; confirmed `msg_local_read_map` & `msg_local_read_held` populate and clear chat-row unread state (prior `"Tin chưa đọc"` label belonged to avatar Story ring).
   - **D-002 (Sender name polluted by avatar URL):** Added `sanitizeSenderName()` filtering `http(s)://`, `fbcdn.net`, `scontent.` inside `MessengerRecalledVaultStore` & `extractParticipantDisplayName`.
   - **D-003 (`T6M` copy pairs & `Photo.toString()` field collision):** Cleared `regToSrc` on `CONST*` opcodes and tracked `(fieldName, dexType)` pairs with `StringBuilder.append` type matching -> verified 9/9 exact `Photo` fields & native post-restart photo bubbles with 0 warnings.
   - **D-004 (Recalled video fell back to text card & no Vault video preview/player):** Implemented structural `VideoAttachment`/`VideoDataSource` native `VideoMessage` (`X.6cY`) reconstruction + `MediaMetadataRetriever` frame-0 thumbnail extraction + fullscreen `VideoView` player in Vault Studio. Verified 2 real 4.4 MB `0:14` videos play natively inline in chat (`Tắt tiếng, chưa nhấn`) and fullscreen in Vault Studio!
   - **D-005 (Layer 2 `LX/7B9;` 2-hop hierarchy + `vaFileSizeIdx`/`deltaThreadMapField` precision):** Added 6-hop `isSubtypeOf()` + separated `vaEndPosIdx=16` from `vaFileSizeIdx=17` and bound `deltaThreadMapField=A01` from `CcT` bytecode.

---

## 4. Test, Stability & Regression Evidence

### Automated Gates (`PASS 100%`)
- `:extensions:messenger:test` -> **PASS (`33/33` unit tests, including 6 Recalled Vault tests)**
- `:patches:test --tests '*Messenger*'` -> **PASS (83-patch sync contract, Meta cert check, zero-root / zero-Xposed static hygiene)**
- `:patches:checkAndroidApi` -> **PASS (Android API 26 AnimalSniffer)**
- `python scripts/provenance_attribution_gate.py --strict` -> **PASS (`sources=1131, modified_by=9, patches=403, errors=0, warnings=0`)**

### Physical Device Environment (Sensitive Identifiers Redacted)
- **Model:** Xiaomi 12T Pro (`Android 15 / API 35`, `arm64-v8a`)
- **Privilege Mode:** KernelSU root present on OS (note: Messenger X0R patches & extension execute purely in normal Android app sandbox with **0 root calls**; `su` was used only by test harness for inspecting `shared_prefs` and `files/` diagnostics)
- **Packages Verified:** `com.facebook.orca.x0r` (`applied=73, safeMode=false`, logged in) + `com.facebook.orca` (`applied=72, safeMode=false`, side-by-side coexistence, update-in-place, clean uninstall rollback)

### Verified Live Behavior Highlights (`0 FATAL`, `0 ANR`, `CRASH_BUFFER_HAS_ORCA=False`)
- **Recalled Vault (`VAULT_COUNT=12`):** 2 texts (`Hi beb`, `Hi`), 4 photos, 2 view-once photos, 2 videos (`4.47 MB` + `4.40 MB`, `0:14`, native `Tin nhắn video đã nhận` inline playback + `VideoView` fullscreen playback), 1 sticker; inbox snippet `[Đã thu hồi] Đã gửi một video.`; non-root MediaStore exports (`X0R_Messenger_Recalled_*.json`, `*.txt`, `X0R_Recalled_photo_*.jpg`, `X0R_Recalled_video_*.mp4`).
- **Privacy & UI Controls:** Floating `✓` button, `Mark chats read locally`, `Open settings from logo & menu` (`LOGO_LONGPRESS_HUB_OPEN=True`), floating `X0R` pill (`X0R_PILL_OPENED_HUB=True`), `Hide Create story tile`, `Hide Instants + button`, `Hide tab badges` (A/B verified on 5 unread messages), `Hide tab labels`, `Remove Meta AI` (Inbox + Search), `Hide Facebook buttons & shortcuts`, `Hide Suggested in Search`, `Preview chats on long press` + `Bigger chat preview` (`1,551 px` height), `Native floating tab bar` (`[93..1127]` floating pill) + `Translucent blurred chat bars`.
- **Stability & Reboot:** Cold start, warm start, background/foreground (`PID=30909`), landscape<->portrait rotation (`same=True`), low-memory `RUNNING_CRITICAL` (`PID=30909`), offline network loss (`OFFLINE_INBOX_RECALLED_SNIPPET=True`, `OFFLINE_CHAT_VIDEO_BUBBLE=True`, `OFFLINE_CHAT_PHOTO_BUBBLE=True`) & recovery, >12 `adb install -r` updates, side-by-side install/uninstall rollback, and full `adb reboot` persistence (`POST_REBOOT_PID=9066`, `POST_REBOOT_LOGGED_IN=True`, `POST_REBOOT_RECALLED_SNIPPET=True`, `POST_REBOOT_CREATE_STORY_STILL_HIDDEN=True`, `POST_REBOOT_INSTANTS_STILL_HIDDEN=True`).

### Remaining Blockers & Limitations
1. **Genuine Non-Root Runtime Execution (`BLOCKED` -> `PARTIALLY VERIFIED`):** Only connected physical device has KernelSU root; local x86_64 AVD (`xor-api35-nonroot`) cannot boot because Android Emulator Hypervisor Driver (AEHD/WHPX) is not installed on the Windows host, and `xor-api35-nonroot-arm64` is rejected by QEMU2 on x86_64 host.
2. **Untested Feature Triggers (`51` applied + `10` opt-in patches):** Cold-start, rotation, low-memory, update, and reboot passed for all 73 applied patches, but individual triggers (e.g., call recording, biometric lock prompt, xHE-AAC transcoding, voice note auto-save) require targeted interactive testing and remain honestly marked `PARTIALLY VERIFIED` / `NOT_RUN` in the 12-column matrix.
3. **Minor UX Polish:** `MessengerRecalledVaultStore.listEntries()` should explicitly sort by `recalledTimestampMs DESC` after reload so newest recalls always appear at index 0 regardless of reverse-scroll insertion order.
4. **Repository Scope Decision:** Restoring Messenger reverses the earlier `2026-12-10` 4-app pruning decision; working tree changes remain uncommitted pending owner review/authorization to commit or release.

---

### Update 4 (`v4`): Universal Crimson `[Đã thu hồi]` Media Badges via Native `MustacheMetadata` + Vault DESC Sort (`2026-12-13`)
- **Defect Resolved (`D-006`):** Restored native media bubbles (`PhotoMessage`, view-once photos, `VideoMessage`, `AudioMessage`, `StickerMessage`, files, links) lacked a visible in-chat `[Đã thu hồi]` marker.
- **Clean-Room Fix:** Structurally resolved Messenger's universal `MustacheMetadata` (`X.9LB`, key `X.6YH.A00`), `T6N.withMeta` (`A90`), and Litho Mustache renderer (`X.A2m.CZy` -> `UWm`/`MigText`) with zero hardcoded `LX/*` pins; hooked `shouldSuppressMustache()` (bypassing Meta's killswitch strictly for X0R badges) and `styleMustacheText()` (bold crimson `#E11D48` `Spannable`); attached type-specific badges (`[Đã thu hồi · Hình ảnh]`, `[Đã thu hồi · Ảnh xem 1 lần]`, `[Đã thu hồi · Video]`, `[Đã thu hồi · Tin nhắn thoại]`, `[Đã thu hồi · Nhãn dán]`, `[Đã thu hồi · Tệp]`, `[Đã thu hồi · Liên kết]`) to both live recalled `Vsb`s and post-restart reconstructed bubbles; sorted `MessengerRecalledVaultStore.listEntries()` strictly by `recalledTimestampMs DESC`.
- **v4 Artifacts (`%TEMP%\mres\`):**
  - Bundle `patches-1.119.0-dev.1-messenger-v4.mpp` (`17,868,003` bytes): SHA-256 `58064CFACD67DC7AE22DB72416BAD076DE096A286398444A60DD7B0C4F7CDA23`
  - Clone APK `orca590-clone-v4.apk` (`113,810,660` bytes, **73/73 applied, 0 failed**, `apksigner verify` PASS `CN=x0r-test`): SHA-256 `85CBF56CE3B64259344F9B51E2A5084F3187D864EAF64A121002BAAF0F51547A`
- **Live Device Verification (`Xiaomi 12T Pro`, `com.facebook.orca.x0r`, `applied=73, safeMode=false`, 0 warnings/errors):**
  - `[234,1032][708,1081] : [Đã thu hồi · Ảnh xem 1 lần]` rendered natively directly under recalled view-once photo bubble.
  - `[234,2077][570,2126] : [Đã thu hồi · Video]` rendered natively directly under recalled `0:14` video bubble.
  - `[234,702][624,751] : [Đã thu hồi · Hình ảnh]` rendered natively directly under recalled normal photo bubble.
  - `:extensions:messenger:test` -> **PASS (`34/34`)**, `provenance_attribution_gate.py --strict` -> **PASS (`errors=0, warnings=0`)**.

---

## 5. Provenance, Dependencies & License Inventory

- **Project License:** `GPL-3.0-or-later` with Section 7(b)/(c) attribution terms in [`NOTICE`](../NOTICE).
- **Source Provenance (100% Clean-Room / Project-Owned):**
  - **Restored Project-Owned Base (`82` patches):** Restored from this repository's own Git history (`0783a47a^`), adapted independently for `590.0.0.61.199` with structural anchors and KazeXor headers (`modified_by=0` for Messenger).
  - **Newly Authored Original Clean-Room Feature (`83rd` patch — Recalled Message Vault):** Designed and written 100% from scratch (`RecalledMessageVaultPatch.kt`, `MessengerRecalledVaultStore.java`, `MessengerRecalledMessageKeeper.java`, `MessengerRecalledVaultStudio.java`, `MessengerRecalledVaultTest.java`).
  - **Behavioral Reference Repositories (Zero Code Copied):** `SysAdminDoc/HushMessenger`, `anhtuan1402/aqua-patches`, `RookieEnough/De-Vanced`, `Just-a-lurker/messenger-morphe-patches`, `rushiforai/morphe-patches`, `Prophet1218/Facebook-patches`, and `mnhqngl/quang-patches` were consulted strictly as behavioral feature references; zero third-party source code, proprietary algorithms, or distinctive implementation structures were copied.
- **External Build Dependencies:**
  - `Morphe Patcher / CLI` (`app.morphe.patches`, `2.7.0`, `GPL-3.0`)
  - `smali / dexlib2` (bundled via Morphe Patcher, `BSD-3-Clause`)
  - Android SDK Platform / `AndroidX` / `MediaStore` / `MediaMetadataRetriever` / `VideoView` / `MediaPlayer` standard Android public APIs (API 26+)
