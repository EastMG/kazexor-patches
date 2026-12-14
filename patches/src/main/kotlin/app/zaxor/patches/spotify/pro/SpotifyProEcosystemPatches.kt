/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/pro/SpotifyProEcosystemPatches.kt
// Kotlin / Morphe Patcher 2.7 / 7 Clean-room Ecosystem Patches:
//   - Android Auto & Car Head Unit Bridge (MediaBrowserService caller allowlist)
//   - Ultra-Lite Data Saver Image Blocker (Coil3 ImageViewTarget hook)
//   - Now Playing Vertical Scroll Lock, Fisher-Yates Shuffle+, Custom Accent Studio,
//     Vinyl Pitch & Reverb DSP, and LAN Personal Server Audio Streamer.

package app.zaxor.patches.spotify.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_AUDIO
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_LYRICS_VAULT
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PRIVACY
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SETUP
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.HOOKS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val COIL_IMAGE_VIEW_TARGET = "Lcoil3/target/ImageViewTarget;"

internal fun isAndroidAutoAllowlistMethod(m: Method): Boolean {
    if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "Z") return false
    if (m.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;")) return false
    val insns = m.implementation?.instructions ?: return false
    var hasGearhead = false
    var hasAutoTest = false
    for (i in insns) {
        val s = ((i as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
        if (s == "com.google.android.projection.gearhead") hasGearhead = true
        if (s == "com.spotify.auto.mediatest") hasAutoTest = true
    }
    return hasGearhead && hasAutoTest
}

@Suppress("unused")
val androidAutoCarBridgePatch = patch(
    name = "Android Auto & Car Head Unit Bridge",
    description = "Expands SpotifyMediaBrowserService caller verification so patched and cloned Spotify builds work seamlessly on Android Auto, DHU, and Headunit Reloaded.",
    default = true,
) {
    category(CATEGORY_SETUP)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.ANDROID_AUTO_CAR_BRIDGE)
        var patched = 0
        classDefForEach { cd ->
            if (cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            val target = cd.methods.firstOrNull(::isAndroidAutoAllowlistMethod) ?: return@classDefForEach
            val mut = mutableClassDefBy(cd).methods.first { it == target }
            if ((mut.implementation?.registerCount ?: 0) < 2) return@classDefForEach
            val origEntry = mut.getInstruction(0)
            val lbl = "zx_auto_orig_$patched"
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p1}, $HOOKS_CLASS->isAndroidAutoCallerAllowed(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :$lbl
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel(lbl, origEntry),
            )
            patched++
        }
        if (patched == 0) {
            throw PatchException("Spotify Android Auto caller allowlist method not found")
        }
    }
}

@Suppress("unused")
val ultraLiteImageBlockerPatch = patch(
    name = "Ultra-Lite Data Saver Image Blocker",
    description = "Skips remote artwork and avatar rendering in Coil3 ImageViewTarget when toggled on in Aurora Hub for maximum mobile-data savings and low-RAM performance. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.ULTRA_LITE_IMAGE_BLOCKER)
        val cls = mutableClassDefByOrNull(COIL_IMAGE_VIEW_TARGET)
            ?: throw PatchException("Coil3 ImageViewTarget not found: $COIL_IMAGE_VIEW_TARGET")
        val setDrawable = cls.methods.firstOrNull {
            it.name == "setDrawable" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/drawable/Drawable;") &&
                it.implementation != null
        } ?: throw PatchException("Coil3 ImageViewTarget.setDrawable(Drawable)V not found")
        setDrawable.addInstructions(
            0,
            """
                invoke-static {p1}, $HOOKS_CLASS->filterImageDrawable(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
                move-result-object p1
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val nowPlayingScrollLockPatch = patch(
    name = "Now Playing Vertical Scroll Lock",
    description = "Prevents accidental vertical scrolling into Lyrics or About Artist cards while tapping or swiping Now Playing controls. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.NOW_PLAYING_SCROLL_LOCK)
    }
}

@Suppress("unused")
val trueRandomShufflePlusPatch = patch(
    name = "True Random Fisher-Yates Queue Shuffler",
    description = "Adds an unbiased SecureRandom Fisher-Yates permutation engine inside Aurora Hub to break repetitive queue shuffle patterns. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.TRUE_RANDOM_SHUFFLE_PLUS)
    }
}

@Suppress("unused")
val customAccentThemeStudioPatch = patch(
    name = "Custom Accent & Theme Color Studio",
    description = "Unlocks live-switchable accent color presets (Cyber Cyan, Sakura Rose, Violet, Amber Gold, Catppuccin) and custom #RRGGBB HEX tinting inside Aurora Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.CUSTOM_ACCENT_THEME_STUDIO)
    }
}

@Suppress("unused")
val vinylPitchReverbDspPatch = patch(
    name = "Vinyl Pitch, Nightcore & Slowed+Reverb DSP",
    description = "Adds non-root Android PresetReverb DSP with Slowed+Reverb, Vaporwave, Deep Vinyl, and Nightcore speed/pitch profiles inside Aurora Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.VINYL_PITCH_REVERB_DSP)
    }
}

@Suppress("unused")
val lanServerAudioStreamerPatch = patch(
    name = "LAN & Personal Server Audio Streamer",
    description = "Streams self-hosted HTTP/HTTPS personal audio servers (LAN NAS, Navidrome, Subsonic, WebDAV) directly inside Spotify Aurora Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAN_SERVER_AUDIO_STREAMER)
    }
}

@Suppress("unused")
val stereoBalanceMonoStudioPatch = patch(
    name = "Stereo Balance & Single-Ear Mono Studio",
    description = "Adds left/right stereo balance calibration and single-ear Mono downmix comfort controls inside Spotify Aurora Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_AUDIO)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.STEREO_BALANCE_MONO_STUDIO)
    }
}

@Suppress("unused")
val crossPlatformSonglinkPatch = patch(
    name = "Cross-Platform Songlink Track Converter",
    description = "Adds 1-tap conversion of Spotify track links into universal Songlink (odesli.co) and YouTube Music search URLs inside Aurora Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.CROSS_PLATFORM_SONGLINK)
    }
}

@Suppress("unused")
val focusPomodoroTimerPatch = patch(
    name = "Focus Pomodoro Music Session Timer",
    description = "Adds a 25/5 and 50/10 Focus Pomodoro timer inside Aurora Hub that auto-pauses Spotify at focus end and resumes after break. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.FOCUS_POMODORO_TIMER)
    }
}

@Suppress("unused")
val hdArtworkMetadataSaverPatch = patch(
    name = "HD Album Artwork & Metadata Saver",
    description = "Captures active track metadata and saves clean HD Songlink track snapshots to Documents/SpotifyX0R inside Aurora Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_LYRICS_VAULT)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.HD_ARTWORK_METADATA_SAVER)
    }
}
