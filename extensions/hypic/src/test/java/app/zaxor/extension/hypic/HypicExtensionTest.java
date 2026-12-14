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

    @Test
    public void proUnlockerUpgradeSuppressorAndReinstallGuardRespectIsAppliedGating() {
        assertFalse(HypicHooks.shouldUnlockPremium());
        assertFalse(HypicHooks.shouldHideUpgradePromotions());
        assertFalse(HypicHooks.shouldBlockReinstallPrompt());

        HypicSettings.markApplied(HypicPatchFeature.UNLOCK_PRO_STUDIO.id);
        HypicSettings.markApplied(HypicPatchFeature.HIDE_UPGRADE_PROMOTIONS.id);
        HypicSettings.markApplied(HypicPatchFeature.REMOVE_REINSTALL_PROMPT.id);

        assertTrue(HypicHooks.shouldUnlockPremium());
        assertTrue(HypicHooks.shouldHideUpgradePromotions());
        assertTrue(HypicHooks.shouldBlockReinstallPrompt());
        assertTrue(HypicHooks.emptyPayList().isEmpty());
        assertTrue(HypicRuntime.shouldFilterResourceName("plansAndBillingsLayout"));
        assertTrue(HypicRuntime.shouldFilterResourceName("subscribeEntranceContainer"));
        assertTrue(HypicRuntime.shouldFilterText("Plans & billing"));
        assertTrue(HypicRuntime.shouldFilterText("Try Pro Free Trial"));
        assertFalse(HypicRuntime.shouldFilterText("Hypic X0R"));
    }
}
