package io.github.minsuho.taczport.gun;

import java.util.UUID;

public enum GunType {
    GLOCK_17(1, "glock17", "tacz:glock_17", "Glock 17", "tacz:9mm", 60, 17, 7, 3, 21, 30, 33, 38),
    DEAGLE(2, "deagle", "tacz:deagle", "Desert Eagle", "tacz:50ae", 48, 7, 7, 4, 24, 33, 34, 40),
    M4A1(3, "m4a1", "tacz:m4a1", "M4A1", "tacz:556x45", 60, 30, 6, 2, 28, 38, 38, 44);

    public static final String M4A1_OPTIC_ID = "tacz:sight_exp3";
    public static final String M4A1_STOCK_ID = "tacz:stock_m4ss";

    public final int storageTag;
    public final String name;
    public final String packId;
    public final String displayName;
    public final String ammoId;
    public final int ammoStackSize;
    public final String modelId;
    public final int capacity;
    final int drawTicks;
    final int shotTicks;
    final int tacticalFeed;
    final int tacticalReady;
    final int emptyFeed;
    final int emptyReady;

    GunType(int storageTag, String name, String packId, String displayName, String ammoId, int ammoStackSize,
           int capacity, int drawTicks,
           int shotTicks, int tacticalFeed, int tacticalReady, int emptyFeed, int emptyReady) {
        this.storageTag = storageTag;
        this.name = name;
        this.packId = packId;
        this.displayName = displayName;
        this.ammoId = ammoId;
        this.ammoStackSize = ammoStackSize;
        this.modelId = "taczport:" + name + "_preview";
        this.capacity = capacity;
        this.drawTicks = drawTicks;
        this.shotTicks = shotTicks;
        this.tacticalFeed = tacticalFeed;
        this.tacticalReady = tacticalReady;
        this.emptyFeed = emptyFeed;
        this.emptyReady = emptyReady;
    }

    public static GunType fromStorageTag(int tag) {
        return switch (tag) {
            case 1 -> GLOCK_17;
            case 2 -> DEAGLE;
            case 3 -> M4A1;
            default -> null;
        };
    }

    public static GunType fromAmmoId(String id) {
        for (GunType type : values()) {
            if (type.ammoId.equals(id)) {
                return type;
            }
        }
        return null;
    }

    public GlockState newItem() {
        return new GlockState(UUID.randomUUID(), capacity - 1, true, this,
                this == M4A1 ? FireMode.AUTO : FireMode.SEMI);
    }
}
