package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.InspectDrawReady;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InspectDrawReadyTest {
    @Test
    void verifiedProfilesSignalOnceAtTheirOwnServerBoundary() {
        var kar98 = GunType.kar98(AmmoType.NATO_556, 60, new Kar98Action.Timing(12, 2, 6, 3, 8, 2, 6, 3, 2));
        var m249 = GunType.packSelector(GunType.M249_ID, AmmoType.NATO_556, 100, 800, 800, 20,
                new ExtendedMagazine.Timing(21, 30, 33, 38), null);
        for (var entry : Map.of(GunType.M4A1, 6, GunType.GLOCK_17, 7, GunType.DEAGLE, 7, GunType.B93R, 7,
                GunType.HK416D, 10, kar98, 12, m249, 20).entrySet()) {
            var window = new GlockActionWindow(120, entry.getKey());
            long boundary = 120 + entry.getValue();
            assertFalse(window.takeInspectDrawReady(boundary - 1));
            assertTrue(window.ready(boundary));
            assertTrue(window.takeInspectDrawReady(boundary));
            assertFalse(window.takeInspectDrawReady(boundary));
            assertFalse(window.takeInspectDrawReady(boundary + 1));
            assertTrue(window.ready(boundary + 1));
            assertTrue(new GlockActionWindow(120, entry.getKey()).takeInspectDrawReady(boundary + 1));
        }
        assertFalse(new GlockActionWindow(0, GunType.external("tacz:sample", AmmoType.NATO_556, 20, 500))
                .takeInspectDrawReady(100));
    }

    @Test
    void matchingFallbackTicksAndSpecialLocksDoNotCertifyAnInspectRelease() {
        var golden = GunType.external(GunType.GOLDEN_DEAGLE_ID, AmmoType.FIFTY_AE, 7, 300);
        var charged = GunType.chargedSemi(GunType.TAURUS_500_ID, AmmoType.FIFTY_AE, 5, 10,
                new ExtendedMagazine.Timing(21, 30, 33, 38));
        var inventoryFed = GunType.minigun(AmmoType.NATO_556, 1200, 28,
                new GunType.BurstProfile(6, 1200, 6, true));
        for (var gun : new GunType[]{golden, charged, inventoryFed}) {
            var window = new GlockActionWindow(120, gun);
            assertTrue(window.ready(120 + gun.drawTicks));
            assertFalse(window.takeInspectDrawReady(120 + gun.drawTicks));
        }
    }

    @Test
    void readinessWaitsForExistingActionGates() {
        var window = new GlockActionWindow(100, GunType.GLOCK_17);
        window.shot(106);
        assertFalse(window.takeInspectDrawReady(107));
        assertFalse(window.takeInspectDrawReady(108));
        assertTrue(window.takeInspectDrawReady(109));

        window = new GlockActionWindow(100, GunType.M4A1);
        window.beginReload(106, true);
        assertFalse(window.takeInspectDrawReady(106));
        assertFalse(window.takeInspectDrawReady(149));
        assertTrue(window.takeInspectDrawReady(150));
    }

    @Test
    void codecAndMatchAreBoundToOwnerSessionEquipmentAndSlot() {
        var session = UUID.randomUUID();
        var notice = new InspectDrawReady(session, 8, 11, 3, UUID.randomUUID());
        var encoded = notice.encode();
        assertEquals(InspectDrawReady.BYTES, encoded.length);
        assertEquals(notice, InspectDrawReady.decode(encoded));
        assertNull(InspectDrawReady.decode(java.util.Arrays.copyOf(encoded, encoded.length - 1)));
        assertNull(InspectDrawReady.decode(java.util.Arrays.copyOf(encoded, encoded.length + 1)));
        assertNull(InspectDrawReady.decode(new InspectDrawReady(session, 0, 11, 3, notice.item()).encode()));
        assertNull(InspectDrawReady.decode(new InspectDrawReady(session, 8, 0, 3, notice.item()).encode()));
        assertNull(InspectDrawReady.decode(new InspectDrawReady(session, 8, 11, 9, notice.item()).encode()));
        assertTrue(notice.matches(snapshot(session, 8, 11), 3));
        assertFalse(notice.matches(snapshot(session, 8, 11), 2));
        assertFalse(notice.matches(snapshot(session, 9, 11), 3));
        assertFalse(notice.matches(snapshot(session, 8, 12), 3));
        assertFalse(notice.matches(snapshot(UUID.randomUUID(), 8, 11), 3));
        assertFalse(notice.matches(snapshot(session, 0, 11), 3));
        assertFalse(notice.matches(null, 3));
    }

    private static GlockProtocol.Snapshot snapshot(UUID session, long equipment, int owner) {
        return new GlockProtocol.Snapshot(session, equipment, owner, 0, 0, false, false, false, GlockProtocol.Effect.NONE);
    }
}
