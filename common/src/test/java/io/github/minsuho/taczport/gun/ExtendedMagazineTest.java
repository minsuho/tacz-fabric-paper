package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExtendedMagazineTest {
    private final GunType scar = GunType.external(ExtendedMagazine.GUN_ID, AmmoType.external("tacz:308", 48), 10, 250);
    private final ExtendedMagazine extension = new ExtendedMagazine(12, new ExtendedMagazine.Timing(26, 44, 43, 52));

    @Test
    void capacityAndChamberAreIndependentAcrossGameReloadAndExchange() {
        var incoming = scar.craftItem().exchangeMagazine(extension);
        var fed = incoming.load(12);
        assertEquals(11, fed.magazine());
        assertTrue(fed.chambered());
        var toppedUp = fed.load(1);
        assertEquals(13, toppedUp.total());
        assertThrows(IllegalArgumentException.class, () -> toppedUp.load(1));
        assertEquals(extension, toppedUp.fire().extendedMagazine());
        var changed = toppedUp.exchangeMagazine(null);
        assertEquals(12, toppedUp.magazine());
        assertEquals(0, changed.magazine());
        assertTrue(changed.chambered());
        assertEquals(10, changed.capacity());
        assertEquals(toppedUp.id(), changed.id());
    }

    @Test
    void roundsFillMatchingStacksThenEmptySlotsAndOnlyTheRemainderDrops() {
        var merged = ExtendedMagazine.returnRounds(12, 48, new int[]{-1, 47, -1, 0, 45});
        assertArrayEquals(new int[]{0, 1, 0, 8, 3}, merged.put());
        assertEquals(0, merged.overflow());
        var almostFull = ExtendedMagazine.returnRounds(12, 48, new int[]{-1, 46, 48});
        assertArrayEquals(new int[]{0, 2, 0}, almostFull.put());
        assertEquals(10, almostFull.overflow());
    }

    @Test
    void pendingFeedAndRecoveryBothBlockAChange() {
        var window = new GlockActionWindow(0, scar);
        window.beginReload(10, true, extension);
        assertFalse(window.takeFeed(52));
        assertTrue(window.blocksMagazineExchange(53));
        assertTrue(window.takeFeed(53));
        assertTrue(window.blocksMagazineExchange(61));
        assertFalse(window.blocksMagazineExchange(62));
        window.beginReload(80, false, extension);
        assertFalse(window.takeFeed(105));
        assertTrue(window.takeFeed(106));
        assertTrue(window.blocksMagazineExchange(123));
        assertFalse(window.blocksMagazineExchange(124));
    }
}
