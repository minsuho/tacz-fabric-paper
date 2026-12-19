package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.GunPackCatalog.Product;
import io.github.minsuho.taczport.protocol.PackGunState;
import io.github.minsuho.taczport.gun.WorkbenchCrafting;
import io.github.minsuho.taczport.gun.WorkbenchKind;
import io.github.minsuho.taczport.gun.WorkbenchCrafting.Plan;
import io.github.minsuho.taczport.gun.WorkbenchCrafting.Status;
import io.github.minsuho.taczport.gun.WorkbenchSelection;
import io.github.minsuho.taczport.protocol.CraftClick;
import io.github.minsuho.taczport.protocol.WorkbenchKindVisual;
import io.github.minsuho.taczport.protocol.WorkbenchVisual;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerRegisterChannelEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

final class PaperWorkbench implements Listener {
    private static final ItemStack PLAIN_IRON_NUGGET = new ItemStack(Material.IRON_NUGGET);
    private final PortPlugin plugin;
    private final CompletableFuture<GunPackCatalog> packs;
    private final GlockItems guns = new GlockItems();
    private final List<NamespacedKey> recipes = new ArrayList<>(4);
    private final Map<Block, Set<Menu>> openMenus = new HashMap<>();

    PaperWorkbench(PortPlugin plugin, CompletableFuture<GunPackCatalog> packs) {
        this.plugin = plugin;
        this.packs = packs;
    }

    void register() {
        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, WorkbenchVisual.CHANNEL);
        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, WorkbenchKindVisual.CHANNEL);
        var workbench = benchRecipe(WorkbenchCrafting.EXP3).shape("GCG", "G G", "IBI");
        List<Material> glass = Arrays.stream(Material.values()).filter(m -> m.isItem() && !m.isLegacy())
                .filter(m -> WorkbenchCrafting.Material.of(m.getKey().toString()) == WorkbenchCrafting.Material.GLASS).toList();
        workbench.setIngredient('G', new RecipeChoice.MaterialChoice(glass));
        workbench.setIngredient('I', Material.IRON_INGOT);
        workbench.setIngredient('C', Material.REDSTONE_TORCH);
        workbench.setIngredient('B', Material.CHEST);
        register(workbench);

        register(benchRecipe(WorkbenchCrafting.M4A1).shape("LLL", "IBI", "I I")
                .setIngredient('L', new RecipeChoice.MaterialChoice(Tag.LOGS))
                .setIngredient('I', Material.IRON_INGOT).setIngredient('B', Material.IRON_BLOCK));

        ItemStack box = PaperIronAmmoBox.emptyItem();
        register(new ShapedRecipe(new NamespacedKey("taczport", "iron_ammo_box"), box)
                .shape("PIP", "P P", "PPP").setIngredient('P', new RecipeChoice.MaterialChoice(Tag.PLANKS))
                .setIngredient('I', Material.IRON_INGOT));
        register(benchRecipe(WorkbenchCrafting.AMMO_556).shape("CC", "IB")
                .setIngredient('C', Material.COPPER_INGOT).setIngredient('I', Material.IRON_INGOT)
                .setIngredient('B', new RecipeChoice.ExactChoice(box, PaperIronAmmoBox.legacyItem())));
    }

    private static ShapedRecipe benchRecipe(WorkbenchCrafting craft) {
        var result = item(Material.BARREL, 1, Component.translatable(craft.benchName, craft.benchFallback));
        return new ShapedRecipe(new NamespacedKey("taczport", craft.recipeId), result);
    }

    private void register(ShapedRecipe recipe) {
        if (Bukkit.addRecipe(recipe)) {
            recipes.add(recipe.getKey());
        } else {
            plugin.getLogger().warning("Could not register recipe " + recipe.getKey());
        }
    }

    void unregister() {
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(plugin, WorkbenchVisual.CHANNEL);
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(plugin, WorkbenchKindVisual.CHANNEL);
        recipes.forEach(Bukkit::removeRecipe);
        recipes.clear();
        openMenus.clear();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void use(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || block == null) {
            return;
        }
        WorkbenchCrafting recipe = recipeAt(block);
        if (recipe == null) {
            return;
        }
        event.setUseInteractedBlock(Event.Result.DENY);
        event.setUseItemInHand(Event.Result.DENY);
        if (event.getHand() == EquipmentSlot.HAND && canUse(event.getPlayer(), block)) {
            var catalog = packs.getNow(null);
            if (catalog == null) {
                event.getPlayer().sendActionBar(Component.text("제작 정의를 불러오는 중입니다."));
                return;
            }
            var menu = new Menu(block, recipe, event.getPlayer(), catalog);
            display(menu, plan(menu, event.getPlayer().getInventory().getStorageContents()));
            if (event.getPlayer().openInventory(menu.inventory) != null) {
                openMenus.computeIfAbsent(block, ignored -> new HashSet<>()).add(menu);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (recipeAt(event.getBlock()) != null) {
            updateAppearanceAfterChange(event.getBlock());
        }
        Set<Menu> menus = openMenus.remove(event.getBlock());
        if (menus == null) {
            return;
        }
        // A new bench at the same position must not make a destroyed bench's menu usable again.
        for (Menu menu : menus) {
            List.copyOf(menu.inventory.getViewers()).forEach(HumanEntity::closeInventory);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (event.getBlockPlaced().getType() == Material.BARREL) {
            updateAppearanceAfterChange(event.getBlockPlaced());
        }
    }

    @EventHandler
    public void onChunkSent(PlayerChunkLoadEvent event) {
        String channel = appearanceChannel(event.getPlayer());
        if (channel != null) {
            sendChunkAppearance(event.getPlayer(), event.getChunk(), channel);
        }
    }

    @EventHandler
    public void onAppearanceChannel(PlayerRegisterChannelEvent event) {
        if (WorkbenchVisual.CHANNEL.equals(event.getChannel()) || WorkbenchKindVisual.CHANNEL.equals(event.getChannel())) {
            var player = event.getPlayer();
            Bukkit.getScheduler().runTask(plugin, () -> {
                String channel = appearanceChannel(player);
                if (player.isOnline() && event.getChannel().equals(channel)) {
                    player.getSentChunks().forEach(chunk -> sendChunkAppearance(player, chunk, channel));
                }
            });
        }
    }

    private void updateAppearanceAfterChange(Block block) {
        // The client must receive the vanilla block update before the marker.
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4)) {
                return;
            }
            var kind = WorkbenchKind.forBench(recipeAt(block));
            for (var viewer : block.getChunk().getPlayersSeeingChunk()) {
                String channel = appearanceChannel(viewer);
                if (channel != null) {
                    sendAppearance(viewer, channel, block.getX(), block.getY(), block.getZ(), kind);
                }
            }
        });
    }

    private void sendChunkAppearance(Player player, Chunk chunk, String channel) {
        for (var state : chunk.getTileEntities(block -> block.getType() == Material.BARREL, false)) {
            if (state instanceof Barrel barrel) {
                var kind = WorkbenchKind.forBench(recipeFor(barrel));
                if (kind == WorkbenchKind.GUN
                        || (kind != WorkbenchKind.NONE && WorkbenchKindVisual.CHANNEL.equals(channel))) {
                    sendAppearance(player, channel, state.getX(), state.getY(), state.getZ(), kind);
                }
            }
        }
    }

    private void sendAppearance(Player player, String channel, int x, int y, int z, WorkbenchKind kind) {
        byte[] payload = WorkbenchKindVisual.CHANNEL.equals(channel)
                ? new WorkbenchKindVisual(x, y, z, kind).encode()
                : new WorkbenchVisual(x, y, z, kind == WorkbenchKind.GUN).encode();
        player.sendPluginMessage(plugin, channel, payload);
    }

    private static String appearanceChannel(Player player) {
        var channels = player.getListeningPluginChannels();
        if (channels.contains(WorkbenchKindVisual.CHANNEL)) {
            return WorkbenchKindVisual.CHANNEL;
        }
        return channels.contains(WorkbenchVisual.CHANNEL) ? WorkbenchVisual.CHANNEL : null;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof Menu menu) {
            openMenus.computeIfPresent(menu.block, (block, menus) -> {
                menus.remove(menu);
                return menus.isEmpty() ? null : menus;
            });
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void click(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Menu) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void drag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Menu) {
            event.setCancelled(true);
        }
    }

    void craft(Player player, CraftClick request) {
        var view = player.getOpenInventory();
        if (request == null || !(view.getTopInventory().getHolder() instanceof Menu menu)
                || !view.getCursor().isEmpty() || !canUse(player, menu.block)
                || recipeAt(menu.block) != menu.bench) {
            return;
        }
        var action = menu.selection.accept(request.token());
        if (action == WorkbenchSelection.Action.IGNORE) {
            return;
        }
        var inventory = player.getInventory();
        ItemStack[] storage = inventory.getStorageContents();
        var product = menu.selection.product();
        if (action == WorkbenchSelection.Action.SELECT) {
            menu.output = outputFor(product);
            display(menu, plan(menu, storage));
            return;
        }
        Plan plan = plan(menu, storage);
        if (plan.status() == Status.READY) {
            ItemStack output = product.gun() == null ? menu.output
                    : guns.createCrafted(product.gun().craftItem(), product.recipe());
            for (int i = 0; i < storage.length; i++) {
                int take = plan.take()[i];
                int put = plan.put()[i];
                if (put != 0) {
                    int previous = storage[i] == null ? 0 : storage[i].getAmount();
                    storage[i] = output.asQuantity(previous - take + put);
                } else if (take != 0) {
                    int remaining = storage[i].getAmount() - take;
                    storage[i] = remaining == 0 ? null : storage[i].asQuantity(remaining);
                }
            }
            inventory.setStorageContents(storage);
        }
        player.sendActionBar(Component.text(WorkbenchCrafting.feedback(plan.status(), product.name(), product.recipe().resultCount())));
        display(menu, plan(menu, storage));
    }

    private static Plan plan(Menu menu, ItemStack[] storage) {
        var product = menu.selection.product();
        return product.recipe().plan(Arrays.stream(storage).map(stack -> stack == null || stack.isEmpty()
                ? new WorkbenchCrafting.Stack(null, 0, false)
                : new WorkbenchCrafting.Stack(ingredient(stack),
                        stack.getAmount(), product.gun() == null && stack.isSimilar(menu.output)))
                .toList());
    }

    private static WorkbenchCrafting.Material ingredient(ItemStack stack) {
        var type = stack.getType();
        if (type == Material.IRON_NUGGET && !stack.isSimilar(PLAIN_IRON_NUGGET)) {
            return null;
        }
        if (type == Material.AMETHYST_SHARD && stack.hasItemMeta()) {
            return null;
        }
        if (Tag.LOGS.isTagged(type)) {
            return WorkbenchCrafting.Material.LOG;
        }
        if (Tag.WOOL.isTagged(type)) {
            return WorkbenchCrafting.Material.WOOL;
        }
        return Tag.PLANKS.isTagged(type) ? WorkbenchCrafting.Material.PLANK
                : WorkbenchCrafting.Material.of(type.getKey().toString());
    }

    private static void display(Menu menu, Plan plan) {
        var product = menu.selection.product();
        int slot = 0;
        var definition = product.recipe();
        for (var requirement : definition.materials()) {
            if (slot == WorkbenchCrafting.RESULT_SLOT) {
                break;
            }
            Material material = Material.matchMaterial(requirement.material().item());
            var stack = new ItemStack(material, Math.min(requirement.count(), material.getMaxStackSize()));
            var meta = stack.getItemMeta();
            meta.lore(List.of(Component.text("보유 " + plan.available(requirement.material()) + " / 필요 " + requirement.count())));
            stack.setItemMeta(meta);
            menu.inventory.setItem(slot++, stack);
        }
        while (slot < WorkbenchCrafting.RESULT_SLOT) {
            menu.inventory.setItem(slot++, null);
        }
        // Legacy clients treat a brick preview as M4A1 stock. Use a different item for the other stocks.
        var stock = product.builtIn() == null ? null : product.builtIn().stockPart();
        Material preview = stock != null && product.builtIn() != WorkbenchCrafting.M4A1_STOCK
                ? Material.NETHER_BRICK : menu.output.getType();
        ItemStack result = item(preview, definition.previewCount(), Component.text(product.previewName()));
        var meta = result.getItemMeta();
        if (product.gun() != null) {
            meta.setItemModel(NamespacedKey.fromString(product.gun().itemModelId()));
        }
        String next = menu.selection.nextRecipeName();
        var lore = new ArrayList<Component>();
        if (next != null) {
            lore.add(Component.text("좌클릭으로 제작"));
            lore.add(Component.text("우클릭으로 선택 변경 · " + next));
        }
        if (definition.defaultScope() != null) {
            lore.add(Component.text("기본 조준경 · " + definition.defaultScope()));
        }
        if (definition.defaultStock() != null) {
            lore.add(Component.text("기본 개머리판 · " + definition.defaultStock()));
        }
        for (var requirement : definition.extraMaterials()) {
            lore.add(Component.translatable("item." + requirement.material().item().replace(':', '.'))
                    .append(Component.text(" · 보유 " + plan.available(requirement.material()) + " / 필요 " + requirement.count())));
        }
        if (!lore.isEmpty()) {
            meta.lore(lore);
        }
        var model = meta.getCustomModelDataComponent();
        model.setStrings(menu.selection.markers());
        meta.setCustomModelDataComponent(model);
        result.setItemMeta(meta);
        menu.inventory.setItem(WorkbenchCrafting.RESULT_SLOT, result);
    }

    private static ItemStack item(Material type, int count, Component name) {
        var item = new ItemStack(type, count);
        var meta = item.getItemMeta();
        meta.displayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private static WorkbenchCrafting recipeAt(Block block) {
        return block.getType() == Material.BARREL && block.getState() instanceof Barrel barrel
                ? recipeFor(barrel) : null;
    }

    private static WorkbenchCrafting recipeFor(Barrel barrel) {
        return barrel.customName() instanceof TranslatableComponent name ? WorkbenchCrafting.forBench(name.key()) : null;
    }

    private static boolean canUse(Player player, Block block) {
        return !player.isDead() && player.getGameMode() != GameMode.SPECTATOR && player.getWorld().equals(block.getWorld())
                && player.getLocation().distanceSquared(block.getLocation().add(.5, .5, .5)) <= WorkbenchCrafting.MAX_DISTANCE_SQUARED;
    }

    private ItemStack outputFor(Product product) {
        if (product.gun() != null) {
            return new ItemStack(Material.PAPER);
        }
        if (product.ammo() != null) {
            return guns.ammo(product.ammo(), 1);
        }
        return switch (product.builtIn()) {
            case EXP3 -> guns.optic();
            case KAR98_SCOPE, CONTENDER_SCOPE, SIGHT_552, SIGHT_T2, SIGHT_1P87, SIGHT_COYOTE,
                    SIGHT_OKP7, SIGHT_SRS_02, SIGHT_APM4S, SIGHT_UH1, ACOG_TA31, ELCAN, HAMR, LPVO, VUDU, AMG_10, XM157, REAP_IR, C79, QMK152, MK4ERT, MK5HD, XL50, SCOUT, RETRO_2X,
                    M1866_SCOPE, SPRINGFIELD_SCOPE, SIGHT_RMR, SIGHT_SRO, SIGHT_ACRO_PISTOL, SIGHT_DELTAPOINT_PISTOL,
                    SIGHT_FASTFIRE_PISTOL, SIGHT_PK06_PISTOL, SIGHT_INFITAC_FMP13, SIGHT_T1 -> GlockItems.scopeItem(product.builtIn().packScopeId());
            case SHOTGUN_MASTIFF, SHOTGUN_CHOKE, SHOTGUN_SILENCER, MIRAGE, PTILOPSIS, WRAITH,
                    PIONEER, CTHULHU, CYCLONE_D2, T_REX, TRIDENT, PHANTOM_S1, URSUS, KNIGHT_QD, SOCOM_RC1,
                    VULTURE, TIMELESS50_BRAKE, BAYONET_6H3, BAYONET_M9, GOLDEN_LONG_BARREL -> guns.muzzleItem(product.builtIn().muzzlePart());
            case LASER_COMPACT, LASER_NIGHTSTICK, LASER_LOPRO, LASER_NGAL, LASER_PEQ6 ->
                    guns.laserItem(product.builtIn().laserPart());
            case GRIP_MILITARY, GRIP_RANGER, GRIP_TALON,
                    GRIP_OSOVETS_BLACK, GRIP_RK0, GRIP_RK1_B25U, GRIP_RK6, GRIP_TD,
                    GRIP_COBRA, GRIP_MAGPUL_AFG, GRIP_MAGPUL_AFG_2, GRIP_SE_5, GRIP_TROY -> guns.gripItem(product.builtIn().gripPart());
            case M4A1_STOCK, HK416D_STOCK, MILITECH_B5, HEAVY_CTR,
                    AK12_STOCK, CARBON_BONE_C5, MOE, RIPSTOCK, SBA3, TACTICAL_AR, HEAVY_SPAS_12, TACTICAL_SPAS_12 -> guns.stockItem(product.builtIn().stockPart());
            case AMMO_MOD_FMJ, AMMO_MOD_HP, AMMO_MOD_I, AMMO_MOD_HE, AMMO_MOD_SLUG, AMMO_MOD_OVERPRESSURE_RECOIL -> guns.ammoModifierItem(product.builtIn().ammoModifier());
            case EXTENDED_MAG_1, EXTENDED_MAG_2, EXTENDED_MAG_3,
                    LIGHT_EXTENDED_MAG_1, LIGHT_EXTENDED_MAG_2, LIGHT_EXTENDED_MAG_3,
                    SNIPER_EXTENDED_MAG_1, SNIPER_EXTENDED_MAG_2, SNIPER_EXTENDED_MAG_3,
                    SHOTGUN_EXTENDED_MAG_1, SHOTGUN_EXTENDED_MAG_2, SHOTGUN_EXTENDED_MAG_3 ->
                    guns.magazineItem(product.builtIn().magazinePart());
            default -> throw new IllegalArgumentException("Missing workbench result");
        };
    }

    private final class Menu implements InventoryHolder {
        final Block block;
        final WorkbenchCrafting bench;
        final WorkbenchSelection selection;
        ItemStack output;
        final Inventory inventory;

        Menu(Block block, WorkbenchCrafting recipe, Player player, GunPackCatalog catalog) {
            this.block = block;
            this.bench = recipe;
            selection = new WorkbenchSelection(recipe, gun -> player.getListeningPluginChannels()
                    .contains(GlockProtocol.GUN_CHANNELS.get(gun).state()), catalog,
                    player.getListeningPluginChannels().contains(PackGunState.CHANNEL));
            output = outputFor(selection.product());
            inventory = Bukkit.createInventory(this, InventoryType.HOPPER, Component.text(recipe.title));
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
