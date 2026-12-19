package io.github.minsuho.taczport.protocol;

import java.nio.ByteBuffer;
import java.util.UUID;

public record RefitClick(UUID token, int slot) {
    public static final String CHANNEL = PortProtocol.NAMESPACE + ":refit_click";
    public static final String LASER_LAYOUT_CHANNEL = PortProtocol.NAMESPACE + ":refit_laser_layout";
    public static final String MARKER = "taczport:refit/";
    public static final int BYTES = 17;

    public byte[] encode() {
        return ByteBuffer.allocate(BYTES).putLong(token.getMostSignificantBits())
                .putLong(token.getLeastSignificantBits()).put((byte) slot).array();
    }

    public static RefitClick decode(byte[] bytes) {
        if (bytes.length != BYTES) {
            return null;
        }
        var data = ByteBuffer.wrap(bytes);
        var token = new UUID(data.getLong(), data.getLong());
        int slot = Byte.toUnsignedInt(data.get());
        return slot < 45 ? new RefitClick(token, slot) : null;
    }
}
