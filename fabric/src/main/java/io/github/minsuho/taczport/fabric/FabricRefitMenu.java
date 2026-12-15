package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RifleStock;
import io.github.minsuho.taczport.gun.RefitSession;
import io.github.minsuho.taczport.protocol.RefitClick;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;

public final class FabricRefitMenu extends HopperMenu {
    private RefitSession session;

    private FabricRefitMenu(int id, Inventory inventory, ServerPlayer player, GlockState gun) {
        super(id, inventory, new SimpleContainer(5));
        session = new RefitSession(inventory.getSelectedSlot(), gun, GlockSingleplayerItems.stockState(player.getMainHandItem(), gun.gunType()));
        for (int i = 0; i < 5; i++) {
            getSlot(i).set(tile(Items.STAINED_GLASS_PANE.gray(), Component.empty()));
        }
        updateSlots(player, gun);
    }

    static boolean open(ServerPlayer player) {
        GlockState gun = held(player);
        if (gun == null || RifleStock.supportedPart(gun.gunType()) == null) {
            player.sendSystemMessage(Component.literal("주 손에 M4A1 또는 HK416D가 있어야 합니다."), true);
            return false;
        }
        return player.openMenu(new SimpleMenuProvider((id, inventory, owner) ->
                new FabricRefitMenu(id, inventory, player, gun), Component.literal(gun.gunType().displayName + " · 개조"))).isPresent();
    }

    private void updateSlots(ServerPlayer player, GlockState gun) {
        var held = player.getMainHandItem();
        var state = GlockSingleplayerItems.stockState(held, gun.gunType());
        boolean m4a1 = gun.gunType() == GunType.M4A1;
        var stock = state != null && state.itemName != null
                ? GlockSingleplayerItems.installedStock(player, held, gun.gunType(), state) : ItemStack.EMPTY;
        if (!stock.isEmpty()) {
            addHint(stock, "클릭하여 개머리판 해제");
        } else if (state == RifleStock.OEM) {
            stock = tile(Items.STAINED_GLASS_PANE.gray(), Component.literal("가상 OEM 개머리판"));
            addHint(stock, "클릭하여 비우기");
        } else {
            stock = tile(Items.STAINED_GLASS_PANE.lightGray(), Component.literal(
                    state == RifleStock.EMPTY ? "개머리판 슬롯" : RifleStock.INVALID));
            if (state == RifleStock.EMPTY) {
                addHint(stock, m4a1 ? "클릭하여 가상 OEM 장착 · 인벤토리의 개머리판도 장착 가능"
                        : RefitSession.HK_STOCK_HINT);
            }
        }
        getSlot(RefitSession.STOCK_SLOT).set(stock);
        ItemStack optic = gun.optic() ? GlockSingleplayerItems.installedOptic(player, player.getMainHandItem()) : ItemStack.EMPTY;
        if (!optic.isEmpty()) {
            addHint(optic, "클릭하여 EXP3 해제");
        } else {
            optic = tile(Items.STAINED_GLASS_PANE.lightGray(), Component.literal(
                    m4a1 ? (gun.optic() ? "저장된 EXP3를 읽을 수 없습니다." : RefitSession.EMPTY_SLOT) : RefitSession.NO_OPTIC));
        }
        optic.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(RefitClick.MARKER + session.token()), List.of()));
        getSlot(RefitSession.OPTIC_SLOT).set(optic);
    }

    private static void addHint(ItemStack item, String hint) {
        var lore = item.get(DataComponents.LORE);
        var lines = lore == null ? new ArrayList<Component>() : new ArrayList<>(lore.lines());
        lines.add(Component.literal(hint));
        item.set(DataComponents.LORE, new ItemLore(lines));
    }

    @Override
    public boolean stillValid(Player player) {
        return session.sameGun(player.getInventory().getSelectedSlot(), held(player));
    }

    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {
        // The ghost slot and the player inventory are read-only in this menu.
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
        GlockState gun = held(player);
        if (gun == null) {
            return;
        }
        var stock = GlockSingleplayerItems.stockState(player.getMainHandItem(), gun.gunType());
        if (!session.accepts(inventory.getSelectedSlot(), gun, stock)) {
            return;
        }
        if (slot == RefitSession.STOCK_SLOT || (gun.optic() && slot == RefitSession.OPTIC_SLOT)) {
            String error = slot == RefitSession.STOCK_SLOT ? GlockSingleplayerItems.changeStock(player, gun.gunType(), stock)
                    : GlockSingleplayerItems.removeOptic(player, gun);
            if (error != null) {
                player.sendSystemMessage(Component.literal(error), true);
                return;
            }
        } else {
            var source = getSlot(slot);
            if (source.container != inventory || (!(gun.gunType() == GunType.M4A1 && GlockSingleplayerItems.installOptic(player, gun, source.getContainerSlot()))
                    && !GlockSingleplayerItems.installStock(player, gun.gunType(), stock, source.getContainerSlot()))) {
                return;
            }
        }
        session.used();
        var updated = player.getMainHandItem();
        GlockState state = GlockSingleplayerItems.read(updated);
        session = new RefitSession(inventory.getSelectedSlot(), state, GlockSingleplayerItems.stockState(updated, state.gunType()));
        updateSlots(player, state);
        broadcastChanges();
    }

    public static void heldSlotChanged(ServerPlayer player) {
        if (player.containerMenu instanceof FabricRefitMenu menu && !menu.stillValid(player)) {
            menu.session.invalidate();
            player.closeContainer();
        }
    }

    private static GlockState held(Player player) {
        return player.isSpectator() || !player.isAlive() ? null : GlockSingleplayerItems.read(player.getMainHandItem());
    }

    private static ItemStack tile(Item material, Component text) {
        var item = new ItemStack(material);
        item.set(DataComponents.CUSTOM_NAME, text);
        return item;
    }
}
