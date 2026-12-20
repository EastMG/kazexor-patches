/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorManager;
import android.view.Surface;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.SensorEventBuilder;
import org.robolectric.shadows.ShadowSensor;
import org.robolectric.shadows.ShadowSensorManager;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {33, 35, 36})
public class LocketHorizonTest {
    private ActivityController<Activity> controller;
    private LocketViewfinderOverlay overlay;
    private ShadowSensorManager manager;
    private Sensor sensor;

    @Before public void setup() {
        LocketSettings.resetAllForTests();
        controller = Robolectric.buildActivity(Activity.class).setup();
        Activity activity = controller.get();
        manager = shadowOf(activity.getSystemService(SensorManager.class));
        sensor = ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER);
        manager.addSensor(sensor);
        LocketSettings.markApplied(LocketPatchFeature.SELFIE_FLASH.id);
        LocketSettings.setEnabled(LocketPatchFeature.SELFIE_FLASH, true);
        LocketSettings.markApplied(LocketPatchFeature.GRID_HORIZON.id);
        grid(true);
        overlay = activity.getWindow().getDecorView().findViewWithTag("kazexor_locket_vf_overlay");
        overlay.layout(0, 0, 400, 400);
    }

    @After public void teardown() {
        shadowOf(overlay.getDisplay()).setRotation(Surface.ROTATION_0);
        controller.pause().stop().destroy();
        LocketSettings.resetAllForTests();
    }

    private void grid(boolean enabled) {
        LocketSettings.setEnabled(LocketPatchFeature.GRID_HORIZON, enabled);
        LocketViewfinderOverlay.syncForActivity(controller.get());
    }

    private void sample(float x, float y) {
        SensorEvent event = SensorEventBuilder.newBuilder()
                .setSensor(sensor).setValues(new float[]{x, y, 0}).build();
        overlay.onSensorChanged(event);
    }

    private static final class Lines extends Canvas {
        int count;
        int lastColor;
        @Override public void drawLine(float x, float y, float endX, float endY, Paint paint) {
            count++;
            lastColor = paint.getColor();
        }
    }

    private Lines draw() {
        Lines lines = new Lines();
        overlay.draw(lines);
        return lines;
    }

    @Test public void missingOrUnusableSamplesKeepOnlyGrid() {
        assertEquals(4, draw().count);
        sample(0, 9.8f);
        assertEquals(5, draw().count);
        sample(0.01f, 0.02f);
        assertEquals(4, draw().count);
        sample(Float.NaN, 9);
        assertEquals(4, draw().count);
        sample(1, Float.POSITIVE_INFINITY);
        assertEquals(4, draw().count);
    }

    @Test public void displayRotationReinterpretsLastSample() {
        float[][] samples = {{0, 9.8f}, {9.8f, 0}, {0, -9.8f}, {-9.8f, 0}};
        for (int i = 0; i < samples.length; i++) {
            sample(samples[i][0], samples[i][1]);
            shadowOf(overlay.getDisplay()).setRotation(i);
            assertEquals(0xFF10B981, draw().lastColor);
            shadowOf(overlay.getDisplay()).setRotation((i + 1) % 4);
            assertEquals(0xCCFFB800, draw().lastColor);
        }
    }

    @Test public void fillLightDoesNotKeepOldReadingsAlive() {
        assertTrue(manager.hasListener(overlay));
        sample(0, 9);
        grid(false);
        assertFalse(manager.hasListener(overlay));
        sample(1, 8);
        grid(true);
        assertEquals(4, draw().count);
        sample(0, 9);
        assertEquals(5, draw().count);
        LocketViewfinderOverlay.onPause(controller.get());
        assertFalse(manager.hasListener(overlay));
        grid(true);
        overlay = controller.get().getWindow().getDecorView().findViewWithTag("kazexor_locket_vf_overlay");
    }
}
