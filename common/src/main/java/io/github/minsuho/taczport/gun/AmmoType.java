package io.github.minsuho.taczport.gun;

public final class AmmoType {
    public static final AmmoType NINE_MM = new AmmoType(Kind.NINE_MM, 1, "tacz:9mm", 60);
    public static final AmmoType FIFTY_AE = new AmmoType(Kind.FIFTY_AE, 2, "tacz:50ae", 48);
    public static final AmmoType NATO_556 = new AmmoType(Kind.NATO_556, 3, "tacz:556x45", 60);

    public enum Kind { NINE_MM, FIFTY_AE, NATO_556 }
    private final Kind kind;

    // These numbers are already stored on loose ammo items on both platforms.
    public final int storageTag;
    public final String packId;
    public final int stackSize;

    private AmmoType(Kind kind, int storageTag, String packId, int stackSize) {
        this.kind = kind;
        this.storageTag = storageTag;
        this.packId = packId;
        this.stackSize = stackSize;
    }

    static AmmoType external(String id, int stackSize) {
        return new AmmoType(null, 0, id, stackSize);
    }

    public boolean external() {
        return kind == null;
    }

    public Kind kind() {
        return kind;
    }

    public static AmmoType[] values() {
        return new AmmoType[]{NINE_MM, FIFTY_AE, NATO_556};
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
