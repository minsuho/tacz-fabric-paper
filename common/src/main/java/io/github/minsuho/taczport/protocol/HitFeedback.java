package io.github.minsuho.taczport.protocol;

public enum HitFeedback {
    HIT, KILL;

    public static final String CHANNEL = "taczport:hit_feedback";
    public static final String HEADSHOT_CHANNEL = "taczport:headshot_feedback";

    public byte[] encode() {
        return new byte[]{(byte) (this == KILL ? 1 : 0)};
    }

    public static HitFeedback decode(byte[] bytes) {
        if (bytes == null || bytes.length != 1) {
            return null;
        }
        return switch (bytes[0]) {
            case 0 -> HIT;
            case 1 -> KILL;
            default -> null;
        };
    }
}
