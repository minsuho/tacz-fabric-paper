package io.github.minsuho.taczport.gun;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class PistolLightMagazineTest {
    @TempDir Path packs;

    @Test
    void usesThePackTimingCapacityAndCaliberForEachPistol() throws IOException {
        put("index/ammo/45acp", "{\"stack_size\":60}");
        put("index/ammo/9mm", "{\"stack_size\":60}");
        put("index/ammo/50ae", "{\"stack_size\":48}");
        put("tacz_tags/attachments/light_extended_mag", """
                ["tacz:light_extended_mag_1","tacz:light_extended_mag_2","tacz:light_extended_mag_3"]
                """);
        var parts = List.of(ExtendedMagazine.Part.LIGHT_LEVEL_1, ExtendedMagazine.Part.LIGHT_LEVEL_2,
                ExtendedMagazine.Part.LIGHT_LEVEL_3);
        for (var part : parts) {
            String path = part.id.substring(5);
            put("index/attachments/" + path, "{\"type\":\"extended_mag\",\"data\":\"" + part.id + "\"}");
            put("data/attachments/" + path, "{\"extended_mag_level\":" + part.level + "}");
        }
        String m1911 = magazine("45acp", 7, "[9,12,14]", "1.16", "1.7", "1.5", "2");
        String m9a4 = magazine("9mm", 17, "[20,25,30]", "1.13", "1.73", "1.58", "2");
        String timeless = magazine("50ae", 8, "[9,11,13]", "1.16", "1.98", "1.96", "2.48")
                .stripTrailing().replaceFirst("}$", """
                ,"script":"tacz:xmag_reload_logic","script_param":{
                  "reload_feed":1.2,"reload_cooldown":1.64,"empty_feed":1.5,"empty_cooldown":2,
                  "reload_xmag_1_feed":1.28,"reload_xmag_1_cooldown":1.65,"empty_xmag_1_feed":2.03,"empty_xmag_1_cooldown":2.23,
                  "reload_xmag_2_feed":1.45,"reload_xmag_2_cooldown":1.65,"empty_xmag_2_feed":2.03,"empty_xmag_2_cooldown":2.23,
                  "reload_xmag_3_feed":1.53,"reload_xmag_3_cooldown":1.65,"empty_xmag_3_feed":2.03,"empty_xmag_3_cooldown":2.23}}
                """);
        addGun("m1911", m1911);
        addGun("m9a4", m9a4);
        addGun("timeless50", timeless);
        var catalog = GunPackCatalog.load(packs, message -> fail(message));

        assertProfile(catalog, GunType.M1911_ID, 7, List.of(9, 12, 14),
                List.of(timing(24, 34, 30, 40), timing(24, 34, 30, 40), timing(24, 34, 30, 40), timing(24, 34, 30, 40)), parts);
        assertProfile(catalog, GunType.M9A4_ID, 17, List.of(20, 25, 30),
                List.of(timing(23, 35, 32, 40), timing(23, 35, 32, 40), timing(23, 35, 32, 40), timing(23, 35, 32, 40)), parts);
        assertProfile(catalog, GunType.TIMELESS50_ID, 8, List.of(9, 11, 13),
                List.of(timing(24, 33, 30, 40), timing(26, 33, 41, 45), timing(29, 33, 41, 45), timing(31, 33, 41, 45)), parts);

        put("data/guns/m1911", m1911.replace("\"tacz:45acp\"", "\"tacz:9mm\""));
        put("data/guns/m9a4", m9a4.replace("[20,25,30]", "[20,25,29]"));
        put("tacz_tags/attachments/allow_attachments/timeless50", "[\"#tacz:extended_mag\"]");
        var altered = GunPackCatalog.load(packs, ignored -> {});
        assertFalse(altered.hasMagazineSlot(altered.externalGun(GunType.M1911_ID)));
        assertNull(altered.extendedMagazine(altered.externalGun(GunType.M9A4_ID), parts.getLast()));
        assertFalse(altered.hasMagazineSlot(altered.externalGun(GunType.TIMELESS50_ID)));
    }

    private static void assertProfile(GunPackCatalog catalog, String id, int base, List<Integer> limits,
                                      List<ExtendedMagazine.Timing> expected, List<ExtendedMagazine.Part> parts) {
        var gun = catalog.externalGun(id);
        assertEquals(base, gun.capacity);
        assertEquals(expected.getFirst(), timing(gun.tacticalFeed, gun.tacticalReady, gun.emptyFeed, gun.emptyReady));
        assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.LEVEL_1));
        assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.SHOTGUN_LEVEL_1));
        for (int i = 0; i < parts.size(); i++) {
            var extension = catalog.extendedMagazine(gun, parts.get(i));
            assertEquals(limits.get(i), extension.capacity());
            assertEquals(expected.get(i + 1), extension.timing());
            var loaded = gun.craftItem().exchangeMagazine(extension).load(extension.capacity());
            assertEquals(extension.capacity() - 1, loaded.magazine());
            assertTrue(loaded.chambered());
            var tactical = loaded.load(1);
            assertEquals(extension.capacity(), tactical.magazine());
            assertTrue(tactical.exchangeMagazine(null).chambered());
        }
    }

    private static ExtendedMagazine.Timing timing(int tacticalFeed, int tacticalEnd, int emptyFeed, int emptyEnd) {
        return new ExtendedMagazine.Timing(tacticalFeed, tacticalEnd, emptyFeed, emptyEnd);
    }

    private static String magazine(String ammo, int base, String ext, String tacFeed, String tacEnd, String emptyFeed, String emptyEnd) {
        return """
                {"ammo":"tacz:%s","ammo_amount":%d,"extended_mag_ammo_amount":%s,"bolt":"closed_bolt",
                 "fire_mode":["semi"],"rpm":300,"allow_attachment_types":["extended_mag"],
                 "reload":{"type":"magazine","feed":{"tactical":%s,"empty":%s},"cooldown":{"tactical":%s,"empty":%s}}}
                """.formatted(ammo, base, ext, tacFeed, emptyFeed, tacEnd, emptyEnd);
    }

    private void addGun(String name, String definition) throws IOException {
        put("index/guns/" + name, "{\"data\":\"tacz:" + name + "\"}");
        put("data/guns/" + name, definition);
        put("tacz_tags/attachments/allow_attachments/" + name, "[\"#tacz:light_extended_mag\"]");
    }

    private void put(String path, String text) throws IOException {
        var file = packs.resolve("official/data/tacz/" + path + ".json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }
}
