package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.Kar98Motion;
import io.github.minsuho.taczport.protocol.PackGunState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class M870ActionTest {
    @TempDir Path pack;

    @Test
    void catalogRejectsUnsupportedUnloadAndPreservesStorageIdentity() throws IOException {
        put("index/ammo/12g", "{\"stack_size\":36}");
        put("index/guns/m870", "{\"data\":\"tacz:m870_data\"}");
        put("recipes/gun/m870", """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"gun","id":"tacz:m870"},
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":25},
                              {"item":{"tag":"minecraft:logs"},"count":12}]}
                """);
        String definition = """
                {"ammo":"tacz:12g","ammo_amount":5,"bolt":"manual_action","rpm":180,"fire_mode":["semi"],
                 "draw_time":0.25,"script":"tacz:m870_unload_gun_logic",
                 "script_param":{"bolt_time":0.55,"bolt_feed_time":0.3,"intro_empty":2.13,"intro":0.37,
                                 "loop":0.67,"ending":0.17,"intro_empty_feed":1.35,"loop_feed":0.25}}
                """;
        put("data/guns/m870_data", definition);
        var catalog = GunPackCatalog.load(pack, message -> fail(message));
        var gun = catalog.externalGun(GunType.M870_ID);
        assertTrue(gun.manualAction());
        assertEquals(5, gun.capacity);
        assertEquals("tacz:12g", gun.ammoType.packId);
        var recipe = catalog.externalRecipes().stream().filter(result -> result.gun() == gun).findFirst().orElseThrow();
        assertEquals(1, recipe.recipe().resultCount());
        assertEquals(2, recipe.recipe().materials().size());
        assertSame(gun, catalog.resolveGun(GunType.M870_ID, gun.packRules));
        assertNull(GunPackCatalog.empty().resolveGun(GunType.M870_ID, gun.packRules));

        put("data/guns/m870_data", definition.replace("0.55", "0.65"));
        assertNull(GunPackCatalog.load(pack, message -> fail(message)).resolveGun(GunType.M870_ID, gun.packRules));

        put("data/guns/m870_data", definition.replace("\"bolt_time\"", "\"unload_time\":0.1,\"bolt_time\""));
        var unsupported = GunPackCatalog.load(pack, ignored -> {});
        assertNull(unsupported.externalGun(GunType.M870_ID));
        assertTrue(unsupported.externalRecipes().stream().noneMatch(entry -> GunType.M870_ID.equals(entry.id())));
    }

    @Test
    void singleShellReloadAndManualCycleSettleIndependently() {
        var gun = GunType.m870(AmmoType.external("tacz:12g", 36), 180, 5,
                new GunType.CycleTiming(6, 11), new M1014Reload.Timing(43, 8, 14, 4, 27, 5));
        var empty = gun.craftItem();
        var window = new GlockActionWindow(0, gun);
        window.beginReload(5, empty);
        assertFalse(window.m1014StepDue(31));
        assertEquals(M1014Reload.Step.CHAMBER, window.takeM1014Step(32, empty, () -> true));
        var chambered = empty.feed(1, M1014Reload.Step.CHAMBER);
        assertEquals(M1014Reload.Step.LOOP, window.takeM1014Step(48, chambered, () -> true));
        assertEquals(M1014Reload.Step.INSERT, window.takeM1014Step(53, chambered, () -> true));
        var two = chambered.feed(1, M1014Reload.Step.INSERT);
        assertTrue(window.finishM1014Reload(54));
        assertFalse(window.m1014StepDue(100));
        assertTrue(window.tryShot(100, two, false));
        var fired = two.fire();
        assertEquals(1, fired.magazine());
        assertFalse(fired.chambered());
        assertFalse(window.tryShot(108, fired, false));
        assertTrue(window.startManualCycle(108, fired));
        assertNull(window.takeManualStep(113, fired, () -> false));
        assertEquals(Kar98Action.Step.BOLT_FEED, window.takeManualStep(114, fired, () -> false));
        var cycled = fired.cycleManual();
        assertEquals(fired.id(), cycled.id());
        assertEquals(0, cycled.magazine());
        assertEquals(fired.total(), cycled.total());
        assertTrue(cycled.chambered());
        assertFalse(window.tryShot(118, cycled, false));
        assertNull(window.takeManualStep(119, cycled, () -> false));
        assertTrue(window.tryShot(119, cycled, false));
    }

    @Test
    void officialTubeExtensionsKeepSingleShellSettlementAndTheirOwnCapacities() throws IOException {
        put("index/ammo/12g", "{\"stack_size\":36}");
        put("index/guns/m1014", "{\"data\":\"tacz:m1014_data\"}");
        put("index/guns/m870", "{\"data\":\"tacz:m870_data\"}");
        put("data/guns/m1014_data", """
                {"ammo":"tacz:12g","ammo_amount":6,"bolt":"closed_bolt","rpm":200,"fire_mode":["semi"],
                 "extended_mag_ammo_amount":[8,10,12],"allow_attachment_types":["extended_mag"],
                 "script":"tacz:m1014_gun_logic","script_param":{"intro_empty":1.8,"intro":0.5,
                 "loop":0.67,"ending":0.36,"intro_empty_feed":1,"loop_feed":0.33}}
                """);
        put("data/guns/m870_data", """
                {"ammo":"tacz:12g","ammo_amount":5,"bolt":"manual_action","rpm":180,"fire_mode":["semi"],
                 "draw_time":0.25,"extended_mag_ammo_amount":[6,7,8],"allow_attachment_types":["extended_mag"],
                 "script":"tacz:m870_unload_gun_logic","script_param":{"bolt_time":0.55,"bolt_feed_time":0.3,
                 "intro_empty":2.13,"intro":0.37,"loop":0.67,"ending":0.17,"intro_empty_feed":1.35,"loop_feed":0.25}}
                """);
        for (String host : new String[]{"m1014", "m870"}) {
            put("tacz_tags/attachments/allow_attachments/" + host, "[\"#tacz:shotgun_extended_mag\",\"tacz:extended_mag_1\"]");
        }
        put("tacz_tags/attachments/shotgun_extended_mag", """
                ["tacz:shotgun_extended_mag_1","tacz:shotgun_extended_mag_2","tacz:shotgun_extended_mag_3"]
                """);
        for (int level = 1; level <= 3; level++) {
            String part = "shotgun_extended_mag_" + level;
            put("index/attachments/" + part, "{\"type\":\"extended_mag\",\"data\":\"tacz:" + part + "_data\"}");
            put("data/attachments/" + part + "_data", "{\"extended_mag_level\":" + level + "}");
        }
        var catalog = GunPackCatalog.load(pack, message -> fail(message));
        for (String id : new String[]{M1014Reload.GUN_ID, GunType.M870_ID}) {
            var gun = catalog.externalGun(id);
            assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.LEVEL_1));
            boolean m1014 = id.equals(M1014Reload.GUN_ID);
            for (int level = 1; level <= 3; level++) {
                var part = ExtendedMagazine.Part.fromId("tacz:shotgun_extended_mag_" + level);
                var extension = catalog.extendedMagazine(gun, part);
                int capacity = m1014 ? 6 + 2 * level : 5 + level;
                assertEquals(capacity, extension.capacity());
                assertNull(extension.timing());
                var state = gun.craftItem().exchangeMagazine(extension);
                var window = new GlockActionWindow(0, gun);
                window.beginReload(10, state);
                int consumed = 0;
                for (long tick = 11; tick <= 250; tick++) {
                    var step = window.takeM1014Step(tick, state, () -> true);
                    if (step == M1014Reload.Step.CHAMBER || step == M1014Reload.Step.INSERT) {
                        assertEquals(1, state.roundsToFeed(step));
                        state = state.feed(1, step);
                        consumed++;
                    }
                }
                assertEquals(capacity + 1, consumed);
                assertEquals(capacity, state.magazine());
                assertTrue(state.chambered());
                assertTrue(state.exchangeMagazine(null).chambered());
            }
        }
        var legacy = catalog.externalGun(GunType.M870_ID);
        put("tacz_tags/attachments/allow_attachments/m870", "[\"#tacz:extended_mag\"]");
        var missingTag = GunPackCatalog.load(pack, ignored -> {});
        assertFalse(missingTag.hasMagazineSlot(missingTag.resolveGun(legacy.packId, legacy.packRules)));
    }

    @Test
    void m870MotionDoesNotExtendTheLegacyDecoder() {
        var snapshot = new GlockProtocol.Snapshot(UUID.randomUUID(), 1, 24, 5, 0, false, false, true,
                GlockProtocol.Effect.RELOAD);
        var packet = new Kar98Motion(Kar98Motion.Clip.EMPTY_INTRO, snapshot);
        assertEquals(packet, Kar98Motion.decodeM870(packet.encode()));
        assertNull(Kar98Motion.decode(packet.encode()));
        assertNull(Kar98Motion.decodeM870(new Kar98Motion(Kar98Motion.Clip.CLIP_RELOAD, snapshot).encode()));
        for (int count : new int[]{8, 9}) {
            var extended = new GlockProtocol.Snapshot(snapshot.session(), 1, 24, count, 0, true, false, true,
                    GlockProtocol.Effect.NONE);
            var loop = new Kar98Motion(Kar98Motion.Clip.LOOP, extended);
            assertEquals(count == 8 ? loop : null, Kar98Motion.decodeM870(loop.encode()));
        }
    }

    @Test
    void m1897ResolvesOnlyItsFixedAutoAndMovesOneShellWhenCycleEnds() throws IOException {
        put("index/ammo/12g", "{\"stack_size\":36}");
        put("index/guns/m1897", "{\"data\":\"tacz:m1897_data\"}");
        put("recipes/gun/m1897", """
                {"type":"tacz:gun_smith_table_crafting","result":{"type":"gun","id":"tacz:m1897"},
                 "materials":[{"item":{"tag":"forge:ingots/iron"},"count":28},{"item":{"tag":"minecraft:logs"},"count":12}]}
                """);
        String data = """
                {"ammo":"tacz:12g","ammo_amount":5,"bolt":"manual_action","rpm":400,"fire_mode":["auto"],
                 "draw_time":0.25,"script":"tacz:m870_unload_gun_logic","allow_attachment_types":["extended_mag"],
                 "script_param":{"bolt_time":0.2,"bolt_feed_time":0.2,"intro_empty":2.1,"intro":0.47,
                                 "loop":0.53,"ending":0.37,"intro_empty_feed":1.53,"loop_feed":0.27}}
                """;
        put("data/guns/m1897_data", data);
        var catalog = GunPackCatalog.load(pack, message -> fail(message));
        var gun = catalog.externalGun(GunType.M1897_ID);
        assertTrue(gun.manualAction());
        assertTrue(gun.hasAutomaticFire());
        assertFalse(gun.hasFireSelector());
        assertFalse(catalog.hasMagazineSlot(gun));
        assertSame(gun, catalog.resolveGun(gun.packId, gun.packRules));
        assertNull(GunPackCatalog.empty().resolveGun(gun.packId, gun.packRules));
        var recipe = catalog.externalRecipes().stream().filter(result -> result.gun() == gun).findFirst().orElseThrow().recipe();
        assertEquals(java.util.List.of(new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.IRON, 28),
                new WorkbenchCrafting.Requirement(WorkbenchCrafting.Material.LOG, 12)), recipe.materials());
        assertNull(recipe.defaultStock());
        assertFalse(ExtendedMagazine.acceptsPartFamily(gun.packId, ExtendedMagazine.Part.SHOTGUN_LEVEL_1));
        var ready = gun.craftItem().feed(1, M1014Reload.Step.CHAMBER).feed(1, M1014Reload.Step.INSERT)
                .feed(1, M1014Reload.Step.INSERT).feed(1, M1014Reload.Step.INSERT)
                .feed(1, M1014Reload.Step.INSERT).feed(1, M1014Reload.Step.INSERT);
        assertSame(ready, ready.selectFireMode());
        assertEquals(FireMode.AUTO, ready.fireMode());
        var window = new GlockActionWindow(0, gun);
        assertTrue(window.accept(1));
        assertTrue(window.tryShot(10, ready, false));
        assertFalse(window.accept(1));
        var fired = ready.fire();
        assertFalse(fired.chambered());
        assertFalse(window.startAutomaticCycle(12, fired));
        assertFalse(window.canReload(12));
        assertTrue(window.startAutomaticCycle(13, fired));
        assertFalse(window.startAutomaticCycle(14, fired));
        assertFalse(window.tryShot(16, fired, true));
        assertFalse(window.finishM1014Reload(16));
        assertNull(window.takeManualStep(16, fired, () -> false));
        assertEquals(Kar98Action.Step.BOLT_FEED, window.takeManualStep(17, fired, () -> false));
        var chambered = fired.cycleManual();
        assertEquals(fired.total(), chambered.total());
        assertEquals(4, chambered.magazine());
        assertTrue(chambered.chambered());
        assertNull(window.takeManualStep(17, chambered, () -> false));
        assertTrue(window.tryShot(17, chambered, true));
        assertFalse(new GlockActionWindow(17, gun).startAutomaticCycle(20, chambered.fire()));
        put("data/guns/m1897_data", data.replace("\"bolt_feed_time\":0.2", "\"bolt_feed_time\":0.1"));
        assertNull(GunPackCatalog.load(pack, ignored -> {}).externalGun(gun.packId));
    }

    @Test
    void m1897UsesStrictCumulativeFeedDeadlinesAndDoesNotChamberOnTacticalReload() {
        var gun = GunType.m1897(AmmoType.external("tacz:12g", 36), 400, 5, new GunType.CycleTiming(4, 4),
                new M1014Reload.Timing(2100, 470, 530, 370, 1530, 270));
        var window = new GlockActionWindow(0, gun);
        var state = gun.craftItem();
        long start = 8;
        window.beginReload(start, state);
        var commits = new java.util.ArrayList<Long>();
        for (long elapsed = 1; elapsed < 110; elapsed++) {
            var step = window.takeM1014Step(start + elapsed, state, () -> true);
            if (step == M1014Reload.Step.CHAMBER || step == M1014Reload.Step.INSERT) {
                state = state.feed(1, step);
                commits.add(elapsed);
            }
        }
        assertEquals(java.util.List.of(31L, 48L, 59L, 69L, 80L, 90L), commits);
        assertEquals(6, state.total());
        assertFalse(window.reloading(118));
        assertFalse(state.fire().needsReload()); // Full tube, empty chamber. It needs cycling.
        var tactical = state.fire().cycleManual().fire();
        window.beginReload(140, tactical);
        assertEquals(M1014Reload.Step.LOOP, window.takeM1014Step(150, tactical, () -> true));
        assertEquals(M1014Reload.Step.NONE, window.takeM1014Step(154, tactical, () -> true));
        assertEquals(M1014Reload.Step.INSERT, window.takeM1014Step(155, tactical, () -> true));
        assertFalse(tactical.feed(1, M1014Reload.Step.INSERT).chambered());
        assertTrue(window.finishM1014Reload(156));
        assertEquals(M1014Reload.Step.NONE, window.takeM1014Step(180, tactical, () -> true));
    }


    @Test
    void spas12EmptyFeedUsesModeAndStrictDeadlines() {
        var gun = spas12();
        assertEquals(java.util.List.of(33L, 58L, 71L, 84L, 97L, 110L), spas12Feeds(gun.craftItem()));
        assertEquals(java.util.List.of(21L, 48L, 61L, 74L, 87L, 100L), spas12Feeds(gun.craftItem().selectFireMode()));
        for (var state : java.util.List.of(gun.craftItem(), gun.craftItem().selectFireMode())) {
            var tactical = state.feed(1, M1014Reload.Step.INSERT);
            var window = new GlockActionWindow(0, gun);
            window.beginReload(5, tactical);
            assertFalse(window.canSelectMode(20));
            assertEquals(M1014Reload.Step.LOOP, window.takeM1014Step(17, tactical, () -> true));
            assertEquals(M1014Reload.Step.NONE, window.takeM1014Step(26, tactical, () -> true));
            assertEquals(M1014Reload.Step.INSERT, window.takeM1014Step(27, tactical, () -> true));
            assertFalse(tactical.feed(1, M1014Reload.Step.INSERT).chambered());
        }
    }

    @Test
    void spas12OnlyBurstRechambersOnTheApprovedShot() {
        var gun = spas12();
        var ready = gun.craftItem().feed(1, M1014Reload.Step.CHAMBER).feed(1, M1014Reload.Step.INSERT);
        var window = new GlockActionWindow(0, gun);
        assertTrue(window.tryShot(20, ready, false));
        var semi = ready.fire();
        assertFalse(semi.chambered());
        assertEquals(1, semi.magazine());
        assertFalse(window.startAutomaticCycle(25, semi));
        assertTrue(window.startAutomaticCycle(26, semi));
        assertFalse(window.canSelectMode(27));
        assertNull(window.takeManualStep(31, semi, () -> false));
        assertEquals(Kar98Action.Step.BOLT_FEED, window.takeManualStep(32, semi, () -> false));
        assertEquals(semi.total(), semi.cycleManual().total());

        var burst = ready.selectFireMode();
        window = new GlockActionWindow(0, gun);
        assertTrue(window.accept(1));
        assertTrue(window.tryShot(20, burst, false));
        assertFalse(window.accept(1));
        assertEquals(1, burst.immediateShots());
        var fired = burst.fire();
        assertEquals(0, fired.magazine());
        assertTrue(fired.chambered());
        assertEquals(burst.total()-1, fired.total());
        assertFalse(window.takeBurstShot(28, fired));
        assertFalse(window.tryShot(28, fired, true));
        assertTrue(window.tryShot(28, fired, false));
        assertEquals(0, fired.fire().total());
    }


    @Test
    void spas12PartsUseTheInstalledCapacityAndKeepTheSingleShellSchedule() {
        var gun = spas12();
        int level = 0;
        for (var part : java.util.List.of(ExtendedMagazine.Part.SHOTGUN_LEVEL_1,
                ExtendedMagazine.Part.SHOTGUN_LEVEL_2, ExtendedMagazine.Part.SHOTGUN_LEVEL_3)) {
            int capacity = 5 + ++level;
            var extension = new ExtendedMagazine(gun.packId, part, capacity, null);
            var base = gun.craftItem().feed(1, M1014Reload.Step.CHAMBER).feed(1, M1014Reload.Step.INSERT);
            var fitted = base.exchangeMagazine(extension);
            assertEquals(base.id(), fitted.id());
            assertEquals(0, fitted.magazine());
            assertTrue(fitted.chambered());
            assertEquals(capacity, fitted.capacity());
            assertFalse(new ExtendedMagazine(gun.packId, part, capacity + 1, null).supports(gun));
            assertFalse(new ExtendedMagazine(gun.packId, ExtendedMagazine.Part.LEVEL_1, capacity, null).supports(gun));
            for (var mode : java.util.List.of(FireMode.SEMI, FireMode.BURST)) {
                var empty = new GlockState(fitted.id(), 0, false, gun, mode, false, extension);
                var feeds = spas12Feeds(empty);
                assertEquals(capacity + 1, feeds.size());
                assertEquals(mode == FireMode.SEMI ? 33 : 21, feeds.getFirst().longValue());
                var full = new GlockState(fitted.id(), capacity, true, gun, mode, false, extension);
                assertEquals(extension, full.fire().extendedMagazine());
                assertEquals(full.total() - 1, full.fire().total());
                assertEquals(5, full.exchangeMagazine(null).capacity());
            }
        }
    }

    @Test
    void expandedTubeMotionLimitsPreserveTheM1897WireLimit() {
        for (int count : new int[]{5, 6, 8, 9}) {
            var snapshot = new GlockProtocol.Snapshot(UUID.randomUUID(), 1, 24, count, 0, true, false, true,
                    GlockProtocol.Effect.NONE);
            var motion = new Kar98Motion(Kar98Motion.Clip.LOOP, snapshot);
            assertEquals(count <= 8, Kar98Motion.decodeSpas12(motion.encode()) != null);
            assertEquals(count <= 8, Kar98Motion.decodeM870(motion.encode()) != null);
            var spas = new PackGunState(GunType.SPAS_12_ID, snapshot);
            var m1897 = new PackGunState(GunType.M1897_ID, snapshot);
            assertEquals(count <= 8, PackGunState.decode(spas.encode()) != null);
            assertEquals(count <= 5, PackGunState.decode(m1897.encode()) != null);
        }
    }

    private static GunType spas12() {
        return GunType.spas12(AmmoType.external("tacz:12g", 36), 200, 5,
                new GunType.CycleTiming(6, 11), new M1014Reload.Timing(2430, 600, 650, 600, 1630, 450, 1900, 1020));
    }

    private static java.util.List<Long> spas12Feeds(GlockState state) {
        var window = new GlockActionWindow(0, state.gunType());
        window.beginReload(5, state);
        var commits = new java.util.ArrayList<Long>();
        for (long elapsed = 1; elapsed <= 170; elapsed++) {
            var step = window.takeM1014Step(5 + elapsed, state, () -> true);
            if (step == M1014Reload.Step.CHAMBER || step == M1014Reload.Step.INSERT) {
                state = state.feed(1, step);
                commits.add(elapsed);
            }
        }
        assertEquals(state.capacity() + 1, state.total());
        return commits;
    }

    private void put(String name, String value) throws IOException {
        Path path = pack.resolve("sample/data/tacz/" + name + ".json");
        Files.createDirectories(path.getParent());
        Files.writeString(path, value);
    }
}
