package io.github.minsuho.taczport.fabric.gunpack;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.minsuho.taczport.protocol.GlockProtocol;
import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public final class GlockPackRender implements SpecialModelRenderer<GlockPackRender.Pose> {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final Identifier MODEL = Identifier.parse(GlockProtocol.MODEL);
    private static final Identifier TEXTURE = Identifier.parse("taczport:local_glock_albedo");
    private static final String IDLE = "static_idle";
    private static final long MAX_SNAPSHOT_AGE = 1_500_000_000;
    private static final GlockPackRender INSTANCE = new GlockPackRender();
    private static final Map<Integer, View> VIEWS = new HashMap<>();
    private static GunPackModel model;
    private static TextureResources texture;

    private GlockPackRender() {
    }

    public static void register() {
        ClientLifecycleEvents.CLIENT_STARTED.register(GlockPackRender::load);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            clear();
            if (texture != null) {
                client.getTextureManager().release(TEXTURE);
                texture.close();
                texture = null;
            }
            model = null;
        });
    }

    private static void load(Minecraft client) {
        Path directory = client.gameDirectory.toPath().resolve("config/taczport/gunpack");
        if (!Files.isDirectory(directory)) {
            LOGGER.info("No external TaCZ gun pack installed. Using the development item model.");
            return;
        }
        try {
            GunPackModel loaded = GunPackModel.read(directory);
            try (var stream = new BufferedInputStream(loaded.openTexture())) {
                checkPng(stream, loaded.textureWidth(), loaded.textureHeight());
                try (NativeImage image = NativeImage.read(stream)) {
                    texture = TextureResources.from2dImage(() -> "TaCZ external Glock 17 albedo", image);
                }
            }
            client.getTextureManager().registerProvider(TEXTURE, new ExternalTextureProvider(texture));
            model = loaded;
            LOGGER.info("Loaded external TaCZ Glock 17: {} bones, {} clips, {}x{} texture",
                    loaded.bones().size(), loaded.clips().size(), loaded.textureWidth(), loaded.textureHeight());
        } catch (IOException | RuntimeException error) {
            if (texture != null) {
                texture.close();
                texture = null;
            }
            LOGGER.warn("Could not load the external Glock 17 pack. Using the development item model: {}", error.toString());
        }
    }

    private static void checkPng(BufferedInputStream stream, int width, int height) throws IOException {
        stream.mark(24);
        byte[] bytes = stream.readNBytes(24);
        stream.reset();
        if (bytes.length != 24) {
            throw new IOException("Truncated TaCZ texture");
        }
        ByteBuffer info = ByteBuffer.wrap(bytes);
        if (info.getLong() != 0x89504e470d0a1a0aL || info.getInt() != 13 || info.getInt() != 0x49484452
                || info.getInt() != width || info.getInt() != height) {
            throw new IOException("TaCZ texture dimensions do not match its geometry");
        }
    }

    public static float aimFovMultiplier() {
        return model == null ? .88f : 1f / model.ironZoom();
    }

    public static boolean observerHolding(int id, ItemStack held) {
        View view = VIEWS.get(id);
        return model != null && view != null && MODEL.equals(held.get(DataComponents.ITEM_MODEL));
    }

    public static void clear() {
        VIEWS.clear();
    }

    public static void expire() {
        long now = System.nanoTime();
        VIEWS.values().removeIf(view -> now - view.received > MAX_SNAPSHOT_AGE);
    }

    public static void accept(Snapshot snapshot, boolean own) {
        if (model == null) {
            return;
        }
        if (!snapshot.equipped()) {
            VIEWS.remove(snapshot.entityId());
            return;
        }
        long now = System.nanoTime();
        View previous = VIEWS.get(snapshot.entityId());
        if (previous == null || previous.snapshot.equipment() != snapshot.equipment()) {
            previous = new View(snapshot, "draw", now, snapshot.aiming() ? now : 0, false, now);
        }
        String clip = previous.clip;
        long started = previous.started;
        boolean fed = previous.fed;
        if (snapshot.effect() == Effect.SHOT) {
            clip = "shoot";
            started = now;
        } else if (snapshot.effect() == Effect.RELOAD) {
            clip = own && snapshot.magazine() == 0 && !snapshot.chambered() ? "reload_empty" : "reload_tactical";
            started = now;
            fed = false;
        } else if (snapshot.effect() == Effect.FED) {
            fed = true;
        } else if (previous.snapshot.reloading() && !snapshot.reloading() && !fed && clip.startsWith("reload_")) {
            clip = IDLE;
            started = now;
        }
        long aimChanged = previous.snapshot.aiming() == snapshot.aiming() ? previous.aimChanged : now;
        VIEWS.put(snapshot.entityId(), new View(snapshot, clip, started, aimChanged, fed, now));
    }

    public static boolean replace(ItemStackRenderState state, ItemStack stack, ItemDisplayContext display, ItemOwner owner) {
        GunPackModel active = model;
        if (active == null || owner == null || !MODEL.equals(stack.get(DataComponents.ITEM_MODEL))
                || !(owner.asLivingEntity() instanceof AbstractClientPlayer player)
                || !(display.firstPerson() || display == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || display == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)) {
            return false;
        }
        View view = VIEWS.get(player.getId());
        if (view == null) {
            return false;
        }

        long now = System.nanoTime();
        float progress = elapsed(now, view.started);
        PackAnimation idle = active.clips().get(IDLE);
        PackAnimation clip = active.clips().get(view.clip);
        if (progress >= clip.duration()) {
            clip = idle;
            progress = 0;
        }
        float aim = Math.clamp(elapsed(now, view.aimChanged) / active.aimSeconds(), 0f, 1f);
        aim = aim * aim * (3 - 2 * aim);
        if (!view.snapshot.aiming()) {
            aim = 1 - aim;
        }
        Identifier skin = display.firstPerson() ? player.getSkin().body().texturePath() : null;
        state.setAnimated();
        var layer = state.newLayer();
        layer.setUsesBlockLight(true);
        layer.setupSpecialModel(INSTANCE, new Pose(active, clip, idle, progress, aim, display, skin));
        return true;
    }

    private static float elapsed(long now, long start) {
        return (now - start) / 1_000_000_000f;
    }

    @Override
    public void submit(Pose frame, PoseStack poses, SubmitNodeCollector collector, int light, int overlay,
                       boolean foil, int outlineColor) {
        poses.pushPose();
        // The vanilla item layer centers block-model coordinates. Pack bones already use an explicit anchor.
        poses.translate(.5f, .5f, .5f);
        place(frame, poses);
        Matrix4f[] transforms = transforms(frame);
        collector.submitCustomGeometry(poses, RenderTypes.entityCutout(TEXTURE),
                (pose, vertices) -> mesh(frame, transforms, pose, vertices, light, overlay, false));
        if (frame.skin != null) {
            collector.submitCustomGeometry(poses, RenderTypes.entityCutout(frame.skin),
                    (pose, vertices) -> mesh(frame, transforms, pose, vertices, light, overlay, true));
        }
        poses.popPose();
    }

    private static void place(Pose frame, PoseStack poses) {
        float side = frame.display.leftHand() ? -1 : 1;
        if (frame.display.firstPerson()) {
            poses.translate(side * (-.37f - .19f * frame.aim), .49f + .03f * frame.aim, .55f);
            float verticalModelFov = frame.model.modelFov() + (frame.model.aimModelFov() - frame.model.modelFov()) * frame.aim;
            float size = (float) (Math.tan(Math.toRadians(30)) / Math.tan(Math.toRadians(verticalModelFov / 2))) / 16f;
            poses.scale(side * size, size, size);
            Vector3f view = new Vector3f(frame.model.idleView()).lerp(frame.model.ironView(), frame.aim);
            poses.translate(-view.x, -view.y, -view.z);
        } else {
            // The held-item layer already rotates the model into the hand's coordinate space.
            // In the two-handed avatar pose, the pack's grip sits above and ahead of the vanilla anchor.
            poses.translate(0, .06f, -.24f);
            poses.rotateDegrees(Axis.XP, frame.aim * 6f);
            float size = frame.model.thirdScale() / 16f;
            poses.scale(side * size, size, size);
            Vector3f hand = frame.model.thirdHand();
            poses.translate(-hand.x, -hand.y, -hand.z);
        }
    }

    private static Matrix4f[] transforms(Pose frame) {
        var bones = frame.model.bones();
        Matrix4f[] result = new Matrix4f[bones.size()];
        for (int i = 0; i < bones.size(); i++) {
            var bone = bones.get(i);
            var sample = frame.clip.sample(bone.name(), frame.seconds, frame.idle);
            Matrix4f matrix = bone.parent() < 0 ? new Matrix4f() : new Matrix4f(result[bone.parent()]);
            Vector3f pivot = bone.pivot();
            matrix.translate(sample.position()).translate(pivot);
            GunPackModel.rotate(matrix, bone.rotation());
            GunPackModel.rotate(matrix, sample.rotation());
            matrix.scale(sample.scale()).translate(-pivot.x, -pivot.y, -pivot.z);
            result[i] = matrix;
        }
        return result;
    }

    private static void mesh(Pose frame, Matrix4f[] transforms, PoseStack.Pose root, VertexConsumer vertices,
                             int light, int overlay, boolean arms) {
        var bones = frame.model.bones();
        float width = arms ? 64 : frame.model.textureWidth();
        float height = arms ? 64 : frame.model.textureHeight();
        for (int i = 0; i < bones.size(); i++) {
            var bone = bones.get(i);
            if (bone.arm() != arms || bone.quads().isEmpty()) {
                continue;
            }
            PoseStack.Pose pose = root.copy();
            pose.mulPose(transforms[i]);
            for (var quad : bone.quads()) {
                float u0 = quad.u() / width;
                float u1 = quad.u2() / width;
                float v0 = quad.v() / height;
                float v1 = quad.v2() / height;
                emit(vertices, pose, quad.a(), quad.normal(), u0, v1, light, overlay);
                emit(vertices, pose, quad.b(), quad.normal(), u0, v0, light, overlay);
                emit(vertices, pose, quad.c(), quad.normal(), u1, v0, light, overlay);
                emit(vertices, pose, quad.d(), quad.normal(), u1, v1, light, overlay);
            }
        }
    }

    private static void emit(VertexConsumer out, PoseStack.Pose pose, Vector3fc vertex, Vector3fc normal,
                             float u, float v, int light, int overlay) {
        out.addVertex(pose, vertex).setColor(0xFFFFFFFF).setUv(u, v).setOverlay(overlay).setLight(light)
                .setNormal(pose, normal);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer) {
        consumer.accept(new Vector3f(-1));
        consumer.accept(new Vector3f(1));
    }

    @Override
    public Pose extractArgument(ItemStack stack) {
        return null;
    }

    record Pose(GunPackModel model, PackAnimation clip, PackAnimation idle, float seconds, float aim,
                ItemDisplayContext display, Identifier skin) {
    }

    private record View(Snapshot snapshot, String clip, long started, long aimChanged, boolean fed, long received) {
    }
}
