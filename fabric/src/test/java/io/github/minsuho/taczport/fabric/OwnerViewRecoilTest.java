package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OwnerViewRecoilTest {
    private static final UUID SESSION = new UUID(1, 2);
    private static final UUID ITEM = new UUID(3, 4);
    private static final UUID OTHER = new UUID(3, 5);

    private static Snapshot state(long equipment, Effect effect) {
        return new Snapshot(SESSION, equipment, 6, 1, 5, false, false, false, effect);
    }

    @Test
    void acceptedShotsRequirePreviouslyBoundEquipment() {
        var recoil = new OwnerViewRecoil();
        assertFalse(recoil.accept(state(1, Effect.SHOT), 8, ITEM));
        assertFalse(recoil.accept(state(1, Effect.NONE), 8, ITEM));
        assertFalse(recoil.accept(state(1, Effect.NONE), 8, ITEM));
        assertFalse(recoil.accept(state(1, Effect.DRY), 8, ITEM));
        assertFalse(recoil.accept(state(1, Effect.RELOAD), 8, ITEM));
        assertTrue(recoil.accept(state(1, Effect.SHOT), 8, ITEM));
        // Inventory-fed and multi-shot weapons can have identical consecutive shot state on the wire.
        assertTrue(recoil.accept(state(1, Effect.SHOT), 8, ITEM));
        assertFalse(recoil.accept(new Snapshot(SESSION, 1, 7, 1, 5, false, false, false, Effect.SHOT), 8, ITEM));
        assertFalse(recoil.accept(new Snapshot(OTHER, 1, 6, 1, 5, false, false, false, Effect.SHOT), 8, ITEM));
    }

    @Test
    void aSlotRoundTripAndAReplacementInvalidateOldApprovals() {
        var recoil = new OwnerViewRecoil();
        assertFalse(recoil.accept(state(1, Effect.NONE), 8, ITEM));
        assertFalse(recoil.matches(7, ITEM));
        assertFalse(recoil.accept(state(1, Effect.NONE), 8, ITEM));
        assertFalse(recoil.accept(state(1, Effect.SHOT), 8, ITEM));
        assertFalse(recoil.accept(state(2, Effect.NONE), 8, ITEM));
        assertFalse(recoil.accept(state(1, Effect.SHOT), 8, ITEM));
        assertTrue(recoil.accept(state(2, Effect.SHOT), 8, ITEM));
        assertFalse(recoil.accept(state(2, Effect.SHOT), 8, OTHER));
        assertFalse(recoil.accept(state(3, Effect.NONE), 8, OTHER));
        assertTrue(recoil.accept(state(3, Effect.SHOT), 8, OTHER));
        recoil.clear();
        assertFalse(recoil.accept(state(3, Effect.SHOT), 8, OTHER));
    }

    @Test
    void confirmedEquipmentBindsWithoutANeutralSnapshotOrReplayingAnEffect() {
        var recoil = new OwnerViewRecoil();
        recoil.bindConfirmed(state(3, Effect.RELOAD), 8, ITEM);
        assertNull(recoil.track);
        recoil.bindConfirmed(state(2, Effect.NONE), 7, OTHER);
        assertTrue(recoil.accept(state(3, Effect.SHOT), 8, ITEM));
        assertFalse(recoil.accept(state(2, Effect.SHOT), 8, ITEM));
    }
}
