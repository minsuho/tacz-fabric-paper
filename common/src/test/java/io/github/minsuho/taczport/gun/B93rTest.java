package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.CraftClick;
import io.github.minsuho.taczport.protocol.GlockProtocol;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static io.github.minsuho.taczport.gun.WorkbenchCrafting.Material.*;
import static org.junit.jupiter.api.Assertions.*;

class B93rTest {
    @Test
    void burstUsesOneTriggerAndKeepsTheOriginalCooldown() {
        var gun = GunType.B93R.newItem();
        var window = new GlockActionWindow(0, gun.gunType());
        assertFalse(window.tryShot(6, gun, false));
        assertFalse(window.tryShot(7, gun, true));
        assertTrue(window.accept(1));
        assertTrue(window.tryShot(7, gun, false));
        gun = gun.fire();
        assertFalse(window.accept(1));
        assertFalse(window.takeBurstShot(8, gun));
        assertTrue(window.takeBurstShot(9, gun));
        gun = gun.fire();
        assertTrue(window.takeBurstShot(10, gun));
        gun = gun.fire();
        assertEquals(17, gun.total());
        assertFalse(window.takeBurstShot(11, gun));
        assertFalse(window.tryShot(14, gun, false));
        assertTrue(window.tryShot(15, gun, false));
    }

    @Test
    void trimsBurstToAvailableRoundsAndCanDiscardUnfiredShots() {
        var gun = new GlockState(UUID.randomUUID(), 1, true, GunType.B93R, FireMode.BURST);
        var window = new GlockActionWindow(0, gun.gunType());
        assertTrue(window.tryShot(7, gun, false));
        var chamberOnly = gun.fire();
        assertTrue(window.takeBurstShot(9, chamberOnly));
        assertFalse(window.takeBurstShot(10, chamberOnly.fire()));
        assertTrue(window.tryShot(15, chamberOnly, false));
        assertFalse(window.takeBurstShot(17, chamberOnly.fire()));

        gun = gun.load(4);
        assertTrue(window.tryShot(23, gun, false));
        window.beginReload(24, false);
        assertFalse(window.takeBurstShot(25, gun.fire()));
        window.cancelReload();
        assertTrue(window.tryShot(31, gun, false));
        window.cancelBurst();
        assertFalse(window.takeBurstShot(33, gun.fire()));
        assertTrue(window.tryShot(39, gun.selectFireMode(), false));
        assertFalse(window.takeBurstShot(41, gun.selectFireMode().fire()));
    }

    @Test
    void storesOnlySupportedModesAndUsesTheExistingAmmoAndCodec() {
        var recipe = WorkbenchCrafting.B93R;
        var gun = recipe.craftGun();
        assertSame(GunType.B93R, GunType.fromStorageTag(5));
        assertNull(AmmoType.fromStorageTag(5));
        assertSame(GunType.GLOCK_17.ammoType, gun.gunType().ammoType);
        assertEquals(FireMode.BURST, gun.fireMode());
        assertEquals(FireMode.SEMI, gun.selectFireMode().fireMode());
        assertEquals(0, gun.total());
        assertThrows(IllegalArgumentException.class,
                () -> new GlockState(gun.id(), 0, false, GunType.B93R, FireMode.AUTO));
        assertThrows(IllegalArgumentException.class,
                () -> new GlockState(gun.id(), 0, false, GunType.HK416D, FireMode.BURST));
        var mode = new GlockProtocol.ModeState(gun.id(), 13, gun.fireMode());
        var encoded = GlockProtocol.encode(mode);
        assertEquals(25, encoded.length);
        assertEquals(2, encoded[24]);
        assertEquals(mode, GlockProtocol.modeState(encoded));
        assertArrayEquals(new int[]{21, 5, 2}, recipe.plan(List.of(new WorkbenchCrafting.Stack(IRON, 21, false),
                new WorkbenchCrafting.Stack(LOG, 5, false), new WorkbenchCrafting.Stack(LAPIS, 2, false))).take());

        var legacy = new WorkbenchSelection(WorkbenchCrafting.M4A1, type -> type == GunType.HK416D);
        for (int i = 0; i < 4; i++) {
            assertEquals(WorkbenchSelection.Action.SELECT, legacy.accept(
                    UUID.fromString(legacy.markers().get(1).substring(CraftClick.MARKER.length()))));
        }
        assertSame(WorkbenchCrafting.M4A1, legacy.recipe());
    }
}
