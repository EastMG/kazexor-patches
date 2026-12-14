/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketWave14ApexEngine.java
// Java / Android API 26+ / Clean-room runtime engine for Locket Wave 14 (Patches #66-#100)

package app.zaxor.extension.locket;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

/**
 * Pure clean-room runtime helper powering Locket Wave 14 power-user patches (#66–#100):
 * synced lyrics cards, smart gallery video compression budgets, Kelvin white-balance matrices,
 * organic 35mm grain, optical vignette, VIP quick-react macros, quiet-hours DND, widget mini-HUD,
 * thermal bitrate throttling, daily prompts, and per-friend archive naming.
 */
@SuppressWarnings("unused")
public final class LocketWave14ApexEngine {

    private static final String[] DAILY_PROMPTS_VI = {
            "Góc cà phê hôm nay của bạn thế nào? ☕",
            "Chụp bầu trời lúc này xem nào ☁️",
            "Món ăn ngon nhất hôm nay 🍜",
            "Một khoảnh khắc khiến bạn mỉm cười ✨",
            "Góc làm việc / học tập hiện tại 💻",
            "Bản nhạc bạn đang nghe lúc này 🎵",
            "Hoàng hôn hay đèn đêm hôm nay? 🌆"
    };

    private static final String[] DAILY_PROMPTS_EN = {
            "Show your coffee corner today ☕",
            "Snap the sky right now ☁️",
            "Best meal of the day 🍜",
            "A moment that made you smile ✨",
            "Current desk or study vibe 💻",
            "What track is playing right now? 🎵",
            "Golden hour or night lights? 🌆"
    };

    private LocketWave14ApexEngine() {
    }

    /** Renders a clean synced-lyrics glass overlay onto the bottom of a photo card. */
    public static Bitmap renderSyncedLyricsCard(Bitmap photo, String songTitle, String artist, String[] lyricLines) {
        if (photo == null || photo.getWidth() <= 0 || photo.getHeight() <= 0) return photo;
        Bitmap out = photo.copy(Bitmap.Config.ARGB_8888, true);
        Canvas c = new Canvas(out);
        int w = out.getWidth();
        int h = out.getHeight();
        int pad = Math.max(20, w / 22);
        int boxH = Math.max(120, h / 4);
        RectF box = new RectF(pad, h - boxH - pad, w - pad, h - pad);

        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(0xB80B101B);
        c.drawRoundRect(box, 24f, 24f, bg);

        Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        txt.setColor(Color.WHITE);
        txt.setTypeface(Typeface.DEFAULT_BOLD);
        txt.setTextSize(Math.max(20f, w * 0.036f));
        float y = box.top + pad * 1.15f;
        if (lyricLines != null) {
            int maxLines = Math.min(3, lyricLines.length);
            for (int i = 0; i < maxLines; i++) {
                String line = lyricLines[i] != null ? lyricLines[i].trim() : "";
                if (!line.isEmpty()) {
                    c.drawText(line, box.left + pad * 0.8f, y, txt);
                    y += txt.getTextSize() * 1.32f;
                }
            }
        }
        Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
        sub.setColor(0xFFFBBF24);
        sub.setTextSize(Math.max(16f, w * 0.026f));
        String meta = "♪ " + safeText(songTitle, "Now Playing")
                + (artist != null && !artist.trim().isEmpty() ? (" • " + artist.trim()) : "");
        c.drawText(meta, box.left + pad * 0.8f, box.bottom - pad * 0.55f, sub);
        return out;
    }

    /** Computes safe H.264 target bitrate (bps) for trimming/compressing gallery videos <= 5.2 MiB. */
    public static int computeGalleryCompressionBitrateBps(long trimDurationMs, boolean thermalThrottled) {
        long clampedMs = Math.max(1_000L, Math.min(60_000L, trimDurationMs));
        double sec = clampedMs / 1000.0d;
        long budgetBits = thermalThrottled ? 36_000_000L : 43_200_000L;
        long bps = Math.round((budgetBits / sec) - 96_000.0d);
        return (int) Math.max(480_000L, Math.min(4_000_000L, bps));
    }

    /** Computes a 4x5 ColorMatrix shifting white balance smoothly from 2500K (warm) to 8500K (cool). */
    public static float[] buildKelvinWhiteBalanceMatrix(int kelvin) {
        int k = Math.max(2500, Math.min(8500, kelvin));
        // Neutral 5500K -> delta in [-1..+1]
        float norm = (k - 5500f) / 3000f;
        float rScale = 1.0f - (norm * 0.14f);
        float bScale = 1.0f + (norm * 0.16f);
        return new float[]{
                rScale, 0f, 0f, 0f, 0f,
                0f, 1.0f, 0f, 0f, 0f,
                0f, 0f, bScale, 0f, 0f,
                0f, 0f, 0f, 1.0f, 0f
        };
    }

    /** Applies subtle organic 35mm monochrome luminance grain onto a bitmap copy. */
    public static Bitmap applyOrganicFilmGrain(Bitmap src, float strength, long seed) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return src;
        float s = Math.max(0f, Math.min(1f, strength));
        if (s <= 0.01f) return src;
        int w = src.getWidth();
        int h = src.getHeight();
        int[] px = new int[w * h];
        src.getPixels(px, 0, w, 0, 0, w, h);
        Random rng = new Random(seed);
        int amp = Math.max(4, Math.round(28f * s));
        for (int i = 0; i < px.length; i++) {
            int p = px[i];
            int n = rng.nextInt(amp * 2 + 1) - amp;
            int a = (p >>> 24) & 0xFF;
            int r = clamp255(((p >>> 16) & 0xFF) + n);
            int g = clamp255(((p >>> 8) & 0xFF) + n);
            int b = clamp255((p & 0xFF) + n);
            px[i] = (a << 24) | (r << 16) | (g << 8) | b;
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(px, 0, w, 0, 0, w, h);
        return out;
    }

    /** Draws an optical lens vignette around the perimeter of a bitmap. */
    public static Bitmap applyOpticalVignette(Bitmap src, float strength) {
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return src;
        float s = Math.max(0f, Math.min(1f, strength));
        if (s <= 0.01f) return src;
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        Canvas c = new Canvas(out);
        float cx = out.getWidth() * 0.5f;
        float cy = out.getHeight() * 0.5f;
        float radius = (float) Math.hypot(cx, cy);
        int edgeAlpha = Math.round(175f * s);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(
                cx, cy, radius,
                new int[]{Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(edgeAlpha, 0, 0, 0)},
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRect(0, 0, out.getWidth(), out.getHeight(), p);
        return out;
    }

    /** Formats compact Home Widget Mini-HUD label (HH:mm • temp). */
    public static String formatWidgetMiniHud(long epochMs, int tempCelsius, String weatherEmoji) {
        String time = new SimpleDateFormat("HH:mm", Locale.US).format(new Date(epochMs));
        String icon = (weatherEmoji != null && !weatherEmoji.trim().isEmpty()) ? weatherEmoji.trim() : "☀️";
        return time + " • " + tempCelsius + "°C " + icon;
    }

    /** Evaluates Quiet-Hours DND window supporting overnight spans (e.g. 23 -> 7). */
    public static boolean isQuietHoursActive(int currentHour, int startHour, int endHour, boolean enabled) {
        if (!enabled) return false;
        int cur = ((currentHour % 24) + 24) % 24;
        int s = ((startHour % 24) + 24) % 24;
        int e = ((endHour % 24) + 24) % 24;
        if (s == e) return true;
        if (s < e) return cur >= s && cur < e;
        return cur >= s || cur < e;
    }

    /** Returns deterministic daily photo prompt by day-of-year and locale. */
    public static String getDailyPhotoPrompt(int dayOfYear, boolean vietnamese) {
        String[] pool = vietnamese ? DAILY_PROMPTS_VI : DAILY_PROMPTS_EN;
        int idx = Math.abs(dayOfYear) % pool.length;
        return pool[idx];
    }

    /** Computes days until a friend's next birthday (0 = today). */
    public static int computeDaysUntilBirthday(int todayDayOfYear, int bdayDayOfYear, boolean leapYear) {
        int yearDays = leapYear ? 366 : 365;
        int diff = bdayDayOfYear - todayDayOfYear;
        return diff >= 0 ? diff : (diff + yearDays);
    }

    /** Formats a deterministic monthly archive ZIP filename for batch exports. */
    public static String buildMonthlyArchiveFileName(int year, int month) {
        int safeMonth = Math.max(1, Math.min(12, month));
        return String.format(Locale.US, "LocketAurora_%04d-%02d_Archive.zip", year, safeMonth);
    }

    /** Resolves safe widget corner radius in dp (8..40 dp). */
    public static int clampWidgetCornerRadiusDp(int dp) {
        return Math.max(8, Math.min(40, dp));
    }

    /** Checks whether a feature in Wave 14 is both applied and active. */
    public static boolean isWave14FeatureActive(LocketPatchFeature feature) {
        return feature != null
                && LocketPatchesSettings.isApplied(feature)
                && LocketPatchesSettings.isActive(feature);
    }

    private static String safeText(String value, String fallback) {
        return (value != null && !value.trim().isEmpty()) ? value.trim() : fallback;
    }

    private static int clamp255(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
