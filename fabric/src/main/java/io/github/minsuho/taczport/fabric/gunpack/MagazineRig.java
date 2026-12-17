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
        return new MagazineRig(tiers, available, GunPackModel.findBone(bones, "magazine"),
                GunPackModel.findBone(bones, "additional_magazine"), rounds);
    }

    int displayedTier(int requested) {
        return (available & (1 << requested)) != 0 ? requested : 0;
    }

    static int equippedTier(ItemStack stack) {
        var custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) {
            return 0;
        }
        var data = custom.copyTag();
        var part = ExtendedMagazine.Part.fromId(data.getStringOr("taczport_extended_magazine_id",
                data.getCompoundOrEmpty("PublicBukkitValues").getStringOr("taczport:extended_magazine_id", "")));
        return part == null ? 0 : part.level;
    }

    static boolean supports(String gunId) {
        return switch (gunId) {
            case ExtendedMagazine.GUN_ID, GunType.AK12_ID, GunType.AK74M_ID, GunType.AK47_ID, GunType.G36K_ID,
                    GunType.FN_FAL_ID, GunType.HK_G3_ID, GunType.MCX_SPEAR_LT_ID, GunType.URGI_ID,
                    GunType.QBZ_191_ID, GunType.RPK_ID, GunType.SCAR_H_ID, GunType.SCAR_L_ID -> true;
            default -> false;
        };
    }

    static boolean sharedExtendedReload(String gunId) {
        return switch (gunId) {
            case GunType.AK47_ID, GunType.AK74M_ID, GunType.FN_FAL_ID, GunType.HK_G3_ID, GunType.URGI_ID,
                    GunType.RPK_ID -> true;
            default -> false;
        };
    }

    static String reloadClip(String gunId, String baseClip, int tier) {
        if (tier == 0) {
            return baseClip;
        }
        return baseClip + (sharedExtendedReload(gunId) ? "_xmag" : "_xmag_" + tier);
    }
}
