package io.github.minsuho.taczport.protocol;

import io.github.minsuho.taczport.gun.GunPackCatalog;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** A normal fire request with an optional display route for this shot and full pack ID. */
public record PackMuzzleRequest(GlockProtocol.Request action, String id) {
    public static final String CHANNEL = "taczport:pack_muzzle_request";
    public static final String AUTO_CHANNEL = "taczport:pack_auto_muzzle_request";
    public static final int MAX_BYTES = GlockProtocol.ACTION_BYTES + GunPackCatalog.MAX_ID_LENGTH;

    public byte[] encode() {
        byte[] name = id.getBytes(StandardCharsets.US_ASCII);
        return ByteBuffer.allocate(GlockProtocol.ACTION_BYTES + name.length)
                .put(GlockProtocol.encode(action)).put(name).array();
    }

    public static PackMuzzleRequest decode(byte[] bytes) {
        return decode(bytes, GlockProtocol.Action.FIRE);
    }

    public static PackMuzzleRequest decodeAuto(byte[] bytes) {
        return decode(bytes, GlockProtocol.Action.AUTO_FIRE);
    }

    private static PackMuzzleRequest decode(byte[] bytes, GlockProtocol.Action expected) {
        if (bytes.length <= GlockProtocol.ACTION_BYTES || bytes.length > MAX_BYTES) {
            return null;
        }
        var action = GlockProtocol.request(Arrays.copyOf(bytes, GlockProtocol.ACTION_BYTES));
        String id = new String(bytes, GlockProtocol.ACTION_BYTES, bytes.length - GlockProtocol.ACTION_BYTES,
                StandardCharsets.US_ASCII);
        return action != null && action.action() == expected && GunPackCatalog.validId(id)
                ? new PackMuzzleRequest(action, id) : null;
    }
}
