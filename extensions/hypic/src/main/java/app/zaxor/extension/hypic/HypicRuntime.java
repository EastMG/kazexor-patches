/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/hypic/src/main/java/app/zaxor/extension/hypic/HypicRuntime.java

package app.zaxor.extension.hypic;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class HypicRuntime {

    private static final String SETTINGS_URI = "zaxor-hypic://settings";
    private static final String SHORTCUT_ID = "zaxor_hypic_settings";
    private static final String TAG_PILL = "zaxor_hp_floating_pill";
    private static final String TAG_DIMMER = "zaxor_hp_bedtime_dimmer";
    private static final String TAG_PANIC = "zaxor_hp_panic_veil";

    private static final List<String> DECLUTTER_MARKERS = Arrays.asList(
            "sponsored", "advertisement", "vip", "upgrade",
            "hypic pro", "try pro", "get pro", "go pro", "upgrade to pro",
            "free trial", "plans & billing", "plans and billing",
            "gói & thanh toán", "dùng thử miễn phí", "nâng cấp pro"
    );

    private static final List<String> UPGRADE_RESOURCE_MARKERS = Arrays.asList(
            "plansandbillings", "plans_and_billing", "subscribeentrance", "subscribe_entrance",
            "subscribetip", "subscribe_tip", "vip_float", "vipfloat",
            "pro_banner", "probanner", "vip_banner", "vipbanner",
            "pro_btn", "btn_pro", "vip_btn", "btn_vip",
            "free_trial", "freetrial", "upgrade_pro", "pro_entrance", "vip_entrance"
    );

    private static final List<String> SUBSCRIBE_ACTIVITY_MARKERS = Arrays.asList(
            "HypicComposeSubscribeActivity",
            "SubscribeActivity",
            "PaywallActivity",
            "VipSubscribeActivity"
    );

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile long lastBackPressMs = 0L;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;

    private HypicRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        HypicSettings.init(app);
        installShortcut(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                if (maybeAutoCloseSubscribePage(activity)) return;
                applyPolicies(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                if (maybeAutoCloseSubscribePage(activity)) return;
                HypicAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                if (maybeAutoCloseSubscribePage(activity)) return;
                applyPolicies(activity);
                HypicAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                String cls = activity.getClass().getName();
                if (cls.contains("SettingsActivity") && !cls.contains("HypicSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                    scheduleDeclutter(activity);
                }
                if (cls.contains("UserHomeActivity") || cls.contains("MainActivity")
                        || cls.contains("EditActivity") || cls.contains("Export")) {
                    syncFloatingPill(activity);
                    scheduleDeclutter(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                unregisterFlipGuard(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                HypicAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !HypicSettings.isActive(HypicPatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) return false;
        lastBackPressMs = now;
        Toast.makeText(activity,
                HypicSettings.isVietnamese() ? "Bấm Quay lại lần nữa để thoát Hypic" : "Press Back again to exit Hypic",
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof HypicSettingsActivity) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            if (HypicSettings.isActive(HypicPatchFeature.RECENTS_PRIVACY_VEIL) || HypicAppLock.isLocked()) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
            if (HypicSettings.isActive(HypicPatchFeature.KEEP_SCREEN_AWAKE)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if (HypicSettings.isActive(HypicPatchFeature.OLED_BLACK) && isDark) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }
            if (HypicSettings.isActive(HypicPatchFeature.REFRESH_120HZ)) {
                requestHighestRefreshRate(activity, window);
            }
            syncBedtimeDimmer(activity);
            syncFloatingPill(activity);
        } catch (Throwable ignored) {}
    }

    private static void requestHighestRefreshRate(Activity activity, Window window) {
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode best = null;
            for (Display.Mode m : display.getSupportedModes()) {
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) best = m;
            }
            if (best != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.preferredDisplayModeId = best.getModeId();
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    private static void syncBedtimeDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        if (!HypicSettings.isActive(HypicPatchFeature.BEDTIME_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (HypicSettings.getDimmerAlpha() * 255) / 100;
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

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_PILL);
        if (!HypicSettings.isFloatingPillEnabled() || !HypicSettings.isApplied(HypicPatchFeature.SETTINGS_HUB)) {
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
        bg.setColor(0xFFFF2D87);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> HypicSettingsDialog.show(activity));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(88 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!HypicSettings.isApplied(HypicPatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = HypicSettings.isVietnamese();
            int active = 0;
            for (HypicPatchFeature f : HypicPatchFeature.values()) {
                if (HypicSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "Hypic X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, HypicSettings.isSafeMode()),
                            "X0R",
                            0xFFFF2D87,
                            0xFF8B5CF6,
                            HypicSettings.isSafeMode(),
                            () -> HypicSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static boolean maybeAutoCloseSubscribePage(Activity activity) {
        if (activity == null || activity instanceof HypicSettingsActivity) return false;
        if (!HypicHooks.shouldHideUpgradePromotions()) return false;
        String cls = activity.getClass().getName();
        for (String marker : SUBSCRIBE_ACTIVITY_MARKERS) {
            if (cls.contains(marker)) {
                if (!activity.isFinishing()) {
                    activity.finish();
                }
                return true;
            }
        }
        return false;
    }

    private static void scheduleDeclutter(final Activity activity) {
        boolean bannerOn = HypicSettings.isActive(HypicPatchFeature.BANNER_AD_SWITCH_BLOCKER);
        boolean promoOn = HypicHooks.shouldHideUpgradePromotions();
        if ((!bannerOn && !promoOn) || activity == null || activity.getWindow() == null) return;
        if (activity instanceof HypicSettingsActivity) return;
        final View decor = activity.getWindow().getDecorView();
        decor.post(() -> scanAndHideCards(decor, promoOn));
        decor.postDelayed(() -> scanAndHideCards(decor, promoOn), 350L);
        decor.postDelayed(() -> scanAndHideCards(decor, promoOn), 950L);
    }

    private static void scanAndHideCards(View v, boolean promoOn) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        Object tag = v.getTag();
        if (TAG_PILL.equals(tag) || TAG_DIMMER.equals(tag) || TAG_PANIC.equals(tag)) return;
        if (promoOn && isUpgradeResourceView(v)) {
            v.setVisibility(View.GONE);
            return;
        }
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && shouldFilterText(cs.toString())) {
                View target = v.getParent() instanceof View ? (View) v.getParent() : v;
                target.setVisibility(View.GONE);
                return;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) scanAndHideCards(vg.getChildAt(i), promoOn);
        }
    }

    private static boolean isUpgradeResourceView(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return false;
        try {
            String entry = v.getResources().getResourceEntryName(id);
            return shouldFilterResourceName(entry);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean shouldFilterResourceName(String entryName) {
        if (entryName == null || entryName.isEmpty()) return false;
        String lower = entryName.toLowerCase(Locale.ROOT);
        for (String m : UPGRADE_RESOURCE_MARKERS) {
            if (lower.contains(m)) return true;
        }
        return false;
    }

    public static boolean shouldFilterText(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.toLowerCase(Locale.ROOT).trim();
        if (lower.contains("x0r") || lower.contains("k4z3x0r")) return false;
        for (String m : DECLUTTER_MARKERS) {
            if (lower.equals(m) || lower.contains(m)) return true;
        }
        return false;
    }

    private static void registerFlipGuard(final Activity activity) {
        if (!HypicSettings.isActive(HypicPatchFeature.FLIP_TO_HIDE_PANIC)) return;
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
                        if (now - faceDownSinceMs >= 250L) showPanicVeil(activity);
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

    private static void installShortcut(Context ctx) {
        if (Build.VERSION.SDK_INT < 25) return;
        try {
            ShortcutManager sm = ctx.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(SETTINGS_URI));
            i.setPackage(ctx.getPackageName());
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ShortcutInfo info = new ShortcutInfo.Builder(ctx, SHORTCUT_ID)
                    .setShortLabel("Hypic X0R")
                    .setLongLabel(HypicSettings.isVietnamese() ? "Cài đặt Hypic X0R" : "Hypic X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }
}
