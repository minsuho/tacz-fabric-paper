package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import java.util.List;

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
                new WorkbenchCrafting.Stack(null, 40, 20), stack(null, 32), stack(null, 0)));
        assertEquals(READY, plan.status());
        assertArrayEquals(new int[]{15, 3, 0, 0, 0}, plan.take());
        assertArrayEquals(new int[]{0, 0, 20, 0, 25}, plan.put());
    }

    @Test
    void makesOneBatchInFullInventoryWhenTheMatchingStacksCanHoldIt() {
        var plan = AMMO_556.plan(List.of(stack(COPPER, 16), stack(GUNPOWDER, 4),
                new WorkbenchCrafting.Stack(null, 15, 45), stack(null, 20)));
        assertEquals(READY, plan.status());
        assertArrayEquals(new int[]{0, 0, 45, 0}, plan.put());
    }

    @Test
    void refusesPartialOutputAndIgnoresIngredientsFromTheOtherWorkbench() {
        var storage = List.of(stack(COPPER, 16), stack(GUNPOWDER, 4),
                new WorkbenchCrafting.Stack(null, 16, 44), stack(IRON, 64));
        var plan = AMMO_556.plan(storage);
        assertEquals(NO_SPACE, plan.status());
        assertArrayEquals(new int[4], plan.take());
        assertArrayEquals(new int[4], plan.put());
        assertEquals(MISSING_MATERIALS, EXP3.plan(storage).status());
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
        var first = WorkbenchCrafting.craftedM4A1();
        var second = WorkbenchCrafting.craftedM4A1();
        assertNotEquals(first.id(), second.id());
        assertEquals(new GlockState(first.id(), 0, false, GunType.M4A1, FireMode.AUTO), first);
    }

    private static WorkbenchCrafting.Stack stack(WorkbenchCrafting.Material material, int count) {
        return new WorkbenchCrafting.Stack(material, count, 0);
    }
}
