package io.github.minsuho.taczport.protocol;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DryFireConfirmationTest {
    private final UUID session = UUID.randomUUID();
    private final UUID item = UUID.randomUUID();

    @Test
    void rejectsMalformedConfirmationsWithoutChangingLegacyPacketSizes() {
        var proof = new DryFireConfirmation(session, 5, 12, 9, 8, item);
        byte[] payload = proof.encode();
        assertEquals(DryFireConfirmation.BYTES, payload.length);
        assertEquals(proof, DryFireConfirmation.decode(payload));
        assertNull(DryFireConfirmation.decode(Arrays.copyOf(payload, payload.length - 1)));
        assertNull(DryFireConfirmation.decode(Arrays.copyOf(payload, payload.length + 1)));
        assertNull(DryFireConfirmation.decode(new DryFireConfirmation(session, 0, 12, 9, 8, item).encode()));
        assertNull(DryFireConfirmation.decode(new DryFireConfirmation(session, 5, 0, 9, 8, item).encode()));
        assertNull(DryFireConfirmation.decode(new DryFireConfirmation(session, 5, 12, 0, 8, item).encode()));
        assertNull(DryFireConfirmation.decode(new DryFireConfirmation(session, 5, 12, 9, 9, item).encode()));
        assertEquals(33, GlockProtocol.encode(new GlockProtocol.Request(session, 5, 12, GlockProtocol.Action.FIRE)).length);
        assertEquals(35, GlockProtocol.encode(state(session, 5, 9)).length);
    }

    @Test
    void matchesOnlyTheCurrentRequestAndItem() {
        var proof = new DryFireConfirmation(session, 5, 12, 9, 8, item);
        var equipped = state(session, 5, 9);
        assertTrue(proof.matches(equipped, 12, 8, item));
        assertFalse(proof.matches(equipped, 13, 8, item));
        assertFalse(proof.matches(equipped, 0, 8, item));
        assertFalse(proof.matches(state(UUID.randomUUID(), 5, 9), 12, 8, item));
        assertFalse(proof.matches(state(session, 6, 9), 12, 8, item));
        assertFalse(proof.matches(state(session, 5, 10), 12, 8, item));
        assertFalse(proof.matches(equipped, 12, 7, item));
        assertFalse(proof.matches(equipped, 12, 8, UUID.randomUUID()));
    }

    private static GlockProtocol.Snapshot state(UUID session, long equipment, int owner) {
        return new GlockProtocol.Snapshot(session, equipment, owner, 0, 0, false, false, false, GlockProtocol.Effect.DRY);
    }
}
