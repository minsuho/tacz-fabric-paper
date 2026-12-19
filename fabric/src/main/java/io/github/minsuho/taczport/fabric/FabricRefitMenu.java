package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RifleStock;
import io.github.minsuho.taczport.gun.RefitSession;
import io.github.minsuho.taczport.gun.RefitPartSlot;
import io.github.minsuho.taczport.protocol.RefitClick;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;

public final class FabricRefitMenu extends AbstractContainerMenu {
    private RefitSession session;
    private final GunPackCatalog catalog;
    private final int refitSlots;

    private FabricRefitMenu(int id, Inventory inventory, ServerPlayer player, GlockState gun,
                            GunPackCatalog catalog, boolean laserLayout) {
        super(laserLayout ? MenuType.GENERIC_9x1 : MenuType.HOPPER, id);
        this.catalog = catalog;
        refitSlots = laserLayout ? RefitSession.LASER_LAYOUT_SLOTS : RefitSession.LEGACY_SLOTS;
        session = session(player, gun);
        var refit = new SimpleContainer(refitSlots);
        for (int i = 0; i < refitSlots; i++) {
            addSlot(new Slot(refit, i, (laserLayout ? 8 : 44) + 18 * i, laserLayout ? 18 : 20, Slot.Section.CONTAINER))
                    .set(tile(Items.STAINED_GLASS_PANE.gray(), Component.empty()));
        }
        addStandardInventorySlots(inventory, 8, laserLayout ? 49 : 51);
        updateSlots(player, gun);
    }

    static boolean open(ServerPlayer player) {
        var loaded = FabricWorkbench.catalog(player.level().getServer());
        var catalog = loaded == null ? GunPackCatalog.empty() : loaded;
        GlockState gun = held(player, catalog);
        if (!RefitSession.supports(gun, catalog)) {
            player.sendSystemMessage(Component.literal("주 손에 개조를 지원하는 장비가 있어야 합니다."), true);
            return false;
        }
        boolean laserLayout = catalog.hasLaserSlot(gun.gunType())
                && ServerPlayNetworking.canSend(player, PortPayloads.RefitLaserLayoutPayload.TYPE);
        return player.openMenu(new SimpleMenuProvider((id, inventory, owner) ->
                new FabricRefitMenu(id, inventory, player, gun, catalog, laserLayout), Component.literal(gun.gunType().displayName + " · 개조"))).isPresent();
    }

    private static RefitSession session(ServerPlayer player, GlockState gun) {
        var held = player.getMainHandItem();
        return new RefitSession(player.getInventory().getSelectedSlot(), gun,
                GlockSingleplayerItems.stockState(held, gun.gunType()), GlockSingleplayerItems.packScope(held), GlockSingleplayerItems.packPart(held, RefitPartSlot.GRIP),
                GlockSingleplayerItems.packPart(held, RefitPartSlot.MUZZLE), GlockSingleplayerItems.packPart(held, RefitPartSlot.LASER),
                GlockSingleplayerItems.ammoModifierId(held));
    }

    private void updateSlots(ServerPlayer player, GlockState gun) {
        var held = player.getMainHandItem();
        var state = GlockSingleplayerItems.stockState(held, gun.gunType());
        boolean m4a1 = gun.gunType() == GunType.M4A1;
        var stock = catalog.hasStockSlot(gun.gunType()) && state != null && state.itemName != null
                ? GlockSingleplayerItems.installedStock(player, held, gun.gunType(), state) : ItemStack.EMPTY;
        if (!stock.isEmpty()) {
            addHint(stock, "클릭하여 개머리판 해제");
        } else if (catalog.hasStockSlot(gun.gunType()) && state == RifleStock.OEM) {
            stock = tile(Items.STAINED_GLASS_PANE.gray(), Component.literal("가상 OEM 개머리판"));
            addHint(stock, m4a1 ? "클릭하여 비우기" : RefitSession.stockHint());
        } else {
            stock = tile(Items.STAINED_GLASS_PANE.lightGray(), Component.literal(
                    !catalog.hasStockSlot(gun.gunType()) ? "지원하는 개머리판 없음" : state == RifleStock.EMPTY ? "개머리판 슬롯" : RifleStock.INVALID));
            if (state == RifleStock.EMPTY) {
                addHint(stock, m4a1 ? "클릭하여 가상 OEM 장착 · 인벤토리의 개머리판도 장착 가능"
                        : RefitSession.stockHint());
            }
        }
        getSlot(RefitSession.STOCK_SLOT).set(stock);
        for (RefitPartSlot partSlot : RefitPartSlot.values()) {
            if (partSlot.menuSlot >= refitSlots || !partSlot.available(catalog, gun.gunType())) {
                continue;
            }
            String partId = GlockSingleplayerItems.packPart(held, partSlot);
            var part = GlockSingleplayerItems.installedPart(player, held, partSlot, partId);
            if (part.isEmpty()) {
                part = tile(Items.STAINED_GLASS_PANE.lightGray(), Component.literal(partId == null ? partSlot.hint : partSlot.invalid));
            } else {
                addHint(part, partSlot.removeHint);
            }
            getSlot(partSlot.menuSlot).set(part);
        }
        boolean packGun = gun.gunType().external();
        String scope = GlockSingleplayerItems.packScope(held);
        boolean packOptic = packGun || scope != null || GunPackCatalog.builtInPistolSightHost(gun.gunType());
        ItemStack optic = packOptic ? GlockSingleplayerItems.installedPackScope(player, held, gun.gunType(), catalog)
                : gun.optic() ? GlockSingleplayerItems.installedOptic(player, held) : ItemStack.EMPTY;
        if (!optic.isEmpty()) {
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
            optic = tile(Items.STAINED_GLASS_PANE.lightGray(), Component.literal(label));
        }
        optic.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(RefitClick.MARKER + session.token()), List.of()));
        getSlot(RefitSession.OPTIC_SLOT).set(optic);
        if (catalog.hasMagazineRefitSlot(gun.gunType())) {
            String modifier = GlockSingleplayerItems.ammoModifierId(held);
            var part = modifier == null ? GlockSingleplayerItems.installedMagazine(player, held, gun.extendedMagazine())
                    : GlockSingleplayerItems.installedAmmoModifier(player, held, modifier);
            if (part.isEmpty()) {
                part = tile(Items.STAINED_GLASS_PANE.lightGray(),
                        Component.literal(gun.extendedMagazine() == null && modifier == null
                                ? "인벤토리에서 확장 탄창 또는 탄약 개조 부품을 클릭하세요" : RefitSession.MAGAZINE_INVALID));
            } else {
                addHint(part, "클릭하여 탄창 슬롯 부품 해제");
            }
            addHint(part, "현재 탄창 한도 " + gun.capacity());
            getSlot(RefitSession.MAGAZINE_SLOT).set(part);
        }
    }

    private static void addHint(ItemStack item, String hint) {
        var lore = item.get(DataComponents.LORE);
        var lines = lore == null ? new ArrayList<Component>() : new ArrayList<>(lore.lines());
        lines.add(Component.literal(hint));
        item.set(DataComponents.LORE, new ItemLore(lines));
    }

    @Override
    public boolean stillValid(Player player) {
        return session.sameGun(player.getInventory().getSelectedSlot(), held(player, catalog));
    }

    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {
        // The ghost slot and the player inventory are read-only in this menu.
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    static void receive(ServerPlayer player, RefitClick request) {
        if (request != null && player.containerMenu instanceof FabricRefitMenu menu) {
            menu.exchange(player, request);
        }
    }

    private void exchange(ServerPlayer player, RefitClick request) {
        int slot = request.slot();
        if (!request.token().equals(session.token()) || !getCarried().isEmpty() || slot < 0 || slot >= slots.size()) {
            return;
        }
        Inventory inventory = player.getInventory();
        GlockState gun = held(player, catalog);
        if (!RefitSession.supports(gun, catalog)) {
            return;
        }
        var held = player.getMainHandItem();
        var stock = GlockSingleplayerItems.stockState(held, gun.gunType());
        String scope = GlockSingleplayerItems.packScope(held);
        String grip = GlockSingleplayerItems.packPart(held, RefitPartSlot.GRIP);
        String muzzle = GlockSingleplayerItems.packPart(held, RefitPartSlot.MUZZLE);
        String laser = GlockSingleplayerItems.packPart(held, RefitPartSlot.LASER);
        String currentModifier = GlockSingleplayerItems.ammoModifierId(held);
        if (!session.accepts(inventory.getSelectedSlot(), gun, stock, scope, grip, muzzle, laser, currentModifier)) {
            return;
        }
        var selected = getSlot(slot);
        boolean detachMagazine = slot == RefitSession.MAGAZINE_SLOT;
        var sourceItem = selected.container == inventory ? selected.getItem() : ItemStack.EMPTY;
        var offered = GlockSingleplayerItems.magazinePart(sourceItem);
        var modifier = GlockSingleplayerItems.ammoModifierPart(sourceItem);
        if (detachMagazine || offered != null || modifier != null) {
            var profile = catalog.extendedMagazine(gun.gunType(), offered);
            if (detachMagazine ? !catalog.hasMagazineRefitSlot(gun.gunType()) || (gun.extendedMagazine() == null && currentModifier == null)
                    : profile == null && !catalog.allowsAmmoModifier(gun.gunType(), modifier)) {
                return;
            }
            String error = GlockSingleplayer.magazineExchangeBlocked(player, gun.id()) ? RefitSession.MAGAZINE_RELOADING
                    : GlockSingleplayerItems.exchangeMagazine(player, gun, profile, modifier,
                            detachMagazine ? -1 : selected.getContainerSlot());
            if (error != null) {
                player.sendSystemMessage(Component.literal(error), true);
                return;
            }
            completeExchange(player);
            return;
        }
        var partSlot = slot < refitSlots ? RefitPartSlot.fromMenuSlot(slot) : null;
        if (partSlot != null) {
            if (!partSlot.available(catalog, gun.gunType())) {
                return;
            }
            String error = GlockSingleplayerItems.removePhysicalPart(player, partSlot,
                    GlockSingleplayerItems.packPart(held, partSlot));
            if (error != null) {
                player.sendSystemMessage(Component.literal(error), true);
                return;
            }
            completeExchange(player);
            return;
        }
        if (slot == RefitSession.STOCK_SLOT && !catalog.hasStockSlot(gun.gunType())) {
            return;
        }
        if (slot == RefitSession.STOCK_SLOT || ((gun.optic() || scope != null) && slot == RefitSession.OPTIC_SLOT)) {
            String error;
            if (slot == RefitSession.STOCK_SLOT) {
                error = GlockSingleplayerItems.changeStock(player, gun.gunType(), stock);
            } else {
                error = scope != null
                        ? GlockSingleplayerItems.removePackScope(player, gun.gunType(), catalog)
                        : GlockSingleplayerItems.removeOptic(player, gun);
            }
            if (error != null) {
                player.sendSystemMessage(Component.literal(error), true);
                return;
            }
        } else {
            var source = getSlot(slot);
            if (source.container != inventory) {
                return;
            }
            int sourceSlot = source.getContainerSlot();
            boolean exchanged = catalog.hasScopeSlot(gun.gunType())
                    && GlockSingleplayerItems.installPackScope(player, gun.gunType(), catalog, sourceSlot);
            exchanged = exchanged || (gun.gunType() == GunType.M4A1 && GlockSingleplayerItems.installOptic(player, gun, sourceSlot));
            exchanged = exchanged || (catalog.hasStockSlot(gun.gunType())
                    && GlockSingleplayerItems.installStock(player, gun.gunType(), stock, catalog, sourceSlot));
            exchanged = exchanged || GlockSingleplayerItems.installPhysicalPart(player, gun.gunType(), catalog, sourceSlot,
                    refitSlots == RefitSession.LASER_LAYOUT_SLOTS);
            if (!exchanged) {
                return;
            }
        }
        completeExchange(player);
    }

    private void completeExchange(ServerPlayer player) {
        session.used();
        GlockState state = held(player, catalog);
        session = session(player, state);
        updateSlots(player, state);
        broadcastChanges();
    }

    public static void heldSlotChanged(ServerPlayer player) {
        if (player.containerMenu instanceof FabricRefitMenu menu && !menu.stillValid(player)) {
            menu.session.invalidate();
            player.closeContainer();
        }
    }

    private static GlockState held(Player player, GunPackCatalog catalog) {
        return player.isSpectator() || !player.isAlive() ? null : GlockSingleplayerItems.read(player.getMainHandItem(), catalog);
    }

    private static ItemStack tile(Item material, Component text) {
        var item = new ItemStack(material);
        item.set(DataComponents.CUSTOM_NAME, text);
        return item;
    }
}
