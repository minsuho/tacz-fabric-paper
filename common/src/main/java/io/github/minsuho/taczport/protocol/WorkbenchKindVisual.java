package io.github.minsuho.taczport.protocol;

import io.github.minsuho.taczport.gun.WorkbenchKind;

import java.nio.ByteBuffer;

/** Typed workbench appearance. The legacy boolean channel has its own codec. */
public record WorkbenchKindVisual(int x, int y, int z, WorkbenchKind kind) {
    public static final String CHANNEL = "taczport:workbench_kind_visual";
    public static final int BYTES = Integer.BYTES * 3 + 1;

    public byte[] encode() {
        return ByteBuffer.allocate(BYTES).putInt(x).putInt(y).putInt(z).put((byte) kind.wireId()).array();
    }

    public static WorkbenchKindVisual decode(byte[] bytes) {
        if (bytes.length != BYTES) {
            throw new IllegalArgumentException("Malformed workbench appearance");
        }
        var data = ByteBuffer.wrap(bytes);
        var kind = WorkbenchKind.fromWire(bytes[BYTES - 1]);
        if (kind == null) {
            throw new IllegalArgumentException("Unknown workbench kind");
        }
        return new WorkbenchKindVisual(data.getInt(), data.getInt(), data.getInt(), kind);
    }
}
