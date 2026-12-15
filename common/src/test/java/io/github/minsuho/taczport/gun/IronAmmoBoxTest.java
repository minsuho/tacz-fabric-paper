package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import static io.github.minsuho.taczport.gun.GunType.DEAGLE;
import static io.github.minsuho.taczport.gun.GunType.GLOCK_17;
import static io.github.minsuho.taczport.gun.GunType.M4A1;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class IronAmmoBoxTest {
    @Test
    void ironCapacityUsesThreeOriginalStacksAndDoesNotMixCalibers() {
        assertEquals(180, IronAmmoBox.capacity(M4A1));
        assertEquals(180, IronAmmoBox.capacity(GLOCK_17));
        assertEquals(144, IronAmmoBox.capacity(DEAGLE));
        assertEquals(45, IronAmmoBox.EMPTY.depositSize(M4A1, 45));
        var partial = new IronAmmoBox(M4A1, 177);
        assertEquals(3, partial.depositSize(M4A1, 45));
        assertEquals(0, partial.depositSize(DEAGLE, 45));
        assertEquals(0, partial.depositSize(null, 45));
        assertEquals(0, new IronAmmoBox(M4A1, 180).depositSize(M4A1, 45));
    }

    @Test
    void withdrawalUsesAtMostOneStackAndClearsTheCaliberWhenEmpty() {
        var box = new IronAmmoBox(M4A1, 75);
        assertEquals(60, box.withdrawalSize());
        var rest = box.withdraw(60);
        assertEquals(new IronAmmoBox(M4A1, 15), rest);
        assertEquals(15, rest.withdrawalSize());
        assertEquals(IronAmmoBox.EMPTY, rest.withdraw(15));
        assertEquals(0, IronAmmoBox.EMPTY.withdrawalSize());
        assertEquals(48, new IronAmmoBox(DEAGLE, 96).withdrawalSize());
    }

    @Test
    void roundTripsCanonicalContentsAndRejectsInvalidOrNewerValues() {
        var box = new IronAmmoBox(M4A1, 180);
        assertEquals("1/tacz:556x45/180", box.encode());
        assertEquals(box, IronAmmoBox.decode(box.encode()));
        assertNull(IronAmmoBox.decode("1/tacz:556x45/181"));
        assertNull(IronAmmoBox.decode("2/tacz:556x45/45"));
        assertNull(IronAmmoBox.decode("1/tacz:unknown/45"));
        assertNull(IronAmmoBox.decode("1/tacz:556x45/0"));
        assertNull(IronAmmoBox.decode("1/tacz:556x45/not-a-count"));
    }
}
