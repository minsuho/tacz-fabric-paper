package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RifleStock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

import java.util.EnumMap;

public final class GunModels {
    private static final EnumMap<GunType, Identifier> IDS = new EnumMap<>(GunType.class);

    static {
        for (GunType gunType : GunType.values()) {
            IDS.put(gunType, Identifier.parse(gunType.itemModelId()));
        }
    }

    private GunModels() {
    }

    public static Identifier id(GunType gunType) {
        return IDS.get(gunType);
    }

    public static boolean matches(ItemStack item, GunType gunType) {
        return gunType != null && id(gunType).equals(item.get(DataComponents.ITEM_MODEL))
                && (!gunType.usesModelMarker() || item.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY)
                        .strings().contains(gunType.modelId));
    }

    public static boolean hasM4A1Optic(ItemStack item) {
        return hasAttachment(item, GunType.M4A1, GunType.M4A1_OPTIC_ID);
    }

    public static RifleStock m4a1Stock(ItemStack item) {
        if (!matches(item, GunType.M4A1)) {
            return null;
        }
        for (String id : item.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY).strings()) {
            var stock = RifleStock.fromId(id);
            if (stock != null && stock != RifleStock.HK_SLIM_LINE) {
                return stock;
            }
        }
        return null;
    }

    public static boolean hasHK416DStock(ItemStack item) {
        return hasAttachment(item, GunType.HK416D, GunType.HK416D_STOCK_ID);
    }

    private static boolean hasAttachment(ItemStack item, GunType gunType, String id) {
        return matches(item, gunType)
                && item.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY).strings().contains(id);
    }
}
