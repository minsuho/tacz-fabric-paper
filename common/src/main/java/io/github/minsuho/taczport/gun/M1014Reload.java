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
    private final boolean millis;
    private final long introEnd;
    private long nextAt;
    private long loopEnd;
    private Step next;

    M1014Reload(long tick, Timing timing, boolean empty, boolean millis) {
        this.timing = timing;
        this.millis = millis;
        long now = clock(tick);
        introEnd = now + (empty ? timing.emptyIntro() : timing.tacticalIntro());
        next = empty ? Step.CHAMBER : Step.LOOP;
        nextAt = empty ? now + timing.chamberFeed() : introEnd;
    }

    private long clock(long tick) {
        return millis ? tick * 50 : tick;
    }

    boolean due(long tick) {
        // The M1897 script uses a strict comparison at both ammo commit points.
        return next != Step.NONE && (millis && (next == Step.CHAMBER || next == Step.INSERT)
                ? clock(tick) > nextAt : clock(tick) >= nextAt);
    }

    boolean reloading(long tick) {
        return next != Step.NONE || clock(tick) < nextAt;
    }

    Step advance(long tick, GlockState gun, BooleanSupplier hasAmmo) {
        if (millis && next != Step.NONE && gun.magazine() < gun.capacity() && !hasAmmo.getAsBoolean()) {
            finish(tick);
            return Step.END;
        }
        if (!due(tick)) {
            return Step.NONE;
        }
        long now = clock(tick);
        Step step = next;
        switch (step) {
            case CHAMBER -> {
                next = Step.LOOP;
                nextAt = millis ? introEnd : Math.max(introEnd, now + 1);
            }
            case LOOP -> {
                if (gun.magazine() >= gun.capacity() || !hasAmmo.getAsBoolean()) {
                    finish(tick);
                    return Step.END;
                }
                next = Step.INSERT;
                long loopStart = millis ? nextAt : now;
                nextAt = loopStart + timing.loopFeed();
                loopEnd = loopStart + timing.loop();
            }
            case INSERT -> {
                next = Step.LOOP;
                nextAt = millis ? (gun.magazine() + 1 == gun.capacity() ? now + timing.loop() - timing.loopFeed() : loopEnd)
                        : Math.max(loopEnd, now + 1);
            }
        }
        return step;
    }

    boolean finish(long tick) {
        if (next == Step.NONE) {
            return false;
        }
        next = Step.NONE;
        nextAt = clock(tick) + timing.ending();
        return true;
    }
}
