package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RefitSession;
import io.github.minsuho.taczport.protocol.RefitClick;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

final class PaperRefit implements Listener {
    private final PortPlugin plugin;
    private final GlockItems items;

    PaperRefit(PortPlugin plugin, GlockItems items) {
        this.plugin = plugin;
        this.items = items;
    }

    void open(Player player) {
        GlockState gun = held(player);
        if (gun == null || gun.gunType() != GunType.M4A1) {
            player.sendMessage("주 손에 M4A1이 있어야 합니다.");
            return;
        }
        var holder = new Menu(new RefitSession(player.getInventory().getHeldItemSlot(), gun));
        for (int i = 0; i < holder.inventory.getSize(); i++) {
            holder.inventory.setItem(i, tile(Material.GRAY_STAINED_GLASS_PANE, Component.empty()));
        }
        updateSlot(holder, player, gun);
        player.openInventory(holder.inventory);
    }

    private void updateSlot(Menu holder, Player player, GlockState gun) {
        ItemStack optic = gun.optic() ? items.installedOptic(player.getInventory().getItemInMainHand()) : null;
        if (optic != null) {
            var meta = optic.getItemMeta();
            var lore = meta.lore();
            var lines = lore == null ? new ArrayList<Component>() : new ArrayList<>(lore);
            lines.add(Component.text("클릭하여 EXP3 해제"));
            meta.lore(lines);
            optic.setItemMeta(meta);
        } else {
            optic = tile(Material.LIGHT_GRAY_STAINED_GLASS_PANE, Component.text(
                    gun.optic() ? "저장된 EXP3를 읽을 수 없습니다." : RefitSession.EMPTY_SLOT));
        }
        var meta = optic.getItemMeta();
        var model = meta.getCustomModelDataComponent();
        model.setStrings(java.util.List.of(RefitClick.MARKER + holder.session.token()));
        meta.setCustomModelDataComponent(model);
        optic.setItemMeta(meta);
        holder.inventory.setItem(RefitSession.OPTIC_SLOT, optic);
    }

    @EventHandler(ignoreCancelled = true)
    public void click(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Menu) {
            event.setCancelled(true);
        }
    }

    void exchange(Player player, RefitClick request) {
        var view = player.getOpenInventory();
        if (request == null || !(view.getTopInventory().getHolder() instanceof Menu menu)
                || !menu.session.token().equals(request.token()) || !view.getCursor().isEmpty()) {
            return;
        }
        var inventory = player.getInventory();
        GlockState gun = held(player);
        if (!menu.session.accepts(inventory.getHeldItemSlot(), gun)) {
            return;
        }
        if (gun.optic() && request.slot() == RefitSession.OPTIC_SLOT) {
            String error = items.removeOptic(inventory, gun);
            if (error != null) {
                player.sendActionBar(Component.text(error));
                return;
            }
        } else {
            int slot = view.convertSlot(request.slot());
            if (request.slot() < view.getTopInventory().getSize() || slot < 0 || slot >= 36
                    || !items.installOptic(inventory, gun, slot)) {
                return;
            }
        }
        menu.session.used();
        GlockState updated = gun.withOptic(!gun.optic());
        menu.session = new RefitSession(inventory.getHeldItemSlot(), updated);
        updateSlot(menu, player, updated);
    }

    @EventHandler(ignoreCancelled = true)
    public void drag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Menu) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void changeHeldSlot(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        if (player.getOpenInventory().getTopInventory().getHolder() instanceof Menu menu) {
            menu.session.invalidate();
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (player.getOpenInventory().getTopInventory().getHolder() == menu) {
                    player.closeInventory();
                }
            });
        }
    }

    private GlockState held(Player player) {
        return player.isDead() || player.getGameMode() == GameMode.SPECTATOR
                ? null : items.read(player.getInventory().getItemInMainHand());
    }

    private static ItemStack tile(Material material, Component name) {
        ItemStack item = new ItemStack(material);
        var meta = item.getItemMeta();
        meta.displayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private static final class Menu implements InventoryHolder {
        RefitSession session;
        final Inventory inventory;

        Menu(RefitSession session) {
            this.session = session;
            inventory = Bukkit.createInventory(this, InventoryType.HOPPER, Component.text(RefitSession.TITLE));
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
