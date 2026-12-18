package io.github.minsuho.taczport.gun;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;

/** Slot-change notifications index warm items. A slot is revalidated before cooling. */
public final class HotMinigunSlots<P> {
    private final Map<P, Long> inventories = new HashMap<>();

    public void observe(P owner, int slot, boolean warm) {
        if (slot < 0 || slot >= ReloadAmmo.SLOT_COUNT) {
            return;
        }
        long old = inventories.getOrDefault(owner, 0L);
        long next = warm ? old | (1L << slot) : old & ~(1L << slot);
        if (next != old) {
            if (next == 0) {
                inventories.remove(owner);
            } else {
                inventories.put(owner, next);
            }
        }
    }

    public boolean tracks(P owner, int slot) {
        return slot >= 0 && slot < ReloadAmmo.SLOT_COUNT
                && (inventories.getOrDefault(owner, 0L) & (1L << slot)) != 0;
    }

    public boolean isEmpty() {
        return inventories.isEmpty();
    }

    public void forget(P owner) {
        inventories.remove(owner);
    }

    public void cool(BiPredicate<P, Integer> keepSlot) {
        var iterator = inventories.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            long before = entry.getValue();
            long remaining = 0;
            for (long pending = before; pending != 0; pending &= pending - 1) {
                int slot = Long.numberOfTrailingZeros(pending);
                if (keepSlot.test(entry.getKey(), slot)) {
                    remaining |= 1L << slot;
                }
            }
            if (remaining == 0) {
                iterator.remove();
            } else if (remaining != before) {
                entry.setValue(remaining);
            }
        }
    }
}
