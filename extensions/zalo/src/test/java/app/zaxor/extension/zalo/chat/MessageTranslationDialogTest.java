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
import java.util.concurrent.TimeUnit;
import java.net.HttpURLConnection;
import java.net.URL;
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

    @After public void stop() throws Exception {
        screen.pause().stop().destroy();
        // Robolectric resets the elapsed clock between cases but reuses application statics.
        java.lang.reflect.Field deadline = MessageTranslator.class.getDeclaredField("retryAt");
        deadline.setAccessible(true);
        deadline.setLong(null, 0L);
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

    private static HttpURLConnection response(int code, String delay) throws Exception {
        return new HttpURLConnection(new URL("https://example.invalid/")) {
            @Override public int getResponseCode() { return code; }
            @Override public String getHeaderField(String key) {
                return "Retry-After".equals(key) ? delay : null;
            }
            @Override public void disconnect() {}
            @Override public boolean usingProxy() { return false; }
            @Override public void connect() { throw new AssertionError("Network must not be used"); }
        };
    }

    @Test public void retryHeaderSupportsSecondsDatesAndInvalidValues() throws Exception {
        assertEquals(7000, MessageTranslator.retryDelay(response(429, "7"), 0));
        assertEquals(3000, MessageTranslator.retryDelay(response(429, "Thu, 01 Jan 1970 00:00:05 GMT"), 2000));
        assertEquals(60000, MessageTranslator.retryDelay(response(429, null), 0));
        assertEquals(60000, MessageTranslator.retryDelay(response(429, "bad"), 0));
        assertTrue(MessageTranslator.acceptResponse(response(200, null)));
        assertFalse(MessageTranslator.acceptResponse(response(500, null)));
    }

    @Test public void rateLimitSurvivesReopeningAndDoesNotResendAutomatically() throws Exception {
        MessageTranslator.TranslationClient client = (text, language) -> {
            assertEquals("second", text);
            return new MessageTranslator.TranslationResult("ok", "en");
        };
        MessageTranslator.showDialog(screen.get(), "sample", calls::add, client);
        assertFalse(MessageTranslator.acceptResponse(response(429, "3")));
        calls.remove().run();
        shadowOf(Looper.getMainLooper()).idle();
        Dialog first = ShadowDialog.getLatestDialog();
        assertFalse(find(first.getWindow().getDecorView(), "Retry", "Thử lại").isEnabled());
        first.dismiss();
        shadowOf(Looper.getMainLooper()).idle();
        MessageTranslator.showDialog(screen.get(), "second", calls::add, client);
        Dialog next = ShadowDialog.getLatestDialog();
        View root = next.getWindow().getDecorView();
        assertFalse(find(root, "Language", "Đổi ngôn ngữ").isEnabled());
        assertTrue(calls.isEmpty());
        shadowOf(Looper.getMainLooper()).idleFor(3, TimeUnit.SECONDS);
        assertTrue(calls.isEmpty());
        assertTrue(find(root, "Language", "Đổi ngôn ngữ").isEnabled());
        assertTrue(find(root, "Retry", "Thử lại").performClick());
        calls.remove().run();
        shadowOf(Looper.getMainLooper()).idle();
        assertNotNull(find(root, "ok", "ok"));
        next.dismiss();
    }

    @Test public void destroyedHostDoesNotSendQueuedMessage() {
        MessageTranslator.showDialog(screen.get(), "sample", calls::add, (text, language) -> {
            throw new AssertionError("A closed screen must not send a queued message");
        });
        screen.pause().stop().destroy();
        screen = Robolectric.buildActivity(Activity.class).setup();
        calls.remove().run();
    }

    @Test public void disablingTranslationCancelsPreviouslyQueuedText() {
        MessageTranslator.showDialog(screen.get(), "sample", calls::add, (text, language) -> {
            throw new AssertionError("Disabled translation must not send a queued message");
        });
        app.zaxor.extension.zalo.settings.ZaxorPrefs.of(screen.get()).edit()
                .putBoolean(app.zaxor.extension.zalo.settings.ZaxorPrefs.INLINE_TRANSLATOR, false).commit();
        calls.remove().run();
        ShadowDialog.getLatestDialog().dismiss();
    }
}
