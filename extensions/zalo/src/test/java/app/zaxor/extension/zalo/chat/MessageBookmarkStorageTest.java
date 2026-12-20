/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import com.zing.zalocore.CoreUtility;
import java.io.File;
import java.nio.file.Files;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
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
public class MessageBookmarkStorageTest {
    private Context context;
    private ExecutorService io;
    private final CountDownLatch release = new CountDownLatch(1);

    @Before public void setup() throws Exception {
        context = RuntimeEnvironment.getApplication();
        CoreUtility.i = "accountA";
        java.lang.reflect.Field field = MessageBookmarks.class.getDeclaredField("IO_EXECUTOR");
        field.setAccessible(true);
        io = (ExecutorService) field.get(null);
    }

    private void drain() throws Exception {
        io.submit(() -> {}).get(5, TimeUnit.SECONDS);
    }

    @After public void cleanup() throws Exception {
        release.countDown();
        drain();
        CoreUtility.i = null;
    }

    private MessageBookmarks.Entry entry(String chat) {
        return new MessageBookmarks.Entry("same-id", chat, "test", "sample", 1, 2);
    }

    @Test public void sameLocalIdInTwoChatsDoesNotRemoveFirstBookmark() {
        assertTrue(MessageBookmarks.toggle(context, entry("chat1")));
        assertTrue(MessageBookmarks.toggle(context, entry("chat2")));
        assertEquals(1, MessageBookmarks.countForChat(context, "chat1"));
        assertEquals(1, MessageBookmarks.countForChat(context, "chat2"));
        assertFalse(MessageBookmarks.toggle(context, entry("chat2")));
        assertEquals(1, MessageBookmarks.countForChat(context, "chat1"));
    }

    @Test public void malformedImportCannotReplaceValidBookmarks() {
        MessageBookmarks.saveAll(context, Collections.singletonList(entry("chat1")));
        for (String raw : new String[]{"", "broken", "{}", "[null]", "[{}]",
                "[{\"key\":\"other\",\"text\":\"ok\"},false]"}) {
            MessageBookmarks.importJson(context, raw);
            assertEquals(1, MessageBookmarks.countForChat(context, "chat1"));
        }
    }

    @Test public void pendingChangesSurviveSwitchingAwayAndBack() throws Exception {
        io.submit(() -> release.await(5, TimeUnit.SECONDS));
        MessageBookmarks.saveAll(context, Collections.singletonList(entry("chat1")));
        CoreUtility.i = "accountB";
        assertTrue(MessageBookmarks.loadAll(context).isEmpty());
        CoreUtility.i = "accountA";
        assertEquals(1, MessageBookmarks.countForChat(context, "chat1"));
        release.countDown();
        drain();
        assertTrue(new File(context.getFilesDir(), "zaxor_bookmarks_accountA.json").isFile());
    }

    @Test public void unavailableAccountDoesNotReadOrWriteSharedFallback() throws Exception {
        CoreUtility.i = null;
        File shared = new File(context.getFilesDir(), "zaxor_bookmarks_default.json");
        String legacy = MessageBookmarks.serializeEntries(Collections.singletonList(entry("legacy")));
        Files.write(shared.toPath(), legacy.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertTrue(MessageBookmarks.loadAll(context).isEmpty());
        MessageBookmarks.saveAll(context, Collections.singletonList(entry("new")));
        MessageBookmarks.clearAll(context);
        drain();
        assertEquals(legacy, new String(Files.readAllBytes(shared.toPath()), java.nio.charset.StandardCharsets.UTF_8));
    }

    public static final class Id {
        public String a = "0";
        public String b = "0";
    }

    public static final class Message {
        public Id b = new Id();
        public String c = "sender";
        public String d = "chat1";
        public String f = "synthetic sample";
        public long k = 100L;
    }

    private void clickBookmark(Message message) throws Exception {
        var screen = org.robolectric.Robolectric.buildActivity(android.app.Activity.class).setup();
        try {
            Object menu = new MessageMenuRegistryTest.DummyMenuWithActivityField(screen.get());
            assertTrue(MessageMenuRegistry.handleClick(menu, MessageBookmarks.MENU_ITEM_ID, message, null));
            drain();
        } finally {
            screen.pause().stop().destroy();
        }
    }

    @Test public void syncedMessageRemovesItsPendingBookmarkInsteadOfDuplicatingIt() throws Exception {
        MessageBookmarks.registerMessageMenu();
        Message message = new Message();
        message.b.a = "client";
        clickBookmark(message);
        assertEquals(1, MessageBookmarks.countForChat(context, "chat1"));
        message.b.b = "server";
        message.k++;
        CoreUtility.i = "accountB";
        assertTrue(MessageBookmarks.loadAll(context).isEmpty());
        CoreUtility.i = "accountA";
        clickBookmark(message);
        assertEquals(0, MessageBookmarks.countForChat(context, "chat1"));
    }

    @Test public void pendingMessagesFromDifferentSendersKeepSeparateBookmarks() throws Exception {
        MessageBookmarks.registerMessageMenu();
        Message message = new Message();
        message.b.a = "shared";
        clickBookmark(message);
        message.c = "other";
        clickBookmark(message);
        assertEquals(2, MessageBookmarks.countForChat(context, "chat1"));
        message.b.b = "server";
        clickBookmark(message);
        assertEquals(1, MessageBookmarks.countForChat(context, "chat1"));
        assertEquals("sender", MessageBookmarks.loadAll(context).get(0).sender);
    }

    @Test public void legacyClientKeyOnlyMatchesTheOriginalMessage() throws Exception {
        MessageBookmarks.registerMessageMenu();
        Message message = new Message();
        message.b.a = "old";
        message.b.b = "global";
        MessageBookmarks.saveAll(context, Collections.singletonList(
                new MessageBookmarks.Entry("old", message.d, message.c, message.f, message.k, 1)));
        drain();
        message.c = "other";
        clickBookmark(message);
        assertEquals(2, MessageBookmarks.countForChat(context, message.d));
        clickBookmark(message);
        assertEquals("old", MessageBookmarks.loadAll(context).get(0).key);
        message.c = "sender";
        clickBookmark(message);
        assertEquals(0, MessageBookmarks.countForChat(context, message.d));
    }

    @Test public void placeholderIdsUseMessageFallbackAndValidIdsStillWin() {
        Message message = new Message();
        String first = MessageMenuRegistry.extractMessageKey(message);
        message.k++;
        assertNotEquals(first, MessageMenuRegistry.extractMessageKey(message));
        message.b.a = "client";
        assertEquals("client", MessageMenuRegistry.extractMessageKey(message));
        message.b.b = "server";
        assertEquals("server", MessageMenuRegistry.extractMessageKey(message));
    }

    @Test public void failedWriteRevertsToLastCommittedSnapshot() throws Exception {
        MessageBookmarks.saveAll(context, Collections.singletonList(entry("original")));
        drain();
        File temp = new File(context.getFilesDir(), "zaxor_bookmarks_accountA.json.tmp");
        assertTrue(temp.mkdir());
        try {
            MessageBookmarks.saveAll(context, Collections.singletonList(entry("failed")));
            drain();
            assertTrue(MessageBookmarks.isBookmarked(context, "same-id", "original"));
            assertFalse(MessageBookmarks.isBookmarked(context, "same-id", "failed"));
        } finally {
            assertTrue(temp.delete());
        }
    }

    @Test public void clearThenAddRespectsQueueOrderAndAccount() throws Exception {
        io.submit(() -> release.await(5, TimeUnit.SECONDS));
        MessageBookmarks.saveAll(context, Collections.singletonList(entry("old")));
        MessageBookmarks.clearAll(context);
        assertTrue(MessageBookmarks.loadAll(context).isEmpty());
        MessageBookmarks.toggle(context, entry("latest"));
        CoreUtility.i = "accountB";
        MessageBookmarks.toggle(context, entry("separate"));
        release.countDown();
        drain();
        assertEquals(1, MessageBookmarks.countForChat(context, "separate"));
        CoreUtility.i = "accountA";
        assertEquals(1, MessageBookmarks.countForChat(context, "latest"));
        assertEquals(0, MessageBookmarks.countForChat(context, "old"));
        assertEquals(0, MessageBookmarks.countForChat(context, "separate"));
    }

    @Test public void dispatchedBookmarkWaitsForCommitAndReportsWriteFailure() throws Exception {
        org.robolectric.android.controller.ActivityController<android.app.Activity> screen =
                org.robolectric.Robolectric.buildActivity(android.app.Activity.class).setup();
        File temp = new File(context.getFilesDir(), "zaxor_bookmarks_accountA.json.tmp");
        try {
            MessageBookmarks.registerMessageMenu();
            MessageMenuRegistryTest.DummyMenuWithActivityField menu =
                    new MessageMenuRegistryTest.DummyMenuWithActivityField(screen.get());
            io.submit(() -> release.await(5, TimeUnit.SECONDS));
            assertTrue(MessageMenuRegistry.handleClick(menu, MessageBookmarks.MENU_ITEM_ID, new Message(), null));
            assertEquals(0, org.robolectric.shadows.ShadowToast.shownToastCount());
            release.countDown();
            drain();
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(1, org.robolectric.shadows.ShadowToast.shownToastCount());
            assertEquals(1, MessageBookmarks.countForChat(context, "chat1"));
            assertTrue(temp.mkdir());
            assertTrue(MessageMenuRegistry.handleClick(menu, MessageBookmarks.MENU_ITEM_ID, new Message(), null));
            drain();
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            String error = org.robolectric.shadows.ShadowToast.getTextOfLatestToast();
            assertTrue(error.contains("Không thể") || error.contains("Could not"));
            assertEquals(1, MessageBookmarks.countForChat(context, "chat1"));
        } finally {
            if (temp.isDirectory()) assertTrue(temp.delete());
            screen.pause().stop().destroy();
        }
    }

    @Test public void fullVaultCannotSilentlyEvictEarlierBookmarks() throws Exception {
        java.util.List<MessageBookmarks.Entry> all = new java.util.ArrayList<>();
        for (int i = 0; i < MessageBookmarks.MAX_BOOKMARKS; i++) all.add(entry("chat" + i));
        MessageBookmarks.saveAll(context, all);
        drain();
        File store = new File(context.getFilesDir(), "zaxor_bookmarks_accountA.json");
        byte[] original = Files.readAllBytes(store.toPath());
        assertFalse(MessageBookmarks.toggle(context, entry("new")));
        drain();
        assertArrayEquals(original, Files.readAllBytes(store.toPath()));
        assertEquals(1, MessageBookmarks.countForChat(context, "chat1999"));
        assertFalse(MessageBookmarks.toggle(context, entry("chat0")));
        assertTrue(MessageBookmarks.toggle(context, entry("new")));
    }

    @Test public void utf8BudgetRejectsAdditionWithoutDroppingOlderEntries() throws Exception {
        MessageBookmarks.saveAll(context, Collections.singletonList(entry("original")));
        drain();
        File store = new File(context.getFilesDir(), "zaxor_bookmarks_accountA.json");
        byte[] original = Files.readAllBytes(store.toPath());
        var huge = new MessageBookmarks.Entry("id", "chat", "", "ệ".repeat(1_200_000), 0, 0);
        assertFalse(MessageBookmarks.toggle(context, huge));
        drain();
        assertArrayEquals(original, Files.readAllBytes(store.toPath()));
        assertEquals(1, MessageBookmarks.countForChat(context, "original"));
    }

    @Test public void coldReadPreservesLongMessagesAndIdentity() throws Exception {
        String text = "a".repeat(3999) + "🔥phần cuối";
        String id = "x".repeat(161);
        var longEntry = new MessageBookmarks.Entry(id, "chat", "sender", text, 1, 2);
        assertTrue(MessageBookmarks.toggle(context, longEntry));
        drain();
        CoreUtility.i = "accountB";
        MessageBookmarks.loadAll(context);
        CoreUtility.i = "accountA";
        var loaded = MessageBookmarks.loadAll(context).get(0);
        assertEquals(text, loaded.text);
        assertEquals(id, loaded.key);
        assertFalse(MessageBookmarks.toggle(context, longEntry));
    }

    @Test public void damagedVaultCannotBeReplacedByAnUnrelatedToggle() throws Exception {
        File store = new File(context.getFilesDir(), "zaxor_bookmarks_accountA.json");
        File backup = new File(store.getPath() + ".bak");
        Files.write(backup.toPath(), "prior backup".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String raw = "[{\"key\":\"old\",\"text\":\"keep\"},false]";
        Files.write(store.toPath(), raw.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertFalse(MessageBookmarks.toggle(context, entry("new")));
        drain();
        assertEquals(raw, new String(Files.readAllBytes(store.toPath()), java.nio.charset.StandardCharsets.UTF_8));
        assertEquals("prior backup", new String(Files.readAllBytes(backup.toPath()), java.nio.charset.StandardCharsets.UTF_8));
        Files.write(store.toPath(), MessageBookmarks.serializeEntries(Collections.singletonList(entry("recovered"))).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertEquals(1, MessageBookmarks.countForChat(context, "recovered"));
    }
}
