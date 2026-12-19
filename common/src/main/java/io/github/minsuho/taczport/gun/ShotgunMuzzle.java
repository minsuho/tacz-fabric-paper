package io.github.minsuho.taczport.gun;

import java.util.Set;

public enum ShotgunMuzzle {
    MASTIFF("tacz:muzzle_brake_mastiff_sg", "Mastiff Shotgun Muzzle Brake"),
    CHOKE("tacz:muzzle_choke_sg", "Shotgun Choke"),
    SILENCER("tacz:muzzle_silencer_sg", "12 Gauge Silencer");

    public static final Set<String> HOSTS = Set.of(
            GunType.AA12_ID, M1014Reload.GUN_ID, GunType.M1897_ID, GunType.M870_ID, GunType.SPAS_12_ID);

    public final String id;
    public final String itemName;

    ShotgunMuzzle(String id, String itemName) {
        this.id = id;
        this.itemName = itemName;
    }

    public static ShotgunMuzzle fromId(String id) {
        if (id == null) {
            return null;
        }
        return switch (id) {
            case "tacz:muzzle_brake_mastiff_sg" -> MASTIFF;
            case "tacz:muzzle_choke_sg" -> CHOKE;
            case "tacz:muzzle_silencer_sg" -> SILENCER;
            default -> null;
        };
    }
}
