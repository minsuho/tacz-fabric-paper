package io.github.minsuho.taczport.gun;

import java.util.Set;

public enum MuzzleAttachment {
    MASTIFF("tacz:muzzle_brake_mastiff_sg", "Mastiff Shotgun Muzzle Brake"),
    CHOKE("tacz:muzzle_choke_sg", "Shotgun Choke"),
    SILENCER("tacz:muzzle_silencer_sg", "12 Gauge Silencer"),
    MIRAGE("tacz:muzzle_silencer_mirage", "Mirage Silencer"),
    PTILOPSIS("tacz:muzzle_silencer_ptilopsis", "PO-2 \"Ptilopsis\" Silencer"),
    WRAITH("tacz:muzzle_silencer_wraith", "Wraith Silencer"),
    PIONEER("tacz:muzzle_brake_pioneer", "Pioneer A3 Brake"),
    CTHULHU("tacz:muzzle_brake_cthulhu", "Cthulhu K7 Brake"),
    CYCLONE_D2("tacz:muzzle_brake_cyclone_d2", "Cyclone D2 Brake"),
    T_REX("tacz:muzzle_brake_trex", "T-Rex Heavy Brake"),
    TRIDENT("tacz:muzzle_compensator_trident", "Tempest Trident Compensator"),
    PHANTOM_S1("tacz:muzzle_silencer_phantom_s1", "Phantom S1 Silencer"),
    URSUS("tacz:muzzle_silencer_ursus", "Ursus Military Standard Silencer"),
    KNIGHT_QD("tacz:muzzle_silencer_knight_qd", "Knight QD Silencer"),
    SOCOM_RC1("tacz:muzzle_silencer_socom_rc1", "SOCOM RC1 Suppressor"),
    VULTURE("tacz:muzzle_silencer_vulture", "Vulture .50 Cal Suppressor"),
    TIMELESS50_BRAKE("tacz:muzzle_brake_timeless50", "Timeless .50 Cal Brake"),
    BAYONET_6H3("tacz:bayonet_6h3", "6H3 Bayonet"),
    BAYONET_M9("tacz:bayonet_m9", "M9 Bayonet"),
    GOLDEN_LONG_BARREL("tacz:deagle_golden_long_barrel", ".357 Golden Deagle Long Barrel");

    private static final Set<String> SHOTGUN_HOSTS = Set.of(
            GunType.AA12_ID, M1014Reload.GUN_ID, GunType.M1897_ID, GunType.M870_ID, GunType.SPAS_12_ID);
    private static final Set<String> PISTOL_HOSTS = Set.of(
            GunType.B93R_ID, GunType.DEAGLE_ID, GunType.GLOCK_17_ID, GunType.HK_MK23_ID,
            "tacz:hk_mp5a5", "tacz:hk_mp7a1", "tacz:m1911", "tacz:m9a4", "tacz:p320",
            GunType.P90_ID, "tacz:tec_9", "tacz:ump45", "tacz:uzi", "tacz:vector45");

    private static final Set<String> STANDARD_HOSTS = Set.of(
            "tacz:ak12", "tacz:ak47", "tacz:ak74m", "tacz:aug",
            "tacz:fn_evolys", "tacz:fn_fal", "tacz:g36k", "tacz:hcar",
            "tacz:hk416d", "tacz:hk_g3", "tacz:hk_mp5a5", "tacz:hk_mp7a1",
            "tacz:m16a1", "tacz:m16a4", "tacz:m249", "tacz:m4a1",
            "tacz:m700", "tacz:mcx_spear_lt", "tacz:mk14", "tacz:mk18",
            "tacz:p90", "tacz:pkm", "tacz:qbz_191", "tacz:qbz_95",
            "tacz:qr_24", "tacz:rpk", "tacz:scar_h", "tacz:scar_l",
            "tacz:scar_mk20", "tacz:sks_tactical", "tacz:spr15hb", "tacz:svd",
            "tacz:type_81", "tacz:ump45", "tacz:urgi", "tacz:uzi",
            "tacz:vector45");

    private static final Set<String> VULTURE_HOSTS = Set.of(GunType.HM50B_ID, GunPackCatalog.M107_ID, GunType.M95_ID);

    private static final Set<String> M9_HOSTS = Set.of(GunType.AUG_ID, "tacz:m16a1", "tacz:m16a4",
            GunType.M4A1_ID, GunType.MK18_ID, "tacz:urgi");

    public static boolean hasSupportedHost(String id) {
        return id != null && (SHOTGUN_HOSTS.contains(id) || PISTOL_HOSTS.contains(id)
                || supportsStandardSilencer(id) || GunType.GOLDEN_DEAGLE_ID.equals(id)
                || VULTURE_HOSTS.contains(id) || GunType.TIMELESS50_ID.equals(id));
    }

    private static boolean supportsStandardSilencer(String id) {
        return STANDARD_HOSTS.contains(id) || GunType.AI_AWP_ID.equals(id) || GunType.MRAD_ID.equals(id);
    }

    public boolean supportsHost(String id) {
        return id != null && switch (this) {
            case MASTIFF, CHOKE, SILENCER -> SHOTGUN_HOSTS.contains(id);
            case MIRAGE, PTILOPSIS, WRAITH -> PISTOL_HOSTS.contains(id);
            case PIONEER, CTHULHU, CYCLONE_D2, T_REX, TRIDENT -> STANDARD_HOSTS.contains(id);
            case PHANTOM_S1 -> supportsStandardSilencer(id) || GunType.GOLDEN_DEAGLE_ID.equals(id);
            case URSUS, KNIGHT_QD, SOCOM_RC1 -> supportsStandardSilencer(id);
            case VULTURE -> VULTURE_HOSTS.contains(id);
            case TIMELESS50_BRAKE -> GunType.TIMELESS50_ID.equals(id);
            case BAYONET_6H3 -> "tacz:ak47".equals(id);
            case BAYONET_M9 -> M9_HOSTS.contains(id);
            case GOLDEN_LONG_BARREL -> GunType.GOLDEN_DEAGLE_ID.equals(id);
        };
    }

    public final String id;
    public final String itemName;

    MuzzleAttachment(String id, String itemName) {
        this.id = id;
        this.itemName = itemName;
    }

    public static MuzzleAttachment fromId(String id) {
        if (id == null) {
            return null;
        }
        return switch (id) {
            case "tacz:muzzle_brake_mastiff_sg" -> MASTIFF;
            case "tacz:muzzle_choke_sg" -> CHOKE;
            case "tacz:muzzle_silencer_sg" -> SILENCER;
            case "tacz:muzzle_silencer_mirage" -> MIRAGE;
            case "tacz:muzzle_silencer_ptilopsis" -> PTILOPSIS;
            case "tacz:muzzle_silencer_wraith" -> WRAITH;
            case "tacz:muzzle_brake_pioneer" -> PIONEER;
            case "tacz:muzzle_brake_cthulhu" -> CTHULHU;
            case "tacz:muzzle_brake_cyclone_d2" -> CYCLONE_D2;
            case "tacz:muzzle_brake_trex" -> T_REX;
            case "tacz:muzzle_compensator_trident" -> TRIDENT;
            case "tacz:muzzle_silencer_phantom_s1" -> PHANTOM_S1;
            case "tacz:muzzle_silencer_ursus" -> URSUS;
            case "tacz:muzzle_silencer_knight_qd" -> KNIGHT_QD;
            case "tacz:muzzle_silencer_socom_rc1" -> SOCOM_RC1;
            case "tacz:muzzle_silencer_vulture" -> VULTURE;
            case "tacz:muzzle_brake_timeless50" -> TIMELESS50_BRAKE;
            case "tacz:bayonet_6h3" -> BAYONET_6H3;
            case "tacz:bayonet_m9" -> BAYONET_M9;
            case "tacz:deagle_golden_long_barrel" -> GOLDEN_LONG_BARREL;
            default -> null;
        };
    }
}
