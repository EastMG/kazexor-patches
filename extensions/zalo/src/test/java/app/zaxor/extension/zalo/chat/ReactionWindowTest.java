/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.FrameLayout;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class ReactionWindowTest {
    @Test public void opensOnTouchedWindowEvenWhenAnotherPickerWasCreatedLater() {
        try (var first = Robolectric.buildActivity(Activity.class).setup();
             var second = Robolectric.buildActivity(Activity.class).setup()) {
            Activity host = first.get();
            FrameLayout picker = new FrameLayout(host);
            host.setContentView(picker);
            ZaxorPrefs.of(host).edit().putBoolean(ZaxorPrefs.UNLOCK_NATIVE_EXPAND_REACTION, true).apply();
            ReactionControls.onReactionPickerCreated(picker);
            ReactionControls.onReactionPickerCreated(new FrameLayout(second.get()));
            ReactionControls.onNativeExpandListenerCall(picker, new Object(), "bubble");
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull(dialog);
            try {
                assertTrue(dialog.isShowing());
                assertSame(host, EmojiReactionDialog.resolveHostActivity(dialog.getContext()));
            } finally {
                dialog.dismiss();
            }
        }
    }

    @Test public void usesParentActivityForApplicationContextAndReleasesItOnDetach() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity host = controller.get();
            FrameLayout parent = new FrameLayout(host);
            FrameLayout picker = new FrameLayout(host.getApplicationContext());
            parent.addView(picker);
            assertSame(host, ReactionControls.dialogContext(picker));
            parent.removeView(picker);
            assertSame(host.getApplicationContext(), ReactionControls.dialogContext(picker));
        }
    }

    @Test public void customButtonHasReadableUnicodeLabel() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            FrameLayout picker = new FrameLayout(controller.get());
            ZaxorPrefs.of(controller.get()).edit().putBoolean(ZaxorPrefs.CUSTOM_EMOJI_REACTION, true).apply();
            ReactionControls.onContextMenuPickerCreated(picker);
            android.widget.TextView button = (android.widget.TextView) picker.getChildAt(0);
            String label = button.getText().toString();
            assertTrue(label, label.equals("✨ + Emoji bất kỳ") || label.equals("✨ + Any emoji"));
        }
    }

    @Test public void attachedApplicationWindowUsesItsOwnTokenAndDismissesOnDetach() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity host = controller.get();
            FrameLayout picker = new FrameLayout(host.getApplicationContext());
            android.view.WindowManager manager = host.getWindowManager();
            manager.addView(picker, new android.view.WindowManager.LayoutParams());
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            try {
                assertNotNull(picker.getWindowToken());
                ZaxorPrefs.of(host).edit().putBoolean(ZaxorPrefs.UNLOCK_NATIVE_EXPAND_REACTION, true).apply();
                ReactionControls.onNativeExpandListenerCall(picker, new Object(), "bubble");
                AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
                assertNotNull(dialog);
                assertTrue(dialog.isShowing());
                assertEquals(android.view.WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG,
                        dialog.getWindow().getAttributes().type);
                assertSame(picker.getWindowToken(), dialog.getWindow().getAttributes().token);
                manager.removeViewImmediate(picker);
                assertFalse(dialog.isShowing());
            } finally {
                if (picker.isAttachedToWindow()) manager.removeViewImmediate(picker);
            }
        }
    }

    @Test public void applicationBubbleKeepsPickerOpenWhenOnlyReactionBarHides() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity host = controller.get();
            FrameLayout bubble = new FrameLayout(host.getApplicationContext());
            FrameLayout picker = new FrameLayout(host.getApplicationContext());
            bubble.addView(picker);
            var manager = host.getWindowManager();
            manager.addView(bubble, new android.view.WindowManager.LayoutParams());
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            var calls = new java.util.ArrayList<String>();
            EmojiReactionDialog.showAnchored(picker, false, false, calls::add);
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            try {
                bubble.removeView(picker);
                assertTrue(dialog.isShowing());
                var input = find(dialog.getWindow().getDecorView(), android.widget.EditText.class);
                input.setText("😍");
                ((android.view.ViewGroup) input.getParent()).getChildAt(1).performClick();
                assertEquals(java.util.Collections.singletonList("😍"), calls);
                assertFalse(dialog.isShowing());
            } finally {
                dialog.dismiss();
                manager.removeViewImmediate(bubble);
            }
        }
    }

    @Test public void removingActivityBubbleWindowClosesDialogAndDropsQueuedTap() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity host = controller.get();
            FrameLayout bubble = new FrameLayout(host);
            FrameLayout picker = new FrameLayout(host);
            bubble.addView(picker);
            var manager = host.getWindowManager();
            manager.addView(bubble, new android.view.WindowManager.LayoutParams());
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            var calls = new java.util.ArrayList<String>();
            EmojiReactionDialog.showAnchored(picker, false, false, calls::add);
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            try {
                var input = find(dialog.getWindow().getDecorView(), android.widget.EditText.class);
                var send = ((android.view.ViewGroup) input.getParent()).getChildAt(1);
                input.setText("🔥");
                bubble.removeView(picker);
                assertTrue("The reaction bar may hide before the selection", dialog.isShowing());
                manager.removeViewImmediate(bubble);
                assertFalse(dialog.isShowing());
                send.performClick();
                assertTrue(calls.isEmpty());
            } finally {
                dialog.dismiss();
                if (bubble.isAttachedToWindow()) manager.removeViewImmediate(bubble);
            }
        }
    }

    @Test public void queuedTapsCannotDispatchTwiceOrChangeRecentsAfterDismissal() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity host = controller.get();
            var calls = new java.util.ArrayList<String>();
            EmojiReactionDialog.show(host, false, false, calls::add);
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            var input = find(dialog.getWindow().getDecorView(), android.widget.EditText.class);
            var send = ((android.view.ViewGroup) input.getParent()).getChildAt(1);
            input.setText("🔥");
            send.performClick();
            assertFalse(dialog.isShowing());
            input.setText("😍");
            send.performClick();
            assertEquals(java.util.Collections.singletonList("🔥"), calls);
            assertEquals("🔥", EmojiReactionDialog.parseRecents(
                    ZaxorPrefs.of(host).getString(ZaxorPrefs.CUSTOM_EMOJI_RECENTS, "")).get(0));
        }
    }

    @Test public void accentLabelsRemainReadableAcrossThemes() {
        for (int color : new int[]{0xFF0068FF, 0xFF3D8BFF, 0xFFFFFFFF, 0xFF080808, 0xFFFFB800}) {
            float fill = android.graphics.Color.luminance(color);
            float text = android.graphics.Color.luminance(EmojiReactionDialog.accentText(color));
            assertTrue((Math.max(fill, text) + 0.05f) / (Math.min(fill, text) + 0.05f) >= 4.5f);
        }
    }

    private static <T extends android.view.View> T find(android.view.View view, Class<T> type) {
        if (type.isInstance(view)) return type.cast(view);
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                T found = find(group.getChildAt(i), type);
                if (found != null) return found;
            }
        }
        return null;
    }

    @Test public void narrowPickerKeepsEveryCellAndCloseButtonReachableAfterResizing() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            EmojiReactionDialog.show(controller.get(), false, false, emoji -> {});
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            try {
                var input = find(dialog.getWindow().getDecorView(), android.widget.EditText.class);
                var root = (android.widget.LinearLayout) input.getParent().getParent();
                var scroll = find(root, android.widget.ScrollView.class);
                var content = (android.view.ViewGroup) scroll.getChildAt(0);
                var grid = (android.view.ViewGroup) content.getChildAt(content.getChildCount() - 1);
                assertEquals(24, grid.getChildCount());
                var close = root.getChildAt(root.getChildCount() - 1);
                float density = root.getResources().getDisplayMetrics().density;
                for (int dp : new int[]{224, 360, 300, 224}) {
                    int w = Math.round(dp * density), h = Math.round(340 * density);
                    root.measure(android.view.View.MeasureSpec.makeMeasureSpec(w, android.view.View.MeasureSpec.EXACTLY),
                            android.view.View.MeasureSpec.makeMeasureSpec(h, android.view.View.MeasureSpec.AT_MOST));
                    root.layout(0, 0, root.getMeasuredWidth(), root.getMeasuredHeight());
                    for (int i = 0; i < grid.getChildCount(); i++) {
                        var cell = grid.getChildAt(i);
                        assertTrue(dp + " dp, cell " + i + " right " + cell.getRight() + " width " + grid.getWidth(),
                                cell.getLeft() >= 0 && cell.getRight() <= grid.getWidth());
                        assertTrue(cell.getBottom() <= grid.getHeight());
                    }
                    assertTrue(scroll.getHeight() > 0);
                    assertTrue("Close bottom " + close.getBottom() + " height " + h,
                            close.getHeight() > 0 && close.getBottom() <= h);
                }
            } finally {
                dialog.dismiss();
            }
        }
    }

    @Test public void everyPresetWorksAndPastedClustersAreNeverSplit() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            String[] picked = {null};
            EmojiReactionDialog.show(controller.get(), false, false, emoji -> picked[0] = emoji);
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            try {
                var input = find(dialog.getWindow().getDecorView(), android.widget.EditText.class);
                var row = (android.view.ViewGroup) input.getParent();
                var root = (android.view.ViewGroup) row.getParent();
                var tabs = (android.view.ViewGroup) find(root, android.widget.HorizontalScrollView.class).getChildAt(0);
                var content = (android.view.ViewGroup) find(root, android.widget.ScrollView.class).getChildAt(0);
                int count = 0;
                for (int i = 0; i < tabs.getChildCount(); i++) {
                    // Thẻ Tất cả có bộ kiểm thử riêng cho toàn bộ danh mục Unicode.
                    if ("😀 All".contentEquals(((android.widget.TextView) tabs.getChildAt(i)).getText())) continue;
                    tabs.getChildAt(i).performClick();
                    var grid = (android.view.ViewGroup) content.getChildAt(content.getChildCount() - 1);
                    for (int j = 0; j < grid.getChildCount(); j++) {
                        String emoji = ((android.widget.TextView) grid.getChildAt(j)).getText().toString();
                        assertEquals(emoji, EmojiReactionDialog.sanitizeSingleEmoji(emoji));
                        count++;
                    }
                }
                assertEquals(144, count);
                input.setText("👨‍👩‍👧‍👦‍👩‍👦");
                assertEquals("", input.getText().toString());
                input.setText("🔥💀");
                row.getChildAt(1).performClick();
                assertNull(picked[0]);
                assertTrue(dialog.isShowing());
                input.setText("👩🏿‍💻");
                row.getChildAt(1).performClick();
                assertEquals("👩🏿‍💻", picked[0]);
                assertFalse(dialog.isShowing());
            } finally {
                dialog.dismiss();
            }
        }
    }
}
