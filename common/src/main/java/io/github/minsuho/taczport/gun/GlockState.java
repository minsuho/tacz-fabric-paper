package io.github.minsuho.taczport.gun;

import java.util.UUID;

public record GlockState(UUID id, int magazine, boolean chambered) {
    public static final int CAPACITY = 17;

    public GlockState {
        if (id == null || magazine < 0 || magazine > CAPACITY) {
            throw new IllegalArgumentException("Invalid Glock item state");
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
        return new GlockState(id, Math.max(0, remaining - 1), remaining > 0);
    }

    public GlockState load(int rounds) {
        if (rounds < 0 || rounds > CAPACITY - magazine) {
            throw new IllegalArgumentException("Invalid reload amount");
        }
        int filled = magazine + rounds;
        boolean feedChamber = total() == 0 && filled > 0;
        return new GlockState(id, filled - (feedChamber ? 1 : 0), chambered || feedChamber);
    }
}
