package io.github.minsuho.taczport.fabric;

/** Client frame time. An integrated-server pause freezes the counter, recoil, camera and hand clocks. */
public final class KillHudClock {
    private static long previousFrame;
    private static long elapsed;
    private static boolean sampled;

    private KillHudClock() {
    }

    public static void beginFrame(long now, boolean paused) {
        if (sampled && !paused) {
            elapsed += now - previousFrame;
        }
        previousFrame = now;
        sampled = true;
    }

    static long nowMillis() {
        return elapsed / 1_000_000L;
    }

    public static long frameNanos() {
        return elapsed;
    }

    static long eventMillis(long now, boolean paused) {
        return eventNanos(now, paused) / 1_000_000L;
    }

    public static long eventNanos(long now, boolean paused) {
        long sinceFrame = sampled && !paused ? Math.max(0L, now - previousFrame) : 0L;
        return elapsed + sinceFrame;
    }

    static void reset() {
        sampled = false;
        elapsed = 0;
    }
}
