package io.github.minsuho.taczport.fabric.gunpack;

/** The fixed Forge ADS integrator, advanced from render time using the last published target. */
final class AimSmoothing {
    private static final long SAMPLE_NANOS = 6_000_000L;
    private static final float INTEGRATION_STEP = .05f;
    private final float damping;
    private final float inertia;
    private final float response;
    private long nextStep = Long.MIN_VALUE;
    private float value;
    private float velocity;
    private float previousTarget;
    private float target;

    AimSmoothing(float frequency) {
        double omega = 2 * Math.PI * frequency;
        damping = (float) (1.2f / (Math.PI * frequency));
        inertia = (float) (1 / (omega * omega));
        response = (float) (.5f * 1.2f / omega);
    }

    float sample(long nanos, float hip, float nextTarget, boolean smooth) {
        if (nextStep == Long.MIN_VALUE) {
            nextStep = nanos;
            value = previousTarget = target = hip;
            velocity = 0f;
        }
        long elapsed = nanos - nextStep;
        if (elapsed > 0) {
            long steps = (elapsed - 1) / SAMPLE_NANOS + 1;
            nextStep += steps * SAMPLE_NANOS;
            for (long step = 0; step < steps; step++) {
                float change = (target - previousTarget) / INTEGRATION_STEP;
                float nextValue = value + INTEGRATION_STEP * velocity;
                float nextVelocity = velocity + INTEGRATION_STEP
                        * (previousTarget + response * change - value - damping * velocity) / inertia;
                if (target == previousTarget && nextValue == value && nextVelocity == velocity) {
                    break;
                }
                previousTarget = target;
                value = nextValue;
                velocity = nextVelocity;
            }
        }
        target = nextTarget;
        return smooth ? value + INTEGRATION_STEP * velocity : target;
    }

    void clear() {
        nextStep = Long.MIN_VALUE;
    }
}
