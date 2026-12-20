/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.ArrayDeque;
import java.util.Queue;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class MessageTranslationDialogTest {
    private ActivityController<Activity> screen;
    private final Queue<Runnable> calls = new ArrayDeque<>();

    @Before public void start() {
        screen = Robolectric.buildActivity(Activity.class).setup();
    }

    @After public void stop() {
        screen.pause().stop().destroy();
    }

    private static TextView find(View view, String en, String vi) {
        if (view instanceof TextView) {
            String label = ((TextView) view).getText().toString();
            if (label.equals(en) || label.equals(vi)) return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView match = find(group.getChildAt(i), en, vi);
                if (match != null) return match;
            }
        }
        return null;
    }

    @Test public void failedTranslationRetriesSameLanguageAndRestoresCopy() {
        Queue<String> languages = new ArrayDeque<>();
        MessageTranslator.showDialog(screen.get(), "sample", calls::add, (text, language) -> {
            languages.add(language);
            return languages.size() == 1 ? null : new MessageTranslator.TranslationResult("translated", "en");
        });
        Dialog dialog = ShadowDialog.getLatestDialog();
        View root = dialog.getWindow().getDecorView();
        assertFalse(find(root, "Copy", "Sao chép").isEnabled());
        calls.remove().run();
        shadowOf(Looper.getMainLooper()).idle();
        assertTrue(find(root, "Retry", "Thử lại").performClick());
        calls.remove().run();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(languages.remove(), languages.remove());
        assertNotNull(find(root, "translated", "translated"));
        assertTrue(find(root, "Copy", "Sao chép").isEnabled());
        dialog.dismiss();
    }

    @Test public void closingDialogDropsQueuedTranslation() {
        MessageTranslator.showDialog(screen.get(), "sample", calls::add, (text, language) -> {
            throw new AssertionError("Dismissed request must not be sent");
        });
        ShadowDialog.getLatestDialog().dismiss();
        shadowOf(Looper.getMainLooper()).idle();
        calls.remove().run();
    }
}
