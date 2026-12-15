package io.github.minsuho.taczport.gun;

public enum AmmoType {
    NINE_MM(1, "tacz:9mm", 60),
    FIFTY_AE(2, "tacz:50ae", 48),
    NATO_556(3, "tacz:556x45", 60);

    // These numbers are already stored on loose ammo items on both platforms.
    public final int storageTag;
    public final String packId;
    public final int stackSize;

    AmmoType(int storageTag, String packId, int stackSize) {
        this.storageTag = storageTag;
        this.packId = packId;
        this.stackSize = stackSize;
    }

    public static AmmoType fromStorageTag(int tag) {
        return switch (tag) {
            case 1 -> NINE_MM;
            case 2 -> FIFTY_AE;
            case 3 -> NATO_556;
            default -> null;
        };
    }

    public static AmmoType fromPackId(String id) {
        for (AmmoType type : values()) {
            if (type.packId.equals(id)) {
                return type;
            }
        }
        return null;
    }
}
