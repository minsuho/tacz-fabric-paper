package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import static io.github.minsuho.taczport.gun.AmmoType.FIFTY_AE;
import static io.github.minsuho.taczport.gun.AmmoType.NATO_556;
import static io.github.minsuho.taczport.gun.AmmoType.NINE_MM;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class IronAmmoBoxTest {
    @Test
    void ironCapacityUsesThreeOriginalStacksAndDoesNotMixCalibers() {
        assertEquals(180, IronAmmoBox.capacity(NATO_556));
        assertEquals(180, IronAmmoBox.capacity(NINE_MM));
        assertEquals(144, IronAmmoBox.capacity(FIFTY_AE));
        assertEquals(45, IronAmmoBox.EMPTY.depositSize(NATO_556, 45));
        var partial = new IronAmmoBox(NATO_556, 177);
        assertEquals(3, partial.depositSize(NATO_556, 45));
        assertEquals(0, partial.depositSize(FIFTY_AE, 45));
        assertEquals(0, partial.depositSize(null, 45));
        assertEquals(0, new IronAmmoBox(NATO_556, 180).depositSize(NATO_556, 45));
    }

    @Test
    void withdrawalUsesAtMostOneStackAndClearsTheCaliberWhenEmpty() {
        var box = new IronAmmoBox(NATO_556, 75);
        assertEquals(60, box.withdrawalSize());
        var rest = box.withdraw(60);
        assertEquals(new IronAmmoBox(NATO_556, 15), rest);
        assertEquals(15, rest.withdrawalSize());
        assertEquals(IronAmmoBox.EMPTY, rest.withdraw(15));
        assertEquals(0, IronAmmoBox.EMPTY.withdrawalSize());
        assertEquals(48, new IronAmmoBox(FIFTY_AE, 96).withdrawalSize());
    }

    @Test
    void roundTripsCanonicalContentsAndRejectsInvalidOrNewerValues() {
        var box = new IronAmmoBox(NATO_556, 180);
        assertEquals("1/tacz:556x45/180", box.encode());
        assertEquals(box, IronAmmoBox.decode(box.encode()));
        assertNull(IronAmmoBox.decode("1/tacz:556x45/181"));
        assertNull(IronAmmoBox.decode("2/tacz:556x45/45"));
        assertNull(IronAmmoBox.decode("1/tacz:unknown/45"));
        assertNull(IronAmmoBox.decode("1/tacz:556x45/0"));
        assertNull(IronAmmoBox.decode("1/tacz:556x45/not-a-count"));
        assertNull(IronAmmoBox.decode("1/tacz:m4a1/45"));
    }

    @Test
    void twelveGaugeBoxUsesTheValidatedFullIdAndOfficialStackSize() {
        var shells = AmmoType.external("tacz:12g", 36);
        var box = new IronAmmoBox(shells, 107);
        assertEquals(108, IronAmmoBox.capacity(shells));
        assertEquals(1, box.depositSize(shells, 18));
        assertEquals(36, box.withdrawalSize());
        assertEquals("1/tacz:12g/71", box.withdraw(36).encode());
        assertEquals("1/tacz:12g/107", box.encode());
        assertNull(IronAmmoBox.decode(box.encode()));
        assertNull(IronAmmoBox.decode(box.encode(), AmmoType.external("other:12g", 36)));
        assertNull(IronAmmoBox.decode(box.encode(), AmmoType.external("tacz:12g", 48)));
        assertNull(IronAmmoBox.decode("1/tacz:12g/109", shells));
        assertEquals(0, box.depositSize(NINE_MM, 1));
        assertEquals(0, box.reserveFor(NINE_MM));
        assertEquals(box, IronAmmoBox.decode(box.encode(), shells));
        assertEquals(new IronAmmoBox(FIFTY_AE, 48), IronAmmoBox.decode("1/tacz:50ae/48", shells));
    }
}
