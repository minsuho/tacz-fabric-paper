package io.github.minsuho.taczport.gun;

public final class Headshot {
    private Headshot() {
    }

    public static boolean withinEyeBand(double heightAboveFeet, double eyeHeight) {
        return eyeHeight - 0.25 < heightAboveFeet && heightAboveFeet < eyeHeight + 0.25;
    }
}
