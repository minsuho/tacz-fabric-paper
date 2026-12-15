package io.github.minsuho.taczport.protocol;

import java.nio.ByteBuffer;

/** An approved M4A1 block hit, with the point expressed in block-local coordinates. */
public record M4A1Impact(int x, int y, int z, Face face, float localX, float localY, float localZ) {
    public static final String CHANNEL = "taczport:m4a1_impact";
    public static final int BYTES = 3 * Integer.BYTES + 1 + 3 * Float.BYTES;
    public static final int RANGE = 32;
    private static final float FACE_EPSILON = .001f;
    private static final Face[] FACES = Face.values();

    public enum Face { DOWN, UP, NORTH, SOUTH, WEST, EAST }

    public static M4A1Impact at(int x, int y, int z, Face face, double hitX, double hitY, double hitZ) {
        var impact = new M4A1Impact(x, y, z, face, (float) (hitX - x), (float) (hitY - y), (float) (hitZ - z));
        return impact.valid() ? impact : null;
    }

    private boolean valid() {
        if (face == null || !inBlock(localX) || !inBlock(localY) || !inBlock(localZ)) {
            return false;
        }
        return switch (face) {
            case DOWN -> localY <= FACE_EPSILON;
            case UP -> localY >= 1 - FACE_EPSILON;
            case NORTH -> localZ <= FACE_EPSILON;
            case SOUTH -> localZ >= 1 - FACE_EPSILON;
            case WEST -> localX <= FACE_EPSILON;
            case EAST -> localX >= 1 - FACE_EPSILON;
        };
    }

    private static boolean inBlock(float offset) {
        return offset >= 0f && offset <= 1f;
    }

    public byte[] encode() {
        return ByteBuffer.allocate(BYTES).putInt(x).putInt(y).putInt(z).put((byte) face.ordinal())
                .putFloat(localX).putFloat(localY).putFloat(localZ).array();
    }

    public static M4A1Impact decode(byte[] bytes) {
        if (bytes.length != BYTES) {
            return null;
        }
        var data = ByteBuffer.wrap(bytes);
        int x = data.getInt();
        int y = data.getInt();
        int z = data.getInt();
        int normal = data.get();
        if (normal < 0 || normal >= FACES.length) {
            return null;
        }
        var impact = new M4A1Impact(x, y, z, FACES[normal], data.getFloat(), data.getFloat(), data.getFloat());
        return impact.valid() ? impact : null;
    }
}
