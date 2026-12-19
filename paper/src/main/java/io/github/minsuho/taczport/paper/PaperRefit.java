package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.AmmoModifier;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RifleStock;
import io.github.minsuho.taczport.gun.RefitSession;
import io.github.minsuho.taczport.gun.RefitPartSlot;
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
import java.util.concurrent.CompletableFuture;

final class PaperRefit implements Listener {
    private final PortPlugin plugin;
    private final GlockItems items;
    private final CompletableFuture<GunPackCatalog> packs;
    private final GlockService glock;

    PaperRefit(PortPlugin plugin, GlockItems items, CompletableFuture<GunPackCatalog> packs, GlockService glock) {
        this.plugin = plugin;
        this.items = items;
        this.packs = packs;
        this.glock = glock;
    }

    void open(Player player) {
        var catalog = packs.getNow(GunPackCatalog.empty());
        GlockState gun = held(player, catalog);
        if (!RefitSession.supports(gun, catalog)) {
            player.sendMessage("주 손에 개조를 지원하는 장비가 있어야 합니다.");
            return;
        }
        boolean laserLayout = catalog.hasLaserSlot(gun.gunType())
                && player.getListeningPluginChannels().contains(RefitClick.LASER_LAYOUT_CHANNEL);
        var holder = new Menu(session(player, gun), gun.gunType(), laserLayout);
        for (int i = 0; i < holder.inventory.getSize(); i++) {
            holder.inventory.setItem(i, tile(Material.GRAY_STAINED_GLASS_PANE, Component.empty()));
        }
        updateSlots(holder, player, gun, catalog);
        player.openInventory(holder.inventory);
    }

    private RefitSession session(Player player, GlockState gun) {
        var inventory = player.getInventory();
        var held = inventory.getItemInMainHand();
        return new RefitSession(inventory.getHeldItemSlot(), gun, items.stockState(held, gun.gunType()), items.packScope(held), items.packPart(held, RefitPartSlot.GRIP),
                items.packPart(held, RefitPartSlot.MUZZLE), items.packPart(held, RefitPartSlot.LASER), items.ammoModifierId(held));
    }

    private void updateSlots(Menu holder, Player player, GlockState gun, GunPackCatalog catalog) {
        var held = player.getInventory().getItemInMainHand();
        var state = items.stockState(held, gun.gunType());
        boolean m4a1 = gun.gunType() == GunType.M4A1;
        ItemStack stock = catalog.hasStockSlot(gun.gunType()) && state != null && state.itemName != null
                ? items.installedStock(held, gun.gunType(), state) : null;
        if (stock != null) {
            addHint(stock, "클릭하여 개머리판 해제");
        } else if (catalog.hasStockSlot(gun.gunType()) && state == RifleStock.OEM) {
            stock = tile(Material.GRAY_STAINED_GLASS_PANE, Component.text("가상 OEM 개머리판"));
            addHint(stock, m4a1 ? "클릭하여 비우기" : RefitSession.stockHint());
        } else {
            stock = tile(Material.LIGHT_GRAY_STAINED_GLASS_PANE, Component.text(
                    !catalog.hasStockSlot(gun.gunType()) ? "지원하는 개머리판 없음" : state == RifleStock.EMPTY ? "개머리판 슬롯" : RifleStock.INVALID));
            if (state == RifleStock.EMPTY) {
                addHint(stock, m4a1 ? "클릭하여 가상 OEM 장착 · 인벤토리의 개머리판도 장착 가능"
                        : RefitSession.stockHint());
            }
        }
        holder.inventory.setItem(RefitSession.STOCK_SLOT, stock);
        for (RefitPartSlot partSlot : RefitPartSlot.values()) {
            if (partSlot.menuSlot >= holder.inventory.getSize() || !partSlot.available(catalog, gun.gunType())) {
                continue;
            }
            String partId = items.packPart(held, partSlot);
            var part = items.installedPart(held, partSlot, partId);
            if (part == null) {
                part = tile(Material.LIGHT_GRAY_STAINED_GLASS_PANE, Component.text(partId == null ? partSlot.hint : partSlot.invalid));
            } else {
                addHint(part, partSlot.removeHint);
            }
            holder.inventory.setItem(partSlot.menuSlot, part);
        }
        boolean packGun = gun.gunType().external();
        String scope = items.packScope(held);
        boolean packOptic = packGun || scope != null || GunPackCatalog.builtInPistolSightHost(gun.gunType());
        ItemStack optic = packOptic ? items.installedPackScope(held, gun.gunType(), catalog)
                : gun.optic() ? items.installedOptic(held) : null;
        if (optic != null) {
            addHint(optic, packOptic ? "클릭하여 조준경 해제" : "클릭하여 EXP3 해제");
        } else {
            String label = RefitSession.NO_OPTIC;
            if (packOptic) {
                label = scope != null ? RefitSession.PACK_SCOPE_UNAVAILABLE
                        : catalog.hasScopeSlot(gun.gunType()) || packGun ? RefitSession.PACK_SCOPE_HINT : RefitSession.NO_OPTIC;
            } else if (m4a1) {
                label = gun.optic() ? "저장된 EXP3를 읽을 수 없습니다."
                        : catalog.hasScopeSlot(gun.gunType()) ? RefitSession.PACK_SCOPE_HINT : RefitSession.EMPTY_SLOT;
            }
            optic = tile(Material.LIGHT_GRAY_STAINED_GLASS_PANE, Component.text(label));
        }
        var meta = optic.getItemMeta();
        var model = meta.getCustomModelDataComponent();
        model.setStrings(java.util.List.of(RefitClick.MARKER + holder.session.token()));
        meta.setCustomModelDataComponent(model);
        optic.setItemMeta(meta);
        holder.inventory.setItem(RefitSession.OPTIC_SLOT, optic);
        if (catalog.hasMagazineRefitSlot(gun.gunType())) {
            String modifier = items.ammoModifierId(held);
            var part = modifier == null ? items.installedMagazine(held, gun.extendedMagazine())
                    : items.installedAmmoModifier(held, modifier);
            if (part == null) {
                part = tile(Material.LIGHT_GRAY_STAINED_GLASS_PANE,
                        Component.text(gun.extendedMagazine() == null && modifier == null
                                ? "인벤토리에서 확장 탄창 또는 탄약 개조 부품을 클릭하세요" : RefitSession.MAGAZINE_INVALID));
            } else {
                addHint(part, "클릭하여 탄창 슬롯 부품 해제");
            }
            addHint(part, "현재 탄창 한도 " + gun.capacity());
            holder.inventory.setItem(RefitSession.MAGAZINE_SLOT, part);
        }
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
        var catalog = packs.getNow(GunPackCatalog.empty());
        GlockState gun = held(player, catalog);
        if (!RefitSession.supports(gun, catalog)) {
            return;
        }
        var held = inventory.getItemInMainHand();
        var stock = items.stockState(held, gun.gunType());
        String scope = items.packScope(held);
        String grip = items.packPart(held, RefitPartSlot.GRIP);
        String muzzle = items.packPart(held, RefitPartSlot.MUZZLE);
        String laser = items.packPart(held, RefitPartSlot.LASER);
        String currentModifier = items.ammoModifierId(held);
        if (!menu.session.accepts(inventory.getHeldItemSlot(), gun, stock, scope, grip, muzzle, laser, currentModifier)) {
            return;
        }
        int clicked = request.slot();
        int sourceSlot = clicked < view.getTopInventory().getSize() ? -1 : view.convertSlot(clicked);
        boolean detachMagazine = clicked == RefitSession.MAGAZINE_SLOT;
        var source = sourceSlot >= 0 && sourceSlot < 36 ? inventory.getItem(sourceSlot) : null;
        var offered = items.magazinePart(source);
        var modifier = items.ammoModifierPart(source);
        if (detachMagazine || offered != null || modifier != null) {
            var profile = catalog.extendedMagazine(gun.gunType(), offered);
            if (detachMagazine ? !catalog.hasMagazineRefitSlot(gun.gunType()) || (gun.extendedMagazine() == null && currentModifier == null)
                    : profile == null && !catalog.allowsAmmoModifier(gun.gunType(), modifier)) {
                return;
            }
            String error = glock.magazineExchangeBlocked(player, gun.id()) ? RefitSession.MAGAZINE_RELOADING
                    : items.exchangeMagazine(player, gun, profile, modifier, detachMagazine ? -1 : sourceSlot);
            if (error != null) {
                player.sendActionBar(Component.text(error));
                return;
            }
            completeExchange(player, menu, catalog);
            return;
        }
        var partSlot = clicked < menu.inventory.getSize() ? RefitPartSlot.fromMenuSlot(clicked) : null;
        if (partSlot != null) {
            if (!partSlot.available(catalog, gun.gunType())) {
                return;
            }
            String error = items.removePhysicalPart(inventory, partSlot,
                    items.packPart(held, partSlot));
            if (error != null) {
                player.sendActionBar(Component.text(error));
                return;
            }
            completeExchange(player, menu, catalog);
            return;
        }
        if (clicked == RefitSession.STOCK_SLOT && !catalog.hasStockSlot(gun.gunType())) {
            return;
        }
        if (clicked == RefitSession.STOCK_SLOT || ((gun.optic() || scope != null) && clicked == RefitSession.OPTIC_SLOT)) {
            String error;
            if (clicked == RefitSession.STOCK_SLOT) {
                error = items.changeStock(inventory, gun.gunType(), stock);
            } else {
                error = scope != null
                        ? items.removePackScope(inventory, gun.gunType(), catalog) : items.removeOptic(inventory, gun);
            }
            if (error != null) {
                player.sendActionBar(Component.text(error));
                return;
            }
        } else {
            int slot = view.convertSlot(clicked);
            if (clicked < view.getTopInventory().getSize() || slot < 0 || slot >= 36) {
                return;
            }
            boolean exchanged = catalog.hasScopeSlot(gun.gunType())
                    && items.installPackScope(inventory, gun.gunType(), catalog, slot);
            exchanged = exchanged || (gun.gunType() == GunType.M4A1 && items.installOptic(inventory, gun, slot));
            exchanged = exchanged || (catalog.hasStockSlot(gun.gunType())
                    && items.installStock(inventory, gun.gunType(), stock, catalog, slot));
            exchanged = exchanged || items.installPhysicalPart(inventory, gun.gunType(), catalog, slot, menu.laserLayout);
            if (!exchanged) {
                return;
            }
        }
        completeExchange(player, menu, catalog);
    }

    private void completeExchange(Player player, Menu menu, GunPackCatalog catalog) {
        menu.session.used();
        GlockState state = held(player, catalog);
        menu.session = session(player, state);
        updateSlots(menu, player, state, catalog);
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

    private GlockState held(Player player, GunPackCatalog catalog) {
        return player.isDead() || player.getGameMode() == GameMode.SPECTATOR
                ? null : items.read(player.getInventory().getItemInMainHand(), catalog);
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
        final boolean laserLayout;

        Menu(RefitSession session, GunType gunType, boolean laserLayout) {
            this.session = session;
            this.laserLayout = laserLayout;
            var title = Component.text(gunType.displayName + " · 개조");
            inventory = laserLayout ? Bukkit.createInventory(this, RefitSession.LASER_LAYOUT_SLOTS, title)
                    : Bukkit.createInventory(this, InventoryType.HOPPER, title);
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
