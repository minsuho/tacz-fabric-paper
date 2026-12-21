package io.github.minsuho.taczport.fabric.gunpack;

record AimTransition(float from, long started, boolean aiming, float seconds) {
    float raw(long now) {
        if (seconds == 0f) {
            return aiming ? 1f : 0f;
        }
        float step = Math.max(0, now - started) / 1_000_000_000f / seconds;
        return Math.clamp(aiming ? from + step : from - step, 0f, 1f);
    }

    AimTransition change(boolean target, float duration, long now) {
        return target == aiming && duration == seconds ? this : new AimTransition(raw(now), now, target, duration);
    }

    float pose(long now) {
        float progress = raw(now);
        return progress * progress * (3f - 2f * progress);
    }
}
