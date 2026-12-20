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

    @Test public void accentLabelsRemainReadableAcrossThemes() {
        for (int color : new int[]{0xFF0068FF, 0xFF3D8BFF, 0xFFFFFFFF, 0xFF080808, 0xFFFFB800}) {
            float fill = android.graphics.Color.luminance(color);
            float text = android.graphics.Color.luminance(EmojiReactionDialog.accentText(color));
            assertTrue((Math.max(fill, text) + 0.05f) / (Math.min(fill, text) + 0.05f) >= 4.5f);
        }
    }
}
