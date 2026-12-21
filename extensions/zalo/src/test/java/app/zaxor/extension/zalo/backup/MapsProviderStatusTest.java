/* SPDX-License-Identifier: GPL-3.0-or-later */
package app.zaxor.extension.zalo.backup;

import static org.junit.Assert.*;

import android.content.Context;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class MapsProviderStatusTest {
    private final Context context = RuntimeEnvironment.getApplication();

    @After public void cleanup() {
        MapsMicroG.resetForTesting();
        ZaxorPrefs.of(context).edit().remove(ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG).commit();
    }

    @Test public void pendingProviderIsNotReportedAsBound() {
        assertTrue(MapsMicroG.providerStatusSummary(context, false).contains("not checked"));
        assertTrue(MapsMicroG.providerStatusSummary(context, true).contains("chưa kiểm tra"));
        assertEquals(MapsMicroG.BridgePhase.IDLE, MapsMicroG.currentPhase());
    }

    @Test public void missingProviderReportsFallbackWithoutRetrying() {
        assertNull(MapsMicroG.getMapsContext(context));
        assertEquals(MapsMicroG.BridgePhase.CIRCUIT_OPEN, MapsMicroG.currentPhase());
        assertTrue(MapsMicroG.providerStatusSummary(context, false).contains("unavailable"));
        assertTrue(MapsMicroG.providerStatusSummary(context, true).contains("không khả dụng"));
        assertEquals(MapsMicroG.BridgePhase.CIRCUIT_OPEN, MapsMicroG.currentPhase());
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG, false).commit();
        assertFalse(MapsMicroG.providerStatusSummary(context, false).contains("MicroG"));
    }
}
