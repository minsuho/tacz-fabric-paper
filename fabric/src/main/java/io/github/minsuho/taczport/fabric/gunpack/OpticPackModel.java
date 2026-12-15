package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import io.github.minsuho.taczport.gun.GunType;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

record OpticPackModel(Path texture, int width, int height, float zoom, float modelFov, int mount,
                      GunPackModel.Locator sightView, List<Part> body, List<Part> reticle) {
    static OpticPackModel read(Path directory, GunPackModel gun) throws IOException {
        Path root = directory.toRealPath();
        JsonObject index = GunPackModel.json(GunPackModel.resource(root, "data", GunType.M4A1_OPTIC_ID,
                "index/attachments/", ".json"));
        JsonObject display = GunPackModel.json(GunPackModel.resource(root, "assets", index.get("display").getAsString(),
                "display/attachments/", ".json"));
        if (!"scope".equals(index.get("type").getAsString()) || !display.get("sight").getAsBoolean()
                || display.get("scope").getAsBoolean()) {
            throw new IllegalArgumentException("Expected the EXP3 holographic sight");
        }
        JsonObject geo = GunPackModel.json(GunPackModel.resource(root, "assets", display.get("model").getAsString(),
                "geo_models/", ".json")).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        JsonObject dimensions = geo.getAsJsonObject("description");
        int width = dimensions.get("texture_width").getAsInt();
        int height = dimensions.get("texture_height").getAsInt();
        float zoom = GunPackModel.number(display.getAsJsonArray("zoom").get(0));
        float fov = GunPackModel.number(display.get("fov"));
        if (width < 1 || width > 4096 || height < 1 || height > 4096 || zoom <= 0 || fov <= 0 || fov >= 180) {
            throw new IllegalArgumentException("Invalid optic display settings");
        }

        int mount = GunPackModel.boneIndex(gun.bones(), "scope_pos");
        List<GunPackModel.Bone> bones = GunPackModel.bones(geo.getAsJsonArray("bones"), Set.of("ocular"));
        int view = GunPackModel.boneIndex(bones, "scope_view");
        Matrix4f sight = GunPackModel.bindTransform(gun.bones(), mount).translate(gun.bones().get(mount).pivot())
                .mul(GunPackModel.bindTransform(bones, view)).translate(bones.get(view).pivot());
        var locator = new GunPackModel.Locator(sight.getTranslation(new Vector3f()),
                sight.getNormalizedRotation(new Quaternionf()));
        int reticleRoot = GunPackModel.boneIndex(bones, "division");
        var body = new ArrayList<Part>();
        var reticle = new ArrayList<Part>();
        for (int i = 0; i < bones.size(); i++) {
            var bone = bones.get(i);
            if (bone.quads().isEmpty()) {
                continue;
            }
            int parent = i;
            while (parent >= 0 && parent != reticleRoot) {
                parent = bones.get(parent).parent();
            }
            (parent == reticleRoot ? reticle : body).add(new Part(bone.quads(), GunPackModel.bindTransform(bones, i)));
        }
        if (body.isEmpty() || reticle.isEmpty()) {
            throw new IllegalArgumentException("Missing optic body or reticle");
        }
        Path texture = GunPackModel.resource(root, "assets", display.get("texture").getAsString(), "textures/", ".png");
        return new OpticPackModel(texture, width, height, zoom, fov, mount, locator, List.copyOf(body), List.copyOf(reticle));
    }

    record Part(List<GunPackModel.Quad> quads, Matrix4f transform) {
    }
}
