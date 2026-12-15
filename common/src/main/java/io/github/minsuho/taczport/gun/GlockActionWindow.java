package io.github.minsuho.taczport.gun;

public final class GlockActionWindow {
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
        return drawnAndNotReloading(tick) && tick * 2 >= nextShot;
    }

    private boolean drawnAndNotReloading(long tick) {
        return tick >= equippedAt + gunType.drawTicks && tick >= readyAt;
    }

    public boolean canReload(long tick) {
        return gunType == GunType.M4A1 ? drawnAndNotReloading(tick) : ready(tick);
    }

    public void shot(long tick) {
        nextShot = (tick + gunType.shotTicks) * 2;
        automaticCadence = false;
    }

    public boolean tryShot(long tick, GlockState gun, boolean repeat) {
        if (!ready(tick) || (repeat && (gun.fireMode() != FireMode.AUTO || gun.total() == 0))) {
            return false;
        }
        if (repeat) {
            // The M4A1 pack's repeat interval is 1.5 game ticks at 20 TPS.
            // Carry only the half-tick quantization error. Delays never queue extra shots.
            long now = tick * 2;
            nextShot = (automaticCadence && now - nextShot <= 1 ? nextShot : now) + 3;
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
