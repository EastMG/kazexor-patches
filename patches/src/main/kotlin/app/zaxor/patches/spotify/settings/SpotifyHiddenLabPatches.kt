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

internal val SPOTIFY_LAB_DIRECT_CHAT_FLAGS = listOf(
    "chat_enabled",
    "can_send_message",
    "creator_element_group_chat",
    "npv_floating_chat_enabled",
    "tabbed_chat_header_enabled",
    "sticker_chat_preview_enabled",
    "chat_playlist_header_enabled",
    "minichat_enabled",
    "minichat_thinking_glow_enabled",
    "use_chat_playlist_generation",
    "realtime_voice_enabled",
)

internal val SPOTIFY_LAB_DJ_MIXING_FLAGS = listOf(
    "mixing_transition_enabled",
    "add_to_playlist_in_transition_edit_sheet_enabled",
    "copy_selected_speeds_and_transitions_enabled",
    "curate_transitions_in_ac",
    "share_button_in_transition_edit_sheet_enabled",
    "transition_save_to_non_mixed_enabled",
    "enable_prompted_playlist_provider_registration",
    "enable_prompt_suggestions",
    "modify_prompt_enabled",
    "mixing_shimmer_for_prompted_playlists_enabled",
)

internal val SPOTIFY_LAB_SNAKE_GESTURES_FLAGS = listOf(
    "cover_art_snake_enabled",
    "swipe_to_queue_enabled",
    "tap_to_mute_gesture_enabled",
    "enable_multitap_seek_square_cover_art",
    "enable_playlist_episode_swipe_actions",
    "use_quick_settings_grid",
    "recently_played_grid_enabled",
    "one_click_clip_creation_enabled",
)

internal val SPOTIFY_LAB_CURATOR_COMMENTS_FLAGS = listOf(
    "playlist_curator_stats_enabled",
    "enable_live_follower_count",
    "listening_party_card_enabled",
    "social_handle_enabled",
    "settings_username_social_handle_enabled",
    "show_social_radar_status_indicator",
    "enable_comments_card",
    "enable_comments_npv_widget",
    "clip_notes_enabled",
)

internal val SPOTIFY_LAB_VISUAL_ICONS_FLAGS = listOf(
    "custom_app_icons_enabled",
    "dynamic_daylist_app_icon_enabled",
    "enable_dynamic_colors",
    "customizable_widget",
    "folder_stacked_artwork_enabled",
    "home_condensed_shortcuts_enabled",
)

internal val SPOTIFY_LAB_BEAT_QUEUE_FLAGS = listOf(
    "beat_matched_repeat_enabled",
    "is_swipe_to_play_next_in_queue_enabled",
    "is_queue_peek_persistent_enabled",
    "floating_skip_ahead_button",
    "enable_reshuffle",
    "enable_remote_downloads",
)

internal val SPOTIFY_LAB_IMPORT_BLENDS_FLAGS = listOf(
    "import_music_entry_point_enabled",
    "import_progress_enabled",
    "import_notifications_enabled",
    "group_blends_enabled",
    "hide_from_blend_enabled",
    "daylist_snapshot_enabled",
    "enable_auto_create_playlist",
    "content_filter_stacking_enabled",
    "filter_reordering_enabled",
    "embedded_sort_bottom_sheet_enabled",
)

internal val SPOTIFY_LAB_SMART_GLASSES_FLAGS = listOf(
    "glasses_detection_enabled",
    "glasses_projected_experience_enabled",
    "enable_notifying_wearos_watch",
)

internal val SPOTIFY_LAB_INTERNAL_DEBUG_FLAGS = listOf(
    "enable_debug_tools",
    "enable_debug_view_overlay",
    "enable_debug_metrics",
    "show_debug_info",
    "connection_quality_report_enabled",
    "traffic_stats_enabled",
    "remote_debugging_enabled",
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

@Suppress("unused")
val spotifyDirectChatMinichatLabPatch = patch(
    name = "Spotify Direct Chat & AI MiniChat Lab",
    description = "Unlocks 11 hidden Spotify chat & AI assistant flags (Direct Chat, Group Chat, floating NPV chat, AI MiniChat playlist generation, realtime voice) with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_DIRECT_CHAT_MINICHAT)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_DIRECT_CHAT_FLAGS,
            predicateMethod = "isLabDirectChatMinichatEnabled",
            forceTrue = true,
            requireAtLeast = 6,
            labelPrefix = "zx_lab_chat",
        )
    }
}

@Suppress("unused")
val spotifyDjMixingAiPlaylistLabPatch = patch(
    name = "DJ Mixing Transitions & AI Playlist Lab",
    description = "Unlocks 10 hidden Spotify DJ transition editor & AI Prompted Playlist flags with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_DJ_MIXING_AI_PLAYLIST)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_DJ_MIXING_FLAGS,
            predicateMethod = "isLabDjMixingAiPlaylistEnabled",
            forceTrue = true,
            requireAtLeast = 6,
            labelPrefix = "zx_lab_djmix",
        )
    }
}

@Suppress("unused")
val spotifySnakePowerGesturesLabPatch = patch(
    name = "Cover Art Snake Game & Power Gestures Lab",
    description = "Unlocks Spotify's hidden Cover Art Snake mini-game, swipe-to-queue, tap-to-mute, multitap cover seek, and quick-settings grid with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_SNAKE_POWER_GESTURES)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_SNAKE_GESTURES_FLAGS,
            predicateMethod = "isLabSnakePowerGesturesEnabled",
            forceTrue = true,
            requireAtLeast = 5,
            labelPrefix = "zx_lab_snake",
        )
    }
}

@Suppress("unused")
val spotifySocialCuratorCommentsLabPatch = patch(
    name = "Curator Stats, Listening Party & Comments Lab",
    description = "Unlocks 9 hidden Spotify social & analytics flags (Playlist Curator Stats, live follower count, Listening Party, Social Handle, comments, clip notes) with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_SOCIAL_CURATOR_COMMENTS)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_CURATOR_COMMENTS_FLAGS,
            predicateMethod = "isLabSocialCuratorCommentsEnabled",
            forceTrue = true,
            requireAtLeast = 6,
            labelPrefix = "zx_lab_curator",
        )
    }
}

@Suppress("unused")
val spotifyVisualIconsColorsLabPatch = patch(
    name = "Custom Icons, Dynamic Colors & Widget Lab",
    description = "Unlocks 6 hidden Spotify appearance flags (official Custom App Icons, Dynamic Daylist icon, Material You Dynamic Colors, customizable widget, stacked folder artwork) with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_VISUAL_ICONS_COLORS)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_VISUAL_ICONS_FLAGS,
            predicateMethod = "isLabVisualIconsColorsEnabled",
            forceTrue = true,
            requireAtLeast = 4,
            labelPrefix = "zx_lab_icons",
        )
    }
}

@Suppress("unused")
val spotifyBeatRepeatProQueueLabPatch = patch(
    name = "Beat-Matched Repeat & Pro Queue Lab",
    description = "Unlocks 6 hidden Spotify playback flags (Beat-Matched Repeat, swipe-to-play-next, persistent Queue Peek, floating skip-ahead, Reshuffle, remote downloads) with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_BEAT_REPEAT_PRO_QUEUE)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_BEAT_QUEUE_FLAGS,
            predicateMethod = "isLabBeatRepeatProQueueEnabled",
            forceTrue = true,
            requireAtLeast = 4,
            labelPrefix = "zx_lab_beat",
        )
    }
}

@Suppress("unused")
val spotifyImportBlendsFiltersLabPatch = patch(
    name = "Import Music, Group Blends & Smart Filters Lab",
    description = "Unlocks 10 hidden Spotify library flags (official Import Music tool, Group Blends, hide-from-Blend, Daylist snapshots, stacked content filters) with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_IMPORT_BLENDS_FILTERS)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_IMPORT_BLENDS_FLAGS,
            predicateMethod = "isLabImportBlendsFiltersEnabled",
            forceTrue = true,
            requireAtLeast = 6,
            labelPrefix = "zx_lab_import",
        )
    }
}

@Suppress("unused")
val spotifySmartGlassesWearLabPatch = patch(
    name = "Smart Glasses & WearOS Companion Lab",
    description = "Unlocks 3 hidden Spotify wearable flags (Smart Glasses detection, projected glasses mode, WearOS watch companion notifications) with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_SMART_GLASSES_WEAR)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_SMART_GLASSES_FLAGS,
            predicateMethod = "isLabSmartGlassesWearEnabled",
            forceTrue = true,
            requireAtLeast = 2,
            labelPrefix = "zx_lab_glasses",
        )
    }
}

@Suppress("unused")
val spotifyInternalDebugSuiteLabPatch = patch(
    name = "Spotify Internal Developer & Debug Tools Lab",
    description = "Unlocks 7 hidden Spotify internal developer flags (Debug Tools, Debug View overlay, metrics, network quality & traffic stats, remote debugging) with a live toggle inside Aurora Hub. [Off by default, toggle in Aurora X0R]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_INTERNAL_DEBUG_SUITE)
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_INTERNAL_DEBUG_FLAGS,
            predicateMethod = "isLabInternalDebugSuiteEnabled",
            forceTrue = true,
            requireAtLeast = 4,
            labelPrefix = "zx_lab_debug",
        )
    }
}
