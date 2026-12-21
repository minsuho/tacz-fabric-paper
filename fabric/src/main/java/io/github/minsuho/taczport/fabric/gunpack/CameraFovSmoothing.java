package io.github.minsuho.taczport.fabric.gunpack;

/** The fixed Forge FOV integrator, advanced from render time using the last published target. */
final class CameraFovSmoothing {
    private static final long SAMPLE_NANOS = 6_000_000L;
    private static final float INTEGRATION_STEP = .05f;
    private static final double OMEGA = 2 * Math.PI * .5f;
    private static final float DAMPING = (float) (1.2f / (Math.PI * .5f));
    private static final float INERTIA = (float) (1 / (OMEGA * OMEGA));
    private static final float RESPONSE = (float) (.5f * 1.2f / OMEGA);
    private long nextStep = Long.MIN_VALUE;
    private float value;
    private float velocity;
    private float previousTarget;
    private float target;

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
                        * (previousTarget + RESPONSE * change - value - DAMPING * velocity) / INERTIA;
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
