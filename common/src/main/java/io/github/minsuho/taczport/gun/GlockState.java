package io.github.minsuho.taczport.gun;

import java.util.UUID;

public record GlockState(UUID id, int magazine, boolean chambered, GunType gunType) {
    public GlockState(UUID id, int magazine, boolean chambered) {
        this(id, magazine, chambered, GunType.GLOCK_17);
    }

    public GlockState {
        if (id == null || gunType == null || magazine < 0 || magazine > gunType.capacity) {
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
        return new GlockState(id, Math.max(0, remaining - 1), remaining > 0, gunType);
    }

    public GlockState load(int rounds) {
        if (rounds < 0 || rounds > gunType.capacity - magazine) {
            throw new IllegalArgumentException("Invalid reload amount");
        }
        int filled = magazine + rounds;
        boolean feedChamber = total() == 0 && filled > 0;
        return new GlockState(id, filled - (feedChamber ? 1 : 0), chambered || feedChamber, gunType);
    }
}
