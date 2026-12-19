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

class BuiltinLightMagazineTest {
    @TempDir Path packs;

    @Test
    void builtInStorageAndShotModesUseOnlyTheirOfficialLightParts() throws IOException {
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
        addGun(GunType.GLOCK_17, new int[]{20, 25, 30}, new double[][]{
                {1.32, 2.10, 1.90, 2.23}, {1.32, 2.10, 1.90, 2.23}, {1.32, 2.10, 1.90, 2.23}});
        addGun(GunType.B93R, new int[]{23, 26, 32}, new double[][]{
                {1.38, 1.90, 1.55, 2.15}, {1.45, 2.08, 1.60, 2.25}, {1.63, 2.40, 1.70, 2.35}});
        addGun(GunType.DEAGLE, new int[]{8, 10, 12}, new double[][]{
                {1.53, 1.93, 1.93, 2.33}, {1.53, 1.93, 1.93, 2.33}, {1.53, 1.93, 1.93, 2.33}});
        var catalog = GunPackCatalog.load(packs, message -> fail(message));

        check(catalog, GunType.GLOCK_17, parts, new int[]{20, 25, 30}, new int[][]{
                {27, 42, 38, 45}, {27, 42, 38, 45}, {27, 42, 38, 45}});
        check(catalog, GunType.B93R, parts, new int[]{23, 26, 32}, new int[][]{
                {28, 38, 31, 43}, {29, 42, 32, 45}, {33, 48, 34, 47}});
        check(catalog, GunType.DEAGLE, parts, new int[]{8, 10, 12}, new int[][]{
                {31, 39, 39, 47}, {31, 39, 39, 47}, {31, 39, 39, 47}});

        Files.delete(packs.resolve("official/data/tacz/index/attachments/light_extended_mag_2.json"));
        put("tacz_tags/attachments/allow_attachments/b93r", "[\"#tacz:extended_mag\"]");
        var incomplete = GunPackCatalog.load(packs, message -> fail(message));
        assertNull(incomplete.extendedMagazine(GunType.GLOCK_17, parts.get(1)));
        assertNotNull(incomplete.extendedMagazine(GunType.DEAGLE, parts.getLast()));
        assertFalse(incomplete.hasMagazineSlot(GunType.B93R));
        assertFalse(GunPackCatalog.empty().hasMagazineSlot(GunType.GLOCK_17));
    }

    private static void check(GunPackCatalog catalog, GunType gun, List<ExtendedMagazine.Part> parts,
                              int[] capacities, int[][] ticks) {
        assertSame(gun, GunType.fromStorageTag(gun.storageTag));
        assertNull(catalog.externalGun(gun.packId));
        assertNull(catalog.extendedMagazine(gun, ExtendedMagazine.Part.LEVEL_1));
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
        var guns = List.of(GunType.GLOCK_17, GunType.B93R, GunType.DEAGLE);
        var maximums = List.of(30, 32, 12);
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
        String modes = gun == GunType.B93R ? "\"burst\",\"semi\"" : "\"semi\"";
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
        put("tacz_tags/attachments/allow_attachments/" + name, "[\"#tacz:light_extended_mag\",\"tacz:extended_mag_1\"]");
    }

    private void put(String id, String value) throws IOException {
        var file = packs.resolve("official/data/tacz/" + id + ".json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, value);
    }
}
