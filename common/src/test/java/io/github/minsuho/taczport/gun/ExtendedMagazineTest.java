package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;
import io.github.minsuho.taczport.protocol.PackGunState;
import org.junit.jupiter.api.Test;

import java.util.UUID;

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
    void g36kStageThreeKeepsThreeDigitGameStateAndStackBoundaries() {
        var gun = GunType.external(GunType.G36K_ID, AmmoType.NATO_556, 30, 780);
        var part = new ExtendedMagazine(gun.packId, ExtendedMagazine.Part.LEVEL_3, 100,
                new ExtendedMagazine.Timing(54, 67, 69, 80));
        var full = gun.craftItem().exchangeMagazine(part).load(100).load(1);
        assertEquals(100, full.magazine());
        assertEquals(101, full.total());
        assertTrue(full.exchangeMagazine(null).chambered());
        var session = UUID.randomUUID();
        var snapshot = new Snapshot(session, 1, 1, 100, 101, true, false, false, Effect.FED);
        var packet = new PackGunState(gun.packId, snapshot);
        assertEquals(packet, PackGunState.decode(packet.encode()));
        assertNull(PackGunState.decode(new PackGunState(GunType.AK47_ID, snapshot).encode()));
        var excess = new Snapshot(session, 1, 1, 101, 0, true, false, false, Effect.NONE);
        assertNull(PackGunState.decode(new PackGunState(gun.packId, excess).encode()));
        var returned = ExtendedMagazine.returnRounds(full.magazine(), 60, new int[]{-1, 59, 0, 0});
        assertArrayEquals(new int[]{0, 1, 60, 39}, returned.put());
        assertEquals(0, returned.overflow());
        assertEquals(100, ExtendedMagazine.returnRounds(full.magazine(), 60, new int[]{-1, 60}).overflow());
    }

    @Test
    void qbz191AndRpkAccept75OnlyForTheirFullIds() {
        var session = UUID.randomUUID();
        for (String id : java.util.List.of(GunType.QBZ_191_ID, GunType.RPK_ID)) {
            var snapshot = new Snapshot(session, 1, 1, 75, 15, true, false, false, Effect.FED);
            var packet = new PackGunState(id, snapshot);
            assertEquals(packet, PackGunState.decode(packet.encode()));
            var excess = new Snapshot(session, 1, 1, 76, 0, true, false, false, Effect.NONE);
            assertNull(PackGunState.decode(new PackGunState(id, excess).encode()));
        }
        var standard = new Snapshot(session, 1, 1, 65, 0, true, false, false, Effect.NONE);
        assertNull(PackGunState.decode(new PackGunState(GunType.MCX_SPEAR_LT_ID, standard).encode()));
        assertNull(PackGunState.decode(new PackGunState("other:qbz_191", standard).encode()));
        var returned = ExtendedMagazine.returnRounds(75, 60, new int[]{-1, 0, 0});
        assertArrayEquals(new int[]{0, 60, 15}, returned.put());
        assertEquals(0, returned.overflow());
        assertEquals(75, ExtendedMagazine.returnRounds(75, 60, new int[]{-1, 60}).overflow());
    }

    @Test
    void scarLAccepts70WithChamberOnlyForTheOfficialIdAndReturnsTwoStacks() {
        var session = UUID.randomUUID();
        var full = new Snapshot(session, 1, 1, 70, 0, true, false, false, Effect.FED);
        var packet = new PackGunState(GunType.SCAR_L_ID, full);
        assertEquals(packet, PackGunState.decode(packet.encode()));
        assertNull(PackGunState.decode(new PackGunState("other:scar_l", full).encode()));
        assertNull(PackGunState.decode(new PackGunState(GunType.SCAR_H_ID, full).encode()));
        var excess = new Snapshot(session, 1, 1, 71, 0, true, false, false, Effect.NONE);
        assertNull(PackGunState.decode(new PackGunState(GunType.SCAR_L_ID, excess).encode()));
        var returned = ExtendedMagazine.returnRounds(70, 60, new int[]{-1, 0, 0});
        assertArrayEquals(new int[]{0, 60, 10}, returned.put());
        assertEquals(0, returned.overflow());
        assertEquals(70, ExtendedMagazine.returnRounds(70, 60, new int[]{-1, 60}).overflow());
    }

    @Test
    void qr24Accepts72WithChamberOnlyForTheOfficialIdAndReturnsTwoStacks() {
        var session = UUID.randomUUID();
        var full = new Snapshot(session, 1, 1, 72, 0, true, false, false, Effect.FED);
        var packet = new PackGunState(GunType.QR_24_ID, full);
        assertEquals(packet, PackGunState.decode(packet.encode()));
        assertNull(PackGunState.decode(new PackGunState("other:qr_24", full).encode()));
        assertNull(PackGunState.decode(new PackGunState(GunType.CZ75_ID, full).encode()));
        assertNull(PackGunState.decode(new PackGunState(GunType.SCAR_L_ID, full).encode()));
        var excess = new Snapshot(session, 1, 1, 73, 0, true, false, false, Effect.NONE);
        assertNull(PackGunState.decode(new PackGunState(GunType.QR_24_ID, excess).encode()));
        var returned = ExtendedMagazine.returnRounds(72, 60, new int[]{-1, 0, 0});
        assertArrayEquals(new int[]{0, 60, 12}, returned.put());
        assertEquals(0, returned.overflow());
        assertEquals(72, ExtendedMagazine.returnRounds(72, 60, new int[]{-1, 60}).overflow());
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
