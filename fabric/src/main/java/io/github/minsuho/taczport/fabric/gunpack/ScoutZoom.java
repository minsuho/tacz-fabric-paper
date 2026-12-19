package io.github.minsuho.taczport.fabric.gunpack;

/** Local view selection for the current Scout-equipped item. */
final class ScoutZoom {
    private long equipment;
    private int slot = -1;
    private int selection;
    private String optic;

    void track(long equipment, int slot, String optic) {
        if (this.equipment != equipment || this.slot != slot || !optic.equals(this.optic)) {
            selection = 0;
            this.equipment = equipment;
            this.slot = slot;
            this.optic = optic;
        }
    }

    void advance(int views) {
        selection = (selection + 1) % views;
    }

    boolean alternate() {
        return selection != 0;
    }

    int selection(long equipment, int slot, String optic) {
        return this.equipment == equipment && this.slot == slot && optic.equals(this.optic) ? selection : 0;
    }

    void clear() {
        selection = 0;
        slot = -1;
    }
}
