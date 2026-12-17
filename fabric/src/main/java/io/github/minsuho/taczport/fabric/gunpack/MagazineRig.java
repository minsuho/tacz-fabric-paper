package io.github.minsuho.taczport.fabric.gunpack;

import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.GunType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

import java.util.List;

record MagazineRig(int[] tiers, int available, int magazine, int additional, int[] rounds) {
    static MagazineRig read(List<GunPackModel.Bone> bones) {
        int[] tiers = new int[bones.size()];
        int[] rounds = new int[bones.size()];
        int available = 0;
        for (int i = 0; i < bones.size(); i++) {
            var bone = bones.get(i);
            tiers[i] = switch (bone.name()) {
                case "mag_standard" -> 0;
                case "mag_extended_1" -> 1;
                case "mag_extended_2" -> 2;
                case "mag_extended_3" -> 3;
                default -> bone.parent() < 0 ? -1 : tiers[bone.parent()];
            };
            if (tiers[i] >= 0 && !bone.quads().isEmpty()) {
                available |= 1 << tiers[i];
            }
            rounds[i] = switch (bone.name()) {
                case "bullet" -> 1;
                case "bullet_in_mag" -> 2;
                default -> bone.parent() < 0 ? 0 : rounds[bone.parent()];
            };
        }
        int magazine = GunPackModel.findBone(bones, "magazine");
        if (magazine < 0) {
            magazine = GunPackModel.findBone(bones, "magzine");
        }
        return new MagazineRig(tiers, available, magazine, GunPackModel.findBone(bones, "additional_magazine"), rounds);
    }

    int displayedTier(int requested) {
        return (available & (1 << requested)) != 0 ? requested : 0;
    }

    static int equippedTier(String gunId, ItemStack stack) {
        if (baseMagazineOnly(gunId)) {
            return 0;
        }
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) {
            return 0;
        }
        var data = custom.copyTag();
        var part = ExtendedMagazine.Part.fromId(data.getStringOr("taczport_extended_magazine_id",
                data.getCompoundOrEmpty("PublicBukkitValues").getStringOr("taczport:extended_magazine_id", "")));
        if (part == null) {
            return 0;
        }
        boolean sniperPart = switch (part) {
            case SNIPER_LEVEL_1, SNIPER_LEVEL_2, SNIPER_LEVEL_3 -> true;
            default -> false;
        };
        if (sniperPart || sniperGun(gunId)) {
            return sniperPart && sniperGun(gunId) ? part.level : 0;
        }
        boolean lightPart = switch (part) {
            case LIGHT_LEVEL_1, LIGHT_LEVEL_2, LIGHT_LEVEL_3 -> true;
            default -> false;
        };
        boolean lightGun = switch (gunId) {
            case GunType.MP5A5_ID, GunType.MP7A1_ID, GunType.UMP45_ID, GunType.VECTOR45_ID, GunType.CZ75_ID,
                    GunType.GOLDEN_DEAGLE_ID, GunType.P320_ID -> true;
            default -> false;
        };
        return lightPart == lightGun ? part.level : 0;
    }

    static boolean supports(String gunId) {
        return switch (gunId) {
            case ExtendedMagazine.GUN_ID, GunType.AK12_ID, GunType.AK74M_ID, GunType.AK47_ID, GunType.G36K_ID,
                    GunType.FN_FAL_ID, GunType.HK_G3_ID, GunType.MCX_SPEAR_LT_ID, GunType.URGI_ID,
                    GunType.QBZ_191_ID, GunType.RPK_ID, GunType.SCAR_H_ID, GunType.SCAR_L_ID,
                    GunType.MP5A5_ID, GunType.MP7A1_ID, GunType.TYPE_81_ID, GunType.M16A4_ID,
                    GunType.UMP45_ID, GunType.VECTOR45_ID, GunType.CZ75_ID, GunType.QR_24_ID,
                    GunType.HCAR_ID, GunType.SPR15HB_ID, GunType.MK18_ID, GunType.AI_AWP_ID, GunType.M700_ID,
                    GunType.GOLDEN_DEAGLE_ID, GunType.P320_ID, GunType.HM50B_ID, GunType.M95_ID -> true;
            default -> false;
        };
    }

    static boolean sharedExtendedReload(String gunId) {
        return switch (gunId) {
            case GunType.AK47_ID, GunType.AK74M_ID, GunType.FN_FAL_ID, GunType.HK_G3_ID, GunType.URGI_ID,
                    GunType.RPK_ID, GunType.MP5A5_ID, GunType.MK18_ID, GunType.GOLDEN_DEAGLE_ID -> true;
            default -> false;
        };
    }

    static String reloadClip(String gunId, String baseClip, int tier) {
        if (tier == 0 || sniperGun(gunId) || baseMagazineOnly(gunId)
                || GunType.TYPE_81_ID.equals(gunId) || GunType.M16A4_ID.equals(gunId)
                || GunType.UMP45_ID.equals(gunId) || GunType.CZ75_ID.equals(gunId) || GunType.QR_24_ID.equals(gunId)
                || GunType.P320_ID.equals(gunId) || (GunType.MP7A1_ID.equals(gunId) && tier < 3)) {
            return baseClip;
        }
        if (GunType.VECTOR45_ID.equals(gunId) && tier >= 2) {
            return baseClip + "_xmag_23";
        }
        return baseClip + (sharedExtendedReload(gunId) ? "_xmag" : "_xmag_" + tier);
    }

    private static boolean sniperGun(String gunId) {
        return GunType.AI_AWP_ID.equals(gunId) || GunType.M700_ID.equals(gunId);
    }

    private static boolean baseMagazineOnly(String gunId) {
        return GunType.HM50B_ID.equals(gunId) || GunType.M95_ID.equals(gunId);
    }

    static String localReloadClip(String gunId, String baseClip, int tier, long started) {
        if (!GunType.MP7A1_ID.equals(gunId) || tier == 3) {
            return reloadClip(gunId, baseClip, tier);
        }
        // Use the reload's start time to keep the pack's random choice stable across frames.
        int roll = Math.floorMod(Long.hashCode(started), 100);
        if (roll < 33) {
            return baseClip;
        }
        if (roll < 66) {
            return baseClip + "_2";
        }
        return roll == 99 && baseClip.equals("reload_empty") ? "reload_empty_easter" : baseClip + "_3";
    }
}
