package io.github.minsuho.taczport.protocol;

import java.util.Arrays;

/** Optional owner-only report that the current equipment is still drawing. */
public record InspectDrawHold(InspectDrawReady equipment, int remainingTicks) {
    public static final String CHANNEL = "taczport:inspect_draw_hold";
    public static final int BYTES = InspectDrawReady.BYTES + 1;
    public static final int MAX_TICKS = 255;

    public byte[] encode() {
        var bytes = Arrays.copyOf(equipment.encode(), BYTES);
        bytes[BYTES - 1] = (byte) remainingTicks;
        return bytes;
    }

    public static InspectDrawHold decode(byte[] bytes) {
        if (bytes.length != BYTES) {
            return null;
        }
        var equipment = InspectDrawReady.decode(Arrays.copyOf(bytes, InspectDrawReady.BYTES));
        int ticks = Byte.toUnsignedInt(bytes[BYTES - 1]);
        return equipment != null && ticks > 0 ? new InspectDrawHold(equipment, ticks) : null;
    }

    public long deadline(long firstStateAt) {
        return firstStateAt + remainingTicks * 50_000_000L;
    }
}
