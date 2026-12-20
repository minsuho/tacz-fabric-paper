package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import io.github.minsuho.taczport.gun.GunPackCatalog;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.Kar98Action;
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
                      float reticleDepthScale, boolean renewAdsHeight, boolean psoAdsHorizontal, boolean p90BuiltIn, boolean augBuiltIn,
                      String handAimHost, float handAimAddend,
                      Uh1Display uh1, SightApertureClip sightClip, List<ZoomView> alternateViews,
                      List<OpticPackModel> alternateModels, Mk5Readout mk5Readout) {
    static final String AUG_DEFAULT_SCOPE = "tacz:scope_aug_default";
    static final String P90_DEFAULT_SIGHT = "tacz:sight_p90";
    static final String SVD_DEFAULT_SCOPE = "tacz:scope_pso_1";
    private static final float RENEW_ADS_HEIGHT_END = .85f;

    static OpticPackModel read(Path root, GunPackModel gun, String id) throws IOException {
        return read(root, gun, id, false, 1024).model;
    }

    static boolean usesOcularAtlas(String id) {
        return isTexturedReflex(id) || clipsIlluminatedScope(id) || clipsHeritageScope(id)
                || AUG_DEFAULT_SCOPE.equals(id) || GunPackCatalog.KAR98_SCOPE_ID.equals(id)
                || GunPackCatalog.ACOG_TA31_ID.equals(id) || GunPackCatalog.C79_ID.equals(id)
                || GunPackCatalog.QMK152_ID.equals(id) || GunPackCatalog.MK4ERT_ID.equals(id)
                || GunPackCatalog.MK5HD_ID.equals(id) || GunPackCatalog.XL50_ID.equals(id)
                || GunPackCatalog.ELCAN_ID.equals(id) || GunPackCatalog.HAMR_ID.equals(id) || GunPackCatalog.LPVO_ID.equals(id)
                || GunPackCatalog.VUDU_ID.equals(id) || GunPackCatalog.AMG_10_ID.equals(id)
                || GunPackCatalog.XM157_ID.equals(id) || GunPackCatalog.REAP_IR_ID.equals(id);
    }

    private static boolean isTexturedReflex(String id) {
        return GunPackCatalog.usesStandardSightReticle(id) || P90_DEFAULT_SIGHT.equals(id);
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
        if (GunPackCatalog.MK5HD_ID.equals(id) || GunPackCatalog.HAMR_ID.equals(id)
                || GunPackCatalog.VUDU_ID.equals(id) || GunPackCatalog.AMG_10_ID.equals(id)) {
            return readScopeAndSight(root, gun, index, display, id,
                    keepImage, textureLimit, textureOptions);
        }
        boolean contender = GunPackCatalog.CONTENDER_ID.equals(id);
        boolean mauser = GunPackCatalog.KAR98_SCOPE_ID.equals(id);
        boolean aug = AUG_DEFAULT_SCOPE.equals(id);
        boolean apm4s = GunPackCatalog.SIGHT_APM4S_ID.equals(id);
        boolean uh1 = GunPackCatalog.SIGHT_UH1_ID.equals(id);
        boolean ta31 = GunPackCatalog.ACOG_TA31_ID.equals(id);
        boolean elcan = GunPackCatalog.ELCAN_ID.equals(id);
        boolean lpvo = GunPackCatalog.LPVO_ID.equals(id);
        boolean xm157 = GunPackCatalog.XM157_ID.equals(id);
        boolean reapIr = GunPackCatalog.REAP_IR_ID.equals(id);
        boolean c79 = GunPackCatalog.C79_ID.equals(id);
        boolean qmk152 = GunPackCatalog.QMK152_ID.equals(id);
        boolean scout = GunPackCatalog.SCOUT_ID.equals(id);
        boolean mk4ert = GunPackCatalog.MK4ERT_ID.equals(id);
        boolean xl50 = GunPackCatalog.XL50_ID.equals(id);
        boolean retro = GunPackCatalog.RETRO_2X_ID.equals(id);
        boolean pso = SVD_DEFAULT_SCOPE.equals(id);
        boolean vintage = GunPackCatalog.M1866_SCOPE_ID.equals(id) || GunPackCatalog.SPRINGFIELD_SCOPE_ID.equals(id);
        boolean fmp13 = GunPackCatalog.SIGHT_INFITAC_FMP13_ID.equals(id);
        String ocularBone = xm157 ? "ocular_scope" : fmp13 ? "ocular_illuminated" : "ocular";
        boolean standardSight = isTexturedReflex(id);
        boolean clipSight = standardSight || GunPackCatalog.isPistolSight(id) || GunPackCatalog.SIGHT_T1_ID.equals(id);
        boolean hasDepthWindow = contender || vintage || aug || apm4s || uh1 || ta31 || c79 || qmk152 || mk4ert
                || retro || pso || fmp13 || scout || xl50 || elcan || lpvo || xm157 || reapIr;
        boolean magnified = mauser || hasDepthWindow;
        if (!"scope".equals(index.get("type").getAsString()) || display.get("scope").getAsBoolean() != magnified
                || (!magnified && !display.get("sight").getAsBoolean())
                || ((fmp13 || scout || xl50 || elcan || lpvo || reapIr) && flag(display, "sight"))
                || (xm157 && !flag(display, "sight"))) {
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
        List<ZoomView> alternateViews = scout || elcan || lpvo || xm157
                ? readSharedLocatorAlternates(display, id, lpvo ? 3 : 2, xm157 ? 1 : 2) : List.of();
        float zoom = GunPackModel.number(zooms.get(0));
        float fov = GunPackModel.number(contender || qmk152 || mk4ert || pso || scout || elcan || lpvo || xm157
                ? display.getAsJsonArray("views_fov").get(0) : display.get("fov"));
        if (xl50 || reapIr) {
            if (zooms.size() != 2 || display.has("views") || display.has("views_fov")) {
                throw new IllegalArgumentException("Invalid shared view selection for " + id);
            }
            float secondZoom = GunPackModel.number(zooms.get(1));
            if (!Float.isFinite(secondZoom) || secondZoom <= 0f) {
                throw new IllegalArgumentException("Invalid alternate magnification for " + id);
            }
            alternateViews = List.of(new ZoomView(secondZoom, fov));
        }
        if (width < 1 || width > 4096 || height < 1 || height > 4096 || zoom <= 0 || fov <= 0 || fov >= 180) {
            throw new IllegalArgumentException("Invalid optic display settings");
        }

        float idleHeight = (apm4s || ta31 || c79 || qmk152 || mk4ert || retro || pso || scout || xl50 || elcan || lpvo || xm157 || reapIr)
                && display.has("idle_scope_height_adjust")
                ? GunPackModel.number(display.get("idle_scope_height_adjust")) : 0f;
        int mount = GunPackModel.boneIndex(gun.bones(), "scope_pos");
        var geometry = geo.getAsJsonArray("bones");
        if (clipSight || contender) {
            inflateOcular(geometry, ocularBone);
        }
        List<GunPackModel.Bone> bones = GunPackModel.bones(geometry,
                hasDepthWindow || clipSight ? Set.of() : Set.of("ocular"));
        // Forge uses the shared scope_view directly or falls back to it when view 2 is absent.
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
        Vector3f eye = ta31 ? GunPackModel.bindTransform(bones, view)
                .transformPosition(new Vector3f(bones.get(view).pivot())) : null;
        int centerMark = contender ? GunPackModel.boneIndex(bones, "bone4")
                : apm4s ? GunPackModel.boneIndex(bones, "sight_illuminated")
                : c79 ? GunPackModel.boneIndex(bones, "group_illuminated")
                : qmk152 ? GunPackModel.boneIndex(bones, "le_illuminated")
                : pso ? GunPackModel.boneIndex(bones, "division0")
                : fmp13 ? GunPackModel.boneIndex(bones, "dot_illuminated")
                : uh1 || ta31 || mk4ert || xl50 || reapIr ? GunPackModel.boneIndex(bones, "division_illuminated") : -1;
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
                if (i == ring || ((fmp13 || lpvo || reapIr) && bone.parent() == ring)) {
                    aimBody.add(part);
                }
            } else if (centerMark < 0 || i == centerMark || i == indicators) {
                // These scopes use the other division pieces only under the original stencil.
                if (scout && i == reticleRoot) {
                    // The large plates are the surround used by the Forge lens pass, rather than sight markings.
                    part = new GunPackModel.Part(part.quads().stream().filter(OpticPackModel::scoutSightLine)
                            .toList(), part.transform());
                } else if (xm157 && i == reticleRoot) {
                    // This branch contains the sixteen surround plates. Its children carry the scale and dot.
                    continue;
                } else if ((elcan || lpvo) && i == reticleRoot) {
                    // Keep the scale and fine lines. The four separate surround plates belong to the lens pass.
                    part = new GunPackModel.Part(part.quads().stream()
                            .filter(quad -> Math.min(quad.u(), quad.u2()) < 1f
                                    || Math.min(quad.v(), quad.v2()) >= 64f).toList(), part.transform());
                } else if (vintage && i == reticleRoot) {
                    // Keep the two etched lines at their authored length. Their surround belongs to the lens pass.
                    part = new GunPackModel.Part(part.quads().stream().filter(OpticPackModel::isVintageReticleLine)
                            .toList(), part.transform());
                } else if (aug && i == reticleRoot) {
                    // The remaining division faces belong to the lens surround.
                    part = new GunPackModel.Part(part.quads().stream().filter(OpticPackModel::isVintageReticleLine)
                            .toList(), part.transform());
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
                        : usesOcularAtlas(id) ? magnifiedClip(geometry, xm157 ? ocularBone : "ocular", reticle, width, height, image,
                                ta31 || qmk152, apm4s || mauser || xl50 || lpvo || xm157 || reapIr || clipsHeritageScope(id), uh1 || elcan,
                                mauser || lpvo || xm157 || reapIr || clipsHeritageScope(id), aug) : null;
            }
            String handAimHost = switch (id) {
                case GunPackCatalog.RETRO_2X_ID -> GunType.M16A1_ID;
                case GunPackCatalog.M1866_SCOPE_ID -> GunType.M1866_ID;
                case GunPackCatalog.SPRINGFIELD_SCOPE_ID -> GunType.SPRINGFIELD1873_ID;
                case GunPackCatalog.KAR98_SCOPE_ID -> Kar98Action.GUN_ID;
                default -> null;
            };
            var model = new OpticPackModel(texture, width, height, zoom, fov, mount, locator, exterior,
                    magnified ? List.copyOf(aimBody) : exterior, List.copyOf(reticle), aperture, depthWindow,
                    hideScopeMount, idleHeight, aug ? 1.04f : 1f,
                    aug || ta31 || c79 || mk4ert || pso || vintage || scout || xl50 || elcan || lpvo || xm157
                            ? .025f : apm4s || uh1 || qmk152 || retro || fmp13 || reapIr ? .125f : 1f,
                    vintage || P90_DEFAULT_SIGHT.equals(id), pso, P90_DEFAULT_SIGHT.equals(id), aug, handAimHost,
                    xl50 || xm157 ? readNestedHandAimAddend(root, index)
                            : reapIr ? readHandAimMultiplierDelta(root, index, gun.aimSeconds())
                            : handAimHost != null || elcan || lpvo ? readHandAimAddend(root, index) : 0f,
                    uh1 ? Uh1Display.read(display, bones) : xl50 ? Uh1Display.readRangeOnly(display, bones)
                            : xm157 ? Uh1Display.readXm157(display, bones) : null,
                    sightClip, alternateViews, List.of(), null);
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

    private static boolean flag(JsonObject display, String name) {
        return display.has(name) && display.get(name).getAsBoolean();
    }

    boolean usesInstalledAimTiming() {
        return !alternateModels.isEmpty() || !alternateViews.isEmpty() && handAimAddend != 0f;
    }

    private static float readNestedHandAimAddend(Path root, JsonObject index) throws IOException {
        var data = GunPackModel.json(GunPackModel.resource(root, "data", index.get("data").getAsString(),
                "data/attachments/", ".json"));
        return GunPackModel.number(data.getAsJsonObject("ads").get("addend"));
    }

    private static float readHandAimMultiplierDelta(Path root, JsonObject index, float baseSeconds) throws IOException {
        var data = GunPackModel.json(GunPackModel.resource(root, "data", index.get("data").getAsString(),
                "data/attachments/", ".json"));
        float multiplier = GunPackModel.number(data.getAsJsonObject("ads").get("multiplier"));
        if (multiplier <= 0f) {
            throw new IllegalArgumentException("Invalid optic aiming multiplier");
        }
        // Optic timing consumes a delta. This optic is cached separately for each host gun.
        return baseSeconds * (multiplier - 1f);
    }

    private static float readHandAimAddend(Path root, JsonObject index) {
        // These installed scopes use the fixed pack's legacy additive ADS field.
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

    int viewCount() {
        return 1 + (!alternateModels.isEmpty() ? alternateModels.size() : alternateViews.size());
    }

    OpticPackModel forView(int index) {
        return index > 0 && index <= alternateModels.size() ? alternateModels.get(index - 1) : this;
    }

    float zoom(int index) {
        return index > 0 && index <= alternateViews.size() ? alternateViews.get(index - 1).zoom : forView(index).zoom;
    }

    float modelFov(int index) {
        return index > 0 && index <= alternateViews.size() ? alternateViews.get(index - 1).modelFov : forView(index).modelFov;
    }

    private static DecodedOptic readScopeAndSight(Path root, GunPackModel gun, JsonObject index, JsonObject display,
                                                String id, boolean keepImage, int textureLimit,
                                                OpenOption... options) throws IOException {
        boolean mk5 = GunPackCatalog.MK5HD_ID.equals(id);
        boolean amg10 = GunPackCatalog.AMG_10_ID.equals(id);
        if (!"scope".equals(index.get("type").getAsString()) || !display.get("scope").getAsBoolean()
                || !display.get("sight").getAsBoolean()) {
            throw new IllegalArgumentException("Expected both a scope and a sight");
        }
        var zoom = display.getAsJsonArray("zoom");
        var fov = display.getAsJsonArray("views_fov");
        var views = display.getAsJsonArray("views");
        int sightView = mk5 || amg10 ? 2 : 1;
        int scopeLocator = amg10 ? 1 : 2;
        int sightLocator = amg10 ? 2 : 1;
        if (zoom.size() != sightView + 1 || fov.size() != zoom.size() || views.size() != zoom.size()
                || views.get(0).getAsInt() != scopeLocator || views.get(sightView).getAsInt() != sightLocator
                || (sightView == 2 && views.get(1).getAsInt() != scopeLocator)) {
            throw new IllegalArgumentException("Invalid combined scope and sight view selection");
        }
        var geo = GunPackModel.json(GunPackModel.resource(root, "assets", display.get("model").getAsString(),
                "geo_models/", ".json")).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        var dimensions = geo.getAsJsonObject("description");
        int width = dimensions.get("texture_width").getAsInt();
        int height = dimensions.get("texture_height").getAsInt();
        Path texture = GunPackModel.resource(root, "assets", display.get("texture").getAsString(), "textures/", ".png");
        var raw = geo.getAsJsonArray("bones");
        var bones = GunPackModel.bones(raw, Set.of());
        var expanded = raw.deepCopy();
        inflateOcular(expanded, "ocular_scope_2");
        inflateOcular(expanded, "ocular_sight");
        var masks = GunPackModel.bones(expanded, Set.of());
        int mount = GunPackModel.boneIndex(gun.bones(), "scope_pos");
        var attach = GunPackModel.bindTransform(gun.bones(), mount).translate(gun.bones().get(mount).pivot());
        float addend = amg10 ? readHandAimAddend(root, index) : readNestedHandAimAddend(root, index);
        float idleHeight = GunPackModel.number(display.get("idle_scope_height_adjust"));
        var labels = mk5 ? Mk5Readout.read(display, bones) : null;
        NativeImage image = PackDisplayAssets.readImage(texture, width, height, textureLimit, options);
        try {
            var close = scopeAndSightModel(texture, width, height, mount, attach, bones, masks, image, true, id,
                    GunPackModel.number(zoom.get(sightView)), GunPackModel.number(fov.get(sightView)),
                    idleHeight, addend, labels, List.of());
            var variants = sightView == 2 ? List.of(scopeAndSightModel(texture, width, height, mount, attach, bones, masks, image, false, id,
                    GunPackModel.number(zoom.get(1)), GunPackModel.number(fov.get(1)), idleHeight, addend, labels, List.of()), close)
                    : List.of(close);
            var primary = scopeAndSightModel(texture, width, height, mount, attach, bones, masks, image, false, id,
                    GunPackModel.number(zoom.get(0)), GunPackModel.number(fov.get(0)), idleHeight, addend, labels,
                    variants);
            var result = new DecodedOptic(primary, keepImage ? image : null);
            if (keepImage) {
                image = null;
            }
            return result;
        } finally {
            if (image != null) {
                image.close();
            }
        }
    }

    private static OpticPackModel scopeAndSightModel(Path texture, int width, int height, int mount, Matrix4f attach,
                                          List<GunPackModel.Bone> bones, List<GunPackModel.Bone> masks, NativeImage image,
                                          boolean reflex, String id, float zoom, float fov, float heightOffset, float addend,
                                          Mk5Readout labels, List<OpticPackModel> variants) {
        if (zoom <= 0f || fov <= 0f || fov >= 180f) {
            throw new IllegalArgumentException("Invalid scope or sight magnification");
        }
        boolean amg10 = GunPackCatalog.AMG_10_ID.equals(id);
        boolean vudu = GunPackCatalog.VUDU_ID.equals(id);
        int view = GunPackModel.boneIndex(bones, reflex != amg10 ? "scope_view" : "scope_view_2");
        var viewPose = new Matrix4f(attach).mul(GunPackModel.bindTransform(bones, view)).translate(bones.get(view).pivot());
        var locator = new GunPackModel.Locator(viewPose.getTranslation(new Vector3f()),
                viewPose.getNormalizedRotation(new Quaternionf()));
        var body = scopeParts(bones, "scope_body", "ocular_ring");
        var reticle = amg10
                ? (reflex ? scopeParts(bones, "division2_illuminated")
                        : scopeParts(bones, "bone", "division_illuminated"))
                : scopeParts(bones, vudu ? (reflex ? "division_2_illuminated" : "division_illuminated")
                        : (reflex ? "sight_division_illuminated" : "scope_division_illuminated"));
        if (vudu && !reflex) {
            // Keep the atlas scale and centre dot. The four surrounding plates belong to the lens compositor.
            reticle = reticle.stream().map(part -> new GunPackModel.Part(part.quads().stream()
                    .filter(quad -> Math.min(quad.v(), quad.v2()) >= 64f || Math.min(quad.v(), quad.v2()) < 16f)
                    .toList(), part.transform())).toList();
        }
        String ocular = reflex ? "ocular_sight" : "ocular_scope_2";
        var mask = scopeParts(masks, ocular).getFirst();
        var depth = reflex ? null : scopeParts(bones, ocular).getFirst();
        var clip = reflex ? SightApertureClip.texturedFront(mask, reticle, width, height, image)
                : vudu || amg10 ? SightApertureClip.offsetTexturedFront(mask, reticle, width, height, image, true)
                : SightApertureClip.magnified(mask, reticle, width, height, image, false);
        return new OpticPackModel(texture, width, height, zoom, fov, mount, locator, body, body, reticle,
                null, depth, false, heightOffset, 1f, reflex ? 1f : .025f,
                false, false, false, false, null, addend, null, clip, List.of(), variants, labels);
    }

    private static List<GunPackModel.Part> scopeParts(List<GunPackModel.Bone> bones, String... roots) {
        var result = new ArrayList<GunPackModel.Part>();
        for (String branch : roots) {
            int root = GunPackModel.boneIndex(bones, branch);
            for (int i = root; i < bones.size(); i++) {
                int parent = i;
                while (parent >= 0 && parent != root) {
                    parent = bones.get(parent).parent();
                }
                if (parent == root && !bones.get(i).quads().isEmpty()) {
                    result.add(new GunPackModel.Part(bones.get(i).quads(), GunPackModel.bindTransform(bones, i)));
                }
            }
        }
        if (result.isEmpty()) {
            throw new IllegalArgumentException("Missing scope or sight geometry");
        }
        return List.copyOf(result);
    }

    private static List<ZoomView> readSharedLocatorAlternates(JsonObject display, String id, int count, int locator) {
        var zooms = display.getAsJsonArray("zoom");
        var fovs = display.getAsJsonArray("views_fov");
        var views = display.getAsJsonArray("views");
        if (zooms.size() != count || fovs.size() != count || views.size() != count || views.get(0).getAsInt() != locator) {
            throw new IllegalArgumentException("Invalid shared locator selection for " + id);
        }
        var alternates = new ArrayList<ZoomView>(count - 1);
        for (int i = 1; i < count; i++) {
            float zoom = GunPackModel.number(zooms.get(i));
            float fov = GunPackModel.number(fovs.get(i));
            if (views.get(i).getAsInt() != locator || zoom <= 0 || fov <= 0 || fov >= 180) {
                throw new IllegalArgumentException("Invalid alternate view for " + id);
            }
            alternates.add(new ZoomView(zoom, fov));
        }
        return List.copyOf(alternates);
    }

    private static boolean scoutSightLine(GunPackModel.Quad quad) {
        return quad.a().distance(quad.b()) <= 2f || quad.a().distance(quad.d()) <= 2f;
    }

    private static SightApertureClip magnifiedClip(JsonArray geometry, String ocularBone, List<GunPackModel.Part> reticle,
                                                    int width, int height, NativeImage atlas, boolean keepMarkAheadOfWindow,
                                                    boolean offsetTexturedFront, boolean texturedFront,
                                                    boolean projectOntoOcular, boolean aug) {
        // Prepare the expanded stencil while keeping the submitted depth mask as authored.
        inflateOcular(geometry, ocularBone);
        var bones = GunPackModel.bones(geometry, Set.of());
        int ocular = GunPackModel.boneIndex(bones, ocularBone);
        var mask = new GunPackModel.Part(bones.get(ocular).quads(), GunPackModel.bindTransform(bones, ocular));
        if (aug) {
            return SightApertureClip.augOcular(mask, reticle, width, height, atlas);
        }
        if (offsetTexturedFront) {
            return SightApertureClip.offsetTexturedFront(mask, reticle, width, height, atlas, projectOntoOcular);
        }
        return texturedFront ? SightApertureClip.texturedFront(mask, reticle, width, height, atlas)
                : SightApertureClip.magnified(mask, reticle, width, height, atlas, keepMarkAheadOfWindow);
    }

    static void inflateOcular(JsonArray geometry, String ocularBone) {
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
        // The fixed P90 and PSO-1 renew paths ease out the horizontal movement.
        float remaining = 1f - aim;
        float horizontalProgress = psoAdsHorizontal || p90BuiltIn ? 1f - remaining * remaining * remaining : aim;
        if (renewAdsHeight) {
            // The fixed pack's renew ADS path finishes the vertical translation at 0.85.
            float t = Math.min(1f, aim / RENEW_ADS_HEIGHT_END);
            float heightProgress = t * t * (3f - 2f * t);
            return idle.firstPersonTransform(sightView, aim, false, horizontalProgress, heightProgress);
        }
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

    record Aperture(Vector3f center, Vector3f x, Vector3f y, GunPackModel.Part surround) {}
}
