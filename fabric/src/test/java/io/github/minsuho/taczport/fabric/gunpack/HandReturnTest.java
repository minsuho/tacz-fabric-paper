package io.github.minsuho.taczport.fabric.gunpack;

import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HandReturnTest {
    private static final UUID SESSION = new UUID(1, 2);
    private static final UUID ITEM = new UUID(3, 4);

    @Test
    void returnsToSameEquipmentWithoutAnIntermediateReceipt() {
        var returning = new HandReturn(SESSION, 0, ITEM, 1, 1);
        assertTrue(returning.accepts(SESSION, 0, ITEM, 1, false));
        assertFalse(returning.accepts(SESSION, 0, ITEM, 2, false));
        assertFalse(returning.accepts(SESSION, 0, ITEM, 3, false));
        assertTrue(returning.accepts(SESSION, 0, ITEM, 3, true));
    }

    @Test
    void rejectsPreviousEquipmentAfterTheIntermediateReceipt() {
        var returning = new HandReturn(SESSION, 0, ITEM, 1, 2);
        assertFalse(returning.accepts(SESSION, 0, ITEM, 1, true));
        assertFalse(returning.accepts(SESSION, 0, ITEM, 2, true));
        assertTrue(returning.accepts(SESSION, 0, ITEM, 3, false));
    }

    @Test
    void requiresSameSessionSlotAndItemEvenWithIdentification() {
        var returning = new HandReturn(SESSION, 0, ITEM, 1, 1);
        assertFalse(returning.accepts(new UUID(1, 3), 0, ITEM, 3, true));
        assertFalse(returning.accepts(SESSION, 1, ITEM, 3, true));
        assertFalse(returning.accepts(SESSION, 0, new UUID(3, 5), 3, true));
    }

    @Test
    void onlyASettledSubmissionForAnotherSlotAndItemSupersedesThePendingReturn() {
        var returning = new HandReturn(SESSION, 0, ITEM, 1, 1);
        var other = new UUID(3, 5);
        assertTrue(returning.replacedBySettledHand(SESSION, 1, other, other, 3, 2));
        assertFalse(returning.replacedBySettledHand(SESSION, 1, other, other, 2, 2));
        assertFalse(returning.replacedBySettledHand(SESSION, 1, other, ITEM, 3, 2));
        assertFalse(returning.replacedBySettledHand(SESSION, 1, ITEM, ITEM, 3, 2));
        assertFalse(returning.replacedBySettledHand(SESSION, 0, other, other, 3, 2));
        assertFalse(returning.replacedBySettledHand(SESSION, 1, null, null, 3, 2));
        assertFalse(returning.replacedBySettledHand(new UUID(1, 3), 1, other, other, 3, 2));
    }
}
