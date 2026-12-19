package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.PackGunState;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StandardMagazineCompletionTest {
    @Test
    void eachTierAcceptsOnlyItsOfficialCapacityAndMagazineFamily() {
        check(GunType.AUG_ID, AmmoType.NATO_556, 30, 35, 40, 50);
        check(GunType.M16A1_ID, AmmoType.NATO_556, 20, 30, 40, 50);
        check(GunType.MK14_ID, AmmoType.external("tacz:308", 48), 10, 15, 18, 20);
        check(GunType.QBZ_95_ID, AmmoType.external("tacz:58x42", 60), 30, 33, 36, 75);
        check(GunType.SKS_TACTICAL_ID, AmmoType.external("tacz:762x39", 60), 10, 15, 20, 25);
    }

    private static void check(String id, AmmoType ammo, int base, int... capacities) {
        var gun = GunType.external(id, ammo, base, 600);
        var parts = List.of(ExtendedMagazine.Part.LEVEL_1, ExtendedMagazine.Part.LEVEL_2, ExtendedMagazine.Part.LEVEL_3);
        var timing = new ExtendedMagazine.Timing(28, 40, 44, 57);
        for (int i = 0; i < parts.size(); i++) {
            var part = parts.get(i);
            var profile = new ExtendedMagazine(id, part, capacities[i], timing);
            assertTrue(profile.supports(gun));
            assertFalse(new ExtendedMagazine(id, part, capacities[i] + 1, timing).supports(gun));
            assertFalse(new ExtendedMagazine(id, ExtendedMagazine.Part.LIGHT_LEVEL_1, capacities[i], timing).supports(gun));
            var loaded = gun.craftItem().exchangeMagazine(profile).load(capacities[i]).load(1);
            assertEquals(capacities[i] + 1, loaded.total());
            assertEquals(1, loaded.exchangeMagazine(null).total());
        }
    }

    @Test
    void qbz95StateCarriesTheSeventyFiveRoundTierWithoutWideningUnrelatedLimits() {
        var session = UUID.randomUUID();
        for (int count : new int[]{64, 75, 76}) {
            var state = new GlockProtocol.Snapshot(session, 1, 12, count, 8, true, false, false, GlockProtocol.Effect.FED);
            var packet = new PackGunState(GunType.QBZ_95_ID, state);
            assertEquals(count <= 75 ? packet : null, PackGunState.decode(packet.encode()));
            var unrelated = new PackGunState(GunType.AUG_ID, state);
            assertEquals(count <= GunType.MAX_PACK_CAPACITY ? unrelated : null, PackGunState.decode(unrelated.encode()));
        }
    }
}
