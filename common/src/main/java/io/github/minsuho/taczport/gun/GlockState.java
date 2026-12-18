package io.github.minsuho.taczport.gun;

import java.util.UUID;

public record GlockState(UUID id, int magazine, boolean chambered, GunType gunType, FireMode fireMode, boolean optic,
                         ExtendedMagazine extendedMagazine, MinigunHeat heat) {
    public GlockState(UUID id, int magazine, boolean chambered, GunType gunType, FireMode fireMode, boolean optic,
                      ExtendedMagazine extendedMagazine) {
        this(id, magazine, chambered, gunType, fireMode, optic, extendedMagazine,
                gunType != null && GunType.inventoryFed(gunType.packId) ? MinigunHeat.COLD : null);
    }

    public GlockState(UUID id, int magazine, boolean chambered, GunType gunType, FireMode fireMode, boolean optic) {
        this(id, magazine, chambered, gunType, fireMode, optic, null);
    }
    public GlockState(UUID id, int magazine, boolean chambered) {
        this(id, magazine, chambered, GunType.GLOCK_17);
    }

    public GlockState(UUID id, int magazine, boolean chambered, GunType gunType) {
        this(id, magazine, chambered, gunType, FireMode.SEMI);
    }

    public GlockState(UUID id, int magazine, boolean chambered, GunType gunType, FireMode fireMode) {
        this(id, magazine, chambered, gunType, fireMode, false);
    }

    public GlockState {
        if (id == null || gunType == null || (extendedMagazine != null && !extendedMagazine.supports(gunType))
                || magazine < 0 || magazine > (extendedMagazine == null ? gunType.capacity : extendedMagazine.capacity())
                || (gunType.openBolt() && chambered) || !gunType.supportsMode(fireMode) || (gunType != GunType.M4A1 && optic)
                || ((heat != null) != GunType.inventoryFed(gunType.packId))) {
            throw new IllegalArgumentException("Invalid gun item state");
        }
    }

    public int total() {
        return magazine + (chambered ? 1 : 0);
    }

    public int capacity() {
        return extendedMagazine == null ? gunType.capacity : extendedMagazine.capacity();
    }

    public GlockState exchangeMagazine(ExtendedMagazine next) {
        return new GlockState(id, 0, chambered, gunType, fireMode, optic, next, heat);
    }

    public int immediateShots() {
        return Math.min(total(), fireMode == FireMode.BURST && gunType.burst != null && gunType.burst.simultaneous() ? gunType.burst.count() : 1);
    }

    public GlockState fire() {
        if (gunType.manualAction()) {
            if (!chambered) {
                return this;
            }
            var fired = withAmmo(magazine, false);
            // The fixed SPAS-12 BURST script calls shootOnce once, then chambers one tube round.
            return GunType.SPAS_12_ID.equals(gunType.packId) && fireMode == FireMode.BURST ? fired.cycleManual() : fired;
        }
        if (total() == 0) {
            return this;
        }
        if (gunType.openBolt()) {
            return withAmmo(magazine - 1, false);
        }
        int remaining = magazine - (chambered ? 0 : 1);
        return withAmmo(Math.max(0, remaining - 1), remaining > 0);
    }

    public GlockState cycleManual() {
        return gunType.manualAction() && !chambered && magazine > 0
                ? withAmmo(magazine - 1, true) : this;
    }

    public GlockState loadKar98(int rounds) {
        if (gunType.kar98 == null || rounds < 1 || rounds > capacity() + 1 - total()) {
            throw new IllegalArgumentException("Invalid Kar98 reload amount");
        }
        return withAmmo(magazine + rounds - (chambered ? 0 : 1), true);
    }

    public GlockState load(int rounds) {
        if (rounds < 0 || rounds > capacity() - magazine) {
            throw new IllegalArgumentException("Invalid reload amount");
        }
        int filled = magazine + rounds;
        boolean feedChamber = !gunType.openBolt() && total() == 0 && filled > 0;
        return withAmmo(filled - (feedChamber ? 1 : 0), chambered || feedChamber);
    }

    public boolean needsReload() {
        return magazine < capacity() || gunType.m1014Reload != null && !chambered
                && !GunType.usesPreciseTubeReload(gunType.packId);
    }

    public int roundsToFeed(M1014Reload.Step step) {
        return switch (step) {
            case CHAMBER -> chambered ? 0 : 1;
            case INSERT -> Math.min(1, capacity() - magazine);
            default -> capacity() - magazine;
        };
    }

    public GlockState feed(int count, M1014Reload.Step step) {
        if (step == M1014Reload.Step.NONE) {
            return load(count);
        }
        if (count != 1 || count > roundsToFeed(step) || (step != M1014Reload.Step.CHAMBER && step != M1014Reload.Step.INSERT)) {
            throw new IllegalArgumentException("Invalid single-shell feed");
        }
        return withAmmo(magazine + (step == M1014Reload.Step.INSERT ? 1 : 0), chambered || step == M1014Reload.Step.CHAMBER);
    }

    public GlockState emptyMagazine() {
        return withAmmo(0, chambered);
    }

    private GlockState withAmmo(int magazine, boolean chambered) {
        return new GlockState(id, magazine, chambered, gunType, fireMode, optic, extendedMagazine, heat);
    }

    public GlockState selectFireMode() {
        if (!gunType.hasFireSelector()) {
            return this;
        }
        return new GlockState(id, magazine, chambered, gunType, gunType.nextMode(fireMode), optic, extendedMagazine, heat);
    }

    public GlockState withOptic(boolean installed) {
        return optic == installed ? this : new GlockState(id, magazine, chambered, gunType, fireMode, installed, extendedMagazine, heat);
    }

    public GlockState withHeat(MinigunHeat value) {
        return value.equals(heat) ? this : new GlockState(id, magazine, chambered, gunType, fireMode, optic, extendedMagazine, value);
    }
}
