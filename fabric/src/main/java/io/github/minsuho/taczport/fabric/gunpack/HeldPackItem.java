package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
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
import java.util.function.Function;
import java.util.function.Supplier;

public final class HeldPackItem implements SpecialModelRenderer<PackDisplayAssets.Loaded> {
    private static final HeldPackItem RENDERER = new HeldPackItem(View.PLAIN);
    private static final HeldPackItem FIRST_PERSON = new HeldPackItem(View.FIRST_PERSON);
    private static final HeldPackItem THIRD_PERSON = new HeldPackItem(View.THIRD_PERSON);
    private static final Function<Identifier, RenderType> HELD_EMISSIVE = heldEmissive(
            "taczport_held_emissive_cutout", EntityRenderPipelineVariant.CUTOUT);
    private static final Function<Identifier, RenderType> HELD_EMISSIVE_CULL = heldEmissive(
            "taczport_held_emissive_cutout_cull", EntityRenderPipelineVariant.CUTOUT_CULL);
    // The fixed Forge item model applies these before the ammo or attachment renderer.
    private static final ItemTransform AMMO_FIRST = transform(0, 0, 0, 0, 0, .5f);
    private static final ItemTransform ATTACHMENT_FIRST = transform(-90, 25, 1.13f, 3.2f, 1.13f, .68f);
    private static final ItemTransform ATTACHMENT_THIRD = transform(0, 0, 0, 1, 1, .55f);
    private static final ItemTransform ATTACHMENT_GROUND = transform(0, 0, 0, 2, 0, .5f);
    private static final ItemTransform ATTACHMENT_FIXED = transform(180, 0, 0, 0, 0, 1);
    private static final float MODEL_UNIT = 1f / 16f;
    private static final Vector3fc[] FLAT_EXTENTS = {
            new Vector3f(-.5f, -.5f, -.5f * MODEL_UNIT), new Vector3f(-.5f, .5f, -.5f * MODEL_UNIT),
            new Vector3f(.5f, -.5f, -.5f * MODEL_UNIT), new Vector3f(.5f, .5f, -.5f * MODEL_UNIT)
    };

    private enum View { PLAIN, FIRST_PERSON, THIRD_PERSON }

    private final View view;

    private HeldPackItem(View view) {
        this.view = view;
    }

    public static boolean append(ItemStackRenderState state, ItemStack stack, ItemDisplayContext context) {
        if (context == ItemDisplayContext.GUI || context == ItemDisplayContext.HEAD) {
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
        // Shelves display the item front like an item frame. Vanilla still positions it on the shelf.
        var poseContext = context == ItemDisplayContext.ON_SHELF ? ItemDisplayContext.FIXED : context;
        var layer = state.newLayer();
        layer.setItemTransform(mesh.ammo() ? (poseContext.firstPerson() ? AMMO_FIRST : ItemTransform.NO_TRANSFORM)
                : switch (poseContext) {
                    case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> ATTACHMENT_FIRST;
                    case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> ATTACHMENT_THIRD;
                    case GROUND -> ATTACHMENT_GROUND;
                    case FIXED -> ATTACHMENT_FIXED;
                    default -> ItemTransform.NO_TRANSFORM;
                });
        layer.setLocalTransform(switch (poseContext) {
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> mesh.third();
            case GROUND -> mesh.ground();
            case FIXED -> mesh.fixed();
            default -> mesh.first();
        });
        if (poseContext == ItemDisplayContext.GROUND || poseContext == ItemDisplayContext.FIXED
                || poseContext == ItemDisplayContext.NONE) {
            layer.setExtents(mesh.extents());
        }
        boolean specialInHand = mesh.sight() != null || mesh.scope() != null || mesh.unattachedRange() != null;
        var renderer = switch (poseContext) {
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> specialInHand ? FIRST_PERSON : RENDERER;
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND ->
                    mesh.scope() != null && !mesh.scope().emissive().isEmpty() ? THIRD_PERSON : RENDERER;
            default -> RENDERER;
        };
        layer.setupSpecialModel(renderer, asset);
    }

    @Override
    public void submit(PackDisplayAssets.Loaded asset, PoseStack poses, SubmitNodeCollector collector,
                       int light, int overlay, boolean foil, int outlineColor) {
        var mesh = asset.held();
        if (mesh.parts().isEmpty()) {
            collector.submitCustomGeometry(poses, RenderTypes.entityTranslucent(asset.textureId()),
                    (pose, vertices) -> slot(pose, vertices, light, overlay));
            return;
        }
        boolean firstPerson = view == View.FIRST_PERSON;
        var sight = firstPerson ? mesh.sight() : null;
        var scope = view != View.PLAIN ? mesh.scope() : null;
        var body = scope != null ? (firstPerson ? scope.body() : scope.bodyWithoutEmissive())
                : sight != null ? sight.body() : mesh.parts();
        // Forge's loose scope cutout culls backs. Keep the other held passes on their existing cutout.
        boolean cull = firstPerson && scope != null && scope.cullBackFaces();
        var layer = cull ? RenderTypes.entityCutoutCull(asset.textureId()) : RenderTypes.entityCutout(asset.textureId());
        var bodyClip = firstPerson && scope != null ? scope.bodyClip() : null;
        var modelView = sight != null || bodyClip != null ? RenderSystem.getModelViewStack() : null;
        float cameraZx = modelView == null ? 0f : modelView.m02();
        float cameraZy = modelView == null ? 0f : modelView.m12();
        float cameraZz = modelView == null ? 0f : modelView.m22();
        collector.submitCustomGeometry(poses, layer, (pose, vertices) -> {
            GlockPackRender.attachmentMesh(body, mesh.width(), mesh.height(), pose, vertices, light, overlay, true);
            if (bodyClip != null) {
                bodyClip.renderOutside(pose, vertices, light, overlay, true, cameraZx, cameraZy, cameraZz);
            }
        });
        if (scope != null && !scope.emissive().isEmpty()) {
            var emissiveLayer = cull ? HELD_EMISSIVE_CULL : HELD_EMISSIVE;
            collector.submitCustomGeometry(poses, emissiveLayer.apply(asset.textureId()),
                    (pose, vertices) -> GlockPackRender.attachmentMesh(scope.emissive(), mesh.width(), mesh.height(),
                            pose, vertices, 0xF000F0, overlay, true));
        }
        if (sight != null) {
            // The ocular is a stencil in Forge's sight pass, not a colored pane. Clip the
            // authored division to it with the held item's pose and leave normal depth testing in place.
            var sightLayer = cull ? HELD_EMISSIVE_CULL.apply(asset.textureId())
                    : RenderTypes.entityTranslucentEmissive(asset.textureId());
            collector.submitCustomGeometry(poses, sightLayer,
                    (pose, vertices) -> sight.clip().render(pose, vertices, overlay, true, 1f,
                            cameraZx, cameraZy, cameraZz));
        }
        if (firstPerson && scope != null && scope.caption() != null) {
            var label = Uh1Display.Label.of(Minecraft.getInstance().font, "AMMO");
            scope.caption().submit(poses, collector, label, true, -label.width() * .5f, 1f);
        } else if (firstPerson && mesh.unattachedRange() != null) {
            // Forge passes no gun to a loose optic. Ammo is blank, range is unavailable,
            // and the range text retains the held model's authored depth.
            var range = mesh.unattachedRange();
            var label = Uh1Display.Label.of(Minecraft.getInstance().font, range.label());
            range.text().submit(poses, collector, label, true, -label.width(), 1f);
        }
    }

    private static Function<Identifier, RenderType> heldEmissive(String name, EntityRenderPipelineVariant cutout) {
        var variant = new EntityRenderPipelineVariant(name, cutout.nonOitColorTargetState(),
                cutout.nonOitDepthStencilState(), EntityRenderPipelineVariant.Lighting.NONE,
                false, true, true, cutout.hasBackFaceCulling(), false, true, false, false, false);
        return Util.memoize(texture -> RenderType.create(name, RenderSetup.nonOitBuilder(RenderPipelines.entity(
                        new RenderPipelines.EntityParameters(variant, null)))
                .withTexture("Sampler0", texture).useOverlay().createRenderSetup()));
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer) {
        // World layers supply the bounds of their specific mesh.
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
        return new Mesh(ammo, 0, 0, List.of(), center, center, center, center, () -> FLAT_EXTENTS, null, null, null);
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

    static MeshImage read(Path root, JsonObject display, boolean ammo, String id) throws IOException {
        var geometry = GunPackModel.json(GunPackModel.resource(root, "assets", display.get("model").getAsString(),
                "geo_models/", ".json")).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        var info = geometry.getAsJsonObject("description");
        int width = info.get("texture_width").getAsInt();
        int height = info.get("texture_height").getAsInt();
        if (width < 1 || height < 1 || width > 1024 || height > 1024) {
            throw new IOException("Invalid held item texture dimensions");
        }
        boolean fmp13 = GunPackCatalog.SIGHT_INFITAC_FMP13_ID.equals(id);
        boolean ta31 = GunPackCatalog.ACOG_TA31_ID.equals(id);
        boolean c79 = GunPackCatalog.C79_ID.equals(id);
        // Forge receives no attachment or gun stack in the loose item renderer. Both
        // optical paths use their default pose regardless of the saved zoom.
        boolean mk5 = GunPackCatalog.MK5HD_ID.equals(id);
        boolean hamr = GunPackCatalog.HAMR_ID.equals(id);
        boolean xm157 = GunPackCatalog.XM157_ID.equals(id);
        boolean mixed = !ammo && (mk5 || hamr || GunPackCatalog.VUDU_ID.equals(id) || GunPackCatalog.AMG_10_ID.equals(id))
                && display.has("scope") && display.get("scope").getAsBoolean()
                && display.has("sight") && display.get("sight").getAsBoolean();
        boolean objectiveGlow = GunPackCatalog.SCOUT_ID.equals(id) || GunPackCatalog.MK4ERT_ID.equals(id)
                || GunPackCatalog.QMK152_ID.equals(id) || GunPackCatalog.M1866_SCOPE_ID.equals(id)
                || GunPackCatalog.SPRINGFIELD_SCOPE_ID.equals(id) || (mk5 || hamr) && mixed || xm157;
        boolean closedScope = !ammo && (fmp13 || ta31 || c79 || objectiveGlow || mixed || GunPackCatalog.CONTENDER_ID.equals(id)
                || GunPackCatalog.RETRO_2X_ID.equals(id) || GunPackCatalog.KAR98_SCOPE_ID.equals(id)
                || GunPackCatalog.XL50_ID.equals(id) || GunPackCatalog.ELCAN_ID.equals(id) || GunPackCatalog.LPVO_ID.equals(id)
                || GunPackCatalog.REAP_IR_ID.equals(id))
                && display.has("scope") && display.get("scope").getAsBoolean()
                && (mixed || xm157 || !display.has("sight") || !display.get("sight").getAsBoolean());
        boolean expandedClosedOcular = closedScope && !fmp13;
        // XM157 uses Forge's combined renderer, but has no separate reflex ocular.
        String scopeOcular = mixed ? "ocular_scope_2" : xm157 ? "ocular_scope" : "ocular";
        boolean expandedSight = GunPackCatalog.SIGHT_T1_ID.equals(id) || GunPackCatalog.isPistolSight(id)
                && !GunPackCatalog.SIGHT_INFITAC_FMP13_ID.equals(id);
        boolean reflexSight = !ammo && (GunPackCatalog.usesStandardSightReticle(id) || expandedSight)
                && display.has("sight") && display.get("sight").getAsBoolean()
                && (!display.has("scope") || !display.get("scope").getAsBoolean());
        var hidden = Set.of("division", "division_2", "division_3", "division_4");
        var geometryBones = geometry.getAsJsonArray("bones");
        var bones = GunPackModel.heldBones(geometryBones, reflexSight || mixed
                ? Set.of("division_2", "division_3", "division_4") : hidden);
        var parts = new ArrayList<GunPackModel.Part>();
        var scopeBody = new ArrayList<GunPackModel.Part>();
        GunPackModel.Part ocular = null;
        GunPackModel.Part reflexOcular = null;
        var division = new ArrayList<GunPackModel.Part>();
        var emissive = new ArrayList<GunPackModel.Part>();
        int divisionRoot = reflexSight || mixed ? GunPackModel.findBone(bones, "division") : -1;
        int scopeBodyRoot = closedScope && c79 ? GunPackModel.findBone(bones, "scope_body") : -1;
        for (int i = 0; i < bones.size(); i++) {
            var bone = bones.get(i);
            if (bone.quads().isEmpty()) {
                continue;
            }
            var part = new GunPackModel.Part(bone.quads(), GunPackModel.bindTransform(bones, i));
            int parent = i;
            while (divisionRoot >= 0 && parent >= 0 && parent != divisionRoot) {
                parent = bones.get(parent).parent();
            }
            if (divisionRoot >= 0 && parent == divisionRoot) {
                division.add(part);
            } else {
                parts.add(part);
                if ((reflexSight || expandedClosedOcular) && bone.name().equals(scopeOcular)) {
                    ocular = part;
                }
                if (mixed && bone.name().equals("ocular_sight")) {
                    reflexOcular = part;
                }
                if (closedScope && (fmp13
                        ? bone.name().equals("ocular_illuminated") || bone.name().equals("division_illuminated")
                        : objectiveGlow && bone.name().equals("lens_illuminated")
                            || ta31 && bone.name().equals("red_illuminated"))) {
                    emissive.add(part);
                }
                for (int ancestor = i; scopeBodyRoot >= 0 && ancestor >= 0; ancestor = bones.get(ancestor).parent()) {
                    if (ancestor == scopeBodyRoot) {
                        scopeBody.add(part);
                        break;
                    }
                }
            }
        }
        if (parts.isEmpty()) {
            throw new IOException("Missing held item mesh");
        }
        // Vanilla centers the Forge baked model by -0.5 before its custom draw.
        // In pack coordinates the combined first-person basis reflects X and uses 16 pixels per block.
        var first = new Matrix4f().translation(.5f, .5f, .5f).scale(-MODEL_UNIT, MODEL_UNIT, MODEL_UNIT);
        var transform = display.getAsJsonObject("transform");
        var scales = transform == null ? null : transform.getAsJsonObject("scale");
        var third = ammo ? ammoPose(scales, bones, "thirdperson", "thirdperson_hand", 1) : first;
        var ground = ammo ? ammoPose(scales, bones, "ground", "ground", .75f) : first;
        var fixed = ammo ? ammoPose(scales, bones, "fixed", "fixed", 1.5f)
                : new Matrix4f(first).rotateY((float) (-Math.PI / 2));
        var extents = extents(parts);
        Path texture = GunPackModel.resource(root, "assets", display.get("texture").getAsString(), "textures/", ".png");
        NativeImage image = PackDisplayAssets.readImage(texture, width, height, 1024);
        boolean complete = false;
        try {
            HeldSight sight = null;
            var sightOcular = mixed ? reflexOcular : ocular;
            if (sightOcular != null && !division.isEmpty()) {
                var body = new ArrayList<>(parts);
                body.remove(sightOcular);
                if (!body.isEmpty()) {
                    var mask = expandedSight || mixed
                            ? inflatedOcular(geometryBones, sightOcular, mixed ? "ocular_sight" : "ocular")
                            : sightOcular;
                    sight = new HeldSight(List.copyOf(body),
                            SightApertureClip.texturedFront(mask, division, width, height, image));
                }
            }
            String rangeSuffix = closedScope && xm157 ? " M"
                    : !ammo && GunPackCatalog.SIGHT_UH1_ID.equals(id) ? " m" : null;
            var rangeText = rangeSuffix == null ? null : Uh1Display.readUnattachedRange(display, bones, rangeSuffix);
            var range = rangeText == null ? null : new HeldRange(rangeText, "---" + rangeSuffix);
            HeldScope scope = null;
            if (!emissive.isEmpty() || expandedClosedOcular && ocular != null) {
                // The scope division stays hidden at zero aim; separate illuminated parts still draw.
                var body = new ArrayList<>(parts);
                body.removeAll(emissive);
                var bodyWithoutEmissive = emissive.isEmpty() ? List.<GunPackModel.Part>of() : List.copyOf(body);
                if (mixed) {
                    body.remove(reflexOcular);
                }
                SightApertureClip bodyClip = null;
                if (expandedClosedOcular && ocular != null) {
                    var expanded = inflatedOcular(geometryBones, ocular, scopeOcular);
                    body.set(body.indexOf(ocular), expanded);
                    if (!scopeBody.isEmpty()) {
                        var inFront = splitScopeBody(body, scopeBody, expanded);
                        if (!inFront.isEmpty()) {
                            bodyClip = SightApertureClip.offsetTexturedFront(expanded, inFront, width, height, image, false);
                        }
                    }
                }
                var text = mk5 && mixed ? display.getAsJsonObject("text_show") : null;
                var caption = text != null && text.has("custom_text_ammo")
                        && GunPackModel.findBone(bones, "custom_text_ammo") >= 0
                        ? Uh1Display.Text.read(text, bones, "custom_text_ammo", "AMMO", "center") : null;
                scope = new HeldScope(List.copyOf(body), bodyWithoutEmissive, List.copyOf(emissive),
                        expandedClosedOcular, bodyClip, caption);
            }
            var mesh = new Mesh(ammo, width, height, List.copyOf(parts), first, third, ground, fixed,
                    () -> extents, sight, scope, range);
            complete = true;
            return new MeshImage(mesh, image);
        } finally {
            if (!complete) {
                image.close();
            }
        }
    }

    private static List<GunPackModel.Part> splitScopeBody(List<GunPackModel.Part> body,
                                                          List<GunPackModel.Part> scopeBody, GunPackModel.Part ocular) {
        float plane = ocular.transform().transformPosition(new Vector3f(ocular.quads().getFirst().a())).z;
        var inFront = new ArrayList<GunPackModel.Part>();
        var point = new Vector3f();
        for (var part : scopeBody) {
            var front = new ArrayList<GunPackModel.Quad>();
            var back = new ArrayList<GunPackModel.Quad>();
            for (var quad : part.quads()) {
                float depth = Math.max(Math.max(part.transform().transformPosition(quad.a(), point).z,
                                part.transform().transformPosition(quad.b(), point).z),
                        Math.max(part.transform().transformPosition(quad.c(), point).z,
                                part.transform().transformPosition(quad.d(), point).z));
                (depth > plane ? front : back).add(quad);
            }
            if (!front.isEmpty()) {
                body.set(body.indexOf(part), new GunPackModel.Part(List.copyOf(back), part.transform()));
                inFront.add(new GunPackModel.Part(List.copyOf(front), part.transform()));
            }
        }
        return inFront;
    }

    private static GunPackModel.Part inflatedOcular(JsonArray geometry, GunPackModel.Part ocular, String name) {
        for (var node : geometry) {
            var bone = node.getAsJsonObject();
            if (name.equals(bone.get("name").getAsString())) {
                var stencil = new JsonArray();
                var copy = bone.deepCopy();
                copy.remove("parent");
                stencil.add(copy);
                OpticPackModel.inflateOcular(stencil, name);
                var quads = GunPackModel.heldBones(stencil, Set.of()).getFirst().quads();
                return new GunPackModel.Part(quads, ocular.transform());
            }
        }
        return ocular;
    }

    private static Matrix4f ammoPose(JsonObject scales, List<GunPackModel.Bone> bones,
                                    String scaleName, String locator, float defaultScale) {
        var scale = scales == null ? new Vector3f(defaultScale) : scales.has(scaleName)
                ? GunPackModel.vector(scales.get(scaleName)) : new Vector3f(1);
        var pose = new Matrix4f().scaling(-1, -1, 1);
        // Forge walks from the display locator back to the model root and scales about the model's origin.
        for (int i = GunPackModel.findBone(bones, locator); i >= 0; i = bones.get(i).parent()) {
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
        return new Matrix4f().translation(.5f, .5f, .5f)
                .mul(pose.scale(scale.x * MODEL_UNIT, -scale.y * MODEL_UNIT, scale.z * MODEL_UNIT));
    }

    private static Vector3fc[] extents(List<GunPackModel.Part> parts) {
        var min = new Vector3f(Float.POSITIVE_INFINITY);
        var max = new Vector3f(Float.NEGATIVE_INFINITY);
        var point = new Vector3f();
        for (var part : parts) {
            for (var quad : part.quads()) {
                part.transform().transformPosition(quad.a(), point);
                min.min(point);
                max.max(point);
                part.transform().transformPosition(quad.b(), point);
                min.min(point);
                max.max(point);
                part.transform().transformPosition(quad.c(), point);
                min.min(point);
                max.max(point);
                part.transform().transformPosition(quad.d(), point);
                min.min(point);
                max.max(point);
            }
        }
        return new Vector3fc[] {
                new Vector3f(min.x, min.y, min.z), new Vector3f(min.x, min.y, max.z),
                new Vector3f(min.x, max.y, min.z), new Vector3f(min.x, max.y, max.z),
                new Vector3f(max.x, min.y, min.z), new Vector3f(max.x, min.y, max.z),
                new Vector3f(max.x, max.y, min.z), new Vector3f(max.x, max.y, max.z)
        };
    }

    record Mesh(boolean ammo, int width, int height, List<GunPackModel.Part> parts, Matrix4fc first, Matrix4fc third,
                Matrix4fc ground, Matrix4fc fixed, Supplier<Vector3fc[]> extents, HeldSight sight,
                HeldScope scope, HeldRange unattachedRange) {
    }

    record MeshImage(Mesh mesh, NativeImage image) {
    }

    private record HeldSight(List<GunPackModel.Part> body, SightApertureClip clip) {
    }

    private record HeldRange(Uh1Display.Text text, String label) {
    }

    private record HeldScope(List<GunPackModel.Part> body, List<GunPackModel.Part> bodyWithoutEmissive,
                             List<GunPackModel.Part> emissive, boolean cullBackFaces, SightApertureClip bodyClip,
                             Uh1Display.Text caption) {
    }
}
