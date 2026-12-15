/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.spotify;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

final class PodcastSponsors {
    private static volatile ScheduledExecutorService worker;
    private final ScheduledExecutorService queue;
    private String current;
    private long duration, refreshAt, lastEnd;
    private List<long[]> segments = new ArrayList<>();

    private PodcastSponsors(ScheduledExecutorService queue) { this.queue = queue; }

    private static boolean enabled() {
        return SpotifySettings.isFeatureActive(SpotifyPatchFeature.PODCAST_SPONSORS);
    }

    static synchronized void sync() {
        if (!enabled() || SpotifySettings.getAppContext() == null) {
            if (worker != null) worker.shutdownNow();
            worker = null;
        } else if (worker == null) {
            worker = Executors.newSingleThreadScheduledExecutor();
            PodcastSponsors instance = new PodcastSponsors(worker);
            worker.execute(instance::tick);
        }
    }

    private static String identify(MediaMetadata meta) {
        if (meta == null) return null;
        String id = PodcastSegments.episode(meta.getString(MediaMetadata.METADATA_KEY_MEDIA_ID));
        return id != null ? id : PodcastSegments.episode(meta.getString(MediaMetadata.METADATA_KEY_MEDIA_URI));
    }

    private static long position(PlaybackState state, long now) {
        long start = state.getPosition();
        if (start < 0 || state.getPlaybackSpeed() <= 0) return -1;
        long updated = state.getLastPositionUpdateTime();
        return updated <= 0 ? start : start + (long) (Math.max(0L, now - updated) * state.getPlaybackSpeed());
    }

    private void tick() {
        if (worker != queue || !enabled()) return;
        long delay = 5000;
        try {
            Context app = SpotifySettings.getAppContext();
            NotificationManager manager = app.getSystemService(NotificationManager.class);
            for (StatusBarNotification posted : manager.getActiveNotifications()) {
                if (!app.getPackageName().equals(posted.getPackageName())) continue;
                Object value = posted.getNotification().extras.get(Notification.EXTRA_MEDIA_SESSION);
                if (!(value instanceof MediaSession.Token)) continue;
                MediaController c = new MediaController(app, (MediaSession.Token) value);
                if (!app.getPackageName().equals(c.getPackageName())) continue;
                MediaMetadata meta = c.getMetadata();
                String id = identify(meta);
                PlaybackState state = c.getPlaybackState();
                if (id == null || state == null || state.getState() != PlaybackState.STATE_PLAYING
                        || (state.getActions() & PlaybackState.ACTION_SEEK_TO) == 0) continue;
                long length = meta.getLong(MediaMetadata.METADATA_KEY_DURATION);
                if (length <= 0) continue;
                long now = SystemClock.elapsedRealtime();
                if (!id.equals(current) || length != duration) {
                    current = id;
                    duration = length;
                    lastEnd = -1;
                    refreshAt = 0;
                    segments.clear();
                }
                if (now >= refreshAt) {
                    refreshAt = now + 120000;
                    if (worker != queue || !enabled()) return;
                    segments = PodcastSegments.parse(PodcastSegments.lookup(id), id, length);
                    refreshAt = now + 1800000;
                    delay = 100;
                    break;
                }
                if (segments.isEmpty()) break;
                delay = 900;
                long pos = position(state, now);
                if (pos < 0) break;
                long end = PodcastSegments.target(segments, pos, lastEnd);
                if (end > pos && worker == queue && enabled()) {
                    MediaMetadata latest = c.getMetadata();
                    PlaybackState playing = c.getPlaybackState();
                    if (id.equals(identify(latest)) && latest.getLong(MediaMetadata.METADATA_KEY_DURATION) == length
                            && playing != null && playing.getState() == PlaybackState.STATE_PLAYING
                            && (playing.getActions() & PlaybackState.ACTION_SEEK_TO) != 0
                            && PodcastSegments.target(segments, position(playing, SystemClock.elapsedRealtime()), lastEnd) == end) {
                        c.getTransportControls().seekTo(end);
                        lastEnd = end;
                    }
                }
                break;
            }
        } catch (Exception unavailable) {
            delay = 15000;
        }
        synchronized (PodcastSponsors.class) {
            if (worker == queue && enabled()) queue.schedule(this::tick, delay, TimeUnit.MILLISECONDS);
        }
    }
}
