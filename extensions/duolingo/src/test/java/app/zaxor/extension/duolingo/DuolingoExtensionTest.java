/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/duolingo/src/test/java/app/zaxor/extension/duolingo/DuolingoExtensionTest.java

package app.zaxor.extension.duolingo;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DuolingoExtensionTest {

    @Before
    public void setUp() {
        DuolingoSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(DuolingoSettings.isFloatingPillEnabled());
        assertFalse(DuolingoSettings.isApplied(DuolingoPatchFeature.TELEMETRY_SHIELD));
        assertFalse(DuolingoSettings.isActive(DuolingoPatchFeature.TELEMETRY_SHIELD));
        DuolingoSettings.markApplied(DuolingoPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(DuolingoSettings.isApplied(DuolingoPatchFeature.TELEMETRY_SHIELD));
        assertTrue(DuolingoSettings.isActive(DuolingoPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void studyStudioClampsScriptMagnifierGainAndEnforcesSection22() {
        assertEquals(100, DuolingoStudyStudio.clampScriptScalePercent(80));
        assertEquals(135, DuolingoStudyStudio.clampScriptScalePercent(135));
        assertEquals(145, DuolingoStudyStudio.clampScriptScalePercent(190));

        assertEquals(300, DuolingoStudyStudio.clampGainMb(100));
        assertEquals(600, DuolingoStudyStudio.clampGainMb(600));
        assertEquals(800, DuolingoStudyStudio.clampGainMb(1200));
        assertEquals("\u23F1 20:00", DuolingoStudyStudio.formatPomodoroClock(1200));
        assertTrue(DuolingoStudyStudio.isStudySessionActivityClass("com.duolingo.session.SessionActivity"));
        assertFalse(DuolingoStudyStudio.isStudySessionActivityClass("com.duolingo.home.HomeActivity"));

        assertFalse(DuolingoHooks.resolveInputModeToggle(true, false));
        DuolingoSettings.markApplied(DuolingoPatchFeature.AUTO_FOCUS_KEYBOARD_STUDY.id);
        assertFalse("AUTO_FOCUS_KEYBOARD_STUDY must default OFF until user enables it",
                DuolingoHooks.resolveInputModeToggle(true, false));

        for (DuolingoPatchFeature f : DuolingoPatchFeature.values()) {
            String low = f.name().toLowerCase();
            assertFalse("Section 22: zero Super/Max/Hearts/Energy bypasses allowed",
                    low.contains("unlimited_hearts") || low.contains("unlock_super") || low.contains("unlock_max"));
        }
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = DuolingoLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(DuolingoLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(DuolingoLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }
}
