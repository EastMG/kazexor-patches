/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/test/java/app/zaxor/extension/booking/BookingExtensionTest.java

package app.zaxor.extension.booking;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BookingExtensionTest {

    @Before
    public void setUp() {
        BookingSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(BookingSettings.isFloatingPillEnabled());
        assertFalse(BookingSettings.isApplied(BookingPatchFeature.TELEMETRY_SHIELD));
        assertFalse(BookingSettings.isActive(BookingPatchFeature.TELEMETRY_SHIELD));
        BookingSettings.markApplied(BookingPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(BookingSettings.isApplied(BookingPatchFeature.TELEMETRY_SHIELD));
        assertTrue(BookingSettings.isActive(BookingPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerStripsBookingProprietaryTrackersAndPreservesDates() {
        String raw = "https://www.booking.com/hotel/vn/rex.html?aid=304142&label=gen173nr&sid=998877"
                + "&srpvid=abcd1234&chal_t=170000&force_referer=https%3A%2F%2Fgoogle.com"
                + "&checkin=2026-12-20&checkout=2026-12-23&group_adults=2&utm_source=share";
        String clean = BookingLinkSanitizer.sanitizeUrl(raw);
        assertEquals("https://www.booking.com/hotel/vn/rex.html?checkin=2026-12-20&checkout=2026-12-23&group_adults=2", clean);
        assertTrue(BookingLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(BookingLinkSanitizer.isSuspiciousPhishingUrl("https://www.booking.com/hotel/vn/rex.html"));
    }

    @Test
    public void travelStudioComputes35CurrenciesTaxesAndRoomUnitsOffline() {
        assertEquals(35, BookingTravelStudio.getSupportedCurrencyCount());
        BookingTravelStudio.StayQuote quote =
                BookingTravelStudio.computeTotalStay(3, 100.0, 10.0, 5.0, 4.0, 6.0);
        assertEquals(300.0, quote.baseRoomTotal, 0.001);
        assertEquals(45.0, quote.percentageTaxTotal, 0.001);
        assertEquals(30.0, quote.flatFeeTotal, 0.001);
        assertEquals(375.0, quote.grandTotal, 0.001);
        assertEquals(125.0, quote.effectiveNightlyRate, 0.001);
        assertEquals(25.0, quote.taxAndFeeDeltaPct, 0.001);

        assertEquals(301.389, BookingTravelStudio.sqmToSqft(28.0), 0.01);
        assertEquals(28.0, BookingTravelStudio.sqftToSqm(BookingTravelStudio.sqmToSqft(28.0)), 0.001);
        assertEquals(6.2137, BookingTravelStudio.kmToMiles(10.0), 0.01);
        assertTrue(BookingCurrencyAndPaymentGuardChecks());
    }

    private boolean BookingCurrencyAndPaymentGuardChecks() {
        assertTrue(BookingRuntime.isPaymentOrSecurityProtectedClassName("com.booking.webview.PaymentWebViewActivity"));
        assertTrue(BookingRuntime.isPaymentOrSecurityProtectedClassName("com.stripe.android.stripe3ds2.views.ChallengeActivity"));
        assertTrue(BookingRuntime.isPaymentOrSecurityProtectedClassName("com.booking.PayNowWebViewActivity"));
        assertFalse(BookingRuntime.isPaymentOrSecurityProtectedClassName("com.booking.survey.gizmo.GizmoWebViewActivity"));
        assertFalse(BookingRuntime.isPaymentOrSecurityProtectedClassName("com.booking.sharing.MinimalistShareActivity"));
        double vnd = BookingTravelStudio.convertCurrency(100.0, "USD", "VND", 0.0);
        assertTrue(vnd > 2_000_000.0);
        return true;
    }
}
