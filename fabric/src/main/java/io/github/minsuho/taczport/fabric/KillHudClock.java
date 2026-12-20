package io.github.minsuho.taczport.fabric;

/** Frame time for the kill counter. An integrated-server pause freezes both counting and fade. */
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

    static void reset() {
        sampled = false;
        elapsed = 0;
    }
}
