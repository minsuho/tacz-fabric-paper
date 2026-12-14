package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.Pistol;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class PistolModels {
    private static final Identifier GLOCK = Identifier.parse(Pistol.GLOCK_17.modelId);
    private static final Identifier DEAGLE = Identifier.parse(Pistol.DEAGLE.modelId);

    private PistolModels() {
    }

    public static Identifier id(Pistol pistol) {
        return switch (pistol) {
            case GLOCK_17 -> GLOCK;
            case DEAGLE -> DEAGLE;
        };
    }

    public static boolean matches(ItemStack item, Pistol pistol) {
        return pistol != null && id(pistol).equals(item.get(DataComponents.ITEM_MODEL));
    }
}
