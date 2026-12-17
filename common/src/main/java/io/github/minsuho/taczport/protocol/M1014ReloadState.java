package io.github.minsuho.taczport.protocol;

import io.github.minsuho.taczport.gun.GunType;

import java.nio.ByteBuffer;
import java.util.Arrays;

/** Optional owner-only motion event. Feed and equipment state retain their existing format. */
public record M1014ReloadState(Motion motion, GlockProtocol.Snapshot snapshot) {
    public static final String CHANNEL = "taczport:m1014_reload";
    public static final String TAURUS_943_CHANNEL = "taczport:taurus943_reload";
    public static final int BYTES = 1 + GlockProtocol.STATE_BYTES;

    public enum Motion { INTRO, LOOP, END }

    public byte[] encode() {
        return ByteBuffer.allocate(BYTES).put((byte) motion.ordinal()).put(GlockProtocol.encode(snapshot)).array();
    }

    public static M1014ReloadState decode(byte[] bytes) {
        return decode(bytes, GunType.MAX_PACK_CAPACITY, false);
    }

    public static M1014ReloadState decodeTaurus943(byte[] bytes) {
        return decode(bytes, GunType.TAURUS_943_CAPACITY, true);
    }

    private static M1014ReloadState decode(byte[] bytes, int capacity, boolean openBolt) {
        if (bytes.length != BYTES || bytes[0] < 0 || bytes[0] > 2) {
            return null;
        }
        var motion = Motion.values()[bytes[0]];
        var snapshot = GlockProtocol.snapshot(Arrays.copyOfRange(bytes, 1, bytes.length), capacity);
        return snapshot != null && snapshot.equipped() && snapshot.reloading() && (!openBolt || !snapshot.chambered())
                && snapshot.effect() == (motion == Motion.INTRO ? GlockProtocol.Effect.RELOAD : GlockProtocol.Effect.NONE)
                ? new M1014ReloadState(motion, snapshot) : null;
    }
}
