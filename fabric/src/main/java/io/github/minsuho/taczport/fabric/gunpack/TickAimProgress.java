package io.github.minsuho.taczport.fabric.gunpack;

/** Raw ADS for consumers that sample the previous and current player tick. */
final class TickAimProgress {
    private long lastMillis = Long.MIN_VALUE;
    private float previous;
    private float current;

    void tick(long millis, boolean aiming, float seconds) {
        long elapsed = lastMillis == Long.MIN_VALUE ? 0 : Math.max(0, millis - lastMillis);
        lastMillis = millis;
        previous = current;
        float step = seconds == 0f ? 1f : (elapsed + 1) / (seconds * 1000f);
        current = Math.clamp(aiming ? current + step : current - step, 0f, 1f);
    }

    float sample(float partialTick) {
        return previous + partialTick * (current - previous);
    }

    void clearProgress() {
        previous = 0f;
        current = 0f;
    }

    void reset() {
        clearProgress();
        lastMillis = Long.MIN_VALUE;
    }
}
