package io.github.minsuho.taczport.protocol;

import java.nio.ByteBuffer;
import java.util.UUID;

/** Optional owner-only confirmation for the current equipment's inspect input. */
public record InspectDrawReady(UUID session, long equipment, int entityId, int slot, UUID item) {
    public static final String CHANNEL = "taczport:inspect_draw_ready";
    public static final int BYTES = 2 * 16 + Long.BYTES + Integer.BYTES + 1;

    public byte[] encode() {
        return ByteBuffer.allocate(BYTES)
                .putLong(session.getMostSignificantBits()).putLong(session.getLeastSignificantBits())
                .putLong(equipment).putInt(entityId).put((byte) slot)
                .putLong(item.getMostSignificantBits()).putLong(item.getLeastSignificantBits()).array();
    }

    public static InspectDrawReady decode(byte[] bytes) {
        if (bytes.length != BYTES) {
            return null;
        }
        var data = ByteBuffer.wrap(bytes);
        var session = new UUID(data.getLong(), data.getLong());
        long equipment = data.getLong();
        int entityId = data.getInt();
        int slot = Byte.toUnsignedInt(data.get());
        return equipment > 0 && entityId > 0 && slot < 9
                ? new InspectDrawReady(session, equipment, entityId, slot, new UUID(data.getLong(), data.getLong()))
                : null;
    }

    public boolean matches(GlockProtocol.Snapshot state, int heldSlot) {
        return state != null && state.equipped() && session.equals(state.session())
                && equipment == state.equipment() && entityId == state.entityId() && slot == heldSlot;
    }
}
