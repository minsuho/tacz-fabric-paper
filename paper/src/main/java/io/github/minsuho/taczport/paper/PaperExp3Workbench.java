package io.github.minsuho.taczport.paper;

import io.github.minsuho.taczport.gun.Exp3Crafting;
import io.github.minsuho.taczport.gun.Exp3Crafting.Plan;
import io.github.minsuho.taczport.gun.Exp3Crafting.Status;
import io.github.minsuho.taczport.protocol.CraftClick;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

final class PaperExp3Workbench implements Listener {
    private final PortPlugin plugin;
    private final GlockItems guns = new GlockItems();
    private final NamespacedKey recipe;
    private boolean registered;

    PaperExp3Workbench(PortPlugin plugin) {
        this.plugin = plugin;
        recipe = new NamespacedKey("taczport", "attachment_workbench");
    }

    void register() {
        var result = item(Material.BARREL, 1, Component.translatable(Exp3Crafting.BENCH_NAME, Exp3Crafting.BENCH_FALLBACK));
        var workbench = new ShapedRecipe(recipe, result).shape("GCG", "G G", "IBI");
        List<Material> glass = Arrays.stream(Material.values()).filter(m -> m.isItem() && !m.isLegacy())
                .filter(m -> Exp3Crafting.Material.of(m.getKey().toString()) == Exp3Crafting.Material.GLASS).toList();
        workbench.setIngredient('G', new RecipeChoice.MaterialChoice(glass));
        workbench.setIngredient('I', Material.IRON_INGOT);
        workbench.setIngredient('C', Material.REDSTONE_TORCH);
        workbench.setIngredient('B', Material.CHEST);
        registered = Bukkit.addRecipe(workbench);
        if (!registered) {
            plugin.getLogger().warning("Could not register recipe " + recipe);
        }
    }

    void unregister() {
        if (registered) {
            Bukkit.removeRecipe(recipe);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void use(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || block == null || !isWorkbench(block)) {
            return;
        }
        event.setUseInteractedBlock(Event.Result.DENY);
        event.setUseItemInHand(Event.Result.DENY);
        if (event.getHand() == EquipmentSlot.HAND && valid(event.getPlayer(), block)) {
            var menu = new Menu(block);
            display(menu, plan(event.getPlayer().getInventory().getStorageContents()));
            event.getPlayer().openInventory(menu.inventory);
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
                || !menu.token.equals(request.token()) || !view.getCursor().isEmpty() || !valid(player, menu.block)) {
            return;
        }
        var inventory = player.getInventory();
        ItemStack[] storage = inventory.getStorageContents();
        Plan plan = plan(storage);
        menu.token = UUID.randomUUID();
        if (plan.status() == Status.READY) {
            for (int i = 0; i < storage.length; i++) {
                if (plan.take()[i] != 0) {
                    int remaining = storage[i].getAmount() - plan.take()[i];
                    storage[i] = remaining == 0 ? null : storage[i].asQuantity(remaining);
                }
            }
            storage[plan.destination()] = guns.optic();
            inventory.setStorageContents(storage);
            player.sendActionBar(Component.text("EXP3를 제작했습니다."));
        } else {
            player.sendActionBar(Component.text(plan.status() == Status.NO_SPACE
                    ? "EXP3를 받을 빈 인벤토리 칸이 필요합니다." : "제작에 필요한 재료가 부족합니다."));
        }
        display(menu, plan(storage));
    }

    private static Plan plan(ItemStack[] storage) {
        return Exp3Crafting.plan(Arrays.stream(storage).map(stack -> stack == null || stack.isEmpty()
                ? new Exp3Crafting.Stack(null, 0)
                : new Exp3Crafting.Stack(Exp3Crafting.Material.of(stack.getType().getKey().toString()), stack.getAmount()))
                .toList());
    }

    private static void display(Menu menu, Plan plan) {
        for (var material : Exp3Crafting.Material.values()) {
            ItemStack requirement = new ItemStack(Material.matchMaterial(material.item()), material.required());
            var meta = requirement.getItemMeta();
            meta.lore(List.of(Component.text("보유 " + plan.available(material) + " / 필요 " + material.required())));
            requirement.setItemMeta(meta);
            menu.inventory.setItem(material.ordinal(), requirement);
        }
        ItemStack result = item(Material.AMETHYST_SHARD, 1, Component.text("EXP3 HCOG 제작"));
        var meta = result.getItemMeta();
        var model = meta.getCustomModelDataComponent();
        model.setStrings(List.of(CraftClick.MARKER + menu.token));
        meta.setCustomModelDataComponent(model);
        result.setItemMeta(meta);
        menu.inventory.setItem(Exp3Crafting.RESULT_SLOT, result);
    }

    private static ItemStack item(Material type, int count, Component name) {
        var item = new ItemStack(type, count);
        var meta = item.getItemMeta();
        meta.displayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private static boolean isWorkbench(Block block) {
        return block.getType() == Material.BARREL && block.getState() instanceof Barrel barrel
                && barrel.customName() instanceof TranslatableComponent name && name.key().equals(Exp3Crafting.BENCH_NAME);
    }

    private static boolean valid(Player player, Block block) {
        return !player.isDead() && player.getGameMode() != GameMode.SPECTATOR && player.getWorld().equals(block.getWorld())
                && player.getLocation().distanceSquared(block.getLocation().add(.5, .5, .5)) <= Exp3Crafting.MAX_DISTANCE_SQUARED
                && isWorkbench(block);
    }

    private static final class Menu implements InventoryHolder {
        final Block block;
        final Inventory inventory = Bukkit.createInventory(this, InventoryType.HOPPER, Component.text(Exp3Crafting.TITLE));
        UUID token = UUID.randomUUID();

        Menu(Block block) {
            this.block = block;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
