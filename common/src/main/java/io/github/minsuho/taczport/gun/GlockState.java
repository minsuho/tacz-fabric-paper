package io.github.minsuho.taczport.gun;

import java.util.UUID;

public record GlockState(UUID id, int magazine, boolean chambered, GunType gunType, FireMode fireMode, boolean optic) {
    public GlockState(UUID id, int magazine, boolean chambered) {
        this(id, magazine, chambered, GunType.GLOCK_17);
    }

    public GlockState(UUID id, int magazine, boolean chambered, GunType gunType) {
        this(id, magazine, chambered, gunType, FireMode.SEMI);
    }

    public GlockState(UUID id, int magazine, boolean chambered, GunType gunType, FireMode fireMode) {
        this(id, magazine, chambered, gunType, fireMode, false);
    }

    public GlockState {
        if (id == null || gunType == null || magazine < 0 || magazine > gunType.capacity || fireMode == null
                || (!gunType.hasFireSelector() && fireMode != FireMode.SEMI) || (gunType != GunType.M4A1 && optic)) {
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
        return new GlockState(id, Math.max(0, remaining - 1), remaining > 0, gunType, fireMode, optic);
    }

    public GlockState load(int rounds) {
        if (rounds < 0 || rounds > gunType.capacity - magazine) {
            throw new IllegalArgumentException("Invalid reload amount");
        }
        int filled = magazine + rounds;
        boolean feedChamber = total() == 0 && filled > 0;
        return new GlockState(id, filled - (feedChamber ? 1 : 0), chambered || feedChamber, gunType, fireMode, optic);
    }

    public GlockState selectFireMode() {
        if (!gunType.hasFireSelector()) {
            return this;
        }
        return new GlockState(id, magazine, chambered, gunType, fireMode == FireMode.AUTO ? FireMode.SEMI : FireMode.AUTO, optic);
    }

    public GlockState withOptic(boolean installed) {
        return optic == installed ? this : new GlockState(id, magazine, chambered, gunType, fireMode, installed);
    }
}
