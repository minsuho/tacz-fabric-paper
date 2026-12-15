package io.github.minsuho.taczport.fabric;

import io.github.minsuho.taczport.protocol.M4A1Impact;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleLimit;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;

import java.util.Optional;

final class M4A1ImpactParticle extends SingleQuadParticle {
    private static final Identifier MARK = Identifier.withDefaultNamespace("generic_5");
    private static final Optional<ParticleLimit> LIMIT = Optional.of(new ParticleLimit(64));
    private static final double SURFACE_OFFSET = .002;
    private static final int LIFETIME = 20;
    private static final int FADE_TICKS = 5;

    private final BlockPos block;
    private final BlockState state;
    private final Direction face;
    private final Quaternionf rotation;

    private M4A1ImpactParticle(ClientLevel level, BlockPos block, BlockState state, Direction face,
                              M4A1Impact hit, TextureAtlasSprite sprite, float radius) {
        super(level, surfaceCoordinate(hit.x(), hit.localX(), face.getStepX()),
                surfaceCoordinate(hit.y(), hit.localY(), face.getStepY()),
                surfaceCoordinate(hit.z(), hit.localZ(), face.getStepZ()), sprite);
        this.block = block;
        this.state = state;
        this.face = face;
        rotation = new Quaternionf().rotationTo(0, 0, 1, face.getStepX(), face.getStepY(), face.getStepZ());
        setLifetime(LIFETIME);
        setColor(.19f, .17f, .15f);
        setAlpha(.9f);
        quadSize = radius;
        hasPhysics = false;
    }

    static void show(Minecraft client, M4A1Impact hit) {
        ClientLevel level = client.level;
        if (hit == null || level == null || client.options.particles().get() == ParticleStatus.MINIMAL
                || !level.hasChunk(hit.x() >> 4, hit.z() >> 4)) {
            return;
        }
        var pos = new BlockPos(hit.x(), hit.y(), hit.z());
        BlockState state = level.getBlockState(pos);
        // For partial shapes the block face alone cannot identify the rendered surface.
        if (!state.canOcclude() || !state.isCollisionShapeFullBlock(level, pos)
                || !Block.isShapeFullBlock(state.getShape(level, pos))) {
            return;
        }
        Direction face = Direction.valueOf(hit.face().name());
        float margin = switch (face.getAxis()) {
            case X -> Math.min(edge(hit.localY()), edge(hit.localZ()));
            case Y -> Math.min(edge(hit.localX()), edge(hit.localZ()));
            case Z -> Math.min(edge(hit.localX()), edge(hit.localY()));
        };
        float radius = Math.min(.052f, margin);
        if (radius < .012f) {
            return;
        }
        var atlas = client.getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES);
        var sprite = atlas.getSprite(MARK);
        if (sprite != atlas.missingSprite()) {
            client.particleEngine.add(new M4A1ImpactParticle(level, pos, state, face, hit, sprite, radius));
        }
    }

    private static double surfaceCoordinate(int block, float offset, int normal) {
        return block + switch (normal) {
            case -1 -> -SURFACE_OFFSET;
            case 1 -> 1 + SURFACE_OFFSET;
            default -> offset;
        };
    }

    private static float edge(float offset) {
        return Math.min(offset, 1f - offset);
    }

    @Override
    public void tick() {
        // Stop drawing a mark as soon as the client sees a new block state or unloads the chunk.
        if (!level.hasChunk(block.getX() >> 4, block.getZ() >> 4) || level.getBlockState(block) != state) {
            remove();
            return;
        }
        super.tick();
        setAlpha(.9f * Math.min(1f, (LIFETIME - age) / (float) FADE_TICKS));
    }

    @Override
    public void extract(QuadParticleRenderState renderState, Camera camera, float partialTick) {
        var eye = camera.position();
        double side = (eye.x - x) * face.getStepX() + (eye.y - y) * face.getStepY() + (eye.z - z) * face.getStepZ();
        if (side > 0) {
            extractRotatedQuad(renderState, camera, rotation, partialTick);
        }
    }

    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    @Override
    public Optional<ParticleLimit> getParticleLimit() {
        return LIMIT;
    }
}
