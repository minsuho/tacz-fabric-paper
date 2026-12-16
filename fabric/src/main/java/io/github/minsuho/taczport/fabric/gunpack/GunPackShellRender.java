package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.M1014Reload;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

final class GunPackShellRender {
    private static final Logger LOGGER = LoggerFactory.getLogger("taczport");
    private static final float MODEL_PIXELS = 16f;
    private static final int MAX_VISIBLE_SHELLS = 16;
    private static final float PACK_12G_LATERAL_SCALE = .45f;
    private static final ArrayDeque<Flight> FLIGHTS = new ArrayDeque<>();
    private static final Map<String, Loaded> MODELS = new HashMap<>();
    private static final Set<String> MISSING = new HashSet<>();
    private static String activeGun;
    private static long popAt;

    private GunPackShellRender() {
    }

    static void load(Minecraft client, Path directory, GunType gunType, GunPackModel gun) {
        load(client, directory, gunType.packId, gunType.ammoType.packId, gun,
                Identifier.parse("taczport:external_" + gunType.name + "_shell"));
    }

    static void loadPack(Minecraft client, Path directory, String id, GunPackModel gun) {
        int split = id.indexOf(':');
        Identifier textureId = Identifier.fromNamespaceAndPath("taczport",
                "external_shell/" + id.substring(0, split) + "/" + id.substring(split + 1));
        load(client, directory, id, "tacz:12g", gun, textureId);
    }

    private static void load(Minecraft client, Path directory, String id, String ammo, GunPackModel gun,
                             Identifier textureId) {
        TextureResources texture = null;
        try {
            int mount = GunPackModel.boneIndex(gun.bones(), "shell");
            Path root = directory.toRealPath();
            var gunIndex = GunPackModel.json(GunPackModel.resource(root, "data", id,
                    "index/guns/", ".json"));
            var gunDisplay = GunPackModel.json(GunPackModel.resource(root, "assets", gunIndex.get("display").getAsString(),
                    "display/guns/", ".json"));
            var ejection = gunDisplay.getAsJsonObject("shell");
            if (ejection == null) {
                return;
            }
            var display = ejection;
            if (!display.has("model") || !display.has("texture")) {
                var ammoIndex = GunPackModel.json(GunPackModel.resource(root, "data", ammo,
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
            var timings = gunDisplay.getAsJsonObject("state_machine_param");
            long cycleDelay = GunType.M870_ID.equals(id) ? delay(timings, "bolt_shell_ejecting_time") : 0;
            long emptyDelay = GunType.M870_ID.equals(id) ? delay(timings, "intro_shell_ejecting_time") : 0;
            String label = "TaCZ external " + id + " shell";
            if (id.equals(M1014Reload.GUN_ID) || GunType.M870_ID.equals(id)) {
                // The optional pack can be a ZIP. Use the pack decoder on its already validated texture path.
                try (var image = PackDisplayAssets.readImage(path, width, height, 4096)) {
                    texture = TextureResources.from2dImage(() -> label, image);
                }
            } else {
                texture = GlockPackRender.attachmentTexture(path, width, height, label);
            }
            client.getTextureManager().registerProvider(textureId, new ExternalTextureProvider(texture));
            MODELS.put(id, new Loaded(mount, textureId, texture, List.copyOf(parts), width, height,
                    velocity, variation, acceleration, spin, seconds, cycleDelay, emptyDelay));
            LOGGER.info("Loaded external TaCZ {} shell on the shell bone", id);
        } catch (IOException | RuntimeException error) {
            if (texture != null) {
                texture.close();
            }
            LOGGER.warn("Could not load the external {} shell: {}", id, error.toString());
        }
    }

    private static long delay(JsonObject timings, String key) {
        float seconds = timings == null || !timings.has(key) ? 0 : GunPackModel.number(timings.get(key));
        if (seconds < 0 || seconds > 2) {
            throw new IllegalArgumentException("Invalid shell timing " + key);
        }
        return Math.round(seconds * 1_000_000_000d);
    }

    static void packEvent(String id, GunPackModel gun, boolean shot, String clip, long now) {
        boolean manual = GunType.M870_ID.equals(id);
        if (manual && "reload_end".equals(clip)) {
            clear();
            return;
        }
        boolean cycle = manual && "bolt".equals(clip);
        boolean emptyIntro = manual && "reload_intro_empty".equals(clip);
        if (!(shot && M1014Reload.GUN_ID.equals(id)) && !cycle && !emptyIntro) {
            return;
        }
        if (!MODELS.containsKey(id) && !MISSING.contains(id)) {
            PackDisplayAssets.loadShell(id, gun);
            if (!MODELS.containsKey(id)) {
                MISSING.add(id);
            }
        }
        Loaded model = MODELS.get(id);
        if (model == null) {
            return;
        }
        activate(id);
        if (cycle || emptyIntro) {
            popAt = now + (cycle ? model.cycleDelay : model.emptyDelay);
        } else {
            onShot(id, now);
        }
    }

    static void onShot(String id, long now) {
        Loaded model = MODELS.get(id);
        if (model == null) {
            return;
        }
        activate(id);
        expire(now, model);
        if (FLIGHTS.size() == MAX_VISIBLE_SHELLS) {
            FLIGHTS.removeFirst();
        }
        var random = ThreadLocalRandom.current();
        Vector3f velocity = new Vector3f(model.velocity).add(model.variation.x * random.nextFloat(),
                model.variation.y * random.nextFloat(), model.variation.z * random.nextFloat());
        FLIGHTS.addLast(new Flight(now, velocity));
    }

    private static void activate(String id) {
        if (!id.equals(activeGun)) {
            clear();
            activeGun = id;
        }
    }

    static void render(String id, GunPackModel gun, Matrix4f[] bones, PoseStack poses, SubmitNodeCollector collector,
                       int light, boolean mirrored, long now) {
        if (!id.equals(activeGun)) {
            return;
        }
        if (popAt != 0 && now >= popAt) {
            long scheduled = popAt;
            popAt = 0;
            onShot(id, scheduled);
        }
        Loaded model = MODELS.get(id);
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
            // Keep the local case beside the receiver long enough to read in the port's hand projection.
            float lateral = hasActivePackShell() ? PACK_12G_LATERAL_SCALE : 1f;
            poses.translate(-travel.x * MODEL_PIXELS * lateral, travel.y * MODEL_PIXELS, travel.z * MODEL_PIXELS);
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

    static boolean hasActivePackShell() {
        return M1014Reload.GUN_ID.equals(activeGun) || GunType.M870_ID.equals(activeGun);
    }

    static void clear() {
        FLIGHTS.clear();
        activeGun = null;
        popAt = 0;
    }

    static void close(Minecraft client) {
        for (Loaded model : MODELS.values()) {
            client.getTextureManager().release(model.textureId);
            model.texture.close();
        }
        clear();
        MODELS.clear();
        MISSING.clear();
    }

    private record Loaded(int mount, Identifier textureId, TextureResources texture,
                          List<GunPackModel.Part> parts, int width, int height,
                          Vector3f velocity, Vector3f variation, Vector3f acceleration, Vector3f spin, float seconds,
                          long cycleDelay, long emptyDelay) {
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
