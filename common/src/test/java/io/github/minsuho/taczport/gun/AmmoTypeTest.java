package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class AmmoTypeTest {
    @Test
    void legacyLooseTagsAndBoxIdsResolveThroughAmmoCatalog() {
        assertStoredAmmo(1, "tacz:9mm", 60, AmmoType.NINE_MM);
        assertStoredAmmo(2, "tacz:50ae", 48, AmmoType.FIFTY_AE);
        assertStoredAmmo(3, "tacz:556x45", 60, AmmoType.NATO_556);
        assertNull(AmmoType.fromStorageTag(0));
        assertNull(AmmoType.fromStorageTag(4));
        assertNull(AmmoType.fromPackId(null));
        assertNull(AmmoType.fromPackId("tacz:m4a1"));
    }

    @Test
    void existingGunsAndCraftResultsReferenceTheSameCalibers() {
        assertBindings(1, GunType.GLOCK_17, WorkbenchCrafting.AMMO_9MM, AmmoType.NINE_MM);
        assertBindings(2, GunType.DEAGLE, WorkbenchCrafting.AMMO_50AE, AmmoType.FIFTY_AE);
        assertBindings(3, GunType.M4A1, WorkbenchCrafting.AMMO_556, AmmoType.NATO_556);
    }

    private static void assertStoredAmmo(int tag, String id, int stackSize, AmmoType type) {
        assertSame(type, AmmoType.fromStorageTag(tag));
        assertSame(type, AmmoType.fromPackId(id));
        assertEquals(tag, type.storageTag);
        assertEquals(id, type.packId);
        assertEquals(stackSize, type.stackSize);
        String stored = "1/" + id + "/" + stackSize;
        IronAmmoBox box = IronAmmoBox.decode(stored);
        assertSame(type, box.type());
        assertEquals(stackSize, box.reserveFor(AmmoType.fromStorageTag(tag)));
        assertEquals(stored, box.encode());
    }

    private static void assertBindings(int gunTag, GunType gun, WorkbenchCrafting recipe, AmmoType ammo) {
        assertSame(gun, GunType.fromStorageTag(gunTag));
        assertEquals(gunTag, gun.storageTag);
        assertSame(ammo, gun.ammoType);
        assertSame(ammo, recipe.ammoType);
        assertNull(recipe.gunType);
    }
}
