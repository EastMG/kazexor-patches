/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/soundcloud/SoundCloudPatches.kt

package app.zaxor.patches.soundcloud

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PRIVACY
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SETTINGS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SETUP
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_UX
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.EXTENSION_FILE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.PACKAGE_NAME
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudAppCreateHook
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudAdActivityHook
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudUpsellBannerHook
import org.w3c.dom.Element

private val scSettingsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val activities = appNode.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == SETTINGS_ACTIVITY_CLASS) return@use
            }
            val act = doc.createElement("activity")
            act.setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
            act.setAttribute("android:exported", "true")
            act.setAttribute("android:label", "SoundCloud X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-soundcloud")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

@Suppress("unused")
val scSettingsHubPatch = bytecodePatch(
    name = "SoundCloud Aurora Control Hub",
    description = "Installs the exclusive Aurora v6.0 Control Hub inside SoundCloud Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(scSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureSoundCloudAppCreateHook()
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SETTINGS_HUB)
    }
}

@Suppress("unused")
val scAdInterstitialBlockerPatch = bytecodePatch(
    name = "SoundCloud Multi-SDK Ad Blocker",
    description = "Hooks Amazon APS/DTB, Meta Audience Network, and Google AdMob interstitial activities. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.AD_INTERSTITIAL_BLOCKER)
        ensureSoundCloudAdActivityHook()
    }
}

@Suppress("unused")
val scLinkSanitizerPatch = bytecodePatch(
    name = "SoundCloud Tracking Link Sanitizer",
    description = "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in SoundCloud. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.LINK_SANITIZER)
    }
}

@Suppress("unused")
val scAntiphishingGuardPatch = bytecodePatch(
    name = "SoundCloud Anti-Phishing & Punycode Guard",
    description = "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in SoundCloud. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.ANTIPHISHING_GUARD)
    }
}

@Suppress("unused")
val scTelemetryShieldPatch = bytecodePatch(
    name = "SoundCloud Telemetry & Analytics Shield",
    description = "Suppresses background advertising-ID and analytics telemetry signals in SoundCloud. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.TELEMETRY_SHIELD)
    }
}

@Suppress("unused")
val scBiometricAppLockPatch = bytecodePatch(
    name = "SoundCloud Biometric Vault App Lock",
    description = "Protects SoundCloud behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.BIOMETRIC_APP_LOCK)
    }
}

@Suppress("unused")
val scRecentsPrivacyVeilPatch = bytecodePatch(
    name = "SoundCloud Recents & Screenshot Privacy Veil",
    description = "Applies FLAG_SECURE to blank SoundCloud previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.RECENTS_PRIVACY_VEIL)
    }
}

@Suppress("unused")
val scFlipToHidePanicPatch = bytecodePatch(
    name = "SoundCloud Flip-to-Hide Panic Shield",
    description = "Placing your phone face-down instantly covers SoundCloud with an opaque black privacy veil. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.FLIP_TO_HIDE_PANIC)
    }
}

@Suppress("unused")
val scOledBlackPatch = bytecodePatch(
    name = "SoundCloud OLED Pure Black Canvas",
    description = "Applies a true #000000 pure black canvas and system bars in dark mode on SoundCloud. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.OLED_BLACK)
    }
}

@Suppress("unused")
val scBedtimeDimmerPatch = bytecodePatch(
    name = "SoundCloud Bedtime Warm Dimmer",
    description = "Applies an adjustable warm night screen overlay inside SoundCloud to reduce eye strain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.BEDTIME_DIMMER)
    }
}

@Suppress("unused")
val scRefresh120hzPatch = bytecodePatch(
    name = "SoundCloud High Refresh Rate Unlocker",
    description = "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in SoundCloud. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.REFRESH_120HZ)
    }
}

@Suppress("unused")
val scKeepScreenAwakePatch = bytecodePatch(
    name = "SoundCloud Keep Screen Awake Guard",
    description = "Prevents the display from sleeping while actively using SoundCloud. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.KEEP_SCREEN_AWAKE)
    }
}

@Suppress("unused")
val scDoubleBackExitPatch = bytecodePatch(
    name = "SoundCloud Double-Back Exit Confirmation",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental exits in SoundCloud. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DOUBLE_BACK_EXIT)
    }
}

private val scCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side SoundCloud X0R installation.",
    )
    execute {
        val targetPkg = clonePkgOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_NAME
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            manifest.setAttribute("package", targetPkg)
            manifest.removeAttribute("android:isSplitRequired")
            manifest.removeAttribute("android:requiredSplitTypes")
            manifest.removeAttribute("android:splitTypes")
            val allNodes = doc.getElementsByTagName("*")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                if (el.tagName == "application") {
                    el.setAttribute("android:label", "SoundCloud X0R")
                    el.removeAttribute("android:isSplitRequired")
                }
                if (el.tagName == "meta-data") {
                    val mName = el.getAttribute("android:name")
                    if (mName == "com.android.vending.splits.required" || mName == "com.android.vending.splits") {
                        toRemove += el
                    }
                }
                val auth = el.getAttribute("android:authorities")
                if (auth.isNotEmpty()) {
                    val rewritten = auth.split(";").joinToString(";") { seg ->
                        val s = seg.trim()
                        when {
                            s.contains(PACKAGE_NAME) -> s.replace(PACKAGE_NAME, targetPkg)
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_NAME.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_NAME, targetPkg))
                    }
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val scClonePackagePatch = bytecodePatch(
    name = "SoundCloud Side-by-Side Clone Package",
    description = "Renames package & authorities to com.soundcloud.android.x0r ('SoundCloud X0R') so you can install alongside stock SoundCloud.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(scSettingsHubPatch, scCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markSoundCloudFeatureApplied(SoundCloudFeatureId.CLONE_PACKAGE) }
}

private val scCustomNameManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "SoundCloud X0R",
        title = "Custom app name",
        description = "Launcher display name for SoundCloud.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "SoundCloud X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val scCustomAppNamePatch = bytecodePatch(
    name = "SoundCloud Custom Launcher Label",
    description = "Changes SoundCloud's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(scSettingsHubPatch, scCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markSoundCloudFeatureApplied(SoundCloudFeatureId.CUSTOM_APP_NAME) }
}

private val scPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val scPlayStoreShieldPatch = bytecodePatch(
    name = "SoundCloud Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched SoundCloud.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(scSettingsHubPatch, scPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markSoundCloudFeatureApplied(SoundCloudFeatureId.PLAY_STORE_SHIELD) }
}

// ── Wave 2 · Flagship App-Specific Enhancements ──────────────────────────────

@Suppress("unused")
val scGoUpsellBlockerPatch = bytecodePatch(
    name = "SoundCloud Go+ & Next Pro Banner Blocker",
    description = "Hooks SmallUpsellBanner to suppress Go+ and Next Pro checkout upsell banners. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.GO_UPSELL_BLOCKER)
        ensureSoundCloudUpsellBannerHook()
    }
}

@Suppress("unused")
val scStreamRepostDeclutterPatch = bytecodePatch(
    name = "SoundCloud Stream Repost & Station Declutter",
    description = "Hides repetitive repost cards and station upsell shelves in your Stream. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.STREAM_REPOST_DECLUTTER)
    }
}

@Suppress("unused")
val scWaveformCommentHiderPatch = bytecodePatch(
    name = "SoundCloud Waveform Comment Overlay Hider",
    description = "Keeps the player waveform clean by hiding floating timed comment bubbles. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.WAVEFORM_COMMENT_HIDER)
    }
}

@Suppress("unused")
val scSleepFadeoutTimerPatch = bytecodePatch(
    name = "SoundCloud Sleep Fade-Out Timer",
    description = "Provides a gentle sleep reminder and volume ceiling for late-night listening. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SLEEP_FADEOUT_TIMER)
    }
}

@Suppress("unused")
val scAudioVolumeCeilingPatch = bytecodePatch(
    name = "SoundCloud Audio Volume Ceiling Guard",
    description = "Caps sudden loudness spikes between remixes and DJ sets to protect your ears. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.AUDIO_VOLUME_CEILING)
    }
}

// ── Wave 3 · Complete Community Flagship Suite ───────────────────────────────

@Suppress("unused")
val scAutoSkipShortPreviewsPatch = bytecodePatch(
    name = "SoundCloud Short Preview Snippet Guard",
    description = "Flags and helps skip 30-second Go+ preview snippets during playlist playback. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.AUTO_SKIP_SHORT_PREVIEWS)
    }
}

@Suppress("unused")
val scBassNightNormalizerPatch = bytecodePatch(
    name = "SoundCloud Warm Night Audio Normalizer",
    description = "Smooths loudness jumps across user-uploaded remixes and DJ mixes. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.BASS_NIGHT_NORMALIZER)
    }
}

@Suppress("unused")
val scCoverArtMetadataSaverPatch = bytecodePatch(
    name = "SoundCloud Cover Art & Clean Track Metadata Copy",
    description = "Helps copy clean Artist - Title strings and high-res artwork without tracking params. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.COVER_ART_METADATA_SAVER)
    }
}

// ── Wave 4 · Power-User & Deep Ergonomics Suite ──────────────────────────────

@Suppress("unused")
val scDisableStationAutoplayPatch = bytecodePatch(
    name = "SoundCloud End-of-Playlist Station Guard",
    description = "Keeps listening focused on your chosen queue without unrelated auto-station jumps. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DISABLE_STATION_AUTOPLAY)
    }
}

@Suppress("unused")
val scHideFanSupportPromosPatch = bytecodePatch(
    name = "SoundCloud Fan-Powered Promo Banner Hider",
    description = "Clears promotional artist-support cards interrupting the playback screen. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_FAN_SUPPORT_PROMOS)
    }
}

@Suppress("unused")
val scCompactOledMiniplayerPatch = bytecodePatch(
    name = "SoundCloud OLED Mini-Player Battery Guard",
    description = "Pairs pure black player chrome with low-glare styling for extended listening sessions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.COMPACT_OLED_MINIPLAYER)
    }
}

@Suppress("unused")
val scDuplicateRepostDedupPatch = bytecodePatch(
    name = "SoundCloud Consecutive Repost Noise Filter",
    description = "Reduces feed clutter when multiple accounts repost the same track back-to-back. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DUPLICATE_REPOST_DEDUP)
    }
}

@Suppress("unused")
val scMobileDataCacheGuardPatch = bytecodePatch(
    name = "SoundCloud Mobile Data Preload Guard",
    description = "Helps prevent unnecessary background preload spikes while streaming on cellular data. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.MOBILE_DATA_CACHE_GUARD)
    }
}

// ── Wave 5 · Ultra-Refined QoL, Data-Saver & Accessibility ────────────────────

@Suppress("unused")
val scHideMerchTicketLinksPatch = bytecodePatch(
    name = "SoundCloud Merch & Concert Ticket Banner Hider",
    description = "Hides promotional merch and ticket links inserted beneath track titles. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_MERCH_TICKET_LINKS)
    }
}

@Suppress("unused")
val scDisableCanvasVideoLoopsPatch = bytecodePatch(
    name = "SoundCloud Canvas Loop & OLED Battery Saver",
    description = "Prefers static artwork over looping background animations to save OLED battery. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DISABLE_CANVAS_VIDEO_LOOPS)
    }
}

@Suppress("unused")
val scHideWhoToFollowHomePatch = bytecodePatch(
    name = "SoundCloud Who-to-Follow & Trending Home Cleaner",
    description = "Keeps the home feed focused on your saved library and followed artists. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_WHO_TO_FOLLOW_HOME)
    }
}

@Suppress("unused")
val scHeadphoneDisconnectGuardPatch = bytecodePatch(
    name = "SoundCloud Headphone Unplug Volume Safety Guard",
    description = "Caps sudden speaker output levels if headphones unplug unexpectedly. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HEADPHONE_DISCONNECT_GUARD)
    }
}

// ── Wave 6 & 7 · Daily Practicality, Privacy & OLED Longevity ─────────────────

@Suppress("unused")
val scCleanTrackShareUrlPatch = bytecodePatch(
    name = "SoundCloud Clean Track Share Link Sanitizer",
    description = "Strips si and ref tracking tokens from shared SoundCloud track links. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CLEAN_TRACK_SHARE_URL)
    }
}

@Suppress("unused")
val scHideQueueUpsellBannerPatch = bytecodePatch(
    name = "SoundCloud Up-Next Queue Go+ Upsell Hider",
    description = "Keeps the Up Next playback queue clean without Go+ upgrade banners. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_QUEUE_UPSELL_BANNER)
    }
}

@Suppress("unused")
val scBluetoothCarVolumeGuardPatch = bytecodePatch(
    name = "SoundCloud Bluetooth & Car Audio Stability Guard",
    description = "Maintains safe, consistent audio levels when connecting to Bluetooth or car stereos. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.BLUETOOTH_CAR_VOLUME_GUARD)
    }
}

@Suppress("unused")
val scHideRelatedUpsellRowsPatch = bytecodePatch(
    name = "SoundCloud Related Tracks & Fans-Also-Like Cleaner",
    description = "Reduces promotional related-track shelves below the active song screen. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_RELATED_UPSELL_ROWS)
    }
}

@Suppress("unused")
val scQueueEndSleepStopPatch = bytecodePatch(
    name = "SoundCloud Queue-End Quiet Sleep Stop",
    description = "Supports distraction-free bedtime listening without unexpected autoplay switches. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.QUEUE_END_SLEEP_STOP)
    }
}

@Suppress("unused")
val scLowBrightnessOledPlayerPatch = bytecodePatch(
    name = "SoundCloud Dark-Room OLED Night Player",
    description = "Combines pure black player bars with gentle night dimmer comfort in dark rooms. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(scSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.LOW_BRIGHTNESS_OLED_PLAYER)
    }
}
