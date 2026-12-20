/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.app.AlertDialog;
import android.widget.EditText;
import android.app.Notification;
import android.graphics.Color;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;
import android.view.WindowManager.LayoutParams;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraI18n;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class LocketWindowPreferencesTest {
    private ActivityController<Activity> controller;
    private Activity activity;
    private Window window;

    @Before public void setUp() {
        LocketSettings.resetAllForTests();
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
        window = activity.getWindow();
    }

    @After public void tearDown() {
        controller.pause().stop().destroy();
        LocketSettings.resetAllForTests();
    }

    private void enable(LocketPatchFeature feature) {
        LocketSettings.markApplied(feature.id);
        LocketSettings.setEnabled(feature, true);
    }

    @Test public void settingsKeepQuickActionsWithoutInlineCredits() {
        String previous = AuroraConfig.getLanguageMode(activity);
        try {
            for (String lang : new String[]{"vi", "en"}) {
                AuroraConfig.setLanguageMode(activity, lang);
                LocketSettings.init(activity);
                LocketSettingsDialog.show(activity);
                Dialog dialog = ShadowDialog.getLatestDialog();
                try {
                    StringBuilder labels = new StringBuilder();
                    collectLabels(dialog.getWindow().getDecorView(), labels);
                    String text = labels.toString();
                    assertTrue(text.contains("vi".equals(lang) ? "Tạm dừng mọi bản vá" : "Pause all patches"));
                    assertFalse(text.contains("Giấy phép và ghi công"));
                    assertFalse(text.contains("Licenses and credits"));
                    assertFalse(text.contains("Copyright (C)"));
                    assertFalse(text.contains("https://www.gnu.org/licenses/"));
                } finally {
                    dialog.dismiss();
                }
            }
        } finally {
            AuroraConfig.setLanguageMode(activity, previous);
            AuroraI18n.syncActiveLanguageMode(previous);
        }
    }

    private static void collectLabels(View view, StringBuilder labels) {
        if (view instanceof TextView) labels.append(((TextView) view).getText()).append('\n');
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectLabels(group.getChildAt(i), labels);
        }
    }

    @Test public void notificationPrivacyNeverDowngradesSecretContent() {
        Notification notification = new Notification();
        notification.visibility = Notification.VISIBILITY_PUBLIC;
        assertEquals(Notification.VISIBILITY_PUBLIC, LocketHooks.filterNotification(notification).visibility);
        enable(LocketPatchFeature.RECENTS_PUSH);
        assertEquals(Notification.VISIBILITY_PRIVATE, LocketHooks.filterNotification(notification).visibility);
        notification.visibility = Notification.VISIBILITY_SECRET;
        assertEquals(Notification.VISIBILITY_SECRET, LocketHooks.filterNotification(notification).visibility);
    }

    @Test public void fullscreenDialogHasIndependentWindowState() {
        Dialog dialog = new Dialog(activity);
        Window overlay = dialog.getWindow();
        int flags = LayoutParams.FLAG_SECURE | LayoutParams.FLAG_KEEP_SCREEN_ON;
        window.addFlags(LayoutParams.FLAG_SECURE);
        overlay.clearFlags(flags);
        enable(LocketPatchFeature.RECENTS_PUSH);
        enable(LocketPatchFeature.REFRESH_AWAKE);
        LocketRuntime.applyWindowPreferences(activity);
        LocketRuntime.applyWindowPreferences(activity, overlay);
        assertEquals(flags, overlay.getAttributes().flags & flags);
        LocketSettings.setMasterPaused(true);
        LocketRuntime.applyWindowPreferences(activity, overlay);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(0, overlay.getAttributes().flags & flags);
        assertEquals(LayoutParams.FLAG_SECURE, window.getAttributes().flags & flags);
    }

    @Test public void untouchedWindowRetainsHostFlags() {
        int flags = LayoutParams.FLAG_KEEP_SCREEN_ON | LayoutParams.FLAG_SECURE;
        window.addFlags(flags);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(flags, window.getAttributes().flags & flags);
        enable(LocketPatchFeature.RECENTS_PUSH);
        enable(LocketPatchFeature.REFRESH_AWAKE);
        LocketRuntime.applyWindowPreferences(activity);
        LocketSettings.setMasterPaused(true);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(flags, window.getAttributes().flags & flags);
    }

    @Test public void pauseRestoresOnlyValuesSetByExtension() {
        int flags = LayoutParams.FLAG_KEEP_SCREEN_ON | LayoutParams.FLAG_SECURE;
        window.clearFlags(flags);
        window.setStatusBarColor(Color.BLUE);
        window.setNavigationBarColor(Color.RED);
        int mode = window.getAttributes().preferredDisplayModeId;
        enable(LocketPatchFeature.RECENTS_PUSH);
        enable(LocketPatchFeature.REFRESH_AWAKE);
        enable(LocketPatchFeature.AMOLED_THEME);
        LocketRuntime.applyWindowPreferences(activity);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(flags, window.getAttributes().flags & flags);
        assertEquals(Color.BLACK, window.getStatusBarColor());
        assertEquals(Color.BLACK, window.getNavigationBarColor());
        window.setNavigationBarColor(Color.GREEN);
        LocketSettings.setMasterPaused(true);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(0, window.getAttributes().flags & flags);
        assertEquals(mode, window.getAttributes().preferredDisplayModeId);
        assertEquals(Color.BLUE, window.getStatusBarColor());
        assertEquals(Color.GREEN, window.getNavigationBarColor());
        LocketSettings.setMasterPaused(false);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(flags, window.getAttributes().flags & flags);
        LocketSettings.setEnabled(LocketPatchFeature.RECENTS_PUSH, false);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(LayoutParams.FLAG_KEEP_SCREEN_ON, window.getAttributes().flags & flags);
    }

    @Test public void fontScaleTracksToggleAndRestoresOriginal() {
        float before = activity.getResources().getConfiguration().fontScale;
        enable(LocketPatchFeature.CUSTOM_FONT);
        int target = before > 1.05f ? 90 : 115;
        LocketSettings.setFontScalePct(target);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(target / 100f, activity.getResources().getConfiguration().fontScale, 0.001f);
        LocketSettings.setEnabled(LocketPatchFeature.CUSTOM_FONT, false);
        LocketRuntime.applyWindowPreferences(activity);
        assertEquals(before, activity.getResources().getConfiguration().fontScale, 0.001f);
    }

    @Config(sdk = {33, 35, 36})
    @Test public void lockedHubChecksEveryEntryBeforeRenderingAndPreservesDismissAction() {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.APP_LOCK);
        LocketSettings.setLockPin("3724");
        LocketSettings.markApplied(LocketPatchFeature.AURORA_HUB.id);
        LocketSettings.setFloatingPillEnabled(true);
        LocketRuntime.syncFloatingPill(activity);
        View pill = window.getDecorView().findViewWithTag("kazexor_locket_x0r_pill");
        int[] dismissed = {0};
        try {
            for (int entry = 0; entry < 2; entry++) {
                LocketAppLock.onBackground();
                if (entry == 0) assertTrue(pill.performClick());
                else LocketSettingsDialog.show(activity, () -> dismissed[0]++);
                Dialog first = ShadowDialog.getLatestDialog();
                assertTrue(first instanceof AlertDialog);
                assertTrue((first.getWindow().getAttributes().flags & LayoutParams.FLAG_SECURE) != 0);
                assertTrue(first.getWindow().getDecorView().findViewWithTag("locket_feature_list") == null);
                LocketSettingsDialog.show(activity);
                assertTrue(first == ShadowDialog.getLatestDialog());
                findInput(first.getWindow().getDecorView()).setText("3724");
                ((AlertDialog) first).getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                idleMain();
                Dialog hub = ShadowDialog.getLatestDialog();
                assertTrue(hub != first && hub.isShowing());
                assertTrue(hub.getWindow().getDecorView().findViewWithTag("locket_feature_list") != null);
                hub.dismiss();
                idleMain();
                assertEquals(entry, dismissed[0]);
            }
        } finally {
            LocketAppLock.onBackground();
        }
    }

    @Test public void shortcutRequiresPinAndDoesNotStackPromptsOnResume() {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.APP_LOCK);
        LocketSettings.setLockPin("3724");
        LocketAppLock.onBackground();
        ActivityController<LocketSettingsActivity> shortcut =
                Robolectric.buildActivity(LocketSettingsActivity.class).setup();
        try {
            Dialog prompt = ShadowDialog.getLatestDialog();
            assertTrue(prompt instanceof android.app.AlertDialog);
            shortcut.pause().resume();
            assertTrue(prompt == ShadowDialog.getLatestDialog());
            android.app.AlertDialog lock = (android.app.AlertDialog) prompt;
            android.widget.EditText input = findInput(lock.getWindow().getDecorView());
            input.setText("3724");
            lock.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            Dialog hub = ShadowDialog.getLatestDialog();
            assertTrue(hub != prompt && hub.isShowing());
            shortcut.pause();
            LocketAppLock.onBackground();
            shortcut.resume();
            assertTrue(ShadowDialog.getLatestDialog() instanceof android.app.AlertDialog);
        } finally {
            shortcut.pause().stop().destroy();
            LocketAppLock.onBackground();
        }
    }

    private static android.widget.EditText findInput(View view) {
        if (view instanceof android.widget.EditText) return (android.widget.EditText) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                android.widget.EditText field = findInput(group.getChildAt(i));
                if (field != null) return field;
            }
        }
        return null;
    }

    @Config(sdk = {33, 35, 36})
    @Test public void earlyEditsSurviveInitializationWithoutReplacingStoredDefaults() throws Exception {
        android.content.SharedPreferences store = activity.getSharedPreferences(
                "kazexor_locket_native_prefs", Activity.MODE_PRIVATE);
        store.edit().putInt("lk_kx_font_scale_pct", 112).commit();
        java.lang.reflect.Field field = LocketSettings.class.getDeclaredField("prefs");
        field.setAccessible(true);
        field.set(null, null);
        assertEquals(100, LocketSettings.getFontScalePct());
        enable(LocketPatchFeature.HQ_MEDIA);
        LocketSettings.setJpegQualityPct(96);
        LocketSettings.setQuickReactions("💚,🍀");
        LocketSettings.init(activity);
        assertTrue(store.getBoolean("feat_" + LocketPatchFeature.HQ_MEDIA.id, false));
        assertEquals(96, store.getInt("lk_kx_jpeg_quality_pct", 0));
        assertEquals("💚,🍀", store.getString("lk_kx_quick_reactions", ""));
        assertEquals(112, LocketSettings.getFontScalePct());
        store.edit().putInt("lk_kx_jpeg_quality_pct", 97).apply();
        LocketSettings.init(activity);
        assertEquals(97, LocketSettings.getJpegQualityPct());
    }

    @Config(sdk = {33, 35, 36})
    @Test public void lateReadCannotUndoNewerToggleOrTuning() throws Exception {
        LocketSettings.init(activity);
        LocketSettings.markApplied(LocketPatchFeature.HQ_MEDIA.id);
        android.content.SharedPreferences store = LocketSettings.getPrefs();
        java.lang.reflect.Field field = LocketSettings.class.getDeclaredField("prefs");
        field.setAccessible(true);
        java.util.Set<String> pending = new java.util.HashSet<>(java.util.Arrays.asList(
                "feat_" + LocketPatchFeature.HQ_MEDIA.id, "lk_kx_jpeg_quality_pct", "lk_kx_quick_reactions"));
        Object delayed = java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{android.content.SharedPreferences.class}, (proxy, method, args) -> {
                    Object snapshot = method.invoke(store, args);
                    // Force a user edit between reading the old value and returning it to the caller.
                    if (args != null && args.length == 2 && pending.remove(args[0])) {
                        switch (method.getName()) {
                            case "getBoolean": LocketSettings.setEnabled(LocketPatchFeature.HQ_MEDIA, true); break;
                            case "getInt": LocketSettings.setJpegQualityPct(97); break;
                            case "getString": LocketSettings.setQuickReactions("🔥,🌈"); break;
                        }
                    }
                    return snapshot;
                });
        try {
            field.set(null, delayed);
            LocketSettings.isEnabled(LocketPatchFeature.HQ_MEDIA);
            LocketSettings.getJpegQualityPct();
            LocketSettings.getQuickReactions();
            assertTrue(pending.isEmpty());
        } finally {
            field.set(null, store);
        }
        assertTrue(store.getBoolean("feat_" + LocketPatchFeature.HQ_MEDIA.id, false));
        assertEquals(97, store.getInt("lk_kx_jpeg_quality_pct", 0));
        assertEquals("🔥,🌈", store.getString("lk_kx_quick_reactions", ""));
        assertTrue(LocketSettings.isActive(LocketPatchFeature.HQ_MEDIA));
        assertEquals(97, LocketHooks.resolveJpegQuality(83));
        assertEquals("🔥,🌈", LocketSettings.getQuickReactions());
    }

    @Config(sdk = {33, 35, 36})
    @Test public void nativePreferenceChangesReachRuntimeWithoutRestart() {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.HQ_MEDIA);
        LocketSettings.setJpegQualityPct(91);
        LocketSettings.setQuickReactions("💚,🍀");
        assertEquals(91, LocketHooks.resolveJpegQuality(83));
        LocketSettings.getPrefs().edit().putInt("lk_kx_jpeg_quality_pct", 98)
                .putString("lk_kx_quick_reactions", "🌈,🔥")
                .putBoolean("lk_kx_master_pause", true).apply();
        assertEquals(83, LocketHooks.resolveJpegQuality(83));
        assertEquals("🌈,🔥", LocketSettings.getQuickReactions());
        LocketSettings.getPrefs().edit().remove("lk_kx_master_pause").apply();
        assertEquals(98, LocketHooks.resolveJpegQuality(83));
        LocketSettings.getPrefs().edit().clear().apply();
        assertFalse(LocketSettings.isEnabled(LocketPatchFeature.HQ_MEDIA));
        assertEquals(92, LocketSettings.getJpegQualityPct());
    }

    @Config(sdk = {33, 35, 36})
    @Test public void pausedFeatureListDistinguishesSavedSwitchesFromRunningFeatures() {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.HQ_MEDIA);
        LocketSettings.markApplied(LocketPatchFeature.GRID_HORIZON.id);
        LocketSettings.setMasterPaused(true);
        LocketSettingsDialog.show(activity);
        Dialog dialog = ShadowDialog.getLatestDialog();
        try {
            View list = dialog.getWindow().getDecorView().findViewWithTag("locket_feature_list");
            StringBuilder labels = new StringBuilder();
            collectLabels(list, labels);
            String text = labels.toString();
            assertTrue(text, text.contains("PAUSED") || text.contains("TẠM DỪNG"));
            assertTrue(text, text.contains("OFF") || text.contains("TẮT"));
            assertEquals(0, LocketSettings.activeCount());
            assertTrue(LocketSettings.isEnabled(LocketPatchFeature.HQ_MEDIA));
        } finally {
            dialog.dismiss();
        }
    }

    @Test public void allLiveSwitchesPersistAcrossReloadAndPause() throws Exception {
        LocketSettings.init(activity);
        int count = 0;
        for (LocketPatchFeature f : LocketPatchFeature.values()) {
            LocketSettings.markApplied(f.id);
            if (!LocketSettings.hasLiveControl(f)) continue;
            count++;
            LocketSettings.setEnabled(f, true);
        }
        assertEquals(36, count);
        for (boolean enabled : new boolean[]{true, false}) {
            LocketSettings.init(activity);
            LocketSettings.setMasterPaused(true);
            assertEquals(0, LocketSettings.activeCount());
            LocketSettings.setMasterPaused(false);
            assertEquals(enabled ? count : 0, LocketSettings.activeCount());
            for (LocketPatchFeature f : LocketPatchFeature.values()) {
                if (!LocketSettings.hasLiveControl(f)) continue;
                assertEquals(enabled, LocketSettings.getPrefs().getBoolean("feat_" + f.id, !enabled));
                assertEquals(enabled, LocketSettings.isEnabled(f));
                LocketSettings.setEnabled(f, false);
            }
        }
    }

    @Test public void invalidTuningDoesNotPartiallySaveOrClose() {
        enable(LocketPatchFeature.HQ_MEDIA);
        enable(LocketPatchFeature.CUSTOM_FONT);
        enable(LocketPatchFeature.REFRESH_AWAKE);
        enable(LocketPatchFeature.FRIEND_DND);
        int[] saves = {0};
        LocketStudioSheets.showProTuningDialog(activity, () -> saves[0]++);
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
        try {
            ViewGroup fields = (ViewGroup) findInput(dialog.getWindow().getDecorView()).getParent();
            String[] good = {"98", "115", "90", "21 - 5"};
            String[] bad = {"74", "", "75", "25-7"};
            for (int i = 0; i <= good.length; i++) {
                for (int j = 0; j < good.length; j++) {
                    ((EditText) fields.getChildAt(2 * j + 1)).setText(j == i ? bad[j] : good[j]);
                }
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                idleMain();
                if (i == good.length) break;
                assertTrue(dialog.isShowing());
                assertTrue(((EditText) fields.getChildAt(2 * i + 1)).getError() != null);
                assertEquals(0, saves[0]);
                assertEquals(92, LocketSettings.getJpegQualityPct());
                assertEquals(100, LocketSettings.getFontScalePct());
                assertEquals(120, LocketSettings.getPreferredRefreshHz());
                assertEquals(23, LocketSettings.getDndStartHour());
            }
            assertFalse(dialog.isShowing());
            assertEquals(1, saves[0]);
            assertEquals(98, LocketSettings.getJpegQualityPct());
            assertEquals(115, LocketSettings.getFontScalePct());
            assertEquals(90, LocketSettings.getPreferredRefreshHz());
            assertEquals(21, LocketSettings.getDndStartHour());
            assertEquals(5, LocketSettings.getDndEndHour());
        } finally {
            dialog.dismiss();
        }
    }

    private static void idleMain() {
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    }

    private boolean hasTimer() {
        return window.getDecorView().findViewWithTag("kazexor_locket_timer_hud") != null;
    }

    @Test public void holdingEitherVolumeKeyDoesNotRestartTheCountdown() {
        enable(LocketPatchFeature.VOLUME_TIMER);
        var clock = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper());
        for (int code : new int[]{KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN}) {
            assertTrue(LocketHooks.onDispatchKeyEvent(activity, new KeyEvent(KeyEvent.ACTION_DOWN, code)));
            clock.idleFor(1, java.util.concurrent.TimeUnit.SECONDS);
            assertTrue(LocketHooks.onDispatchKeyEvent(activity, new KeyEvent(0, 1000, KeyEvent.ACTION_DOWN, code, 1)));
            TextView timer = window.getDecorView().findViewWithTag("kazexor_locket_timer_hud");
            assertEquals("2", timer.getText().toString());
            clock.idleFor(2, java.util.concurrent.TimeUnit.SECONDS);
            assertFalse(hasTimer());
            assertTrue(LocketHooks.onDispatchKeyEvent(activity, new KeyEvent(0, 3200, KeyEvent.ACTION_DOWN, code, 2)));
            assertFalse(hasTimer());
            assertTrue(LocketHooks.onDispatchKeyEvent(activity, new KeyEvent(KeyEvent.ACTION_UP, code)));
        }
    }

    @Test public void lateUiFrameSkipsExpiredSecondsInsteadOfExtendingTimer() {
        enable(LocketPatchFeature.VOLUME_TIMER);
        LocketViewfinderOverlay.triggerSelfTimerCountdown(activity, 3);
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(2200));
        idleMain();
        TextView timer = window.getDecorView().findViewWithTag("kazexor_locket_timer_hud");
        assertEquals("1", timer.getText().toString());
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(850));
        idleMain();
        assertFalse(hasTimer());
    }

    @Test public void timerLeavesUnrelatedKeysAndInactiveVolumeEventsAlone() {
        KeyEvent volume = new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_VOLUME_UP);
        assertFalse(LocketHooks.onDispatchKeyEvent(activity, volume));
        enable(LocketPatchFeature.VOLUME_TIMER);
        assertFalse(LocketHooks.onDispatchKeyEvent(activity, new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_A)));
        assertFalse(LocketHooks.onDispatchKeyEvent(activity, new KeyEvent(KeyEvent.ACTION_MULTIPLE, KeyEvent.KEYCODE_VOLUME_DOWN)));
        assertFalse(hasTimer());
        LocketSettings.setMasterPaused(true);
        assertFalse(LocketHooks.onDispatchKeyEvent(activity, volume));
        assertFalse(LocketHooks.onDispatchKeyEvent(activity, new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_VOLUME_UP)));
        assertFalse(hasTimer());
    }

    @Test public void pausingPatchesCancelsRunningAndQueuedCountdowns() {
        enable(LocketPatchFeature.VOLUME_TIMER);
        for (boolean queued : new boolean[]{false, true}) {
            LocketSettings.setMasterPaused(false);
            LocketViewfinderOverlay.triggerSelfTimerCountdown(activity, 3);
            if (!queued) {
                idleMain();
                assertTrue(hasTimer());
            }
            LocketSettings.setMasterPaused(true);
            LocketViewfinderOverlay.syncForActivity(activity);
            idleMain();
            assertFalse(hasTimer());
        }
    }

    @Test public void backgroundRemovesGridAndTimerUntilNextResume() {
        LocketRuntime.install(activity);
        enable(LocketPatchFeature.GRID_HORIZON);
        enable(LocketPatchFeature.VOLUME_TIMER);
        View root = window.getDecorView();
        LocketViewfinderOverlay.syncForActivity(activity);
        LocketViewfinderOverlay.triggerSelfTimerCountdown(activity, 3);
        idleMain();
        assertTrue(root.findViewWithTag("kazexor_locket_vf_overlay") != null);
        assertTrue(hasTimer());
        controller.pause();
        try {
            assertTrue(root.findViewWithTag("kazexor_locket_vf_overlay") == null);
            assertFalse(hasTimer());
        } finally {
            controller.resume();
        }
        assertTrue(root.findViewWithTag("kazexor_locket_vf_overlay") != null);
        assertFalse(hasTimer());
    }

    @Test public void floatingPillSupportsAccessibleClicksAndStaysInsideTheWindow() {
        LocketSettings.markApplied(LocketPatchFeature.AURORA_HUB.id);
        LocketSettings.setFloatingPillEnabled(true);
        LocketRuntime.syncFloatingPill(activity);
        View root = window.getDecorView();
        View pill = root.findViewWithTag("kazexor_locket_x0r_pill");
        root.layout(0, 0, 600, 900);
        pill.layout(500, 400, 580, 440);
        sendTouch(pill, android.view.MotionEvent.ACTION_DOWN, 10, 10);
        sendTouch(pill, android.view.MotionEvent.ACTION_MOVE, -2000, 2000);
        sendTouch(pill, android.view.MotionEvent.ACTION_UP, -2000, 2000);
        assertEquals(0f, pill.getX(), 0.01f);
        assertEquals(860f, pill.getY(), 0.01f);
        assertTrue(pill.performClick());
        Dialog hub = ShadowDialog.getLatestDialog();
        assertTrue(hub.isShowing());
        hub.dismiss();
    }

    private static void sendTouch(View view, int action, float x, float y) {
        android.view.MotionEvent event = android.view.MotionEvent.obtain(0, 0, action, x, y, 0);
        try {
            view.dispatchTouchEvent(event);
        } finally {
            event.recycle();
        }
    }

    @Test public void tuningWithJpegAlonePreservesOtherSettings() {
        enable(LocketPatchFeature.HQ_MEDIA);
        LocketSettings.setPreferredRefreshHz(90);
        LocketSettings.setDndWindow(22, 6);
        LocketStudioSheets.showProTuningDialog(activity, null);
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
        EditText jpeg = findInput(dialog.getWindow().getDecorView());
        assertEquals(2, ((ViewGroup) jpeg.getParent()).getChildCount());
        jpeg.setText("100");
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        idleMain();
        assertFalse(dialog.isShowing());
        assertEquals(100, LocketSettings.getJpegQualityPct());
        assertEquals(90, LocketSettings.getPreferredRefreshHz());
        assertEquals(22, LocketSettings.getDndStartHour());
        assertEquals(6, LocketSettings.getDndEndHour());
    }

    @Test public void privateNotificationDoesNotChangeReusableHostObject() {
        Notification original = new Notification();
        original.visibility = Notification.VISIBILITY_PUBLIC;
        original.publicVersion = new Notification();
        enable(LocketPatchFeature.RECENTS_PUSH);
        Notification filtered = LocketHooks.filterNotification(original);
        assertEquals(Notification.VISIBILITY_PRIVATE, filtered.visibility);
        assertEquals(Notification.VISIBILITY_PUBLIC, original.visibility);
        assertTrue(filtered.publicVersion == null);
        assertTrue(original.publicVersion != null);
        LocketSettings.setMasterPaused(true);
        assertTrue(original == LocketHooks.filterNotification(original));
        LocketSettings.setMasterPaused(false);
        original.visibility = Notification.VISIBILITY_PRIVATE;
        assertTrue(LocketHooks.filterNotification(original).publicVersion == null);
        assertTrue(original.publicVersion != null);
    }

    @Test public void pinEntriesUseSecureWindowsAndForgetInputOnBackground() {
        enable(LocketPatchFeature.APP_LOCK);
        LocketSettings.setLockPin("3724");
        LocketAppLock.onBackground();
        LocketAppLock.onActivityResumed(activity);
        AlertDialog prompt = (AlertDialog) ShadowDialog.getLatestDialog();
        EditText entry = findInput(prompt.getWindow().getDecorView());
        entry.setText("37");
        LocketAppLock.onBackground();
        assertEquals("", entry.getText().toString());
        assertTrue((prompt.getWindow().getAttributes().flags & LayoutParams.FLAG_SECURE) != 0);
        prompt.dismiss();
        LocketAppLock.promptSetPin(activity, () -> {});
        Dialog setPin = ShadowDialog.getLatestDialog();
        assertTrue((setPin.getWindow().getAttributes().flags & LayoutParams.FLAG_SECURE) != 0);
        findInput(setPin.getWindow().getDecorView()).setText("19");
        LocketAppLock.onBackground();
        assertFalse(setPin.isShowing());
        assertEquals("3724", LocketSettings.getLockPin());
        assertTrue(LocketSettings.isActive(LocketPatchFeature.APP_LOCK));
    }

    @Config(sdk = {33, 35, 36})
    @Test public void flagLabRefreshesDisplayChoiceAndRestoresSeparateSwitch() {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.FLAG_LAB);
        enable(LocketPatchFeature.LANDSCAPE_POCKET);
        LocketSettings.UiFlag flag = LocketSettings.UiFlag.ROTATE;
        int[] changes = {0};
        LocketStudioSheets.showFlagLabDialog(activity, () -> changes[0]++);
        AlertDialog flags = (AlertDialog) ShadowDialog.getLatestDialog();
        flags.getListView().performItemClick(null, flag.ordinal(), flag.ordinal());
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        AlertDialog choice = (AlertDialog) ShadowDialog.getLatestDialog();
        assertEquals(0, choice.getListView().getCheckedItemPosition());
        choice.getListView().performItemClick(null, 2, 2);
        assertEquals(1, changes[0]);
        assertEquals("false", LocketHooks.resolveUiFlag(flag.key, "true"));
        LocketSettingsDialog.show(activity);
        Dialog hub = ShadowDialog.getLatestDialog();
        try {
            View list = hub.getWindow().getDecorView().findViewWithTag("locket_feature_list");
            StringBuilder labels = new StringBuilder();
            collectLabels(list, labels);
            assertTrue(labels.toString(), labels.toString().contains("Flag Lab controls")
                    || labels.toString().contains("Flag Lab đang điều khiển"));
            LocketStudioSheets.showFlagChoice(activity, flag, () -> changes[0]++);
            AlertDialog restore = (AlertDialog) ShadowDialog.getLatestDialog();
            assertEquals(2, restore.getListView().getCheckedItemPosition());
            restore.getListView().performItemClick(null, 0, 0);
            assertEquals(2, changes[0]);
            assertTrue(LocketSettings.isEnabled(LocketPatchFeature.LANDSCAPE_POCKET));
            assertEquals("true", LocketHooks.resolveUiFlag(flag.key, "false"));
        } finally {
            hub.dismiss();
        }
    }

    @Test public void studioDialogsRespectScreenPrivacyAndPause() {
        enable(LocketPatchFeature.RECENTS_PUSH);
        enable(LocketPatchFeature.HQ_MEDIA);
        enable(LocketPatchFeature.FLAG_LAB);
        enable(LocketPatchFeature.CAPTION_PACKS);
        enable(LocketPatchFeature.QUICK_REACTIONS);
        LocketStudioSheets.showCaptionPacksDialog(activity);
        Dialog captions = ShadowDialog.getLatestDialog();
        assertTrue((captions.getWindow().getAttributes().flags & LayoutParams.FLAG_SECURE) != 0);
        captions.dismiss();
        for (boolean paused : new boolean[]{false, true}) {
            LocketSettings.setMasterPaused(paused);
            for (Runnable show : new Runnable[]{
                    () -> LocketStudioSheets.showProTuningDialog(activity, null),
                    () -> LocketStudioSheets.editReactions(activity, () -> {}),
                    () -> LocketStudioSheets.showImportProfileDialog(activity, null),
                    () -> LocketStudioSheets.showFlagLabDialog(activity)}) {
                show.run();
                Dialog dialog = ShadowDialog.getLatestDialog();
                assertTrue(dialog.isShowing());
                assertEquals(!paused, (dialog.getWindow().getAttributes().flags & LayoutParams.FLAG_SECURE) != 0);
                dialog.dismiss();
            }
        }
    }

    @Test public void invalidProfileCanBeCorrectedBeforeApplying() {
        enable(LocketPatchFeature.AURORA_HUB);
        int[] imports = {0};
        LocketStudioSheets.showImportProfileDialog(activity, () -> imports[0]++);
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
        EditText input = findInput(dialog.getWindow().getDecorView());
        for (String raw : new String[]{"{}", "{'other':true}", "{'features':{'missing':true}}",
                "{'floating_pill':true} trailing", "{'floating_pill':true,'refresh_hz':15}"}) {
            input.setText(raw);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertTrue(dialog.isShowing());
            assertTrue(input.getError() != null);
            assertEquals(raw, input.getText().toString());
            assertFalse(LocketSettings.isFloatingPillEnabled());
            assertEquals(0, imports[0]);
        }
        input.setText("{'floating_pill':true}");
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        assertFalse(dialog.isShowing());
        assertTrue(LocketSettings.isFloatingPillEnabled());
        assertEquals(1, imports[0]);
    }

    @Test public void profileWithOnlyUnavailableOptionsStaysOpenWithoutChangingSettings() {
        enable(LocketPatchFeature.AURORA_HUB);
        LocketSettings.init(activity);
        int[] imports = {0};
        LocketStudioSheets.showImportProfileDialog(activity, () -> imports[0]++);
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
        try {
            EditText input = findInput(dialog.getWindow().getDecorView());
            var before = LocketSettings.getPrefs().getAll();
            for (String raw : new String[]{"{'jpeg_quality_pct':99}", "{'refresh_hz':60}",
                    "{'font_scale_pct':130}", "{'widget_interval_min':90}",
                    "{'zoom_stops':'1,2'}", "{'film_preset':'warm'}", "{'accent_hex':'#112233'}"}) {
                input.setText(raw);
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
                assertTrue(raw, dialog.isShowing());
                assertTrue(input.getError() != null);
                assertEquals(0, imports[0]);
                assertEquals(before, LocketSettings.getPrefs().getAll());
            }
        } finally {
            dialog.dismiss();
        }
    }

    @Test public void mixedProfilePreservesSettingsOfOmittedPatches() throws Exception {
        enable(LocketPatchFeature.HQ_MEDIA);
        LocketSettings.setPreferredRefreshHz(90);
        LocketSettings.setFontScalePct(105);
        LocketSettings.setWidgetIntervalMinutes(45);
        assertTrue(LocketSettings.importProfileJson("{'jpeg_quality_pct':97,'refresh_hz':60,"
                + "'font_scale_pct':120,'widget_interval_min':80,'film_preset':'warm','zoom_stops':'1,2'}"));
        assertEquals(97, LocketSettings.getJpegQualityPct());
        assertEquals(90, LocketSettings.getPreferredRefreshHz());
        assertEquals(105, LocketSettings.getFontScalePct());
        assertEquals(45, LocketSettings.getWidgetIntervalMinutes());
        assertEquals("classic", LocketSettings.getFilmPreset());
        assertEquals("0.5,1.0,2.0,3.0,5.0", LocketSettings.getZoomStops());
        var exported = new org.json.JSONObject(LocketSettings.exportProfileJson());
        assertEquals(97, exported.getInt("jpeg_quality_pct"));
        for (String key : new String[]{"refresh_hz", "font_scale_pct", "widget_interval_min", "film_preset", "zoom_stops"}) {
            assertFalse(key, exported.has(key));
        }
    }

    @Test public void reactionOnlyProfileRequiresTheSelectedPatch() {
        String raw = "{'quick_reactions':'🌈,🥳'}";
        assertFalse(LocketSettings.importProfileJson(raw));
        enable(LocketPatchFeature.QUICK_REACTIONS);
        assertTrue(LocketSettings.importProfileJson(raw));
        assertEquals("🌈,🥳", LocketSettings.getQuickReactions());
        assertFalse(LocketSettings.importProfileJson("{'quick_reactions':'🌈,'}"));
        assertEquals("🌈,🥳", LocketSettings.getQuickReactions());
    }

    @Test public void mediaToolsKeepPrivacyWithoutCameraOverlays() {
        LocketRuntime.install(activity);
        enable(LocketPatchFeature.GRID_HORIZON);
        enable(LocketPatchFeature.VOLUME_TIMER);
        enable(LocketPatchFeature.GALLERY_IMPORT);
        enable(LocketPatchFeature.CLEAN_SAVE);
        enable(LocketPatchFeature.RECENTS_PUSH);
        LocketSettings.markApplied(LocketPatchFeature.AURORA_HUB.id);
        LocketSettings.setFloatingPillEnabled(true);
        verifyToolWindow(Robolectric.buildActivity(LocketStudioActivity.class).setup());
        verifyToolWindow(Robolectric.buildActivity(LocketArchiveActivity.class).setup());
    }

    private void verifyToolWindow(ActivityController<? extends Activity> tool) {
        try {
            Activity screen = tool.get();
            assertFalse(screen.isFinishing());
            View root = screen.getWindow().getDecorView();
            LocketViewfinderOverlay.triggerSelfTimerCountdown(screen, 3);
            assertTrue((screen.getWindow().getAttributes().flags & LayoutParams.FLAG_SECURE) != 0);
            assertTrue(root.findViewWithTag("kazexor_locket_vf_overlay") == null);
            assertTrue(root.findViewWithTag("kazexor_locket_timer_hud") == null);
            assertTrue(root.findViewWithTag("kazexor_locket_x0r_pill") == null);
        } finally {
            tool.pause().stop().destroy();
        }
    }

    @Test @Config(sdk = {33, 35, 36})
    public void settingsEntryFollowsLastLayoutInBurst() {
        LocketRuntime.install(activity);
        LocketSettings.markApplied(LocketPatchFeature.AURORA_HUB.id);
        TextView header = new TextView(activity);
        header.setText("Camera");
        activity.setContentView(header);
        controller.pause().resume();
        View root = window.getDecorView();
        String tag = app.zaxor.aurora.AuroraExclusiveSettingsEntry.ENTRY_TAG;
        root.getViewTreeObserver().dispatchOnGlobalLayout();
        idleMain();
        assertTrue(root.findViewWithTag(tag) == null);
        header.setText("Settings");
        root.getViewTreeObserver().dispatchOnGlobalLayout();
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
                .idleFor(400, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertTrue("missing entry", root.findViewWithTag(tag) != null);
        root.getViewTreeObserver().dispatchOnGlobalLayout();
        idleMain();
        header.setText("Camera");
        root.getViewTreeObserver().dispatchOnGlobalLayout();
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
                .idleFor(400, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertTrue("stale entry", root.findViewWithTag(tag) == null);
    }

    @Test public void settingsEntryIgnoresPendingLayoutWhilePaused() {
        LocketRuntime.install(activity);
        LocketSettings.markApplied(LocketPatchFeature.AURORA_HUB.id);
        TextView header = new TextView(activity);
        activity.setContentView(header);
        controller.pause().resume();
        View root = window.getDecorView();
        String tag = app.zaxor.aurora.AuroraExclusiveSettingsEntry.ENTRY_TAG;
        header.setText("Settings");
        root.getViewTreeObserver().dispatchOnGlobalLayout();
        controller.pause();
        try {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
                    .idleFor(500, java.util.concurrent.TimeUnit.MILLISECONDS);
            assertTrue(root.findViewWithTag(tag) == null);
        } finally {
            controller.resume();
        }
        assertTrue(root.findViewWithTag(tag) != null);
    }

    @Test public void profileEntryBelongsToOneDialogAndRequiresHub() {
        android.widget.FrameLayout host = new android.widget.FrameLayout(activity);
        LocketProfileEntry.add(activity, host);
        assertEquals(0, host.getChildCount());
        LocketSettings.markApplied(LocketPatchFeature.AURORA_HUB.id);
        LocketProfileEntry.add(activity, host);
        LocketProfileEntry.add(activity, host);
        assertEquals(1, host.getChildCount());
        assertEquals("Locket X0R", host.getChildAt(0).getContentDescription());
        assertFalse(LocketSettings.isFloatingPillEnabled());
    }

    private static android.widget.ScrollView layoutHub(Dialog dialog) {
        View decor = dialog.getWindow().getDecorView();
        View view = findInput(decor);
        while (!(view instanceof android.widget.ScrollView)) view = (View) view.getParent();
        view.measure(View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, 720, 640);
        return (android.widget.ScrollView) view;
    }

    @Test public void filteredWidgetSwitchStaysInViewAfterRebuild() {
        LocketSettings.init(activity);
        LocketSettings.markApplied(LocketPatchFeature.WIDGET_PRIVACY.id);
        LocketSettings.markApplied(LocketPatchFeature.WIDGET_BATTERY.id);
        LocketSettingsDialog.show(activity);
        Dialog dialog = ShadowDialog.getLatestDialog();
        try {
            findInput(dialog.getWindow().getDecorView()).setText("widget");
            android.widget.ScrollView scroll = layoutHub(dialog);
            scroll.scrollTo(0, scroll.getChildAt(0).getHeight());
            assertTrue(scroll.getScrollY() > 0);
            ViewGroup root = (ViewGroup) scroll.getChildAt(0);
            ViewGroup list = (ViewGroup) root.getChildAt(root.getChildCount() - 1);
            View row = list.getChildAt(list.getChildCount() - 1);
            int before = list.getTop() + row.getTop() - scroll.getScrollY();
            assertTrue(before >= 0 && before < scroll.getHeight());
            assertTrue(row.performClick());
            assertTrue(LocketSettings.isActive(LocketPatchFeature.WIDGET_PRIVACY));
            scroll = layoutHub(dialog);
            assertEquals("widget", findInput(scroll).getText().toString());
            root = (ViewGroup) scroll.getChildAt(0);
            list = (ViewGroup) root.getChildAt(root.getChildCount() - 1);
            row = list.getChildAt(list.getChildCount() - 1);
            assertEquals(before, list.getTop() + row.getTop() - scroll.getScrollY());
        } finally {
            dialog.dismiss();
        }
    }

    @Test public void hidingPhotosReplacesExistingWidgetsOnEnableAndResume() {
        LocketSettings.init(activity);
        android.appwidget.AppWidgetManager manager = android.appwidget.AppWidgetManager.getInstance(activity.getApplicationContext());
        org.robolectric.shadows.ShadowAppWidgetManager shadow = org.robolectric.Shadows.shadowOf(manager);
        android.widget.RemoteViews photo = new android.widget.RemoteViews("android", android.R.layout.simple_list_item_1);
        photo.setTextViewText(android.R.id.text1, "Photo");
        for (int id : new int[]{41, 42, 43}) {
            android.appwidget.AppWidgetProviderInfo info = new android.appwidget.AppWidgetProviderInfo();
            info.provider = new android.content.ComponentName(activity.getPackageName(),
                    id == 43 ? "unrelated.Widget" : "com.locket.Locket.Widget");
            shadow.addBoundWidget(id, info);
            manager.updateAppWidget(id, photo);
        }
        LocketPatchFeature privacy = LocketPatchFeature.WIDGET_PRIVACY;
        LocketSettings.setEnabled(privacy, true);
        assertEquals("Photo", ((TextView) shadow.getViewFor(41)).getText());
        LocketSettings.setEnabled(privacy, false);
        enable(privacy);
        assertEquals("Locket", ((TextView) shadow.getViewFor(41)).getText());
        assertEquals("Locket", ((TextView) shadow.getViewFor(42)).getText());
        assertEquals("Photo", ((TextView) shadow.getViewFor(43)).getText());
        LocketSettings.setMasterPaused(true);
        LocketHooks.updateWidget(manager, 41, photo);
        assertEquals("Photo", ((TextView) shadow.getViewFor(41)).getText());
        LocketSettings.setMasterPaused(false);
        assertEquals("Locket", ((TextView) shadow.getViewFor(41)).getText());
        LocketSettings.setEnabled(privacy, false);
        LocketHooks.updateWidget(manager, 41, photo);
        assertEquals("Photo", ((TextView) shadow.getViewFor(41)).getText());
    }

    @Test public void firstRefreshAfterResumeOrReenableIsNeverThrottled() {
        LocketPatchFeature battery = LocketPatchFeature.WIDGET_BATTERY;
        enable(battery);
        assertFalse(LocketHooks.throttleWidget(71, true, 100));
        LocketSettings.setMasterPaused(true);
        LocketSettings.setMasterPaused(false);
        assertFalse(LocketHooks.throttleWidget(71, true, 101));
        LocketSettings.setEnabled(battery, false);
        LocketSettings.setEnabled(battery, true);
        assertFalse(LocketHooks.throttleWidget(71, true, 102));
        assertTrue(LocketHooks.throttleWidget(71, true, 103));
    }

    @Test public void batterySaverKeepsFirstUpdateForEachWidget() {
        LocketPatchFeature feature = LocketPatchFeature.WIDGET_BATTERY;
        LocketSettings.markApplied(feature.id);
        LocketSettings.setEnabled(feature, true);
        LocketSettings.setWidgetIntervalMinutes(15);
        assertFalse(LocketHooks.throttleWidget(1, true, 100));
        assertFalse(LocketHooks.throttleWidget(2, true, 100));
        assertTrue(LocketHooks.throttleWidget(1, true, 900099));
        assertFalse(LocketHooks.throttleWidget(1, true, 900100));
        assertFalse(LocketHooks.throttleWidget(1, false, 900101));
        assertFalse(LocketHooks.throttleWidget(1, true, 900102));
        LocketSettings.setMasterPaused(true);
        assertFalse(LocketHooks.throttleWidget(2, true, 101));
    }

    @Test public void musicLookupRequiresSelectionAndConsent() {
        LocketSettings.init(activity);
        var feature = LocketPatchFeature.CAPTIONS_OVERLAYS;
        LocketSettings.setEnabled(feature, true);
        Dialog previous = ShadowDialog.getLatestDialog();
        LocketMusicAccess.show(activity);
        assertTrue(previous == ShadowDialog.getLatestDialog());
        enable(feature);
        LocketSettings.setMasterPaused(true);
        LocketMusicAccess.show(activity);
        assertTrue(previous == ShadowDialog.getLatestDialog());
        LocketSettings.setMasterPaused(false);
        LocketMusicAccess.show(activity);
        AlertDialog prompt = (AlertDialog) ShadowDialog.getLatestDialog();
        assertTrue(prompt.isShowing());
        assertTrue((prompt.getWindow().getAttributes().flags & LayoutParams.FLAG_SECURE) != 0);
        var name = new android.content.ComponentName(activity, LocketMusicAccess.class);
        var pm = activity.getPackageManager();
        org.robolectric.Shadows.shadowOf(pm).addServiceIfNotPresent(name);
        assertEquals(0, pm.getComponentEnabledSetting(name));
        prompt.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        assertEquals(0, pm.getComponentEnabledSetting(name));
        LocketMusicAccess.show(activity);
        prompt = (AlertDialog) ShadowDialog.getLatestDialog();
        prompt.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertEquals(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS,
                org.robolectric.Shadows.shadowOf(activity).getNextStartedActivity().getAction());
        assertEquals(1, pm.getComponentEnabledSetting(name));
        LocketSettings.setEnabled(feature, false);
        assertEquals(0, pm.getComponentEnabledSetting(name));
    }

    @Test public void musicCaptionOnlyUsesSupportedPlayersAndBoundedText() {
        assertTrue(LocketMusicAccess.supported("com.google.android.apps.youtube.music"));
        assertTrue(LocketMusicAccess.supported("com.spotify.music"));
        assertFalse(LocketMusicAccess.supported("com.spotify.music.other"));
        assertFalse(LocketMusicAccess.supported(null));
        assertEquals("Bài hát — Ca sĩ", LocketMusicAccess.caption(" Bài hát\n", "\u202eCa sĩ"));
        assertEquals("Track", LocketMusicAccess.caption("Track", null));
        assertEquals("Track", LocketMusicAccess.caption("Track", "Track"));
        assertEquals("", LocketMusicAccess.caption(null, "Artist"));
        assertEquals("", LocketMusicAccess.caption("a".repeat(257), "Artist"));
    }

    @Test public void musicReadsOnlyCurrentPlaybackAndDoesNotReuseOldTitles() {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.CAPTIONS_OVERLAYS);
        var manager = activity.getSystemService(android.media.session.MediaSessionManager.class);
        var sessions = org.robolectric.Shadows.shadowOf(manager);
        var session = new android.media.session.MediaSession(activity, "fixture");
        try {
            var player = session.getController();
            var control = org.robolectric.Shadows.shadowOf(player);
            sessions.addController(player);
            control.setMetadata(new android.media.MediaMetadata.Builder()
                    .putString(android.media.MediaMetadata.METADATA_KEY_TITLE, "Track A")
                    .putString(android.media.MediaMetadata.METADATA_KEY_ARTIST, "Artist").build());
            control.setPlaybackState(new android.media.session.PlaybackState.Builder()
                    .setState(android.media.session.PlaybackState.STATE_PLAYING, 0, 1).build());
            control.setPackageName("local.other");
            assertEquals("", LocketMusicAccess.current(activity));
            control.setPackageName("com.google.android.apps.youtube.music");
            assertEquals("Track A — Artist", LocketMusicAccess.current(activity));
            control.setMetadata(new android.media.MediaMetadata.Builder()
                    .putString(android.media.MediaMetadata.METADATA_KEY_DISPLAY_TITLE, "Track B").build());
            assertEquals("Track B", LocketMusicAccess.current(activity));
            LocketSettings.setMasterPaused(true);
            assertEquals("", LocketMusicAccess.current(activity));
            LocketSettings.setMasterPaused(false);
            control.setPlaybackState(new android.media.session.PlaybackState.Builder()
                    .setState(android.media.session.PlaybackState.STATE_PAUSED, 0, 0).build());
            assertEquals("", LocketMusicAccess.current(activity));
        } finally {
            sessions.clearControllers();
            session.release();
        }
    }

    private static View useMusicButton(View view) {
        if (view instanceof android.widget.Button) {
            String label = ((TextView) view).getText().toString();
            if (label.equals("Use for next music caption") || label.equals("Dùng cho chú thích nhạc tiếp theo")) return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View button = useMusicButton(group.getChildAt(i));
                if (button != null) return button;
            }
        }
        return null;
    }

    @Config(sdk = {33, 35, 36})
    @Test public void musicChoiceRechecksPlaybackBeforeArmingDraft() {
        LocketSettings.init(activity);
        enable(LocketPatchFeature.CAPTIONS_OVERLAYS);
        var name = new android.content.ComponentName(activity, LocketMusicAccess.class);
        var pm = activity.getPackageManager();
        org.robolectric.Shadows.shadowOf(pm).addServiceIfNotPresent(name);
        pm.setComponentEnabledSetting(name, android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                android.content.pm.PackageManager.DONT_KILL_APP);
        var sessions = org.robolectric.Shadows.shadowOf(
                activity.getSystemService(android.media.session.MediaSessionManager.class));
        var session = new android.media.session.MediaSession(activity, "fixture");
        try {
            var player = session.getController();
            var control = org.robolectric.Shadows.shadowOf(player);
            control.setPackageName("com.google.android.apps.youtube.music");
            sessions.addController(player);
            control.setPlaybackState(new android.media.session.PlaybackState.Builder()
                    .setState(android.media.session.PlaybackState.STATE_PLAYING, 0, 1).build());
            control.setMetadata(new android.media.MediaMetadata.Builder()
                    .putString(android.media.MediaMetadata.METADATA_KEY_TITLE, "Track A").build());
            LocketMusicAccess.show(activity);
            Dialog first = ShadowDialog.getLatestDialog();
            control.setMetadata(new android.media.MediaMetadata.Builder()
                    .putString(android.media.MediaMetadata.METADATA_KEY_TITLE, "Track B").build());
            assertTrue(useMusicButton(first.getWindow().getDecorView()).performClick());
            Object state = new Object();
            assertTrue(LocketMusicAccess.selection(state, null) == null);
            Dialog refreshed = ShadowDialog.getLatestDialog();
            assertTrue(refreshed != first && refreshed.isShowing());
            assertTrue((refreshed.getWindow().getAttributes().flags & LayoutParams.FLAG_SECURE) != 0);
            StringBuilder labels = new StringBuilder();
            collectLabels(refreshed.getWindow().getDecorView(), labels);
            assertTrue(labels.toString().contains("Track B"));
            assertTrue(useMusicButton(refreshed.getWindow().getDecorView()).performClick());
            assertEquals("Track B", LocketMusicAccess.selection(state, null)[0]);
            LocketMusicAccess.clearChoice();
            LocketMusicAccess.show(activity);
            Dialog last = ShadowDialog.getLatestDialog();
            control.setPlaybackState(new android.media.session.PlaybackState.Builder()
                    .setState(android.media.session.PlaybackState.STATE_PAUSED, 0, 0).build());
            assertTrue(useMusicButton(last.getWindow().getDecorView()).performClick());
            assertTrue(LocketMusicAccess.selection(state, null) == null);
            Dialog stopped = ShadowDialog.getLatestDialog();
            assertTrue(stopped.isShowing() && useMusicButton(stopped.getWindow().getDecorView()) == null);
            stopped.dismiss();
        } finally {
            sessions.clearControllers();
            session.release();
            LocketSettings.setEnabled(LocketPatchFeature.CAPTIONS_OVERLAYS, false);
        }
    }

    @Test public void musicDraftRequiresMatchingPreviewAndNeverReplacesAProviderSong() {
        enable(LocketPatchFeature.CAPTIONS_OVERLAYS);
        Object first = new Object(), second = new Object(), song = new Object(), stock = new Object();
        LocketMusicAccess.select("Track", "Artist");
        assertEquals(null, LocketMusicAccess.draftSong(first, null));
        String[] choice = LocketMusicAccess.selection(first, null);
        assertEquals("Track", choice[0]);
        assertEquals("Artist", choice[1]);
        assertTrue(LocketMusicAccess.bindPreview(first, choice, song));
        assertEquals(null, LocketMusicAccess.selection(second, null));
        assertEquals(null, LocketMusicAccess.draftSong(second, null));
        assertEquals(song, LocketMusicAccess.draftSong(first, null));
        assertEquals(null, LocketMusicAccess.draftSong(first, null));
        LocketMusicAccess.select("New", "Artist");
        assertFalse(LocketMusicAccess.bindPreview(first, choice, song));
        assertEquals(null, LocketMusicAccess.selection(first, stock));
        assertEquals(stock, LocketMusicAccess.draftSong(first, stock));
        assertEquals(null, LocketMusicAccess.selection(first, null));
    }

    @Test public void musicDraftExpiresAndIsClearedByPauseOrDisable() {
        var feature = LocketPatchFeature.CAPTIONS_OVERLAYS;
        enable(feature);
        Object state = new Object();
        for (int action = 0; action < 4; action++) {
            LocketMusicAccess.select("Track", "Artist");
            assertTrue(LocketMusicAccess.bindPreview(state, LocketMusicAccess.selection(state, null), new Object()));
            if (action == 0) {
                LocketSettings.setMasterPaused(true);
                LocketSettings.setMasterPaused(false);
            } else if (action == 1) {
                LocketSettings.setEnabled(feature, false);
                LocketSettings.setEnabled(feature, true);
            } else if (action == 2) {
                org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
                        .idleFor(java.time.Duration.ofMinutes(2));
            } else {
                LocketMusicAccess.clearChoice();
            }
            assertEquals(null, LocketMusicAccess.draftSong(state, null));
        }
    }
}
