package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.PackGunState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
