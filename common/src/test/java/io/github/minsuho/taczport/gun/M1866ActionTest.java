
package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.Kar98Motion;
import io.github.minsuho.taczport.protocol.PackGunState;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class M1866ActionTest {
    private static GunType gun(int aimMs) {
        return GunType.m1866(AmmoType.external("tacz:45acp", 60), 350, 12,
                new GunType.CycleTiming(7, 9, 4, 5, aimMs),
                new M1014Reload.Timing(600, 600, 530, 270, 0, 200, 0, 0, 1050, 750));
    }

    @Test
    void observesHalfAimAndChangesTheActiveCycleWithoutASecondTransfer() {
        var gun = gun(200);
        var state = new GlockState(UUID.randomUUID(), 4, false, gun, FireMode.AUTO);
        var window = new GlockActionWindow(0, gun);
        assertTrue(window.startAutomaticCycle(20, state));
        window.aim(true, 21);
        assertTrue(window.fastCycle(22));
        assertFalse(window.fastCycle(23));
        assertNull(window.takeManualStep(24, state, () -> false));
        assertEquals(Kar98Action.Step.BOLT_FEED, window.takeManualStep(27, state, () -> false));
        var chambered = state.cycleManual();
        assertEquals(state.total(), chambered.total());
        assertFalse(window.ready(28));
        window.aim(false, 28);
        assertFalse(window.fastCycle(29));
        assertFalse(window.fastCycle(30)); // 100/200 exactly: use the ordinary branch.
        assertNull(window.takeManualStep(29, chambered, () -> false));
        assertTrue(window.ready(29));

        window.aim(true, 40);
        assertTrue(window.startAutomaticCycle(44, state));
        window.aim(false, 45);
        assertFalse(window.fastCycle(47));
        assertTrue(window.fastCycle(48));
        assertEquals(Kar98Action.Step.BOLT_FEED, window.takeManualStep(48, state, () -> false));
        assertNull(window.takeManualStep(49, chambered, () -> false));
        assertTrue(window.ready(49));
    }

    @Test
    void emptyReloadMovesOneRoundAtTheEndWhileCancellationKeepsSettledTubeRounds() {
        var gun = gun(190);
        var state = gun.craftItem();
        var window = new GlockActionWindow(0, gun);
        var times = new ArrayList<Integer>();
        window.beginReload(20, state);
        for (int elapsed = 1; elapsed <= 87; elapsed++) {
            var step = window.takeM1014Step(20 + elapsed, state, () -> true);
            if (step == M1014Reload.Step.INSERT) {
                assertFalse(state.chambered());
                state = state.feed(1, step);
                times.add(elapsed);
            } else if (step == M1014Reload.Step.END_CHAMBER) {
                assertEquals(81, elapsed);
                assertEquals(5, state.magazine());
                state = state.cycleManual();
            }
        }
        assertEquals(List.of(17, 27, 38, 48, 59), times);
        assertEquals(4, state.magazine());
        assertTrue(state.chambered());
        assertTrue(window.ready(107));

        state = gun.craftItem();
        window.beginReload(120, state);
        assertEquals(M1014Reload.Step.LOOP, window.takeM1014Step(132, state, () -> true));
        assertEquals(M1014Reload.Step.INSERT, window.takeM1014Step(137, state, () -> true));
        state = state.feed(1, M1014Reload.Step.INSERT);
        assertTrue(window.finishM1014Reload(139));
        assertFalse(window.finishM1014Reload(140));
        assertEquals(M1014Reload.Step.NONE, window.takeM1014Step(153, state, () -> false));
        assertEquals(M1014Reload.Step.END_CHAMBER, window.takeM1014Step(154, state, () -> false));
        assertEquals(1, state.cycleManual().total());
    }

    @Test
    void newMotionClipsAreRestrictedToTheM1866Decoder() {
        var id = UUID.randomUUID();
        for (var clip : List.of(Kar98Motion.Clip.BOLT_FAST, Kar98Motion.Clip.EMPTY_END)) {
            var state = new GlockProtocol.Snapshot(id, 1, 4, 5, 17, false, false,
                    clip == Kar98Motion.Clip.EMPTY_END, GlockProtocol.Effect.NONE);
            var motion = new Kar98Motion(clip, state);
            assertEquals(motion, Kar98Motion.decodeM1866(motion.encode()));
            assertNull(Kar98Motion.decodeSpas12(motion.encode()));
            assertNull(Kar98Motion.decodeM870(motion.encode()));
        }
    }

    @Test
    void lightTiersPreserveTheSeparateChamberAndUseTheSameInsertionSchedule() {
        var gun = gun(190);
        var parts = List.of(ExtendedMagazine.Part.LIGHT_LEVEL_1, ExtendedMagazine.Part.LIGHT_LEVEL_2,
                ExtendedMagazine.Part.LIGHT_LEVEL_3);
        for (var part : parts) {
            int capacity = 5 + 2 * part.level;
            var profile = new ExtendedMagazine(gun.packId, part, capacity, null);
            assertTrue(profile.supports(gun));
            assertFalse(new ExtendedMagazine(gun.packId, part, capacity - 1, null).supports(gun));
            var state = gun.craftItem().exchangeMagazine(profile);
            var window = new GlockActionWindow(0, gun);
            window.beginReload(20, state);
            var insertions = new ArrayList<Integer>();
            for (int elapsed = 1; elapsed <= 160; elapsed++) {
                var step = window.takeM1014Step(20 + elapsed, state, () -> true);
                if (step == M1014Reload.Step.INSERT) {
                    assertFalse(state.chambered());
                    state = state.feed(1, step);
                    insertions.add(elapsed);
                } else if (step == M1014Reload.Step.END_CHAMBER) {
                    assertEquals(capacity, state.magazine());
                    state = state.cycleManual();
                }
            }
            assertEquals(capacity, insertions.size());
            assertEquals(List.of(17, 27, 38, 48, 59), insertions.subList(0, 5));
            assertEquals(capacity - 1, state.magazine());
            assertTrue(state.chambered());
            var detached = state.exchangeMagazine(null);
            assertEquals(state.id(), detached.id());
            assertEquals(FireMode.AUTO, detached.fireMode());
            assertEquals(0, detached.magazine());
            assertTrue(detached.chambered());
        }
        for (var part : List.of(ExtendedMagazine.Part.LEVEL_1, ExtendedMagazine.Part.SHOTGUN_LEVEL_1,
                ExtendedMagazine.Part.SNIPER_LEVEL_1)) {
            assertFalse(ExtendedMagazine.acceptsPartFamily(gun.packId, part));
        }
    }

    @Test
    void bothPayloadsAcceptOnlyTheM1866ExpandedRange() {
        for (int rounds : List.of(5, 6, 7, 9, 11, 12)) {
            var sample = new GlockProtocol.Snapshot(UUID.randomUUID(), 1, 4, rounds, 17, false, true, true,
                    GlockProtocol.Effect.NONE);
            var state = new PackGunState(GunType.M1866_ID, sample);
            var motion = new Kar98Motion(Kar98Motion.Clip.LOOP, sample);
            assertEquals(rounds <= 11 ? state : null, PackGunState.decode(state.encode()));
            assertEquals(rounds <= 11 ? motion : null, Kar98Motion.decodeM1866(motion.encode()));
            assertEquals(rounds <= 8 ? motion : null, Kar98Motion.decodeM870(motion.encode()));
            var m1897 = new PackGunState(GunType.M1897_ID, sample);
            assertEquals(rounds <= 5 ? m1897 : null, PackGunState.decode(m1897.encode()));
        }
    }
}
