package io.github.minsuho.taczport.gun;

import java.util.Set;

public enum Foregrip {
    MILITARY("tacz:grip_vertical_military", "Military Vertical Grip"),
    RANGER("tacz:grip_vertical_ranger", "Ranger Vertical Grip"),
    TALON("tacz:grip_vertical_talon", "Talon Vertical Grip"),
    OSOVETS_BLACK("tacz:grip_osovets_black", "P-2 Grip"),
    RK0("tacz:grip_rk0", "RK-0 Grip"),
    RK1_B25U("tacz:grip_rk1_b25u", "RK-1 B25U Grip"),
    RK6("tacz:grip_rk6", "RK-6 Grip"),
    TD("tacz:grip_td", "TD Grip");

    public static final Set<String> HOSTS = Set.of(
            "tacz:aa12", "tacz:ak12", "tacz:ak74m", "tacz:fn_evolys", "tacz:fn_fal", "tacz:g36k",
            "tacz:hk416d", "tacz:hk_g3", "tacz:hk_mp5a5", "tacz:m16a4", "tacz:m249", "tacz:m4a1", "tacz:mcx_spear_lt",
            "tacz:mk14", "tacz:mk18", "tacz:qbz_191", "tacz:qbz_95", "tacz:qr_24", "tacz:scar_h", "tacz:scar_l",
            "tacz:scar_mk20", "tacz:sks_tactical", "tacz:spr15hb", "tacz:ump45", "tacz:urgi", "tacz:vector45");

    public final String id;
    public final String itemName;

    Foregrip(String id, String itemName) {
        this.id = id;
        this.itemName = itemName;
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
            default -> null;
        };
    }
}
