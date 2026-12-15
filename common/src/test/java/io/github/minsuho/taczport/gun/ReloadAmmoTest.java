package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import static io.github.minsuho.taczport.gun.AmmoType.FIFTY_AE;
import static io.github.minsuho.taczport.gun.AmmoType.NATO_556;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ReloadAmmoTest {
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

    private static int take(int[] rounds, int slot, int needed) {
        int taken = Math.min(rounds[slot], needed);
        rounds[slot] -= taken;
        return taken;
    }
}
