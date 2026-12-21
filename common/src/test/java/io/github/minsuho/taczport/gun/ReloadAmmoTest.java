package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.github.minsuho.taczport.gun.AmmoType.FIFTY_AE;
import static io.github.minsuho.taczport.gun.AmmoType.NATO_556;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReloadAmmoTest {
    @Test
    void presenceStopsAtTheFirstFiniteSupplyEvenWithUnlimitedAmmoLater() {
        var visited = new AtomicInteger();
        assertTrue(ReloadAmmo.hasAmmo(slot -> {
            assertEquals(visited.getAndIncrement(), slot);
            if (slot == 20) {
                return 5;
            }
            return slot == 40 ? ReloadAmmo.UNLIMITED : 0;
        }));
        assertEquals(21, visited.get());
    }

    @Test
    void presenceChecksTheOffHandAndExcludesLaterSlots() {
        assertTrue(ReloadAmmo.hasAmmo(slot -> slot == 40 ? ReloadAmmo.UNLIMITED : 0));
        var visited = new AtomicInteger();
        assertFalse(ReloadAmmo.hasAmmo(slot -> {
            assertEquals(visited.getAndIncrement(), slot);
            return slot == ReloadAmmo.SLOT_COUNT ? 1 : 0;
        }));
        assertEquals(ReloadAmmo.SLOT_COUNT, visited.get());
    }

    @Test
    void takesTheEarlierBoxBeforeLaterLooseRounds() {
        int[] rounds = new int[42];
        var box = new IronAmmoBox(NATO_556, 5);
        rounds[1] = box.reserveFor(NATO_556);
        rounds[9] = 11;

        assertEquals(16, ReloadAmmo.reserve(slot -> rounds[slot]));
        assertEquals(9, ReloadAmmo.take(9, (slot, needed) -> take(rounds, slot, needed)));
        assertEquals(0, rounds[1]);
        assertEquals(7, rounds[9]);
    }

    @Test
    void includesTheOffHandAndIgnoresNewEquipmentSlotsAndOtherCalibers() {
        int[] rounds = new int[43];
        rounds[0] = 6;
        rounds[36] = new IronAmmoBox(FIFTY_AE, 9).reserveFor(NATO_556);
        rounds[40] = new IronAmmoBox(NATO_556, 4).reserveFor(NATO_556);
        rounds[41] = 10;

        assertEquals(10, ReloadAmmo.reserve(slot -> rounds[slot]));
        assertEquals(10, ReloadAmmo.take(15, (slot, needed) -> take(rounds, slot, needed)));
        assertEquals(0, rounds[40]);
        assertEquals(10, rounds[41]);
    }

    @Test
    void creativeBoxSuppliesOnlyItsSelectionAndDoesNotConsumeLaterStacks() {
        var bound = CreativeAmmoBox.bind(NATO_556);
        assertFalse(CreativeAmmoBox.supplies(CreativeAmmoBox.EMPTY, NATO_556));
        assertFalse(CreativeAmmoBox.supplies(bound, FIFTY_AE));
        assertFalse(CreativeAmmoBox.supplies("2/tacz:556x45", NATO_556));
        assertTrue(CreativeAmmoBox.supplies(bound, NATO_556));
        assertTrue(CreativeAmmoBox.supplies(CreativeAmmoBox.UNIVERSAL, FIFTY_AE));

        int[] slots = new int[ReloadAmmo.SLOT_COUNT];
        slots[1] = 3;
        slots[5] = ReloadAmmo.UNLIMITED;
        slots[6] = 7;
        assertEquals(ReloadAmmo.UNLIMITED, ReloadAmmo.reserve(slot -> slots[slot]));
        assertEquals(new ReloadAmmo.Feed(10, 7), ReloadAmmo.feed(10, (slot, needed) ->
                slots[slot] == ReloadAmmo.UNLIMITED ? ReloadAmmo.UNLIMITED : take(slots, slot, needed)));
        assertEquals(0, slots[1]);
        assertEquals(ReloadAmmo.UNLIMITED, slots[5]);
        assertEquals(7, slots[6]);
    }

    @Test
    void onlyPhysicalRoundsReturnAndTheChamberKeepsItsSupply() {
        var loaded = new GlockState(UUID.randomUUID(), 5, true);
        var lastTwoVirtual = LoadedAmmo.legacy(2, loaded.total());
        assertEquals(3, LoadedAmmo.refundable(lastTwoVirtual, loaded));
        assertArrayEquals(LoadedAmmo.PHYSICAL, LoadedAmmo.keepChamber(lastTwoVirtual, loaded));
        var allVirtual = LoadedAmmo.legacy(6, loaded.total());
        assertEquals(0, LoadedAmmo.refundable(allVirtual, loaded));
        assertArrayEquals(new byte[]{1}, LoadedAmmo.keepChamber(allVirtual, loaded));
        assertArrayEquals(LoadedAmmo.PHYSICAL, LoadedAmmo.keepChamber(allVirtual, new GlockState(loaded.id(), 5, false)));
    }

    @Test
    void firingAndToppingUpAVirtualMagazineKeepsTheActualChamberAndPhysicalRefund() {
        var gun = new GlockState(UUID.randomUUID(), 0, false, GunType.M4A1);
        var rounds = LoadedAmmo.feed(LoadedAmmo.PHYSICAL, 0, new ReloadAmmo.Feed(30, 30), false);
        gun = gun.load(30);
        for (int i = 0; i < 4; i++) {
            var fired = gun.fire();
            rounds = LoadedAmmo.fire(rounds, gun.total(), fired.total());
            gun = fired;
        }
        rounds = LoadedAmmo.feed(rounds, gun.total(), new ReloadAmmo.Feed(5, 0), false);
        gun = gun.load(5);
        var fired = gun.fire();
        rounds = LoadedAmmo.fire(rounds, gun.total(), fired.total());
        assertEquals(5, LoadedAmmo.refundable(rounds, fired));
        assertArrayEquals(new byte[]{1}, LoadedAmmo.keepChamber(rounds, fired));
    }

    @Test
    void aPhysicalShellFedIntoTheChamberStaysAheadOfVirtualShellsInTheTube() {
        var rounds = LoadedAmmo.legacy(2, 2);
        var chambered = new GlockState(UUID.randomUUID(), 2, true);
        var inserted = LoadedAmmo.feed(rounds, 2, new ReloadAmmo.Feed(1, 0), true);
        assertArrayEquals(LoadedAmmo.PHYSICAL, LoadedAmmo.keepChamber(inserted, chambered));
        assertEquals(0, LoadedAmmo.refundable(inserted, chambered));
        var virtualChamber = LoadedAmmo.feed(LoadedAmmo.PHYSICAL, 2, new ReloadAmmo.Feed(1, 1), true);
        assertArrayEquals(new byte[]{1}, LoadedAmmo.keepChamber(virtualChamber, chambered));
        assertEquals(2, LoadedAmmo.refundable(virtualChamber, chambered));
    }

    private static int take(int[] rounds, int slot, int needed) {
        int taken = Math.min(rounds[slot], needed);
        rounds[slot] -= taken;
        return taken;
    }
}
