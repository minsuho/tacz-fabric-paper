package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

record AttachmentPackModel(Path texture, int width, int height, int mount, Set<Integer> replacedBones,
                           List<GunPackModel.Part> parts, boolean stockAdapter, boolean laserAdapter) {
    static AttachmentPackModel read(Path directory, GunPackModel gun, String id, String type,
                                    Set<Integer> replacedBones) throws IOException {
        Path root = directory.toRealPath();
        var index = GunPackModel.json(GunPackModel.resource(root, "data", id,
                "index/attachments/", ".json"));
        if (!type.equals(index.get("type").getAsString())) {
            throw new IllegalArgumentException("Expected a " + type + " attachment");
        }
        var display = GunPackModel.json(GunPackModel.resource(root, "assets", index.get("display").getAsString(),
                "display/attachments/", ".json"));
        var geo = GunPackModel.json(GunPackModel.resource(root, "assets", display.get("model").getAsString(),
                "geo_models/", ".json")).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        var info = geo.getAsJsonObject("description");
        int width = info.get("texture_width").getAsInt();
        int height = info.get("texture_height").getAsInt();
        if (width < 1 || width > 4096 || height < 1 || height > 4096) {
            throw new IllegalArgumentException("Invalid attachment texture dimensions");
        }

        var bones = GunPackModel.bones(geo.getAsJsonArray("bones"), Set.of());
        var parts = new ArrayList<GunPackModel.Part>();
        for (int i = 0; i < bones.size(); i++) {
            var bone = bones.get(i);
            if (!bone.quads().isEmpty()) {
                parts.add(new GunPackModel.Part(bone.quads(), GunPackModel.bindTransform(bones, i)));
            }
        }
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("Missing attachment mesh");
        }

        int mount = GunPackModel.boneIndex(gun.bones(), type + "_pos");
        Path texture = GunPackModel.resource(root, "assets", display.get("texture").getAsString(), "textures/", ".png");
        boolean keepMuzzle = "muzzle".equals(type) && display.has("show_muzzle") && display.get("show_muzzle").getAsBoolean();
        boolean stockAdapter = "stock".equals(type) && new JsonPrimitive("ar_stock_adapter").equals(display.get("adapter"));
        boolean laserAdapter = "laser".equals(type) && new JsonPrimitive("laser_adapter").equals(display.get("adapter"));
        return new AttachmentPackModel(texture, width, height, mount, keepMuzzle ? Set.of() : replacedBones,
                List.copyOf(parts), stockAdapter, laserAdapter);
    }
}
