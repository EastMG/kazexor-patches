/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class MessageMenuLifecycleTest {
    public static class Menu {
        Context first;
        Context current;
        boolean dismissed;
        public Context P5() { return first; }
        public Context getContext() { return current; }
        public void dismiss(boolean animated) { dismissed = animated; }
    }

    public static class Message { public String f = "Dữ liệu thử"; }

    @Test public void preferLiveWrappedHostWhenPreviousScreenIsFinishing() {
        try (var old = Robolectric.buildActivity(Activity.class).setup();
             var live = Robolectric.buildActivity(Activity.class).setup()) {
            Menu menu = new Menu();
            menu.first = old.get();
            menu.current = new ContextWrapper(live.get());
            old.get().finish();
            assertSame(live.get(), MessageMenuRegistry.extractContext(menu));
            menu.first = live.get().getApplicationContext();
            assertSame(live.get(), MessageMenuRegistry.extractContext(menu));
            Message message = new Message();
            MessageBookmarks.registerMessageMenu();
            String key = MessageMenuRegistry.extractMessageKey(message);
            for (boolean expected : new boolean[]{true, false}) {
                menu.dismissed = false;
                assertTrue(MessageMenuRegistry.handleClick(menu, MessageBookmarks.MENU_ITEM_ID, message, null));
                assertTrue(menu.dismissed);
                org.junit.Assert.assertEquals(expected, MessageBookmarks.isBookmarked(live.get(), key));
            }
        }
    }
}
