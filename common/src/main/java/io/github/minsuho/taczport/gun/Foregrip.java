package io.github.minsuho.taczport.gun;

import java.util.Set;

public enum Foregrip {
    MILITARY("tacz:grip_vertical_military", "Military Vertical Grip", true),
    RANGER("tacz:grip_vertical_ranger", "Ranger Vertical Grip", true),
    TALON("tacz:grip_vertical_talon", "Talon Vertical Grip", true),
    OSOVETS_BLACK("tacz:grip_osovets_black", "P-2 Grip", true),
    RK0("tacz:grip_rk0", "RK-0 Grip", true),
    RK1_B25U("tacz:grip_rk1_b25u", "RK-1 B25U Grip", true),
    RK6("tacz:grip_rk6", "RK-6 Grip", true),
    TD("tacz:grip_td", "TD Grip", true),
    COBRA("tacz:grip_cobra", "SI Grip", false),
    MAGPUL_AFG("tacz:grip_magpul_afg", "Magpul AFG Angled Grip", false),
    MAGPUL_AFG_2("tacz:grip_magpul_afg_2", "Talon AFG1 Handstop", false),
    SE_5("tacz:grip_se_5", "SE-5 Express Grip", false),
    TROY("tacz:grip_troy", "TROY Modular Angled Grip", false);

    public static final Set<String> HOSTS = Set.of(
            "tacz:aa12", "tacz:ak12", "tacz:ak74m", "tacz:fn_evolys", "tacz:fn_fal", "tacz:g36k",
            "tacz:hk416d", "tacz:hk_g3", "tacz:hk_mp5a5", "tacz:m16a4", "tacz:m249", "tacz:m4a1", "tacz:mcx_spear_lt",
            "tacz:mk14", "tacz:mk18", "tacz:qbz_191", "tacz:qbz_95", "tacz:qr_24", "tacz:scar_h", "tacz:scar_l",
            "tacz:scar_mk20", "tacz:sks_tactical", "tacz:spr15hb", "tacz:ump45", "tacz:urgi", "tacz:vector45");

    public final String id;
    public final String itemName;

    private final boolean vectorCompatible;

    Foregrip(String id, String itemName, boolean vectorCompatible) {
        this.id = id;
        this.itemName = itemName;
        this.vectorCompatible = vectorCompatible;
    }

    public boolean supportsHost(String gunId) {
        return gunId != null && HOSTS.contains(gunId) && (vectorCompatible || !GunType.VECTOR45_ID.equals(gunId));
    }

    public static Foregrip fromId(String id) {
        if (id == null) {
            return null;
        }
        return switch (id) {
            case "tacz:grip_vertical_military" -> MILITARY;
            case "tacz:grip_vertical_ranger" -> RANGER;
            case "tacz:grip_vertical_talon" -> TALON;
            case "tacz:grip_osovets_black" -> OSOVETS_BLACK;
            case "tacz:grip_rk0" -> RK0;
            case "tacz:grip_rk1_b25u" -> RK1_B25U;
            case "tacz:grip_rk6" -> RK6;
            case "tacz:grip_td" -> TD;
            case "tacz:grip_cobra" -> COBRA;
            case "tacz:grip_magpul_afg" -> MAGPUL_AFG;
            case "tacz:grip_magpul_afg_2" -> MAGPUL_AFG_2;
            case "tacz:grip_se_5" -> SE_5;
            case "tacz:grip_troy" -> TROY;
            default -> null;
        };
    }
}
