package io.github.minsuho.taczport.gun;

import java.util.Set;

public enum LaserAttachment {
    COMPACT("tacz:laser_compact", "Compact Laser"),
    NIGHTSTICK("tacz:laser_nightstick", "Nightstick Laser"),
    LOPRO("tacz:laser_lopro", "LoPro Laser"),
    NGAL("tacz:laser_ngal", "NGAL Laser"),
    PEQ6("tacz:laser_peq6", "AN/PEQ-6");

    private static final Set<String> PISTOL_HOSTS = Set.of(
            "tacz:ak12", "tacz:ak74m", GunType.DEAGLE_ID, GunType.GOLDEN_DEAGLE_ID, "tacz:fn_fal",
            "tacz:g36k", GunType.GLOCK_17_ID, GunType.HK416D_ID, "tacz:hk_g3", GunType.HK_MK23_ID,
            "tacz:hk_mp5a5", "tacz:hk_mp7a1", GunType.LONETRAIL_ID, "tacz:m16a4", GunType.M4A1_ID, "tacz:m9a4",
            "tacz:mcx_spear_lt", "tacz:mk14", GunType.MK18_ID, "tacz:p320", GunType.P90_ID, "tacz:qbz_191",
            "tacz:rhino357", "tacz:scar_h", "tacz:scar_l", "tacz:scar_mk20", "tacz:taurus500",
            "tacz:tec_9", GunType.TIMELESS50_ID, "tacz:ump45", "tacz:urgi", "tacz:vector45");
    private static final Set<String> RIFLE_HOSTS = Set.of(
            "tacz:ak12", "tacz:ak74m", GunType.AUG_ID, "tacz:fn_fal", "tacz:g36k", GunType.HCAR_ID,
            GunType.HK416D_ID, "tacz:hk_g3", "tacz:hk_mp7a1", "tacz:m16a4", GunType.M4A1_ID, "tacz:mcx_spear_lt",
            "tacz:mk14", GunType.MK18_ID, GunType.MRAD_ID, "tacz:qbz_191", "tacz:qbz_95", "tacz:qr_24",
            "tacz:scar_h", "tacz:scar_l", "tacz:scar_mk20", "tacz:urgi");

    public final String id;
    public final String itemName;

    LaserAttachment(String id, String itemName) {
        this.id = id;
        this.itemName = itemName;
    }

    public static boolean hasSupportedHost(String id) {
        return id != null && (PISTOL_HOSTS.contains(id) || RIFLE_HOSTS.contains(id));
    }

    public boolean supportsHost(String id) {
        return id != null && switch (this) {
            case COMPACT, NIGHTSTICK -> PISTOL_HOSTS.contains(id);
            case LOPRO, NGAL -> RIFLE_HOSTS.contains(id);
            case PEQ6 -> GunType.HK_MK23_ID.equals(id);
        };
    }

    public static LaserAttachment fromId(String id) {
        if (id == null) {
            return null;
        }
        return switch (id) {
            case "tacz:laser_compact" -> COMPACT;
            case "tacz:laser_nightstick" -> NIGHTSTICK;
            case "tacz:laser_lopro" -> LOPRO;
            case "tacz:laser_ngal" -> NGAL;
            case "tacz:laser_peq6" -> PEQ6;
            default -> null;
        };
    }
}
