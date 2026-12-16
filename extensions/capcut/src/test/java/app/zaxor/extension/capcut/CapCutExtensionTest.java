/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.capcut;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class CapCutExtensionTest {

    @Before
    public void setUp() {
        CapCutSettings.clearTestState();
    }

    @Test
    public void catalogHas22UniqueFeaturesAndStrictIsAppliedGating() {
        assertEquals(52, CapCutPatchFeature.values().length);
        assertFalse(CapCutHooks.shouldSkipSplashAd());
        CapCutSettings.markApplied(CapCutPatchFeature.SPLASH_AD_SKIPPER.id);
        assertTrue(CapCutHooks.shouldSkipSplashAd());
        assertFalse(CapCutHooks.shouldDisableDefaultEpilogue());
        assertFalse(CapCutHooks.shouldBypassWatermarkCheck());
        assertTrue(CapCutHooks.filterEpilogueEnabled(true));
        CapCutSettings.markApplied(CapCutPatchFeature.CLEAN_ENDING_GUARD.id);
        assertTrue(CapCutHooks.shouldDisableDefaultEpilogue());
        assertTrue(CapCutHooks.shouldBypassWatermarkCheck());
        assertFalse(CapCutHooks.filterEpilogueEnabled(true));
    }

    @Test
    public void linkSanitizerStripsByteDanceTrackersAndFlagsPunycode() {
        String raw = "https://www.capcut.com/t/Zs8abc123/?utm_source=copy&tt_from=copy&share_id=99&lang=vi";
        assertEquals("https://www.capcut.com/t/Zs8abc123/?lang=vi", CapCutLinkSanitizer.sanitizeUrl(raw));
        assertTrue(CapCutLinkSanitizer.isSuspiciousPhishingUrl("https://xn--capct-9va.com/template"));
        assertFalse(CapCutLinkSanitizer.isSuspiciousPhishingUrl("https://www.capcut.com/"));
        String shared = "Check template https://www.capcut.com/t/Zs8abc123/?utm_source=copy&share_id=99&lang=vi now!";
        assertEquals("Check template https://www.capcut.com/t/Zs8abc123/?lang=vi now!",
                CapCutLinkSanitizer.sanitizeUrlsInText(shared));
    }

    @Test
    public void appLockRelockDecisionIsFailClosed() {
        assertFalse(CapCutAppLock.shouldRelock(false, true, 1000L, 99999L, 60000L));
        assertTrue(CapCutAppLock.shouldRelock(true, true, 0L, 1000L, 60000L));
        assertFalse(CapCutAppLock.shouldRelock(true, false, 1000L, 30000L, 60000L));
        assertTrue(CapCutAppLock.shouldRelock(true, false, 1000L, 70000L, 60000L));
    }

    @Test
    public void updateLoginAndVpnHooksRespectStrictIsAppliedGating() {
        assertFalse(CapCutHooks.shouldBlockInAppUpdate());
        assertFalse(CapCutHooks.shouldBlockLoginPrompts());
        assertEquals(System.getProperty("java.version"), CapCutHooks.filterProxySystemProperty("java.version"));

        CapCutSettings.markApplied(CapCutPatchFeature.IN_APP_UPDATE_BLOCKER.id);
        CapCutSettings.markApplied(CapCutPatchFeature.LOGIN_PROMPT_BLOCKER.id);
        CapCutSettings.markApplied(CapCutPatchFeature.VPN_PROXY_COMPATIBILITY.id);
        CapCutSettings.markApplied(CapCutPatchFeature.UNSAFE_PACKAGE_MODAL_BLOCKER.id);
        CapCutSettings.markApplied(CapCutPatchFeature.FUNCTIONAL_HOSTS_ALLOWLIST.id);

        assertTrue(CapCutHooks.shouldBlockInAppUpdate());
        assertTrue(CapCutHooks.shouldBlockLoginPrompts());
        assertTrue(CapCutHooks.shouldBlockUnsafePackageModal());
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("editor-api.capcutapi.com"));
        assertTrue(CapCutHooks.shouldAllowFunctionalHost("feed-api.capcutapi.com"));
        assertFalse(CapCutHooks.shouldAllowFunctionalHost("tracker.evil-ads.example"));
        assertNull(CapCutHooks.filterProxySystemProperty("http.proxyHost"));
        assertNull(CapCutHooks.filterProxySystemProperty("https.proxyPort"));
        assertFalse(CapCutHooks.filterNetworkTransport(null, android.net.NetworkCapabilities.TRANSPORT_VPN));
    }
}
