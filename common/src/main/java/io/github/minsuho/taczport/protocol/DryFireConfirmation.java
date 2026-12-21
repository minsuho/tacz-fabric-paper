package io.github.minsuho.taczport.protocol;

import java.nio.ByteBuffer;
import java.util.UUID;

/** Owner-only confirmation of a dry FIRE request. The server advertises the channel in both directions. */
public record DryFireConfirmation(UUID session, long equipment, long sequence, int entityId, int slot, UUID item) {
    public static final String CHANNEL = "taczport:dry_fire_confirm";
    public static final int BYTES = 6 * Long.BYTES + Integer.BYTES + 1;

    public byte[] encode() {
        return ByteBuffer.allocate(BYTES)
                .putLong(session.getMostSignificantBits()).putLong(session.getLeastSignificantBits())
                .putLong(equipment).putLong(sequence).putInt(entityId).put((byte) slot)
                .putLong(item.getMostSignificantBits()).putLong(item.getLeastSignificantBits()).array();
    }

    public static DryFireConfirmation decode(byte[] bytes) {
        if (bytes.length != BYTES) {
            return null;
        }
        var data = ByteBuffer.wrap(bytes);
        var session = new UUID(data.getLong(), data.getLong());
        long equipment = data.getLong();
        long sequence = data.getLong();
        int entityId = data.getInt();
        int slot = Byte.toUnsignedInt(data.get());
        return equipment > 0 && sequence > 0 && entityId > 0 && slot < 9
                ? new DryFireConfirmation(session, equipment, sequence, entityId, slot,
                        new UUID(data.getLong(), data.getLong()))
                : null;
    }

    public boolean matches(GlockProtocol.Snapshot state, long pendingSequence, int heldSlot, UUID heldItem) {
        return state != null && state.equipped() && session.equals(state.session())
                && equipment == state.equipment() && entityId == state.entityId()
                && sequence == pendingSequence && slot == heldSlot && item.equals(heldItem);
    }
}
