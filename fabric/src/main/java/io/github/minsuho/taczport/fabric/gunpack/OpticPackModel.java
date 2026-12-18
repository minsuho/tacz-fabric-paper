package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.GunType;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.IOException;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

record OpticPackModel(Path texture, int width, int height, float zoom, float modelFov, int mount,
                      GunPackModel.Locator sightView, List<GunPackModel.Part> body,
                      List<GunPackModel.Part> aimBody, List<GunPackModel.Part> reticle, Aperture aperture,
                      GunPackModel.Part depthWindow, boolean hideScopeMount, float idleHeight, float windowDepthScale,
                      float reticleDepthScale, boolean renewAdsHeight, boolean psoAdsHorizontal,
                      String handAimHost, float handAimAddend,
                      Uh1Display uh1, SightApertureClip sightClip, ZoomView alternateView) {
    static final String AUG_DEFAULT_SCOPE = "tacz:scope_aug_default";
    static final String P90_DEFAULT_SIGHT = "tacz:sight_p90";
    static final String SVD_DEFAULT_SCOPE = "tacz:scope_pso_1";
    private static final float RETICLE_WINDOW_FRACTION = .82f;
    private static final float RENEW_ADS_HEIGHT_END = .85f;

    static OpticPackModel read(Path root, GunPackModel gun, String id) throws IOException {
        return read(root, gun, id, false, 1024).model;
    }

    static boolean usesOcularAtlas(String id) {
        return GunPackCatalog.usesStandardSightReticle(id) || clipsIlluminatedScope(id) || clipsHeritageScope(id)
                || GunPackCatalog.ACOG_TA31_ID.equals(id) || GunPackCatalog.C79_ID.equals(id)
                || GunPackCatalog.QMK152_ID.equals(id) || GunPackCatalog.MK4ERT_ID.equals(id);
    }

    private static boolean clipsIlluminatedScope(String id) {
        return GunPackCatalog.SIGHT_APM4S_ID.equals(id) || GunPackCatalog.SIGHT_UH1_ID.equals(id);
    }

    private static boolean clipsHeritageScope(String id) {
        return GunPackCatalog.RETRO_2X_ID.equals(id) || SVD_DEFAULT_SCOPE.equals(id)
                || GunPackCatalog.M1866_SCOPE_ID.equals(id) || GunPackCatalog.SPRINGFIELD_SCOPE_ID.equals(id);
    }

    static DecodedOptic readWithImage(Path root, GunPackModel gun, String id) throws IOException {
        return read(root, gun, id, true, 1024);
    }

    static DecodedOptic readLegacyExp3(Path root, GunPackModel gun) throws IOException {
        return read(root.toRealPath(), gun, GunType.M4A1_OPTIC_ID, true, 4096, LinkOption.NOFOLLOW_LINKS);
    }

    private static DecodedOptic read(Path root, GunPackModel gun, String id, boolean keepImage, int textureLimit,
                                    OpenOption... textureOptions)
            throws IOException {
        JsonObject index = GunPackModel.json(GunPackModel.resource(root, "data", id,
                "index/attachments/", ".json"));
        JsonObject display = GunPackModel.json(GunPackModel.resource(root, "assets", index.get("display").getAsString(),
                "display/attachments/", ".json"));
        boolean contender = GunPackCatalog.CONTENDER_ID.equals(id);
        boolean mauser = GunPackCatalog.KAR98_SCOPE_ID.equals(id);
        boolean aug = AUG_DEFAULT_SCOPE.equals(id);
        boolean apm4s = GunPackCatalog.SIGHT_APM4S_ID.equals(id);
        boolean uh1 = GunPackCatalog.SIGHT_UH1_ID.equals(id);
        boolean ta31 = GunPackCatalog.ACOG_TA31_ID.equals(id);
        boolean c79 = GunPackCatalog.C79_ID.equals(id);
        boolean qmk152 = GunPackCatalog.QMK152_ID.equals(id);
        boolean scout = GunPackCatalog.SCOUT_ID.equals(id);
        boolean mk4ert = GunPackCatalog.MK4ERT_ID.equals(id);
        boolean retro = GunPackCatalog.RETRO_2X_ID.equals(id);
        boolean pso = SVD_DEFAULT_SCOPE.equals(id);
        boolean vintage = GunPackCatalog.M1866_SCOPE_ID.equals(id) || GunPackCatalog.SPRINGFIELD_SCOPE_ID.equals(id);
        boolean fmp13 = GunPackCatalog.SIGHT_INFITAC_FMP13_ID.equals(id);
        String ocularBone = fmp13 ? "ocular_illuminated" : "ocular";
        boolean standardSight = GunPackCatalog.usesStandardSightReticle(id);
        boolean clipSight = standardSight || GunPackCatalog.isPistolSight(id) || GunPackCatalog.SIGHT_T1_ID.equals(id);
        boolean hasDepthWindow = contender || vintage || aug || apm4s || uh1 || ta31 || c79 || qmk152 || mk4ert
                || retro || pso || fmp13 || scout;
        boolean magnified = mauser || hasDepthWindow;
        if (!"scope".equals(index.get("type").getAsString()) || display.get("scope").getAsBoolean() != magnified
                || (!magnified && !display.get("sight").getAsBoolean()) || ((fmp13 || scout) && display.get("sight").getAsBoolean())) {
            throw new IllegalArgumentException("Unexpected optic display type for " + id);
        }
        if ((aug || pso || P90_DEFAULT_SIGHT.equals(id)) && !index.get("builtin_attachment").getAsBoolean()) {
            throw new IllegalArgumentException("Unexpected built-in optic " + id);
        }
        boolean hideScopeMount = aug || retro || pso;
        if (hideScopeMount && display.get("show_mount").getAsBoolean()) {
            throw new IllegalArgumentException("Unexpected visible scope mount for " + id);
        }
        JsonObject geo = GunPackModel.json(GunPackModel.resource(root, "assets", display.get("model").getAsString(),
                "geo_models/", ".json")).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        JsonObject dimensions = geo.getAsJsonObject("description");
        int width = dimensions.get("texture_width").getAsInt();
        int height = dimensions.get("texture_height").getAsInt();
        var zooms = display.getAsJsonArray("zoom");
        var alternateView = scout ? readScoutAlternate(display) : null;
        float zoom = GunPackModel.number(zooms.get(0));
        float fov = GunPackModel.number(contender || qmk152 || mk4ert || pso || scout
                ? display.getAsJsonArray("views_fov").get(0) : display.get("fov"));
        if (width < 1 || width > 4096 || height < 1 || height > 4096 || zoom <= 0 || fov <= 0 || fov >= 180) {
            throw new IllegalArgumentException("Invalid optic display settings");
        }

        float idleHeight = (apm4s || ta31 || c79 || qmk152 || mk4ert || retro || pso || scout) && display.has("idle_scope_height_adjust")
                ? GunPackModel.number(display.get("idle_scope_height_adjust")) : 0f;
        int mount = GunPackModel.boneIndex(gun.bones(), "scope_pos");
        var geometry = geo.getAsJsonArray("bones");
        if (clipSight || contender) {
            inflateOcular(geometry, ocularBone);
        }
        List<GunPackModel.Bone> bones = GunPackModel.bones(geometry,
                hasDepthWindow || clipSight ? Set.of() : Set.of("ocular"));
        // QMK152, PSO-1 and Scout request view 2. Forge falls back to their sole scope_view locator.
        int view = GunPackModel.boneIndex(bones, "scope_view");
        Matrix4f sight = GunPackModel.bindTransform(gun.bones(), mount).translate(gun.bones().get(mount).pivot())
                .mul(GunPackModel.bindTransform(bones, view)).translate(bones.get(view).pivot());
        var locator = new GunPackModel.Locator(sight.getTranslation(new Vector3f()),
                sight.getNormalizedRotation(new Quaternionf()));
        int reticleRoot = GunPackModel.boneIndex(bones, "division");
        int ring = magnified ? GunPackModel.boneIndex(bones, "ocular_ring") : -1;
        int ocular = hasDepthWindow || clipSight ? GunPackModel.boneIndex(bones, ocularBone) : -1;
        GunPackModel.Part depthWindow = hasDepthWindow ? new GunPackModel.Part(bones.get(ocular).quads(),
                GunPackModel.bindTransform(bones, ocular)) : null;
        if (depthWindow != null && depthWindow.quads().isEmpty()) {
            throw new IllegalArgumentException("Missing scope window for " + id);
        }
        if ((apm4s || ta31) && bones.get(GunPackModel.boneIndex(bones, "lens")).quads().isEmpty()) {
            throw new IllegalArgumentException("Missing objective lens for " + id);
        }
        Vector3f eye = aug || ta31 ? GunPackModel.bindTransform(bones, view)
                .transformPosition(new Vector3f(bones.get(view).pivot())) : null;
        int centerMark = contender ? GunPackModel.boneIndex(bones, "bone4")
                : apm4s ? GunPackModel.boneIndex(bones, "sight_illuminated")
                : c79 ? GunPackModel.boneIndex(bones, "group_illuminated")
                : qmk152 ? GunPackModel.boneIndex(bones, "le_illuminated")
                : pso ? GunPackModel.boneIndex(bones, "division0")
                : fmp13 ? GunPackModel.boneIndex(bones, "dot_illuminated")
                : uh1 || ta31 || mk4ert ? GunPackModel.boneIndex(bones, "division_illuminated") : -1;
        int indicators = uh1 ? GunPackModel.boneIndex(bones, "hud_illuminated") : -1;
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
            if (i == ocular) {
                if (aug) {
                    body.add(part);
                }
                continue;
            }
            if (parent != reticleRoot) {
                body.add(part);
                if (i == ring || (fmp13 && bone.parent() == ring)) {
                    aimBody.add(part);
                }
            } else if (centerMark < 0 || i == centerMark || i == indicators) {
                // These scopes use the other division pieces only under the original stencil.
                if (scout && i == reticleRoot) {
                    // The large plates are the surround used by the Forge lens pass, rather than sight markings.
                    part = new GunPackModel.Part(part.quads().stream().filter(OpticPackModel::scoutSightLine)
                            .toList(), part.transform());
                } else if (vintage && i == reticleRoot) {
                    // Keep the two etched lines at their authored length. Their surround belongs to the lens pass.
                    part = new GunPackModel.Part(part.quads().stream().filter(OpticPackModel::isVintageReticleLine)
                            .toList(), part.transform());
                } else if (aug && i == reticleRoot) {
                    part = clippedDivision(part, depthWindow, eye);
                } else if (ta31) {
                    part = ta31Division(part, depthWindow, eye);
                } else if (retro && i == reticleRoot) {
                    // The fixed Retro atlas places the window and surround outside the sight-mark tiles.
                    part = new GunPackModel.Part(part.quads().stream()
                            .filter(quad -> Math.min(quad.u(), quad.u2()) < 8f).toList(), part.transform());
                } else if (mauser && i == reticleRoot) {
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
                if (!part.quads().isEmpty()) {
                    reticle.add(part);
                }
            }
        }
        if (body.isEmpty() || reticle.isEmpty() || (magnified && aimBody.isEmpty())) {
            throw new IllegalArgumentException("Missing optic body or reticle");
        }
        Path texture = GunPackModel.resource(root, "assets", display.get("texture").getAsString(), "textures/", ".png");
        var exterior = List.copyOf(body);
        NativeImage image = keepImage || usesOcularAtlas(id)
                ? PackDisplayAssets.readImage(texture, width, height, textureLimit, textureOptions) : null;
        try {
            SightApertureClip sightClip;
            if (clipSight) {
                var mask = new GunPackModel.Part(bones.get(ocular).quads(), GunPackModel.bindTransform(bones, ocular));
                sightClip = standardSight ? SightApertureClip.texturedFront(mask, reticle, width, height, image)
                        : new SightApertureClip(mask, reticle, width, height);
            } else {
                sightClip = contender ? SightApertureClip.onOcular(depthWindow, reticle, width, height)
                        : scout ? new SightApertureClip(scoutClipPlane(depthWindow), reticle, width, height)
                        : usesOcularAtlas(id) ? magnifiedClip(geometry, reticle, width, height, image,
                                ta31 || qmk152, apm4s || clipsHeritageScope(id), uh1, clipsHeritageScope(id)) : null;
            }
            String handAimHost = switch (id) {
                case GunPackCatalog.RETRO_2X_ID -> GunType.M16A1_ID;
                case GunPackCatalog.M1866_SCOPE_ID -> GunType.M1866_ID;
                case GunPackCatalog.SPRINGFIELD_SCOPE_ID -> GunType.SPRINGFIELD1873_ID;
                default -> null;
            };
            var model = new OpticPackModel(texture, width, height, zoom, fov, mount, locator, exterior,
                    magnified ? List.copyOf(aimBody) : exterior, List.copyOf(reticle), aperture, depthWindow,
                    hideScopeMount, idleHeight, aug ? 1.04f : 1f,
                    aug || ta31 || c79 || mk4ert || pso || vintage || scout ? .025f : apm4s || uh1 || qmk152 || retro || fmp13 ? .125f : 1f,
                    vintage, pso, handAimHost,
                    handAimHost == null ? 0f : readHandAimAddend(root, index),
                    uh1 ? Uh1Display.read(display, bones) : null, sightClip, alternateView);
            var decoded = new DecodedOptic(model, keepImage ? image : null);
            if (keepImage) {
                image = null; // The pending texture upload now owns the decoded pixels.
            }
            return decoded;
        } finally {
            if (image != null) {
                image.close();
            }
        }
    }

    private static float readHandAimAddend(Path root, JsonObject index) {
        // The three installed scopes use the fixed pack's legacy additive ADS field.
        try {
            var data = GunPackModel.json(GunPackModel.resource(root, "data", index.get("data").getAsString(),
                    "data/attachments/", ".json"));
            if (!data.has("ads_addend") || (data.has("ads") && !data.get("ads").isJsonNull())) {
                return 0f;
            }
            return GunPackModel.number(data.get("ads_addend"));
        } catch (IOException | RuntimeException error) {
            // Invalid optional timing data must not discard a valid visual model.
            return 0f;
        }
    }

    record DecodedOptic(OpticPackModel model, NativeImage image) {
    }

    float zoom(boolean alternate) {
        return alternate && alternateView != null ? alternateView.zoom : zoom;
    }

    float modelFov(boolean alternate) {
        return alternate && alternateView != null ? alternateView.modelFov : modelFov;
    }

    private static ZoomView readScoutAlternate(JsonObject display) {
        var zooms = display.getAsJsonArray("zoom");
        var fovs = display.getAsJsonArray("views_fov");
        var views = display.getAsJsonArray("views");
        if (zooms.size() != 2 || fovs.size() != 2 || views.size() != 2
                || views.get(0).getAsInt() != 2 || views.get(1).getAsInt() != 2) {
            throw new IllegalArgumentException("Invalid Scout view selection");
        }
        float zoom = GunPackModel.number(zooms.get(1));
        float fov = GunPackModel.number(fovs.get(1));
        if (zoom <= 0 || fov <= 0 || fov >= 180) {
            throw new IllegalArgumentException("Invalid Scout alternate view");
        }
        return new ZoomView(zoom, fov);
    }

    private static boolean scoutSightLine(GunPackModel.Quad quad) {
        return quad.a().distance(quad.b()) <= 2f || quad.a().distance(quad.d()) <= 2f;
    }

    private static SightApertureClip magnifiedClip(JsonArray geometry, List<GunPackModel.Part> reticle,
                                                    int width, int height, NativeImage atlas, boolean keepMarkAheadOfWindow,
                                                    boolean offsetTexturedFront, boolean texturedFront, boolean projectOntoOcular) {
        // Prepare the expanded stencil while keeping the submitted depth mask as authored.
        inflateOcular(geometry, "ocular");
        var bones = GunPackModel.bones(geometry, Set.of());
        int ocular = GunPackModel.boneIndex(bones, "ocular");
        var mask = new GunPackModel.Part(bones.get(ocular).quads(), GunPackModel.bindTransform(bones, ocular));
        if (offsetTexturedFront) {
            return SightApertureClip.offsetTexturedFront(mask, reticle, width, height, atlas, projectOntoOcular);
        }
        return texturedFront ? SightApertureClip.texturedFront(mask, reticle, width, height, atlas)
                : SightApertureClip.magnified(mask, reticle, width, height, atlas, keepMarkAheadOfWindow);
    }

    private static void inflateOcular(JsonArray geometry, String ocularBone) {
        // The fixed Forge renderer's default ocular expansion, in model units.
        for (var node : geometry) {
            var bone = node.getAsJsonObject();
            if (ocularBone.equals(bone.get("name").getAsString()) && bone.has("cubes")) {
                for (var element : bone.getAsJsonArray("cubes")) {
                    var cube = element.getAsJsonObject();
                    float inflate = cube.has("inflate") ? GunPackModel.number(cube.get("inflate")) : 0f;
                    cube.addProperty("inflate", inflate + .0005f);
                }
            }
        }
    }

    private static GunPackModel.Part scoutClipPlane(GunPackModel.Part window) {
        // Preserve the outline of the inflated ocular face; only the sight-line clip needs one plane.
        float depth = window.quads().getFirst().a().z;
        var faces = window.quads().stream().map(quad -> new GunPackModel.Quad(
                new Vector3f(quad.a()).setComponent(2, depth), new Vector3f(quad.b()).setComponent(2, depth),
                new Vector3f(quad.c()).setComponent(2, depth), new Vector3f(quad.d()).setComponent(2, depth),
                quad.normal(), quad.u(), quad.v(), quad.u2(), quad.v2())).toList();
        return new GunPackModel.Part(faces, window.transform());
    }

    record ZoomView(float zoom, float modelFov) {}

    Matrix4f firstPersonTransform(GunPackModel.Locator idle, float aim) {
        if (renewAdsHeight) {
            // The fixed pack's renew ADS path finishes the vertical translation at 0.85.
            float t = Math.min(1f, aim / RENEW_ADS_HEIGHT_END);
            float heightProgress = t * t * (3f - 2f * t);
            return idle.firstPersonTransform(sightView, aim, false, aim, heightProgress);
        }
        // PSO-1's single view uses the renew path's ease-out cubic horizontal positioning.
        float remaining = 1f - aim;
        float horizontalProgress = psoAdsHorizontal ? 1f - remaining * remaining * remaining : aim;
        var transform = idle.firstPersonTransform(sightView, aim, false, horizontalProgress, aim);
        return transform.m31(transform.m31() + idleHeight * (1f - aim));
    }

    private static GunPackModel.Part ta31Division(GunPackModel.Part division, GunPackModel.Part ocular, Vector3f eye) {
        // Trim the authored horizontal bars to the projected ocular width, preserving their UV scale.
        var lines = new ArrayList<GunPackModel.Quad>();
        var toDivision = new Matrix4f(division.transform()).invert();
        var ocularToDivision = new Matrix4f(toDivision).mul(ocular.transform());
        var origin = toDivision.transformPosition(new Vector3f(eye));
        for (var quad : division.quads()) {
            float min = Float.POSITIVE_INFINITY;
            float max = Float.NEGATIVE_INFINITY;
            for (var window : ocular.quads()) {
                for (var corner : List.of(window.a(), window.b(), window.c(), window.d())) {
                    var edge = ocularToDivision.transformPosition(new Vector3f(corner));
                    float depth = edge.z - origin.z;
                    if (Math.abs(depth) < .001f) {
                        throw new IllegalArgumentException("TA31 scope window intersects its view locator");
                    }
                    float x = origin.x + (edge.x - origin.x) * (quad.a().z - origin.z) / depth;
                    min = Math.min(min, x);
                    max = Math.max(max, x);
                }
            }
            // The TA31 division uses flat, axis-aligned south faces. Their A/B vertices share U.
            float span = quad.d().x - quad.a().x;
            if (Math.abs(span) < .001f || quad.a().x != quad.b().x || quad.c().x != quad.d().x) {
                throw new IllegalArgumentException("Unsupported TA31 reticle face");
            }
            float start = Math.clamp(((span > 0 ? min : max) - quad.a().x) / span, 0f, 1f);
            float end = Math.clamp(((span > 0 ? max : min) - quad.a().x) / span, 0f, 1f);
            if (start < end) {
                float uvSpan = quad.u2() - quad.u();
                lines.add(new GunPackModel.Quad(new Vector3f(quad.a()).lerp(quad.d(), start),
                        new Vector3f(quad.b()).lerp(quad.c(), start), new Vector3f(quad.b()).lerp(quad.c(), end),
                        new Vector3f(quad.a()).lerp(quad.d(), end), quad.normal(), quad.u() + uvSpan * start,
                        quad.v(), quad.u() + uvSpan * end, quad.v2()));
            }
        }
        return new GunPackModel.Part(List.copyOf(lines), division.transform());
    }

    private static boolean isVintageReticleLine(GunPackModel.Quad quad) {
        float width = Math.max(Math.abs(quad.c().x - quad.a().x), Math.abs(quad.d().x - quad.b().x));
        float height = Math.max(Math.abs(quad.c().y - quad.a().y), Math.abs(quad.d().y - quad.b().y));
        return Math.min(width, height) <= .2f;
    }

    private static GunPackModel.Part clippedDivision(GunPackModel.Part division, GunPackModel.Part ocular, Vector3f eye) {
        // Forge stencils the division plane to the ocular. Keep the authored sight lines and
        // trim their long arms to the clear window projected onto that plane.
        var lines = new ArrayList<GunPackModel.Quad>();
        for (var quad : division.quads()) {
            float width = Math.max(Math.abs(quad.c().x - quad.a().x), Math.abs(quad.d().x - quad.b().x));
            float height = Math.max(Math.abs(quad.c().y - quad.a().y), Math.abs(quad.d().y - quad.b().y));
            if (Math.min(width, height) > .2f) {
                continue; // The division also contains peripheral plates drawn only under the original stencil.
            }
            boolean horizontal = width > height;
            Vector3f a = clipSightLine(quad.a(), horizontal, division.transform(), ocular, eye);
            Vector3f b = clipSightLine(quad.b(), horizontal, division.transform(), ocular, eye);
            Vector3f c = clipSightLine(quad.c(), horizontal, division.transform(), ocular, eye);
            Vector3f d = clipSightLine(quad.d(), horizontal, division.transform(), ocular, eye);
            lines.add(new GunPackModel.Quad(a, b, c, d, quad.normal(), quad.u(), quad.v(), quad.u2(), quad.v2()));
        }
        return new GunPackModel.Part(List.copyOf(lines), division.transform());
    }

    private static Vector3f clipSightLine(Vector3f vertex, boolean horizontal, Matrix4f division,
                                       GunPackModel.Part ocular, Vector3f eye) {
        Vector3f point = division.transformPosition(new Vector3f(vertex));
        float min = Float.POSITIVE_INFINITY;
        float max = Float.NEGATIVE_INFINITY;
        for (var quad : ocular.quads()) {
            for (var corner : List.of(quad.a(), quad.b(), quad.c(), quad.d())) {
                Vector3f edge = ocular.transform().transformPosition(new Vector3f(corner));
                if (Math.abs(edge.z - eye.z) < .001f) {
                    throw new IllegalArgumentException("Scope window intersects its view locator");
                }
                float scale = (point.z - eye.z) / (edge.z - eye.z);
                float axis = horizontal ? eye.x : eye.y;
                float offset = horizontal ? edge.x - eye.x : edge.y - eye.y;
                float projected = axis + offset * scale * RETICLE_WINDOW_FRACTION;
                min = Math.min(min, projected);
                max = Math.max(max, projected);
            }
        }
        if (horizontal) {
            point.x = Math.clamp(point.x, min, max);
        } else {
            point.y = Math.clamp(point.y, min, max);
        }
        return new Matrix4f(division).invert().transformPosition(point);
    }

    record Aperture(Vector3f center, Vector3f x, Vector3f y, GunPackModel.Part surround) {}
}
