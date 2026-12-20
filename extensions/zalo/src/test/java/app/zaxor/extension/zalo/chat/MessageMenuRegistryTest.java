/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;

import org.junit.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class MessageMenuRegistryTest {

    public static final class DummyMenuWithActivityField {
        private final Context plainCtx = null;
        private final Activity activity;

        DummyMenuWithActivityField(Activity activity) {
            this.activity = activity;
        }

        public Context P5() {
            return plainCtx;
        }

        boolean dismissed;
        public void dismiss() { dismissed = true; }
    }

    public static final class DummyMessage {
        public String f = "xin chào";
    }

    @Test
    public void extractContextPrioritizesActivity() {
        Activity fakeActivity = new Activity();
        DummyMenuWithActivityField menu = new DummyMenuWithActivityField(fakeActivity);
        assertSame(fakeActivity, MessageMenuRegistry.extractContext(menu));
    }

    @Test
    public void dispatchPreservesSessionAndLeavesDismissalToNativeAdapter() {
        assertEquals("xin chào", MessageMenuRegistry.extractText(new DummyMessage()));

        Object session = new Object();
        DummyMessage selected = new DummyMessage();
        AtomicBoolean handled = new AtomicBoolean(false);
        final int customId = 0x5A589999;
        MessageMenuRegistry.register(new MessageMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, Object message, Object chatSession) { }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, Object message, Object chatSession) {
                if (itemId != customId) return false;
                handled.set(message == selected && chatSession == session);
                return true;
            }
        });

        DummyMenuWithActivityField menu = new DummyMenuWithActivityField(new Activity());
        assertFalse(MessageMenuRegistry.handleClick(menu, 0x1234, new DummyMessage(), null));
        assertFalse(menu.dismissed);

        assertTrue(MessageMenuRegistry.handleClick(menu, customId, selected, session));
        assertTrue(handled.get());
        assertFalse(menu.dismissed);
    }
}
