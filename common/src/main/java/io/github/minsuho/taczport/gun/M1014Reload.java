package io.github.minsuho.taczport.gun;

import java.util.function.BooleanSupplier;

/** Transient schedule for the single-shell branch of the M1014 pack reload. */
public final class M1014Reload {
    public static final String GUN_ID = "tacz:m1014";

    public record Timing(int emptyIntro, int tacticalIntro, int loop, int ending, int chamberFeed, int loopFeed) {
        public Timing {
            if (chamberFeed <= 0 || chamberFeed >= emptyIntro || tacticalIntro <= 0
                    || loopFeed <= 0 || loopFeed >= loop || ending <= 0) {
                throw new IllegalArgumentException("Invalid M1014 reload timing");
            }
        }
    }

    public enum Step { NONE, CHAMBER, LOOP, INSERT, END }

    private final Timing timing;
    private final long introEnd;
    private long nextAt;
    private long loopEnd;
    private Step next;

    M1014Reload(long tick, Timing timing, boolean chambered) {
        this.timing = timing;
        introEnd = tick + (chambered ? timing.tacticalIntro() : timing.emptyIntro());
        next = chambered ? Step.LOOP : Step.CHAMBER;
        nextAt = chambered ? introEnd : tick + timing.chamberFeed();
    }

    boolean due(long tick) {
        return next != Step.NONE && tick >= nextAt;
    }

    boolean reloading(long tick) {
        return next != Step.NONE || tick < nextAt;
    }

    Step advance(long tick, GlockState gun, BooleanSupplier hasAmmo) {
        if (!due(tick)) {
            return Step.NONE;
        }
        Step step = next;
        switch (step) {
            case CHAMBER -> {
                next = Step.LOOP;
                nextAt = Math.max(introEnd, tick + 1);
            }
            case LOOP -> {
                if (gun.magazine() >= gun.capacity() || !hasAmmo.getAsBoolean()) {
                    finish(tick);
                    return Step.END;
                }
                next = Step.INSERT;
                nextAt = tick + timing.loopFeed();
                loopEnd = tick + timing.loop();
            }
            case INSERT -> {
                next = Step.LOOP;
                nextAt = Math.max(loopEnd, tick + 1);
            }
        }
        return step;
    }

    boolean finish(long tick) {
        if (next == Step.NONE) {
            return false;
        }
        next = Step.NONE;
        nextAt = tick + timing.ending();
        return true;
    }
}
