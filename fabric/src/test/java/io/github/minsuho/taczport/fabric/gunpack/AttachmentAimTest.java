package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AttachmentAimTest {
    @Test
    void mixesSecondsPercentAndMultiplierAndUsesTheCompleteOverride() {
        var root = new CompoundTag();
        var saved = paper(root);
        fit(saved, "pack_scope", "tacz:scope_standard_8x");
        fit(saved, "pack_laser", "tacz:laser_lopro");
        var definitions = Map.of(
                "tacz:scope_standard_8x", part(AttachmentStats.Slot.SCOPE, """
                        {"ads_addend":0.09}
                        """),
                "tacz:laser_lopro", part(AttachmentStats.Slot.LASER, """
                        {"ads":{"addend":0.1,"percent":0.25,"multiplier":0.8}}
                        """));
        var common = rules("""
                {"allow_attachment_types":["scope","laser"]}
                """);
        assertEquals(.39f, common.apply("tacz:mrad", root, definitions).aimSeconds(.2f), 1e-6);
        var override = rules("""
                {"allow_attachment_types":["scope","laser"],"exclusive_attachments":{
                  "tacz:scope_standard_8x":{"ads_addend":0.04},
                  "tacz:laser_lopro":{"ads":{"addend":-0.05},"ads_addend":0.4}
                }}
                """);
        assertEquals(.19f, override.apply("tacz:mrad", root, definitions).aimSeconds(.2f), 1e-6);
        saved.remove("taczport:pack_scope");
        saved.remove("taczport:pack_scope_item");
        assertEquals(.15f, override.apply("tacz:mrad", root, definitions).aimSeconds(.2f), 1e-6);
    }

    @Test
    void bundledContenderCountsAndVisualPsoAndDamagedValuesStayNeutral() {
        var root = new CompoundTag();
        var saved = paper(root);
        var rules = rules("""
                {"allow_attachment_types":["scope"],"builtin_attachments":{
                  "scope":{"default_attached":"tacz:scope_pso_1"}}}
                """);
        var definitions = Map.of(
                "tacz:scope_contender", part(AttachmentStats.Slot.SCOPE, "{\"ads_addend\":0.05}"),
                "tacz:scope_pso_1", part(AttachmentStats.Slot.SCOPE, "{\"ads_addend\":0.12}"));
        assertEquals(.25f, rules.apply("tacz:svd", root, definitions).aimSeconds(.25f));
        saved.putString("taczport:pack_scope", "tacz:scope_contender");
        assertEquals(.3f, rules.apply("tacz:m107", root, definitions).aimSeconds(.25f), 1e-6);
        saved.putString("taczport:pack_scope_item", "malformed");
        assertEquals(.25f, rules.apply("tacz:m107", root, definitions).aimSeconds(.25f));
        fit(saved, "pack_scope", "tacz:scope_contender");
        var invalid = Map.of("tacz:scope_contender",
                part(AttachmentStats.Slot.SCOPE, "{\"ads\":{\"multiplier\":1e999}}"));
        assertEquals(.25f, rules.apply("tacz:m107", root, invalid).aimSeconds(.25f));
    }

    @Test
    void reversalAndEquipmentTimingChangesContinueFromTheCurrentRawProgress() {
        var enter = new AimTransition(0, 0, true, .4f);
        long at = 100_000_000;
        assertEquals(.25f, enter.raw(at), 1e-6);
        var release = enter.change(false, .4f, at);
        assertEquals(enter.pose(at), release.pose(at));
        assertEquals(.125f, release.raw(at + 50_000_000), 1e-6);
        assertSame(release, release.change(false, .4f, at + 50_000_000));
        assertEquals(0f, release.raw(at + 100_000_000), 1e-6);

        var modified = enter.change(true, .2f, at);
        assertEquals(enter.pose(at), modified.pose(at));
        assertEquals(.75f, modified.raw(at + 100_000_000), 1e-6);
        assertEquals(1f, modified.raw(at + 150_000_000), 1e-6);
        assertEquals(0f, modified.change(false, 0f, at).pose(at));
    }

    private static AttachmentStats.Rules rules(String value) {
        return AttachmentStats.Rules.read(json(value), "test");
    }

    private static AttachmentStats.Definition part(AttachmentStats.Slot slot, String value) {
        return new AttachmentStats.Definition(slot, AttachmentStats.Modifier.read(json(value), "test"));
    }

    private static JsonObject json(String value) {
        return JsonParser.parseString(value).getAsJsonObject();
    }

    private static CompoundTag paper(CompoundTag root) {
        var saved = new CompoundTag();
        root.put("PublicBukkitValues", saved);
        return saved;
    }

    private static void fit(CompoundTag tag, String slot, String id) {
        tag.putString("taczport:" + slot, id);
        tag.putByteArray("taczport:" + slot + "_item", new byte[]{1});
    }
}
