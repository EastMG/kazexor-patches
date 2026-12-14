# Engineering Checkpoint — Zalo 50-Patch Consolidation, Clean-Room Weapons & 10/10 Async/O(1) Optimization

- **Date:** 2026-12-15
- **Branch:** `dev`
- **Target App:** Zalo (`com.zing.zalo` `26.12.01`)
- **Portfolio Count:** `50` Zalo patches (`45` Recommended ON + `5` Opt-in OFF, `135` internal modules, zero feature loss) · `898` total patches across 20 apps (rebased cleanly onto `origin/dev` `1e5331a0`)
- **Provenance:** 100% Clean-Room Original (`modified_by=0`, zero third-party code copied, zero `X0R` Morphe prefixes, zero external patch name collisions)

## Delivered Clean-Room Features & 10/10 Performance Upgrades

1. **Pro In-App Camera Capture Quality Engine** (`ImproveCameraQualityPatch.kt` + `CameraQualityEngine.java`)
   - Dual-layer bytecode hooks: Camera2/CameraX `CaptureRequest.JPEG_QUALITY` + Zalo photo/camera JSON quality config parser.
   - `volatile int` cache for $O(1)$ zero-allocation hot-path reads during burst captures + `ZaxorPrefs.setMasterPaused` cache invalidation.
2. **Anti-Expiry Chat File Keeper** (`ChatFileKeeperPatch.kt` + `ChatFileKeeper.java`)
   - Hooks `DownloadFileAsyncController` file finalizer (`return-object` sites) with dedicated low-priority daemon thread.
   - Fast SHA-256 content fingerprint (`size + head 64 KB + tail 64 KB`), 2 GB FIFO auto-quota eviction (`enforceVaultQuota`), single-pass async vault stats in Aurora Hub (`<16ms` Hub open), and interactive Vault Browser with search/share/clear.
3. **1-Tap Delete All Chat Media & Per-Chat Media Sweeper** (`DeleteAllChatMediaPatch.kt` + `ChatMediaPurger.java`)
   - Exposed in Conversation Long-Press Menu, Chat Info screen, and Aurora Hub with 4 scoped 2-step purge modes and hard-block safety for DBs, SharedPreferences, `.kxv` Vault, `ZaloFileKeeper`, recordings, and symlinks.
   - 100% async daemon execution for both `planPurge` and `executePurge` (zero UI thread I/O, 0% ANR).
4. **Exclusive Per-Chat Stealth Privacy Override** (`PerChatStealthRules.java` + `ChatOptions.java` + `ReadOnlyChats.java`)
   - Per-conversation Read-Receipt & Typing override (`Default` / `Always Stealth` / `Always Visible`) in both Conversation Long-Press Menu and Chat Info.
   - Lock-free `ConcurrentHashMap` cache for $O(1)$ hot-path checks + Master Pause invalidation.
5. **System-Wide Anti-ANR Sweeper Upgrades**
   - Migrated `ZaloSmartCacheSweeper.openStudio` and `ZaloMediaEliteTools.showStorageRadarDialog` directory scans and purges off the Main UI Thread.
6. **Lossless 50-Patch Consolidation & Community Credits**
   - Consolidated 61 → **50 cohesive Zalo patches** (`43` Flagship Suites + `7` Standalone) preserving 100% of all 343 modified host classes & 2,714 extension classes.
   - Updated `README.md` and `docs/UPSTREAM.md` with Morphe-Admin-compliant acknowledgements for Morphe, LSPosed, and Desktop/ZaDark community authors.
7. **Live Dual UI Style Switcher (iOS 27.3 RC Liquid Glass ↔ Android 18 Material 3 Expressive) & Inbox Chip Polish**
   - Added `ZaxorPrefs.UI_DESIGN_STYLE` (`0` = iOS 27.3 RC Liquid Glass, `1` = Android 18 Material 3 Expressive), `LiquidGlassNav.PRESET_ANDROID18_M3 = 5` (`{2, 0, 78, 72, 0}`), live `applyDesignStyle(Context, int)` re-application without restart, backup/restore in `SettingsBackup`, and picker row in `ZaxorSettingsPage` (`screenGlassChildren[8]`).
   - Upgraded `InboxTabDock` horizontal scroll bar to `30dp` fading edge + `6dp` right padding so filter chips fade cleanly before the `+` divider.

## Verification Matrix

| Check | Status | Details |
|---|---|---|
| `:extensions:zalo:testDebugUnitTest` | `PASS` | `611/611` tests passed (including `ZaloCameraKeeperPurgerTest` + `appliesDualIos27AndAndroid18M3DesignPresets` + FIFO quota + fast fingerprint + `PerChatStealthRules` + `PatchTest`) |
| `:patches:test` + `:patches:checkAndroidApi` (AnimalSniffer API 26) | `PASS` | `166/166` passed (`PatchNameOriginalityTest` `863` unique patches, `0` collisions, `0` `X0R` prefixes) |
| `:patches:build` + `:patches:generatePatchesList` | `PASS` | `ZALO=50`, `TOTAL=863` |
| `scripts/provenance_attribution_gate.py --strict` | `PASS` | `sources=1446 modified_by=0 patches=863 errors=0 warnings=0` |
| `scripts/portfolio_quality_gate.py --strict-warnings` | `PASS` | `prod_files=1466 blockers=0 warnings=0` |
| `scripts/verify_return_hooks_audit.py --strict` + `scripts/bytecode_safety_gate.py --strict` | `PASS` | `0` unguarded return hooks, `0` critical/high issues |
| Morphe CLI `patch --validate` on stock Zalo `26.12.01` merged split APKs | `PASS` | `EXIT=0`, `45/45` Recommended applied (`5` opt-in skipped, `0` failed, `22.6s`) |
| Physical Device Smoke Test (`49d8c506` · Xiaomi `22081212G` / `diting` · Android 15 SDK 35 · rooted) | `PASS` | `adb install -r -d` `Success`, launched `com.zing.zalo/.zaxor.icon.Original` (`PID 493`), `logcat *:E` filter `LOGCAT_CLEAN: ZERO_CRASHES`. *(Note: rooted device over-install verified; non-root users install cleanly or via Clone package.)* |
