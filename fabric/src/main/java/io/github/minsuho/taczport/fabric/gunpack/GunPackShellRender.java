package io.github.minsuho.taczport.fabric.gunpack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.minsuho.taczport.gun.GunType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

final class GunPackShellRender {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final float MODEL_PIXELS = 16f;
    private static final int MAX_VISIBLE_SHELLS = 16;
    private static final ArrayDeque<Flight> FLIGHTS = new ArrayDeque<>();
    private static final Map<GunType, Loaded> MODELS = new EnumMap<>(GunType.class);
    private static GunType activeGun;

    private GunPackShellRender() {
    }

    static void load(Minecraft client, Path directory, GunType gunType, GunPackModel gun) {
        TextureResources texture = null;
        try {
            int mount = GunPackModel.boneIndex(gun.bones(), "shell");
            Path root = directory.toRealPath();
            var gunIndex = GunPackModel.json(GunPackModel.resource(root, "data", gunType.packId,
                    "index/guns/", ".json"));
            var gunDisplay = GunPackModel.json(GunPackModel.resource(root, "assets", gunIndex.get("display").getAsString(),
                    "display/guns/", ".json"));
            var ejection = gunDisplay.getAsJsonObject("shell");
            if (ejection == null) {
                return;
            }
            var display = ejection;
            if (!display.has("model") || !display.has("texture")) {
                var ammoIndex = GunPackModel.json(GunPackModel.resource(root, "data", gunType.ammoType.packId,
                        "index/ammo/", ".json"));
                display = GunPackModel.json(GunPackModel.resource(root, "assets", ammoIndex.get("display").getAsString(),
                        "display/ammo/", ".json")).getAsJsonObject("shell");
            }
            var geometry = GunPackModel.json(GunPackModel.resource(root, "assets", display.get("model").getAsString(),
                    "geo_models/", ".json")).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
            var info = geometry.getAsJsonObject("description");
            int width = info.get("texture_width").getAsInt();
            int height = info.get("texture_height").getAsInt();
            float seconds = GunPackModel.number(ejection.get("living_time"));
            if (width < 1 || width > 4096 || height < 1 || height > 4096 || seconds <= 0 || seconds > 2f) {
                throw new IllegalArgumentException("Invalid shell dimensions or lifetime");
            }
            var bones = GunPackModel.bones(geometry.getAsJsonArray("bones"), Set.of());
            var parts = new ArrayList<GunPackModel.Part>();
            for (int i = 0; i < bones.size(); i++) {
                var bone = bones.get(i);
                if (!bone.quads().isEmpty()) {
                    parts.add(new GunPackModel.Part(bone.quads(), GunPackModel.bindTransform(bones, i)));
                }
            }
            if (parts.isEmpty()) {
                throw new IllegalArgumentException("Missing shell mesh");
            }
            var velocity = GunPackModel.vector(ejection.get("initial_velocity"));
            var variation = GunPackModel.vector(ejection.get("random_velocity"));
            var acceleration = GunPackModel.vector(ejection.get("acceleration"));
            var spin = GunPackModel.vector(ejection.get("angular_velocity"));
            var path = GunPackModel.resource(root, "assets", display.get("texture").getAsString(), "textures/", ".png");
            texture = GlockPackRender.attachmentTexture(path, width, height, "TaCZ external " + gunType.displayName + " shell");
            Identifier textureId = Identifier.parse("taczport:external_" + gunType.name + "_shell");
            client.getTextureManager().registerProvider(textureId, new ExternalTextureProvider(texture));
            MODELS.put(gunType, new Loaded(mount, textureId, texture, List.copyOf(parts), width, height,
                    velocity, variation, acceleration, spin, seconds));
            LOGGER.info("Loaded external TaCZ {} shell on the shell bone", gunType.displayName);
        } catch (IOException | RuntimeException error) {
            if (texture != null) {
                texture.close();
            }
            LOGGER.warn("Could not load the external {} shell: {}", gunType.displayName, error.toString());
        }
    }

    static void onShot(GunType gunType, long now) {
        Loaded model = MODELS.get(gunType);
        if (model == null) {
            return;
        }
        if (activeGun != gunType) {
            clear();
            activeGun = gunType;
        }
        expire(now, model);
        if (FLIGHTS.size() == MAX_VISIBLE_SHELLS) {
            FLIGHTS.removeFirst();
        }
        var random = ThreadLocalRandom.current();
        Vector3f velocity = new Vector3f(model.velocity).add(model.variation.x * random.nextFloat(),
                model.variation.y * random.nextFloat(), model.variation.z * random.nextFloat());
        FLIGHTS.addLast(new Flight(now, velocity));
    }

    static void render(GunType gunType, GunPackModel gun, Matrix4f[] bones, PoseStack poses, SubmitNodeCollector collector,
                       int light, boolean mirrored, long now) {
        if (activeGun != gunType || FLIGHTS.isEmpty()) {
            return;
        }
        Loaded model = MODELS.get(gunType);
        expire(now, model);
        for (Flight flight : FLIGHTS) {
            if (flight.origin == null) {
                // Capture the ejector pose once so the case no longer follows the recoil animation.
                flight.origin = poses.last().copy();
                var bone = gun.bones().get(model.mount);
                flight.origin.mulPose(new Matrix4f(bones[model.mount]).translate(bone.pivot()));
            }
            float age = (now - flight.started) / 1_000_000_000f;
            Vector3f travel = new Vector3f(flight.velocity).mul(age).fma(.5f * age * age, model.acceleration);
            Vector3f turn = model.spin;
            poses.pushPose();
            poses.last().set(flight.origin);
            poses.translate(-travel.x * MODEL_PIXELS, travel.y * MODEL_PIXELS, travel.z * MODEL_PIXELS);
            poses.rotateDegrees(Axis.XN, turn.x * age);
            poses.rotateDegrees(Axis.YN, turn.y * age);
            poses.rotateDegrees(Axis.ZP, turn.z * age);
            collector.submitCustomGeometry(poses, RenderTypes.entityCutout(model.textureId),
                    (pose, vertices) -> GlockPackRender.attachmentMesh(model.parts, model.width, model.height,
                            pose, vertices, light, OverlayTexture.NO_OVERLAY, mirrored));
            poses.popPose();
        }
    }

    private static void expire(long now, Loaded model) {
        while (!FLIGHTS.isEmpty() && now - FLIGHTS.getFirst().started >= model.seconds * 1_000_000_000L) {
            FLIGHTS.removeFirst();
        }
    }

    static void clear() {
        FLIGHTS.clear();
        activeGun = null;
    }

    static void close(Minecraft client) {
        for (Loaded model : MODELS.values()) {
            client.getTextureManager().release(model.textureId);
            model.texture.close();
        }
        MODELS.clear();
    }

    private record Loaded(int mount, Identifier textureId, TextureResources texture,
                          List<GunPackModel.Part> parts, int width, int height,
                          Vector3f velocity, Vector3f variation, Vector3f acceleration, Vector3f spin, float seconds) {
    }

    private static final class Flight {
        private final long started;
        private final Vector3f velocity;
        private PoseStack.Pose origin;

        private Flight(long started, Vector3f velocity) {
            this.started = started;
            this.velocity = velocity;
        }
    }
}
