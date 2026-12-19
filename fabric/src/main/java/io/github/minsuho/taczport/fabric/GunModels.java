package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RifleStock;
import io.github.minsuho.taczport.gun.Foregrip;
import io.github.minsuho.taczport.gun.LaserAttachment;
import io.github.minsuho.taczport.gun.MuzzleAttachment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

import java.util.HashMap;

public final class GunModels {
    private static final HashMap<GunType, Identifier> IDS = new HashMap<>();

    static {
        for (GunType gunType : GunType.values()) {
            IDS.put(gunType, Identifier.parse(gunType.itemModelId()));
        }
    }

    private static final Identifier PACK_FALLBACK = Identifier.parse("minecraft:crossbow");

    private GunModels() {
    }

    public static Identifier id(GunType gunType) {
        return gunType.external() ? PACK_FALLBACK : IDS.get(gunType);
    }

    public static boolean matches(ItemStack item, GunType gunType) {
        return gunType != null && id(gunType).equals(item.get(DataComponents.ITEM_MODEL))
                && (!gunType.usesModelMarker() || item.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY)
                        .strings().contains(gunType.modelId));
    }

    public static boolean matchesPack(ItemStack item, String id) {
        return PACK_FALLBACK.equals(item.get(DataComponents.ITEM_MODEL))
                && item.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY)
                        .strings().contains(GunType.PACK_MODEL_PREFIX + id);
    }

    public static boolean hasM4A1Optic(ItemStack item) {
        return hasAttachment(item, GunType.M4A1, GunType.M4A1_OPTIC_ID);
    }

    public static String m4a1PackSight(ItemStack item) {
        if (!matches(item, GunType.M4A1)) {
            return null;
        }
        for (String id : item.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY).strings()) {
            if (GunPackCatalog.isPackRedDot(id)) {
                return id;
            }
        }
        return null;
    }

    public static Foregrip grip(ItemStack item, String gunId) {
        if (gunId == null || !Foregrip.HOSTS.contains(gunId)) {
            return null;
        }
        boolean ownedModel = GunType.M4A1_ID.equals(gunId) ? matches(item, GunType.M4A1)
                : GunType.HK416D_ID.equals(gunId) ? matches(item, GunType.HK416D) : matchesPack(item, gunId);
        var model = item.get(DataComponents.CUSTOM_MODEL_DATA);
        if (!ownedModel || model == null) {
            return null;
        }
        for (String id : model.strings()) {
            Foregrip grip = Foregrip.fromId(id);
            if (grip != null && grip.supportsHost(gunId)) {
                return grip;
            }
        }
        return null;
    }

    public static LaserAttachment laser(ItemStack item, String gunId) {
        if (!LaserAttachment.hasSupportedHost(gunId)) {
            return null;
        }
        boolean ownedModel = switch (gunId) {
            case GunType.GLOCK_17_ID -> matches(item, GunType.GLOCK_17);
            case GunType.DEAGLE_ID -> matches(item, GunType.DEAGLE);
            case GunType.M4A1_ID -> matches(item, GunType.M4A1);
            case GunType.HK416D_ID -> matches(item, GunType.HK416D);
            default -> matchesPack(item, gunId);
        };
        var model = item.get(DataComponents.CUSTOM_MODEL_DATA);
        if (ownedModel && model != null) {
            for (String id : model.strings()) {
                var laser = LaserAttachment.fromId(id);
                if (laser != null && laser.supportsHost(gunId)) {
                    return laser;
                }
            }
        }
        return null;
    }

    public static MuzzleAttachment muzzle(ItemStack item, String gunId) {
        if (!MuzzleAttachment.hasSupportedHost(gunId)) {
            return null;
        }
        boolean ownModel = switch (gunId) {
            case GunType.GLOCK_17_ID -> matches(item, GunType.GLOCK_17);
            case GunType.B93R_ID -> matches(item, GunType.B93R);
            case GunType.DEAGLE_ID -> matches(item, GunType.DEAGLE);
            case GunType.M4A1_ID -> matches(item, GunType.M4A1);
            case GunType.HK416D_ID -> matches(item, GunType.HK416D);
            default -> matchesPack(item, gunId);
        };
        if (!ownModel) {
            return null;
        }
        var model = item.get(DataComponents.CUSTOM_MODEL_DATA);
        if (model != null) {
            for (String id : model.strings()) {
                var muzzle = MuzzleAttachment.fromId(id);
                if (muzzle != null && muzzle.supportsHost(gunId)) {
                    return muzzle;
                }
            }
        }
        return null;
    }

    public static RifleStock stock(ItemStack item, String gunId) {
        boolean m4a1 = GunType.M4A1.packId.equals(gunId);
        boolean matchesHost = m4a1 ? matches(item, GunType.M4A1)
                : GunType.HK416D.packId.equals(gunId) ? matches(item, GunType.HK416D)
                : (GunType.MK18_ID.equals(gunId) || RifleStock.usesPlainSlot(gunId)) && matchesPack(item, gunId);
        if (!matchesHost) {
            return null;
        }
        for (String id : item.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY).strings()) {
            var stock = RifleStock.fromId(id);
            if (stock != null && stock.supportsHost(gunId) && (m4a1 || stock.physical())) {
                return stock;
            }
        }
        return null;
    }

    private static boolean hasAttachment(ItemStack item, GunType gunType, String id) {
        return matches(item, gunType)
                && item.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY).strings().contains(id);
    }
}
