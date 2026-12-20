/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.graphics.Bitmap;
import android.content.ContextWrapper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import java.io.File;
import java.io.IOException;
import java.io.FileOutputStream;
import java.nio.file.Files;
import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class LocketStorageTest {
    @Rule public TemporaryFolder dir = new TemporaryFolder();

    @After public void reset() {
        LocketSettings.resetAllForTests();
    }

    private static File put(File parent, String name) throws IOException {
        File file = new File(parent, name);
        Files.write(file.toPath(), new byte[]{1, 2, 3});
        return file;
    }

    private long clean(File root) {
        return LocketRuntime.cleanCacheNow(new ContextWrapper(RuntimeEnvironment.getApplication()) {
            @Override public File getCacheDir() { return root; }
        });
    }

    @Test public void cleanOnlyCompleteImageCacheEntries() throws IOException {
        File root = dir.newFolder("cache");
        File coil = dir.newFolder("cache", "coil3_disk_cache");
        String key = "a".repeat(64);
        String busy = "b".repeat(64);
        File metadata = put(coil, key + ".0");
        File data = put(coil, key + ".1");
        File[] keep = {put(root, "capture.pending.jpg"), put(root, "lk-archive-123.tmp"),
                put(root, "image.jpg"), put(coil, "journal"), put(coil, busy + ".0"),
                put(coil, busy + ".1"), put(coil, busy + ".1.tmp"), put(coil, "other.1"),
                put(dir.newFolder("cache", "coil3_disk_cache", "nested"), key + ".1")};
        long bytes = clean(root);
        for (File file : keep) assertTrue(file.getName(), file.isFile());
        assertFalse(metadata.exists());
        assertFalse(data.exists());
        assertEquals(6L, bytes);
        assertEquals(0L, clean(root));
    }

    @Test public void missingImageCacheNeverFallsBackToHostCache() throws IOException {
        File root = dir.newFolder("cache");
        File photo = put(root, "composition.pending");
        assertEquals(0L, clean(root));
        assertTrue(photo.isFile());
    }

    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Test public void interruptedDraftIsOfferedForRecovery() throws IOException {
        LocketSettings.init(RuntimeEnvironment.getApplication());
        LocketSettings.markApplied(LocketPatchFeature.DRAFTS_VAULT.id);
        LocketSettings.setEnabled(LocketPatchFeature.DRAFTS_VAULT, true);
        File home = RuntimeEnvironment.getApplication().getNoBackupFilesDir();
        File backup = new File(home, "studio-draft.jpg.bak");
        try (FileOutputStream out = new FileOutputStream(backup)) {
            Bitmap image = Bitmap.createBitmap(32, 21, Bitmap.Config.ARGB_8888);
            assertTrue(image.compress(Bitmap.CompressFormat.JPEG, 92, out));
        }
        ActivityController<LocketStudioActivity> screen =
                Robolectric.buildActivity(LocketStudioActivity.class).setup();
        try {
            assertTrue(hasOpenDraft(screen.get().getWindow().getDecorView()));
            Bitmap restored = screen.get().openDraft();
            assertEquals(32, restored.getWidth());
            assertEquals(21, restored.getHeight());
            assertTrue(restored.isMutable());
            assertTrue(new File(home, "studio-draft.jpg").isFile());
            assertFalse(backup.exists());
        } finally {
            screen.pause().stop().destroy();
            new android.util.AtomicFile(new File(home, "studio-draft.jpg")).delete();
        }
    }

    private static void finishEdit(LocketStudioActivity studio) throws Exception {
        Thread thread = org.robolectric.util.ReflectionHelpers.getField(studio, "worker");
        if (thread != null) {
            thread.join(5000);
            assertFalse(thread.isAlive());
        }
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    }

    @Test public void documentIdentityKeepsProviderAndOpaqueIdSeparate() {
        android.net.Uri original = android.net.Uri.parse("content://studio/document/a%2Fb");
        assertEquals(original, LocketStudioActivity.documentKey(
                android.net.Uri.parse("content://studio/tree/album/document/a%2fb?view=full#fragment")));
        for (String other : new String[]{"content://other/document/a%2Fb",
                "content://studio/document/a%252Fb", "content://studio/document/A%2Fb"}) {
            assertNotEquals(original, LocketStudioActivity.documentKey(android.net.Uri.parse(other)));
        }
        assertEquals(android.net.Uri.parse("content://media/images/42"), LocketStudioActivity.documentKey(
                android.net.Uri.parse("content://media/images/42?size=full#photo")));
    }

    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(sdk = {33, 35, 36})
    @Test public void exportProtectsOriginalAndSurvivesRotation() throws Exception {
        LocketSettings.init(RuntimeEnvironment.getApplication());
        LocketSettings.markApplied(LocketPatchFeature.GALLERY_IMPORT.id);
        LocketSettings.setEnabled(LocketPatchFeature.GALLERY_IMPORT, true);
        ActivityController<LocketStudioActivity> screen =
                Robolectric.buildActivity(LocketStudioActivity.class).setup();
        try {
            android.net.Uri source = android.net.Uri.parse("content://studio/document/one");
            android.net.Uri copy = android.net.Uri.parse("content://studio/document/two");
            java.io.ByteArrayOutputStream input = new java.io.ByteArrayOutputStream();
            java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
            Bitmap photo = Bitmap.createBitmap(32, 21, Bitmap.Config.ARGB_8888);
            assertTrue(photo.compress(Bitmap.CompressFormat.PNG, 100, input));
            var resolver = org.robolectric.Shadows.shadowOf(screen.get().getContentResolver());
            resolver.registerInputStreamSupplier(source, () -> new java.io.ByteArrayInputStream(input.toByteArray()));
            java.util.concurrent.atomic.AtomicInteger writes = new java.util.concurrent.atomic.AtomicInteger();
            resolver.registerOutputStreamSupplier(source, () -> {
                writes.incrementAndGet();
                return output;
            });
            resolver.registerOutputStream(copy, output);
            screen.get().onActivityResult(1, -1, new android.content.Intent().setData(source));
            finishEdit(screen.get());
            assertNotNull(org.robolectric.util.ReflectionHelpers.getField(screen.get(), "image"));
            screen.get().onActivityResult(4, -1, new android.content.Intent().setData(source));
            finishEdit(screen.get());
            assertEquals(0, writes.get());
            screen.recreate();
            android.net.Uri variant = source.buildUpon().appendQueryParameter("view", "full").fragment("photo").build();
            resolver.registerOutputStreamSupplier(variant, () -> {
                writes.incrementAndGet();
                return output;
            });
            screen.get().onActivityResult(4, -1, new android.content.Intent().setData(variant));
            finishEdit(screen.get());
            assertEquals(0, writes.get());
            screen.get().onActivityResult(4, -1, new android.content.Intent().setData(source));
            finishEdit(screen.get());
            assertEquals(0, writes.get());
            for (String path : new String[]{"tree/album/document/one", "document/%6Fne", "tree/other/document/one?view=1"}) {
                android.net.Uri alias = android.net.Uri.parse("content://studio/" + path);
                resolver.registerOutputStreamSupplier(alias, () -> {
                    writes.incrementAndGet();
                    return output;
                });
                screen.get().onActivityResult(4, -1, new android.content.Intent().setData(alias));
                finishEdit(screen.get());
                assertEquals(path, 0, writes.get());
            }
            screen.get().onActivityResult(4, -1, new android.content.Intent().setData(copy));
            finishEdit(screen.get());
            Bitmap saved = android.graphics.BitmapFactory.decodeByteArray(output.toByteArray(), 0, output.size());
            assertNotNull(saved);
            assertEquals(32, saved.getWidth());
            assertEquals(21, saved.getHeight());
        } finally {
            screen.pause().stop().destroy();
        }
    }

    private boolean hasOpenDraft(View view) {
        if (view instanceof Button) {
            String text = ((Button) view).getText().toString();
            return text.equals("Open draft") || text.equals("Mở bản nháp");
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasOpenDraft(group.getChildAt(i))) return true;
            }
        }
        return false;
    }
}
