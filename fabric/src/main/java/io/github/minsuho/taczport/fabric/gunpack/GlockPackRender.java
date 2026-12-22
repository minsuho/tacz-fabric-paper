package io.github.minsuho.taczport.fabric.gunpack;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import io.github.minsuho.taczport.fabric.GunModels;
import io.github.minsuho.taczport.fabric.KillHudClock;
import io.github.minsuho.taczport.fabric.RefitClient;
import io.github.minsuho.taczport.fabric.gunpack.PackDisplayAssets.Loaded;
import io.github.minsuho.taczport.protocol.ScoutZoomRequest;
import io.github.minsuho.taczport.protocol.ScoutZoomRequest.Marker;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.Kar98Action;
import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.ChargedTrigger;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RifleStock;
import io.github.minsuho.taczport.protocol.GlockProtocol.AudioCue;
import io.github.minsuho.taczport.protocol.GlockProtocol.Effect;
import io.github.minsuho.taczport.protocol.GlockProtocol.Snapshot;
import io.github.minsuho.taczport.protocol.HitFeedback;
import io.github.minsuho.taczport.protocol.InspectDrawReady;
import io.github.minsuho.taczport.protocol.PackObserverShot;
import io.github.minsuho.taczport.protocol.M1014ReloadState.Motion;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.CameraEntityRenderState;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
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
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class GlockPackRender {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static MinigunOverheat minigunOverheat;
    private static final String IDLE = "static_idle";
    private static final String SHOOT = "shoot";
    private static final String SHOOT_BURST = "shoot_burst";
    private static final long MAX_SNAPSHOT_AGE = 1_500_000_000;
    private static final long MUZZLE_FLASH_NANOS = 95_000_000;
    private static final float MODEL_UNIT = 1f / 16f;
    private static final ThreadLocal<Matrix4f> SCOPE_DEPTH_TRANSFORM = ThreadLocal.withInitial(Matrix4f::new);
    private static final float ARM_LENGTH = 12f;
    private static final float RETICLE_AIM_PROGRESS = .85f;
    private static final Uh1Readout UH1_READOUT = new Uh1Readout();
    private static final LocalAim LOCAL_AIM = new LocalAim();
    private static final LocalAimTicks LOCAL_AIM_TICKS = new LocalAimTicks();
    private static final RenderType SCOPE_APERTURE_DEPTH = RenderType.create("scope_aperture_depth",
            RenderSetup.nonOitBuilder(RenderPipeline.builder()
                    .withLocation(Identifier.fromNamespaceAndPath("taczport", "pipeline/scope_aperture_depth"))
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withColorTargetState(new ColorTargetState(Optional.empty(), ColorTargetState.WRITE_NONE))
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .withCull(false)
                    .build()).createRenderSetup());
    private static final RenderPipeline OCULAR_DEPTH_PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath("taczport", "pipeline/ocular_depth"))
            .withVertexShader("core/position_tex")
            .withFragmentShader("core/position_tex")
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(new ColorTargetState(Optional.empty(), ColorTargetState.WRITE_NONE))
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withCull(true)
            .build();
    // PackDisplayAssets reuses the texture IDs of its bounded model slots.
    private static final java.util.function.Function<Identifier, RenderType> OCULAR_DEPTH = net.minecraft.util.Util.memoize(
            texture -> RenderType.create("ocular_depth",
                    RenderSetup.nonOitBuilder(OCULAR_DEPTH_PIPELINE).withTexture("Sampler0", texture).createRenderSetup()));
    private static final Identifier MUZZLE_TEXTURE = Identifier.withDefaultNamespace("textures/particle/flame.png");
    private static final Identifier SPARK_TEXTURE = Identifier.withDefaultNamespace("textures/particle/spark_5.png");
    private static final float M4A1_OBSERVER_FLASH_SECONDS = .045f;
    private static final float M4A1_OBSERVER_FLASH_SCALE = 2.5f;
    private static final float FIRST_PERSON_FLASH_SECONDS = .045f;
    private static final Identifier FIRST_PERSON_FLASH_TEXTURE =
            Identifier.parse("taczport:textures/effect/pistol_muzzle_flash.png");
    private static final float OBSERVER_SMOKE_RANGE_SQUARED = 16f * 16f;
    private static final float MUZZLE_RADIUS = 1.9f;
    private static final Vector3f[][] MUZZLE_PLANES = {
            {new Vector3f(-MUZZLE_RADIUS, -MUZZLE_RADIUS, 0), new Vector3f(MUZZLE_RADIUS, -MUZZLE_RADIUS, 0),
                    new Vector3f(MUZZLE_RADIUS, MUZZLE_RADIUS, 0), new Vector3f(-MUZZLE_RADIUS, MUZZLE_RADIUS, 0)},
            {new Vector3f(0, -MUZZLE_RADIUS, -MUZZLE_RADIUS), new Vector3f(0, -MUZZLE_RADIUS, MUZZLE_RADIUS),
                    new Vector3f(0, MUZZLE_RADIUS, MUZZLE_RADIUS), new Vector3f(0, MUZZLE_RADIUS, -MUZZLE_RADIUS)}
    };
    private static final Vector3f MUZZLE_NORMAL = new Vector3f(0, 0, 1);
    private static final Map<Integer, View> VIEWS = new HashMap<>();
    private static final Map<Integer, List<ObserverFlash>> OBSERVER_FLASHES = new HashMap<>();
    private static final List<AugFlash> AUG_FLASHES = new ArrayList<>();
    private static final Map<GunType, Loaded> MODELS = new HashMap<>();
    private static LoadedOptic optic;
    private static long lastHudHit = Long.MIN_VALUE;
    private static long lastHudKill = Long.MIN_VALUE;
    private static long lastHudHeadshot = Long.MIN_VALUE;
    private static Inspect inspect;
    private static HandSelection handSelection;
    private static VisibleHand visibleHand;
    private static HandSwap handSwap;
    private static HandSwap pendingHandReturn;
    private static LocalDraw localDraw;
    private static SpasSelector spasSelector;
    private static HandReceipt handReceipt;
    private static Inspect lastInspectPose;
    private static long lastInspectPoseFrame;
    private static boolean inspectStoppedByAim;
    private static InspectPredecessor observedInspectPredecessor;
    private static Inspect pendingInspectCamera;
    private static boolean inspectCameraThisFrame;
    private static final Quaternionf INSPECT_CAMERA_SAMPLE = new Quaternionf();
    private static final Quaternionf INSPECT_CAMERA_FRAME = new Quaternionf();
    private static final Matrix4f INSPECT_HAND_ROTATION = new Matrix4f();
    private static final Quaternionf SPAS_WORLD_CAMERA = new Quaternionf();

    private GlockPackRender() {
    }

    public static void register() {
        ClientLifecycleEvents.CLIENT_STARTED.register(GlockPackRender::load);
        PackDisplayAssets.register();
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> updateGunTooltip(stack, lines));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            clear();
            MODELS.values().forEach(loaded -> {
                client.getTextureManager().release(loaded.textureId());
                loaded.texture().close();
            });
            MODELS.clear();
            if (optic != null) {
                client.getTextureManager().release(optic.textureId());
                optic.texture().close();
                optic = null;
            }
            GunPackIcons.close(client);
            PackDisplayAssets.close(client);
            GlockPackAudio.clear(client);
            GunPackShellRender.close(client);
        });
    }

    private static void updateGunTooltip(ItemStack stack, List<Component> lines) {
        if (lines.isEmpty() || !stack.has(DataComponents.CUSTOM_NAME)) {
            return;
        }
        var type = GunPackIcons.ownedGunType(stack);
        if (type == null || !MODELS.containsKey(type)) {
            return;
        }
        // Existing Paper items store this literal even when the client can render the external model.
        var defaultName = Component.literal(type.displayName + " (개발용 임시 모델)");
        if (defaultName.equals(stack.get(DataComponents.CUSTOM_NAME))
                && stack.getStyledHoverName().equals(lines.getFirst())) {
            lines.set(0, Component.literal(type.displayName).withStyle(lines.getFirst().getStyle()));
        }
    }

    private static void load(Minecraft client) {
        Path directory = client.gameDirectory.toPath().resolve("config/taczport/gunpack");
        PackDisplayAssets.start(directory);
        if (!Files.isDirectory(directory)) {
            return;
        }
        if (!Files.isDirectory(directory.resolve("data"))) {
            return;
        }
        GunPackIcons.load(client, directory);
        for (GunType gunType : GunType.values()) {
            load(client, directory, gunType);
        }
        Loaded rifle = MODELS.get(GunType.M4A1);
        if (rifle != null) {
            loadOptic(client, directory, rifle.model());
        }
    }

    public static String ownerHudGunName(String id, Component storedName, String language) {
        return PackDisplayAssets.ownerHudGunName(id, storedName, language);
    }

    public static void endFrame() {
        PackDisplayAssets.endFrame();
        if (handSelection != null) {
            var client = Minecraft.getInstance();
            if (!client.options.getCameraType().isFirstPerson() || client.player != handSelection.player
                    || client.getCameraEntity() != handSelection.player || handSelection.player.isScoping()) {
                clearHandSwap();
            }
        }
        if (spasSelector != null) {
            var client = Minecraft.getInstance();
            var view = firstPersonView(client.player);
            if (!matchesSpasSelector(client, view)) {
                spasSelector = null;
            } else if (!client.options.getCameraType().isFirstPerson()) {
                // Forge advances the runner here and consumes the last camera sample only at hand submission.
                spasSelector.frame(System.nanoTime(), emptySpas(view), client.getSoundManager(), client.player);
            }
        }
        if (minigunOverheat != null) {
            var client = Minecraft.getInstance();
            var loaded = PackDisplayAssets.cachedMinigun();
            long now = System.nanoTime();
            boolean inspecting = inspect != null && elapsed(now, inspect.started) < inspect.clip.duration();
            minigunOverheat.frame(client, now, inspecting,
                    loaded == null ? null : loaded.model().inspectAudio().minigun());
        }
        var current = inspect;
        if (current != null && current.audio != null) {
            var client = Minecraft.getInstance();
            if (!client.options.getCameraType().isFirstPerson()) {
                var view = firstPersonView(client.player);
                if (view != null) {
                    advanceInspectFrameAudio(current, client, view, view.model(), System.nanoTime());
                }
            }
        }
        if (OBSERVER_FLASHES.isEmpty() && AUG_FLASHES.isEmpty()) {
            return;
        }
        var client = Minecraft.getInstance();
        long now = System.nanoTime();
        AUG_FLASHES.removeIf(flash -> finishAugFrame(client, flash, now));
        OBSERVER_FLASHES.values().removeIf(flashes -> {
            flashes.removeIf(flash -> finishObserverFrame(client, flash, now));
            return flashes.isEmpty();
        });
    }

    public static void acceptObserverShot(Minecraft client, PackObserverShot shot) {
        if (client.level != null) {
            OBSERVER_FLASHES.computeIfAbsent(shot.entityId(), ignored -> new ArrayList<>())
                    .add(new ObserverFlash(client.level, shot));
        }
    }

    private static boolean finishObserverFrame(Minecraft client, ObserverFlash flash, long now) {
        if (client.level != flash.level) {
            return true;
        }
        if (flash.until == 0) {
            // No matching model was actually submitted this frame, including off-screen or unsupported poses.
            spawnObserverFallback(client, flash.shot);
            return true;
        }
        flash.submitted = false;
        return now >= flash.until;
    }

    private static void spawnObserverFallback(Minecraft client, PackObserverShot shot) {
        spawnWorldMuzzle(client.level, shot.x(), shot.y(), shot.z());
    }

    private static boolean finishAugFrame(Minecraft client, AugFlash flash, long now) {
        if (client.level != flash.level) {
            return true;
        }
        if (flash.until == 0) {
            // Receipt could precede a slot or camera change in the same client frame.
            var pos = flash.fallback;
            spawnWorldMuzzle(flash.level, pos.x, pos.y, pos.z);
            return true;
        }
        flash.submitted = false;
        return now >= flash.until;
    }

    private static void spawnWorldMuzzle(ClientLevel level, double x, double y, double z) {
        var random = level.getRandom();
        for (int i = 0; i < 3; i++) {
            level.addParticle(ParticleTypes.FLAME, x + random.nextGaussian() * .04,
                    y + random.nextGaussian() * .04, z + random.nextGaussian() * .04,
                    random.nextGaussian() * .01, random.nextGaussian() * .01, random.nextGaussian() * .01);
        }
    }

    private static void load(Minecraft client, Path directory, GunType gunType) {
        TextureResources texture = null;
        try {
            GunPackModel loaded = GunPackModel.read(directory, gunType);
            int atlasScale;
            try (var stream = new BufferedInputStream(loaded.openTexture())) {
                atlasScale = checkPng(stream, loaded.textureWidth(), loaded.textureHeight(), gunType != GunType.GLOCK_17);
                try (NativeImage image = NativeImage.read(stream)) {
                    texture = TextureResources.from2dImage(() -> "TaCZ external " + gunType.displayName + " albedo", image);
                }
            }
            Identifier textureId = Identifier.parse(gunType.modelId + "_albedo");
            client.getTextureManager().registerProvider(textureId, new ExternalTextureProvider(texture));
            MODELS.put(gunType, new Loaded(loaded, textureId, texture));
            GlockPackAudio.load(directory, gunType);
            switch (gunType.kind()) {
                case GLOCK_17, DEAGLE, M4A1, HK416D, B93R ->
                        GunPackShellRender.load(client, directory, gunType, loaded);
            }
            LOGGER.info("Loaded external TaCZ {}: {} bones, {} clips, {}x{} UV atlas, {}x PNG scale",
                    gunType.displayName, loaded.bones().size(), loaded.clips().size(), loaded.textureWidth(),
                    loaded.textureHeight(), atlasScale);
        } catch (IOException | RuntimeException error) {
            if (texture != null) {
                texture.close();
            }
            LOGGER.warn("Could not load the external {} pack. Using the development item model: {}",
                    gunType.displayName, error.toString());
        }
    }

    private static void loadOptic(Minecraft client, Path directory, GunPackModel rifle) {
        TextureResources texture = null;
        try {
            var decoded = OpticPackModel.readLegacyExp3(directory, rifle);
            try (var image = decoded.image()) {
                texture = TextureResources.from2dImage(() -> "TaCZ external EXP3 albedo", image);
            }
            var loaded = decoded.model();
            Identifier textureId = Identifier.parse("taczport:external_exp3_albedo");
            client.getTextureManager().registerProvider(textureId, new ExternalTextureProvider(texture));
            optic = new LoadedOptic(loaded, textureId, texture);
            LOGGER.info("Loaded external TaCZ {} on scope_pos; ADS zoom={}, model FOV={}",
                    GunType.M4A1_OPTIC_ID, loaded.zoom(), loaded.modelFov());
        } catch (IOException | RuntimeException error) {
            if (texture != null) {
                texture.close();
            }
            LOGGER.warn("Could not load the external EXP3 sight. Using M4A1 iron sights: {}", error.toString());
        }
    }

    static TextureResources attachmentTexture(Path path, int width, int height, String label) throws IOException {
        try (var stream = new BufferedInputStream(Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS))) {
            checkPng(stream, width, height, true);
            try (NativeImage image = NativeImage.read(stream)) {
                return TextureResources.from2dImage(() -> label, image);
            }
        }
    }

    static int checkPng(BufferedInputStream stream, int width, int height, boolean allowScaledAtlas) throws IOException {
        var size = pngSize(stream);
        int pixelsWide = size.width();
        int pixelsHigh = size.height();
        if (pixelsWide == width && pixelsHigh == height) {
            return 1;
        }
        // The official higher-resolution textures preserve the geometry's UV coordinates.
        if (allowScaledAtlas && pixelsWide > width && pixelsWide <= 4096 && pixelsHigh <= 4096
                && pixelsWide % width == 0 && pixelsHigh == height * (pixelsWide / width)) {
            return pixelsWide / width;
        }
        throw new IOException("TaCZ texture dimensions do not match its geometry");
    }

    static PngSize pngSize(BufferedInputStream stream) throws IOException {
        stream.mark(24);
        byte[] bytes = stream.readNBytes(24);
        stream.reset();
        if (bytes.length != 24) {
            throw new IOException("Truncated TaCZ texture");
        }
        ByteBuffer info = ByteBuffer.wrap(bytes);
        if (info.getLong() != 0x89504e470d0a1a0aL || info.getInt() != 13 || info.getInt() != 0x49484452) {
            throw new IOException("Invalid TaCZ PNG header");
        }
        return new PngSize(info.getInt(), info.getInt());
    }

    record PngSize(int width, int height) {}

    private static final ScoutZoom SCOUT_ZOOM = new ScoutZoom();

    private static boolean persistentScoutZoom;

    public static ScoutZoomRequest tickScoutZoom(Minecraft client, boolean pressed, boolean persistent) {
        persistentScoutZoom = persistent;
        if (!pressed && (persistent || !SCOUT_ZOOM.alternate())) {
            return null;
        }
        var player = client.player;
        var view = firstPersonView(player);
        if (view == null) {
            SCOUT_ZOOM.clear();
            return null;
        }
        var markers = player.getMainHandItem().getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY).strings();
        String id = variableOptic(markers);
        if (id == null) {
            SCOUT_ZOOM.clear();
            return null;
        }
        int slot = player.getInventory().getSelectedSlot();
        if (!persistent) {
            SCOUT_ZOOM.track(view.snapshot.equipment(), slot, id);
        }
        if (pressed && view.snapshot.aiming() && client.gui.screen() == null && client.isWindowActive()
                && client.options.getCameraType().isFirstPerson() && client.getCameraEntity() == player
                && !player.isSpectator()) {
            var scope = opticFor(player.getMainHandItem(), view.model());
            if (scope != null && scope.model().viewCount() == ScoutZoomRequest.viewCount(id)) {
                if (persistent) {
                    var marker = Marker.read(markers);
                    if (marker != null) {
                        return new ScoutZoomRequest(view.snapshot.session(), view.snapshot.equipment(), slot,
                                marker.revision(), (ScoutZoomRequest.savedSelection(id, marker.selection()) + 1)
                                        % ScoutZoomRequest.viewCount(id));
                    }
                } else {
                    SCOUT_ZOOM.advance(ScoutZoomRequest.viewCount(id));
                }
            }
        }
        return null;
    }

    public static void clearScoutZoom() {
        SCOUT_ZOOM.clear();
    }

    private static String variableOptic(List<String> markers) {
        if (markers.contains(GunPackCatalog.SCOUT_ID)) {
            return GunPackCatalog.SCOUT_ID;
        }
        if (markers.contains(GunPackCatalog.MK5HD_ID)) {
            return GunPackCatalog.MK5HD_ID;
        }
        if (markers.contains(GunPackCatalog.XL50_ID)) {
            return GunPackCatalog.XL50_ID;
        }
        if (markers.contains(GunPackCatalog.ELCAN_ID)) {
            return GunPackCatalog.ELCAN_ID;
        }
        if (markers.contains(GunPackCatalog.HAMR_ID)) {
            return GunPackCatalog.HAMR_ID;
        }
        if (markers.contains(GunPackCatalog.LPVO_ID)) {
            return GunPackCatalog.LPVO_ID;
        }
        if (markers.contains(GunPackCatalog.VUDU_ID)) {
            return GunPackCatalog.VUDU_ID;
        }
        if (markers.contains(GunPackCatalog.AMG_10_ID)) {
            return GunPackCatalog.AMG_10_ID;
        }
        if (markers.contains(GunPackCatalog.XM157_ID)) {
            return GunPackCatalog.XM157_ID;
        }
        return markers.contains(GunPackCatalog.REAP_IR_ID) ? GunPackCatalog.REAP_IR_ID : null;
    }

    private static int selectedOpticView(ItemStack stack, View view) {
        var markers = stack.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY).strings();
        String id = variableOptic(markers);
        if (id == null) {
            return 0;
        }
        if (persistentScoutZoom) {
            return ScoutZoomRequest.savedSelection(id, Marker.selection(markers));
        }
        return SCOUT_ZOOM.selection(view.snapshot.equipment(), view.slot, id);
    }

    public static void beginCameraFovFrame(Minecraft client, long nanos) {
        LOCAL_AIM_TICKS.fovFrame = nanos;
        var player = client.player;
        if (player == null || !client.options.getCameraType().isFirstPerson() || client.getCameraEntity() != player
                || player.isSpectator() || !player.isAlive()) {
            LOCAL_AIM_TICKS.clearCameraFov();
            LOCAL_AIM_TICKS.hand.clear();
        }
    }

    public static float worldFov(LocalPlayer player, float original, boolean fallbackAim, float partialTick) {
        View view = firstPersonView(player);
        var loaded = view == null ? null : view.model();
        if (loaded == null) {
            LOCAL_AIM_TICKS.clearCameraFov();
            return fallbackAim ? original * .88f : original;
        }
        var stack = player.getMainHandItem();
        if (!LOCAL_AIM_TICKS.active(player, view, stack)) {
            LOCAL_AIM_TICKS.clearCameraFov();
            return original;
        }
        LoadedOptic sight = opticFor(stack, loaded);
        var curve = loaded.model().cameraFov().world();
        float aim = curve.progress(LOCAL_AIM_TICKS.progress.sample(partialTick));
        float zoom = sight == null ? loaded.model().ironZoom() : sight.model().zoom(selectedOpticView(stack, view));
        float magnification = 1f + (zoom - 1f) * aim;
        float target = magnification > 0f && Float.isFinite(magnification)
                ? (float) Math.toDegrees(2 * Math.atan(Math.tan(Math.toRadians(original) * .5) / magnification)) : original;
        return LOCAL_AIM_TICKS.worldFov.sample(LOCAL_AIM_TICKS.fovFrame, original, target, curve.smooth());
    }

    public static ViewRecoilTrack startViewRecoil(LocalPlayer player, String id, long millis) {
        var profile = PackDisplayAssets.viewRecoil(id);
        if (profile == null) {
            return null;
        }
        var view = firstPersonView(player);
        var stack = player.getMainHandItem();
        var sight = view == null ? null : opticFor(stack, view.model());
        float aim = LOCAL_AIM_TICKS.sample(Minecraft.getInstance(), player, view, stack);
        float zoom = sight == null ? profile.ironZoom() : sight.model().zoom(selectedOpticView(stack, view));
        boolean crawling = player.getPose() == net.minecraft.world.entity.Pose.SWIMMING && !player.isSwimming();
        return profile.start(millis, aim, zoom, crawling, PackDisplayAssets.recoilAttachments(id, stack), Math::random);
    }

    public static boolean hasMuzzle(GunType gunType) {
        Loaded rifle = MODELS.get(gunType);
        return rifle != null && rifle.model().muzzleFlash() >= 0;
    }

    public static boolean canRenderPackMuzzle(Minecraft client, LocalPlayer player, String id) {
        if (id == null || player == null || !client.options.getCameraType().isFirstPerson()
                || client.getCameraEntity() != player || player.isSpectator() || !player.getOffhandItem().isEmpty()
                || player.isFallFlying() || player.isSwimming() || player.isSleeping()
                || !id.equals(GunPackIcons.ownedPackGun(player.getMainHandItem()))) {
            return false;
        }
        var loaded = PackDisplayAssets.model(id);
        return loaded != null && loaded.model().packMuzzle() != null;
    }

    public static float modelFov(LocalPlayer player, float original, float partialTick) {
        View view = firstPersonView(player);
        var loaded = view == null ? null : view.model();
        if (loaded == null) {
            LOCAL_AIM_TICKS.clearCameraFov();
            return original;
        }
        var stack = player.getMainHandItem();
        if (!LOCAL_AIM_TICKS.active(player, view, stack)) {
            LOCAL_AIM_TICKS.clearCameraFov();
            return original;
        }
        LoadedOptic sight = opticFor(stack, loaded);
        var curve = loaded.model().cameraFov().model();
        float aim = curve.progress(LOCAL_AIM_TICKS.progress.sample(partialTick));
        float hip = loaded.model().modelFov();
        float aimFov = sight == null ? loaded.model().aimModelFov() : sight.model().modelFov(selectedOpticView(stack, view));
        float target = Mth.lerp(aim, hip, aimFov);
        return LOCAL_AIM_TICKS.modelFov.sample(LOCAL_AIM_TICKS.fovFrame, hip,
                target > 0f && target < 180f ? target : hip, curve.smooth());
    }

    private static LoadedOptic opticFor(ItemStack gun, Loaded loaded) {
        var model = gun.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY);
        if (loaded != null) {
            String m4a1Sight = GunModels.m4a1PackSight(gun);
            if (m4a1Sight != null) {
                return PackDisplayAssets.scope(GunType.M4A1.packId, m4a1Sight, loaded.model());
            }
            String gunId = GunPackIcons.ownedPackGun(gun);
            for (String scopeId : model.strings()) {
                if (gunId == null && GunPackCatalog.isPistolSight(scopeId)) {
                    if (GunModels.matches(gun, GunType.GLOCK_17)) {
                        return PackDisplayAssets.scope(GunType.GLOCK_17.packId, scopeId, loaded.model());
                    }
                    if (GunModels.matches(gun, GunType.B93R)) {
                        return PackDisplayAssets.scope(GunType.B93R.packId, scopeId, loaded.model());
                    }
                }
                if (gunId == null && (GunPackCatalog.SIGHT_T1_ID.equals(scopeId) || GunPackCatalog.CONTENDER_ID.equals(scopeId)
                        || GunPackCatalog.usesStandardSightHosts(scopeId)) && GunModels.matches(gun, GunType.DEAGLE)) {
                    return PackDisplayAssets.scope(GunType.DEAGLE.packId, scopeId, loaded.model());
                }
                if (gunId == null && (GunPackCatalog.isMediumScope(scopeId) || GunPackCatalog.usesStandardSightHosts(scopeId))
                        && GunModels.matches(gun, GunType.HK416D)) {
                    return PackDisplayAssets.scope(GunType.HK416D.packId, scopeId, loaded.model());
                }
                if (GunPackCatalog.supportedScope(scopeId)) {
                    if (gunId != null) {
                        return PackDisplayAssets.scope(gunId, scopeId, loaded.model());
                    }
                    break;
                }
            }
            if (gunId != null && loaded.model().displayScope() != null) {
                return PackDisplayAssets.scope(gunId, loaded.model().displayScope(), loaded.model());
            }
        }
        return GunModels.hasM4A1Optic(gun) ? optic : null;
    }

    public static void tickInspect(Minecraft client, boolean pressed, boolean busy, boolean overheated, InspectDrawReady drawReady) {
        var player = client.player;
        if (inspect == null && !pressed && !InspectAudio.hasStandalone()) {
            return;
        }
        var view = firstPersonView(player);
        if (InspectAudio.hasStandalone()) {
            if (view == null || !player.isAlive() || view.snapshot.reloading()) {
                InspectAudio.stopStandalone(client.getSoundManager());
            } else {
                InspectAudio.endIfSwitched(client.getSoundManager(), view.snapshot.equipment(), view.slot);
            }
        }
        if (view == null || player.isSpectator() || !player.isAlive() || client.getCameraEntity() != player
                || client.gui.screen() != null
                || view.snapshot.reloading() || busy || view.snapshot.aiming() || client.options.keyUse.isDown()) {
            if (inspect != null && view != null && inspect.matches(view)
                    && (view.snapshot.aiming() || client.options.keyUse.isDown())) {
                inspectStoppedByAim = true;
            }
            discardInspect();
            return;
        }
        long now = System.nanoTime();
        var loaded = view.model();
        var current = inspect;
        if (current != null && current.matches(view) && current.model == loaded) {
            // Re-entry stops the old main track in Forge and leaves it idle at the next update.
            if (elapsed(now, current.started) < current.clip.duration() && (!pressed || !current.modeExited)) {
                if (pressed) {
                    playInspectStandalone(client, player, view, loaded);
                    discardInspect();
                } else {
                    current.advanceAudio(client, player, now);
                }
                return;
            }
            if (!pressed) {
                current.advanceAudio(client, player, now);
            }
        }
        inspect = null;
        if (!pressed || loaded == null || firstPersonAim(view, player.getMainHandItem(), now) > 0f) {
            return;
        }
        var action = loaded.model().clips().get(view.clip);
        var stack = player.getMainHandItem();
        float actionAge = elapsed(now, view.started);
        boolean drawing = "draw".equals(view.clip);
        boolean actionRunning = action != null && !IDLE.equals(view.clip) && actionAge < action.duration();
        // The shared Taurus state machine returns to idle as soon as charge_out starts.
        boolean chargeRetreat = actionRunning && isChargeRetreat(view);
        if (actionRunning && !chargeRetreat && (!drawing || drawReady == null || !drawReady.matches(view.snapshot, view.slot)
                || !GunPackIcons.matchesInspectItem(stack, drawReady.item()))) {
            return;
        }
        String id = view.packId == null ? view.gunType.packId : view.packId;
        int ammo = GunType.inventoryFed(id) ? view.snapshot.reserve() : view.snapshot.magazine();
        String name = InspectAnimation.clip(id, ammo, view.snapshot.chambered(),
                MagazineRig.equippedTier(id, stack), view.burstMode, overheated);
        playInspectStandalone(client, player, view, loaded);
        var clip = name == null ? null : loaded.model().clips().get(name);
        if (clip != null) {
            var last = lastInspectPose;
            boolean followsInspect = last != null && last.matches(view) && last.model == loaded && last.started >= view.started;
            var draw = drawing && handSwap == null && localDraw != null && localDraw.matches(view)
                    && GunPackIcons.matchesInspectItem(stack, localDraw.selection.item) ? localDraw : null;
            String drawClip = draw == null ? view.clip : draw.clip;
            var predecessor = followsInspect ? last.clip
                    : drawing ? loaded.model().clips().get(drawClip) : chargeRetreat ? action : null;
            if (!followsInspect && drawing && handSwap != null && handSwap.drawAt == Long.MIN_VALUE
                    && handReceipt != null && handReceipt.matches(view, handSelection, handSwap.previousEquipment)) {
                // The server can allow inspect before this swap ever submits the new draw.
                predecessor = null;
            }
            String previousName = followsInspect ? last.name : drawClip;
            long previousStarted = followsInspect ? last.started : view.started;
            float stoppedFor = predecessor == null ? 0f
                    : Math.max(0f, elapsed(now, previousStarted)
                            - (followsInspect ? last.visualEnd : predecessor.duration()));
            boolean aimRestart = followsInspect && inspectStoppedByAim && lastInspectPoseFrame >= last.started;
            var observed = observedInspectPredecessor;
            boolean observedHandoff = predecessor != null && observed != null
                    && observed.matches(view, loaded, previousName, previousStarted) && (!followsInspect || observed.stopped)
                    && (observed.drawOrigin == null || localDraw != null && observed.drawOrigin == localDraw.origin
                            && localDraw.matches(view) && GunPackIcons.matchesInspectItem(stack, observed.drawOrigin.item));
            if (!followsInspect && draw != null
                    && (!observedHandoff || observed.drawOrigin != draw.origin || draw.started == Long.MIN_VALUE
                            || draw.interrupted || view.drawOrigin.interrupted)) {
                // The outgoing pose must have been submitted by this draw and the current model.
                predecessor = null;
                observedHandoff = false;
            }
            long previousFrame = aimRestart ? lastInspectPoseFrame
                    : observedHandoff ? observed.frame : Long.MIN_VALUE;
            if (previousFrame != Long.MIN_VALUE) {
                stoppedFor = elapsed(now, previousFrame);
            }
            // Forge's stopped runner keeps its last update time. A long idle consumes the whole transition.
            if (previousFrame != Long.MIN_VALUE ? now - previousFrame >= InspectPose.ENTER_NANOS : stoppedFor >= InspectPose.ENTER_SECONDS) {
                predecessor = null;
            }
            var trackEnds = loaded.model().inspectPredecessorEnds();
            float fromTime = predecessor == null ? 0f : aimRestart ? trackEnds.getOrDefault(last.name, predecessor.duration())
                    : observedHandoff ? observed.progress
                    : !followsInspect && actionRunning ? actionAge : predecessor.duration();
            float visualEnd = Kar98Action.GUN_ID.equals(id) && "inspect_empty".equals(name)
                    ? Math.min(clip.duration(), trackEnds.getOrDefault(name, clip.duration())) : clip.duration();
            inspect = new Inspect(view.snapshot.entityId(), view.snapshot.equipment(), view.slot, loaded, name, clip, now,
                    loaded.model().inspectAudio().track(name, now, clip.duration()), predecessor, stoppedFor, visualEnd,
                    fromTime, previousFrame, false);
            if (view.gunType == GunType.M4A1 && handReceipt != null && handReceipt.equipment == view.snapshot.equipment()) {
                handReceipt.action = true;
            }
            if (minigunOverheat != null && GunType.MINIGUN_ID.equals(id)) {
                minigunOverheat.inspectStarted();
            }
            lastInspectPose = inspect;
            lastInspectPoseFrame = Long.MIN_VALUE;
            inspectStoppedByAim = false;
            inspect.advanceAudio(client, player, now);
        }
    }

    public static void beginInspectCameraFrame(Minecraft client) {
        if (observedInspectPredecessor != null && !client.options.getCameraType().isFirstPerson()) {
            observedInspectPredecessor = null;
        }
        if (inspect != null && !client.options.getCameraType().isFirstPerson()) {
            lastInspectPoseFrame = Long.MIN_VALUE;
        }
        var previous = pendingInspectCamera;
        pendingInspectCamera = null;
        inspectCameraThisFrame = false;
        SPAS_WORLD_CAMERA.identity();
        var player = client.player;
        if ((previous == null && spasSelector == null) || player == null || !client.options.bobView().get()
                || client.getCameraEntity() != player
                || player.isSpectator() || !player.isAlive()) {
            return;
        }
        var view = firstPersonView(player);
        if (view == null) {
            return;
        }
        if (previous == null || !client.options.getCameraType().isFirstPerson()
                || !previous.matches(view) || previous.model != view.model()) {
            captureSpasWorldCamera(client, player, view);
            return;
        }
        INSPECT_CAMERA_FRAME.set(INSPECT_CAMERA_SAMPLE);
        float aim = firstPersonAim(view, player.getMainHandItem(), System.nanoTime());
        if (aim > 0f) {
            var stack = player.getMainHandItem();
            var sight = opticFor(stack, previous.model);
            float zoom = sight == null ? previous.model.model().ironZoom()
                    : sight.model().zoom(selectedOpticView(stack, view));
            INSPECT_CAMERA_FRAME.identity().slerp(INSPECT_CAMERA_SAMPLE, 1f - aim + aim / (float) Math.sqrt(zoom));
        }
        INSPECT_HAND_ROTATION.rotation(INSPECT_CAMERA_FRAME);
        inspectCameraThisFrame = true;
    }

    private static void captureSpasWorldCamera(Minecraft client, LocalPlayer player, View view) {
        if (spasSelector == null || !spasSelector.hasWorldCamera() || !matchesSpasSelector(client, view)) {
            return;
        }
        var stack = player.getMainHandItem();
        float aim = LOCAL_AIM_TICKS.sample(client, player, view, stack);
        float weight = 1f;
        if (aim > 0f) {
            var model = view.model();
            var sight = opticFor(stack, model);
            float zoom = sight == null ? model.model().ironZoom() : sight.model().zoom(selectedOpticView(stack, view));
            weight = 1f - aim + aim / (float) Math.sqrt(zoom);
        }
        spasSelector.copyWorldCamera(weight, SPAS_WORLD_CAMERA);
    }

    public static boolean inspectWorldRotation(float pitch, float yaw, Quaternionf target) {
        if (inspectCameraThisFrame) {
            InspectPose.worldRotation(INSPECT_CAMERA_FRAME, pitch, yaw, target);
        }
        return inspectCameraThisFrame;
    }

    public static boolean worldAnimationRotation(float pitch, float yaw, Quaternionf target) {
        if (inspectWorldRotation(pitch, yaw, target)) {
            return true;
        }
        if (SPAS_WORLD_CAMERA.equals(0f, 0f, 0f, 1f)) {
            return false;
        }
        InspectPose.worldRotation(SPAS_WORLD_CAMERA, pitch, yaw, target);
        return true;
    }

    private static void captureInspectCamera(Inspect current, float seconds, long now) {
        var mix = inspectMix(current, seconds, now);
        lastInspectPoseFrame = now;
        if (InspectPose.camera(current.clip, seconds, mix, INSPECT_CAMERA_SAMPLE)) {
            pendingInspectCamera = current;
        }
    }

    private static void captureInspectPredecessor(View view, Loaded loaded, Pose frame, long now,
                                                   long visualDrawAt, LocalDraw local) {
        var last = lastInspectPose;
        boolean followsInspect = last != null && last.matches(view) && last.model == loaded && last.started >= view.started;
        if (!followsInspect && !"draw".equals(view.clip) && !isChargeRetreat(view)) {
            return;
        }
        boolean drawing = !followsInspect && "draw".equals(view.clip);
        String name = followsInspect ? last.name : drawing && local != null ? local.clip : view.clip;
        long started = followsInspect ? last.started : view.started;
        var clip = followsInspect ? last.clip : loaded.model().clips().get(name);
        if (clip == null) {
            return;
        }
        var observed = observedInspectPredecessor;
        var drawOrigin = !followsInspect && local != null ? local.origin : null;
        if (drawOrigin != null && local.interrupted) {
            if (observed != null && observed.drawOrigin == drawOrigin) {
                observedInspectPredecessor = null;
            }
            return;
        }
        if (observed == null || !observed.matches(view, loaded, name, started) || observed.drawOrigin != drawOrigin) {
            if (frame.clip != clip || (followsInspect && inspect != last)) {
                return;
            }
            observed = new InspectPredecessor(view, loaded, name, started, drawOrigin);
            observedInspectPredecessor = observed;
        }
        if (!observed.stopped) {
            // The outgoing runner keeps the frame that sampled its endpoint, even after it stops.
            float end = loaded.model().inspectPredecessorEnds().getOrDefault(name, clip.duration());
            long displayedStart = drawing && visualDrawAt != Long.MIN_VALUE ? visualDrawAt : started;
            observed.frame = now;
            observed.progress = Math.min(drawOrigin != null && frame.clip == clip
                    ? frame.seconds : elapsed(now, displayedStart), end);
            observed.stopped = (now - displayedStart) / 1e9 > end;
        }
    }

    private static void discardInspect() {
        if (inspect != null) {
            observedInspectPredecessor = null;
        }
        inspect = null;
    }

    private static InspectPose.Mix inspectMix(Inspect current, float seconds, long now) {
        if (current == null || current.predecessor == null) {
            return null;
        }
        if (current.predecessorFrame != Long.MIN_VALUE) {
            long elapsed = now - current.predecessorFrame;
            if (elapsed >= InspectPose.ENTER_NANOS) {
                return null;
            }
            // Forge mixes shared channels before it advances the incoming track for this frame.
            float target = lastInspectPoseFrame >= current.started ? elapsed(lastInspectPoseFrame, current.started) : 0f;
            return new InspectPose.Mix(current.predecessor, current.fromTime, target, InspectPose.transitionNanos(elapsed));
        }
        return current.stoppedFor + seconds < InspectPose.ENTER_SECONDS
                ? new InspectPose.Mix(current.predecessor, current.fromTime, seconds, current.transition(seconds)) : null;
    }

    private static void playInspectStandalone(Minecraft client, LocalPlayer player, View view, Loaded loaded) {
        String id = view.packId == null ? view.gunType.packId : view.packId;
        int ammo = GunType.inventoryFed(id) ? view.snapshot.reserve() : view.snapshot.magazine();
        InspectAudio.startStandalone(client.getSoundManager(), player, view.snapshot.equipment(), view.slot,
                loaded.model().inspectAudio(), ammo, view.snapshot.chambered());
    }

    private static Inspect activeInspect(View view, Loaded loaded, long now) {
        var current = inspect;
        return current != null && current.matches(view) && current.model == loaded
                && elapsed(now, current.started) < current.clip.duration() ? current : null;
    }

    private static Inspect visualInspect(View view, Loaded loaded, long now) {
        // Kar98's empty clip declares more time than its final visual channel or event.
        // Keep the existing inspect and audio clocks for HUD, input and playback.
        var current = activeInspect(view, loaded, now);
        if (current == null || elapsed(now, current.started) <= current.visualEnd) {
            return current;
        }
        // Forge submits the terminal pose on the first render that crosses the track boundary.
        return lastInspectPoseFrame >= current.started
                && elapsed(lastInspectPoseFrame, current.started) < current.visualEnd ? current : null;
    }

    private static void advanceInspectFrameAudio(Inspect current, Minecraft client, View view, Loaded loaded, long now) {
        var player = client.player;
        if (current.matches(view) && current.model == loaded && player != null && client.getCameraEntity() == player
                && player.isAlive() && !player.isSpectator() && client.gui.screen() == null
                && !view.snapshot.reloading() && !view.snapshot.aiming() && !client.options.keyUse.isDown()) {
            current.advanceAudio(client, player, now);
        }
    }

    public static void inspectModeChanged(int entity, long equipment) {
        View view = VIEWS.get(entity);
        var current = inspect;
        if (current == null || view == null || !current.matches(view) || view.snapshot.equipment() != equipment
                || !InspectAnimation.interruptsOnMode(view.packId == null ? view.gunType.packId : view.packId)) {
            return;
        }
        if (GunType.SPAS_12_ID.equals(view.packId) && current.model == view.model()) {
            if (current.modeExited) {
                return;
            }
            // Forge leaves the incoming runner attached when stopping an outgoing runner during a mix.
            long lastFrame = Math.max(current.started, lastInspectPoseFrame);
            if (inspectMix(current, elapsed(lastFrame, current.started), lastFrame) != null) {
                inspect = current.withModeExit();
                lastInspectPose = inspect;
                return;
            }
        }
        discardInspect();
    }

    public static boolean drawHudCrosshair(Minecraft client, GuiGraphicsExtractor graphics) {
        var player = client.player;
        if (player == null || client.getCameraEntity() != player
                || client.gameMode == null || client.gameMode.getPlayerMode() == GameType.SPECTATOR || player.isSpectator()) {
            return false;
        }
        View view = firstPersonView(player);
        if (view == null) {
            return false;
        }
        boolean firstPerson = client.options.getCameraType().isFirstPerson();
        if (client.gui.hud.isHidden()) {
            return firstPerson;
        }
        long now = System.nanoTime();
        drawHitMarker(graphics, now);
        if (!firstPerson) {
            return false;
        }
        if (view.snapshot.reloading() || RefitClient.isRefitScreen(client.gui.screen())
                || (inspect != null && !inspect.modeExited && activeInspect(view, view.model(), now) != null)) {
            return true;
        }
        String id = view.packId != null ? view.packId : view.gunType.packId;
        ItemStack held = player.getMainHandItem();
        float aim = LOCAL_AIM_TICKS.sample(client, player, view, held);
        if (aim > .9f && !PackDisplayAssets.hudKeepsCrosshairWhenAimed(id)) {
            return true;
        }
        if (GunType.SPAS_12_ID.equals(id) && firstPersonAim(view, held, now) == 1f) {
            // The SPAS-12 state machine overrides its display flag at full ADS with a scope installed.
            for (String marker : held.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY).strings()) {
                if (GunPackCatalog.supportedScope(marker)) {
                    return true;
                }
            }
        }
        if (PackDisplayAssets.hidesHudCrosshair()) {
            return true;
        }
        Identifier crosshair = PackDisplayAssets.crosshair();
        if (crosshair == null) {
            return false;
        }
        graphics.nextStratum();
        graphics.blit(GuiPipeline.TEXTURED, crosshair, graphics.guiWidth() / 2 - 8, graphics.guiHeight() / 2 - 8,
                0, 0, 16, 16, 16, 16, 0xE6FFFFFF);
        return true;
    }

    public static void markHit(HitFeedback feedback, long now) {
        if (feedback == HitFeedback.KILL) {
            lastHudKill = now;
        } else {
            lastHudHit = now;
        }
    }

    public static void markHeadshot(HitFeedback feedback, long now) {
        markHit(feedback, now);
        lastHudHeadshot = now;
    }

    private static void drawHitMarker(GuiGraphicsExtractor graphics, long now) {
        Identifier texture = PackDisplayAssets.hitMarker();
        if (texture == null) {
            return;
        }
        long killAge = now - lastHudKill;
        boolean kill = lastHudKill != Long.MIN_VALUE && killAge >= 0 && killAge < 300_000_000L;
        long age = kill ? killAge : now - lastHudHit;
        if ((!kill && lastHudHit == Long.MIN_VALUE) || age < 0 || age >= 300_000_000L) {
            return;
        }
        float fraction = (age / 1_000_000L) / 300f;
        float offset = 4f + (kill ? 4f * fraction : 0f);
        float x = graphics.guiWidth() / 2f - 8;
        float y = graphics.guiHeight() / 2f - 8;
        long headshotAge = now - lastHudHeadshot;
        boolean headshot = lastHudHeadshot != Long.MIN_VALUE && headshotAge >= 0 && headshotAge < 300_000_000L;
        int tint = Math.round(255f * (1f - fraction)) << 24 | (headshot ? 0xFF0000 : 0xFFFFFF);
        graphics.nextStratum();
        graphics.blit(GuiPipeline.TEXTURED, texture, (int) (x - offset), (int) (y - offset),
                0, 0, 8, 8, 16, 16, tint);
        graphics.blit(GuiPipeline.TEXTURED, texture, (int) (x + 8 + offset), (int) (y - offset),
                8, 0, 8, 8, 16, 16, tint);
        graphics.blit(GuiPipeline.TEXTURED, texture, (int) (x - offset), (int) (y + 8 + offset),
                0, 8, 8, 8, 16, 16, tint);
        graphics.blit(GuiPipeline.TEXTURED, texture, (int) (x + 8 + offset), (int) (y + 8 + offset),
                8, 8, 8, 8, 16, 16, tint);
    }

    private static View firstPersonView(LocalPlayer player) {
        View view = player == null ? null : VIEWS.get(player.getId());
        return view != null && view.matches(player.getMainHandItem())
                && (view.slot < 0 || view.slot == player.getInventory().getSelectedSlot())
                && hasReturnedHandAuthority(player, view.gunType, view.snapshot) ? view : null;
    }

    public static void extractObserverPose(AvatarRenderState state) {
        View view = VIEWS.get(state.id);
        Pose frame = null;
        if (!state.isSpectator && !state.isFallFlying
                && state.swimAmount == 0f && !state.hasPose(net.minecraft.world.entity.Pose.SLEEPING)) {
            frame = observerFrame(view, state.getMainHandItemStack(), state.mainArm == HumanoidArm.LEFT);
        }
        GlockObserverPose.set(state, frame == null ? null : new GlockObserverPose(frame, transforms(frame), state,
                view == null ? null : view.smoke));
    }

    private static Pose observerFrame(View view, ItemStack stack, boolean leftHanded) {
        String id = GunPackIcons.ownedPackGun(stack);
        if (id != null) {
            var loaded = PackDisplayAssets.model(id);
            if (loaded == null || loaded.model().thirdHand() == null) {
                return null;
            }
            return view != null && id.equals(view.packId)
                    ? sample(view, loaded, System.nanoTime(), leftHanded, stack, false) : idlePackPose(loaded, leftHanded, stack);
        }
        if (view != null) {
            var loaded = view.matches(stack) ? view.model() : null;
            return loaded == null ? null : sample(view, loaded, System.nanoTime(), leftHanded, stack, false);
        }
        // An integrated world shares equipment with guests without publishing the owner's gun state.
        if (GunModels.matches(stack, GunType.HK416D)) {
            Loaded hk = MODELS.get(GunType.HK416D);
            if (hk != null) {
                var idle = hk.model().clips().get(IDLE);
                return new Pose(GunType.HK416D, hk.model(), hk.textureId(), idle, idle, 0f, 0f, leftHanded, false,
                        null, PackDisplayAssets.stock(GunType.HK416D.packId, GunModels.stock(stack, GunType.HK416D.packId), hk.model()),
                        false, 0, false, null, null,
                        PackDisplayAssets.grip(GunType.HK416D.packId, GunModels.grip(stack, GunType.HK416D.packId), hk.model()),
                        PackDisplayAssets.laser(GunType.HK416D.packId, GunModels.laser(stack, GunType.HK416D.packId), hk.model()));
            }
        }
        Loaded rifle = MODELS.get(GunType.M4A1);
        var state = GunModels.stock(stack, GunType.M4A1.packId);
        if (rifle == null || state == null) {
            return null;
        }
        var idle = rifle.model().clips().get(IDLE);
        return new Pose(GunType.M4A1, rifle.model(), rifle.textureId(), idle, idle, 0f, 0f, leftHanded, false, opticFor(stack, rifle),
                PackDisplayAssets.stock(GunType.M4A1.packId, state, rifle.model()), state == RifleStock.EMPTY,
                0, false, null, null,
                PackDisplayAssets.grip(GunType.M4A1.packId, GunModels.grip(stack, GunType.M4A1.packId), rifle.model()),
                PackDisplayAssets.laser(GunType.M4A1.packId, GunModels.laser(stack, GunType.M4A1.packId), rifle.model()));
    }

    public static void submitObserver(GlockObserverPose observer, PoseStack poses, SubmitNodeCollector collector, int light,
                                      int entityId, ItemStack stack) {
        Pose frame = observer.frame();
        poses.pushPose();
        poses.scale(MODEL_UNIT, MODEL_UNIT, MODEL_UNIT);
        poses.mulPose(observer.gun());
        emitObserverSmoke(observer, poses);
        submitGun(frame, observer.bones(), poses, collector, light, OverlayTexture.NO_OVERLAY, frame.leftHanded, false, null);
        submitPackObserverFlashes(observer, poses, collector, entityId, stack);
        poses.popPose();
    }

    private static void submitPackObserverFlashes(GlockObserverPose observer, PoseStack poses, SubmitNodeCollector collector,
                                                 int entityId, ItemStack stack) {
        var flashes = OBSERVER_FLASHES.get(entityId);
        var model = observer.frame().model;
        var display = model.packMuzzle();
        if (flashes == null || display == null) {
            return;
        }
        String id = GunPackIcons.ownedPackGun(stack);
        var level = Minecraft.getInstance().level;
        long now = System.nanoTime();
        for (var flash : flashes) {
            if (flash.level == level && flash.shot.id().equals(id) && !flash.submitted
                    && (flash.until == 0 || now < flash.until)) {
                boolean start = flash.until == 0;
                submitPackObserverFlash(observer, poses, collector, display.scale());
                if (start) {
                    flash.until = now + (long) (display.seconds() * 1_000_000_000L);
                }
                flash.submitted = true;
            }
        }
    }

    private static void submitPackObserverFlash(GlockObserverPose observer, PoseStack poses, SubmitNodeCollector collector,
                                                float scale) {
        var model = observer.frame().model;
        submitMuzzle(model, observer.bones(), poses, collector, scale, true, false);
    }

    private static void emitObserverSmoke(GlockObserverPose observer, PoseStack poses) {
        ObserverSmoke smoke = observer.smoke();
        if (smoke == null || smoke.consumed || System.nanoTime() - smoke.started >= MUZZLE_FLASH_NANOS) {
            return;
        }
        smoke.consumed = true;

        Minecraft client = Minecraft.getInstance();
        ParticleStatus particles = client.options.particles().get();
        if (particles == ParticleStatus.MINIMAL) {
            return;
        }
        int muzzle = observer.frame().model.muzzleFlash();
        var transform = new Matrix4f(poses.last().pose()).mul(observer.bones()[muzzle]);
        var tip = transform.transformPosition(observer.frame().model.bones().get(muzzle).pivot(), new Vector3f());
        if (tip.lengthSquared() > OBSERVER_SMOKE_RANGE_SQUARED) {
            return;
        }
        var forward = transform.transformDirection(0f, 0f, -1f, new Vector3f()).normalize();
        tip.fma(.035f, forward);
        // Entity submission uses camera-relative translations. Particles live in world coordinates.
        var camera = client.gameRenderer.mainCamera().position();
        double x = camera.x + tip.x;
        double y = camera.y + tip.y;
        double z = camera.z + tip.z;
        spawnSmokePuff(client, x, y, z, forward, .09f, .04f, .34f, 4);
        if (particles == ParticleStatus.ALL) {
            spawnSmokePuff(client, x, y, z, forward, .05f, .065f, .29f, 3);
        }
    }

    private static void spawnSmokePuff(Minecraft client, double x, double y, double z, Vector3fc forward,
                                       float speed, float rise, float size, int lifetime) {
        var particle = client.particleEngine.createParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 0, 0, 0);
        if (particle instanceof SingleQuadParticle puff) {
            puff.setParticleSpeed(forward.x() * speed, Math.max(0f, forward.y() * speed) + rise, forward.z() * speed);
            puff.setLifetime(lifetime);
            puff.scale(size);
            puff.setColor(.85f, .85f, .85f);
        }
    }

    private static void clearMinigunOverheat() {
        if (minigunOverheat != null) {
            minigunOverheat.stop(Minecraft.getInstance().getSoundManager());
            minigunOverheat = null;
        }
    }

    private static void clearHandSwap() {
        handSelection = null;
        visibleHand = null;
        handSwap = null;
        pendingHandReturn = null;
        localDraw = null;
    }

    public static void clear() {
        clearHandSwap();
        handReceipt = null;
        spasSelector = null;
        clearMinigunOverheat();
        inspect = null;
        lastInspectPose = null;
        lastInspectPoseFrame = Long.MIN_VALUE;
        inspectStoppedByAim = false;
        observedInspectPredecessor = null;
        pendingInspectCamera = null;
        inspectCameraThisFrame = false;
        SPAS_WORLD_CAMERA.identity();
        kar98Hand = null;
        handCamera = null;
        kar98Bob = null;
        kar98HandRendered = false;
        p90WalkPose = null;
        p90Bob = null;
        p90WalkRendered = false;
        m4a1Walk = null;
        m4a1Bob = null;
        m4a1WalkRendered = false;
        clearScoutZoom();
        VIEWS.clear();
        lastHudHit = Long.MIN_VALUE;
        lastHudKill = Long.MIN_VALUE;
        lastHudHeadshot = Long.MIN_VALUE;
        OBSERVER_FLASHES.clear();
        AUG_FLASHES.clear();
        UH1_READOUT.clear();
        LOCAL_AIM.clear();
        LOCAL_AIM_TICKS.reset();
        GunPackShellRender.clear();
    }

    public static void expire() {
        long now = System.nanoTime();
        VIEWS.values().removeIf(view -> now - view.received > MAX_SNAPSHOT_AGE);
        var client = Minecraft.getInstance();
        if (LOCAL_AIM.host != null) {
            var view = firstPersonView(client.player);
            if (view == null || !LOCAL_AIM.matches(view)) {
                LOCAL_AIM.clear();
            }
        }
        tickUh1(client, now);
        if (GunPackShellRender.hasActivePackShell()
                && (!client.options.getCameraType().isFirstPerson() || firstPersonView(client.player) == null)) {
            GunPackShellRender.clear();
        }
    }

    private static void tickUh1(Minecraft client, long now) {
        var player = client.player;
        var view = firstPersonView(player);
        if (view != null && view.snapshot.aiming() && client.level != null && client.gui.screen() == null
                && client.getCameraEntity() == player && client.options.getCameraType().isFirstPerson()
                && !player.isSpectator() && !player.isFallFlying() && !player.isSwimming() && !player.isSleeping()
                && player.getOffhandItem().isEmpty()) {
            var sight = opticFor(player.getMainHandItem(), view.model());
            if (sight != null && sight.model().uh1() != null) {
                var snapshot = view.snapshot;
                UH1_READOUT.tick(client, player, snapshot.equipment(), snapshot.magazine() + (snapshot.chambered() ? 1 : 0),
                        firstPersonAim(view, player.getMainHandItem(), now),
                        sight.model().uh1());
                return;
            }
        }
        UH1_READOUT.clear();
    }

    public static void accept(GunType gunType, Snapshot snapshot, boolean own, AudioCue cue, boolean showMuzzle, long now) {
        var loaded = MODELS.get(gunType);
        var player = own ? Minecraft.getInstance().player : null;
        accept(gunType, null, loaded, snapshot, own, cue, showMuzzle, now,
                player == null ? -1 : player.getInventory().getSelectedSlot(), null, false, 0);
        if (player != null) {
            observeLocalAim(player, now);
        }
    }

    public static void acceptPack(String id, Snapshot snapshot, LocalPlayer player, AudioCue cue, boolean showMuzzle, long now,
                                  Motion motion) {
        String clip = motion == null ? null : switch (motion) {
            case INTRO -> GunType.TAURUS_943_ID.equals(id) || snapshot.chambered() ? "reload_intro" : "reload_intro_empty";
            case LOOP -> "reload_loop";
            case END -> "reload_end";
        };
        acceptPackClip(id, snapshot, player, cue, showMuzzle, now, clip);
    }

    public static void acceptPackClip(String id, Snapshot snapshot, LocalPlayer player, AudioCue cue, boolean showMuzzle,
                                      long now, String clip) {
        acceptPackClip(id, snapshot, player, cue, showMuzzle, now, clip, false);
    }

    public static void acceptPackClip(String id, Snapshot snapshot, LocalPlayer player, AudioCue cue, boolean showMuzzle,
                                      long now, String clip, boolean burstMode) {
        int slot = player.getInventory().getSelectedSlot();
        var level = Minecraft.getInstance().level;
        if (level != null && GunType.AUG_ID.equals(id) && showMuzzle && snapshot.effect() == Effect.SHOT) {
            Vec3 fallback = player.getEyePosition().add(player.getLookAngle().scale(.65)).add(0, -.22, 0);
            AUG_FLASHES.add(new AugFlash(level, snapshot.equipment(), slot, fallback));
            showMuzzle = false;
        }
        int tubeCapacity = GunType.M1866_ID.equals(id) && "reload_loop".equals(clip)
                ? ExtendedMagazine.m1866Capacity(MagazineRig.equippedTier(id, player.getMainHandItem())) : 0;
        Loaded loaded = PackDisplayAssets.model(id);
        accept(null, id, loaded, snapshot, true, cue, showMuzzle, now,
                slot, clip, burstMode, tubeCapacity);
        if (GunType.MINIGUN_ID.equals(id)) {
            minigunOverheat = MinigunOverheat.accept(minigunOverheat, player, snapshot,
                    loaded == null ? null : loaded.model().inspectAudio().minigun(), now);
        }
        observeLocalAim(player, now);
    }

    private static void observeLocalAim(LocalPlayer player, long now) {
        var view = firstPersonView(player);
        LOCAL_AIM_TICKS.observe(player, view);
        if (view == null) {
            LOCAL_AIM.clear();
        } else {
            firstPersonAim(view, player.getMainHandItem(), now);
        }
    }

    public static void tickLocalAim(LocalPlayer player, long millis) {
        LOCAL_AIM_TICKS.tick(player, firstPersonView(player), millis);
        long now = System.nanoTime();
        if (handSelection != null) {
            observeHandSelection(player, player.getMainHandItem(), now);
        }
        var swap = handSwap;
        if (swap != null && !swap.action) {
            if (swap.outgoing != null) {
                if (swap.stowAt == Long.MIN_VALUE) {
                    swap.stowAt = now;
                }
                swap.stowed = elapsed(now, swap.stowAt) >= swap.outgoing.pose.model.putAwaySeconds();
            }
            // The movement callback can see the new runner only after its first draw submission.
            swap.drawTicked = swap.drawAt != Long.MIN_VALUE;
        }
    }

    private static void accept(GunType gunType, String packId, Loaded loaded, Snapshot snapshot,
                               boolean own, AudioCue cue, boolean showMuzzle, long now, int slot, String eventClip,
                               boolean burstMode, int tubeCapacity) {
        if (own && !GunType.MINIGUN_ID.equals(packId)) {
            clearMinigunOverheat();
        }
        View previous = VIEWS.get(snapshot.entityId());
        boolean changed = previous == null || previous.gunType != gunType || !Objects.equals(previous.packId, packId)
                || previous.snapshot.equipment() != snapshot.equipment() || previous.slot != slot;
        if (own && InspectAudio.hasStandalone()) {
            var manager = Minecraft.getInstance().getSoundManager();
            if (changed || !snapshot.equipped() || snapshot.reloading()) {
                InspectAudio.stopStandalone(manager);
            } else if (snapshot.effect() == Effect.SHOT) {
                InspectAudio.stopOnShot(manager);
            }
        }
        if (own && (!snapshot.equipped() || changed)) {
            GunPackShellRender.clear();
        }
        if (!snapshot.equipped() || (loaded == null && slot < 0)) {
            if (own) {
                discardInspect();
                handReceipt = null;
            }
            VIEWS.remove(snapshot.entityId());
            return;
        }
        boolean shot = snapshot.effect() == Effect.SHOT
                && (changed || previous.snapshot.effect() != Effect.SHOT || previous.snapshot.magazine() != snapshot.magazine()
                || previous.snapshot.chambered() != snapshot.chambered());
        if (own && gunType == GunType.M4A1) {
            rememberPendingReturn(Minecraft.getInstance().player, snapshot);
        }
        if (own && inspect != null && (changed || !inspect.matches(previous) || snapshot.effect() == Effect.SHOT || eventClip != null
                || snapshot.reloading() || snapshot.aiming())) {
            if (!changed && inspect.matches(previous) && snapshot.aiming() && !snapshot.reloading()
                    && snapshot.effect() != Effect.SHOT && eventClip == null) {
                inspectStoppedByAim = true;
            }
            discardInspect();
        }
        if (own && gunType != null && shot
                && hasReturnedHandAuthority(Minecraft.getInstance().player, gunType, snapshot)) {
            GunPackShellRender.onShot(gunType.packId, now);
        } else if (own && packId != null && loaded != null && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            String shellClip = changed || !Objects.equals(previous.clip, eventClip) ? eventClip : null;
            GunPackShellRender.packEvent(packId, loaded.model(), shot, shellClip, now);
        }
        float aimSeconds = loaded == null ? .16f : loaded.model().aimSeconds();
        if (changed) {
            var player = own ? Minecraft.getInstance().player : null;
            var stack = player == null ? ItemStack.EMPTY : player.getMainHandItem();
            boolean matches = own && (packId != null ? packId.equals(GunPackIcons.ownedPackGun(stack))
                    : gunType != null && gunType == GunPackIcons.ownedGunType(stack));
            UUID item = matches ? GunPackIcons.gunItemId(stack) : null;
            previous = new View(gunType, packId, aimSeconds, snapshot, "draw", now, Kar98HandPose.NO_ACTION,
                    new Aim(0f, now), false, false, null, now, slot, null, burstMode,
                    item == null ? null : new DrawOrigin(item, now));
        }
        String clip = previous.clip;
        long started = previous.started;
        boolean fed = previous.fed;
        ObserverSmoke smoke = previous.smoke;
        PackFlash packFlash = previous.packFlash;
        if (snapshot.effect() == Effect.SHOT) {
            packFlash = packId != null && showMuzzle ? new PackFlash() : null;
            clip = eventClip == null ? SHOOT : eventClip;
            started = now;
            smoke = gunType == GunType.M4A1 && showMuzzle && !own ? new ObserverSmoke(now) : null;
        } else if (eventClip != null) {
            clip = tubeCapacity > 0 ? m1866LoopClip(previous.clip, tubeCapacity - snapshot.magazine()) : eventClip;
            started = now;
            fed = false;
        } else if (snapshot.effect() == Effect.RELOAD) {
            boolean empty = own ? snapshot.magazine() == 0 && !snapshot.chambered() : cue == AudioCue.EMPTY_RELOAD;
            clip = empty ? "reload_empty" : "reload_tactical";
            started = now;
            fed = false;
        } else if (snapshot.effect() == Effect.FED) {
            fed = true;
        } else if (clip.startsWith("reload_") && !clip.startsWith("reload_end") && (cue == AudioCue.CANCEL_RELOAD
                || (previous.snapshot.reloading() && !snapshot.reloading() && (!fed || GunType.RHINO_357_ID.equals(packId))))) {
            clip = IDLE;
            started = now;
        }
        Aim aim = previous.snapshot.aiming() == snapshot.aiming() ? previous.aim : new Aim(aimProgress(previous, now), now);
        boolean muzzle = snapshot.effect() == Effect.SHOT ? showMuzzle : previous.muzzle;
        long lastShot = own && shot && (gunType == GunType.M4A1 || Kar98HandPose.HOST.equals(packId) || GunType.P90_ID.equals(packId))
                ? now : previous.lastShot;
        var drawOrigin = previous.drawOrigin;
        if (drawOrigin != null && (snapshot.aiming() || snapshot.reloading() || !"draw".equals(clip))) {
            drawOrigin.interrupted = true;
        }
        VIEWS.put(snapshot.entityId(), new View(gunType, packId, aimSeconds, snapshot, clip, started, lastShot, aim, fed,
                muzzle, smoke, now, slot, packFlash, burstMode, drawOrigin));
        if (own && gunType == GunType.M4A1) {
            if (changed) {
                var player = Minecraft.getInstance().player;
                UUID item = player == null ? null : GunPackIcons.gunItemId(player.getMainHandItem());
                if (item == null) {
                    handReceipt = null;
                } else if (handReceipt == null || !handReceipt.isFor(snapshot.session(), snapshot.equipment(), slot, item)) {
                    // Expiring a pose does not expire the identity of the same equipped item.
                    handReceipt = new HandReceipt(snapshot.session(), snapshot.equipment(), slot, item);
                }
            }
            if (handReceipt != null && handReceipt.equipment == snapshot.equipment()
                    && (snapshot.aiming() || snapshot.reloading() || !"draw".equals(clip))) {
                handReceipt.action = true;
            }
            if (handSwap != null && handSwap.returning == null && handSelection != null && handReceipt != null
                    && handReceipt.equipment == snapshot.equipment() && handReceipt.slot == handSelection.slot
                    && handReceipt.item.equals(handSelection.item)) {
                handSwap.equipment = Math.max(handSwap.equipment, snapshot.equipment());
            }
        }
    }

    public static boolean showsModePose(String id) {
        return GunType.SPAS_12_ID.equals(id) || GunType.HK_MK23_ID.equals(id) || GunType.P90_ID.equals(id);
    }

    static String mk23Idle(boolean burst, boolean empty) {
        return burst ? (empty ? "static_bolt_caught" : "static_semi")
                : (empty ? "static_bolt_caught_pump" : "static_pump");
    }

    static String mk23Shot(boolean burst, int magazine, boolean chambered) {
        // The original local clip sees the pre-shot magazine. This snapshot is already settled.
        return burst ? (magazine == 0 && !chambered ? "shoot_last" : SHOOT) : "shoot_pump";
    }

    public static String mk23Reload(boolean burst, boolean empty) {
        return empty ? (burst ? "reload_empty" : "reload_empty_pump") : "reload_tactical";
    }

    public static void updateModePose(int entity, long equipment, boolean burst, boolean approvedChange) {
        View view = VIEWS.get(entity);
        if (view != null && showsModePose(view.packId)
                && view.snapshot.equipment() == equipment && view.burstMode != burst) {
            if (GunType.SPAS_12_ID.equals(view.packId)) {
                var client = Minecraft.getInstance();
                var selector = view == firstPersonView(client.player) ? spasSelectorFor(client, view, view.model()) : null;
                if (selector != null) {
                    if (approvedChange) {
                        selector.approve(burst);
                    } else {
                        selector.synchronize(burst);
                    }
                }
            }
            VIEWS.put(entity, new View(view.gunType, view.packId, view.aimSeconds, view.snapshot, view.clip,
                    view.started, view.lastShot, view.aim, view.fed, view.muzzle, view.smoke, view.received, view.slot, view.packFlash,
                    burst, view.drawOrigin));
        }
    }

    private static boolean emptySpas(View view) {
        return view.snapshot.magazine() == 0 && !view.snapshot.chambered();
    }

    private static boolean matchesSpasSelector(Minecraft client, View view) {
        return view != null && view.drawOrigin != null && client.player.isAlive() && !client.player.isSpectator()
                && client.player == client.getCameraEntity() && GunType.SPAS_12_ID.equals(view.packId)
                && spasSelector.matches(view.snapshot.session(), view.snapshot.equipment(), view.slot,
                        GunPackIcons.gunItemId(client.player.getMainHandItem()), view.model());
    }

    private static SpasSelector spasSelectorFor(Minecraft client, View view, Loaded model) {
        if (view == null || model == null || view.drawOrigin == null || !GunType.SPAS_12_ID.equals(view.packId)
                || client.player == null || !client.player.isAlive() || client.player.isSpectator()
                || client.player != client.getCameraEntity()
                || !GunPackIcons.matchesInspectItem(client.player.getMainHandItem(), view.drawOrigin.item)) {
            return null;
        }
        var state = view.snapshot;
        if (spasSelector == null || !spasSelector.matches(state.session(), state.equipment(), view.slot, view.drawOrigin.item, model)) {
            spasSelector = new SpasSelector(state.session(), state.equipment(), view.slot, view.drawOrigin.item, model, view.burstMode);
        }
        return spasSelector;
    }

    private static boolean showsChargePose(String id) {
        return ChargedTrigger.profile(id) != null;
    }

    private static boolean isChargeRetreat(View view) {
        return showsChargePose(view.packId) && "charge_out".equals(view.clip);
    }

    public static void confirmedDryFire(Minecraft client, String id) {
        var sound = PackDisplayAssets.dryFire(id);
        if (sound != null) {
            sound.playDryFire(client.getSoundManager(), client.player);
        }
    }

    public static boolean chargedDryFire(Minecraft client, long equipment, long now) {
        var player = client.player;
        var view = firstPersonView(player);
        if (view == null || !showsChargePose(view.packId) || view.snapshot.equipment() != equipment) {
            return true;
        }
        if (!player.isAlive() || player.isSpectator() || view.snapshot.reloading() || view.snapshot.magazine() != 0) {
            return true;
        }
        if (drawClipRunning(view, now)) {
            return false;
        }
        var loaded = view.model();
        var sound = loaded == null ? null : loaded.model().inspectAudio().dryFire();
        if (sound != null) {
            sound.playDryFire(client.getSoundManager(), player);
        }
        return true;
    }

    private static boolean drawClipRunning(View view, long now) {
        if (!"draw".equals(view.clip)) {
            return false;
        }
        var loaded = view.model();
        var draw = loaded == null ? null : loaded.model().clips().get("draw");
        return draw != null && elapsed(now, view.started) < draw.duration();
    }

    public static void chargePose(LocalPlayer player, long equipment, boolean charging, boolean interrupted, long now) {
        View view = player == null ? null : VIEWS.get(player.getId());
        if (view == null || !showsChargePose(view.packId) || view.snapshot.equipment() != equipment
                || view.snapshot.reloading() || view.slot != player.getInventory().getSelectedSlot()
                || (!charging && !"charge_in".equals(view.clip))
                || (charging && GunType.RHINO_357_ID.equals(view.packId) && drawClipRunning(view, now))) {
            return;
        }
        String clip = charging ? "charge_in" : interrupted ? IDLE : "charge_out";
        if (view.drawOrigin != null) {
            view.drawOrigin.interrupted = true;
        }
        VIEWS.put(player.getId(), new View(view.gunType, view.packId, view.aimSeconds, view.snapshot, clip, now, view.lastShot, view.aim,
                view.fed, view.muzzle, view.smoke, view.received, view.slot, view.packFlash, view.burstMode, view.drawOrigin));
    }

    private static Pose sample(View view, Loaded loaded, long now, boolean leftHanded, ItemStack stack, boolean firstPerson) {
        return sample(view, loaded, now, leftHanded, stack, firstPerson, Long.MIN_VALUE, false, null);
    }

    private static Pose sample(View view, Loaded loaded, long now, boolean leftHanded, ItemStack stack,
                               boolean firstPerson, long visualDrawAt, boolean skipDraw, String visualDrawClip) {
        GunPackModel active = loaded.model();
        boolean draw = "draw".equals(view.clip);
        float progress = elapsed(now, draw && visualDrawAt != Long.MIN_VALUE ? visualDrawAt : view.started);
        boolean caught = GunType.usesOpenBoltMagazine(view.packId) && view.snapshot.magazine() == 0
                || GunType.M1897_ID.equals(view.packId) && !view.snapshot.chambered() && SHOOT.equals(view.clip);
        PackAnimation idle = firstPerson && caught
                ? active.clips().getOrDefault("static_bolt_caught", active.clips().get(IDLE)) : active.clips().get(IDLE);
        if (firstPerson && GunType.TAURUS_943_ID.equals(view.packId) && view.snapshot.magazine() > 0) {
            idle = active.clips().getOrDefault("static_ammo_" + view.snapshot.magazine(), idle);
        }
        String name = draw && skipDraw ? IDLE : view.clip;
        if (!firstPerson && showsChargePose(view.packId) && name.startsWith("charge_")) {
            name = IDLE;
        }
        if (GunType.M1866_ID.equals(view.packId) && !view.snapshot.chambered()) {
            idle = active.clips().getOrDefault("static_hammer", idle);
        }
        if (GunType.SPAS_12_ID.equals(view.packId)) {
            if (view.burstMode) {
                String idleName = view.snapshot.magazine() == 0 && !view.snapshot.chambered()
                        ? "static_idle_semi_caught" : "static_idle_semi";
                idle = active.clips().getOrDefault(idleName, idle);
            }
            String variant = draw && !skipDraw && visualDrawClip != null ? visualDrawClip
                    : spasClip(name, view.burstMode, view.snapshot.magazine() == 0, view.snapshot.chambered());
            if (active.clips().containsKey(variant)) {
                name = variant;
            }
        }
        if (firstPerson && GunType.HK_MK23_ID.equals(view.packId)) {
            boolean empty = view.snapshot.magazine() == 0 && !view.snapshot.chambered();
            idle = active.clips().getOrDefault(mk23Idle(view.burstMode, empty), idle);
            if (SHOOT.equals(name)) {
                String variant = mk23Shot(view.burstMode, view.snapshot.magazine(), view.snapshot.chambered());
                if (active.clips().containsKey(variant)) {
                    name = variant;
                }
            }
        }
        if (SHOOT_BURST.equals(name) && !active.clips().containsKey(name)) {
            name = SHOOT;
        }
        if (Kar98Action.GUN_ID.equals(view.packId) && stack.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY)
                .strings().contains(GunPackCatalog.KAR98_SCOPE_ID)) {
            String scoped = switch (name) {
                case "bolt" -> "bolt_scope";
                case SHOOT -> "shoot_scope";
                case "reload_intro" -> view.snapshot.magazine() == 0 && !view.snapshot.chambered()
                        ? "reload_intro_empty" : name;
                default -> name;
            };
            if (active.clips().containsKey(scoped)) {
                name = scoped;
            }
        }
        var magazine = active.magazineRig();
        int tier = magazine != null && (firstPerson || ExtendedMagazine.GUN_ID.equals(view.packId))
                ? magazine.displayedTier(MagazineRig.equippedTier(view.packId, stack)) : 0;
        if (magazine != null && (name.equals("reload_empty") || name.equals("reload_tactical")
                || GunType.HK_MK23_ID.equals(view.packId) && name.equals("reload_empty_pump"))) {
            String extendedClip = firstPerson ? MagazineRig.localReloadClip(view.packId, name, tier, view.started)
                    : MagazineRig.reloadClip(view.packId, name, tier);
            if (active.clips().containsKey(extendedClip)) {
                name = extendedClip;
            }
        }
        var localInspect = firstPerson ? visualInspect(view, loaded, now) : null;
        PackAnimation clip = IDLE.equals(name) ? idle : active.clips().getOrDefault(name, idle);
        if (localInspect != null) {
            name = localInspect.name;
            clip = localInspect.clip;
            progress = Math.min(elapsed(now, localInspect.started), localInspect.visualEnd);
        }
        if (progress >= clip.duration() && clip != idle && ("charge_in".equals(name) || view.snapshot.reloading()
                && (name.startsWith("reload_intro") || name.startsWith("reload_empty_intro") || name.startsWith("reload_loop")))) {
            progress = clip.duration();
        } else if (progress >= clip.duration()) {
            clip = idle;
            progress = 0;
        }
        boolean muzzle = view.muzzle && (SHOOT.equals(view.clip) || SHOOT_BURST.equals(view.clip)) && now - view.started < MUZZLE_FLASH_NANOS;
        String gunId = view.gunType == null ? view.packId : view.gunType.packId;
        var state = GunModels.stock(stack, gunId);
        var stock = PackDisplayAssets.stock(gunId, state, active);
        LoadedOptic sight = opticFor(stack, loaded);
        float aim = firstPerson ? firstPersonAim(view, stack, now) : aimProgress(view, now);
        if (firstPerson && sight != null) {
            sight = sight.forView(selectedOpticView(stack, view));
        }
        return new Pose(view.gunType, active, loaded.textureId(), clip, idle, progress, aim, leftHanded, muzzle,
                sight, stock, state == RifleStock.EMPTY, tier, view.snapshot.magazine() > 0, view.packFlash,
                PackDisplayAssets.muzzle(gunId, GunModels.muzzle(stack, gunId), active),
                PackDisplayAssets.grip(gunId, GunModels.grip(stack, gunId), active),
                PackDisplayAssets.laser(gunId, GunModels.laser(stack, gunId), active));
    }

    static String m1866LoopClip(String previous, int remaining) {
        if ("reload_intro".equals(previous)) {
            return remaining == 1 ? "reload_loop_1_load" : "reload_loop_intro";
        }
        return remaining == 1 ? "reload_loop_end" : "reload_loop_next";
    }

    static String spasClip(String name, boolean burst, boolean emptyTube, boolean chambered) {
        return switch (name) {
            case "reload_intro_empty", "reload_empty" -> burst ? "reload_empty_intro_semi" : "reload_empty_intro";
            case "reload_tactical" -> burst ? "reload_intro_semi" : "reload_intro";
            case "reload_intro", "reload_loop", "reload_end" -> burst ? name + "_semi" : name;
            case "draw" -> burst ? (emptyTube && !chambered ? "draw_semi_caught" : "draw_semi") : name;
            case SHOOT -> burst ? (emptyTube ? "shoot_semi_last" : "shoot_semi") : name;
            default -> name;
        };
    }

    private static Pose idlePackPose(Loaded loaded, boolean leftHanded, ItemStack stack) {
        if (loaded == null) {
            return null;
        }
        var idle = loaded.model().clips().get(IDLE);
        var magazine = loaded.model().magazineRig();
        String id = GunPackIcons.ownedPackGun(stack);
        int tier = magazine == null ? 0 : magazine.displayedTier(MagazineRig.equippedTier(id, stack));
        return new Pose(null, loaded.model(), loaded.textureId(), idle, idle, 0f, 0f, leftHanded, false,
                opticFor(stack, loaded), PackDisplayAssets.stock(id, GunModels.stock(stack, id), loaded.model()), false, tier,
                false, null, PackDisplayAssets.muzzle(id, GunModels.muzzle(stack, id), loaded.model()),
                PackDisplayAssets.grip(id, GunModels.grip(stack, id), loaded.model()),
                PackDisplayAssets.laser(id, GunModels.laser(stack, id), loaded.model()));
    }

    private static float aimProgress(View view, long now) {
        return aimProgress(view.aim, view.snapshot.aiming(), view.aimSeconds, now);
    }

    private static float aimProgress(Aim aim, boolean aiming, float seconds, long now) {
        float target = aiming ? 1f : 0f;
        float remaining = Math.abs(target - aim.from);
        if (remaining == 0f) {
            return target;
        }
        float t = Math.clamp(elapsed(now, aim.started) / (seconds * remaining), 0f, 1f);
        return Mth.lerp(t * t * (3 - 2 * t), aim.from, target);
    }

    private static float firstPersonAim(View view, ItemStack stack, long now) {
        return LOCAL_AIM.sample(view, stack, now);
    }

    private static Kar98HandPose kar98Hand;
    private static CameraEntityRenderState handCamera;
    private static Matrix4f kar98Bob;
    private static boolean kar98HandRendered;
    private static boolean handCameraMotion;
    private static P90WalkPose p90WalkPose;
    private static Matrix4f p90Bob;
    private static boolean p90WalkRendered;
    private static M4A1WalkPose m4a1Walk;
    private static Matrix4f m4a1Bob;
    private static boolean m4a1WalkRendered;

    public static void beginHandFrame(CameraEntityRenderState camera, boolean cameraMotion) {
        if (!kar98HandRendered) {
            kar98Hand = null;
        }
        kar98HandRendered = false;
        if (!p90WalkRendered) {
            p90WalkPose = null;
        }
        p90WalkRendered = false;
        p90Bob = null;
        if (!m4a1WalkRendered) {
            m4a1Walk = null;
        }
        m4a1WalkRendered = false;
        m4a1Bob = null;
        handCamera = camera;
        handCameraMotion = cameraMotion;
        kar98Bob = null;
    }

    public static void captureScopedBob(LocalPlayer player, ItemStack stack, Matrix4f transform) {
        View view = player == null ? null : VIEWS.get(player.getId());
        if (view == null || !view.matches(stack)) {
            return;
        }
        if (Kar98HandPose.HOST.equals(view.packId)) {
            kar98Bob = transform;
        } else if (GunType.P90_ID.equals(view.packId)) {
            p90Bob = transform;
        } else if (view.gunType == GunType.M4A1) {
            m4a1Bob = transform;
        }
    }

    private static boolean usesM4A1Walk(LocalPlayer player, View view, Pose frame, PoseStack poses,
                                        float partialTick, long now, Inspect inspecting) {
        if (view == null || view.gunType != GunType.M4A1 || frame.optic != null || frame.model.m4a1Walk() == null
                || !usesLocalHandAimPath(view, frame, player.getMainHandItem()) || handCamera == null
                || !Float.isFinite(partialTick) || (handCameraMotion && m4a1Bob == null)
                || player.input == null || player.isSpectator()) {
            m4a1Walk = null;
            return false;
        }
        boolean grounded = player.onGround();
        boolean sameEquipment = m4a1Walk != null && m4a1Walk.matches(frame.model, view.snapshot.equipment());
        if (!grounded && (!sameEquipment || !m4a1Walk.continuesSprintJump())) {
            m4a1Walk = null;
            return false;
        }
        var input = player.input.keyPresses;
        var direction = M4A1WalkPose.Move.STILL;
        if (player.getDeltaMovement().horizontalDistanceSqr() > 0.00000001) {
            // The shared rifle pack gives front/back tracks priority over strafing on diagonal input.
            if (input.forward()) direction = M4A1WalkPose.Move.FORWARD;
            else if (input.backward()) direction = M4A1WalkPose.Move.BACKWARD;
            else if (input.left() || input.right()) direction = M4A1WalkPose.Move.SIDEWAYS;
        }
        var tracks = frame.model.m4a1Walk();
        if (!tracks.supports(direction) || player.isSprinting() && !tracks.supportsSprint()) {
            m4a1Walk = null;
            return false;
        }
        if (!sameEquipment) {
            m4a1Walk = new M4A1WalkPose(frame.model, view.snapshot.equipment(), now);
        }
        m4a1WalkRendered = true;
        var stack = player.getMainHandItem();
        float rawAim = LOCAL_AIM_TICKS.active(player, view, stack)
                ? LOCAL_AIM_TICKS.progress.sample(partialTick) : frame.aim;
        // The movement track runs alongside draw and reload. Inspect blocks entering sprint
        // and takes the movement track back through the ordinary walking/standing state.
        boolean sprinting = player.isSprinting() && inspecting == null;
        if (sprinting && handSwap != null && !handSwap.action && !handSwap.drawTicked) {
            // Advance the standing sample until the client's movement callback can see this draw.
            sprinting = false;
            direction = M4A1WalkPose.Move.STILL;
        }
        boolean active = m4a1Walk.tick(now, -handCamera.backwardsInterpolatedWalkDistance, rawAim,
                direction, view.lastShot, sprinting, grounded);
        if (frame.clip != frame.idle && frame.clip != frame.model.clips().get(SHOOT) && !m4a1Walk.sprintBlend()) {
            return false;
        }
        if (m4a1Bob != null && (active || (m4a1Walk.hasWalked() && handCamera.bob != 0f))) {
            // Vanilla bob can still be decaying after the pack's stop blend has finished.
            // Keep the captured bob out of the stopped pose without extending the pack blend.
            poses.mulPose(new Matrix4f(m4a1Bob).invert());
        }
        if (handCameraMotion) {
            m4a1Walk.applyHandCamera(poses, rawAim, frame.model.ironZoom());
        }
        return active;
    }

    private static boolean placeKar98Hand(LocalPlayer player, View view, Pose frame, Matrix4f[] transforms,
                                         PoseStack poses, long now) {
        var custom = player.getMainHandItem().get(DataComponents.CUSTOM_MODEL_DATA);
        if (handCamera == null || (handCameraMotion && kar98Bob == null) || view == null
                || !Kar98HandPose.HOST.equals(view.packId) || frame.optic == null
                || frame.model.kar98Rifle() == null || custom == null
                || !custom.strings().contains(GunPackCatalog.KAR98_SCOPE_ID)
                || frame.clip != frame.idle && frame.clip != frame.model.clips().get("shoot_scope")
                && frame.clip != frame.model.clips().get("bolt_scope")) {
            kar98Hand = null;
            return false;
        }
        var sight = frame.optic.model();
        if (kar98Hand == null || !kar98Hand.matches(frame.model, sight, view.snapshot.equipment())) {
            kar98Hand = new Kar98HandPose(frame.model, sight, frame.model.kar98Rifle(), view.snapshot.equipment(), now);
        }
        long bolt = frame.clip == frame.model.clips().get("bolt_scope") ? view.started : Kar98HandPose.NO_ACTION;
        boolean walking = player.onGround() && player.getDeltaMovement().horizontalDistanceSqr() > 0.00000001;
        kar98Hand.tick(now, -handCamera.backwardsInterpolatedWalkDistance, frame.aim, view.lastShot, bolt, walking);
        PoseStack local = new PoseStack();
        placeFirstPerson(frame, local);
        var mount = new Matrix4f(transforms[sight.mount()]).translate(frame.model.bones().get(sight.mount()).pivot());
        // Scoped locomotion supplies both model motion and its own preceding-frame camera.
        // Remove only the bob already applied to this hand pass, leaving the incoming camera pose intact.
        if (kar98Bob != null) {
            poses.mulPose(new Matrix4f(kar98Bob).invert());
        }
        poses.mulPose(kar98Hand.place(frame, local.last().pose(), handCameraMotion).mul(mount.invert()));
        kar98HandRendered = true;
        return true;
    }

    private static Matrix4f p90WalkOffset(LocalPlayer player, View view, Pose frame, PoseStack poses, long now) {
        if (handCamera == null || (handCameraMotion && p90Bob == null) || view == null
                || !GunType.P90_ID.equals(view.packId) || frame.optic == null || !frame.optic.model().p90BuiltIn()
                || frame.model.p90Walk() == null
                || (frame.clip != frame.idle && frame.clip != frame.model.clips().get(SHOOT))) {
            p90WalkPose = null;
            return null;
        }
        if (p90WalkPose == null || !p90WalkPose.matches(frame.model, view.snapshot.equipment())) {
            p90WalkPose = new P90WalkPose(frame.model, frame.optic.model(), view.snapshot.equipment());
        }
        p90WalkRendered = true;
        var input = player.input.keyPresses;
        boolean walking = player.onGround() && !player.isSprinting() && input.forward()
                && !input.backward() && !input.left() && !input.right()
                && player.getDeltaMovement().horizontalDistanceSqr() > 0.00000001;
        p90WalkPose.tick(now, -handCamera.backwardsInterpolatedWalkDistance, frame.aim, walking, view.lastShot, view.burstMode);
        float replacement = p90WalkPose.replacesBob();
        if (replacement == 0f) {
            return null;
        }
        if (p90Bob != null) {
            // Replace just the vanilla hand bob already submitted for this frame.
            poses.mulPose(new Matrix4f(p90Bob).invert());
            if (replacement < 1f) {
                float residual = 1f - replacement;
                poses.mulPose(new Matrix4f().translation(p90Bob.getTranslation(new Vector3f()).mul(residual))
                        .rotate(new Quaternionf().slerp(p90Bob.getNormalizedRotation(new Quaternionf()), residual)));
            }
        }
        var local = new PoseStack();
        placeFirstPerson(frame, local);
        return p90WalkPose.difference(frame, local.last().pose());
    }

    public static float handBobWeight(LocalPlayer player, ItemStack renderedStack) {
        View view = firstPersonView(player);
        if (view == null || !view.matches(renderedStack) || view.model() == null) {
            return 1f;
        }
        long now = System.nanoTime();
        float aim = firstPersonAim(view, player.getMainHandItem(), now);
        return Mth.lerp(aim, .72f, .28f) * (1f - .55f * shotKick(view, now));
    }

    private static float shotKick(View view, long now) {
        if (!(SHOOT.equals(view.clip) || SHOOT_BURST.equals(view.clip))) {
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
        return submitFirstPerson(player, renderedStack, poses, collector, light, Float.NaN);
    }

    public static boolean submitFirstPerson(LocalPlayer player, ItemStack renderedStack, PoseStack poses,
                                            SubmitNodeCollector collector, int light, float partialTick) {
        if (player == null || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof AvatarRenderer<?> avatar)) {
            return false;
        }
        View view = firstPersonView(player);
        long now = System.nanoTime();
        var stack = player.getMainHandItem();
        var selection = observeHandSelection(player, stack, now);
        var swap = handSwap;
        var pending = selection != null && pendingReturn(player, selection.slot, selection.item)
                && pendingHandReturn.destination == MODELS.get(GunType.M4A1) && ironSightM4A1(stack)
                ? pendingHandReturn : null;
        if (swap != null) {
            boolean ready = view != null && view.gunType == GunType.M4A1 && handReceipt != null
                    && view.snapshot.equipment() >= swap.equipment
                    && (swap.returning == null ? handReceipt.matches(view, selection, swap.previousEquipment)
                            : swap.returning.accepts(view.snapshot.session(), selection.slot, selection.item,
                                    view.snapshot.equipment(), handReceipt.identified));
            if (ready) {
                swap.equipment = view.snapshot.equipment();
            }
            if (ready && (handReceipt.action || visualInspect(view, view.model(), now) != null)) {
                swap.action = true;
            }
            if (!swap.action && submitPutAway(swap, player, avatar, poses, collector, light, now)) {
                return true;
            }
            if (!ready) {
                return submitReturningIdle(swap.returned != null ? swap : pending, player, avatar, poses, collector, light);
            }
            if (!swap.action && !selection.item.equals(GunPackIcons.gunItemId(renderedStack))) {
                return false;
            }
            if (!swap.action && swap.drawAt == Long.MIN_VALUE) {
                var draw = view.model().model().clips().get("draw");
                if (draw != null && elapsed(now, view.started) < draw.duration()) {
                    swap.drawAt = now;
                } else {
                    swap.action = true;
                }
            }
        }
        if (view == null && pending != null) {
            return submitReturningIdle(pending, player, avatar, poses, collector, light);
        }
        var loaded = view != null && (swap != null || view.matches(renderedStack)) ? view.model() : null;
        boolean left = player.getMainArm() == HumanoidArm.LEFT;
        LocalDraw draw = null;
        long visualDrawAt = Long.MIN_VALUE;
        Pose frame;
        if (loaded != null) {
            var current = inspect;
            if (current != null && current.audio != null) {
                advanceInspectFrameAudio(current, Minecraft.getInstance(), view, loaded, now);
            }
            if (swap == null) {
                draw = prepareLocalDraw(view, loaded, now, renderedStack);
                visualDrawAt = draw == null ? Long.MIN_VALUE : draw.started;
                frame = sample(view, loaded, now, left, stack, true, visualDrawAt, draw != null && draw.interrupted,
                        draw == null ? null : draw.clip);
            } else {
                visualDrawAt = swap.drawAt;
                frame = sample(view, loaded, now, left, stack, true, visualDrawAt, swap.action
                        && (swap.returning == null || view.snapshot.equipment() != swap.returning.originalEquipment()), null);
            }
        } else {
            String held = GunPackIcons.ownedPackGun(player.getMainHandItem());
            if (held == null || !held.equals(GunPackIcons.ownedPackGun(renderedStack))) {
                LOCAL_AIM_TICKS.hand.clear();
                return false;
            }
            frame = idlePackPose(PackDisplayAssets.model(held), left, player.getMainHandItem());
        }
        if (frame == null || (frame.gunType == null && player.isSpectator())) {
            LOCAL_AIM_TICKS.hand.clear();
            return false;
        }

        var localInspect = loaded == null ? null : visualInspect(view, loaded, now);
        var client = Minecraft.getInstance();
        var selector = view != null && view.drawOrigin != null
                && GunPackIcons.matchesInspectItem(renderedStack, view.drawOrigin.item)
                ? spasSelectorFor(client, view, loaded) : null;
        SpasSelector.Layer selectorLayer = null;
        if (selector != null) {
            boolean empty = emptySpas(view);
            selector.frame(now, empty, client.getSoundManager(), player);
            selectorLayer = selector.layer(empty);
        }
        Matrix4f[] transforms = transforms(frame, inspectMix(localInspect, frame.seconds, now), selectorLayer);
        boolean remember = loaded != null && selection != null && selection.item != null
                && (view.gunType == GunType.M4A1 || view.gunType == GunType.GLOCK_17);
        var handBase = remember ? new Matrix4f(poses.last().pose()) : null;
        poses.pushPose();
        if (handCameraMotion && inspectCameraThisFrame && loaded != null) {
            poses.mulPose(INSPECT_HAND_ROTATION);
        } else if (handCameraMotion && selector != null && !selector.priorCamera.equals(0f, 0f, 0f, 1f)) {
            poses.mulPose(new Matrix4f().rotation(selector.priorCamera));
        }
        if (selector != null) {
            selector.priorCamera.identity();
            var camera = frame.clip.bones().get("camera");
            if (selectorLayer != null && (frame.clip == frame.idle || camera == null || camera.rotation() == null)) {
                InspectPose.camera(selectorLayer.clip(), selectorLayer.seconds(), null, selector.priorCamera);
            }
            selector.sampleActionCamera(view.clip, frame.clip, frame.idle, frame.seconds, selectorLayer, localInspect != null);
        }
        if (!placeKar98Hand(player, view, frame, transforms, poses, now)) {
            var walk = p90WalkOffset(player, loaded == null ? null : view, frame, poses, now);
            boolean m4WalkActive = usesM4A1Walk(player, loaded == null ? null : view, frame, poses, partialTick, now, localInspect);
            if (loaded != null) {
                float strength = firstPersonKickStrength(view, frame, now);
                float pitchWeight = 1f;
                if (GunType.AUG_ID.equals(view.packId) && frame.optic != null && frame.optic.model().augBuiltIn()
                        && frame.clip == frame.model.clips().get(SHOOT)) {
                    // The AUG's shot clip supplies pitch. Forge's extra sway does not add another pitch.
                    pitchWeight = 0f;
                } else if (strength != 0f && frame.aim > 0f && frame.optic == null
                        && frame.model.handAimPath() != null
                        && usesLocalHandAimPath(view, frame, player.getMainHandItem())) {
                    // The M4A1's authored shot moves the iron sights during ADS.
                    // Fade the port's extra hand pitch with the same aim value as the pose.
                    pitchWeight = 1f - frame.aim;
                }
                applyFirstPersonKick(poses, strength, pitchWeight);
            }
            if (walk != null) {
                poses.mulPose(walk);
            }
            if (m4WalkActive) {
                var local = new PoseStack();
                float aim = placeLocalHand(player, view, frame, local, partialTick);
                var placement = local.last().pose();
                poses.mulPose(m4a1Walk.offset(frame, placement, aim));
                poses.mulPose(placement);
            } else {
                placeLocalHand(player, loaded == null ? null : view, frame, poses, partialTick);
            }
        }
        var uh1 = view != null && frame.optic != null && frame.optic.model().uh1() != null
                && UH1_READOUT.matches(player.level(), view.snapshot.equipment(), frame.optic.model().uh1()) ? UH1_READOUT : null;
        submitGun(frame, transforms, poses, collector, light, OverlayTexture.NO_OVERLAY, !frame.leftHanded, true, uh1);
        if (view != null && frame.optic != null && frame.optic.model().mk5Readout() != null) {
            var optic = frame.optic.model();
            poses.pushPose();
            poses.mulPose(transforms[optic.mount()]);
            var mount = frame.model.bones().get(optic.mount()).pivot();
            poses.translate(mount.x, mount.y, mount.z);
            optic.mk5Readout().submit(poses, collector, Minecraft.getInstance().font,
                    view.snapshot.magazine() + (view.snapshot.chambered() ? 1 : 0), !frame.leftHanded);
            poses.popPose();
        }
        if (loaded != null) {
            submitAugFlashes(view, frame.model, transforms, poses, collector, now);
            String shellId = frame.gunType == null ? view.packId : frame.gunType.packId;
            GunPackShellRender.render(shellId, frame.model, transforms, poses, collector, light, !frame.leftHanded, now);
        }
        submitLocalArms(frame, transforms, poses, collector, player, avatar, light);
        if (pendingHandReturn != null && loaded != null && selection != null && view.slot == selection.slot
                && frame.clip == frame.idle && !player.isInvisible()
                && pendingHandReturn.returning.replacedBySettledHand(view.snapshot.session(), selection.slot,
                        GunPackIcons.gunItemId(stack), GunPackIcons.gunItemId(renderedStack),
                        view.snapshot.equipment(), pendingHandReturn.unconfirmedEquipment)) {
            // The intervening item has finished its draw and submitted its own gun and arms.
            pendingHandReturn = null;
        }
        if (remember) {
            visibleHand = new VisibleHand(selection, view.snapshot.session(), view.snapshot.equipment(), frame,
                    handBase, new Matrix4f(poses.last().pose()));
        }
        poses.popPose();
        if (loaded != null) {
            captureInspectPredecessor(view, loaded, frame, now, visualDrawAt, draw);
        }
        if (localInspect != null) {
            captureInspectCamera(localInspect, frame.seconds, now);
        }
        return true;
    }

    private static void submitLocalArms(Pose frame, Matrix4f[] transforms, PoseStack poses, SubmitNodeCollector collector,
                                        LocalPlayer player, AvatarRenderer<?> avatar, int light) {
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
    }

    private static LocalDraw prepareLocalDraw(View view, Loaded loaded, long now, ItemStack renderedStack) {
        var draw = localDraw;
        var origin = view.drawOrigin;
        if (draw == null || !draw.matches(view) || !GunPackIcons.matchesInspectItem(renderedStack, origin.item)) {
            return null;
        }
        if (draw.origin != null && draw.origin != origin) {
            localDraw = null;
            return null;
        }
        draw.origin = origin;
        draw.interrupted |= origin.interrupted || visualInspect(view, loaded, now) != null;
        if (draw.started == Long.MIN_VALUE && !draw.interrupted) {
            var clips = loaded.model().clips();
            if (GunType.SPAS_12_ID.equals(view.packId)) {
                String variant = spasClip("draw", view.burstMode, view.snapshot.magazine() == 0, view.snapshot.chambered());
                if (clips.containsKey(variant)) {
                    draw.clip = variant;
                }
            }
            var clip = clips.get(draw.clip);
            if (clip == null || elapsed(now, origin.received) >= clip.duration()) {
                localDraw = null;
                return null;
            }
            // This clock belongs to the hand-render pose. The received view still times input and sound.
            draw.started = now;
        }
        return draw;
    }

    private static HandSelection observeHandSelection(LocalPlayer player, ItemStack stack, long now) {
        var client = Minecraft.getInstance();
        if (player.isSpectator() || !client.options.getCameraType().isFirstPerson() || client.getCameraEntity() != player) {
            clearHandSwap();
            return null;
        }
        var previous = handSelection;
        var type = GunPackIcons.ownedGunType(stack);
        HandItem kind = stack.isEmpty() ? HandItem.EMPTY
                : type != null || GunPackIcons.hasGunMarker(stack) ? HandItem.GUN : HandItem.ORDINARY;
        UUID item = kind == HandItem.GUN ? GunPackIcons.gunItemId(stack) : null;
        int slot = player.getInventory().getSelectedSlot();
        if (previous != null && previous.player == player && previous.level == player.level()
                && previous.slot == slot && Objects.equals(previous.item, item) && previous.kind == kind) {
            if (handSwap != null && (MODELS.get(GunType.M4A1) != handSwap.destination || !ironSightM4A1(stack))) {
                handSwap = null;
            }
            return previous;
        }

        handSelection = new HandSelection(player, player.level(), slot, item, kind, now);
        localDraw = previous != null && previous.kind != HandItem.GUN && item != null
                && previous.player == player && previous.level == player.level() && previous.slot != slot
                ? new LocalDraw(handSelection, previous.observed) : null;
        var outgoing = visibleHand;
        var previousSwap = handSwap;
        visibleHand = null;
        handSwap = null;
        var destination = MODELS.get(GunType.M4A1);
        if (type == GunType.M4A1 && item != null && destination != null && ironSightM4A1(stack)
                && previous != null && previous.player == player && previous.level == player.level()
                && previous.slot != slot && !item.equals(previous.item)) {
            if (outgoing == null && pendingReturn(player, slot, item) && pendingHandReturn.destination == destination) {
                // A provisional idle pose does not replace the returned item's identity evidence.
                handSwap = pendingHandReturn;
                return handSelection;
            }
            var returning = returningHand(previousSwap, slot, item);
            if (returning != null) {
                // The outgoing item never handed off to the intermediate slot.
                handSwap = new HandSwap(destination, null, previousSwap.equipment);
                handSwap.action = true;
                handSwap.returning = returning;
                handSwap.returned = previousSwap.outgoing;
                var view = VIEWS.get(player.getId());
                if (view != null && view.gunType == GunType.M4A1) {
                    rememberPendingReturn(player, view.snapshot);
                }
            } else if (previousSwap != null && previousSwap.outgoing != null
                    && previousSwap.drawAt == Long.MIN_VALUE && !previousSwap.action
                    && (previousSwap.outgoing.selection.slot == slot || item.equals(previousSwap.outgoing.selection.item))) {
                // A different slot or physical item needs its own equipment state.
                handSwap = new HandSwap(destination, null, previousSwap.equipment);
            } else if (previous.kind != HandItem.GUN || outgoing != null && outgoing.selection == previous) {
                handSwap = new HandSwap(destination, outgoing, outgoing == null ? 0 : outgoing.equipment);
            }
        }
        return handSelection;
    }

    private static boolean ironSightM4A1(ItemStack stack) {
        return !GunModels.hasM4A1Optic(stack) && GunModels.m4a1PackSight(stack) == null;
    }

    private static HandReturn returningHand(HandSwap swap, int slot, UUID item) {
        if (swap == null || item == null) {
            return null;
        }
        if (swap.returning != null && swap.returning.slot() == slot && swap.returning.item().equals(item)) {
            return swap.returning;
        }
        var previous = swap.outgoing;
        return previous != null && previous.selection.slot == slot && item.equals(previous.selection.item)
                && swap.drawAt == Long.MIN_VALUE && !swap.action
                ? new HandReturn(previous.session, slot, item, previous.equipment, swap.equipment) : null;
    }

    public static boolean hasReturnedHandAuthority(LocalPlayer player, GunType gun, Snapshot snapshot) {
        if (player == null || handSelection == null || handSelection.player != player
                || handSelection.level != player.level()) {
            return true;
        }
        int slot = player.getInventory().getSelectedSlot();
        UUID item = GunPackIcons.gunItemId(player.getMainHandItem());
        var returning = returningHand(handSwap, slot, item);
        if (returning == null && pendingReturn(player, slot, item)) {
            returning = pendingHandReturn.returning;
        }
        return returning == null || gun == GunType.M4A1 && returning.accepts(snapshot.session(), slot, item,
                snapshot.equipment(), handReceipt != null && handReceipt.identified
                        && handReceipt.isFor(snapshot.session(), snapshot.equipment(), slot, item));
    }

    private static boolean pendingReturn(LocalPlayer player, int slot, UUID item) {
        return pendingHandReturn != null && pendingHandReturn.returned.selection.player == player
                && pendingHandReturn.returned.selection.level == player.level()
                && pendingHandReturn.returning.slot() == slot && pendingHandReturn.returning.item().equals(item);
    }

    private static void rememberPendingReturn(LocalPlayer player, Snapshot snapshot) {
        if (handSwap != null && handSwap.returning != null
                && snapshot.equipment() > handSwap.returning.originalEquipment()
                && !hasReturnedHandAuthority(player, GunType.M4A1, snapshot)) {
            handSwap.unconfirmedEquipment = Math.max(handSwap.unconfirmedEquipment, snapshot.equipment());
            pendingHandReturn = handSwap;
        }
    }

    public static boolean identifyHandReceipt(LocalPlayer player, InspectDrawReady ready) {
        if (handReceipt != null && handReceipt.isFor(ready.session(), ready.equipment(), ready.slot(), ready.item())
                && GunPackIcons.matchesInspectItem(player.getMainHandItem(), ready.item())) {
            var returning = returningHand(handSwap, ready.slot(), ready.item());
            if (returning == null && pendingReturn(player, ready.slot(), ready.item())) {
                returning = pendingHandReturn.returning;
            }
            boolean resolved = !handReceipt.identified && returning != null
                    && !returning.accepts(ready.session(), ready.slot(), ready.item(), ready.equipment(), false)
                    && returning.accepts(ready.session(), ready.slot(), ready.item(), ready.equipment(), true);
            handReceipt.identified = true;
            if (pendingReturn(player, ready.slot(), ready.item())
                    && pendingHandReturn.returning.session().equals(ready.session())) {
                pendingHandReturn = null;
            }
            return resolved;
        }
        return false;
    }

    private static boolean submitReturningIdle(HandSwap swap, LocalPlayer player, AvatarRenderer<?> avatar, PoseStack poses,
                                               SubmitNodeCollector collector, int light) {
        if (swap == null || swap.returned == null) {
            return false;
        }
        // The local stack is known. Use its geometry without sampling an unbound equipment state.
        var previous = swap.returned.pose;
        var frame = new Pose(previous.gunType, previous.model, previous.texture, previous.idle, previous.idle, 0f, 0f,
                player.getMainArm() == HumanoidArm.LEFT, false, previous.optic, previous.stock, previous.emptyStock,
                previous.magazineTier, previous.magazineLoaded, null, previous.oemMuzzle, previous.grip, previous.laser);
        var bones = transforms(frame);
        poses.pushPose();
        placeFirstPerson(frame, poses);
        submitGun(frame, bones, poses, collector, light, OverlayTexture.NO_OVERLAY, !frame.leftHanded, true, null);
        submitLocalArms(frame, bones, poses, collector, player, avatar, light);
        poses.popPose();
        return true;
    }

    private static boolean submitPutAway(HandSwap swap, LocalPlayer player, AvatarRenderer<?> avatar, PoseStack poses,
                                         SubmitNodeCollector collector, int light, long now) {
        if (swap.outgoing == null) {
            return false;
        }
        var previous = swap.outgoing.pose;
        var source = MODELS.get(previous.gunType);
        float duration = previous.model.putAwaySeconds();
        if (source == null || source.model() != previous.model || duration <= 0f || swap.stowed) {
            return false;
        }
        // Retain the outgoing sample before the hand tick starts the transition.
        float age = swap.stowAt == Long.MIN_VALUE ? 0f : Math.min(elapsed(now, swap.stowAt), duration);
        var clip = previous.model.clips().get("put_away");
        // The fixed Lua runners rewind from the end of the clip by this item's put-away time.
        float seconds = Math.max(0f, clip.duration() - duration) + age;
        float remaining = 1f - Math.min(age / (duration * .75f), 1f);
        float blend = 1f - remaining * remaining * remaining * remaining;
        var frame = new Pose(previous.gunType, previous.model, previous.texture, clip, previous.idle, seconds,
                previous.aim * (1f - blend), player.getMainArm() == HumanoidArm.LEFT, false,
                previous.optic, previous.stock, previous.emptyStock, previous.magazineTier, previous.magazineLoaded,
                null, previous.oemMuzzle, previous.grip, previous.laser);
        var bones = transforms(frame, new InspectPose.Mix(previous.clip, previous.seconds, seconds, blend));
        var placement = new PoseStack();
        placeFirstPerson(frame, placement);
        poses.pushPose();
        if (blend < 1f && frame.leftHanded == previous.leftHanded) {
            // Fade the last submitted walk/sprint/ADS placement on the outgoing model only.
            var delta = new Matrix4f(swap.outgoingPlacement).mul(new Matrix4f(placement.last().pose()).invert());
            var rotation = new Quaternionf().slerp(delta.getUnnormalizedRotation(new Quaternionf()), 1f - blend);
            var translation = delta.getTranslation(new Vector3f()).mul(1f - blend);
            poses.mulPose(new Matrix4f().translation(translation).rotate(rotation));
        }
        poses.mulPose(placement.last().pose());
        submitGun(frame, bones, poses, collector, light, OverlayTexture.NO_OVERLAY, !frame.leftHanded, true, null);
        submitLocalArms(frame, bones, poses, collector, player, avatar, light);
        poses.popPose();
        return true;
    }

    private enum HandItem { EMPTY, ORDINARY, GUN }

    private record HandSelection(LocalPlayer player, net.minecraft.world.level.Level level, int slot, UUID item,
                                 HandItem kind, long observed) {}

    private static final class DrawOrigin {
        final UUID item;
        final long received;
        boolean interrupted;

        DrawOrigin(UUID item, long received) {
            this.item = item;
            this.received = received;
        }
    }

    private static final class LocalDraw {
        final HandSelection selection;
        final long previousSelection;
        DrawOrigin origin;
        // The SPAS-12 runner selects its draw variant once. Later mode updates still affect idle and inspect.
        String clip = "draw";
        long started = Long.MIN_VALUE;
        boolean interrupted;

        LocalDraw(HandSelection selection, long previousSelection) {
            this.selection = selection;
            this.previousSelection = previousSelection;
        }

        boolean matches(View view) {
            var drawOrigin = view.drawOrigin;
            String id = view.packId == null ? view.gunType.packId : view.packId;
            return drawOrigin != null && view.slot == selection.slot && drawOrigin.received > previousSelection
                    && drawOrigin.item.equals(selection.item) && id.startsWith("tacz:");
        }
    }

    private record VisibleHand(HandSelection selection, UUID session, long equipment, Pose pose, Matrix4f base, Matrix4f placement) {}

    private static final class HandSwap {
        final Loaded destination;
        final VisibleHand outgoing;
        final Matrix4f outgoingPlacement;
        final long previousEquipment;
        long equipment;
        long stowAt = Long.MIN_VALUE;
        long drawAt = Long.MIN_VALUE;
        boolean action;
        boolean stowed;
        boolean drawTicked;
        HandReturn returning;
        VisibleHand returned;
        long unconfirmedEquipment;

        HandSwap(Loaded destination, VisibleHand outgoing, long previousEquipment) {
            this.destination = destination;
            this.outgoing = outgoing;
            this.outgoingPlacement = outgoing == null ? null : new Matrix4f(outgoing.base).invert().mul(outgoing.placement);
            this.previousEquipment = previousEquipment;
            this.equipment = previousEquipment;
        }
    }

    private static final class HandReceipt {
        final UUID session;
        final long equipment;
        final int slot;
        final UUID item;
        boolean action;
        boolean identified;

        HandReceipt(UUID session, long equipment, int slot, UUID item) {
            this.session = session;
            this.equipment = equipment;
            this.slot = slot;
            this.item = item;
        }

        boolean matches(View view, HandSelection selection, long previousEquipment) {
            return equipment > previousEquipment
                    && isFor(view.snapshot.session(), view.snapshot.equipment(), selection.slot, selection.item);
        }

        boolean isFor(UUID session, long equipment, int slot, UUID item) {
            return this.equipment == equipment && this.session.equals(session) && this.slot == slot && this.item.equals(item);
        }
    }

    private static void submitAugFlashes(View view, GunPackModel model, Matrix4f[] bones, PoseStack poses,
                                        SubmitNodeCollector collector, long now) {
        if (AUG_FLASHES.isEmpty() || !GunType.AUG_ID.equals(view.packId) || model.packMuzzle() == null) {
            return;
        }
        var display = model.packMuzzle();
        var level = Minecraft.getInstance().level;
        for (var flash : AUG_FLASHES) {
            if (flash.level == level && flash.equipment == view.snapshot.equipment() && flash.slot == view.slot
                    && !flash.submitted && (flash.until == 0 || now < flash.until)) {
                submitMuzzle(model, bones, poses, collector, display.scale(), true, false);
                if (flash.until == 0) {
                    flash.until = now + (long) (display.seconds() * 1_000_000_000L);
                }
                flash.submitted = true;
            }
        }
    }

    private static float firstPersonKickStrength(View view, Pose frame, long now) {
        float strength = shotKick(view, now) * Mth.lerp(frame.aim, 1f, .56f);
        if (GunType.P90_ID.equals(view.packId) && frame.optic != null && frame.optic.model().p90BuiltIn()
                && frame.clip == frame.model.clips().get(SHOOT)) {
            // Keep the authored shot track at full aim. Forge fades its extra translational sway with ADS.
            return strength * (1f - frame.aim);
        }
        return strength;
    }

    private static void applyFirstPersonKick(PoseStack poses, float strength, float pitchWeight) {
        if (strength == 0f) {
            return;
        }
        // Recoil pivots near the grip in camera space. Both arms and all gun bones inherit it.
        float pivot = pitchWeight != 0f ? .70f : 0f;
        poses.translate(0, .01f * strength, -pivot + .042f * strength);
        if (pitchWeight != 0f) {
            poses.rotateDegrees(Axis.XP, 4.6f * strength * pitchWeight);
            poses.translate(0, 0, pivot);
        }
    }

    private static void submitArm(Pose frame, Matrix4f[] transforms, PoseStack poses, SubmitNodeCollector collector,
                                  LocalPlayer player, AvatarRenderer<?> avatar, HumanoidArm authoredArm, int index, int light) {
        HumanoidArm actualArm = frame.leftHanded ? authoredArm.getOpposite() : authoredArm;
        Matrix4f bone = transforms[index];
        Quaternionf rotation = bone.getUnnormalizedRotation(new Quaternionf()).normalize();
        // Both native arm widths put their inside face four pixels from the rig origin after mirroring.
        // The rifle's authored grip is on that face, which can move when a keyframe scales the arm.
        float inside = frame.model.foregrip() < 0 ? 0f : authoredArm == HumanoidArm.LEFT ? -4f : 4f;
        Vector3f hand = new Vector3f(inside, ARM_LENGTH, 0);
        Vector3f end = bone.transformPosition(new Vector3f(frame.model.bones().get(index).pivot()).add(hand));
        Vector3f origin = end.sub(rotation.transform(hand));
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

    private static void drawAperture(OpticPackModel.Aperture aperture, PoseStack.Pose pose, VertexConsumer vertices) {
        int sides = 64;
        var center = aperture.center();
        var edge = new Vector3f();
        for (int i = 0; i < sides; i++) {
            vertices.addVertex(pose, center.x, center.y, center.z).setColor(-1);
            for (int j = i; j <= i + 1; j++) {
                double angle = j * (Math.PI * 2 / sides);
                edge.set(center).fma(.994f * (float) Math.cos(angle), aperture.x())
                        .fma(.994f * (float) Math.sin(angle), aperture.y());
                vertices.addVertex(pose, edge.x, edge.y, edge.z).setColor(-1);
            }
            vertices.addVertex(pose, edge.x, edge.y, edge.z).setColor(-1);
        }
    }

    private static void drawDepthWindow(GunPackModel.Part window, PoseStack.Pose pose, VertexConsumer vertices) {
        var matrix = SCOPE_DEPTH_TRANSFORM.get().set(pose.pose()).mul(window.transform());
        for (var quad : window.quads()) {
            var a = quad.a();
            var b = quad.b();
            var c = quad.c();
            var d = quad.d();
            vertices.addVertex(matrix, a.x, a.y, a.z).setColor(-1);
            vertices.addVertex(matrix, b.x, b.y, b.z).setColor(-1);
            vertices.addVertex(matrix, c.x, c.y, c.z).setColor(-1);
            vertices.addVertex(matrix, d.x, d.y, d.z).setColor(-1);
        }
    }

    private static void drawOcularDepth(OpticPackModel sight, GunPackModel.Part window, PoseStack.Pose pose,
                                       VertexConsumer vertices, boolean mirrored) {
        var matrix = SCOPE_DEPTH_TRANSFORM.get().set(pose.pose()).mul(window.transform());
        for (var quad : window.quads()) {
            float u0 = quad.u() / sight.width(), u1 = quad.u2() / sight.width();
            float v0 = quad.v() / sight.height(), v1 = quad.v2() / sight.height();
            var a = quad.a();
            var b = quad.b();
            var c = quad.c();
            var d = quad.d();
            vertices.addVertex(matrix, a.x, a.y, a.z).setUv(u0, v1);
            if (mirrored) {
                vertices.addVertex(matrix, d.x, d.y, d.z).setUv(u1, v1);
                vertices.addVertex(matrix, c.x, c.y, c.z).setUv(u1, v0);
                vertices.addVertex(matrix, b.x, b.y, b.z).setUv(u0, v0);
            } else {
                vertices.addVertex(matrix, b.x, b.y, b.z).setUv(u0, v0);
                vertices.addVertex(matrix, c.x, c.y, c.z).setUv(u1, v0);
                vertices.addVertex(matrix, d.x, d.y, d.z).setUv(u1, v1);
            }
        }
    }

    private static float elapsed(long now, long start) {
        return (now - start) / 1_000_000_000f;
    }

    private static void placeFirstPerson(Pose frame, PoseStack poses) {
        poses.scale(frame.leftHanded ? MODEL_UNIT : -MODEL_UNIT, MODEL_UNIT, MODEL_UNIT);
        poses.mulPose(firstPersonTransform(frame, frame.aim));
    }

    private static Matrix4f firstPersonTransform(Pose frame, float aim) {
        var idle = frame.model.idleView();
        return frame.optic == null ? idle.firstPersonTransform(frame.model.ironView(), aim, true)
                : frame.optic.model().firstPersonTransform(idle, aim);
    }

    private static float placeLocalHand(LocalPlayer player, View view, Pose frame, PoseStack poses, float partialTick) {
        var stack = player.getMainHandItem();
        var path = frame.model.handAimPath();
        if (!Float.isFinite(partialTick) || !LOCAL_AIM_TICKS.active(player, view, stack)
                || (view.gunType != GunType.M4A1 && !"tacz:svd".equals(view.packId))) {
            LOCAL_AIM_TICKS.hand.clear();
            placeFirstPerson(frame, poses);
            return frame.aim;
        }
        float raw = LOCAL_AIM_TICKS.progress.sample(partialTick);
        float progress = LOCAL_AIM_TICKS.hand.sample(KillHudClock.frameNanos(), raw, raw, true);
        if (path == null || !usesLocalHandAimPath(view, frame, stack)) {
            placeFirstPerson(frame, poses);
            return frame.aim;
        }
        poses.scale(frame.leftHanded ? MODEL_UNIT : -MODEL_UNIT, MODEL_UNIT, MODEL_UNIT);
        var hip = frame.optic == null ? firstPersonTransform(frame, 0f)
                : cameraSpaceOpticHip(frame);
        poses.mulPose(path.interpolate(hip, firstPersonTransform(frame, 1f), progress));
        return progress;
    }

    private static Matrix4f cameraSpaceOpticHip(Pose frame) {
        var sight = frame.optic.model();
        // The original applies this offset before the model's 180-degree turn around Z.
        // The local hand pose already uses camera axes.
        return sight.firstPersonTransform(frame.model.idleView(), 0f, -sight.idleHeight());
    }

    private static boolean usesLocalHandAimPath(View view, Pose frame, ItemStack stack) {
        if (view.gunType == GunType.M4A1) {
            String id = GunModels.m4a1PackSight(stack);
            return frame.optic == null ? id == null && !GunModels.hasM4A1Optic(stack)
                    : GunPackCatalog.REAP_IR_ID.equals(id);
        }
        return "tacz:svd".equals(view.packId) && frame.optic != null && frame.optic.model().psoAdsHorizontal();
    }

    private static void submitGun(Pose frame, Matrix4f[] transforms, PoseStack poses, SubmitNodeCollector collector,
                                  int light, int overlay, boolean mirrored, boolean firstPerson, Uh1Readout uh1) {
        collector.submitCustomGeometry(poses, RenderTypes.entityCutout(frame.texture),
                (pose, vertices) -> mesh(frame, transforms, pose, vertices, light, overlay, mirrored, firstPerson));
        if (frame.grip != null) {
            submitAttachment(frame, frame.grip, transforms, poses, collector, light, overlay, mirrored);
        }
        if (frame.laser != null) {
            submitAttachment(frame, frame.laser, transforms, poses, collector, light, overlay, mirrored);
        }
        if (frame.stock != null) {
            submitAttachment(frame, frame.stock, transforms, poses, collector, light, overlay, mirrored);
        }
        if (frame.oemMuzzle != null) {
            submitAttachment(frame, frame.oemMuzzle, transforms, poses, collector, light, overlay, mirrored);
        }
        if (frame.optic != null) {
            OpticPackModel sight = frame.optic.model();
            Vector3f mount = frame.model.bones().get(sight.mount()).pivot();
            boolean throughSight = firstPerson && frame.aim >= RETICLE_AIM_PROGRESS;
            var body = throughSight ? sight.aimBody() : sight.body();
            poses.pushPose();
            poses.mulPose(transforms[sight.mount()]);
            poses.translate(mount.x, mount.y, mount.z);
            var aperture = throughSight ? sight.aperture() : null;
            var depthWindow = throughSight ? sight.depthWindow() : null;
            // A reflex sight's authored ocular clips its mark even before the aimed lens pass begins.
            var ocularClip = sight.sightClip();
            boolean reflexMark = sight.aperture() == null && sight.depthWindow() == null
                    && ocularClip != null && ocularClip.clipsNearPlane();
            // Keep the P90's existing fully aimed depth and mark; the ocular clip is for its transition.
            var sightClip = throughSight && sight.p90BuiltIn() ? null : ocularClip;
            if (aperture != null || depthWindow != null) {
                // The world color has already been drawn. Only foreground hand geometry behind the lens
                // should fail the depth test, using the same projection and animated mount as the reticle.
                poses.pushPose();
                if (aperture != null) {
                    poses.last().pose().scaleLocal(.28f);
                } else if (sight.windowDepthScale() != 1f) {
                    // Keep the authored ring ahead of the window when the optic requires it.
                    poses.last().pose().scaleLocal(sight.windowDepthScale());
                }
                boolean texturedOcular = depthWindow != null && sightClip != null && sightClip.usesOcularDepth();
                var depthType = texturedOcular ? OCULAR_DEPTH.apply(frame.optic.textureId()) : SCOPE_APERTURE_DEPTH;
                collector.order(-1).submitCustomGeometry(poses, depthType,
                        (pose, vertices) -> {
                            if (depthWindow == null) {
                                drawAperture(aperture, pose, vertices);
                            } else if (texturedOcular) {
                                drawOcularDepth(sight, depthWindow, pose, vertices, mirrored);
                            } else {
                                drawDepthWindow(depthWindow, pose, vertices);
                            }
                        });
                poses.popPose();
            }
            collector.submitCustomGeometry(poses, RenderTypes.entityCutout(frame.optic.textureId()),
                    (pose, vertices) -> attachmentMesh(body, sight.width(), sight.height(), pose, vertices, light, overlay, mirrored));
            if (throughSight || firstPerson && reflexMark) {
                float reticleScale = aperture != null ? .26f : sight.reticleDepthScale();
                if (uh1 != null) {
                    if (!sight.uh1().rangeOnly()) {
                        sight.uh1().ammo().submit(poses, collector, uh1.ammo(), mirrored);
                    }
                    sight.uh1().range().submit(poses, collector, uh1.range(), mirrored);
                }
                if (aperture != null) {
                    collector.submitCustomGeometry(poses, RenderTypes.entityTranslucentEmissive(frame.optic.textureId()),
                            (pose, vertices) -> attachmentMesh(List.of(aperture.surround()), sight.width(), sight.height(),
                                    pose, vertices, 0xF000F0, overlay, mirrored));
                    // Project the sight lines at their existing size, ahead of the depth mask.
                }
                if (reticleScale != 1f) {
                    // Move the dot ahead of its ocular depth mask along the same perspective rays.
                    // Scaling the complete eye-relative pose preserves projected position and size.
                    poses.last().pose().scaleLocal(reticleScale);
                }
                // Capture the hand pass's view direction at submission, before queued geometry renders.
                var viewMatrix = sightClip != null && sightClip.clipsNearPlane() ? RenderSystem.getModelViewStack() : null;
                float cameraZx = viewMatrix == null ? 0f : viewMatrix.m02();
                float cameraZy = viewMatrix == null ? 0f : viewMatrix.m12();
                float cameraZz = viewMatrix == null ? 0f : viewMatrix.m22();
                collector.submitCustomGeometry(poses, RenderTypes.entityTranslucentEmissive(frame.optic.textureId()),
                        sightClip == null
                                ? (pose, vertices) -> attachmentMesh(sight.reticle(), sight.width(), sight.height(),
                                        pose, vertices, 0xF000F0, overlay, mirrored)
                                : (pose, vertices) -> sightClip.render(pose, vertices, overlay, mirrored, reticleScale,
                                        cameraZx, cameraZy, cameraZz));
            }
            poses.popPose();
        }
        if (frame.muzzle && frame.model.muzzleFlash() >= 0) {
            var packFlash = frame.packFlash;
            var display = frame.model.packMuzzle();
            if (packFlash != null && (!firstPerson || display == null
                    || (packFlash.shown && frame.seconds >= display.seconds()))) {
                return;
            }
            Loaded m4a1 = MODELS.get(GunType.M4A1);
            boolean observerFlash = !firstPerson && m4a1 != null && m4a1.model() == frame.model;
            if ((observerFlash && frame.seconds >= M4A1_OBSERVER_FLASH_SECONDS)
                    || (firstPerson && packFlash == null && frame.seconds >= FIRST_PERSON_FLASH_SECONDS)) {
                return;
            }
            float scale = 1f;
            if (observerFlash) {
                scale = M4A1_OBSERVER_FLASH_SCALE;
            } else if (firstPerson) {
                scale = packFlash != null ? display.scale() : switch (frame.gunType.kind()) {
                    case DEAGLE -> 1.8f;
                    case B93R -> 1.35f;
                    case GLOCK_17 -> 1.05f;
                    case M4A1 -> 1.30f;
                    case HK416D -> 1.10f;
                };
            }
            submitMuzzle(frame.model, transforms, poses, collector, scale, firstPerson, observerFlash);
            if (packFlash != null) {
                // On a slower frame, present the approved flash once before applying the native lifetime.
                packFlash.shown = true;
            }
        }
    }

    private static void submitMuzzle(GunPackModel model, Matrix4f[] transforms, PoseStack poses, SubmitNodeCollector collector,
                                     float scale, boolean emissiveSprite, boolean observerSpark) {
        int index = model.muzzleFlash();
        Vector3f tip = model.bones().get(index).pivot();
        poses.pushPose();
        poses.mulPose(transforms[index]);
        poses.translate(tip.x, tip.y, tip.z);
        poses.scale(scale, scale, scale);
        var flash = emissiveSprite ? RenderTypes.eyes(FIRST_PERSON_FLASH_TEXTURE)
                : RenderTypes.entityTranslucentEmissive(observerSpark ? SPARK_TEXTURE : MUZZLE_TEXTURE);
        collector.submitCustomGeometry(poses, flash,
                emissiveSprite ? GlockPackRender::firstPersonMuzzleMesh : GlockPackRender::muzzleMesh);
        poses.popPose();
    }

    private static void firstPersonMuzzleMesh(PoseStack.Pose pose, VertexConsumer vertices) {
        muzzleMesh(pose, vertices);
        // The eyes pipeline culls back faces. The crossed flash must also face the mirrored hand camera.
        int light = 0xF000F0;
        int overlay = OverlayTexture.NO_OVERLAY;
        for (Vector3f[] plane : MUZZLE_PLANES) {
            emit(vertices, pose, plane[3], MUZZLE_NORMAL, 0, 0, light, overlay);
            emit(vertices, pose, plane[2], MUZZLE_NORMAL, 1, 0, light, overlay);
            emit(vertices, pose, plane[1], MUZZLE_NORMAL, 1, 1, light, overlay);
            emit(vertices, pose, plane[0], MUZZLE_NORMAL, 0, 1, light, overlay);
        }
    }

    private static void muzzleMesh(PoseStack.Pose pose, VertexConsumer vertices) {
        int light = 0xF000F0;
        int overlay = OverlayTexture.NO_OVERLAY;
        for (Vector3f[] plane : MUZZLE_PLANES) {
            emit(vertices, pose, plane[0], MUZZLE_NORMAL, 0, 1, light, overlay);
            emit(vertices, pose, plane[1], MUZZLE_NORMAL, 1, 1, light, overlay);
            emit(vertices, pose, plane[2], MUZZLE_NORMAL, 1, 0, light, overlay);
            emit(vertices, pose, plane[3], MUZZLE_NORMAL, 0, 0, light, overlay);
        }
    }

    private static Matrix4f[] transforms(Pose frame) {
        return transforms(frame, null);
    }

    private static Matrix4f[] transforms(Pose frame, InspectPose.Mix mix) {
        return transforms(frame, mix, null);
    }

    private static Matrix4f[] transforms(Pose frame, InspectPose.Mix mix, SpasSelector.Layer selector) {
        var bones = frame.model.bones();
        Matrix4f[] result = new Matrix4f[bones.size()];
        for (int i = 0; i < bones.size(); i++) {
            var bone = bones.get(i);
            Matrix4f matrix = bone.parent() < 0 ? new Matrix4f() : new Matrix4f(result[bone.parent()]);
            result[i] = applyBone(frame, bone, matrix, mix, selector);
        }
        return result;
    }

    private static Matrix4f applyBone(Pose frame, GunPackModel.Bone bone, Matrix4f matrix) {
        return applyBone(frame, bone, matrix, null, null);
    }

    private static Matrix4f applyBone(Pose frame, GunPackModel.Bone bone, Matrix4f matrix,
                                      InspectPose.Mix mix, SpasSelector.Layer selector) {
        PackAnimation.Transform sample;
        if (selector == null) {
            sample = frame.clip.sample(bone.name(), frame.seconds, frame.idle);
        } else {
            var base = selector.clip().sample(bone.name(), selector.seconds(), frame.model.clips().get(IDLE));
            sample = frame.clip == frame.idle ? base : frame.clip.sampleOver(bone.name(), frame.seconds, base);
        }
        var old = mix == null ? null : mix.from().bones().get(bone.name());
        var target = old == null ? null : frame.clip.bones().get(bone.name());
        Vector3f position = sample.position();
        Vector3f scale = sample.scale();
        if (target != null && old.position() != null && target.position() != null) {
            position = old.position().sample(mix.fromTime())
                    .lerp(target.position().sample(mix.toTime()), mix.weight(), new Vector3f());
        }
        if (target != null && old.scale() != null && target.scale() != null) {
            scale = old.scale().sample(mix.fromTime())
                    .lerp(target.scale().sample(mix.toTime()), mix.weight(), new Vector3f());
        }
        Vector3f pivot = bone.pivot();
        matrix.translate(position).translate(pivot);
        GunPackModel.rotate(matrix, bone.rotation());
        if (target != null && old.rotation() != null && target.rotation() != null) {
            InspectPose.rotate(matrix, old.rotation().sample(mix.fromTime()), target.rotation().sample(mix.toTime()), mix.weight());
        } else {
            GunPackModel.rotate(matrix, sample.rotation());
        }
        return matrix.scale(scale).translate(-pivot.x, -pivot.y, -pivot.z);
    }

    private static void mesh(Pose frame, Matrix4f[] transforms, PoseStack.Pose root, VertexConsumer vertices,
                             int light, int overlay, boolean mirrored, boolean firstPerson) {
        var bones = frame.model.bones();
        var rig = frame.model.magazineRig();
        boolean hideMount = frame.optic == null ? frame.model.scopeRequiredForMount() : frame.optic.model().hideScopeMount();
        var replacedStock = frame.stock == null ? (frame.emptyStock ? frame.model.stockReplacementBones() : Set.<Integer>of())
                : frame.stock.model().replacedBones();
        var replacedGrip = frame.grip == null ? Set.<Integer>of() : frame.grip.model().replacedBones();
        var replacedLaser = frame.laser == null ? Set.<Integer>of() : frame.laser.model().replacedBones();
        boolean showLaserAdapter = frame.laser != null && frame.laser.model().laserAdapter();
        var hiddenHandguard = frame.grip == null && frame.laser == null ? frame.model.unequippedGripHiddenBones() : Set.<Integer>of();
        boolean showStockAdapter = frame.stock != null && frame.stock.model().stockAdapter();
        int tier = firstPerson ? frame.magazineTier : 0;
        Matrix4f extraAnchor = rig != null && firstPerson && rig.additional() >= 0 && rig.magazine() >= 0
                && frame.clip.bones().containsKey("additional_magazine") ? transforms[rig.additional()] : null;
        // A zero-scale keyframe hides the extra copy. Re-anchor its bones without inheriting the primary magazine's scale.
        Matrix4f[] extra = extraAnchor != null && Math.abs(extraAnchor.determinant3x3()) > 1e-6f
                ? new Matrix4f[bones.size()] : null;
        for (int i = 0; i < bones.size(); i++) {
            var bone = bones.get(i);
            boolean magazine = rig != null && rig.tiers()[i] >= 0;
            if (magazine && tier != rig.tiers()[i]) {
                continue;
            }
            boolean magazineRounds = rig != null && rig.rounds()[i] == 2;
            if (extra != null && (magazine || (magazineRounds && frame.magazineLoaded))) {
                Matrix4f parent = bone.parent() < 0 ? null : extra[bone.parent()];
                extra[i] = applyBone(frame, bone, new Matrix4f(parent == null ? extraAnchor : parent));
                submitBone(frame, bone, extra[i], root, vertices, light, overlay, mirrored);
            }
            if (rig != null && ((!firstPerson && rig.rounds()[i] != 0)
                    || (magazineRounds && !frame.magazineLoaded)
                    || (rig.rounds()[i] == 1 && !frame.clip.bones().containsKey("bullet")))) {
                continue;
            }
            if ((frame.optic != null && bone.ironSight()) || (frame.optic == null && frame.model.foldedSightBones().contains(i))
                    || (hideMount && frame.model.scopeMountBones().contains(i))
                    || replacedGrip.contains(i) || replacedLaser.contains(i) || hiddenHandguard.contains(i)
                    || (!showLaserAdapter && frame.model.laserAdapterBones().contains(i))
                    || replacedStock.contains(i) || (!showStockAdapter && frame.model.stockAdapterBones().contains(i))
                    || (frame.oemMuzzle != null && frame.oemMuzzle.model().replacedBones().contains(i))) {
                continue;
            }
            submitBone(frame, bone, transforms[i], root, vertices, light, overlay, mirrored);
        }
    }

    private static void submitBone(Pose frame, GunPackModel.Bone bone, Matrix4f transform, PoseStack.Pose root,
                                   VertexConsumer vertices, int light, int overlay, boolean mirrored) {
        if (bone.quads().isEmpty() || (frame.model.magazineRig() != null && Math.abs(transform.determinant3x3()) <= 1e-6f)) {
            return;
        }
        PoseStack.Pose pose = root.copy();
        pose.mulPose(transform);
        meshQuads(bone.quads(), frame.model.textureWidth(), frame.model.textureHeight(), pose, vertices, light, overlay, mirrored);
    }

    private static void submitAttachment(Pose frame, LoadedAttachment loaded, Matrix4f[] transforms, PoseStack poses,
                                         SubmitNodeCollector collector, int light, int overlay, boolean mirrored) {
        var attachment = loaded.model();
        Vector3f mount = frame.model.bones().get(attachment.mount()).pivot();
        poses.pushPose();
        poses.mulPose(transforms[attachment.mount()]);
        poses.translate(mount.x, mount.y, mount.z);
        collector.submitCustomGeometry(poses, RenderTypes.entityCutout(loaded.textureId()),
                (pose, vertices) -> attachmentMesh(attachment.parts(), attachment.width(), attachment.height(),
                        pose, vertices, light, overlay, mirrored));
        poses.popPose();
    }

    static void attachmentMesh(List<GunPackModel.Part> parts, int width, int height, PoseStack.Pose root,
                                       VertexConsumer vertices, int light, int overlay, boolean mirrored) {
        for (var part : parts) {
            PoseStack.Pose pose = root.copy();
            pose.mulPose(part.transform());
            meshQuads(part.quads(), width, height, pose, vertices, light, overlay, mirrored);
        }
    }

    private static void meshQuads(List<GunPackModel.Quad> quads, float width, float height, PoseStack.Pose pose,
                                  VertexConsumer vertices, int light, int overlay, boolean mirrored) {
        for (var quad : quads) {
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

    private static void emit(VertexConsumer out, PoseStack.Pose pose, Vector3fc vertex, Vector3fc normal,
                             float u, float v, int light, int overlay) {
        out.addVertex(pose, vertex).setColor(0xFFFFFFFF).setUv(u, v).setOverlay(overlay).setLight(light)
                .setNormal(pose, normal);
    }

    record Pose(GunType gunType, GunPackModel model, Identifier texture, PackAnimation clip, PackAnimation idle, float seconds, float aim,
                boolean leftHanded, boolean muzzle, LoadedOptic optic, LoadedAttachment stock, boolean emptyStock,
                int magazineTier, boolean magazineLoaded, PackFlash packFlash, LoadedAttachment oemMuzzle, LoadedAttachment grip, LoadedAttachment laser) {
    }

    private static final class PackFlash {
        private boolean shown;
    }

    private static final class AugFlash {
        private final ClientLevel level;
        private final long equipment;
        private final int slot;
        private final Vec3 fallback;
        private long until;
        private boolean submitted;

        private AugFlash(ClientLevel level, long equipment, int slot, Vec3 fallback) {
            this.level = level;
            this.equipment = equipment;
            this.slot = slot;
            this.fallback = fallback;
        }
    }

    private static final class ObserverFlash {
        private final ClientLevel level;
        private final PackObserverShot shot;
        private long until;
        private boolean submitted;

        private ObserverFlash(ClientLevel level, PackObserverShot shot) {
            this.level = level;
            this.shot = shot;
        }
    }

    private record Aim(float from, long started) {
    }

    // Dot visibility and shot recoil use raw partial ticks. Hands and lenses have separate presentation rules.
    private static final class LocalAimTicks {
        private final TickAimProgress progress = new TickAimProgress();
        private final AimSmoothing worldFov = new AimSmoothing(.5f);
        private final AimSmoothing modelFov = new AimSmoothing(.5f);
        private final AimSmoothing hand = new AimSmoothing(1.2f);
        private long fovFrame;
        private LocalPlayer owner;
        private View equipped;
        private UUID item;

        void reset() {
            owner = null;
            equipped = null;
            item = null;
            progress.reset();
            clearCameraFov();
            hand.clear();
        }

        void observe(LocalPlayer player, View view) {
            if (owner != player) {
                reset();
                owner = player;
            }
            if (view == null || !matches(view)) {
                equipped = view;
                item = view == null ? null : GunPackIcons.gunItemId(player.getMainHandItem());
                progress.clearProgress();
                clearCameraFov();
                hand.clear();
            }
        }

        void clearCameraFov() {
            worldFov.clear();
            modelFov.clear();
        }

        private boolean matches(View view) {
            return equipped != null && view != null && equipped.slot == view.slot
                    && equipped.snapshot.equipment() == view.snapshot.equipment()
                    && equipped.gunType == view.gunType && Objects.equals(equipped.packId, view.packId);
        }

        private boolean active(LocalPlayer player, View view, ItemStack stack) {
            return owner == player && matches(view) && Objects.equals(item, GunPackIcons.gunItemId(stack));
        }

        void tick(LocalPlayer player, View view, long millis) {
            if (owner != player) {
                reset();
                owner = player;
            }
            var stack = player.getMainHandItem();
            if (!active(player, view, stack) || player.isSpectator() || !player.isAlive()) {
                progress.clearProgress();
                progress.tick(millis, false, 0f);
                return;
            }
            var host = LocalAim.hostId(view);
            float duration = PackDisplayAssets.aimSeconds(host, stack, view.aimSeconds);
            progress.tick(millis, view.snapshot.aiming(), duration);
        }

        float sample(Minecraft client, LocalPlayer player, View view, ItemStack stack) {
            return active(player, view, stack)
                    ? progress.sample(client.getDeltaTracker().getGameTimeDeltaPartialTick(true)) : 0f;
        }
    }

    // Hands, lenses and observer poses keep their existing presentation curves.
    private static final class LocalAim {
        private String host;
        private int slot;
        private long equipment;
        private AimTransition transition;

        boolean matches(View view) {
            return view.slot == slot && view.snapshot.equipment() == equipment && host.equals(hostId(view));
        }

        private static String hostId(View view) {
            return view.packId != null ? view.packId : view.gunType.packId;
        }

        void clear() {
            host = null;
            transition = null;
        }

        float sample(View view, ItemStack stack, long now) {
            String id = hostId(view);
            float duration = PackDisplayAssets.aimSeconds(id, stack, view.aimSeconds);
            boolean target = view.snapshot.aiming();
            AimTransition next = host == null || !matches(view)
                    ? new AimTransition(0f, view.aim.started, target, duration)
                    : transition.change(target, duration, now);
            host = id;
            slot = view.slot;
            equipment = view.snapshot.equipment();
            transition = next;
            return next.pose(now);
        }
    }

    record LoadedOptic(OpticPackModel model, Identifier textureId, TextureResources texture) {
        LoadedOptic forView(int index) {
            var selected = model.forView(index);
            return selected == model ? this : new LoadedOptic(selected, textureId, texture);
        }
    }

    record LoadedAttachment(AttachmentPackModel model, Identifier textureId, TextureResources texture) {
    }

    static final class ObserverSmoke {
        private final long started;
        private boolean consumed;

        private ObserverSmoke(long started) {
            this.started = started;
        }
    }

    private static final class InspectPredecessor {
        private final int entity;
        private final long equipment;
        private final int slot;
        private final Loaded model;
        private final String name;
        private final long started;
        private final DrawOrigin drawOrigin;
        private long frame;
        private float progress;
        private boolean stopped;

        private InspectPredecessor(View view, Loaded model, String name, long started, DrawOrigin drawOrigin) {
            this.entity = view.snapshot.entityId();
            this.equipment = view.snapshot.equipment();
            this.slot = view.slot;
            this.model = model;
            this.name = name;
            this.started = started;
            this.drawOrigin = drawOrigin;
        }

        private boolean matches(View view, Loaded model, String name, long started) {
            return entity == view.snapshot.entityId() && equipment == view.snapshot.equipment() && slot == view.slot
                    && this.model == model && this.name.equals(name) && this.started == started;
        }
    }

    private record Inspect(int entity, long equipment, int slot, Loaded model, String name, PackAnimation clip, long started,
                           InspectAudio.Track audio, PackAnimation predecessor, float stoppedFor, float visualEnd,
                           float fromTime, long predecessorFrame, boolean modeExited) {
        Inspect withModeExit() {
            return new Inspect(entity, equipment, slot, model, name, clip, started, audio, predecessor, stoppedFor,
                    visualEnd, predecessor.duration(), predecessorFrame, true);
        }

        boolean matches(View view) {
            return view.snapshot.entityId() == entity && view.snapshot.equipment() == equipment && view.slot == slot;
        }

        float transition(float seconds) {
            return predecessor == null ? 1f : InspectPose.transition(stoppedFor + seconds);
        }

        void advanceAudio(Minecraft client, LocalPlayer player, long now) {
            if (audio != null) {
                audio.advance(client.getSoundManager(), player, now);
            }
        }
    }

    private record View(GunType gunType, String packId, float aimSeconds, Snapshot snapshot, String clip, long started,
                        long lastShot, Aim aim,
                        boolean fed, boolean muzzle, ObserverSmoke smoke, long received, int slot, PackFlash packFlash,
                        boolean burstMode, DrawOrigin drawOrigin) {
        Loaded model() {
            return packId != null ? PackDisplayAssets.model(packId) : MODELS.get(gunType);
        }

        boolean matches(ItemStack stack) {
            return packId != null ? packId.equals(GunPackIcons.ownedPackGun(stack)) : GunModels.matches(stack, gunType);
        }
    }
}
