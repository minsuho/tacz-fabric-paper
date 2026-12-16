package io.github.minsuho.taczport.fabric.gunpack;

import com.mojang.blaze3d.platform.NativeImage;
import io.github.minsuho.taczport.gun.AmmoType;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.GunType;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

final class PackDisplayAssets {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final String OFFICIAL = "/assets/tacz/custom/tacz_default_gun";
    private static final int PENDING_PER_KIND = 2;
    private static final int MODEL_LIMIT = 48;
    private static final int ICON_LIMIT = 160;
    private static final Map<Asset, CompletableFuture<Decoded>> PENDING = new LinkedHashMap<>();
    private static final Map<Asset, Slot> LOADED = new LinkedHashMap<>(16, .75f, true);
    private static final Set<Asset> MISSING = new HashSet<>();
    private static CompletableFuture<Map<Entry, Source>> catalog = CompletableFuture.completedFuture(Map.of());
    private static int models;
    private static int icons;
    private static long frame;

    private PackDisplayAssets() {
    }

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(PackDisplayAssets::upload);
    }

    static void start(Path directory) {
        catalog = CompletableFuture.supplyAsync(() -> discover(directory));
    }

    static Identifier icon(String id, boolean ammo) {
        var asset = find(new Asset(new Entry(id, ammo), false));
        return asset == null ? null : asset.textureId;
    }

    static Loaded model(String id) {
        return find(new Asset(new Entry(id, false), true));
    }

    private static Loaded find(Asset asset) {
        var slot = LOADED.get(asset);
        if (slot != null) {
            slot.usedFrame = frame;
            return slot.loaded;
        }
        if (!PENDING.containsKey(asset) && !MISSING.contains(asset)
                && PENDING.keySet().stream().filter(pending -> pending.model == asset.model).count() < PENDING_PER_KIND) {
            Map<Entry, Source> sources = catalog.getNow(null);
            Source source = sources == null ? null : sources.get(asset.entry);
            if (source != null) {
                PENDING.put(asset, CompletableFuture.supplyAsync(() -> decode(source, asset)));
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
                String prefix = asset.model ? "model" : asset.entry.ammo ? "ammo_icon" : "gun_icon";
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
                LOADED.put(asset, new Slot(index, new Loaded(decoded.model, textureId, texture), frame));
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
        catalog = CompletableFuture.completedFuture(Map.of());
    }

    private static Map<Entry, Source> discover(Path directory) {
        var entries = new HashMap<Entry, Source>();
        var duplicates = new HashSet<Entry>();
        if (Files.isDirectory(directory)) {
            try {
                scan(directory.toRealPath(), new Source(directory, null), entries, duplicates);
            } catch (IOException | UncheckedIOException failure) {
                LOGGER.warn("Could not index TaCZ display directory: {}", failure.toString());
            }
        }
        Path archives = directory.resolveSibling("gunpack-zips");
        if (!Files.isDirectory(archives)) {
            return Map.copyOf(entries);
        }
        try (var children = Files.list(archives)) {
            for (Path file : children.filter(Files::isRegularFile).sorted().toList()) {
                if (!file.toString().endsWith(".zip") && !file.toString().endsWith(".jar")) {
                    continue;
                }
                try (var archive = FileSystems.newFileSystem(file, Map.of())) {
                    for (String root : new String[]{"/", OFFICIAL}) {
                        scan(archive.getPath(root), new Source(file, root), entries, duplicates);
                    }
                } catch (IOException | RuntimeException failure) {
                    LOGGER.warn("Could not index TaCZ display archive {}: {}", file.getFileName(), failure.toString());
                }
            }
        } catch (IOException | UncheckedIOException failure) {
            LOGGER.warn("Could not index TaCZ display archive directory: {}", failure.toString());
        }
        return Map.copyOf(entries);
    }

    private static void scan(Path root, Source source, Map<Entry, Source> entries, Set<Entry> duplicates) throws IOException {
        Path data = root.resolve("data");
        if (!Files.isDirectory(data)) {
            return;
        }
        try (var files = Files.walk(data)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                Path path = data.relativize(file);
                if (path.getNameCount() < 4 || !path.getName(1).toString().equals("index")) {
                    continue;
                }
                String kind = path.getName(2).toString();
                String name = path.subpath(3, path.getNameCount()).toString().replace('\\', '/');
                if ((!kind.equals("guns") && !kind.equals("ammo")) || !name.endsWith(".json")) {
                    continue;
                }
                String id = path.getName(0) + ":" + name.substring(0, name.length() - 5);
                boolean ammo = kind.equals("ammo");
                if (!GunPackCatalog.validId(id) || (ammo ? AmmoType.fromPackId(id) != null : builtInGun(id))) {
                    continue;
                }
                var key = new Entry(id, ammo);
                if (!duplicates.contains(key) && entries.putIfAbsent(key, source) != null) {
                    entries.remove(key);
                    duplicates.add(key);
                    LOGGER.warn("Duplicate local TaCZ display index {} {}", kind, id);
                }
            }
        }
    }

    private static boolean builtInGun(String id) {
        for (var type : GunType.values()) {
            if (type.packId.equals(id)) {
                return true;
            }
        }
        return false;
    }

    private static Decoded decode(Source source, Asset asset) {
        try {
            if (source.archiveRoot == null) {
                return decode(source.file.toRealPath(), asset);
            }
            try (var archive = FileSystems.newFileSystem(source.file, Map.of())) {
                return decode(archive.getPath(source.archiveRoot).toRealPath(), asset);
            }
        } catch (IOException | RuntimeException failure) {
            LOGGER.warn("Could not load TaCZ pack {}: {}", asset, failure.toString());
            return null;
        }
    }

    private static Decoded decode(Path root, Asset asset) throws IOException {
        String kind = asset.entry.ammo ? "ammo/" : "guns/";
        var index = GunPackModel.json(GunPackModel.resource(root, "data", asset.entry.id, "index/" + kind, ".json"));
        var display = GunPackModel.json(GunPackModel.resource(root, "assets", index.get("display").getAsString(),
                "display/" + kind, ".json"));
        GunPackModel model = asset.model ? GunPackModel.readDisplay(root, index, display) : null;
        Path texture = model != null ? model.texture()
                : GunPackModel.resource(root, "assets", display.get("slot").getAsString(), "textures/", ".png");
        try (var stream = new BufferedInputStream(Files.newInputStream(texture))) {
            int base = asset.entry.ammo ? 32 : 64;
            int width = model == null ? base : model.textureWidth();
            int height = model == null ? base : model.textureHeight();
            int scale = GlockPackRender.checkPng(stream, width, height, true);
            int limit = model == null ? 256 : 1024;
            if (width * scale > limit || height * scale > limit) {
                throw new IOException("TaCZ pack texture exceeds " + limit + "px");
            }
            return new Decoded(model, NativeImage.read(stream));
        }
    }

    record Loaded(GunPackModel model, Identifier textureId, TextureResources texture) {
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

    private record Source(Path file, String archiveRoot) {
    }

    private record Entry(String id, boolean ammo) {
    }

    private record Asset(Entry entry, boolean model) {
    }

    private record Decoded(GunPackModel model, NativeImage image) {
    }
}
