package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeadshotTest {
    @Test
    void usesStrictForgeEyeHeightBounds() {
        double eye = 1.74f;
        assertTrue(Headshot.withinEyeBand(eye, eye));
        assertTrue(Headshot.withinEyeBand(Math.nextUp(eye - 0.25), eye));
        assertTrue(Headshot.withinEyeBand(Math.nextDown(eye + 0.25), eye));
        assertFalse(Headshot.withinEyeBand(eye - 0.25, eye));
        assertFalse(Headshot.withinEyeBand(eye + 0.25, eye));
        assertFalse(Headshot.withinEyeBand(1.2, eye));
        assertFalse(Headshot.withinEyeBand(Double.NaN, eye));
    }
}
