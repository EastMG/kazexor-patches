/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import android.app.Activity;
import android.os.Looper;
import android.widget.FrameLayout;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class HeaderAvatarTest {
    private ActivityController<Activity> screen;
    private FrameLayout root;
    private LiquidGlassNav.HeaderAvatar badge;
    private String name;
    private int reads;

    @Before public void start() {
        screen = Robolectric.buildActivity(Activity.class).setup();
        root = new FrameLayout(screen.get());
        screen.get().setContentView(root);
        badge = new LiquidGlassNav.HeaderAvatar(screen.get(), () -> {
            reads++;
            return name;
        });
        root.addView(badge);
        // Robolectric reports GONE for this activity window. Deliver the framework visibility event.
        badge.onVisibilityAggregated(true);
        shadowOf(Looper.getMainLooper()).idle();
    }

    @After public void stop() {
        screen.pause().stop().destroy();
    }

    private void advance(int seconds) {
        shadowOf(Looper.getMainLooper()).idleFor(seconds, TimeUnit.SECONDS);
    }

    @Test public void lateProfileUpdatesWithoutMoreDrawsAndStopsAfterSuccess() {
        assertEquals("Z", badge.getText().toString());
        advance(5);
        name = "Đức";
        advance(3);
        assertEquals("Đ", badge.getText().toString());
        int done = reads;
        advance(90);
        assertEquals(done, reads);
    }

    @Test public void focusRefreshClearsOldAccountAndLoadsNewName() {
        name = "Tú";
        badge.onWindowFocusChanged(true);
        assertEquals("T", badge.getText().toString());
        name = null;
        badge.onWindowFocusChanged(false);
        badge.onWindowFocusChanged(true);
        assertEquals("Z", badge.getText().toString());
        name = "Linh";
        advance(1);
        assertEquals("L", badge.getText().toString());
    }

    @Test public void hiddenAndDetachedBadgeStopsReadingAndReattachesCleanly() {
        badge.onVisibilityAggregated(false);
        int hidden = reads;
        advance(80);
        assertEquals(hidden, reads);
        badge.onVisibilityAggregated(true);
        assertTrue(reads > hidden);
        root.removeView(badge);
        int detached = reads;
        advance(80);
        assertEquals(detached, reads);
        name = "Hà";
        root.addView(badge);
        // Robolectric reports GONE for this activity window. Deliver the framework visibility event.
        badge.onVisibilityAggregated(true);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals("H", badge.getText().toString());
    }

    @Test public void missingProfileHasBoundedRetriesUntilNextFocus() {
        int before = reads;
        advance(90);
        assertEquals(7, reads - before);
        advance(120);
        assertEquals(7, reads - before);
        name = "An";
        badge.onWindowFocusChanged(true);
        assertEquals("A", badge.getText().toString());
    }
}
