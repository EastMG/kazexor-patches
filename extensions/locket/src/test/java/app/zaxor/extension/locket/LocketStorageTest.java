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
