package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.M1014ReloadState;
import io.github.minsuho.taczport.protocol.PackGunState;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.github.minsuho.taczport.gun.M1014Reload.Step.*;
import static org.junit.jupiter.api.Assertions.*;

class M1014ReloadTest {
    private final GunType type = GunType.external(M1014Reload.GUN_ID, AmmoType.external("tacz:12g", 36), 6, 300,
            null, new M1014Reload.Timing(36, 10, 14, 8, 20, 7));

    @Test
    void fillsSeparateChamberThenSixShellsAtDistinctTicks() {
        GlockState gun = type.craftItem();
        var window = new GlockActionWindow(0, type);
        window.beginReload(10, gun);
        assertFalse(window.m1014StepDue(29));
        assertEquals(CHAMBER, window.takeM1014Step(30, gun, () -> true));
        gun = gun.feed(1, CHAMBER);
        assertEquals(0, gun.magazine());
        assertTrue(gun.chambered());
        assertFalse(window.m1014StepDue(30));
        for (int index = 0; index < 6; index++) {
            long loop = 46 + index * 14L;
            assertEquals(LOOP, window.takeM1014Step(loop, gun, () -> true));
            assertFalse(window.m1014StepDue(loop + 6));
            assertEquals(INSERT, window.takeM1014Step(loop + 7, gun, () -> true));
            gun = gun.feed(1, INSERT);
            assertEquals(index + 1, gun.magazine());
            assertFalse(window.canReload(loop + 7));
            assertFalse(window.m1014StepDue(loop + 7));
        }
        assertEquals(END, window.takeM1014Step(130, gun, () -> fail("full tube should not consume reserve")));
        assertEquals(7, gun.total());
        assertTrue(window.reloading(137));
        assertFalse(window.reloading(138));
        assertFalse(gun.needsReload());
    }

    @Test
    void cancelBeforeAndAfterFeedDoesNotReplayAnyPendingInsert() {
        var gun = type.craftItem();
        var window = new GlockActionWindow(0, type);
        window.beginReload(10, gun);
        assertTrue(window.finishM1014Reload(20));
        assertFalse(window.finishM1014Reload(21));
        assertFalse(window.m1014StepDue(30));
        assertTrue(window.canReload(28));
        assertEquals(0, gun.total());

        window.beginReload(40, gun);
        assertEquals(CHAMBER, window.takeM1014Step(60, gun, () -> true));
        gun = gun.feed(1, CHAMBER);
        assertTrue(window.finishM1014Reload(61));
        assertFalse(window.m1014StepDue(100));
        assertEquals(1, gun.total());

        var nextEquipment = new GlockActionWindow(100, type);
        assertFalse(nextEquipment.m1014StepDue(120));
        nextEquipment.beginReload(120, gun);
        assertEquals(LOOP, nextEquipment.takeM1014Step(130, gun, () -> true));
        assertEquals(INSERT, nextEquipment.takeM1014Step(140, gun, () -> true));
        gun = gun.feed(1, INSERT);
        assertFalse(nextEquipment.m1014StepDue(140));
        assertEquals(END, nextEquipment.takeM1014Step(144, gun, () -> false));
        assertEquals(2, gun.total());
    }

    @Test
    void emptyChamberDoesNotConsumeAlreadyStoredTubeRounds() {
        var original = type.craftItem().load(6);
        var gun = new GlockState(original.id(), 6, false, type, original.fireMode(), original.optic(), original.extendedMagazine());
        assertTrue(gun.needsReload());
        assertEquals(1, gun.roundsToFeed(CHAMBER));
        var fed = gun.feed(1, CHAMBER);
        assertEquals(gun.id(), fed.id());
        assertEquals(6, fed.magazine());
        assertEquals(0, fed.roundsToFeed(INSERT));
        assertThrows(IllegalArgumentException.class, () -> fed.feed(1, INSERT));
        assertThrows(IllegalArgumentException.class, () -> gun.feed(2, CHAMBER));
    }

    @Test
    void phaseExtensionCarriesOnlyExpectedSnapshots() {
        for (var motion : M1014ReloadState.Motion.values()) {
            var effect = motion == M1014ReloadState.Motion.INTRO ? GlockProtocol.Effect.RELOAD : GlockProtocol.Effect.NONE;
            var state = new GlockProtocol.Snapshot(UUID.randomUUID(), 5, 1, 3, 8, true, false, true, effect);
            var payload = new M1014ReloadState(motion, state);
            byte[] bytes = payload.encode();
            assertEquals(payload, M1014ReloadState.decode(bytes));
            byte[] old = GlockProtocol.encode(state);
            assertNull(M1014ReloadState.decode(old));
            var standard = new PackGunState(M1014Reload.GUN_ID, state);
            assertEquals(standard, PackGunState.decode(standard.encode()));
            bytes[0] = 4;
            assertNull(M1014ReloadState.decode(bytes));
        }
    }
}
