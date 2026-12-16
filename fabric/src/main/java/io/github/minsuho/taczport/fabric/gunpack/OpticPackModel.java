package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import io.github.minsuho.taczport.gun.GunPackCatalog;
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
                      GunPackModel.Locator sightView, List<GunPackModel.Part> body,
                      List<GunPackModel.Part> aimBody, List<GunPackModel.Part> reticle, Aperture aperture) {
    static OpticPackModel read(Path directory, GunPackModel gun) throws IOException {
        return read(directory.toRealPath(), gun, GunType.M4A1_OPTIC_ID);
    }

    static OpticPackModel read(Path root, GunPackModel gun, String id) throws IOException {
        JsonObject index = GunPackModel.json(GunPackModel.resource(root, "data", id,
                "index/attachments/", ".json"));
        JsonObject display = GunPackModel.json(GunPackModel.resource(root, "assets", index.get("display").getAsString(),
                "display/attachments/", ".json"));
        boolean contender = GunPackCatalog.CONTENDER_ID.equals(id);
        boolean mauser = GunPackCatalog.KAR98_SCOPE_ID.equals(id);
        boolean magnified = contender || mauser;
        if (!"scope".equals(index.get("type").getAsString()) || display.get("scope").getAsBoolean() != magnified
                || (!magnified && !display.get("sight").getAsBoolean())) {
            throw new IllegalArgumentException("Unexpected optic display type for " + id);
        }
        JsonObject geo = GunPackModel.json(GunPackModel.resource(root, "assets", display.get("model").getAsString(),
                "geo_models/", ".json")).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        JsonObject dimensions = geo.getAsJsonObject("description");
        int width = dimensions.get("texture_width").getAsInt();
        int height = dimensions.get("texture_height").getAsInt();
        float zoom = GunPackModel.number(display.getAsJsonArray("zoom").get(0));
        float fov = GunPackModel.number(contender ? display.getAsJsonArray("views_fov").get(0) : display.get("fov"));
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
        int ring = magnified ? GunPackModel.boneIndex(bones, "ocular_ring") : -1;
        int centerMark = contender ? GunPackModel.boneIndex(bones, "bone4") : -1;
        var body = new ArrayList<GunPackModel.Part>();
        var aimBody = new ArrayList<GunPackModel.Part>();
        var reticle = new ArrayList<GunPackModel.Part>();
        Aperture aperture = null;
        for (int i = 0; i < bones.size(); i++) {
            var bone = bones.get(i);
            if (bone.quads().isEmpty()) {
                continue;
            }
            int parent = i;
            while (parent >= 0 && parent != reticleRoot) {
                parent = bones.get(parent).parent();
            }
            var part = new GunPackModel.Part(bone.quads(), GunPackModel.bindTransform(bones, i));
            if (parent != reticleRoot) {
                body.add(part);
                if (i == ring) {
                    aimBody.add(part);
                }
            } else if (!contender || i == centerMark) {
                // The rest of the Contender's division branch is intended for the original stencil pass.
                if (mauser && i == reticleRoot) {
                    // The division bone contains the view-window texture, its black surround and the sight lines.
                    var window = part.quads().stream().filter(quad ->
                            quad.u2() - quad.u() > width / 2f && quad.v2() - quad.v() > height / 2f
                    ).findFirst().orElse(null);
                    if (window != null) {
                        Matrix4f transform = part.transform();
                        var a = transform.transformPosition(new Vector3f(window.a()));
                        var b = transform.transformPosition(new Vector3f(window.b()));
                        var c = transform.transformPosition(new Vector3f(window.c()));
                        var d = transform.transformPosition(new Vector3f(window.d()));
                        // The black surround uses the same atlas row as the window's opaque swatch.
                        var surround = part.quads().stream()
                                .filter(quad -> quad == window || Math.min(quad.u(), quad.u2()) == 68f
                                        && Math.min(quad.v(), quad.v2()) == 0f).toList();
                        var lines = part.quads().stream().filter(quad -> !surround.contains(quad)).toList();
                        if (!lines.isEmpty() && surround.size() > 1) {
                            aperture = new Aperture(new Vector3f(a).lerp(c, .5f),
                                    b.sub(a).mul(.5f), d.sub(a).mul(.5f),
                                    new GunPackModel.Part(surround, transform));
                            part = new GunPackModel.Part(lines, transform);
                        }
                    }
                }
                reticle.add(part);
            }
        }
        if (body.isEmpty() || reticle.isEmpty() || (magnified && aimBody.isEmpty())) {
            throw new IllegalArgumentException("Missing optic body or reticle");
        }
        Path texture = GunPackModel.resource(root, "assets", display.get("texture").getAsString(), "textures/", ".png");
        var exterior = List.copyOf(body);
        return new OpticPackModel(texture, width, height, zoom, fov, mount, locator, exterior,
                magnified ? List.copyOf(aimBody) : exterior, List.copyOf(reticle), aperture);
    }

    record Aperture(Vector3f center, Vector3f x, Vector3f y, GunPackModel.Part surround) {}
}
