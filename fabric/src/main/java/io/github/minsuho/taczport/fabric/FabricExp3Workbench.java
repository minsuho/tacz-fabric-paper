package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.gun.Exp3Crafting;
import io.github.minsuho.taczport.gun.Exp3Crafting.Plan;
import io.github.minsuho.taczport.gun.Exp3Crafting.Status;
import io.github.minsuho.taczport.protocol.CraftClick;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

final class FabricExp3Workbench extends HopperMenu {
    private final ServerLevel level;
    private final BlockPos anchor;
    private UUID token = UUID.randomUUID();

    private FabricExp3Workbench(int id, Inventory player, ServerLevel level, BlockPos anchor) {
        super(id, player, new SimpleContainer(5));
        this.level = level;
        this.anchor = anchor;
        display(plan(player));
    }

    static void register() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer owner)
                    || !isWorkbench(server, hit.getBlockPos())) {
                return InteractionResult.PASS;
            }
            BlockPos anchor = hit.getBlockPos().immutable();
            if (hand == InteractionHand.MAIN_HAND && !owner.isSpectator() && owner.isAlive()
                    && server.mayInteract(owner, anchor)) {
                owner.openMenu(new SimpleMenuProvider((id, inventory, user) ->
                        new FabricExp3Workbench(id, inventory, server, anchor), Component.literal(Exp3Crafting.TITLE)));
            }
            return InteractionResult.SUCCESS;
        });
        ServerPlayNetworking.registerGlobalReceiver(PortPayloads.CraftClickPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (player.containerMenu instanceof FabricExp3Workbench menu) {
                menu.craft(player, payload.request());
            }
        });
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level() == level && player.isAlive() && !player.isSpectator()
                && player.position().distanceToSqr(Vec3.atCenterOf(anchor)) <= Exp3Crafting.MAX_DISTANCE_SQUARED
                && isWorkbench(level, anchor);
    }

    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {
        // Ingredients and the result in the top row are display stacks.
    }

    private void craft(ServerPlayer player, CraftClick request) {
        if (request == null || !token.equals(request.token()) || !getCarried().isEmpty() || !stillValid(player)) {
            return;
        }
        Inventory inventory = player.getInventory();
        Plan plan = plan(inventory);
        token = UUID.randomUUID();
        if (plan.status() == Status.READY) {
            for (int i = 0; i < plan.take().length; i++) {
                int cost = plan.take()[i];
                if (cost != 0) {
                    ItemStack stack = inventory.getItem(i);
                    inventory.setItem(i, stack.copyWithCount(stack.getCount() - cost));
                }
            }
            inventory.setItem(plan.destination(), GlockSingleplayerItems.optic());
            inventory.setChanged();
            player.sendSystemMessage(Component.literal("EXP3를 제작했습니다."), true);
        } else {
            player.sendSystemMessage(Component.literal(plan.status() == Status.NO_SPACE
                    ? "EXP3를 받을 빈 인벤토리 칸이 필요합니다." : "제작에 필요한 재료가 부족합니다."), true);
        }
        display(plan(inventory));
        broadcastChanges();
    }

    private static Plan plan(Inventory inventory) {
        return Exp3Crafting.plan(inventory.getNonEquipmentItems().stream().map(stack ->
                new Exp3Crafting.Stack(Exp3Crafting.Material.of(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()),
                        stack.getCount())).toList());
    }

    private void display(Plan plan) {
        for (var material : Exp3Crafting.Material.values()) {
            var requirement = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(material.item())), material.required());
            requirement.set(DataComponents.LORE, new ItemLore(List.of(
                    Component.literal("보유 " + plan.available(material) + " / 필요 " + material.required()))));
            getSlot(material.ordinal()).set(requirement);
        }
        var result = new ItemStack(Items.AMETHYST_SHARD);
        result.set(DataComponents.CUSTOM_NAME, Component.literal("EXP3 HCOG 제작"));
        result.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(CraftClick.MARKER + token), List.of()));
        getSlot(Exp3Crafting.RESULT_SLOT).set(result);
    }

    private static boolean isWorkbench(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel && barrel.getCustomName() != null
                && barrel.getCustomName().getContents() instanceof TranslatableContents name
                && name.getKey().equals(Exp3Crafting.BENCH_NAME);
    }
}
