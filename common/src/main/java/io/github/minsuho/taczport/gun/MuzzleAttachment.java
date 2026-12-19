package io.github.minsuho.taczport.gun;

import java.util.Set;

public enum MuzzleAttachment {
    MASTIFF("tacz:muzzle_brake_mastiff_sg", "Mastiff Shotgun Muzzle Brake"),
    CHOKE("tacz:muzzle_choke_sg", "Shotgun Choke"),
    SILENCER("tacz:muzzle_silencer_sg", "12 Gauge Silencer"),
    MIRAGE("tacz:muzzle_silencer_mirage", "Mirage Silencer"),
    PTILOPSIS("tacz:muzzle_silencer_ptilopsis", "PO-2 \"Ptilopsis\" Silencer"),
    WRAITH("tacz:muzzle_silencer_wraith", "Wraith Silencer");

    private static final Set<String> SHOTGUN_HOSTS = Set.of(
            GunType.AA12_ID, M1014Reload.GUN_ID, GunType.M1897_ID, GunType.M870_ID, GunType.SPAS_12_ID);
    private static final Set<String> PISTOL_HOSTS = Set.of(
            GunType.B93R_ID, GunType.DEAGLE_ID, GunType.GLOCK_17_ID, GunType.HK_MK23_ID,
            "tacz:hk_mp5a5", "tacz:hk_mp7a1", "tacz:m1911", "tacz:m9a4", "tacz:p320",
            GunType.P90_ID, "tacz:tec_9", "tacz:ump45", "tacz:uzi", "tacz:vector45");

    public boolean supportsHost(String id) {
        return id != null && switch (this) {
            case MASTIFF, CHOKE, SILENCER -> SHOTGUN_HOSTS.contains(id);
            case MIRAGE, PTILOPSIS, WRAITH -> PISTOL_HOSTS.contains(id);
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
            default -> null;
        };
    }
}
