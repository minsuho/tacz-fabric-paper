package io.github.minsuho.taczport.gun;

import java.util.Set;

/** Physical items in the extended_mag slot with no capacity change. */
public enum AmmoModifier {
    FMJ("tacz:ammo_mod_fmj", "FMJ Ammo Modifier"),
    HP("tacz:ammo_mod_hp", "HP Ammo Modifier"),
    I("tacz:ammo_mod_i", "Incendiary Ammo Modifier"),
    HE("tacz:ammo_mod_he", "High Explosive Ammo"),
    SLUG("tacz:ammo_mod_slug", "Shotgun Slug"),
    OVERPRESSURE_RECOIL("tacz:ammo_mod_overpressure_recoil", "Overpressure Recoil Shell");

    static final Set<String> HOSTS = Set.of(
            "tacz:aa12", "tacz:ai_awp", "tacz:ak12", "tacz:ak47",
            "tacz:ak74m", "tacz:aug", "tacz:b93r", "tacz:cz75",
            "tacz:db_long", "tacz:db_short", "tacz:deagle", "tacz:deagle_golden",
            "tacz:fn_evolys", "tacz:fn_fal", "tacz:g36k", "tacz:glock_17",
            "tacz:hcar", "tacz:hk416d", "tacz:hk_g3", "tacz:hk_mk23",
            "tacz:hk_mp5a5", "tacz:hk_mp7a1", "tacz:hm50b", "tacz:kar98",
            "tacz:lonetrail", "tacz:m1014", "tacz:m107", "tacz:m16a1",
            "tacz:m16a4", "tacz:m1866", "tacz:m1897", "tacz:m1911",
            "tacz:m249", "tacz:m4a1", "tacz:m700", "tacz:m870",
            "tacz:m95", "tacz:m9a4", "tacz:mcx_spear_lt", "tacz:mk14",
            "tacz:mk18", "tacz:mrad", "tacz:p320", "tacz:pkm",
            "tacz:qbz_191", "tacz:qbz_95", "tacz:qr_24", "tacz:rhino357",
            "tacz:rpk", "tacz:scar_h", "tacz:scar_l", "tacz:scar_mk20",
            "tacz:sks_tactical", "tacz:spas_12", "tacz:spr15hb", "tacz:springfield1873",
            "tacz:svd", "tacz:taurus500", "tacz:tec_9", "tacz:timeless50",
            "tacz:type_81", "tacz:ump45", "tacz:urgi", "tacz:uzi",
            "tacz:vector45");

    private static final Set<String> HE_HOSTS = Set.of(
            "tacz:ai_awp", "tacz:deagle", "tacz:deagle_golden", "tacz:hcar",
            "tacz:hm50b", "tacz:m1014", "tacz:m107", "tacz:m870",
            "tacz:m95", "tacz:mk14", "tacz:mrad", "tacz:rpk",
            "tacz:scar_h", "tacz:scar_mk20", "tacz:spas_12", "tacz:svd",
            "tacz:taurus500", "tacz:timeless50");
    private static final Set<String> SLUG_HOSTS = Set.of(
            "tacz:aa12", "tacz:db_long", "tacz:db_short", "tacz:m1014",
            "tacz:m1897", "tacz:m870", "tacz:spas_12");

    public final String id;
    public final String itemName;

    AmmoModifier(String id, String itemName) {
        this.id = id;
        this.itemName = itemName;
    }

    boolean supportsHost(String gunId) {
        return switch (this) {
            case FMJ, HP, I -> HOSTS.contains(gunId);
            case HE -> HE_HOSTS.contains(gunId);
            case SLUG -> SLUG_HOSTS.contains(gunId);
            case OVERPRESSURE_RECOIL -> "tacz:db_short".equals(gunId);
        };
    }

    public static AmmoModifier fromId(String id) {
        if (id == null) {
            return null;
        }
        return switch (id) {
            case "tacz:ammo_mod_fmj" -> FMJ;
            case "tacz:ammo_mod_hp" -> HP;
            case "tacz:ammo_mod_i" -> I;
            case "tacz:ammo_mod_he" -> HE;
            case "tacz:ammo_mod_slug" -> SLUG;
            case "tacz:ammo_mod_overpressure_recoil" -> OVERPRESSURE_RECOIL;
            default -> null;
        };
    }
}
