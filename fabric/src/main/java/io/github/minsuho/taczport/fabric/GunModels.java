package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.GunType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;

public final class GunModels {
    private static final EnumMap<GunType, Identifier> IDS = new EnumMap<>(GunType.class);

    static {
        for (GunType gunType : GunType.values()) {
            IDS.put(gunType, Identifier.parse(gunType.modelId));
        }
    }

    private GunModels() {
    }

    public static Identifier id(GunType gunType) {
        return IDS.get(gunType);
    }

    public static boolean matches(ItemStack item, GunType gunType) {
        return gunType != null && id(gunType).equals(item.get(DataComponents.ITEM_MODEL));
    }
}
