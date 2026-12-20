/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketRuntime.java
// Java / Android API 26+ / Native 2.6.0 lifecycle runtime, Exclusive Settings Entry & opt-in Floating Pill

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.io.File;
import java.lang.ref.WeakReference;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.regex.Pattern;
import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class LocketRuntime {

    private static final String TAG_PILL = "kazexor_locket_x0r_pill";
    private static final int LOCKET_GOLD = 0xFFFFB800;
    private static final int LOCKET_AMBER = 0xFFFF7A00;

    private static WeakReference<Application> installed = new WeakReference<>(null);
    private static WeakReference<Activity> foreground = new WeakReference<>(null);

    static Activity foregroundActivity() { return foreground.get(); }
    private static volatile int resumedActivities = 0;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Activity, SettingsWatcher> SETTINGS_WATCHERS = new WeakHashMap<>();

    private LocketRuntime() {}

    static boolean isExtensionScreen(Activity activity) {
        return activity instanceof LocketSettingsActivity || activity instanceof LocketStudioActivity
                || activity instanceof LocketArchiveActivity;
    }

    public static synchronized void install(Context ctx) {
        if (ctx == null) return;
        Context appCtx = ctx.getApplicationContext();
        if (!(appCtx instanceof Application) || installed.get() == appCtx) return;
        installed = new WeakReference<>((Application) appCtx);
        resumedActivities = 0;

        ((Application) appCtx).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                applyWindowPreferences(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityResumed(Activity activity) {
                if (activity == null) return;
                resumedActivities++;
                foreground = new WeakReference<>(activity);
                if (!(activity instanceof LocketSettingsActivity)) {
                    LocketAppLock.onActivityResumed(activity);
                    applyWindowPreferences(activity);
                    if (isExtensionScreen(activity)) return;
                    LocketViewfinderOverlay.syncForActivity(activity);
                    syncFloatingPill(activity);
                    syncExclusiveSettingsEntry(activity);
                    AuroraExclusiveSettingsEntry.ensureLauncherShortcut(
                            activity,
                            "kazexor_locket_settings",
                            "Locket X0R",
                            "Locket Aurora Control Hub",
                            "zaxor-locket://settings"
                    );
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                stopSettingsWatcher(activity);
                LocketViewfinderOverlay.onPause(activity);
                if (foreground.get() == activity) foreground.clear();
                resumedActivities = Math.max(0, resumedActivities - 1);
                if (resumedActivities == 0) {
                    LocketAppLock.onBackground();
                }
            }

            @Override
            public void onActivityStopped(Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {
                stopSettingsWatcher(activity);
            }
        });
    }

    // Lifecycle and settings callbacks run on the main thread. Never retain a Window in its value.
    private static final WeakHashMap<Window, WindowOverrides> WINDOWS = new WeakHashMap<>();
    private static final WeakHashMap<Resources, OverrideValue<Float>> FONTS = new WeakHashMap<>();

    private static final class OverrideValue<T> {
        private T original;
        private T applied;

        T update(T current, T requested) {
            // A change by the host supersedes our previous baseline.
            if (applied != null && !applied.equals(current)) {
                applied = null;
                original = null;
            }
            if (requested == null) {
                T restored = applied == null ? current : original;
                applied = null;
                original = null;
                return restored;
            }
            if (applied == null) original = current;
            applied = requested;
            return requested;
        }
    }

    private static final class WindowOverrides {
        int addedFlags;
        final OverrideValue<Integer> mode = new OverrideValue<>();
        final OverrideValue<Integer> navigation = new OverrideValue<>();
        final OverrideValue<Integer> status = new OverrideValue<>();
    }

    public static void applyWindowPreferences(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        applyWindowPreferences(activity, activity.getWindow());
    }

    static void applyWindowPreferences(Activity activity, Window window) {
        if (window == null || activity.isFinishing() || activity.isDestroyed()) return;
        WindowOverrides state = WINDOWS.computeIfAbsent(window, ignored -> new WindowOverrides());
        boolean awake = LocketSettings.isActive(LocketPatchFeature.REFRESH_AWAKE);
        int requested = awake ? WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON : 0;
        if (LocketSettings.isActive(LocketPatchFeature.RECENTS_PUSH)) {
            requested |= WindowManager.LayoutParams.FLAG_SECURE;
        }
        int added = requested & ~window.getAttributes().flags;
        int removed = state.addedFlags & ~requested;
        if (added != 0) window.addFlags(added);
        if (removed != 0) window.clearFlags(removed);
        state.addedFlags = (state.addedFlags & requested) | added;

        try {
            Integer target = awake ? preferredMode(activity, LocketSettings.getPreferredRefreshHz()) : null;
            WindowManager.LayoutParams lp = window.getAttributes();
            int mode = state.mode.update(lp.preferredDisplayModeId, target);
            if (mode != lp.preferredDisplayModeId) {
                lp.preferredDisplayModeId = mode;
                window.setAttributes(lp);
            }
        } catch (RuntimeException ignored) {
            // Some displays do not expose a selectable mode.
        }

        try {
            Integer color = LocketSettings.isActive(LocketPatchFeature.AMOLED_THEME) ? Color.BLACK : null;
            int navigation = window.getNavigationBarColor();
            int status = window.getStatusBarColor();
            int newNavigation = state.navigation.update(navigation, color);
            int newStatus = state.status.update(status, color);
            if (navigation != newNavigation) window.setNavigationBarColor(newNavigation);
            if (status != newStatus) window.setStatusBarColor(newStatus);
        } catch (RuntimeException ignored) {
            // System bar appearance can be controlled by the platform.
        }
        applyFontScale(activity.getResources());
    }

    private static Integer preferredMode(Activity activity, int targetHz) {
        Display display = activity.getWindowManager() == null
                ? null : activity.getWindowManager().getDefaultDisplay();
        if (display == null) return null;
        Display.Mode current = display.getMode();
        Display.Mode best = null;
        float bestDiff = Float.MAX_VALUE;
        for (Display.Mode mode : display.getSupportedModes()) {
            if (mode.getPhysicalWidth() != current.getPhysicalWidth()
                    || mode.getPhysicalHeight() != current.getPhysicalHeight()) continue;
            float diff = Math.abs(mode.getRefreshRate() - targetHz);
            if (diff < bestDiff) {
                bestDiff = diff;
                best = mode;
            }
        }
        return best == null ? null : best.getModeId();
    }

    private static void applyFontScale(Resources resources) {
        try {
            Float scale = LocketSettings.isActive(LocketPatchFeature.CUSTOM_FONT)
                    ? LocketSettings.getFontScalePct() / 100f : null;
            OverrideValue<Float> state = FONTS.computeIfAbsent(resources, ignored -> new OverrideValue<>());
            Configuration cfg = new Configuration(resources.getConfiguration());
            float requested = state.update(cfg.fontScale, scale);
            if (Float.compare(cfg.fontScale, requested) != 0) {
                cfg.fontScale = requested;
                resources.updateConfiguration(cfg, resources.getDisplayMetrics());
            }
        } catch (RuntimeException ignored) {
            // Keep the host configuration if resources cannot be updated.
        }
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null || isExtensionScreen(activity) || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        View decor = window.getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout root = (FrameLayout) decor;
        View existing = root.findViewWithTag(TAG_PILL);
        boolean shouldShow = LocketSettings.isApplied(LocketPatchFeature.AURORA_HUB)
                && LocketSettings.isFloatingPillEnabled();
        if (!shouldShow) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;

        float d = activity.getResources().getDisplayMetrics().density;
        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(Color.BLACK);
        pill.setTextSize(11f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding((int) (10 * d), (int) (5 * d), (int) (10 * d), (int) (5 * d));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{LOCKET_GOLD, LOCKET_AMBER}
        );
        bg.setCornerRadius(18 * d);
        pill.setBackground(bg);
        pill.setElevation(8 * d);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.CENTER_VERTICAL
        );
        lp.rightMargin = (int) (8 * d);
        pill.setOnClickListener(v -> LocketSettingsDialog.show(activity, null));
        pill.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                positionPill(root, v, v.getX(), v.getY()));
        final float[] drag = new float[4];
        pill.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    drag[0] = v.getX() - event.getRawX();
                    drag[1] = v.getY() - event.getRawY();
                    drag[2] = event.getRawX();
                    drag[3] = event.getRawY();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    positionPill(root, v, event.getRawX() + drag[0], event.getRawY() + drag[1]);
                    return true;
                case MotionEvent.ACTION_UP:
                    float dx = Math.abs(event.getRawX() - drag[2]);
                    float dy = Math.abs(event.getRawY() - drag[3]);
                    if (dx < 10 * d && dy < 10 * d) {
                        v.performClick();
                    }
                    return true;
                default:
                    return false;
            }
        });
        root.addView(pill, lp);
    }

    private static void positionPill(View root, View pill, float x, float y) {
        if (root.getWidth() <= 0 || root.getHeight() <= 0) return;
        pill.setX(Math.max(root.getPaddingLeft(), Math.min(x,
                root.getWidth() - root.getPaddingRight() - pill.getWidth())));
        pill.setY(Math.max(root.getPaddingTop(), Math.min(y,
                root.getHeight() - root.getPaddingBottom() - pill.getHeight())));
    }

    private static void syncExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!LocketSettings.isApplied(LocketPatchFeature.AURORA_HUB)) {
            AuroraExclusiveSettingsEntry.detachFromActivity(activity);
            return;
        }
        evaluateExclusiveSettingsEntry(activity);
        installSettingsWatcher(activity);
    }

    private static void evaluateExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean onSettings = AuroraExclusiveSettingsEntry.isLikelySettingsScreen(
                activity, "settings", "account", "preferences");
        if (!onSettings) {
            AuroraExclusiveSettingsEntry.detachFromActivity(activity);
            return;
        }
        boolean vi = LocketSettings.isVietnamese();
        int active = LocketSettings.activeCount();
        int applied = LocketSettings.liveControlCount();
        String sub = vi
                ? (active + "/" + applied + " tính năng đang bật • Aurora v6.0")
                : (active + "/" + applied + " features active • Aurora v6.0");
        AuroraExclusiveSettingsEntry.EntrySpec spec = new AuroraExclusiveSettingsEntry.EntrySpec(
                "Locket X0R",
                sub,
                "X0R",
                LOCKET_GOLD,
                LOCKET_AMBER,
                LocketSettings.isMasterPaused(),
                () -> LocketSettingsDialog.show(activity, null)
        );
        AuroraExclusiveSettingsEntry.attachToSettingsActivity(activity, spec);
    }

    private static void installSettingsWatcher(Activity activity) {
        if (SETTINGS_WATCHERS.containsKey(activity)) return;
        SettingsWatcher watcher = new SettingsWatcher(activity);
        activity.getWindow().getDecorView().getViewTreeObserver().addOnGlobalLayoutListener(watcher);
        SETTINGS_WATCHERS.put(activity, watcher);
    }

    private static void stopSettingsWatcher(Activity activity) {
        SettingsWatcher watcher = SETTINGS_WATCHERS.remove(activity);
        if (watcher == null) return;
        MAIN.removeCallbacks(watcher);
        ViewTreeObserver observer = activity.getWindow().getDecorView().getViewTreeObserver();
        if (observer.isAlive()) observer.removeOnGlobalLayoutListener(watcher);
    }

    private static final class SettingsWatcher implements ViewTreeObserver.OnGlobalLayoutListener, Runnable {
        private final WeakReference<Activity> owner;
        private long nextCheck;
        private boolean pending;

        SettingsWatcher(Activity activity) {
            owner = new WeakReference<>(activity);
        }

        @Override public void onGlobalLayout() {
            // Gộp các lần đổi bố cục, luôn đọc trạng thái cuối của cửa sổ.
            if (pending) return;
            pending = MAIN.postAtTime(this, Math.max(android.os.SystemClock.uptimeMillis(), nextCheck));
        }

        @Override public void run() {
            pending = false;
            Activity activity = owner.get();
            if (activity == null || SETTINGS_WATCHERS.get(activity) != this) return;
            nextCheck = android.os.SystemClock.uptimeMillis() + 350L;
            evaluateExclusiveSettingsEntry(activity);
        }
    }

    private static final Pattern COIL_METADATA = Pattern.compile("[0-9a-f]{64}[.]0");

    public static synchronized long cleanCacheNow(Context ctx) {
        if (ctx == null) return 0L;
        long bytes = 0L;
        try {
            File cache = ctx.getCacheDir();
            if (cache == null) return 0L;
            File coil = new File(cache, "coil3_disk_cache");
            if (!Files.isDirectory(coil.toPath(), LinkOption.NOFOLLOW_LINKS)) return 0L;
            File[] entries = coil.listFiles();
            if (entries == null) return 0L;
            for (File meta : entries) {
                if (Thread.currentThread().isInterrupted()) break;
                String name = meta.getName();
                if (!COIL_METADATA.matcher(name).matches()) continue;
                String key = name.substring(0, 64);
                File data = new File(coil, key + ".1");
                // Leave the journal, incomplete pairs and active edits to Coil.
                if (!Files.isRegularFile(meta.toPath(), LinkOption.NOFOLLOW_LINKS)
                        || !Files.isRegularFile(data.toPath(), LinkOption.NOFOLLOW_LINKS)
                        || new File(coil, key + ".0.tmp").exists()
                        || new File(coil, key + ".1.tmp").exists()) continue;
                long metaSize = meta.length();
                long dataSize = data.length();
                if (meta.delete()) {
                    bytes += metaSize;
                    if (data.delete()) bytes += dataSize;
                }
            }
        } catch (SecurityException ignored) {
            // Never fall back to deleting the host cache.
        }
        return bytes;
    }
}
