package io.github.minsuho.taczport.protocol;

import java.nio.ByteBuffer;

/** Client-only appearance of a tracked block. No inventory or recipe state is sent. */
public record WorkbenchVisual(int x, int y, int z, boolean gunWorkbench) {
    public static final String CHANNEL = "taczport:workbench_visual";
    public static final int BYTES = Integer.BYTES * 3 + 1;

    public byte[] encode() {
        return ByteBuffer.allocate(BYTES).putInt(x).putInt(y).putInt(z).put((byte) (gunWorkbench ? 1 : 0)).array();
    }

    public static WorkbenchVisual decode(byte[] bytes) {
        if (bytes.length != BYTES || (bytes[BYTES - 1] != 0 && bytes[BYTES - 1] != 1)) {
            throw new IllegalArgumentException("Malformed workbench appearance");
        }
        var data = ByteBuffer.wrap(bytes);
        return new WorkbenchVisual(data.getInt(), data.getInt(), data.getInt(), data.get() == 1);
    }
}
