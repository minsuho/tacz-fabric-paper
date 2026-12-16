package io.github.minsuho.taczport.gun;

import java.util.function.BooleanSupplier;

public final class GlockActionWindow {
    private static final int TICK_UNITS = 1000;
    // B93R game pack: three rounds at 900 BPM and eight ticks between triggers.
    private static final int BURST_SIZE = 3;
    private static final int BURST_RPM = 900;
    private static final int BURST_COOLDOWN_TICKS = 8;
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
    private final Kar98Action kar98;
    private boolean aiming;

    public GlockActionWindow(long equippedAt) {
        this(equippedAt, GunType.GLOCK_17);
    }

    public GlockActionWindow(long equippedAt, GunType gunType) {
        this.equippedAt = equippedAt;
        this.gunType = gunType;
        this.kar98 = gunType.manualAction() ? new Kar98Action(gunType.kar98, gunType.cycle) : null;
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

    private boolean drawnAndNotReloading(long tick) {
        return tick >= equippedAt + gunType.drawTicks && !reloading(tick) && (kar98 == null || !kar98.cycling());
    }

    public boolean canReload(long tick) {
        return gunType.hasFireSelector() ? drawnAndNotReloading(tick) : ready(tick);
    }

    public void shot(long tick) {
        nextShot = (tick + gunType.shotTicks) * TICK_UNITS;
        automaticCadence = false;
    }

    public boolean tryShot(long tick, GlockState gun, boolean repeat) {
        if (!ready(tick) || (repeat && (gun.fireMode() != FireMode.AUTO || gun.total() == 0))
                || (kar98 != null && !gun.chambered() && gun.magazine() > 0)) {
            return false;
        }
        if (gun.fireMode() == FireMode.BURST) {
            burstRemaining = Math.max(0, Math.min(gun.total(), BURST_SIZE) - 1);
            burstStarted = tick;
            burstShotIndex = 1;
            nextShot = (tick + BURST_COOLDOWN_TICKS) * TICK_UNITS;
            automaticCadence = false;
        } else if (repeat) {
            // Carry only the fractional tick rounding. Delays never queue extra shots.
            long now = tick * TICK_UNITS;
            int interval = Math.round(20 * 60 * TICK_UNITS / (float) gunType.repeatRpm);
            nextShot = (automaticCadence && now - nextShot < TICK_UNITS ? nextShot : now) + interval;
            automaticCadence = true;
        } else {
            shot(tick);
        }
        return true;
    }

    public boolean takeBurstShot(long tick, GlockState gun) {
        if (burstRemaining == 0) {
            return false;
        }
        if (!drawnAndNotReloading(tick) || gun.fireMode() != FireMode.BURST || gun.total() == 0) {
            cancelBurst();
            return false;
        }
        if ((tick - burstStarted) * BURST_RPM < burstShotIndex * 20 * 60) {
            return false;
        }
        burstRemaining--;
        burstShotIndex++;
        return true;
    }

    public void cancelBurst() {
        burstRemaining = 0;
    }

    public void beginReload(long tick, boolean empty) {
        beginReload(tick, empty, null);
    }

    public void beginReload(long tick, boolean empty, ExtendedMagazine extension) {
        cancelBurst();
        aiming = false;
        if (extension == null) {
            feedAt = tick + (empty ? gunType.emptyFeed : gunType.tacticalFeed);
            readyAt = tick + (empty ? gunType.emptyReady : gunType.tacticalReady);
        } else {
            var timing = extension.timing();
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
        if (gunType.m1014Reload == null) {
            beginReload(tick, gun.total() == 0, gun.extendedMagazine());
            return;
        }
        cancelBurst();
        aiming = false;
        m1014Reload = new M1014Reload(tick, gunType.m1014Reload, gun.chambered());
    }

    public boolean startManualCycle(long tick, GlockState gun) {
        if (kar98 == null || gun.chambered() || gun.magazine() == 0 || !ready(tick)) {
            return false;
        }
        kar98.bolt(tick);
        return true;
    }

    public Kar98Action.Step takeManualStep(long tick, GlockState gun, BooleanSupplier hasAmmo) {
        return kar98 == null ? null : kar98.advance(tick, gun, hasAmmo);
    }

    public boolean cancelKar98Reload(long tick) {
        return kar98 != null && kar98.cancelReload(tick);
    }

    public boolean m1014StepDue(long tick) {
        return m1014Reload != null && m1014Reload.due(tick);
    }

    public M1014Reload.Step takeM1014Step(long tick, GlockState gun, BooleanSupplier hasAmmo) {
        return m1014Reload.advance(tick, gun, hasAmmo);
    }

    public boolean finishM1014Reload(long tick) {
        return m1014Reload != null && m1014Reload.finish(tick);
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
    }

    public boolean reloading(long tick) {
        return tick < readyAt || m1014Reload != null && m1014Reload.reloading(tick) || kar98 != null && kar98.reloading();
    }

    public boolean aiming() {
        return aiming;
    }

    public void aim(boolean aim) {
        aiming = aim;
    }
}
