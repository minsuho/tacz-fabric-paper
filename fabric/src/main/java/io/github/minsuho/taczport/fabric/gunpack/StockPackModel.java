package io.github.minsuho.taczport.fabric.gunpack;

import io.github.minsuho.taczport.gun.GunType;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

record StockPackModel(Path texture, int width, int height, int mount, Set<Integer> replacedBones,
                      List<GunPackModel.Part> parts) {
    static StockPackModel read(Path directory, GunPackModel gun) throws IOException {
        Path root = directory.toRealPath();
        var index = GunPackModel.json(GunPackModel.resource(root, "data", GunType.M4A1_STOCK_ID,
                "index/attachments/", ".json"));
        if (!"stock".equals(index.get("type").getAsString())) {
            throw new IllegalArgumentException("Expected the M4A1 stock");
        }
        var display = GunPackModel.json(GunPackModel.resource(root, "assets", index.get("display").getAsString(),
                "display/attachments/", ".json"));
        var geo = GunPackModel.json(GunPackModel.resource(root, "assets", display.get("model").getAsString(),
                "geo_models/", ".json")).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        var info = geo.getAsJsonObject("description");
        int width = info.get("texture_width").getAsInt();
        int height = info.get("texture_height").getAsInt();
        if (width < 1 || width > 4096 || height < 1 || height > 4096) {
            throw new IllegalArgumentException("Invalid stock texture dimensions");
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
            throw new IllegalArgumentException("Missing stock mesh");
        }

        int mount = GunPackModel.boneIndex(gun.bones(), "stock_pos");
        int baked = GunPackModel.boneIndex(gun.bones(), "oem_stock_tactical");
        var replaced = new HashSet<Integer>();
        replaced.add(baked);
        for (int i = baked + 1; i < gun.bones().size(); i++) {
            if (replaced.contains(gun.bones().get(i).parent())) {
                replaced.add(i);
            }
        }
        Path texture = GunPackModel.resource(root, "assets", display.get("texture").getAsString(), "textures/", ".png");
        return new StockPackModel(texture, width, height, mount, Set.copyOf(replaced), List.copyOf(parts));
    }
}
