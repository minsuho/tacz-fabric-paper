package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HotMinigunSlotsTest {
    @Test
    void absentAndColdInventoriesDoNotVisitSlotsOnTicks() {
        var slots = new HotMinigunSlots<Integer>();
        for (int owner = 0; owner < 150; owner++) {
            for (int slot = 0; slot < ReloadAmmo.SLOT_COUNT; slot++) {
                slots.observe(owner, slot, false);
            }
        }
        assertTrue(slots.isEmpty());
        for (int tick = 0; tick < 20; tick++) {
            slots.cool((owner, slot) -> fail("Idle inventory was visited"));
        }
    }

    @Test
    void slotChangesAndTransfersCoolOnceAndDropColdOrDisconnectedOwners() {
        var slots = new HotMinigunSlots<String>();
        Map<Integer, MinigunHeat> source = new HashMap<>(Map.of(
                8, new MinigunHeat(5000, true), 21, new MinigunHeat(20_000, false)));
        Map<Integer, MinigunHeat> recipient = new HashMap<>();
        var inventories = Map.of("source", source, "recipient", recipient);
        slots.observe("source", 8, true);
        slots.observe("source", 21, true);

        recipient.put(40, source.remove(21));
        slots.observe("source", 21, false);
        slots.observe("recipient", 40, true);
        slots.observe("recipient", 40, true);

        java.util.function.BiPredicate<String, Integer> cool = (owner, slot) -> {
            var items = inventories.get(owner);
            var cooled = items.get(slot).coolStowed();
            items.put(slot, cooled);
            return cooled.amount() > 0;
        };
        slots.cool(cool);
        assertEquals(new MinigunHeat(1750, true), source.get(8));
        assertEquals(new MinigunHeat(16_750, false), recipient.get(40));

        slots.cool(cool);
        assertEquals(MinigunHeat.COLD, source.get(8));
        assertFalse(slots.tracks("source", 8));
        slots.forget("recipient");
        assertTrue(slots.isEmpty());
        slots.cool((owner, slot) -> fail("Finished or disconnected inventory was visited"));
        assertEquals(new MinigunHeat(13_500, false), recipient.get(40));
    }
}
