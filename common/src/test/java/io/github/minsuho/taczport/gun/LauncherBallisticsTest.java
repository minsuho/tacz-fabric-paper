package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.gun.LauncherBallistics.Point;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LauncherBallisticsTest {
    @Test
    void onlyTheFixedLaunchersUseMovingRoundsAndDifferentBlockRules() {
        var grenade = LauncherBallistics.forGun(GunType.M320_ID);
        var rocket = LauncherBallistics.forGun(GunType.RPG7_ID);
        assertNull(LauncherBallistics.forGun(GunType.LONETRAIL_ID));
        assertNull(LauncherBallistics.forGun("example:rpg7"));
        assertNull(LauncherBallistics.forGun(null));
        assertFalse(grenade.breaksBlocks);
        assertTrue(rocket.breaksBlocks);
        assertEquals(100, grenade.life);
        assertEquals(60, rocket.life);
        assertEquals(5.7, grenade.nextVelocity(new Point(grenade.speed, 0, 0), false).x(), .000001);
        assertEquals(-.15, grenade.nextVelocity(new Point(grenade.speed, 0, 0), false).y(), .000001);
        assertEquals(7.96, rocket.nextVelocity(new Point(rocket.speed, 0, 0), false).x(), .000001);
    }

    @Test
    void splashUsesTheNearestExposedSampleAndNeverHurtsBehindCoverOrOutsideRadius() {
        var grenade = LauncherBallistics.M320;
        var center = new Point(0, 0, 0);
        var low = new Point(2, -1, -1);
        var high = new Point(3, 1, 1);
        assertEquals(50 * (1 - 2.0 / 6), grenade.blastAmount(center, low, high, 6, p -> true), .00001);
        assertEquals(25, grenade.blastAmount(center, low, high, 6, p -> p.equals(new Point(3, 0, 0))), .00001);
        assertEquals(0, grenade.blastAmount(center, low, high, 6, p -> false));
        assertEquals(0, LauncherBallistics.RPG7.blastAmount(center, new Point(4, -1, -1), new Point(5, 1, 1), 3, p -> true));
    }
}
