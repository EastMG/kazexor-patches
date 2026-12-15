/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.spotify;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;

final class PodcastSegments {
    private static final Pattern EPISODE = Pattern.compile(
            "^(?:spotify:episode:|https://open[.]spotify[.]com/episode/)([a-zA-Z0-9]{22})(?:[?][^#]*)?$");

    private PodcastSegments() {}

    static String episode(String raw) {
        if (raw == null) return null;
        Matcher m = EPISODE.matcher(raw);
        return m.matches() ? m.group(1) : null;
    }

    static String prefix(String id) throws Exception {
        byte[] h = MessageDigest.getInstance("SHA-256").digest(id.getBytes(StandardCharsets.UTF_8));
        return String.format(Locale.US, "%02x%02x", h[0] & 255, h[1] & 255);
    }

    private static BigDecimal milliseconds(double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0 || seconds > Long.MAX_VALUE / 1000L) return null;
        return BigDecimal.valueOf(seconds).movePointRight(3);
    }

    static List<long[]> parse(String response, String id, long length) throws Exception {
        List<long[]> out = new ArrayList<>();
        if (length <= 0) return out;
        BigDecimal duration = BigDecimal.valueOf(length);
        JSONArray rows = new JSONArray(response);
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row == null || !id.equals(row.optString("videoID"))) continue;
            JSONArray parts = row.optJSONArray("segments");
            if (parts == null) continue;
            for (int n = 0; n < parts.length() && out.size() < 100; n++) {
                JSONObject part = parts.optJSONObject(n);
                if (part == null || !"sponsor".equals(part.optString("category"))
                        || !"skip".equals(part.optString("actionType"))) continue;
                BigDecimal reported = milliseconds(part.optDouble("videoDuration", -1));
                if (reported == null || reported.signum() <= 0
                        || reported.subtract(duration).abs().compareTo(BigDecimal.valueOf(2000)) > 0) continue;
                JSONArray span = part.optJSONArray("segment");
                if (span == null || span.length() != 2) continue;
                BigDecimal start = milliseconds(span.optDouble(0, -1));
                BigDecimal end = milliseconds(span.optDouble(1, -1));
                if (start == null || end == null || end.compareTo(start) <= 0 || end.compareTo(duration) > 0
                        || end.subtract(start).compareTo(BigDecimal.valueOf(600000)) > 0) continue;
                long from = start.setScale(0, RoundingMode.HALF_UP).longValueExact();
                long to = end.setScale(0, RoundingMode.HALF_UP).longValueExact();
                if (from < to) out.add(new long[]{from, to});
            }
        }
        return out;
    }

    static long target(List<long[]> spans, long position, long previous) {
        long end = -1;
        for (long[] span : spans) {
            if (position >= span[0] && position < span[1]) end = Math.max(end, span[1]);
        }
        return end == previous ? -1 : end;
    }

    static String lookup(String id) throws Exception {
        URL url = new URL("https://sponsor.ajay.app/api/skipSegments/" + prefix(id)
                + "?service=Spotify&category=sponsor&actionType=skip");
        HttpsURLConnection http = (HttpsURLConnection) url.openConnection();
        try {
            http.setInstanceFollowRedirects(false);
            http.setConnectTimeout(4000);
            http.setReadTimeout(5000);
            http.setUseCaches(false);
            http.setRequestProperty("User-Agent", "KazeXor-Podcast/1");
            int status = http.getResponseCode();
            if (status == 404) return "[]";
            if (status != 200) throw new IOException("SponsorBlock unavailable");
            try (InputStream input = http.getInputStream();
                 ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                byte[] block = new byte[4096];
                int count;
                while ((count = input.read(block)) != -1) {
                    if (bytes.size() + count > 262144) throw new IOException("Response too large");
                    bytes.write(block, 0, count);
                }
                return bytes.toString("UTF-8");
            }
        } finally {
            http.disconnect();
        }
    }
}
