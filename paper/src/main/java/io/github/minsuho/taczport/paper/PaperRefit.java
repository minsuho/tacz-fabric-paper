package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RifleStock;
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
        if (gun == null || RifleStock.supportedPart(gun.gunType()) == null) {
            player.sendMessage("주 손에 M4A1 또는 HK416D가 있어야 합니다.");
            return;
        }
        var inventory = player.getInventory();
        var holder = new Menu(new RefitSession(inventory.getHeldItemSlot(), gun, items.stockState(inventory.getItemInMainHand(), gun.gunType())), gun.gunType());
        for (int i = 0; i < holder.inventory.getSize(); i++) {
            holder.inventory.setItem(i, tile(Material.GRAY_STAINED_GLASS_PANE, Component.empty()));
        }
        updateSlots(holder, player, gun);
        player.openInventory(holder.inventory);
    }

    private void updateSlots(Menu holder, Player player, GlockState gun) {
        var held = player.getInventory().getItemInMainHand();
        var state = items.stockState(held, gun.gunType());
        boolean m4a1 = gun.gunType() == GunType.M4A1;
        ItemStack stock = state != null && state.itemName != null
                ? items.installedStock(held, gun.gunType(), state) : null;
        if (stock != null) {
            addHint(stock, "클릭하여 개머리판 해제");
        } else if (state == RifleStock.OEM) {
            stock = tile(Material.GRAY_STAINED_GLASS_PANE, Component.text("가상 OEM 개머리판"));
            addHint(stock, "클릭하여 비우기");
        } else {
            stock = tile(Material.LIGHT_GRAY_STAINED_GLASS_PANE, Component.text(
                    state == RifleStock.EMPTY ? "개머리판 슬롯" : RifleStock.INVALID));
            if (state == RifleStock.EMPTY) {
                addHint(stock, m4a1 ? "클릭하여 가상 OEM 장착 · 인벤토리의 개머리판도 장착 가능"
                        : RefitSession.HK_STOCK_HINT);
            }
        }
        holder.inventory.setItem(RefitSession.STOCK_SLOT, stock);
        ItemStack optic = gun.optic() ? items.installedOptic(player.getInventory().getItemInMainHand()) : null;
        if (optic != null) {
            addHint(optic, "클릭하여 EXP3 해제");
        } else {
            optic = tile(Material.LIGHT_GRAY_STAINED_GLASS_PANE, Component.text(
                    m4a1 ? (gun.optic() ? "저장된 EXP3를 읽을 수 없습니다." : RefitSession.EMPTY_SLOT) : RefitSession.NO_OPTIC));
        }
        var meta = optic.getItemMeta();
        var model = meta.getCustomModelDataComponent();
        model.setStrings(java.util.List.of(RefitClick.MARKER + holder.session.token()));
        meta.setCustomModelDataComponent(model);
        optic.setItemMeta(meta);
        holder.inventory.setItem(RefitSession.OPTIC_SLOT, optic);
    }

    private static void addHint(ItemStack item, String hint) {
        var meta = item.getItemMeta();
        var lore = meta.lore();
        var lines = lore == null ? new ArrayList<Component>() : new ArrayList<>(lore);
        lines.add(Component.text(hint));
        meta.lore(lines);
        item.setItemMeta(meta);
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
        if (gun == null) {
            return;
        }
        var stock = items.stockState(inventory.getItemInMainHand(), gun.gunType());
        if (!menu.session.accepts(inventory.getHeldItemSlot(), gun, stock)) {
            return;
        }
        if (request.slot() == RefitSession.STOCK_SLOT || (gun.optic() && request.slot() == RefitSession.OPTIC_SLOT)) {
            String error = request.slot() == RefitSession.STOCK_SLOT ? items.changeStock(inventory, gun.gunType(), stock)
                    : items.removeOptic(inventory, gun);
            if (error != null) {
                player.sendActionBar(Component.text(error));
                return;
            }
        } else {
            int slot = view.convertSlot(request.slot());
            if (request.slot() < view.getTopInventory().getSize() || slot < 0 || slot >= 36
                    || (!(gun.gunType() == GunType.M4A1 && items.installOptic(inventory, gun, slot)) && !items.installStock(inventory, gun.gunType(), stock, slot))) {
                return;
            }
        }
        menu.session.used();
        ItemStack updated = inventory.getItemInMainHand();
        GlockState state = items.read(updated);
        menu.session = new RefitSession(inventory.getHeldItemSlot(), state, items.stockState(updated, state.gunType()));
        updateSlots(menu, player, state);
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

        Menu(RefitSession session, GunType gunType) {
            this.session = session;
            inventory = Bukkit.createInventory(this, InventoryType.HOPPER, Component.text(gunType.displayName + " · 개조"));
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
