package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.github.minsuho.taczport.fabric.gunpack.RecoilAttachments.Slot.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RecoilAttachmentsTest {
    private static final String STOCK_ID = "tacz:stock_m4ss";
    private static final String BRAKE = "tacz:muzzle_brake_pioneer";
    private static final String GRIP_ID = "tacz:grip_vertical_military";
    private static final String SCOUT = "tacz:scope_standard_8x";
    private static final String SHELL = "tacz:ammo_mod_overpressure_recoil";

    private static final Map<String, RecoilAttachments.Definition> PARTS = Map.of(
            STOCK_ID, part(STOCK, "{\"recoil\":{\"pitch\":{\"multiplier\":0.85},\"yaw\":{\"multiplier\":0.9}}}"),
            BRAKE, part(MUZZLE, "{\"recoil\":{\"pitch\":{\"addend\":0.125,\"percent\":0.25,\"multiplier\":0.4}}}"),
            GRIP_ID, part(GRIP, "{\"recoil\":{\"pitch\":{\"multiplier\":0.8},\"yaw\":{\"percent\":-0.25}}}"),
            SCOUT, part(SCOPE, "{\"recoil\":{\"pitch\":{\"multiplier\":0.8}}}"),
            SHELL, part(EXTENDED_MAG, "{\"recoil\":{\"pitch\":{\"multiplier\":1.25}}}"),
            "tacz:oem_stock_tactical", part(STOCK, "{\"recoil\":{\"pitch\":{\"multiplier\":0.9}}}"));

    @Test
    void combinesOrderedSlotsAndRestoresTheRemainingEffectAfterRemoval() {
        var rules = rules("""
                {"allow_attachment_types":["muzzle","stock","grip"]}
                """);
        var data = new CompoundTag();
        data.put("taczport_glock", new CompoundTag());
        data.putString("taczport_m4a1_stock", STOCK_ID);
        fit(data, false, "pack_muzzle", BRAKE);
        fit(data, false, "pack_grip", GRIP_ID);
        assertScale(rules.apply("tacz:m4a1", data, PARTS), (.7f + .125) * 1.25 * .4 * .85 * .8, .7f * .9 * .75);
        data.remove("taczport_pack_grip");
        data.remove("taczport_pack_grip_item");
        assertScale(rules.apply("tacz:m4a1", data, PARTS), (.7f + .125) * 1.25 * .4 * .85, .7f * .9);
        data.remove("taczport_pack_muzzle");
        data.remove("taczport_m4a1_stock");
        assertScale(rules.apply("tacz:m4a1", data, PARTS), .7f, .7f);
        data.putString("taczport_m4a1_stock", "tacz:oem_stock_tactical");
        assertScale(rules.apply("tacz:m4a1", data, PARTS), .7f * .9, .7f);
    }

    @Test
    void anExclusiveLegacyOrEmptyDefinitionReplacesTheCompleteCommonProperty() {
        var root = new CompoundTag();
        var paper = new CompoundTag();
        root.put("PublicBukkitValues", paper);
        fit(paper, true, "pack_scope", SCOUT);
        var rules = rules("""
                {"allow_attachment_types":["scope"], "exclusive_attachments":{
                  "tacz:scope_standard_8x":{"recoil_modifier":{"yaw":-0.2}}
                }}
                """);
        assertScale(rules.apply("tacz:scar_h", root, PARTS), .7f, .7f * (1 + (float) -.2));
        var neutral = rules("""
                {"allow_attachment_types":["scope"], "exclusive_attachments":{"tacz:scope_standard_8x":{}}}
                """);
        assertScale(neutral.apply("tacz:scar_h", root, PARTS), .7f, .7f);
        paper.putString("taczport:pack_scope_item", "corrupt");
        assertScale(rules.apply("tacz:scar_h", root, PARTS), .7f, .7f);
    }

    @Test
    void keepsDisplayFallbackAndConflictingOrUnsupportedSlotsNeutral() {
        var root = new CompoundTag();
        var paper = new CompoundTag();
        root.put("PublicBukkitValues", paper);
        var rules = rules("""
                {"allow_attachment_types":["stock","extended_mag"],"builtin_attachments":{
                  "stock":{"default_attached":"tacz:oem_stock_tactical"}
                }}
                """);
        assertScale(rules.apply("tacz:db_short", root, PARTS), .7f, .7f);
        fit(paper, true, "ammo_modifier", SHELL);
        assertScale(rules.apply("tacz:db_short", root, PARTS), .7f * 1.25, .7f);
        assertScale(rules.apply("tacz:db_long", root, PARTS), .7f, .7f);
        paper.putString("taczport:extended_magazine_id", "tacz:extended_mag_1");
        assertScale(rules.apply("tacz:db_short", root, PARTS), .7f, .7f);
        paper.remove("taczport:extended_magazine_id");
        assertScale(rules("{\"allow_attachment_types\":[\"stock\"]}").apply("tacz:db_short", root, PARTS), .7f, .7f);
    }

    @Test
    void isolatesMalformedAndScriptedAxesAndHonorsModernPrecedence() {
        var root = new CompoundTag();
        var paper = new CompoundTag();
        root.put("PublicBukkitValues", paper);
        fit(paper, true, "pack_scope", SCOUT);
        var rules = rules("""
                {"allow_attachment_types":["scope"], "exclusive_attachments":{"tacz:scope_standard_8x":{
                  "recoil_modifier":{"pitch":0.5,"yaw":0.5},
                  "recoil":{"pitch":{"function":"return value*2","multiplier":2},"yaw":{"multiplier":-0.5}}
                }}}
                """);
        assertScale(rules.apply("tacz:scar_h", root, PARTS), .7f, 0);
        var invalid = rules("""
                {"allow_attachment_types":["scope"], "exclusive_attachments":{"tacz:scope_standard_8x":{
                  "recoil":{"pitch":{"multiplier":1e999},"yaw":{"function":{},"percent":0.5}}
                }}}
                """);
        assertScale(invalid.apply("tacz:scar_h", root, PARTS), .7f, .7f);
    }

    private static JsonObject json(String value) {
        return JsonParser.parseString(value).getAsJsonObject();
    }

    private static RecoilAttachments.Rules rules(String value) {
        return RecoilAttachments.Rules.read(json(value), "test");
    }

    private static RecoilAttachments.Definition part(RecoilAttachments.Slot slot, String value) {
        return new RecoilAttachments.Definition(slot, RecoilAttachments.Modifier.read(json(value), "test"));
    }

    private static void assertScale(RecoilAttachments.Scale scale, double pitch, double yaw) {
        assertEquals((float) pitch, scale.pitch().apply(.7f), 1e-6f);
        assertEquals((float) yaw, scale.yaw().apply(.7f), 1e-6f);
    }

    private static void fit(CompoundTag data, boolean paper, String slot, String id) {
        String key = (paper ? "taczport:" : "taczport_") + slot;
        data.putString(key, id);
        if (paper) {
            data.putByteArray(key + "_item", new byte[]{1});
        } else {
            var saved = new CompoundTag();
            saved.putString("id", "minecraft:nether_brick");
            data.put(key + "_item", saved);
        }
    }
}
