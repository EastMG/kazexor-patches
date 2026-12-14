/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/hypic/src/test/java/app/zaxor/extension/hypic/HypicExtensionTest.java

package app.zaxor.extension.hypic;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class HypicExtensionTest {

    @Before
    public void setUp() {
        HypicSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(HypicSettings.isFloatingPillEnabled());
        assertFalse(HypicSettings.isApplied(HypicPatchFeature.TELEMETRY_SHIELD));
        assertFalse(HypicSettings.isActive(HypicPatchFeature.TELEMETRY_SHIELD));
        HypicSettings.markApplied(HypicPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(HypicSettings.isApplied(HypicPatchFeature.TELEMETRY_SHIELD));
        assertTrue(HypicSettings.isActive(HypicPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = HypicLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(HypicLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(HypicLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }
}
