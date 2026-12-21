package io.github.minsuho.taczport.fabric.gunpack;

import java.util.UUID;

/** Equipment evidence for a return to the item that is still being put away. */
record HandReturn(UUID session, int slot, UUID item, long originalEquipment, long intermediateEquipment) {
    boolean accepts(UUID session, int slot, UUID item, long equipment, boolean identified) {
        if (!this.session.equals(session) || this.slot != slot || !this.item.equals(item)) {
            return false;
        }
        if (equipment == originalEquipment) {
            return intermediateEquipment == originalEquipment;
        }
        // Without a received intermediate state, a new number could be for either slot.
        return equipment > intermediateEquipment && (intermediateEquipment != originalEquipment || identified);
    }

    boolean replacedBySettledHand(UUID session, int slot, UUID item, UUID renderedItem,
                                  long equipment, long unconfirmedEquipment) {
        // A delayed snapshot already seen during this return cannot establish another equip.
        return this.session.equals(session) && this.slot != slot && item != null && !this.item.equals(item)
                && item.equals(renderedItem) && equipment > unconfirmedEquipment;
    }
}
