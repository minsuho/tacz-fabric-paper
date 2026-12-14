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
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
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
    private static final String SHOOT = "shoot";
    private static final long MAX_SNAPSHOT_AGE = 1_500_000_000;
    private static final float MODEL_UNIT = 1f / 16f;
    private static final float ARM_LENGTH = 12f;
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

    public static float worldFov(LocalPlayer player, float original, boolean fallbackAim) {
        View view = firstPersonView(player);
        if (view == null) {
            return model == null && fallbackAim ? original * .88f : original;
        }
        float zoom = Mth.lerp(aimProgress(view, System.nanoTime()), 1f, model.ironZoom());
        return (float) Math.toDegrees(2 * Math.atan(Math.tan(Math.toRadians(original) * .5) / zoom));
    }

    public static float modelFov(LocalPlayer player, float original) {
        View view = firstPersonView(player);
        return view == null ? original : Mth.lerp(aimProgress(view, System.nanoTime()), model.modelFov(), model.aimModelFov());
    }

    private static View firstPersonView(LocalPlayer player) {
        return model != null && player != null && MODEL.equals(player.getMainHandItem().get(DataComponents.ITEM_MODEL))
                ? VIEWS.get(player.getId()) : null;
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
            previous = new View(snapshot, "draw", now, new Aim(0f, now), false, now);
        }
        String clip = previous.clip;
        long started = previous.started;
        boolean fed = previous.fed;
        if (snapshot.effect() == Effect.SHOT) {
            clip = SHOOT;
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
        Aim aim = previous.snapshot.aiming() == snapshot.aiming() ? previous.aim : new Aim(aimProgress(previous, now), now);
        VIEWS.put(snapshot.entityId(), new View(snapshot, clip, started, aim, fed, now));
    }

    public static boolean replace(ItemStackRenderState state, ItemStack stack, ItemDisplayContext display, ItemOwner owner) {
        GunPackModel active = model;
        if (active == null || owner == null || !MODEL.equals(stack.get(DataComponents.ITEM_MODEL))
                || !(owner.asLivingEntity() instanceof AbstractClientPlayer player)
                || !(display == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || display == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)) {
            return false;
        }
        View view = VIEWS.get(player.getId());
        if (view == null) {
            return false;
        }

        state.setAnimated();
        var layer = state.newLayer();
        layer.setUsesBlockLight(true);
        layer.setupSpecialModel(INSTANCE, sample(view, System.nanoTime(), display.leftHand()));
        return true;
    }

    private static Pose sample(View view, long now, boolean leftHanded) {
        GunPackModel active = model;
        float progress = elapsed(now, view.started);
        PackAnimation idle = active.clips().get(IDLE);
        PackAnimation clip = active.clips().get(view.clip);
        if (progress >= clip.duration()) {
            clip = idle;
            progress = 0;
        }
        return new Pose(active, clip, idle, progress, aimProgress(view, now), leftHanded);
    }

    private static float aimProgress(View view, long now) {
        float target = view.snapshot.aiming() ? 1f : 0f;
        float remaining = Math.abs(target - view.aim.from);
        if (remaining == 0f) {
            return target;
        }
        float t = Math.clamp(elapsed(now, view.aim.started) / (model.aimSeconds() * remaining), 0f, 1f);
        return Mth.lerp(t * t * (3 - 2 * t), view.aim.from, target);
    }

    public static float handBobWeight(LocalPlayer player, ItemStack renderedStack) {
        View view = firstPersonView(player);
        if (view == null || !MODEL.equals(renderedStack.get(DataComponents.ITEM_MODEL))) {
            return 1f;
        }
        long now = System.nanoTime();
        float aim = aimProgress(view, now);
        return Mth.lerp(aim, .72f, .28f) * (1f - .55f * shotKick(view, now));
    }

    private static float shotKick(View view, long now) {
        if (!SHOOT.equals(view.clip)) {
            return 0f;
        }
        // The pack's first kick key is at 17 ms. Give the shared arm and gun pose a readable recovery.
        float age = elapsed(now, view.started);
        float rise = Math.clamp(age / .028f, 0f, 1f);
        float recovery = Math.clamp((.23f - age) / .202f, 0f, 1f);
        return rise * rise * (3f - 2f * rise) * recovery * recovery * (3f - 2f * recovery);
    }

    public static boolean submitFirstPerson(LocalPlayer player, ItemStack renderedStack, PoseStack poses,
                                            SubmitNodeCollector collector, int light) {
        View view = firstPersonView(player);
        if (view == null || !MODEL.equals(renderedStack.get(DataComponents.ITEM_MODEL))
                || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof AvatarRenderer<?> avatar)) {
            return false;
        }

        long now = System.nanoTime();
        Pose frame = sample(view, now, player.getMainArm() == HumanoidArm.LEFT);
        Matrix4f[] transforms = transforms(frame);
        poses.pushPose();
        applyFirstPersonKick(poses, shotKick(view, now) * Mth.lerp(frame.aim, 1f, .56f));
        placeFirstPerson(frame, poses);
        submitGun(frame, transforms, poses, collector, light, OverlayTexture.NO_OVERLAY, !frame.leftHanded);
        if (!player.isInvisible()) {
            submitArm(frame, transforms, poses, collector, player, avatar, HumanoidArm.LEFT, frame.model.leftArm(), light);
            submitArm(frame, transforms, poses, collector, player, avatar, HumanoidArm.RIGHT, frame.model.rightArm(), light);
            // Both submissions share the avatar's model until the hand pass consumes them.
            var arms = avatar.getModel();
            arms.leftSleeve.visible = player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
            arms.rightSleeve.visible = player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
            arms.leftArm.zRot = arms.leftArm.getInitialPose().zRot();
            arms.rightArm.zRot = arms.rightArm.getInitialPose().zRot();
        }
        poses.popPose();
        return true;
    }

    private static void applyFirstPersonKick(PoseStack poses, float strength) {
        if (strength == 0f) {
            return;
        }
        // Recoil pivots near the grip in camera space. Both arms and all gun bones inherit it.
        poses.translate(0, .01f * strength, -.70f + .042f * strength);
        poses.rotateDegrees(Axis.XP, 4.6f * strength);
        poses.translate(0, 0, .70f);
    }

    private static void submitArm(Pose frame, Matrix4f[] transforms, PoseStack poses, SubmitNodeCollector collector,
                                  LocalPlayer player, AvatarRenderer<?> avatar, HumanoidArm authoredArm, int index, int light) {
        HumanoidArm actualArm = frame.leftHanded ? authoredArm.getOpposite() : authoredArm;
        Matrix4f bone = transforms[index];
        Quaternionf rotation = bone.getUnnormalizedRotation(new Quaternionf()).normalize();
        // The pack can stretch its arm to reach the grip. Keep the hand end fixed while using the native length.
        Vector3f end = bone.transformPosition(new Vector3f(frame.model.bones().get(index).pivot()).add(0, ARM_LENGTH, 0));
        Vector3f origin = end.sub(rotation.transform(new Vector3f(0, ARM_LENGTH, 0)));
        poses.pushPose();
        poses.translate(origin.x, origin.y, origin.z);
        poses.mulPose(new Matrix4f().rotation(rotation));
        // Avatar meshes are already in block units. Pair the reflected rig with the opposite native arm.
        poses.scale((frame.leftHanded ? 1f : -1f) / MODEL_UNIT, 1f / MODEL_UNIT, 1f / MODEL_UNIT);
        Identifier skin = player.getSkin().body().texturePath();
        if (actualArm == HumanoidArm.LEFT) {
            avatar.submitLeftHand(poses, collector, light, skin, player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE));
        } else {
            avatar.submitRightHand(poses, collector, light, skin, player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE));
        }
        poses.popPose();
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
        // The held-item layer already rotates the model into the avatar's hand space.
        poses.translate(0, .06f, -.24f);
        poses.rotateDegrees(Axis.XP, frame.aim * 6f);
        float size = frame.model.thirdScale() * MODEL_UNIT;
        poses.scale(frame.leftHanded ? -size : size, size, size);
        Vector3f hand = frame.model.thirdHand();
        poses.translate(-hand.x, -hand.y, -hand.z);
        submitGun(frame, transforms(frame), poses, collector, light, overlay, frame.leftHanded);
        poses.popPose();
    }

    private static void placeFirstPerson(Pose frame, PoseStack poses) {
        var idle = frame.model.idleView();
        var iron = frame.model.ironView();
        Vector3f origin = new Vector3f(idle.position()).lerp(iron.position(), frame.aim);
        // Leave room to see the target over the sights without resizing the gun or the attached arms.
        origin.add(0, .22f * frame.aim, 3.5f * frame.aim);
        Quaternionf orientation = new Quaternionf(idle.rotation()).slerp(iron.rotation(), frame.aim);
        poses.scale(frame.leftHanded ? MODEL_UNIT : -MODEL_UNIT, MODEL_UNIT, MODEL_UNIT);
        poses.mulPose(new Matrix4f().rotation(orientation.conjugate()).translate(-origin.x, -origin.y, -origin.z));
    }

    private static void submitGun(Pose frame, Matrix4f[] transforms, PoseStack poses, SubmitNodeCollector collector,
                                  int light, int overlay, boolean mirrored) {
        collector.submitCustomGeometry(poses, RenderTypes.entityCutout(TEXTURE),
                (pose, vertices) -> mesh(frame, transforms, pose, vertices, light, overlay, mirrored));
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
                             int light, int overlay, boolean mirrored) {
        var bones = frame.model.bones();
        float width = frame.model.textureWidth();
        float height = frame.model.textureHeight();
        for (int i = 0; i < bones.size(); i++) {
            var bone = bones.get(i);
            if (bone.quads().isEmpty()) {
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
                if (mirrored) {
                    emit(vertices, pose, quad.d(), quad.normal(), u1, v1, light, overlay);
                } else {
                    emit(vertices, pose, quad.b(), quad.normal(), u0, v0, light, overlay);
                }
                emit(vertices, pose, quad.c(), quad.normal(), u1, v0, light, overlay);
                if (mirrored) {
                    emit(vertices, pose, quad.b(), quad.normal(), u0, v0, light, overlay);
                } else {
                    emit(vertices, pose, quad.d(), quad.normal(), u1, v1, light, overlay);
                }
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

    record Pose(GunPackModel model, PackAnimation clip, PackAnimation idle, float seconds, float aim, boolean leftHanded) {
    }

    private record Aim(float from, long started) {
    }

    private record View(Snapshot snapshot, String clip, long started, Aim aim, boolean fed, long received) {
    }
}
