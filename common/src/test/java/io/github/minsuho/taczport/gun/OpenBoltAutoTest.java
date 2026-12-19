package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.PackGunState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OpenBoltAutoTest {
    private static final String TEC_9_RELOAD = """
            "script":"tacz:xmag_reload_logic",
            "script_param":{"reload_feed":1.30,"reload_cooldown":1.93,"empty_feed":1.95,"empty_cooldown":2.63,
             "reload_xmag_1_feed":1.50,"reload_xmag_1_cooldown":2.20,"empty_xmag_1_feed":2.15,"empty_xmag_1_cooldown":2.77,
             "reload_xmag_2_feed":1.63,"reload_xmag_2_cooldown":2.40,"empty_xmag_2_feed":2.38,"empty_xmag_2_cooldown":3.07,
             "reload_xmag_3_feed":1.87,"reload_xmag_3_cooldown":2.63,"empty_xmag_3_feed":2.65,"empty_xmag_3_cooldown":3.30},
            """;

    @TempDir Path pack;

    @Test
    void baseOpenBoltItemsUseOneMagazineAndOnlyTheVerifiedFixedMode() throws IOException {
        put("index/ammo/9mm", "{\"stack_size\":60}");
        gun("uzi", 600, "open_bolt", "");
        gun("tec_9", 1200, "open_bolt", TEC_9_RELOAD);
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

    @Test
    void lightMagazineProfilesKeepOpenBoltSettlementAtEveryTier() throws IOException {
        put("index/ammo/9mm", "{\"stack_size\":60}");
        gun("uzi", 600, "open_bolt", "\"extended_mag_ammo_amount\":[32,40,50],");
        gun("tec_9", 1200, "open_bolt", "\"extended_mag_ammo_amount\":[30,40,50]," + TEC_9_RELOAD);
        var parts = List.of(ExtendedMagazine.Part.LIGHT_LEVEL_1, ExtendedMagazine.Part.LIGHT_LEVEL_2,
                ExtendedMagazine.Part.LIGHT_LEVEL_3);
        put("tacz_tags/attachments/allow_attachments/uzi", "[\"#tacz:light_extended_mag\"]");
        put("tacz_tags/attachments/allow_attachments/tec_9", "[\"#tacz:light_extended_mag\"]");
        put("tacz_tags/attachments/light_extended_mag",
                "[\"tacz:light_extended_mag_1\",\"tacz:light_extended_mag_2\",\"tacz:light_extended_mag_3\"]");
        for (var part : parts) {
            String name = part.id.substring(5);
            put("index/attachments/" + name, "{\"type\":\"extended_mag\",\"data\":\"" + part.id + "\"}");
            put("data/attachments/" + name, "{\"extended_mag_level\":" + part.level + "}");
        }
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        var uzi = catalog.externalGun(GunType.UZI_ID);
        var tec = catalog.externalGun(GunType.TEC_9_ID);
        var tecTimings = List.of(new ExtendedMagazine.Timing(30, 44, 43, 56),
                new ExtendedMagazine.Timing(33, 48, 48, 62), new ExtendedMagazine.Timing(38, 53, 53, 66));
        for (var gun : List.of(uzi, tec)) {
            var fresh = gun.craftItem();
            for (var part : parts) {
                var profile = catalog.extendedMagazine(gun, part);
                assertNotNull(profile);
                assertEquals(part.level == 1 ? gun == uzi ? 32 : 30 : part.level == 2 ? 40 : 50, profile.capacity());
                assertEquals(gun == uzi ? new ExtendedMagazine.Timing(24, 36, 40, 57) : tecTimings.get(part.level - 1),
                        profile.timing());
                var empty = fresh.exchangeMagazine(profile);
                var loaded = empty.load(profile.capacity());
                assertFalse(loaded.chambered());
                assertEquals(FireMode.AUTO, loaded.fireMode());
                assertEquals(fresh.id(), loaded.id());
                assertEquals(profile.capacity(), loaded.total());
                var partial = loaded.fire();
                assertEquals(loaded, partial.load(1));
                var window = new GlockActionWindow(0, gun);
                window.beginReload(100, empty);
                assertFalse(window.takeFeed(99 + profile.timing().emptyFeed()));
                assertTrue(window.takeFeed(100 + profile.timing().emptyFeed()));
                window.beginReload(200, partial);
                assertFalse(window.takeFeed(199 + profile.timing().tacticalFeed()));
                assertTrue(window.takeFeed(200 + profile.timing().tacticalFeed()));
                assertEquals(fresh, loaded.exchangeMagazine(null));
            }
            assertFalse(ExtendedMagazine.acceptsPartFamily(gun.packId, ExtendedMagazine.Part.LEVEL_1));
            assertFalse(ExtendedMagazine.acceptsPartFamily(gun.packId, ExtendedMagazine.Part.SNIPER_LEVEL_1));
            assertNull(GunPackCatalog.empty().resolveGun(gun.packId, gun.packRules));
        }
    }

    @Test
    void beltCapacityIsLimitedToVerifiedIdsAndKeepsTheExistingWireFormat() throws IOException {
        put("index/ammo/762x54", "{\"stack_size\":60}");
        put("index/ammo/308", "{\"stack_size\":48}");
        belt("m249", 75, "556x45");
        belt("pkm", 75, "762x54");
        belt("fn_evolys", 75, "308");
        belt("unverified", 75, "556x45");
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        assertNull(catalog.externalGun("tacz:unverified"));

        for (String id : List.of(GunType.M249_ID, GunType.PKM_ID, GunType.FN_EVOLYS_ID)) {
            var gun = catalog.externalGun(id);
            assertNotNull(gun);
            assertEquals(75, GunType.openBoltMagazineCapacity(id));
            assertEquals(GunType.PKM_ID.equals(id) ? 206 : 152, gun.emptyReady);
            assertTrue(gun.openBolt());
            assertTrue(PackGunState.supportsReloadCancel(id));
            assertFalse(gun.hasFireSelector());
            assertFalse(catalog.hasScopeSlot(gun));
            for (var part : ExtendedMagazine.Part.values()) {
                assertEquals(part == ExtendedMagazine.Part.LEVEL_1 || part == ExtendedMagazine.Part.LEVEL_2
                        || part == ExtendedMagazine.Part.LEVEL_3, ExtendedMagazine.acceptsPartFamily(id, part));
                assertNull(catalog.extendedMagazine(gun, part));
            }
            var fresh = gun.craftItem();
            assertEquals(FireMode.AUTO, fresh.fireMode());
            assertSame(fresh, fresh.selectFireMode());
            assertSame(gun, catalog.resolveGun(id, gun.packRules));
            assertNull(GunPackCatalog.empty().resolveGun(id, gun.packRules));
            for (int count : new int[]{0, 64, 65, 75}) {
                var loaded = fresh.load(count);
                assertFalse(loaded.chambered());
                assertEquals(count, loaded.total());
                if (count > 0) assertEquals(count - 1, loaded.fire().total());
                var payload = beltPayload(id, count);
                assertEquals(payload, PackGunState.decode(payload.encode()));
            }
            int top = GunType.FN_EVOLYS_ID.equals(id) ? 150 : 200;
            assertNotNull(PackGunState.decode(beltPayload(id, 128).encode()));
            assertEquals(top, PackGunState.decode(beltPayload(id, top).encode()).snapshot().magazine());
            assertNull(PackGunState.decode(beltPayload(id, top + 1).encode()));
            assertThrows(IllegalArgumentException.class, () -> fresh.load(76));
            assertThrows(IllegalArgumentException.class, () -> new GlockState(fresh.id(), 75, true, gun, FireMode.AUTO));
        }
        assertNotNull(PackGunState.decode(beltPayload("test:m249", 64).encode()));
        assertNull(PackGunState.decode(beltPayload("test:m249", 65).encode()));
        assertEquals(100, ExtendedMagazine.maxCapacity(GunType.G36K_ID));
        assertEquals(20, GunType.openBoltMagazineCapacity(GunType.UZI_ID));

        belt("m249", 74, "556x45");
        belt("pkm", 75, "308");
        belt("fn_evolys", 76, "308");
        var incompatible = GunPackCatalog.load(pack, ignored -> {});
        assertNull(incompatible.externalGun(GunType.M249_ID));
        assertNull(incompatible.externalGun(GunType.PKM_ID));
        assertNull(incompatible.externalGun(GunType.FN_EVOLYS_ID));
    }

    @Test
    void beltExtensionsLoadOnlyTheOfficialLevelsAndKeepBaseReloadTiming() throws IOException {
        put("index/ammo/762x54", "{\"stack_size\":60}");
        put("index/ammo/308", "{\"stack_size\":48}");
        var parts = List.of(ExtendedMagazine.Part.LEVEL_1, ExtendedMagazine.Part.LEVEL_2, ExtendedMagazine.Part.LEVEL_3);
        put("tacz_tags/attachments/extended_mag",
                "[\"tacz:extended_mag_1\",\"tacz:extended_mag_2\",\"tacz:extended_mag_3\"]");
        for (var part : parts) {
            String name = part.id.substring(5);
            put("index/attachments/" + name, "{\"type\":\"extended_mag\",\"data\":\"" + part.id + "\"}");
            put("data/attachments/" + name, "{\"extended_mag_level\":" + part.level + "}");
        }
        belt("m249", 75, "556x45");
        belt("pkm", 75, "762x54");
        belt("fn_evolys", 75, "308");
        for (var name : List.of("m249", "pkm", "fn_evolys")) {
            put("tacz_tags/attachments/allow_attachments/" + name, "[\"#tacz:extended_mag\"]");
        }
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        for (var id : List.of(GunType.M249_ID, GunType.PKM_ID, GunType.FN_EVOLYS_ID)) {
            var gun = catalog.externalGun(id);
            for (var part : parts) {
                int expected = (GunType.FN_EVOLYS_ID.equals(id) ? new int[]{100, 125, 150}
                        : new int[]{100, 150, 200})[part.level - 1];
                var ext = catalog.extendedMagazine(gun, part);
                assertNotNull(ext);
                assertEquals(expected, ext.capacity());
                assertEquals(new ExtendedMagazine.Timing(gun.tacticalFeed, gun.tacticalReady, gun.emptyFeed, gun.emptyReady),
                        ext.timing());
                assertFalse(new ExtendedMagazine(id, part, expected - 1, ext.timing()).supports(gun));
                assertFalse(new ExtendedMagazine(id, ExtendedMagazine.Part.LIGHT_LEVEL_1, expected, ext.timing()).supports(gun));
                var loaded = gun.craftItem().exchangeMagazine(ext).load(expected);
                assertEquals(expected, loaded.magazine());
                assertFalse(loaded.chambered());
                assertEquals(FireMode.AUTO, loaded.fireMode());
                assertThrows(IllegalArgumentException.class, () -> loaded.load(1));

                var returned = ExtendedMagazine.returnRounds(expected, gun.ammoType.stackSize, new int[]{0, 0, 0, 0});
                assertEquals(expected, java.util.Arrays.stream(returned.put()).sum());
                assertTrue(java.util.Arrays.stream(returned.put()).allMatch(n -> n <= gun.ammoType.stackSize));
                assertEquals(0, returned.overflow());
            }
        }
    }

    @Test
    void aa12SettlesMagazineReloadsWithoutChamberingInEitherMode() throws IOException {
        put("index/ammo/12g", "{\"stack_size\":36}");
        put("index/guns/aa12", "{\"data\":\"tacz:aa12\"}");
        put("data/guns/aa12", """
                {"ammo":"tacz:12g","ammo_amount":8,"bolt":"open_bolt","fire_mode":["semi","auto"],
                 "rpm":350,"draw_time":0.55,"allow_attachment_types":["scope","extended_mag"],
                 "extended_mag_ammo_amount":[16,24,32],
                 "reload":{"type":"magazine","feed":{"empty":3,"tactical":2.3},
                           "cooldown":{"empty":3.65,"tactical":2.95}}}
                """);
        put("recipes/gun/aa12", """
                {"type":"tacz:gun_smith_table_crafting",
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":80}],
                 "result":{"type":"gun","id":"tacz:aa12"}}
                """);
        var shotgunParts = List.of(ExtendedMagazine.Part.SHOTGUN_LEVEL_1, ExtendedMagazine.Part.SHOTGUN_LEVEL_2,
                ExtendedMagazine.Part.SHOTGUN_LEVEL_3);
        put("tacz_tags/attachments/allow_attachments/aa12", "[\"#tacz:shotgun_extended_mag\"]");
        put("tacz_tags/attachments/shotgun_extended_mag",
                "[\"tacz:shotgun_extended_mag_1\",\"tacz:shotgun_extended_mag_2\",\"tacz:shotgun_extended_mag_3\"]");
        for (var part : shotgunParts) {
            String name = part.id.substring(5);
            put("index/attachments/" + name, "{\"type\":\"extended_mag\",\"data\":\"" + part.id + "\"}");
            put("data/attachments/" + name, "{\"extended_mag_level\":" + part.level + "}");
            put("recipes/attachments/" + name, """
                    {"type":"tacz:gun_smith_table_crafting",
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d}],
                     "result":{"type":"attachment","id":"%s"}}
                    """.formatted(10 + part.level, part.id));
        }
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        var gun = catalog.externalGun(GunType.AA12_ID);
        assertNotNull(gun);
        assertSame(IronAmmoBox.packAmmo(catalog), gun.ammoType);
        assertEquals(8, GunType.openBoltMagazineCapacity(gun.packId));
        assertTrue(gun.openBolt());
        assertTrue(gun.hasFireSelector());
        assertNull(gun.m1014Reload);
        assertFalse(gun.manualAction());
        assertFalse(catalog.hasScopeSlot(gun));
        assertTrue(ExtendedMagazine.usesCapacityMarker(gun.packId));
        assertTrue(PackGunState.supportsReloadCancel(gun.packId));
        assertArrayEquals(new int[]{60, 73, 46, 59}, timings(gun));
        assertEquals(List.of(FireMode.SEMI, FireMode.AUTO), gun.modes);

        var recipe = catalog.externalRecipes().stream().filter(entry -> entry.gun() == gun).findFirst().orElseThrow().recipe();
        assertNull(recipe.defaultScope());
        assertNull(recipe.defaultStock());
        var empty = gun.craftItem();
        var loaded = empty.load(8);
        assertEquals(FireMode.SEMI, loaded.fireMode());
        assertFalse(loaded.chambered());
        var window = new GlockActionWindow(0, gun);
        window.beginReload(20, empty);
        assertFalse(window.takeFeed(79));
        assertTrue(window.takeFeed(80));
        assertFalse(window.takeFeed(81));
        assertFalse(window.tryShot(93, loaded, true));
        assertTrue(window.tryShot(93, loaded, false));
        var partial = loaded.fire().selectFireMode();
        assertEquals(FireMode.AUTO, partial.fireMode());
        assertFalse(window.tryShot(96, partial, true));
        assertTrue(window.tryShot(97, partial, true));
        assertFalse(partial.fire().chambered());
        assertEquals(6, partial.fire().magazine());
        window.beginReload(110, partial);
        assertFalse(window.takeFeed(155));
        assertTrue(window.takeFeed(156));
        assertFalse(window.takeFeed(157));
        assertEquals(8, partial.load(1).magazine());
        assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
        assertNull(GunPackCatalog.empty().resolveGun(gun.packId, gun.packRules));
        assertNotNull(PackGunState.decode(beltPayload(gun.packId, 8).encode()));
        assertNotNull(PackGunState.decode(beltPayload(gun.packId, 9).encode()));
        assertNotNull(PackGunState.decode(beltPayload(gun.packId, 32).encode()));
        assertNull(PackGunState.decode(beltPayload(gun.packId, 33).encode()));
        assertThrows(IllegalArgumentException.class, () -> empty.load(9));
        for (var part : ExtendedMagazine.Part.values()) {
            assertEquals(shotgunParts.contains(part), ExtendedMagazine.acceptsPartFamily(gun.packId, part));
        }
        for (var part : shotgunParts) {
            assertTrue(ExtendedMagazine.acceptsPartFamily(M1014Reload.GUN_ID, part));
            assertTrue(ExtendedMagazine.acceptsPartFamily(GunType.M870_ID, part));
            assertFalse(ExtendedMagazine.acceptsPartFamily(GunType.M1897_ID, part));
            assertFalse(ExtendedMagazine.acceptsPartFamily(GunType.UZI_ID, part));
            assertFalse(ExtendedMagazine.acceptsPartFamily(GunType.PKM_ID, part));
            assertFalse(ExtendedMagazine.acceptsPartFamily(GunType.AI_AWP_ID, part));
            var profile = catalog.extendedMagazine(gun, part);
            assertNotNull(profile);
            assertEquals(8 * (part.level + 1), profile.capacity());
            assertEquals(new ExtendedMagazine.Timing(46, 59, 60, 73), profile.timing());
            assertFalse(new ExtendedMagazine(gun.packId, part, profile.capacity() - 1, profile.timing()).supports(gun));
            var state = empty.selectFireMode().exchangeMagazine(profile).load(profile.capacity());
            assertEquals(FireMode.AUTO, state.fireMode());
            assertEquals(empty.id(), state.id());
            assertFalse(state.chambered());
            assertThrows(IllegalArgumentException.class, () -> state.load(1));
            assertEquals(empty, state.exchangeMagazine(null).selectFireMode());
            var craft = WorkbenchCrafting.forPackResult("attachment", part.id);
            assertTrue(catalog.hasPackRecipe(craft));
            assertEquals(1, catalog.product(craft).recipe().resultCount());
            assertFalse(GunPackCatalog.empty().hasPackRecipe(craft));
        }

    }

    @Test
    void doubleBarrelsCraftWithoutAttachmentsAndUseTheOfficialMagazineSchedule() throws IOException {
        doubleBarrels();
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        for (var id : List.of(GunType.DB_LONG_ID, GunType.DB_SHORT_ID)) {
            var gun = catalog.externalGun(id);
            assertNotNull(gun);
            assertEquals("tacz:12g", gun.ammoType.packId);
            assertEquals(2, gun.capacity);
            assertTrue(gun.openBolt());
            assertNull(gun.m1014Reload);
            assertArrayEquals(new int[]{37, 46, 25, 32}, timings(gun));
            assertEquals(6, gun.drawTicks);
            assertFalse(catalog.hasMagazineSlot(gun));
            for (var part : ExtendedMagazine.Part.values()) {
                assertFalse(ExtendedMagazine.acceptsPartFamily(id, part));
                assertNull(catalog.extendedMagazine(gun, part));
            }
            var recipe = catalog.externalRecipes().stream().filter(item -> item.gun() == gun).findFirst().orElseThrow().recipe();
            assertNull(recipe.defaultStock());
            assertNull(recipe.defaultScope());
            assertTrue(recipe.materials().stream().anyMatch(r -> r.material() == WorkbenchCrafting.Material.LOG));
            var loaded = gun.craftItem().load(2);
            assertFalse(loaded.chambered());
            assertThrows(IllegalArgumentException.class, () -> loaded.load(1));
            assertNotNull(PackGunState.decode(beltPayload(id, 2).encode()));
            assertNull(PackGunState.decode(beltPayload(id, 3).encode()));
            var bad = new GlockProtocol.Snapshot(new UUID(1, 2), 1, 0, 1, 0, true, false, false, GlockProtocol.Effect.NONE);
            assertNull(PackGunState.decode(new PackGunState(id, bad).encode()));
        }
    }

    @Test
    void singleRoundProfilesUseEmptyTimingAndLimitBothStoredAndReceivedRounds() throws IOException {
        put("index/ammo/45_70", "{\"stack_size\":48}");
        put("index/ammo/30_06", "{\"stack_size\":36}");
        put("index/attachments/scope_contender", "{\"type\":\"scope\"}");
        for (var id : List.of("springfield1873", "lonetrail")) {
            boolean springfield = id.equals("springfield1873");
            put("index/guns/" + id, "{\"data\":\"tacz:" + id + "\"}");
            put("data/guns/" + id, """
                    {"ammo":"tacz:%s","ammo_amount":1,"bolt":"open_bolt","fire_mode":["semi"],"rpm":90,
                     "draw_time":%s,"allow_attachment_types":["scope"],"extended_mag_ammo_amount":[1,1,1],
                     "reload":{"type":"magazine","feed":{"empty":%s},"cooldown":{"empty":%s}}}
                    """.formatted(springfield ? "45_70" : "30_06", springfield ? "0.45" : "0.72",
                    springfield ? "2.1" : "1.5", springfield ? "2.5" : "1.9"));
            put("recipes/gun/" + id, """
                    {"type":"tacz:gun_smith_table_crafting","materials":[{"item":{"tag":"minecraft:logs"},"count":10}],
                     "result":{"type":"gun","id":"tacz:%s"%s}}
                    """.formatted(id, springfield ? "" : ",\"attachments\":{\"scope\":\"tacz:scope_contender\"}"));
            if (!springfield) {
                put("tacz_tags/attachments/allow_attachments/lonetrail", "[\"tacz:scope_contender\"]");
            }
        }
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        for (var id : List.of(GunType.SPRINGFIELD1873_ID, GunType.LONETRAIL_ID)) {
            boolean springfield = GunType.SPRINGFIELD1873_ID.equals(id);
            var gun = catalog.externalGun(id);
            assertNotNull(gun);
            assertEquals(List.of(FireMode.SEMI), gun.modes);
            assertTrue(gun.openBolt());
            assertEquals(springfield ? 42 : 30, gun.emptyFeed);
            assertEquals(springfield ? 50 : 38, gun.emptyReady);
            assertEquals(springfield ? 9 : 15, gun.drawTicks);
            assertEquals(1, GunType.openBoltMagazineCapacity(id));
            assertFalse(catalog.hasMagazineSlot(gun));
            var recipe = catalog.externalRecipes().stream().filter(item -> item.gun() == gun).findFirst().orElseThrow().recipe();
            assertEquals(springfield ? null : GunPackCatalog.CONTENDER_ID, recipe.defaultScope());
            assertEquals(!springfield, catalog.factoryScope(gun, GunPackCatalog.CONTENDER_ID));
            assertEquals(List.of(new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.LOG, 10)), recipe.materials());
            var loaded = gun.craftItem().load(1);
            assertFalse(loaded.needsReload());
            assertFalse(loaded.chambered());
            assertThrows(IllegalArgumentException.class, () -> loaded.load(1));
            var window = new GlockActionWindow(0, gun);
            window.beginReload(100, gun.craftItem());
            assertFalse(window.takeFeed(99 + gun.emptyFeed));
            assertTrue(window.takeFeed(100 + gun.emptyFeed));
            assertFalse(window.takeFeed(101 + gun.emptyFeed));
            assertFalse(window.ready(99 + gun.emptyReady));
            assertTrue(window.ready(100 + gun.emptyReady));
            window.beginReload(200, gun.craftItem());
            window.cancelReload();
            assertFalse(window.takeFeed(200 + gun.emptyFeed));

            var trigger = new GlockActionWindow(0, gun);
            assertTrue(trigger.accept(1));
            assertTrue(trigger.tryShot(20, loaded, false));
            assertFalse(trigger.accept(1));
            assertFalse(trigger.tryShot(40, loaded, true));
            assertFalse(trigger.takeBurstShot(60, loaded));
            assertEquals(0, loaded.fire().total());
            assertNotNull(PackGunState.decode(beltPayload(id, 1).encode()));
            assertNull(PackGunState.decode(beltPayload(id, 2).encode()));
            var chambered = new GlockProtocol.Snapshot(new UUID(1, 2), 1, 0, 0, 0, true, false, false, GlockProtocol.Effect.NONE);
            assertNull(PackGunState.decode(new PackGunState(id, chambered).encode()));
        }
    }

    @Test
    void singleRoundLaunchersUseTheirOwnAmmoAndEmptyReload() throws IOException {
        put("index/ammo/40mm", "{\"stack_size\":6}");
        put("index/ammo/rpg_rocket", "{\"stack_size\":6}");
        for (String key : List.of("m320", "rpg7", "unsupported_launcher")) {
            boolean m320 = key.equals("m320");
            String ammo = m320 ? "40mm" : "rpg_rocket";
            String feed = m320 ? "\"empty\":1.78" : "\"empty\":2.63,\"tactical\":2.63";
            String ready = m320 ? "\"empty\":3" : "\"empty\":3.2,\"tactical\":3.2";
            put("index/guns/" + key, "{\"data\":\"tacz:" + key + "\"}");
            put("data/guns/" + key, """
                    {"ammo":"tacz:%s","ammo_amount":1,"bolt":"open_bolt","fire_mode":["semi"],"rpm":150,
                     "draw_time":1.18,"reload":{"type":"magazine","feed":{%s},"cooldown":{%s}}}
                    """.formatted(ammo, feed, ready));
        }
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        assertNull(catalog.externalGun("tacz:unsupported_launcher"));
        for (String id : List.of(GunType.M320_ID, GunType.RPG7_ID)) {
            boolean m320 = id.equals(GunType.M320_ID);
            var gun = catalog.externalGun(id);
            assertNotNull(gun);
            assertEquals(m320 ? "tacz:40mm" : "tacz:rpg_rocket", gun.ammoType.packId);
            assertEquals(List.of(FireMode.SEMI), gun.modes);
            assertEquals(m320 ? 36 : 53, gun.emptyFeed);
            assertEquals(m320 ? 60 : 64, gun.emptyReady);
            assertFalse(catalog.hasMagazineSlot(gun));
            var loaded = gun.craftItem().load(1);
            assertFalse(loaded.chambered());
            assertFalse(loaded.needsReload());
            assertEquals(0, loaded.fire().total());
            var action = new GlockActionWindow(0, gun);
            action.beginReload(100, gun.craftItem());
            assertFalse(action.takeFeed(99 + gun.emptyFeed));
            assertTrue(action.takeFeed(100 + gun.emptyFeed));
            assertFalse(action.takeFeed(101 + gun.emptyFeed));
            assertNotNull(PackGunState.decode(beltPayload(id, 1).encode()));
            assertNull(PackGunState.decode(beltPayload(id, 2).encode()));
            var chambered = new GlockProtocol.Snapshot(new UUID(1, 2), 1, 0, 0, 0, true, false, false, GlockProtocol.Effect.NONE);
            assertNull(PackGunState.decode(new PackGunState(id, chambered).encode()));
        }
    }

    @Test
    void minigunUsesInventoryOnlyAndRetainsCommittedBurstAndHeat() throws IOException {
        put("index/ammo/308", "{\"stack_size\":48}");
        put("index/guns/minigun", "{\"data\":\"tacz:minigun_data\"}");
        put("data/guns/minigun_data", """
                {"ammo":"tacz:308","bolt":"open_bolt","fire_mode":["auto","burst"],"rpm":1200,"draw_time":1.4,
                 "reload":{"type":"inventory"},
                 "burst_data":{"count":6,"bpm":1200,"min_interval":0.5,"continuous_shoot":true},
                 "heat":{"max":500,"per_shot":2,"inventory_cooling_per_tick":3.25,"cooling_multiplier":15,
                         "cooling_delay":5,"over_heat_time":2500}}
                """);
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        var gun = catalog.externalGun(GunType.MINIGUN_ID);
        assertNotNull(gun);
        assertEquals(0, gun.capacity);
        assertEquals("tacz:308", gun.ammoType.packId);
        assertEquals(List.of(FireMode.AUTO, FireMode.BURST), gun.modes);
        assertFalse(catalog.hasMagazineSlot(gun));
        assertFalse(gun.craftItem().needsReload());
        assertThrows(IllegalArgumentException.class, () -> gun.craftItem().load(1));
        assertNotNull(PackGunState.decode(beltPayload(GunType.MINIGUN_ID, 0).encode()));
        assertNull(PackGunState.decode(beltPayload(GunType.MINIGUN_ID, 1).encode()));
        var chambered = new GlockProtocol.Snapshot(new UUID(1, 2), 1, 0, 0, 12, true, false, false, GlockProtocol.Effect.NONE);
        assertNull(PackGunState.decode(new PackGunState(GunType.MINIGUN_ID, chambered).encode()));

        var cold = gun.craftItem();
        var window = new GlockActionWindow(0, gun);
        assertFalse(window.tryShot(27, cold, false, true));
        assertFalse(window.tryShot(28, cold, true, false));
        assertTrue(window.tryShot(28, cold, false, true));
        assertFalse(window.tryShot(28, cold, true, true));
        var burst = cold.selectFireMode();
        assertTrue(window.tryShot(30, burst, false, true));
        assertEquals(FireMode.AUTO, burst.selectFireMode().fireMode());
        for (int tick = 31; tick <= 35; tick++) {
            assertTrue(window.takeBurstShot(tick, burst.selectFireMode()));
        }
        assertFalse(window.takeBurstShot(36, burst));
        assertFalse(window.tryShot(39, burst, true, true));
        assertTrue(window.tryShot(40, burst, true, true));
        window.cancelBurst();
        assertFalse(window.takeBurstShot(41, burst));

        var last = burst.withHeat(new MinigunHeat(498_000, false));
        var locked = last.withHeat(last.heat().afterShot());
        assertEquals(-500_000, locked.heat().encode());
        assertSame(locked, window.coolHeld(89, locked));
        assertFalse(window.tryShot(89, locked, true, true));
        var cooling = window.coolHeld(90, locked);
        assertEquals(new MinigunHeat(496_250, true), cooling.heat());
        assertEquals(new MinigunHeat(496_750, true), locked.heat().coolStowed());
        assertEquals(MinigunHeat.COLD, cooling.heat().coolHeld(10_000));
        assertEquals(locked.heat(), MinigunHeat.decode(locked.heat().encode()));
        assertNull(MinigunHeat.decode(500_001));
        assertEquals(locked.heat(), locked.selectFireMode().heat());
    }

    @Test
    void taurus500UsesOnlyItsFixedChargedProfileAndOpenBoltLimit() throws IOException {
        put("index/ammo/500mag", "{\"stack_size\":42}");
        String fixture = """
                {"ammo":"tacz:500mag","ammo_amount":5,"bolt":"open_bolt","fire_mode":["semi"],"rpm":120,
                 "draw_time":0.47,"allow_attachment_types":["extended_mag"],"extended_mag_ammo_amount":[5,5,5],
                 "reload":{"type":"magazine","feed":{"empty":2.28,"tactical":2.28},"cooldown":{"empty":2.72,"tactical":2.72}},
                 "charging":{"semi":{"type":"auto","increase_per_tick":0.1,"decrease_per_tick":0.1,
                   "decrease_on_fire":0.5,"max_charge":0.5,"fire_threshold":0.5,"charge_during_cooldown":false}}}
                """;
        put("index/guns/taurus500", "{\"data\":\"tacz:taurus500\"}");
        put("data/guns/taurus500", fixture);
        put("index/guns/taurus943", "{\"data\":\"tacz:taurus943\"}");
        put("data/guns/taurus943", fixture.replace("\"draw_time\"", "\"script\":\"tacz:taurus943_gun_logic\",\"draw_time\""));
        put("recipes/gun/taurus500", """
                {"type":"tacz:gun_smith_table_crafting","materials":[{"item":{"tag":"forge:ingots/iron"},"count":85}],
                 "result":{"type":"gun","id":"tacz:taurus500"}}
                """);
        var catalog = GunPackCatalog.load(pack, warning -> {
            if (!warning.startsWith("TaCZ pack tacz:taurus943 ignored:")) {
                reject(warning);
            }
        });
        var gun = catalog.externalGun(GunType.TAURUS_500_ID);
        assertNotNull(gun);
        assertNull(catalog.externalGun("tacz:taurus943"));
        assertEquals(List.of(FireMode.SEMI), gun.modes);
        assertEquals(10, gun.shotTicks);
        assertEquals(10, gun.drawTicks);
        assertArrayEquals(new int[]{46, 55, 46, 55}, timings(gun));
        assertFalse(catalog.hasMagazineSlot(gun));
        assertEquals(1, catalog.externalRecipes().size());
        var empty = gun.craftItem();
        var full = empty.load(5);
        assertEquals(4, full.fire().magazine());
        assertFalse(full.chambered());
        assertThrows(IllegalArgumentException.class, () -> full.load(1));
        assertNotNull(PackGunState.decode(beltPayload(gun.packId, 5).encode()));
        assertNull(PackGunState.decode(beltPayload(gun.packId, 6).encode()));
        var chambered = new GlockProtocol.Snapshot(new UUID(1, 2), 1, 0, 1, 0, true, false, false, GlockProtocol.Effect.NONE);
        assertNull(PackGunState.decode(new PackGunState(gun.packId, chambered).encode()));
        put("data/guns/taurus500", fixture.replace("0.5", "0.3"));
        assertNull(GunPackCatalog.load(pack, warning -> {}).externalGun(gun.packId));
    }

    @Test
    void taurus943ValidatesItsOwnScriptAndSettlesOnlyOneReturnAndOneRoundPerLoop() throws IOException {
        put("index/ammo/22wmr", "{\"stack_size\":64}");
        put("index/guns/taurus943", "{\"data\":\"tacz:taurus943\"}");
        String fixture = """
                {"ammo":"tacz:22wmr","ammo_amount":8,"bolt":"open_bolt","fire_mode":["semi"],"rpm":200,
                 "draw_time":0.33,"allow_attachment_types":[],
                 "reload":{"type":"magazine","feed":{"empty":6.8,"tactical":6.8},"cooldown":{"empty":7.25,"tactical":7.25}},
                 "charging":{"semi":{"type":"auto","increase_per_tick":0.1,"decrease_per_tick":0.1,
                   "decrease_on_fire":0.3,"max_charge":0.2,"fire_threshold":0.2,"charge_during_cooldown":false}},
                 "script":"tacz:taurus943_gun_logic","script_param":{"intro":1.45,"loop":0.45,"loop_feed":0.1,
                   "ending":0.75,"unload_magazine":true,"unload_amount":8,"unload_time":0.8}}
                """;
        put("data/guns/taurus943", fixture);
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        var type = catalog.externalGun(GunType.TAURUS_943_ID);
        assertNotNull(type);
        assertTrue(type.openBolt());
        assertEquals(8, type.capacity);
        assertEquals(List.of(FireMode.SEMI), type.modes);
        assertFalse(catalog.hasMagazineSlot(type));
        assertFalse(catalog.hasScopeSlot(type));
        var original = type.craftItem().load(3);
        var window = new GlockActionWindow(0, type);
        window.beginReload(10, original);
        assertEquals(Taurus943Reload.Step.NONE, window.takeTaurus943Step(25, original, () -> true));
        assertEquals(Taurus943Reload.Step.RETURN, window.takeTaurus943Step(26, original, () -> true));
        var empty = original.emptyMagazine();
        assertEquals(original.id(), empty.id());
        assertEquals(Taurus943Reload.Step.NONE, window.takeTaurus943Step(26, empty, () -> true));
        assertEquals(Taurus943Reload.Step.LOOP, window.takeTaurus943Step(39, empty, () -> true));
        assertEquals(Taurus943Reload.Step.INSERT, window.takeTaurus943Step(41, empty, () -> true));
        var loaded = empty.load(1);
        assertEquals(Taurus943Reload.Step.NONE, window.takeTaurus943Step(41, loaded, () -> false));
        assertEquals(Taurus943Reload.Step.END, window.takeTaurus943Step(48, loaded, () -> true));
        assertTrue(window.reloading(62));
        assertFalse(window.reloading(63));
        assertFalse(window.finishTaurus943Reload(63));

        window.beginReload(70, loaded);
        assertTrue(window.finishTaurus943Reload(85));
        assertEquals(Taurus943Reload.Step.NONE, window.takeTaurus943Step(86, loaded, () -> true));
        assertTrue(window.reloading(99));
        assertFalse(window.reloading(100));
        assertNotNull(PackGunState.decode(beltPayload(type.packId, 8).encode()));
        assertNull(PackGunState.decode(beltPayload(type.packId, 9).encode()));
        var chambered = new GlockProtocol.Snapshot(new UUID(1, 2), 1, 0, 1, 0, true, false, true, GlockProtocol.Effect.RELOAD);
        assertNull(PackGunState.decode(new PackGunState(type.packId, chambered).encode()));
        var motion = new io.github.minsuho.taczport.protocol.M1014ReloadState(
                io.github.minsuho.taczport.protocol.M1014ReloadState.Motion.INTRO, chambered);
        assertNull(io.github.minsuho.taczport.protocol.M1014ReloadState.decodeTaurus943(motion.encode()));
        put("data/guns/taurus943", fixture.replace("0.45", "0.44"));
        assertNull(GunPackCatalog.load(pack, warning -> {}).externalGun(type.packId));
    }

    @Test
    void mk23UsesModeSpecificEmptyReloadWithClosedBoltAndSingleShotBurst() throws IOException {
        put("index/ammo/45acp", "{\"stack_size\":60}");
        put("index/guns/hk_mk23", "{\"data\":\"tacz:hk_mk23\"}");
        String fixture = """
                {"ammo":"tacz:45acp","ammo_amount":12,"bolt":"closed_bolt","fire_mode":["semi","burst"],"rpm":50,
                 "draw_time":0.46,"allow_attachment_types":["scope","extended_mag"],
                 "reload":{"type":"magazine"},"script":"tacz:hk_mk23_logic",
                 "script_param":{"empty_pump_feed":1.8,"empty_pump_cooldown":2.2,"empty_feed":1.53,"empty_cooldown":2.07,
                                 "tactical_feed":1.1,"tactical_cooldown":1.77},
                 "burst_data":{"continuous_shoot":false,"count":1,"bpm":1200,"min_interval":0.2}}
                """;
        put("data/guns/hk_mk23", fixture);
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        var type = catalog.externalGun(GunType.HK_MK23_ID);
        assertNotNull(type);
        assertFalse(type.manualAction());
        assertFalse(catalog.hasScopeSlot(type));
        assertFalse(catalog.hasMagazineSlot(type));
        assertEquals(List.of(FireMode.SEMI, FireMode.BURST), type.modes);
        assertEquals(24, type.shotTicks);

        for (var mode : type.modes) {
            var empty = mode == FireMode.SEMI ? type.craftItem() : type.craftItem().selectFireMode();
            var window = new GlockActionWindow(0, type);
            window.beginReload(50, empty);
            int feed = mode == FireMode.SEMI ? 36 : 31;
            int ready = mode == FireMode.SEMI ? 44 : 42;
            assertFalse(window.takeFeed(50 + feed - 1));
            assertTrue(window.takeFeed(50 + feed));
            assertFalse(window.takeFeed(50 + feed));
            assertFalse(window.ready(50 + ready - 1));
            var loaded = empty.load(12);
            assertEquals(11, loaded.magazine());
            assertTrue(loaded.chambered());
            assertTrue(window.accept(1));
            assertTrue(window.tryShot(50 + ready, loaded, false));
            assertFalse(window.accept(1));
            var fired = loaded.fire();
            assertEquals(10, fired.magazine());
            assertTrue(fired.chambered());
            assertFalse(window.startManualCycle(120, fired));
            assertFalse(window.takeBurstShot(120, fired));
            assertFalse(window.tryShot(120, fired, true));

            window.beginReload(130, fired);
            assertFalse(window.takeFeed(151));
            assertTrue(window.takeFeed(152));
            assertFalse(window.ready(165));
            assertTrue(window.ready(166));
            assertEquals(13, fired.load(2).total());
            assertThrows(IllegalArgumentException.class, () -> fired.load(3));
        }
        var snapshot = new GlockProtocol.Snapshot(new UUID(1, 2), 1, 0, 12, 17, true, false, false, GlockProtocol.Effect.NONE);
        assertNotNull(PackGunState.decode(new PackGunState(type.packId, snapshot).encode()));
        assertNull(PackGunState.decode(beltPayload(type.packId, 25).encode()));
        assertNotNull(PackGunState.decode(beltPayload(type.packId, 24).encode()));

        put("tacz_tags/attachments/allow_attachments/hk_mk23", "[\"#tacz:light_extended_mag\"]");
        put("tacz_tags/attachments/light_extended_mag",
                "[\"tacz:light_extended_mag_1\",\"tacz:light_extended_mag_2\",\"tacz:light_extended_mag_3\"]");
        for (var part : ExtendedMagazine.partsFor(type.packId)) {
            String name = part.id.substring(5);
            put("index/attachments/" + name, "{\"type\":\"extended_mag\",\"data\":\"" + part.id + "\"}");
            put("data/attachments/" + name, "{\"extended_mag_level\":" + part.level + "}");
        }
        String extended = fixture.replace("\"draw_time\"", "\"extended_mag_ammo_amount\":[16,20,24],\"draw_time\"")
                .replace("\"tactical_cooldown\":1.77", """
                        "tactical_cooldown":1.77,
                        "empty_pump_xmag_1_feed":2.07,"empty_pump_xmag_1_cooldown":2.5,
                        "empty_xmag_1_feed":1.8,"empty_xmag_1_cooldown":2.3,
                        "tactical_xmag_1_feed":1.57,"tactical_xmag_1_cooldown":2.22,
                        "empty_pump_xmag_2_feed":2.27,"empty_pump_xmag_2_cooldown":2.7,
                        "empty_xmag_2_feed":2.0,"empty_xmag_2_cooldown":2.53,
                        "tactical_xmag_2_feed":1.77,"tactical_xmag_2_cooldown":2.43
                        """);
        put("data/guns/hk_mk23", extended);
        var withParts = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        var gun = withParts.externalGun(type.packId);
        assertEquals(type.packRules, gun.packRules);
        assertNull(withParts.extendedMagazine(gun, ExtendedMagazine.Part.LEVEL_1));
        for (var part : ExtendedMagazine.partsFor(type.packId)) {
            var extension = withParts.extendedMagazine(gun, part);
            int capacity = 12 + 4 * part.level;
            assertNotNull(extension);
            assertEquals(capacity, extension.capacity());
            for (var mode : gun.modes) {
                var loaded = new GlockState(UUID.randomUUID(), 1, true, gun, mode, false, extension);
                var empty = loaded.fire().fire();
                var chamberOnly = loaded.fire();
                assertEquals(0, chamberOnly.magazine());
                assertTrue(chamberOnly.chambered());
                assertEquals(0, empty.total());
                assertThrows(IllegalArgumentException.class,
                        () -> new GlockState(UUID.randomUUID(), capacity + 1, true, gun, mode, false, extension));
                boolean first = part.level == 1;
                int emptyFeed = mode == FireMode.SEMI ? (first ? 42 : 46) : (first ? 36 : 40);
                int emptyReady = mode == FireMode.SEMI ? (first ? 50 : 54) : (first ? 46 : 51);
                var window = new GlockActionWindow(0, gun);
                window.beginReload(100, empty);
                assertFalse(window.takeFeed(99 + emptyFeed));
                assertTrue(window.takeFeed(100 + emptyFeed));
                assertFalse(window.ready(99 + emptyReady));
                assertTrue(window.ready(100 + emptyReady));
                window.beginReload(200, chamberOnly);
                assertFalse(window.takeFeed(first ? 231 : 235));
                assertTrue(window.takeFeed(first ? 232 : 236));
                assertFalse(window.ready(first ? 244 : 248));
                assertTrue(window.ready(first ? 245 : 249));
            }
        }
        put("data/guns/hk_mk23", fixture.replace("\"count\":1", "\"count\":2"));
        assertNull(GunPackCatalog.load(pack, warning -> {}).externalGun(type.packId));
    }

    @Test
    void shortBurstConsumesAvailableRoundsInOneRequestWithoutSchedulingAnExtraShot() throws IOException {
        doubleBarrels();
        var catalog = GunPackCatalog.load(pack, OpenBoltAutoTest::reject);
        var shortGun = catalog.externalGun(GunType.DB_SHORT_ID);
        assertEquals(List.of(FireMode.BURST, FireMode.SEMI), shortGun.modes);
        for (int rounds = 0; rounds <= 2; rounds++) {
            var state = shortGun.craftItem().load(rounds);
            var window = new GlockActionWindow(0, shortGun);
            assertTrue(window.accept(1));
            assertTrue(window.tryShot(10, state, false));
            assertFalse(window.accept(1));
            assertEquals(rounds, state.immediateShots());
            var next = state;
            for (int i = 0; i < state.immediateShots(); i++) {
                next = next.fire();
            }
            assertEquals(0, next.magazine());
            assertFalse(next.chambered());
            assertFalse(window.takeBurstShot(12, state));
            assertFalse(window.tryShot(20, state, true));
            assertEquals(rounds == 0, window.tryShot(19, state, false));
            assertTrue(window.tryShot(20, state, false));
        }
        assertEquals(1, shortGun.craftItem().selectFireMode().load(2).immediateShots());
        var longGun = catalog.externalGun(GunType.DB_LONG_ID);
        assertEquals(List.of(FireMode.SEMI), longGun.modes);
        assertEquals(1, longGun.craftItem().load(2).immediateShots());
    }

    private void doubleBarrels() throws IOException {
        put("index/ammo/12g", "{\"stack_size\":36}");
        for (var id : List.of("db_long", "db_short")) {
            boolean shortModel = id.equals("db_short");
            put("index/guns/" + id, "{\"data\":\"tacz:" + id + "\"}");
            put("data/guns/" + id, """
                    {"ammo":"tacz:12g","ammo_amount":2,"bolt":"open_bolt","fire_mode":%s,"rpm":%d,
                     "draw_time":0.27,"allow_attachment_types":["extended_mag"],%s
                     "reload":{"type":"magazine","feed":{"empty":1.83,"tactical":1.23},
                               "cooldown":{"empty":2.3,"tactical":1.6}}}
                    """.formatted(shortModel ? "[\"burst\",\"semi\"]" : "[\"semi\"]", shortModel ? 150 : 200,
                    shortModel ? """
                            "script":"tacz:db_short_gun_logic",
                            "burst_data":{"count":1,"continuous_shoot":false,"bpm":600,"min_interval":0.5},
                            """ : ""));
            put("recipes/gun/" + id, """
                    {"type":"tacz:gun_smith_table_crafting",
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":8},{"item":{"tag":"minecraft:logs"},"count":6}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(id));
            put("tacz_tags/attachments/allow_attachments/" + id, "[\"#tacz:shotgun_extended_mag\"]");
        }
    }

    private static PackGunState beltPayload(String id, int magazine) {
        return new PackGunState(id, new GlockProtocol.Snapshot(new UUID(1, 2), 1, 0, magazine, 20,
                false, false, false, GlockProtocol.Effect.NONE));
    }

    private void belt(String id, int capacity, String ammo) throws IOException {
        put("index/guns/" + id, "{\"data\":\"tacz:" + id + "\"}");
        put("data/guns/" + id, """
                {"ammo":"tacz:%s","ammo_amount":%d,"bolt":"open_bolt","fire_mode":["auto"],"rpm":750,
                 "draw_time":1.0,"allow_attachment_types":["scope","extended_mag"],
                 "extended_mag_ammo_amount":%s,
                 "reload":{"type":"magazine","feed":{"empty":6.4,"tactical":4.7},
                           "cooldown":{"empty":%s,"tactical":5.9}}}
                """.formatted(ammo, capacity, "fn_evolys".equals(id) ? "[100,125,150]" : "[100,150,200]",
                        "pkm".equals(id) ? "10.3" : "7.57"));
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
