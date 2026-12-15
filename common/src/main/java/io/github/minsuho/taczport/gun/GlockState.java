package io.github.minsuho.taczport.gun;

import java.util.UUID;

public record GlockState(UUID id, int magazine, boolean chambered, GunType gunType, FireMode fireMode) {
    public GlockState(UUID id, int magazine, boolean chambered) {
        this(id, magazine, chambered, GunType.GLOCK_17);
    }

    public GlockState(UUID id, int magazine, boolean chambered, GunType gunType) {
        this(id, magazine, chambered, gunType, FireMode.SEMI);
    }

    public GlockState {
        if (id == null || gunType == null || magazine < 0 || magazine > gunType.capacity || fireMode == null
                || (gunType != GunType.M4A1 && fireMode != FireMode.SEMI)) {
            throw new IllegalArgumentException("Invalid gun item state");
        }
    }

    public int total() {
        return magazine + (chambered ? 1 : 0);
    }

    public GlockState fire() {
        if (total() == 0) {
            return this;
        }
        int remaining = magazine - (chambered ? 0 : 1);
        return new GlockState(id, Math.max(0, remaining - 1), remaining > 0, gunType, fireMode);
    }

    public GlockState load(int rounds) {
        if (rounds < 0 || rounds > gunType.capacity - magazine) {
            throw new IllegalArgumentException("Invalid reload amount");
        }
        int filled = magazine + rounds;
        boolean feedChamber = total() == 0 && filled > 0;
        return new GlockState(id, filled - (feedChamber ? 1 : 0), chambered || feedChamber, gunType, fireMode);
    }

    public GlockState selectFireMode() {
        if (gunType != GunType.M4A1) {
            return this;
        }
        return new GlockState(id, magazine, chambered, gunType, fireMode == FireMode.AUTO ? FireMode.SEMI : FireMode.AUTO);
    }
}
