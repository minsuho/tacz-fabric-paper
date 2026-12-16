package io.github.minsuho.taczport.gun;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import io.github.minsuho.taczport.gun.WorkbenchCrafting.Material;
import io.github.minsuho.taczport.gun.WorkbenchCrafting.Recipe;
import io.github.minsuho.taczport.gun.WorkbenchCrafting.Requirement;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;

/** Server-owned pack data; legacy enums still own save identity and equipment rules. */
public final class GunPackCatalog {
    private static final Gson JSON = new Gson();
    private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_-][a-z0-9_.-]*(/[a-z0-9_-][a-z0-9_.-]*)*");
    private static final Pattern RESOURCE = Pattern.compile("data/([^/]+)/(index/guns|index/ammo|data/guns|recipes)/(.*)\\.json");
    private static final Pattern JSON_STRING_OR_COMMENT =
            Pattern.compile("\"(?:\\\\.|[^\"\\\\])*+\"|//[^\\r\\n]*|/\\*(?s:.*?)\\*/");
    private static final Pattern NON_NEWLINE = Pattern.compile("[^\\r\\n]");
    private static final String EMBEDDED_DEFAULT = "assets/tacz/custom/tacz_default_gun/";
    private static final int MAX_JSON = 128 * 1024;

    public record Gun(String ammoId, int capacity, String bolt, List<FireMode> modes) {
        public Gun {
            modes = List.copyOf(modes);
        }
    }

    private final Map<String, Gun> guns;
    private final Map<String, Integer> ammo;
    private final Map<WorkbenchCrafting, Recipe> recipes;

    private GunPackCatalog(Map<String, Gun> guns, Map<String, Integer> ammo, Map<WorkbenchCrafting, Recipe> recipes) {
        this.guns = Map.copyOf(guns);
        this.ammo = Map.copyOf(ammo);
        this.recipes = Map.copyOf(recipes);
    }

    public Map<String, Gun> guns() {
        return guns;
    }

    public Map<String, Integer> ammoStackSizes() {
        return ammo;
    }

    public Recipe recipe(WorkbenchCrafting entry) {
        return recipes.getOrDefault(entry, entry.defaultRecipe());
    }

    public static CompletableFuture<GunPackCatalog> loadAsync(Path directory, Consumer<String> info, Consumer<String> warning) {
        return CompletableFuture.supplyAsync(() -> {
            var catalog = load(directory, warning);
            info.accept("TaCZ server packs " + directory + ": guns=" + catalog.guns.size()
                    + " ammo=" + catalog.ammo.size() + " active recipes=" + catalog.recipes.size());
            return catalog;
        });
    }

    public static GunPackCatalog load(Path directory, Consumer<String> warning) {
        var inputs = new Inputs(warning);
        if (!Files.notExists(directory)) {
            try (var files = Files.list(directory)) {
                for (Path pack : files.sorted().toList()) {
                    try {
                        inputs.read(pack);
                    } catch (IOException | UncheckedIOException failure) {
                        warning.accept("TaCZ pack unreadable " + pack + ": " + failure.getMessage());
                    }
                }
            } catch (IOException | UncheckedIOException failure) {
                warning.accept("TaCZ pack directory unreadable " + directory + ": " + failure.getMessage());
            }
        }
        return inputs.catalog();
    }

    private record Resource(String kind, String id) {
        static Resource of(String path) {
            var match = RESOURCE.matcher(path);
            if (!match.matches()) {
                return null;
            }
            String id = match.group(1) + ":" + match.group(3);
            return ID.matcher(id).matches() ? new Resource(match.group(2), id) : null;
        }
    }

    private static final class Inputs {
        private final Consumer<String> warning;
        // Retain null for invalid or duplicate IDs so a later file cannot supply that ID.
        private final Map<Resource, JsonObject> documents = new HashMap<>();

        Inputs(Consumer<String> warning) {
            this.warning = warning;
        }

        void read(Path pack) throws IOException {
            if (Files.isDirectory(pack)) {
                Path data = pack.resolve("data");
                if (Files.isDirectory(data, LinkOption.NOFOLLOW_LINKS)) {
                    try (var paths = Files.walk(data)) {
                        for (Path file : paths.filter(p -> Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS)).toList()) {
                            read(Resource.of(pack.relativize(file).toString().replace('\\', '/')), () -> Files.newInputStream(file));
                        }
                    }
                }
            } else if (Files.isRegularFile(pack) && (pack.toString().endsWith(".zip") || pack.toString().endsWith(".jar"))) {
                try (var zip = new ZipFile(pack.toFile())) {
                    var entries = zip.entries();
                    while (entries.hasMoreElements()) {
                        var entry = entries.nextElement();
                        String name = entry.getName();
                        if (name.startsWith(EMBEDDED_DEFAULT)) {
                            name = name.substring(EMBEDDED_DEFAULT.length());
                        }
                        if (!entry.isDirectory()) {
                            read(Resource.of(name), () -> zip.getInputStream(entry));
                        }
                    }
                }
            }
        }

        private void read(Resource resource, OpenInput open) {
            if (resource == null) {
                return;
            }
            if (documents.containsKey(resource)) {
                documents.put(resource, null);
                warning.accept("TaCZ pack duplicate " + resource);
                return;
            }
            documents.put(resource, null);
            try (InputStream input = open.stream()) {
                byte[] bytes = input.readNBytes(MAX_JSON + 1);
                require(bytes.length <= MAX_JSON, "JSON exceeds " + MAX_JSON + " bytes");
                String source = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
                // TaCZ's fixed pack annotates its definitions with line and block comments.
                String jsonSource = JSON_STRING_OR_COMMENT.matcher(source).replaceAll(match -> {
                    String token = match.group();
                    return token.charAt(0) == '"' ? Matcher.quoteReplacement(token) : NON_NEWLINE.matcher(token).replaceAll(" ");
                });
                try (var reader = new JsonReader(new StringReader(jsonSource))) {
                    JsonElement json = JSON.getAdapter(JsonElement.class).read(reader);
                    require(json.isJsonObject() && reader.peek() == JsonToken.END_DOCUMENT, "expected one JSON object");
                    documents.put(resource, json.getAsJsonObject());
                }
            } catch (IOException | JsonParseException | IllegalArgumentException | IllegalStateException failure) {
                documents.put(resource, null);
                warning.accept("TaCZ pack invalid " + resource + ": " + failure.getMessage());
            }
        }

        GunPackCatalog catalog() {
            var guns = new HashMap<String, Gun>();
            var ammo = new HashMap<String, Integer>();
            documents.forEach((resource, json) -> {
                if (json == null) {
                    return;
                }
                try {
                    if (resource.kind.equals("index/guns")) {
                        guns.put(resource.id, gun(json));
                    } else if (resource.kind.equals("index/ammo")) {
                        ammo.put(resource.id, integer(json, "stack_size", 1, Integer.MAX_VALUE));
                    }
                } catch (IllegalArgumentException | IllegalStateException failure) {
                    warning.accept("TaCZ pack invalid " + resource + ": " + failure.getMessage());
                }
            });
            var recipes = new EnumMap<WorkbenchCrafting, Recipe>(WorkbenchCrafting.class);
            var ambiguous = EnumSet.noneOf(WorkbenchCrafting.class);
            documents.forEach((resource, json) -> {
                if (json == null || !resource.kind.equals("recipes")) {
                    return;
                }
                try {
                    var entry = result(json);
                    if (entry != null && recipes.put(entry, recipe(entry, json, guns, ammo)) != null) {
                        ambiguous.add(entry);
                    }
                } catch (IllegalArgumentException | IllegalStateException failure) {
                    warning.accept("TaCZ pack recipe " + resource.id + " ignored: " + failure.getMessage());
                }
            });
            for (var entry : ambiguous) {
                recipes.remove(entry);
                warning.accept("TaCZ pack has multiple recipes for " + entry.name() + "; using the built-in recipe");
            }
            return new GunPackCatalog(guns, ammo, recipes);
        }

        private Gun gun(JsonObject index) {
            var json = documents.get(new Resource("data/guns", id(index, "data")));
            require(json != null, "missing, invalid or duplicate gun data");
            var modes = new ArrayList<FireMode>();
            var modesJson = json.get("fire_mode");
            require(modesJson != null && modesJson.isJsonArray(), "missing fire modes");
            for (JsonElement mode : modesJson.getAsJsonArray()) {
                require(mode.isJsonPrimitive() && mode.getAsJsonPrimitive().isString(), "invalid fire mode");
                modes.add(FireMode.valueOf(mode.getAsString().toUpperCase(Locale.ROOT)));
            }
            require(!modes.isEmpty() && EnumSet.copyOf(modes).size() == modes.size(), "missing or duplicate fire modes");
            return new Gun(id(json, "ammo"), integer(json, "ammo_amount", 1, Integer.MAX_VALUE), string(json, "bolt"), modes);
        }

        private Recipe recipe(WorkbenchCrafting entry, JsonObject json, Map<String, Gun> guns, Map<String, Integer> ammo) {
            var result = object(json, "result");
            require(Set.of("type", "materials", "result").containsAll(json.keySet())
                    && Set.of("id", "type", "count", "group", "attachments").containsAll(result.keySet()),
                    "unsupported recipe fields");
            var caliber = entry.ammoType;
            if (entry.gunType != null) {
                var type = entry.gunType;
                caliber = type.ammoType;
                var gun = guns.get(type.packId);
                require(!documents.containsKey(new Resource("index/guns", type.packId)) || gun != null
                        && gun.ammoId.equals(caliber.packId) && gun.capacity == type.capacity && gun.bolt.equals("closed_bolt")
                        && gun.modes.getFirst() == type.defaultMode() && gun.modes.contains(FireMode.SEMI)
                        && gun.modes.size() == (type.hasFireSelector() ? 2 : 1), "gun data differs from " + type.packId);
            }
            require(!documents.containsKey(new Resource("index/ammo", caliber.packId))
                    || Integer.valueOf(caliber.stackSize).equals(ammo.get(caliber.packId)), "ammo data differs from " + caliber.packId);
            var attachments = result.has("attachments") ? object(result, "attachments") : new JsonObject();
            String stock = entry == WorkbenchCrafting.M4A1 ? GunType.M4A1_STOCK_ID
                    : entry == WorkbenchCrafting.HK416D ? GunType.HK416D_STOCK_ID : null;
            require(stock == null ? attachments.isEmpty() : attachments.size() == 1 && stock.equals(id(attachments, "stock")),
                    "unsupported crafted attachments");
            int count = result.has("count") ? integer(result, "count", 1, entry.ammoType == null ? 1 : caliber.stackSize) : 1;
            var materials = new ArrayList<Requirement>();
            var seen = EnumSet.noneOf(Material.class);
            var materialsJson = json.get("materials");
            require(materialsJson != null && materialsJson.isJsonArray(), "missing ingredients");
            var ingredients = materialsJson.getAsJsonArray();
            require(!ingredients.isEmpty() && ingredients.size() <= WorkbenchCrafting.RESULT_SLOT,
                    "unsupported number of ingredients");
            for (JsonElement element : ingredients) {
                var ingredient = element.getAsJsonObject();
                require(Set.of("item", "count").containsAll(ingredient.keySet()), "unsupported ingredient fields");
                Material material = material(object(ingredient, "item"));
                require(material != null && seen.add(material), "unsupported or repeated ingredient");
                materials.add(new Requirement(material, ingredient.has("count") ? integer(ingredient, "count", 1, 64) : 1));
            }
            return new Recipe(materials, count);
        }
    }

    private static WorkbenchCrafting result(JsonObject json) {
        if (!"tacz:gun_smith_table_crafting".equals(string(json, "type"))) {
            return null;
        }
        var result = object(json, "result");
        String kind = string(result, "type");
        return kind.equals("gun") || kind.equals("ammo") ? WorkbenchCrafting.forPackResult(kind, id(result, "id")) : null;
    }

    private static Material material(JsonObject value) {
        if (value == null || value.size() != 1) {
            return null;
        }
        if (value.has("item")) {
            Material material = Material.of(id(value, "item"));
            return material == Material.GLASS ? null : material;
        }
        if (!value.has("tag")) {
            return null;
        }
        return switch (id(value, "tag")) {
            case "forge:ingots/iron" -> Material.IRON;
            case "forge:ingots/gold" -> Material.GOLD;
            case "forge:ingots/copper" -> Material.COPPER;
            case "forge:gems/lapis" -> Material.LAPIS;
            case "forge:gems/diamond" -> Material.DIAMOND;
            case "forge:gems/quartz" -> Material.QUARTZ;
            case "forge:rods/blaze" -> Material.BLAZE_ROD;
            case "forge:gunpowder" -> Material.GUNPOWDER;
            case "minecraft:logs" -> Material.LOG;
            default -> null;
        };
    }

    private static int integer(JsonObject json, String key, int min, int max) {
        var value = json.get(key);
        require(value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber(), "expected integer " + key);
        try {
            int number = value.getAsBigDecimal().intValueExact();
            if (number >= min && number <= max) {
                return number;
            }
        } catch (ArithmeticException ignored) {
            // Rejected below along with integers outside the supported range.
        }
        throw new IllegalArgumentException("expected " + key + " between " + min + " and " + max);
    }

    private static String id(JsonObject json, String key) {
        String value = string(json, key);
        require(ID.matcher(value).matches(), "invalid resource ID " + key);
        return value;
    }

    private static JsonObject object(JsonObject json, String key) {
        var value = json.get(key);
        require(value != null && value.isJsonObject(), "expected object " + key);
        return value.getAsJsonObject();
    }

    private static String string(JsonObject json, String key) {
        var value = json == null ? null : json.get(key);
        require(value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString(), "expected string " + key);
        return value.getAsString();
    }

    private static void require(boolean valid, String message) {
        if (!valid) {
            throw new IllegalArgumentException(message);
        }
    }

    @FunctionalInterface
    private interface OpenInput {
        InputStream stream() throws IOException;
    }
}
