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
}
