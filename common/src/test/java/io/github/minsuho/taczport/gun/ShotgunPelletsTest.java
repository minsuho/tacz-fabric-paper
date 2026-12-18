package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShotgunPelletsTest {
    @Test
    void fixedPayloadsAndBandsArePerShellAndDoNotAffectOtherGuns() {
        String[] ids = {"tacz:m1014", GunType.M870_ID, GunType.AA12_ID, GunType.DB_LONG_ID,
                GunType.DB_SHORT_ID, GunType.M1897_ID, GunType.SPAS_12_ID};
        int[] pellets = {8, 9, 10, 12, 16, 8, 8};
        int[] closeDamage = {40, 36, 30, 36, 32, 32, 48};
        int[] farDamage = {24, 18, 15, 24, 16, 16, 24};
        for (int i = 0; i < ids.length; i++) {
            var profile = ShotgunPellets.forGun(ids[i]);
            assertEquals(pellets[i], profile.count, ids[i]);
            assertEquals(closeDamage[i], profile.damagePerPellet(1, FireMode.SEMI) * profile.count, .001, ids[i]);
            assertEquals(farDamage[i], profile.damagePerPellet(40, FireMode.SEMI) * profile.count, .001, ids[i]);
        }
        assertNull(ShotgunPellets.forGun(GunType.M320_ID));
        assertNull(ShotgunPellets.forGun(GunType.RPG7_ID));
        assertNull(ShotgunPellets.forGun(GunType.LONETRAIL_ID));
        assertNull(ShotgunPellets.forGun("other:aa12"));
        assertNull(ShotgunPellets.forGun((String) null));
        var replacement = GunType.external("tacz:m1014", AmmoType.NINE_MM, 6, 225, null, null);
        assertNull(ShotgunPellets.forGun(replacement));
        var supported = GunType.external("tacz:m1014", AmmoType.external("tacz:12g", 36), 6, 225, null, null);
        assertEquals(ShotgunPellets.M1014, ShotgunPellets.forGun(supported));
    }

    @Test
    void inclusiveBandEdgesAndSpasBurstModificationMatchTheFixedData() {
        assertEquals(5, ShotgunPellets.M1014.damagePerPellet(13.999, FireMode.SEMI));
        assertEquals(4, ShotgunPellets.M1014.damagePerPellet(14, FireMode.SEMI));
        assertEquals(3, ShotgunPellets.M1014.damagePerPellet(28, FireMode.SEMI));
        assertEquals(2, ShotgunPellets.DB_SHORT.damagePerPellet(4.999, FireMode.BURST));
        assertEquals(1.5, ShotgunPellets.DB_SHORT.damagePerPellet(5, FireMode.BURST));
        assertEquals(3, ShotgunPellets.M1897.damagePerPellet(20, FireMode.AUTO));
        assertEquals(5, ShotgunPellets.SPAS_12.damagePerPellet(1, FireMode.BURST));
        assertEquals(4, ShotgunPellets.SPAS_12.damagePerPellet(15, FireMode.BURST));
        assertEquals(3.95, ShotgunPellets.SPAS_12.spread(FireMode.BURST, true, false, false, false), .00001);
        assertEquals(4.25, ShotgunPellets.SPAS_12.spread(FireMode.BURST, false, false, false, true), .00001);
        assertEquals(0, ShotgunPellets.jitter(10, () -> .2));
    }

    @Test
    void loadedAndBorderLimitsKeepTheReachablePrefixAndStopAtChunkCorners() {
        assertEquals(32, ShotgunPellets.traceLimit(3, 6, 1, 0, -50, -50, 50, 50, (x, z) -> true));
        assertEquals(12.999, ShotgunPellets.traceLimit(3, 6, 1, 0, -50, -50, 50, 50, (x, z) -> x == 0), .00001);
        assertEquals(.999, ShotgunPellets.traceLimit(-15, 6, -1, 0, -50, -50, 50, 50, (x, z) -> x == -1), .00001);
        assertEquals(3.999, ShotgunPellets.traceLimit(3, 6, 1, 0, -50, -50, 7, 50, (x, z) -> true), .00001);
        assertEquals(0, ShotgunPellets.traceLimit(3, 6, 0, 1, -50, -50, 50, 50, (x, z) -> false));
        assertEquals(1.999, ShotgunPellets.traceLimit(15, 15, .5, .5, -50, -50, 50, 50,
                (x, z) -> x != 0 || z != 1), .00001);
    }
}
