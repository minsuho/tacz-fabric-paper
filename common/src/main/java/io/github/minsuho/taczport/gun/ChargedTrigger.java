package io.github.minsuho.taczport.gun;

/** Local input for the verified charge-to-fire SEMI profiles. */
public final class ChargedTrigger {
    public enum Profile {
        RHINO_357(GunType.RHINO_357_CHARGE_TICKS, GunType.RHINO_357_SHOT_TICKS, 0),
        TAURUS_500(5, 10, 10),
        TAURUS_943(2, 6, 7);

        public final int chargeTicks;
        public final int shotTicks;
        public final int drawTicks;

        Profile(int chargeTicks, int shotTicks, int drawTicks) {
            this.chargeTicks = chargeTicks;
            this.shotTicks = shotTicks;
            this.drawTicks = drawTicks;
        }
    }

    public static Profile profile(String id) {
        if (GunType.RHINO_357_ID.equals(id)) {
            return Profile.RHINO_357;
        }
        if (GunType.TAURUS_500_ID.equals(id)) {
            return Profile.TAURUS_500;
        }
        return GunType.TAURUS_943_ID.equals(id) ? Profile.TAURUS_943 : null;
    }

    private boolean armed;
    private boolean charging;
    private int progress;
    private int readyAt;

    public void press() {
        armed = true;
    }

    public void reset(int tick, Profile profile) {
        cancel();
        readyAt = tick + (profile == null ? 0 : profile.drawTicks);
    }

    public void cancel() {
        armed = false;
        charging = false;
        progress = 0;
    }

    public void acknowledgeShot(int tick, Profile profile) {
        readyAt = tick + profile.shotTicks;
    }

    public boolean charging() {
        return charging;
    }

    public int progress() {
        return progress;
    }

    public boolean ready(int tick) {
        return tick - readyAt >= 0;
    }

    public boolean tick(int tick, Profile profile, boolean held, boolean canCharge) {
        if (!held) {
            armed = false;
        }
        charging = armed && canCharge && ready(tick);
        if (!charging) {
            progress = Math.max(0, progress - 1);
            return false;
        }
        if (++progress < profile.chargeTicks) {
            return false;
        }
        cancel();
        acknowledgeShot(tick, profile);
        return true;
    }
}
