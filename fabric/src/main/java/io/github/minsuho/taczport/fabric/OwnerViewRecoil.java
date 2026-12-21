package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.fabric.gunpack.ViewRecoilTrack;
import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;

import java.util.UUID;

final class OwnerViewRecoil {
    private Snapshot equipment;
    private int slot;
    private UUID item;
    private boolean invalidated;
    ViewRecoilTrack track;

    boolean accept(Snapshot state, int currentSlot, UUID currentItem) {
        if (!observeEquipment(state)) {
            return false;
        }
        if (item == null && state.effect() == Effect.NONE && currentItem != null) {
            slot = currentSlot;
            item = currentItem;
        }
        return matches(currentSlot, currentItem) && state.effect() == Effect.SHOT;
    }

    void bindConfirmed(Snapshot state, int currentSlot, UUID currentItem) {
        if (observeEquipment(state)) {
            matches(currentSlot, currentItem);
            slot = currentSlot;
            item = currentItem;
            invalidated = false;
        }
    }

    private boolean observeEquipment(Snapshot state) {
        if (equipment != null && (!state.session().equals(equipment.session()) || state.entityId() != equipment.entityId())) {
            return false;
        }
        if (!state.equipped()) {
            clear();
            return false;
        }
        if (equipment != null && state.equipment() < equipment.equipment()) {
            return false;
        }
        if (equipment == null || state.equipment() != equipment.equipment()) {
            clear();
            equipment = state;
        }
        return true;
    }

    boolean matches(int currentSlot, UUID currentItem) {
        if (item != null && (slot != currentSlot || !item.equals(currentItem))) {
            invalidated = true;
            track = null;
        }
        return item != null && !invalidated;
    }

    boolean bound() {
        return item != null && !invalidated;
    }

    void clear() {
        equipment = null;
        item = null;
        invalidated = false;
        track = null;
    }
}
