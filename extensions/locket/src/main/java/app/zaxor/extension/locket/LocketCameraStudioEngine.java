/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCameraStudioEngine.java
// Java / Android API 26+ / JPEG EXIF scrubber, zoom-stop normalizer, reaction parser & accent validator

package app.zaxor.extension.locket;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class LocketCameraStudioEngine {

    private LocketCameraStudioEngine() {}

    /** Keep callers' input intact. Truncated JPEGs must never be returned as scrubbed. */
    public static byte[] stripJpegMetadata(byte[] jpeg) {
        if (jpeg == null || jpeg.length < 2 || (jpeg[0] & 255) != 255 || (jpeg[1] & 255) != 216) return jpeg;
        byte[] copy = jpeg.clone();
        int size = compactJpeg(copy, copy.length);
        return size < 0 ? null : size == copy.length ? copy : Arrays.copyOf(copy, size);
    }

    /** The encoder owns this buffer. Compact it in place before the only destination write. */
    static final class JpegBuffer extends ByteArrayOutputStream {
        private int limit = Integer.MAX_VALUE;
        private boolean exceeded;

        static JpegBuffer uploadTrial() {
            JpegBuffer buffer = new JpegBuffer();
            buffer.limit = 900 * 1024;
            return buffer;
        }

        // Bitmap.compress can keep emitting chunks after the trial has been rejected.
        private boolean accept(int length) {
            if (exceeded || length > limit - count) {
                exceeded = true;
                return false;
            }
            if (limit != Integer.MAX_VALUE && count + length > buf.length && buf.length > limit / 2) {
                buf = Arrays.copyOf(buf, limit);
            }
            return true;
        }

        @Override public synchronized void write(int value) {
            if (accept(1)) super.write(value);
        }

        @Override public synchronized void write(byte[] data, int offset, int length) {
            if (offset < 0 || length < 0 || offset > data.length - length) {
                throw new IndexOutOfBoundsException();
            }
            if (accept(length)) super.write(data, offset, length);
        }

        boolean exceededBudget() {
            return exceeded;
        }

        void restartAtHostQuality() {
            reset();
            limit = Integer.MAX_VALUE;
            exceeded = false;
        }

        boolean writeScrubbed(OutputStream destination) {
            return writeResult(destination, true);
        }

        boolean writeResult(OutputStream destination, boolean scrub) {
            if (exceeded) return false;
            int size = scrub ? compactJpeg(buf, count) : count;
            if (size < 0) return false;
            try {
                destination.write(buf, 0, size);
                return true;
            } catch (IOException failure) {
                // A partially written image cannot be safely retried on the same stream.
                return false;
            }
        }
    }

    private static int compactJpeg(byte[] bytes, int size) {
        if (size < 4 || (bytes[0] & 255) != 0xff || (bytes[1] & 255) != 0xd8) return -1;
        int pos = 2;
        int start = 0;
        int written = 0;
        boolean scan = false;
        while (pos < size) {
            if (scan) {
                while (pos < size && (bytes[pos] & 255) != 0xff) pos++;
            }
            if (pos >= size || (bytes[pos] & 255) != 0xff) return -1;
            int markerStart = pos;
            while (pos < size && (bytes[pos] & 255) == 0xff) pos++;
            if (pos >= size) return -1;
            int marker = bytes[pos++] & 255;
            if (scan && (marker == 0 || (marker >= 0xd0 && marker <= 0xd7))) continue;
            if (marker == 0xd9) {
                System.arraycopy(bytes, start, bytes, written, pos - start);
                return written + pos - start;
            }
            if (marker == 0x01) continue;
            if (marker == 0 || (marker >= 0xd0 && marker <= 0xd8) || size - pos < 2) return -1;
            int length = ((bytes[pos] & 255) << 8) | (bytes[pos + 1] & 255);
            if (length < 2 || length > size - pos) return -1;
            pos += length;
            if (marker == 0xe1 || marker == 0xed || marker == 0xfe) {
                System.arraycopy(bytes, start, bytes, written, markerStart - start);
                written += markerStart - start;
                start = pos;
            }
            // DNL can occur within a scan. Other variable-length markers start a new segment.
            scan = marker == 0xda || (scan && marker == 0xdc);
        }
        return -1;
    }

    public static List<Float> parseZoomStops(String csv) {
        List<Float> out = new ArrayList<>();
        if (csv != null) {
            for (String token : csv.split("[,;\\s]+")) {
                if (token.isEmpty()) continue;
                try {
                    float val = Float.parseFloat(token.replace("x", "").replace("X", ""));
                    if (val >= 0.5f && val <= 10.0f && !out.contains(val)) {
                        out.add(val);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (out.isEmpty()) {
            out.add(0.5f);
            out.add(1.0f);
            out.add(2.0f);
            out.add(3.0f);
            out.add(5.0f);
        }
        return out;
    }

    public static List<String> parseQuickReactions(String csv) {
        List<String> out = new ArrayList<>();
        if (csv != null) {
            for (String token : csv.split(",")) {
                String trimmed = token.trim();
                if (!trimmed.isEmpty() && out.size() < 8) {
                    out.add(trimmed);
                }
            }
        }
        if (out.isEmpty()) {
            out.add("❤️");
            out.add("🔥");
            out.add("😂");
            out.add("😍");
        }
        return out;
    }

    public static String normalizeAccentHex(String raw) {
        if (raw == null) return "#FFB800";
        String clean = raw.trim().toUpperCase(Locale.ROOT);
        if (!clean.startsWith("#")) clean = "#" + clean;
        return clean.matches("^#[0-9A-F]{6}$") ? clean : "#FFB800";
    }
}
