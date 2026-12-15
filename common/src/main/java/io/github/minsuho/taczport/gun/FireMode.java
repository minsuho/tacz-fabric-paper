package io.github.minsuho.taczport.gun;

public enum FireMode {
    SEMI, AUTO;

    public static FireMode fromCode(int code) {
        return switch (code) {
            case 0 -> SEMI;
            case 1 -> AUTO;
            default -> null;
        };
    }
}
