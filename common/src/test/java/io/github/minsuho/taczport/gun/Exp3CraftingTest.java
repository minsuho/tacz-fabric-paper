package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.minsuho.taczport.gun.Exp3Crafting.Material.*;
import static io.github.minsuho.taczport.gun.Exp3Crafting.Status.*;
import static org.junit.jupiter.api.Assertions.*;

class Exp3CraftingTest {
    @Test
    void plansOneRecipeAcrossSplitStacksAndUsesTheSpaceItReleases() {
        var plan = Exp3Crafting.plan(List.of(stack(IRON, 8), stack(IRON, 7), stack(GOLD, 5),
                stack(REDSTONE, 9), stack(GLASS, 6)));
        assertEquals(READY, plan.status());
        assertEquals(0, plan.destination());
        assertArrayEquals(new int[]{8, 6, 5, 8, 4}, plan.take());
        assertEquals(15, plan.available(IRON));
    }

    @Test
    void doesNotConsumeAnythingWhenARequiredMaterialIsMissing() {
        var plan = Exp3Crafting.plan(List.of(stack(IRON, 14), stack(GOLD, 4), stack(REDSTONE, 8),
                stack(GLASS, 4), stack(null, 0)));
        assertEquals(MISSING_MATERIALS, plan.status());
        assertArrayEquals(new int[5], plan.take());
        assertEquals(-1, plan.destination());
    }

    @Test
    void doesNotConsumeAnythingWhenThereIsNoOutputSpaceAfterCrafting() {
        var plan = Exp3Crafting.plan(List.of(stack(IRON, 15), stack(GOLD, 6), stack(REDSTONE, 9),
                stack(GLASS, 5), stack(null, 64)));
        assertEquals(NO_SPACE, plan.status());
        assertArrayEquals(new int[5], plan.take());
    }

    @Test
    void recognizesGlassBlocksFromThePinnedForgeTagButNotPanesOrOtherMaterials() {
        assertEquals(GLASS, Exp3Crafting.Material.of("minecraft:glass"));
        assertEquals(GLASS, Exp3Crafting.Material.of("minecraft:blue_stained_glass"));
        assertEquals(GLASS, Exp3Crafting.Material.of("minecraft:tinted_glass"));
        assertNull(Exp3Crafting.Material.of("minecraft:blue_stained_glass_pane"));
        assertNull(Exp3Crafting.Material.of("test:glass"));
    }

    private static Exp3Crafting.Stack stack(Exp3Crafting.Material material, int count) {
        return new Exp3Crafting.Stack(material, count);
    }
}
