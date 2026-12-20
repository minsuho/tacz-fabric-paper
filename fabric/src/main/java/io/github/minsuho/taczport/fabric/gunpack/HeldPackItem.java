package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public final class HeldPackItem implements SpecialModelRenderer<PackDisplayAssets.Loaded> {
    private static final HeldPackItem RENDERER = new HeldPackItem();
    // The fixed Forge item model applies these before the ammo or attachment renderer.
    private static final ItemTransform AMMO_FIRST = transform(0, 0, 0, 0, 0, .5f);
    private static final ItemTransform ATTACHMENT_FIRST = transform(-90, 25, 1.13f, 3.2f, 1.13f, .68f);
    private static final ItemTransform ATTACHMENT_THIRD = transform(0, 0, 0, 1, 1, .55f);
    private static final float MODEL_UNIT = 1f / 16f;

    private HeldPackItem() {
    }

    public static boolean append(ItemStackRenderState state, ItemStack stack, ItemDisplayContext context) {
        boolean first = context.firstPerson();
        if (!first && context != ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                && context != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
            return false;
        }
        var asset = GunPackIcons.heldAsset(stack);
        if (asset == null) {
            return false;
        }
        appendLoaded(state, context, asset);
        return true;
    }

    static void appendLoaded(ItemStackRenderState state, ItemDisplayContext context, PackDisplayAssets.Loaded asset) {
        var mesh = asset.held();
        boolean first = context.firstPerson();
        var layer = state.newLayer();
        layer.setItemTransform(mesh.ammo() ? (first ? AMMO_FIRST : ItemTransform.NO_TRANSFORM)
                : (first ? ATTACHMENT_FIRST : ATTACHMENT_THIRD));
        layer.setLocalTransform(first ? mesh.first() : mesh.third());
        layer.setupSpecialModel(RENDERER, asset);
    }

    @Override
    public void submit(PackDisplayAssets.Loaded asset, PoseStack poses, SubmitNodeCollector collector,
                       int light, int overlay, boolean foil, int outlineColor) {
        var mesh = asset.held();
        if (mesh.parts().isEmpty()) {
            collector.submitCustomGeometry(poses, RenderTypes.entityTranslucent(asset.textureId()),
                    (pose, vertices) -> slot(pose, vertices, light, overlay));
        } else {
            collector.submitCustomGeometry(poses, RenderTypes.entityCutout(asset.textureId()),
                    (pose, vertices) -> GlockPackRender.attachmentMesh(mesh.parts(), mesh.width(), mesh.height(),
                            pose, vertices, light, overlay, true));
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer) {
        // Hand submission supplies a pose directly and does not need GUI or world bounds.
    }

    @Override
    public PackDisplayAssets.Loaded extractArgument(ItemStack stack) {
        return GunPackIcons.heldAsset(stack);
    }

    private static ItemTransform transform(float yaw, float roll, float x, float y, float z, float scale) {
        return new ItemTransform(new Vector3f(0, yaw, roll), new Vector3f(x, y, z).mul(MODEL_UNIT), new Vector3f(scale));
    }

    static Mesh flat(boolean ammo) {
        var center = new Matrix4f().translation(.5f, .5f, .5f);
        return new Mesh(ammo, 0, 0, List.of(), center, center);
    }

    private static void slot(PoseStack.Pose pose, VertexConsumer out, int light, int overlay) {
        slotVertex(pose, out, .5f, .5f, 1, 0, light, overlay);
        slotVertex(pose, out, -.5f, .5f, 0, 0, light, overlay);
        slotVertex(pose, out, -.5f, -.5f, 0, 1, light, overlay);
        slotVertex(pose, out, .5f, -.5f, 1, 1, light, overlay);
    }

    private static void slotVertex(PoseStack.Pose pose, VertexConsumer out, float x, float y,
                                   float u, float v, int light, int overlay) {
        out.addVertex(pose, x, y, -.5f * MODEL_UNIT).setColor(-1).setUv(u, v).setOverlay(overlay).setLight(light)
                .setNormal(pose, 0, 0, 1);
    }

    static Mesh read(Path root, JsonObject display, boolean ammo) throws IOException {
        var geometry = GunPackModel.json(GunPackModel.resource(root, "assets", display.get("model").getAsString(),
                "geo_models/", ".json")).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        var info = geometry.getAsJsonObject("description");
        int width = info.get("texture_width").getAsInt();
        int height = info.get("texture_height").getAsInt();
        if (width < 1 || height < 1 || width > 1024 || height > 1024) {
            throw new IOException("Invalid held item texture dimensions");
        }
        var hidden = Set.of("division", "division_2", "division_3", "division_4");
        var bones = GunPackModel.heldBones(geometry.getAsJsonArray("bones"), hidden);
        var parts = new ArrayList<GunPackModel.Part>();
        for (int i = 0; i < bones.size(); i++) {
            if (!bones.get(i).quads().isEmpty()) {
                parts.add(new GunPackModel.Part(bones.get(i).quads(), GunPackModel.bindTransform(bones, i)));
            }
        }
        if (parts.isEmpty()) {
            throw new IOException("Missing held item mesh");
        }
        // Vanilla centers the Forge baked model by -0.5 before its custom draw.
        // In pack coordinates the combined first-person basis reflects X and uses 16 pixels per block.
        var first = new Matrix4f().translation(.5f, .5f, .5f).scale(-MODEL_UNIT, MODEL_UNIT, MODEL_UNIT);
        var third = ammo ? new Matrix4f().translation(.5f, .5f, .5f).mul(ammoThirdPerson(display, bones)) : first;
        return new Mesh(ammo, width, height, List.copyOf(parts), first, third);
    }

    private static Matrix4f ammoThirdPerson(JsonObject display, List<GunPackModel.Bone> bones) {
        var transform = display.getAsJsonObject("transform");
        var scales = transform == null ? null : transform.getAsJsonObject("scale");
        var scale = scales == null || !scales.has("thirdperson") ? new Vector3f(1) : GunPackModel.vector(scales.get("thirdperson"));
        var pose = new Matrix4f().scaling(-1, -1, 1);
        // Forge walks from the hand locator back to the model root and scales about the model's origin.
        for (int i = GunPackModel.findBone(bones, "thirdperson_hand"); i >= 0; i = bones.get(i).parent()) {
            var bone = bones.get(i);
            var offset = new Vector3f(bone.pivot());
            if (bone.parent() >= 0) {
                offset.sub(bones.get(bone.parent()).pivot());
            }
            var angles = bone.rotation();
            float radians = (float) (Math.PI / 180);
            pose.rotateXYZ(-angles.x * radians, -angles.y * radians, -angles.z * radians)
                    .translate(-offset.x * scale.x * MODEL_UNIT, offset.y * scale.y * MODEL_UNIT,
                            -offset.z * scale.z * MODEL_UNIT);
        }
        return pose.scale(scale.x * MODEL_UNIT, -scale.y * MODEL_UNIT, scale.z * MODEL_UNIT);
    }

    record Mesh(boolean ammo, int width, int height, List<GunPackModel.Part> parts, Matrix4fc first, Matrix4fc third) {
    }
}
