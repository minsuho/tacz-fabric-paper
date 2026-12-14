package io.github.minsuho.taczport.gun;

import java.util.UUID;

public enum Pistol {
    GLOCK_17(1, "tacz:glock_17", "Glock 17", "tacz:9mm", "taczport:glock17_preview", 17, 3, 21, 30, 33, 38),
    DEAGLE(2, "tacz:deagle", "Desert Eagle", "tacz:50ae", "taczport:deagle_preview", 7, 4, 24, 33, 34, 40);

    public final int storageTag;
    public final String packId;
    public final String displayName;
    public final String ammoId;
    public final String modelId;
    public final int capacity;
    final int shotTicks;
    final int tacticalFeed;
    final int tacticalReady;
    final int emptyFeed;
    final int emptyReady;

    Pistol(int storageTag, String packId, String displayName, String ammoId, String modelId, int capacity,
           int shotTicks, int tacticalFeed, int tacticalReady, int emptyFeed, int emptyReady) {
        this.storageTag = storageTag;
        this.packId = packId;
        this.displayName = displayName;
        this.ammoId = ammoId;
        this.modelId = modelId;
        this.capacity = capacity;
        this.shotTicks = shotTicks;
        this.tacticalFeed = tacticalFeed;
        this.tacticalReady = tacticalReady;
        this.emptyFeed = emptyFeed;
        this.emptyReady = emptyReady;
    }

    public static Pistol fromStorageTag(int tag) {
        return switch (tag) {
            case 1 -> GLOCK_17;
            case 2 -> DEAGLE;
            default -> null;
        };
    }

    public GlockState newItem() {
        return new GlockState(UUID.randomUUID(), capacity - 1, true, this);
    }
}
