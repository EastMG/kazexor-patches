// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.spotify;

import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class PodcastSegmentsTest {
    private static final String ID = "abcdefghijklmnopqrstuv";
    private static final String DATA = "[{\"videoID\":\"" + ID + "\",\"segments\":["
            + "{\"category\":\"sponsor\",\"actionType\":\"skip\",\"videoDuration\":600,\"segment\":[10,20]}]}]";

    @Test public void requireAnEpisodeNotATrack() throws Exception {
        assertEquals(ID, PodcastSegments.episode("spotify:episode:" + ID));
        assertEquals(ID, PodcastSegments.episode("https://open.spotify.com/episode/" + ID + "?si=123"));
        assertNull(PodcastSegments.episode("spotify:track:" + ID));
        assertNull(PodcastSegments.episode("spotify:episode:bad"));
        assertNull(PodcastSegments.episode(null));
        assertEquals("ba78", PodcastSegments.prefix("abc"));
    }

    @Test public void optInAndPause() {
        SpotifySettings.resetForTests();
        try {
            SpotifyPatchFeature feature = SpotifyPatchFeature.PODCAST_SPONSORS;
            assertFalse(SpotifySettings.isApplied(feature));
            SpotifySettings.markApplied(feature.id);
            assertFalse(SpotifySettings.isFeatureActive(feature));
            SpotifySettings.setFeatureToggledOn(feature, true);
            assertTrue(SpotifySettings.isFeatureActive(feature));
            SpotifySettings.setMasterPaused(true);
            assertFalse(SpotifySettings.isFeatureActive(feature));
        } finally { SpotifySettings.resetForTests(); }
    }

    @Test public void respectBoundariesAndDoNotRepeat() throws Exception {
        List<long[]> spans = PodcastSegments.parse(DATA, ID, 600000);
        assertEquals(1, spans.size());
        assertEquals(-1, PodcastSegments.target(spans, 9999, -1));
        assertEquals(20000, PodcastSegments.target(spans, 10000, -1));
        assertEquals(20000, PodcastSegments.target(spans, 19999, -1));
        assertEquals(-1, PodcastSegments.target(spans, 20000, -1));
        assertEquals(-1, PodcastSegments.target(spans, 13000, 20000));
    }

    @Test public void ignoreMismatchedAndInvalidSegments() throws Exception {
        for (String bad : new String[] {"[]", DATA.replace(ID, "other"), DATA.replace("sponsor","intro"),
                DATA.replace("skip","mute"), DATA.replace("600","604"), DATA.replace("600","0"),
                DATA.replace("10,20","-1,10"), DATA.replace("10,20","40,10"), DATA.replace("10,20","10,601")}) {
            assertTrue(PodcastSegments.parse(bad, ID, 600000).isEmpty());
        }
    }
}
