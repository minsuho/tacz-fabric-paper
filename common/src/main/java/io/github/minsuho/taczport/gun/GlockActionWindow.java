package io.github.minsuho.taczport.gun;

public final class GlockActionWindow {
    private static final int TICK_UNITS = 1000;
    private final long equippedAt;
    private final GunType gunType;
    private long lastSequence;
    private long nextShot;
    private boolean automaticCadence;
    private long feedAt;
    private long readyAt;
    private boolean aiming;

    public GlockActionWindow(long equippedAt) {
        this(equippedAt, GunType.GLOCK_17);
    }

    public GlockActionWindow(long equippedAt, GunType gunType) {
        this.equippedAt = equippedAt;
        this.gunType = gunType;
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
        return tick >= equippedAt + gunType.drawTicks && tick >= readyAt;
    }

    public boolean canReload(long tick) {
        return gunType.hasFireSelector() ? drawnAndNotReloading(tick) : ready(tick);
    }

    public void shot(long tick) {
        nextShot = (tick + gunType.shotTicks) * TICK_UNITS;
        automaticCadence = false;
    }

    public boolean tryShot(long tick, GlockState gun, boolean repeat) {
        if (!ready(tick) || (repeat && (gun.fireMode() != FireMode.AUTO || gun.total() == 0))) {
            return false;
        }
        if (repeat) {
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

    public void beginReload(long tick, boolean empty) {
        aiming = false;
        feedAt = tick + (empty ? gunType.emptyFeed : gunType.tacticalFeed);
        readyAt = tick + (empty ? gunType.emptyReady : gunType.tacticalReady);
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
    }

    public boolean reloading(long tick) {
        return tick < readyAt;
    }

    public boolean aiming() {
        return aiming;
    }

    public void aim(boolean aim) {
        aiming = aim;
    }
}
