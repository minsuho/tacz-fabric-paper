package io.github.minsuho.taczport.gun;

import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;

public final class ReloadAmmo {
    // The original player inventory has 36 main slots, four armor slots, then the off hand.
    public static final int SLOT_COUNT = 41;

    private ReloadAmmo() {
    }

    public static int reserve(IntUnaryOperator availableAt) {
        int total = 0;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            total += availableAt.applyAsInt(slot);
        }
        return total;
    }

    public static int take(int needed, IntBinaryOperator takeFromSlot) {
        int remaining = needed;
        for (int slot = 0; slot < SLOT_COUNT && remaining > 0; slot++) {
            remaining -= takeFromSlot.applyAsInt(slot, remaining);
        }
        return needed - remaining;
    }
}
