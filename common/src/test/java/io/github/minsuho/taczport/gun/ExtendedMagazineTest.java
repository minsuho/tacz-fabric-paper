package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExtendedMagazineTest {
    private final GunType scar = GunType.external(ExtendedMagazine.GUN_ID, AmmoType.external("tacz:308", 48), 10, 250);
    private final ExtendedMagazine extension = new ExtendedMagazine(ExtendedMagazine.GUN_ID, ExtendedMagazine.Part.LEVEL_1, 12, new ExtendedMagazine.Timing(26, 44, 43, 52));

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
        verifyReloadTiming(extension, 43, 52, 26, 44);
        verifyReloadTiming(new ExtendedMagazine(ExtendedMagazine.GUN_ID, ExtendedMagazine.Part.LEVEL_2, 15,
                new ExtendedMagazine.Timing(28, 46, 45, 57)), 45, 57, 28, 46);
        verifyReloadTiming(new ExtendedMagazine(ExtendedMagazine.GUN_ID, ExtendedMagazine.Part.LEVEL_3, 20,
                new ExtendedMagazine.Timing(34, 50, 49, 59)), 49, 59, 34, 50);
    }

    private void verifyReloadTiming(ExtendedMagazine magazine, int emptyFeed, int emptyReady, int tacticalFeed, int tacticalReady) {
        var window = new GlockActionWindow(0, scar);
        long emptyStart = 10;
        window.beginReload(emptyStart, true, magazine);
        assertFalse(window.takeFeed(emptyStart + emptyFeed - 1));
        assertTrue(window.blocksMagazineExchange(emptyStart + emptyFeed));
        assertTrue(window.takeFeed(emptyStart + emptyFeed));
        assertTrue(window.blocksMagazineExchange(emptyStart + emptyReady - 1));
        assertFalse(window.blocksMagazineExchange(emptyStart + emptyReady));

        long tacticalStart = 80;
        window.beginReload(tacticalStart, false, magazine);
        assertFalse(window.takeFeed(tacticalStart + tacticalFeed - 1));
        assertTrue(window.takeFeed(tacticalStart + tacticalFeed));
        assertTrue(window.blocksMagazineExchange(tacticalStart + tacticalReady - 1));
        assertFalse(window.blocksMagazineExchange(tacticalStart + tacticalReady));
    }
}
