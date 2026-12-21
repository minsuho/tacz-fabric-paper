package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LockedEmptyMinigunConfirmationTest {
    private static final GunType MINIGUN = GunType.minigun(AmmoType.external("tacz:308", 60), 1200, 28,
            new GunType.BurstProfile(6, 1200, 10, true, false));

    @Test
    void onlyReadyLockedEmptyMinigunQualifiesAndFiringStaysLocked() {
        for (var mode : MINIGUN.modes) {
            var window = new GlockActionWindow(100, MINIGUN);
            var cold = MINIGUN.craftItem();
            if (cold.fireMode() != mode) {
                cold = cold.selectFireMode();
            }
            var locked = cold.withHeat(new MinigunHeat(500_000, true));
            var cooling = cold.withHeat(new MinigunHeat(100, true));
            assertFalse(window.canConfirmLockedEmptyMinigun(127, locked, false));
            assertFalse(window.canConfirmLockedEmptyMinigun(128, locked, true));
            assertFalse(window.canConfirmLockedEmptyMinigun(128, cold, false));
            assertFalse(window.canConfirmLockedEmptyMinigun(128, GunType.GLOCK_17.craftItem(), false));
            assertTrue(window.canConfirmLockedEmptyMinigun(128, locked, false));
            assertTrue(window.canConfirmLockedEmptyMinigun(128, cooling, false));
            assertFalse(window.tryShot(128, locked, false, false));
            assertFalse(window.tryShot(128, locked, true, false));
            assertTrue(window.canConfirmLockedEmptyMinigun(128, locked, false));
            assertTrue(window.tryShot(128, cold, false, true));
            assertFalse(window.canConfirmLockedEmptyMinigun(128, locked, false));
        }
    }

    @Test
    void doesNotAdvanceRequestSequenceOrConsumeQueuedBurst() {
        var window = new GlockActionWindow(0, MINIGUN);
        var burst = MINIGUN.craftItem().selectFireMode();
        assertSame(FireMode.BURST, burst.fireMode());
        var locked = burst.withHeat(new MinigunHeat(500_000, true));
        assertTrue(window.accept(1));
        assertTrue(window.tryShot(28, burst, false, true));
        assertFalse(window.canConfirmLockedEmptyMinigun(37, locked, false));
        assertFalse(window.canConfirmLockedEmptyMinigun(38, locked, false));
        for (int tick = 38; tick < 43; tick++) {
            assertTrue(window.takeBurstShot(tick, burst));
        }
        assertFalse(window.takeBurstShot(43, burst));
        assertTrue(window.canConfirmLockedEmptyMinigun(43, locked, false));
        assertFalse(window.accept(1));
        assertTrue(window.accept(2));
    }
}
