package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import io.github.minsuho.taczport.protocol.CraftClick;

import static io.github.minsuho.taczport.gun.WorkbenchCrafting.AMMO_556;
import static io.github.minsuho.taczport.gun.WorkbenchCrafting.EXP3;
import static io.github.minsuho.taczport.gun.WorkbenchCrafting.M4A1;
import static io.github.minsuho.taczport.gun.WorkbenchCrafting.Material.*;
import static io.github.minsuho.taczport.gun.WorkbenchCrafting.Status.*;
import static org.junit.jupiter.api.Assertions.*;

class WorkbenchCraftingTest {
    @Test
    void plansOneRecipeAcrossSplitStacksAndUsesTheSpaceItReleases() {
        var plan = EXP3.plan(List.of(stack(IRON, 8), stack(IRON, 7), stack(GOLD, 5),
                stack(REDSTONE, 9), stack(GLASS, 6)));
        assertEquals(READY, plan.status());
        assertArrayEquals(new int[]{1, 0, 0, 0, 0}, plan.put());
        assertArrayEquals(new int[]{8, 6, 5, 8, 4}, plan.take());
        assertEquals(15, plan.available(IRON));
    }

    @Test
    void doesNotConsumeAnythingWhenARequiredMaterialIsMissing() {
        var plan = EXP3.plan(List.of(stack(IRON, 14), stack(GOLD, 4), stack(REDSTONE, 8),
                stack(GLASS, 4), stack(null, 0)));
        assertEquals(MISSING_MATERIALS, plan.status());
        assertArrayEquals(new int[5], plan.take());
        assertArrayEquals(new int[5], plan.put());
    }

    @Test
    void doesNotConsumeAnythingWhenThereIsNoOutputSpaceAfterCrafting() {
        var plan = EXP3.plan(List.of(stack(IRON, 15), stack(GOLD, 6), stack(REDSTONE, 9),
                stack(GLASS, 5), stack(null, 64)));
        assertEquals(NO_SPACE, plan.status());
        assertArrayEquals(new int[5], plan.take());
    }

    @Test
    void recognizesGlassBlocksFromThePinnedForgeTagButNotPanesOrOtherMaterials() {
        assertEquals(GLASS, WorkbenchCrafting.Material.of("minecraft:glass"));
        assertEquals(GLASS, WorkbenchCrafting.Material.of("minecraft:blue_stained_glass"));
        assertEquals(GLASS, WorkbenchCrafting.Material.of("minecraft:tinted_glass"));
        assertNull(WorkbenchCrafting.Material.of("minecraft:blue_stained_glass_pane"));
        assertNull(WorkbenchCrafting.Material.of("test:glass"));
    }

    @Test
    void makesOneBatchAndMergesOnlyWhereCapacityWasConfirmed() {
        var plan = AMMO_556.plan(List.of(stack(COPPER, 16), stack(GUNPOWDER, 4),
                new WorkbenchCrafting.Stack(null, 40, true), stack(null, 32), stack(null, 0)));
        assertEquals(READY, plan.status());
        assertArrayEquals(new int[]{15, 3, 0, 0, 0}, plan.take());
        assertArrayEquals(new int[]{0, 0, 20, 0, 25}, plan.put());
    }

    @Test
    void makesOneBatchInFullInventoryWhenTheMatchingStacksCanHoldIt() {
        var plan = AMMO_556.plan(List.of(stack(COPPER, 16), stack(GUNPOWDER, 4),
                new WorkbenchCrafting.Stack(null, 15, true), stack(null, 20)));
        assertEquals(READY, plan.status());
        assertArrayEquals(new int[]{0, 0, 45, 0}, plan.put());
    }

    @Test
    void refusesPartialOutputAndIgnoresIngredientsFromTheOtherWorkbench() {
        var storage = List.of(stack(COPPER, 16), stack(GUNPOWDER, 4),
                new WorkbenchCrafting.Stack(null, 16, true), stack(IRON, 64));
        var plan = AMMO_556.plan(storage);
        assertEquals(NO_SPACE, plan.status());
        assertArrayEquals(new int[4], plan.take());
        assertArrayEquals(new int[4], plan.put());
        assertEquals(MISSING_MATERIALS, EXP3.plan(storage).status());
    }

    @Test
    void fillsAMatchingStackThenSplitsAcrossSlotsEmptiedByTheRecipe() {
        var recipe = new WorkbenchCrafting.Recipe(List.of(new WorkbenchCrafting.Requirement(COPPER, 30),
                new WorkbenchCrafting.Requirement(GUNPOWDER, 10), new WorkbenchCrafting.Requirement(LAPIS, 1)), 60, 48);
        var plan = recipe.plan(List.of(stack(COPPER, 30), stack(GUNPOWDER, 11), stack(LAPIS, 1),
                new WorkbenchCrafting.Stack(null, 47, true), stack(null, 0)));
        assertEquals(READY, plan.status());
        assertArrayEquals(new int[]{30, 10, 1, 0, 0}, plan.take());
        assertArrayEquals(new int[]{48, 0, 11, 1, 0}, plan.put());
    }

    @Test
    void rejectsTheWholeBatchWhenASpaceReleasedByCraftingLeavesOneItemUnplaced() {
        var recipe = new WorkbenchCrafting.Recipe(List.of(new WorkbenchCrafting.Requirement(COPPER, 30),
                new WorkbenchCrafting.Requirement(GUNPOWDER, 10), new WorkbenchCrafting.Requirement(LAPIS, 1)), 60, 48);
        var plan = recipe.plan(List.of(stack(COPPER, 30), stack(GUNPOWDER, 11), stack(LAPIS, 2),
                new WorkbenchCrafting.Stack(null, 37, true), stack(null, 1)));
        assertEquals(NO_SPACE, plan.status());
        assertArrayEquals(new int[5], plan.take());
        assertArrayEquals(new int[5], plan.put());
    }

    @Test
    void gunWorkbenchRequiresItsOwnCountsAndCanReuseAConsumedSlot() {
        assertEquals(M4A1, WorkbenchCrafting.forBench("block.taczport.gun_smith_table"));
        var plan = M4A1.plan(List.of(stack(IRON, 30), stack(IRON, 9), stack(LAPIS, 6),
                stack(LOG, 9), stack(null, 64)));
        assertEquals(READY, plan.status());
        assertArrayEquals(new int[]{30, 8, 6, 8, 0}, plan.take());
        assertArrayEquals(new int[]{1, 0, 0, 0, 0}, plan.put());
    }

    @Test
    void gunWorkbenchDoesNotChargeWhenIngredientsOrOutputSpaceAreMissing() {
        var shortage = M4A1.plan(List.of(stack(IRON, 37), stack(LAPIS, 6), stack(LOG, 8), stack(null, 0)));
        assertEquals(MISSING_MATERIALS, shortage.status());
        assertArrayEquals(new int[4], shortage.take());

        var full = M4A1.plan(List.of(stack(IRON, 39), stack(LAPIS, 7), stack(LOG, 9), stack(null, 64)));
        assertEquals(NO_SPACE, full.status());
        assertArrayEquals(new int[4], full.take());
    }

    @Test
    void eachCraftedM4A1HasItsOwnIdAndStartsUnloadedInAuto() {
        var first = M4A1.craftGun();
        var second = M4A1.craftGun();
        assertNotEquals(first.id(), second.id());
        assertEquals(new GlockState(first.id(), 0, false, GunType.M4A1, FireMode.AUTO), first);
    }

    @Test
    void craftsUnloadedPistolsUsingTheirOwnRequirements() {
        var glock = WorkbenchCrafting.GLOCK_17;
        var desert = WorkbenchCrafting.DEAGLE;
        var glockPlan = glock.plan(List.of(stack(IRON, 16)));
        assertEquals(READY, glockPlan.status());
        assertArrayEquals(new int[]{16}, glockPlan.take());
        assertEquals(MISSING_MATERIALS, glock.plan(List.of(stack(IRON, 15))).status());

        var desertPlan = desert.plan(List.of(stack(DIAMOND, 2), stack(GOLD, 6), stack(IRON, 42), stack(BLAZE_ROD, 1)));
        assertEquals(READY, desertPlan.status());
        assertArrayEquals(new int[]{2, 6, 42, 1}, desertPlan.take());
        assertEquals(NO_SPACE, desert.plan(List.of(stack(DIAMOND, 3), stack(GOLD, 7), stack(IRON, 43), stack(BLAZE_ROD, 2))).status());
        assertEquals(MISSING_MATERIALS, desert.plan(List.of(stack(DIAMOND, 2), stack(GOLD, 6), stack(IRON, 42))).status());

        var first = glock.craftGun();
        var second = desert.craftGun();
        assertEquals(new GlockState(first.id(), 0, false, GunType.GLOCK_17, FireMode.SEMI), first);
        assertEquals(new GlockState(second.id(), 0, false, GunType.DEAGLE, FireMode.SEMI), second);
        assertNotEquals(first.id(), second.id());
    }

    @Test
    void switchingRecipesRotatesBothTokensAndDoesNotConsumeEitherTwice() {
        var menu = new WorkbenchSelection(M4A1);
        UUID m4 = token(menu, 0);
        UUID next = token(menu, 1);
        assertEquals(WorkbenchSelection.Action.SELECT, menu.accept(next));
        assertEquals(WorkbenchCrafting.GLOCK_17, menu.recipe());
        assertEquals(WorkbenchSelection.Action.IGNORE, menu.accept(m4));
        assertEquals(WorkbenchSelection.Action.IGNORE, menu.accept(next));
        UUID glock = token(menu, 0);
        UUID nextPistol = token(menu, 1);
        assertEquals(WorkbenchSelection.Action.CRAFT, menu.accept(glock));
        assertEquals(WorkbenchCrafting.GLOCK_17, menu.recipe());
        assertEquals(WorkbenchSelection.Action.IGNORE, menu.accept(glock));
        assertEquals(WorkbenchSelection.Action.IGNORE, menu.accept(nextPistol));
        assertEquals(WorkbenchSelection.Action.SELECT, menu.accept(token(menu, 1)));
        assertEquals(WorkbenchCrafting.DEAGLE, menu.recipe());
        assertEquals(WorkbenchSelection.Action.SELECT, menu.accept(token(menu, 1)));
        assertEquals(WorkbenchCrafting.HK416D, menu.recipe());
        assertEquals(GunType.HK416D.modelId, menu.markers().get(2));
        assertEquals(WorkbenchSelection.Action.SELECT, menu.accept(token(menu, 1)));
        assertEquals(WorkbenchCrafting.B93R, menu.recipe());
        assertEquals(GunType.B93R.modelId, menu.markers().get(2));
        assertEquals(WorkbenchSelection.Action.SELECT, menu.accept(token(menu, 1)));
        assertEquals(M4A1, menu.recipe());

        var attachment = new WorkbenchSelection(EXP3);
        assertEquals(2, attachment.markers().size());
        UUID oldExp3 = token(attachment, 0);
        UUID switchToStock = token(attachment, 1);
        assertEquals(WorkbenchSelection.Action.SELECT, attachment.accept(switchToStock));
        assertEquals(WorkbenchCrafting.M4A1_STOCK, attachment.recipe());
        assertEquals(WorkbenchSelection.Action.IGNORE, attachment.accept(oldExp3));
        assertEquals(WorkbenchSelection.Action.IGNORE, attachment.accept(switchToStock));
        UUID stock = token(attachment, 0);
        assertEquals(WorkbenchSelection.Action.CRAFT, attachment.accept(stock));
        assertEquals(WorkbenchSelection.Action.IGNORE, attachment.accept(stock));
        assertEquals(WorkbenchSelection.Action.SELECT, attachment.accept(token(attachment, 1)));
        assertEquals(WorkbenchCrafting.HK416D_STOCK, attachment.recipe());
        assertEquals(WorkbenchSelection.ATTACHMENT_PREVIEW_MARKER + GunType.HK416D_STOCK_ID, attachment.markers().get(2));
        UUID hkCraft = token(attachment, 0);
        assertEquals(WorkbenchSelection.Action.IGNORE, attachment.accept(stock));
        assertEquals(WorkbenchSelection.Action.CRAFT, attachment.accept(hkCraft));
        assertEquals(WorkbenchSelection.Action.IGNORE, attachment.accept(hkCraft));
        assertEquals(WorkbenchSelection.Action.SELECT, attachment.accept(token(attachment, 1)));
        assertEquals(EXP3, attachment.recipe());
        assertEquals(WorkbenchSelection.Action.IGNORE, attachment.accept(token(menu, 0)));
    }

    @Test
    void craftStockUsesLeatherAndRequiresRoomForOneSeparateItem() {
        var stock = WorkbenchCrafting.M4A1_STOCK;
        assertEquals(EXP3.benchName, stock.benchName);
        assertEquals(EXP3, WorkbenchCrafting.forBench(stock.benchName));
        assertEquals(1, stock.resultCount);
        assertEquals(LEATHER, WorkbenchCrafting.Material.of("minecraft:leather"));

        var exact = stock.plan(List.of(stack(IRON, 9), stack(LEATHER, 5), stack(null, 1)));
        assertEquals(READY, exact.status());
        assertArrayEquals(new int[]{8, 5, 0}, exact.take());
        assertArrayEquals(new int[]{0, 1, 0}, exact.put());

        var shortage = stock.plan(List.of(stack(IRON, 8), stack(LEATHER, 4), stack(null, 0)));
        assertEquals(MISSING_MATERIALS, shortage.status());
        assertArrayEquals(new int[3], shortage.take());

        var full = stock.plan(List.of(stack(IRON, 9), stack(LEATHER, 6), stack(null, 1)));
        assertEquals(NO_SPACE, full.status());
        assertArrayEquals(new int[3], full.take());
    }

    @Test
    void hkStockUsesItsOwnMaterialsAndNeedsAnEmptyOutputSlot() {
        var stock = WorkbenchCrafting.HK416D_STOCK;
        assertEquals(EXP3.benchName, stock.benchName);
        assertEquals(1, stock.resultCount);
        var ready = stock.plan(List.of(stack(IRON, 16), stack(LEATHER, 5)));
        assertEquals(READY, ready.status());
        assertArrayEquals(new int[]{16, 5}, ready.take());
        assertArrayEquals(new int[]{1, 0}, ready.put());

        var shortage = stock.plan(List.of(stack(IRON, 15), stack(LEATHER, 5)));
        assertEquals(MISSING_MATERIALS, shortage.status());
        assertArrayEquals(new int[2], shortage.take());

        var full = stock.plan(List.of(stack(IRON, 17), stack(LEATHER, 6)));
        assertEquals(NO_SPACE, full.status());
        assertArrayEquals(new int[2], full.take());
    }

    @Test
    void ammoChoicesKeepTheirOwnRecipeAndInvalidatePreviousRequests() {
        var menu = new WorkbenchSelection(AMMO_556);
        assertEquals(WorkbenchSelection.AMMO_PREVIEW_MARKER + "tacz:556x45", menu.markers().get(2));
        UUID oldCraft = token(menu, 0);
        UUID oldSelect = token(menu, 1);
        assertEquals(WorkbenchSelection.Action.SELECT, menu.accept(oldSelect));
        assertEquals(WorkbenchCrafting.AMMO_9MM, menu.recipe());
        assertEquals(WorkbenchSelection.AMMO_PREVIEW_MARKER + "tacz:9mm", menu.markers().get(2));
        assertEquals(WorkbenchSelection.Action.IGNORE, menu.accept(oldCraft));
        assertEquals(WorkbenchSelection.Action.IGNORE, menu.accept(oldSelect));
        assertEquals(WorkbenchSelection.Action.SELECT, menu.accept(token(menu, 1)));
        assertEquals(WorkbenchCrafting.AMMO_50AE, menu.recipe());
        assertEquals(WorkbenchSelection.AMMO_PREVIEW_MARKER + "tacz:50ae", menu.markers().get(2));
        assertEquals(WorkbenchSelection.Action.SELECT, menu.accept(token(menu, 1)));
        assertEquals(AMMO_556, menu.recipe());
        assertEquals(WorkbenchSelection.AMMO_PREVIEW_MARKER + "tacz:556x45", menu.markers().get(2));
    }

    @Test
    void pistolAmmoRecipesPlanOneBatchAndRespectOutputCapacity() {
        var nine = WorkbenchCrafting.AMMO_9MM;
        var fifty = WorkbenchCrafting.AMMO_50AE;
        var ninePlan = nine.plan(List.of(stack(COPPER, 11), stack(GUNPOWDER, 3),
                new WorkbenchCrafting.Stack(null, 50, true), stack(null, 0)));
        assertArrayEquals(new int[]{10, 2, 0, 0}, ninePlan.take());
        assertArrayEquals(new int[]{0, 0, 10, 40}, ninePlan.put());
        var fiftyPlan = fifty.plan(List.of(stack(COPPER, 31), stack(GUNPOWDER, 8), stack(LAPIS, 6),
                new WorkbenchCrafting.Stack(null, 36, true), stack(null, 0)));
        assertArrayEquals(new int[]{30, 7, 5, 0, 0}, fiftyPlan.take());
        assertArrayEquals(new int[]{0, 0, 0, 12, 24}, fiftyPlan.put());
        assertEquals(MISSING_MATERIALS, fifty.plan(List.of(stack(COPPER, 31), stack(GUNPOWDER, 8))).status());
        var full = fifty.plan(List.of(stack(COPPER, 31), stack(GUNPOWDER, 8),
                stack(LAPIS, 6), new WorkbenchCrafting.Stack(null, 36, true)));
        assertEquals(NO_SPACE, full.status());
        assertArrayEquals(new int[4], full.take());
        assertEquals(60, nine.ammoType.stackSize);
        assertEquals(48, fifty.ammoType.stackSize);
    }

    private static UUID token(WorkbenchSelection menu, int index) {
        return UUID.fromString(menu.markers().get(index).substring(CraftClick.MARKER.length()));
    }

    private static WorkbenchCrafting.Stack stack(WorkbenchCrafting.Material material, int count) {
        return new WorkbenchCrafting.Stack(material, count, false);
    }
}
