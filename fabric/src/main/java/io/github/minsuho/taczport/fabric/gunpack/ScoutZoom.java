package io.github.minsuho.taczport.fabric.gunpack;

/** Local view selection for the current Scout-equipped item. */
final class ScoutZoom {
    private long equipment;
    private int slot = -1;
    private boolean alternate;

    void track(long equipment, int slot) {
        if (this.equipment != equipment || this.slot != slot) {
            alternate = false;
            this.equipment = equipment;
            this.slot = slot;
        }
    }

    void toggle() {
        alternate = !alternate;
    }

    boolean alternate() {
        return alternate;
    }

    boolean alternate(long equipment, int slot) {
        return alternate && this.equipment == equipment && this.slot == slot;
    }

    void clear() {
        alternate = false;
        slot = -1;
    }
}
