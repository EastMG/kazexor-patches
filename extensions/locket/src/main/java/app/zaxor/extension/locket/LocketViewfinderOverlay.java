/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketViewfinderOverlay.java
// Java / Android API 26+ / Canvas Viewfinder Grid, Accelerometer Horizon Bar, Selfie Fill Light & Self-Timer HUD

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Display;
import android.view.Gravity;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.TextView;

public final class LocketViewfinderOverlay extends View implements SensorEventListener {

    private static final String TAG_OVERLAY = "kazexor_locket_vf_overlay";
    private static final String TAG_TIMER = "kazexor_locket_timer_hud";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile boolean pocketLockActive = false;

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint horizonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillLightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SensorManager sensorManager;
    private final Sensor accelerometer;
    // Khi máy gần nằm phẳng, hình chiếu dưới 1 m/s² dễ bị nhiễu lấn át.
    private static final float MIN_PROJECTION = 1f;
    private boolean listening;
    private float sampleX = Float.NaN;
    private float sampleY = Float.NaN;

    public LocketViewfinderOverlay(Context context) {
        super(context);
        setTag(TAG_OVERLAY);
        setClickable(false);
        setFocusable(false);

        float d = context.getResources().getDisplayMetrics().density;
        gridPaint.setColor(0x66FFFFFF);
        gridPaint.setStrokeWidth(Math.max(1f, d * 0.9f));
        gridPaint.setStyle(Paint.Style.STROKE);

        horizonPaint.setStrokeWidth(Math.max(2f, d * 2f));
        horizonPaint.setStrokeCap(Paint.Cap.ROUND);

        fillLightPaint.setColor(0x99FFF1D6);
        fillLightPaint.setStyle(Paint.Style.STROKE);
        fillLightPaint.setStrokeWidth(d * 18f);

        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager != null ? sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
    }

    public static boolean isPocketLockActive() {
        return pocketLockActive;
    }

    public static void setPocketLockActive(boolean active) {
        pocketLockActive = active;
    }

    public static void syncForActivity(Activity activity) {
        if (activity == null || LocketRuntime.isExtensionScreen(activity)
                || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        View decor = window.getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout root = (FrameLayout) decor;
        View existing = root.findViewWithTag(TAG_OVERLAY);

        if (!LocketSettings.isActive(LocketPatchFeature.VOLUME_TIMER)) cancelTimer(root);
        boolean needOverlay = LocketSettings.isActive(LocketPatchFeature.GRID_HORIZON)
                || LocketSettings.isActive(LocketPatchFeature.SELFIE_FLASH);

        if (!needOverlay) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing == null) {
            LocketViewfinderOverlay overlay = new LocketViewfinderOverlay(activity);
            root.addView(overlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
        } else {
            if (existing instanceof LocketViewfinderOverlay) {
                ((LocketViewfinderOverlay) existing).syncSensor();
            }
            existing.invalidate();
        }
    }

    public static void triggerSelfTimerCountdown(final Activity activity, final int seconds) {
        if (activity == null || LocketRuntime.isExtensionScreen(activity)
                || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        View decor = window.getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        final FrameLayout root = (FrameLayout) decor;

        // dispatchKeyEvent chạy trên luồng giao diện. Không xếp thêm lượt tạo sau onPause.
        cancelTimer(root);
        if (!LocketSettings.isActive(LocketPatchFeature.VOLUME_TIMER)) return;
        Countdown hud = new Countdown(activity, seconds);
        root.addView(hud, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        hud.run();
    }

    static void onPause(Activity activity) {
        Window window = activity.getWindow();
        View decor = window == null ? null : window.peekDecorView();
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout root = (FrameLayout) decor;
        cancelTimer(root);
        View overlay = root.findViewWithTag(TAG_OVERLAY);
        if (overlay instanceof LocketViewfinderOverlay) root.removeView(overlay);
    }

    private static void cancelTimer(FrameLayout root) {
        View timer = root.findViewWithTag(TAG_TIMER);
        if (timer instanceof Countdown) {
            MAIN.removeCallbacks((Countdown) timer);
            root.removeView(timer);
        }
    }

    private static final class Countdown extends TextView implements Runnable {
        private final long deadlineMs;

        Countdown(Activity activity, int seconds) {
            super(activity);
            deadlineMs = SystemClock.uptimeMillis() + Math.max(1, seconds) * 1000L;
            setTag(TAG_TIMER);
            setTextColor(Color.WHITE);
            setTextSize(54f);
            setShadowLayer(8f, 0f, 2f, Color.BLACK);
            setGravity(Gravity.CENTER);
        }

        @Override public void run() {
            if (!(getParent() instanceof FrameLayout)) return;
            long remaining = deadlineMs - SystemClock.uptimeMillis();
            if (remaining <= 0 || !LocketSettings.isActive(LocketPatchFeature.VOLUME_TIMER)) {
                ((FrameLayout) getParent()).removeView(this);
                return;
            }
            // Bỏ qua giây đã trôi qua khi luồng giao diện bận.
            long seconds = (remaining + 999L) / 1000L;
            setText(String.valueOf(seconds));
            MAIN.postAtTime(this, deadlineMs - (seconds - 1) * 1000L);
        }

        @Override protected void onDetachedFromWindow() {
            MAIN.removeCallbacks(this);
            super.onDetachedFromWindow();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        syncSensor();
    }

    private void syncSensor() {
        if (!isAttachedToWindow() || !LocketSettings.isActive(LocketPatchFeature.GRID_HORIZON)) {
            stopSensor();
            return;
        }
        if (listening || sensorManager == null || accelerometer == null) return;
        try {
            listening = sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        } catch (RuntimeException ignored) {
            listening = false;
        }
    }

    private void stopSensor() {
        sampleX = sampleY = Float.NaN;
        if (!listening) return;
        listening = false;
        try {
            sensorManager.unregisterListener(this);
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stopSensor();
        super.onDetachedFromWindow();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (!listening || event == null || event.values == null || event.values.length < 2) return;
        sampleX = event.values[0];
        sampleY = event.values[1];
        postInvalidateOnAnimation();
    }

    private float displayRoll() {
        Display display = getDisplay();
        float x = sampleX;
        float y = sampleY;
        if (display == null || !Float.isFinite(x) || !Float.isFinite(y)
                || Math.hypot(x, y) < MIN_PROJECTION) return Float.NaN;
        // Trục cảm biến cố định theo máy, màn hình có thể xoay giữa hai mẫu.
        switch (display.getRotation()) {
            case Surface.ROTATION_90: return (float) Math.toDegrees(Math.atan2(-y, x));
            case Surface.ROTATION_180: return (float) Math.toDegrees(Math.atan2(-x, -y));
            case Surface.ROTATION_270: return (float) Math.toDegrees(Math.atan2(y, -x));
            default: return (float) Math.toDegrees(Math.atan2(x, y));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (LocketSettings.isActive(LocketPatchFeature.SELFIE_FLASH)) {
            float half = fillLightPaint.getStrokeWidth() / 2f;
            canvas.drawRect(half, half, w - half, h - half, fillLightPaint);
        }

        if (LocketSettings.isActive(LocketPatchFeature.GRID_HORIZON)) {
            // Centered square viewfinder region (Rule of Thirds)
            float side = Math.min(w, h) * 0.88f;
            float left = (w - side) / 2f;
            float top = (h - side) / 2f;
            float third = side / 3f;
            canvas.drawLine(left + third, top, left + third, top + side, gridPaint);
            canvas.drawLine(left + 2f * third, top, left + 2f * third, top + side, gridPaint);
            canvas.drawLine(left, top + third, left + side, top + third, gridPaint);
            canvas.drawLine(left, top + 2f * third, left + side, top + 2f * third, gridPaint);

            // Real-time tilt horizon bar
            float rollDegrees = displayRoll();
            if (!Float.isFinite(rollDegrees)) return;
            boolean level = Math.abs(rollDegrees) < 2.0f;
            horizonPaint.setColor(level ? 0xFF10B981 : 0xCCFFB800);
            float cx = w / 2f;
            float cy = h / 2f;
            float halfBar = side * 0.12f;
            canvas.save();
            canvas.rotate(-Math.max(-35f, Math.min(35f, rollDegrees)), cx, cy);
            canvas.drawLine(cx - halfBar, cy, cx + halfBar, cy, horizonPaint);
            canvas.restore();
        }
    }
}
