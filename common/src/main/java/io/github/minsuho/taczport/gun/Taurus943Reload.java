package io.github.minsuho.taczport.gun;

import java.util.function.BooleanSupplier;

/** The pinned TaCZ reload script settles a return, then one insertion per loop. */
public final class Taurus943Reload {
    static final int RETURN_TICK = 16;
    static final int INTRO_TICKS = 29;
    static final int LOOP_TICKS = 9;
    static final int INSERT_TICK = 2;
    static final int END_TICKS = 15;

    public enum Step { NONE, RETURN, LOOP, INSERT, END }

    private final long started;
    private boolean returned;
    private int inserted;
    private int announced = -1;
    private long endingAt = Long.MAX_VALUE;
    private boolean ending;

    Taurus943Reload(long tick) {
        started = tick;
    }

    Step advance(long tick, GlockState gun, BooleanSupplier hasAmmo) {
        if (ending) {
            return Step.NONE;
        }
        if (tick >= endingAt) {
            ending = true;
            return Step.END;
        }
        if (endingAt != Long.MAX_VALUE) {
            return Step.NONE;
        }
        if (!returned) {
            if (tick < started + RETURN_TICK) {
                return Step.NONE;
            }
            returned = true;
            return Step.RETURN;
        }
        long loopAt = started + INTRO_TICKS + inserted * LOOP_TICKS;
        if (gun.magazine() >= gun.capacity() || !hasAmmo.getAsBoolean()) {
            endingAt = Math.max(tick, loopAt);
            ending = tick == endingAt;
            return ending ? Step.END : Step.NONE;
        }
        if (tick >= loopAt + INSERT_TICK) {
            inserted++;
            return Step.INSERT;
        }
        if (tick >= loopAt && announced != inserted) {
            announced = inserted;
            return Step.LOOP;
        }
        return Step.NONE;
    }

    boolean finish(long tick) {
        if (ending) {
            return false;
        }
        endingAt = tick;
        ending = true;
        return true;
    }

    boolean active(long tick) {
        return !ending || tick - endingAt < END_TICKS;
    }
}
