package io.github.minsuho.taczport.gun;

import java.util.function.BooleanSupplier;

/** Pending Minecraft actions for the current equipment session. Only settled ammo is stored. */
public final class Kar98Action {
    public static final String GUN_ID = "tacz:kar98";
    public static final int CAPACITY = 4;

    public record Timing(int draw, int boltFeed, int boltEnd, int clipFeed, int clipEnd,
                         int intro, int loop, int loopFeed, int ending) {
        public Timing {
            if (draw < 1 || boltFeed < 1 || boltEnd <= boltFeed || clipFeed < 1 || clipEnd <= clipFeed
                    || intro < 1 || loopFeed < 1 || loop <= loopFeed || ending < 1) {
                throw new IllegalArgumentException("Invalid Kar98 action timing");
            }
        }

        String storageRules() {
            return draw + "/" + boltFeed + "/" + boltEnd + "/" + clipFeed + "/" + clipEnd
                    + "/" + intro + "/" + loop + "/" + loopFeed + "/" + ending;
        }
    }

    public enum Step { BOLT_FEED, CLIP_FEED, LOOP, INSERT, END }

    private enum Phase { BOLT_FEED, BOLT_END, CLIP_FEED, INTRO, INSERT, NEXT_LOOP, RELOAD_END }

    private final Timing timing;
    private final GunType.CycleTiming cycle;
    private Phase phase;
    private long due;
    private long cycleStarted;

    Kar98Action(Timing timing, GunType.CycleTiming cycle) {
        this.timing = timing;
        this.cycle = cycle;
    }

    void bolt(long tick) {
        cycleStarted = tick;
        schedule(Phase.BOLT_FEED, tick + cycle.feed());
    }

    void reload(long tick, boolean useClip) {
        schedule(useClip ? Phase.CLIP_FEED : Phase.INTRO, tick + (useClip ? timing.clipFeed : timing.intro));
    }

    boolean cycling() {
        return phase == Phase.BOLT_FEED || phase == Phase.BOLT_END;
    }

    boolean reloading() {
        return phase != null && !cycling();
    }

    boolean cancelReload(long tick) {
        if (!reloading() || phase == Phase.RELOAD_END) {
            return false;
        }
        schedule(Phase.RELOAD_END, tick + timing.ending);
        return true;
    }

    Step advance(long tick, GlockState gun, BooleanSupplier hasAmmo, boolean fastCycle) {
        if (cycling() && cycle.fastFeed() > 0) {
            return advanceAimedCycle(tick, fastCycle);
        }
        if (phase == null || tick < due) {
            return null;
        }
        return switch (phase) {
            case BOLT_FEED -> {
                if (cycle.end() == cycle.feed()) {
                    phase = null;
                } else {
                    schedule(Phase.BOLT_END, due + cycle.end() - cycle.feed());
                }
                yield Step.BOLT_FEED;
            }
            case CLIP_FEED -> {
                schedule(Phase.RELOAD_END, due + timing.clipEnd - timing.clipFeed);
                yield Step.CLIP_FEED;
            }
            case INTRO, NEXT_LOOP -> {
                if (!gun.needsReload() || !hasAmmo.getAsBoolean()) {
                    schedule(Phase.RELOAD_END, tick + timing.ending);
                    yield Step.END;
                }
                schedule(Phase.INSERT, tick + timing.loopFeed);
                yield Step.LOOP;
            }
            case INSERT -> {
                if (!gun.needsReload() || !hasAmmo.getAsBoolean()) {
                    schedule(Phase.RELOAD_END, tick + timing.ending);
                    yield Step.END;
                }
                schedule(Phase.NEXT_LOOP, tick + timing.loop - timing.loopFeed);
                yield Step.INSERT;
            }
            case BOLT_END, RELOAD_END -> {
                phase = null;
                yield null;
            }
        };
    }

    private Step advanceAimedCycle(long tick, boolean fast) {
        int feed = fast ? cycle.fastFeed() : cycle.feed();
        int end = fast ? cycle.fastEnd() : cycle.end();
        long elapsed = tick - cycleStarted;
        boolean shouldFeed = phase == Phase.BOLT_FEED && elapsed >= feed;
        if (elapsed >= end) {
            phase = null;
        } else if (shouldFeed) {
            phase = Phase.BOLT_END;
        }
        return shouldFeed ? Step.BOLT_FEED : null;
    }

    private void schedule(Phase phase, long due) {
        this.phase = phase;
        this.due = due;
    }
}
