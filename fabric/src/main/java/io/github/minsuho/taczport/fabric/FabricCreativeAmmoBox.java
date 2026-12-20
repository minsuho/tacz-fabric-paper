package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.fabric.mixin.CustomDataAccessor;
import io.github.minsuho.taczport.gun.AmmoType;
import io.github.minsuho.taczport.gun.CreativeAmmoBox;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public final class FabricCreativeAmmoBox {
    private static final String KEY = "taczport_" + CreativeAmmoBox.KEY;

    private FabricCreativeAmmoBox() {
    }

    public static String read(ItemStack item) {
        if (!item.is(Items.CHEST) || item.getCount() != 1 || item.getMaxStackSize() != 1) {
            return null;
        }
        var data = item.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : ((CustomDataAccessor) (Object) data).taczport$tag().getString(KEY).orElse(null);
    }

    static ItemStack create(String value) {
        var item = new ItemStack(Items.CHEST);
        boolean universal = CreativeAmmoBox.UNIVERSAL.equals(value);
        item.set(DataComponents.CUSTOM_NAME, Component.translatableWithFallback(
                universal ? CreativeAmmoBox.UNIVERSAL_NAME : CreativeAmmoBox.BOUND_NAME,
                universal ? "Universal Creative Ammo Box" : "Creative Ammo Box").withStyle(ChatFormatting.DARK_PURPLE));
        item.set(DataComponents.MAX_STACK_SIZE, 1);
        item.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        write(item, value);
        return item;
    }

    static void write(ItemStack item, String value) {
        CustomData.update(DataComponents.CUSTOM_DATA, item, data -> data.putString(KEY, value));
        item.set(DataComponents.LORE, new ItemLore(List.of(CreativeAmmoBox.EMPTY.equals(value)
                ? Component.translatableWithFallback("item.taczport.creative_ammo_box.bind",
                        "Right-click loose ammo with this box to bind it.")
                : Component.literal(CreativeAmmoBox.UNIVERSAL.equals(value) ? "∞"
                        : value.substring(CreativeAmmoBox.EMPTY.length()) + " · ∞"))));
    }

    static AmmoType sample(ItemStack target, GunPackCatalog catalog) {
        AmmoType type = GlockSingleplayerItems.ammoType(target);
        if (type == null && target.is(Items.IRON_NUGGET) && catalog != null) {
            var id = GlockSingleplayerItems.packAmmoId(target);
            type = id == null ? null : catalog.externalAmmo(id);
        }
        return type != null && GlockSingleplayerItems.matchesAmmo(target, type) ? type : null;
    }
}
