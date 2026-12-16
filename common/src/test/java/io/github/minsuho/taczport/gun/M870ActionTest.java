package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.Kar98Motion;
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
    void m870MotionDoesNotExtendTheLegacyDecoder() {
        var snapshot = new GlockProtocol.Snapshot(UUID.randomUUID(), 1, 24, 5, 0, false, false, true,
                GlockProtocol.Effect.RELOAD);
        var packet = new Kar98Motion(Kar98Motion.Clip.EMPTY_INTRO, snapshot);
        assertEquals(packet, Kar98Motion.decodeM870(packet.encode()));
        assertNull(Kar98Motion.decode(packet.encode()));
        assertNull(Kar98Motion.decodeM870(new Kar98Motion(Kar98Motion.Clip.CLIP_RELOAD, snapshot).encode()));
    }

    private void put(String name, String value) throws IOException {
        Path path = pack.resolve("sample/data/tacz/" + name + ".json");
        Files.createDirectories(path.getParent());
        Files.writeString(path, value);
    }
}
