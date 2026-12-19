package io.github.minsuho.taczport.gun;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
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
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;

/** Server-owned pack definitions and workbench results. */
public final class GunPackCatalog {
    private static final Gson JSON = new Gson();
    private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_-][a-z0-9_.-]*(/[a-z0-9_-][a-z0-9_.-]*)*");
    private static final String ATTACHMENT_INDEX = "index/attachments";
    private static final String ATTACHMENT_TAGS = "tacz_tags/attachments";
    private static final Pattern RESOURCE = Pattern.compile(
            "data/([^/]+)/(index/guns|index/ammo|index/attachments|data/guns|data/attachments|recipes|tacz_tags/attachments)/(.*)\\.json");
    private static final Pattern JSON_STRING_OR_COMMENT =
            Pattern.compile("\"(?:\\\\.|[^\"\\\\])*+\"|//[^\\r\\n]*|/\\*(?s:.*?)\\*/");
    private static final Pattern NON_NEWLINE = Pattern.compile("[^\\r\\n]");
    private static final String EMBEDDED_DEFAULT = "assets/tacz/custom/tacz_default_gun/";
    private static final int MAX_JSON = 128 * 1024;
    // Ingredients are counted across the player's 36 storage slots.
    private static final int MAX_INGREDIENT_COUNT = WorkbenchCrafting.STORAGE_SLOTS * 64;

    public static final int MAX_ID_LENGTH = 128;
    public static final String M107_ID = "tacz:m107";
    public static final String CONTENDER_ID = "tacz:scope_contender";
    public static final String KAR98_SCOPE_ID = "tacz:scope_98k";
    public static final String SIGHT_552_ID = "tacz:sight_552";
    public static final String SIGHT_T1_ID = "tacz:sight_t1";
    public static final String SIGHT_T2_ID = "tacz:sight_t2";
    public static final String SIGHT_1P87_ID = "tacz:sight_1p87";
    public static final String SIGHT_COYOTE_ID = "tacz:sight_coyote";
    public static final String SIGHT_OKP7_ID = "tacz:sight_okp7";
    public static final String SIGHT_SRS_02_ID = "tacz:sight_srs_02";
    public static final String SIGHT_APM4S_ID = "tacz:sight_apm4s";
    public static final String SIGHT_UH1_ID = "tacz:sight_uh1";
    public static final String ACOG_TA31_ID = "tacz:scope_acog_ta31";
    public static final String ELCAN_ID = "tacz:scope_elcan_4x";
    public static final String HAMR_ID = "tacz:scope_hamr";
    public static final String LPVO_ID = "tacz:scope_lpvo_1_6";
    public static final String VUDU_ID = "tacz:scope_vudu";
    public static final String AMG_10_ID = "tacz:scope_amg_10";
    public static final String XM157_ID = "tacz:scope_xm157";
    public static final String REAP_IR_ID = "tacz:scope_reap_ir";
    public static final String C79_ID = "tacz:scope_c79";
    public static final String QMK152_ID = "tacz:scope_qmk152";
    public static final String SCOUT_ID = "tacz:scope_standard_8x";
    public static final String MK4ERT_ID = "tacz:scope_mk4ert";
    public static final String MK5HD_ID = "tacz:scope_mk5hd";
    public static final String XL50_ID = "tacz:scope_xl50";
    public static final String RETRO_2X_ID = "tacz:scope_retro_2x";
    public static final String M1866_SCOPE_ID = "tacz:scope_1866_4x";
    public static final String SPRINGFIELD_SCOPE_ID = "tacz:scope_1873_6x";
    public static final String SIGHT_RMR_ID = "tacz:sight_rmr_dot";
    public static final String SIGHT_SRO_ID = "tacz:sight_sro_dot";
    public static final String SIGHT_ACRO_PISTOL_ID = "tacz:sight_acro_pistol";
    public static final String SIGHT_DELTAPOINT_PISTOL_ID = "tacz:sight_deltapoint_pistol";
    public static final String SIGHT_FASTFIRE_PISTOL_ID = "tacz:sight_fastfire_pistol";
    public static final String SIGHT_PK06_PISTOL_ID = "tacz:sight_pk06_pistol";
    public static final String SIGHT_INFITAC_FMP13_ID = "tacz:sight_infitac_fmp13";
    private static final Set<String> PISTOL_SIGHT_HOSTS = Set.of(GunType.CZ75_ID, GunType.HK_MK23_ID, GunType.M9A4_ID,
            GunType.P320_ID, GunType.TEC_9_ID, GunType.TIMELESS50_ID);
    private static final Set<String> MK4ERT_HOSTS = Set.of(GunType.FN_FAL_ID, GunType.HK_G3_ID, M107_ID, GunType.MK14_ID,
            GunType.RPK_ID, GunType.SCAR_H_ID, "tacz:scar_mk20", "tacz:sks_tactical", "tacz:svd",
            GunType.AI_AWP_ID, GunType.FN_EVOLYS_ID, GunType.HM50B_ID, GunType.LONETRAIL_ID, GunType.M16A4_ID,
            GunType.M700_ID, GunType.M95_ID, GunType.MRAD_ID, GunType.SPR15HB_ID);
    private static final Set<String> FACTORY_CONTENDER_HOSTS = Set.of(M107_ID, GunType.AI_AWP_ID, GunType.M700_ID,
            GunType.HM50B_ID, GunType.M95_ID, GunType.LONETRAIL_ID);
    private static final Set<String> ADDITIONAL_CONTENDER_PACK_HOSTS = Set.of(GunType.MP5A5_ID, GunType.MP7A1_ID,
            GunType.M16A4_ID, GunType.MK18_ID, GunType.MRAD_ID, GunType.SPR15HB_ID, GunType.TAURUS_500_ID,
            GunType.UMP45_ID, GunType.VECTOR45_ID);
    private static final Set<String> STANDARD_SIGHT_HOSTS = Set.of(
            "tacz:aa12", "tacz:ai_awp", "tacz:ak12", "tacz:ak47", "tacz:ak74m", "tacz:aug", "tacz:deagle_golden",
            "tacz:fn_evolys", "tacz:fn_fal", "tacz:g36k", "tacz:hcar", "tacz:hk_g3", "tacz:hk_mp5a5",
            "tacz:hk_mp7a1", "tacz:hm50b", "tacz:lonetrail", "tacz:m1014", "tacz:m107", "tacz:m16a1", "tacz:m16a4",
            "tacz:m249", "tacz:m700", "tacz:m95", "tacz:mcx_spear_lt", "tacz:mk14", "tacz:mk18", "tacz:mrad",
            "tacz:p90", "tacz:pkm", "tacz:qbz_191", "tacz:qbz_95", "tacz:qr_24", "tacz:rhino357", "tacz:rpk",
            "tacz:scar_h", "tacz:scar_l", "tacz:scar_mk20", "tacz:sks_tactical", "tacz:spas_12", "tacz:spr15hb",
            "tacz:svd", "tacz:taurus500", "tacz:ump45", "tacz:urgi", "tacz:uzi", "tacz:vector45");
    private static final Set<String> MAGNIFIED_SCOPE_HOSTS = Set.of(
            "tacz:aa12", "tacz:ai_awp", "tacz:ak12", "tacz:ak47", "tacz:ak74m", "tacz:aug", "tacz:fn_evolys",
            "tacz:fn_fal", "tacz:g36k", "tacz:hcar", "tacz:hk_g3", "tacz:hk_mp5a5", "tacz:hk_mp7a1", "tacz:hm50b",
            "tacz:lonetrail", "tacz:m107", "tacz:m16a1", "tacz:m16a4", "tacz:m249", "tacz:m700", "tacz:m95",
            "tacz:mcx_spear_lt", "tacz:mk14", "tacz:mk18", "tacz:mrad", "tacz:p90", "tacz:pkm", "tacz:qbz_191",
            "tacz:qbz_95", "tacz:qr_24", "tacz:rpk", "tacz:scar_h", "tacz:scar_l", "tacz:scar_mk20",
            "tacz:sks_tactical", "tacz:spr15hb", "tacz:svd", "tacz:taurus500", "tacz:ump45", "tacz:urgi",
            "tacz:uzi", "tacz:vector45");
    private static final Set<String> PACK_RED_DOTS = Set.of(
            SIGHT_552_ID, SIGHT_T2_ID, SIGHT_1P87_ID, SIGHT_COYOTE_ID, SIGHT_OKP7_ID, SIGHT_SRS_02_ID,
            SIGHT_APM4S_ID, SIGHT_UH1_ID, ACOG_TA31_ID, ELCAN_ID, HAMR_ID, LPVO_ID, VUDU_ID, AMG_10_ID, XM157_ID, REAP_IR_ID, C79_ID, QMK152_ID, MK4ERT_ID, MK5HD_ID, XL50_ID, SCOUT_ID, RETRO_2X_ID,
            M1866_SCOPE_ID, SPRINGFIELD_SCOPE_ID, SIGHT_RMR_ID, SIGHT_SRO_ID, SIGHT_ACRO_PISTOL_ID, SIGHT_DELTAPOINT_PISTOL_ID,
            SIGHT_FASTFIRE_PISTOL_ID, SIGHT_PK06_PISTOL_ID, SIGHT_INFITAC_FMP13_ID, SIGHT_T1_ID);
    private static final GunPackCatalog EMPTY = new GunPackCatalog(Map.of(), Map.of(), Map.of(), Map.of(), Map.of(),
            List.of(), Set.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), Map.of());

    public record Gun(String ammoId, int capacity, String bolt, List<FireMode> modes, int rpm) {
        public Gun(String ammoId, int capacity, String bolt, List<FireMode> modes) {
            this(ammoId, capacity, bolt, modes, 400);
        }
        public Gun {
            modes = List.copyOf(modes);
        }
    }

    public record Product(WorkbenchCrafting builtIn, GunType gun, AmmoType ammo, String name, Recipe recipe) {
        public String id() {
            return gun != null ? gun.packId : ammo != null ? ammo.packId : builtIn.name();
        }

        public boolean external() {
            return builtIn == null;
        }

        public String previewName() {
            String label = name + " 제작";
            return recipe.resultCount() > recipe.previewCount() ? label + " · 총 " + recipe.resultCount() + "개" : label;
        }
    }

    private final Map<String, Gun> guns;
    private final Map<String, Integer> ammo;
    private final Map<WorkbenchCrafting, Recipe> recipes;
    private final Map<String, GunType> externalGuns;
    private final Map<String, AmmoType> externalAmmo;
    private final List<Product> externalRecipes;
    private final Set<String> scopes;
    private final Map<String, Set<String>> scopeSlots;
    private final Map<String, Map<ExtendedMagazine.Part, ExtendedMagazine>> magazines;
    private final Map<String, Set<String>> stockSlots;
    private final Map<String, Set<String>> gripSlots;
    private final Map<String, Set<String>> muzzleSlots;
    private final Map<String, Set<String>> laserSlots;
    private final Map<String, Set<String>> ammoModifierSlots;

    private GunPackCatalog(Map<String, Gun> guns, Map<String, Integer> ammo, Map<WorkbenchCrafting, Recipe> recipes,
                           Map<String, GunType> externalGuns, Map<String, AmmoType> externalAmmo, List<Product> externalRecipes,
                           Set<String> scopes, Map<String, Set<String>> scopeSlots,
                           Map<String, Map<ExtendedMagazine.Part, ExtendedMagazine>> magazines, Map<String, Set<String>> stockSlots,
                           Map<String, Set<String>> gripSlots, Map<String, Set<String>> muzzleSlots,
                           Map<String, Set<String>> laserSlots, Map<String, Set<String>> ammoModifierSlots) {
        this.guns = Map.copyOf(guns);
        this.ammo = Map.copyOf(ammo);
        this.recipes = Map.copyOf(recipes);
        this.externalGuns = Map.copyOf(externalGuns);
        this.externalAmmo = Map.copyOf(externalAmmo);
        this.externalRecipes = List.copyOf(externalRecipes);
        this.scopes = Set.copyOf(scopes);
        this.scopeSlots = Map.copyOf(scopeSlots);
        this.magazines = Map.copyOf(magazines);
        this.stockSlots = Map.copyOf(stockSlots);
        this.gripSlots = Map.copyOf(gripSlots);
        this.muzzleSlots = Map.copyOf(muzzleSlots);
        this.laserSlots = Map.copyOf(laserSlots);
        this.ammoModifierSlots = Map.copyOf(ammoModifierSlots);
    }

    public static GunPackCatalog empty() {
        return EMPTY;
    }

    public GunType externalGun(String id) {
        return id == null ? null : externalGuns.get(id);
    }

    public GunType resolveGun(String id, String rules) {
        GunType type = externalGun(id);
        return type != null && type.packRules.equals(rules) ? type : null;
    }

    public AmmoType externalAmmo(String id) {
        return id == null ? null : externalAmmo.get(id);
    }

    public List<Product> externalRecipes() {
        return externalRecipes;
    }

    public static boolean supportedScope(String id) {
        return CONTENDER_ID.equals(id) || GunType.M4A1_OPTIC_ID.equals(id) || KAR98_SCOPE_ID.equals(id)
                || isPackRedDot(id);
    }

    public static boolean isPackRedDot(String id) {
        return id != null && PACK_RED_DOTS.contains(id);
    }

    public boolean knowsScope(String id) {
        return id != null && scopes.contains(id);
    }

    public boolean hasMagazineRefitSlot(GunType gun) {
        return hasMagazineSlot(gun) || ammoModifierSlots.containsKey(gun.packId);
    }

    public boolean allowsAmmoModifier(GunType gun, AmmoModifier modifier) {
        return modifier != null && ammoModifierSlots.getOrDefault(gun.packId, Set.of()).contains(modifier.id);
    }

    public boolean hasMagazineSlot(GunType gun) {
        return gun.capacity == ExtendedMagazine.baseCapacity(gun.packId) && magazines.containsKey(gun.packId);
    }

    public ExtendedMagazine extendedMagazine(GunType gun, ExtendedMagazine.Part part) {
        return part != null && hasMagazineSlot(gun) ? magazines.get(gun.packId).get(part) : null;
    }

    boolean hasPackRecipe(WorkbenchCrafting entry) {
        return recipes.containsKey(entry);
    }

    public boolean hasMuzzleSlot(GunType gun) {
        return muzzleSlots.containsKey(gun.packId);
    }

    public boolean allowsMuzzle(GunType gun, MuzzleAttachment muzzle) {
        return muzzle != null && muzzleSlots.getOrDefault(gun.packId, Set.of()).contains(muzzle.id);
    }

    public boolean hasLaserSlot(GunType gun) {
        return laserSlots.containsKey(gun.packId);
    }

    public boolean allowsLaser(GunType gun, LaserAttachment laser) {
        return laser != null && laserSlots.getOrDefault(gun.packId, Set.of()).contains(laser.id);
    }

    public boolean hasGripSlot(GunType gun) {
        return gripSlots.containsKey(gun.packId);
    }

    public boolean allowsGrip(GunType gun, Foregrip grip) {
        return grip != null && gripSlots.getOrDefault(gun.packId, Set.of()).contains(grip.id);
    }

    public boolean hasStockSlot(GunType gun) {
        return gun == GunType.M4A1 || gun == GunType.HK416D || stockSlots.containsKey(gun.packId);
    }

    public boolean allowsStock(GunType gun, RifleStock part) {
        if (part == null || !part.physical()) {
            return false;
        }
        return (gun == GunType.M4A1 && part == RifleStock.M4SS)
                || (gun == GunType.HK416D && part == RifleStock.HK_SLIM_LINE)
                || stockSlots.getOrDefault(gun.packId, Set.of()).contains(part.id);
    }

    public static boolean builtInPistolSightHost(GunType gun) {
        return gun == GunType.GLOCK_17 || gun == GunType.B93R;
    }

    public static boolean isPistolSight(String id) {
        return SIGHT_RMR_ID.equals(id) || SIGHT_SRO_ID.equals(id)
                || SIGHT_ACRO_PISTOL_ID.equals(id) || SIGHT_DELTAPOINT_PISTOL_ID.equals(id)
                || SIGHT_FASTFIRE_PISTOL_ID.equals(id) || SIGHT_PK06_PISTOL_ID.equals(id)
                || SIGHT_INFITAC_FMP13_ID.equals(id);
    }

    public boolean hasScopeSlot(GunType gun) {
        return scopeSlots.containsKey(gun.packId);
    }

    public static boolean isStandardSight(String id) {
        return GunType.M4A1_OPTIC_ID.equals(id) || SIGHT_552_ID.equals(id) || SIGHT_T2_ID.equals(id);
    }

    public static boolean usesStandardSightReticle(String id) {
        return isStandardSight(id) || SIGHT_1P87_ID.equals(id) || SIGHT_COYOTE_ID.equals(id)
                || SIGHT_OKP7_ID.equals(id) || SIGHT_SRS_02_ID.equals(id);
    }

    public static boolean usesStandardSightHosts(String id) {
        return usesStandardSightReticle(id) || SIGHT_APM4S_ID.equals(id) || SIGHT_UH1_ID.equals(id);
    }

    public static boolean isMediumScope(String id) {
        return ACOG_TA31_ID.equals(id) || C79_ID.equals(id) || QMK152_ID.equals(id) || ELCAN_ID.equals(id)
                || HAMR_ID.equals(id) || LPVO_ID.equals(id) || VUDU_ID.equals(id) || AMG_10_ID.equals(id) || XM157_ID.equals(id) || REAP_IR_ID.equals(id);
    }

    public boolean allowsScope(GunType gun, String id) {
        return id != null && scopeSlots.getOrDefault(gun.packId, Set.of()).contains(id);
    }

    public boolean factoryScope(GunType gun, String id) {
        return factoryContender(gun.packId) && CONTENDER_ID.equals(id)
                && externalRecipes.stream().anyMatch(product -> product.gun == gun && id.equals(product.recipe.defaultScope()));
    }

    private static boolean factoryContender(String id) {
        return FACTORY_CONTENDER_HOSTS.contains(id);
    }

    Product product(WorkbenchCrafting entry) {
        return new Product(entry, entry.gunType, entry.ammoType, entry.resultName, recipe(entry));
    }

    public static boolean validId(String id) {
        return id != null && id.length() <= MAX_ID_LENGTH && ID.matcher(id).matches();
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
                    + " ammo=" + catalog.ammo.size() + " active recipes=" + catalog.recipes.size()
                    + " external recipes=" + catalog.externalRecipes.size());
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
            String kind = match.group(2);
            return validId(id) && (!kind.equals(ATTACHMENT_INDEX) || supportedScope(id)
                    || RifleStock.isPhysicalId(id) || RefitPartSlot.fromId(id) != null
                    || ExtendedMagazine.Part.fromId(id) != null || AmmoModifier.fromId(id) != null)
                    ? new Resource(kind, id) : null;
        }
    }

    private static final class Inputs {
        private final Consumer<String> warning;
        // Retain null for invalid or duplicate IDs so a later file cannot supply that ID.
        private final Map<Resource, JsonObject> documents = new HashMap<>();
        private final Map<String, Set<String>> attachmentTags = new HashMap<>();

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
            boolean tag = ATTACHMENT_TAGS.equals(resource.kind);
            if (!tag && documents.containsKey(resource)) {
                documents.put(resource, null);
                warning.accept("TaCZ pack duplicate " + resource);
                return;
            }
            if (!tag) {
                documents.put(resource, null);
            }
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
                    require(json != null && reader.peek() == JsonToken.END_DOCUMENT, "expected one JSON value");
                    if (tag) {
                        require(json.isJsonArray(), "expected an attachment tag array");
                        var ids = new HashSet<String>();
                        for (var element : json.getAsJsonArray()) {
                            require(element.isJsonPrimitive() && element.getAsJsonPrimitive().isString(), "invalid tag entry");
                            String id = element.getAsString();
                            require(validId(id.startsWith("#") ? id.substring(1) : id), "invalid tag resource ID");
                            ids.add(id);
                        }
                        attachmentTags.computeIfAbsent(resource.id, ignored -> new HashSet<>()).addAll(ids);
                    } else {
                        require(json.isJsonObject(), "expected a JSON object");
                        documents.put(resource, json.getAsJsonObject());
                    }
                }
            } catch (IOException | JsonParseException | IllegalArgumentException | IllegalStateException failure) {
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
                        guns.put(resource.id, gun(resource.id, json));
                    } else if (resource.kind.equals("index/ammo")) {
                        ammo.put(resource.id, integer(json, "stack_size", 1, Integer.MAX_VALUE));
                    }
                } catch (IllegalArgumentException | IllegalStateException failure) {
                    warning.accept("TaCZ pack invalid " + resource + ": " + failure.getMessage());
                }
            });
            var externalAmmo = new HashMap<String, AmmoType>();
            ammo.forEach((id, size) -> {
                if (AmmoType.fromPackId(id) == null && size <= 64) {
                    externalAmmo.put(id, AmmoType.external(id, size));
                }
            });
            var externalGuns = new HashMap<String, GunType>();
            guns.forEach((id, definition) -> {
                boolean kar98 = Kar98Action.GUN_ID.equals(id);
                boolean manualTube = GunType.M870_ID.equals(id) || GunType.usesPreciseTubeReload(id);
                boolean manualMagazine = GunType.usesManualMagazine(id);
                boolean inventoryFed = GunType.inventoryFed(id);
                var charged = ChargedTrigger.profile(id);
                var modes = GunType.packModes(id);
                int baseCapacityLimit = Math.max(GunType.MAX_PACK_CAPACITY, GunType.openBoltMagazineCapacity(id));
                if (WorkbenchCrafting.forPackResult("gun", id) != null
                        || !definition.bolt.equals(kar98 || manualTube || manualMagazine ? "manual_action"
                                : charged != null || GunType.usesOpenBoltMagazine(id) || inventoryFed ? "open_bolt" : "closed_bolt")
                        || !definition.modes.equals(modes)
                        || definition.capacity > baseCapacityLimit
                        || definition.rpm < 1 || definition.rpm > 1200) {
                    return;
                }
                AmmoType type = AmmoType.fromPackId(definition.ammoId);
                if (type == null) {
                    type = externalAmmo.get(definition.ammoId);
                }
                if (type != null && (!documents.containsKey(new Resource("index/ammo", type.packId))
                        || Integer.valueOf(type.stackSize).equals(ammo.get(type.packId)))) {
                    if (inventoryFed) {
                        var profile = minigun(definition, type);
                        if (profile != null) {
                            externalGuns.put(id, profile);
                        }
                        return;
                    }
                    if (kar98) {
                        var timing = kar98Timing(definition, type);
                        if (timing != null) {
                            externalGuns.put(id, GunType.kar98(type, definition.rpm, timing));
                        }
                        return;
                    }
                    if (manualTube) {
                        var profile = manualTube(id, definition, type);
                        if (profile != null) {
                            externalGuns.put(id, profile);
                        }
                        return;
                    }
                    if (manualMagazine) {
                        var profile = manualMagazine(id, definition, type);
                        if (profile != null) {
                            externalGuns.put(id, profile);
                        }
                        return;
                    }
                    if (charged != null) {
                        var profile = chargedSemi(id, definition, type, charged);
                        if (profile != null) {
                            externalGuns.put(id, profile);
                        }
                        return;
                    }
                    if (GunType.isDoubleBarrel(id)) {
                        var profile = doubleBarrel(id, definition, type);
                        if (profile != null) {
                            externalGuns.put(id, profile);
                        }
                        return;
                    }
                    if (GunType.isSingleRoundMagazine(id)) {
                        var profile = singleRoundMagazine(id, definition, type);
                        if (profile != null) {
                            externalGuns.put(id, profile);
                        }
                        return;
                    }
                    if (GunType.HK_MK23_ID.equals(id)) {
                        var profile = mk23(definition, type);
                        if (profile != null) {
                            externalGuns.put(id, profile);
                        }
                        return;
                    }
                    if (!modes.equals(List.of(FireMode.SEMI))) {
                        var profile = packSelector(id, definition, type);
                        if (profile != null) {
                            externalGuns.put(id, profile);
                        }
                        return;
                    }
                    ExtendedMagazine.Timing base = externalBaseTiming(id);
                    var singleShell = M1014Reload.GUN_ID.equals(id) && "tacz:12g".equals(type.packId)
                            ? m1014Timing() : null;
                    externalGuns.put(id, GunType.external(id, type, definition.capacity, definition.rpm, base, singleShell));
                }
            });
            var magazines = new HashMap<String, Map<ExtendedMagazine.Part, ExtendedMagazine>>();
            var magazineParts = EnumSet.noneOf(ExtendedMagazine.Part.class);
            for (var id : List.of(ExtendedMagazine.GUN_ID, GunType.AK12_ID, GunType.AK74M_ID,
                    GunType.AK47_ID, GunType.G36K_ID, GunType.FN_FAL_ID, GunType.HK_G3_ID,
                    GunType.MCX_SPEAR_LT_ID, GunType.URGI_ID, GunType.QBZ_191_ID, GunType.RPK_ID,
                    GunType.SCAR_H_ID, GunType.SCAR_L_ID, GunType.MP5A5_ID, GunType.MP7A1_ID,
                    GunType.TYPE_81_ID, GunType.M16A4_ID, GunType.UMP45_ID, GunType.VECTOR45_ID,
                    GunType.CZ75_ID, GunType.QR_24_ID, GunType.HCAR_ID, GunType.SPR15HB_ID, GunType.MK18_ID,
                    GunType.AI_AWP_ID, GunType.M700_ID, GunType.HM50B_ID, GunType.M95_ID, M107_ID,
                    GunType.GOLDEN_DEAGLE_ID, GunType.P320_ID, GunType.UZI_ID, GunType.TEC_9_ID,
                    GunType.M249_ID, GunType.PKM_ID, GunType.FN_EVOLYS_ID, GunType.AA12_ID, GunType.SPAS_12_ID,
                    GunType.M1866_ID, GunType.HK_MK23_ID, M1014Reload.GUN_ID, GunType.M870_ID,
                    GunType.M1911_ID, GunType.M9A4_ID, GunType.TIMELESS50_ID,
                    GunType.GLOCK_17_ID, GunType.B93R_ID, GunType.DEAGLE_ID, GunType.M4A1_ID, GunType.HK416D_ID,
                    GunType.AUG_ID, GunType.M16A1_ID, GunType.MK14_ID, GunType.QBZ_95_ID, GunType.SKS_TACTICAL_ID)) {
                var gun = switch (id) {
                    case GunType.GLOCK_17_ID -> GunType.GLOCK_17;
                    case GunType.B93R_ID -> GunType.B93R;
                    case GunType.DEAGLE_ID -> GunType.DEAGLE;
                    case GunType.M4A1_ID -> GunType.M4A1;
                    case GunType.HK416D_ID -> GunType.HK416D;
                    default -> externalGuns.get(id);
                };
                if (gun != null && !gun.external()) {
                    var definition = guns.get(id);
                    if (definition == null || definition.capacity != gun.capacity || !"closed_bolt".equals(definition.bolt)
                            || !gun.ammoType.packId.equals(definition.ammoId) || !gun.modes.equals(definition.modes)) {
                        continue;
                    }
                }
                if (gun != null) {
                    var profiles = magazines(gun);
                    if (!profiles.isEmpty()) {
                        magazines.put(id, Map.copyOf(profiles));
                        magazineParts.addAll(profiles.keySet());
                    }
                }
            }
            var scopes = new HashSet<String>();
            for (String id : List.of(CONTENDER_ID, GunType.M4A1_OPTIC_ID, KAR98_SCOPE_ID)) {
                var index = documents.get(new Resource(ATTACHMENT_INDEX, id));
                if (index != null && new JsonPrimitive("scope").equals(index.get("type"))) {
                    scopes.add(id);
                }
            }
            var scopeSlots = new HashMap<String, Set<String>>();
            for (String gunId : externalGuns.keySet()) {
                if (!GunType.MP5A5_ID.equals(gunId) && !GunType.MP7A1_ID.equals(gunId)
                        && !GunType.M16A4_ID.equals(gunId) && !GunType.UMP45_ID.equals(gunId)
                        && !GunType.VECTOR45_ID.equals(gunId) && !GunType.CZ75_ID.equals(gunId)
                        && !GunType.QR_24_ID.equals(gunId) && !GunType.HCAR_ID.equals(gunId)
                        && !GunType.SPR15HB_ID.equals(gunId) && !GunType.MK18_ID.equals(gunId) && !GunType.HK_MK23_ID.equals(gunId)
                        && !GunType.usesManualMagazine(gunId) && !GunType.usesOpenBoltMagazine(gunId)
                        && hasScopeSlot(gunId)) {
                    scopeSlots.put(gunId, allowedScopes(gunId, scopes));
                }
            }
            var contender = documents.get(new Resource(ATTACHMENT_INDEX, CONTENDER_ID));
            if (scopes.contains(CONTENDER_ID) && hasAttachmentData(contender)) {
                for (String host : FACTORY_CONTENDER_HOSTS) {
                    addDirectScope(scopeSlots, externalGuns.keySet(), host, CONTENDER_ID);
                }
                for (String host : ADDITIONAL_CONTENDER_PACK_HOSTS) {
                    addDirectScope(scopeSlots, externalGuns.keySet(), host, CONTENDER_ID);
                }
                String deagle = GunType.DEAGLE.packId;
                if (hasScopeSlot(deagle) && allowedScopes(deagle, Set.of(CONTENDER_ID), true).contains(CONTENDER_ID)) {
                    addScope(scopeSlots, deagle, CONTENDER_ID);
                }
            }
            var redDotRecipes = new HashSet<String>();
            for (String id : PACK_RED_DOTS) {
                addPackRedDot(id, scopes, scopeSlots, externalGuns.keySet());
                if (scopeSlots.values().stream().anyMatch(allowed -> allowed.contains(id))) {
                    redDotRecipes.add(id);
                }
            }
            String exp3Id = GunType.M4A1_OPTIC_ID;
            if (scopes.contains(exp3Id)) {
                var exp3 = documents.get(new Resource(ATTACHMENT_INDEX, exp3Id));
                if (hasAttachmentData(exp3)) {
                    addStandardSight(scopeSlots, externalGuns.keySet(), exp3Id);
                } else if (exp3.has("data")) {
                    scopes.remove(exp3Id);
                }
                // Keep the index-only legacy pack format and other namespaces' existing rules.
                scopeSlots.replaceAll((gunId, allowed) -> {
                    if (!allowed.contains(exp3Id) || (scopes.contains(exp3Id)
                            && (!gunId.startsWith("tacz:") || allowedScopes(gunId, Set.of(exp3Id), true).contains(exp3Id)))) {
                        return allowed;
                    }
                    var remaining = new HashSet<>(allowed);
                    remaining.remove(exp3Id);
                    return Set.copyOf(remaining);
                });
            }
            boolean contenderRecipe = contender != null && hasAttachmentData(contender)
                    && scopeSlots.values().stream().anyMatch(allowed -> allowed.contains(CONTENDER_ID));
            var stockSlots = stockSlots(externalGuns.keySet());
            var gripSlots = gripSlots(externalGuns.keySet());
            var muzzleSlots = muzzleSlots(externalGuns.keySet());
            var laserSlots = laserSlots(externalGuns.keySet());
            var ammoModifierSlots = ammoModifierSlots(externalGuns.keySet());
            var physicalParts = new HashSet<String>();
            gripSlots.values().forEach(physicalParts::addAll);
            muzzleSlots.values().forEach(physicalParts::addAll);
            laserSlots.values().forEach(physicalParts::addAll);
            ammoModifierSlots.values().forEach(physicalParts::addAll);
            boolean mk18Stock = stockSlots.getOrDefault(GunType.MK18_ID, Set.of()).contains(GunType.MK18_STOCK_ID);
            var directStocks = new HashSet<String>();
            stockSlots.values().forEach(directStocks::addAll);
            var products = new HashMap<Resource, Product>();
            var duplicateProducts = new java.util.HashSet<Resource>();
            var recipes = new EnumMap<WorkbenchCrafting, Recipe>(WorkbenchCrafting.class);
            var ambiguous = EnumSet.noneOf(WorkbenchCrafting.class);
            documents.forEach((resource, json) -> {
                if (json == null || !resource.kind.equals("recipes")) {
                    return;
                }
                try {
                    if (!"tacz:gun_smith_table_crafting".equals(string(json, "type"))) {
                        return;
                    }
                    var result = object(json, "result");
                    String kind = string(result, "type");
                    String id = id(result, "id");
                    var part = ExtendedMagazine.Part.fromId(id);
                    boolean scopeRecipe = (KAR98_SCOPE_ID.equals(id)
                            && scopeSlots.getOrDefault(Kar98Action.GUN_ID, Set.of()).contains(id))
                            || (CONTENDER_ID.equals(id) && contenderRecipe)
                            || redDotRecipes.contains(id);
                    boolean stockRecipe = GunType.MK18_STOCK_ID.equals(id) ? mk18Stock : directStocks.contains(id);
                    if (!kind.equals("gun") && !kind.equals("ammo")
                            && !(kind.equals("attachment") && (scopeRecipe || stockRecipe || physicalParts.contains(id)
                                    || part != null && magazineParts.contains(part)))) {
                        return;
                    }
                    var entry = WorkbenchCrafting.forPackResult(kind, id);
                    if (entry != null) {
                        if (recipes.put(entry, recipe(entry, entry.gunType, entry.ammoType, json, guns, ammo)) != null) {
                            ambiguous.add(entry);
                        }
                        return;
                    }
                    GunType gun = kind.equals("gun") ? externalGuns.get(id) : null;
                    AmmoType caliber = kind.equals("ammo") ? externalAmmo.get(id) : null;
                    if (gun != null || caliber != null) {
                        var key = new Resource(kind, id);
                        var product = new Product(null, gun, caliber, id, recipe(null, gun, caliber, json, guns, ammo));
                        if (products.put(key, product) != null) {
                            duplicateProducts.add(key);
                        }
                    }
                } catch (IllegalArgumentException | IllegalStateException failure) {
                    warning.accept("TaCZ pack recipe " + resource.id + " ignored: " + failure.getMessage());
                }
            });
            for (var entry : ambiguous) {
                recipes.remove(entry);
                warning.accept("TaCZ pack has multiple recipes for " + entry.name()
                        + (entry.requiresPackRecipe() ? "; omitting this recipe" : "; using the built-in recipe"));
            }
            for (Resource key : duplicateProducts) {
                products.remove(key);
                warning.accept("TaCZ pack has multiple recipes for " + key);
            }
            var sorted = products.values().stream().sorted(Comparator.comparing(Product::id)).toList();
            return new GunPackCatalog(guns, ammo, recipes, externalGuns, externalAmmo, sorted, scopes, scopeSlots, magazines, stockSlots, gripSlots, muzzleSlots, laserSlots, ammoModifierSlots);
        }

        private boolean hasScopeSlot(String gunId) {
            return hasSlot(gunData(gunId), "scope");
        }

        private JsonObject gunData(String gunId) {
            var index = documents.get(new Resource("index/guns", gunId));
            return index == null ? null : documents.get(new Resource("data/guns", id(index, "data")));
        }

        private static boolean hasSlot(JsonObject gun, String slot) {
            return gun != null && gun.get("allow_attachment_types") instanceof JsonArray slots
                    && slots.contains(new JsonPrimitive(slot));
        }

        private ExtendedMagazine.Timing externalBaseTiming(String id) {
            try {
                return switch (id) {
                    case ExtendedMagazine.GUN_ID, GunType.GOLDEN_DEAGLE_ID, GunType.TIMELESS50_ID, GunType.SKS_TACTICAL_ID ->
                            magazineTiming(id, gunData(id), 0);
                    case GunType.P320_ID, M107_ID, GunType.M1911_ID, GunType.M9A4_ID -> selectorReloadTiming(gunData(id));
                    default -> null;
                };
            } catch (IllegalArgumentException | IllegalStateException failure) {
                return null;
            }
        }

        private Kar98Action.Timing kar98Timing(Gun definition, AmmoType ammo) {
            try {
                var gun = gunData(Kar98Action.GUN_ID);
                require(ammo.packId.equals("tacz:792x57") && ammo.stackSize == 36
                                && definition.capacity == Kar98Action.CAPACITY
                                && "tacz:kar98_gun_logic".equals(string(gun, "script")),
                        "unsupported Kar98 rules");
                var timing = object(gun, "script_param");
                return new Kar98Action.Timing(toTicks(gun, "draw_time"), toTicks(timing, "bolt_feed_time"),
                        toTicks(timing, "bolt_time"), toTicks(timing, "clip_load_feed"), toTicks(timing, "clip_load"),
                        toTicks(timing, "intro"), toTicks(timing, "loop"), toTicks(timing, "loop_feed"),
                        toTicks(timing, "ending"));
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException failure) {
                warning.accept("TaCZ pack Kar98 ignored: " + failure.getMessage());
                return null;
            }
        }

        private GunType manualTube(String id, Gun definition, AmmoType ammo) {
            try {
                var gun = gunData(id);
                boolean spas = GunType.SPAS_12_ID.equals(id);
                boolean m1866 = GunType.M1866_ID.equals(id);
                String script = m1866 ? "tacz:m1866_gun_logic" : spas ? "tacz:spas_12_gun_logic" : "tacz:m870_unload_gun_logic";
                require((m1866 ? "tacz:45acp".equals(ammo.packId) && ammo.stackSize == 60
                                : "tacz:12g".equals(ammo.packId) && ammo.stackSize == 36)
                                && definition.capacity == GunType.M870_CAPACITY && script.equals(string(gun, "script")),
                        "unsupported manual tube rules");
                var time = object(gun, "script_param");
                require(!time.has("unload_time"), "optional unload script is unsupported");
                var cycle = new GunType.CycleTiming(toTicks(time, "bolt_feed_time"), toTicks(time, "bolt_time"));
                if (m1866) {
                    require(!new JsonPrimitive(true).equals(gun.get("force_aim_exit_on_bolt"))
                                    && !new JsonPrimitive(true).equals(gun.get("force_aim_exit_on_reload")),
                            "unsupported M1866 aim rules");
                }
                if (GunType.usesPreciseTubeReload(id)) {
                    var reload = new M1014Reload.Timing(toMillis(time, "intro_empty"), toMillis(time, "intro"),
                            toMillis(time, "loop"), toMillis(time, "ending"), m1866 ? 0 : toMillis(time, "intro_empty_feed"),
                            toMillis(time, "loop_feed"), spas ? toMillis(time, "intro_empty_semi") : 0,
                            spas ? toMillis(time, "intro_empty_feed_semi") : 0,
                            m1866 ? toMillis(time, "ending_empty") : 0, m1866 ? toMillis(time, "ending_empty_feed") : 0);
                    if (m1866) {
                        var aimed = new GunType.CycleTiming(cycle.feed(), cycle.end(), toTicks(time, "bolt_feed_fast_time"),
                                toTicks(time, "bolt_fast_time"), toMillis(gun, "aim_time"));
                        return GunType.m1866(ammo, definition.rpm, toTicks(gun, "draw_time"), aimed, reload);
                    }
                    if (spas) {
                        require(cycle.feed() < cycle.end(), "unsupported SPAS-12 cycle timing");
                        var data = object(gun, "burst_data");
                        integer(data, "count", 1, 1);
                        require(new JsonPrimitive(false).equals(data.get("continuous_shoot")), "unsupported SPAS-12 burst");
                        integer(data, "bpm", 1, 1200);
                        require(toTicks(data, "min_interval") == (1200 + definition.rpm - 1) / definition.rpm,
                                "unsupported SPAS-12 mode interval");
                        return GunType.spas12(ammo, definition.rpm, toTicks(gun, "draw_time"), cycle, reload);
                    }
                    require(cycle.feed() == cycle.end(), "unsupported M1897 cycle timing");
                    return GunType.m1897(ammo, definition.rpm, toTicks(gun, "draw_time"), cycle, reload);
                }
                require(cycle.feed() < cycle.end(), "invalid M870 cycle timing");
                return GunType.m870(ammo, definition.rpm, toTicks(gun, "draw_time"), cycle, singleShellTiming(time));
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException failure) {
                warning.accept("TaCZ pack " + id + " ignored: " + failure.getMessage());
                return null;
            }
        }

        private GunType chargedSemi(String id, Gun definition, AmmoType ammo, ChargedTrigger.Profile profile) {
            try {
                var gun = gunData(id);
                boolean taurus = profile != ChargedTrigger.Profile.RHINO_357;
                boolean singleInsert = profile == ChargedTrigger.Profile.TAURUS_943;
                String ammoId = switch (profile) {
                    case RHINO_357 -> "tacz:357mag";
                    case TAURUS_500 -> "tacz:500mag";
                    case TAURUS_943 -> "tacz:22wmr";
                };
                int stackSize = switch (profile) {
                    case RHINO_357 -> 48;
                    case TAURUS_500 -> 42;
                    case TAURUS_943 -> 64;
                };
                int capacity = taurus ? GunType.openBoltMagazineCapacity(id) : GunType.RHINO_357_CAPACITY;
                int draw = toTicks(gun, "draw_time");
                require(ammoId.equals(ammo.packId) && ammo.stackSize == stackSize && definition.capacity == capacity
                                && definition.rpm == 1200 / profile.shotTicks
                                && (!taurus || draw == profile.drawTicks)
                                && (singleInsert || !gun.has("script") && (!taurus || !gun.has("script_param"))),
                        "unsupported charged SEMI rules");
                var reload = object(gun, "reload");
                require("magazine".equals(string(reload, "type"))
                                && (!taurus || !reload.has("infinite") || new JsonPrimitive(false).equals(reload.get("infinite"))),
                        "unsupported charged SEMI reload");
                var charge = object(object(gun, "charging"), "semi");
                var step = new JsonPrimitive(.1);
                var maximum = new JsonPrimitive(java.math.BigDecimal.valueOf(profile.chargeTicks, 1));
                require("auto".equals(string(charge, "type")) && step.equals(charge.get("increase_per_tick"))
                                && step.equals(charge.get("decrease_per_tick")) && maximum.equals(charge.get("max_charge"))
                                && maximum.equals(charge.get("fire_threshold"))
                                && (singleInsert ? new JsonPrimitive(.3) : maximum).equals(charge.get("decrease_on_fire"))
                                && new JsonPrimitive(false).equals(charge.get("charge_during_cooldown")),
                        "unsupported charge timing");
                var feed = object(reload, "feed");
                var ready = object(reload, "cooldown");
                var timing = new ExtendedMagazine.Timing(toTicks(feed, "tactical"), toTicks(ready, "tactical"),
                        toTicks(feed, "empty"), toTicks(ready, "empty"));
                if (singleInsert) {
                    var params = object(gun, "script_param");
                    require("tacz:taurus943_gun_logic".equals(string(gun, "script"))
                                    && new JsonPrimitive(true).equals(params.get("unload_magazine"))
                                    && integer(params, "unload_amount", 0, capacity) == capacity
                                    && toMillis(params, "unload_time") == Taurus943Reload.RETURN_TICK * 50
                                    && toMillis(params, "intro") == Taurus943Reload.INTRO_TICKS * 50
                                    && toMillis(params, "loop") == Taurus943Reload.LOOP_TICKS * 50
                                    && toMillis(params, "loop_feed") == Taurus943Reload.INSERT_TICK * 50
                                    && toMillis(params, "ending") == Taurus943Reload.END_TICKS * 50,
                            "unsupported Taurus 943 reload script");
                }
                return GunType.chargedSemi(id, ammo, capacity, draw, timing);
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException failure) {
                warning.accept("TaCZ pack " + id + " ignored: " + failure.getMessage());
                return null;
            }
        }

        private GunType manualMagazine(String id, Gun definition, AmmoType ammo) {
            try {
                var gun = gunData(id);
                boolean supported = switch (id) {
                    case GunType.AI_AWP_ID -> definition.capacity == 5 && "tacz:338".equals(ammo.packId) && ammo.stackSize == 30;
                    case GunType.M700_ID -> definition.capacity == 5 && "tacz:30_06".equals(ammo.packId) && ammo.stackSize == 36;
                    case GunType.HM50B_ID -> definition.capacity == 10 && "tacz:50bmg".equals(ammo.packId) && ammo.stackSize == 30;
                    case GunType.M95_ID -> definition.capacity == 5 && "tacz:50bmg".equals(ammo.packId) && ammo.stackSize == 30;
                    case GunType.MRAD_ID -> definition.capacity == 10 && "tacz:338".equals(ammo.packId) && ammo.stackSize == 30;
                    default -> false;
                };
                require(supported && !gun.has("script") && !gun.has("script_param"),
                        "unsupported manual magazine rules");
                var reload = object(gun, "reload");
                require("magazine".equals(string(reload, "type"))
                                && (!reload.has("infinite") || new JsonPrimitive(false).equals(reload.get("infinite"))),
                        "unsupported manual magazine reload");
                var feed = object(reload, "feed");
                var cooldown = object(reload, "cooldown");
                int end = toTicks(gun, "bolt_action_time");
                int cycleFeed = gun.has("bolt_feed_time") ? toTicks(gun, "bolt_feed_time") : end;
                return GunType.manualMagazine(id, ammo, definition.capacity, definition.rpm, toTicks(gun, "draw_time"),
                        new GunType.CycleTiming(cycleFeed, end),
                        new ExtendedMagazine.Timing(toTicks(feed, "tactical"), toTicks(cooldown, "tactical"),
                                toTicks(feed, "empty"), toTicks(cooldown, "empty")));
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException failure) {
                warning.accept("TaCZ pack " + id + " ignored: " + failure.getMessage());
                return null;
            }
        }

        private GunType minigun(Gun definition, AmmoType ammo) {
            try {
                var gun = gunData(GunType.MINIGUN_ID);
                var reload = object(gun, "reload");
                require(definition.capacity == 0 && "tacz:308".equals(ammo.packId) && ammo.stackSize == 48
                        && "inventory".equals(string(reload, "type"))
                        && (!reload.has("infinite") || new JsonPrimitive(false).equals(reload.get("infinite")))
                        && !gun.has("script") && !gun.has("script_param") && !gun.has("charging"),
                        "unsupported Minigun inventory feed");
                var heat = object(gun, "heat");
                require(integer(heat, "max", 500, 500) == 500 && integer(heat, "per_shot", 2, 2) == 2
                        && integer(heat, "cooling_multiplier", 15, 15) == 15
                        && new JsonPrimitive(3.25).equals(heat.get("inventory_cooling_per_tick"))
                        && integer(heat, "cooling_delay", 5, 5) == 5
                        && integer(heat, "over_heat_time", 2500, 2500) == 2500,
                        "unsupported Minigun heat");
                var burst = object(gun, "burst_data");
                require(new JsonPrimitive(true).equals(burst.get("continuous_shoot")), "unsupported Minigun trigger");
                return GunType.minigun(ammo, definition.rpm, toTicks(gun, "draw_time"),
                        new GunType.BurstProfile(integer(burst, "count", 6, 6), integer(burst, "bpm", 1200, 1200),
                                toTicks(burst, "min_interval"), true));
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException failure) {
                warning.accept("TaCZ pack " + GunType.MINIGUN_ID + " ignored: " + failure.getMessage());
                return null;
            }
        }

        private GunType singleRoundMagazine(String id, Gun definition, AmmoType ammo) {
            try {
                var gun = gunData(id);
                boolean expectedAmmo = switch (id) {
                    case GunType.SPRINGFIELD1873_ID -> "tacz:45_70".equals(ammo.packId) && ammo.stackSize == 48;
                    case GunType.LONETRAIL_ID -> "tacz:30_06".equals(ammo.packId) && ammo.stackSize == 36;
                    case GunType.M320_ID -> "tacz:40mm".equals(ammo.packId) && ammo.stackSize == 6;
                    case GunType.RPG7_ID -> "tacz:rpg_rocket".equals(ammo.packId) && ammo.stackSize == 6;
                    default -> false;
                };
                require(definition.capacity == 1 && expectedAmmo
                                && !gun.has("script") && !gun.has("script_param") && !gun.has("charging"),
                        "unsupported single-round magazine rules");
                var reload = object(gun, "reload");
                var feed = object(reload, "feed");
                var ready = object(reload, "cooldown");
                boolean tactical = GunType.RPG7_ID.equals(id);
                require("magazine".equals(string(reload, "type"))
                                && (!reload.has("infinite") || new JsonPrimitive(false).equals(reload.get("infinite")))
                                && feed.has("tactical") == tactical && ready.has("tactical") == tactical,
                        "unsupported single-round reload");
                int emptyFeed = toTicks(feed, "empty");
                int emptyReady = toTicks(ready, "empty");
                // The shared action rejects a full magazine before it can reach tactical timing.
                return GunType.packSelector(id, ammo, 1, definition.rpm, 0, toTicks(gun, "draw_time"),
                        new ExtendedMagazine.Timing(tactical ? toTicks(feed, "tactical") : emptyFeed,
                                tactical ? toTicks(ready, "tactical") : emptyReady, emptyFeed, emptyReady), null);
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException failure) {
                warning.accept("TaCZ pack " + id + " ignored: " + failure.getMessage());
                return null;
            }
        }

        private GunType doubleBarrel(String id, Gun definition, AmmoType ammo) {
            try {
                var gun = gunData(id);
                boolean shortModel = GunType.DB_SHORT_ID.equals(id);
                require("tacz:12g".equals(ammo.packId) && ammo.stackSize == 36
                        && definition.capacity == GunType.DOUBLE_BARREL_CAPACITY && !gun.has("charging"),
                        "unsupported double-barrel rules");
                GunType.BurstProfile burst = null;
                if (shortModel) {
                    require("tacz:db_short_gun_logic".equals(string(gun, "script")), "unsupported DB Short script");
                    var data = object(gun, "burst_data");
                    integer(data, "count", 1, 1);
                    require(new JsonPrimitive(false).equals(data.get("continuous_shoot")), "unsupported DB Short burst");
                    // The fixed script makes two immediate calls, each with one configured cycle.
                    burst = new GunType.BurstProfile(2, integer(data, "bpm", 1, 1200),
                            toTicks(data, "min_interval"), false, true);
                } else {
                    require(!gun.has("script"), "unsupported DB Long script");
                }
                return GunType.packSelector(id, ammo, definition.capacity, definition.rpm, 0,
                        toTicks(gun, "draw_time"), standardMagazineTiming(gun, 10), burst);
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException failure) {
                warning.accept("TaCZ pack " + id + " ignored: " + failure.getMessage());
                return null;
            }
        }

        private GunType mk23(Gun definition, AmmoType ammo) {
            try {
                var gun = gunData(GunType.HK_MK23_ID);
                var reload = object(gun, "reload");
                require("tacz:45acp".equals(ammo.packId) && ammo.stackSize == 60
                                && definition.capacity == GunType.HK_MK23_CAPACITY && !gun.has("charging")
                                && "tacz:hk_mk23_logic".equals(string(gun, "script"))
                                && "magazine".equals(string(reload, "type"))
                                && (!reload.has("infinite") || new JsonPrimitive(false).equals(reload.get("infinite"))),
                        "unsupported HK Mk23 rules");
                var data = object(gun, "burst_data");
                require(new JsonPrimitive(false).equals(data.get("continuous_shoot")), "unsupported HK Mk23 hold");
                var burst = new GunType.BurstProfile(integer(data, "count", 1, 1), integer(data, "bpm", 1, 1200),
                        toTicks(data, "min_interval"), false, true);
                return GunType.mk23(ammo, definition.rpm, toTicks(gun, "draw_time"),
                        mk23Reload(gun, 0, false), mk23Reload(gun, 0, true), burst);
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException failure) {
                warning.accept("TaCZ pack " + GunType.HK_MK23_ID + " ignored: " + failure.getMessage());
                return null;
            }
        }

        private static ExtendedMagazine.Timing mk23Reload(JsonObject gun, int tier, boolean burst) {
            var time = object(gun, "script_param");
            String suffix = tier == 0 ? "" : "_xmag_" + Math.min(tier, 2);
            String empty = (burst ? "empty" : "empty_pump") + suffix;
            return new ExtendedMagazine.Timing(toTicks(time, "tactical" + suffix + "_feed"),
                    toTicks(time, "tactical" + suffix + "_cooldown"),
                    toTicks(time, empty + "_feed"), toTicks(time, empty + "_cooldown"));
        }

        private GunType packSelector(String id, Gun definition, AmmoType ammo) {
            try {
                var gun = gunData(id);
                boolean repeatsBurst = GunType.packRepeatsBurst(id);
                boolean scriptedMagazine = switch (id) {
                    case GunType.AK12_ID, GunType.AK74M_ID, GunType.AK47_ID, GunType.G36K_ID,
                            GunType.FN_FAL_ID, GunType.HK_G3_ID, GunType.MCX_SPEAR_LT_ID, GunType.URGI_ID,
                            GunType.QBZ_191_ID, GunType.RPK_ID, GunType.SCAR_H_ID, GunType.SCAR_L_ID,
                            GunType.MP5A5_ID, GunType.MP7A1_ID, GunType.VECTOR45_ID,
                            GunType.HCAR_ID, GunType.SPR15HB_ID, GunType.MK18_ID, GunType.TEC_9_ID -> true;
                    default -> false;
                };
                boolean supportedProfile = switch (id) {
                    case GunType.AK12_ID, GunType.AK74M_ID ->
                            "tacz:545x39".equals(ammo.packId) && ammo.stackSize == 60 && definition.capacity == 30;
                    case GunType.AK47_ID, GunType.RPK_ID, GunType.TYPE_81_ID -> "tacz:762x39".equals(ammo.packId)
                            && ammo.stackSize == 60 && definition.capacity == (GunType.RPK_ID.equals(id) ? 40 : 30);
                    case GunType.G36K_ID, GunType.AUG_ID, GunType.URGI_ID, GunType.SCAR_L_ID, GunType.M16A4_ID, GunType.MK18_ID ->
                            ammo == AmmoType.NATO_556 && definition.capacity == 30;
                    case GunType.MCX_SPEAR_LT_ID ->
                            "tacz:300blk".equals(ammo.packId) && ammo.stackSize == 50 && definition.capacity == 30;
                    case GunType.P90_ID -> "tacz:57x28".equals(ammo.packId) && ammo.stackSize == 60 && definition.capacity == 50;
                    case GunType.QBZ_95_ID, GunType.QBZ_191_ID -> "tacz:58x42".equals(ammo.packId) && ammo.stackSize == 60 && definition.capacity == 30;
                    case GunType.M16A1_ID -> ammo == AmmoType.NATO_556 && definition.capacity == 20;
                    case GunType.MP5A5_ID -> ammo == AmmoType.NINE_MM && definition.capacity == 30;
                    case GunType.CZ75_ID -> ammo == AmmoType.NINE_MM && definition.capacity == 16;
                    case GunType.UZI_ID, GunType.TEC_9_ID -> ammo == AmmoType.NINE_MM
                            && definition.capacity == GunType.OPEN_BOLT_AUTO_CAPACITY;
                    case GunType.AA12_ID -> "tacz:12g".equals(ammo.packId) && ammo.stackSize == 36
                            && definition.capacity == GunType.AA12_CAPACITY;
                    case GunType.M249_ID -> ammo == AmmoType.NATO_556 && definition.capacity == GunType.BELT_CAPACITY;
                    case GunType.PKM_ID -> "tacz:762x54".equals(ammo.packId) && ammo.stackSize == 60
                            && definition.capacity == GunType.BELT_CAPACITY;
                    case GunType.FN_EVOLYS_ID -> "tacz:308".equals(ammo.packId) && ammo.stackSize == 48
                            && definition.capacity == GunType.BELT_CAPACITY;
                    case GunType.QR_24_ID -> "tacz:545x39".equals(ammo.packId) && ammo.stackSize == 60 && definition.capacity == 32;
                    case GunType.HCAR_ID -> "tacz:30_06".equals(ammo.packId) && ammo.stackSize == 36 && definition.capacity == 20;
                    case GunType.SPR15HB_ID -> ammo == AmmoType.NATO_556 && definition.capacity == 15;
                    case GunType.MP7A1_ID -> "tacz:46x30".equals(ammo.packId) && ammo.stackSize == 60 && definition.capacity == 20;
                    case GunType.UMP45_ID, GunType.VECTOR45_ID -> "tacz:45acp".equals(ammo.packId)
                            && ammo.stackSize == 60 && definition.capacity == (GunType.UMP45_ID.equals(id) ? 25 : 20);
                    case GunType.MK14_ID, GunType.FN_FAL_ID, GunType.HK_G3_ID, GunType.SCAR_H_ID -> "tacz:308".equals(ammo.packId)
                            && ammo.stackSize == 48 && definition.capacity == (GunType.MK14_ID.equals(id) ? 10 : 20);
                    default -> false;
                };
                require(supportedProfile && !gun.has("charging"), "unsupported selector rules");
                var timing = scriptedMagazine ? scriptedBaseMagazineTiming(id, gun)
                        : selectorReloadTiming(gun, GunType.PKM_ID.equals(id) ? 10.3 : 10);
                GunType.BurstProfile burst = null;
                if (definition.modes.contains(FireMode.BURST)) {
                    var data = object(gun, "burst_data");
                    require(new JsonPrimitive(repeatsBurst).equals(data.get("continuous_shoot")),
                            "unsupported burst input");
                    int count = switch (id) {
                        case GunType.HCAR_ID -> integer(data, "count", 1, 1);
                        case GunType.SPR15HB_ID -> integer(data, "count", 2, 2);
                        default -> integer(data, "count", 2, 8);
                    };
                    burst = new GunType.BurstProfile(count, integer(data, "bpm", 1, 1200),
                            toTicks(data, "min_interval"), repeatsBurst);
                }
                int autoRpm = definition.modes.contains(FireMode.AUTO) ? definition.rpm : 0;
                if (GunType.MK14_ID.equals(id) || GunType.FN_FAL_ID.equals(id) || GunType.HK_G3_ID.equals(id)) {
                    var auto = object(object(gun, "fire_mode_adjust"), "auto");
                    autoRpm += integer(auto, "rpm", 1 - autoRpm, 1200 - autoRpm);
                }
                int semiRpm = definition.rpm;
                if (GunType.TYPE_81_ID.equals(id) || GunType.SPR15HB_ID.equals(id)) {
                    var semi = object(object(gun, "fire_mode_adjust"), "semi");
                    semiRpm += integer(semi, "rpm", 1 - semiRpm, 1200 - semiRpm);
                }
                return GunType.packSelector(id, ammo, definition.capacity, semiRpm, autoRpm,
                        toTicks(gun, "draw_time"), timing, burst);
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException failure) {
                warning.accept("TaCZ pack " + id + " ignored: " + failure.getMessage());
                return null;
            }
        }

        private static ExtendedMagazine.Timing scriptedBaseMagazineTiming(String id, JsonObject gun) {
            var reload = object(gun, "reload");
            require(!reload.has("infinite") || new JsonPrimitive(false).equals(reload.get("infinite")),
                    "unsupported scripted magazine with infinite reload");
            var base = magazineTiming(id, gun, 0);
            // The official script checks all tier parameters before it selects the default tier.
            for (int level = 1; level <= ExtendedMagazine.LEVEL_COUNT; level++) {
                magazineTiming(id, gun, level);
            }
            return base;
        }

        private static ExtendedMagazine.Timing selectorReloadTiming(JsonObject gun) {
            return selectorReloadTiming(gun, 10);
        }

        private static ExtendedMagazine.Timing selectorReloadTiming(JsonObject gun, double maxEmptyCooldown) {
            require(!gun.has("script"), "unsupported selector reload script");
            return standardMagazineTiming(gun, maxEmptyCooldown);
        }

        private static ExtendedMagazine.Timing standardMagazineTiming(JsonObject gun, double maxEmptyCooldown) {
            var reload = object(gun, "reload");
            require("magazine".equals(string(reload, "type")), "unsupported selector reload");
            var feed = object(reload, "feed");
            var ready = object(reload, "cooldown");
            return new ExtendedMagazine.Timing(toTicks(feed, "tactical"), toTicks(ready, "tactical"),
                    toTicks(feed, "empty"), toTicks(ready, "empty", maxEmptyCooldown));
        }

        private M1014Reload.Timing m1014Timing() {
            var gun = gunData(M1014Reload.GUN_ID);
            try {
                if (!"tacz:m1014_gun_logic".equals(string(gun, "script"))) {
                    return null;
                }
                return singleShellTiming(object(gun, "script_param"));
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException failure) {
                warning.accept("TaCZ pack M1014 single-shell reload ignored: " + failure.getMessage());
                return null;
            }
        }

        private static M1014Reload.Timing singleShellTiming(JsonObject time) {
            return new M1014Reload.Timing(toTicks(time, "intro_empty"), toTicks(time, "intro"),
                    toTicks(time, "loop"), toTicks(time, "ending"), toTicks(time, "intro_empty_feed"), toTicks(time, "loop_feed"));
        }

        private Map<ExtendedMagazine.Part, ExtendedMagazine> magazines(GunType gun) {
            var profiles = new EnumMap<ExtendedMagazine.Part, ExtendedMagazine>(ExtendedMagazine.Part.class);
            if (gun.capacity != ExtendedMagazine.baseCapacity(gun.packId)) {
                return profiles;
            }
            var definition = gunData(gun.packId);
            if (!hasSlot(definition, "extended_mag")) {
                return profiles;
            }
            var parts = ExtendedMagazine.partsFor(gun.packId);
            var ids = new HashSet<String>();
            for (var part : parts) {
                ids.add(part.id);
            }
            var allowed = allowedScopes(gun.packId, ids);
            for (var part : parts) {
                var index = documents.get(new Resource(ATTACHMENT_INDEX, part.id));
                if (index == null || !allowed.contains(part.id)) {
                    continue;
                }
                try {
                    var attachment = documents.get(new Resource("data/attachments", id(index, "data")));
                    require("extended_mag".equals(string(index, "type")) && attachment != null
                                    && integer(attachment, "extended_mag_level", part.level, part.level) == part.level,
                            "invalid attachment type or level");
                    var levels = definition.get("extended_mag_ammo_amount");
                    require(levels instanceof JsonArray values && values.size() >= part.level, "missing capacity level");
                    int capacity = exactInteger(levels.getAsJsonArray().get(part.level - 1),
                            gun.capacity + 1, ExtendedMagazine.maxCapacity(gun.packId));
                    var timing = switch (gun.packId) {
                        // These stages use the gun's existing single-shell schedule.
                        case GunType.SPAS_12_ID, GunType.M1866_ID, M1014Reload.GUN_ID, GunType.M870_ID -> null;
                        case GunType.HK_MK23_ID -> mk23Reload(definition, part.level, false);
                        case GunType.AI_AWP_ID, GunType.M700_ID, GunType.HM50B_ID, GunType.M95_ID,
                                GunType.M249_ID, GunType.PKM_ID, GunType.FN_EVOLYS_ID ->
                                new ExtendedMagazine.Timing(gun.tacticalFeed, gun.tacticalReady, gun.emptyFeed, gun.emptyReady);
                        case GunType.TYPE_81_ID, GunType.M16A4_ID, GunType.UMP45_ID, GunType.CZ75_ID,
                                GunType.QR_24_ID, GunType.P320_ID, GunType.UZI_ID, GunType.AA12_ID, M107_ID,
                                GunType.M1911_ID, GunType.M9A4_ID, GunType.AUG_ID, GunType.M16A1_ID,
                                GunType.MK14_ID, GunType.QBZ_95_ID -> selectorReloadTiming(definition);
                        default -> magazineTiming(gun.packId, definition, part.level);
                    };
                    var burstTiming = GunType.HK_MK23_ID.equals(gun.packId) ? mk23Reload(definition, part.level, true) : null;
                    var profile = new ExtendedMagazine(gun.packId, part, capacity, timing, burstTiming);
                    require(profile.supports(gun), "unsupported magazine capacity");
                    profiles.put(part, profile);
                } catch (IllegalArgumentException | IllegalStateException failure) {
                    warning.accept("TaCZ pack " + gun.packId + " attachment " + part.id + " ignored: " + failure.getMessage());
                }
            }
            return profiles;
        }

        private static ExtendedMagazine.Timing magazineTiming(String id, JsonObject gun, int level) {
            require(gun != null && "tacz:xmag_reload_logic".equals(string(gun, "script"))
                    && "magazine".equals(string(object(gun, "reload"), "type")), "unsupported scripted magazine reload rules");
            var time = object(gun, "script_param");
            String suffix = level == 0 ? "" : "_xmag_" + level;
            int emptyFeed = toTicks(time, "empty" + suffix + "_feed");
            int emptyReady = toTicks(time, "empty" + suffix + "_cooldown");
            if (GunType.HCAR_ID.equals(id) && level == 3 && emptyReady < emptyFeed) {
                // xmag_reload_logic stays FEEDING until feed, then settles once and returns NOT_RELOADING.
                emptyReady = emptyFeed;
            }
            return new ExtendedMagazine.Timing(toTicks(time, "reload" + suffix + "_feed"),
                    toTicks(time, "reload" + suffix + "_cooldown"), emptyFeed, emptyReady);
        }

        private static int toMillis(JsonObject time, String key) {
            toTicks(time, key);
            return time.get(key).getAsBigDecimal().movePointRight(3).intValueExact();
        }

        private static int toTicks(JsonObject time, String key) {
            return toTicks(time, key, 10);
        }

        private static int toTicks(JsonObject time, String key, double maximum) {
            var value = time.get(key);
            require(value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber(), "invalid " + key);
            double seconds = value.getAsDouble();
            require(seconds > 0 && seconds <= maximum, "invalid " + key);
            return value.getAsBigDecimal().multiply(java.math.BigDecimal.valueOf(20))
                    .setScale(0, java.math.RoundingMode.CEILING).intValueExact();
        }

        private void addPackRedDot(String id, Set<String> scopes, Map<String, Set<String>> scopeSlots, Set<String> externalGuns) {
            var index = documents.get(new Resource(ATTACHMENT_INDEX, id));
            if (index == null || !new JsonPrimitive("scope").equals(index.get("type")) || !hasAttachmentData(index)) {
                return;
            }
            scopes.add(id);
            Set<String> sight = Set.of(id);
            if (usesStandardSightHosts(id)) {
                addStandardSight(scopeSlots, externalGuns, id);
                return;
            }
            if (isPistolSight(id)) {
                for (GunType gun : List.of(GunType.GLOCK_17, GunType.B93R)) {
                    if (hasScopeSlot(gun.packId) && allowedScopes(gun.packId, sight).contains(id)) {
                        addScope(scopeSlots, gun.packId, id);
                    }
                }
                for (String host : PISTOL_SIGHT_HOSTS) {
                    if (externalGuns.contains(host) && hasScopeSlot(host) && allowedScopes(host, sight).contains(id)) {
                        addScope(scopeSlots, host, id);
                    }
                }
                return;
            }
            if (SIGHT_T1_ID.equals(id)) {
                String deagle = GunType.DEAGLE.packId;
                for (String host : List.of(deagle, GunType.GOLDEN_DEAGLE_ID, GunType.TAURUS_500_ID)) {
                    if ((deagle.equals(host) || externalGuns.contains(host)) && hasScopeSlot(host)
                            && allowedScopes(host, sight).contains(id)) {
                        addScope(scopeSlots, host, id);
                    }
                }
                return;
            }
            if (isMediumScope(id)) {
                for (GunType gun : List.of(GunType.M4A1, GunType.HK416D)) {
                    if (hasScopeSlot(gun.packId) && allowedScopes(gun.packId, sight, true).contains(id)) {
                        addScope(scopeSlots, gun.packId, id);
                    }
                }
                for (String host : MAGNIFIED_SCOPE_HOSTS) {
                    addDirectScope(scopeSlots, externalGuns, host, id);
                }
                return;
            }
            if (MK4ERT_ID.equals(id) || MK5HD_ID.equals(id) || XL50_ID.equals(id) || SCOUT_ID.equals(id)) {
                for (String host : MK4ERT_HOSTS) {
                    addDirectScope(scopeSlots, externalGuns, host, id);
                }
                if (SCOUT_ID.equals(id)) {
                    addDirectScope(scopeSlots, externalGuns, GunType.P90_ID, id);
                }
                return;
            }
            String dedicatedHost = switch (id) {
                case RETRO_2X_ID -> GunType.M16A1_ID;
                case M1866_SCOPE_ID -> GunType.M1866_ID;
                case SPRINGFIELD_SCOPE_ID -> GunType.SPRINGFIELD1873_ID;
                default -> null;
            };
            if (dedicatedHost != null) {
                if (externalGuns.contains(dedicatedHost) && hasScopeSlot(dedicatedHost)
                        && (!RETRO_2X_ID.equals(id) || scopeSlots.getOrDefault(dedicatedHost, Set.of()).contains(GunType.M4A1_OPTIC_ID))
                        && allowedScopes(dedicatedHost, sight).contains(id)) {
                    addScope(scopeSlots, dedicatedHost, id);
                }
                return;
            }
        }

        private void addStandardSight(Map<String, Set<String>> scopeSlots, Set<String> externalGuns, String id) {
            for (GunType gun : List.of(GunType.DEAGLE, GunType.HK416D, GunType.M4A1)) {
                // M4A1's EXP3 uses its dedicated item field and exchange path.
                if (gun == GunType.M4A1 && GunType.M4A1_OPTIC_ID.equals(id)) {
                    continue;
                }
                if (hasScopeSlot(gun.packId) && allowedScopes(gun.packId, Set.of(id), true).contains(id)) {
                    addScope(scopeSlots, gun.packId, id);
                }
            }
            for (String host : STANDARD_SIGHT_HOSTS) {
                addDirectScope(scopeSlots, externalGuns, host, id);
            }
        }

        private void addDirectScope(Map<String, Set<String>> scopeSlots, Set<String> externalGuns, String host, String id) {
            if (externalGuns.contains(host) && hasScopeSlot(host) && allowedScopes(host, Set.of(id), true).contains(id)) {
                addScope(scopeSlots, host, id);
            }
        }

        private static void addScope(Map<String, Set<String>> scopeSlots, String host, String id) {
            var allowed = new HashSet<>(scopeSlots.getOrDefault(host, Set.of()));
            allowed.add(id);
            scopeSlots.put(host, Set.copyOf(allowed));
        }

        private Set<String> allowedScopes(String gunId, Set<String> scopes) {
            return allowedScopes(gunId, scopes, scopes.stream().anyMatch(GunPackCatalog::isPackRedDot));
        }

        private Set<String> allowedScopes(String gunId, Set<String> scopes, boolean directOnly) {
            int colon = gunId.indexOf(':');
            String root = gunId.substring(0, colon + 1) + "allow_attachments/" + gunId.substring(colon + 1);
            var found = new HashSet<String>();
            var visited = new HashSet<String>();
            var pending = new ArrayDeque<>(attachmentTags.getOrDefault(root, Set.of()));
            while (!pending.isEmpty() && !found.equals(scopes)) {
                String member = pending.removeFirst();
                if (member.startsWith("#")) {
                    String tag = member.substring(1);
                    String path = tag.substring(tag.indexOf(':') + 1);
                    if (visited.add(tag) && !path.startsWith("allow_attachments/")
                            && !(directOnly && path.startsWith("adapter/"))) {
                        pending.addAll(attachmentTags.getOrDefault(tag, Set.of()));
                    }
                } else if (scopes.contains(member)
                        && (!KAR98_SCOPE_ID.equals(member) || Kar98Action.GUN_ID.equals(gunId))) {
                    found.add(member);
                }
            }
            return Set.copyOf(found);
        }

        private Gun gun(String id, JsonObject index) {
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
            int capacity = GunType.inventoryFed(id) && !json.has("ammo_amount") ? 0
                    : integer(json, "ammo_amount", 1, Integer.MAX_VALUE);
            return new Gun(id(json, "ammo"), capacity,
                    string(json, "bolt"), modes, json.has("rpm") ? integer(json, "rpm", 1, Integer.MAX_VALUE) : 400);
        }

        private Map<String, Set<String>> stockSlots(Set<String> externalGuns) {
            var parts = new HashSet<String>();
            for (var part : RifleStock.values()) {
                if (part.physical() && validStock(part.id)) {
                    parts.add(part.id);
                }
            }
            var slots = new HashMap<String, Set<String>>();
            for (String host : RifleStock.DIRECT_HOSTS) {
                if (!GunType.M4A1_ID.equals(host) && !GunType.HK416D_ID.equals(host) && !externalGuns.contains(host)) {
                    continue;
                }
                var gun = gunData(host);
                if (!hasSlot(gun, "stock")) {
                    continue;
                }
                boolean builtinStock = gun.get("builtin_attachments") instanceof JsonObject builtin
                        && builtin.get("stock") instanceof JsonObject;
                if (RifleStock.usesPlainSlot(host) && builtinStock != RifleStock.hasBuiltinStockOptions(host)) {
                    continue;
                }
                var allowed = new HashSet<>(allowedScopes(host, parts, true));
                allowed.removeIf(id -> !RifleStock.fromId(id).supportsHost(host));
                if (!allowed.isEmpty()) {
                    slots.put(host, Set.copyOf(allowed));
                }
            }
            return slots;
        }

        private Map<String, Set<String>> gripSlots(Set<String> externalGuns) {
            var parts = new HashSet<String>();
            for (Foregrip grip : Foregrip.values()) {
                if (validAttachment("grip", grip.id)) {
                    parts.add(grip.id);
                }
            }
            var slots = new HashMap<String, Set<String>>();
            for (String host : Foregrip.HOSTS) {
                if ((GunType.M4A1_ID.equals(host) || GunType.HK416D_ID.equals(host) || externalGuns.contains(host))
                        && hasSlot(gunData(host), "grip")) {
                    var allowed = new HashSet<>(allowedScopes(host, parts, true));
                    allowed.removeIf(id -> !Foregrip.fromId(id).supportsHost(host));
                    if (!allowed.isEmpty()) {
                        slots.put(host, Set.copyOf(allowed));
                    }
                }
            }
            return slots;
        }

        private Map<String, Set<String>> muzzleSlots(Set<String> externalGuns) {
            var parts = new HashSet<String>();
            for (MuzzleAttachment muzzle : MuzzleAttachment.values()) {
                if (validAttachment("muzzle", muzzle.id)) {
                    parts.add(muzzle.id);
                }
            }
            var slots = new HashMap<String, Set<String>>();
            var hosts = new HashSet<>(externalGuns);
            hosts.addAll(List.of(GunType.GLOCK_17_ID, GunType.B93R_ID, GunType.DEAGLE_ID, GunType.M4A1_ID, GunType.HK416D_ID));
            for (String host : hosts) {
                if (MuzzleAttachment.hasSupportedHost(host) && hasSlot(gunData(host), "muzzle")) {
                    var allowed = new HashSet<>(allowedScopes(host, parts, true));
                    allowed.removeIf(id -> !MuzzleAttachment.fromId(id).supportsHost(host));
                    if (!allowed.isEmpty()) {
                        slots.put(host, Set.copyOf(allowed));
                    }
                }
            }
            return slots;
        }

        private Map<String, Set<String>> laserSlots(Set<String> externalGuns) {
            var parts = new HashSet<String>();
            for (LaserAttachment laser : LaserAttachment.values()) {
                if (validAttachment("laser", laser.id)) {
                    parts.add(laser.id);
                }
            }
            var slots = new HashMap<String, Set<String>>();
            var hosts = new HashSet<>(externalGuns);
            hosts.addAll(List.of(GunType.GLOCK_17_ID, GunType.DEAGLE_ID, GunType.M4A1_ID, GunType.HK416D_ID));
            for (String host : hosts) {
                if (LaserAttachment.hasSupportedHost(host) && hasSlot(gunData(host), "laser")) {
                    var allowed = new HashSet<>(allowedScopes(host, parts, true));
                    allowed.removeIf(id -> !LaserAttachment.fromId(id).supportsHost(host));
                    if (!allowed.isEmpty()) {
                        slots.put(host, Set.copyOf(allowed));
                    }
                }
            }
            return slots;
        }

        private Map<String, Set<String>> ammoModifierSlots(Set<String> externalGuns) {
            var parts = new HashSet<String>();
            for (AmmoModifier modifier : AmmoModifier.values()) {
                if (validAttachment("extended_mag", modifier.id)) {
                    parts.add(modifier.id);
                }
            }
            var hosts = new HashSet<>(externalGuns);
            hosts.addAll(List.of(GunType.GLOCK_17_ID, GunType.B93R_ID, GunType.DEAGLE_ID, GunType.M4A1_ID, GunType.HK416D_ID));
            var slots = new HashMap<String, Set<String>>();
            for (String host : AmmoModifier.HOSTS) {
                if (hosts.contains(host) && hasSlot(gunData(host), "extended_mag")) {
                    var allowed = new HashSet<>(allowedScopes(host, parts, true));
                    allowed.removeIf(id -> !AmmoModifier.fromId(id).supportsHost(host));
                    if (!allowed.isEmpty()) {
                        slots.put(host, Set.copyOf(allowed));
                    }
                }
            }
            return slots;
        }

        private boolean validStock(String stock) {
            return validAttachment("stock", stock);
        }

        private boolean validAttachment(String type, String id) {
            var index = documents.get(new Resource(ATTACHMENT_INDEX, id));
            return index != null && new JsonPrimitive(type).equals(index.get("type")) && hasAttachmentData(index);
        }

        private boolean validMk18Stock() {
            return validStock(GunType.MK18_STOCK_ID) && hasSlot(gunData(GunType.MK18_ID), "stock")
                    && allowedScopes(GunType.MK18_ID, Set.of(GunType.MK18_STOCK_ID), true)
                    .contains(GunType.MK18_STOCK_ID);
        }

        private boolean hasAttachmentData(JsonObject index) {
            return index.get("data") instanceof JsonPrimitive data && data.isString()
                    && documents.get(new Resource("data/attachments", data.getAsString())) != null;
        }

        private Recipe recipe(WorkbenchCrafting entry, GunType type, AmmoType outputAmmo, JsonObject json,
                              Map<String, Gun> guns, Map<String, Integer> ammo) {
            var result = object(json, "result");
            require(Set.of("type", "materials", "result").containsAll(json.keySet())
                    && Set.of("id", "type", "count", "group", "attachments").containsAll(result.keySet()),
                    "unsupported recipe fields");
            AmmoType caliber = type == null ? outputAmmo : type.ammoType;
            if (type != null) {
                var gun = guns.get(type.packId);
                require(!documents.containsKey(new Resource("index/guns", type.packId)) || gun != null
                        && gun.ammoId.equals(caliber.packId) && gun.capacity == type.capacity
                        && gun.bolt.equals(type.manualAction() ? "manual_action" : type.openBolt() ? "open_bolt" : "closed_bolt")
                        && gun.modes.equals(type.modes), "gun data differs from " + type.packId);
            }
            if (caliber != null) {
                require(!documents.containsKey(new Resource("index/ammo", caliber.packId))
                                || Integer.valueOf(caliber.stackSize).equals(ammo.get(caliber.packId)),
                        "ammo data differs from " + caliber.packId);
            }
            var attachments = result.has("attachments") ? object(result, "attachments") : new JsonObject();
            String stock = entry == WorkbenchCrafting.M4A1 ? GunType.M4A1_STOCK_ID
                    : entry == WorkbenchCrafting.HK416D ? GunType.HK416D_STOCK_ID : null;
            String scope = null;
            String defaultStock = null;
            if (type != null && factoryContender(type.packId)) {
                require(attachments.size() == 1 && CONTENDER_ID.equals(id(attachments, "scope")),
                        type.packId + " recipe requires its Contender scope");
                scope = id(attachments, "scope");
                var index = documents.get(new Resource(ATTACHMENT_INDEX, scope));
                // The recipe chooses the default; the original builder still validates the installation.
                require(index != null && "scope".equals(string(index, "type")) && hasScopeSlot(type.packId)
                                && allowedScopes(type.packId, Set.of(scope)).contains(scope),
                        "missing or incompatible Contender scope definition for " + type.packId);
            } else if (type != null && GunType.MK18_ID.equals(type.packId)) {
                require(attachments.size() == 1 && GunType.MK18_STOCK_ID.equals(id(attachments, "stock")),
                        "MK18 recipe requires its Militech B5 stock");
                defaultStock = id(attachments, "stock");
                require(validMk18Stock(), "missing or incompatible MK18 stock definition");
            } else {
                require(stock == null ? attachments.isEmpty() : attachments.size() == 1 && stock.equals(id(attachments, "stock")),
                        "unsupported crafted attachments");
            }
            int stackLimit = outputAmmo == null ? 1 : outputAmmo.stackSize;
            int maxCount = outputAmmo == null ? 1 : WorkbenchCrafting.STORAGE_SLOTS * stackLimit;
            int count = result.has("count") ? integer(result, "count", 1, maxCount) : 1;
            var materials = new ArrayList<Requirement>();
            var seen = EnumSet.noneOf(Material.class);
            var materialsJson = json.get("materials");
            require(materialsJson != null && materialsJson.isJsonArray(), "missing ingredients");
            var ingredients = materialsJson.getAsJsonArray();
            // Ingredients beyond the preview slots are listed on the result tooltip.
            int ingredientLimit = entry == WorkbenchCrafting.XL50 ? 8
                    : entry == WorkbenchCrafting.XM157 ? 7
                    : entry == WorkbenchCrafting.SIGHT_UH1 || entry == WorkbenchCrafting.REAP_IR ? 6
                    : WorkbenchCrafting.RESULT_SLOT + 1;
            require(!ingredients.isEmpty() && ingredients.size() <= ingredientLimit,
                    "unsupported number of ingredients");
            for (JsonElement element : ingredients) {
                var ingredient = element.getAsJsonObject();
                require(Set.of("item", "count").containsAll(ingredient.keySet()), "unsupported ingredient fields");
                Material material = material(object(ingredient, "item"), entry);
                require(material != null && seen.add(material), "unsupported or repeated ingredient");
                int countNeeded = ingredient.has("count") ? integer(ingredient, "count", 1, MAX_INGREDIENT_COUNT) : 1;
                materials.add(new Requirement(material, countNeeded));
            }
            if (entry == WorkbenchCrafting.CONTENDER_SCOPE) {
                require(materials.size() == 2 && materials.contains(new Requirement(Material.IRON, 10))
                                && materials.contains(new Requirement(Material.AMETHYST, 2)),
                        "Contender recipe requires ten iron ingots and two amethyst shards");
            }
            if (entry == WorkbenchCrafting.SIGHT_552) {
                require(materials.size() == 4 && materials.containsAll(List.of(new Requirement(Material.IRON, 12),
                                new Requirement(Material.GOLD, 5), new Requirement(Material.REDSTONE, 6),
                                new Requirement(Material.GLASS, 4))), "552 recipe differs from the official ingredients");
            }
            if (entry == WorkbenchCrafting.SIGHT_T1) {
                requireSightIngredients(entry, materials, 4, 1, 1);
            }
            if (entry == WorkbenchCrafting.SIGHT_T2) {
                requireSightIngredients(entry, materials, 6, 1, 1);
            }
            if (entry == WorkbenchCrafting.SIGHT_1P87 || entry == WorkbenchCrafting.SIGHT_COYOTE) {
                requireSightIngredients(entry, materials, 8, 4, 2);
            }
            if (entry == WorkbenchCrafting.SIGHT_OKP7) {
                requireSightIngredients(entry, materials, 4, 4, 2);
            }
            if (entry == WorkbenchCrafting.SIGHT_SRS_02 || entry == WorkbenchCrafting.SIGHT_APM4S) {
                requireSightIngredients(entry, materials, 6, 2, 2);
            }
            if (entry == WorkbenchCrafting.SIGHT_UH1) {
                require(materials.size() == 6 && materials.containsAll(List.of(new Requirement(Material.IRON, 15),
                                new Requirement(Material.GOLD, 6), new Requirement(Material.REDSTONE, 8),
                                new Requirement(Material.GLASS, 4), new Requirement(Material.OBSERVER, 2),
                                new Requirement(Material.ENDER_EYE, 1))), "UH-1 recipe differs from the official ingredients");
            }
            if (entry == WorkbenchCrafting.ACOG_TA31 || entry == WorkbenchCrafting.C79) {
                requireScopeIngredients(entry, materials, 10, 3, 8);
            }
            if (entry == WorkbenchCrafting.QMK152) {
                requireScopeIngredients(entry, materials, 12, 8, 10);
            }
            if (entry == WorkbenchCrafting.ELCAN) {
                requireScopeIngredients(entry, materials, 16, 5, 10);
            }
            if (entry == WorkbenchCrafting.HAMR) {
                requireScopeIngredients(entry, materials, 18, 4, 10);
            }
            if (entry == WorkbenchCrafting.LPVO || entry == WorkbenchCrafting.VUDU) {
                require(materials.size() == 4 && materials.containsAll(List.of(new Requirement(Material.IRON, 14),
                        new Requirement(Material.AMETHYST, 4), new Requirement(Material.GLOWSTONE_DUST, 8),
                        new Requirement(Material.REDSTONE, 6))), entry.resultName + " recipe differs from the official ingredients");
            }
            if (entry == WorkbenchCrafting.MK4ERT || entry == WorkbenchCrafting.SCOUT
                    || entry == WorkbenchCrafting.MK5HD || entry == WorkbenchCrafting.AMG_10) {
                int iron = switch (entry) {
                    case MK5HD -> 24;
                    case SCOUT, AMG_10 -> 18;
                    default -> 16;
                };
                int amethyst = entry == WorkbenchCrafting.MK5HD ? 10 : 8;
                require(materials.size() == 4 && materials.containsAll(List.of(new Requirement(Material.IRON, iron),
                                new Requirement(Material.AMETHYST, amethyst), new Requirement(Material.GLOWSTONE_DUST, 8),
                                new Requirement(Material.REDSTONE, 8))), entry.resultName + " recipe differs from the official ingredients");
            }
            if (entry == WorkbenchCrafting.RETRO_2X) {
                require(materials.size() == 2 && materials.containsAll(List.of(new Requirement(Material.IRON, 8),
                                new Requirement(Material.AMETHYST, 1))), "Retro 2X recipe differs from the official ingredients");
            }
            if (entry == WorkbenchCrafting.REAP_IR) {
                require(materials.size() == 6 && materials.containsAll(List.of(new Requirement(Material.IRON, 16),
                        new Requirement(Material.COPPER, 12), new Requirement(Material.AMETHYST, 3),
                        new Requirement(Material.REDSTONE, 16), new Requirement(Material.GLOWSTONE_DUST, 12),
                        new Requirement(Material.SHROOMLIGHT, 6))), "REAP-IR recipe differs from the official ingredients");
            }
            if (entry == WorkbenchCrafting.XM157) {
                require(materials.size() == 7 && materials.containsAll(List.of(new Requirement(Material.IRON, 24),
                        new Requirement(Material.AMETHYST, 12), new Requirement(Material.GLOWSTONE_DUST, 8),
                        new Requirement(Material.REDSTONE, 16), new Requirement(Material.DIAMOND, 3),
                        new Requirement(Material.OBSERVER, 2), new Requirement(Material.ENDER_EYE, 1))),
                        "XM157 recipe differs from the official ingredients");
            }
            if (entry == WorkbenchCrafting.XL50) {
                require(materials.size() == 8 && materials.containsAll(List.of(new Requirement(Material.IRON, 24),
                        new Requirement(Material.COPPER, 16), new Requirement(Material.AMETHYST, 12),
                        new Requirement(Material.REDSTONE, 24), new Requirement(Material.GLOWSTONE_DUST, 16),
                        new Requirement(Material.SHROOMLIGHT, 8), new Requirement(Material.OBSERVER, 2),
                        new Requirement(Material.ENDER_EYE, 1))), "XL50 recipe differs from the official ingredients");
            }
            if (entry == WorkbenchCrafting.M1866_SCOPE || entry == WorkbenchCrafting.SPRINGFIELD_SCOPE) {
                require(materials.size() == 3 && materials.containsAll(List.of(new Requirement(Material.COPPER, 16),
                                new Requirement(Material.IRON, 4), new Requirement(Material.GLASS, 4))),
                        entry.resultName + " recipe differs from the official ingredients");
            }
            if (entry == WorkbenchCrafting.SIGHT_INFITAC_FMP13) {
                require(materials.size() == 5 && materials.containsAll(List.of(new Requirement(Material.IRON, 6),
                                new Requirement(Material.AMETHYST, 2), new Requirement(Material.REDSTONE, 8),
                                new Requirement(Material.GLOWSTONE_DUST, 6), new Requirement(Material.SHROOMLIGHT, 4))),
                        "InfiTac FMP13 recipe differs from the official ingredients");
            } else if (entry != null && isPistolSight(entry.packScopeId())) {
                require(materials.size() == 2 && materials.containsAll(List.of(new Requirement(Material.IRON, 4),
                                new Requirement(Material.REDSTONE, 1))),
                        entry.resultName + " recipe differs from the official ingredients");
            }
            return new Recipe(materials, count, stackLimit, scope, defaultStock);
        }
    }

    private static void requireScopeIngredients(WorkbenchCrafting entry, List<Requirement> materials,
                                                int iron, int amethyst, int redstone) {
        require(materials.size() == 3 && materials.containsAll(List.of(new Requirement(Material.IRON, iron),
                        new Requirement(Material.AMETHYST, amethyst), new Requirement(Material.REDSTONE, redstone))),
                entry.resultName + " recipe differs from the official ingredients");
    }

    private static void requireSightIngredients(WorkbenchCrafting entry, List<Requirement> materials,
                                                int iron, int redstone, int glass) {
        require(materials.size() == 3 && materials.containsAll(List.of(new Requirement(Material.IRON, iron),
                        new Requirement(Material.REDSTONE, redstone), new Requirement(Material.GLASS, glass))),
                entry.resultName + " recipe differs from the official ingredients");
    }

    private static boolean supportsGlowstone(WorkbenchCrafting entry) {
        return entry == WorkbenchCrafting.MK4ERT || entry == WorkbenchCrafting.MK5HD || entry == WorkbenchCrafting.SCOUT
                || entry == WorkbenchCrafting.SIGHT_INFITAC_FMP13 || entry == WorkbenchCrafting.XL50
                || entry == WorkbenchCrafting.LPVO || entry == WorkbenchCrafting.VUDU || entry == WorkbenchCrafting.AMG_10 || entry == WorkbenchCrafting.XM157 || entry == WorkbenchCrafting.REAP_IR;
    }

    private static Material material(JsonObject value, WorkbenchCrafting entry) {
        if (value == null || value.size() != 1) {
            return null;
        }
        if (value.has("item")) {
            Material material = Material.of(id(value, "item"));
            if (material == Material.END_CRYSTAL) {
                return entry == WorkbenchCrafting.AMMO_MOD_HE ? material : null;
            }
            if (material == Material.COPPER_BLOCK) {
                return entry == WorkbenchCrafting.AMMO_MOD_SLUG ? material : null;
            }
            if (material == Material.BLAZE_POWDER) {
                return entry == WorkbenchCrafting.AMMO_MOD_OVERPRESSURE_RECOIL ? material : null;
            }
            if (material == Material.CRYING_OBSIDIAN || material == Material.FIRE_CHARGE) {
                return entry != null && entry.ammoModifier() != null ? material : null;
            }
            if (material == Material.OBSERVER || material == Material.ENDER_EYE) {
                return entry == WorkbenchCrafting.SIGHT_UH1 || entry == WorkbenchCrafting.XL50
                        || entry == WorkbenchCrafting.XM157 ? material : null;
            }
            if (material == Material.GLOWSTONE_DUST) {
                return supportsGlowstone(entry) ? material : null;
            }
            if (material == Material.SHROOMLIGHT) {
                return entry == WorkbenchCrafting.SIGHT_INFITAC_FMP13 || entry == WorkbenchCrafting.XL50
                        || entry == WorkbenchCrafting.REAP_IR ? material : null;
            }
            return material == Material.GLASS ? null : material;
        }
        if (!value.has("tag")) {
            return null;
        }
        boolean redDotRecipe = entry != null && isPackRedDot(entry.packScopeId());
        return switch (id(value, "tag")) {
            case "forge:dusts/redstone" -> redDotRecipe || entry == WorkbenchCrafting.SHOTGUN_SILENCER
                    || entry == WorkbenchCrafting.MIRAGE || entry == WorkbenchCrafting.PTILOPSIS
                    || entry == WorkbenchCrafting.PHANTOM_S1 || entry == WorkbenchCrafting.URSUS
                    || entry == WorkbenchCrafting.KNIGHT_QD || entry == WorkbenchCrafting.SOCOM_RC1
                    || entry == WorkbenchCrafting.VULTURE || entry == WorkbenchCrafting.TIMELESS50_BRAKE
                    || (entry != null && entry.laserPart() != null)
                    ? Material.REDSTONE : null;
            case "minecraft:wool" -> entry == WorkbenchCrafting.WRAITH ? Material.WOOL : null;
            case "forge:dusts/glowstone" -> supportsGlowstone(entry) ? Material.GLOWSTONE_DUST : null;
            case "forge:glass" -> redDotRecipe ? Material.GLASS : null;
            case "forge:ingots/iron" -> Material.IRON;
            case "forge:nuggets/iron" -> Material.IRON_NUGGET;
            case "forge:ingots/gold" -> Material.GOLD;
            case "forge:ingots/netherite" -> Material.NETHERITE;
            case "forge:ingots/copper" -> Material.COPPER;
            case "forge:gems/lapis" -> Material.LAPIS;
            case "forge:gems/diamond" -> Material.DIAMOND;
            case "forge:gems/quartz" -> Material.QUARTZ;
            case "forge:gems/amethyst" -> Material.AMETHYST;
            case "forge:rods/blaze" -> Material.BLAZE_ROD;
            case "forge:gunpowder" -> Material.GUNPOWDER;
            case "forge:leather" -> Material.LEATHER;
            case "minecraft:logs" -> Material.LOG;
            case "minecraft:planks" -> Material.PLANK;
            case "forge:rods/wooden" -> Material.STICK;
            default -> null;
        };
    }

    private static int integer(JsonObject json, String key, int min, int max) {
        var value = json.get(key);
        require(value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber(), "expected integer " + key);
        return exactInteger(value, min, max);
    }

    private static int exactInteger(JsonElement value, int min, int max) {
        require(value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber(), "expected a number");
        try {
            int number = value.getAsBigDecimal().intValueExact();
            if (number >= min && number <= max) {
                return number;
            }
        } catch (ArithmeticException ignored) {
            // Rejected below along with integers outside the supported range.
        }
        throw new IllegalArgumentException("expected integer between " + min + " and " + max);
    }

    private static String id(JsonObject json, String key) {
        String value = string(json, key);
        require(validId(value), "invalid resource ID " + key);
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
