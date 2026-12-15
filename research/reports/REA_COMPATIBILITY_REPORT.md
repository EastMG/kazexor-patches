# KazeXor REA Patch Compatibility Baseline Report

Generated: 2026-12-15 18:28 UTC

> Static cross-reference of KazeXor Kotlin patch class descriptors against each app's new stock APK DEX symbol table.
> **Note:** Static symbol presence is necessary but not sufficient for runtime compatibility; real-device validation is tracked separately.

| # | App | Baseline Version | Patch Files | Referenced Classes Matched | Missing Unique Classes | Risk |
|---:|---|---|---:|---:|---:|---|
| 1 | **1.1.1.1 WARP** | `6.38.12` | 3 | 6/6 | 0 | `LOW` |
| 2 | **Booking** | `71.8` | 3 | 7/7 | 0 | `LOW` |
| 3 | **CapCut** | `20.6.0` | 3 | 10/10 | 0 | `LOW` |
| 4 | **Duolingo** | `6.108.3` | 3 | 8/8 | 0 | `LOW` |
| 5 | **Facebook** | `590.1.0.55.111` | 3 | 5/5 | 0 | `LOW` |
| 6 | **Facebook Lite** | `542.0.0.7.103` | 10 | 2/2 | 0 | `LOW` |
| 7 | **Google Maps** | `26.49.00.1032234246` | 9 | 3/4 | 1 | `MEDIUM` |
| 8 | **Google Photos** | `8.4.0.1038368332` | 13 | 3/3 | 0 | `LOW` |
| 9 | **Instagram** | `459.0.0.47.68` | 25 | 4/5 | 1 | `MEDIUM` |
| 10 | **Locket Widget** | `2.5.0` | 180 | 12/74 | 51 | `HIGH` |
| 11 | **Messenger** | `590.0.0.61.199` | 120 | 103/115 | 12 | `HIGH` |
| 12 | **Netflix** | `9.95.0 build 3 74836` | 66 | 10/16 | 4 | `HIGH` |
| 13 | **Reddit** | `2026.50.0` | 3 | 4/4 | 0 | `LOW` |
| 14 | **SoundCloud** | `2026.12.04-release` | 3 | 11/11 | 0 | `LOW` |
| 15 | **Spotify** | `9.2.8.2987` | 23 | 15/15 | 0 | `LOW` |
| 16 | **Threads** | `459.0.0.50.69` | 3 | 4/4 | 0 | `LOW` |
| 17 | **Tinder** | `17.47.0` | 3 | 5/5 | 0 | `LOW` |
| 18 | **Waze** | `5.30.0.0` | 3 | 3/3 | 0 | `LOW` |
| 19 | **Zalo** | `26.12.01` | 153 | 184/194 | 1 | `MEDIUM` |

## Patches Flagged for Next-Phase Upgrade Review

### Google Maps (`com.google.android.apps.maps` · `26.49.00.1032234246`)
- Missing/renamed class reference: `io.grpc.Metadata`

### Instagram (`com.instagram.android` · `459.0.0.47.68`)
- Missing/renamed class reference: `X.xxx`

### Locket Widget (`com.locket.Locket` · `2.5.0`)
- Missing/renamed class reference: `K6.f`
- Missing/renamed class reference: `com.amplitude.reactnative.AmplitudeReactNativeModule`
- Missing/renamed class reference: `com.appsflyer.reactnative.RNAppsFlyerModule`
- Missing/renamed class reference: `com.facebook.react.bridge.Callback`
- Missing/renamed class reference: `com.facebook.react.bridge.Promise`
- Missing/renamed class reference: `com.facebook.react.bridge.ReactMethod`
- Missing/renamed class reference: `com.facebook.react.bridge.ReadableMap`
- Missing/renamed class reference: `com.facebook.react.modules.intent.IntentModule`
- Missing/renamed class reference: `com.google.firebase.analytics.FirebaseAnalytics`
- Missing/renamed class reference: `com.google.firebase.crashlytics.FirebaseCrashlytics`
- Missing/renamed class reference: `com.google.firebase.sessions.FirebaseSessionsRegistrar`
- Missing/renamed class reference: `com.google.firebase.sessions.SessionLifecycleService`
- Missing/renamed class reference: `com.locket.Locket.Ads.NimbusAdsModule`
- Missing/renamed class reference: `com.locket.Locket.Analytics.AnalyticsModule`
- Missing/renamed class reference: `com.locket.Locket.AppUpdateModule`
- Missing/renamed class reference: `com.locket.Locket.BackdropColor.BackdropColorModule`
- Missing/renamed class reference: `com.locket.Locket.CameraConfig.CameraConfigModule`
- Missing/renamed class reference: `com.locket.Locket.CameraDebug.CameraDebugModule`
- Missing/renamed class reference: `com.locket.Locket.ChromeRamp.ChromeRampViewManager`
- Missing/renamed class reference: `com.locket.Locket.ColorFill.ColorFillViewManager`

### Messenger (`com.facebook.orca` · `590.0.0.61.199`)
- Missing/renamed class reference: `OADER_PKG.AlarmBasedUploadService`
- Missing/renamed class reference: `OADER_PKG.Analytics2UploadService`
- Missing/renamed class reference: `OADER_PKG.HighPriUploadRetryReceiver`
- Missing/renamed class reference: `OADER_PKG.LollipopUploadService`
- Missing/renamed class reference: `OGGER_PKG.GooglePlayUploadService`
- Missing/renamed class reference: `OGGER_PKG.service.LollipopUploadSafeService`
- Missing/renamed class reference: `X.28X`
- Missing/renamed class reference: `X.6YH`
- Missing/renamed class reference: `X.9LB`
- Missing/renamed class reference: `X.A2m`
- Missing/renamed class reference: `X.xxx`
- Missing/renamed class reference: `org.json.JSONObject`

### Netflix (`com.netflix.mediaclient` · `9.95.0 build 3 74836`)
- Missing/renamed class reference: `com.netflix.cl.Logger`
- Missing/renamed class reference: `o.lfH`
- Missing/renamed class reference: `o.ovI`
- Missing/renamed class reference: `org.json.JSONObject`

### Zalo (`com.zing.zalo` · `26.12.01`)
- Missing/renamed class reference: `org.json.JSONObject`

