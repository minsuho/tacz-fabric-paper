package io.github.minsuho.taczport.protocol;

import io.github.minsuho.taczport.gun.GunPackCatalog;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/** An approved visual event with the original vanilla fallback position. */
public record PackObserverShot(int entityId, String id, double x, double y, double z) {
    public static final String CHANNEL = "taczport:pack_observer_shot";
    public static final int RANGE = 32;
    private static final int HEADER_BYTES = Integer.BYTES + 3 * Double.BYTES;
    public static final int MAX_BYTES = HEADER_BYTES + GunPackCatalog.MAX_ID_LENGTH;

    public byte[] encode() {
        byte[] name = id.getBytes(StandardCharsets.US_ASCII);
        return ByteBuffer.allocate(HEADER_BYTES + name.length)
                .putInt(entityId).putDouble(x).putDouble(y).putDouble(z).put(name).array();
    }

    public static PackObserverShot decode(byte[] bytes) {
        if (bytes.length <= HEADER_BYTES || bytes.length > MAX_BYTES) {
            return null;
        }
        var data = ByteBuffer.wrap(bytes);
        int entityId = data.getInt();
        double x = data.getDouble();
        double y = data.getDouble();
        double z = data.getDouble();
        String id = new String(bytes, HEADER_BYTES, data.remaining(), StandardCharsets.US_ASCII);
        return entityId > 0 && GunPackCatalog.validId(id)
                && Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)
                ? new PackObserverShot(entityId, id, x, y, z) : null;
    }
}
