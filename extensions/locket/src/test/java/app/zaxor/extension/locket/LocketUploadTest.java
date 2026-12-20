/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.ByteArrayOutputStream;
import java.util.Random;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import static app.zaxor.extension.locket.LocketPatchFeature.*;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class LocketUploadTest {
    @Before public void setup() {
        LocketSettings.resetAllForTests();
        LocketSettings.markApplied(HQ_MEDIA.id);
        LocketSettings.setEnabled(HQ_MEDIA, true);
        LocketSettings.setJpegQualityPct(100);
    }

    @After public void clear() {
        LocketSettings.resetAllForTests();
    }

    private static byte[] encode(Bitmap image, Bitmap.CompressFormat format, int quality, boolean patched) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertTrue(patched ? LocketHooks.compressUploadBitmapWithPolicy(image, format, quality, out)
                : image.compress(format, quality, out));
        return out.toByteArray();
    }

    @Test public void oversizedTrialDoesNotRetainDiscardedJpeg() {
        int[] pixels = new Random(368).ints(1920 * 1920).map(x -> x | 0xff000000).toArray();
        Bitmap image = Bitmap.createBitmap(pixels, 1920, 1920, Bitmap.Config.ARGB_8888);
        LocketCameraStudioEngine.JpegBuffer trial = LocketCameraStudioEngine.JpegBuffer.uploadTrial();
        assertTrue(image.compress(Bitmap.CompressFormat.JPEG, 100, trial));
        assertTrue("retained=" + trial.size(), trial.size() <= 900 * 1024);
        ByteArrayOutputStream discarded = new ByteArrayOutputStream();
        assertFalse(trial.writeResult(discarded, false));
        assertEquals(0, discarded.size());
        byte[] original = encode(image, Bitmap.CompressFormat.JPEG, 83, false);
        assertTrue(original.length > 900 * 1024);
        assertArrayEquals(original, encode(image, Bitmap.CompressFormat.JPEG, 83, true));
        LocketSettings.markApplied(EXIF_SCRUBBER.id);
        LocketSettings.setEnabled(EXIF_SCRUBBER, true);
        assertArrayEquals(LocketCameraStudioEngine.stripJpegMetadata(original),
                encode(image, Bitmap.CompressFormat.JPEG, 83, true));
    }

    @Test public void exactBudgetIsAllowedButOverflowCannotLeakATruncatedImage() {
        LocketCameraStudioEngine.JpegBuffer trial = LocketCameraStudioEngine.JpegBuffer.uploadTrial();
        byte[] chunk = new byte[900 * 1024];
        trial.write(chunk, 0, chunk.length - 1);
        trial.write(1);
        assertFalse(trial.exceededBudget());
        assertEquals(chunk.length, trial.size());
        trial.write(2);
        trial.write(chunk, 0, chunk.length);
        assertTrue(trial.exceededBudget());
        assertEquals(chunk.length, trial.size());
        ByteArrayOutputStream destination = new ByteArrayOutputStream();
        assertFalse(trial.writeResult(destination, true));
        assertFalse(trial.writeResult(destination, false));
        assertEquals(0, destination.size());
        trial.restartAtHostQuality();
        trial.write(chunk, 0, chunk.length);
        trial.write(3);
        assertTrue(trial.writeResult(destination, false));
        assertEquals(chunk.length + 1, destination.size());
    }

    @Test public void detailedPhotoFallsBackBeforeWriting() {
        int[] pixels = new Random(368).ints(1020 * 1020).map(x -> x | 0xff000000).toArray();
        Bitmap image = Bitmap.createBitmap(pixels, 1020, 1020, Bitmap.Config.ARGB_8888);
        byte[] stock = encode(image, Bitmap.CompressFormat.JPEG, 83, false);
        byte[] high = encode(image, Bitmap.CompressFormat.JPEG, 100, false);
        byte[] actual = encode(image, Bitmap.CompressFormat.JPEG, 83, true);
        ByteArrayOutputStream local = new ByteArrayOutputStream();
        assertTrue(LocketHooks.compressBitmapWithPolicy(image, Bitmap.CompressFormat.JPEG, 83, local));
        assertArrayEquals(high, local.toByteArray());
        assertTrue(high.length > 1024 * 1024);
        assertArrayEquals(stock, actual);
        assertEquals(1020, BitmapFactory.decodeByteArray(actual, 0, actual.length).getWidth());
    }

    @Test public void smallJpegKeepsQualityAndOtherFormatsAreUnchanged() {
        Bitmap image = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        assertArrayEquals(encode(image, Bitmap.CompressFormat.JPEG, 100, false),
                encode(image, Bitmap.CompressFormat.JPEG, 83, true));
        assertArrayEquals(encode(image, Bitmap.CompressFormat.PNG, 83, false),
                encode(image, Bitmap.CompressFormat.PNG, 83, true));
        assertArrayEquals(encode(image, Bitmap.CompressFormat.WEBP, 83, false),
                encode(image, Bitmap.CompressFormat.WEBP, 83, true));
    }

    @Test public void scrubbedUploadNeverRetriesAPartialWrite() {
        LocketSettings.markApplied(EXIF_SCRUBBER.id);
        LocketSettings.setEnabled(EXIF_SCRUBBER, true);
        Bitmap image = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        class BrokenStream extends java.io.OutputStream {
            int writes;
            @Override public void write(int value) throws java.io.IOException {
                writes++;
                throw new java.io.IOException("disk full");
            }
        }
        BrokenStream stream = new BrokenStream();
        assertFalse(LocketHooks.compressUploadBitmapWithPolicy(image, Bitmap.CompressFormat.JPEG, 83, stream));
        assertEquals(1, stream.writes);
    }

    private enum HostFormat {
        WEBP, JPEG;
        @Override public String toString() { return "localized"; }
    }

    @Test public void jpegOptionsLeaveOtherUploadKeysUntouched() {
        LocketSettings.markApplied(EXIF_SCRUBBER.id);
        for (boolean hq : new boolean[]{false, true}) {
            for (boolean scrub : new boolean[]{false, true}) {
                LocketSettings.setEnabled(HQ_MEDIA, hq);
                LocketSettings.setEnabled(EXIF_SCRUBBER, scrub);
                assertEquals("v2:", LocketHooks.uploadCachePrefix(HostFormat.WEBP));
                assertEquals("v2:", LocketHooks.uploadCachePrefix(Bitmap.CompressFormat.PNG));
                assertEquals("v2:", LocketHooks.uploadCachePrefix(null));
                assertEquals("v2:", LocketHooks.uploadCachePrefix("JPEG"));
                assertEquals(hq || scrub, !"v2:".equals(LocketHooks.uploadCachePrefix(HostFormat.JPEG)));
            }
        }
    }

    @Test public void cacheTracksActiveSettingsAndPauseRestoresStock() {
        String high = LocketHooks.uploadCachePrefix(HostFormat.JPEG);
        LocketSettings.setJpegQualityPct(92);
        String medium = LocketHooks.uploadCachePrefix(HostFormat.JPEG);
        assertNotEquals(high, medium);
        LocketSettings.markApplied(EXIF_SCRUBBER.id);
        LocketSettings.setEnabled(EXIF_SCRUBBER, true);
        assertNotEquals(medium, LocketHooks.uploadCachePrefix(HostFormat.JPEG));
        LocketSettings.setMasterPaused(true);
        assertEquals("v2:", LocketHooks.uploadCachePrefix(HostFormat.JPEG));
        LocketSettings.setMasterPaused(false);
        LocketSettings.setEnabled(HQ_MEDIA, false);
        assertNotEquals("v2:", LocketHooks.uploadCachePrefix(HostFormat.JPEG));
        LocketSettings.setEnabled(EXIF_SCRUBBER, false);
        assertEquals("v2:", LocketHooks.uploadCachePrefix(HostFormat.JPEG));
        assertFalse(HQ_MEDIA.defaultEnabled);
    }
}
