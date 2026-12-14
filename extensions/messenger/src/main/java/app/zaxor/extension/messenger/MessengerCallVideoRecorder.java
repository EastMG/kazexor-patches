/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerCallVideoRecorder.java
// Java / Android API 26+ / Clean-Room Non-Root Messenger Call Video + Audio (.mp4) Recorder (Refs #209)

package app.zaxor.extension.messenger;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.view.PixelCopy;
import android.view.Surface;
import android.view.View;
import android.view.Window;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Clean-room 100% Non-Root video + audio call screen recorder for Messenger Aurora (#209).
 *
 * <p>Captures the live Messenger call {@link Window} via {@link PixelCopy} (API 26+) without
 * requiring {@code MediaProjection} consent dialogs or root, encodes frames into H.264
 * ({@code video/avc}) via {@link MediaCodec}, and muxes the captured dual-track WebRTC PCM audio
 * (encoded to AAC {@code audio/mp4a-latm}) into a standard {@code .mp4} saved to
 * {@code Movies/MessengerAurora/}.
 */
public final class MessengerCallVideoRecorder {

    private static final int MAX_DIM_PX = 720;
    private static final int TARGET_FPS = 20;
    private static final long FRAME_INTERVAL_MS = 1000L / TARGET_FPS;
    private static final int VIDEO_BITRATE = 2_400_000;
    private static final int AUDIO_BITRATE = 128_000;

    private static final Object LOCK = new Object();
    private static final AtomicBoolean ACTIVE = new AtomicBoolean(false);
    private static final AtomicBoolean FRAME_IN_FLIGHT = new AtomicBoolean(false);

    private static HandlerThread captureThread;
    private static Handler captureHandler;
    private static MediaCodec videoEncoder;
    private static Surface inputSurface;
    private static MediaMuxer videoMuxer;
    private static int videoTrackIndex = -1;
    private static boolean videoMuxerStarted;
    private static File tempVideoFile;
    private static Bitmap captureBitmap;
    private static int encWidth;
    private static int encHeight;
    private static long startNs;
    private static long frameCount;
    private static Runnable frameTicker;

    private MessengerCallVideoRecorder() {}

    public static boolean isActive() {
        return ACTIVE.get();
    }

    /** Computes an H.264-aligned (multiple of 16) scaled frame size capped at {@value #MAX_DIM_PX}px. */
    public static int[] computeAlignedDimensions(int rawWidth, int rawHeight) {
        int w = Math.max(16, rawWidth);
        int h = Math.max(16, rawHeight);
        int maxSide = Math.max(w, h);
        if (maxSide > MAX_DIM_PX) {
            float scale = (float) MAX_DIM_PX / (float) maxSide;
            w = Math.max(16, Math.round(w * scale));
            h = Math.max(16, Math.round(h * scale));
        }
        w = Math.max(16, (w / 16) * 16);
        h = Math.max(16, (h / 16) * 16);
        return new int[] { w, h };
    }

    /** Starts capturing the active Messenger call window into a temporary H.264 .mp4 file. */
    public static boolean start(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        if (decor == null || decor.getWidth() < 32 || decor.getHeight() < 32) return false;
        if (!ACTIVE.compareAndSet(false, true)) return true;

        synchronized (LOCK) {
            try {
                int[] dims = computeAlignedDimensions(decor.getWidth(), decor.getHeight());
                encWidth = dims[0];
                encHeight = dims[1];

                File cacheDir = activity.getApplicationContext().getCacheDir();
                tempVideoFile = new File(cacheDir, "zaxor_call_vid_" + System.currentTimeMillis() + ".mp4");

                MediaFormat format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, encWidth, encHeight);
                format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
                format.setInteger(MediaFormat.KEY_BIT_RATE, VIDEO_BITRATE);
                format.setInteger(MediaFormat.KEY_FRAME_RATE, TARGET_FPS);
                format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2);

                videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC);
                videoEncoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
                inputSurface = videoEncoder.createInputSurface();
                videoEncoder.start();

                videoMuxer = new MediaMuxer(tempVideoFile.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                videoTrackIndex = -1;
                videoMuxerStarted = false;
                frameCount = 0L;
                startNs = System.nanoTime();
                captureBitmap = Bitmap.createBitmap(encWidth, encHeight, Bitmap.Config.ARGB_8888);

                captureThread = new HandlerThread("zaxor-msg-call-vid");
                captureThread.start();
                captureHandler = new Handler(captureThread.getLooper());
                FRAME_IN_FLIGHT.set(false);

                frameTicker = new Runnable() {
                    @Override
                    public void run() {
                        if (!ACTIVE.get()) return;
                        requestNextFrame();
                        Handler h = captureHandler;
                        if (h != null && ACTIVE.get()) {
                            h.postDelayed(this, FRAME_INTERVAL_MS);
                        }
                    }
                };
                captureHandler.post(frameTicker);
                return true;
            } catch (Throwable t) {
                MessengerLogger.e("MessengerCallVideoRecorder.start failed", t);
                ACTIVE.set(false);
                cleanupLocked(true);
                return false;
            }
        }
    }

    private static void requestNextFrame() {
        if (!ACTIVE.get() || !FRAME_IN_FLIGHT.compareAndSet(false, true)) return;
        Activity act = MessengerRuntime.getCurrentActivity();
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            FRAME_IN_FLIGHT.set(false);
            return;
        }
        Window win = act.getWindow();
        final Handler h = captureHandler;
        final Bitmap bmp = captureBitmap;
        if (win == null || h == null || bmp == null || bmp.isRecycled()) {
            FRAME_IN_FLIGHT.set(false);
            return;
        }
        try {
            PixelCopy.request(win, bmp, copyResult -> {
                try {
                    if (copyResult == PixelCopy.SUCCESS && ACTIVE.get()) {
                        encodeBitmapFrame(bmp);
                    }
                } catch (Throwable ignored) {
                } finally {
                    FRAME_IN_FLIGHT.set(false);
                }
            }, h);
        } catch (Throwable ignored) {
            FRAME_IN_FLIGHT.set(false);
        }
    }

    private static void encodeBitmapFrame(Bitmap bmp) {
        synchronized (LOCK) {
            if (!ACTIVE.get() || inputSurface == null || videoEncoder == null || bmp == null || bmp.isRecycled()) {
                return;
            }
            Canvas canvas = null;
            try {
                canvas = inputSurface.lockCanvas(null);
                if (canvas != null) {
                    canvas.drawColor(Color.BLACK);
                    Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
                    canvas.drawBitmap(bmp, null, new Rect(0, 0, encWidth, encHeight), p);
                    frameCount++;
                }
            } catch (Throwable ignored) {
            } finally {
                if (canvas != null) {
                    try {
                        inputSurface.unlockCanvasAndPost(canvas);
                    } catch (Throwable ignored) {}
                }
            }
            drainVideoEncoderLocked(false);
        }
    }

    private static void drainVideoEncoderLocked(boolean endOfStream) {
        if (videoEncoder == null || videoMuxer == null) return;
        if (endOfStream) {
            try {
                videoEncoder.signalEndOfInputStream();
            } catch (Throwable ignored) {}
        }
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        long timeoutUs = endOfStream ? 10_000L : 0L;
        for (int loops = 0; loops < 64; loops++) {
            int idx = videoEncoder.dequeueOutputBuffer(info, timeoutUs);
            if (idx == MediaCodec.INFO_TRY_AGAIN_LATER) {
                if (!endOfStream) break;
                if (loops > 10) break;
            } else if (idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (!videoMuxerStarted) {
                    videoTrackIndex = videoMuxer.addTrack(videoEncoder.getOutputFormat());
                    videoMuxer.start();
                    videoMuxerStarted = true;
                }
            } else if (idx >= 0) {
                ByteBuffer out = videoEncoder.getOutputBuffer(idx);
                if (out != null && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0 && videoMuxerStarted) {
                    out.position(info.offset);
                    out.limit(info.offset + info.size);
                    videoMuxer.writeSampleData(videoTrackIndex, out, info);
                }
                videoEncoder.releaseOutputBuffer(idx, false);
                if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    break;
                }
            }
        }
    }

    /**
     * Stops video capture and returns the temporary H.264 video-only {@code .mp4} file,
     * or {@code null} if no frames were recorded.
     */
    public static File stopAndDetachVideoFile() {
        if (!ACTIVE.compareAndSet(true, false)) return null;
        synchronized (LOCK) {
            try {
                if (captureHandler != null && frameTicker != null) {
                    captureHandler.removeCallbacks(frameTicker);
                }
                if (frameCount > 0) {
                    drainVideoEncoderLocked(true);
                }
            } catch (Throwable ignored) {}
            File result = (frameCount > 0 && videoMuxerStarted && tempVideoFile != null && tempVideoFile.isFile())
                    ? tempVideoFile : null;
            tempVideoFile = null;
            cleanupLocked(result == null);
            return result;
        }
    }

    private static void cleanupLocked(boolean deleteTemp) {
        try {
            if (videoMuxer != null) {
                if (videoMuxerStarted) {
                    try { videoMuxer.stop(); } catch (Throwable ignored) {}
                }
                try { videoMuxer.release(); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        videoMuxer = null;
        videoMuxerStarted = false;
        videoTrackIndex = -1;

        try {
            if (videoEncoder != null) {
                try { videoEncoder.stop(); } catch (Throwable ignored) {}
                try { videoEncoder.release(); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        videoEncoder = null;

        try {
            if (inputSurface != null) inputSurface.release();
        } catch (Throwable ignored) {}
        inputSurface = null;

        try {
            if (captureBitmap != null && !captureBitmap.isRecycled()) captureBitmap.recycle();
        } catch (Throwable ignored) {}
        captureBitmap = null;

        if (captureThread != null) {
            try { captureThread.quitSafely(); } catch (Throwable ignored) {}
            captureThread = null;
        }
        captureHandler = null;
        frameTicker = null;
        FRAME_IN_FLIGHT.set(false);

        if (deleteTemp && tempVideoFile != null) {
            //noinspection ResultOfMethodCallIgnored
            tempVideoFile.delete();
            tempVideoFile = null;
        }
    }

    /**
     * Muxes the recorded H.264 video file with the captured dual-track WebRTC PCM audio (encoded to
     * AAC) and saves the resulting {@code .mp4} to {@code Movies/MessengerAurora/}.
     */
    public static boolean muxAndSaveMp4NonRoot(
            Context ctx,
            String displayName,
            File videoOnlyMp4,
            File farPcm,
            File nearPcm,
            int sampleRate,
            boolean stereo
    ) {
        if (ctx == null || videoOnlyMp4 == null || !videoOnlyMp4.isFile() || videoOnlyMp4.length() == 0) {
            return false;
        }
        File aacFile = null;
        File muxedOut = null;
        try {
            boolean hasAudio = (farPcm != null && farPcm.isFile() && farPcm.length() > 0)
                    || (nearPcm != null && nearPcm.isFile() && nearPcm.length() > 0);
            if (hasAudio) {
                aacFile = new File(ctx.getCacheDir(), "zaxor_call_aac_" + System.currentTimeMillis() + ".m4a");
                if (!encodePcmToM4a(farPcm, nearPcm, sampleRate, stereo, aacFile)) {
                    //noinspection ResultOfMethodCallIgnored
                    aacFile.delete();
                    aacFile = null;
                }
            }
            muxedOut = new File(ctx.getCacheDir(), "zaxor_call_mux_" + System.currentTimeMillis() + ".mp4");
            File finalSource = (aacFile != null && aacFile.isFile() && aacFile.length() > 0
                    && muxVideoAndAudio(videoOnlyMp4, aacFile, muxedOut))
                    ? muxedOut
                    : videoOnlyMp4;
            return publishMp4ToMovies(ctx, displayName, finalSource);
        } catch (Throwable t) {
            MessengerLogger.e("muxAndSaveMp4NonRoot failed", t);
            return false;
        } finally {
            if (aacFile != null) { //noinspection ResultOfMethodCallIgnored
                aacFile.delete();
            }
            if (muxedOut != null) { //noinspection ResultOfMethodCallIgnored
                muxedOut.delete();
            }
        }
    }

    private static boolean encodePcmToM4a(File farFile, File nearFile, int sampleRate, boolean stereo, File outM4a) {
        int channels = stereo ? 2 : 1;
        MediaCodec aac = null;
        MediaMuxer muxer = null;
        InputStream farIn = null;
        InputStream nearIn = null;
        try {
            MediaFormat fmt = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, channels);
            fmt.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
            fmt.setInteger(MediaFormat.KEY_BIT_RATE, AUDIO_BITRATE);
            fmt.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384);

            aac = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
            aac.configure(fmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            aac.start();

            muxer = new MediaMuxer(outM4a.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int trackIdx = -1;
            boolean started = false;

            farIn = (farFile != null && farFile.isFile()) ? new BufferedInputStream(new FileInputStream(farFile), 32768) : null;
            nearIn = (nearFile != null && nearFile.isFile()) ? new BufferedInputStream(new FileInputStream(nearFile), 32768) : null;
            long farLen = (farFile != null && farFile.isFile()) ? farFile.length() : 0L;
            long nearLen = (nearFile != null && nearFile.isFile()) ? nearFile.length() : 0L;
            long maxBytes = Math.max(farLen, nearLen) & ~1L;
            if (maxBytes <= 0L) return false;

            byte[] fBuf = new byte[4096];
            byte[] nBuf = new byte[4096];
            byte[] mixBuf = new byte[stereo ? 8192 : 4096];
            long processed = 0L;
            long totalSamples = 0L;
            boolean inputDone = false;
            boolean outputDone = false;
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();

            while (!outputDone) {
                if (!inputDone) {
                    int inIdx = aac.dequeueInputBuffer(10_000L);
                    if (inIdx >= 0) {
                        ByteBuffer inBuf = aac.getInputBuffer(inIdx);
                        if (processed >= maxBytes || inBuf == null) {
                            aac.queueInputBuffer(inIdx, 0, 0, (totalSamples * 1_000_000L) / sampleRate,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputDone = true;
                        } else {
                            int chunk = (int) Math.min(fBuf.length, maxBytes - processed);
                            chunk &= ~1;
                            int fRead = readFullyPadded(farIn, fBuf, chunk);
                            int nRead = readFullyPadded(nearIn, nBuf, chunk);
                            int samples = Math.max(fRead, nRead) / 2;
                            int outBytes = 0;
                            for (int i = 0; i < samples; i++) {
                                short f = (short) ((fBuf[i * 2] & 0xFF) | ((fBuf[i * 2 + 1] & 0xFF) << 8));
                                short n = (short) ((nBuf[i * 2] & 0xFF) | ((nBuf[i * 2 + 1] & 0xFF) << 8));
                                if (stereo) {
                                    mixBuf[outBytes++] = (byte) (f & 0xFF);
                                    mixBuf[outBytes++] = (byte) ((f >> 8) & 0xFF);
                                    mixBuf[outBytes++] = (byte) (n & 0xFF);
                                    mixBuf[outBytes++] = (byte) ((n >> 8) & 0xFF);
                                } else {
                                    int sum = f + n;
                                    if (sum > 32767) sum = 32767;
                                    else if (sum < -32768) sum = -32768;
                                    mixBuf[outBytes++] = (byte) (sum & 0xFF);
                                    mixBuf[outBytes++] = (byte) ((sum >> 8) & 0xFF);
                                }
                            }
                            inBuf.clear();
                            int toPut = Math.min(outBytes, inBuf.remaining());
                            inBuf.put(mixBuf, 0, toPut);
                            long ptsUs = (totalSamples * 1_000_000L) / sampleRate;
                            aac.queueInputBuffer(inIdx, 0, toPut, ptsUs, 0);
                            processed += chunk;
                            totalSamples += samples;
                        }
                    }
                }
                int outIdx = aac.dequeueOutputBuffer(info, 10_000L);
                if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (!started) {
                        trackIdx = muxer.addTrack(aac.getOutputFormat());
                        muxer.start();
                        started = true;
                    }
                } else if (outIdx >= 0) {
                    ByteBuffer outBuf = aac.getOutputBuffer(outIdx);
                    if (outBuf != null && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0 && started) {
                        outBuf.position(info.offset);
                        outBuf.limit(info.offset + info.size);
                        muxer.writeSampleData(trackIdx, outBuf, info);
                    }
                    aac.releaseOutputBuffer(outIdx, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputDone = true;
                    }
                }
            }
            return started;
        } catch (Throwable t) {
            MessengerLogger.w("encodePcmToM4a failed: " + t.getMessage());
            return false;
        } finally {
            try { if (farIn != null) farIn.close(); } catch (Throwable ignored) {}
            try { if (nearIn != null) nearIn.close(); } catch (Throwable ignored) {}
            try { if (muxer != null) { muxer.stop(); muxer.release(); } } catch (Throwable ignored) {}
            try { if (aac != null) { aac.stop(); aac.release(); } } catch (Throwable ignored) {}
        }
    }

    private static int readFullyPadded(InputStream in, byte[] buf, int len) throws Exception {
        int total = 0;
        if (in != null) {
            while (total < len) {
                int r = in.read(buf, total, len - total);
                if (r <= 0) break;
                total += r;
            }
        }
        for (int i = total; i < len; i++) buf[i] = 0;
        return len;
    }

    private static boolean muxVideoAndAudio(File videoMp4, File audioM4a, File outMp4) {
        MediaExtractor vEx = new MediaExtractor();
        MediaExtractor aEx = new MediaExtractor();
        MediaMuxer muxer = null;
        try {
            vEx.setDataSource(videoMp4.getAbsolutePath());
            aEx.setDataSource(audioM4a.getAbsolutePath());
            int vSrc = selectTrackByMimePrefix(vEx, "video/");
            int aSrc = selectTrackByMimePrefix(aEx, "audio/");
            if (vSrc < 0) return false;

            muxer = new MediaMuxer(outMp4.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int vDst = muxer.addTrack(vEx.getTrackFormat(vSrc));
            int aDst = aSrc >= 0 ? muxer.addTrack(aEx.getTrackFormat(aSrc)) : -1;
            muxer.start();

            ByteBuffer buf = ByteBuffer.allocate(512 * 1024);
            copyTrack(vEx, muxer, vDst, buf);
            if (aDst >= 0) {
                copyTrack(aEx, muxer, aDst, buf);
            }
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("muxVideoAndAudio failed: " + t.getMessage());
            return false;
        } finally {
            try { vEx.release(); } catch (Throwable ignored) {}
            try { aEx.release(); } catch (Throwable ignored) {}
            try { if (muxer != null) { muxer.stop(); muxer.release(); } } catch (Throwable ignored) {}
        }
    }

    private static int selectTrackByMimePrefix(MediaExtractor ex, String prefix) {
        int count = ex.getTrackCount();
        for (int i = 0; i < count; i++) {
            MediaFormat fmt = ex.getTrackFormat(i);
            String mime = fmt.getString(MediaFormat.KEY_MIME);
            if (mime != null && mime.startsWith(prefix)) {
                ex.selectTrack(i);
                return i;
            }
        }
        return -1;
    }

    private static void copyTrack(MediaExtractor ex, MediaMuxer muxer, int dstTrack, ByteBuffer buf) {
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        while (true) {
            buf.clear();
            int size = ex.readSampleData(buf, 0);
            if (size < 0) break;
            info.offset = 0;
            info.size = size;
            info.presentationTimeUs = Math.max(0L, ex.getSampleTime());
            info.flags = ex.getSampleFlags();
            muxer.writeSampleData(dstTrack, buf, info);
            ex.advance();
        }
    }

    private static boolean publishMp4ToMovies(Context ctx, String displayName, File srcMp4) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = ctx.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4");
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/MessengerAurora");
                cv.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return false;
                try (OutputStream os = cr.openOutputStream(uri);
                     InputStream is = new FileInputStream(srcMp4)) {
                    if (os == null) return false;
                    byte[] buf = new byte[32768];
                    int n;
                    while ((n = is.read(buf)) > 0) os.write(buf, 0, n);
                    os.flush();
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                cr.update(uri, done, null, null);
                return true;
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "MessengerAurora");
                if (!dir.exists()) { //noinspection ResultOfMethodCallIgnored
                    dir.mkdirs();
                }
                File dst = new File(dir, displayName);
                try (OutputStream os = new FileOutputStream(dst);
                     InputStream is = new FileInputStream(srcMp4)) {
                    byte[] buf = new byte[32768];
                    int n;
                    while ((n = is.read(buf)) > 0) os.write(buf, 0, n);
                    os.flush();
                }
                return true;
            }
        } catch (Throwable t) {
            MessengerLogger.e("publishMp4ToMovies failed", t);
            return false;
        }
    }
}
