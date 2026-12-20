/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.ui;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class ShieldHeaderTest {
    private LinearLayout bar;
    private View eye;
    private Context context;

    @Before public void start() {
        context = RuntimeEnvironment.getApplication();
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.MESSAGE_SHIELD, true).commit();
        MessageShield.setActive(false);
        bar = new LinearLayout(context);
        eye = new View(context);
        eye.setTag(MessageShield.CHAT_HEADER_TAG);
        bar.addView(eye);
        MessageShield.ensureChatHeaderSynced(bar);
    }

    @After public void stop() {
        MessageShield.setActive(false);
        ZaxorPrefs.of(context).edit().clear().commit();
    }

    @Test public void clickUpdatesLabelEvenBeforeTheChatHostRegisters() {
        CharSequence old = eye.getContentDescription();
        assertNotNull(old);
        assertTrue(eye.performClick());
        assertTrue(MessageShield.isShieldActive());
        assertNotEquals(old, eye.getContentDescription());
        eye.performClick();
        assertEquals(old, eye.getContentDescription());
    }

    @Test public void hiddenDrawerRemovesOnlyTheShieldAndIgnoresLateClicks() {
        View nativeButton = new View(context);
        bar.addView(nativeButton);
        MessageShield.ensureChatHeaderSynced(bar, false);
        assertEquals(1, bar.getChildCount());
        assertSame(nativeButton, bar.getChildAt(0));
        eye.performClick();
        assertFalse(MessageShield.isShieldActive());
    }

    @Test public void staleButtonDoesNotChangeGlobalStateAfterDisable() {
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.MESSAGE_SHIELD, false).commit();
        eye.performClick();
        assertFalse(MessageShield.isShieldActive());
        assertNull(eye.getParent());
    }
}
