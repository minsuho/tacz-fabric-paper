package io.github.minsuho.taczport.gun;

import java.util.function.Predicate;

/** Game values for the two fixed TaCZ launcher profiles, expressed in blocks and server ticks. */
public enum LauncherBallistics {
    M320(6, .15, .05, 100, 10, 50, 6, false),
    RPG7(8, .015, .005, 60, 20, 120, 3, true);

    public final double speed;
    public final int life;
    public final float directDamage;
    public final float blastDamage;
    public final float radius;
    public final boolean breaksBlocks;
    private final double gravity;
    private final double friction;

    LauncherBallistics(double speed, double gravity, double friction, int life, float directDamage,
                       float blastDamage, float radius, boolean breaksBlocks) {
        this.speed = speed;
        this.gravity = gravity;
        this.friction = friction;
        this.life = life;
        this.directDamage = directDamage;
        this.blastDamage = blastDamage;
        this.radius = radius;
        this.breaksBlocks = breaksBlocks;
    }

    public static LauncherBallistics forGun(String id) {
        if (GunType.M320_ID.equals(id)) {
            return M320;
        }
        return GunType.RPG7_ID.equals(id) ? RPG7 : null;
    }

    public Point nextVelocity(Point velocity, boolean underwater) {
        var slowed = velocity.scale(underwater ? .6 : 1 - friction);
        return new Point(slowed.x, slowed.y - gravity * (underwater ? .6 : 1), slowed.z);
    }

    public float blastAmount(Point origin, Point min, Point max, float blastRadius, Predicate<Point> visible) {
        var mid = min.add(max).scale(.5);
        var best = (double) blastRadius * blastRadius;
        // TaCZ samples the box corners, face centers and center, then uses the nearest clear point.
        for (int index = 0; index < 8; index++) {
            var corner = new Point((index & 1) == 0 ? min.x : max.x,
                    (index & 2) == 0 ? min.y : max.y, (index & 4) == 0 ? min.z : max.z);
            best = nearer(origin, corner, best, visible);
        }
        for (var face : new Point[]{new Point(min.x, mid.y, mid.z), new Point(max.x, mid.y, mid.z),
                new Point(mid.x, min.y, mid.z), new Point(mid.x, max.y, mid.z),
                new Point(mid.x, mid.y, min.z), new Point(mid.x, mid.y, max.z), mid}) {
            best = nearer(origin, face, best, visible);
        }
        return (float) Math.max(0, 1 - Math.sqrt(best) / blastRadius) * blastDamage;
    }

    private static double nearer(Point origin, Point target, double best, Predicate<Point> visible) {
        double distance = target.distanceSquared(origin);
        return distance < best && visible.test(target) ? distance : best;
    }

    public record Point(double x, double y, double z) {
        public Point add(Point other) {
            return new Point(x + other.x, y + other.y, z + other.z);
        }

        public Point scale(double factor) {
            return new Point(x * factor, y * factor, z * factor);
        }

        public double distanceSquared(Point other) {
            var dx = x - other.x;
            var dy = y - other.y;
            var dz = z - other.z;
            return dx * dx + dy * dy + dz * dz;
        }
    }
}
