package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.PackGunState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OpenBoltAutoTest {
    @TempDir Path pack;

    @Test
    void baseOpenBoltItemsUseOneMagazineAndOnlyTheVerifiedFixedMode() throws IOException {
        put("index/ammo/9mm", "{\"stack_size\":60}");
        gun("uzi", 600, "open_bolt", "");
        gun("tec_9", 1200, "open_bolt", """
                "script":"tacz:xmag_reload_logic",
                "script_param":{"reload_feed":1.30,"reload_cooldown":1.93,"empty_feed":1.95,"empty_cooldown":2.63,
                 "reload_xmag_1_feed":1.50,"reload_xmag_1_cooldown":2.20,"empty_xmag_1_feed":2.15,"empty_xmag_1_cooldown":2.77,
                 "reload_xmag_2_feed":1.63,"reload_xmag_2_cooldown":2.40,"empty_xmag_2_feed":2.38,"empty_xmag_2_cooldown":3.07,
                 "reload_xmag_3_feed":1.87,"reload_xmag_3_cooldown":2.63,"empty_xmag_3_feed":2.65,"empty_xmag_3_cooldown":3.30},
                """);
        gun("unverified", 600, "open_bolt", "");
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        var uzi = catalog.externalGun(GunType.UZI_ID);
        var tec = catalog.externalGun(GunType.TEC_9_ID);
        assertNull(catalog.externalGun("tacz:unverified"));
        assertArrayEquals(new int[]{40, 57, 24, 36}, timings(uzi));
        assertArrayEquals(new int[]{39, 53, 26, 39}, timings(tec));

        for (var gun : List.of(uzi, tec)) {
            assertSame(AmmoType.NINE_MM, gun.ammoType);
            assertTrue(gun.openBolt());
            assertTrue(gun.publishesFireMode());
            assertFalse(gun.hasFireSelector());
            assertFalse(gun.manualAction());
            assertTrue(PackGunState.supportsReloadCancel(gun.packId));
            assertFalse(catalog.hasScopeSlot(gun));
            assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.LIGHT_LEVEL_1));
            assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.LEVEL_1));
            var recipe = catalog.externalRecipes().stream().filter(item -> item.gun() == gun).findFirst().orElseThrow().recipe();
            assertNull(recipe.defaultScope());
            assertNull(recipe.defaultStock());
            assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
            assertNull(catalog.resolveGun(gun.packId, (gun == uzi ? tec : uzi).packRules));
            var fresh = gun.craftItem();
            assertSame(fresh, fresh.selectFireMode());
            assertEquals(FireMode.AUTO, fresh.fireMode());
            var window = new GlockActionWindow(0, gun);
            window.beginReload(20, fresh);
            assertFalse(window.takeFeed(20 + gun.emptyFeed - 1));
            assertTrue(window.takeFeed(20 + gun.emptyFeed));
            assertFalse(window.takeFeed(20 + gun.emptyFeed + 1));
            var charged = fresh.load(20);
            assertFalse(charged.chambered());
            assertEquals(20, charged.total());
            assertThrows(IllegalArgumentException.class, () -> new GlockState(fresh.id(), 20, true, gun, FireMode.AUTO));
            assertTrue(window.accept(1));
            assertFalse(window.accept(1));
            long start = 20L + gun.emptyReady;
            int interval = gun == uzi ? 2 : 1;
            assertTrue(window.tryShot(start, charged, false));
            var partial = charged.fire();
            assertEquals(19, partial.total());
            assertFalse(partial.chambered());
            assertFalse(window.tryShot(start + interval - 1, partial, true));
            assertTrue(window.tryShot(start + interval, partial, true));
            partial = partial.fire();
            assertFalse(window.takeBurstShot(start + interval + 10, partial));
            window.beginReload(start + 10, partial);
            assertFalse(window.takeFeed(start + 9 + gun.tacticalFeed));
            assertTrue(window.takeFeed(start + 10 + gun.tacticalFeed));
            window.cancelReload();
            assertEquals(charged, partial.load(2));
        }
        assertFalse(GunType.GLOCK_17.openBolt());
        gun("uzi", 600, "closed_bolt", "");
        assertNull(GunPackCatalog.load(pack, OpenBoltAutoTest::reject).externalGun(GunType.UZI_ID));
    }

    private static int[] timings(GunType gun) {
        return new int[]{gun.emptyFeed, gun.emptyReady, gun.tacticalFeed, gun.tacticalReady};
    }

    private void gun(String id, int rpm, String bolt, String script) throws IOException {
        put("index/guns/" + id, "{\"data\":\"tacz:" + id + "\"}");
        put("data/guns/" + id, """
                {"ammo":"tacz:9mm","ammo_amount":20,"bolt":"%s","fire_mode":["auto"],"rpm":%s,
                 %s
                 "draw_time":0.42,"allow_attachment_types":["scope","extended_mag"],
                 "reload":{"type":"magazine","feed":{"empty":1.97,"tactical":1.17},
                          "cooldown":{"empty":2.83,"tactical":1.77}}}
                """.formatted(bolt, rpm, script));
        put("recipes/gun/" + id, """
                {"type":"tacz:gun_smith_table_crafting",
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":20}],
                 "result":{"type":"gun","id":"tacz:%s"}}
                """.formatted(id));
    }

    private void put(String name, String contents) throws IOException {
        var target = pack.resolve("sample/data/tacz/" + name + ".json");
        Files.createDirectories(target.getParent());
        Files.writeString(target, contents);
    }

    private static void reject(String warning) {
        fail(warning);
    }
}
