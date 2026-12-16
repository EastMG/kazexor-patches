/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketIosViewfinderOverlay.java
// Java / Android API 26+ / Pixel-accurate iOS-style 4-corner vector Viewfinder HUD & Glass 1x/2x Zoom Pill

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Renders the clean iOS Locket camera viewfinder controls directly inside the live square camera
 * preview bounds, tracking its position and auto-hiding whenever the user navigates away from the
 * camera (History, Journal, Chat, Profile):
 * <ul>
 *   <li>Top-Left (below Flash): frosted circular Mic toggle vector button</li>
 *   <li>Top-Right: borderless white Timer stopwatch vector button (Off / 3s / 5s / 10s)</li>
 *   <li>Bottom-Left: borderless white Film Camera Styles vector button</li>
 *   <li>Bottom-Center: frosted-glass {@code 1× | 2×} live CameraX zoom pill</li>
 *   <li>Bottom-Right: borderless white Face Beauty &amp; FX sparkle vector button</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketIosViewfinderOverlay {

    private static final String TAG_IOS_HUD = "kazexor_ios_viewfinder_hud";
    private static final int[] TIMER_STOPS = {0, 3, 5, 10};

    private LocketIosViewfinderOverlay() {
    }

    public static boolean shouldAttach() {
        if (LocketPatchesSettings.isPaused()) {
            return false;
        }
        return LocketWave15NativeEngine.isCameraStylesActive()
                || LocketWave16ApexEngine.isAnyQuickToolActive()
                || LocketPatchesSettings.isActive(LocketPatchFeature.INTERACTIVE_ZOOM_PICKER);
    }

    public static void attachOrRefresh(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null) {
            return;
        }
        if (!shouldAttach()) {
            detach(activity);
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        final ViewGroup root = (ViewGroup) decor;
        root.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (root.findViewWithTag(TAG_IOS_HUD) != null) {
                return;
            }
            IosHudContainer hud = new IosHudContainer(activity, root);
            hud.setTag(TAG_IOS_HUD);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            root.addView(hud, lp);
        });
    }

    public static void detach(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        final ViewGroup root = (ViewGroup) decor;
        root.post(() -> {
            View existing = root.findViewWithTag(TAG_IOS_HUD);
            if (existing != null) {
                root.removeView(existing);
            }
        });
    }

    private static final class IosHudContainer extends FrameLayout {

        private final Activity activity;
        private final ViewGroup root;
        private final float dp;
        private final FrameLayout innerBox;
        private final int[] locBuf = new int[2];
        private int lastLeft = -1;
        private int lastTop = -1;
        private int lastWidth = -1;
        private int lastHeight = -1;
        private boolean lastVisible;

        private final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
            syncBoundsWithCameraPreview();
            return true;
        };

        IosHudContainer(Activity activity, ViewGroup root) {
            super(activity);
            this.activity = activity;
            this.root = root;
            this.dp = activity.getResources().getDisplayMetrics().density;
            setClickable(false);
            setFocusable(false);

            this.innerBox = new FrameLayout(activity);
            innerBox.setClickable(false);
            innerBox.setFocusable(false);
            innerBox.setVisibility(View.GONE);
            addView(innerBox, new LayoutParams(0, 0));

            buildIosControls();
            syncBoundsWithCameraPreview();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ViewTreeObserver vto = root.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.addOnPreDrawListener(preDrawListener);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            ViewTreeObserver vto = root.getViewTreeObserver();
            if (vto.isAlive()) {
                vto.removeOnPreDrawListener(preDrawListener);
            }
            super.onDetachedFromWindow();
        }

        private void buildIosControls() {
            // 1. Top-Left (below Flash): frosted circular Mic toggle
            final VectorIconView micBtn = new VectorIconView(activity, dp, VectorIconView.KIND_MIC);
            micBtn.setContentDescription("Mic");
            micBtn.setActiveState(!isMicMuted());
            micBtn.setOnClickListener(v -> {
                boolean nowMuted = !isMicMuted();
                if (LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)) {
                    LocketPatchesSettings.setEnabled(activity, LocketPatchFeature.MICROPHONE_AUDIO, nowMuted);
                }
                micBtn.setActiveState(!nowMuted);
                Toast.makeText(activity,
                        nowMuted ? LocketI18n.tr("Đã tắt Mic", "Mic Muted") : LocketI18n.tr("Đã bật Mic", "Mic On"),
                        Toast.LENGTH_SHORT).show();
            });
            LayoutParams micLp = new LayoutParams(dp(36), dp(36));
            micLp.gravity = Gravity.TOP | Gravity.START;
            micLp.leftMargin = dp(20);
            micLp.topMargin = dp(64);
            innerBox.addView(micBtn, micLp);

            // 2. Top-Right: borderless crisp white Timer stopwatch icon + subtle active sec label
            LinearLayout timerWrap = new LinearLayout(activity);
            timerWrap.setOrientation(LinearLayout.HORIZONTAL);
            timerWrap.setGravity(Gravity.CENTER_VERTICAL);
            final TextView timerBadge = new TextView(activity);
            timerBadge.setTextColor(0xFFFDE047);
            timerBadge.setTextSize(12f);
            timerBadge.setTypeface(Typeface.DEFAULT_BOLD);
            timerBadge.setShadowLayer(4f, 0f, 1.5f, 0x99000000);
            timerBadge.setPadding(0, 0, dp(4), 0);
            updateTimerBadgeText(timerBadge, readTimerSec());
            timerWrap.addView(timerBadge);

            final VectorIconView timerBtn = new VectorIconView(activity, dp, VectorIconView.KIND_TIMER);
            timerBtn.setContentDescription("Camera Timer");
            timerBtn.setActiveState(readTimerSec() > 0);
            timerWrap.addView(timerBtn, new LinearLayout.LayoutParams(dp(34), dp(34)));

            timerWrap.setOnClickListener(v -> {
                int cur = readTimerSec();
                int next = TIMER_STOPS[0];
                for (int i = 0; i < TIMER_STOPS.length; i++) {
                    if (TIMER_STOPS[i] == cur) {
                        next = TIMER_STOPS[(i + 1) % TIMER_STOPS.length];
                        break;
                    }
                }
                LocketPatchesSettings.setOptionInt(activity, LocketPatchOption.CAMERA_SELF_TIMER_SEC, next);
                LocketBridgeDispatcher.pushTimerConfigFromSettings();
                updateTimerBadgeText(timerBadge, next);
                timerBtn.setActiveState(next > 0);
                Toast.makeText(activity,
                        next == 0 ? LocketI18n.tr("Hẹn giờ: Tắt", "Timer: Off")
                                : LocketI18n.tr("Hẹn giờ chụp: ", "Self-Timer: ") + next + "s",
                        Toast.LENGTH_SHORT).show();
            });
            LayoutParams timerLp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
            timerLp.gravity = Gravity.TOP | Gravity.END;
            timerLp.rightMargin = dp(18);
            timerLp.topMargin = dp(18);
            innerBox.addView(timerWrap, timerLp);

            // 3. Bottom-Left: borderless crisp white vintage Camera Styles icon
            final VectorIconView styleBtn = new VectorIconView(activity, dp, VectorIconView.KIND_CAMERA_STYLE);
            styleBtn.setContentDescription("Camera Styles");
            styleBtn.setOnClickListener(v -> showDarkCameraStylesPicker(activity));
            styleBtn.setOnLongClickListener(v -> {
                LocketApexCreativeStudioDialog.show(activity);
                return true;
            });
            LayoutParams styleLp = new LayoutParams(dp(38), dp(38));
            styleLp.gravity = Gravity.BOTTOM | Gravity.START;
            styleLp.leftMargin = dp(18);
            styleLp.bottomMargin = dp(18);
            innerBox.addView(styleBtn, styleLp);

            // 4. Bottom-Center (cleanly above stock Photo/Video toggle): iOS Frosted Glass 1x | 2x Zoom Pill
            LinearLayout zoomPill = new LinearLayout(activity);
            zoomPill.setOrientation(LinearLayout.HORIZONTAL);
            zoomPill.setGravity(Gravity.CENTER_VERTICAL);
            int zp = dp(3);
            zoomPill.setPadding(zp, zp, zp, zp);
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor(0x44000000);
            pillBg.setCornerRadius(20f * dp);
            zoomPill.setBackground(pillBg);

            final double[] activeZoom = {1.0};
            final TextView z1 = buildZoomStopButton("1×", true);
            final TextView z2 = buildZoomStopButton("2×", false);
            z1.setOnClickListener(v -> {
                activeZoom[0] = 1.0;
                styleZoomStop(z1, true);
                styleZoomStop(z2, false);
                LocketCameraHardwarePro.setZoomLiveClamped(1.0, true);
            });
            z2.setOnClickListener(v -> {
                activeZoom[0] = 2.0;
                styleZoomStop(z1, false);
                styleZoomStop(z2, true);
                LocketCameraHardwarePro.setZoomLiveClamped(2.0, true);
            });
            zoomPill.addView(z1, new LinearLayout.LayoutParams(dp(34), dp(34)));
            LinearLayout.LayoutParams z2Lp = new LinearLayout.LayoutParams(dp(34), dp(34));
            z2Lp.leftMargin = dp(4);
            zoomPill.addView(z2, z2Lp);

            LayoutParams zoomLp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            zoomLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            zoomLp.bottomMargin = dp(64);
            innerBox.addView(zoomPill, zoomLp);

            // 5. Bottom-Right: borderless crisp white Beauty & FX smiling face + sparkle icon
            final VectorIconView fxBtn = new VectorIconView(activity, dp, VectorIconView.KIND_BEAUTY_FX);
            fxBtn.setContentDescription("Beauty & FX");
            fxBtn.setOnClickListener(v -> LocketWave16ApexEngine.showQuickApexToolsSheet(activity));
            LayoutParams fxLp = new LayoutParams(dp(38), dp(38));
            fxLp.gravity = Gravity.BOTTOM | Gravity.END;
            fxLp.rightMargin = dp(18);
            fxLp.bottomMargin = dp(18);
            innerBox.addView(fxBtn, fxLp);
        }

        private TextView buildZoomStopButton(String label, boolean active) {
            TextView tv = new TextView(activity);
            tv.setText(label);
            tv.setGravity(Gravity.CENTER);
            tv.setTextSize(12f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            styleZoomStop(tv, active);
            return tv;
        }

        private void styleZoomStop(TextView tv, boolean active) {
            if (active) {
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(0x99000000);
                tv.setBackground(circle);
                tv.setTextColor(Color.WHITE);
            } else {
                tv.setBackgroundColor(Color.TRANSPARENT);
                tv.setTextColor(0xCCFFFFFF);
            }
        }

        private void syncBoundsWithCameraPreview() {
            if (!shouldAttach() || activity.isFinishing() || activity.isDestroyed() || !activity.hasWindowFocus()) {
                setInnerVisible(false);
                return;
            }
            int screenW = root.getWidth();
            int screenH = root.getHeight();
            if (screenW <= 0 || screenH <= 0) {
                setInnerVisible(false);
                return;
            }
            View camView = findCameraPreviewView(root);
            if (camView == null || !camView.isShown()) {
                setInnerVisible(false);
                return;
            }
            android.graphics.Rect vis = new android.graphics.Rect();
            if (!camView.getGlobalVisibleRect(vis) || vis.width() < screenW * 3 / 4) {
                setInnerVisible(false);
                return;
            }

            // Walk up to 3 ancestors to find Compose/PreviewView's clipped square container (<= screenW)
            View boxAnchor = null;
            View cur = camView.getParent() instanceof View ? (View) camView.getParent() : null;
            for (int depth = 0; cur != null && depth < 3; depth++) {
                int pw = cur.getWidth();
                int ph = cur.getHeight();
                if (pw > 300 && pw <= screenW && ph > 300 && Math.abs(pw - ph) <= dp(48)) {
                    boxAnchor = cur;
                    break;
                }
                cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
            }

            int boxLeft;
            int boxTop;
            int boxW;
            int boxH;
            if (boxAnchor != null) {
                boxAnchor.getLocationInWindow(locBuf);
                boxLeft = locBuf[0];
                boxTop = locBuf[1];
                boxW = boxAnchor.getWidth();
                boxH = boxAnchor.getHeight();
            } else {
                boxW = Math.min(screenW, vis.width());
                boxH = boxW;
                boxLeft = Math.max(0, Math.min(vis.left, screenW - boxW));
                camView.getLocationInWindow(locBuf);
                int camCenterY = locBuf[1] + camView.getHeight() / 2;
                boxTop = Math.max(dp(140), Math.min(camCenterY - boxH / 2, screenH - boxH - dp(120)));
            }

            boolean onCameraPage = boxLeft >= -boxW / 6 && boxLeft <= screenW / 6
                    && boxTop >= dp(60) && boxTop <= screenH / 2;
            if (!onCameraPage) {
                setInnerVisible(false);
                return;
            }
            setInnerVisible(true);
            if (boxLeft != lastLeft || boxTop != lastTop || boxW != lastWidth || boxH != lastHeight) {
                lastLeft = boxLeft;
                lastTop = boxTop;
                lastWidth = boxW;
                lastHeight = boxH;
                LayoutParams lp = (LayoutParams) innerBox.getLayoutParams();
                lp.width = boxW;
                lp.height = boxH;
                lp.leftMargin = boxLeft;
                lp.topMargin = boxTop;
                innerBox.setLayoutParams(lp);
            }
        }

        private void setInnerVisible(boolean visible) {
            if (visible != lastVisible) {
                lastVisible = visible;
                innerBox.setVisibility(visible ? View.VISIBLE : View.GONE);
            }
        }

        private int dp(int v) {
            return Math.round(v * dp);
        }
    }

    private static View findCameraPreviewView(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) {
            return null;
        }
        if (v instanceof SurfaceView || v instanceof TextureView) {
            int w = v.getWidth();
            int h = v.getHeight();
            if (w >= 400 && h >= 400 && Math.abs(w - h) <= Math.round(w * 0.28f)) {
                return v;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findCameraPreviewView(vg.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean hasVisibleCameraShutter(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) {
            return false;
        }
        CharSequence cd = v.getContentDescription();
        if (cd != null) {
            String s = cd.toString().toLowerCase(java.util.Locale.ROOT);
            if (s.contains("flash") || s.contains("chụp ảnh") || s.contains("take photo") || s.contains("capture")) {
                int[] loc = new int[2];
                v.getLocationInWindow(loc);
                if (loc[0] >= 0 && loc[1] >= 0 && loc[0] < 2000 && loc[1] < 2600) {
                    return true;
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasVisibleCameraShutter(vg.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isMicMuted() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.MICROPHONE_AUDIO);
    }

    private static int readTimerSec() {
        try {
            return Math.max(0, LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_SELF_TIMER_SEC));
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void updateTimerBadgeText(TextView tv, int sec) {
        if (sec > 0) {
            tv.setText(sec + "s");
            tv.setVisibility(View.VISIBLE);
        } else {
            tv.setText("");
            tv.setVisibility(View.GONE);
        }
    }

    private static void showDarkCameraStylesPicker(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        final String[] ids = {
                LocketWave15NativeEngine.STYLE_CLASSIC,
                LocketWave15NativeEngine.STYLE_DISPOSABLE_90S,
                LocketWave15NativeEngine.STYLE_CINESTILL_800T,
                LocketWave15NativeEngine.STYLE_SOFT_PASTEL,
                LocketWave15NativeEngine.STYLE_NOIR_MONO,
                LocketWave15NativeEngine.STYLE_SUNSET_WARMTH
        };
        final String[] names = {
                "Classic (Gốc)",
                "90s Disposable",
                "CineStill 800T",
                "Soft Pastel",
                "Noir Mono",
                "Sunset Warmth"
        };
        String current = LocketWave15NativeEngine.getActiveCameraStyle();
        int checked = 0;
        for (int i = 0; i < ids.length; i++) {
            if (ids[i].equals(current)) {
                checked = i;
                break;
            }
        }
        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(LocketI18n.tr("Phong Cách Màu Phim Camera", "Camera Film Styles"))
                .setSingleChoiceItems(names, checked, (d, which) -> {
                    LocketWave15NativeEngine.setActiveCameraStyle(ids[which]);
                    Toast.makeText(activity, "Style: " + names[which], Toast.LENGTH_SHORT).show();
                    d.dismiss();
                })
                .setNegativeButton(LocketI18n.tr("Đóng", "Close"), null)
                .create();
        if (dialog.getWindow() != null) {
            float dp = activity.getResources().getDisplayMetrics().density;
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xF211131A);
            bg.setCornerRadius(22f * dp);
            bg.setStroke(Math.max(1, Math.round(1f * dp)), 0x26FFFFFF);
            dialog.getWindow().setBackgroundDrawable(bg);
        }
        dialog.show();
    }

    /** Crisp SF-Symbol-inspired anti-aliased vector icon View with subtle iOS drop-shadow. */
    private static final class VectorIconView extends View {

        static final int KIND_MIC = 1;
        static final int KIND_TIMER = 2;
        static final int KIND_CAMERA_STYLE = 3;
        static final int KIND_BEAUTY_FX = 4;

        private final float dp;
        private final int kind;
        private final Paint strokePaint;
        private final Paint fillPaint;
        private final Paint circleBgPaint;
        private final Paint slashPaint;
        private boolean activeState = true;

        VectorIconView(Context context, float dp, int kind) {
            super(context);
            this.dp = dp;
            this.kind = kind;
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);

            strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            strokePaint.setStrokeWidth(2.1f * dp);
            strokePaint.setColor(Color.WHITE);
            strokePaint.setShadowLayer(3.5f * dp, 0f, 1.2f * dp, 0x80000000);

            fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(Color.WHITE);
            fillPaint.setShadowLayer(3.5f * dp, 0f, 1.2f * dp, 0x80000000);

            circleBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            circleBgPaint.setStyle(Paint.Style.FILL);
            circleBgPaint.setColor(0x55000000);

            slashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            slashPaint.setStyle(Paint.Style.STROKE);
            slashPaint.setStrokeCap(Paint.Cap.ROUND);
            slashPaint.setStrokeWidth(2.2f * dp);
            slashPaint.setColor(0xFFFF6B6B);
        }

        void setActiveState(boolean active) {
            this.activeState = active;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float h = getHeight();
            float cx = w * 0.5f;
            float cy = h * 0.5f;

            if (kind == KIND_MIC) {
                c.drawCircle(cx, cy, Math.min(w, h) * 0.46f, circleBgPaint);
                strokePaint.setColor(activeState ? Color.WHITE : 0xAAFFFFFF);
                strokePaint.setStrokeWidth(1.8f * dp);
                RectF cap = new RectF(cx - 3.2f * dp, cy - 7.5f * dp, cx + 3.2f * dp, cy + 0.5f * dp);
                c.drawRoundRect(cap, 3.2f * dp, 3.2f * dp, strokePaint);
                RectF arc = new RectF(cx - 6.0f * dp, cy - 3.5f * dp, cx + 6.0f * dp, cy + 4.2f * dp);
                c.drawArc(arc, 0f, 180f, false, strokePaint);
                c.drawLine(cx, cy + 4.2f * dp, cx, cy + 7.5f * dp, strokePaint);
                c.drawLine(cx - 3.2f * dp, cy + 7.5f * dp, cx + 3.2f * dp, cy + 7.5f * dp, strokePaint);
                if (!activeState) {
                    c.drawLine(cx - 7.5f * dp, cy - 7.5f * dp, cx + 7.5f * dp, cy + 7.5f * dp, slashPaint);
                }
            } else if (kind == KIND_TIMER) {
                strokePaint.setColor(activeState ? 0xFFFDE047 : Color.WHITE);
                strokePaint.setStrokeWidth(2.2f * dp);
                float r = 9.5f * dp;
                // Open top-left stopwatch arc just like iOS timer SF Symbol
                RectF ring = new RectF(cx - r, cy - r + 1.5f * dp, cx + r, cy + r + 1.5f * dp);
                c.drawArc(ring, -65f, 295f, false, strokePaint);
                // Top button stem
                c.drawLine(cx - 2.6f * dp, cy - r - 1.2f * dp, cx + 2.6f * dp, cy - r - 1.2f * dp, strokePaint);
                // Clock hand
                c.drawLine(cx, cy + 1.5f * dp, cx - 3.8f * dp, cy - 3.0f * dp, strokePaint);
            } else if (kind == KIND_CAMERA_STYLE) {
                strokePaint.setColor(Color.WHITE);
                fillPaint.setColor(Color.WHITE);
                strokePaint.setStrokeWidth(2.1f * dp);
                RectF body = new RectF(cx - 11.5f * dp, cy - 6.8f * dp, cx + 11.5f * dp, cy + 8.2f * dp);
                c.drawRoundRect(body, 3.8f * dp, 3.8f * dp, strokePaint);
                // Top viewfinder bump
                c.drawLine(cx - 5.5f * dp, cy - 6.8f * dp, cx - 3.5f * dp, cy - 9.8f * dp, strokePaint);
                c.drawLine(cx - 3.5f * dp, cy - 9.8f * dp, cx + 3.5f * dp, cy - 9.8f * dp, strokePaint);
                c.drawLine(cx + 3.5f * dp, cy - 9.8f * dp, cx + 5.5f * dp, cy - 6.8f * dp, strokePaint);
                // Center lens
                c.drawCircle(cx, cy + 0.8f * dp, 4.3f * dp, strokePaint);
                // Corner shutter dot
                c.drawCircle(cx + 7.5f * dp, cy - 3.0f * dp, 1.3f * dp, fillPaint);
            } else if (kind == KIND_BEAUTY_FX) {
                strokePaint.setColor(Color.WHITE);
                fillPaint.setColor(Color.WHITE);
                strokePaint.setStrokeWidth(2.3f * dp);
                // Friendly iOS smile arc
                RectF smile = new RectF(cx - 7.5f * dp, cy - 4.0f * dp, cx + 6.5f * dp, cy + 7.8f * dp);
                c.drawArc(smile, 20f, 140f, false, strokePaint);
                // Left heart/eye dot
                c.drawCircle(cx - 6.5f * dp, cy - 3.5f * dp, 2.5f * dp, fillPaint);
                // Right 4-point iOS sparkle star
                float sx = cx + 6.2f * dp;
                float sy = cy - 4.5f * dp;
                float sr = 5.2f * dp;
                Path star = new Path();
                star.moveTo(sx, sy - sr);
                star.quadTo(sx, sy, sx + sr, sy);
                star.quadTo(sx, sy, sx, sy + sr);
                star.quadTo(sx, sy, sx - sr, sy);
                star.quadTo(sx, sy, sx, sy - sr);
                star.close();
                c.drawPath(star, fillPaint);
            }
        }
    }
}
