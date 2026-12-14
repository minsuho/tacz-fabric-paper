package io.github.minsuho.taczport.gun;

public final class GlockActionWindow {
    private final long equippedAt;
    private final GunType gunType;
    private long lastSequence;
    private long nextShot;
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
        return tick >= equippedAt + gunType.drawTicks && tick >= nextShot && tick >= readyAt;
    }

    public void shot(long tick) {
        nextShot = tick + gunType.shotTicks;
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
