package io.github.minsuho.taczport.gun;

import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;

public final class ReloadAmmo {
    // The original player inventory has 36 main slots, four armor slots, then the off hand.
    public static final int SLOT_COUNT = 41;
    // A finite reserve in this inventory cannot reach this value. The state packet already accepts it.
    public static final int UNLIMITED = Integer.MAX_VALUE;

    public record Feed(int rounds, int virtualRounds) {
    }

    private ReloadAmmo() {
    }

    public static int reserve(IntUnaryOperator availableAt) {
        int total = 0;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            int available = availableAt.applyAsInt(slot);
            if (available == UNLIMITED) {
                return UNLIMITED;
            }
            total += available;
        }
        return total;
    }

    public static boolean hasAmmo(IntUnaryOperator availableAt) {
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (availableAt.applyAsInt(slot) > 0) {
                return true;
            }
        }
        return false;
    }

    public static int take(int needed, IntBinaryOperator takeFromSlot) {
        return feed(needed, takeFromSlot).rounds();
    }

    public static Feed feed(int needed, IntBinaryOperator takeFromSlot) {
        int remaining = needed;
        for (int slot = 0; slot < SLOT_COUNT && remaining > 0; slot++) {
            int taken = takeFromSlot.applyAsInt(slot, remaining);
            if (taken == UNLIMITED) {
                return new Feed(needed, remaining);
            }
            remaining -= taken;
        }
        return new Feed(needed - remaining, 0);
    }
}
