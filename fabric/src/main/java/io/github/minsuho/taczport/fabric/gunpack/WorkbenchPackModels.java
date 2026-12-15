package io.github.minsuho.taczport.fabric.gunpack;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import io.github.minsuho.taczport.gun.WorkbenchKind;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.rendering.v1.SpriteSourceRegistry;
import net.fabricmc.fabric.api.util.TriState;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public final class WorkbenchPackModels {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final List<WorkbenchKind> MODELED_KINDS =
            List.of(WorkbenchKind.GUN, WorkbenchKind.AMMO, WorkbenchKind.ATTACHMENT);
    private static final Identifier SPRITE_SOURCE = Identifier.parse("taczport:workbenches");
    private static final ModelBaker.SharedOperationKey<Map<WorkbenchKind, Map<Direction, Mesh>>> MESHES =
            WorkbenchPackModels::bakeMeshes;
    private static volatile Set<WorkbenchKind> readyKinds = Set.of();

    private WorkbenchPackModels() {
    }

    public static boolean hasWorkbenchMesh(BlockAndTintGetter level, BlockPos pos) {
        return level.getBlockEntityRenderData(pos) instanceof WorkbenchKind kind && readyKinds.contains(kind);
    }

    public static void register() {
        SpriteSourceRegistry.register(SPRITE_SOURCE, WorkbenchSprite.CODEC);
        ModelLoadingPlugin.register(context -> context.modifyBlockModelAfterBake().register((model, input) -> {
            if (!input.state().is(Blocks.BARREL)) {
                return model;
            }
            Direction facing = input.state().getValue(BarrelBlock.FACING);
            var meshes = input.baker().compute(MESHES);
            return meshes.isEmpty() ? model : new WorkbenchModel(model, meshes,
                    facing.getAxis().isHorizontal() ? facing : Direction.NORTH);
        }));
    }

    private static Path directory() {
        return FabricLoader.getInstance().getGameDir().resolve("config/taczport/gunpack");
    }

    private static Identifier sprite(WorkbenchKind kind) {
        return Identifier.parse("taczport:workbench/" + kind.assetName());
    }

    private static Definition definition(WorkbenchKind kind) throws IOException {
        Path root = directory().toRealPath();
        var display = GunPackModel.json(GunPackModel.resource(root, "assets", "tacz:" + kind.assetName(),
                "display/blocks/", ".json"));
        var geo = GunPackModel.json(GunPackModel.resource(root, "assets", display.get("model").getAsString(),
                "geo_models/", ".json")).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        var dimensions = geo.getAsJsonObject("description");
        int width = dimensions.get("texture_width").getAsInt();
        int height = dimensions.get("texture_height").getAsInt();
        if (width < 1 || width > 4096 || height < 1 || height > 4096) {
            throw new IllegalArgumentException("Invalid workbench texture dimensions");
        }
        Path texture = GunPackModel.resource(root, "assets", display.get("texture").getAsString(),
                "textures/", ".png");
        return new Definition(width, height, texture, GunPackModel.bones(geo.getAsJsonArray("bones"), Set.of()));
    }

    private static Map<WorkbenchKind, Map<Direction, Mesh>> bakeMeshes(ModelBaker baker) {
        var meshes = new EnumMap<WorkbenchKind, Map<Direction, Mesh>>(WorkbenchKind.class);
        if (Files.isDirectory(directory())) {
            for (var kind : MODELED_KINDS) {
                bakeWorkbench(baker, kind).ifPresent(mesh -> meshes.put(kind, mesh));
            }
        }
        readyKinds = Set.copyOf(meshes.keySet());
        return Map.copyOf(meshes);
    }

    private static Optional<Map<Direction, Mesh>> bakeWorkbench(ModelBaker baker, WorkbenchKind kind) {
        try {
            var model = definition(kind);
            var spriteId = sprite(kind);
            var material = baker.materials().get(new Material(spriteId), kind::assetName);
            if (!material.sprite().contents().name().equals(spriteId)) {
                return Optional.empty();
            }
            List<Face> faces = new ArrayList<>();
            var min = new Vector3f(Float.POSITIVE_INFINITY);
            var max = new Vector3f(Float.NEGATIVE_INFINITY);
            for (int i = 0; i < model.bones().size(); i++) {
                var transform = GunPackModel.bindTransform(model.bones(), i);
                for (var quad : model.bones().get(i).quads()) {
                    var vertices = List.of(new Vector3f(quad.a()), new Vector3f(quad.b()),
                            new Vector3f(quad.c()), new Vector3f(quad.d()));
                    vertices.forEach(vertex -> {
                        transform.transformPosition(vertex);
                        min.min(vertex);
                        max.max(vertex);
                    });
                    faces.add(new Face(vertices, quad));
                }
            }
            var size = new Vector3f(max).sub(min);
            float span = Math.max(size.x, Math.max(size.y, size.z));
            if (faces.isEmpty() || !Float.isFinite(span) || span <= 0) {
                return Optional.empty();
            }
            // The original multi-block mesh fits the port's existing single-block anchor.
            var origin = new Vector3f(min.x + size.x / 2, min.y, min.z + size.z / 2);
            var meshes = new EnumMap<Direction, Mesh>(Direction.class);
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                var mesh = Renderer.get().mutableMesh();
                float angle = (float) Math.toRadians(Direction.NORTH.toYRot() - facing.toYRot());
                for (var face : faces) {
                    var quad = face.uv();
                    var emitter = mesh.emitter();
                    emit(emitter, 0, face.vertices().get(0), origin, span, angle, quad.u() / model.width(), quad.v2() / model.height());
                    emit(emitter, 1, face.vertices().get(1), origin, span, angle, quad.u() / model.width(), quad.v() / model.height());
                    emit(emitter, 2, face.vertices().get(2), origin, span, angle, quad.u2() / model.width(), quad.v() / model.height());
                    emit(emitter, 3, face.vertices().get(3), origin, span, angle, quad.u2() / model.width(), quad.v2() / model.height());
                    emitter.materialBake(material, QuadEmitter.BAKE_NORMALIZED)
                            .chunkLayer(ChunkSectionLayer.CUTOUT).ambientOcclusion(TriState.FALSE).emit();
                }
                meshes.put(facing, mesh.immutableCopy());
            }
            LOGGER.info("Loaded external TaCZ workbench {}: {} faces fitted to one block", kind.assetName(), faces.size());
            return Optional.of(meshes);
        } catch (IOException | RuntimeException error) {
            LOGGER.warn("Could not load the external TaCZ workbench {}. Using the barrel model: {}",
                    kind.assetName(), error.toString());
            return Optional.empty();
        }
    }

    private static void emit(QuadEmitter emitter, int vertex, Vector3f position, Vector3f origin,
                             float span, float angle, float u, float v) {
        emitter.pos(vertex, new Vector3f(position).sub(origin).div(span).rotateY(angle).add(.5f, 0, .5f))
                .uv(vertex, u, v).color(vertex, 0xFFFFFFFF);
    }

    private record Face(List<Vector3f> vertices, GunPackModel.Quad uv) {
    }

    private record Definition(int width, int height, Path texture, List<GunPackModel.Bone> bones) {
    }

    private record WorkbenchSprite() implements SpriteSource {
        private static final MapCodec<WorkbenchSprite> CODEC = MapCodec.unit(new WorkbenchSprite());

        @Override
        public void run(ResourceManager resources, Output output) {
            if (Files.isDirectory(directory())) {
                for (var kind : MODELED_KINDS) {
                    var spriteId = sprite(kind);
                    output.add(spriteId, loader -> loadSprite(kind, spriteId));
                }
            }
        }

        private static SpriteContents loadSprite(WorkbenchKind kind, Identifier spriteId) {
            try {
                var model = definition(kind);
                try (var stream = new BufferedInputStream(Files.newInputStream(model.texture()))) {
                    GlockPackRender.checkPng(stream, model.width(), model.height(), true);
                    var image = NativeImage.read(stream);
                    return new SpriteContents(spriteId, new FrameSize(image.getWidth(), image.getHeight()), image);
                }
            } catch (IOException | RuntimeException error) {
                LOGGER.warn("Could not load the external TaCZ workbench texture {}: {}",
                        kind.assetName(), error.toString());
                return null;
            }
        }

        @Override
        public MapCodec<WorkbenchSprite> codec() {
            return CODEC;
        }
    }

    private record WorkbenchModel(BlockStateModel barrel, Map<WorkbenchKind, Map<Direction, Mesh>> workbenches,
                                  Direction facing) implements BlockStateModel {
        private Mesh meshAt(BlockAndTintGetter level, BlockPos pos) {
            if (level.getBlockEntityRenderData(pos) instanceof WorkbenchKind kind) {
                var meshes = workbenches.get(kind);
                return meshes == null ? null : meshes.get(facing);
            }
            return null;
        }

        @Override
        public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state,
                              RandomSource random, Predicate<Direction> cullTest) {
            Mesh mesh = meshAt(level, pos);
            if (mesh != null) {
                mesh.outputTo(emitter);
            } else {
                barrel.emitQuads(emitter, level, pos, state, random, cullTest);
            }
        }

        @Override
        public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
            Mesh mesh = meshAt(level, pos);
            return mesh != null ? mesh : barrel.createGeometryKey(level, pos, state, random);
        }

        @Override
        public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
            barrel.collectParts(random, parts);
        }

        @Override
        public Material.Baked particleMaterial() {
            return barrel.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return barrel.materialFlags();
        }
    }
}
