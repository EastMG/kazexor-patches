/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutRuntime.java
// Java / Android API 26+ / Lifecycle runtime, Multi-Platform NLE Safe-Zone Studio, Scoped 4K Export Guardian & Hub Entry

package app.zaxor.extension.capcut;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import app.zaxor.aurora.AuroraBackExitGuard;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class CapCutRuntime {

    private static final String SETTINGS_URI = "zaxor-capcut://settings";
    private static final String SHORTCUT_ID = "zaxor_capcut_settings";
    private static final String TAG_PILL = "zaxor_cc_floating_pill";
    private static final String TAG_DIMMER = "zaxor_cc_night_dimmer";
    private static final String TAG_SAFE_ZONE = "zaxor_cc_safe_zone_grid";
    private static final String TAG_PANIC = "zaxor_cc_panic_curtain";
    private static final String TAG_TOUCH_TRACKER = "zaxor_cc_touch_tracker";

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile long sessionStartMs = 0L;
    private static volatile long lastFocusToastMs = 0L;
    private static volatile long lastThermalAlertMs = 0L;
    private static volatile long lastExportDoneSignalMs = 0L;
    private static volatile long lastUserTouchMs = 0L;
    private static volatile boolean exportCompletedOnCurrentScreen = false;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;

    private CapCutRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        CapCutSettings.init(app);
        sessionStartMs = SystemClock.elapsedRealtime();
        installShortcut(app);
        if (CapCutSettings.isActive(CapCutPatchFeature.STORAGE_CACHE_CLEANER)) {
            cleanTempCacheAsync(app);
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                String cls = activity.getClass().getName();
                if (CapCutHooks.shouldSkipSplashAd() && cls.contains("HotStartSplashAdActivity")) {
                    activity.finish();
                    return;
                }
                if (CapCutHooks.shouldBlockLoginPrompts() && cls.contains("FirstLoginActivity")) {
                    activity.finish();
                    return;
                }
                if (cls.contains("LynxActivity") && CapCutHooks.interceptLynxActivityOnCreate(activity)) {
                    return;
                }
                if (isExportActivityName(cls)) {
                    exportCompletedOnCurrentScreen = false;
                }
                if (cls.contains("WebActivity") || cls.contains("ResearchActivity")) {
                    if (CapCutHooks.interceptWebActivityOnCreate(activity)) {
                        return;
                    }
                }
                applyPolicies(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                CapCutAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                CapCutAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                checkFocusReminder(activity);
                sanitizeClipboardIfEnabled(activity);
                String cls = activity.getClass().getName();
                if ((cls.contains("SettingActivity") || cls.contains("SettingsActivity"))
                        && !cls.contains("CapCutSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                }
                if (isExportActivityName(cls)) {
                    checkExportThermalHeadroom(activity);
                }
                if (cls.endsWith(".MainActivity") || isEditorOrFrameActivityName(cls)) {
                    syncFloatingPill(activity);
                    scheduleWorkspaceDeclutter(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                unregisterFlipGuard(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                CapCutAppLock.onActivityStopped(activity);
                if (activity != null && isExportActivityName(activity.getClass().getName())
                        && CapCutSettings.isActive(CapCutPatchFeature.RENDER_CACHE_PRUNER)) {
                    cleanTempCacheAsync(activity.getApplicationContext());
                }
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {
                if (activity != null && isExportActivityName(activity.getClass().getName())) {
                    exportCompletedOnCurrentScreen = false;
                }
            }
        });
    }

    public static Activity getCurrentActivity() {
        return currentActivity.get();
    }

    public static boolean isEditorActivityActive() {
        Activity act = currentActivity.get();
        return act != null && isEditorOrFrameActivityName(act.getClass().getName());
    }

    public static boolean wasRecentUserTap(long windowMs) {
        long ts = lastUserTouchMs;
        return ts > 0L && (SystemClock.elapsedRealtime() - ts) <= windowMs;
    }

    static boolean isExportActivityName(String clsName) {
        return clsName != null && (clsName.contains("ExportActivity") || clsName.contains("ExportView"));
    }

    static boolean isEditorOrFrameActivityName(String clsName) {
        return clsName != null && (clsName.contains("Editor") || clsName.contains("VideoFrameAdjust"));
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof CapCutSettingsActivity) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            AuroraBackExitGuard.sync(activity, CapCutHooks::shouldInterceptBackPress, "CapCut");
            installTouchTimestampTracker(activity);

            String cls = activity.getClass().getName();
            boolean inExport = isExportActivityName(cls);
            boolean inEditor = isEditorOrFrameActivityName(cls);

            if (CapCutSettings.isActive(CapCutPatchFeature.RECENTS_CAPTURE_SHIELD) || CapCutAppLock.isLocked()) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }

            // Scoped Keep-Awake strictly on Export screens (releasing post-export when saver is enabled)
            boolean keepAwakeRequested = inExport
                    && (CapCutSettings.isActive(CapCutPatchFeature.KEEP_AWAKE_EXPORT)
                    || CapCutSettings.isActive(CapCutPatchFeature.CLEAN_AUDIO_EXPORT_HELPER))
                    && !(exportCompletedOnCurrentScreen
                    && CapCutSettings.isActive(CapCutPatchFeature.EXPORT_COMPLETE_SCREEN_SAVER));
            if (keepAwakeRequested) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }

            if (CapCutSettings.isActive(CapCutPatchFeature.OLED_STUDIO)) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }

            if (CapCutSettings.isActive(CapCutPatchFeature.REFRESH_120HZ)
                    || (inEditor && CapCutSettings.isActive(CapCutPatchFeature.TIMELINE_LANDSCAPE_PRECISION))) {
                requestHighestRefreshRate(activity, window);
            }

            if (inEditor && CapCutSettings.isActive(CapCutPatchFeature.TIMELINE_LANDSCAPE_PRECISION)
                    && Build.VERSION.SDK_INT >= 29) {
                Api29GestureExclusionHelper.applyTimelineBottomExclusion(window.getDecorView());
            }

            if (CapCutSettings.isActive(CapCutPatchFeature.AUDIO_VOLUME_CEILING)
                    || (inEditor && CapCutSettings.isActive(CapCutPatchFeature.AUDIO_PEAK_CLIPPING_GUARD))) {
                enforceVolumeCeiling(activity, inEditor);
            }

            syncNightDimmer(activity);
            syncSafeZoneOverlay(activity);
            syncFloatingPill(activity);
        } catch (Throwable ignored) {}
    }

    public static void onExportStateChanged(final Activity activity, Object exportState) {
        if (activity == null) return;
        try {
            checkExportThermalHeadroom(activity);
            String stateStr = exportState != null ? exportState.toString().toUpperCase(Locale.US) : "";
            boolean completed = (stateStr.contains("SUCCESS")
                    || stateStr.contains("FINISH")
                    || stateStr.contains("COMPLETE")
                    || stateStr.equals("DONE"))
                    && !stateStr.contains("PROGRESS")
                    && !stateStr.contains("START");
            if (!completed) return;

            long now = SystemClock.elapsedRealtime();
            if (now - lastExportDoneSignalMs < 2500L) return;
            lastExportDoneSignalMs = now;
            exportCompletedOnCurrentScreen = true;

            if (CapCutSettings.isActive(CapCutPatchFeature.EXPORT_HAPTIC_ALERT)) {
                fireCompletionHaptic(activity);
            }
            if (CapCutSettings.isActive(CapCutPatchFeature.EXPORT_COMPLETE_SCREEN_SAVER)) {
                activity.runOnUiThread(() -> {
                    try {
                        Window w = activity.getWindow();
                        if (w != null) {
                            w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                        }
                    } catch (Throwable ignored) {}
                });
            }
            if (CapCutSettings.isActive(CapCutPatchFeature.RENDER_CACHE_PRUNER)) {
                cleanTempCacheAsync(activity.getApplicationContext());
            }
        } catch (Throwable ignored) {}
    }

    private static void checkExportThermalHeadroom(Activity activity) {
        if (activity == null || !CapCutSettings.isActive(CapCutPatchFeature.EXPORT_THERMAL_GUARD)) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastThermalAlertMs < 60_000L) return;
        try {
            Intent sticky = activity.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (sticky == null) return;
            int tempTenthsC = sticky.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            if (tempTenthsC >= 420) {
                lastThermalAlertMs = now;
                float c = tempTenthsC / 10f;
                boolean vi = CapCutSettings.isVietnamese();
                String msg = vi
                        ? String.format(Locale.US, "🌡️ Cảnh báo nhiệt 4K: Pin %.1f°C (≥42°C) — nên tháo ốp hoặc nghỉ ngắn tránh tụt xung", c)
                        : String.format(Locale.US, "🌡️ 4K Thermal Alert: Battery at %.1f°C (≥42°C) — cool device to prevent frame drops", c);
                Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
            }
        } catch (Throwable ignored) {}
    }

    private static void fireCompletionHaptic(Context ctx) {
        try {
            Vibrator vib = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
            if (vib != null && vib.hasVibrator()) {
                vib.vibrate(VibrationEffect.createOneShot(75L, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        } catch (Throwable ignored) {}
    }

    private static void installTouchTimestampTracker(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        if (root.findViewWithTag(TAG_TOUCH_TRACKER) != null) return;
        View tracker = new View(activity) {
            @Override
            public boolean dispatchTouchEvent(MotionEvent event) {
                if (event != null && event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    lastUserTouchMs = SystemClock.elapsedRealtime();
                }
                return false;
            }
        };
        tracker.setTag(TAG_TOUCH_TRACKER);
        tracker.setClickable(false);
        tracker.setFocusable(false);
        root.addView(tracker, new ViewGroup.LayoutParams(1, 1));
    }

    private static void sanitizeClipboardIfEnabled(Context ctx) {
        if (ctx == null || !CapCutSettings.isActive(CapCutPatchFeature.LINK_PHISHING_GUARD)) return;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return;
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return;
            CharSequence text = clip.getItemAt(0).getText();
            if (text == null) return;
            String raw = text.toString();
            if (!raw.contains("capcut.com") || (!raw.contains("utm_") && !raw.contains("tt_") && !raw.contains("share_id="))) {
                return;
            }
            String clean = CapCutLinkSanitizer.sanitizeUrlsInText(raw);
            if (!raw.equals(clean)) {
                cm.setPrimaryClip(ClipData.newPlainText("CapCut Clean Link", clean));
            }
        } catch (Throwable ignored) {}
    }

    private static void requestHighestRefreshRate(Activity activity, Window window) {
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? Api30DisplayHelper.getDisplay(activity)
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode best = null;
            for (Display.Mode m : display.getSupportedModes()) {
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            if (best != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.preferredDisplayModeId = best.getModeId();
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    private static final class Api30DisplayHelper {
        private Api30DisplayHelper() {}

        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    private static final class Api29GestureExclusionHelper {
        private Api29GestureExclusionHelper() {}

        static void applyTimelineBottomExclusion(final View decor) {
            if (decor == null) return;
            decor.post(() -> {
                try {
                    int w = decor.getWidth();
                    int h = decor.getHeight();
                    if (w <= 0 || h <= 0) return;
                    int top = Math.max(0, (int) (h * 0.58f));
                    int edgeW = Math.max(48, (int) (w * 0.12f));
                    List<Rect> rects = new ArrayList<>(2);
                    rects.add(new Rect(0, top, edgeW, h));
                    rects.add(new Rect(w - edgeW, top, w, h));
                    decor.setSystemGestureExclusionRects(rects);
                } catch (Throwable ignored) {}
            });
        }
    }

    private static void enforceVolumeCeiling(Activity activity, boolean inEditor) {
        try {
            AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int pct = CapCutSettings.isActive(CapCutPatchFeature.AUDIO_VOLUME_CEILING)
                    ? CapCutSettings.getVolumeCeilingPercent()
                    : 85;
            if (inEditor && CapCutSettings.isActive(CapCutPatchFeature.AUDIO_PEAK_CLIPPING_GUARD)) {
                pct = Math.min(pct, 85);
            }
            int cap = Math.max(1, (max * pct) / 100);
            if (am.getStreamVolume(AudioManager.STREAM_MUSIC) > cap) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, cap, 0);
            }
        } catch (Throwable ignored) {}
    }

    private static void syncNightDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        if (!CapCutSettings.isActive(CapCutPatchFeature.NIGHT_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (CapCutSettings.getDimmerAlpha() * 255) / 100;
        int tint = Color.argb(alpha, 255, 145, 55);
        if (existing == null) {
            View overlay = new View(activity);
            overlay.setTag(TAG_DIMMER);
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setBackgroundColor(tint);
            root.addView(overlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.setBackgroundColor(tint);
        }
    }

    public static void syncSafeZoneOverlay(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_SAFE_ZONE);
        boolean inEditor = isEditorOrFrameActivityName(activity.getClass().getName());
        boolean wantOverlay = inEditor && (CapCutSettings.isActive(CapCutPatchFeature.SAFE_ZONE_OVERLAY)
                || CapCutSettings.isActive(CapCutPatchFeature.ASPECT_RATIO_MULTI_GUIDE)
                || CapCutSettings.isActive(CapCutPatchFeature.CUSTOM_BRAND_LOGO_OVERLAY));
        if (!wantOverlay) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) {
            existing.invalidate();
            return;
        }
        SafeZoneGridView grid = new SafeZoneGridView(activity);
        grid.setTag(TAG_SAFE_ZONE);
        grid.setClickable(false);
        grid.setFocusable(false);
        root.addView(grid, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /**
     * Multi-Platform Broadcast & Social NLE Safe-Zone Studio:
     * Supports TikTok 9:16, Instagram Reels (9:16 + 4:5 central feed crop), YouTube Shorts,
     * Broadcast SMPTE 90% Action / 80% Title Safe, Multi-Aspect Framing Guides, and Brand Watermark Reticle.
     */
    private static final class SafeZoneGridView extends View {
        private final Paint thirdsPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint safeStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint secondarySafePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint maskFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint brandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SafeZoneGridView(Context ctx) {
            super(ctx);
            float dp = ctx.getResources().getDisplayMetrics().density;
            thirdsPaint.setColor(0x44FFFFFF);
            thirdsPaint.setStrokeWidth(Math.max(1f, dp * 0.8f));

            safeStrokePaint.setColor(0x8800E5FF);
            safeStrokePaint.setStyle(Paint.Style.STROKE);
            safeStrokePaint.setStrokeWidth(Math.max(1.5f, dp * 1.4f));

            secondarySafePaint.setColor(0x88F59E0B);
            secondarySafePaint.setStyle(Paint.Style.STROKE);
            secondarySafePaint.setStrokeWidth(Math.max(1.2f, dp * 1.1f));
            secondarySafePaint.setPathEffect(new DashPathEffect(new float[]{dp * 6f, dp * 4f}, 0f));

            maskFillPaint.setColor(0x24FF3B5C);
            maskFillPaint.setStyle(Paint.Style.FILL);

            brandPaint.setColor(0x99A855F7);
            brandPaint.setStyle(Paint.Style.STROKE);
            brandPaint.setStrokeWidth(Math.max(1.2f, dp * 1.2f));

            labelPaint.setColor(0xAA00E5FF);
            labelPaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 9.5f, ctx.getResources().getDisplayMetrics()));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;
            float dp = getResources().getDisplayMetrics().density;

            if (CapCutSettings.isActive(CapCutPatchFeature.SAFE_ZONE_OVERLAY)) {
                // Rule-of-thirds lines + subtle center reticle
                canvas.drawLine(w / 3f, 0f, w / 3f, h, thirdsPaint);
                canvas.drawLine(2f * w / 3f, 0f, 2f * w / 3f, h, thirdsPaint);
                canvas.drawLine(0f, h / 3f, w, h / 3f, thirdsPaint);
                canvas.drawLine(0f, 2f * h / 3f, w, 2f * h / 3f, thirdsPaint);
                float cx = w * 0.5f;
                float cy = h * 0.46f;
                float cross = dp * 8f;
                canvas.drawLine(cx - cross, cy, cx + cross, cy, thirdsPaint);
                canvas.drawLine(cx, cy - cross, cx, cy + cross, thirdsPaint);

                String preset = CapCutSettings.getSafeZonePreset();
                if (CapCutSettings.SAFE_ZONE_SMPTE.equals(preset)) {
                    // SMPTE RP 2046-2: 90% Action Safe + 80% Title Safe
                    canvas.drawRect(w * 0.05f, h * 0.05f, w * 0.95f, h * 0.95f, safeStrokePaint);
                    canvas.drawRect(w * 0.10f, h * 0.10f, w * 0.90f, h * 0.90f, secondarySafePaint);
                    canvas.drawText("SMPTE 90% ACTION / 80% TITLE SAFE", w * 0.06f, h * 0.045f + dp * 10f, labelPaint);
                } else if (CapCutSettings.SAFE_ZONE_REELS.equals(preset)) {
                    // Instagram Reels 9:16 UI exclusions + 4:5 central profile feed crop
                    canvas.drawRect(w * 0.84f, h * 0.42f, w, h * 0.84f, maskFillPaint);
                    canvas.drawRect(0f, h * 0.80f, w, h, maskFillPaint);
                    canvas.drawRect(w * 0.06f, h * 0.11f, w * 0.83f, h * 0.79f, safeStrokePaint);
                    float cropH = Math.min(h * 0.74f, w * 1.25f);
                    float top45 = (h - cropH) * 0.5f;
                    canvas.drawRect(w * 0.04f, top45, w * 0.96f, top45 + cropH, secondarySafePaint);
                    canvas.drawText("REELS 9:16 + 4:5 FEED SAFE", w * 0.07f, h * 0.105f, labelPaint);
                } else if (CapCutSettings.SAFE_ZONE_SHORTS.equals(preset)) {
                    // YouTube Shorts 9:16 UI exclusion masks
                    canvas.drawRect(w * 0.83f, h * 0.36f, w, h * 0.83f, maskFillPaint);
                    canvas.drawRect(0f, h * 0.79f, w, h, maskFillPaint);
                    canvas.drawRect(w * 0.06f, h * 0.12f, w * 0.82f, h * 0.78f, safeStrokePaint);
                    canvas.drawText("YOUTUBE SHORTS 9:16 SAFE", w * 0.07f, h * 0.115f, labelPaint);
                } else {
                    // TikTok 9:16 right engagement column + bottom caption/audio deck
                    canvas.drawRect(w * 0.84f, h * 0.38f, w, h * 0.82f, maskFillPaint);
                    canvas.drawRect(0f, h * 0.78f, w, h, maskFillPaint);
                    canvas.drawRect(w * 0.06f, h * 0.13f, w * 0.83f, h * 0.77f, safeStrokePaint);
                    canvas.drawText("TIKTOK 9:16 CAPTION SAFE", w * 0.07f, h * 0.125f, labelPaint);
                }
            }

            if (CapCutSettings.isActive(CapCutPatchFeature.ASPECT_RATIO_MULTI_GUIDE)) {
                // 1:1 square & 16:9 horizontal center framing reference guides
                float sqHalf = Math.min(w, h) * 0.44f;
                float midY = h * 0.46f;
                canvas.drawRect(w * 0.5f - sqHalf, midY - sqHalf, w * 0.5f + sqHalf, midY + sqHalf, secondarySafePaint);
            }

            if (CapCutSettings.isActive(CapCutPatchFeature.CUSTOM_BRAND_LOGO_OVERLAY)) {
                // Top-right personal channel watermark alignment reticle
                float left = w * 0.70f;
                float top = h * 0.15f;
                float right = w * 0.90f;
                float bottom = top + dp * 28f;
                canvas.drawRect(left, top, right, bottom, brandPaint);
                canvas.drawText("LOGO", left + dp * 6f, top + dp * 17f, labelPaint);
            }
        }
    }

    private static void scheduleWorkspaceDeclutter(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        boolean anyDeclutter = CapCutSettings.isActive(CapCutPatchFeature.UPSELL_DECLUTTER)
                || CapCutSettings.isActive(CapCutPatchFeature.HIDE_COMMERCE_STORE_UPSELLS)
                || CapCutSettings.isActive(CapCutPatchFeature.CLOUD_SYNC_NAG_SILENCER)
                || CapCutSettings.isActive(CapCutPatchFeature.AI_CHIP_DECLUTTER)
                || CapCutSettings.isActive(CapCutPatchFeature.HIDE_CAPTION_PAID_LABELS);
        if (!anyDeclutter) return;
        final View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> scanWorkspaceClutter(decor, 0), 750L);
    }

    private static void scanWorkspaceClutter(View view, int depth) {
        if (view == null || depth > 11 || view.getVisibility() != View.VISIBLE) return;
        String cls = view.getClass().getName();
        if ((CapCutSettings.isActive(CapCutPatchFeature.CLOUD_SYNC_NAG_SILENCER)
                && (cls.contains("AutoBackupBannerView") || cls.contains("CloudUploadStatusEntranceView")))
                || (CapCutSettings.isActive(CapCutPatchFeature.UPSELL_DECLUTTER)
                && (cls.contains("HomeBotBanner") || cls.contains("HubAdView")))
                || (CapCutSettings.isActive(CapCutPatchFeature.HIDE_COMMERCE_STORE_UPSELLS)
                && cls.contains("BusinessAd"))) {
            view.setVisibility(View.GONE);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            int count = Math.min(vg.getChildCount(), 36);
            for (int i = 0; i < count; i++) {
                scanWorkspaceClutter(vg.getChildAt(i), depth + 1);
            }
        }
    }

    /**
     * Non-destructive local project draft `.ZIP` snapshot archiver (`DRAFT_LOCAL_BACKUP`).
     * Archives local project metadata files (`draft_content.json`, `draft_meta_info.json`, `.json`)
     * from CapCut's app-private files directory into `<externalFilesDir>/CapCutBackups/` without
     * modifying or locking live project media.
     */
    public static File archiveLocalDraftMetadataZip(Context ctx) {
        if (ctx == null) return null;
        File filesDir = ctx.getFilesDir();
        if (filesDir == null || !filesDir.isDirectory()) return null;
        File outBase = ctx.getExternalFilesDir(null);
        if (outBase == null) outBase = ctx.getCacheDir();
        File backupDir = new File(outBase, "CapCutDraftBackups");
        //noinspection ResultOfMethodCallIgnored
        backupDir.mkdirs();
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
        File zipFile = new File(backupDir, "capcut-drafts-snapshot-" + stamp + ".zip");

        List<File> draftMetadataFiles = new ArrayList<>();
        collectDraftMetadataFiles(filesDir, draftMetadataFiles, 0);
        try (ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(zipFile)))) {
            byte[] buf = new byte[8192];
            String rootPath = filesDir.getAbsolutePath();
            int written = 0;
            for (File f : draftMetadataFiles) {
                if (!f.isFile() || f.length() <= 0L || f.length() > 8L * 1024L * 1024L) continue;
                String rel = f.getAbsolutePath();
                if (rel.startsWith(rootPath)) {
                    rel = rel.substring(rootPath.length()).replace('\\', '/');
                    while (rel.startsWith("/")) rel = rel.substring(1);
                } else {
                    rel = f.getName();
                }
                zos.putNextEntry(new ZipEntry(rel));
                try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(f))) {
                    int n;
                    while ((n = bis.read(buf)) > 0) {
                        zos.write(buf, 0, n);
                    }
                }
                zos.closeEntry();
                written++;
            }
            if (written == 0) {
                zos.putNextEntry(new ZipEntry("README.txt"));
                byte[] info = ("CapCut X0R Draft Snapshot (" + stamp + ") - No local JSON draft metadata found yet.\n")
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8);
                zos.write(info);
                zos.closeEntry();
            }
            return zipFile;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void collectDraftMetadataFiles(File dir, List<File> out, int depth) {
        if (dir == null || depth > 6 || out.size() >= 250) return;
        File[] kids = dir.listFiles();
        if (kids == null) return;
        for (File f : kids) {
            if (out.size() >= 250) return;
            String lower = f.getName().toLowerCase(Locale.US);
            if (f.isDirectory()) {
                if (lower.contains("cache") || lower.contains("webview") || lower.contains("lynx")) continue;
                collectDraftMetadataFiles(f, out, depth + 1);
            } else if (lower.endsWith(".json") && (lower.contains("draft") || lower.contains("project")
                    || lower.contains("meta") || dir.getPath().toLowerCase(Locale.US).contains("draft"))) {
                out.add(f);
            }
        }
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_PILL);
        if (!CapCutSettings.isFloatingPillEnabled() || !CapCutSettings.isApplied(CapCutPatchFeature.SETTINGS_HUB)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;
        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        int padH = Math.round(10 * activity.getResources().getDisplayMetrics().density);
        int padV = Math.round(5 * activity.getResources().getDisplayMetrics().density);
        pill.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC00C2FF);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> CapCutSettingsDialog.show(activity));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(84 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!CapCutSettings.isApplied(CapCutPatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = CapCutSettings.isVietnamese();
            int active = 0;
            for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
                if (CapCutSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "CapCut X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, CapCutSettings.isSafeMode()),
                            "X0R",
                            0xFF00C2FF,
                            0xFF7C3AED,
                            CapCutSettings.isSafeMode(),
                            () -> CapCutSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static void checkFocusReminder(Activity activity) {
        if (!CapCutSettings.isActive(CapCutPatchFeature.FOCUS_TIMER)) return;
        long now = SystemClock.elapsedRealtime();
        long limitMs = CapCutSettings.getFocusMinutes() * 60_000L;
        if ((now - sessionStartMs) >= limitMs && (now - lastFocusToastMs) >= 300_000L) {
            lastFocusToastMs = now;
            boolean vi = CapCutSettings.isVietnamese();
            Toast.makeText(activity,
                    vi ? "🎬 Bạn đã dựng video liên tục hơn " + CapCutSettings.getFocusMinutes() + " phút — nghỉ mắt chút nhé!"
                            : "🎬 You've been editing for " + CapCutSettings.getFocusMinutes() + " min — take a short eye break!",
                    Toast.LENGTH_LONG).show();
        }
    }

    private static void registerFlipGuard(final Activity activity) {
        if (!CapCutSettings.isActive(CapCutPatchFeature.FLIP_TO_HIDE_CURTAIN)) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            unregisterFlipGuard(activity);
            flipListener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    float z = event.values[2];
                    long now = SystemClock.elapsedRealtime();
                    if (z <= -7.5f) {
                        if (faceDownSinceMs == 0L) faceDownSinceMs = now;
                        if (now - faceDownSinceMs >= 250L) {
                            showPanicVeil(activity);
                        }
                    } else {
                        faceDownSinceMs = 0L;
                    }
                }
                @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
            sm.registerListener(flipListener, accel, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable ignored) {}
    }

    private static void unregisterFlipGuard(Activity activity) {
        if (flipListener == null || activity == null) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm != null) sm.unregisterListener(flipListener);
        } catch (Throwable ignored) {}
        flipListener = null;
        faceDownSinceMs = 0L;
    }

    private static void showPanicVeil(final Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        if (root.findViewWithTag(TAG_PANIC) != null) return;
        View veil = new View(activity);
        veil.setTag(TAG_PANIC);
        veil.setBackgroundColor(Color.BLACK);
        veil.setClickable(true);
        veil.setOnClickListener(v -> root.removeView(v));
        root.addView(veil, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    public static long cleanTempCache(Context ctx) {
        if (ctx == null) return 0L;
        long freed = 0L;
        File cacheDir = ctx.getCacheDir();
        if (cacheDir != null && cacheDir.isDirectory()) {
            File[] kids = cacheDir.listFiles();
            if (kids != null) {
                for (File f : kids) {
                    String name = f.getName().toLowerCase(Locale.ROOT);
                    if (name.contains("draft") || name.contains("project") || name.contains("db")) continue;
                    freed += deleteSafe(f);
                }
            }
        }
        return freed;
    }

    private static void cleanTempCacheAsync(final Context ctx) {
        new Thread(() -> cleanTempCache(ctx), "zaxor-cc-cache").start();
    }

    private static long deleteSafe(File target) {
        if (target == null || !target.exists()) return 0L;
        long bytes = 0L;
        if (target.isDirectory()) {
            File[] children = target.listFiles();
            if (children != null) {
                for (File c : children) bytes += deleteSafe(c);
            }
        } else {
            bytes = target.length();
        }
        //noinspection ResultOfMethodCallIgnored
        target.delete();
        return bytes;
    }

    private static void installShortcut(Context ctx) {
        if (Build.VERSION.SDK_INT < 25) return;
        try {
            ShortcutManager sm = ctx.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(SETTINGS_URI));
            i.setPackage(ctx.getPackageName());
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ShortcutInfo info = new ShortcutInfo.Builder(ctx, SHORTCUT_ID)
                    .setShortLabel("CapCut X0R")
                    .setLongLabel(CapCutSettings.isVietnamese() ? "Cài đặt CapCut X0R" : "CapCut X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }
}
