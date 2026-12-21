package io.github.minsuho.taczport.fabric.gunpack;

/** The two Minigun spin tracks and the overheat entry they drive. No pose or server state is changed. */
final class MinigunSpin {
    static final long INACTIVE = Long.MIN_VALUE;
    private static final long FIRE_TAIL_MS = 100;
    private static final long BLEND_NANOS = InspectPose.ENTER_NANOS;
    private final long spinDuration;
    private final long overheatDuration;
    private long normalStarted;
    private boolean normalHolding;
    private long fireStarted = INACTIVE;
    private boolean fireHolding;
    private long nextFireStarted = INACTIVE;
    private long blendElapsed;
    private long shot = INACTIVE;
    private long previousShot = INACTIVE;
    private long previousFrame = INACTIVE;
    private long overheatStarted = INACTIVE;
    private boolean overheatStopped;
    private boolean inspecting;

    MinigunSpin(long now, long spinDuration, long overheatDuration) {
        this.spinDuration = spinDuration;
        this.overheatDuration = overheatDuration;
        // The original draw input reaches the spin states before it starts the main draw track.
        normalStarted = now;
    }

    void shot(long now) {
        previousShot = shot;
        shot = now;
        if (fireStarted == INACTIVE && !inspecting) {
            fireStarted = now;
            fireHolding = false;
        }
    }

    void inspect() {
        inspecting = true;
        if (overheatStarted == INACTIVE) {
            normalStarted = INACTIVE;
            normalHolding = false;
        }
    }

    long frame(long now, boolean locked, boolean inspectActive, boolean soundOnly, long shotIntervalMillis) {
        if (now == previousFrame) {
            return INACTIVE;
        }
        if (inspecting && !inspectActive) {
            inspecting = false;
            if (overheatStarted == INACTIVE) {
                startNormal(now);
            }
        }
        long started = INACTIVE;
        // The state machine sees the runners as left by the previous render update.
        if (overheatStarted != INACTIVE) {
            if (overheatStopped) {
                if (!locked) {
                    overheatStarted = INACTIVE;
                    if (!inspectActive) {
                        startNormal(now);
                    }
                } else if (normalHolding) {
                    startNormal(now);
                }
            }
        } else if (normalHolding) {
            if (locked) {
                overheatStarted = now;
                overheatStopped = false;
                started = now;
            } else {
                startNormal(now);
            }
        }
        // During the blend, Forge checks whether the incoming runner is holding.
        if (fireHolding && nextFireStarted == INACTIVE) {
            // Forge reads clientLastShootTimestamp, the local timestamp saved before the latest shot.
            if (previousShot == INACTIVE
                    || now / 1_000_000L - previousShot / 1_000_000L > shotIntervalMillis + FIRE_TAIL_MS) {
                fireStarted = INACTIVE;
                nextFireStarted = INACTIVE;
                fireHolding = false;
                if (!inspectActive) {
                    startNormal(now);
                }
            } else {
                nextFireStarted = now;
                blendElapsed = 0;
            }
        }
        if (nextFireStarted != INACTIVE) {
            if (!soundOnly) {
                blendElapsed += now - previousFrame;
            }
            // Sound-only updates leave the blend paused, but the incoming runner can still reach hold.
            if (blendElapsed >= BLEND_NANOS || now - nextFireStarted > spinDuration) {
                fireStarted = nextFireStarted;
                nextFireStarted = INACTIVE;
                fireHolding = false;
            }
        }
        normalHolding |= normalStarted != INACTIVE && now - normalStarted > spinDuration;
        fireHolding |= fireStarted != INACTIVE && now - fireStarted > spinDuration;
        overheatStopped |= overheatStarted != INACTIVE && now - overheatStarted > overheatDuration;
        previousFrame = now;
        return started;
    }

    private void startNormal(long now) {
        normalStarted = now;
        normalHolding = false;
    }
}
