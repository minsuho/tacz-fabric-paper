package io.github.minsuho.taczport.gun;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;
import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.PackGunState;
import io.github.minsuho.taczport.protocol.CraftClick;
import io.github.minsuho.taczport.gun.WorkbenchCrafting.Material;
import io.github.minsuho.taczport.gun.WorkbenchCrafting.Stack;

class GunPackCatalogTest {
    private static final String RECIPE = """
            {"type":"tacz:gun_smith_table_crafting",
             "materials":[{"item":{"tag":"forge:ingots/copper"},"count":2}],
             "result":{"type":"ammo","id":"tacz:9mm","count":11}}
            """;

    @TempDir Path packs;

    @Test
    void pistolSightsHaveDistinctResultsAndOnlyDirectHosts() throws IOException {
        var accepted = List.of("cz75", "hk_mk23", "m9a4", "p320", "tec_9", "timeless50");
        var builtIn = List.of(GunType.GLOCK_17, GunType.B93R);
        var otherHosts = List.of("glock_17", "b93r", "other", "m4a1");
        var parts = List.of(WorkbenchCrafting.SIGHT_RMR, WorkbenchCrafting.SIGHT_SRO,
                WorkbenchCrafting.SIGHT_ACRO_PISTOL, WorkbenchCrafting.SIGHT_DELTAPOINT_PISTOL,
                WorkbenchCrafting.SIGHT_FASTFIRE_PISTOL, WorkbenchCrafting.SIGHT_PK06_PISTOL,
                WorkbenchCrafting.SIGHT_INFITAC_FMP13);
        assertEquals(List.of("tacz:sight_rmr_dot", "tacz:sight_sro_dot", "tacz:sight_acro_pistol",
                "tacz:sight_deltapoint_pistol", "tacz:sight_fastfire_pistol", "tacz:sight_pk06_pistol",
                "tacz:sight_infitac_fmp13"), parts.stream().map(WorkbenchCrafting::packScopeId).toList());
        for (String host : java.util.stream.Stream.concat(accepted.stream(), otherHosts.stream()).toList()) {
            String id = "tacz:" + host;
            put("sample", "data/tacz/index/guns/" + host + ".json", "{\"data\":\"" + id + "\"}");
            String caps = switch (host) {
                case "cz75" -> "\"ammo_amount\":16,\"bolt\":\"closed_bolt\",\"fire_mode\":[\"auto\"]";
                case "tec_9" -> "\"ammo_amount\":20,\"bolt\":\"open_bolt\",\"fire_mode\":[\"auto\"]";
                case "hk_mk23" -> "\"ammo_amount\":12,\"bolt\":\"closed_bolt\",\"fire_mode\":[\"semi\",\"burst\"]";
                default -> "\"ammo_amount\":12,\"bolt\":\"closed_bolt\",\"fire_mode\":[\"semi\"]";
            };
            String timing = switch (host) {
                case "tec_9" -> """
                    "reload":{"type":"magazine"},"script":"tacz:xmag_reload_logic","script_param":{
                        "reload_feed":1.3,"reload_cooldown":1.93,"empty_feed":1.95,"empty_cooldown":2.63,
                        "reload_xmag_1_feed":1.5,"reload_xmag_1_cooldown":2.2,"empty_xmag_1_feed":2.15,"empty_xmag_1_cooldown":2.77,
                        "reload_xmag_2_feed":1.63,"reload_xmag_2_cooldown":2.4,"empty_xmag_2_feed":2.38,"empty_xmag_2_cooldown":3.07,
                        "reload_xmag_3_feed":1.87,"reload_xmag_3_cooldown":2.63,"empty_xmag_3_feed":2.65,"empty_xmag_3_cooldown":3.3}
                    """;
                case "hk_mk23" -> """
                    "reload":{"type":"magazine"},"script":"tacz:hk_mk23_logic","script_param":{
                        "empty_pump_feed":1.8,"empty_pump_cooldown":2.2,"empty_feed":1.53,"empty_cooldown":2.07,
                        "tactical_feed":1.1,"tactical_cooldown":1.77},
                    "burst_data":{"continuous_shoot":false,"count":1,"bpm":1200,"min_interval":0.2}
                    """;
                default -> """
                    "reload":{"type":"magazine","feed":{"empty":1.75,"tactical":1},
                        "cooldown":{"empty":2.15,"tactical":1.45}}
                    """;
            };
            String ammo = host.equals("hk_mk23") ? "45acp" : "9mm";
            put("sample", "data/tacz/index/ammo/" + ammo + ".json", "{\"stack_size\":60}");
            put("sample", "data/tacz/data/guns/" + host + ".json",
                    "{\"ammo\":\"tacz:" + ammo + "\",\"rpm\":50,\"draw_time\":0.46,"
                            + "\"allow_attachment_types\":[\"scope\"]," + caps + "," + timing + "}");
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + host + ".json",
                    "[\"#tacz:pistol_sight\"]");
        }
        String tag = "data/tacz/tacz_tags/attachments/pistol_sight.json";
        put("sample", tag, "[\"tacz:sight_rmr_dot\",\"tacz:sight_sro_dot\","
                + "\"tacz:sight_acro_pistol\",\"tacz:sight_deltapoint_pistol\","
                + "\"tacz:sight_fastfire_pistol\",\"tacz:sight_pk06_pistol\",\"tacz:sight_infitac_fmp13\"]");
        for (var part : parts) {
            String name = part.packScopeId().substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"scope\",\"data\":\"" + part.packScopeId() + "\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json", "{}");
            String ingredients = part == WorkbenchCrafting.SIGHT_INFITAC_FMP13 ? """
                    [{"item":{"tag":"forge:ingots/iron"},"count":6},
                     {"item":{"tag":"forge:gems/amethyst"},"count":2},
                     {"item":{"tag":"forge:dusts/redstone"},"count":8},
                     {"item":{"tag":"forge:dusts/glowstone"},"count":6},
                     {"item":{"item":"minecraft:shroomlight"},"count":4}]
                    """ : """
                    [{"item":{"tag":"forge:ingots/iron"},"count":4},
                     {"item":{"tag":"forge:dusts/redstone"},"count":1}]
                    """;
            put("sample", "data/tacz/recipes/attachments/" + name + ".json", """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"%s"},
                 "materials":%s}
                """.formatted(part.packScopeId(), ingredients));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        for (var part : parts) {
            assertTrue(catalog.hasPackRecipe(part));
            assertSame(part, WorkbenchCrafting.forPackResult("attachment", part.packScopeId()));
            for (String host : accepted) {
                var gun = catalog.externalGun("tacz:" + host);
                assertNotNull(gun, host);
                assertTrue(catalog.allowsScope(gun, part.packScopeId()), host);
            }
            assertFalse(catalog.allowsScope(catalog.externalGun("tacz:other"), part.packScopeId()));
            for (var gun : builtIn) {
                assertNull(catalog.externalGun(gun.packId));
                assertTrue(catalog.hasScopeSlot(gun));
                assertTrue(catalog.allowsScope(gun, part.packScopeId()));
                assertFalse(catalog.allowsScope(gun, GunType.M4A1_OPTIC_ID));
            }
            assertFalse(catalog.allowsScope(GunType.M4A1, part.packScopeId()));
        }
        var menu = new WorkbenchSelection(WorkbenchCrafting.EXP3, gun -> true, catalog, true);
        while (menu.recipe() != parts.getFirst()) {
            menu.accept(UUID.fromString(menu.markers().get(1).substring(CraftClick.MARKER.length())));
        }
        UUID oldToken = null;
        for (var part : parts) {
            assertSame(part, menu.product().builtIn());
            var expected = part == WorkbenchCrafting.SIGHT_INFITAC_FMP13
                    ? List.of(new WorkbenchCrafting.Requirement(Material.IRON, 6),
                            new WorkbenchCrafting.Requirement(Material.AMETHYST, 2),
                            new WorkbenchCrafting.Requirement(Material.REDSTONE, 8),
                            new WorkbenchCrafting.Requirement(Material.GLOWSTONE_DUST, 6),
                            new WorkbenchCrafting.Requirement(Material.SHROOMLIGHT, 4))
                    : catalog.recipe(parts.getFirst()).materials();
            assertEquals(expected, menu.product().recipe().materials());
            assertEquals(WorkbenchSelection.ATTACHMENT_PREVIEW_MARKER + part.packScopeId(), menu.markers().get(2));
            if (oldToken != null) {
                assertEquals(WorkbenchSelection.Action.IGNORE, menu.accept(oldToken));
            }
            oldToken = UUID.fromString(menu.markers().getFirst().substring(CraftClick.MARKER.length()));
            menu.accept(UUID.fromString(menu.markers().get(1).substring(CraftClick.MARKER.length())));
        }

        put("sample", tag, "[\"tacz:sight_rmr_dot\",\"#tacz:adapter/rail_mid\"]");
        put("sample", "data/tacz/tacz_tags/attachments/adapter/rail_mid.json", "[\"tacz:sight_sro_dot\"]");
        var adapter = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(adapter.hasPackRecipe(parts.getFirst()));
        assertFalse(adapter.hasPackRecipe(parts.getLast()));
        assertFalse(adapter.allowsScope(adapter.externalGun("tacz:m9a4"), parts.getLast().packScopeId()));
        for (var gun : builtIn) {
            assertTrue(adapter.allowsScope(gun, parts.getFirst().packScopeId()));
            assertFalse(adapter.allowsScope(gun, parts.getLast().packScopeId()));
        }

        put("sample", tag, "[\"tacz:sight_rmr_dot\",\"tacz:sight_sro_dot\","
                + "\"tacz:sight_acro_pistol\",\"tacz:sight_deltapoint_pistol\","
                + "\"tacz:sight_fastfire_pistol\",\"tacz:sight_pk06_pistol\",\"tacz:sight_infitac_fmp13\"]");
        String pk06Data = "data/tacz/data/attachments/sight_pk06_pistol.json";
        Files.delete(packs.resolve("sample").resolve(pk06Data));
        var missingPk06 = GunPackCatalog.load(packs, message -> fail(message));
        var pk06 = WorkbenchCrafting.SIGHT_PK06_PISTOL;
        assertFalse(missingPk06.hasPackRecipe(pk06));
        for (var gun : builtIn) {
            assertFalse(missingPk06.allowsScope(gun, pk06.packScopeId()));
            assertTrue(missingPk06.allowsScope(gun, WorkbenchCrafting.SIGHT_INFITAC_FMP13.packScopeId()));
        }
        for (String host : accepted) {
            var gun = missingPk06.externalGun("tacz:" + host);
            assertFalse(missingPk06.allowsScope(gun, pk06.packScopeId()));
            assertTrue(missingPk06.allowsScope(gun, WorkbenchCrafting.SIGHT_FASTFIRE_PISTOL.packScopeId()));
        }
        put("sample", pk06Data, "{}");

        Files.delete(packs.resolve("sample/data/tacz/index/attachments/sight_infitac_fmp13.json"));
        Files.delete(packs.resolve("sample/data/tacz/index/guns/b93r.json"));
        var missing = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(missing.allowsScope(GunType.GLOCK_17, parts.getFirst().packScopeId()));
        assertFalse(missing.allowsScope(GunType.GLOCK_17, parts.getLast().packScopeId()));
        assertFalse(missing.hasPackRecipe(WorkbenchCrafting.SIGHT_INFITAC_FMP13));
        assertTrue(missing.hasPackRecipe(WorkbenchCrafting.SIGHT_PK06_PISTOL));
        assertFalse(missing.hasScopeSlot(GunType.B93R));
    }


    @Test
    void scoutUsesItsReferencedDataAndKeepsItsRecipeDistinctFromMk4ert() throws IOException {
        String hostTag = "data/tacz/tacz_tags/attachments/allow_attachments/m107.json";
        put("sample", "data/tacz/index/ammo/50bmg.json", "{\"stack_size\":30}");
        put("sample", "data/tacz/index/guns/m107.json", "{\"data\":\"tacz:m107_data\"}");
        put("sample", "data/tacz/data/guns/m107_data.json", """
                {"ammo":"tacz:50bmg","ammo_amount":10,"bolt":"closed_bolt","fire_mode":["semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("sample", "data/tacz/index/attachments/sight_exp3.json", "{\"type\":\"scope\"}");
        var scout = WorkbenchCrafting.SCOUT;
        var mk4ert = WorkbenchCrafting.MK4ERT;
        for (var part : List.of(scout, mk4ert)) {
            String id = part.packScopeId();
            String name = id.substring("tacz:".length());
            String data = part == scout ? "scope_scout_data" : "scope_mk4ert_data";
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"scope\",\"data\":\"tacz:" + data + "\"}");
            put("sample", "data/tacz/data/attachments/" + data + ".json", "{}");
            put("sample", "data/tacz/recipes/attachments/" + name + ".json", """
                    {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"%s"},
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d},
                                  {"item":{"tag":"forge:gems/amethyst"},"count":8},
                                  {"item":{"tag":"forge:dusts/glowstone"},"count":8},
                                  {"item":{"tag":"forge:dusts/redstone"},"count":8}]}
                    """.formatted(id, part == scout ? 18 : 16));
        }
        put("sample", hostTag, "[\"#tacz:adapter/scope\" , \"tacz:scope_mk4ert\",\"tacz:sight_exp3\"]");
        put("sample", "data/tacz/tacz_tags/attachments/adapter/scope.json", "[\"tacz:scope_standard_8x\"]");
        var adapter = GunPackCatalog.load(packs, message -> fail(message));
        assertFalse(adapter.hasPackRecipe(scout));
        assertFalse(adapter.allowsScope(adapter.externalGun(GunPackCatalog.M107_ID), scout.packScopeId()));

        put("sample", hostTag, "[\"tacz:scope_standard_8x\",\"tacz:scope_mk4ert\"]");
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var m107 = catalog.externalGun(GunPackCatalog.M107_ID);
        assertTrue(catalog.allowsScope(m107, scout.packScopeId()));
        assertTrue(catalog.allowsScope(m107, mk4ert.packScopeId()));
        assertFalse(catalog.allowsScope(GunType.M4A1, scout.packScopeId()));
        assertSame(scout, WorkbenchCrafting.forPackResult("attachment", scout.packScopeId()));
        assertEquals(new WorkbenchCrafting.Requirement(Material.IRON, 18), catalog.recipe(scout).materials().getFirst());
        assertEquals(new WorkbenchCrafting.Requirement(Material.IRON, 16), catalog.recipe(mk4ert).materials().getFirst());

        Files.delete(packs.resolve("sample/data/tacz/data/attachments/scope_scout_data.json"));
        put("sample", "data/tacz/data/attachments/scope_standard_8x_data.json", "{}");
        var missing = GunPackCatalog.load(packs, message -> fail(message));
        assertFalse(missing.hasPackRecipe(scout));
        assertTrue(missing.hasPackRecipe(mk4ert));
    }

    @Test
    void t1RequiresItsOwnDirectTagAndRecipe() throws IOException {
        put("sample", "data/tacz/index/ammo/9mm.json", "{\"stack_size\":60}");
        for (GunType gun : List.of(GunType.DEAGLE, GunType.GLOCK_17, GunType.M4A1)) {
            String path = gun.packId.substring("tacz:".length());
            put("sample", "data/tacz/index/guns/" + path + ".json", "{\"data\":\"" + gun.packId + "\"}");
            put("sample", "data/tacz/data/guns/" + path + ".json", """
                    {"ammo":"tacz:9mm","rpm":120,"draw_time":0.46,"ammo_amount":17,
                     "bolt":"closed_bolt","fire_mode":["semi"],"allow_attachment_types":["scope"],
                     "reload":{"type":"magazine","feed":{"empty":1.75,"tactical":1},
                                                   "cooldown":{"empty":2.15,"tactical":1.45}}}
                    """);
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + path + ".json",
                    "[\"#tacz:deagle_sight\",\"tacz:sight_t2\"]");
        }
        put("sample", "data/tacz/tacz_tags/attachments/deagle_sight.json", "[\"tacz:sight_t1\"]");
        var t1 = WorkbenchCrafting.SIGHT_T1;
        var t2 = WorkbenchCrafting.SIGHT_T2;
        for (var part : List.of(t1, t2)) {
            String id = part.packScopeId();
            String path = id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + path + ".json",
                    "{\"type\":\"scope\",\"data\":\"" + id + "\"}");
            put("sample", "data/tacz/data/attachments/" + path + ".json", "{}");
            put("sample", "data/tacz/recipes/attachments/" + path + ".json", """
                    {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"%s"},
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d},
                                  {"item":{"tag":"forge:dusts/redstone"},"count":1},
                                  {"item":{"tag":"forge:glass"},"count":1}]}
                    """.formatted(id, part == t1 ? 4 : 6));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(catalog.allowsScope(GunType.DEAGLE, t1.packScopeId()));
        assertTrue(catalog.allowsScope(GunType.DEAGLE, t2.packScopeId()));
        assertFalse(catalog.allowsScope(GunType.GLOCK_17, t2.packScopeId()));
        assertFalse(catalog.allowsScope(GunType.GLOCK_17, t1.packScopeId()));
        assertFalse(catalog.allowsScope(GunType.M4A1, t1.packScopeId()));
        assertTrue(catalog.allowsScope(GunType.M4A1, t2.packScopeId()));
        assertSame(t1, WorkbenchCrafting.forPackResult("attachment", t1.packScopeId()));
        assertSame(t2, WorkbenchCrafting.forPackResult("attachment", t2.packScopeId()));
        assertEquals(List.of(new WorkbenchCrafting.Requirement(Material.IRON, 4),
                new WorkbenchCrafting.Requirement(Material.REDSTONE, 1),
                new WorkbenchCrafting.Requirement(Material.GLASS, 1)), catalog.recipe(t1).materials());

        Files.delete(packs.resolve("sample/data/tacz/data/attachments/sight_t1.json"));
        var missing = GunPackCatalog.load(packs, message -> fail(message));
        assertFalse(missing.allowsScope(GunType.DEAGLE, t1.packScopeId()));
        assertFalse(missing.hasPackRecipe(t1));
        assertTrue(missing.allowsScope(GunType.M4A1, t2.packScopeId()));
        assertTrue(missing.hasPackRecipe(t2));
    }

    @Test
    void raisedPistolOpticsCannotBeCraftedOrAttachedAsStandaloneItems() throws IOException {
        put("sample", "data/tacz/index/guns/glock_17.json", "{\"data\":\"tacz:glock_17\"}");
        put("sample", "data/tacz/index/ammo/9mm.json", "{\"stack_size\":60}");
        put("sample", "data/tacz/data/guns/glock_17.json", """
                {"ammo":"tacz:9mm","rpm":50,"draw_time":0.46,"ammo_amount":17,"bolt":"closed_bolt","fire_mode":["semi"],
                 "allow_attachment_types":["scope"],"reload":{"type":"magazine","feed":{"empty":1.75,"tactical":1},
                                                                "cooldown":{"empty":2.15,"tactical":1.45}}}
                """);
        var rifleIds = List.of("tacz:sight_acro_rifle", "tacz:sight_deltapoint_rifle",
                "tacz:sight_fastfire_rifle", "tacz:sight_pk06_rifle");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/glock_17.json",
                "[\"tacz:sight_acro_rifle\",\"tacz:sight_deltapoint_rifle\","
                        + "\"tacz:sight_fastfire_rifle\",\"tacz:sight_pk06_rifle\"]");
        for (String id : rifleIds) {
            String path = id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + path + ".json",
                    "{\"type\":\"scope\",\"data\":\"" + id + "\"}");
            put("sample", "data/tacz/data/attachments/" + path + ".json", "{}");
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        for (String id : rifleIds) {
            assertNull(WorkbenchCrafting.forPackResult("attachment", id));
            assertFalse(catalog.knowsScope(id));
            assertFalse(catalog.allowsScope(GunType.GLOCK_17, id));
        }
    }

    @Test
    void hcarAndSprUseTheirOwnBaseReloadAndRepeatTheirOfficialBurstSizes() throws IOException {
        put("sample", "data/tacz/index/ammo/30_06.json", "{\"stack_size\":36}");
        for (var part : List.of(ExtendedMagazine.Part.LEVEL_1, ExtendedMagazine.Part.LEVEL_2,
                ExtendedMagazine.Part.LEVEL_3)) {
            String id = part.id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + id + ".json",
                    "{\"type\":\"extended_mag\",\"data\":\"" + part.id + "\"}");
            put("sample", "data/tacz/data/attachments/" + id + ".json",
                    "{\"extended_mag_level\":" + part.level + "}");
        }
        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json",
                "[\"tacz:extended_mag_1\",\"tacz:extended_mag_2\",\"tacz:extended_mag_3\"]");
        for (String name : List.of("hcar", "spr15hb")) {
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + name + ".json",
                    "[\"#tacz:extended_mag\"]");
            boolean hcar = name.equals("hcar");
            put("sample", "data/tacz/index/guns/" + name + ".json", "{\"data\":\"tacz:" + name + "\"}");
            put("sample", "data/tacz/data/guns/" + name + ".json", """
                    {"ammo":"%s","ammo_amount":%d,"bolt":"closed_bolt","rpm":%d,"draw_time":0.57,
                     "fire_mode":["%s","burst"],"allow_attachment_types":["scope","extended_mag"],
                     "extended_mag_ammo_amount":%s,
                     "burst_data":{"count":%d,"bpm":%d,"min_interval":%s,"continuous_shoot":true},
                     "fire_mode_adjust":{"semi":{"rpm":-400}},
                     "reload":{"type":"magazine"},"script":"tacz:xmag_reload_logic","script_param":{
                         "reload_feed":%s,"reload_cooldown":%s,"empty_feed":%s,"empty_cooldown":%s,
                         "reload_xmag_1_feed":%s,"reload_xmag_1_cooldown":%s,"empty_xmag_1_feed":%s,"empty_xmag_1_cooldown":%s,
                         "reload_xmag_2_feed":%s,"reload_xmag_2_cooldown":%s,"empty_xmag_2_feed":%s,"empty_xmag_2_cooldown":%s,
                         "reload_xmag_3_feed":%s,"reload_xmag_3_cooldown":%s,"empty_xmag_3_feed":%s,"empty_xmag_3_cooldown":%s}}
                    """.formatted(hcar ? "tacz:30_06" : "tacz:556x45", hcar ? 20 : 15, hcar ? 350 : 700,
                    hcar ? "auto" : "semi", hcar ? "[30,40,50]" : "[20,25,30]", hcar ? 1 : 2, hcar ? 480 : 850, hcar ? "0.125" : "0.50",
                    hcar ? "2.07" : "1.17", hcar ? "2.92" : "1.71", hcar ? "2.93" : "2.00",
                    hcar ? "3.57" : "2.46",
                    hcar ? "2.17" : "1.33", hcar ? "3.05" : "2.00", hcar ? "3.07" : "2.13", hcar ? "3.72" : "2.58",
                    hcar ? "2.37" : "1.58", hcar ? "3.25" : "2.29", hcar ? "3.18" : "2.17", hcar ? "3.87" : "2.63",
                    hcar ? "2.78" : "2.00", hcar ? "3.60" : "2.75", hcar ? "3.47" : "2.30", hcar ? "3.15" : "3.31"));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var hcar = catalog.externalGun(GunType.HCAR_ID);
        var spr = catalog.externalGun(GunType.SPR15HB_ID);
        assertEquals(List.of(FireMode.AUTO, FireMode.BURST), hcar.modes);
        assertEquals(List.of(FireMode.SEMI, FireMode.BURST), spr.modes);
        assertEquals(List.of(59, 72, 42, 59), List.of(hcar.emptyFeed, hcar.emptyReady, hcar.tacticalFeed, hcar.tacticalReady));
        assertEquals(List.of(40, 50, 24, 35), List.of(spr.emptyFeed, spr.emptyReady, spr.tacticalFeed, spr.tacticalReady));
        assertEquals(350, hcar.repeatRpm);
        assertEquals(4, spr.shotTicks(FireMode.SEMI));
        assertEquals(new GunType.BurstProfile(1, 480, 3, true), hcar.burst);
        assertEquals(new GunType.BurstProfile(2, 850, 10, true), spr.burst);
        assertThrows(IllegalArgumentException.class, () -> new GunType.BurstProfile(1, 480, 3, false));

        var hcarBurst = hcar.newItem().selectFireMode();
        var window = new GlockActionWindow(0, hcar);
        assertTrue(window.tryShot(20, hcarBurst, false));
        assertFalse(window.takeBurstShot(21, hcarBurst.fire()));
        assertFalse(window.tryShot(22, hcarBurst.fire(), true));
        assertTrue(window.tryShot(23, hcarBurst.fire(), true));
        assertFalse(window.takeBurstShot(26, hcarBurst.fire().fire()));

        var sprBurst = spr.newItem().selectFireMode();
        window = new GlockActionWindow(0, spr);
        assertTrue(window.tryShot(20, sprBurst, false));
        assertFalse(window.takeBurstShot(21, sprBurst.fire()));
        assertTrue(window.takeBurstShot(22, sprBurst.fire()));
        assertFalse(window.tryShot(29, sprBurst.fire().fire(), true));
        assertTrue(window.tryShot(30, sprBurst.fire().fire(), true));
        for (var gun : List.of(hcar, spr)) {
            assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
            assertTrue(catalog.hasMagazineSlot(gun));
            assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.LIGHT_LEVEL_1));
            assertFalse(catalog.hasScopeSlot(gun));
        }

        var third = ExtendedMagazine.Part.LEVEL_3;
        assertEquals(new ExtendedMagazine.Timing(44, 61, 62, 75),
                catalog.extendedMagazine(hcar, ExtendedMagazine.Part.LEVEL_1).timing());
        assertEquals(new ExtendedMagazine.Timing(48, 65, 64, 78),
                catalog.extendedMagazine(hcar, ExtendedMagazine.Part.LEVEL_2).timing());
        var hcarThird = catalog.extendedMagazine(hcar, third);
        assertEquals(50, hcarThird.capacity());
        assertEquals(new ExtendedMagazine.Timing(56, 72, 70, 70), hcarThird.timing());
        assertEquals(new ExtendedMagazine.Timing(27, 40, 43, 52),
                catalog.extendedMagazine(spr, ExtendedMagazine.Part.LEVEL_1).timing());
        assertEquals(new ExtendedMagazine.Timing(32, 46, 44, 53),
                catalog.extendedMagazine(spr, ExtendedMagazine.Part.LEVEL_2).timing());
        var sprThird = catalog.extendedMagazine(spr, third);
        assertEquals(30, sprThird.capacity());
        assertEquals(new ExtendedMagazine.Timing(40, 55, 46, 67), sprThird.timing());

        var emptyHcar = hcar.craftItem().exchangeMagazine(hcarThird);
        window = new GlockActionWindow(0, hcar);
        window.beginReload(20, emptyHcar);
        assertTrue(window.reloading(89));
        assertFalse(window.takeFeed(89));
        assertTrue(window.takeFeed(90));
        assertFalse(window.reloading(90));
        assertFalse(window.takeFeed(91));
        var loaded = emptyHcar.load(50);
        assertEquals(49, loaded.magazine());
        assertTrue(loaded.chambered());
    }

    @Test
    void cz75UsesFixedAutoAndQr24ReadsOnlyTheActiveBurstProfile() throws IOException {
        put("sample", "data/tacz/index/ammo/545x39.json", "{\"stack_size\":60}");
        put("sample", "data/tacz/index/guns/cz75.json", "{\"data\":\"tacz:cz75\"}");
        put("sample", "data/tacz/index/guns/qr_24.json", "{\"data\":\"tacz:qr_24\"}");
        put("sample", "data/tacz/data/guns/cz75.json", """
                {"ammo":"tacz:9mm","ammo_amount":16,"bolt":"closed_bolt","fire_mode":["auto"],
                 "allow_attachment_types":["extended_mag"],"extended_mag_ammo_amount":[19,23,27],
                 "rpm":900,"draw_time":0.3,"reload":{"type":"magazine",
                 "feed":{"empty":1.75,"tactical":1},"cooldown":{"empty":2.15,"tactical":1.45}}}
                """);
        put("sample", "data/tacz/data/guns/qr_24.json", """
                {"ammo":"tacz:545x39","ammo_amount":32,"bolt":"closed_bolt",
                 "allow_attachment_types":["extended_mag"],"extended_mag_ammo_amount":[40,52,72],
                 "fire_mode":["auto","burst","semi"],"rpm":880,"draw_time":0.6,
                 "reload":{"type":"magazine","feed":{"empty":1.97,"tactical":1.25},
                           "cooldown":{"empty":2.75,"tactical":2.2}},
                 "burst_data":{"continuous_shoot":true,"count":4,"bpm":1000,"min_interval":0.55},
                 // The source pack annotates this alternative without activating it.
                 /*
                 "burst_data":{"continuous_shoot":false,"count":3,"bpm":900,"min_interval":0.3},
                 */
                 "fire_mode_adjust":{}}
                """);

        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var cz = catalog.externalGun(GunType.CZ75_ID);
        assertNotNull(cz);
        assertEquals(List.of(FireMode.AUTO), cz.modes);
        assertSame(AmmoType.NINE_MM, cz.ammoType);
        assertTrue(cz.publishesFireMode());
        assertFalse(cz.hasFireSelector());
        assertTrue(cz.packRules.startsWith("2/auto/"));
        assertEquals(List.of(35, 43, 20, 29), List.of(cz.emptyFeed, cz.emptyReady, cz.tacticalFeed, cz.tacticalReady));
        var loaded = cz.craftItem().load(16);
        assertSame(loaded, loaded.selectFireMode());
        var window = new GlockActionWindow(0, cz);
        assertTrue(window.tryShot(10, loaded, false));
        assertFalse(window.tryShot(11, loaded.fire(), true));
        assertTrue(window.tryShot(12, loaded.fire(), true));

        var qr = catalog.externalGun(GunType.QR_24_ID);
        assertNotNull(qr);
        assertEquals(List.of(FireMode.AUTO, FireMode.BURST, FireMode.SEMI), qr.modes);
        assertEquals(new GunType.BurstProfile(4, 1000, 11, true), qr.burst);
        assertSame(qr, catalog.resolveGun(qr.packId, qr.packRules));
        var burst = qr.craftItem().load(32).selectFireMode();
        var burstWindow = new GlockActionWindow(0, qr);
        assertTrue(burstWindow.tryShot(20, burst, false));
        burst = burst.fire();
        for (long tick : List.of(22L, 23L, 24L)) {
            assertTrue(burstWindow.takeBurstShot(tick, burst));
            burst = burst.fire();
        }
        assertFalse(burstWindow.takeBurstShot(25, burst));
        assertFalse(burstWindow.tryShot(30, burst, true));
        assertTrue(burstWindow.tryShot(31, burst, true));
        burstWindow.cancelBurst();
        assertFalse(burstWindow.takeBurstShot(33, burst));

        for (var part : ExtendedMagazine.Part.values()) {
            String name = part.id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"extended_mag\",\"data\":\"" + part.id + "\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json",
                    "{\"extended_mag_level\":" + part.level + "}");
        }
        put("sample", "data/tacz/tacz_tags/attachments/light_extended_mag.json",
                "[\"tacz:light_extended_mag_1\",\"tacz:light_extended_mag_2\",\"tacz:light_extended_mag_3\"]");
        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json",
                "[\"tacz:extended_mag_1\",\"tacz:extended_mag_2\",\"tacz:extended_mag_3\"]");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/cz75.json",
                "[\"#tacz:light_extended_mag\"]");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/qr_24.json",
                "[\"#tacz:extended_mag\"]");
        var extended = GunPackCatalog.load(packs, message -> fail(message));
        for (var gun : List.of(cz, qr)) {
            var allowed = ExtendedMagazine.partsFor(gun.packId);
            var capacities = gun == cz ? List.of(19, 23, 27) : List.of(40, 52, 72);
            var timing = new ExtendedMagazine.Timing(gun.tacticalFeed, gun.tacticalReady,
                    gun.emptyFeed, gun.emptyReady);
            assertNotNull(extended.resolveGun(gun.packId, gun.packRules));
            for (var part : ExtendedMagazine.Part.values()) {
                var profile = extended.extendedMagazine(gun, part);
                if (allowed.contains(part)) {
                    assertEquals(new ExtendedMagazine(gun.packId, part, capacities.get(part.level - 1), timing), profile);
                } else {
                    assertNull(profile);
                }
            }
        }
    }

    @Test
    void umpAndVectorShareAmmoAndUseOneTwoShotBurstPerPress() throws IOException {
        put("sample", "data/tacz/index/ammo/45acp.json", "{\"stack_size\":60}");
        put("sample", "data/tacz/recipes/ammo/45acp.json", RECIPE.replace("tacz:9mm", "tacz:45acp")
                .replace("\"count\":11", "\"count\":30"));
        for (String name : List.of("ump45", "vector45", "m1911")) {
            boolean vector = name.equals("vector45");
            boolean pistol = name.equals("m1911");
            String scripted = vector ? """
                    "script":"tacz:xmag_reload_logic","script_param":{
                      "reload_feed":1.67,"reload_cooldown":2.53,"empty_feed":2.03,"empty_cooldown":2.76,
                      "reload_xmag_1_feed":1.9,"reload_xmag_1_cooldown":2.7,"empty_xmag_1_feed":2.47,"empty_xmag_1_cooldown":3.2,
                      "reload_xmag_2_feed":2.07,"reload_xmag_2_cooldown":3,"empty_xmag_2_feed":2.63,"empty_xmag_2_cooldown":3.6,
                      "reload_xmag_3_feed":2.07,"reload_xmag_3_cooldown":3,"empty_xmag_3_feed":2.63,"empty_xmag_3_cooldown":3.6},
                    """ : "";
            put("sample", "data/tacz/index/guns/" + name + ".json", "{\"data\":\"tacz:" + name + "\"}");
            put("sample", "data/tacz/data/guns/" + name + ".json", """
                    {%s "ammo":"tacz:45acp","ammo_amount":%d,"bolt":"closed_bolt","fire_mode":[%s],
                     "extended_mag_ammo_amount":[%s],
                     "rpm":%d,"draw_time":0.53,"reload":{"type":"magazine","feed":{"empty":2.37,"tactical":1.57},
                     "cooldown":{"empty":2.87,"tactical":2.17}},"allow_attachment_types":["extended_mag","scope"],
                     "burst_data":{"continuous_shoot":false,"count":2,"bpm":%d,"min_interval":%s}}
                    """.formatted(scripted, pistol ? 7 : vector ? 20 : 25,
                    pistol ? "\"semi\"" : vector ? "\"auto\",\"burst\",\"semi\"" : "\"auto\",\"burst\"",
                    pistol ? "9,12,14" : vector ? "30,40,50" : "32,40,48", vector ? 1200 : 660, vector ? 900 : 700, vector ? "0.3" : "0.35"));
            put("sample", "data/tacz/recipes/gun/" + name + ".json", """
                    {"type":"tacz:gun_smith_table_crafting",
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(pistol ? 16 : vector ? 60 : 62, name));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var ammo = catalog.externalAmmo("tacz:45acp");
        var ump = catalog.externalGun(GunType.UMP45_ID);
        var vector = catalog.externalGun(GunType.VECTOR45_ID);
        assertSame(ammo, catalog.externalGun("tacz:m1911").ammoType);
        assertEquals(List.of(FireMode.AUTO, FireMode.BURST), ump.modes);
        assertEquals(List.of(FireMode.AUTO, FireMode.BURST, FireMode.SEMI), vector.modes);
        assertEquals(List.of(48, 58, 32, 44), List.of(ump.emptyFeed, ump.emptyReady, ump.tacticalFeed, ump.tacticalReady));
        assertEquals(List.of(41, 56, 34, 51), List.of(vector.emptyFeed, vector.emptyReady, vector.tacticalFeed, vector.tacticalReady));
        assertEquals(30, catalog.externalRecipes().stream().filter(product -> product.ammo() == ammo)
                .findFirst().orElseThrow().recipe().resultCount());
        for (var gun : List.of(ump, vector)) {
            assertSame(ammo, gun.ammoType);
            assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
            assertTrue(PackGunState.supportsReloadCancel(gun.packId));
            assertFalse(catalog.hasMagazineSlot(gun));
            assertFalse(catalog.hasScopeSlot(gun));
            assertEquals(2, gun.burst.count());
            assertFalse(gun.burst.continuous());
            var state = gun.craftItem().load(gun.capacity).selectFireMode();
            var window = new GlockActionWindow(0, gun);
            assertTrue(window.tryShot(20, state, false));
            assertFalse(window.takeBurstShot(21, state.fire()));
            assertTrue(window.takeBurstShot(22, state.fire()));
            assertFalse(window.takeBurstShot(23, state.fire().fire()));
            assertFalse(window.tryShot(40, state, true));
            assertTrue(window.tryShot(41, state, false));
        }

        for (var part : ExtendedMagazine.Part.values()) {
            String name = part.id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"data\":\"" + part.id + "\",\"type\":\"extended_mag\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json",
                    "{\"extended_mag_level\":" + part.level + "}");
        }
        put("sample", "data/tacz/tacz_tags/attachments/light_extended_mag.json",
                "[\"tacz:light_extended_mag_1\",\"tacz:light_extended_mag_2\",\"tacz:light_extended_mag_3\"]");
        for (String name : List.of("ump45", "vector45", "m1911")) {
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + name + ".json",
                    "[\"#tacz:light_extended_mag\",\"tacz:extended_mag_1\"]");
        }
        var upgraded = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(upgraded.hasMagazineSlot(upgraded.externalGun("tacz:m1911")));
        var vectorTimings = List.of(
                new ExtendedMagazine.Timing(38, 54, 50, 64),
                new ExtendedMagazine.Timing(42, 60, 53, 72),
                new ExtendedMagazine.Timing(42, 60, 53, 72));
        for (var gun : List.of(ump, vector)) {
            assertSame(upgraded.externalGun(gun.packId), upgraded.resolveGun(gun.packId, gun.packRules));
            assertTrue(upgraded.hasMagazineSlot(gun));
            assertNull(upgraded.extendedMagazine(gun, ExtendedMagazine.Part.LEVEL_1));
            for (var part : ExtendedMagazine.partsFor(gun.packId)) {
                var profile = upgraded.extendedMagazine(gun, part);
                var caps = gun == ump ? List.of(32, 40, 48) : List.of(30, 40, 50);
                assertEquals(caps.get(part.level - 1), profile.capacity());
                assertEquals(gun == ump ? new ExtendedMagazine.Timing(32, 44, 48, 58)
                        : vectorTimings.get(part.level - 1), profile.timing());
                var before = gun.craftItem().load(gun.capacity).selectFireMode();
                var after = before.exchangeMagazine(profile);
                assertEquals(before.id(), after.id());
                assertEquals(before.fireMode(), after.fireMode());
                assertTrue(after.chambered());
                assertEquals(0, after.magazine());
                assertEquals(profile.capacity(), after.load(profile.capacity()).magazine());
            }
        }
    }

    @Test
    void goldenDeagleAndP320UseOfficialReloadsAndOnlyTheirLightMagazines() throws IOException {
        put("sample", "data/tacz/index/ammo/357mag.json", "{\"stack_size\":48}");
        put("sample", "data/tacz/index/ammo/45acp.json", "{\"stack_size\":60}");
        put("sample", "data/tacz/index/guns/deagle_golden.json", "{\"data\":\"tacz:deagle_golden_data\"}");
        put("sample", "data/tacz/index/guns/p320.json", "{\"data\":\"tacz:p320_data\"}");
        put("sample", "data/tacz/data/guns/deagle_golden_data.json", """
                {"ammo":"tacz:357mag","ammo_amount":9,"extended_mag_ammo_amount":[12,15,17],
                 "bolt":"closed_bolt","fire_mode":["semi"],"rpm":350,"allow_attachment_types":["extended_mag"],
                 "reload":{"type":"magazine"},"script":"tacz:xmag_reload_logic",
                 "script_param":{"reload_feed":1.2,"reload_cooldown":1.64,"empty_feed":1.67,"empty_cooldown":2,
                   "reload_xmag_1_feed":1.53,"reload_xmag_1_cooldown":1.93,"empty_xmag_1_feed":1.93,"empty_xmag_1_cooldown":2.33,
                   "reload_xmag_2_feed":1.53,"reload_xmag_2_cooldown":1.93,"empty_xmag_2_feed":1.93,"empty_xmag_2_cooldown":2.33,
                   "reload_xmag_3_feed":1.53,"reload_xmag_3_cooldown":1.93,"empty_xmag_3_feed":1.93,"empty_xmag_3_cooldown":2.33}}
                """);
        put("sample", "data/tacz/data/guns/p320_data.json", """
                {"ammo":"tacz:45acp","ammo_amount":12,"extended_mag_ammo_amount":[14,16,18],
                 "bolt":"closed_bolt","fire_mode":["semi"],"rpm":450,"allow_attachment_types":["extended_mag"],
                 "reload":{"type":"magazine","feed":{"empty":1.96,"tactical":1.16},
                           "cooldown":{"empty":2.48,"tactical":1.98}}}
                """);
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var golden = catalog.resolveGun("tacz:deagle_golden", "1/tacz:357mag/48/9/4");
        var p320 = catalog.resolveGun("tacz:p320", "1/tacz:45acp/60/12/3");
        assertNotNull(golden);
        assertNotNull(p320);
        assertArrayEquals(new int[]{24, 33, 34, 40},
                new int[]{golden.tacticalFeed, golden.tacticalReady, golden.emptyFeed, golden.emptyReady});
        assertArrayEquals(new int[]{24, 40, 40, 50},
                new int[]{p320.tacticalFeed, p320.tacticalReady, p320.emptyFeed, p320.emptyReady});
        assertEquals(List.of(FireMode.SEMI), golden.modes);
        assertEquals(List.of(FireMode.SEMI), p320.modes);
        assertFalse(catalog.hasMagazineSlot(golden));
        assertFalse(catalog.hasMagazineSlot(p320));

        for (var part : ExtendedMagazine.Part.values()) {
            String name = part.id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"extended_mag\",\"data\":\"" + part.id + "\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json",
                    "{\"extended_mag_level\":" + part.level + "}");
        }
        put("sample", "data/tacz/tacz_tags/attachments/light_extended_mag.json",
                "[\"tacz:light_extended_mag_1\",\"tacz:light_extended_mag_2\",\"tacz:light_extended_mag_3\"]");
        for (String name : List.of("deagle_golden", "p320")) {
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + name + ".json",
                    "[\"#tacz:light_extended_mag\",\"tacz:extended_mag_1\",\"tacz:sniper_extended_mag_1\"]");
        }
        var upgraded = GunPackCatalog.load(packs, message -> fail(message));
        for (var oldGun : List.of(golden, p320)) {
            var gun = upgraded.resolveGun(oldGun.packId, oldGun.packRules);
            assertNotNull(gun);
            assertTrue(upgraded.hasMagazineSlot(gun));
            var capacities = oldGun == golden ? List.of(12, 15, 17) : List.of(14, 16, 18);
            var timing = oldGun == golden ? new ExtendedMagazine.Timing(31, 39, 39, 47)
                    : new ExtendedMagazine.Timing(24, 40, 40, 50);
            var oldState = oldGun.craftItem().load(oldGun.capacity);
            for (var part : ExtendedMagazine.Part.values()) {
                var profile = upgraded.extendedMagazine(gun, part);
                if (part.name().startsWith("LIGHT_")) {
                    assertEquals(new ExtendedMagazine(gun.packId, part, capacities.get(part.level - 1), timing), profile);
                    var exchanged = oldState.exchangeMagazine(profile);
                    assertEquals(oldState.id(), exchanged.id());
                    assertEquals(oldState.fireMode(), exchanged.fireMode());
                    assertTrue(exchanged.chambered());
                    assertEquals(0, exchanged.magazine());
                } else {
                    assertNull(profile);
                }
            }
        }
        assertFalse(upgraded.hasMagazineSlot(GunType.DEAGLE));
    }

    @Test
    void externalDefinitionsAndRecipeReachTheExistingInventoryPlanner() throws IOException {
        put("sample", "data/example/index/guns/practice.json", "{\"data\":\"example:practice_data\"}");
        put("sample", "data/example/data/guns/practice_data.json",
                """
                {"ammo":"tacz:9mm", /* Fixed packs permit block comments. */
                 "ammo_amount":17, // preserve TaCZ line comments
                 "bolt":"closed_bolt","fire_mode":["semi"],"label":"// literal content"}
                """);
        put("sample", "data/example/index/ammo/practice.json", "{\"stack_size\":32}");
        put("sample", "data/tacz/index/ammo/9mm.json", "{\"stack_size\":60}");
        put("sample", "data/example/recipes/cartridges.json", RECIPE);
        var warnings = new ArrayList<String>();
        var catalog = GunPackCatalog.load(packs, warnings::add);
        assertTrue(warnings.isEmpty(), warnings.toString());
        assertEquals(new GunPackCatalog.Gun("tacz:9mm", 17, "closed_bolt", List.of(FireMode.SEMI)),
                catalog.guns().get("example:practice"));
        assertEquals(32, catalog.ammoStackSizes().get("example:practice"));
        var recipe = catalog.recipe(WorkbenchCrafting.AMMO_9MM);
        var plan = recipe.plan(List.of(new WorkbenchCrafting.Stack(WorkbenchCrafting.Material.COPPER, 2, false)));
        assertEquals(WorkbenchCrafting.Status.READY, plan.status());
        assertArrayEquals(new int[]{2}, plan.take());
        assertArrayEquals(new int[]{11}, plan.put());
        assertSame(WorkbenchCrafting.GLOCK_17.defaultRecipe(), catalog.recipe(WorkbenchCrafting.GLOCK_17));
    }

    @Test
    void recipesCanTakeOneIngredientAcrossSeveralInventoryStacks() throws IOException {
        put("sample", "data/example/recipes/cartridges.json", RECIPE.replace("\"count\":2", "\"count\":110"));
        var recipe = GunPackCatalog.load(packs, message -> fail(message)).recipe(WorkbenchCrafting.AMMO_9MM);
        var copper = WorkbenchCrafting.Material.COPPER;
        var full = new WorkbenchCrafting.Stack(copper, 64, false);
        var shortOfRequirement = new WorkbenchCrafting.Stack(copper, 45, false);
        var empty = new WorkbenchCrafting.Stack(null, 0, false);
        assertEquals(WorkbenchCrafting.Status.MISSING_MATERIALS, recipe.plan(List.of(full, shortOfRequirement, empty)).status());
        var plan = recipe.plan(List.of(full, new WorkbenchCrafting.Stack(copper, 47, false), empty));
        assertEquals(WorkbenchCrafting.Status.READY, plan.status());
        assertArrayEquals(new int[]{64, 46, 0}, plan.take());
        assertArrayEquals(new int[]{11, 0, 0}, plan.put());
    }

    @Test
    void invalidMissingOrUnknownInputKeepsBuiltInRecipes() throws IOException {
        assertDefaults(GunPackCatalog.load(packs.resolve("absent"), message -> fail(message)));
        put("sample", "data/example/recipes/partial.json", RECIPE + " trailing");
        put("sample", "data/example/recipes/comment.json", "// missing JSON\n");
        put("sample", "data/example/recipes/wrong_shape.json", RECIPE.replace("\"result\":{", "\"result\":[{").replace("11}}", "11}]}"));
        put("sample", "data/example/recipes/unknown.json", RECIPE.replace("tacz:9mm", "example:unknown"));
        put("sample", "data/example/recipes/oversized_batch.json", RECIPE.replace("\"count\":11", "\"count\":2161"));
        put("sample", "data/example/recipes/wrong_ingredient.json", RECIPE.replace("forge:ingots/copper", "example:ore"));
        put("sample", "data/example/index/guns/missing.json", "{\"data\":\"example:missing\"}");
        var warnings = new ArrayList<String>();
        var catalog = GunPackCatalog.load(packs, warnings::add);
        assertDefaults(catalog);
        assertTrue(catalog.guns().isEmpty());
        assertEquals(6, warnings.size(), warnings.toString());
    }

    @Test
    void packAmmoKeepsTheFullRecipeCountAndTheCaliberStackLimit() throws IOException {
        put("sample", "data/example/index/ammo/round.json", "{\"stack_size\":48}");
        put("sample", "data/example/recipes/cartridges.json",
                RECIPE.replace("tacz:9mm", "example:round").replace("\"count\":11", "\"count\":60"));
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var product = catalog.externalRecipes().getFirst();
        assertEquals("example:round", product.id());
        assertEquals(60, product.recipe().resultCount());
        assertEquals(48, product.recipe().previewCount());
        assertEquals("example:round 제작 · 총 60개", product.previewName());
        var plan = product.recipe().plan(List.of(new WorkbenchCrafting.Stack(WorkbenchCrafting.Material.COPPER, 3, false),
                new WorkbenchCrafting.Stack(null, 0, false), new WorkbenchCrafting.Stack(null, 0, false)));
        assertEquals(WorkbenchCrafting.Status.READY, plan.status());
        assertArrayEquals(new int[]{0, 48, 12}, plan.put());
    }

    @Test
    void unscopedGunRecipeCountsTheFifthIngredientInTheResultTooltipAndPlan() throws IOException {
        put("sample", "data/tacz/index/guns/svd.json", "{\"data\":\"tacz:svd_data\"}");
        put("sample", "data/tacz/data/guns/svd_data.json",
                """
                {"ammo":"tacz:762x54","ammo_amount":10,"bolt":"closed_bolt","fire_mode":["semi"]}
                """);
        put("sample", "data/tacz/index/ammo/762x54.json", "{\"stack_size\":60}");
        put("sample", "data/tacz/recipes/gun/svd.json",
                """
                {"type":"tacz:gun_smith_table_crafting","materials":[
                 {"item":{"tag":"forge:ingots/iron"},"count":98},
                 {"item":{"tag":"forge:ingots/gold"},"count":18},
                 {"item":{"tag":"forge:gems/diamond"},"count":3},
                 {"item":{"tag":"forge:rods/blaze"},"count":5},
                 {"item":{"tag":"forge:gems/lapis"},"count":2}],
                 "result":{"type":"gun","id":"tacz:svd"}}
                """);
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var product = catalog.externalRecipes().getFirst();
        assertEquals("tacz:svd", product.id());
        assertEquals("tacz:762x54", product.gun().ammoType.packId);
        var recipe = product.recipe();
        assertNull(recipe.defaultScope());
        assertEquals(List.of(new WorkbenchCrafting.Requirement(Material.LAPIS, 2)), recipe.extraMaterials());
        var storage = new ArrayList<>(List.of(new Stack(Material.IRON, 64, false), new Stack(Material.IRON, 35, false),
                new Stack(Material.GOLD, 18, false), new Stack(Material.DIAMOND, 3, false),
                new Stack(Material.BLAZE_ROD, 5, false)));
        assertEquals(WorkbenchCrafting.Status.MISSING_MATERIALS, recipe.plan(storage).status());
        storage.add(new Stack(Material.LAPIS, 2, false));
        var plan = recipe.plan(storage);
        assertEquals(WorkbenchCrafting.Status.READY, plan.status());
        assertArrayEquals(new int[]{64, 34, 18, 3, 5, 2}, plan.take());
        assertArrayEquals(new int[]{1, 0, 0, 0, 0, 0}, plan.put());
    }

    @Test
    void augUsesThePackSelectorWithoutEnablingOtherAutomaticIds() throws IOException {
        var definition = """
                {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                 "rpm":750,"draw_time":0.43,"reload":{"type":"magazine","feed":{"empty":2.63,"tactical":1.42},
                 "cooldown":{"empty":3,"tactical":2.25}}}
                """;
        for (String id : List.of("aug", "mk14")) {
            put("sample", "data/tacz/index/guns/" + id + ".json", "{\"data\":\"tacz:" + id + "\"}");
            put("sample", "data/tacz/data/guns/" + id + ".json", definition);
            put("sample", "data/tacz/recipes/gun/" + id + ".json", """
                    {"type":"tacz:gun_smith_table_crafting","materials":[
                     {"item":{"tag":"forge:ingots/iron"},"count":39},
                     {"item":{"tag":"forge:gems/lapis"},"count":8},
                     {"item":{"tag":"minecraft:logs"},"count":6},
                     {"item":{"tag":"forge:gems/amethyst"}}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(id));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var product = catalog.externalRecipes().getFirst();
        var aug = product.gun();
        assertEquals(List.of(GunType.AUG_ID), catalog.externalRecipes().stream().map(GunPackCatalog.Product::id).toList());
        assertSame(AmmoType.NATO_556, aug.ammoType);
        assertNull(product.recipe().defaultScope());
        assertEquals(List.of(39, 8, 6, 1), product.recipe().materials().stream().map(WorkbenchCrafting.Requirement::count).toList());
        assertEquals(0, aug.storageTag);
        assertEquals(750, aug.repeatRpm);
        assertEquals(List.of(9, 53, 60, 29, 45), List.of(aug.drawTicks, aug.emptyFeed, aug.emptyReady, aug.tacticalFeed, aug.tacticalReady));
        var loaded = aug.craftItem().load(30);
        var semi = loaded.selectFireMode();
        assertEquals(FireMode.AUTO, loaded.fireMode());
        assertEquals(FireMode.SEMI, semi.fireMode());
        assertEquals(loaded.id(), semi.id());
        var window = new GlockActionWindow(0, aug);
        assertFalse(window.tryShot(9, semi, true));
        assertTrue(window.tryShot(9, loaded, true));
        assertFalse(window.tryShot(10, loaded, true));
        assertTrue(window.tryShot(11, loaded, true));
        assertSame(aug, catalog.resolveGun(GunType.AUG_ID, aug.packRules));
        assertNull(GunPackCatalog.empty().resolveGun(GunType.AUG_ID, aug.packRules));
        put("sample", "data/tacz/data/guns/aug.json", definition.replace("750", "760"));
        assertNull(GunPackCatalog.load(packs, message -> fail(message)).resolveGun(GunType.AUG_ID, aug.packRules));
    }

    @Test
    void p90UsesItsOwnBurstProfileAndRestoresOnlyUnderCompatibleRules() throws IOException {
        put("sample", "data/tacz/index/ammo/57x28.json", "{\"stack_size\":60}");
        put("sample", "data/tacz/index/guns/p90.json", "{\"data\":\"tacz:p90\"}");
        var definition = """
                {"ammo":"tacz:57x28","ammo_amount":50,"bolt":"closed_bolt","fire_mode":["auto","burst"],
                 "allow_attachment_types":["scope"],"rpm":850,"draw_time":0.75,"reload":{"type":"magazine","feed":{"empty":2.45,"tactical":2.01},
                 "cooldown":{"empty":3.04,"tactical":2.71}},
                 "burst_data":{"continuous_shoot":true,"count":5,"bpm":1200,"min_interval":0.6}}
                """;
        put("sample", "data/tacz/data/guns/p90.json", definition);
        put("sample", "data/tacz/index/attachments/scope_standard_8x.json",
                """
                {"type":"scope","data":"tacz:scope_scout_data"}
                """);
        put("sample", "data/tacz/index/attachments/scope_mk4ert.json",
                """
                {"type":"scope","data":"tacz:scope_mk4ert_data"}
                """);
        put("sample", "data/tacz/data/attachments/scope_scout_data.json", "{}");
        put("sample", "data/tacz/data/attachments/scope_mk4ert_data.json", "{}");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/p90.json",
                """
                ["tacz:scope_standard_8x","tacz:scope_mk4ert"]
                """);
        put("sample", "data/tacz/recipes/gun/p90.json", """
                {"type":"tacz:gun_smith_table_crafting","materials":[
                 {"item":{"tag":"forge:ingots/gold"},"count":8},{"item":{"tag":"forge:ingots/iron"},"count":72},
                 {"item":{"tag":"forge:gems/quartz"},"count":3},{"item":{"tag":"forge:gems/diamond"},"count":2}],
                 "result":{"type":"gun","id":"tacz:p90"}}
                """);
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var recipe = catalog.externalRecipes().getFirst();
        var p90 = recipe.gun();
        assertSame(p90, catalog.externalGun(GunType.P90_ID));
        assertTrue(catalog.allowsScope(p90, GunPackCatalog.SCOUT_ID));
        assertFalse(catalog.allowsScope(p90, GunPackCatalog.MK4ERT_ID));
        assertEquals("tacz:57x28", p90.ammoType.packId);
        assertEquals(60, p90.ammoType.stackSize);
        assertEquals(List.of(8, 72, 3, 2), recipe.recipe().materials().stream().map(WorkbenchCrafting.Requirement::count).toList());
        assertNull(recipe.recipe().defaultScope());
        var auto = p90.craftItem().load(50);
        var burst = auto.selectFireMode();
        assertEquals(FireMode.AUTO, auto.fireMode());
        assertEquals(FireMode.BURST, burst.fireMode());
        assertEquals(auto, burst.selectFireMode());
        assertFalse(p90.supportsMode(FireMode.SEMI));
        var window = new GlockActionWindow(0, p90);
        assertFalse(window.tryShot(14, burst, false));
        assertTrue(window.tryShot(15, burst, false));
        burst = burst.fire();
        for (int tick = 16; tick <= 19; tick++) {
            assertTrue(window.takeBurstShot(tick, burst));
            assertFalse(window.takeBurstShot(tick, burst));
            burst = burst.fire();
        }
        assertEquals(45, burst.total());
        assertFalse(window.tryShot(26, burst, true));
        assertTrue(window.tryShot(27, burst, true));
        window.cancelBurst();
        assertFalse(window.takeBurstShot(28, burst));
        assertSame(p90, catalog.resolveGun(GunType.P90_ID, p90.packRules));
        put("sample", "data/tacz/data/guns/p90.json", definition.replace("\"count\":5", "\"count\":4"));
        assertNull(GunPackCatalog.load(packs, message -> fail(message)).resolveGun(GunType.P90_ID, p90.packRules));
    }

    @Test
    void qbz95CyclesItsThreePackModesAndRejectsHeldBurstRepeats() throws IOException {
        var definition = """
                {"ammo":"tacz:58x42","ammo_amount":30,"bolt":"closed_bolt","rpm":660,
                 "fire_mode":["auto","semi","burst"],"draw_time":0.77,
                 "reload":{"type":"magazine","feed":{"empty":2.22,"tactical":1.3},
                 "cooldown":{"empty":2.63,"tactical":2.13}},
                 "burst_data":{"continuous_shoot":false,"count":3,"bpm":850,"min_interval":0.45}}
                """;
        put("sample", "data/tacz/index/ammo/58x42.json", "{\"stack_size\":60}");
        for (String id : List.of("qbz_95", "qbz_191")) {
            put("sample", "data/tacz/index/guns/" + id + ".json", "{\"data\":\"tacz:" + id + "\"}");
            put("sample", "data/tacz/data/guns/" + id + ".json", definition);
            put("sample", "data/tacz/recipes/gun/" + id + ".json", """
                    {"type":"tacz:gun_smith_table_crafting","materials":[
                     {"item":{"tag":"forge:ingots/iron"},"count":40},{"item":{"tag":"forge:ingots/gold"},"count":3},
                     {"item":{"tag":"forge:gems/lapis"},"count":8},{"item":{"tag":"minecraft:logs"},"count":6}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(id));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var product = catalog.externalRecipes().getFirst();
        var gun = product.gun();
        assertEquals(List.of(GunType.QBZ_95_ID),
                catalog.externalRecipes().stream().map(GunPackCatalog.Product::id).toList());
        assertEquals("tacz:58x42", gun.ammoType.packId);
        assertEquals(List.of(40, 3, 8, 6), product.recipe().materials().stream().map(WorkbenchCrafting.Requirement::count).toList());
        assertNull(product.recipe().defaultScope());
        var auto = gun.craftItem().load(30);
        var semi = auto.selectFireMode();
        var burst = semi.selectFireMode();
        assertEquals(List.of(FireMode.AUTO, FireMode.SEMI, FireMode.BURST),
                List.of(auto.fireMode(), semi.fireMode(), burst.fireMode()));
        assertEquals(auto, burst.selectFireMode());
        var window = new GlockActionWindow(0, gun);
        assertFalse(window.tryShot(15, burst, false));
        assertTrue(window.tryShot(16, burst, false));
        burst = burst.fire();
        assertFalse(window.takeBurstShot(17, burst));
        assertTrue(window.takeBurstShot(18, burst));
        burst = burst.fire();
        assertTrue(window.takeBurstShot(19, burst));
        burst = burst.fire();
        assertFalse(window.takeBurstShot(20, burst));
        assertFalse(window.tryShot(25, burst, true));
        assertEquals(27, burst.total());
        assertTrue(window.tryShot(25, burst, false));
        assertSame(gun, catalog.resolveGun(GunType.QBZ_95_ID, gun.packRules));
        put("sample", "data/tacz/data/guns/qbz_95.json", definition.replace("\"semi\",\"burst\"", "\"burst\",\"semi\""));
        assertNull(GunPackCatalog.load(packs, message -> fail(message)).resolveGun(GunType.QBZ_95_ID, gun.packRules));
    }


    @Test
    void m16a1AndMk14KeepTheirOwnModeOrderAndMk14UsesThePackAutoAdjustment() throws IOException {
        put("sample", "data/tacz/index/ammo/308.json", "{\"stack_size\":48}");
        var m16 = """
                {"ammo":"tacz:556x45","ammo_amount":20,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                 "rpm":700,"draw_time":0.43,"reload":{"type":"magazine","feed":{"empty":2.17,"tactical":1.33},
                 "cooldown":{"empty":2.65,"tactical":1.85}},
                 "builtin_attachments":{"grip":{"attachments":["tacz:oem_m16a1_handguard_a2"]}}}
                """;
        var mk14 = """
                {"ammo":"tacz:308","ammo_amount":10,"bolt":"closed_bolt","fire_mode":["semi","auto"],
                 "rpm":300,"draw_time":0.47,"reload":{"type":"magazine","feed":{"empty":1.97,"tactical":1.53},
                 "cooldown":{"empty":2.4,"tactical":2.07}},"fire_mode_adjust":{"auto":{"rpm":380}}}
                """;
        for (String id : List.of("m16a1", "mk14", "qbz_unverified")) {
            put("sample", "data/tacz/index/guns/" + id + ".json", "{\"data\":\"tacz:" + id + "\"}");
            put("sample", "data/tacz/data/guns/" + id + ".json", id.equals("mk14") ? mk14 : m16);
            put("sample", "data/tacz/recipes/gun/" + id + ".json", """
                    {"type":"tacz:gun_smith_table_crafting",
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(id.equals("mk14") ? 84 : 32, id));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        assertEquals(List.of(GunType.M16A1_ID, GunType.MK14_ID),
                catalog.externalRecipes().stream().map(GunPackCatalog.Product::id).sorted().toList());
        var m16Type = catalog.externalGun(GunType.M16A1_ID);
        var mk14Type = catalog.externalGun(GunType.MK14_ID);
        assertSame(AmmoType.NATO_556, m16Type.ammoType);
        assertEquals("tacz:308", mk14Type.ammoType.packId);
        assertEquals(48, mk14Type.ammoType.stackSize);
        assertEquals(700, m16Type.repeatRpm);
        assertEquals(680, mk14Type.repeatRpm);
        assertTrue(mk14Type.packRules.startsWith("2/semi-auto/"));
        var m16Auto = m16Type.craftItem().load(20);
        assertEquals(FireMode.AUTO, m16Auto.fireMode());
        assertEquals(FireMode.SEMI, m16Auto.selectFireMode().fireMode());
        assertEquals(m16Auto, m16Auto.selectFireMode().selectFireMode());
        var mk14Semi = mk14Type.craftItem().load(10);
        var mk14Auto = mk14Semi.selectFireMode();
        assertEquals(FireMode.SEMI, mk14Semi.fireMode());
        assertEquals(FireMode.AUTO, mk14Auto.fireMode());
        assertEquals(mk14Semi, mk14Auto.selectFireMode());
        assertFalse(m16Type.supportsMode(FireMode.BURST));
        assertFalse(mk14Type.supportsMode(FireMode.BURST));
        var semiWindow = new GlockActionWindow(0, mk14Type);
        assertTrue(semiWindow.tryShot(10, mk14Semi, false));
        assertFalse(semiWindow.tryShot(12, mk14Semi, false));
        assertTrue(semiWindow.tryShot(14, mk14Semi, false));
        var autoWindow = new GlockActionWindow(0, mk14Type);
        assertTrue(autoWindow.tryShot(10, mk14Auto, false));
        assertFalse(autoWindow.tryShot(11, mk14Auto, true));
        assertTrue(autoWindow.tryShot(12, mk14Auto, true));
        assertFalse(autoWindow.tryShot(13, mk14Auto, true));
        assertTrue(autoWindow.tryShot(14, mk14Auto, true));
        assertSame(mk14Type, catalog.resolveGun(GunType.MK14_ID, mk14Type.packRules));
        put("sample", "data/tacz/data/guns/mk14.json", mk14.replace("\"rpm\":380", "\"rpm\":360"));
        assertNull(GunPackCatalog.load(packs, message -> fail(message)).resolveGun(GunType.MK14_ID, mk14Type.packRules));
    }



    @Test
    void type81AndM16a4KeepTheirBaseReloadsAndDifferentSelectors() throws IOException {
        put("sample", "data/tacz/index/ammo/762x39.json", "{\"stack_size\":60}");
        for (String name : List.of("type_81", "m16a4")) {
            boolean type81 = name.equals("type_81");
            put("sample", "data/tacz/index/guns/" + name + ".json", "{\"data\":\"tacz:" + name + "\"}");
            put("sample", "data/tacz/data/guns/" + name + ".json", """
                    {"ammo":"tacz:%s","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["%s","semi"],
                     "rpm":%d,"draw_time":%s,"reload":{"type":"magazine","feed":{"empty":%s,"tactical":%s},
                     "cooldown":{"empty":%s,"tactical":%s}},"allow_attachment_types":["extended_mag","%s"],
                     "extended_mag_ammo_amount":[%s],
                     "fire_mode_adjust":{"semi":{"rpm":-330}},
                     "burst_data":{"continuous_shoot":false,"count":3,"bpm":%d,"min_interval":0.3}}
                    """.formatted(type81 ? "762x39" : "556x45", type81 ? "auto" : "burst", type81 ? 650 : 400,
                    type81 ? "0.71" : "0.43", type81 ? "2.25" : "2.17", type81 ? "1.4" : "1.33",
                    type81 ? "2.6" : "2.65", type81 ? "2.0" : "1.85", type81 ? "muzzle" : "scope",
                    type81 ? "33,36,40" : "33,39,45", type81 ? 900 : 937));
            put("sample", "data/tacz/recipes/gun/" + name + ".json", """
                    {"type":"tacz:gun_smith_table_crafting",
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(type81 ? 28 : 36, name));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        assertEquals(List.of(GunType.M16A4_ID, GunType.TYPE_81_ID),
                catalog.externalRecipes().stream().map(GunPackCatalog.Product::id).toList());
        var type81 = catalog.externalGun(GunType.TYPE_81_ID);
        var m16a4 = catalog.externalGun(GunType.M16A4_ID);
        assertSame(catalog.externalAmmo("tacz:762x39"), type81.ammoType);
        assertSame(AmmoType.NATO_556, m16a4.ammoType);
        assertEquals(List.of(FireMode.AUTO, FireMode.SEMI), type81.modes);
        assertEquals(List.of(FireMode.BURST, FireMode.SEMI), m16a4.modes);
        assertEquals(List.of(45, 52, 28, 40), List.of(type81.emptyFeed, type81.emptyReady, type81.tacticalFeed, type81.tacticalReady));
        assertEquals(List.of(44, 53, 27, 37), List.of(m16a4.emptyFeed, m16a4.emptyReady, m16a4.tacticalFeed, m16a4.tacticalReady));
        assertNull(type81.burst);
        assertEquals(2, type81.shotTicks(FireMode.AUTO));
        assertEquals(4, type81.shotTicks(FireMode.SEMI));
        assertEquals(3, m16a4.shotTicks(FireMode.SEMI));
        assertFalse(m16a4.hasAutomaticFire());
        assertTrue(m16a4.packRules.startsWith("2/burst-semi/"));
        for (var gun : List.of(type81, m16a4)) {
            assertEquals(0, gun.craftItem().total());
            assertTrue(PackGunState.supportsReloadCancel(gun.packId));
            assertFalse(catalog.hasMagazineSlot(gun));
            assertFalse(catalog.hasScopeSlot(gun));
            assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
        }
        var burst = m16a4.craftItem().load(30);
        var window = new GlockActionWindow(0, m16a4);
        assertTrue(window.tryShot(10, burst, false));
        assertFalse(window.takeBurstShot(11, burst.fire()));
        assertTrue(window.takeBurstShot(12, burst.fire()));
        assertTrue(window.takeBurstShot(13, burst.fire().fire()));
        assertFalse(window.takeBurstShot(14, burst.fire().fire().fire()));
        assertFalse(window.tryShot(30, burst, true));
        assertTrue(window.tryShot(30, burst, false));

        for (var part : ExtendedMagazine.Part.values()) {
            String name = part.id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"data\":\"" + part.id + "\",\"type\":\"extended_mag\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json", "{\"extended_mag_level\":" + part.level + "}");
        }
        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json",
                "[\"tacz:extended_mag_1\",\"tacz:extended_mag_2\",\"tacz:extended_mag_3\"]");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/type_81.json", "[\"#tacz:extended_mag\"]");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/m16a4.json",
                "[\"#tacz:extended_mag\",\"tacz:light_extended_mag_3\"]");
        var withParts = GunPackCatalog.load(packs, message -> fail(message));
        for (var gun : List.of(type81, m16a4)) {
            assertTrue(withParts.hasMagazineSlot(gun));
            assertFalse(withParts.hasScopeSlot(gun));
            var capacities = gun == type81 ? List.of(33, 36, 40) : List.of(33, 39, 45);
            for (var part : ExtendedMagazine.partsFor(gun.packId)) {
                var extension = withParts.extendedMagazine(gun, part);
                assertEquals(capacities.get(part.level - 1), extension.capacity());
                assertTrue(extension.supports(gun));
                assertEquals(new ExtendedMagazine.Timing(gun.tacticalFeed, gun.tacticalReady, gun.emptyFeed, gun.emptyReady),
                        extension.timing());
            }
            assertNull(withParts.extendedMagazine(gun, ExtendedMagazine.Part.LIGHT_LEVEL_3));
        }
    }

    @Test
    void falAndG3UseDistinctBaseMagazineTimingAndPersistTheirModeRules() throws IOException {
        put("sample", "data/tacz/index/ammo/308.json", "{\"stack_size\":48}");
        for (var part : ExtendedMagazine.partsFor(ExtendedMagazine.GUN_ID)) {
            String name = "extended_mag_" + part.level;
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"extended_mag\",\"data\":\"tacz:" + name + "\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json", "{\"extended_mag_level\":" + part.level + "}");
        }
        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json",
                "[\"tacz:extended_mag_1\",\"tacz:extended_mag_2\",\"tacz:extended_mag_3\"]");
        for (String name : List.of("fn_fal", "hk_g3")) {
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + name + ".json",
                    "[\"#tacz:extended_mag\"]");
            boolean fal = name.equals("fn_fal");
            put("sample", "data/tacz/index/guns/" + name + ".json", "{\"data\":\"tacz:" + name + "\"}");
            put("sample", "data/tacz/data/guns/" + name + ".json", """
                    {"ammo":"tacz:308","ammo_amount":20,"bolt":"closed_bolt","fire_mode":["semi","auto"],"rpm":350,
                     "draw_time":0.65,"reload":{"type":"magazine","infinite":false},"script":"tacz:xmag_reload_logic",
                     "fire_mode_adjust":{"auto":{"rpm":%d}},"allow_attachment_types":["extended_mag"],
                     "extended_mag_ammo_amount":[%s],
                     "script_param":{"reload_feed":%s,"reload_cooldown":%s,"empty_feed":%s,"empty_cooldown":%s,
                     "reload_xmag_1_feed":%s,"reload_xmag_1_cooldown":%s,"empty_xmag_1_feed":%s,"empty_xmag_1_cooldown":%s,
                     "reload_xmag_2_feed":%s,"reload_xmag_2_cooldown":%s,"empty_xmag_2_feed":%s,"empty_xmag_2_cooldown":%s,
                     "reload_xmag_3_feed":%s,"reload_xmag_3_cooldown":%s,"empty_xmag_3_feed":%s,"empty_xmag_3_cooldown":%s}}
                    """.formatted(fal ? 300 : 200, fal ? "25,30,35" : "30,35,40", fal ? "1.43" : "1.55", fal ? "2.1" : "2.05",
                    fal ? "2.53" : "2.7", fal ? "2.8" : "3.15",
                    fal ? "1.5" : "1.85", fal ? "2.27" : "2.7", fal ? "3.13" : "3.45", fal ? "3.47" : "4.1",
                    fal ? "1.5" : "1.85", fal ? "2.27" : "2.7", fal ? "3.13" : "3.45", fal ? "3.47" : "4.1",
                    fal ? "1.5" : "1.85", fal ? "2.27" : "2.7", fal ? "3.13" : "3.45", fal ? "3.47" : "4.1"));
            put("sample", "data/tacz/recipes/gun/" + name + ".json", """
                    {"type":"tacz:gun_smith_table_crafting",
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(fal ? 64 : 72, name));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        assertEquals(List.of(GunType.FN_FAL_ID, GunType.HK_G3_ID),
                catalog.externalRecipes().stream().map(GunPackCatalog.Product::id).sorted().toList());
        for (var product : catalog.externalRecipes()) {
            boolean fal = product.id().equals(GunType.FN_FAL_ID);
            var gun = catalog.externalGun(product.id());
            assertEquals(fal ? 650 : 550, gun.repeatRpm);
            assertEquals(fal ? 64 : 72, product.recipe().materials().getFirst().count());
            assertEquals(fal ? 29 : 31, gun.tacticalFeed);
            assertEquals(fal ? 42 : 41, gun.tacticalReady);
            assertEquals(fal ? 51 : 54, gun.emptyFeed);
            assertEquals(fal ? 56 : 63, gun.emptyReady);
            var crafted = gun.craftItem();
            assertEquals(FireMode.SEMI, crafted.fireMode());
            assertEquals(FireMode.AUTO, crafted.selectFireMode().fireMode());
            assertEquals(crafted, crafted.selectFireMode().selectFireMode());
            assertSame(gun, catalog.resolveGun(product.id(), gun.packRules));
            assertTrue(catalog.hasMagazineSlot(gun));
            var otherGun = catalog.externalGun(fal ? GunType.HK_G3_ID : GunType.FN_FAL_ID);
            for (var part : ExtendedMagazine.partsFor(ExtendedMagazine.GUN_ID)) {
                var profile = catalog.extendedMagazine(gun, part);
                int capacity = (fal ? 20 : 25) + 5 * part.level;
                assertEquals(capacity, profile.capacity());
                assertEquals(fal ? new ExtendedMagazine.Timing(30, 46, 63, 70)
                        : new ExtendedMagazine.Timing(37, 54, 69, 82), profile.timing());
                assertFalse(profile.supports(otherGun));
                var reload = new GlockActionWindow(0, gun);
                for (boolean empty : List.of(true, false)) {
                    var timing = profile.timing();
                    long start = empty ? 20 : 120;
                    int feed = empty ? timing.emptyFeed() : timing.tacticalFeed();
                    int done = empty ? timing.emptyReady() : timing.tacticalReady();
                    reload.beginReload(start, empty, profile);
                    assertFalse(reload.takeFeed(start + feed - 1));
                    assertTrue(reload.takeFeed(start + feed));
                    assertFalse(reload.takeFeed(start + feed + 1));
                    assertTrue(reload.reloading(start + done - 1));
                    assertFalse(reload.reloading(start + done));
                }
                var loaded = crafted.selectFireMode().load(1).exchangeMagazine(profile).load(capacity);
                var changed = loaded.exchangeMagazine(null);
                assertEquals(crafted.id(), changed.id());
                assertEquals(FireMode.AUTO, changed.fireMode());
                assertTrue(changed.chambered());
                assertEquals(0, changed.magazine());
                assertEquals(20, changed.capacity());
            }
            var window = new GlockActionWindow(0, gun);
            var firing = crafted.selectFireMode().load(20);
            var approvals = new ArrayList<Integer>();
            for (int tick = 20; tick < 39; tick++) {
                if (window.tryShot(tick, firing, tick != 20)) {
                    approvals.add(tick - 20);
                    firing = firing.fire();
                }
            }
            assertEquals(fal ? List.of(0, 2, 4, 6, 8, 10, 12, 14, 15, 17)
                    : List.of(0, 3, 6, 8, 10, 12, 14, 17), approvals);
        }
    }

    @Test
    void mcxAndUrgiKeepTheirOwnTimingsAndAmmunitionWithExtendedMagazines() throws IOException {
        put("sample", "data/tacz/index/ammo/300blk.json", "{\"stack_size\":50}");
        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json",
                "[\"tacz:extended_mag_1\",\"tacz:extended_mag_2\",\"tacz:extended_mag_3\"]");
        for (var part : ExtendedMagazine.partsFor(ExtendedMagazine.GUN_ID)) {
            String name = "extended_mag_" + part.level;
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"data\":\"tacz:" + name + "\",\"type\":\"extended_mag\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json",
                    "{\"extended_mag_level\":" + part.level + "}");
        }
        for (String name : List.of("mcx_spear_lt", "urgi")) {
            boolean mcx = name.equals("mcx_spear_lt");
            put("sample", "data/tacz/index/guns/" + name + ".json", "{\"data\":\"tacz:" + name + "\"}");
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + name + ".json",
                    "[\"#tacz:extended_mag\"]");
            var tactical = mcx ? List.of("1.42", "2.42", "1.57", "2.67", "1.72", "2.57")
                    : List.of("1.46", "2.29", "1.46", "2.29", "1.46", "2.29");
            var empty = mcx ? List.of("1.8", "2.68", "2", "2.88", "2.1", "3")
                    : List.of("2.29", "2.67", "2.29", "2.67", "2.29", "2.67");
            put("sample", "data/tacz/data/guns/" + name + ".json", """
                    {"ammo":"tacz:%s","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["auto","semi"],"rpm":%d,
                     "draw_time":0.4,"reload":{"type":"magazine"},"script":"tacz:xmag_reload_logic",
                     "allow_attachment_types":["extended_mag"],"extended_mag_ammo_amount":[40,50,60],
                     "script_param":{"reload_feed":%s,"reload_cooldown":%s,"empty_feed":%s,"empty_cooldown":%s,
                     "reload_xmag_1_feed":%s,"reload_xmag_1_cooldown":%s,"empty_xmag_1_feed":%s,"empty_xmag_1_cooldown":%s,
                     "reload_xmag_2_feed":%s,"reload_xmag_2_cooldown":%s,"empty_xmag_2_feed":%s,"empty_xmag_2_cooldown":%s,
                     "reload_xmag_3_feed":%s,"reload_xmag_3_cooldown":%s,"empty_xmag_3_feed":%s,"empty_xmag_3_cooldown":%s}}
                    """.formatted(mcx ? "300blk" : "556x45", mcx ? 1000 : 750, mcx ? "1.32" : "1.4",
                    mcx ? "2.27" : "1.87", mcx ? "1.65" : "1.87", mcx ? "2.55" : "2.2",
                    tactical.get(0), tactical.get(1), empty.get(0), empty.get(1),
                    tactical.get(2), tactical.get(3), empty.get(2), empty.get(3),
                    tactical.get(4), tactical.get(5), empty.get(4), empty.get(5)));
            put("sample", "data/tacz/recipes/gun/" + name + ".json", """
                    {"type":"tacz:gun_smith_table_crafting","materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(mcx ? 48 : 56, name));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var mcx = catalog.externalGun(GunType.MCX_SPEAR_LT_ID);
        var urgi = catalog.externalGun(GunType.URGI_ID);
        assertEquals("tacz:300blk", mcx.ammoType.packId);
        assertEquals(50, mcx.ammoType.stackSize);
        assertSame(AmmoType.NATO_556, urgi.ammoType);
        assertEquals(List.of(GunType.MCX_SPEAR_LT_ID, GunType.URGI_ID),
                catalog.externalRecipes().stream().map(GunPackCatalog.Product::id).sorted().toList());
        assertEquals(List.of(33, 51, 27, 46), List.of(mcx.emptyFeed, mcx.emptyReady, mcx.tacticalFeed, mcx.tacticalReady));
        assertEquals(List.of(38, 44, 28, 38), List.of(urgi.emptyFeed, urgi.emptyReady, urgi.tacticalFeed, urgi.tacticalReady));
        for (var gun : List.of(mcx, urgi)) {
            var crafted = gun.craftItem();
            assertEquals(30, crafted.capacity());
            assertFalse(crafted.chambered());
            assertEquals(FireMode.AUTO, crafted.fireMode());
            assertEquals(FireMode.SEMI, crafted.selectFireMode().fireMode());
            assertEquals(crafted, crafted.selectFireMode().selectFireMode());
            assertTrue(catalog.hasMagazineSlot(gun));
            var expected = gun == mcx ? List.of(new ExtendedMagazine.Timing(29, 49, 36, 54),
                    new ExtendedMagazine.Timing(32, 54, 40, 58), new ExtendedMagazine.Timing(35, 52, 42, 60))
                    : java.util.Collections.nCopies(3, new ExtendedMagazine.Timing(30, 46, 46, 54));
            for (var part : ExtendedMagazine.partsFor(ExtendedMagazine.GUN_ID)) {
                var profile = catalog.extendedMagazine(gun, part);
                assertEquals(30 + 10 * part.level, profile.capacity());
                assertEquals(expected.get(part.level - 1), profile.timing());
                assertFalse(profile.supports(gun == mcx ? urgi : mcx));
                var ready = crafted.selectFireMode().load(1).exchangeMagazine(profile).load(profile.capacity());
                var detached = ready.exchangeMagazine(null);
                assertEquals(crafted.id(), detached.id());
                assertTrue(detached.chambered());
                assertEquals(FireMode.SEMI, detached.fireMode());
                assertEquals(0, detached.magazine());
                assertEquals(30, detached.capacity());
            }
        }
        var split = ExtendedMagazine.returnRounds(60, mcx.ammoType.stackSize, new int[]{0, 0});
        assertArrayEquals(new int[]{50, 10}, split.put());
        assertEquals(0, split.overflow());
        var overflow = ExtendedMagazine.returnRounds(60, mcx.ammoType.stackSize, new int[]{50});
        assertArrayEquals(new int[]{0}, overflow.put());
        assertEquals(60, overflow.overflow());
    }

    @Test
    void mp5AndMp7ExposeOnlyTheirDeclaredModesAndLoadFromTheirOwnAmmo() throws IOException {
        put("sample", "data/tacz/index/ammo/9mm.json", "{\"stack_size\":60}");
        put("sample", "data/tacz/index/ammo/46x30.json", "{\"stack_size\":60}");
        for (String name : List.of("hk_mp5a5", "hk_mp7a1")) {
            boolean mp5 = name.equals("hk_mp5a5");
            put("sample", "data/tacz/index/guns/" + name + ".json", "{\"data\":\"tacz:" + name + "\"}");
            put("sample", "data/tacz/data/guns/" + name + ".json", """
                    {"ammo":"tacz:%s","ammo_amount":%d,"bolt":"closed_bolt","rpm":%d,"fire_mode":%s,
                     "draw_time":0.32,"reload":{"type":"magazine","feed":{"tactical":1.33,"empty":2.7}},
                     "allow_attachment_types":["scope","extended_mag"],"extended_mag_ammo_amount":%s,"script":"tacz:xmag_reload_logic",
                     "script_param":{"reload_feed":%s,"reload_cooldown":%s,"empty_feed":%s,"empty_cooldown":%s,
                     "reload_xmag_1_feed":2,"reload_xmag_1_cooldown":3,"empty_xmag_1_feed":2,"empty_xmag_1_cooldown":3,
                     "reload_xmag_2_feed":2,"reload_xmag_2_cooldown":3,"empty_xmag_2_feed":2,"empty_xmag_2_cooldown":3,
                     "reload_xmag_3_feed":2,"reload_xmag_3_cooldown":3,"empty_xmag_3_feed":2,"empty_xmag_3_cooldown":3},
                     "burst_data":{"continuous_shoot":false,"count":3,"bpm":900,"min_interval":0.3}}
                    """.formatted(mp5 ? "9mm" : "46x30", mp5 ? 30 : 20, mp5 ? 820 : 950,
                    mp5 ? "[\"auto\",\"burst\",\"semi\"]" : "[\"auto\",\"semi\"]", mp5 ? "[40,50,60]" : "[30,40,60]",
                    mp5 ? "1.33" : "1.27", mp5 ? "1.87" : "2.0", mp5 ? "2.7" : "2.07", mp5 ? "3.03" : "2.6"));
            put("sample", "data/tacz/recipes/gun/" + name + ".json", """
                    {"type":"tacz:gun_smith_table_crafting","materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(mp5 ? 36 : 44, name));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var mp5 = catalog.externalGun(GunType.MP5A5_ID);
        var mp7 = catalog.externalGun(GunType.MP7A1_ID);
        assertSame(AmmoType.NINE_MM, mp5.ammoType);
        assertSame(catalog.externalAmmo("tacz:46x30"), mp7.ammoType);
        assertEquals(List.of(54, 61, 27, 38), List.of(mp5.emptyFeed, mp5.emptyReady, mp5.tacticalFeed, mp5.tacticalReady));
        assertEquals(List.of(42, 52, 26, 40), List.of(mp7.emptyFeed, mp7.emptyReady, mp7.tacticalFeed, mp7.tacticalReady));
        assertEquals(List.of(GunType.MP5A5_ID, GunType.MP7A1_ID),
                catalog.externalRecipes().stream().map(GunPackCatalog.Product::id).toList());
        for (var gun : List.of(mp5, mp7)) {
            var item = gun.craftItem();
            assertEquals(FireMode.AUTO, item.fireMode());
            assertEquals(0, item.total());
            assertTrue(PackGunState.supportsReloadCancel(gun.packId));
            assertFalse(catalog.hasMagazineSlot(gun));
            assertFalse(catalog.hasScopeSlot(gun));
        }

        var mp7Item = mp7.craftItem().selectFireMode();
        assertEquals(FireMode.SEMI, mp7Item.fireMode());
        assertEquals(FireMode.AUTO, mp7Item.selectFireMode().fireMode());
        var burst = mp5.craftItem().load(30).selectFireMode();
        assertEquals(FireMode.BURST, burst.fireMode());
        assertEquals(FireMode.SEMI, burst.selectFireMode().fireMode());
        var window = new GlockActionWindow(0, mp5);
        assertTrue(window.tryShot(10, burst, false));
        assertTrue(window.takeBurstShot(12, burst.fire()));
        assertTrue(window.takeBurstShot(13, burst.fire().fire()));
        assertFalse(window.takeBurstShot(14, burst.fire().fire().fire()));
        assertFalse(window.tryShot(30, burst, true));
        assertTrue(window.tryShot(30, burst, false));

        for (var part : ExtendedMagazine.Part.values()) {
            String name = part.id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"data\":\"" + part.id + "\",\"type\":\"extended_mag\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json", "{\"extended_mag_level\":" + part.level + "}");
        }
        put("sample", "data/tacz/tacz_tags/attachments/light_extended_mag.json",
                "[\"tacz:light_extended_mag_1\",\"tacz:light_extended_mag_2\",\"tacz:light_extended_mag_3\"]");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/hk_mp5a5.json",
                "[\"#tacz:light_extended_mag\",\"tacz:extended_mag_3\"]");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/hk_mp7a1.json", "[\"#tacz:light_extended_mag\"]");
        put("sample", "data/tacz/recipes/attachment/light_extended_mag_3.json", """
                {"type":"tacz:gun_smith_table_crafting","materials":[{"item":{"tag":"forge:ingots/iron"},"count":16}],
                 "result":{"type":"attachment","id":"tacz:light_extended_mag_3"}}
                """);
        var extended = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(extended.hasPackRecipe(WorkbenchCrafting.LIGHT_EXTENDED_MAG_3));
        assertFalse(extended.hasPackRecipe(WorkbenchCrafting.EXTENDED_MAG_3));
        for (var gun : List.of(mp5, mp7)) {
            var parts = ExtendedMagazine.partsFor(gun.packId);
            assertEquals(ExtendedMagazine.LEVEL_COUNT, parts.size());
            var capacities = gun == mp5 ? List.of(40, 50, 60) : List.of(30, 40, 60);
            for (var part : parts) {
                var profile = extended.extendedMagazine(gun, part);
                assertEquals(capacities.get(part.level - 1), profile.capacity());
                assertSame(part, ExtendedMagazine.Part.fromId(part.id));
                assertTrue(profile.supports(gun));
                assertEquals(new ExtendedMagazine.Timing(40, 60, 40, 60), profile.timing());
            }
            assertNull(extended.extendedMagazine(gun, ExtendedMagazine.Part.LEVEL_3));
            var wrong = new ExtendedMagazine(gun.packId, ExtendedMagazine.Part.LEVEL_3, 60,
                    new ExtendedMagazine.Timing(40, 60, 40, 60));
            assertFalse(wrong.supports(gun));
        }
    }

    @Test
    void scarSelectorsUseLevelZeroAndKeepTheirBurstAndRecipeBoundaries() throws IOException {
        put("sample", "data/tacz/index/ammo/308.json", "{\"stack_size\":48}");
        for (String gun : List.of("scar_h", "scar_l")) {
            boolean light = gun.equals("scar_l");
            put("sample", "data/tacz/index/guns/" + gun + ".json", "{\"data\":\"tacz:" + gun + "\"}");
            put("sample", "data/tacz/data/guns/" + gun + ".json", """
                    {"ammo":"tacz:%s","ammo_amount":%d,"bolt":"closed_bolt","rpm":%d,"fire_mode":%s,
                     "draw_time":0.43,"reload":{"type":"magazine","feed":{"tactical":1,"empty":1}},
                     "allow_attachment_types":["extended_mag"],"extended_mag_ammo_amount":%s,"script":"tacz:xmag_reload_logic",
                     "script_param":{"reload_feed":%s,"reload_cooldown":%s,"empty_feed":%s,"empty_cooldown":%s,
                     "reload_xmag_1_feed":2,"reload_xmag_1_cooldown":3,"empty_xmag_1_feed":2,"empty_xmag_1_cooldown":3,
                     "reload_xmag_2_feed":2,"reload_xmag_2_cooldown":3,"empty_xmag_2_feed":2,"empty_xmag_2_cooldown":3,
                     "reload_xmag_3_feed":2,"reload_xmag_3_cooldown":3,"empty_xmag_3_feed":2,"empty_xmag_3_cooldown":3}%s}
                    """.formatted(light ? "556x45" : "308", light ? 30 : 20, light ? 625 : 570,
                    light ? "[\"auto\",\"burst\",\"semi\"]" : "[\"semi\",\"auto\"]",
                    light ? "[40,55,70]" : "[25,30,40]", light ? "1.13" : "1.2", light ? "1.9" : "2.03", light ? "1.83" : "2.05", light ? "2.3" : "2.53",
                    light ? ",\"burst_data\":{\"continuous_shoot\":true,\"count\":3,\"bpm\":800,\"min_interval\":0.45}" : ""));
            put("sample", "data/tacz/recipes/gun/" + gun + ".json", """
                    {"type":"tacz:gun_smith_table_crafting","materials":[
                     {"item":{"tag":"forge:ingots/iron"},"count":%d}],
                     "result":{"id":"tacz:%s","type":"gun"}}
                    """.formatted(light ? 48 : 96, gun));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var heavy = catalog.externalGun(GunType.SCAR_H_ID);
        var light = catalog.externalGun(GunType.SCAR_L_ID);
        assertEquals(List.of(41, 51, 24, 41), List.of(heavy.emptyFeed, heavy.emptyReady, heavy.tacticalFeed, heavy.tacticalReady));
        assertEquals(List.of(37, 46, 23, 38), List.of(light.emptyFeed, light.emptyReady, light.tacticalFeed, light.tacticalReady));
        assertSame(AmmoType.NATO_556, light.ammoType);
        assertSame(catalog.externalAmmo("tacz:308"), heavy.ammoType);
        assertEquals(List.of(FireMode.SEMI, FireMode.AUTO), GunType.packModes(heavy.packId));
        assertEquals(List.of(FireMode.AUTO, FireMode.BURST, FireMode.SEMI), GunType.packModes(light.packId));
        for (var gun : List.of(heavy, light)) {
            assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
            assertTrue(PackGunState.supportsReloadCancel(gun.packId));
            assertFalse(catalog.hasMagazineSlot(gun));
        }
        var recipe = catalog.externalRecipes().stream().filter(product -> product.gun() == heavy).findFirst().orElseThrow();
        var stacks = List.of(new Stack(Material.IRON, 64, false), new Stack(Material.IRON, 33, false));
        assertEquals(WorkbenchCrafting.Status.READY, recipe.recipe().plan(stacks).status());
        assertEquals(WorkbenchCrafting.Status.MISSING_MATERIALS, recipe.recipe().plan(stacks.subList(0, 1)).status());

        var auto = light.craftItem().load(30);
        var burst = auto.selectFireMode();
        assertEquals(FireMode.BURST, burst.fireMode());
        assertEquals(FireMode.SEMI, burst.selectFireMode().fireMode());
        assertEquals(auto, burst.selectFireMode().selectFireMode());
        var window = new GlockActionWindow(0, light);
        assertTrue(window.tryShot(9, burst, false));
        burst = burst.fire();
        assertFalse(window.takeBurstShot(10, burst));
        assertTrue(window.takeBurstShot(11, burst));
        burst = burst.fire();
        assertTrue(window.takeBurstShot(12, burst));
        burst = burst.fire();
        assertEquals(27, burst.total());
        assertFalse(window.takeBurstShot(13, burst));
        assertFalse(window.tryShot(17, burst, true));
        assertTrue(window.tryShot(18, burst, true));
        window.cancelBurst();
        assertFalse(window.takeBurstShot(20, burst));

        var part = ExtendedMagazine.Part.LEVEL_3;
        put("sample", "data/tacz/index/attachments/extended_mag_3.json",
                "{\"data\":\"tacz:extended_mag_3\",\"type\":\"extended_mag\"}");
        put("sample", "data/tacz/data/attachments/extended_mag_3.json", "{\"extended_mag_level\":3}");
        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json", "[\"tacz:extended_mag_3\"]");
        for (String name : List.of("scar_h", "scar_l")) {
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + name + ".json", "[\"#tacz:extended_mag\"]");
        }
        var expanded = GunPackCatalog.load(packs, message -> fail(message));
        var resolvedHeavy = expanded.resolveGun(heavy.packId, heavy.packRules);
        var resolvedLight = expanded.resolveGun(light.packId, light.packRules);
        assertEquals(40, expanded.extendedMagazine(resolvedHeavy, part).capacity());
        var profile = expanded.extendedMagazine(resolvedLight, part);
        assertEquals(70, profile.capacity());
        assertFalse(profile.supports(resolvedHeavy));
        assertEquals(new ExtendedMagazine.Timing(40, 60, 40, 60), profile.timing());
    }

    @Test
    void qbz191AndRpkUseTheirOwnBaseAndExtendedMagazineProfiles() throws IOException {
        for (String caliber : List.of("58x42", "762x39")) {
            put("sample", "data/tacz/index/ammo/" + caliber + ".json", "{\"stack_size\":60}");
        }
        for (String name : List.of("qbz_191", "rpk")) {
            boolean qbz = name.equals("qbz_191");
            var tactical = qbz ? List.of("1.42", "2.32", "1.57", "2.55", "2.17", "3.2")
                    : List.of("2.03", "3.12", "2.03", "3.12", "2.03", "3.12");
            var empty = qbz ? List.of("1.98", "2.68", "2.1", "2.85", "2.53", "3.28")
                    : List.of("3.43", "4.2", "3.43", "4.2", "3.43", "4.2");
            put("sample", "data/tacz/index/guns/" + name + ".json", "{\"data\":\"tacz:" + name + "\"}");
            put("sample", "data/tacz/data/guns/" + name + ".json", """
                    {"ammo":"tacz:%s","ammo_amount":%d,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                     "rpm":%d,"draw_time":0.7,"reload":{"type":"magazine","feed":{"empty":1,"tactical":1}},
                     "script":"tacz:xmag_reload_logic","allow_attachment_types":["extended_mag"],"extended_mag_ammo_amount":%s,
                     "script_param":{"reload_feed":%s,"reload_cooldown":%s,"empty_feed":%s,"empty_cooldown":%s,
                     "reload_xmag_1_feed":%s,"reload_xmag_1_cooldown":%s,"empty_xmag_1_feed":%s,"empty_xmag_1_cooldown":%s,
                     "reload_xmag_2_feed":%s,"reload_xmag_2_cooldown":%s,"empty_xmag_2_feed":%s,"empty_xmag_2_cooldown":%s,
                     "reload_xmag_3_feed":%s,"reload_xmag_3_cooldown":%s,"empty_xmag_3_feed":%s,"empty_xmag_3_cooldown":%s}}
                    """.formatted(qbz ? "58x42" : "762x39", qbz ? 30 : 40, qbz ? 750 : 600,
                    qbz ? "[40,50,75]" : "[50,60,75]",
                    qbz ? "1.3" : "1.95", qbz ? "2.08" : "2.77", qbz ? "1.87" : "2.95", qbz ? "2.53" : "3.69",
                    tactical.get(0), tactical.get(1), empty.get(0), empty.get(1),
                    tactical.get(2), tactical.get(3), empty.get(2), empty.get(3),
                    tactical.get(4), tactical.get(5), empty.get(4), empty.get(5)));
            put("sample", "data/tacz/recipes/gun/" + name + ".json", """
                    {"type":"tacz:gun_smith_table_crafting","materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(qbz ? 64 : 56, name));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var qbz = catalog.externalGun(GunType.QBZ_191_ID);
        var rpk = catalog.externalGun(GunType.RPK_ID);
        assertEquals(List.of(GunType.QBZ_191_ID, GunType.RPK_ID),
                catalog.externalRecipes().stream().map(GunPackCatalog.Product::id).sorted().toList());
        assertSame(catalog.externalAmmo("tacz:58x42"), qbz.ammoType);
        assertSame(catalog.externalAmmo("tacz:762x39"), rpk.ammoType);
        assertEquals(List.of(30, 750, 38, 51, 26, 42),
                List.of(qbz.capacity, qbz.repeatRpm, qbz.emptyFeed, qbz.emptyReady, qbz.tacticalFeed, qbz.tacticalReady));
        assertEquals(List.of(40, 600, 59, 74, 39, 56),
                List.of(rpk.capacity, rpk.repeatRpm, rpk.emptyFeed, rpk.emptyReady, rpk.tacticalFeed, rpk.tacticalReady));
        for (var gun : List.of(qbz, rpk)) {
            var state = gun.craftItem();
            assertEquals(0, state.magazine());
            assertFalse(state.chambered());
            assertEquals(FireMode.AUTO, state.fireMode());
            var semi = state.selectFireMode();
            assertEquals(FireMode.SEMI, semi.fireMode());
            assertEquals(state, semi.selectFireMode());
            assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
            assertFalse(catalog.hasMagazineSlot(gun));
            assertTrue(PackGunState.supportsReloadCancel(gun.packId));
        }
        assertTrue(PackGunState.supportsReloadCancel(GunType.QBZ_95_ID));

        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json",
                "[\"tacz:extended_mag_1\",\"tacz:extended_mag_2\",\"tacz:extended_mag_3\"]");
        for (var part : ExtendedMagazine.partsFor(ExtendedMagazine.GUN_ID)) {
            String name = "extended_mag_" + part.level;
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"data\":\"tacz:" + name + "\",\"type\":\"extended_mag\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json",
                    "{\"extended_mag_level\":" + part.level + "}");
        }
        for (String name : List.of("qbz_191", "rpk")) {
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + name + ".json",
                    "[\"#tacz:extended_mag\"]");
        }
        var withMagazines = GunPackCatalog.load(packs, message -> fail(message));
        for (var base : List.of(qbz, rpk)) {
            var gun = withMagazines.resolveGun(base.packId, base.packRules);
            assertTrue(withMagazines.hasMagazineSlot(gun));
            var capacities = base == qbz ? List.of(40, 50, 75) : List.of(50, 60, 75);
            var timings = base == qbz ? List.of(new ExtendedMagazine.Timing(29, 47, 40, 54),
                    new ExtendedMagazine.Timing(32, 51, 42, 57), new ExtendedMagazine.Timing(44, 64, 51, 66))
                    : java.util.Collections.nCopies(3, new ExtendedMagazine.Timing(41, 63, 69, 84));
            for (var part : ExtendedMagazine.partsFor(ExtendedMagazine.GUN_ID)) {
                var profile = withMagazines.extendedMagazine(gun, part);
                assertEquals(capacities.get(part.level - 1), profile.capacity());
                assertEquals(timings.get(part.level - 1), profile.timing());
                assertFalse(profile.supports(base == qbz ? rpk : qbz));
            }
        }
    }

    @Test
    void akPairUsesItsOwnMagazineProfilesAndKeepsTheBaseRules() throws IOException {
        var definition = """
                {"ammo":"tacz:545x39","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                 "rpm":660,"draw_time":0.48,"script":"tacz:xmag_reload_logic",
                 "reload":{"type":"magazine","infinite":false,"feed":{"empty":2.6,"tactical":1.17},
                 "cooldown":{"empty":3.1,"tactical":2.3}},
                 "script_param":{"reload_feed":1.17,"reload_cooldown":2.02,"empty_feed":1.9,"empty_cooldown":2.32,
                 "reload_xmag_1_feed":1.33,"reload_xmag_1_cooldown":2.27,"empty_xmag_1_feed":2.1,"empty_xmag_1_cooldown":2.57,
                 "reload_xmag_2_feed":1.57,"reload_xmag_2_cooldown":2.45,"empty_xmag_2_feed":2.22,"empty_xmag_2_cooldown":2.8,
                 "reload_xmag_3_feed":1.78,"reload_xmag_3_cooldown":2.78,"empty_xmag_3_feed":2.37,"empty_xmag_3_cooldown":3.02},
                 "allow_attachment_types":["extended_mag"],"extended_mag_ammo_amount":[40,50,60]}
                """;
        var ak74m = definition.replace("2.02", "2.3").replace("1.9,", "2.6,").replace("2.32", "3.1")
                .replace("1.33", "1.50").replace("2.27", "2.45").replace("2.1,", "2.47,").replace("2.57", "3.5")
                .replace("1.57", "1.50").replace("2.22", "2.47").replace("2.8,", "3.5,")
                .replace("1.78", "1.50").replace("2.78", "2.45").replace("2.37", "2.47").replace("3.02", "3.5");
        put("sample", "data/tacz/index/ammo/545x39.json", "{\"stack_size\":60}");
        for (var part : ExtendedMagazine.partsFor(ExtendedMagazine.GUN_ID)) {
            String name = "extended_mag_" + part.level;
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"data\":\"tacz:" + name + "_data\",\"type\":\"extended_mag\"}");
            put("sample", "data/tacz/data/attachments/" + name + "_data.json",
                    "{\"extended_mag_level\":" + part.level + "}");
        }
        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json",
                "[\"tacz:extended_mag_1\",\"tacz:extended_mag_2\",\"tacz:extended_mag_3\"]");
        for (String id : List.of("ak12", "ak74m")) {
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + id + ".json",
                    "[\"#tacz:extended_mag\"]");
        }
        put("sample", "data/tacz/recipes/attachments/extended_mag_1.json", """
                {"type":"tacz:gun_smith_table_crafting","materials":[
                  {"item":{"tag":"forge:ingots/iron"},"count":16},{"item":{"tag":"forge:ingots/gold"},"count":4}],
                 "result":{"type":"attachment","id":"tacz:extended_mag_1"}}
                """);
        put("sample", "data/tacz/recipes/attachments/extended_mag_2.json", """
                {"type":"tacz:gun_smith_table_crafting","materials":[
                  {"item":{"tag":"forge:ingots/iron"},"count":20},{"item":{"tag":"forge:ingots/gold"},"count":8},
                  {"item":{"tag":"forge:gems/lapis"},"count":8}],
                 "result":{"type":"attachment","id":"tacz:extended_mag_2"}}
                """);
        put("sample", "data/tacz/recipes/attachments/extended_mag_3.json", """
                {"type":"tacz:gun_smith_table_crafting","materials":[
                  {"item":{"tag":"forge:ingots/iron"},"count":32},{"item":{"tag":"forge:ingots/gold"},"count":12},
                  {"item":{"tag":"forge:gems/diamond"},"count":3}],
                 "result":{"type":"attachment","id":"tacz:extended_mag_3"}}
                """);
        for (String id : List.of("ak12", "ak74m", "ak12_other")) {
            put("sample", "data/tacz/index/guns/" + id + ".json", "{\"data\":\"tacz:" + id + "\"}");
            put("sample", "data/tacz/data/guns/" + id + ".json", id.equals("ak74m") ? ak74m : definition);
            put("sample", "data/tacz/recipes/gun/" + id + ".json", """
                    {"type":"tacz:gun_smith_table_crafting","materials":[{"item":{"tag":"forge:ingots/iron"},"count":28}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(id));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        assertEquals(List.of(GunType.AK12_ID, GunType.AK74M_ID),
                catalog.externalRecipes().stream().map(GunPackCatalog.Product::id).sorted().toList());
        var ak12 = catalog.externalGun(GunType.AK12_ID);
        var ak74 = catalog.externalGun(GunType.AK74M_ID);
        assertSame(ak12.ammoType, ak74.ammoType);
        assertEquals("tacz:545x39", ak12.ammoType.packId);
        assertEquals(List.of(24, 41, 38, 47), List.of(ak12.tacticalFeed, ak12.tacticalReady, ak12.emptyFeed, ak12.emptyReady));
        assertEquals(List.of(24, 46, 52, 62), List.of(ak74.tacticalFeed, ak74.tacticalReady, ak74.emptyFeed, ak74.emptyReady));
        for (var gun : List.of(ak12, ak74)) {
            var base = gun.craftItem();
            assertEquals(FireMode.AUTO, base.fireMode());
            assertEquals(FireMode.SEMI, base.selectFireMode().fireMode());
            assertEquals(base, base.selectFireMode().selectFireMode());
            assertTrue(catalog.hasMagazineSlot(gun));
            var window = new GlockActionWindow(0, gun);
            window.beginReload(10, base);
            assertFalse(window.takeFeed(10 + gun.emptyFeed - 1));
            assertTrue(window.takeFeed(10 + gun.emptyFeed));
            assertFalse(window.takeFeed(10 + gun.emptyFeed));
            assertTrue(window.reloading(10 + gun.emptyReady - 1));
            assertFalse(window.reloading(10 + gun.emptyReady));
            window.beginReload(100, base.load(15));
            assertFalse(window.takeFeed(100 + gun.tacticalFeed - 1));
            window.cancelReload();
            assertFalse(window.takeFeed(100 + gun.tacticalFeed));
            assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
        }

        assertTrue(catalog.hasPackRecipe(WorkbenchCrafting.EXTENDED_MAG_1));
        assertTrue(catalog.hasPackRecipe(WorkbenchCrafting.EXTENDED_MAG_2));
        assertTrue(catalog.hasPackRecipe(WorkbenchCrafting.EXTENDED_MAG_3));
        var ak12Timings = List.of(new ExtendedMagazine.Timing(27, 46, 42, 52),
                new ExtendedMagazine.Timing(32, 49, 45, 56), new ExtendedMagazine.Timing(36, 56, 48, 61));
        for (var part : ExtendedMagazine.partsFor(ExtendedMagazine.GUN_ID)) {
            var ak12Magazine = catalog.extendedMagazine(ak12, part);
            var ak74Magazine = catalog.extendedMagazine(ak74, part);
            int capacity = 30 + 10 * part.level;
            assertEquals(capacity, ak12Magazine.capacity());
            assertEquals(capacity, ak74Magazine.capacity());
            assertEquals(ak12Timings.get(part.level - 1), ak12Magazine.timing());
            assertEquals(new ExtendedMagazine.Timing(30, 49, 50, 70), ak74Magazine.timing());
            assertThrows(IllegalArgumentException.class, () -> ak74.craftItem().exchangeMagazine(ak12Magazine));
            assertThrows(IllegalArgumentException.class, () -> ak12.craftItem().exchangeMagazine(ak74Magazine));
            assertEquals(capacity, ak12.craftItem().selectFireMode().exchangeMagazine(ak12Magazine).capacity());
            for (var profile : List.of(ak12Magazine, ak74Magazine)) {
                var gun = profile == ak12Magazine ? ak12 : ak74;
                var timing = profile.timing();
                var empty = gun.craftItem().exchangeMagazine(profile);
                var window = new GlockActionWindow(0, gun);
                window.beginReload(10, empty);
                assertFalse(window.takeFeed(10 + timing.emptyFeed() - 1));
                assertTrue(window.takeFeed(10 + timing.emptyFeed()));
                assertTrue(window.reloading(10 + timing.emptyReady() - 1));
                assertFalse(window.reloading(10 + timing.emptyReady()));
                window.beginReload(100, empty.load(1));
                assertFalse(window.takeFeed(100 + timing.tacticalFeed() - 1));
                assertTrue(window.takeFeed(100 + timing.tacticalFeed()));
                assertTrue(window.reloading(100 + timing.tacticalReady() - 1));
                assertFalse(window.reloading(100 + timing.tacticalReady()));
            }
        }
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/ak74m.json", "[]");
        var ak12Only = GunPackCatalog.load(packs, message -> fail(message));
        for (var part : ExtendedMagazine.partsFor(ExtendedMagazine.GUN_ID)) {
            assertNotNull(ak12Only.extendedMagazine(ak12, part));
            assertNull(ak12Only.extendedMagazine(ak74, part));
        }
        assertTrue(ak12Only.hasPackRecipe(WorkbenchCrafting.EXTENDED_MAG_3));

        put("sample", "data/tacz/data/guns/ak12.json", definition.replace("tacz:xmag_reload_logic", "other:xmag_reload_logic"));
        put("sample", "data/tacz/data/guns/ak74m.json", ak74m.replace("\"empty_xmag_3_cooldown\"", "\"unused\""));
        var warnings = new java.util.ArrayList<String>();
        var unsupported = GunPackCatalog.load(packs, warnings::add);
        assertNull(unsupported.externalGun(GunType.AK12_ID));
        assertNull(unsupported.externalGun(GunType.AK74M_ID));
        assertEquals(2, warnings.size());
    }

    @Test
    void ak47AndG36kUseTheirOwnBaseAndExtendedMagazineProfiles() throws IOException {
        put("sample", "data/tacz/index/ammo/762x39.json", "{\"stack_size\":60}");
        put("sample", "data/tacz/index/ammo/556x45.json", "{\"stack_size\":60}");
        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json",
                "[\"tacz:extended_mag_1\",\"tacz:extended_mag_2\",\"tacz:extended_mag_3\"]");
        for (var part : ExtendedMagazine.partsFor(ExtendedMagazine.GUN_ID)) {
            String name = part.id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"data\":\"tacz:" + name + "\",\"type\":\"extended_mag\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json",
                    "{\"extended_mag_level\":" + part.level + "}");
        }
        var ids = List.of("ak47", "g36k", "unverified");
        for (var id : ids) {
            boolean ak47 = !id.equals("g36k");
            put("sample", "data/tacz/index/guns/" + id + ".json", "{\"data\":\"tacz:" + id + "\"}");
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + id + ".json",
                    "[\"#tacz:extended_mag\"]");
            put("sample", "data/tacz/data/guns/" + id + ".json", """
                    {"ammo":"tacz:%s","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                     "rpm":%d,"draw_time":%s,"script":"tacz:xmag_reload_logic","reload":{"type":"magazine","infinite":false},
                     "allow_attachment_types":["extended_mag"],"extended_mag_ammo_amount":%s,
                     "script_param":{"empty_feed":%s,"empty_cooldown":%s,"reload_feed":%s,"reload_cooldown":%s,
                        "empty_xmag_1_feed":2.5,"empty_xmag_1_cooldown":2.85,"reload_xmag_1_feed":1.54,"reload_xmag_1_cooldown":2.29,
                        "empty_xmag_2_feed":2.5,"empty_xmag_2_cooldown":2.85,"reload_xmag_2_feed":1.54,"reload_xmag_2_cooldown":2.29,
                        "empty_xmag_3_feed":%s,"empty_xmag_3_cooldown":%s,"reload_xmag_3_feed":%s,"reload_xmag_3_cooldown":%s}}
                    """.formatted(ak47 ? "762x39" : "556x45", ak47 ? 600 : 780, ak47 ? "0.35" : "0.6",
                    ak47 ? "[34,37,40]" : "[50,75,100]", ak47 ? "2.25" : "2.4", ak47 ? "2.6" : "2.97", ak47 ? "1.55" : "1.8", ak47 ? "2.0" : "2.33",
                    ak47 ? "2.5" : "3.45", ak47 ? "2.85" : "4.0",
                    ak47 ? "1.54" : "2.7", ak47 ? "2.29" : "3.35"));
            put("sample", "data/tacz/recipes/gun/" + id + ".json", """
                    {"type":"tacz:gun_smith_table_crafting","materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d}],
                     "result":{"type":"gun","id":"tacz:%s"}}
                    """.formatted(ak47 ? 38 : 64, id));
        }
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        assertEquals(List.of(GunType.AK47_ID, GunType.G36K_ID),
                catalog.externalRecipes().stream().map(GunPackCatalog.Product::id).sorted().toList());
        var ak47 = catalog.externalGun(GunType.AK47_ID);
        var g36k = catalog.externalGun(GunType.G36K_ID);
        assertSame(catalog.externalAmmo("tacz:762x39"), ak47.ammoType);
        assertSame(AmmoType.NATO_556, g36k.ammoType);
        assertEquals(List.of(45, 52, 31, 40), List.of(ak47.emptyFeed, ak47.emptyReady, ak47.tacticalFeed, ak47.tacticalReady));
        assertEquals(List.of(48, 60, 36, 47), List.of(g36k.emptyFeed, g36k.emptyReady, g36k.tacticalFeed, g36k.tacticalReady));
        for (var gun : List.of(ak47, g36k)) {
            var item = gun.craftItem();
            assertEquals(30, item.capacity());
            assertEquals(FireMode.AUTO, item.fireMode());
            assertEquals(FireMode.SEMI, item.selectFireMode().fireMode());
            assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
            assertTrue(catalog.hasMagazineSlot(gun));
            var capacities = gun == ak47 ? List.of(34, 37, 40) : List.of(50, 75, 100);
            for (var part : ExtendedMagazine.partsFor(ExtendedMagazine.GUN_ID)) {
                assertEquals(capacities.get(part.level - 1), catalog.extendedMagazine(gun, part).capacity());
            }
        }
        assertEquals(new ExtendedMagazine.Timing(54, 67, 69, 80),
                catalog.extendedMagazine(g36k, ExtendedMagazine.Part.LEVEL_3).timing());
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/g36k.json", "[]");
        var noTag = GunPackCatalog.load(packs, message -> fail(message));
        assertFalse(noTag.hasMagazineSlot(noTag.externalGun(GunType.G36K_ID)));
        assertTrue(noTag.hasMagazineSlot(noTag.externalGun(GunType.AK47_ID)));
    }

    @Test
    void rhino357UsesTheVerifiedOpenBoltProfileAndTimedInventoryFeed() throws IOException {
        String definition = """
                {"ammo":"tacz:357mag","ammo_amount":6,"bolt":"open_bolt","fire_mode":["semi"],"rpm":200,
                 "draw_time":0.53,"reload":{"type":"magazine","feed":{"empty":3.35,"tactical":2.65},
                 "cooldown":{"empty":3.7,"tactical":2.9}},
                 "charging":{"semi":{"type":"auto","increase_per_tick":0.1,"decrease_per_tick":0.1,"max_charge":0.3,
                 "fire_threshold":0.3,"decrease_on_fire":0.3,"charge_during_cooldown":false}}}
                """;
        put("sample", "data/tacz/index/ammo/357mag.json", "{\"stack_size\":48}");
        put("sample", "data/tacz/index/guns/rhino357.json", "{\"data\":\"tacz:rhino357_data\"}");
        put("sample", "data/tacz/data/guns/rhino357_data.json", definition);
        put("sample", "data/sample/index/guns/rhino357.json", "{\"data\":\"tacz:rhino357_data\"}");
        put("sample", "data/tacz/recipes/gun/rhino357.json", """
                {"type":"tacz:gun_smith_table_crafting",
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":32}],
                 "result":{"type":"gun","id":"tacz:rhino357"}}
                """);
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var rhino = catalog.externalGun(GunType.RHINO_357_ID);
        assertSame(rhino, catalog.externalRecipes().getFirst().gun());
        assertNull(catalog.externalGun("sample:rhino357"));
        assertSame(rhino, catalog.resolveGun(rhino.packId, rhino.packRules));
        assertNull(GunPackCatalog.empty().resolveGun(rhino.packId, rhino.packRules));

        var empty = rhino.craftItem();
        var window = new GlockActionWindow(100, rhino);
        assertFalse(window.canReload(110));
        assertTrue(window.canReload(111));
        window.beginReload(111, empty);
        assertFalse(window.takeFeed(177));
        assertTrue(window.takeFeed(178));
        assertFalse(window.takeFeed(178));
        assertFalse(window.ready(184));
        assertTrue(window.ready(185));
        var loaded = empty.load(6);
        assertEquals(6, loaded.magazine());
        assertFalse(loaded.chambered());
        assertEquals(empty.id(), loaded.id());
        assertEquals(6, rhino.newItem().magazine());
        assertFalse(rhino.newItem().chambered());
        assertThrows(IllegalArgumentException.class, () -> new GlockState(empty.id(), 1, true, rhino));
        assertTrue(window.tryShot(185, loaded, false));
        assertFalse(window.tryShot(190, loaded, false));
        var afterShot = loaded.fire();
        assertEquals(5, afterShot.magazine());
        assertFalse(afterShot.chambered());
        assertEquals(1, afterShot.roundsToFeed(M1014Reload.Step.NONE));
        window.beginReload(191, afterShot);
        assertFalse(window.takeFeed(243));
        window.cancelReload();
        assertFalse(window.takeFeed(244));
        window.beginReload(250, afterShot);
        assertTrue(window.takeFeed(303));
        assertFalse(window.ready(307));
        assertTrue(window.ready(308));

        put("sample", "data/tacz/data/guns/rhino357_data.json", definition.replace("3.35", "3.4"));
        var changed = GunPackCatalog.load(packs, message -> fail(message));
        assertNull(changed.resolveGun(rhino.packId, rhino.packRules));
        put("sample", "data/tacz/data/guns/rhino357_data.json", definition.replace("0.1", "0.2"));
        var unsupported = GunPackCatalog.load(packs, ignored -> {});
        assertNull(unsupported.externalGun(rhino.packId));
        assertTrue(unsupported.externalRecipes().isEmpty());
    }

    @Test
    void kar98OnlyUsesTheVerifiedManualProfileAndRejectsOtherSavedRules() throws IOException {
        String definition = """
                {"ammo":"tacz:792x57","ammo_amount":4,"bolt":"manual_action","rpm":250,"fire_mode":["semi"],
                 "draw_time":0.6,"script":"tacz:kar98_gun_logic","allow_attachment_types":["scope"],
                 "script_param":{"bolt_feed_time":0.68,"bolt_time":0.87,"clip_load_feed":2.78,"clip_load":3,
                  "intro":0.75,"loop":0.68,"loop_feed":0.42,"ending":0.6}}
                """;
        put("sample", "data/tacz/index/ammo/792x57.json", "{\"stack_size\":36}");
        put("sample", "data/tacz/index/guns/kar98.json", "{\"data\":\"tacz:kar98_data\"}");
        put("sample", "data/tacz/data/guns/kar98_data.json", definition);
        put("sample", "data/example/index/guns/kar98.json", "{\"data\":\"example:kar98_data\"}");
        put("sample", "data/example/data/guns/kar98_data.json", definition);
        put("sample", "data/tacz/recipes/gun/kar98.json", """
                {"type":"tacz:gun_smith_table_crafting","materials":[{"item":{"tag":"minecraft:logs"},"count":40}],
                 "result":{"type":"gun","id":"tacz:kar98"}}
                """);
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var kar98 = catalog.externalGun(Kar98Action.GUN_ID);
        assertSame(kar98, catalog.externalRecipes().getFirst().gun());
        assertEquals(56, kar98.kar98.clipFeed());
        assertEquals(4, kar98.capacity);
        assertNull(catalog.externalGun("example:kar98"));
        assertNull(catalog.resolveGun(Kar98Action.GUN_ID, "1/tacz:792x57/36/4/5"));
        assertNull(GunPackCatalog.empty().resolveGun(Kar98Action.GUN_ID, kar98.packRules));
        put("sample", "data/tacz/index/attachments/scope_98k.json", "{\"type\":\"scope\"}");
        put("sample", "data/tacz/recipes/attachments/scope_98k.json", """
                {"type":"tacz:gun_smith_table_crafting","materials":[
                 {"item":{"tag":"forge:ingots/iron"},"count":10},
                 {"item":{"tag":"forge:gems/amethyst"}}],
                 "result":{"type":"attachment","id":"tacz:scope_98k"}}
                """);
        var missingAllowList = GunPackCatalog.load(packs, message -> fail(message));
        assertFalse(missingAllowList.hasPackRecipe(WorkbenchCrafting.KAR98_SCOPE));
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/kar98.json", "\uFEFF[\"#tacz:kar98_scope\"]");
        put("sample", "data/tacz/tacz_tags/attachments/kar98_scope.json", "[\"tacz:scope_98k\"]");
        put("sample", "data/example/index/guns/rifle.json", "{\"data\":\"example:rifle_data\"}");
        put("sample", "data/example/data/guns/rifle_data.json", """
                {"ammo":"tacz:792x57","ammo_amount":4,"bolt":"closed_bolt","fire_mode":["semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("sample", "data/example/tacz_tags/attachments/allow_attachments/rifle.json", "[\"#tacz:kar98_scope\"]");
        var withScope = GunPackCatalog.load(packs, message -> fail(message));
        var scopedGun = withScope.resolveGun(Kar98Action.GUN_ID, kar98.packRules);
        assertTrue(withScope.allowsScope(scopedGun, GunPackCatalog.KAR98_SCOPE_ID));
        assertFalse(withScope.allowsScope(withScope.externalGun("example:rifle"), GunPackCatalog.KAR98_SCOPE_ID));
        var selection = new WorkbenchSelection(WorkbenchCrafting.EXP3, ignored -> true, withScope, true);
        for (int i = 0; i < 3; i++) {
            var token = UUID.fromString(selection.markers().get(1).substring(CraftClick.MARKER.length()));
            assertEquals(WorkbenchSelection.Action.SELECT, selection.accept(token));
            assertEquals(WorkbenchSelection.Action.IGNORE, selection.accept(token));
        }
        assertSame(WorkbenchCrafting.KAR98_SCOPE, selection.recipe());
        assertEquals(WorkbenchSelection.ATTACHMENT_PREVIEW_MARKER + GunPackCatalog.KAR98_SCOPE_ID, selection.markers().get(2));
        var requirements = selection.product().recipe().materials();
        assertEquals(List.of(new WorkbenchCrafting.Requirement(Material.IRON, 10),
                new WorkbenchCrafting.Requirement(Material.AMETHYST, 1)), requirements);
        put("sample", "data/tacz/data/guns/kar98_data.json", definition.replace("2.78", "2.85"));
        var changed = GunPackCatalog.load(packs, message -> fail(message));
        assertNull(changed.resolveGun(Kar98Action.GUN_ID, kar98.packRules));
    }

    @Test
    void ironNuggetTagConsumesOnlyTheIngredientAndKeepsThePackAmmoLimit() throws IOException {
        put("sample", "data/tacz/index/ammo/12g.json", "{\"stack_size\":36}");
        put("sample", "data/tacz/recipes/ammo/12g.json",
                """
                {"type":"tacz:gun_smith_table_crafting","materials":[
                 {"item":{"tag":"forge:ingots/copper"},"count":15},
                 {"item":{"tag":"forge:gunpowder"},"count":6},
                 {"item":{"tag":"forge:nuggets/iron"},"count":18}],
                 "result":{"type":"ammo","group":"shotgun_shells","id":"tacz:12g","count":18}}
                """);
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var product = catalog.externalRecipes().getFirst();
        assertEquals("tacz:12g", product.id());
        var recipe = product.recipe();
        assertEquals(36, recipe.resultStackLimit());
        assertEquals(18, recipe.previewCount());
        var storage = new ArrayList<>(List.of(new Stack(Material.COPPER, 15, false), new Stack(Material.GUNPOWDER, 6, false),
                new Stack(null, 18, true), new Stack(Material.IRON_NUGGET, 17, false)));
        var missing = recipe.plan(storage);
        assertEquals(WorkbenchCrafting.Status.MISSING_MATERIALS, missing.status());
        storage.add(new Stack(Material.IRON_NUGGET, 1, false));
        var plan = recipe.plan(storage);
        assertEquals(WorkbenchCrafting.Status.READY, plan.status());
        assertArrayEquals(new int[]{15, 6, 0, 17, 1}, plan.take());
        assertArrayEquals(new int[]{0, 0, 18, 0, 0}, plan.put());
    }

    @Test
    void m107RequiresTheDeclaredScopeAndChargesAllFiveIngredients() throws IOException {
        put("sample", "data/tacz/index/guns/m107.json", "{\"data\":\"tacz:m107_data\"}");
        put("sample", "data/tacz/data/guns/m107_data.json",
                """
                {"ammo":"tacz:50bmg","ammo_amount":10,"bolt":"closed_bolt","fire_mode":["semi"],
                 "rpm":250,"allow_attachment_types":["scope"]}
                """);
        put("sample", "data/tacz/index/ammo/50bmg.json", "{\"stack_size\":30}");
        put("sample", "data/tacz/recipes/gun/m107.json",
                """
                {"type":"tacz:gun_smith_table_crafting","result":{"id":"tacz:m107","type":"gun",
                 "attachments":{"scope":"tacz:scope_contender"}},"materials":[
                 {"item":{"tag":"forge:gems/diamond"},"count":18},
                 {"item":{"tag":"forge:ingots/gold"},"count":64},
                 {"item":{"tag":"forge:ingots/netherite"},"count":3},
                 {"item":{"tag":"forge:ingots/iron"},"count":320},
                 {"item":{"tag":"forge:rods/blaze"},"count":5}]}
                """);

        var warnings = new ArrayList<String>();
        var missing = GunPackCatalog.load(packs, warnings::add);
        assertTrue(missing.externalRecipes().isEmpty());
        var existing = missing.externalGun("tacz:m107");
        assertNotNull(existing);
        String scopeIndex = "data/tacz/index/attachments/scope_contender.json";
        put("sample", scopeIndex, "{\"type\":\"stock\"}");
        assertTrue(GunPackCatalog.load(packs, warnings::add).externalRecipes().isEmpty());
        put("sample", scopeIndex, "{\"type\":\"scope\"}");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/m107.json", "[\"#tacz:scope_lowsight\"]");
        put("sample", "data/tacz/tacz_tags/attachments/scope_lowsight.json", "[\"tacz:scope_contender\"]");
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var product = catalog.externalRecipes().getFirst();
        assertEquals("tacz:scope_contender", product.recipe().defaultScope());
        assertTrue(catalog.allowsScope(product.gun(), "tacz:scope_contender"));
        assertTrue(catalog.factoryScope(product.gun(), "tacz:scope_contender"));
        assertEquals(existing.packRules, product.gun().packRules);
        assertEquals(List.of(new WorkbenchCrafting.Requirement(Material.BLAZE_ROD, 5)),
                product.recipe().extraMaterials());
        var storage = new ArrayList<>(List.of(new Stack(Material.DIAMOND, 18, false),
                new Stack(Material.GOLD, 64, false), new Stack(Material.NETHERITE, 3, false)));
        storage.addAll(java.util.Collections.nCopies(5, new Stack(Material.IRON, 64, false)));
        assertEquals(WorkbenchCrafting.Status.MISSING_MATERIALS, product.recipe().plan(storage).status());
        storage.add(new Stack(Material.BLAZE_ROD, 5, false));
        var accepted = product.recipe().plan(storage);
        assertEquals(WorkbenchCrafting.Status.READY, accepted.status());
        assertEquals(410, java.util.Arrays.stream(accepted.take()).sum());
        assertEquals(1, java.util.Arrays.stream(accepted.put()).sum());

        put("duplicate", scopeIndex, "{\"type\":\"scope\"}");
        var duplicate = GunPackCatalog.load(packs, warnings::add);
        assertTrue(duplicate.externalRecipes().isEmpty());
        assertNotNull(duplicate.resolveGun(existing.packId, existing.packRules));

        Files.delete(packs.resolve("duplicate").resolve(scopeIndex));
        Files.delete(packs.resolve("sample/data/tacz/recipes/gun/m107.json"));
        var withoutRecipe = GunPackCatalog.load(packs, message -> fail(message));
        var restored = withoutRecipe.resolveGun(existing.packId, existing.packRules);
        assertNotNull(restored);
        assertTrue(withoutRecipe.allowsScope(restored, GunPackCatalog.CONTENDER_ID));
        assertFalse(withoutRecipe.factoryScope(restored, GunPackCatalog.CONTENDER_ID));
    }

    @Test
    void m107UsesOfficialSniperTiersAndTheSameReloadScheduleAtEveryLevel() throws IOException {
        String dataPath = "data/tacz/data/guns/m107_data.json";
        var definition = """
                {"ammo":"tacz:50bmg","ammo_amount":10,"bolt":"closed_bolt","fire_mode":["semi"],"rpm":250,
                 "allow_attachment_types":["scope","extended_mag"],"extended_mag_ammo_amount":[12,14,20],
                 "reload":{"type":"magazine","feed":{"empty":4.30,"tactical":3.28},
                 "cooldown":{"empty":5.25,"tactical":4.35}}}
                """;
        put("sample", "data/tacz/index/guns/m107.json", "{\"data\":\"tacz:m107_data\"}");
        put("sample", dataPath, definition);
        put("sample", "data/tacz/index/ammo/50bmg.json", "{\"stack_size\":30}");
        String allowPath = "data/tacz/tacz_tags/attachments/allow_attachments/m107.json";
        put("sample", allowPath, "[\"#tacz:sniper_extended_mag\",\"tacz:extended_mag_1\"]");
        put("sample", "data/tacz/tacz_tags/attachments/sniper_extended_mag.json", """
                ["tacz:sniper_extended_mag_1","tacz:sniper_extended_mag_2","tacz:sniper_extended_mag_3"]
                """);
        for (int level = 1; level <= 3; level++) {
            String part = "sniper_extended_mag_" + level;
            put("sample", "data/tacz/index/attachments/" + part + ".json",
                    "{\"type\":\"extended_mag\",\"data\":\"tacz:" + part + "_data\"}");
            put("sample", "data/tacz/data/attachments/" + part + "_data.json", "{\"extended_mag_level\":" + level + "}");
        }

        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var gun = catalog.resolveGun(GunPackCatalog.M107_ID, "1/tacz:50bmg/30/10/5");
        assertNotNull(gun);
        assertEquals(new ExtendedMagazine.Timing(66, 87, 86, 105),
                new ExtendedMagazine.Timing(gun.tacticalFeed, gun.tacticalReady, gun.emptyFeed, gun.emptyReady));
        assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.LEVEL_1));
        var parts = List.of(ExtendedMagazine.Part.SNIPER_LEVEL_1, ExtendedMagazine.Part.SNIPER_LEVEL_2,
                ExtendedMagazine.Part.SNIPER_LEVEL_3);
        assertEquals(List.of(12, 14, 20), parts.stream().map(part -> catalog.extendedMagazine(gun, part).capacity()).toList());
        for (var part : parts) {
            var profile = catalog.extendedMagazine(gun, part);
            assertEquals(new ExtendedMagazine.Timing(66, 87, 86, 105), profile.timing());
            var empty = gun.craftItem().exchangeMagazine(profile);
            var loaded = empty.load(profile.capacity());
            assertEquals(profile.capacity() - 1, loaded.magazine());
            assertTrue(loaded.chambered());
            assertEquals(profile.capacity(), loaded.load(1).magazine());
            assertTrue(loaded.exchangeMagazine(null).chambered());
        }
        put("sample", dataPath, definition.replace("[12,14,20]", "[12,14,19]"));
        var wrongCapacity = GunPackCatalog.load(packs, ignored -> {});
        assertNull(wrongCapacity.extendedMagazine(gun, ExtendedMagazine.Part.SNIPER_LEVEL_3));
        put("sample", dataPath, definition);
        put("sample", allowPath, "[\"tacz:extended_mag_1\"]");
        assertFalse(GunPackCatalog.load(packs, ignored -> {}).hasMagazineSlot(gun));
    }

    @Test
    void standaloneContenderRequiresTheOfficialRecipeAndUsableScopeData() throws IOException {
        String index = "data/tacz/index/attachments/scope_contender.json";
        String recipe = "data/tacz/recipes/attachments/scope_contender.json";
        String data = "data/tacz/data/attachments/scope_contender_data.json";
        String definition = """
                {"type":"tacz:gun_smith_table_crafting","materials":[
                 {"item":{"tag":"forge:ingots/iron"},"count":10},
                 {"item":{"tag":"forge:gems/amethyst"},"count":2}],
                 "result":{"type":"attachment","id":"tacz:scope_contender"}}
                """;
        put("sample", "data/example/index/guns/trainer.json", "{\"data\":\"example:trainer\"}");
        put("sample", "data/example/data/guns/trainer.json", """
                {"ammo":"tacz:9mm","ammo_amount":6,"bolt":"closed_bolt","fire_mode":["semi"],"allow_attachment_types":["scope"]}
                """);
        put("sample", index, "{\"type\":\"scope\",\"data\":\"tacz:scope_contender_data\"}");
        put("sample", recipe, definition);
        assertFalse(GunPackCatalog.load(packs, message -> fail(message)).hasPackRecipe(WorkbenchCrafting.CONTENDER_SCOPE));
        put("sample", data, "{}");
        assertFalse(GunPackCatalog.load(packs, message -> fail(message)).hasPackRecipe(WorkbenchCrafting.CONTENDER_SCOPE));
        put("sample", "data/example/tacz_tags/attachments/allow_attachments/trainer.json", "[\"tacz:scope_contender\"]");

        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var entry = WorkbenchCrafting.CONTENDER_SCOPE;
        assertTrue(catalog.hasPackRecipe(entry));
        assertTrue(catalog.allowsScope(catalog.externalGun("example:trainer"), GunPackCatalog.CONTENDER_ID));
        assertFalse(catalog.factoryScope(catalog.externalGun("example:trainer"), GunPackCatalog.CONTENDER_ID));
        var selection = new WorkbenchSelection(WorkbenchCrafting.EXP3, ignored -> true, catalog, false);
        for (int i = 0; i < 3; i++) {
            UUID token = UUID.fromString(selection.markers().get(1).substring(CraftClick.MARKER.length()));
            assertEquals(WorkbenchSelection.Action.SELECT, selection.accept(token));
        }
        assertSame(entry, selection.recipe());
        assertEquals(WorkbenchSelection.ATTACHMENT_PREVIEW_MARKER + GunPackCatalog.CONTENDER_ID, selection.markers().get(2));
        assertEquals(new WorkbenchCrafting.Recipe(List.of(new WorkbenchCrafting.Requirement(Material.IRON, 10),
                new WorkbenchCrafting.Requirement(Material.AMETHYST, 2)), 1, 1), selection.product().recipe());

        put("sample", recipe, definition.replace("\"count\":2", "\"count\":1"));
        var warnings = new ArrayList<String>();
        var mismatch = GunPackCatalog.load(packs, warnings::add);
        assertFalse(mismatch.hasPackRecipe(entry));
        assertTrue(mismatch.allowsScope(mismatch.externalGun("example:trainer"), GunPackCatalog.CONTENDER_ID));
        assertTrue(warnings.stream().anyMatch(message -> message.contains("ten iron ingots and two amethyst shards")));
    }

    @Test
    void sight552RequiresAVerifiedDirectHostAndTheOfficialRecipe() throws IOException {
        String tag = "data/tacz/tacz_tags/attachments/allow_attachments/m107.json";
        String recipe = "data/tacz/recipes/attachments/sight_552.json";
        String definition = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"tacz:sight_552"},"materials":[
                 {"item":{"tag":"forge:ingots/iron"},"count":12},{"item":{"tag":"forge:ingots/gold"},"count":5},
                 {"item":{"tag":"forge:dusts/redstone"},"count":6},{"item":{"tag":"forge:glass"},"count":4}]}
                """;
        put("sample", "data/tacz/index/ammo/50bmg.json", "{\"stack_size\":30}");
        put("sample", "data/tacz/index/guns/m107.json", "{\"data\":\"tacz:m107_data\"}");
        put("sample", "data/tacz/data/guns/m107_data.json", """
                {"ammo":"tacz:50bmg","ammo_amount":10,"bolt":"closed_bolt","fire_mode":["semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("sample", "data/tacz/index/attachments/sight_exp3.json", "{\"type\":\"scope\"}");
        put("sample", "data/tacz/index/attachments/sight_552.json", "{\"type\":\"scope\",\"data\":\"tacz:sight_552_data\"}");
        put("sample", tag, "[\"tacz:sight_exp3\",\"#tacz:adapter/example\"]");
        put("sample", "data/tacz/tacz_tags/attachments/adapter/example.json", "[\"tacz:sight_552\"]");
        put("sample", recipe, definition);
        assertFalse(GunPackCatalog.load(packs, message -> fail(message)).hasPackRecipe(WorkbenchCrafting.SIGHT_552));
        put("sample", "data/tacz/data/attachments/sight_552_data.json", "{}");
        assertFalse(GunPackCatalog.load(packs, message -> fail(message)).hasPackRecipe(WorkbenchCrafting.SIGHT_552));
        put("sample", tag, "[\"tacz:sight_exp3\",\"tacz:sight_552\"]");

        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var gun = catalog.externalGun(GunPackCatalog.M107_ID);
        assertTrue(catalog.allowsScope(gun, GunPackCatalog.SIGHT_552_ID));
        assertTrue(catalog.allowsScope(gun, GunType.M4A1_OPTIC_ID));
        assertFalse(catalog.allowsScope(GunType.M4A1, GunPackCatalog.SIGHT_552_ID));
        put("sample", "data/tacz/index/guns/m4a1.json", "{\"data\":\"tacz:m4a1_data\"}");
        put("sample", "data/tacz/data/guns/m4a1_data.json", "{\"ammo\":\"tacz:556x45\",\"ammo_amount\":30,\"bolt\":\"closed_bolt\",\"fire_mode\":[\"auto\",\"semi\"],\"allow_attachment_types\":[\"scope\"]}");
        String m4Tag = "data/tacz/tacz_tags/attachments/allow_attachments/m4a1.json";
        assertFalse(GunPackCatalog.load(packs, message -> fail(message)).allowsScope(GunType.M4A1, GunPackCatalog.SIGHT_552_ID));
        put("sample", m4Tag, "[\"tacz:sight_exp3\",\"#tacz:adapter/example\"]");
        assertFalse(GunPackCatalog.load(packs, message -> fail(message)).allowsScope(GunType.M4A1, GunPackCatalog.SIGHT_552_ID));
        put("sample", m4Tag, "[\"tacz:sight_exp3\",\"tacz:sight_552\"]");
        var withM4 = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(withM4.allowsScope(GunType.M4A1, GunPackCatalog.SIGHT_552_ID));
        assertFalse(withM4.allowsScope(GunType.M4A1, GunType.M4A1_OPTIC_ID));
        assertFalse(withM4.factoryScope(GunType.M4A1, GunPackCatalog.SIGHT_552_ID));
        assertFalse(catalog.factoryScope(gun, GunPackCatalog.SIGHT_552_ID));
        assertTrue(catalog.hasPackRecipe(WorkbenchCrafting.SIGHT_552));
        assertEquals(new WorkbenchCrafting.Recipe(List.of(new WorkbenchCrafting.Requirement(Material.IRON, 12),
                new WorkbenchCrafting.Requirement(Material.GOLD, 5), new WorkbenchCrafting.Requirement(Material.REDSTONE, 6),
                new WorkbenchCrafting.Requirement(Material.GLASS, 4)), 1, 1), catalog.recipe(WorkbenchCrafting.SIGHT_552));

        put("sample", recipe, definition.replace("\"count\":4", "\"count\":3"));
        var warnings = new ArrayList<String>();
        var mismatch = GunPackCatalog.load(packs, warnings::add);
        assertFalse(mismatch.hasPackRecipe(WorkbenchCrafting.SIGHT_552));
        assertTrue(mismatch.allowsScope(mismatch.externalGun(GunPackCatalog.M107_ID), GunPackCatalog.SIGHT_552_ID));
        assertTrue(warnings.stream().anyMatch(message -> message.contains("552 recipe differs")));
    }


    @Test
    void standardSightsCheckTheirOwnDataAndDirectTagsOnBuiltInHosts() throws IOException {
        String root = "data/tacz/";
        String tags = root + "tacz_tags/attachments/";
        for (String host : List.of("hk416d", "deagle", "m4a1", "glock_17")) {
            put("sample", root + "index/guns/" + host + ".json", "{\"data\":\"tacz:" + host + "_data\"}");
            put("sample", root + "data/guns/" + host + "_data.json", """
                    {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                     "allow_attachment_types":["scope"]}
                    """);
            put("sample", tags + "allow_attachments/" + host + ".json", "[\"#tacz:standard\"]");
        }
        var addedSights = List.of(GunPackCatalog.SIGHT_1P87_ID, GunPackCatalog.SIGHT_COYOTE_ID,
                GunPackCatalog.SIGHT_OKP7_ID, GunPackCatalog.SIGHT_SRS_02_ID, GunPackCatalog.SIGHT_APM4S_ID, GunPackCatalog.SIGHT_UH1_ID);
        var ids = new ArrayList<>(List.of(GunType.M4A1_OPTIC_ID, GunPackCatalog.SIGHT_552_ID, GunPackCatalog.SIGHT_T2_ID));
        ids.addAll(addedSights);
        for (String id : ids) {
            String name = id.substring(5);
            put("sample", root + "index/attachments/" + name + ".json",
                    "{\"type\":\"scope\",\"data\":\"tacz:" + name + "_data\"}");
            put("sample", root + "data/attachments/" + name + "_data.json", "{}");
        }
        put("sample", tags + "standard.json", "[\"" + String.join("\",\"", ids) + "\"]");
        var catalog = GunPackCatalog.load(packs, message -> {});
        for (String id : ids) {
            assertTrue(catalog.allowsScope(GunType.HK416D, id));
            assertTrue(catalog.allowsScope(GunType.DEAGLE, id));
            assertFalse(catalog.allowsScope(GunType.GLOCK_17, id));
        }
        assertFalse(catalog.allowsScope(GunType.M4A1, GunType.M4A1_OPTIC_ID));
        assertTrue(catalog.allowsScope(GunType.M4A1, GunPackCatalog.SIGHT_552_ID));

        put("sample", tags + "adapter/demo.json", """
                ["tacz:sight_exp3","tacz:sight_552","tacz:sight_1p87","tacz:sight_apm4s"]
                """);
        put("sample", tags + "allow_attachments/hk416d.json", """
                ["#tacz:adapter/demo","tacz:sight_t2","tacz:sight_coyote","tacz:sight_uh1"]
                """);
        Files.delete(packs.resolve("sample/" + root + "data/attachments/sight_exp3_data.json"));
        var incomplete = GunPackCatalog.load(packs, message -> {});
        assertFalse(incomplete.knowsScope(GunType.M4A1_OPTIC_ID));
        assertFalse(incomplete.allowsScope(GunType.DEAGLE, GunType.M4A1_OPTIC_ID));
        assertTrue(incomplete.allowsScope(GunType.DEAGLE, GunPackCatalog.SIGHT_552_ID));
        assertFalse(incomplete.allowsScope(GunType.HK416D, GunPackCatalog.SIGHT_552_ID));
        assertTrue(incomplete.allowsScope(GunType.HK416D, GunPackCatalog.SIGHT_T2_ID));
        for (String id : addedSights) {
            assertTrue(incomplete.allowsScope(GunType.DEAGLE, id));
            assertTrue(incomplete.allowsScope(GunType.M4A1, id));
        }
        assertFalse(incomplete.allowsScope(GunType.HK416D, GunPackCatalog.SIGHT_1P87_ID));
        assertTrue(incomplete.allowsScope(GunType.HK416D, GunPackCatalog.SIGHT_COYOTE_ID));
        assertFalse(incomplete.allowsScope(GunType.HK416D, GunPackCatalog.SIGHT_APM4S_ID));
        assertTrue(incomplete.allowsScope(GunType.HK416D, GunPackCatalog.SIGHT_UH1_ID));
        assertFalse(GunPackCatalog.usesStandardSightReticle(GunPackCatalog.SIGHT_APM4S_ID));
        assertFalse(GunPackCatalog.usesStandardSightReticle(GunPackCatalog.SIGHT_UH1_ID));
        assertTrue(GunPackCatalog.usesStandardSightReticle(GunPackCatalog.SIGHT_SRS_02_ID));

        Files.delete(packs.resolve("sample/" + root + "data/attachments/sight_apm4s_data.json"));
        var missingApm4s = GunPackCatalog.load(packs, message -> {});
        assertFalse(missingApm4s.allowsScope(GunType.DEAGLE, GunPackCatalog.SIGHT_APM4S_ID));
        assertTrue(missingApm4s.allowsScope(GunType.DEAGLE, GunPackCatalog.SIGHT_UH1_ID));
    }

    @Test
    void t2RequiresItsOwnDirectTagAndExactRecipe() throws IOException {
        put("sample", "data/tacz/index/ammo/50bmg.json", "{\"stack_size\":30}");
        put("sample", "data/tacz/index/guns/m107.json", "{\"data\":\"tacz:m107_data\"}");
        put("sample", "data/tacz/data/guns/m107_data.json", """
                {"ammo":"tacz:50bmg","ammo_amount":10,"bolt":"closed_bolt","fire_mode":["semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("sample", "data/tacz/index/attachments/sight_exp3.json", "{\"type\":\"scope\"}");
        put("sample", "data/tacz/index/attachments/sight_552.json", "{\"type\":\"scope\",\"data\":\"tacz:sight_552_data\"}");
        put("sample", "data/tacz/data/attachments/sight_552_data.json", "{}");
        put("sample", "data/tacz/index/attachments/sight_t2.json", "{\"type\":\"scope\",\"data\":\"tacz:sight_t2_data\"}");
        put("sample", "data/tacz/data/attachments/sight_t2_data.json", "{}");
        put("sample", "data/tacz/tacz_tags/attachments/adapter/example.json", "[\"tacz:sight_t2\"]");
        String directTag = "data/tacz/tacz_tags/attachments/allow_attachments/m107.json";
        put("sample", directTag, "[\"tacz:sight_exp3\",\"tacz:sight_552\",\"#tacz:adapter/example\"]");
        String recipe = "data/tacz/recipes/attachments/sight_t2.json";
        String definition = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"tacz:sight_t2"},"materials":[
                 {"item":{"tag":"forge:ingots/iron"},"count":6},{"item":{"tag":"forge:dusts/redstone"}},
                 {"item":{"tag":"forge:glass"}}]}
                """;
        put("sample", recipe, definition);

        var adapterOnly = GunPackCatalog.load(packs, message -> fail(message));
        var m107 = adapterOnly.externalGun(GunPackCatalog.M107_ID);
        assertTrue(adapterOnly.allowsScope(m107, GunPackCatalog.SIGHT_552_ID));
        assertFalse(adapterOnly.allowsScope(m107, GunPackCatalog.SIGHT_T2_ID));
        assertFalse(adapterOnly.hasPackRecipe(WorkbenchCrafting.SIGHT_T2));
        put("sample", directTag, "[\"tacz:sight_exp3\",\"tacz:sight_552\",\"tacz:sight_t2\"]");

        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(catalog.allowsScope(catalog.externalGun(GunPackCatalog.M107_ID), GunPackCatalog.SIGHT_T2_ID));
        assertFalse(catalog.allowsScope(GunType.M4A1, GunPackCatalog.SIGHT_T2_ID));
        assertEquals(new WorkbenchCrafting.Recipe(List.of(new WorkbenchCrafting.Requirement(Material.IRON, 6),
                new WorkbenchCrafting.Requirement(Material.REDSTONE, 1), new WorkbenchCrafting.Requirement(Material.GLASS, 1)),
                1, 1), catalog.recipe(WorkbenchCrafting.SIGHT_T2));
        put("sample", recipe, definition.replace("\"count\":6", "\"count\":7"));
        var warnings = new ArrayList<String>();
        assertFalse(GunPackCatalog.load(packs, warnings::add).hasPackRecipe(WorkbenchCrafting.SIGHT_T2));
        assertTrue(warnings.stream().anyMatch(message -> message.contains("T2 recipe differs")));
    }

    @Test
    void identicalRedDotIngredientsDoNotShareRecipesOrAllowTags() throws IOException {
        put("sample", "data/tacz/index/ammo/50bmg.json", "{\"stack_size\":30}");
        put("sample", "data/tacz/index/guns/m107.json", "{\"data\":\"tacz:m107_data\"}");
        put("sample", "data/tacz/data/guns/m107_data.json", """
                {"ammo":"tacz:50bmg","ammo_amount":10,"bolt":"closed_bolt","fire_mode":["semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("sample", "data/tacz/index/attachments/sight_exp3.json", "{\"type\":\"scope\"}");
        String allow = "data/tacz/tacz_tags/attachments/allow_attachments/m107.json";
        String adapter = "data/tacz/tacz_tags/attachments/adapter/test.json";
        String direct = "[\"tacz:sight_exp3\",\"tacz:sight_1p87\",\"tacz:sight_coyote\"]";
        put("sample", allow, direct);
        String recipe = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"tacz:%s"},"materials":[
                 {"item":{"tag":"forge:ingots/iron"},"count":8},{"item":{"tag":"forge:dusts/redstone"},"count":4},
                 {"item":{"tag":"forge:glass"},"count":2}]}
                """;
        for (String name : List.of("sight_1p87", "sight_coyote")) {
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"scope\",\"data\":\"tacz:" + name + "_data\"}");
            put("sample", "data/tacz/data/attachments/" + name + "_data.json", "{}");
            put("sample", "data/tacz/recipes/attachments/" + name + ".json", recipe.formatted(name));
        }

        var both = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(both.hasPackRecipe(WorkbenchCrafting.SIGHT_1P87));
        assertTrue(both.hasPackRecipe(WorkbenchCrafting.SIGHT_COYOTE));
        assertEquals(both.recipe(WorkbenchCrafting.SIGHT_1P87), both.recipe(WorkbenchCrafting.SIGHT_COYOTE));
        assertNotEquals(both.product(WorkbenchCrafting.SIGHT_1P87).id(), both.product(WorkbenchCrafting.SIGHT_COYOTE).id());
        for (var pair : List.of(List.of(WorkbenchCrafting.SIGHT_1P87, WorkbenchCrafting.SIGHT_COYOTE),
                List.of(WorkbenchCrafting.SIGHT_COYOTE, WorkbenchCrafting.SIGHT_1P87))) {
            var excluded = pair.getFirst();
            var kept = pair.getLast();
            put("sample", adapter, "[\"" + excluded.packScopeId() + "\"]");
            put("sample", allow, direct.replace(excluded.packScopeId(), "#tacz:adapter/test"));
            var adapterOnly = GunPackCatalog.load(packs, message -> fail(message));
            assertFalse(adapterOnly.hasPackRecipe(excluded));
            assertFalse(adapterOnly.allowsScope(adapterOnly.externalGun(GunPackCatalog.M107_ID), excluded.packScopeId()));
            assertTrue(adapterOnly.hasPackRecipe(kept));
            assertTrue(adapterOnly.allowsScope(adapterOnly.externalGun(GunPackCatalog.M107_ID), kept.packScopeId()));
        }

        put("sample", allow, direct);
        put("sample", "data/tacz/index/attachments/sight_1p87.json", "{\"type\":\"stock\"}");
        var wrongType = GunPackCatalog.load(packs, message -> fail(message));
        assertFalse(wrongType.hasPackRecipe(WorkbenchCrafting.SIGHT_1P87));
        assertTrue(wrongType.hasPackRecipe(WorkbenchCrafting.SIGHT_COYOTE));
        put("sample", "data/tacz/index/attachments/sight_1p87.json",
                "{\"type\":\"scope\",\"data\":\"tacz:sight_1p87_data\"}");
        put("sample", "data/tacz/recipes/attachments/sight_coyote.json", recipe.formatted("sight_coyote").replace("\"count\":8", "\"count\":9"));
        var wrongRecipe = GunPackCatalog.load(packs, ignored -> {});
        assertTrue(wrongRecipe.hasPackRecipe(WorkbenchCrafting.SIGHT_1P87));
        assertFalse(wrongRecipe.hasPackRecipe(WorkbenchCrafting.SIGHT_COYOTE));
        assertTrue(wrongRecipe.allowsScope(wrongRecipe.externalGun(GunPackCatalog.M107_ID), GunPackCatalog.SIGHT_COYOTE_ID));
    }

    @Test
    void okpAndSrsEachRequireTheirExactRecipeAndDirectTag() throws IOException {
        put("sample", "data/tacz/index/ammo/50bmg.json", "{\"stack_size\":30}");
        put("sample", "data/tacz/index/guns/m107.json", "{\"data\":\"tacz:m107_data\"}");
        put("sample", "data/tacz/data/guns/m107_data.json", """
                {"ammo":"tacz:50bmg","ammo_amount":10,"bolt":"closed_bolt","fire_mode":["semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("sample", "data/tacz/index/attachments/sight_exp3.json", "{\"type\":\"scope\"}");
        String allow = "data/tacz/tacz_tags/attachments/allow_attachments/m107.json";
        String direct = "[\"tacz:sight_exp3\",\"tacz:sight_okp7\",\"tacz:sight_srs_02\"]";
        put("sample", allow, direct);
        String recipe = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"tacz:%s"},"materials":[
                 {"item":{"tag":"forge:ingots/iron"},"count":%d},{"item":{"tag":"forge:dusts/redstone"},"count":%d},
                 {"item":{"tag":"forge:glass"},"count":2}]}
                """;
        for (String name : List.of("sight_okp7", "sight_srs_02")) {
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"scope\",\"data\":\"tacz:" + name + "_data\"}");
            put("sample", "data/tacz/data/attachments/" + name + "_data.json", "{}");
        }
        put("sample", "data/tacz/recipes/attachments/sight_okp7.json", recipe.formatted("sight_okp7", 4, 4));
        put("sample", "data/tacz/recipes/attachments/sight_srs_02.json", recipe.formatted("sight_srs_02", 6, 2));
        var both = GunPackCatalog.load(packs, message -> fail(message));
        assertEquals(List.of(new WorkbenchCrafting.Requirement(Material.IRON, 4),
                new WorkbenchCrafting.Requirement(Material.REDSTONE, 4), new WorkbenchCrafting.Requirement(Material.GLASS, 2)),
                both.recipe(WorkbenchCrafting.SIGHT_OKP7).materials());
        assertEquals(List.of(new WorkbenchCrafting.Requirement(Material.IRON, 6),
                new WorkbenchCrafting.Requirement(Material.REDSTONE, 2), new WorkbenchCrafting.Requirement(Material.GLASS, 2)),
                both.recipe(WorkbenchCrafting.SIGHT_SRS_02).materials());

        for (var pair : List.of(List.of(WorkbenchCrafting.SIGHT_OKP7, WorkbenchCrafting.SIGHT_SRS_02),
                List.of(WorkbenchCrafting.SIGHT_SRS_02, WorkbenchCrafting.SIGHT_OKP7))) {
            var excluded = pair.getFirst();
            var kept = pair.getLast();
            put("sample", allow, direct.replace(excluded.packScopeId(), "#tacz:adapter/test"));
            put("sample", "data/tacz/tacz_tags/attachments/adapter/test.json", "[\"" + excluded.packScopeId() + "\"]");
            var adapterOnly = GunPackCatalog.load(packs, message -> fail(message));
            assertFalse(adapterOnly.hasPackRecipe(excluded));
            assertFalse(adapterOnly.allowsScope(adapterOnly.externalGun(GunPackCatalog.M107_ID), excluded.packScopeId()));
            assertTrue(adapterOnly.hasPackRecipe(kept));
        }
        put("sample", allow, direct);
        put("sample", "data/tacz/recipes/attachments/sight_okp7.json", recipe.formatted("sight_okp7", 6, 2));
        var warnings = new ArrayList<String>();
        var copiedRecipe = GunPackCatalog.load(packs, warnings::add);
        assertFalse(copiedRecipe.hasPackRecipe(WorkbenchCrafting.SIGHT_OKP7));
        assertTrue(copiedRecipe.hasPackRecipe(WorkbenchCrafting.SIGHT_SRS_02));
        assertTrue(warnings.stream().anyMatch(message -> message.contains("OKP-7 recipe differs")));
    }

    @Test
    void apm4sAndSrsKeepIndependentIdentitiesWithIdenticalIngredients() throws IOException {
        put("sample", "data/tacz/index/guns/m4a1.json", "{\"data\":\"tacz:m4a1_data\"}");
        put("sample", "data/tacz/data/guns/m4a1_data.json", """
                {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                 "allow_attachment_types":["scope"]}
                """);
        String allow = "data/tacz/tacz_tags/attachments/allow_attachments/m4a1.json";
        String direct = "[\"tacz:sight_apm4s\",\"tacz:sight_srs_02\"]";
        put("sample", allow, direct);
        String recipe = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"tacz:%s"},"materials":[
                 {"item":{"tag":"forge:ingots/iron"},"count":6},{"item":{"tag":"forge:dusts/redstone"},"count":2},
                 {"item":{"tag":"forge:glass"},"count":2}]}
                """;
        for (String name : List.of("sight_apm4s", "sight_srs_02")) {
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"scope\",\"data\":\"tacz:" + name + "_data\"}");
            put("sample", "data/tacz/data/attachments/" + name + "_data.json", "{}");
            put("sample", "data/tacz/recipes/attachments/" + name + ".json", recipe.formatted(name));
        }

        var apm = WorkbenchCrafting.SIGHT_APM4S;
        var srs = WorkbenchCrafting.SIGHT_SRS_02;
        var both = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(both.hasPackRecipe(apm));
        assertTrue(both.hasPackRecipe(srs));
        assertEquals(both.recipe(apm), both.recipe(srs));
        assertNotEquals(both.product(apm).id(), both.product(srs).id());
        put("sample", allow, direct.replace(apm.packScopeId(), "#tacz:adapter/test"));
        put("sample", "data/tacz/tacz_tags/attachments/adapter/test.json", "[\"" + apm.packScopeId() + "\"]");
        var adapterOnly = GunPackCatalog.load(packs, message -> fail(message));
        assertFalse(adapterOnly.hasPackRecipe(apm));
        assertFalse(adapterOnly.allowsScope(GunType.M4A1, apm.packScopeId()));
        assertTrue(adapterOnly.hasPackRecipe(srs));

        put("sample", allow, direct);
        put("sample", "data/tacz/index/attachments/sight_srs_02.json", "{\"type\":\"stock\"}");
        var wrongType = GunPackCatalog.load(packs, message -> fail(message));
        assertFalse(wrongType.hasPackRecipe(srs));
        assertTrue(wrongType.hasPackRecipe(apm));
        assertTrue(wrongType.allowsScope(GunType.M4A1, apm.packScopeId()));
    }

    @Test
    void acogRecipeRequiresOfficialIngredientsAndADirectScopeTag() throws IOException {
        put("sample", "data/tacz/index/guns/m4a1.json", "{\"data\":\"tacz:m4a1_data\"}");
        put("sample", "data/tacz/data/guns/m4a1_data.json", """
                {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                 "allow_attachment_types":["scope"]}
                """);
        String allow = "data/tacz/tacz_tags/attachments/allow_attachments/m4a1.json";
        String item = "tacz:scope_acog_ta31";
        put("sample", allow, "[\"" + item + "\"]");
        put("sample", "data/tacz/index/attachments/scope_acog_ta31.json", "{\"type\":\"scope\",\"data\":\"tacz:ta31_data\"}");
        put("sample", "data/tacz/data/attachments/ta31_data.json", "{}");
        String path = "data/tacz/recipes/attachments/scope_acog_ta31.json";
        String recipe = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"tacz:scope_acog_ta31"},
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":10},
                 {"item":{"tag":"forge:gems/amethyst"},"count":3},{"item":{"tag":"forge:dusts/redstone"},"count":8}]}
                """;
        put("sample", path, recipe);
        var entry = WorkbenchCrafting.ACOG_TA31;
        var valid = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(valid.hasPackRecipe(entry));
        assertTrue(valid.allowsScope(GunType.M4A1, item));
        put("sample", allow, "[\"#tacz:adapter/test\"]");
        put("sample", "data/tacz/tacz_tags/attachments/adapter/test.json", "[\"" + item + "\"]");
        var adapterOnly = GunPackCatalog.load(packs, message -> {});
        assertFalse(adapterOnly.hasPackRecipe(entry));
        assertFalse(adapterOnly.allowsScope(GunType.M4A1, item));
        put("sample", allow, "[\"" + item + "\"]");
        put("sample", path, recipe.replace("\"count\":8", "\"count\":7"));
        assertFalse(GunPackCatalog.load(packs, message -> {}).hasPackRecipe(entry));
    }

    @Test
    void keepsQmk152C79AndTa31RecipesIndependent() throws IOException {
        put("sample", "data/tacz/index/guns/m4a1.json", "{\"data\":\"tacz:m4a1_data\"}");
        put("sample", "data/tacz/data/guns/m4a1_data.json", """
                {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/m4a1.json",
                "[\"tacz:scope_acog_ta31\",\"tacz:scope_c79\",\"tacz:scope_qmk152\"]");
        String recipe = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"tacz:%s"},
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":10},
                 {"item":{"tag":"forge:gems/amethyst"},"count":3},{"item":{"tag":"forge:dusts/redstone"},"count":8}]}
                """;
        String qmkRecipe = recipe.formatted("scope_qmk152")
                .replace("\"count\":10", "\"count\":12").replace("\"count\":8", "\"count\":10")
                .replace("\"count\":3", "\"count\":8");
        for (String name : List.of("scope_c79", "scope_acog_ta31", "scope_qmk152")) {
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"scope\",\"data\":\"tacz:" + name + "_data\"}");
            put("sample", "data/tacz/data/attachments/" + name + "_data.json", "{}");
            put("sample", "data/tacz/recipes/attachments/" + name + ".json",
                    name.equals("scope_qmk152") ? qmkRecipe : recipe.formatted(name));
        }
        var c79 = WorkbenchCrafting.C79;
        var ta31 = WorkbenchCrafting.ACOG_TA31;
        var qmk = WorkbenchCrafting.QMK152;
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(catalog.hasPackRecipe(c79));
        assertTrue(catalog.hasPackRecipe(ta31));
        assertEquals(catalog.recipe(c79), catalog.recipe(ta31));
        assertNotEquals(catalog.product(c79).id(), catalog.product(ta31).id());
        assertEquals("tacz:scope_qmk152", catalog.product(qmk).builtIn().packScopeId());
        assertNotEquals(catalog.product(c79).id(), catalog.product(qmk).id());
        assertNotEquals(catalog.recipe(c79), catalog.recipe(qmk));
        put("sample", "data/tacz/index/attachments/scope_c79.json", "{\"type\":\"stock\"}");
        var withoutC79 = GunPackCatalog.load(packs, message -> {});
        assertFalse(withoutC79.hasPackRecipe(c79));
        assertFalse(withoutC79.allowsScope(GunType.M4A1, c79.packScopeId()));
        assertTrue(withoutC79.hasPackRecipe(ta31));
        assertTrue(withoutC79.allowsScope(GunType.M4A1, ta31.packScopeId()));
        assertTrue(withoutC79.hasPackRecipe(qmk));
        assertTrue(withoutC79.allowsScope(GunType.M4A1, qmk.packScopeId()));
        put("sample", "data/tacz/recipes/attachments/scope_qmk152.json", recipe.formatted("scope_qmk152"));
        var withWrongQmkRecipe = GunPackCatalog.load(packs, message -> {});
        assertFalse(withWrongQmkRecipe.hasPackRecipe(qmk));
        assertTrue(withWrongQmkRecipe.hasPackRecipe(ta31));
    }

    @Test
    void mediumScopesRequireEachGunsDirectTagAndScopeSlot() throws IOException {
        String tags = "data/tacz/tacz_tags/attachments/";
        var scopes = List.of(GunPackCatalog.ACOG_TA31_ID, GunPackCatalog.C79_ID, GunPackCatalog.QMK152_ID,
                GunPackCatalog.ELCAN_ID, GunPackCatalog.HAMR_ID, GunPackCatalog.LPVO_ID, GunPackCatalog.VUDU_ID, GunPackCatalog.AMG_10_ID, GunPackCatalog.XM157_ID, GunPackCatalog.REAP_IR_ID);
        for (String scope : scopes) {
            String name = scope.substring(5);
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"scope\",\"data\":\"tacz:" + name + "_data\"}");
            put("sample", "data/tacz/data/attachments/" + name + "_data.json", "{}");
        }
        for (String gun : List.of("hk416d", "deagle")) {
            put("sample", "data/tacz/index/guns/" + gun + ".json", "{\"data\":\"tacz:" + gun + "_data\"}");
            put("sample", "data/tacz/data/guns/" + gun + "_data.json", """
                    {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt",
                     "fire_mode":["auto","semi"],"allow_attachment_types":["scope"]}
                    """);
            put("sample", tags + "allow_attachments/" + gun + ".json", "[\"#tacz:medium\"]");
        }
        String direct = "[\"" + String.join("\",\"", scopes) + "\"]";
        put("sample", tags + "medium.json", direct);
        var catalog = GunPackCatalog.load(packs, message -> {});
        for (String id : scopes) {
            assertTrue(catalog.allowsScope(GunType.HK416D, id));
            assertFalse(catalog.allowsScope(GunType.DEAGLE, id));
        }

        put("sample", tags + "adapter/medium.json", direct);
        put("sample", tags + "allow_attachments/hk416d.json",
                "[\"#tacz:adapter/medium\",\"tacz:scope_c79\"]");
        var mixed = GunPackCatalog.load(packs, message -> {});
        assertFalse(mixed.allowsScope(GunType.HK416D, GunPackCatalog.ACOG_TA31_ID));
        assertTrue(mixed.allowsScope(GunType.HK416D, GunPackCatalog.C79_ID));
        assertFalse(mixed.allowsScope(GunType.HK416D, GunPackCatalog.QMK152_ID));
        assertFalse(mixed.allowsScope(GunType.HK416D, GunPackCatalog.ELCAN_ID));
        assertFalse(mixed.allowsScope(GunType.HK416D, GunPackCatalog.HAMR_ID));
        assertFalse(mixed.allowsScope(GunType.HK416D, GunPackCatalog.LPVO_ID));
        assertFalse(mixed.allowsScope(GunType.HK416D, GunPackCatalog.VUDU_ID));
        assertFalse(mixed.allowsScope(GunType.HK416D, GunPackCatalog.AMG_10_ID));
        assertFalse(mixed.allowsScope(GunType.HK416D, GunPackCatalog.XM157_ID));
        assertFalse(mixed.allowsScope(GunType.HK416D, GunPackCatalog.REAP_IR_ID));

        put("sample", "data/tacz/data/guns/hk416d_data.json", """
                {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt",
                 "fire_mode":["auto","semi"],"allow_attachment_types":["stock"]}
                """);
        assertFalse(GunPackCatalog.load(packs, message -> {}).allowsScope(GunType.HK416D, GunPackCatalog.C79_ID));
    }

    @Test
    void elcanRecipeUsesItsOwnDefinitionAndIngredientCounts() throws IOException {
        verifiesMediumScopeRecipe(WorkbenchCrafting.ELCAN, 16, 5, 10, 0);
    }

    @Test
    void hamrRecipeUsesItsOwnDefinitionAndIngredientCounts() throws IOException {
        verifiesMediumScopeRecipe(WorkbenchCrafting.HAMR, 18, 4, 10, 0);
    }

    @Test
    void lpvoRecipeUsesItsOwnDefinitionAndIngredientCounts() throws IOException {
        verifiesMediumScopeRecipe(WorkbenchCrafting.LPVO, 14, 4, 6, 8);
    }

    @Test
    void vuduRecipeUsesItsOwnDefinitionAndIngredientCounts() throws IOException {
        verifiesMediumScopeRecipe(WorkbenchCrafting.VUDU, 14, 4, 6, 8);
    }

    @Test
    void amg10RecipeUsesItsOwnDefinitionAndIngredientCounts() throws IOException {
        verifiesMediumScopeRecipe(WorkbenchCrafting.AMG_10, 18, 8, 8, 8);
    }

    @Test
    void xm157RecipeRequiresItsSevenOfficialMaterials() throws IOException {
        String base = "data/tacz/";
        String name = "scope_xm157";
        String id = GunPackCatalog.XM157_ID;
        put("sample", base + "index/guns/m4a1.json", "{\"data\":\"tacz:m4a1_data\"}");
        put("sample", base + "data/guns/m4a1_data.json", """
                {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt",
                 "fire_mode":["auto","semi"],"allow_attachment_types":["scope"]}
                """);
        put("sample", base + "tacz_tags/attachments/allow_attachments/m4a1.json",
                "[\"" + id + "\"]");
        put("sample", base + "index/attachments/" + name + ".json",
                "{\"type\":\"scope\",\"data\":\"tacz:scope_xm157_data\"}");
        put("sample", base + "data/attachments/" + name + "_data.json", "{}");
        String path = base + "recipes/attachments/" + name + ".json";
        String definition = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"%s"},"materials":[
                    {"item":{"tag":"forge:ingots/iron"},"count":24},
                    {"item":{"tag":"forge:gems/amethyst"},"count":12},
                    {"item":{"tag":"forge:dusts/glowstone"},"count":8},
                    {"item":{"tag":"forge:dusts/redstone"},"count":16},
                    {"item":{"tag":"forge:gems/diamond"},"count":3},
                    {"item":{"item":"minecraft:observer"},"count":2},
                    {"item":{"item":"minecraft:ender_eye"},"count":1}
                ]}
                """.formatted(id);
        put("sample", path, definition);
        var catalog = GunPackCatalog.load(packs, message -> {});
        assertTrue(catalog.hasPackRecipe(WorkbenchCrafting.XM157));
        assertEquals(7, catalog.recipe(WorkbenchCrafting.XM157).materials().size());
        assertFalse(catalog.hasPackRecipe(WorkbenchCrafting.AMG_10));
        put("sample", path, definition.replace("minecraft:observer", "minecraft:glass"));
        assertFalse(GunPackCatalog.load(packs, message -> {}).hasPackRecipe(WorkbenchCrafting.XM157));
    }

    @Test
    void reapIrRecipeRequiresItsSixOfficialMaterials() throws IOException {
        String base = "data/tacz/";
        String name = "scope_reap_ir";
        String id = GunPackCatalog.REAP_IR_ID;
        put("sample", base + "index/guns/m4a1.json", "{\"data\":\"tacz:m4a1_data\"}");
        put("sample", base + "data/guns/m4a1_data.json", """
                {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt",
                 "fire_mode":["auto","semi"],"allow_attachment_types":["scope"]}
                """);
        put("sample", base + "tacz_tags/attachments/allow_attachments/m4a1.json",
                "[\"" + id + "\"]");
        put("sample", base + "index/attachments/" + name + ".json",
                "{\"type\":\"scope\",\"data\":\"tacz:scope_reap_ir_data\"}");
        put("sample", base + "data/attachments/" + name + "_data.json", "{}");
        String path = base + "recipes/attachments/" + name + ".json";
        String definition = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"%s"},"materials":[
                    {"item":{"tag":"forge:ingots/iron"},"count":16},
                    {"item":{"tag":"forge:ingots/copper"},"count":12},
                    {"item":{"tag":"forge:gems/amethyst"},"count":3},
                    {"item":{"tag":"forge:dusts/redstone"},"count":16},
                    {"item":{"tag":"forge:dusts/glowstone"},"count":12},
                    {"item":{"item":"minecraft:shroomlight"},"count":6}
                ]}
                """.formatted(id);
        put("sample", path, definition);
        var catalog = GunPackCatalog.load(packs, message -> {});
        assertTrue(catalog.hasPackRecipe(WorkbenchCrafting.REAP_IR));
        assertEquals(6, catalog.recipe(WorkbenchCrafting.REAP_IR).materials().size());
        assertFalse(catalog.hasPackRecipe(WorkbenchCrafting.XM157));
        put("sample", path, definition.replace("minecraft:shroomlight", "minecraft:glass"));
        assertFalse(GunPackCatalog.load(packs, message -> {}).hasPackRecipe(WorkbenchCrafting.REAP_IR));
    }

    private void verifiesMediumScopeRecipe(WorkbenchCrafting scope, int iron, int amethyst, int redstone, int glowstone)
            throws IOException {
        String base = "data/tacz/";
        String id = scope.packScopeId();
        String name = id.substring("tacz:".length());
        String recipe = base + "recipes/attachments/" + name + ".json";
        put("sample", base + "index/guns/m4a1.json", "{\"data\":\"tacz:m4a1_data\"}");
        put("sample", base + "data/guns/m4a1_data.json", """
                {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt",
                 "fire_mode":["auto","semi"],"allow_attachment_types":["scope"]}
                """);
        put("sample", base + "tacz_tags/attachments/allow_attachments/m4a1.json",
                "[\"" + id + "\"]");
        put("sample", base + "index/attachments/" + name + ".json",
                "{\"type\":\"scope\",\"data\":\"" + id + "_data\"}");
        put("sample", base + "data/attachments/" + name + "_data.json", "{}");
        String extra = glowstone == 0 ? "" : ",{\"item\":{\"tag\":\"forge:dusts/glowstone\"},\"count\":" + glowstone + "}";
        String definition = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"%s"},
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d},
                 {"item":{"tag":"forge:gems/amethyst"},"count":%d},
                 {"item":{"tag":"forge:dusts/redstone"},"count":%d}%s]}
                """.formatted(id, iron, amethyst, redstone, extra);
        put("sample", recipe, definition);
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(catalog.hasPackRecipe(scope));
        assertTrue(catalog.allowsScope(GunType.M4A1, id));
        var expected = new ArrayList<>(List.of(new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.IRON, iron),
                new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.AMETHYST, amethyst),
                new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.REDSTONE, redstone)));
        if (glowstone != 0) {
            expected.add(new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.GLOWSTONE_DUST, glowstone));
        }
        assertEquals(expected, catalog.recipe(scope).materials());
        put("sample", recipe, definition.replace("\"count\":" + redstone, "\"count\":" + (redstone + 1)));
        assertFalse(GunPackCatalog.load(packs, message -> {}).hasPackRecipe(scope));
    }

    @Test
    void treatsRetroAsAnM16a1PartAndKeepsPsoOutOfPhysicalRefit() throws IOException {
        put("sample", "data/tacz/index/guns/m16a1.json", "{\"data\":\"tacz:m16a1_data\"}");
        put("sample", "data/tacz/data/guns/m16a1_data.json", """
                {"ammo":"tacz:556x45","ammo_amount":20,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                 "rpm":700,"draw_time":0.43,"allow_attachment_types":["scope"],
                 "reload":{"type":"magazine","feed":{"empty":2.17,"tactical":1.33},
                 "cooldown":{"empty":2.65,"tactical":1.85}}}
                """);
        put("sample", "data/tacz/index/attachments/sight_exp3.json", "{\"type\":\"scope\"}");
        put("sample", "data/tacz/index/attachments/scope_retro_2x.json", "{\"type\":\"scope\",\"data\":\"tacz:retro\"}");
        put("sample", "data/tacz/data/attachments/retro.json", "{}");
        put("sample", "data/tacz/index/attachments/scope_pso_1.json", "{\"type\":\"scope\",\"builtin_attachment\":true}");
        String allow = "data/tacz/tacz_tags/attachments/allow_attachments/m16a1.json";
        put("sample", allow, "[\"tacz:sight_exp3\",\"tacz:scope_retro_2x\",\"tacz:scope_pso_1\"]");
        put("sample", "data/tacz/recipes/attachments/scope_retro_2x.json", """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"tacz:scope_retro_2x"},
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":8},
                 {"item":{"tag":"forge:gems/amethyst"},"count":1}]}
                """);
        var entry = WorkbenchCrafting.RETRO_2X;
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var gun = catalog.externalGun(GunType.M16A1_ID);
        assertTrue(catalog.hasPackRecipe(entry));
        assertTrue(catalog.allowsScope(gun, entry.packScopeId()));
        assertFalse(catalog.allowsScope(GunType.M4A1, entry.packScopeId()));
        assertFalse(catalog.allowsScope(gun, "tacz:scope_pso_1"));
        assertFalse(GunPackCatalog.supportedScope("tacz:scope_pso_1"));
        put("sample", allow, "[\"tacz:sight_exp3\",\"#tacz:adapter/rail_mid\"]");
        put("sample", "data/tacz/tacz_tags/attachments/adapter/rail_mid.json", "[\"tacz:scope_retro_2x\"]");
        var adapterOnly = GunPackCatalog.load(packs, message -> {});
        assertFalse(adapterOnly.allowsScope(adapterOnly.externalGun(GunType.M16A1_ID), entry.packScopeId()));
        assertFalse(adapterOnly.hasPackRecipe(entry));
    }

    @Test
    void validatesMk4ertGlowstoneRecipeWithoutOpeningM4a1() throws IOException {
        verifiesPrecisionScope(WorkbenchCrafting.MK4ERT, "scope_mk4ert", 16, 8);
    }

    @Test
    void validatesMk5hdAsAnIndependentDirectScopeAndRecipe() throws IOException {
        verifiesPrecisionScope(WorkbenchCrafting.MK5HD, "scope_mk5hd", 24, 10);
    }

    @Test
    void validatesXl50DirectScopeAndAllEightIngredients() throws IOException {
        verifiesPrecisionScope(WorkbenchCrafting.XL50, "scope_xl50", 24, 12);
    }

    private void verifiesPrecisionScope(WorkbenchCrafting entry, String optic, int iron, int amethyst) throws IOException {
        put("sample", "data/tacz/index/guns/m4a1.json", "{\"data\":\"tacz:m4a1_data\"}");
        put("sample", "data/tacz/data/guns/m4a1_data.json", """
                {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/m4a1.json", "[\"tacz:" + optic + "\"]");
        put("sample", "data/tacz/index/ammo/50bmg.json", "{\"stack_size\":30}");
        put("sample", "data/tacz/index/guns/m107.json", "{\"data\":\"tacz:m107_data\"}");
        put("sample", "data/tacz/data/guns/m107_data.json", """
                {"ammo":"tacz:50bmg","ammo_amount":10,"bolt":"closed_bolt","fire_mode":["semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("sample", "data/tacz/index/attachments/sight_exp3.json", "{\"type\":\"scope\"}");
        String allowed = "data/tacz/tacz_tags/attachments/allow_attachments/m107.json";
        put("sample", allowed, "[\"tacz:sight_exp3\",\"tacz:" + optic + "\"]");
        put("sample", "data/tacz/index/attachments/" + optic + ".json", "{\"type\":\"scope\",\"data\":\"tacz:" + optic + "_data\"}");
        put("sample", "data/tacz/data/attachments/" + optic + "_data.json", "{}");
        String path = "data/tacz/recipes/attachments/" + optic + ".json";
        String definition = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"tacz:%s"},
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":%d},
                 {"item":{"tag":"forge:gems/amethyst"},"count":%d},{"item":{"tag":"forge:dusts/glowstone"},"count":8},
                 {"item":{"tag":"forge:dusts/redstone"},"count":8}]}
                """.formatted(optic, iron, amethyst);
        if (entry == WorkbenchCrafting.XL50) {
            definition = """
                    {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"tacz:scope_xl50"},
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":24},
                     {"item":{"tag":"forge:ingots/copper"},"count":16},
                     {"item":{"tag":"forge:gems/amethyst"},"count":12},
                     {"item":{"tag":"forge:dusts/redstone"},"count":24},
                     {"item":{"tag":"forge:dusts/glowstone"},"count":16},
                     {"item":{"item":"minecraft:shroomlight"},"count":8},
                     {"item":{"item":"minecraft:observer"},"count":2},
                     {"item":{"item":"minecraft:ender_eye"},"count":1}]}
                    """;
        }
        put("sample", path, definition);
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(catalog.hasPackRecipe(entry));
        assertTrue(catalog.allowsScope(catalog.externalGun(GunPackCatalog.M107_ID), entry.packScopeId()));
        assertFalse(catalog.allowsScope(GunType.M4A1, entry.packScopeId()));
        var recipe = catalog.recipe(entry);
        var inventory = recipe.materials().stream().map(material -> new WorkbenchCrafting.Stack(
                WorkbenchCrafting.Material.of(material.material().item()), material.count(), false)).toList();
        assertEquals(WorkbenchCrafting.Status.READY, recipe.plan(inventory).status());
        if (entry == WorkbenchCrafting.XL50) {
            assertEquals(4, recipe.extraMaterials().size());
            for (int slot = 0; slot < inventory.size(); slot++) {
                var reduced = new ArrayList<>(inventory);
                var stack = reduced.get(slot);
                reduced.set(slot, new WorkbenchCrafting.Stack(stack.material(), stack.count() - 1, false));
                assertEquals(WorkbenchCrafting.Status.MISSING_MATERIALS, recipe.plan(reduced).status());
            }
        }
        put("sample", path, definition.replace("forge:dusts/glowstone", "forge:dusts/gunpowder"));
        assertFalse(GunPackCatalog.load(packs, message -> {}).hasPackRecipe(entry));
        put("sample", allowed, "[\"tacz:sight_exp3\",\"#tacz:adapter/rail_mid\"]");
        put("sample", "data/tacz/tacz_tags/attachments/adapter/rail_mid.json", "[\"tacz:" + optic + "\"]");
        var adapterOnly = GunPackCatalog.load(packs, message -> {});
        assertFalse(adapterOnly.allowsScope(adapterOnly.externalGun(GunPackCatalog.M107_ID), entry.packScopeId()));
    }

    @Test
    void verifiesBothOverflowIngredientsOfTheUh1Recipe() throws IOException {
        put("sample", "data/tacz/index/guns/m4a1.json", "{\"data\":\"tacz:m4a1_data\"}");
        put("sample", "data/tacz/data/guns/m4a1_data.json", """
                {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["auto","semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/m4a1.json", "[\"tacz:sight_uh1\"]");
        put("sample", "data/tacz/index/attachments/sight_uh1.json", "{\"type\":\"scope\",\"data\":\"tacz:sight_uh1_data\"}");
        put("sample", "data/tacz/data/attachments/sight_uh1_data.json", "{}");
        String path = "data/tacz/recipes/attachments/sight_uh1.json";
        String recipe = """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"tacz:sight_uh1"},"materials":[
                 {"item":{"tag":"forge:ingots/iron"},"count":15},{"item":{"tag":"forge:ingots/gold"},"count":6},
                 {"item":{"tag":"forge:dusts/redstone"},"count":8},{"item":{"tag":"forge:glass"},"count":4},
                 {"item":{"item":"minecraft:observer"},"count":2},{"item":{"item":"minecraft:ender_eye"},"count":1}]}
                """;
        put("sample", path, recipe);
        var entry = WorkbenchCrafting.SIGHT_UH1;
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        assertTrue(catalog.allowsScope(GunType.M4A1, entry.packScopeId()));
        var definition = catalog.recipe(entry);
        assertEquals(List.of(WorkbenchCrafting.Material.OBSERVER, WorkbenchCrafting.Material.ENDER_EYE),
                definition.extraMaterials().stream().map(WorkbenchCrafting.Requirement::material).toList());
        var stock = new ArrayList<>(definition.materials().stream()
                .map(material -> new WorkbenchCrafting.Stack(material.material(), material.count(), false)).toList());
        assertEquals(WorkbenchCrafting.Status.READY, definition.plan(stock).status());
        for (int slot = WorkbenchCrafting.RESULT_SLOT; slot < stock.size(); slot++) {
            var ingredient = stock.get(slot);
            stock.set(slot, new WorkbenchCrafting.Stack(ingredient.material(), ingredient.count() - 1, false));
            assertEquals(WorkbenchCrafting.Status.MISSING_MATERIALS, definition.plan(stock).status());
            stock.set(slot, ingredient);
        }
        put("sample", path, recipe.replace("minecraft:ender_eye", "minecraft:ender_pearl"));
        assertFalse(GunPackCatalog.load(packs, message -> {}).hasPackRecipe(entry));
    }

    @Test
    void extendedMagazineRecipesRequireTheirOwnCompatibleDefinitions() throws IOException {
        put("sample", "data/tacz/index/guns/scar_mk20.json", "{\"data\":\"tacz:scar_data\"}");
        put("sample", "data/tacz/index/ammo/308.json", "{\"stack_size\":48}");
        put("sample", "data/tacz/data/guns/scar_data.json",
                """
                {"ammo":"tacz:308","ammo_amount":10,"bolt":"closed_bolt","fire_mode":["semi"],
                 "allow_attachment_types":["extended_mag"],"extended_mag_ammo_amount":[12,15,20],
                 "reload":{"type":"magazine"},"script":"tacz:xmag_reload_logic","script_param":{
                   "reload_feed":1.2,"reload_cooldown":2.03,"empty_feed":2.05,"empty_cooldown":2.53,
                   "reload_xmag_1_feed":1.30,"reload_xmag_1_cooldown":2.17,
                   "empty_xmag_1_feed":2.15,"empty_xmag_1_cooldown":2.6,
                   "reload_xmag_2_feed":1.4,"reload_xmag_2_cooldown":2.3,
                   "empty_xmag_2_feed":2.25,"empty_xmag_2_cooldown":2.83,
                   "reload_xmag_3_feed":1.7,"reload_xmag_3_cooldown":2.47,
                   "empty_xmag_3_feed":2.45,"empty_xmag_3_cooldown":2.93}}
                """);
        put("sample", "data/tacz/index/attachments/extended_mag_1.json",
                "{\"type\":\"extended_mag\",\"data\":\"tacz:extended_mag_1_data\"}");
        put("sample", "data/tacz/data/attachments/extended_mag_1_data.json", "{\"extended_mag_level\":1}");
        put("sample", "data/tacz/recipes/attachments/extended_mag_1.json",
                """
                {"type":"tacz:gun_smith_table_crafting","result":{"id":"tacz:extended_mag_1","type":"attachment"},
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":16},
                              {"item":{"tag":"forge:ingots/gold"},"count":4}]}
                """);
        var warnings = new ArrayList<String>();
        var missing = GunPackCatalog.load(packs, warnings::add);
        var type = missing.externalGun(ExtendedMagazine.GUN_ID);
        assertNotNull(type);
        assertNull(missing.extendedMagazine(type, ExtendedMagazine.Part.LEVEL_1));
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/scar_mk20.json", "[\"#tacz:extended_mag\"]");
        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json", "[\"tacz:extended_mag_1\"]");
        var loaded = GunPackCatalog.load(packs, message -> fail(message));
        assertEquals(new ExtendedMagazine(ExtendedMagazine.GUN_ID, ExtendedMagazine.Part.LEVEL_1, 12, new ExtendedMagazine.Timing(26, 44, 43, 52)), loaded.extendedMagazine(type, ExtendedMagazine.Part.LEVEL_1));
        assertEquals(List.of(new WorkbenchCrafting.Requirement(Material.IRON, 16),
                        new WorkbenchCrafting.Requirement(Material.GOLD, 4)),
                loaded.recipe(WorkbenchCrafting.EXTENDED_MAG_1).materials());
        assertNull(loaded.extendedMagazine(GunType.M4A1, ExtendedMagazine.Part.LEVEL_1));

        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json",
                "[\"tacz:extended_mag_1\",\"tacz:extended_mag_2\",\"tacz:extended_mag_3\"]");
        for (var part : List.of(ExtendedMagazine.Part.LEVEL_2, ExtendedMagazine.Part.LEVEL_3)) {
            String name = "extended_mag_" + part.level;
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"extended_mag\",\"data\":\"tacz:" + name + "_data\"}");
            put("sample", "data/tacz/data/attachments/" + name + "_data.json", "{\"extended_mag_level\":" + part.level + "}");
            put("sample", "data/tacz/recipes/attachments/" + name + ".json", """
                    {"type":"tacz:gun_smith_table_crafting","result":{"id":"%s","type":"attachment"},
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":20}]}
                    """.formatted(part.id));
        }
        var complete = GunPackCatalog.load(packs, message -> fail(message));
        assertEquals(new ExtendedMagazine(ExtendedMagazine.GUN_ID, ExtendedMagazine.Part.LEVEL_2, 15, new ExtendedMagazine.Timing(28, 46, 45, 57)),
                complete.extendedMagazine(type, ExtendedMagazine.Part.LEVEL_2));
        assertEquals(new ExtendedMagazine(ExtendedMagazine.GUN_ID, ExtendedMagazine.Part.LEVEL_3, 20, new ExtendedMagazine.Timing(34, 50, 49, 59)),
                complete.extendedMagazine(type, ExtendedMagazine.Part.LEVEL_3));
        assertTrue(complete.hasPackRecipe(WorkbenchCrafting.EXTENDED_MAG_2));
        assertTrue(complete.hasPackRecipe(WorkbenchCrafting.EXTENDED_MAG_3));
        Files.delete(packs.resolve("sample/data/tacz/data/attachments/extended_mag_2_data.json"));
        var partial = GunPackCatalog.load(packs, warnings::add);
        assertNull(partial.extendedMagazine(type, ExtendedMagazine.Part.LEVEL_2));
        assertFalse(partial.hasPackRecipe(WorkbenchCrafting.EXTENDED_MAG_2));
        assertEquals(complete.extendedMagazine(type, ExtendedMagazine.Part.LEVEL_3),
                partial.extendedMagazine(type, ExtendedMagazine.Part.LEVEL_3));
        assertTrue(partial.hasPackRecipe(WorkbenchCrafting.EXTENDED_MAG_1));
    }

    @Test
    void scopeSlotAndNestedAllowListAreIndependentOfTheCraftRecipe() throws IOException {
        put("sample", "data/tacz/index/attachments/sight_exp3.json", "{\"type\":\"scope\"}");
        put("sample", "data/tacz/index/attachments/scope_contender.json", "{\"type\":\"scope\"}");
        put("sample", "data/north/index/guns/trainer.json", "{\"data\":\"north:trainer\"}");
        put("sample", "data/north/data/guns/trainer.json",
                """
                {"ammo":"tacz:9mm","ammo_amount":5,"bolt":"closed_bolt","fire_mode":["semi"],
                 "allow_attachment_types":["scope"]}
                """);
        put("sample", "data/north/tacz_tags/attachments/allow_attachments/trainer.json",
                "[\"#north:optics\",\"north:scope_contender\"]");
        put("sample", "data/north/tacz_tags/attachments/optics.json", "[\"#north:cycle\"]");
        put("sample", "data/north/tacz_tags/attachments/cycle.json", "[\"#north:optics\",\"tacz:sight_exp3\"]");
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var gun = catalog.externalGun("north:trainer");
        assertTrue(catalog.externalRecipes().isEmpty());
        assertTrue(catalog.hasScopeSlot(gun));
        assertTrue(catalog.allowsScope(gun, "tacz:sight_exp3"));
        assertFalse(catalog.allowsScope(gun, "tacz:scope_contender"));
        assertFalse(catalog.factoryScope(gun, "tacz:sight_exp3"));

        put("duplicate", "data/tacz/index/attachments/sight_exp3.json", "{\"type\":\"scope\"}");
        var blocked = GunPackCatalog.load(packs, message -> {});
        assertTrue(blocked.hasScopeSlot(blocked.externalGun("north:trainer")));
        assertFalse(blocked.allowsScope(blocked.externalGun("north:trainer"), "tacz:sight_exp3"));
    }

    @Test
    void duplicateIdsAndConflictingDefinitionsCannotRemapLegacyItems() throws IOException {
        put("one", "data/example/recipes/cartridges.json", RECIPE);
        put("two", "data/example/recipes/cartridges.json", RECIPE.replace("\"count\":11", "\"count\":20"));
        var warnings = new ArrayList<String>();
        assertDefaults(GunPackCatalog.load(packs, warnings::add));
        assertTrue(warnings.stream().anyMatch(message -> message.contains("duplicate")));
        put("two", "data/example/recipes/other.json", RECIPE);
        put("one", "data/tacz/index/ammo/9mm.json", "{\"stack_size\":60}");
        put("two", "data/tacz/index/ammo/9mm.json", "{\"stack_size\":36}");
        assertDefaults(GunPackCatalog.load(packs, warnings::add));
        assertSame(GunType.GLOCK_17, GunType.fromStorageTag(1));
        assertSame(AmmoType.NINE_MM, AmmoType.fromStorageTag(1));
        assertEquals(60, AmmoType.NINE_MM.stackSize);
    }

    @Test
    void archiveAndFolderRecipesBothApplyAndAmbiguousResultsFallBack() throws IOException {
        try (var zip = new ZipOutputStream(Files.newOutputStream(packs.resolve("sample.zip")))) {
            zip.putNextEntry(new ZipEntry("data/example/recipes/one.json"));
            zip.write(RECIPE.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        assertEquals(11, GunPackCatalog.load(packs, message -> fail(message)).recipe(WorkbenchCrafting.AMMO_9MM).resultCount());
        put("other", "data/example/recipes/two.json", RECIPE);
        var warnings = new ArrayList<String>();
        assertDefaults(GunPackCatalog.load(packs, warnings::add));
        assertTrue(warnings.stream().anyMatch(message -> message.contains("multiple recipes")));
    }

    @Test
    void namespacesAndRulesSurviveIndependentCatalogsAndDoNotAllocateLegacyNumbers() throws IOException {
        external("north", 5);
        external("south", 9);
        var before = GunPackCatalog.load(packs, message -> fail(message));
        assertEquals(4, before.externalRecipes().size());
        var north = before.externalGun("north:trainer");
        var south = before.externalGun("south:trainer");
        assertNotSame(north, south);
        assertEquals("north:round", north.ammoType.packId);
        assertEquals(9, south.capacity);
        assertNull(GunType.fromStorageTag(north.storageTag));
        assertNull(AmmoType.fromStorageTag(north.ammoType.storageTag));
        assertEquals(3, north.craftItem().load(4).magazine());
        assertEquals(2, north.craftItem().load(4).fire().magazine());
        assertThrows(IllegalArgumentException.class, () -> north.craftItem().load(6));
        var reloaded = GunPackCatalog.load(packs, message -> fail(message));
        assertEquals(5, reloaded.resolveGun(north.packId, north.packRules).capacity);
        assertNull(reloaded.resolveGun(south.packId, north.packRules));
        assertNull(GunPackCatalog.empty().resolveGun(north.packId, north.packRules));
        external("north", 4);
        assertNull(GunPackCatalog.load(packs, message -> fail(message)).resolveGun(north.packId, north.packRules));
    }

    @Test
    void duplicateDefinitionDisablesPackResultAndOldClientCycleOnlyShowsLegacy() throws IOException {
        external("north", 5);
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var selection = new WorkbenchSelection(WorkbenchCrafting.AMMO_556, ignored -> true, catalog, true);
        for (int i = 0; i < 3; i++) {
            String marker = selection.markers().get(1);
            var token = UUID.fromString(marker.substring(CraftClick.MARKER.length()));
            assertEquals(WorkbenchSelection.Action.SELECT, selection.accept(token));
            assertEquals(WorkbenchSelection.Action.IGNORE, selection.accept(token));
        }
        assertEquals("north:round", selection.product().id());
        assertEquals(8, selection.product().recipe().resultCount());
        var plan = selection.product().recipe().plan(List.of(new WorkbenchCrafting.Stack(WorkbenchCrafting.Material.COPPER, 5, false)));
        assertEquals(WorkbenchCrafting.Status.NO_SPACE, plan.status());

        var legacy = new WorkbenchSelection(WorkbenchCrafting.AMMO_556, ignored -> true, catalog, false);
        for (int i = 0; i < 3; i++) {
            assertFalse(legacy.product().external());
            String marker = legacy.markers().get(1);
            legacy.accept(UUID.fromString(marker.substring(CraftClick.MARKER.length())));
        }
        assertSame(WorkbenchCrafting.AMMO_556, legacy.recipe());

        put("collision", "data/north/index/guns/trainer.json", "{\"data\":\"north:trainer\"}");
        var warnings = new ArrayList<String>();
        var blocked = GunPackCatalog.load(packs, warnings::add);
        assertNull(blocked.externalGun("north:trainer"));
        assertTrue(blocked.externalRecipes().stream().noneMatch(p -> p.id().equals("north:trainer")));
        assertTrue(warnings.stream().anyMatch(s -> s.contains("duplicate")));
    }

    @Test
    void optionalPacketCarriesTheFullPackIdAndKeepsLegacyCodecLimits() {
        var shot = new GlockProtocol.Snapshot(UUID.randomUUID(), 1, 240, 31, 62, true, false, false, GlockProtocol.Effect.SHOT);
        var packet = new PackGunState("north:sidearms/trainer", shot);
        assertEquals(packet, PackGunState.decode(packet.encode()));
        assertNull(GlockProtocol.snapshot(GlockProtocol.encode(shot)));
        assertNull(PackGunState.decode(new PackGunState("trainer", shot).encode()));
    }

    @Test
    void plainStockSlotsRequireAnOriginalItemAndNeverRecoverAFactoryStock() {
        var hosts = List.of("tacz:ak12", "tacz:fn_evolys", "tacz:g36k", "tacz:m16a4", "tacz:mcx_spear_lt",
                "tacz:mk14", "tacz:qbz_191", "tacz:qr_24", "tacz:scar_h", "tacz:scar_l", "tacz:scar_mk20",
                "tacz:spr15hb", "tacz:tec_9");
        var builtinHosts = List.of("tacz:ak47", "tacz:ak74m", "tacz:hcar", "tacz:hk_g3", "tacz:hk_mp5a5",
                "tacz:hm50b", "tacz:rpk", "tacz:sks_tactical", "tacz:spas_12", "tacz:urgi", "tacz:vector45");
        assertTrue(builtinHosts.stream().allMatch(RifleStock::hasBuiltinStockOptions));
        assertTrue(hosts.stream().noneMatch(RifleStock::hasBuiltinStockOptions));
        assertEquals(27, RifleStock.DIRECT_HOSTS.size());
        for (String id : java.util.stream.Stream.concat(hosts.stream(), builtinHosts.stream()).toList()) {
            var host = GunType.external(id, AmmoType.NATO_556, 10, 300);
            assertTrue(RifleStock.usesPlainSlot(id));
            assertNull(RifleStock.factoryPart(host));
            assertSame(RifleStock.EMPTY, RifleStock.readState(host, null, false));
            assertNull(RifleStock.readState(host, RifleStock.OEM.id, false));
            assertNull(RifleStock.readState(host, null, true));
            for (var stock : List.of(RifleStock.M4SS, RifleStock.HK_SLIM_LINE, RifleStock.MILITECH_B5, RifleStock.HEAVY_CTR)) {
                assertFalse(GunPackCatalog.empty().allowsStock(host, stock));
                assertNull(RifleStock.readState(host, stock.id, false));
                assertSame(stock, RifleStock.readState(host, stock.id, true));
                assertSame(RifleStock.EMPTY, RifleStock.afterRemoval(host, stock));
            }
        }
        assertFalse(RifleStock.usesPlainSlot(GunType.M4A1_ID));
        assertFalse(RifleStock.usesPlainSlot(GunType.M16A1_ID));
    }

    @Test
    void mk18CraftsWithValidatedStockAndKeepsExistingMagazineRules() throws IOException {
        put("sample", "data/tacz/index/guns/mk18.json", "{\"data\":\"tacz:mk18_load_test\"}");
        put("sample", "data/tacz/data/guns/mk18_load_test.json", """
                {"ammo":"tacz:556x45","ammo_amount":30,"bolt":"closed_bolt","fire_mode":["auto","semi"],"rpm":750,
                 "draw_time":0.3,"reload":{"type":"magazine"},"script":"tacz:xmag_reload_logic",
                 "allow_attachment_types":["stock","extended_mag"],"extended_mag_ammo_amount":[40,50,60],
                 "script_param":{"reload_feed":1.4,"reload_cooldown":1.87,"empty_feed":1.87,"empty_cooldown":2.2,
                 "reload_xmag_1_feed":1.46,"reload_xmag_1_cooldown":2.29,"empty_xmag_1_feed":2.29,"empty_xmag_1_cooldown":2.67,
                 "reload_xmag_2_feed":1.46,"reload_xmag_2_cooldown":2.29,"empty_xmag_2_feed":2.29,"empty_xmag_2_cooldown":2.67,
                 "reload_xmag_3_feed":1.46,"reload_xmag_3_cooldown":2.29,"empty_xmag_3_feed":2.29,"empty_xmag_3_cooldown":2.67}}
                """);
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/mk18.json", "[\"#tacz:stock\",\"#tacz:extended_mag\",\"tacz:light_extended_mag_1\"]");
        put("sample", "data/tacz/tacz_tags/attachments/extended_mag.json",
                "[\"tacz:extended_mag_1\",\"tacz:extended_mag_2\",\"tacz:extended_mag_3\"]");
        for (var part : List.of(ExtendedMagazine.Part.LEVEL_1, ExtendedMagazine.Part.LEVEL_2,
                ExtendedMagazine.Part.LEVEL_3, ExtendedMagazine.Part.LIGHT_LEVEL_1)) {
            String name = part.id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"data\":\"tacz:" + name + "\",\"type\":\"extended_mag\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json",
                    "{\"extended_mag_level\":" + part.level + "}");
        }
        String stockTag = "data/tacz/tacz_tags/attachments/stock.json";
        put("sample", stockTag, "[\"tacz:stock_militech_b5\"]");
        put("sample", "data/tacz/index/attachments/stock_militech_b5.json", """
                {"data":"tacz:test_stock","type":"stock"}
                """);
        put("sample", "data/tacz/data/attachments/test_stock.json", "{}");
        put("sample", "data/tacz/recipes/attachments/stock_militech_b5.json", """
                {"type":"tacz:gun_smith_table_crafting",
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":16},
                              {"item":{"tag":"forge:leather"},"count":5}],
                 "result":{"type":"attachment","id":"tacz:stock_militech_b5"}}
                """);
        put("sample", "data/tacz/recipes/gun/mk18.json", """
                {"type":"tacz:gun_smith_table_crafting",
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":48},
                              {"item":{"tag":"forge:gems/lapis"},"count":8},{"item":{"tag":"minecraft:logs"},"count":10}],
                 "result":{"type":"gun","id":"tacz:mk18","attachments":{"stock":"tacz:stock_militech_b5"}}}
                """);
        var catalog = GunPackCatalog.load(packs, message -> fail(message));
        var gun = catalog.externalGun(GunType.MK18_ID);
        assertSame(AmmoType.NATO_556, gun.ammoType);
        assertEquals(List.of(38, 44, 28, 38), List.of(gun.emptyFeed, gun.emptyReady, gun.tacticalFeed, gun.tacticalReady));
        assertEquals(List.of(FireMode.AUTO, FireMode.SEMI), gun.modes);
        assertEquals(30, gun.craftItem().capacity());
        assertTrue(catalog.hasMagazineSlot(gun));
        assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.LIGHT_LEVEL_1));
        var expected = new ExtendedMagazine.Timing(30, 46, 46, 54);
        for (var magazine : List.of(ExtendedMagazine.Part.LEVEL_1, ExtendedMagazine.Part.LEVEL_2,
                ExtendedMagazine.Part.LEVEL_3)) {
            var profile = catalog.extendedMagazine(gun, magazine);
            assertEquals(30 + 10 * magazine.level, profile.capacity());
            assertEquals(expected, profile.timing());
            assertEquals(profile.capacity(), gun.craftItem().exchangeMagazine(profile).capacity());
        }
        assertTrue(io.github.minsuho.taczport.protocol.PackGunState.supportsReloadCancel(gun.packId));
        assertFalse(catalog.hasScopeSlot(gun));
        var recipe = catalog.externalRecipes().stream().filter(product -> product.gun() == gun)
                .findFirst().orElseThrow().recipe();
        assertEquals(1, recipe.resultCount());
        assertEquals(GunType.MK18_STOCK_ID, recipe.defaultStock());
        assertNull(recipe.defaultScope());

        assertTrue(catalog.hasStockSlot(gun));
        assertTrue(RefitSession.supports(gun.craftItem(), catalog));
        assertEquals(RifleStock.MILITECH_B5, RifleStock.readState(gun, recipe.defaultStock(), false));
        assertEquals(RifleStock.OEM, RifleStock.readState(gun, null, false));
        assertNull(RifleStock.readState(gun, null, true));
        assertNull(RifleStock.readState(GunType.HK416D, recipe.defaultStock(), false));
        var part = catalog.recipe(WorkbenchCrafting.MILITECH_B5);
        assertEquals(List.of(new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.IRON, 16),
                new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.LEATHER, 5)), part.materials());
        assertEquals(1, part.resultCount());
        assertEquals(1, part.resultStackLimit());
        assertTrue(catalog.hasPackRecipe(WorkbenchCrafting.MILITECH_B5));

        var variants = List.of(RifleStock.M4SS, RifleStock.HK_SLIM_LINE, RifleStock.MILITECH_B5);
        put("sample", stockTag, "[" + String.join(",", variants.stream().map(stock -> "\"" + stock.id + "\"").toList()) + "]");
        for (var stock : List.of(RifleStock.M4SS, RifleStock.HK_SLIM_LINE)) {
            String name = stock.id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"data\":\"" + stock.id + "\",\"type\":\"stock\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json", "{}");
        }
        for (String host : List.of("m4a1", "hk416d", "b93r")) {
            put("sample", "data/tacz/index/guns/" + host + ".json", "{\"data\":\"tacz:" + host + "\"}");
            put("sample", "data/tacz/data/guns/" + host + ".json", "{\"allow_attachment_types\":[\"stock\"]}");
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + host + ".json", "[\"#tacz:stock\"]");
        }
        var withStocks = GunPackCatalog.load(packs, ignored -> {});
        for (var host : List.of(GunType.M4A1, GunType.HK416D, withStocks.externalGun(GunType.MK18_ID))) {
            for (var stock : variants) {
                assertTrue(withStocks.allowsStock(host, stock));
                assertSame(stock, RifleStock.readState(host, stock.id, true));
                if (stock != RifleStock.factoryPart(host)) {
                    assertNull(RifleStock.readState(host, stock.id, false));
                }
                assertFalse(withStocks.allowsStock(GunType.B93R, stock));
            }
        }
        assertSame(RifleStock.EMPTY, RifleStock.afterRemoval(GunType.M4A1, RifleStock.MILITECH_B5));
        assertSame(RifleStock.OEM, RifleStock.afterRemoval(gun, RifleStock.HK_SLIM_LINE));
        assertFalse(GunPackCatalog.empty().allowsStock(GunType.M4A1, RifleStock.HK_SLIM_LINE));

        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/hk416d.json",
                "[\"#tacz:adapter/test-stock\"]");
        put("sample", "data/tacz/tacz_tags/attachments/adapter/test-stock.json", "[\"#tacz:stock\"]");
        Files.delete(packs.resolve("sample/data/tacz/data/attachments/stock_hk_slim_line.json"));
        var incomplete = GunPackCatalog.load(packs, ignored -> {});
        assertFalse(incomplete.allowsStock(GunType.M4A1, RifleStock.HK_SLIM_LINE));
        assertFalse(incomplete.allowsStock(GunType.HK416D, RifleStock.M4SS));
        assertTrue(incomplete.allowsStock(GunType.M4A1, RifleStock.MILITECH_B5));
        assertTrue(incomplete.allowsStock(GunType.HK416D, RifleStock.HK_SLIM_LINE));
        Files.delete(packs.resolve("sample/data/tacz/data/attachments/stock_m4ss.json"));

        put("sample", stockTag, "[\"tacz:stock_m4ss\"]");
        var changed = GunPackCatalog.load(packs, ignored -> {});
        assertNotNull(changed.externalGun(GunType.MK18_ID));
        assertFalse(changed.hasStockSlot(changed.externalGun(GunType.MK18_ID)));
        assertFalse(changed.hasPackRecipe(WorkbenchCrafting.MILITECH_B5));
        assertTrue(changed.externalRecipes().stream().noneMatch(product -> GunType.MK18_ID.equals(product.id())));
    }

    @Test
    void ctrRequiresDirectStockPermissionAndValidPackDefinition() throws IOException {
        String allow = "data/tacz/tacz_tags/attachments/allow_attachments/m4a1.json";
        String data = "data/tacz/data/attachments/stock_heavy_ctr_data.json";
        put("sample", "data/tacz/index/guns/m4a1.json", "{\"data\":\"tacz:m4a1\"}");
        put("sample", "data/tacz/data/guns/m4a1.json", "{\"allow_attachment_types\":[\"stock\"]}");
        put("sample", allow, "[\"#tacz:stock\"]");
        put("sample", "data/tacz/tacz_tags/attachments/stock.json", "[\"tacz:stock_heavy_ctr\"]");
        put("sample", "data/tacz/index/attachments/stock_heavy_ctr.json",
                "{\"type\":\"stock\",\"data\":\"tacz:stock_heavy_ctr_data\"}");
        put("sample", data, "{}");
        put("sample", "data/tacz/recipes/attachments/stock_heavy_ctr.json", """
                {"type":"tacz:gun_smith_table_crafting","materials":[{"item":{"tag":"forge:ingots/iron"},"count":18},
                {"item":{"tag":"forge:ingots/gold"},"count":4},{"item":{"tag":"forge:leather"},"count":4}],
                "result":{"type":"attachment","id":"tacz:stock_heavy_ctr"}}
                """);
        var catalog = GunPackCatalog.load(packs, ignored -> {});
        var ctr = RifleStock.HEAVY_CTR;
        assertTrue(catalog.allowsStock(GunType.M4A1, ctr));
        assertFalse(catalog.allowsStock(GunType.GLOCK_17, ctr));
        assertTrue(catalog.hasPackRecipe(WorkbenchCrafting.HEAVY_CTR));
        var recipe = catalog.recipe(WorkbenchCrafting.HEAVY_CTR);
        assertEquals(List.of(new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.IRON, 18),
                new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.GOLD, 4),
                new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.LEATHER, 4)), recipe.materials());
        assertEquals(1, recipe.resultCount());
        assertEquals(1, recipe.resultStackLimit());

        put("sample", allow, "[\"#tacz:adapter/test-stock\"]");
        put("sample", "data/tacz/tacz_tags/attachments/adapter/test-stock.json", "[\"#tacz:stock\"]");
        var adapterOnly = GunPackCatalog.load(packs, ignored -> {});
        assertFalse(adapterOnly.allowsStock(GunType.M4A1, ctr));
        assertFalse(adapterOnly.hasPackRecipe(WorkbenchCrafting.HEAVY_CTR));

        put("sample", allow, "[\"#tacz:stock\"]");
        Files.delete(packs.resolve("sample").resolve(data));
        var incomplete = GunPackCatalog.load(packs, ignored -> {});
        assertFalse(incomplete.allowsStock(GunType.M4A1, ctr));
        assertFalse(incomplete.hasPackRecipe(WorkbenchCrafting.HEAVY_CTR));
        assertTrue(incomplete.allowsStock(GunType.M4A1, RifleStock.M4SS));
    }

    @Test
    void identicalStockRecipesKeepSeparateResultsAndDefinitions() throws IOException {
        var ak12 = RifleStock.AK12_STOCK;
        var sba3 = RifleStock.SBA3;
        put("sample", "data/tacz/index/guns/m4a1.json", "{\"data\":\"tacz:m4a1\"}");
        put("sample", "data/tacz/data/guns/m4a1.json", "{\"allow_attachment_types\":[\"stock\"]}");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/m4a1.json", "[\"#tacz:stock\"]");
        put("sample", "data/tacz/tacz_tags/attachments/stock.json", """
                ["tacz:stock_ak12","tacz:stock_sba3","tacz:stock_tactical_spas_12"]
                """);
        for (String part : List.of(ak12.id, sba3.id, "tacz:stock_tactical_spas_12")) {
            String name = part.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"stock\",\"data\":\"" + part + "\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json", "{}");
            put("sample", "data/tacz/recipes/attachments/" + name + ".json", """
                    {"type":"tacz:gun_smith_table_crafting",
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":14},{"item":{"tag":"forge:leather"},"count":5}],
                     "result":{"type":"attachment","id":"%s"}}
                    """.formatted(part));
        }
        var catalog = GunPackCatalog.load(packs, ignored -> {});
        assertTrue(catalog.allowsStock(GunType.M4A1, ak12));
        assertTrue(catalog.allowsStock(GunType.M4A1, sba3));
        assertTrue(catalog.hasPackRecipe(WorkbenchCrafting.AK12_STOCK));
        assertTrue(catalog.hasPackRecipe(WorkbenchCrafting.SBA3));
        assertEquals(catalog.recipe(WorkbenchCrafting.AK12_STOCK), catalog.recipe(WorkbenchCrafting.SBA3));
        assertSame(ak12, WorkbenchCrafting.forPackResult("attachment", ak12.id).stockPart());
        assertSame(sba3, WorkbenchCrafting.forPackResult("attachment", sba3.id).stockPart());
        assertFalse(catalog.allowsStock(GunType.M4A1, RifleStock.TACTICAL_SPAS_12));
        assertFalse(catalog.hasPackRecipe(WorkbenchCrafting.TACTICAL_SPAS_12));

        Files.delete(packs.resolve("sample/data/tacz/data/attachments/stock_ak12.json"));
        var incomplete = GunPackCatalog.load(packs, ignored -> {});
        assertFalse(incomplete.allowsStock(GunType.M4A1, ak12));
        assertFalse(incomplete.hasPackRecipe(WorkbenchCrafting.AK12_STOCK));
        assertTrue(incomplete.allowsStock(GunType.M4A1, sba3));
        assertTrue(incomplete.hasPackRecipe(WorkbenchCrafting.SBA3));
    }

    @Test
    void dedicatedSpasStockCannotBecomeVirtualOrRecoverOnAnotherHost() {
        var spas = GunType.external(GunType.SPAS_12_ID, AmmoType.NATO_556, 5, 300);
        assertNull(RifleStock.factoryPart(spas));
        assertSame(RifleStock.EMPTY, RifleStock.readState(spas, null, false));
        for (var stock : List.of(RifleStock.HEAVY_SPAS_12, RifleStock.TACTICAL_SPAS_12)) {
            assertTrue(stock.supportsHost(spas.packId));
            assertNull(RifleStock.readState(spas, stock.id, false));
            assertSame(stock, RifleStock.readState(spas, stock.id, true));
            assertSame(RifleStock.EMPTY, RifleStock.afterRemoval(spas, stock));
            assertNull(RifleStock.readState(GunType.M4A1, stock.id, true));
        }
    }

    @Test
    void dedicatedMuzzlesRejectEachOthersHostsAndKeepSeparateProducts() {
        for (String host : List.of(GunType.HM50B_ID, GunPackCatalog.M107_ID, GunType.M95_ID)) {
            assertTrue(MuzzleAttachment.VULTURE.supportsHost(host));
            assertFalse(MuzzleAttachment.TIMELESS50_BRAKE.supportsHost(host));
        }
        assertTrue(MuzzleAttachment.TIMELESS50_BRAKE.supportsHost(GunType.TIMELESS50_ID));
        assertFalse(MuzzleAttachment.VULTURE.supportsHost(GunType.TIMELESS50_ID));
        assertFalse(MuzzleAttachment.VULTURE.supportsHost(GunType.GOLDEN_DEAGLE_ID));
        assertFalse(MuzzleAttachment.TIMELESS50_BRAKE.supportsHost(GunType.DEAGLE_ID));
        assertSame(WorkbenchCrafting.VULTURE, WorkbenchCrafting.forPackResult("attachment", MuzzleAttachment.VULTURE.id));
        assertSame(WorkbenchCrafting.TIMELESS50_BRAKE, WorkbenchCrafting.forPackResult("attachment", MuzzleAttachment.TIMELESS50_BRAKE.id));
        assertSame(RefitPartSlot.MUZZLE, RefitPartSlot.fromId(MuzzleAttachment.VULTURE.id));
        assertSame(RefitPartSlot.MUZZLE, RefitPartSlot.fromId(MuzzleAttachment.TIMELESS50_BRAKE.id));
    }

    @Test
    void standardSilencersKeepDistinctProductsAndOnlyPhantomFitsGoldenDeagle() throws IOException {
        put("sample", "data/tacz/index/guns/m4a1.json", """
                {"data":"tacz:m4a1"}
                """);
        put("sample", "data/tacz/data/guns/m4a1.json", """
                {"allow_attachment_types":["muzzle"]}
                """);
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/m4a1.json", """
                ["#tacz:muzzle"]
                """);
        put("sample", "data/tacz/tacz_tags/attachments/muzzle.json", """
                ["tacz:muzzle_silencer_phantom_s1","tacz:muzzle_silencer_ursus",
                 "tacz:muzzle_silencer_knight_qd","tacz:muzzle_silencer_socom_rc1"]
                """);
        var entries = List.of(WorkbenchCrafting.PHANTOM_S1, WorkbenchCrafting.URSUS, WorkbenchCrafting.KNIGHT_QD,
                WorkbenchCrafting.SOCOM_RC1);
        for (var entry : entries) {
            String id = entry.muzzlePart().id;
            String name = id.substring("tacz:".length()) + ".json";
            put("sample", "data/tacz/index/attachments/" + name, """
                    {"type":"muzzle","data":"%s"}
                    """.formatted(id));
            put("sample", "data/tacz/data/attachments/" + name, "{}");
            put("sample", "data/tacz/recipes/attachments/" + name, """
                    {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"%s"},
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":16},
                                  {"item":{"tag":"forge:leather"},"count":6},
                                  {"item":{"tag":"forge:dusts/redstone"},"count":2}]}
                    """.formatted(id));
        }
        var catalog = GunPackCatalog.load(packs, ignored -> {});
        for (var entry : entries) {
            var part = entry.muzzlePart();
            assertTrue(catalog.hasPackRecipe(entry));
            assertEquals(catalog.recipe(WorkbenchCrafting.PHANTOM_S1), catalog.recipe(entry));
            assertSame(entry, WorkbenchCrafting.forPackResult("attachment", part.id));
            assertTrue(catalog.allowsMuzzle(GunType.M4A1, part));
            assertEquals(part == MuzzleAttachment.PHANTOM_S1, part.supportsHost(GunType.GOLDEN_DEAGLE_ID));
            assertFalse(part.supportsHost(GunType.DEAGLE_ID));
        }

        Files.delete(packs.resolve("sample/data/tacz/data/attachments/muzzle_silencer_knight_qd.json"));
        var missingKnight = GunPackCatalog.load(packs, ignored -> {});
        assertFalse(missingKnight.allowsMuzzle(GunType.M4A1, MuzzleAttachment.KNIGHT_QD));
        assertFalse(missingKnight.hasPackRecipe(WorkbenchCrafting.KNIGHT_QD));
        assertTrue(missingKnight.hasPackRecipe(WorkbenchCrafting.PHANTOM_S1));
    }

    @Test
    void equalMuzzleRecipesKeepDistinctIdsAndCheckDirectCompatibility() throws IOException {
        for (String host : List.of("m4a1", "hk416d", "deagle")) {
            put("sample", "data/tacz/index/guns/" + host + ".json", """
                    {"data":"tacz:%s"}
                    """.formatted(host));
            put("sample", "data/tacz/data/guns/" + host + ".json", """
                    {"allow_attachment_types":["muzzle"]}
                    """);
            put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/" + host + ".json", """
                    ["#tacz:muzzle"]
                    """);
        }
        put("sample", "data/tacz/tacz_tags/attachments/muzzle.json", """
                ["tacz:muzzle_brake_cyclone_d2","tacz:muzzle_compensator_trident"]
                """);
        for (var entry : List.of(WorkbenchCrafting.CYCLONE_D2, WorkbenchCrafting.TRIDENT)) {
            var id = entry.muzzlePart().id;
            String path = id.substring("tacz:".length()) + ".json";
            put("sample", "data/tacz/index/attachments/" + path, """
                    {"type":"muzzle","data":"%s"}
                    """.formatted(id));
            put("sample", "data/tacz/data/attachments/" + path, "{}");
            put("sample", "data/tacz/recipes/attachments/" + path, """
                    {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"%s"},
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":10},
                                  {"item":{"tag":"forge:ingots/gold"},"count":4}]}
                    """.formatted(id));
        }

        var catalog = GunPackCatalog.load(packs, ignored -> {});
        assertEquals(catalog.recipe(WorkbenchCrafting.CYCLONE_D2), catalog.recipe(WorkbenchCrafting.TRIDENT));
        assertSame(WorkbenchCrafting.CYCLONE_D2, WorkbenchCrafting.forPackResult("attachment", MuzzleAttachment.CYCLONE_D2.id));
        assertSame(WorkbenchCrafting.TRIDENT, WorkbenchCrafting.forPackResult("attachment", MuzzleAttachment.TRIDENT.id));
        assertSame(MuzzleAttachment.PHANTOM_S1, MuzzleAttachment.fromId("tacz:muzzle_silencer_phantom_s1"));
        assertTrue(catalog.allowsMuzzle(GunType.M4A1, MuzzleAttachment.CYCLONE_D2));
        assertTrue(catalog.allowsMuzzle(GunType.HK416D, MuzzleAttachment.TRIDENT));
        assertFalse(catalog.allowsMuzzle(GunType.DEAGLE, MuzzleAttachment.CYCLONE_D2));

        Files.delete(packs.resolve("sample/data/tacz/data/attachments/muzzle_brake_cyclone_d2.json"));
        var withoutCyclone = GunPackCatalog.load(packs, ignored -> {});
        assertFalse(withoutCyclone.hasPackRecipe(WorkbenchCrafting.CYCLONE_D2));
        assertTrue(withoutCyclone.hasPackRecipe(WorkbenchCrafting.TRIDENT));
        assertTrue(withoutCyclone.allowsMuzzle(GunType.M4A1, MuzzleAttachment.TRIDENT));
    }

    @Test
    void pistolMuzzleNeedsItsOwnDefinitionDirectTagAndSlot() throws IOException {
        put("sample", "data/tacz/index/guns/deagle.json", """
                {"data":"tacz:deagle"}
                """);
        put("sample", "data/tacz/data/guns/deagle.json", """
                {"allow_attachment_types":["muzzle"]}
                """);
        String permission = "data/tacz/tacz_tags/attachments/allow_attachments/deagle.json";
        put("sample", permission, """
                ["#tacz:pistol_muzzle","#tacz:adapter/example"]
                """);
        put("sample", "data/tacz/tacz_tags/attachments/pistol_muzzle.json", """
                ["tacz:muzzle_silencer_mirage","tacz:muzzle_silencer_ptilopsis","tacz:muzzle_silencer_wraith"]
                """);
        put("sample", "data/tacz/tacz_tags/attachments/adapter/example.json", """
                ["tacz:muzzle_silencer_sg","#tacz:pistol_muzzle"]
                """);
        for (var recipe : List.of(WorkbenchCrafting.MIRAGE, WorkbenchCrafting.PTILOPSIS, WorkbenchCrafting.WRAITH)) {
            var muzzle = recipe.muzzlePart();
            var path = muzzle.id.substring("tacz:".length()) + ".json";
            put("sample", "data/tacz/index/attachments/" + path, """
                    {"type":"muzzle","data":"%s"}
                    """.formatted(muzzle.id));
            put("sample", "data/tacz/data/attachments/" + path, "{}");
            String extra = recipe == WorkbenchCrafting.WRAITH ? "minecraft:wool" : "forge:dusts/redstone";
            put("sample", "data/tacz/recipes/attachments/" + path, """
                    {"type":"tacz:gun_smith_table_crafting","result":{"type":"attachment","id":"%s"},
                     "materials":[{"item":{"tag":"forge:ingots/iron"},"count":10},
                                  {"item":{"tag":"%s"},"count":2}]}
                    """.formatted(muzzle.id, extra));
        }

        var catalog = GunPackCatalog.load(packs, ignored -> {});
        assertEquals(List.of(new WorkbenchCrafting.Requirement(Material.IRON, 10),
                new WorkbenchCrafting.Requirement(Material.WOOL, 2)), catalog.recipe(WorkbenchCrafting.WRAITH).materials());
        for (var part : List.of(MuzzleAttachment.MIRAGE, MuzzleAttachment.PTILOPSIS, MuzzleAttachment.WRAITH)) {
            assertTrue(catalog.allowsMuzzle(GunType.DEAGLE, part));
        }
        assertFalse(catalog.allowsMuzzle(GunType.DEAGLE, MuzzleAttachment.SILENCER));
        assertFalse(MuzzleAttachment.MIRAGE.supportsHost(GunType.GOLDEN_DEAGLE_ID));

        Files.delete(packs.resolve("sample/data/tacz/data/attachments/muzzle_silencer_ptilopsis.json"));
        var incomplete = GunPackCatalog.load(packs, ignored -> {});
        assertFalse(incomplete.allowsMuzzle(GunType.DEAGLE, MuzzleAttachment.PTILOPSIS));
        assertFalse(incomplete.hasPackRecipe(WorkbenchCrafting.PTILOPSIS));
        assertTrue(incomplete.allowsMuzzle(GunType.DEAGLE, MuzzleAttachment.WRAITH));

        put("sample", permission, """
                ["#tacz:adapter/example"]
                """);
        var adapterOnly = GunPackCatalog.load(packs, ignored -> {});
        assertFalse(adapterOnly.hasMuzzleSlot(GunType.DEAGLE));
        assertFalse(adapterOnly.hasPackRecipe(WorkbenchCrafting.MIRAGE));
    }

    @Test
    void verticalGripRequiresOwnDefinitionDirectTagAndSlot() throws IOException {
        put("sample", "data/tacz/index/guns/m4a1.json", "{\"data\":\"tacz:m4a1\"}");
        put("sample", "data/tacz/data/guns/m4a1.json", "{\"allow_attachment_types\":[\"grip\"]}");
        put("sample", "data/tacz/index/guns/hk416d.json", "{\"data\":\"tacz:hk416d\"}");
        put("sample", "data/tacz/data/guns/hk416d.json", "{\"allow_attachment_types\":[\"scope\"]}");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/m4a1.json", "[\"#tacz:grip_vertical\"]");
        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/hk416d.json", "[\"#tacz:grip_vertical\"]");
        put("sample", "data/tacz/tacz_tags/attachments/grip_vertical.json", """
                ["tacz:grip_vertical_military","tacz:grip_vertical_ranger","tacz:grip_vertical_talon",
                 "tacz:grip_osovets_black","tacz:grip_rk0","tacz:grip_rk1_b25u","tacz:grip_rk6","tacz:grip_td",
                 "tacz:grip_cobra","tacz:grip_magpul_afg","tacz:grip_magpul_afg_2","tacz:grip_se_5","tacz:grip_troy","tacz:grip_cqr"]
                """);
        for (Foregrip grip : Foregrip.values()) {
            String name = grip.id.substring("tacz:".length());
            put("sample", "data/tacz/index/attachments/" + name + ".json",
                    "{\"type\":\"grip\",\"data\":\"" + grip.id + "\"}");
            put("sample", "data/tacz/data/attachments/" + name + ".json", "{}");
            put("sample", "data/tacz/recipes/attachments/" + name + ".json", """
                    {"type":"tacz:gun_smith_table_crafting",
                     "materials":[{"item":{"item":"minecraft:iron_ingot"},"count":14},
                                  {"item":{"item":"minecraft:leather"},"count":5}],
                     "result":{"type":"attachment","id":"%s"}}
                    """.formatted(grip.id));
        }
        var catalog = GunPackCatalog.load(packs, ignored -> {});
        assertEquals(26, Foregrip.HOSTS.size());
        assertEquals(13, Foregrip.values().length);
        assertEquals(8, java.util.Arrays.stream(Foregrip.values())
                .filter(grip -> grip.supportsHost(GunType.VECTOR45_ID)).count());
        for (var grip : List.of(Foregrip.COBRA, Foregrip.MAGPUL_AFG, Foregrip.MAGPUL_AFG_2, Foregrip.SE_5, Foregrip.TROY)) {
            assertFalse(grip.supportsHost(GunType.VECTOR45_ID));
        }
        assertNull(Foregrip.fromId("tacz:grip_cqr"));
        assertNull(WorkbenchCrafting.forPackResult("attachment", "tacz:grip_cqr"));
        assertTrue(catalog.hasGripSlot(GunType.M4A1));
        assertFalse(catalog.hasGripSlot(GunType.HK416D));
        for (Foregrip grip : Foregrip.values()) {
            assertTrue(catalog.allowsGrip(GunType.M4A1, grip));
            assertFalse(catalog.allowsGrip(GunType.HK416D, grip));
            assertFalse(catalog.allowsGrip(GunType.GLOCK_17, grip));
            var recipe = WorkbenchCrafting.forPackResult("attachment", grip.id);
            assertSame(grip, recipe.gripPart());
            assertTrue(catalog.hasPackRecipe(recipe));
        }

        Files.delete(packs.resolve("sample/data/tacz/data/attachments/grip_vertical_ranger.json"));
        var withoutRanger = GunPackCatalog.load(packs, ignored -> {});
        for (Foregrip grip : Foregrip.values()) {
            assertEquals(grip != Foregrip.RANGER, withoutRanger.allowsGrip(GunType.M4A1, grip));
            assertEquals(grip != Foregrip.RANGER,
                    withoutRanger.hasPackRecipe(WorkbenchCrafting.forPackResult("attachment", grip.id)));
        }
        Files.delete(packs.resolve("sample/data/tacz/data/attachments/grip_rk6.json"));
        var withoutRk6 = GunPackCatalog.load(packs, ignored -> {});
        assertFalse(withoutRk6.allowsGrip(GunType.M4A1, Foregrip.RK6));
        assertFalse(withoutRk6.hasPackRecipe(WorkbenchCrafting.GRIP_RK6));
        assertTrue(withoutRk6.hasPackRecipe(WorkbenchCrafting.GRIP_RK0));

        put("sample", "data/tacz/tacz_tags/attachments/allow_attachments/m4a1.json", "[\"#tacz:adapter/test-grip\"]");
        put("sample", "data/tacz/tacz_tags/attachments/adapter/test-grip.json", "[\"#tacz:grip_vertical\"]");
        var adapterOnly = GunPackCatalog.load(packs, ignored -> {});
        assertFalse(adapterOnly.hasGripSlot(GunType.M4A1));
        assertFalse(adapterOnly.hasPackRecipe(WorkbenchCrafting.GRIP_MILITARY));
    }

    private void external(String namespace, int capacity) throws IOException {
        put(namespace, "data/" + namespace + "/index/guns/trainer.json",
                "{\"data\":\"" + namespace + ":trainer\"}");
        put(namespace, "data/" + namespace + "/data/guns/trainer.json",
                """
                {"ammo":"%s:round","ammo_amount":%d,"bolt":"closed_bolt","fire_mode":["semi"],"rpm":300}
                """.formatted(namespace, capacity));
        put(namespace, "data/" + namespace + "/index/ammo/round.json", "{\"stack_size\":24}");
        put(namespace, "data/" + namespace + "/recipes/round.json",
                RECIPE.replace("tacz:9mm", namespace + ":round").replace("\"count\":11", "\"count\":8"));
        put(namespace, "data/" + namespace + "/recipes/trainer.json",
                RECIPE.replace("\"ammo\"", "\"gun\"").replace("tacz:9mm", namespace + ":trainer")
                        .replace("\"count\":11", "\"count\":1"));
    }

    private static void assertDefaults(GunPackCatalog catalog) {
        for (var entry : WorkbenchCrafting.values()) {
            assertSame(entry.defaultRecipe(), catalog.recipe(entry));
        }
    }

    private void put(String pack, String path, String json) throws IOException {
        Path file = packs.resolve(pack).resolve(path);
        Files.createDirectories(file.getParent());
        Files.writeString(file, json);
    }

    @Test
    void terminalMuzzlePartsKeepTheirExactDirectHostsAndExcludeVirtualParts() {
        var ak47 = MuzzleAttachment.BAYONET_6H3;
        var m9 = MuzzleAttachment.BAYONET_M9;
        var barrel = MuzzleAttachment.GOLDEN_LONG_BARREL;
        assertTrue(ak47.supportsHost("tacz:ak47"));
        assertFalse(m9.supportsHost("tacz:ak47"));
        for (String host : Set.of("tacz:aug", "tacz:m16a1", "tacz:m16a4", "tacz:m4a1", "tacz:mk18", "tacz:urgi")) {
            assertTrue(m9.supportsHost(host));
            assertFalse(ak47.supportsHost(host));
            assertFalse(barrel.supportsHost(host));
        }
        assertTrue(barrel.supportsHost(GunType.GOLDEN_DEAGLE_ID));
        for (var part : List.of(ak47, m9, barrel)) {
            assertSame(part, MuzzleAttachment.fromId(part.id));
            assertSame(RefitPartSlot.MUZZLE, RefitPartSlot.fromId(part.id));
            assertSame(part, WorkbenchCrafting.forPackResult("attachment", part.id).muzzlePart());
            for (String host : List.of("tacz:ak12", GunType.DEAGLE_ID, GunType.M1897_ID, GunType.M1866_ID)) {
                assertFalse(part.supportsHost(host));
            }
        }
        assertNull(RefitPartSlot.fromId("tacz:oem_m1897_bayonet"));
        assertNull(RefitPartSlot.fromId("tacz:oem_barrel_cannon"));
    }
    @Test
    void laserRolesKeepTheDirectHostBoundariesAndPhysicalSlot() {
        assertTrue(LaserAttachment.COMPACT.supportsHost(GunType.GLOCK_17_ID));
        assertFalse(LaserAttachment.COMPACT.supportsHost(GunType.AUG_ID));
        assertTrue(LaserAttachment.NGAL.supportsHost(GunType.AUG_ID));
        assertFalse(LaserAttachment.NGAL.supportsHost(GunType.GLOCK_17_ID));
        assertTrue(LaserAttachment.PEQ6.supportsHost(GunType.HK_MK23_ID));
        assertFalse(LaserAttachment.PEQ6.supportsHost(GunType.M4A1_ID));
        for (var laser : LaserAttachment.values()) {
            assertSame(RefitPartSlot.LASER, RefitPartSlot.fromId(laser.id));
            assertSame(laser, WorkbenchCrafting.forPackResult("attachment", laser.id).laserPart());
        }
        assertNull(RefitPartSlot.fromId("tacz:laser_peq15"));
        assertNull(RefitPartSlot.fromId("tacz:oem_side_cover"));
        assertNull(WorkbenchCrafting.forPackResult("attachment", "tacz:laser_peq15"));

        var gun = new GlockState(java.util.UUID.randomUUID(), 1, true, GunType.M4A1, GunType.M4A1.defaultMode());
        var session = new RefitSession(0, gun, null, null, null, null, LaserAttachment.COMPACT.id);
        assertTrue(session.accepts(0, gun, null, null, null, null, LaserAttachment.COMPACT.id));
        assertFalse(session.accepts(0, gun, null, null, null, null, LaserAttachment.NGAL.id));
    }

    @Test
    void ammoModifiersRemainPhysicalPartsWithoutProvidingAMagazineProfile() {
        assertEquals(65, AmmoModifier.HOSTS.size());
        for (String excluded : List.of("tacz:m320", "tacz:minigun", "tacz:p90", "tacz:rpg7", "tacz:taurus943")) {
            assertFalse(AmmoModifier.HOSTS.contains(excluded));
        }
        assertTrue(AmmoModifier.HOSTS.contains(GunType.M4A1_ID));
        for (var modifier : AmmoModifier.values()) {
            var recipe = WorkbenchCrafting.forPackResult("attachment", modifier.id);
            assertSame(modifier, recipe.ammoModifier());
            assertNull(recipe.magazinePart());
            assertNull(ExtendedMagazine.Part.fromId(modifier.id));
            assertSame(modifier, AmmoModifier.fromId(modifier.id));
        }
        assertEquals(18, AmmoModifier.HOSTS.stream().filter(AmmoModifier.HE::supportsHost).count());
        assertEquals(7, AmmoModifier.HOSTS.stream().filter(AmmoModifier.SLUG::supportsHost).count());
        assertEquals(1, AmmoModifier.HOSTS.stream().filter(AmmoModifier.OVERPRESSURE_RECOIL::supportsHost).count());
        assertTrue(AmmoModifier.HE.supportsHost("tacz:m107"));
        assertFalse(AmmoModifier.HE.supportsHost("tacz:db_short"));
        assertTrue(AmmoModifier.SLUG.supportsHost("tacz:db_short"));
        assertFalse(AmmoModifier.SLUG.supportsHost("tacz:m107"));
        assertTrue(AmmoModifier.OVERPRESSURE_RECOIL.supportsHost("tacz:db_short"));
        assertFalse(AmmoModifier.OVERPRESSURE_RECOIL.supportsHost("tacz:db_long"));
        var gun = new GlockState(java.util.UUID.randomUUID(), 2, true, GunType.M4A1, GunType.M4A1.defaultMode());
        var session = new RefitSession(0, gun, null, null, null, null, null, AmmoModifier.FMJ.id);
        assertTrue(session.accepts(0, gun, null, null, null, null, null, AmmoModifier.FMJ.id));
        assertFalse(session.accepts(0, gun, null, null, null, null, null, AmmoModifier.HP.id));
        var exchanged = gun.exchangeMagazine(null);
        assertEquals(0, exchanged.magazine());
        assertEquals(gun.gunType().capacity, exchanged.capacity());
        assertTrue(exchanged.chambered());
    }

}
