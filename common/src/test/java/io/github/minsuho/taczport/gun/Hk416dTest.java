package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.CraftClick;
import io.github.minsuho.taczport.protocol.GlockProtocol;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static io.github.minsuho.taczport.gun.WorkbenchCrafting.Material.*;
import static org.junit.jupiter.api.Assertions.*;

class Hk416dTest {
    @Test
    void usesAnIndependentGunTagAndAnExistingCaliber() {
        var hk = WorkbenchCrafting.HK416D.craftGun();
        var m4 = WorkbenchCrafting.M4A1.craftGun();
        assertEquals(4, hk.gunType().storageTag);
        assertSame(GunType.HK416D, GunType.fromStorageTag(4));
        assertNull(AmmoType.fromStorageTag(4));
        assertSame(m4.gunType().ammoType, hk.gunType().ammoType);
        var box = IronAmmoBox.decode("1/tacz:556x45/60");
        var loadedHk = hk.load(box.reserveFor(hk.gunType().ammoType) / 2).selectFireMode();
        var loadedM4 = m4.load(box.withdraw(30).reserveFor(m4.gunType().ammoType));
        assertNotEquals(loadedHk.id(), loadedM4.id());
        assertEquals(FireMode.SEMI, loadedHk.fireMode());
        assertEquals(FireMode.AUTO, loadedM4.fireMode());
        assertEquals(30, loadedHk.total());
        assertEquals(30, loadedM4.total());
        assertThrows(IllegalArgumentException.class, () -> loadedHk.withOptic(true));
    }

    @Test
    void usesTheGameRecipeAndRetainsTheThreeChoiceMenuForOldClients() {
        var recipe = WorkbenchCrafting.HK416D;
        var storage = List.of(new WorkbenchCrafting.Stack(GOLD, 16, false),
                new WorkbenchCrafting.Stack(IRON, 64, false), new WorkbenchCrafting.Stack(QUARTZ, 8, false));
        var plan = recipe.plan(storage);
        assertEquals(WorkbenchCrafting.Status.READY, plan.status());
        assertArrayEquals(new int[]{16, 64, 8}, plan.take());
        assertEquals(WorkbenchCrafting.Status.MISSING_MATERIALS, recipe.plan(storage.subList(0, 2)).status());

        var oldMenu = new WorkbenchSelection(WorkbenchCrafting.M4A1, ignored -> false);
        for (int i = 0; i < 3; i++) {
            assertEquals(WorkbenchSelection.Action.SELECT, oldMenu.accept(
                    UUID.fromString(oldMenu.markers().get(1).substring(CraftClick.MARKER.length()))));
        }
        assertSame(WorkbenchCrafting.M4A1, oldMenu.recipe());
    }

    @Test
    void matchesSupportedGameTimingAndUsesAnOptionalChannel() {
        var gun = GunType.HK416D.newItem();
        var window = new GlockActionWindow(0, gun.gunType());
        assertFalse(window.tryShot(9, gun, true));
        int[] approved = java.util.stream.IntStream.rangeClosed(10, 20)
                .filter(tick -> window.tryShot(tick, gun, true)).toArray();
        assertArrayEquals(new int[]{10, 12, 13, 14, 16, 17, 18, 19}, approved);
        window.beginReload(30, true);
        assertFalse(window.takeFeed(67));
        assertTrue(window.takeFeed(68));
        assertTrue(window.reloading(75));
        assertFalse(window.reloading(76));

        var snapshot = new GlockProtocol.Snapshot(gun.id(), 13, 1, 30, 5, true, false, false,
                GlockProtocol.Effect.SHOT);
        byte[] bytes = GlockProtocol.encodeGunState(snapshot, GlockProtocol.AudioCue.START);
        assertEquals(GlockProtocol.AUDIO_STATE_BYTES, bytes.length);
        assertEquals(snapshot, GlockProtocol.gunState(bytes, GunType.HK416D).snapshot());
        assertEquals("taczport:hk416d_state", GlockProtocol.GUN_CHANNELS.get(GunType.HK416D).state());
        assertNull(GlockProtocol.gunState(bytes, GunType.DEAGLE));
    }
}
