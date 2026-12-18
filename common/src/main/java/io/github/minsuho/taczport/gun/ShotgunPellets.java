package io.github.minsuho.taczport.gun;

import java.util.function.DoubleSupplier;

/** The fixed default pack's ordinary 12g body-hit profiles. */
public enum ShotgunPellets {
    M1014(8, new Spread(4.1, 4.1, 4, 3.95, 3.9), 14, 40, 28, 32, 24),
    M870(9, new Spread(3.65, 3.7, 3.65, 3.5, 3.5), 18, 36, 32, 27, 18),
    AA12(10, new Spread(4.5, 4.75, 4, 4, 4), 15, 30, 30, 25, 15),
    DB_LONG(12, new Spread(3.25, 3.25, 3.25, 3.25, 2), 24, 36, 36, 30, 24),
    DB_SHORT(16, new Spread(4.5, 4.75, 4, 4, 4), 5, 32, 9, 24, 16),
    M1897(8, new Spread(3.65, 3.7, 3.65, 3.5, 3.5), 16, 32, 20, 28, 24, 24, 16),
    SPAS_12(8, new Spread(2.85, 2.9, 2.75, 2.6, 2.6), 15, 48, 30, 40, 24);

    public static final double TRACE_RANGE = 32;

    public final int count;
    private final Spread spread;
    private final int[] damageBands;

    ShotgunPellets(int count, Spread spread, int... damageBands) {
        this.count = count;
        this.spread = spread;
        this.damageBands = damageBands;
    }

    public static ShotgunPellets forGun(GunType gun) {
        return "tacz:12g".equals(gun.ammoType.packId) ? forGun(gun.packId) : null;
    }

    public static ShotgunPellets forGun(String id) {
        return switch (id == null ? "" : id) {
            case "tacz:m1014" -> M1014;
            case GunType.M870_ID -> M870;
            case GunType.AA12_ID -> AA12;
            case GunType.DB_LONG_ID -> DB_LONG;
            case GunType.DB_SHORT_ID -> DB_SHORT;
            case GunType.M1897_ID -> M1897;
            case GunType.SPAS_12_ID -> SPAS_12;
            default -> null;
        };
    }

    public float damagePerPellet(double distance, FireMode mode) {
        int damage = damageBands[damageBands.length - 1];
        for (int i = 0; i < damageBands.length - 1; i += 2) {
            if (distance < damageBands[i]) {
                damage = damageBands[i + 1];
                break;
            }
        }
        return (damage - (this == SPAS_12 && mode == FireMode.BURST ? 8 : 0)) / (float) count;
    }

    public double spread(FireMode mode, boolean aiming, boolean prone, boolean sneaking, boolean moving) {
        double inaccuracy = aiming ? spread.aim : prone ? spread.prone : sneaking ? spread.sneak
                : moving ? spread.move : spread.stand;
        return inaccuracy + (this == SPAS_12 && mode == FireMode.BURST ? 1.35 : 0);
    }

    public static double jitter(double inaccuracy, DoubleSupplier random) {
        // Vanilla Projectile's triangular per-axis perturbation used by the fixed pack.
        return (random.getAsDouble() - random.getAsDouble()) * 0.0172275 * inaccuracy;
    }

    @FunctionalInterface
    public interface LoadedChunk {
        boolean test(int chunkX, int chunkZ);
    }

    public static double traceLimit(double x, double z, double dx, double dz,
                                    double minX, double minZ, double maxX, double maxZ, LoadedChunk loaded) {
        if (x < minX || z < minZ || x >= maxX || z >= maxZ) {
            return 0;
        }
        double limit = Math.min(TRACE_RANGE,
                Math.min(distanceToFace(x, dx, minX, maxX), distanceToFace(z, dz, minZ, maxZ)));
        int chunkX = (int) Math.floor(x / 16);
        int chunkZ = (int) Math.floor(z / 16);
        if (!loaded.test(chunkX, chunkZ)) {
            return 0;
        }

        int stepX = dx < 0 ? -1 : 1;
        int stepZ = dz < 0 ? -1 : 1;
        double nextX = distanceToFace(x, dx, chunkX * 16., (chunkX + 1) * 16.);
        double nextZ = distanceToFace(z, dz, chunkZ * 16., (chunkZ + 1) * 16.);
        while (Math.min(nextX, nextZ) <= limit) {
            double edge = Math.min(nextX, nextZ);
            boolean crossX = nextX <= nextZ;
            boolean crossZ = nextZ <= nextX;
            // At a corner, the block clip can touch a side chunk as well as the diagonal chunk.
            if (crossX && crossZ && (!loaded.test(chunkX + stepX, chunkZ) || !loaded.test(chunkX, chunkZ + stepZ))) {
                return inset(edge);
            }
            if (crossX) {
                chunkX += stepX;
                nextX += 16 / Math.abs(dx);
            }
            if (crossZ) {
                chunkZ += stepZ;
                nextZ += 16 / Math.abs(dz);
            }
            if (!loaded.test(chunkX, chunkZ)) {
                return inset(edge);
            }
        }
        return limit < TRACE_RANGE ? inset(limit) : limit;
    }

    private static double distanceToFace(double origin, double direction, double min, double max) {
        if (direction == 0) {
            return Double.POSITIVE_INFINITY;
        }
        return ((direction < 0 ? min : max) - origin) / direction;
    }

    private static double inset(double distance) {
        // Stay clear of the small end-of-ray epsilon used by Minecraft's block traversal.
        return Math.max(0, distance - .001);
    }

    private record Spread(double stand, double move, double sneak, double prone, double aim) {
    }
}
