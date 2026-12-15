package io.github.minsuho.taczport.protocol;

import java.nio.ByteBuffer;
import java.util.UUID;

public record CraftClick(UUID token) {
    public static final String CHANNEL = PortProtocol.NAMESPACE + ":craft_exp3";
    public static final String MARKER = "taczport:craft_exp3/";
    public static final int BYTES = 16;

    public byte[] encode() {
        return ByteBuffer.allocate(BYTES).putLong(token.getMostSignificantBits())
                .putLong(token.getLeastSignificantBits()).array();
    }

    public static CraftClick decode(byte[] bytes) {
        if (bytes.length != BYTES) {
            return null;
        }
        ByteBuffer data = ByteBuffer.wrap(bytes);
        return new CraftClick(new UUID(data.getLong(), data.getLong()));
    }
}
