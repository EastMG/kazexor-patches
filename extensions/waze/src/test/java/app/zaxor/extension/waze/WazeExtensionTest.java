/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/test/java/app/zaxor/extension/waze/WazeExtensionTest.java

package app.zaxor.extension.waze;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class WazeExtensionTest {

    @Before
    public void setUp() {
        WazeSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(WazeSettings.isFloatingPillEnabled());
        assertFalse(WazeSettings.isApplied(WazePatchFeature.TELEMETRY_SHIELD));
        assertFalse(WazeSettings.isActive(WazePatchFeature.TELEMETRY_SHIELD));
        WazeSettings.markApplied(WazePatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(WazeSettings.isApplied(WazePatchFeature.TELEMETRY_SHIELD));
        assertTrue(WazeSettings.isActive(WazePatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerConvertsWazeLinksToUniversalGeoUriAndStripsTrackers() {
        String clean = WazeLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(WazeLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(WazeLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));

        String geo = WazeLinkSanitizer.toGeoUriOrNull("https://waze.com/ul?ll=10.7769,106.7009&navigate=yes&utm_source=share");
        assertEquals("geo:10.7769,106.7009?q=10.7769,106.7009", geo);

        String geoEncoded = WazeLinkSanitizer.toGeoUriOrNull("https://ul.waze.com/ul?ll=21.028511%2C105.854165&q=Hoan+Kiem");
        assertEquals("geo:21.028511,105.854165?q=21.028511,105.854165(Hoan Kiem)", geoEncoded);

        assertNull(WazeLinkSanitizer.toGeoUriOrNull("https://waze.com/live-map"));
    }

    @Test
    public void windshieldHudComputesMirrorScaleThermalThresholdAndBurnInShift() {
        assertEquals(-1.0f, WazeWindshieldHudOverlay.mirrorScaleX(true), 0.001f);
        assertEquals(1.0f, WazeWindshieldHudOverlay.mirrorScaleX(false), 0.001f);
        assertFalse(WazeWindshieldHudOverlay.isThermalOverheat(WazeWindshieldHudOverlay.tenthsToCelsius(429)));
        assertTrue(WazeWindshieldHudOverlay.isThermalOverheat(WazeWindshieldHudOverlay.tenthsToCelsius(430)));
        assertEquals("NE", WazeWindshieldHudOverlay.cardinalHeading(45f));

        int[] shift = WazeWindshieldHudOverlay.computePixelShiftOffsets(2L, 6);
        assertEquals(6, shift[0]);
        assertEquals(6, shift[1]);
    }
}
