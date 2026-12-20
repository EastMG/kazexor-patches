/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import static org.junit.Assert.assertSame;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class MenuOwnerTest {
    private ActivityController<Activity> owner;
    private ActivityController<Activity> other;

    static final class Menu {
        static Activity shared;
        private final Context previous;
        private final Context current;
        Menu(Context previous, Context current) {
            this.previous = previous;
            this.current = current;
        }
        public Context P5() { return previous; }
        public Context getContext() { return current; }
    }

    @Before public void start() {
        owner = Robolectric.buildActivity(Activity.class).setup();
        other = Robolectric.buildActivity(Activity.class).setup();
    }

    @After public void stop() {
        Menu.shared = null;
        other.pause().stop().destroy();
        owner.pause().stop().destroy();
    }

    @Test public void messageMenuRejectsFinishingOwner() {
        other.get().finish();
        assertSame(owner.get(), MessageMenuRegistry.extractContext(new Menu(other.get(), owner.get())));
    }

    @Test public void conversationMenuRejectsFinishingOwner() {
        other.get().finish();
        assertSame(owner.get(), ConversationMenuRegistry.extractContext(new Menu(other.get(), owner.get())));
    }

    @Test public void finishingWindowFallsBackToLiveMenuOwner() {
        other.get().finish();
        Menu menu = new Menu(owner.get(), new ContextWrapper(other.get()));
        assertSame(owner.get(), MessageMenuRegistry.extractContext(menu));
        assertSame(owner.get(), ConversationMenuRegistry.extractContext(menu));
    }

    @Test public void windowContextWinsWhenTwoActivitiesAreAlive() {
        Menu menu = new Menu(other.get(), new ContextWrapper(owner.get()));
        assertSame(owner.get(), MessageMenuRegistry.extractContext(menu));
        assertSame(owner.get(), ConversationMenuRegistry.extractContext(menu));
    }

    @Test public void wrappedWindowWinsOverApplicationAndSharedActivity() {
        Menu.shared = other.get();
        Menu menu = new Menu(owner.get().getApplicationContext(),
                new ContextWrapper(new ContextWrapper(owner.get())));
        assertSame(owner.get(), MessageMenuRegistry.extractContext(menu));
        assertSame(owner.get(), ConversationMenuRegistry.extractContext(menu));
    }

    @Test public void activityFieldsMustBelongToTheMenu() {
        Menu.shared = other.get();
        class FieldMenu {
            static Activity shared;
            final Context local = new ContextWrapper(owner.get());
        }
        FieldMenu.shared = other.get();
        try {
            assertSame(owner.get(), MessageMenuRegistry.extractContext(new FieldMenu()));
            assertSame(owner.get(), ConversationMenuRegistry.extractContext(new FieldMenu()));
        } finally {
            FieldMenu.shared = null;
        }
    }
}
