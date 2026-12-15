package io.github.minsuho.taczport.gun;

import java.util.UUID;

public enum GunType {
    GLOCK_17(1, "glock17", "tacz:glock_17", "Glock 17", AmmoType.NINE_MM, 17, 7, 3, 21, 30, 33, 38, 0),
    DEAGLE(2, "deagle", "tacz:deagle", "Desert Eagle", AmmoType.FIFTY_AE, 7, 7, 4, 24, 33, 34, 40, 0),
    M4A1(3, "m4a1", "tacz:m4a1", "M4A1", AmmoType.NATO_556, 30, 6, 2, 28, 38, 38, 44, 800),
    HK416D(4, "hk416d", "tacz:hk416d", "HK416D", AmmoType.NATO_556, 30, 10, 2, 26, 40, 38, 46, 943),
    B93R(5, "b93r", "tacz:b93r", "B93R", AmmoType.NINE_MM, 20, 7, 2, 24, 36, 31, 42, 0);

    public static final String M4A1_OPTIC_ID = "tacz:sight_exp3";
    public static final String M4A1_STOCK_ID = "tacz:stock_m4ss";
    public static final String HK416D_STOCK_ID = "tacz:stock_hk_slim_line";

    public final int storageTag;
    public final String name;
    public final String packId;
    public final String displayName;
    public final AmmoType ammoType;
    public final String modelId;
    public final int capacity;
    final int drawTicks;
    final int shotTicks;
    final int tacticalFeed;
    final int tacticalReady;
    final int emptyFeed;
    final int emptyReady;
    final int repeatRpm;

    GunType(int storageTag, String name, String packId, String displayName, AmmoType ammoType, int capacity, int drawTicks,
           int shotTicks, int tacticalFeed, int tacticalReady, int emptyFeed, int emptyReady, int repeatRpm) {
        this.storageTag = storageTag;
        this.name = name;
        this.packId = packId;
        this.displayName = displayName;
        this.ammoType = ammoType;
        this.modelId = "taczport:" + name + "_preview";
        this.capacity = capacity;
        this.drawTicks = drawTicks;
        this.shotTicks = shotTicks;
        this.tacticalFeed = tacticalFeed;
        this.tacticalReady = tacticalReady;
        this.emptyFeed = emptyFeed;
        this.emptyReady = emptyReady;
        this.repeatRpm = repeatRpm;
    }

    public static GunType fromStorageTag(int tag) {
        return switch (tag) {
            case 1 -> GLOCK_17;
            case 2 -> DEAGLE;
            case 3 -> M4A1;
            case 4 -> HK416D;
            case 5 -> B93R;
            default -> null;
        };
    }

    public String itemModelId() {
        return usesModelMarker() ? "minecraft:crossbow" : modelId;
    }

    public boolean usesModelMarker() {
        return this == HK416D || this == B93R;
    }

    public boolean hasFireSelector() {
        return hasAutomaticFire() || this == B93R;
    }

    public boolean hasAutomaticFire() {
        return repeatRpm > 0;
    }

    public boolean supportsMode(FireMode mode) {
        return mode == FireMode.SEMI || mode == defaultMode();
    }

    public FireMode defaultMode() {
        if (this == B93R) {
            return FireMode.BURST;
        }
        return hasAutomaticFire() ? FireMode.AUTO : FireMode.SEMI;
    }

    public GlockState newItem() {
        return new GlockState(UUID.randomUUID(), capacity - 1, true, this, defaultMode());
    }
}
