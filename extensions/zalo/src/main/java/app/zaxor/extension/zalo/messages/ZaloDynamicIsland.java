/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/ZaloDynamicIsland.java
// Java / Android API 26+ / Clean-room Dynamic Island & Magic Capsule notification bridge (Issue #217)

package app.zaxor.extension.zalo.messages;

import android.app.Activity;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.zaxor.aurora.AuroraMotion;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Clean-room Dynamic Island / Magic Capsule notification enhancer for Zalo (Issue #217).
 *
 * <p>When enabled in Zaxor Settings (opt-in, default OFF):
 * <ol>
 *   <li>Populates Android 16+ Live Update / Promoted Ongoing notification metadata
 *       ({@code android.requestPromotedOngoing}, {@code android.shortCriticalText}) and concise
 *       {@code tickerText} so OEM Dynamic Island / Honor Magic Capsule / Samsung Now Bar /
 *       HyperIsland / Fluid Cloud surfaces display incoming Zalo messages &amp; calls cleanly.</li>
 *   <li>Displays a sleek, spring-animated Obsidian Dynamic Island capsule at the top-center notch
 *       whenever Zalo is in the foreground (works on all Android 8–17 devices).</li>
 * </ol>
 */
public final class ZaloDynamicIsland {

    public static final String PREF_KEY = "zaxor_dynamic_island_notif";
    private static final String EXTRA_REQUEST_PROMOTED_ONGOING = "android.requestPromotedOngoing";
    private static final String EXTRA_SHORT_CRITICAL_TEXT = "android.shortCriticalText";
    private static final String CAPSULE_TAG = "zaxor_zalo_dynamic_island_pill";
    private static final long DISPLAY_DURATION_MS = 4200L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Runnable pendingDismiss;

    private ZaloDynamicIsland() {
    }

    public static boolean isEnabled(Context context) {
        if (context == null) return false;
        try {
            return ZaxorPrefs.of(context).getBoolean(PREF_KEY, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        try {
            ZaxorPrefs.of(context).edit().putBoolean(PREF_KEY, enabled).apply();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Enhances an outgoing Zalo {@link Notification} with Dynamic Island / Magic Capsule metadata
     * and optionally shows the in-app frosted capsule pill if Zalo is currently foregrounded.
     */
    public static Notification enhanceNotification(Context context, Notification notification, boolean stealthMasked) {
        if (context == null || notification == null || !isEnabled(context)) {
            return notification;
        }
        try {
            Bundle extras = notification.extras;
            if (extras == null) {
                extras = new Bundle();
                notification.extras = extras;
            }
            boolean isCall = Notification.CATEGORY_CALL.equals(notification.category)
                    || notification.fullScreenIntent != null;
            CharSequence rawTitle = extras.getCharSequence(Notification.EXTRA_TITLE);
            CharSequence rawText = extras.getCharSequence(Notification.EXTRA_TEXT);
            String title = stealthMasked ? "Zalo" : safeTrim(rawTitle, "Zalo");
            String body = stealthMasked
                    ? (isCall ? "Incoming call" : "New message")
                    : safeTrim(rawText, isCall ? "Incoming call" : "New message");

            String shortPill = buildShortCriticalText(title, isCall);
            extras.putBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, true);
            extras.putCharSequence(EXTRA_SHORT_CRITICAL_TEXT, shortPill);
            if (notification.tickerText == null || notification.tickerText.length() == 0) {
                notification.tickerText = title + ": " + body;
            }

            // Show universal frosted Dynamic Island pill when Zalo is in the foreground.
            Activity act = ZaloEnv.resumedActivity(context);
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                final PendingIntent action = notification.contentIntent;
                MAIN.post(() -> showInAppCapsule(act, title, body, isCall, action));
            }
        } catch (Throwable ignored) {
        }
        return notification;
    }

    static String buildShortCriticalText(String title, boolean isCall) {
        String clean = (title == null || title.trim().isEmpty()) ? "Zalo" : title.trim();
        String prefix = isCall ? "📞 " : "Zalo · ";
        String joined = prefix + clean;
        if (joined.length() > 24) {
            return joined.substring(0, 23) + "…";
        }
        return joined;
    }

    private static String safeTrim(CharSequence cs, String fallback) {
        if (cs == null) return fallback;
        String s = cs.toString().trim();
        return s.isEmpty() ? fallback : s;
    }

    private static void showInAppCapsule(
            final Activity activity,
            final String title,
            final String body,
            final boolean isCall,
            final PendingIntent contentIntent
    ) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null) {
                return;
            }
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final ViewGroup root = (ViewGroup) decor;

            View existing = root.findViewWithTag(CAPSULE_TAG);
            if (existing != null) {
                root.removeView(existing);
            }
            if (pendingDismiss != null) {
                MAIN.removeCallbacks(pendingDismiss);
                pendingDismiss = null;
            }

            float d = activity.getResources().getDisplayMetrics().density;
            LinearLayout pill = new LinearLayout(activity);
            pill.setTag(CAPSULE_TAG);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            pill.setGravity(Gravity.CENTER_VERTICAL);
            int padH = Math.round(14f * d);
            int padV = Math.round(9f * d);
            pill.setPadding(padH, padV, padH, padV);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xF20B0F19);
            bg.setCornerRadius(26f * d);
            bg.setStroke(Math.max(1, Math.round(1f * d)), isCall ? 0xCC34D399 : 0x6660A5FA);
            pill.setBackground(bg);
            pill.setElevation(14f * d);

            TextView badge = new TextView(activity);
            badge.setText(isCall ? "📞" : "💬");
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.rightMargin = Math.round(9f * d);
            pill.addView(badge, badgeLp);

            LinearLayout textCol = new LinearLayout(activity);
            textCol.setOrientation(LinearLayout.VERTICAL);

            TextView tvTitle = new TextView(activity);
            tvTitle.setText(title);
            tvTitle.setTextColor(Color.WHITE);
            tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tvTitle.setSingleLine(true);
            tvTitle.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(tvTitle);

            TextView tvBody = new TextView(activity);
            tvBody.setText(body);
            tvBody.setTextColor(0xCCCBD5E1);
            tvBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            tvBody.setSingleLine(true);
            tvBody.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(tvBody);

            LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            pill.addView(textCol, colLp);

            int topInset = Math.round(38f * d);
            if (Build.VERSION.SDK_INT >= 28) {
                int cutoutTop = Api28Cutout.safeTopInset(decor);
                if (cutoutTop > 0) {
                    topInset = Math.max(topInset, cutoutTop + Math.round(6f * d));
                }
            }
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    Math.min(Math.round(300f * d), activity.getResources().getDisplayMetrics().widthPixels - Math.round(32f * d)),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.topMargin = topInset;
            pill.setLayoutParams(lp);

            pill.setOnClickListener(v -> {
                dismissCapsule(root, pill);
                if (contentIntent != null) {
                    try {
                        contentIntent.send();
                    } catch (Throwable ignored) {
                    }
                }
            });

            pill.setAlpha(0f);
            pill.setTranslationY(-24f * d);
            pill.setScaleX(0.86f);
            pill.setScaleY(0.86f);
            root.addView(pill);

            pill.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(260L)
                    .setInterpolator(AuroraMotion.SPRING_EXPRESSIVE)
                    .start();

            pendingDismiss = () -> dismissCapsule(root, pill);
            MAIN.postDelayed(pendingDismiss, DISPLAY_DURATION_MS);
        } catch (Throwable ignored) {
        }
    }

    private static void dismissCapsule(final ViewGroup root, final View pill) {
        try {
            if (pill.getParent() != root) return;
            pill.animate()
                    .alpha(0f)
                    .translationY(-20f * pill.getResources().getDisplayMetrics().density)
                    .scaleX(0.90f)
                    .scaleY(0.90f)
                    .setDuration(180L)
                    .withEndAction(() -> {
                        try {
                            root.removeView(pill);
                        } catch (Throwable ignored) {
                        }
                    })
                    .start();
        } catch (Throwable ignored) {
        }
    }

    /** Outlined API 28+ DisplayCutout helper so AnimalSniffer API 26 verification stays 100% clean. */
    private static final class Api28Cutout {
        @android.annotation.TargetApi(28)
        static int safeTopInset(View decor) {
            try {
                android.view.WindowInsets insets = decor.getRootWindowInsets();
                if (insets != null && insets.getDisplayCutout() != null) {
                    return insets.getDisplayCutout().getSafeInsetTop();
                }
            } catch (Throwable ignored) {
            }
            return 0;
        }
    }
}
