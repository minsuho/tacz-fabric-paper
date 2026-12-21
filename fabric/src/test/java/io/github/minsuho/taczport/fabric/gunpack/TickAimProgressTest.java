package io.github.minsuho.taczport.fabric.gunpack;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TickAimProgressTest {
    private static final float TOLERANCE = 1e-6f;

    @Test
    void usesThePreviousTickAndMillisecondElapsedPlusOne() {
        var aim = new TickAimProgress();
        aim.tick(0, false, .2f);
        aim.tick(50, true, .2f);
        assertEquals(0f, aim.sample(0f));
        assertEquals(.1275f, aim.sample(.5f), TOLERANCE);
        assertEquals(.255f, aim.sample(1f), TOLERANCE);
        aim.tick(87, true, .2f);
        assertEquals(.255f, aim.sample(0f), TOLERANCE);
        assertEquals(.445f, aim.sample(1f), TOLERANCE);
    }

    @Test
    void reversesFromCurrentProgressAndUsesTheCurrentAttachmentDuration() {
        var aim = new TickAimProgress();
        aim.tick(0, false, .2f);
        aim.tick(50, true, .2f);
        aim.tick(100, true, .2f);
        aim.tick(150, false, .3f);
        assertEquals(.51f, aim.sample(0f), TOLERANCE);
        assertEquals(.425f, aim.sample(.5f), TOLERANCE);
        aim.tick(200, true, .1f);
        assertEquals(.34f, aim.sample(0f), TOLERANCE);
        assertEquals(.85f, aim.sample(1f), TOLERANCE);
    }

    @Test
    void resetsTheHeldItemSeparatelyFromTheSessionClock() {
        var aim = new TickAimProgress();
        aim.tick(0, false, 0f);
        aim.tick(50, true, 0f);
        assertEquals(1f, aim.sample(1f));
        aim.clearProgress();
        assertEquals(0f, aim.sample(.5f));
        aim.tick(100, true, .2f);
        assertEquals(.255f, aim.sample(1f), TOLERANCE);
        aim.reset();
        aim.tick(100_000, true, .2f);
        assertEquals(.005f, aim.sample(1f), TOLERANCE);
    }
}
