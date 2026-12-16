package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.Kar98Motion;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.github.minsuho.taczport.gun.Kar98Action.Step.*;
import static org.junit.jupiter.api.Assertions.*;

class Kar98ActionTest {
    private final GunType type = GunType.kar98(AmmoType.external("tacz:792x57", 36), 250,
            new Kar98Action.Timing(12, 14, 18, 56, 60, 15, 14, 9, 12));

    @Test
    void aTriggerWithAnEmptyChamberSettlesOneInternalTransferWithoutFiring() {
        var loaded = type.craftItem().loadKar98(5);
        var window = new GlockActionWindow(0, type);
        assertTrue(window.tryShot(20, loaded, false));
        var fired = loaded.fire();
        assertEquals(4, fired.magazine());
        assertFalse(fired.chambered());
        assertSame(fired, fired.fire());
        assertFalse(window.startManualCycle(24, fired));
        assertTrue(window.accept(1));
        assertFalse(window.accept(1));
        assertTrue(window.startManualCycle(25, fired));
        assertFalse(window.startManualCycle(26, fired));
        assertFalse(window.tryShot(26, fired, false));
        assertNull(window.takeManualStep(38, fired, () -> false));
        assertEquals(BOLT_FEED, window.takeManualStep(39, fired, () -> false));
        var cycled = fired.cycleManual();
        assertEquals(fired.total(), cycled.total());
        assertEquals(3, cycled.magazine());
        assertTrue(cycled.chambered());
        assertSame(cycled, cycled.cycleManual());
        assertFalse(window.tryShot(42, cycled, false));
        assertNull(window.takeManualStep(43, cycled, () -> false));
        assertTrue(window.tryShot(43, cycled, false));
        assertEquals(loaded.id(), cycled.id());
    }

    @Test
    void emptyClipReloadHasOneFeedAndCancellationBeforeItDoesNotSettleAnything() {
        var empty = type.craftItem();
        var window = new GlockActionWindow(0, type);
        window.beginReload(20, empty);
        assertNull(window.takeManualStep(75, empty, () -> true));
        assertTrue(window.cancelKar98Reload(75));
        assertFalse(window.cancelKar98Reload(76));
        assertNull(window.takeManualStep(76, empty, () -> true));
        assertNull(window.takeManualStep(87, empty, () -> true));
        assertTrue(window.canReload(87));
        window.beginReload(90, empty);
        assertEquals(CLIP_FEED, window.takeManualStep(146, empty, () -> true));
        var partial = empty.loadKar98(2);
        assertEquals(1, partial.magazine());
        assertTrue(partial.chambered());
        assertNull(window.takeManualStep(147, partial, () -> true));
        assertFalse(window.cancelKar98Reload(147));
        assertNull(window.takeManualStep(150, partial, () -> true));
    }

    @Test
    void tacticalReloadCanStopAfterAnApprovedInsertion() {
        var partial = type.craftItem().loadKar98(2).fire();
        assertFalse(partial.chambered());
        var window = new GlockActionWindow(0, type);
        window.beginReload(20, partial);
        assertEquals(LOOP, window.takeManualStep(35, partial, () -> true));
        assertEquals(INSERT, window.takeManualStep(44, partial, () -> true));
        var settled = partial.loadKar98(1);
        assertEquals(partial.magazine(), settled.magazine());
        assertTrue(settled.chambered());
        assertTrue(window.cancelKar98Reload(45));
        assertNull(window.takeManualStep(49, settled, () -> true));
        assertNull(window.takeManualStep(57, settled, () -> true));
        assertEquals(FireMode.SEMI, settled.selectFireMode().fireMode());
    }

    @Test
    void scopedEmptyReloadKeepsIndividualInsertions() {
        var empty = type.craftItem();
        var window = new GlockActionWindow(0, type);
        window.beginReload(20, empty, true);
        assertEquals(LOOP, window.takeManualStep(35, empty, () -> true));
        assertEquals(INSERT, window.takeManualStep(44, empty, () -> true));
        var settled = empty.loadKar98(1);
        assertEquals(0, settled.magazine());
        assertTrue(settled.chambered());
        assertTrue(window.cancelKar98Reload(45));
        assertNull(window.takeManualStep(76, settled, () -> true));
    }

    @Test
    void ownerClipCodecKeepsTheExistingSnapshotContract() {
        var snapshot = new GlockProtocol.Snapshot(UUID.randomUUID(), 3, 4, 0, 36, false, false, true,
                GlockProtocol.Effect.RELOAD);
        var accepted = new Kar98Motion(Kar98Motion.Clip.CLIP_RELOAD, snapshot);
        assertEquals(accepted, Kar98Motion.decode(accepted.encode()));
        assertNull(Kar98Motion.decode(new Kar98Motion(Kar98Motion.Clip.BOLT, snapshot).encode()));
        byte[] invalid = accepted.encode();
        invalid[invalid.length - 1] = (byte) 255;
        assertNull(Kar98Motion.decode(invalid));
    }
}
