package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import static io.github.minsuho.taczport.gun.ChargedTrigger.Profile.RHINO_357;
import static io.github.minsuho.taczport.gun.ChargedTrigger.Profile.TAURUS_500;
import static io.github.minsuho.taczport.gun.ChargedTrigger.Profile.TAURUS_943;
import static org.junit.jupiter.api.Assertions.*;

class ChargedTriggerTest {
    @Test
    void taurusWaitsForDrawAndRetainsOnlyTheUndecayedChargeOnShortRepress() {
        var trigger = new ChargedTrigger();
        trigger.reset(0, TAURUS_500);
        trigger.press();
        assertFalse(trigger.tick(9, TAURUS_500, true, true));
        assertEquals(0, trigger.progress());
        assertFalse(trigger.tick(10, TAURUS_500, true, true));
        assertFalse(trigger.tick(11, TAURUS_500, true, true));
        assertEquals(2, trigger.progress());
        assertTrue(trigger.charging());
        assertFalse(trigger.tick(12, TAURUS_500, false, true));
        assertFalse(trigger.charging());
        assertEquals(1, trigger.progress());
        trigger.press();
        for (int tick = 13; tick <= 15; tick++) {
            assertFalse(trigger.tick(tick, TAURUS_500, true, true));
        }
        assertTrue(trigger.tick(16, TAURUS_500, true, true));
        assertFalse(trigger.charging());
        assertEquals(0, trigger.progress());
        for (int tick = 17; tick <= 45; tick++) {
            assertFalse(trigger.tick(tick, TAURUS_500, true, true));
        }
    }

    @Test
    void taurusCannotChargeWhileCoolingAndNeedsAFreshPressAfterCancellation() {
        var trigger = new ChargedTrigger();
        trigger.reset(0, TAURUS_500);
        trigger.press();
        for (int tick = 10; tick < 14; tick++) {
            assertFalse(trigger.tick(tick, TAURUS_500, true, true));
        }
        assertTrue(trigger.tick(14, TAURUS_500, true, true));
        assertFalse(trigger.tick(15, TAURUS_500, false, true));
        trigger.press();
        trigger.acknowledgeShot(16, TAURUS_500);
        for (int tick = 16; tick < 26; tick++) {
            assertFalse(trigger.tick(tick, TAURUS_500, true, true));
            assertEquals(0, trigger.progress());
        }
        assertFalse(trigger.tick(26, TAURUS_500, true, true));
        assertFalse(trigger.tick(27, TAURUS_500, true, true));
        assertEquals(2, trigger.progress());
        trigger.cancel(); // Reload, focus loss, or a slot change cancels the active press.
        for (int tick = 28; tick <= 34; tick++) {
            assertFalse(trigger.tick(tick, TAURUS_500, true, true));
            assertEquals(0, trigger.progress());
        }
        trigger.press();
        assertFalse(trigger.tick(35, TAURUS_500, true, false));
        assertEquals(0, trigger.progress());
        trigger.reset(36, TAURUS_500); // A new equipment session discards the old press.
        assertFalse(trigger.tick(48, TAURUS_500, true, true));
        assertEquals(0, trigger.progress());
    }

    @Test
    void taurus943NeedsTwoTicksAndAFreshPressAfterOneApprovedShot() {
        var trigger = new ChargedTrigger();
        trigger.reset(0, TAURUS_943);
        trigger.press();
        assertFalse(trigger.tick(6, TAURUS_943, true, true));
        assertFalse(trigger.tick(7, TAURUS_943, true, true));
        assertEquals(1, trigger.progress());
        assertFalse(trigger.tick(8, TAURUS_943, false, true));
        assertEquals(0, trigger.progress());
        trigger.press();
        assertFalse(trigger.tick(9, TAURUS_943, true, true));
        assertTrue(trigger.tick(10, TAURUS_943, true, true));
        assertEquals(0, trigger.progress());
        for (int tick = 11; tick <= 20; tick++) {
            assertFalse(trigger.tick(tick, TAURUS_943, true, true));
        }
        trigger.tick(21, TAURUS_943, false, true);
        trigger.press();
        trigger.acknowledgeShot(21, TAURUS_943);
        assertFalse(trigger.tick(26, TAURUS_943, true, true));
        assertEquals(0, trigger.progress());
        assertFalse(trigger.tick(27, TAURUS_943, true, true));
        trigger.cancel();
        assertFalse(trigger.tick(28, TAURUS_943, true, true));
        trigger.reset(29, TAURUS_943);
        assertFalse(trigger.tick(36, TAURUS_943, true, true));
    }

    @Test
    void rhinoKeepsThreeChargeTicksAndItsOwnSixTickCooldown() {
        var trigger = new ChargedTrigger();
        trigger.reset(0, RHINO_357);
        trigger.press();
        assertFalse(trigger.tick(1, RHINO_357, true, true));
        assertFalse(trigger.tick(2, RHINO_357, true, true));
        assertTrue(trigger.tick(3, RHINO_357, true, true));
        trigger.tick(4, RHINO_357, false, true);
        trigger.press();
        assertFalse(trigger.tick(8, RHINO_357, true, true));
        assertEquals(0, trigger.progress());
        assertFalse(trigger.tick(9, RHINO_357, true, true));
        assertFalse(trigger.tick(10, RHINO_357, true, true));
        assertTrue(trigger.tick(11, RHINO_357, true, true));
    }
}
