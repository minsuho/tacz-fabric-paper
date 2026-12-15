package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.GlockState;
import io.github.minsuho.taczport.gun.GunType;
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
        session = new RefitSession(inventory.getSelectedSlot(), gun);
        for (int i = 0; i < 5; i++) {
            getSlot(i).set(tile(Items.STAINED_GLASS_PANE.gray(), Component.empty()));
        }
        updateSlot(player, gun);
    }

    static boolean open(ServerPlayer player) {
        GlockState gun = held(player);
        if (gun == null || gun.gunType() != GunType.M4A1) {
            player.sendSystemMessage(Component.literal("주 손에 M4A1이 있어야 합니다."), true);
            return false;
        }
        return player.openMenu(new SimpleMenuProvider((id, inventory, owner) ->
                new FabricRefitMenu(id, inventory, player, gun), Component.literal(RefitSession.TITLE))).isPresent();
    }

    private void updateSlot(ServerPlayer player, GlockState gun) {
        ItemStack optic = gun.optic() ? GlockSingleplayerItems.installedOptic(player, player.getMainHandItem()) : ItemStack.EMPTY;
        if (!optic.isEmpty()) {
            var lore = optic.get(DataComponents.LORE);
            var lines = lore == null ? new ArrayList<Component>() : new ArrayList<>(lore.lines());
            lines.add(Component.literal("클릭하여 EXP3 해제"));
            optic.set(DataComponents.LORE, new ItemLore(lines));
        } else {
            optic = tile(Items.STAINED_GLASS_PANE.lightGray(), Component.literal(
                    gun.optic() ? "저장된 EXP3를 읽을 수 없습니다." : RefitSession.EMPTY_SLOT));
        }
        optic.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(RefitClick.MARKER + session.token()), List.of()));
        getSlot(RefitSession.OPTIC_SLOT).set(optic);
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
        if (!session.accepts(inventory.getSelectedSlot(), gun)) {
            return;
        }
        if (gun.optic() && slot == RefitSession.OPTIC_SLOT) {
            String error = GlockSingleplayerItems.removeOptic(player, gun);
            if (error != null) {
                player.sendSystemMessage(Component.literal(error), true);
                return;
            }
        } else {
            var source = getSlot(slot);
            if (source.container != inventory || !GlockSingleplayerItems.installOptic(player, gun, source.getContainerSlot())) {
                return;
            }
        }
        session.used();
        GlockState updated = gun.withOptic(!gun.optic());
        session = new RefitSession(inventory.getSelectedSlot(), updated);
        updateSlot(player, updated);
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
