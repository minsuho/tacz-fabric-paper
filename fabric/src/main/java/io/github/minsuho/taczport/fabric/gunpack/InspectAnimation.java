package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;

import java.util.Map;

final class InspectAnimation {
    private InspectAnimation() {
    }

    static void load(JsonObject animations, Map<String, PackAnimation> clips) {
        for (var entry : animations.entrySet()) {
            String name = entry.getKey();
            if ((name.equals("inspect") || name.startsWith("inspect_")) && entry.getValue() instanceof JsonObject clip) {
                try {
                    clips.put(name, PackAnimation.read(clip, false));
                } catch (IllegalArgumentException | IllegalStateException | ClassCastException | NullPointerException malformed) {
                    // A missing inspect track must not disable the rest of the model.
                }
            }
        }
    }

    // Clip selection from the fixed default pack's main-track state machines.
    static String clip(String id, int ammo, boolean chambered, int tier, boolean burst, boolean overheated) {
        boolean empty = ammo == 0 && !chambered;
        String base = empty ? "inspect_empty" : "inspect";
        return switch (id) {
            case "tacz:minigun" -> overheated ? null : base;
            case "tacz:hk_mk23" -> burst ? base : base + "_pump";
            case "tacz:m870" -> ammo == 0 && chambered ? "inspect_01" : base;
            case "tacz:spas_12" -> (ammo == 0 && chambered ? "inspect_1" : base) + (burst ? "_semi" : "");
            case "tacz:ak47", "tacz:ak74m", "tacz:hk_g3", "tacz:hk_mp5a5" ->
                    tier > 0 ? base + "_xmag" : base;
            case "tacz:b93r", "tacz:g36k", "tacz:sks_tactical" ->
                    tier > 0 ? base + "_xmag_" + tier : base;
            case "tacz:deagle", "tacz:deagle_golden", "tacz:rpk" ->
                    !empty && tier > 0 ? base + "_xmag" : base;
            case "tacz:hcar", "tacz:hk_mp7a1" -> tier == 3 ? base + "_xmag_3" : base;
            case "tacz:hk416d" -> tier == 3 ? base + "_xmag_3" : !empty && tier > 0 ? base + "_xmag_12" : base;
            case "tacz:m107" -> tier >= 2 ? base + "_xmag" : base;
            case "tacz:scar_mk20" -> tier == 3 ? base + "_xmag" : base;
            case "tacz:scar_h", "tacz:scar_l" -> tier == 0 ? base
                    : empty ? base + (tier == 3 ? "_xmag_3" : "_xmag_12") : base + "_xmag";
            case "tacz:vector45" -> tier == 0 ? base : base + (tier == 1 ? "_xmag_1" : "_xmag_23");
            default -> base;
        };
    }

    static boolean interruptsOnMode(String id) {
        return switch (id) {
            case "tacz:ak12", "tacz:ak47", "tacz:ak74m", "tacz:b93r", "tacz:fn_fal", "tacz:g36k", "tacz:hcar",
                    "tacz:hk416d", "tacz:hk_g3", "tacz:hk_mp5a5", "tacz:hk_mp7a1", "tacz:m4a1", "tacz:mcx_spear_lt",
                    "tacz:mk14", "tacz:mk18", "tacz:qbz_191", "tacz:qr_24", "tacz:rpk", "tacz:scar_h", "tacz:scar_l",
                    "tacz:spas_12", "tacz:spr15hb", "tacz:urgi", "tacz:vector45" -> true;
            default -> false;
        };
    }
}
