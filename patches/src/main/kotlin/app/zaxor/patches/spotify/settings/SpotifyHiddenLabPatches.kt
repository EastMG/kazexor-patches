/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/settings/SpotifyHiddenLabPatches.kt
// Kotlin / Morphe Patcher 2.7 / 4 standalone Hidden Lab patches (18 bytecode-verified RemoteConfig flags)
// Default = true in Morphe Recommended, OFF by default inside Aurora v6.0 Settings Hub with 1-tap Restart.

package app.zaxor.patches.spotify.settings

import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SETTINGS
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlags
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

internal val SPOTIFY_LAB_KARAOKE_FLAGS = listOf(
    "enable_vocal_removal",
    "enable_vocal_removal_mask_v2",
)

internal val SPOTIFY_LAB_TRANSCRIPT_PIP_FLAGS = listOf(
    "enable_transcript_npv",
    "enable_transcript_translation",
    "enable_podcast_chapter_transcripts",
    "enable_pip_setting",
    "enable_video_quality_setting",
    "enable_video_selection_sheet",
)

internal val SPOTIFY_LAB_PLAYBACK_UX_FLAGS = listOf(
    "enable_speed_control_page",
    "enable_speed_control_popup_page",
    "enable_speed_shortcuts_v2",
    "enable_sleeptimer_fade_out",
    "enable_queue_peek_on_add",
    "enable_queued_badge",
    "enable_equalizer",
)

internal val SPOTIFY_LAB_DJ_CAR_FLAGS = listOf(
    "enable_dj_persona_v2",
    "enable_dj_voice_commentary_setting",
    "enable_lossless_signifiers_when_car_is_connected",
)

internal val SPOTIFY_LAB_AUTOMIX_CROSSFADE_FLAGS = listOf(
    "automix_enabled",
    "auto_mix_enabled_for_dj",
    "automix_track_order_context_menu_enabled",
    "crossfade_enabled",
    "always_use_equalizer",
    "enable_controlling_remote_device_equalizer",
)

internal val SPOTIFY_LAB_MUSIC_VIDEOS_FLAGS = listOf(
    "music_video_enabled",
    "music_videos_toggle_visible",
    "allow_showing_music_videos_setting",
    "audio_switch_button_animated_for_music_videos",
    "full_length_music_video_and_tentpole_enabled",
    "music_video_deeplink_on_free_enabled",
    "enable_music_videos_lyrics",
)

internal val SPOTIFY_LAB_LYRICS_PRO_FLAGS = listOf(
    "enable_lyrics_multilanguage",
    "enable_lyrics_fullscreen_from_anywhere",
    "enable_translated_lyrics_request_sharing",
    "lyrics_on_car_player_enabled",
    "lyrics_offline_enabled",
    "lyrics_stickers_picker_enabled",
    "enable_lyrics_sticker_creation",
    "sync_lyrics_enabled",
)

internal val SPOTIFY_LAB_JAM_SOCIAL_FLAGS = listOf(
    "enable_free_user_jam_hosting",
    "jam_listen_along_access_enabled",
    "jam_listen_along_lists_enabled",
    "jam_invites_in_car_enabled",
    "add_to_blend_enabled",
    "advanced_curation_enabled",
)

@Suppress("unused")
val spotifyKaraokeVocalLabPatch = patch(
    name = "Karaoke Vocal Isolation Lab",
    description = "Unlocks Spotify's hidden vocal-removal & Karaoke mask v2 client flags with a live toggle and 1-tap Restart inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_KARAOKE_VOCAL_REMOVAL)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_KARAOKE_FLAGS,
            predicateMethod = "isLabKaraokeVocalRemovalEnabled",
            forceTrue = true,
            requireAtLeast = 1,
            labelPrefix = "zx_lab_karaoke",
        )
    }
}

@Suppress("unused")
val spotifyTranscriptVideoPipLabPatch = patch(
    name = "Podcast Transcript & Video PiP Lab",
    description = "Unlocks Spotify's hidden podcast transcripts, transcript translation, chapter transcripts, Video PiP and video quality picker flags with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_TRANSCRIPT_VIDEO_PIP)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_TRANSCRIPT_PIP_FLAGS,
            predicateMethod = "isLabTranscriptAndPipEnabled",
            forceTrue = true,
            requireAtLeast = 4,
            labelPrefix = "zx_lab_txpip",
        )
    }
}

@Suppress("unused")
val spotifyPlaybackUxLabPatch = patch(
    name = "Playback Speed v2, Queue Peek & Fade Lab",
    description = "Unlocks Spotify's hidden Speed Control v2 page/shortcuts, Sleep Timer fade-out, Queue Peek/Badge, and native Equalizer client flags with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_PLAYBACK_UX_SUITE)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_PLAYBACK_UX_FLAGS,
            predicateMethod = "isLabPlaybackUxEnabled",
            forceTrue = true,
            requireAtLeast = 5,
            labelPrefix = "zx_lab_playux",
        )
    }
}

@Suppress("unused")
val spotifyDjCarSignifiersLabPatch = patch(
    name = "AI DJ Persona v2 & Car Lossless Badge Lab",
    description = "Unlocks Spotify's hidden AI DJ Persona v2, DJ voice commentary setting, and Car Lossless audio signifier client flags with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_DJ_CAR_SIGNIFIERS)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_DJ_CAR_FLAGS,
            predicateMethod = "isLabDjAndCarSignifiersEnabled",
            forceTrue = true,
            requireAtLeast = 2,
            labelPrefix = "zx_lab_djcar",
        )
    }
}

@Suppress("unused")
val spotifyAutomixCrossfadeLabPatch = patch(
    name = "AI AutoMix, Crossfade & Remote EQ Lab",
    description = "Unlocks 6 hidden Spotify audio transition & EQ flags (AutoMix, DJ AutoMix, Crossfade, Always-On Equalizer, Remote Device EQ) with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_AUTOMIX_CROSSFADE)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_AUTOMIX_CROSSFADE_FLAGS,
            predicateMethod = "isLabAutomixCrossfadeEnabled",
            forceTrue = true,
            requireAtLeast = 4,
            labelPrefix = "zx_lab_automix",
        )
    }
}

@Suppress("unused")
val spotifyMusicVideosLabPatch = patch(
    name = "Music Videos & Full-Length Switch Lab",
    description = "Unlocks 7 hidden Spotify Music Video client flags (animated Audio/MV switch, full-length MVs, settings toggle, MV lyrics) with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_MUSIC_VIDEOS_SUITE)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_MUSIC_VIDEOS_FLAGS,
            predicateMethod = "isLabMusicVideosEnabled",
            forceTrue = true,
            requireAtLeast = 5,
            labelPrefix = "zx_lab_mv",
        )
    }
}

@Suppress("unused")
val spotifyLyricsProLabPatch = patch(
    name = "Multi-Language Lyrics, Stickers & Car Lab",
    description = "Unlocks 8 hidden Spotify Lyrics client flags (multi-language translation, fullscreen anywhere, offline lyrics, stickers, Car Player lyrics) with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_LYRICS_PRO_SUITE)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_LYRICS_PRO_FLAGS,
            predicateMethod = "isLabLyricsProEnabled",
            forceTrue = true,
            requireAtLeast = 5,
            labelPrefix = "zx_lab_lyricspro",
        )
    }
}

@Suppress("unused")
val spotifyJamSocialLabPatch = patch(
    name = "Free Jam Hosting & Listen-Along Lab",
    description = "Unlocks 6 hidden Spotify Jam & social listening flags (Free Jam hosting, Listen-Along lists, in-car Jam invites, Blend add-to, advanced curation) with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_JAM_SOCIAL_SUITE)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_JAM_SOCIAL_FLAGS,
            predicateMethod = "isLabJamSocialEnabled",
            forceTrue = true,
            requireAtLeast = 4,
            labelPrefix = "zx_lab_jam",
        )
    }
}
