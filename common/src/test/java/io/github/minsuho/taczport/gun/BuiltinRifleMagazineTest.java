package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class BuiltinRifleMagazineTest {
    @TempDir Path packs;

    @Test
    void builtInStorageAndShotModesUseOnlyTheirOfficialStandardParts() throws IOException {
        put("tacz_tags/attachments/extended_mag", """
                ["tacz:extended_mag_1","tacz:extended_mag_2","tacz:extended_mag_3"]
                """);
        var parts = List.of(ExtendedMagazine.Part.LEVEL_1, ExtendedMagazine.Part.LEVEL_2,
                ExtendedMagazine.Part.LEVEL_3);
        for (var part : parts) {
            String path = part.id.substring(5);
            put("index/attachments/" + path, "{\"type\":\"extended_mag\",\"data\":\"" + part.id + "\"}");
            put("data/attachments/" + path, "{\"extended_mag_level\":" + part.level + "}");
        }
        addGun(GunType.M4A1, new int[]{40, 50, 60}, new double[][]{
                {1.46, 2.29, 2.29, 2.67}, {1.46, 2.29, 2.29, 2.67}, {1.46, 2.29, 2.29, 2.67}});
        addGun(GunType.HK416D, new int[]{40, 50, 100}, new double[][]{
                {1.87, 2.27, 2.23, 2.7}, {2.17, 2.67, 2.37, 2.83}, {2.83, 3.36, 3.25, 3.38}});
        var catalog = GunPackCatalog.load(packs, message -> fail(message));

        check(catalog, GunType.M4A1, parts, new int[]{40, 50, 60}, new int[][]{
                {30, 46, 46, 54}, {30, 46, 46, 54}, {30, 46, 46, 54}});
        check(catalog, GunType.HK416D, parts, new int[]{40, 50, 100}, new int[][]{
                {38, 46, 45, 54}, {44, 54, 48, 57}, {57, 68, 65, 68}});

        Files.delete(packs.resolve("official/data/tacz/index/attachments/extended_mag_2.json"));
        put("tacz_tags/attachments/allow_attachments/hk416d", "[\"#tacz:light_extended_mag\"]");
        var incomplete = GunPackCatalog.load(packs, message -> fail(message));
        assertNull(incomplete.extendedMagazine(GunType.M4A1, parts.get(1)));
        assertNotNull(incomplete.extendedMagazine(GunType.M4A1, parts.getLast()));
        assertFalse(incomplete.hasMagazineSlot(GunType.HK416D));
        assertFalse(GunPackCatalog.empty().hasMagazineSlot(GunType.M4A1));
    }

    private static void check(GunPackCatalog catalog, GunType gun, List<ExtendedMagazine.Part> parts,
                              int[] capacities, int[][] ticks) {
        assertSame(gun, GunType.fromStorageTag(gun.storageTag));
        assertNull(catalog.externalGun(gun.packId));
        assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.LIGHT_LEVEL_1));
        for (int i = 0; i < capacities.length; i++) {
            var profile = catalog.extendedMagazine(gun, parts.get(i));
            assertEquals(capacities[i], profile.capacity());
            var t = ticks[i];
            var timing = new ExtendedMagazine.Timing(t[0], t[1], t[2], t[3]);
            assertEquals(timing, profile.timing(gun.defaultMode()));
            var loaded = gun.craftItem().exchangeMagazine(profile).load(profile.capacity()).load(1);
            assertEquals(profile.capacity(), loaded.magazine());
            assertTrue(loaded.chambered());
            assertEquals(gun.defaultMode(), loaded.fireMode());
            assertTrue(loaded.exchangeMagazine(null).chambered());
        }
    }

    @Test
    void builtInStateAndAudioAcceptOnlyTheNewHostMaximumWithoutChangingRequestBytes() {
        var request = new GlockProtocol.Request(UUID.randomUUID(), 9, 1, GlockProtocol.Action.RELOAD);
        byte[] wire = GlockProtocol.encode(request);
        assertEquals(33, wire.length);
        assertEquals(request, GlockProtocol.request(wire));
        var guns = List.of(GunType.M4A1, GunType.HK416D);
        var maximums = List.of(60, 100);
        for (int i = 0; i < guns.size(); i++) {
            var gun = guns.get(i);
            int maximum = maximums.get(i);
            for (int rounds : new int[]{gun.capacity, maximum, maximum + 1}) {
                var state = new GlockProtocol.Snapshot(request.session(), 9, 7, rounds, 60, true, false, false,
                        GlockProtocol.Effect.SHOT);
                assertEquals(rounds <= maximum ? new GlockProtocol.AudioState(state, null) : null,
                        GlockProtocol.gunState(GlockProtocol.encode(state), gun));
                var cue = GlockProtocol.AudioCue.START;
                assertEquals(rounds <= maximum ? new GlockProtocol.AudioState(state, cue) : null,
                        GlockProtocol.gunState(GlockProtocol.encodeGunState(state, cue), gun));
            }
        }
    }

    private void addGun(GunType gun, int[] caps, double[][] times) throws IOException {
        String name = gun.packId.substring(5);
        put("index/guns/" + name, "{\"data\":\"" + gun.packId + "\"}");
        String modes = "\"auto\",\"semi\"";
        var params = new java.util.StringJoiner(",", "{", "}");
        for (int i = 0; i < times.length; i++) {
            String stage = "_xmag_" + (i + 1);
            params.add("\"reload" + stage + "_feed\":" + times[i][0]);
            params.add("\"reload" + stage + "_cooldown\":" + times[i][1]);
            params.add("\"empty" + stage + "_feed\":" + times[i][2]);
            params.add("\"empty" + stage + "_cooldown\":" + times[i][3]);
        }
        put("data/guns/" + name, """
                {"ammo":"%s","ammo_amount":%d,"bolt":"closed_bolt","fire_mode":[%s],"rpm":400,
                 "extended_mag_ammo_amount":%s,"allow_attachment_types":["extended_mag"],
                 "reload":{"type":"magazine"},"script":"tacz:xmag_reload_logic","script_param":%s}
                """.formatted(gun.ammoType.packId, gun.capacity, modes, java.util.Arrays.toString(caps), params));
        put("tacz_tags/attachments/allow_attachments/" + name, "[\"#tacz:extended_mag\",\"tacz:light_extended_mag_1\"]");
    }

    private void put(String id, String value) throws IOException {
        var file = packs.resolve("official/data/tacz/" + id + ".json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, value);
    }
}
