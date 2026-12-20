/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import java.lang.ref.WeakReference;
import android.service.notification.NotificationListenerService;
import android.view.WindowManager;
import android.widget.Toast;

/** Android requires an enabled listener identity for session access. No notification callbacks. */
public final class LocketMusicAccess extends NotificationListenerService {
    private static boolean active() {
        return LocketSettings.isActive(LocketPatchFeature.CAPTIONS_OVERLAYS);
    }

    private static ComponentName component(Context context) {
        return new ComponentName(context, LocketMusicAccess.class);
    }

    private static final long LIFETIME = 120_000L;
    private static String[] choice;
    private static WeakReference<Object> previewState;
    private static Object previewSong;
    private static long expires;

    static synchronized void clearChoice() {
        choice = null;
        previewState = null;
        previewSong = null;
        expires = 0;
    }

    static synchronized void select(String title, String artist) {
        clearChoice();
        if (!active() || clean(title).isEmpty()) return;
        choice = new String[]{clean(title), clean(artist)};
        expires = SystemClock.elapsedRealtime() + LIFETIME;
        long deadline = expires;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            synchronized (LocketMusicAccess.class) {
                if (expires == deadline) clearChoice();
            }
        }, LIFETIME);
    }

    private static synchronized boolean available() {
        if (choice == null) return false;
        if (!active() || SystemClock.elapsedRealtime() >= expires) clearChoice();
        return choice != null;
    }

    public static synchronized String[] selection(Object state, Object stock) {
        if (stock != null) clearChoice();
        if (!available() || state == null || (previewState != null && previewState.get() != state)) return null;
        return choice;
    }

    public static synchronized boolean bindPreview(Object state, String[] selected, Object song) {
        if (selected == null || selected != selection(state, null) || song == null) return false;
        previewState = new WeakReference<>(state);
        previewSong = song;
        return true;
    }

    public static synchronized Object draftSong(Object state, Object stock) {
        if (stock != null) {
            clearChoice();
            return stock;
        }
        if (!available() || state == null || previewState == null || previewState.get() != state) return null;
        Object result = previewSong;
        clearChoice();
        return result;
    }

    static void disable(Context context) {
        clearChoice();
        if (context == null) return;
        try {
            PackageManager pm = context.getPackageManager();
            ComponentName name = component(context);
            if (pm.getComponentEnabledSetting(name) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                pm.setComponentEnabledSetting(name, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
                        PackageManager.DONT_KILL_APP);
            }
        } catch (RuntimeException unavailable) {
            // The optional manifest component may be absent from this build.
        }
    }

    private static String clean(String value) {
        if (value == null || value.length() > 256) return "";
        return value.replaceAll("[\\p{Cc}\\p{Cf}\\p{Zl}\\p{Zp}]+", " ").trim();
    }

    static String caption(String title, String artist) {
        String track = clean(title);
        String by = clean(artist);
        if (track.isEmpty()) return "";
        return by.isEmpty() || by.equals(track) ? track : track + " — " + by;
    }

    static boolean supported(String player) {
        return "com.google.android.apps.youtube.music".equals(player) || "com.spotify.music".equals(player);
    }

    private static String[] playing(Context context) {
        if (!active()) return null;
        MediaSessionManager manager = context.getSystemService(MediaSessionManager.class);
        if (manager == null) return null;
        for (MediaController controller : manager.getActiveSessions(component(context))) {
            if (!supported(controller.getPackageName())) continue;
            PlaybackState state = controller.getPlaybackState();
            if (state == null || state.getState() != PlaybackState.STATE_PLAYING) continue;
            MediaMetadata data = controller.getMetadata();
            if (data == null) continue;
            String title = data.getString(MediaMetadata.METADATA_KEY_TITLE);
            if (clean(title).isEmpty()) title = data.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
            String artist = data.getString(MediaMetadata.METADATA_KEY_ARTIST);
            if (clean(artist).isEmpty()) artist = data.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
            if (!clean(title).isEmpty()) return new String[]{clean(title), clean(artist)};
        }
        return null;
    }

    static String current(Context context) {
        String[] song = playing(context);
        return song == null ? "" : caption(song[0], song[1]);
    }

    private static void settings(Activity host, boolean vi) {
        if (!active()) return;
        try {
            host.getPackageManager().setComponentEnabledSetting(component(host),
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
            host.startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        } catch (RuntimeException unavailable) {
            disable(host);
            Toast.makeText(host, vi ? "Không mở được cài đặt quyền." : "Cannot open access settings.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    static void show(Activity host) {
        show(host, null);
    }

    private static void show(Activity host, String[] expected) {
        if (!active() || host == null || host.isFinishing() || host.isDestroyed()) return;
        boolean vi = LocketSettings.isVietnamese();
        AlertDialog.Builder builder = new AlertDialog.Builder(host)
                .setTitle(vi ? "Đang phát" : "Now playing")
                .setNegativeButton(android.R.string.cancel, null);
        android.widget.Button use = new android.widget.Button(host);
        String[] displayed = null;
        try {
            if (host.getPackageManager().getComponentEnabledSetting(component(host))
                    != PackageManager.COMPONENT_ENABLED_STATE_ENABLED) throw new SecurityException();
            String[] song = playing(host);
            if (expected != null && java.util.Arrays.equals(expected, song)) {
                select(song[0], song[1]);
                Toast.makeText(host, vi ? "Mở chú thích nhạc trống trong 2 phút tới."
                        : "Open an empty music caption within 2 minutes.", Toast.LENGTH_LONG).show();
                return;
            }
            if (song == null) {
                builder.setMessage(vi ? "Hãy phát một bài trên YouTube Music hoặc Spotify rồi thử lại."
                        : "Play a song in YouTube Music or Spotify, then try again.");
            } else {
                String text = caption(song[0], song[1]);
                String message = expected == null ? text : (vi
                        ? "Bài hát đã đổi. Xác nhận lại bài đang phát.\n\n"
                        : "The track changed. Confirm the new track.\n\n") + text;
                builder.setMessage(message).setPositiveButton(vi ? "Sao chép" : "Copy", (dialog, which) -> {
                    if (!active()) return;
                    try {
                        ClipboardManager clipboard = host.getSystemService(ClipboardManager.class);
                        if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("Music", text));
                    } catch (RuntimeException unavailable) {
                        Toast.makeText(host, vi ? "Không sao chép được." : "Cannot copy.", Toast.LENGTH_SHORT).show();
                    }
                });
                use.setText(vi ? "Dùng cho chú thích nhạc tiếp theo" : "Use for next music caption");
                use.setAllCaps(false);
                builder.setView(use);
                displayed = song;
            }
            builder.setNeutralButton(vi ? "Cập nhật" : "Refresh", (dialog, which) -> show(host));
        } catch (SecurityException denied) {
            builder.setMessage(vi
                    ? "Android yêu cầu quyền truy cập thông báo để xem phiên phát nhạc. Đây là quyền rộng. Bản vá chỉ lấy tên bài và nghệ sĩ từ YouTube Music hoặc Spotify khi bạn yêu cầu. Sau khi cấp quyền cho Locket, mở lại mục này. Bạn có thể thu hồi quyền trong cài đặt Android."
                    : "Android requires notification access to see media sessions. This is a broad permission. This patch only looks up the title and artist from YouTube Music or Spotify on request. Grant access to Locket, then reopen this tool. You can revoke access in Android settings.")
                    .setPositiveButton(vi ? "Mở cài đặt" : "Open settings", (dialog, which) -> settings(host, vi));
        } catch (RuntimeException unavailable) {
            builder.setMessage(vi ? "Không đọc được phiên nhạc." : "Cannot read the media session.");
        }
        if (available()) {
            builder.setNegativeButton(vi ? "Bỏ bài đã chọn" : "Clear track", (d, w) -> clearChoice());
        }
        AlertDialog dialog = builder.create();
        if (displayed != null) {
            String[] selected = displayed;
            use.setOnClickListener(view -> {
                if (!dialog.isShowing() || !active()) return;
                dialog.dismiss();
                // Xác nhận lại phiên phát khi người dùng yêu cầu thay bài, không theo dõi nền.
                clearChoice();
                show(host, selected);
            });
        }
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
    }
}
