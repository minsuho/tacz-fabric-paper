package io.github.minsuho.taczport.fabric;

import com.mojang.logging.LogUtils;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.GunPackCatalog.Product;
import io.github.minsuho.taczport.gun.WorkbenchCrafting;
import io.github.minsuho.taczport.gun.WorkbenchCrafting.Plan;
import io.github.minsuho.taczport.gun.WorkbenchCrafting.Status;
import io.github.minsuho.taczport.gun.WorkbenchSelection;
import io.github.minsuho.taczport.gun.WorkbenchSelection.Action;
import io.github.minsuho.taczport.protocol.CraftClick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.MinecraftServer;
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
import net.minecraft.world.level.storage.LevelResource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

final class FabricWorkbench extends HopperMenu {
    private static final Map<MinecraftServer, CompletableFuture<GunPackCatalog>> PACKS = new ConcurrentHashMap<>();
    private final ServerLevel level;
    private final BlockPos anchor;
    private final WorkbenchCrafting bench;
    private final WorkbenchSelection selection;
    private ItemStack output;

    private FabricWorkbench(int id, Inventory player, ServerLevel level, BlockPos anchor,
                            WorkbenchCrafting recipe, GunPackCatalog catalog, ServerPlayer owner) {
        super(id, player, new SimpleContainer(5));
        this.level = level;
        this.anchor = anchor;
        this.bench = recipe;
        selection = new WorkbenchSelection(recipe, gun -> ServerPlayNetworking.canSend(owner,
                PortPayloads.GunPayload.CHANNELS.get(gun).state()), catalog,
                ServerPlayNetworking.canSend(owner, PortPayloads.PackGunStatePayload.TYPE));
        output = outputFor(selection.product());
        display(plan(player));
    }

    static GunPackCatalog catalog(MinecraftServer server) {
        var packs = PACKS.get(server);
        return packs == null ? null : packs.getNow(null);
    }

    static void register() {
        var logger = LogUtils.getLogger();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> PACKS.put(server, GunPackCatalog.loadAsync(
                server.getWorldPath(LevelResource.ROOT).resolve("taczport/server-packs"), logger::info, logger::warn)));
        ServerLifecycleEvents.SERVER_STOPPED.register(PACKS::remove);
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer owner)) {
                return InteractionResult.PASS;
            }
            BlockPos anchor = hit.getBlockPos().immutable();
            WorkbenchCrafting recipe = recipeAt(server, anchor);
            if (recipe == null) {
                return InteractionResult.PASS;
            }
            if (hand == InteractionHand.MAIN_HAND && !owner.isSpectator() && owner.isAlive()
                    && server.mayInteract(owner, anchor)) {
                var catalog = catalog(server.getServer());
                if (catalog == null) {
                    owner.sendSystemMessage(Component.literal("제작 정의를 불러오는 중입니다."), true);
                } else {
                    owner.openMenu(new SimpleMenuProvider((id, inventory, user) ->
                            new FabricWorkbench(id, inventory, server, anchor, recipe, catalog, owner), Component.literal(recipe.title)));
                }
            }
            return InteractionResult.SUCCESS;
        });
        ServerPlayNetworking.registerGlobalReceiver(PortPayloads.CraftClickPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (player.containerMenu instanceof FabricWorkbench menu) {
                menu.craft(player, payload.request());
            }
        });
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level() == level && player.isAlive() && !player.isSpectator()
                && player.position().distanceToSqr(Vec3.atCenterOf(anchor)) <= WorkbenchCrafting.MAX_DISTANCE_SQUARED
                && recipeAt(level, anchor) == bench;
    }

    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {
        // Ingredients and the result in the top row are display stacks.
    }

    private void craft(ServerPlayer player, CraftClick request) {
        if (request == null || !getCarried().isEmpty() || !stillValid(player)) {
            return;
        }
        var action = selection.accept(request.token());
        if (action == Action.IGNORE) {
            return;
        }
        Inventory inventory = player.getInventory();
        var product = selection.product();
        if (action == Action.SELECT) {
            output = outputFor(product);
            display(plan(inventory));
            broadcastChanges();
            return;
        }
        Plan plan = plan(inventory);
        if (plan.status() == Status.READY) {
            ItemStack crafted = product.gun() == null ? output
                    : GlockSingleplayerItems.createCrafted(product.gun().craftItem(), product.recipe());
            for (int i = 0; i < plan.take().length; i++) {
                int take = plan.take()[i];
                int put = plan.put()[i];
                if (take != 0 || put != 0) {
                    ItemStack previous = inventory.getItem(i);
                    inventory.setItem(i, (put == 0 ? previous : crafted).copyWithCount(previous.getCount() - take + put));
                }
            }
            inventory.setChanged();
        }
        player.sendSystemMessage(Component.literal(WorkbenchCrafting.feedback(plan.status(), product.name(), product.recipe().resultCount())), true);
        display(plan(inventory));
        broadcastChanges();
    }

    private Plan plan(Inventory inventory) {
        var product = selection.product();
        return product.recipe().plan(inventory.getNonEquipmentItems().stream().map(stack ->
                new WorkbenchCrafting.Stack(ingredient(stack),
                        stack.getCount(), product.gun() == null && ItemStack.isSameItemSameComponents(stack, output))).toList());
    }

    private static WorkbenchCrafting.Material ingredient(ItemStack stack) {
        if ((stack.is(Items.IRON_NUGGET) || stack.is(Items.AMETHYST_SHARD)) && !stack.getComponentsPatch().isEmpty()) {
            return null;
        }
        if (stack.is(ItemTags.LOGS)) {
            return WorkbenchCrafting.Material.LOG;
        }
        if (stack.is(ItemTags.WOOL)) {
            return WorkbenchCrafting.Material.WOOL;
        }
        return stack.is(ItemTags.PLANKS) ? WorkbenchCrafting.Material.PLANK
                : WorkbenchCrafting.Material.of(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    private void display(Plan plan) {
        var product = selection.product();
        int slot = 0;
        var definition = product.recipe();
        for (var requirement : definition.materials()) {
            if (slot == WorkbenchCrafting.RESULT_SLOT) {
                break;
            }
            var material = BuiltInRegistries.ITEM.getValue(Identifier.parse(requirement.material().item()));
            var stack = new ItemStack(material);
            stack.setCount(Math.min(requirement.count(), stack.getMaxStackSize()));
            stack.set(DataComponents.LORE, new ItemLore(List.of(
                    Component.literal("보유 " + plan.available(requirement.material()) + " / 필요 " + requirement.count()))));
            getSlot(slot++).set(stack);
        }
        while (slot < WorkbenchCrafting.RESULT_SLOT) {
            getSlot(slot++).set(ItemStack.EMPTY);
        }
        // Legacy clients treat a brick preview as M4A1 stock. Use a different item for the other stocks.
        var stock = product.builtIn() == null ? null : product.builtIn().stockPart();
        var preview = stock != null && product.builtIn() != WorkbenchCrafting.M4A1_STOCK
                ? Items.NETHER_BRICK : output.getItem();
        var result = new ItemStack(preview, definition.previewCount());
        if (product.gun() != null) {
            result.set(DataComponents.ITEM_MODEL, GunModels.id(product.gun()));
        }
        String next = selection.nextRecipeName();
        var lore = new ArrayList<Component>();
        if (next != null) {
            lore.add(Component.literal("좌클릭으로 제작"));
            lore.add(Component.literal("우클릭으로 선택 변경 · " + next));
        }
        if (definition.defaultScope() != null) {
            lore.add(Component.literal("기본 조준경 · " + definition.defaultScope()));
        }
        if (definition.defaultStock() != null) {
            lore.add(Component.literal("기본 개머리판 · " + definition.defaultStock()));
        }
        for (var requirement : definition.extraMaterials()) {
            lore.add(Component.translatable("item." + requirement.material().item().replace(':', '.'))
                    .append(Component.literal(" · 보유 " + plan.available(requirement.material()) + " / 필요 " + requirement.count())));
        }
        if (!lore.isEmpty()) {
            result.set(DataComponents.LORE, new ItemLore(lore));
        }
        result.set(DataComponents.CUSTOM_NAME, Component.literal(product.previewName()));
        result.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), selection.markers(), List.of()));
        getSlot(WorkbenchCrafting.RESULT_SLOT).set(result);
    }

    private static ItemStack outputFor(Product product) {
        if (product.gun() != null) {
            return new ItemStack(Items.PAPER);
        }
        if (product.ammo() != null) {
            return GlockSingleplayerItems.ammo(product.ammo(), 1);
        }
        return switch (product.builtIn()) {
            case EXP3 -> GlockSingleplayerItems.optic();
            case KAR98_SCOPE, CONTENDER_SCOPE, SIGHT_552, SIGHT_T2, SIGHT_1P87, SIGHT_COYOTE,
                    SIGHT_OKP7, SIGHT_SRS_02, SIGHT_APM4S, SIGHT_UH1, ACOG_TA31, ELCAN, HAMR, LPVO, VUDU, AMG_10, XM157, REAP_IR, C79, QMK152, MK4ERT, MK5HD, XL50, SCOUT, RETRO_2X,
                    M1866_SCOPE, SPRINGFIELD_SCOPE, SIGHT_RMR, SIGHT_SRO, SIGHT_ACRO_PISTOL, SIGHT_DELTAPOINT_PISTOL,
                    SIGHT_FASTFIRE_PISTOL, SIGHT_PK06_PISTOL, SIGHT_INFITAC_FMP13, SIGHT_T1 -> GlockSingleplayerItems.scopeItem(product.builtIn().packScopeId());
            case SHOTGUN_MASTIFF, SHOTGUN_CHOKE, SHOTGUN_SILENCER, MIRAGE, PTILOPSIS, WRAITH,
                    PIONEER, CTHULHU, CYCLONE_D2, T_REX, TRIDENT, PHANTOM_S1, URSUS, KNIGHT_QD, SOCOM_RC1,
                    VULTURE, TIMELESS50_BRAKE, BAYONET_6H3, BAYONET_M9, GOLDEN_LONG_BARREL -> GlockSingleplayerItems.muzzleItem(product.builtIn().muzzlePart());
            case LASER_COMPACT, LASER_NIGHTSTICK, LASER_LOPRO, LASER_NGAL, LASER_PEQ6 ->
                    GlockSingleplayerItems.laserItem(product.builtIn().laserPart());
            case GRIP_MILITARY, GRIP_RANGER, GRIP_TALON,
                    GRIP_OSOVETS_BLACK, GRIP_RK0, GRIP_RK1_B25U, GRIP_RK6, GRIP_TD,
                    GRIP_COBRA, GRIP_MAGPUL_AFG, GRIP_MAGPUL_AFG_2, GRIP_SE_5, GRIP_TROY -> GlockSingleplayerItems.gripItem(product.builtIn().gripPart());
            case M4A1_STOCK, HK416D_STOCK, MILITECH_B5, HEAVY_CTR,
                    AK12_STOCK, CARBON_BONE_C5, MOE, RIPSTOCK, SBA3, TACTICAL_AR, HEAVY_SPAS_12, TACTICAL_SPAS_12 -> GlockSingleplayerItems.stockItem(product.builtIn().stockPart());
            case AMMO_MOD_FMJ, AMMO_MOD_HP, AMMO_MOD_I, AMMO_MOD_HE, AMMO_MOD_SLUG, AMMO_MOD_OVERPRESSURE_RECOIL -> GlockSingleplayerItems.ammoModifierItem(product.builtIn().ammoModifier());
            case EXTENDED_MAG_1, EXTENDED_MAG_2, EXTENDED_MAG_3,
                    LIGHT_EXTENDED_MAG_1, LIGHT_EXTENDED_MAG_2, LIGHT_EXTENDED_MAG_3,
                    SNIPER_EXTENDED_MAG_1, SNIPER_EXTENDED_MAG_2, SNIPER_EXTENDED_MAG_3,
                    SHOTGUN_EXTENDED_MAG_1, SHOTGUN_EXTENDED_MAG_2, SHOTGUN_EXTENDED_MAG_3 ->
                    GlockSingleplayerItems.magazineItem(product.builtIn().magazinePart());
            default -> throw new IllegalArgumentException("Missing workbench result");
        };
    }

    private static WorkbenchCrafting recipeAt(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel && barrel.getCustomName() != null
                && barrel.getCustomName().getContents() instanceof TranslatableContents name
                ? WorkbenchCrafting.forBench(name.getKey()) : null;
    }
}
