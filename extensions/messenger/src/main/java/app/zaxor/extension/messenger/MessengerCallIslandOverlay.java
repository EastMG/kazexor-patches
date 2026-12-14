/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerCallIslandOverlay.java
// Java / Android API 26+ / Clean-Room iOS 27.3 RC Liquid Glass Dynamic Call Island Overlay
package app.zaxor.extension.messenger;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Person;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Clean-room non-root iOS 27.3 RC Liquid Glass Dynamic Call Island overlay for incoming Messenger calls.
 * Features translucent optical Liquid Glass surface with real Android 12+ backdrop blur, rotating
 * dual-layer specular refraction rim, top/bottom glass caustic highlights, real caller avatar with
 * CallKit-style Messenger mini badge, symmetric 5-bar animated voice waveform, and glassy Apple
 * Decline / Accept vector phone buttons with an expanding emerald ring ripple.
 */
@SuppressWarnings("unused")
public final class MessengerCallIslandOverlay {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long AUTO_DISMISS_MS = 38_000L;
    private static final long DEDUP_WINDOW_MS = 4_000L;
    private static final String SILENT_ISLAND_CHANNEL_ID = "zaxor_ios_call_island_bg";

    private static volatile View activeIslandView;
    private static volatile WindowManager activeWindowManager;
    private static volatile ObjectAnimator activePulseAnimator;
    private static volatile ValueAnimator activeWaveAnimator;
    private static volatile ValueAnimator activeShimmerAnimator;
    private static volatile ValueAnimator activeRippleAnimator;
    private static volatile int activeNotificationId = Integer.MIN_VALUE;
    private static volatile String lastShownCaller = "";
    private static volatile long lastShownMs = 0L;

    private static final Runnable AUTO_DISMISS_TASK = () -> dismissAnimated(true);

    private MessengerCallIslandOverlay() {}

    /** Hook entrypoint for {@code Service.startForeground(int, Notification[, int])}. Returns demoted notification when island takes over. */
    public static Notification onForegroundNotification(Object serviceObj, int id, Notification notification) {
        Context ctx = (serviceObj instanceof Context)
                ? ((Context) serviceObj).getApplicationContext()
                : MessengerSettings.getAppContext();
        return handleIncomingNotification(ctx, id, notification);
    }

    /** Hook entrypoint for {@code NotificationManager.notify([String,] int, Notification)}. Returns demoted notification when island takes over. */
    public static Notification onSystemNotification(int id, Notification notification) {
        return handleIncomingNotification(MessengerSettings.getAppContext(), id, notification);
    }

    /** Hook entrypoint for {@code NotificationManagerCompat.notify(String, int, Notification)}. */
    public static void onNotificationPosted(Context ctx, Notification notification) {
        handleIncomingNotification(ctx != null ? ctx : MessengerSettings.getAppContext(), Integer.MIN_VALUE, notification);
    }

    /** Dismisses the island when Messenger cancels the incoming call notification ID. */
    public static void onNotificationCancelled(int id) {
        if (activeIslandView != null && (activeNotificationId == Integer.MIN_VALUE || activeNotificationId == id)) {
            MAIN.post(() -> dismissAnimated(true));
        }
    }

    /** Dismisses the island when a VoIP foreground service stops foreground. */
    public static void onForegroundStopped(Object serviceObj) {
        if (activeIslandView != null && activeNotificationId != Integer.MIN_VALUE) {
            MAIN.post(() -> dismissAnimated(true));
        }
    }

    private static Notification handleIncomingNotification(Context ctx, int notifId, Notification notification) {
        if (ctx == null || notification == null) return notification;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_IOS_CALL_ISLAND)) return notification;
        if (MessengerSettings.isActive(MessengerPatchFeature.X0R_SILENT_INCOMING_CALLS)) return notification;
        if (!isIncomingCallNotification(notification)) return notification;
        if (!Settings.canDrawOverlays(ctx)) {
            MessengerLogger.w("Call Island skipped (fallback to stock banner): SYSTEM_ALERT_WINDOW not granted");
            return notification;
        }

        final String caller = extractCallerName(notification);
        final long now = System.currentTimeMillis();
        if (activeIslandView != null
                && caller.equals(lastShownCaller)
                && (now - lastShownMs) < DEDUP_WINDOW_MS) {
            if (notifId != Integer.MIN_VALUE) {
                activeNotificationId = notifId;
            }
            return demoteStockHeadsUp(ctx.getApplicationContext(), notification);
        }

        final Bundle extras = notification.extras;
        PendingIntent acceptPi = getExtraPendingIntent(extras, "android.answerIntent");
        PendingIntent declinePi = getExtraPendingIntent(extras, "android.declineIntent");

        if ((acceptPi == null || declinePi == null) && notification.actions != null) {
            for (Notification.Action act : notification.actions) {
                if (act == null || act.actionIntent == null) continue;
                String title = act.title != null ? act.title.toString().toLowerCase(Locale.US) : "";
                if (title.contains("answer") || title.contains("accept") || title.contains("trả lời")
                        || title.contains("nghe") || title.contains("chấp nhận") || title.contains("video")) {
                    if (acceptPi == null) acceptPi = act.actionIntent;
                } else if (title.contains("decline") || title.contains("reject") || title.contains("từ chối")
                        || title.contains("bỏ qua") || title.contains("kết thúc")) {
                    if (declinePi == null) declinePi = act.actionIntent;
                }
            }
            if (acceptPi == null && declinePi == null && notification.actions.length >= 2) {
                declinePi = notification.actions[0].actionIntent;
                acceptPi = notification.actions[1].actionIntent;
            }
        }

        final boolean isVideo = extras != null && extras.getBoolean("android.callIsVideo", false);
        final String subtitle = isVideo ? "Messenger Video" : "Messenger";

        final PendingIntent contentPi = notification.contentIntent;
        final PendingIntent finalAccept = acceptPi != null ? acceptPi : contentPi;
        final PendingIntent finalDecline = declinePi;
        final Context appCtx = ctx.getApplicationContext();
        final Bitmap avatarBmp = extractCircularAvatar(appCtx, notification);

        activeNotificationId = notifId;
        lastShownCaller = caller;
        lastShownMs = now;

        MAIN.post(() -> showInternal(appCtx, caller, subtitle, isVideo, avatarBmp, finalAccept, finalDecline, contentPi));
        return demoteStockHeadsUp(appCtx, notification);
    }

    /**
     * Re-routes the stock call foreground notification onto an IMPORTANCE_LOW silent channel
     * so Android keeps the VoIP foreground service alive without popping a duplicate stock heads-up banner.
     */
    private static Notification demoteStockHeadsUp(Context ctx, Notification original) {
        if (ctx == null || original == null || Build.VERSION.SDK_INT < 26) return original;
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return original;
            if (nm.getNotificationChannel(SILENT_ISLAND_CHANNEL_ID) == null) {
                NotificationChannel ch = new NotificationChannel(
                        SILENT_ISLAND_CHANNEL_ID,
                        MessengerI18n.t("Đảo cuộc gọi Kính Lỏng (nền)", "Liquid Glass Call Island (background)"),
                        NotificationManager.IMPORTANCE_LOW
                );
                ch.setSound(null, null);
                ch.enableVibration(false);
                ch.enableLights(false);
                ch.setShowBadge(false);
                nm.createNotificationChannel(ch);
            }
            Notification.Builder b = Notification.Builder.recoverBuilder(ctx, original);
            b.setChannelId(SILENT_ISLAND_CHANNEL_ID);
            b.setFullScreenIntent(null, false);
            return b.build();
        } catch (Throwable t) {
            MessengerLogger.w("Call Island demoteStockHeadsUp fallback: " + t.getMessage());
            return original;
        }
    }

    /** Displays an interactive preview of the iOS 27.3 RC Liquid Glass Call Island from Settings Hub. */
    public static void showPreview(Context ctx) {
        if (ctx == null) return;
        final Context appCtx = ctx.getApplicationContext();
        activeNotificationId = Integer.MIN_VALUE;
        lastShownCaller = "";
        MAIN.post(() -> showInternal(appCtx,
                MessengerI18n.t("Đại Ca Tú", "Messenger Caller"),
                "Messenger",
                false, null, null, null, null));
    }

    private static boolean isIncomingCallNotification(Notification n) {
        if (n == null) return false;
        Bundle extras = n.extras;
        String text = extras != null ? String.valueOf(extras.getCharSequence(Notification.EXTRA_TEXT, "")) : "";
        String lowText = text.toLowerCase(Locale.US);
        if (lowText.contains("nhỡ") || lowText.contains("missed") || lowText.contains("ended")
                || lowText.contains("kết thúc") || lowText.contains("đang gọi đi") || lowText.contains("ongoing")) {
            return false;
        }
        if (extras != null) {
            if (extras.getInt("android.callType", 0) == 1) return true;
            if (getExtraPendingIntent(extras, "android.answerIntent") != null) return true;
        }
        boolean hasCallActions = n.actions != null && n.actions.length >= 2;
        if (Notification.CATEGORY_CALL.equals(n.category) && hasCallActions) return true;
        if (n.fullScreenIntent != null && hasCallActions) return true;
        if (Build.VERSION.SDK_INT >= 26) {
            String ch = n.getChannelId();
            if (ch != null && ch.toLowerCase(Locale.US).contains("voip_incoming")) {
                return true;
            }
            if (ch != null && ch.toLowerCase(Locale.US).contains("call") && hasCallActions) {
                return true;
            }
        }
        return false;
    }

    private static PendingIntent getExtraPendingIntent(Bundle extras, String key) {
        if (extras == null) return null;
        try {
            Parcelable p = extras.getParcelable(key);
            if (p instanceof PendingIntent) {
                return (PendingIntent) p;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static String extractCallerName(Notification n) {
        if (n != null && n.extras != null) {
            if (Build.VERSION.SDK_INT >= 28) {
                String personName = Api28CallPersonHelper.extractName(n.extras);
                if (personName != null && !personName.isEmpty()) return personName;
            }
            CharSequence title = n.extras.getCharSequence(Notification.EXTRA_TITLE);
            if (title != null && title.toString().trim().length() > 0) {
                return title.toString().trim();
            }
        }
        return "Messenger";
    }

    private static Bitmap extractCircularAvatar(Context ctx, Notification n) {
        if (ctx == null || n == null) return null;
        try {
            Icon icon = null;
            if (Build.VERSION.SDK_INT >= 28 && n.extras != null) {
                icon = Api28CallPersonHelper.extractIcon(n.extras);
            }
            if (icon == null) {
                icon = n.getLargeIcon();
            }
            if (icon == null) return null;
            Drawable d = icon.loadDrawable(ctx);
            if (d == null) return null;
            int size = dp(ctx, 52);
            Bitmap raw = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(raw);
            d.setBounds(0, 0, size, size);
            d.draw(c);

            Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas outCanvas = new Canvas(out);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setShader(new BitmapShader(raw, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            float r = size / 2f;
            outCanvas.drawCircle(r, r, r, paint);
            raw.recycle();
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void showInternal(
            final Context ctx,
            String callerName,
            String subtitle,
            boolean isVideo,
            Bitmap avatarBmp,
            final PendingIntent acceptPi,
            final PendingIntent declinePi,
            final PendingIntent contentPi
    ) {
        try {
            if (!Settings.canDrawOverlays(ctx)) {
                MessengerLogger.w("Call Island skipped: SYSTEM_ALERT_WINDOW not granted");
                return;
            }
            dismiss();

            final WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            if (wm == null) return;

            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            int pillWidth = Math.min(dp(ctx, 392), (int) (dm.widthPixels * 0.945f));

            // iOS 27.3 RC Optical Liquid Glass Dynamic Island container
            final LiquidGlassCapsuleLayout pill = new LiquidGlassCapsuleLayout(ctx, isVideo ? 0xFF38BDF8 : 0xFF34D399);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setPadding(dp(ctx, 13), dp(ctx, 12), dp(ctx, 13), dp(ctx, 12));
            pill.setElevation(dp(ctx, 28));
            pill.setClipChildren(false);
            pill.setClipToPadding(false);

            // Left: 52dp circular caller photo with Liquid Glass halo + CallKit Messenger mini badge
            int avSize = dp(ctx, 52);
            FrameLayout avatarFrame = new FrameLayout(ctx);
            avatarFrame.setClipChildren(false);
            LinearLayout.LayoutParams avFrameLp = new LinearLayout.LayoutParams(avSize, avSize);
            avFrameLp.rightMargin = dp(ctx, 12);

            if (avatarBmp != null) {
                ImageView iv = new ImageView(ctx);
                iv.setImageBitmap(avatarBmp);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                GradientDrawable ring = new GradientDrawable();
                ring.setShape(GradientDrawable.OVAL);
                ring.setStroke(Math.max(2, dp(ctx, 1)), 0x77FFFFFF);
                iv.setBackground(ring);
                iv.setPadding(dp(ctx, 1), dp(ctx, 1), dp(ctx, 1), dp(ctx, 1));
                avatarFrame.addView(iv, new FrameLayout.LayoutParams(avSize, avSize));
            } else {
                String initial = (callerName != null && !callerName.isEmpty())
                        ? callerName.substring(0, 1).toUpperCase(Locale.US) : "M";
                TextView avatar = new TextView(ctx);
                avatar.setText(initial);
                avatar.setTextColor(Color.WHITE);
                avatar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
                avatar.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                avatar.setGravity(Gravity.CENTER);
                GradientDrawable avBg = new GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        new int[]{0xFF00B2FF, 0xFF006AFF, 0xFFA033FF}
                );
                avBg.setShape(GradientDrawable.OVAL);
                avBg.setStroke(Math.max(2, dp(ctx, 1)), 0x88FFFFFF);
                avatar.setBackground(avBg);
                avatarFrame.addView(avatar, new FrameLayout.LayoutParams(avSize, avSize));
            }

            // Mini Messenger CallKit app badge at bottom-right of avatar
            int badgeSize = dp(ctx, 18);
            MessengerMiniBadgeView badge = new MessengerMiniBadgeView(ctx);
            FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(badgeSize, badgeSize, Gravity.BOTTOM | Gravity.END);
            badgeLp.rightMargin = -dp(ctx, 1);
            badgeLp.bottomMargin = -dp(ctx, 1);
            avatarFrame.addView(badge, badgeLp);
            pill.addView(avatarFrame, avFrameLp);

            // Center: iOS 27 typography — symmetric 5-bar waveform + subtle app label on top, luminous white name below
            LinearLayout infoCol = new LinearLayout(ctx);
            infoCol.setOrientation(LinearLayout.VERTICAL);

            LinearLayout subRow = new LinearLayout(ctx);
            subRow.setOrientation(LinearLayout.HORIZONTAL);
            subRow.setGravity(Gravity.CENTER_VERTICAL);

            final IosWaveformView waveView = new IosWaveformView(ctx, isVideo ? 0xFF38BDF8 : 0xFF30D158);
            LinearLayout.LayoutParams waveLp = new LinearLayout.LayoutParams(dp(ctx, 20), dp(ctx, 12));
            waveLp.rightMargin = dp(ctx, 6);
            subRow.addView(waveView, waveLp);

            TextView subTv = new TextView(ctx);
            subTv.setText(subtitle);
            subTv.setTextColor(0xD6E2E8F0);
            subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            subTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            subTv.setSingleLine(true);
            subTv.setEllipsize(TextUtils.TruncateAt.END);
            subTv.setShadowLayer(4f, 0f, 1f, 0x88000000);
            subRow.addView(subTv);
            infoCol.addView(subRow);

            TextView nameTv = new TextView(ctx);
            nameTv.setText(callerName);
            nameTv.setTextColor(Color.WHITE);
            nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
            nameTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            nameTv.setSingleLine(true);
            nameTv.setEllipsize(TextUtils.TruncateAt.END);
            nameTv.setShadowLayer(6f, 0f, 1.5f, 0xAA000000);
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            nameLp.topMargin = dp(ctx, 1);
            infoCol.addView(nameTv, nameLp);

            LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            infoLp.rightMargin = dp(ctx, 10);
            pill.addView(infoCol, infoLp);

            // Right: Glassy iOS 27.3 RC Decline & Accept circular buttons with expanding ring ripple on Accept
            int btnSize = dp(ctx, 48);
            View declineBtn = makeLiquidGlassActionButton(
                    ctx, IosPhoneGlyphView.MODE_DECLINE,
                    0xEEFF453A, 0xF2D70015, 0x66FFA59E
            );
            declineBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                v.animate().scaleX(0.84f).scaleY(0.84f).setDuration(85L).start();
                firePendingIntent(declinePi);
                dismissAnimated(true);
            });
            LinearLayout.LayoutParams decLp = new LinearLayout.LayoutParams(btnSize, btnSize);
            decLp.rightMargin = dp(ctx, 10);
            pill.addView(declineBtn, decLp);

            FrameLayout acceptWrapper = new FrameLayout(ctx);
            acceptWrapper.setClipChildren(false);
            final CallRingRippleView rippleView = new CallRingRippleView(ctx, 0xFF30D158);
            acceptWrapper.addView(rippleView, new FrameLayout.LayoutParams(btnSize, btnSize, Gravity.CENTER));

            View acceptBtn = makeLiquidGlassActionButton(
                    ctx,
                    isVideo ? IosPhoneGlyphView.MODE_VIDEO : IosPhoneGlyphView.MODE_ACCEPT,
                    0xEE34E065, 0xF21FA844, 0x7786EFAC
            );
            acceptBtn.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                v.animate().scaleX(0.84f).scaleY(0.84f).setDuration(85L).start();
                firePendingIntent(acceptPi);
                dismissAnimated(true);
            });
            acceptWrapper.addView(acceptBtn, new FrameLayout.LayoutParams(btnSize, btnSize, Gravity.CENTER));
            pill.addView(acceptWrapper, new LinearLayout.LayoutParams(btnSize, btnSize));

            // Swipe-up to collapse smoothly back into the cutout, tap to expand full call screen
            final float[] downY = new float[1];
            final boolean[] swiped = new boolean[1];
            pill.setOnTouchListener((v, ev) -> {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downY[0] = ev.getRawY();
                        swiped[0] = false;
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        float dy = ev.getRawY() - downY[0];
                        if (dy < -dp(ctx, 10)) {
                            swiped[0] = true;
                            v.setTranslationY(dy);
                            v.setAlpha(Math.max(0.15f, 1f + dy / dp(ctx, 88)));
                            return true;
                        }
                        return false;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (swiped[0]) {
                            float totalDy = ev.getRawY() - downY[0];
                            if (totalDy < -dp(ctx, 32)) {
                                dismissAnimated(true);
                            } else {
                                v.animate().translationY(0f).alpha(1f).setDuration(190L).start();
                            }
                            return true;
                        }
                        return false;
                    default:
                        return false;
                }
            });

            pill.setOnClickListener(v -> {
                firePendingIntent(contentPi != null ? contentPi : acceptPi);
                dismissAnimated(true);
            });

            int topOffset = Math.max(dp(ctx, 6), getStatusBarHeight(ctx) - dp(ctx, 2));
            int type = Build.VERSION.SDK_INT >= 26
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;
            int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON;

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    pillWidth,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    type,
                    flags,
                    PixelFormat.TRANSLUCENT
            );
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.y = topOffset;
            if (Build.VERSION.SDK_INT >= 28) {
                Api28WindowHelper.enableCutoutShortEdges(lp);
            }
            if (Build.VERSION.SDK_INT >= 31) {
                Api31BlurHelper.applyBackdropBlur(lp, dp(ctx, 44));
            }

            // iOS 27.3 RC Fluid Spring Morph right out of the top-center cutout
            pill.setPivotX(pillWidth / 2f);
            pill.setPivotY(0f);
            pill.setScaleX(0.20f);
            pill.setScaleY(0.32f);
            pill.setAlpha(0f);

            wm.addView(pill, lp);
            activeWindowManager = wm;
            activeIslandView = pill;

            pill.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(400L)
                    .setInterpolator(new OvershootInterpolator(1.10f))
                    .start();

            // 1. Subtle breathing pulse on Accept glass button
            ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(
                    acceptBtn,
                    PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.06f, 1f),
                    PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.06f, 1f)
            );
            pulse.setDuration(1200L);
            pulse.setRepeatCount(ValueAnimator.INFINITE);
            pulse.setInterpolator(new AccelerateDecelerateInterpolator());
            pulse.start();
            activePulseAnimator = pulse;

            // 2. Expanding emerald ring ripple around Accept button
            ValueAnimator ripple = ValueAnimator.ofFloat(0f, 1f);
            ripple.setDuration(1400L);
            ripple.setRepeatCount(ValueAnimator.INFINITE);
            ripple.setInterpolator(new LinearInterpolator());
            ripple.addUpdateListener(anim -> rippleView.setProgress((Float) anim.getAnimatedValue()));
            ripple.start();
            activeRippleAnimator = ripple;

            // 3. Symmetric 5-bar live voice waveform
            ValueAnimator wave = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2.0));
            wave.setDuration(860L);
            wave.setRepeatCount(ValueAnimator.INFINITE);
            wave.setInterpolator(new LinearInterpolator());
            wave.addUpdateListener(anim -> waveView.setPhase((Float) anim.getAnimatedValue()));
            wave.start();
            activeWaveAnimator = wave;

            // 4. Optical Liquid Glass rotating specular refraction rim
            ValueAnimator shimmer = ValueAnimator.ofFloat(0f, 360f);
            shimmer.setDuration(3600L);
            shimmer.setRepeatCount(ValueAnimator.INFINITE);
            shimmer.setInterpolator(new LinearInterpolator());
            shimmer.addUpdateListener(anim -> pill.setSpecularAngle((Float) anim.getAnimatedValue()));
            shimmer.start();
            activeShimmerAnimator = shimmer;

            MAIN.removeCallbacks(AUTO_DISMISS_TASK);
            MAIN.postDelayed(AUTO_DISMISS_TASK, AUTO_DISMISS_MS);
            MessengerLogger.i("iOS 27.3 RC Liquid Glass Call Island shown for: " + callerName);
        } catch (Throwable t) {
            MessengerLogger.w("Call Island show failed: " + t.getMessage());
        }
    }

    private static void dismissAnimated(boolean animate) {
        MAIN.removeCallbacks(AUTO_DISMISS_TASK);
        final View view = activeIslandView;
        final WindowManager wm = activeWindowManager;
        if (view == null || wm == null) {
            dismiss();
            return;
        }
        if (!animate) {
            dismiss();
            return;
        }
        stopSubAnimations();
        activeIslandView = null;
        activeWindowManager = null;
        activeNotificationId = Integer.MIN_VALUE;
        try {
            view.animate()
                    .scaleX(0.20f)
                    .scaleY(0.32f)
                    .alpha(0f)
                    .setDuration(220L)
                    .setInterpolator(new AccelerateInterpolator(1.35f))
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            try {
                                wm.removeViewImmediate(view);
                            } catch (Throwable ignored) {}
                        }
                    })
                    .start();
        } catch (Throwable ignored) {
            try {
                wm.removeViewImmediate(view);
            } catch (Throwable ignored2) {}
        }
    }

    public static void dismiss() {
        MAIN.removeCallbacks(AUTO_DISMISS_TASK);
        stopSubAnimations();
        final View view = activeIslandView;
        final WindowManager wm = activeWindowManager;
        activeIslandView = null;
        activeWindowManager = null;
        activeNotificationId = Integer.MIN_VALUE;
        if (view != null && wm != null) {
            try {
                wm.removeViewImmediate(view);
            } catch (Throwable ignored) {}
        }
    }

    private static void stopSubAnimations() {
        ObjectAnimator pulse = activePulseAnimator;
        activePulseAnimator = null;
        if (pulse != null) {
            try { pulse.cancel(); } catch (Throwable ignored) {}
        }
        ValueAnimator wave = activeWaveAnimator;
        activeWaveAnimator = null;
        if (wave != null) {
            try { wave.cancel(); } catch (Throwable ignored) {}
        }
        ValueAnimator shimmer = activeShimmerAnimator;
        activeShimmerAnimator = null;
        if (shimmer != null) {
            try { shimmer.cancel(); } catch (Throwable ignored) {}
        }
        ValueAnimator ripple = activeRippleAnimator;
        activeRippleAnimator = null;
        if (ripple != null) {
            try { ripple.cancel(); } catch (Throwable ignored) {}
        }
    }

    private static View makeLiquidGlassActionButton(
            Context ctx, int glyphMode, int topColor, int bottomColor, int rimColor
    ) {
        FrameLayout container = new FrameLayout(ctx);
        GradientDrawable body = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{topColor, bottomColor}
        );
        body.setShape(GradientDrawable.OVAL);
        body.setStroke(Math.max(2, dp(ctx, 1)), rimColor);

        // Top glossy specular dome highlight (iOS 27 Liquid Glass button polish)
        GradientDrawable domeGloss = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x52FFFFFF, 0x0EFFFFFF, 0x00000000}
        );
        domeGloss.setShape(GradientDrawable.OVAL);

        container.setBackground(new LayerDrawable(new Drawable[]{body, domeGloss}));
        container.setElevation(dp(ctx, 6));

        IosPhoneGlyphView glyph = new IosPhoneGlyphView(ctx, glyphMode);
        int iconSize = dp(ctx, 22);
        container.addView(glyph, new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER));
        return container;
    }

    private static void firePendingIntent(PendingIntent pi) {
        if (pi == null) return;
        try {
            pi.send();
        } catch (Throwable ignored) {}
    }

    private static int getStatusBarHeight(Context ctx) {
        int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return resId > 0 ? ctx.getResources().getDimensionPixelSize(resId) : dp(ctx, 28);
    }

    private static int dp(Context ctx, int d) {
        return Math.round(d * ctx.getResources().getDisplayMetrics().density);
    }

    /**
     * Optical Liquid Glass capsule layout (iOS 27.3 RC aesthetic):
     * frosted translucent dark glass body + caustic top/bottom light refraction + rotating specular rim.
     */
    private static final class LiquidGlassCapsuleLayout extends LinearLayout {
        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint topSheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();
        private final RectF innerBounds = new RectF();
        private final Matrix sweepMatrix = new Matrix();
        private final int tintColor;
        private SweepGradient rimShader;
        private float specularAngle = 0f;
        private int lastW = -1;
        private int lastH = -1;

        LiquidGlassCapsuleLayout(Context ctx, int tintColor) {
            super(ctx);
            this.tintColor = tintColor;
            setWillNotDraw(false);
            bodyPaint.setStyle(Paint.Style.FILL);
            topSheenPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(Math.max(2.4f, dp(ctx, 1) * 1.35f));
            innerRimPaint.setStyle(Paint.Style.STROKE);
            innerRimPaint.setStrokeWidth(Math.max(1.2f, dp(ctx, 1) * 0.7f));
            innerRimPaint.setColor(0x20FFFFFF);
        }

        void setSpecularAngle(float deg) {
            this.specularAngle = deg;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                super.onDraw(canvas);
                return;
            }
            float pad = rimPaint.getStrokeWidth() / 2f;
            bounds.set(pad, pad, w - pad, h - pad);
            float radius = h / 2f;

            if (w != lastW || h != lastH) {
                lastW = w;
                lastH = h;
                // Smoked optical Liquid Glass fill (lets real backdrop blur glow through)
                bodyPaint.setShader(new LinearGradient(
                        0f, 0f, 0f, h,
                        new int[]{0xC8141923, 0xD8080B12, 0xE205070C},
                        new float[]{0f, 0.55f, 1f},
                        Shader.TileMode.CLAMP
                ));
                // Top optical refraction highlight + subtle bottom bounce
                topSheenPaint.setShader(new LinearGradient(
                        0f, 0f, 0f, h,
                        new int[]{0x38FFFFFF, 0x10FFFFFF, 0x00000000, 0x14FFFFFF},
                        new float[]{0f, 0.24f, 0.62f, 1f},
                        Shader.TileMode.CLAMP
                ));
                // Rotating specular rim blending crisp white glass with subtle call accent tint
                int softTint = (tintColor & 0x00FFFFFF) | 0x68000000;
                rimShader = new SweepGradient(
                        w / 2f, h / 2f,
                        new int[]{0x88FFFFFF, 0x22FFFFFF, softTint, 0x1CFFFFFF, 0x7AFFFFFF, 0x26FFFFFF, 0x88FFFFFF},
                        new float[]{0f, 0.18f, 0.34f, 0.52f, 0.70f, 0.86f, 1f}
                );
                rimPaint.setShader(rimShader);
            }

            canvas.drawRoundRect(bounds, radius, radius, bodyPaint);
            canvas.drawRoundRect(bounds, radius, radius, topSheenPaint);

            innerBounds.set(bounds.left + 2f, bounds.top + 2f, bounds.right - 2f, bounds.bottom - 2f);
            canvas.drawRoundRect(innerBounds, Math.max(0f, radius - 2f), Math.max(0f, radius - 2f), innerRimPaint);

            if (rimShader != null) {
                sweepMatrix.reset();
                sweepMatrix.setRotate(specularAngle, w / 2f, h / 2f);
                rimShader.setLocalMatrix(sweepMatrix);
                canvas.drawRoundRect(bounds, radius, radius, rimPaint);
            }
            super.onDraw(canvas);
        }
    }

    /** Expanding soft emerald glass ring ripple around the Accept button. */
    private static final class CallRingRippleView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float progress = 0f;

        CallRingRippleView(Context ctx, int color) {
            super(ctx);
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, dp(ctx, 2)));
        }

        void setProgress(float p) {
            this.progress = p;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float baseR = Math.min(cx, cy) * 0.92f;
            float r = baseR + progress * dp(getContext(), 9);
            int alpha = (int) ((1f - progress) * 145f);
            if (alpha > 4) {
                paint.setAlpha(alpha);
                canvas.drawCircle(cx, cy, r, paint);
            }
        }
    }

    /** Mini Messenger lightning-bubble badge placed at bottom-right of caller avatar (CallKit style). */
    private static final class MessengerMiniBadgeView extends View {
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint boltPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path bolt = new Path();

        MessengerMiniBadgeView(Context ctx) {
            super(ctx);
            bgPaint.setStyle(Paint.Style.FILL);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setColor(0xFF0A0D14);
            rimPaint.setStrokeWidth(Math.max(2f, dp(ctx, 1) * 1.4f));
            boltPaint.setColor(Color.WHITE);
            boltPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;
            float r = Math.min(w, h) / 2f - 1f;
            bgPaint.setShader(new LinearGradient(0f, 0f, w, h, 0xFF00C6FF, 0xFF006AFF, Shader.TileMode.CLAMP));
            canvas.drawCircle(w / 2f, h / 2f, r, bgPaint);
            canvas.drawCircle(w / 2f, h / 2f, r, rimPaint);

            // Crisp miniature Messenger lightning bolt
            bolt.reset();
            bolt.moveTo(w * 0.28f, h * 0.62f);
            bolt.lineTo(w * 0.46f, h * 0.36f);
            bolt.lineTo(w * 0.56f, h * 0.49f);
            bolt.lineTo(w * 0.72f, h * 0.38f);
            bolt.lineTo(w * 0.54f, h * 0.64f);
            bolt.lineTo(w * 0.44f, h * 0.51f);
            bolt.close();
            canvas.drawPath(bolt, boltPaint);
        }
    }

    /** Crisp anti-aliased vector glyph matching Apple SF Symbols phone.fill / phone.down.fill / video.fill. */
    private static final class IosPhoneGlyphView extends View {
        static final int MODE_ACCEPT = 0;
        static final int MODE_DECLINE = 1;
        static final int MODE_VIDEO = 2;

        private final int mode;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();

        IosPhoneGlyphView(Context ctx, int mode) {
            super(ctx);
            this.mode = mode;
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;

            if (mode == MODE_VIDEO) {
                rect.set(w * 0.08f, h * 0.24f, w * 0.68f, h * 0.76f);
                canvas.drawRoundRect(rect, w * 0.14f, w * 0.14f, paint);
                path.reset();
                path.moveTo(w * 0.71f, h * 0.42f);
                path.lineTo(w * 0.94f, h * 0.27f);
                path.lineTo(w * 0.94f, h * 0.73f);
                path.lineTo(w * 0.71f, h * 0.58f);
                path.close();
                canvas.drawPath(path, paint);
                return;
            }

            canvas.save();
            if (mode == MODE_DECLINE) {
                canvas.rotate(135f, w * 0.5f, h * 0.5f);
            }
            float s = Math.min(w, h) / 24f;
            canvas.scale(s, s);
            path.reset();
            path.moveTo(6.62f, 10.79f);
            path.cubicTo(8.06f, 13.62f, 10.38f, 15.94f, 13.21f, 17.38f);
            path.lineTo(15.41f, 15.18f);
            path.cubicTo(15.69f, 14.90f, 16.08f, 14.82f, 16.43f, 14.93f);
            path.cubicTo(17.55f, 15.30f, 18.75f, 15.50f, 20.0f, 15.50f);
            path.cubicTo(20.55f, 15.50f, 21.0f, 15.95f, 21.0f, 16.50f);
            path.lineTo(21.0f, 20.0f);
            path.cubicTo(21.0f, 20.55f, 20.55f, 21.0f, 20.0f, 21.0f);
            path.cubicTo(10.61f, 21.0f, 3.0f, 13.39f, 3.0f, 4.0f);
            path.cubicTo(3.0f, 3.45f, 3.45f, 3.0f, 4.0f, 3.0f);
            path.lineTo(7.50f, 3.0f);
            path.cubicTo(8.05f, 3.0f, 8.50f, 3.45f, 8.50f, 4.0f);
            path.cubicTo(8.50f, 5.25f, 8.70f, 6.45f, 9.07f, 7.57f);
            path.cubicTo(9.18f, 7.92f, 9.10f, 8.31f, 8.82f, 8.59f);
            path.lineTo(6.62f, 10.79f);
            path.close();
            canvas.drawPath(path, paint);
            canvas.restore();
        }
    }

    /** Symmetric 5-bar iOS 27 Dynamic Island animated voice waveform. */
    private static final class IosWaveformView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF barRect = new RectF();
        private float phase = 0f;

        IosWaveformView(Context ctx, int color) {
            super(ctx);
            paint.setColor(color);
            paint.setStyle(Paint.Style.FILL);
        }

        void setPhase(float p) {
            this.phase = p;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;
            int bars = 5;
            float barW = w / (bars * 2f - 1f);
            float r = barW / 2f;
            float cy = h / 2f;
            // Center bar slightly taller for authentic Apple Dynamic Island silhouette
            float[] envelope = {0.65f, 0.90f, 1.0f, 0.90f, 0.65f};
            for (int i = 0; i < bars; i++) {
                double wave = 0.5 + 0.5 * Math.sin(phase + i * 1.05);
                float bh = (float) (h * envelope[i] * (0.26 + 0.72 * wave));
                float left = i * barW * 2f;
                barRect.set(left, cy - bh / 2f, left + barW, cy + bh / 2f);
                canvas.drawRoundRect(barRect, r, r, paint);
            }
        }
    }

    @TargetApi(28)
    private static final class Api28CallPersonHelper {
        static String extractName(Bundle extras) {
            try {
                Parcelable p = extras.getParcelable("android.callPerson");
                if (p instanceof Person) {
                    CharSequence name = ((Person) p).getName();
                    return name != null ? name.toString().trim() : null;
                }
            } catch (Throwable ignored) {}
            return null;
        }

        static Icon extractIcon(Bundle extras) {
            try {
                Parcelable p = extras.getParcelable("android.callPerson");
                if (p instanceof Person) {
                    return ((Person) p).getIcon();
                }
            } catch (Throwable ignored) {}
            return null;
        }
    }

    @TargetApi(28)
    private static final class Api28WindowHelper {
        static void enableCutoutShortEdges(WindowManager.LayoutParams lp) {
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
    }

    @TargetApi(31)
    private static final class Api31BlurHelper {
        static void applyBackdropBlur(WindowManager.LayoutParams lp, int radiusPx) {
            try {
                lp.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
                lp.setBlurBehindRadius(radiusPx);
            } catch (Throwable ignored) {}
        }
    }
}
