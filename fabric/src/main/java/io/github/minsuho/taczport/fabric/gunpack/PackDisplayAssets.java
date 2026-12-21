package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.minsuho.taczport.gun.ConfirmedDryFire;
import com.mojang.blaze3d.platform.NativeImage;
import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.FireMode;
import io.github.minsuho.taczport.gun.AmmoModifier;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RifleStock;
import io.github.minsuho.taczport.gun.Foregrip;
import io.github.minsuho.taczport.gun.LaserAttachment;
import io.github.minsuho.taczport.gun.MuzzleAttachment;
import io.github.minsuho.taczport.gun.RefitPartSlot;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender.LoadedAttachment;
import io.github.minsuho.taczport.fabric.gunpack.GlockPackRender.LoadedOptic;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;

final class PackDisplayAssets {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final String OFFICIAL = "/assets/tacz/custom/tacz_default_gun";
    private static final int PENDING_PER_KIND = 2;
    private static final int MODEL_LIMIT = 48;
    private static final int ICON_LIMIT = 160;
    private static final int HUD_SOURCE_LIMIT = 2048;
    private static final int HUD_TEXTURE_LIMIT = 192;
    private static final Asset HUD_SEMI = sharedHudAsset("fire_mode_semi");
    private static final Asset HUD_AUTO = sharedHudAsset("fire_mode_auto");
    private static final Asset HUD_BURST = sharedHudAsset("fire_mode_burst");
    private static final Asset HUD_HEAT_BASE = sharedHudAsset("heat_base");
    private static final Asset DEFAULT_CROSSHAIR = crosshairAsset(HudCrosshair.DOT_1);
    private static final Asset HUD_HIT_MARKER = new Asset(new Entry("tacz:crosshair/hit/hit_marker", Kind.HUD_SHARED),
            false, null);
    private static final List<Asset> SHARED_HUD =
            List.of(HUD_SEMI, HUD_AUTO, HUD_BURST, HUD_HEAT_BASE, HUD_HIT_MARKER);
    private static final Map<Asset, CompletableFuture<Decoded>> PENDING = new LinkedHashMap<>();
    private static final Map<Asset, Slot> LOADED = new LinkedHashMap<>(16, .75f, true);
    private static final Set<Asset> MISSING = new HashSet<>();
    private static final AtomicLong CATALOG_GENERATION = new AtomicLong();
    private static CompletableFuture<Catalog> catalog = CompletableFuture.completedFuture(Catalog.EMPTY);
    private static volatile Path directory;
    private static int models;
    private static int icons;
    private static long frame;

    private PackDisplayAssets() {
    }

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(PackDisplayAssets::upload);
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                Identifier.parse("taczport:local_display"), (resources, prepare, barrier, apply) -> {
                    Path root = directory;
                    if (root == null) {
                        return barrier.wait(null);
                    }
                    long generation = CATALOG_GENERATION.incrementAndGet();
                    return CompletableFuture.supplyAsync(() -> discover(root), prepare)
                            .thenCompose(barrier::wait)
                            .thenAcceptAsync(reloaded -> {
                                if (generation == CATALOG_GENERATION.get() && root.equals(directory)) {
                                    clearAssets(Minecraft.getInstance());
                                    catalog = CompletableFuture.completedFuture(reloaded);
                                }
                            }, apply);
                });
    }

    static void start(Path directory) {
        CATALOG_GENERATION.incrementAndGet();
        PackDisplayAssets.directory = directory;
        catalog = CompletableFuture.supplyAsync(() -> discover(directory));
    }

    static String ownerHudGunName(String id, Component storedName, String language) {
        var name = catalog.getNow(Catalog.EMPTY).names.get(id);
        // The factory's literal and a rename to the exact same component are indistinguishable.
        if (name == null || (storedName != null && !name.factoryName.equals(storedName))) {
            return null;
        }
        return name.translations.getOrDefault(language, name.translations.get("en_us"));
    }

    static Identifier icon(String id, boolean ammo) {
        var asset = find(new Asset(new Entry(id, ammo ? Kind.AMMO : Kind.GUN), false, null), null);
        return asset == null ? null : asset.textureId;
    }

    static GunPackIcons.HudIcons hud(String id, FireMode mode, boolean empty) {
        var gun = catalog.getNow(Catalog.EMPTY).hudGuns.get(id);
        Identifier alternate = gun == null || !empty ? null : hudTexture(gun.empty);
        Identifier weapon = alternate != null || gun == null ? alternate : hudTexture(gun.normal);
        Identifier ammo = gun == null ? null : hudTexture(gun.ammo);
        Identifier modeIcon = hudTexture(switch (mode) {
            case SEMI -> HUD_SEMI;
            case AUTO -> HUD_AUTO;
            case BURST -> HUD_BURST;
            case null -> null;
        });
        return weapon == null && ammo == null && modeIcon == null ? null
                : new GunPackIcons.HudIcons(weapon, ammo, modeIcon, empty && alternate == null);
    }

    static boolean hudUsesPercent(String id) {
        var gun = catalog.getNow(Catalog.EMPTY).hudGuns.get(id);
        return gun != null && gun.percent;
    }

    static boolean hudKeepsCrosshairWhenAimed(String id) {
        var gun = catalog.getNow(Catalog.EMPTY).hudGuns.get(id);
        return gun != null && gun.showCrosshair;
    }

    static boolean hidesHudCrosshair() {
        return catalog.getNow(Catalog.EMPTY).crosshair == null;
    }

    static Identifier crosshair() {
        return hudTexture(catalog.getNow(Catalog.EMPTY).crosshair);
    }

    private static Asset crosshairAsset(HudCrosshair choice) {
        return choice == HudCrosshair.EMPTY ? null : new Asset(new Entry(choice.textureId(), Kind.HUD_SHARED), false, null);
    }

    static Identifier hitMarker() {
        return hudTexture(HUD_HIT_MARKER);
    }

    static Identifier heatBase() {
        return hudTexture(HUD_HEAT_BASE);
    }

    private static Asset sharedHudAsset(String name) {
        return new Asset(new Entry("tacz:hud/" + name, Kind.HUD_SHARED), false, null);
    }

    private static Identifier hudTexture(Asset asset) {
        var loaded = asset == null ? null : find(asset, null);
        return loaded == null ? null : loaded.textureId;
    }

    static InspectAudio.Sound dryFire(String id) {
        return catalog.getNow(Catalog.EMPTY).drySounds.get(id);
    }

    static ViewRecoilTrack.Profile viewRecoil(String id) {
        var gun = catalog.getNow(Catalog.EMPTY).hudGuns.get(id);
        return gun == null ? null : gun.recoil;
    }

    static AttachmentStats.Scale recoilAttachments(String id, ItemStack stack) {
        var current = catalog.getNow(Catalog.EMPTY);
        var gun = current.hudGuns.get(id);
        return equippedStats(current, gun, id, stack);
    }

    static float aimSeconds(String id, ItemStack stack, float fallback) {
        var current = catalog.getNow(Catalog.EMPTY);
        var gun = current.hudGuns.get(id);
        float base = gun != null && Float.isFinite(gun.aimSeconds) ? gun.aimSeconds : fallback;
        return equippedStats(current, gun, id, stack).aimSeconds(base);
    }

    private static EquippedStats cachedStats;

    private static AttachmentStats.Scale equippedStats(Catalog current, HudGun gun, String id, ItemStack stack) {
        if (gun == null) {
            return AttachmentStats.Scale.NEUTRAL;
        }
        var data = stack.get(DataComponents.CUSTOM_DATA);
        var previous = cachedStats;
        if (previous != null && previous.catalog == current && previous.data == data && previous.gun.equals(id)) {
            return previous.stats;
        }
        var stats = gun.attachmentRules.apply(id, data, current.attachmentParts);
        cachedStats = new EquippedStats(current, data, id, stats);
        return stats;
    }

    private static final Asset MINIGUN_MODEL = new Asset(new Entry(GunType.MINIGUN_ID, Kind.GUN), true, null);

    static Loaded cachedMinigun() {
        var slot = LOADED.get(MINIGUN_MODEL);
        if (slot == null) {
            return null;
        }
        slot.usedFrame = frame;
        return slot.loaded;
    }

    static Loaded model(String id) {
        return find(new Asset(new Entry(id, Kind.GUN), true, null), null);
    }

    static Loaded held(String id, boolean ammo) {
        return find(new Asset(new Entry(id, ammo ? Kind.AMMO : Kind.ATTACHMENT), true, null, true), null);
    }

    static void loadShell(String id, GunPackModel gun) {
        var source = catalog.getNow(Catalog.EMPTY).sources.get(new Entry(id, Kind.GUN));
        if (source == null) {
            return;
        }
        try {
            if (source.archiveRoot == null) {
                GunPackShellRender.loadPack(Minecraft.getInstance(), source.file, id, gun);
            } else {
                try (var archive = FileSystems.newFileSystem(source.file, Map.of())) {
                    GunPackShellRender.loadPack(Minecraft.getInstance(), archive.getPath(source.archiveRoot), id, gun);
                }
            }
        } catch (IOException | RuntimeException failure) {
            LOGGER.warn("Could not open local TaCZ shell resources for {}: {}", id, failure.toString());
        }
    }

    static Identifier scopeIcon(String id) {
        var asset = find(new Asset(new Entry(id, Kind.ATTACHMENT), false, null), null);
        return asset == null ? null : asset.textureId;
    }

    static LoadedOptic scope(String gunId, String scopeId, GunPackModel gun) {
        var asset = find(new Asset(new Entry(scopeId, Kind.ATTACHMENT), true, gunId), gun);
        return asset == null ? null : asset.optic;
    }

    static LoadedAttachment muzzle(String gunId, MuzzleAttachment part, GunPackModel gun) {
        if (part != null && part.supportsHost(gunId)) {
            var asset = find(new Asset(new Entry(part.id, Kind.ATTACHMENT), true, gunId), gun);
            if (asset != null) {
                return asset.attachment;
            }
            if (part.id.equals(gun.displayMuzzle())) {
                return null;
            }
        }
        if (gun.displayMuzzle() == null) {
            return null;
        }
        var asset = find(new Asset(new Entry(gun.displayMuzzle(), Kind.ATTACHMENT), true, gunId), gun);
        return asset == null ? null : asset.attachment;
    }

    static LoadedAttachment laser(String gunId, LaserAttachment part, GunPackModel gun) {
        if (part == null || !part.supportsHost(gunId)) {
            return null;
        }
        var asset = find(new Asset(new Entry(part.id, Kind.ATTACHMENT), true, gunId), gun);
        return asset == null ? null : asset.attachment;
    }

    static LoadedAttachment grip(String gunId, Foregrip part, GunPackModel gun) {
        if (part == null || !part.supportsHost(gunId)) {
            return null;
        }
        var asset = find(new Asset(new Entry(part.id, Kind.ATTACHMENT), true, gunId), gun);
        return asset == null ? null : asset.attachment;
    }

    static LoadedAttachment stock(String gunId, RifleStock part, GunPackModel gun) {
        if (part != null && part.physical()) {
            var asset = find(new Asset(new Entry(part.id, Kind.ATTACHMENT), true, gunId), gun);
            if (asset != null || part.id.equals(gun.displayStock())) {
                return asset == null ? null : asset.attachment;
            }
        }
        if (gun.displayStock() == null) {
            return null;
        }
        var fallback = find(new Asset(new Entry(gun.displayStock(), Kind.ATTACHMENT), true, gunId), gun);
        return fallback == null ? null : fallback.attachment;
    }

    private static Loaded find(Asset asset, GunPackModel mount) {
        var slot = LOADED.get(asset);
        if (slot != null) {
            slot.usedFrame = frame;
            return slot.loaded;
        }
        if (!PENDING.containsKey(asset) && !MISSING.contains(asset)
                && PENDING.keySet().stream().filter(pending -> pending.model == asset.model).count() < PENDING_PER_KIND) {
            Source source = catalog.getNow(Catalog.EMPTY).sources.get(asset.entry);
            if (source != null) {
                PENDING.put(asset, CompletableFuture.supplyAsync(() -> decode(source, asset, mount)));
            }
        }
        return null;
    }

    static void endFrame() {
        frame++;
    }

    private static void upload(Minecraft client) {
        // Client ticks run before extraction and submission. Keep the current and last submitted frames' slots.
        int uploaded = 0;
        for (var it = PENDING.entrySet().iterator(); it.hasNext() && uploaded < 2; ) {
            var next = it.next();
            if (!next.getValue().isDone()) {
                continue;
            }
            Asset asset = next.getKey();
            Decoded decoded = next.getValue().getNow(null);
            if (decoded == null) {
                it.remove();
                MISSING.add(asset);
                continue;
            }
            boolean full = asset.model ? models >= MODEL_LIMIT : icons >= ICON_LIMIT;
            Asset victim = full ? evictionCandidate(asset.model) : null;
            if (full && victim == null) {
                continue;
            }
            it.remove();
            uploaded++;
            try (var image = decoded.image) {
                String prefix = asset.model ? "model" : asset.entry.kind.folder + " icon";
                // Reuse slot identifiers so Minecraft's memoized RenderTypes are bounded too.
                int index = victim == null ? (asset.model ? models : icons) : LOADED.get(victim).index;
                var textureId = Identifier.fromNamespaceAndPath("taczport",
                        "pack/" + (asset.model ? "model" : "icon") + "/" + index);
                var texture = TextureResources.from2dImage(() -> "TaCZ " + asset.entry.id, image);
                try {
                    client.getTextureManager().registerProvider(textureId, new ExternalTextureProvider(texture));
                } catch (RuntimeException failure) {
                    texture.close();
                    throw failure;
                }
                if (victim != null) {
                    // ExternalTextureProvider does not own the TextureResources it was given.
                    LOADED.remove(victim).loaded.texture.close();
                } else if (asset.model) {
                    models++;
                } else {
                    icons++;
                }
                var optic = decoded.optic == null ? null : new LoadedOptic(decoded.optic, textureId, texture);
                var attachment = decoded.attachment == null ? null : new LoadedAttachment(decoded.attachment, textureId, texture);
                LOADED.put(asset, new Slot(index, new Loaded(decoded.model, textureId, texture, optic, attachment, decoded.held), frame));
                if (optic != null) {
                    LOGGER.info("Loaded local TaCZ {} on scope_pos; ADS zoom={}, model FOV={}",
                            asset.entry.id, optic.model().zoom(), optic.model().modelFov());
                }
                LOGGER.debug("Loaded TaCZ pack {} {} into {}", prefix, asset.entry.id, textureId);
            } catch (RuntimeException failure) {
                MISSING.add(asset);
                LOGGER.warn("Could not register TaCZ pack asset {}: {}", asset, failure.toString());
            }
        }
    }

    private static Asset evictionCandidate(boolean model) {
        for (var entry : LOADED.entrySet()) {
            if (entry.getKey().model == model && entry.getValue().usedFrame < frame - 1) {
                return entry.getKey();
            }
        }
        return null;
    }

    static void close(Minecraft client) {
        CATALOG_GENERATION.incrementAndGet();
        directory = null;
        catalog = CompletableFuture.completedFuture(Catalog.EMPTY);
        clearAssets(client);
    }

    private static void clearAssets(Minecraft client) {
        for (var pending : PENDING.values()) {
            pending.thenAccept(decoded -> {
                if (decoded != null) {
                    decoded.image.close();
                }
            });
        }
        PENDING.clear();
        LOADED.values().forEach(slot -> {
            client.getTextureManager().release(slot.loaded.textureId);
            slot.loaded.texture.close();
        });
        LOADED.clear();
        MISSING.clear();
        models = 0;
        icons = 0;
        frame = 0;
    }

    private static Catalog discover(Path directory) {
        var entries = new HashMap<Entry, Source>();
        var duplicates = new HashSet<Entry>();
        var names = new HashMap<String, GunNames>();
        var hudGuns = new HashMap<String, HudGun>();
        var drySounds = new HashMap<String, InspectAudio.Sound>();
        var attachmentParts = new HashMap<String, AttachmentStats.Definition>();
        Path config = directory.resolve("../../tacz-client.toml").normalize(); // config/taczport/gunpack
        var crosshair = crosshairAsset(HudCrosshair.read(config));
        if (Files.isDirectory(directory)) {
            try {
                scan(directory.toRealPath(), new Source(directory, null), entries, duplicates, names, hudGuns, drySounds, attachmentParts, crosshair);
            } catch (IOException | UncheckedIOException failure) {
                LOGGER.warn("Could not index TaCZ display directory: {}", failure.toString());
            }
        }
        Path archives = directory.resolveSibling("gunpack-zips");
        if (!Files.isDirectory(archives)) {
            return new Catalog(Map.copyOf(entries), Map.copyOf(names), Map.copyOf(hudGuns), Map.copyOf(drySounds),
                    Map.copyOf(attachmentParts), crosshair);
        }
        try (var children = Files.list(archives)) {
            for (Path file : children.filter(Files::isRegularFile).sorted().toList()) {
                if (!file.toString().endsWith(".zip") && !file.toString().endsWith(".jar")) {
                    continue;
                }
                try (var archive = FileSystems.newFileSystem(file, Map.of())) {
                    for (String root : new String[]{"/", OFFICIAL}) {
                        scan(archive.getPath(root), new Source(file, root), entries, duplicates, names, hudGuns, drySounds, attachmentParts, crosshair);
                    }
                } catch (IOException | RuntimeException failure) {
                    LOGGER.warn("Could not index TaCZ display archive {}: {}", file.getFileName(), failure.toString());
                }
            }
        } catch (IOException | UncheckedIOException failure) {
            LOGGER.warn("Could not index TaCZ display archive directory: {}", failure.toString());
        }
        return new Catalog(Map.copyOf(entries), Map.copyOf(names), Map.copyOf(hudGuns), Map.copyOf(drySounds),
                Map.copyOf(attachmentParts), crosshair);
    }

    private static void scan(Path root, Source source, Map<Entry, Source> entries, Set<Entry> duplicates,
                             Map<String, GunNames> names, Map<String, HudGun> hudGuns,
                             Map<String, InspectAudio.Sound> drySounds, Map<String, AttachmentStats.Definition> attachmentParts,
                             Asset crosshair) throws IOException {
        if (crosshair != null) {
            indexSharedHud(root, source, entries, crosshair);
        }
        for (var asset : SHARED_HUD) {
            indexSharedHud(root, source, entries, asset);
        }
        Path data = root.resolve("data");
        if (!Files.isDirectory(data)) {
            return;
        }
        var languages = new HashMap<String, Map<String, JsonObject>>();
        var sounds = new InspectAudio.Sounds(root);
        try (var files = Files.walk(data)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                Path path = data.relativize(file);
                if (path.getNameCount() < 4 || !path.getName(1).toString().equals("index")) {
                    continue;
                }
                String kind = path.getName(2).toString();
                String name = path.subpath(3, path.getNameCount()).toString().replace('\\', '/');
                if (!name.endsWith(".json")) {
                    continue;
                }
                String id = path.getName(0) + ":" + name.substring(0, name.length() - 5);
                Kind category = switch (kind) {
                    case "guns" -> builtInGun(id) ? Kind.BUILTIN_GUN : Kind.GUN;
                    case "ammo" -> Kind.AMMO;
                    case "attachments" -> GunPackCatalog.supportedScope(id) || OpticPackModel.AUG_DEFAULT_SCOPE.equals(id)
                            || OpticPackModel.P90_DEFAULT_SIGHT.equals(id) || OpticPackModel.SVD_DEFAULT_SCOPE.equals(id)
                            || RifleStock.isPhysicalId(id)
                            || RifleStock.OEM.id.equals(id)
                            || RefitPartSlot.fromId(id) != null || AmmoModifier.fromId(id) != null
                            || GunPackModel.HM50B_DEFAULT_STOCK.equals(id)
                            || ExtendedMagazine.Part.fromId(id) != null
                            ? Kind.ATTACHMENT : null;
                    default -> null;
                };
                if (category == null || !GunPackCatalog.validId(id)) {
                    continue;
                }
                var key = new Entry(id, category);
                if (duplicates.contains(key)) {
                    continue;
                }
                if (entries.putIfAbsent(key, source) != null) {
                    entries.remove(key);
                    duplicates.add(key);
                    if (category == Kind.ATTACHMENT) {
                        attachmentParts.remove(id);
                    }
                    if (category == Kind.GUN) {
                        names.remove(id);
                    }
                    if (category == Kind.GUN || category == Kind.BUILTIN_GUN) {
                        hudGuns.remove(id);
                        drySounds.remove(id);
                        entries.remove(new Entry(id, Kind.HUD_GUN));
                        entries.remove(new Entry(id, Kind.HUD_EMPTY));
                    }
                    LOGGER.warn("Duplicate local TaCZ display index {} {}", kind, id);
                } else if (category == Kind.GUN || category == Kind.BUILTIN_GUN) {
                    if (category == Kind.GUN) {
                        indexGunNames(root, id, path.getName(0).toString(), languages, names);
                    }
                    hudGuns.put(id, indexHudGun(root, id, source, entries, sounds, drySounds));
                } else if (category == Kind.ATTACHMENT) {
                    indexAttachmentStats(root, id, attachmentParts);
                }
            }
        }
    }

    private static void indexAttachmentStats(Path root, String id, Map<String, AttachmentStats.Definition> parts) {
        try {
            var index = GunPackModel.json(GunPackModel.resource(root, "data", id, "index/attachments/", ".json"));
            var slot = AttachmentStats.Slot.read(index.get("type").getAsString());
            if (slot != null) {
                var data = GunPackModel.json(GunPackModel.resource(root, "data", index.get("data").getAsString(),
                        "data/attachments/", ".json"));
                parts.put(id, new AttachmentStats.Definition(slot, AttachmentStats.Modifier.read(data, id)));
            }
        } catch (IOException | RuntimeException failure) {
            LOGGER.debug("Could not read local TaCZ attachment stats for {}: {}", id, failure.toString());
        }
    }

    private static void indexSharedHud(Path root, Source source, Map<Entry, Source> entries, Asset asset) {
        try {
            GunPackModel.resource(root, "assets", asset.entry.id, "textures/", ".png");
            entries.putIfAbsent(asset.entry, source.withTexture(asset.entry.id));
        } catch (IOException absent) {
            // Extracted default packs may omit the Forge jar's shared HUD assets.
        }
    }

    private static HudGun indexHudGun(Path root, String id, Source source, Map<Entry, Source> entries,
                                      InspectAudio.Sounds sounds, Map<String, InspectAudio.Sound> drySounds) {
        Asset normal = null;
        Asset empty = null;
        Asset ammo = null;
        boolean percent = false;
        boolean showCrosshair = false;
        JsonObject display = null;
        ViewRecoilTrack.Profile recoil = null;
        var attachmentRules = AttachmentStats.Rules.EMPTY;
        float aimSeconds = Float.NaN;
        try {
            var index = GunPackModel.json(GunPackModel.resource(root, "data", id, "index/guns/", ".json"));
            try {
                display = GunPackModel.json(GunPackModel.resource(root, "assets", index.get("display").getAsString(),
                        "display/guns/", ".json"));
                normal = indexHudTexture(id, Kind.HUD_GUN, display.get("hud"), source, entries);
                empty = indexHudTexture(id, Kind.HUD_EMPTY, display.get("hud_empty"), source, entries);
                if (ConfirmedDryFire.supports(id)) {
                    var dry = sounds.readDryFire(display);
                    if (dry != null) {
                        drySounds.put(id, dry);
                    }
                }
                percent = display.get("ammo_count_style") instanceof JsonPrimitive style
                        && style.isString() && style.getAsString().equals("percent");
                showCrosshair = display.get("show_crosshair") instanceof JsonPrimitive force
                        && force.isBoolean() && force.getAsBoolean();
            } catch (IOException | RuntimeException failure) {
                LOGGER.debug("Could not read local TaCZ HUD display for {}: {}", id, failure.toString());
            }
            var data = GunPackModel.json(GunPackModel.resource(root, "data", index.get("data").getAsString(),
                    "data/guns/", ".json"));
            if (data.get("ammo") instanceof JsonPrimitive value && value.isString()
                    && GunPackCatalog.validId(value.getAsString())) {
                ammo = new Asset(new Entry(value.getAsString(), Kind.AMMO), false, null);
            }
            try {
                recoil = ViewRecoilTrack.Profile.read(data, display);
            } catch (RuntimeException failure) {
                LOGGER.debug("Could not read local TaCZ recoil for {}: {}", id, failure.toString());
            }
            attachmentRules = AttachmentStats.Rules.read(data, id);
            if (data.get("aim_time") instanceof JsonPrimitive time && time.isNumber()) {
                float seconds = time.getAsFloat();
                if (Float.isFinite(seconds) && seconds >= 0f) {
                    aimSeconds = seconds;
                }
            }
        } catch (IOException | RuntimeException failure) {
            LOGGER.debug("Could not read local TaCZ HUD gun index or ammo for {}: {}", id, failure.toString());
        }
        return new HudGun(normal, empty, ammo, percent, showCrosshair, recoil, attachmentRules, aimSeconds);
    }

    private static Asset indexHudTexture(String id, Kind kind, com.google.gson.JsonElement value, Source source,
                                         Map<Entry, Source> entries) {
        if (!(value instanceof JsonPrimitive name) || !name.isString() || !GunPackCatalog.validId(name.getAsString())) {
            return null;
        }
        var entry = new Entry(id, kind);
        entries.put(entry, source.withTexture(name.getAsString()));
        return new Asset(entry, false, null);
    }

    private static void indexGunNames(Path root, String id, String namespace,
                                      Map<String, Map<String, JsonObject>> languages, Map<String, GunNames> names) {
        try {
            Path index = GunPackModel.resource(root, "data", id, "index/guns/", ".json");
            if (!(GunPackModel.json(index).get("name") instanceof JsonPrimitive key) || !key.isString()) {
                return;
            }
            String translationKey = key.getAsString();
            var translations = new HashMap<String, String>();
            languages.computeIfAbsent(namespace, ns -> readLanguages(root, ns)).forEach((language, strings) -> {
                if (strings.get(translationKey) instanceof JsonPrimitive value && value.isString()
                        && !value.getAsString().isBlank()) {
                    translations.put(language, value.getAsString());
                }
            });
            if (!translations.isEmpty()) {
                names.put(id, new GunNames(Component.literal(id), Map.copyOf(translations)));
            }
        } catch (IOException | RuntimeException failure) {
            LOGGER.debug("Could not read local TaCZ gun name for {}: {}", id, failure.toString());
        }
    }

    private static Map<String, JsonObject> readLanguages(Path root, String namespace) {
        var languages = new HashMap<String, JsonObject>();
        Path directory = root.resolve("assets").resolve(namespace).resolve("lang");
        if (!Files.isDirectory(directory)) {
            return languages;
        }
        try {
            directory = directory.toRealPath();
            if (!directory.startsWith(root)) {
                return languages;
            }
            try (var files = Files.list(directory)) {
                for (Path file : files.toList()) {
                    String filename = file.getFileName().toString();
                    if (!filename.endsWith(".json")) {
                        continue;
                    }
                    String language = filename.substring(0, filename.length() - 5);
                    try {
                        Path resource = GunPackModel.resource(root, "assets", namespace + ":" + language, "lang/", ".json");
                        languages.put(language, GunPackModel.json(resource));
                    } catch (IOException | RuntimeException failure) {
                        LOGGER.debug("Could not read local TaCZ language {} for {}: {}", language, namespace, failure.toString());
                    }
                }
            }
        } catch (IOException | UncheckedIOException failure) {
            LOGGER.debug("Could not list local TaCZ languages for {}: {}", namespace, failure.toString());
        }
        return languages;
    }

    private static boolean builtInGun(String id) {
        for (var type : GunType.values()) {
            if (type.packId.equals(id)) {
                return true;
            }
        }
        return false;
    }

    private static Decoded decode(Source source, Asset asset, GunPackModel mount) {
        try {
            if (source.archiveRoot == null) {
                return decode(source.file.toRealPath(), source, asset, mount);
            }
            try (var archive = FileSystems.newFileSystem(source.file, Map.of())) {
                return decode(archive.getPath(source.archiveRoot).toRealPath(), source, asset, mount);
            }
        } catch (IOException | RuntimeException failure) {
            LOGGER.warn("Could not load TaCZ pack {}: {}", asset, failure.toString());
            return null;
        }
    }

    private static Decoded decode(Path root, Source source, Asset asset, GunPackModel mount) throws IOException {
        if (source.hudTexture != null) {
            return new Decoded(null, null, null, readHudTexture(root, source.hudTexture));
        }
        if (asset.mountGunId != null) {
            OpenOption[] options = root.getFileSystem().equals(FileSystems.getDefault())
                    ? new OpenOption[] { LinkOption.NOFOLLOW_LINKS } : new OpenOption[0];
            if (RifleStock.isPhysicalId(asset.entry.id) || GunPackModel.externalDefaultStock(asset.mountGunId, asset.entry.id)) {
                var stock = AttachmentPackModel.read(root, mount, asset.entry.id, "stock", mount.stockReplacementBones());
                int limit = GunType.MK18_STOCK_ID.equals(asset.entry.id) ? 1024 : 4096;
                return new Decoded(null, null, stock, readImage(stock.texture(), stock.width(), stock.height(), limit, options));
            }
            var muzzlePart = MuzzleAttachment.fromId(asset.entry.id);
            if (muzzlePart != null) {
                if (!muzzlePart.supportsHost(asset.mountGunId)) {
                    return null;
                }
                var muzzle = AttachmentPackModel.read(root, mount, asset.entry.id, "muzzle",
                        GunPackModel.branch(mount.bones(), "muzzle_default"));
                return new Decoded(null, null, muzzle, readImage(muzzle.texture(), muzzle.width(), muzzle.height(), 1024, options));
            }
            var laserPart = LaserAttachment.fromId(asset.entry.id);
            if (laserPart != null) {
                if (!laserPart.supportsHost(asset.mountGunId)) {
                    return null;
                }
                var laser = AttachmentPackModel.read(root, mount, asset.entry.id, "laser", mount.laserReplacementBones());
                return new Decoded(null, null, laser, readImage(laser.texture(), laser.width(), laser.height(), 1024, options));
            }
            var foregrip = Foregrip.fromId(asset.entry.id);
            if (foregrip != null) {
                if (!foregrip.supportsHost(asset.mountGunId)) {
                    return null;
                }
                var grip = AttachmentPackModel.read(root, mount, asset.entry.id, "grip", mount.gripReplacementBones());
                return new Decoded(null, null, grip, readImage(grip.texture(), grip.width(), grip.height(), 1024, options));
            }
            if (OpticPackModel.usesOcularAtlas(asset.entry.id)) {
                var optic = OpticPackModel.readWithImage(root, mount, asset.entry.id);
                return new Decoded(null, optic.model(), null, optic.image());
            }
            var optic = OpticPackModel.read(root, mount, asset.entry.id);
            return new Decoded(null, optic, null, readImage(optic.texture(), optic.width(), optic.height(), 1024));
        }
        String kind = asset.entry.kind.folder;
        var index = GunPackModel.json(GunPackModel.resource(root, "data", asset.entry.id, "index/" + kind, ".json"));
        var display = GunPackModel.json(GunPackModel.resource(root, "assets", index.get("display").getAsString(),
                "display/" + kind, ".json"));
        boolean ammo = asset.entry.kind == Kind.AMMO;
        if (asset.held && display.has("model") && display.has("texture")) {
            try {
                var loaded = HeldPackItem.read(root, display, ammo, asset.entry.id);
                return new Decoded(null, null, null, loaded.image(), loaded.mesh());
            } catch (IOException | RuntimeException failure) {
                LOGGER.warn("Could not load held model for {}: {}", asset.entry.id, failure.toString());
            }
        }
        GunPackModel model = asset.model && !asset.held ? GunPackModel.readDisplay(root, index, display, asset.entry.id) : null;
        Path texture = model != null ? model.texture()
                : GunPackModel.resource(root, "assets", display.get("slot").getAsString(), "textures/", ".png");
        int base = asset.entry.kind == Kind.AMMO || ExtendedMagazine.Part.fromId(asset.entry.id) != null
                || AmmoModifier.fromId(asset.entry.id) != null ? 32 : 64;
        if (asset.entry.kind == Kind.ATTACHMENT && GunPackCatalog.LPVO_ID.equals(asset.entry.id)) {
            base = 72;
        }
        return new Decoded(model, null, null, readImage(texture, model == null ? base : model.textureWidth(),
                model == null ? base : model.textureHeight(), model == null ? 256 : 1024),
                asset.held ? HeldPackItem.flat(ammo) : null);
    }

    private static NativeImage readHudTexture(Path root, String id) throws IOException {
        Path texture = GunPackModel.resource(root, "assets", id, "textures/", ".png");
        OpenOption[] options = root.getFileSystem().equals(FileSystems.getDefault())
                ? new OpenOption[] { LinkOption.NOFOLLOW_LINKS } : new OpenOption[0];
        if (HUD_HEAT_BASE.entry.id.equals(id)) {
            return readImage(texture, 128, 128, 512, options);
        }
        try (var stream = new BufferedInputStream(Files.newInputStream(texture, options))) {
            var size = GlockPackRender.pngSize(stream);
            int largest = Math.max(size.width(), size.height());
            if (size.width() <= 0 || size.height() <= 0 || largest > HUD_SOURCE_LIMIT) {
                throw new IOException("TaCZ HUD texture has invalid dimensions");
            }
            var image = NativeImage.read(stream);
            if (largest <= HUD_TEXTURE_LIMIT) {
                return image;
            }
            try (image) {
                int width = Math.max(1, size.width() * HUD_TEXTURE_LIMIT / largest);
                int height = Math.max(1, size.height() * HUD_TEXTURE_LIMIT / largest);
                var thumbnail = new NativeImage(image.format(), width, height, false);
                try {
                    image.resizeSubRectTo(0, 0, size.width(), size.height(), thumbnail);
                    return thumbnail;
                } catch (RuntimeException failure) {
                    thumbnail.close();
                    throw failure;
                }
            }
        }
    }

    static NativeImage readImage(Path texture, int width, int height, int limit) throws IOException {
        return readImage(texture, width, height, limit, new OpenOption[0]);
    }

    static NativeImage readImage(Path texture, int width, int height, int limit, OpenOption... options) throws IOException {
        try (var stream = new BufferedInputStream(Files.newInputStream(texture, options))) {
            int scale = GlockPackRender.checkPng(stream, width, height, true);
            if (width * scale > limit || height * scale > limit) {
                throw new IOException("TaCZ pack texture exceeds " + limit + "px");
            }
            return NativeImage.read(stream);
        }
    }

    record Loaded(GunPackModel model, Identifier textureId, TextureResources texture, LoadedOptic optic,
                  LoadedAttachment attachment, HeldPackItem.Mesh held) {
        Loaded(GunPackModel model, Identifier textureId, TextureResources texture) {
            this(model, textureId, texture, null, null, null);
        }
    }

    private static final class Slot {
        private final int index;
        private final Loaded loaded;
        private long usedFrame;

        private Slot(int index, Loaded loaded, long usedFrame) {
            this.index = index;
            this.loaded = loaded;
            this.usedFrame = usedFrame;
        }
    }

    private record Catalog(Map<Entry, Source> sources, Map<String, GunNames> names, Map<String, HudGun> hudGuns,
                           Map<String, InspectAudio.Sound> drySounds, Map<String, AttachmentStats.Definition> attachmentParts,
                           Asset crosshair) {
        private static final Catalog EMPTY = new Catalog(Map.of(), Map.of(), Map.of(), Map.of(), Map.of(), DEFAULT_CROSSHAIR);
    }

    private record HudGun(Asset normal, Asset empty, Asset ammo, boolean percent, boolean showCrosshair,
                          ViewRecoilTrack.Profile recoil, AttachmentStats.Rules attachmentRules, float aimSeconds) {}

    private record EquippedStats(Catalog catalog, CustomData data, String gun, AttachmentStats.Scale stats) {}

    private record GunNames(Component factoryName, Map<String, String> translations) {
    }

    private record Source(Path file, String archiveRoot, String hudTexture) {
        private Source(Path file, String archiveRoot) {
            this(file, archiveRoot, null);
        }

        private Source withTexture(String id) {
            return new Source(file, archiveRoot, id);
        }
    }

    private enum Kind {
        GUN("guns/"), AMMO("ammo/"), ATTACHMENT("attachments/"), BUILTIN_GUN("guns/"),
        HUD_GUN("hud/gun"), HUD_EMPTY("hud/empty"), HUD_SHARED("hud/shared");

        private final String folder;

        Kind(String folder) {
            this.folder = folder;
        }
    }

    private record Entry(String id, Kind kind) {
    }

    private record Asset(Entry entry, boolean model, String mountGunId, boolean held) {
        private Asset(Entry entry, boolean model, String mountGunId) {
            this(entry, model, mountGunId, false);
        }
    }

    private record Decoded(GunPackModel model, OpticPackModel optic, AttachmentPackModel attachment, NativeImage image,
                           HeldPackItem.Mesh held) {
        private Decoded(GunPackModel model, OpticPackModel optic, AttachmentPackModel attachment, NativeImage image) {
            this(model, optic, attachment, image, null);
        }
    }
}
