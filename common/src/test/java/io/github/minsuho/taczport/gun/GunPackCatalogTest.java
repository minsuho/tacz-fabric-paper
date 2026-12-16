package io.github.minsuho.taczport.gun;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class GunPackCatalogTest {
    private static final String RECIPE = """
            {"type":"tacz:gun_smith_table_crafting",
             "materials":[{"item":{"tag":"forge:ingots/copper"},"count":2}],
             "result":{"type":"ammo","id":"tacz:9mm","count":11}}
            """;

    @TempDir Path packs;

    @Test
    void externalDefinitionsAndRecipeReachTheExistingInventoryPlanner() throws IOException {
        put("sample", "data/example/index/guns/practice.json", "{\"data\":\"example:practice_data\"}");
        put("sample", "data/example/data/guns/practice_data.json",
                """
                {"ammo":"tacz:9mm", /* Fixed packs permit block comments. */
                 "ammo_amount":17, // preserve TaCZ line comments
                 "bolt":"closed_bolt","fire_mode":["semi"],"label":"// literal content"}
                """);
        put("sample", "data/example/index/ammo/practice.json", "{\"stack_size\":32}");
        put("sample", "data/tacz/index/ammo/9mm.json", "{\"stack_size\":60}");
        put("sample", "data/example/recipes/cartridges.json", RECIPE);
        var warnings = new ArrayList<String>();
        var catalog = GunPackCatalog.load(packs, warnings::add);
        assertTrue(warnings.isEmpty(), warnings.toString());
        assertEquals(new GunPackCatalog.Gun("tacz:9mm", 17, "closed_bolt", List.of(FireMode.SEMI)),
                catalog.guns().get("example:practice"));
        assertEquals(32, catalog.ammoStackSizes().get("example:practice"));
        var recipe = catalog.recipe(WorkbenchCrafting.AMMO_9MM);
        var plan = recipe.plan(List.of(new WorkbenchCrafting.Stack(WorkbenchCrafting.Material.COPPER, 2, 0)));
        assertEquals(WorkbenchCrafting.Status.READY, plan.status());
        assertArrayEquals(new int[]{2}, plan.take());
        assertArrayEquals(new int[]{11}, plan.put());
        assertSame(WorkbenchCrafting.GLOCK_17.defaultRecipe(), catalog.recipe(WorkbenchCrafting.GLOCK_17));
    }

    @Test
    void invalidMissingOrUnknownInputKeepsBuiltInRecipes() throws IOException {
        assertDefaults(GunPackCatalog.load(packs.resolve("absent"), message -> fail(message)));
        put("sample", "data/example/recipes/partial.json", RECIPE + " trailing");
        put("sample", "data/example/recipes/comment.json", "// missing JSON\n");
        put("sample", "data/example/recipes/wrong_shape.json", RECIPE.replace("\"result\":{", "\"result\":[{").replace("11}}", "11}]}"));
        put("sample", "data/example/recipes/unknown.json", RECIPE.replace("tacz:9mm", "example:unknown"));
        put("sample", "data/example/recipes/oversized_stack.json", RECIPE.replace("\"count\":11", "\"count\":61"));
        put("sample", "data/example/recipes/wrong_ingredient.json", RECIPE.replace("forge:ingots/copper", "example:ore"));
        put("sample", "data/example/index/guns/missing.json", "{\"data\":\"example:missing\"}");
        var warnings = new ArrayList<String>();
        var catalog = GunPackCatalog.load(packs, warnings::add);
        assertDefaults(catalog);
        assertTrue(catalog.guns().isEmpty());
        assertEquals(6, warnings.size(), warnings.toString());
    }

    @Test
    void duplicateIdsAndConflictingDefinitionsCannotRemapLegacyItems() throws IOException {
        put("one", "data/example/recipes/cartridges.json", RECIPE);
        put("two", "data/example/recipes/cartridges.json", RECIPE.replace("\"count\":11", "\"count\":20"));
        var warnings = new ArrayList<String>();
        assertDefaults(GunPackCatalog.load(packs, warnings::add));
        assertTrue(warnings.stream().anyMatch(message -> message.contains("duplicate")));
        put("two", "data/example/recipes/other.json", RECIPE);
        put("one", "data/tacz/index/ammo/9mm.json", "{\"stack_size\":60}");
        put("two", "data/tacz/index/ammo/9mm.json", "{\"stack_size\":36}");
        assertDefaults(GunPackCatalog.load(packs, warnings::add));
        assertSame(GunType.GLOCK_17, GunType.fromStorageTag(1));
        assertSame(AmmoType.NINE_MM, AmmoType.fromStorageTag(1));
        assertEquals(60, AmmoType.NINE_MM.stackSize);
    }

    @Test
    void archiveAndFolderRecipesBothApplyAndAmbiguousResultsFallBack() throws IOException {
        try (var zip = new ZipOutputStream(Files.newOutputStream(packs.resolve("sample.zip")))) {
            zip.putNextEntry(new ZipEntry("data/example/recipes/one.json"));
            zip.write(RECIPE.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        assertEquals(11, GunPackCatalog.load(packs, message -> fail(message)).recipe(WorkbenchCrafting.AMMO_9MM).resultCount());
        put("other", "data/example/recipes/two.json", RECIPE);
        var warnings = new ArrayList<String>();
        assertDefaults(GunPackCatalog.load(packs, warnings::add));
        assertTrue(warnings.stream().anyMatch(message -> message.contains("multiple recipes")));
    }

    private static void assertDefaults(GunPackCatalog catalog) {
        for (var entry : WorkbenchCrafting.values()) {
            assertSame(entry.defaultRecipe(), catalog.recipe(entry));
        }
    }

    private void put(String pack, String path, String json) throws IOException {
        Path file = packs.resolve(pack).resolve(path);
        Files.createDirectories(file.getParent());
        Files.writeString(file, json);
    }
}
