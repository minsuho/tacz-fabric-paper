package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.InspectDrawHold;

import java.util.function.BooleanSupplier;

public final class GlockActionWindow {
    private static final int TICK_UNITS = 1000;
    private final long equippedAt;
    private final GunType gunType;
    private long lastSequence;
    private long nextShot;
    private boolean automaticCadence;
    private int burstRemaining;
    private long burstStarted;
    private int burstShotIndex;
    private long feedAt;
    private long readyAt;
    private M1014Reload m1014Reload;
    private Taurus943Reload taurus943Reload;
    private final Kar98Action kar98;
    private boolean aiming;
    private long aimChangedAt;
    private long aimedMillis;
    private long lastInventoryFireRequest;
    private boolean inspectDrawPending;

    public GlockActionWindow(long equippedAt) {
        this(equippedAt, GunType.GLOCK_17);
    }

    public GlockActionWindow(long equippedAt, GunType gunType) {
        this.equippedAt = equippedAt;
        this.lastInventoryFireRequest = equippedAt;
        this.gunType = gunType;
        this.kar98 = gunType.manualAction() ? new Kar98Action(gunType.kar98, gunType.cycle) : null;
        this.inspectDrawPending = gunType.inspectDrawTiming;
    }

    public boolean accept(long sequence) {
        if (sequence <= lastSequence) {
            return false;
        }
        lastSequence = sequence;
        return true;
    }

    public boolean ready(long tick) {
        return drawnAndNotReloading(tick) && tick * TICK_UNITS >= nextShot;
    }

    public boolean takeInspectDrawReady(long tick) {
        if (!inspectDrawPending || aiming || !ready(tick)) {
            return false;
        }
        inspectDrawPending = false;
        return true;
    }

    public static boolean reportsInspectDrawHold(String packId) {
        return GunType.M320_ID.equals(packId) || GunType.QBZ_95_ID.equals(packId);
    }

    public int inspectDrawRemaining(long tick) {
        long remaining = equippedAt + gunType.drawTicks - tick;
        return gunType.inspectDrawTiming && reportsInspectDrawHold(gunType.packId)
                && remaining > 0 && remaining <= InspectDrawHold.MAX_TICKS ? (int) remaining : 0;
    }

    private boolean drawnAndNotReloading(long tick) {
        return tick >= equippedAt + gunType.drawTicks && !reloading(tick) && (kar98 == null || !kar98.cycling());
    }

    public boolean canReload(long tick) {
        return gunType.publishesFireMode() && !GunType.usesPreciseTubeReload(gunType.packId)
                && !GunType.HK_MK23_ID.equals(gunType.packId)
                ? drawnAndNotReloading(tick) : ready(tick);
    }

    public boolean canSelectMode(long tick) {
        return !GunType.SPAS_12_ID.equals(gunType.packId) || ready(tick);
    }

    public void shot(long tick) {
        shot(tick, gunType.shotTicks);
    }

    private void shot(long tick, int delay) {
        nextShot = (tick + delay) * TICK_UNITS;
        automaticCadence = false;
    }

    public boolean tryShot(long tick, GlockState gun, boolean repeat) {
        return tryShot(tick, gun, repeat, false);
    }

    public boolean tryShot(long tick, GlockState gun, boolean repeat, boolean hasInventoryAmmo) {
        var burst = gunType.burst;
        boolean burstMode = gun.fireMode() == FireMode.BURST;
        boolean repeats = gun.fireMode() == FireMode.AUTO || (burstMode && burst != null && burst.continuous());
        boolean inventoryFed = gun.heat() != null;
        boolean hasAmmo = inventoryFed ? hasInventoryAmmo : gun.total() > 0;
        if (!ready(tick) || (inventoryFed && gun.heat().locked()) || (repeat && (!repeats || !hasAmmo))
                || (kar98 != null && !gun.chambered() && gun.magazine() > 0)) {
            return false;
        }
        if (inventoryFed) {
            if (!hasAmmo) {
                shot(tick);
                return true;
            }
            lastInventoryFireRequest = tick;
        }
        if (gun.total() == 0 && GunType.isDoubleBarrel(gunType.packId)) {
            return true;
        }
        if (burstMode && burst != null) {
            burstRemaining = inventoryFed ? burst.count() - 1 : Math.min(gun.total(), burst.count()) - gun.immediateShots();
            burstStarted = tick;
            burstShotIndex = 1;
            nextShot = (tick + burst.cooldownTicks()) * TICK_UNITS;
            automaticCadence = false;
        } else if (repeat) {
            // Carry only the fractional tick rounding. Delays never queue extra shots.
            long now = tick * TICK_UNITS;
            int interval = Math.round(20 * 60 * TICK_UNITS / (float) gunType.repeatRpm);
            nextShot = (automaticCadence && now - nextShot < TICK_UNITS ? nextShot : now) + interval;
            automaticCadence = true;
        } else {
            shot(tick, gunType.shotTicks(gun.fireMode()));
        }
        return true;
    }

    // This confirms a rejected input without advancing the firing window.
    public boolean canConfirmLockedEmptyMinigun(long tick, GlockState gun, boolean hasInventoryAmmo) {
        return GunType.MINIGUN_ID.equals(gunType.packId) && gun.gunType() == gunType
                && gun.heat() != null && gun.heat().locked() && !hasInventoryAmmo
                && burstRemaining == 0 && ready(tick);
    }

    public boolean takeBurstShot(long tick, GlockState gun) {
        if (burstRemaining == 0) {
            return false;
        }
        if (!drawnAndNotReloading(tick) || (gun.heat() == null && (gun.fireMode() != FireMode.BURST || gun.total() == 0))) {
            cancelBurst();
            return false;
        }
        if ((tick - burstStarted) * gunType.burst.rpm() < burstShotIndex * 20 * 60) {
            return false;
        }
        burstRemaining--;
        burstShotIndex++;
        return true;
    }

    public GlockState coolHeld(long tick, GlockState gun) {
        return gun.withHeat(gun.heat().coolHeld(tick - lastInventoryFireRequest));
    }

    public void cancelBurst() {
        burstRemaining = 0;
    }

    public void beginReload(long tick, boolean empty) {
        beginReload(tick, empty, null);
    }

    public void beginReload(long tick, boolean empty, ExtendedMagazine extension) {
        beginMagazineReload(tick, empty, extension == null ? null : extension.timing());
    }

    private void beginMagazineReload(long tick, boolean empty, ExtendedMagazine.Timing timing) {
        cancelBurst();
        aiming = false;
        if (timing == null) {
            feedAt = tick + (empty ? gunType.emptyFeed : gunType.tacticalFeed);
            readyAt = tick + (empty ? gunType.emptyReady : gunType.tacticalReady);
        } else {
            feedAt = tick + (empty ? timing.emptyFeed() : timing.tacticalFeed());
            readyAt = tick + (empty ? timing.emptyReady() : timing.tacticalReady());
        }
    }

    public void beginReload(long tick, GlockState gun) {
        beginReload(tick, gun, false);
    }

    public void beginReload(long tick, GlockState gun, boolean kar98Scoped) {
        if (gunType.kar98 != null) {
            kar98.reload(tick, gun.total() == 0 && !kar98Scoped);
            return;
        }
        if (GunType.TAURUS_943_ID.equals(gunType.packId)) {
            aiming = false;
            taurus943Reload = new Taurus943Reload(tick);
            return;
        }
        if (gunType.m1014Reload == null) {
            var timing = gun.extendedMagazine() != null ? gun.extendedMagazine().timing(gun.fireMode())
                    : gunType.reloadTiming(gun.fireMode());
            beginMagazineReload(tick, gun.total() == 0, timing);
            return;
        }
        cancelBurst();
        if (!GunType.M1866_ID.equals(gunType.packId)) {
            aiming = false;
        }
        boolean precise = GunType.usesPreciseTubeReload(gunType.packId);
        m1014Reload = new M1014Reload(tick, gunType.m1014Reload.forMode(gun.fireMode()),
                precise ? gun.total() == 0 : !gun.chambered(), precise);
    }

    public boolean startManualCycle(long tick, GlockState gun) {
        if (kar98 == null || gun.chambered() || gun.magazine() == 0 || !ready(tick)) {
            return false;
        }
        kar98.bolt(tick);
        return true;
    }

    public boolean startAutomaticCycle(long tick, GlockState gun) {
        return GunType.usesPreciseTubeReload(gunType.packId) && startManualCycle(tick, gun);
    }

    public Kar98Action.Step takeManualStep(long tick, GlockState gun, BooleanSupplier hasAmmo) {
        return kar98 == null ? null : kar98.advance(tick, gun, hasAmmo, fastCycle(tick));
    }

    public boolean cancelKar98Reload(long tick) {
        return kar98 != null && kar98.cancelReload(tick);
    }

    public boolean m1014StepDue(long tick) {
        return m1014Reload != null && m1014Reload.due(tick);
    }

    public M1014Reload.Step takeM1014Step(long tick, GlockState gun, BooleanSupplier hasAmmo) {
        return m1014Reload == null ? M1014Reload.Step.NONE : m1014Reload.advance(tick, gun, hasAmmo);
    }

    public boolean finishM1014Reload(long tick) {
        return m1014Reload != null && m1014Reload.finish(tick);
    }

    public Taurus943Reload.Step takeTaurus943Step(long tick, GlockState gun, BooleanSupplier hasAmmo) {
        return taurus943Reload == null ? Taurus943Reload.Step.NONE : taurus943Reload.advance(tick, gun, hasAmmo);
    }

    public boolean finishTaurus943Reload(long tick) {
        return taurus943Reload != null && taurus943Reload.finish(tick);
    }

    public boolean blocksMagazineExchange(long tick) {
        return feedAt != 0 || reloading(tick);
    }

    public boolean takeFeed(long tick) {
        if (feedAt == 0 || tick < feedAt) {
            return false;
        }
        feedAt = 0;
        return true;
    }

    public void cancelReload() {
        feedAt = 0;
        readyAt = 0;
        m1014Reload = null;
        taurus943Reload = null;
    }

    public boolean reloading(long tick) {
        return tick < readyAt || taurus943Reload != null && taurus943Reload.active(tick)
                || m1014Reload != null && m1014Reload.reloading(tick) || kar98 != null && kar98.reloading();
    }

    public boolean aiming() {
        return aiming;
    }

    public boolean canAim(long tick) {
        return GunType.M1866_ID.equals(gunType.packId) ? tick >= equippedAt + gunType.drawTicks : ready(tick);
    }

    public void aim(boolean aim, long tick) {
        if (aim != aiming && GunType.M1866_ID.equals(gunType.packId)) {
            aimedMillis = aimMillis(tick);
            aimChangedAt = tick;
        }
        aiming = aim;
    }

    public boolean fastCycle(long tick) {
        return GunType.M1866_ID.equals(gunType.packId) && aimMillis(tick) * 2 < gunType.cycle.aimMillis();
    }

    private long aimMillis(long tick) {
        long change = (tick - aimChangedAt) * 50;
        return Math.clamp(aimedMillis + (aiming ? change : -change), 0, gunType.cycle.aimMillis());
    }

    public boolean emptySingleShellEnding() {
        return m1014Reload != null && m1014Reload.emptyEnding();
    }
}
