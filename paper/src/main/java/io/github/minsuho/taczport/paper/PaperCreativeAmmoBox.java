package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.AmmoType;
import io.github.minsuho.taczport.gun.CreativeAmmoBox;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

final class PaperCreativeAmmoBox {
    private static final NamespacedKey KEY = new NamespacedKey("taczport", CreativeAmmoBox.KEY);

    private PaperCreativeAmmoBox() {
    }

    static String read(ItemStack item) {
        if (item == null || item.getType() != Material.CHEST || item.getAmount() != 1 || item.getMaxStackSize() != 1) {
            return null;
        }
        var data = item.getPersistentDataContainer();
        return data.has(KEY, PersistentDataType.STRING) ? data.get(KEY, PersistentDataType.STRING) : null;
    }

    static ItemStack create(String value) {
        var item = new ItemStack(Material.CHEST);
        var meta = item.getItemMeta();
        boolean universal = CreativeAmmoBox.UNIVERSAL.equals(value);
        meta.displayName(Component.translatable(universal ? CreativeAmmoBox.UNIVERSAL_NAME : CreativeAmmoBox.BOUND_NAME,
                universal ? "Universal Creative Ammo Box" : "Creative Ammo Box").color(NamedTextColor.DARK_PURPLE));
        meta.setMaxStackSize(1);
        meta.setEnchantmentGlintOverride(true);
        item.setItemMeta(meta);
        return write(item, value);
    }

    static ItemStack write(ItemStack item, String value) {
        var updated = item.clone();
        var meta = updated.getItemMeta();
        meta.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, value);
        meta.lore(List.of(CreativeAmmoBox.EMPTY.equals(value)
                ? Component.translatable("item.taczport.creative_ammo_box.bind", "Right-click loose ammo with this box to bind it.")
                : Component.text((CreativeAmmoBox.UNIVERSAL.equals(value) ? "∞" : value.substring(CreativeAmmoBox.EMPTY.length()) + " · ∞"))));
        updated.setItemMeta(meta);
        return updated;
    }

    static AmmoType sample(ItemStack target, GunPackCatalog catalog, GlockItems guns) {
        AmmoType type = guns.ammoType(target);
        if (type == null && target != null && target.getType() == Material.IRON_NUGGET && catalog != null) {
            var id = guns.packAmmoId(target);
            type = id == null ? null : catalog.externalAmmo(id);
        }
        return type != null && guns.matchesAmmo(target, type) ? type : null;
    }
}
