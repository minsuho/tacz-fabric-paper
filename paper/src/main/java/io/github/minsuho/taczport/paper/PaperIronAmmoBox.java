package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.AmmoType;
import io.github.minsuho.taczport.gun.CreativeAmmoBox;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.IronAmmoBox;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.concurrent.CompletableFuture;

final class PaperIronAmmoBox implements Listener {
    private static final NamespacedKey CONTENTS = new NamespacedKey("taczport", "iron_ammo_box");
    private final GlockItems guns;
    private final CompletableFuture<GunPackCatalog> packs;

    PaperIronAmmoBox(GlockItems guns, CompletableFuture<GunPackCatalog> packs) {
        this.guns = guns;
        this.packs = packs;
    }

    static ItemStack legacyItem() {
        ItemStack item = new ItemStack(Material.CHEST);
        var meta = item.getItemMeta();
        meta.displayName(Component.translatable(IronAmmoBox.NAME, IronAmmoBox.FALLBACK));
        item.setItemMeta(meta);
        return item;
    }

    static ItemStack emptyItem() {
        return write(legacyItem(), IronAmmoBox.EMPTY);
    }

    private static boolean isBox(ItemStack item) {
        return item != null && item.getType() == Material.CHEST && item.getItemMeta().displayName() instanceof TranslatableComponent name
                && name.key().equals(IronAmmoBox.NAME) && PaperCreativeAmmoBox.read(item) == null;
    }

    static IronAmmoBox read(ItemStack item, AmmoType packAmmo) {
        if (!isBox(item) || item.getAmount() != 1) {
            return null;
        }
        var data = item.getPersistentDataContainer();
        if (!data.has(CONTENTS)) {
            return IronAmmoBox.EMPTY;
        }
        return data.has(CONTENTS, PersistentDataType.STRING)
                ? IronAmmoBox.decode(data.get(CONTENTS, PersistentDataType.STRING), packAmmo) : null;
    }

    static ItemStack write(ItemStack box, IronAmmoBox contents) {
        ItemStack updated = box.clone();
        var meta = updated.getItemMeta();
        var data = meta.getPersistentDataContainer();
        if (contents.count() == 0) {
            data.remove(CONTENTS);
        } else {
            data.set(CONTENTS, PersistentDataType.STRING, contents.encode());
        }
        meta.setMaxStackSize(1);
        meta.lore(List.of(Component.text(contents.summary()), Component.text(IronAmmoBox.DEPOSIT_HINT),
                Component.text(IronAmmoBox.WITHDRAW_HINT)));
        updated.setItemMeta(meta);
        return updated;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (PaperCreativeAmmoBox.read(event.getItemInHand()) != null || isBox(event.getItemInHand())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (event.getClick() != ClickType.RIGHT || !(event.getWhoClicked() instanceof Player player)
                || !(event.getClickedInventory() instanceof PlayerInventory) || event.getSlot() >= 36) {
            return;
        }
        ItemStack box = event.getCursor();
        String creative = PaperCreativeAmmoBox.read(box);
        if (creative != null) {
            if (CreativeAmmoBox.EMPTY.equals(creative)) {
                var type = PaperCreativeAmmoBox.sample(event.getCurrentItem(), packs.getNow(null), guns);
                if (type != null) {
                    event.setCancelled(true);
                    event.getView().setCursor(PaperCreativeAmmoBox.write(box, CreativeAmmoBox.bind(type)));
                    player.playSound(player.getLocation(), Sound.ITEM_BUNDLE_INSERT, 0.8f, 1f);
                }
            }
            return;
        }
        if (!isBox(box) || box.getAmount() != 1 || event.getSlot() < 0) {
            return;
        }
        AmmoType packAmmo = IronAmmoBox.packAmmo(packs.getNow(null));
        IronAmmoBox contents = read(box, packAmmo);
        ItemStack target = event.getCurrentItem();
        if (contents == null) {
            event.setCancelled(true);
            return;
        }
        if (target == null || target.isEmpty()) {
            if (contents.count() == 0) {
                return;
            }
            event.setCancelled(true);
            int count = contents.withdrawalSize();
            event.setCurrentItem(guns.ammo(contents.type(), count));
            event.getView().setCursor(write(box, contents.withdraw(count)));
            player.playSound(player.getLocation(), Sound.ITEM_BUNDLE_REMOVE_ONE, 0.8f, 1f);
            return;
        }
        event.setCancelled(true);
        AmmoType type = packAmmo != null && guns.matchesAmmo(target, packAmmo) ? packAmmo : guns.ammoType(target);
        int count = contents.depositSize(type, target.getAmount());
        if (count > 0) {
            event.setCurrentItem(count == target.getAmount() ? null : target.asQuantity(target.getAmount() - count));
            event.getView().setCursor(write(box, new IronAmmoBox(type, contents.count() + count)));
            player.playSound(player.getLocation(), Sound.ITEM_BUNDLE_INSERT, 0.8f, 1f);
        }
    }
}
