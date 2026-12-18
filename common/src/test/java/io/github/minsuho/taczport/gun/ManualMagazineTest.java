package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.PackGunState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ManualMagazineTest {
    @TempDir Path pack;

    @Test
    void registeredGunsUseTheirOwnPackTimingsAndFactoryAttachment() throws IOException {
        put("index/attachments/scope_contender", "{\"type\":\"scope\"}");
        put("index/ammo/338", "{\"stack_size\":30}");
        put("index/ammo/30_06", "{\"stack_size\":36}");
        fixture("ai_awp", "338", 171, "2.05", "3.25", "0.9");
        fixture("m700", "30_06", 180, "1.75", "3.45", "0.75");
        fixture("unverified", "338", 171, "2.05", "3.25", "0.9");

        var catalog = GunPackCatalog.load(pack, message -> fail(message));
        var awp = catalog.externalGun(GunType.AI_AWP_ID);
        var m700 = catalog.externalGun(GunType.M700_ID);
        assertNull(catalog.externalGun("tacz:unverified"));
        for (var gun : new GunType[]{awp, m700}) {
            assertEquals(5, gun.capacity);
            assertEquals(57, gun.emptyFeed);
            assertEquals(45, gun.tacticalReady);
            assertEquals(FireMode.SEMI, gun.defaultMode());
            assertTrue(gun.manualAction());
            assertNull(gun.kar98);
            assertNull(gun.m1014Reload);
            assertTrue(catalog.factoryScope(gun, GunPackCatalog.CONTENDER_ID));
            assertFalse(catalog.hasScopeSlot(gun));
            assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
            assertNull(catalog.resolveGun(gun.packId, (gun == awp ? m700 : awp).packRules));
            assertNull(GunPackCatalog.empty().resolveGun(gun.packId, gun.packRules));
        }
        assertEquals(new GunType.CycleTiming(18, 18), awp.cycle);
        assertEquals(new GunType.CycleTiming(15, 15), m700.cycle);
        assertEquals(41, awp.tacticalFeed);
        assertEquals(65, awp.emptyReady);
        assertEquals(35, m700.tacticalFeed);
        assertEquals(69, m700.emptyReady);

        Files.delete(pack.resolve("sample/data/tacz/tacz_tags/attachments/allow_attachments/m700.json"));
        var missingCompatibility = GunPackCatalog.load(pack, ignored -> {});
        assertFalse(missingCompatibility.externalRecipes().stream().anyMatch(recipe -> GunType.M700_ID.equals(recipe.id())));
        assertSame(missingCompatibility.externalGun(GunType.M700_ID),
                missingCompatibility.resolveGun(GunType.M700_ID, m700.packRules));
    }

    @Test
    void factoryContenderAndLongScopesUseDirectTagsWithoutOpeningOtherScopes() throws IOException {
        put("index/ammo/338", "{\"stack_size\":30}");
        fixture("ai_awp", "338", 171, "2.05", "3.25", "0.9");
        put("index/ammo/30_06", "{\"stack_size\":36}");
        fixture("m700", "30_06", 180, "1.75", "3.45", "0.75");
        put("index/attachments/scope_contender", "{\"type\":\"scope\",\"data\":\"tacz:scope_contender_data\"}");
        put("index/attachments/scope_standard_8x", "{\"type\":\"scope\",\"data\":\"tacz:scope_scout_data\"}");
        put("index/attachments/scope_mk4ert", "{\"type\":\"scope\",\"data\":\"tacz:scope_mk4ert_data\"}");
        put("index/attachments/sight_exp3", "{\"type\":\"scope\"}");
        put("data/attachments/scope_contender_data", "{}");
        put("data/attachments/scope_scout_data", "{}");
        put("data/attachments/scope_mk4ert_data", "{}");
        put("tacz_tags/attachments/allow_attachments/ai_awp", """
                ["#tacz:scope","#tacz:adapter/long_scope","tacz:sight_exp3"]
                """);
        put("tacz_tags/attachments/allow_attachments/m700", """
                ["#tacz:adapter/long_scope"]
                """);
        put("tacz_tags/attachments/scope", """
                ["tacz:scope_contender","tacz:scope_standard_8x","tacz:scope_mk4ert"]
                """);
        put("tacz_tags/attachments/adapter/long_scope", """
                ["tacz:scope_contender","tacz:scope_standard_8x","tacz:scope_mk4ert"]
                """);

        var catalog = GunPackCatalog.load(pack, ignored -> {});
        var awp = catalog.externalGun(GunType.AI_AWP_ID);
        var m700 = catalog.externalGun(GunType.M700_ID);
        for (String id : new String[] {GunPackCatalog.CONTENDER_ID, GunPackCatalog.SCOUT_ID, GunPackCatalog.MK4ERT_ID}) {
            assertTrue(catalog.allowsScope(awp, id));
            assertFalse(catalog.allowsScope(m700, id));
        }
        assertTrue(catalog.factoryScope(awp, GunPackCatalog.CONTENDER_ID));
        assertFalse(catalog.allowsScope(awp, GunType.M4A1_OPTIC_ID));

        Files.delete(pack.resolve("sample/data/tacz/data/attachments/scope_scout_data.json"));
        var missingScout = GunPackCatalog.load(pack, ignored -> {});
        awp = missingScout.externalGun(GunType.AI_AWP_ID);
        assertFalse(missingScout.allowsScope(awp, GunPackCatalog.SCOUT_ID));
        assertTrue(missingScout.allowsScope(awp, GunPackCatalog.CONTENDER_ID));
        assertTrue(missingScout.allowsScope(awp, GunPackCatalog.MK4ERT_ID));
    }

    @Test
    void fiftyBmgManualGunsUseTheirOwnCapacityAndDoNotInheritRefitSupport() throws IOException {
        put("index/attachments/scope_contender", "{\"type\":\"scope\"}");
        put("index/ammo/50bmg", "{\"stack_size\":30}");
        fixture("hm50b", "50bmg", 180, "3.17", "5.53", "1.2");
        fixture("m95", "50bmg", 151, "2.8", "5.23", "1.43");
        var data = pack.resolve("sample/data/tacz/data/guns");
        var hm50b = data.resolve("hm50b_data.json");
        Files.writeString(hm50b, Files.readString(hm50b).replace("\"ammo_amount\":5", "\"ammo_amount\":10")
                .replace("2.85", "4.87").replace("2.25", "4.53"));
        var m95 = data.resolve("m95_data.json");
        Files.writeString(m95, Files.readString(m95).replace("2.85", "4.93").replace("2.25", "4.07"));

        var catalog = GunPackCatalog.load(pack, message -> fail(message));
        var heavy = catalog.externalGun(GunType.HM50B_ID);
        var compact = catalog.externalGun(GunType.M95_ID);
        assertSame(heavy.ammoType, compact.ammoType);
        assertEquals(10, heavy.capacity);
        assertEquals(5, compact.capacity);
        assertEquals(new GunType.CycleTiming(24, 24), heavy.cycle);
        assertEquals(new GunType.CycleTiming(29, 29), compact.cycle);
        assertArrayEquals(new int[]{64, 91, 98, 111},
                new int[]{heavy.tacticalFeed, heavy.tacticalReady, heavy.emptyFeed, heavy.emptyReady});
        assertArrayEquals(new int[]{56, 82, 99, 105},
                new int[]{compact.tacticalFeed, compact.tacticalReady, compact.emptyFeed, compact.emptyReady});
        for (var gun : new GunType[]{heavy, compact}) {
            var recipe = catalog.externalRecipes().stream().filter(entry -> entry.gun() == gun).findFirst().orElseThrow();
            assertEquals(GunPackCatalog.CONTENDER_ID, recipe.recipe().defaultScope());
            assertFalse(catalog.hasScopeSlot(gun));
            assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.SNIPER_LEVEL_1));
            assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
        }
        assertNull(catalog.resolveGun(heavy.packId, compact.packRules));
    }

    @Test
    void mradUsesManualMagazineWithoutFactoryScopeOrExtendedParts() throws IOException {
        put("index/attachments/scope_contender", "{\"type\":\"scope\",\"data\":\"tacz:scope_contender_data\"}");
        put("data/attachments/scope_contender_data", "{}");
        put("index/ammo/338", "{\"stack_size\":30}");
        fixture("ai_awp", "338", 171, "2.05", "3.25", "0.9");
        put("index/guns/mrad", "{\"data\":\"tacz:mrad_data\"}");
        put("data/guns/mrad_data", """
                {"ammo":"tacz:338","ammo_amount":10,"bolt":"manual_action","rpm":151,"fire_mode":["semi"],
                 "draw_time":1.04,"bolt_action_time":1.05,"allow_attachment_types":["scope","extended_mag"],
                 "extended_mag_ammo_amount":[10,10,10],
                 "reload":{"type":"magazine","feed":{"empty":4.21,"tactical":3.21},
                                         "cooldown":{"empty":4.79,"tactical":4.17}}}
                """);
        put("tacz_tags/attachments/allow_attachments/mrad", """
                ["#tacz:scope_lowsight"]
                """);
        put("tacz_tags/attachments/scope_lowsight", "[\"tacz:scope_contender\"]");
        var recipe = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"gun","id":"tacz:mrad"},
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":210}]}
                """;
        put("recipes/gun/mrad", recipe);

        var catalog = GunPackCatalog.load(pack, message -> fail(message));
        var mrad = catalog.externalGun(GunType.MRAD_ID);
        var awp = catalog.externalGun(GunType.AI_AWP_ID);
        assertSame(awp.ammoType, mrad.ammoType);
        assertEquals(10, mrad.capacity);
        assertEquals(FireMode.SEMI, mrad.defaultMode());
        assertEquals(new GunType.CycleTiming(21, 21), mrad.cycle);
        assertArrayEquals(new int[]{65, 84, 85, 96},
                new int[]{mrad.tacticalFeed, mrad.tacticalReady, mrad.emptyFeed, mrad.emptyReady});
        assertNull(catalog.externalRecipes().stream().filter(entry -> entry.gun() == mrad)
                .findFirst().orElseThrow().recipe().defaultScope());
        assertFalse(catalog.factoryScope(mrad, GunPackCatalog.CONTENDER_ID));
        assertTrue(catalog.factoryScope(awp, GunPackCatalog.CONTENDER_ID));
        assertTrue(catalog.hasScopeSlot(mrad));
        assertTrue(catalog.allowsScope(mrad, GunPackCatalog.CONTENDER_ID));
        assertFalse(catalog.allowsScope(mrad, GunType.M4A1_OPTIC_ID));
        for (var part : ExtendedMagazine.Part.values()) {
            assertFalse(ExtendedMagazine.acceptsPartFamily(mrad.packId, part));
            assertNull(catalog.extendedMagazine(mrad, part));
        }
        for (var id : new String[]{GunType.AI_AWP_ID, GunType.M700_ID, GunType.HM50B_ID, GunType.M95_ID}) {
            assertTrue(ExtendedMagazine.acceptsPartFamily(id, ExtendedMagazine.Part.SNIPER_LEVEL_3));
        }
        var empty = mrad.craftItem();
        var window = new GlockActionWindow(0, mrad);
        assertFalse(window.canReload(20));
        assertTrue(window.canReload(21));
        window.beginReload(21, empty);
        assertFalse(window.takeFeed(105));
        assertTrue(window.takeFeed(106));
        assertFalse(window.takeFeed(107));
        var loaded = empty.load(10);
        assertTrue(window.tryShot(117, loaded, false));
        var fired = loaded.fire();
        assertTrue(window.startManualCycle(125, fired));
        assertNull(window.takeManualStep(145, fired, () -> fail("cycle must not consult reserve")));
        assertEquals(Kar98Action.Step.BOLT_FEED, window.takeManualStep(146, fired, () -> fail("cycle must not consult reserve")));
        var cycled = fired.cycleManual();
        assertEquals(8, cycled.magazine());
        assertTrue(cycled.chambered());
        assertEquals(empty.id(), cycled.id());
        window.beginReload(147, cycled);
        assertFalse(window.takeFeed(211));
        assertTrue(window.takeFeed(212));
        assertEquals(11, cycled.load(2).total());

        put("recipes/gun/mrad", recipe.replace("\"id\":\"tacz:mrad\"",
                "\"id\":\"tacz:mrad\",\"attachments\":{\"scope\":\"tacz:scope_contender\"}"));
        var changedRecipe = GunPackCatalog.load(pack, ignored -> {});
        assertTrue(changedRecipe.externalRecipes().stream().noneMatch(entry -> entry.id().equals(GunType.MRAD_ID)));
        assertNotNull(changedRecipe.resolveGun(mrad.packId, mrad.packRules));

        put("tacz_tags/attachments/allow_attachments/mrad", "[\"#tacz:adapter/low\"]");
        put("tacz_tags/attachments/adapter/low", "[\"#tacz:scope_lowsight\"]");
        var adapterOnly = GunPackCatalog.load(pack, ignored -> {});
        assertFalse(adapterOnly.allowsScope(adapterOnly.externalGun(GunType.MRAD_ID), GunPackCatalog.CONTENDER_ID));

        put("index/guns/deagle", "{\"data\":\"tacz:deagle_data\"}");
        put("data/guns/deagle_data", """
                {"ammo":"tacz:50ae","ammo_amount":7,"bolt":"closed_bolt","fire_mode":["semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("tacz_tags/attachments/allow_attachments/deagle", "[\"#tacz:adapter/low\"]");
        assertFalse(GunPackCatalog.load(pack, ignored -> {}).allowsScope(GunType.DEAGLE, GunPackCatalog.CONTENDER_ID));
        put("tacz_tags/attachments/allow_attachments/deagle", "[\"#tacz:scope_lowsight\"]");
        var direct = GunPackCatalog.load(pack, ignored -> {});
        assertTrue(direct.allowsScope(GunType.DEAGLE, GunPackCatalog.CONTENDER_ID));
        assertFalse(direct.factoryScope(GunType.DEAGLE, GunPackCatalog.CONTENDER_ID));
    }

    @Test
    void sniperPartsFollowOwnLevelAndDoNotGrantOtherFamilies() throws IOException {
        put("index/ammo/338", "{\"stack_size\":30}");
        put("index/ammo/30_06", "{\"stack_size\":36}");
        fixture("ai_awp", "338", 171, "2.05", "3.25", "0.9");
        fixture("m700", "30_06", 180, "1.75", "3.45", "0.75");
        put("index/ammo/50bmg", "{\"stack_size\":30}");
        fixture("hm50b", "50bmg", 180, "3.17", "5.53", "1.2");
        fixture("m95", "50bmg", 151, "2.8", "5.23", "1.43");
        var capacities = Map.of("ai_awp", new int[]{6, 7, 8}, "m700", new int[]{6, 8, 10},
                "hm50b", new int[]{12, 15, 18}, "m95", new int[]{6, 8, 10});
        for (var id : capacities.keySet()) {
            var raw = pack.resolve("sample/data/tacz/data/guns/" + id + "_data.json");
            String levels = java.util.Arrays.toString(capacities.get(id));
            String definition = Files.readString(raw);
            if ("hm50b".equals(id)) {
                definition = definition.replace("\"ammo_amount\":5", "\"ammo_amount\":10")
                        .replace("2.85", "4.87").replace("2.25", "4.53");
            } else if ("m95".equals(id)) {
                definition = definition.replace("2.85", "4.93").replace("2.25", "4.07");
            }
            Files.writeString(raw, definition.replace("[\"scope\"]", "[\"scope\",\"extended_mag\"]")
                    .replace("\"reload\":", "\"extended_mag_ammo_amount\":" + levels + ",\"reload\":"));
            put("tacz_tags/attachments/allow_attachments/" + id, """
                    ["#tacz:sniper_extended_mag","tacz:extended_mag_1","tacz:light_extended_mag_1"]
                    """);
        }
        put("tacz_tags/attachments/sniper_extended_mag", """
                ["tacz:sniper_extended_mag_1","tacz:sniper_extended_mag_2","tacz:sniper_extended_mag_3"]
                """);
        for (int level = 1; level <= 3; level++) {
            String part = "sniper_extended_mag_" + level;
            put("index/attachments/" + part, "{\"type\":\"extended_mag\",\"data\":\"tacz:" + part + "_data\"}");
            put("data/attachments/" + part + "_data", "{\"extended_mag_level\":" + level + "}");
        }
        var catalog = GunPackCatalog.load(pack, ignored -> {});
        for (var id : capacities.keySet()) {
            var gun = catalog.externalGun("tacz:" + id);
            int[] limits = capacities.get(id);
            for (int tier = 1; tier <= 3; tier++) {
                var part = ExtendedMagazine.Part.fromId("tacz:sniper_extended_mag_" + tier);
                var profile = catalog.extendedMagazine(gun, part);
                assertEquals(limits[tier - 1], profile.capacity());
                assertEquals(new ExtendedMagazine.Timing(gun.tacticalFeed, gun.tacticalReady, gun.emptyFeed, gun.emptyReady),
                        profile.timing());
                var full = gun.craftItem().load(1).exchangeMagazine(profile).load(profile.capacity());
                assertEquals(profile.capacity(), full.magazine());
                assertTrue(full.exchangeMagazine(null).chambered());
                assertEquals(0, full.exchangeMagazine(null).magazine());
            }
            assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.LEVEL_1));
            assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.LIGHT_LEVEL_1));
        }
        assertNull(catalog.extendedMagazine(GunType.M4A1, ExtendedMagazine.Part.SNIPER_LEVEL_1));
    }

    @Test
    void sameTickCycleFeedAndEndConsumesNoReserveAndKeepsMagazineReloadSeparate() {
        var gun = GunType.manualMagazine(GunType.AI_AWP_ID, AmmoType.external("tacz:338", 30), 5, 171, 7,
                new GunType.CycleTiming(18, 18), new ExtendedMagazine.Timing(41, 45, 57, 65));
        var empty = gun.craftItem();
        var window = new GlockActionWindow(0, gun);
        window.beginReload(7, empty);
        assertFalse(window.takeFeed(63));
        assertTrue(window.takeFeed(64));
        assertFalse(window.takeFeed(65));
        var loaded = empty.load(5);
        assertEquals(4, loaded.magazine());
        assertTrue(loaded.chambered());
        assertTrue(window.tryShot(72, loaded, false));
        var fired = loaded.fire();
        assertFalse(window.tryShot(80, fired, false));
        assertTrue(window.startManualCycle(80, fired));
        assertFalse(window.canReload(97));
        assertNull(window.takeManualStep(97, fired, () -> fail("cycle must not consult reserve")));
        assertEquals(Kar98Action.Step.BOLT_FEED,
                window.takeManualStep(98, fired, () -> fail("cycle must not consult reserve")));
        var cycled = fired.cycleManual();
        assertEquals(fired.total(), cycled.total());
        assertEquals(fired.id(), cycled.id());
        assertTrue(window.ready(98));
        assertNull(window.takeManualStep(99, cycled, () -> fail("feed only once")));

        window.beginReload(100, cycled);
        window.cancelReload();
        assertFalse(window.takeFeed(141));
        window.beginReload(150, fired);
        assertTrue(window.takeFeed(191));
        assertFalse(fired.load(1).chambered());
        assertTrue(new GlockActionWindow(0, gun).startManualCycle(7, fired.load(1)));
        var state = new PackGunState(gun.packId, new GlockProtocol.Snapshot(UUID.randomUUID(), 1, 24, 5, 0,
                false, false, false, GlockProtocol.Effect.NONE));
        assertEquals(state, PackGunState.decode(state.encode()));
    }

    private void fixture(String gun, String ammo, int rpm, String tactical, String end, String bolt) throws IOException {
        put("index/guns/" + gun, "{\"data\":\"tacz:" + gun + "_data\"}");
        put("data/guns/" + gun + "_data", """
                {"ammo":"tacz:%s","ammo_amount":5,"bolt":"manual_action","rpm":%d,"fire_mode":["semi"],
                 "draw_time":0.35,"bolt_action_time":%s,"allow_attachment_types":["scope"],
                 "reload":{"type":"magazine","feed":{"empty":2.85,"tactical":%s},"cooldown":{"empty":%s,"tactical":2.25}}}
                """.formatted(ammo, rpm, bolt, tactical, end));
        put("tacz_tags/attachments/allow_attachments/" + gun, "[\"tacz:scope_contender\"]");
        put("recipes/gun/" + gun, """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"gun","id":"tacz:%s",
                 "attachments":{"scope":"tacz:scope_contender"}},
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":1}]}
                """.formatted(gun));
    }

    private void put(String name, String content) throws IOException {
        Path file = pack.resolve("sample/data/tacz/" + name + ".json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }
}
