package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import io.github.minsuho.taczport.gun.ExtendedMagazine;
import io.github.minsuho.taczport.gun.ChargedTrigger;
import io.github.minsuho.taczport.gun.GunType;
import io.github.minsuho.taczport.gun.RifleStock;
import io.github.minsuho.taczport.gun.Foregrip;
import io.github.minsuho.taczport.gun.LaserAttachment;
import io.github.minsuho.taczport.gun.M1014Reload;
import io.github.minsuho.taczport.gun.Kar98Action;
import io.github.minsuho.taczport.protocol.Kar98Motion.Clip;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

record GunPackModel(List<Bone> bones, Map<String, PackAnimation> clips, Path texture, int textureWidth,
                    int textureHeight, float aimSeconds, float ironZoom, float modelFov, float aimModelFov,
                    CameraFovProfile cameraFov, HandAimPath handAimPath,
                    Locator idleView, Locator ironView, int leftArm, int rightArm,
                    Vector3f thirdHand, float thirdScale, int thirdGrip, int foregrip, int muzzleFlash,
                    Set<Integer> stockReplacementBones, Set<Integer> stockAdapterBones, Set<Integer> foldedSightBones,
                    String displayStock,
                    MagazineRig magazineRig, MuzzleDisplay packMuzzle,
                    String displayScope, Set<Integer> scopeMountBones, boolean scopeRequiredForMount, String displayMuzzle,
                    Kar98HandPose.RifleTracks kar98Rifle, P90WalkPose.Tracks p90Walk, M4A1WalkPose.Tracks m4a1Walk,
                    Set<Integer> gripReplacementBones, Set<Integer> unequippedGripHiddenBones,
                    Set<Integer> laserReplacementBones, Set<Integer> laserAdapterBones, InspectAudio.Bank inspectAudio,
                    Map<String, Float> inspectPredecessorEnds, float putAwaySeconds) {
    private static final long MAX_RESOURCE_BYTES = 8L * 1024 * 1024;
    private static final Set<String> HIDDEN = Set.of("mag_extended_1", "mag_extended_2", "mag_extended_3",
            "bullet", "bullet_in_barrel", "bullet_in_mag");
    private static final Set<String> M4A1_OPTIONAL = Set.of("oem_side_cover", "oem_grip_cover");
    static final String HM50B_DEFAULT_STOCK = "tacz:stock_psg";
    static final String MCX_DEFAULT_MUZZLE = "tacz:muzzle_silencer_phantom_s1";

    static GunPackModel read(Path directory, GunType gunType) throws IOException {
        Path root = directory.toRealPath();
        JsonObject index = json(resource(root, "data", gunType.packId, "index/guns/", ".json"));
        JsonObject display = json(resource(root, "assets", index.get("display").getAsString(), "display/guns/", ".json"));
        return readDisplay(root, index, display, gunType, gunType.packId);
    }

    static GunPackModel readDisplay(Path root, JsonObject index, JsonObject display, String id) throws IOException {
        return readDisplay(root, index, display, null, id);
    }

    private static GunPackModel readDisplay(Path root, JsonObject index, JsonObject display, GunType gunType, String packId)
            throws IOException {
        boolean external = gunType == null;
        JsonObject definition = external ? OptionalDisplay.definition(root, index)
                : json(resource(root, "data", index.get("data").getAsString(), "data/guns/", ".json"));
        JsonObject geo = json(resource(root, "assets", display.get("model").getAsString(), "geo_models/", ".json"))
                .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        JsonObject info = geo.getAsJsonObject("description");
        int width = info.get("texture_width").getAsInt();
        int height = info.get("texture_height").getAsInt();
        if (width < 1 || width > 4096 || height < 1 || height > 4096) {
            throw new IllegalArgumentException("Unsupported gun texture dimensions");
        }
        boolean magazineRig = MagazineRig.supports(packId);
        var geometry = geo.getAsJsonArray("bones");
        Set<String> hiddenParts = gunType == GunType.M4A1 ? M4A1_OPTIONAL : Set.of();
        String builtinStock = RifleStock.hasBuiltinStockOptions(packId) ? builtinStockDisplay(definition) : null;
        String selectedStockBone = switch (builtinStock == null ? "" : builtinStock) {
            case "tacz:oem_stock_tactical" -> "oem_stock_tactical";
            case "tacz:oem_stock_heavy" -> "oem_stock_heavy";
            case "tacz:oem_stock_light" -> "oem_stock_light";
            case "tacz:oem_stock_unfolded" -> "oem_stock_unfolded";
            default -> null;
        };
        if (RifleStock.hasBuiltinStockOptions(packId)) {
            hiddenParts = selectedStockBone == null ? Set.of("attachment_adapter")
                    : oemStock(geometry, selectedStockBone);
        } else if (GunType.MK18_ID.equals(packId) || GunType.DB_SHORT_ID.equals(packId)) {
            hiddenParts = oemStock(geometry, definition, "oem_stock_tactical");
        } else if (GunType.MP7A1_ID.equals(packId) || GunType.UZI_ID.equals(packId)) {
            hiddenParts = oemStock(geometry, definition, "oem_stock_unfolded");
        } else if (GunType.usesPreciseTubeReload(packId)) {
            hiddenParts = Set.of("attachment_adapter");
        } else if (GunType.TEC_9_ID.equals(packId)) {
            hiddenParts = Set.of("attachment_adapter");
        } else if (GunType.QBZ_191_ID.equals(packId)) {
            hiddenParts = Set.of("attachment_adapter");
        } else if (GunType.M16A4_ID.equals(packId)) {
            hiddenParts = Set.of("sight_folded");
        }
        if (GunType.SCAR_H_ID.equals(packId) || GunType.SCAR_L_ID.equals(packId)) {
            hiddenParts = new HashSet<>(Set.of("ar_stock_adapter", "sight_folded"));
            if (!hasOemDefault(definition, "laser", "tacz:oem_side_cover")) {
                hiddenParts.add("oem_side_cover");
            }
            if (!hasOemDefault(definition, "grip", "tacz:oem_grip_cover")) {
                hiddenParts.add("oem_grip_cover");
            }
        }
        if (GunType.MCX_SPEAR_LT_ID.equals(packId) || GunType.URGI_ID.equals(packId)) {
            hiddenParts = new HashSet<>(hiddenParts);
            hiddenParts.add("sight_folded");
            if (GunType.MCX_SPEAR_LT_ID.equals(packId)) {
                hiddenParts.add("attachment_adapter");
            }
        }
        Set<String> hiddenRounds = (GunType.M1866_ID.equals(packId) || M1014Reload.GUN_ID.equals(packId)
                || GunType.M870_ID.equals(packId)) ? Set.of("bullet", "bullet_in_barrel", "bullet_in_mag")
                : magazineRig ? Set.of("bullet_in_barrel") : HIDDEN;
        boolean plainStock = RifleStock.usesPlainSlot(packId);
        boolean supportsLaser = LaserAttachment.hasSupportedHost(packId);
        List<Bone> bones = bones(geometry, hiddenParts, hiddenRounds, plainStock, supportsLaser);
        JsonObject animations = external ? OptionalDisplay.animations(root, display)
                : json(resource(root, "assets", display.get("animation").getAsString(), "animations/", ".animation.json"))
                        .getAsJsonObject("animations");
        Map<String, PackAnimation> clips = new LinkedHashMap<>();
        if (!animations.has("draw") && !display.has("default_animation")) {
            var drawSet = display.get("use_default_animation");
            if (GunType.M870_ID.equals(packId) && new JsonPrimitive("rifle").equals(drawSet)) {
                loadSharedDraw(root, animations, clips, "tacz:rifle_default");
            } else if (GunType.TAURUS_500_ID.equals(packId) && new JsonPrimitive("pistol").equals(drawSet)) {
                loadSharedDraw(root, animations, clips, "tacz:pistol_default");
            }
        }
        for (String id : List.of("static_idle", "draw", "shoot", "reload_tactical", "reload_empty")) {
            if (clips.containsKey(id)) {
                continue;
            }
            var clip = animations.getAsJsonObject(id);
            clips.put(id, external && clip == null
                    ? clips.getOrDefault("static_idle", new PackAnimation(1f, Map.of()))
                    : PackAnimation.read(clip, id.equals("static_idle")));
        }
        float putAwaySeconds = gunType == GunType.M4A1 || gunType == GunType.GLOCK_17
                ? readPutAway(definition, animations, clips) : 0f;
        if (packId.startsWith("tacz:")) {
            InspectAnimation.load(animations, clips);
        }
        if (GunType.HK_MK23_ID.equals(packId)) {
            for (String name : List.of("reload_empty_pump", "shoot_pump", "shoot_last")) {
                addOptionalClip(animations, clips, name);
            }
            for (String name : List.of("static_pump", "static_semi", "static_bolt_caught_pump", "static_bolt_caught")) {
                if (animations.get(name) instanceof JsonObject pose) {
                    clips.put(name, clips.get("static_idle").withStaticOverlay(PackAnimation.read(pose, true)));
                }
            }
        }
        if (GunType.DB_SHORT_ID.equals(packId) && animations.get("shoot_burst") instanceof JsonObject burst) {
            clips.put("shoot_burst", PackAnimation.read(burst, false));
        }
        if (ChargedTrigger.profile(packId) != null) {
            addOptionalClip(animations, clips, "charge_in");
            addOptionalClip(animations, clips, "charge_out");
        }
        if (GunType.TAURUS_943_ID.equals(packId)) {
            for (String name : List.of("reload_intro", "reload_loop", "reload_end")) {
                addOptionalClip(animations, clips, name);
            }
            if (animations.get("static_ammo_display") instanceof JsonObject ammoDisplay) {
                var displayTrack = PackAnimation.read(ammoDisplay, false);
                for (int count = 1; count <= GunType.TAURUS_943_CAPACITY; count++) {
                    float time = .1f + (GunType.TAURUS_943_CAPACITY - count) * .5f;
                    clips.put("static_ammo_" + count, clips.get("static_idle").withStaticOverlay(displayTrack.freeze(time)));
                }
            }
        }
        if ((GunType.usesOpenBoltMagazine(packId) || GunType.M1897_ID.equals(packId))
                && animations.get("static_bolt_caught") instanceof JsonObject empty) {
            clips.put("static_bolt_caught", clips.get("static_idle").withStaticOverlay(PackAnimation.read(empty, true)));
        }
        if (M1014Reload.GUN_ID.equals(packId)) {
            for (String name : List.of("reload_intro_empty", "reload_intro", "reload_loop", "reload_end")) {
                var animation = animations.getAsJsonObject(name);
                if (animation != null) {
                    clips.put(name, PackAnimation.read(animation, false));
                }
            }
        }
        if (Kar98Action.GUN_ID.equals(packId) || GunType.M870_ID.equals(packId) || GunType.usesPreciseTubeReload(packId)) {
            for (var clip : Clip.values()) {
                var animation = animations.getAsJsonObject(clip.animation);
                if (animation != null) {
                    clips.put(clip.animation, PackAnimation.read(animation, false));
                }
            }
            for (String name : List.of("reload_intro_empty", "bolt_scope", "shoot_scope")) {
                var animation = animations.getAsJsonObject(name);
                if (animation != null) {
                    clips.put(name, PackAnimation.read(animation, false));
                }
            }
        }
        if (GunType.M1866_ID.equals(packId)) {
            for (String clip : List.of("bolt_fast", "reload_end_empty", "reload_loop_1_load",
                    "reload_loop_intro", "reload_loop_next", "reload_loop_end")) {
                addOptionalClip(animations, clips, clip);
            }
            if (animations.get("static_hammer") instanceof JsonObject pose) {
                clips.put("static_hammer", clips.get("static_idle").withStaticOverlay(PackAnimation.read(pose, true)));
            }
        }
        if (GunType.SPAS_12_ID.equals(packId)) {
            for (var name : List.of("reload_empty_intro", "reload_empty_intro_semi", "reload_intro_semi",
                    "reload_loop_semi", "reload_end_semi", "shoot_semi", "shoot_semi_last", "draw_semi", "draw_semi_caught")) {
                addOptionalClip(animations, clips, name);
            }
            for (String name : SpasSelector.CLIPS) {
                if (animations.get(name) instanceof JsonObject clip) {
                    try {
                        clips.put(name, SpasSelector.read(clip));
                    } catch (IllegalArgumentException | IllegalStateException | ClassCastException | NullPointerException malformed) {
                        // Keep the SPAS-12 usable with a partial local pack.
                    }
                }
            }
            for (var name : List.of("static_idle_semi", "static_idle_semi_caught")) {
                if (animations.get(name) instanceof JsonObject pose) {
                    clips.put(name, clips.get("static_idle").withStaticOverlay(PackAnimation.read(pose, true)));
                }
            }
        }
        if (GunType.usesManualMagazine(packId)) {
            addOptionalClip(animations, clips, "bolt");
        }
        if (magazineRig) {
            int clipTiers = MagazineRig.sharedExtendedReload(packId) ? 1
                    : GunType.HK_MK23_ID.equals(packId) ? 2 : ExtendedMagazine.LEVEL_COUNT;
            var baseClips = GunType.HK_MK23_ID.equals(packId)
                    ? List.of("reload_empty_pump", "reload_empty", "reload_tactical") : List.of("reload_empty", "reload_tactical");
            for (int tier = 1; tier <= clipTiers; tier++) {
                for (String base : baseClips) {
                    String name = MagazineRig.reloadClip(packId, base, tier);
                    if (!name.equals(base)) {
                        addOptionalClip(animations, clips, name);
                    }
                }
            }
            if (GunType.MP7A1_ID.equals(packId)) {
                for (String name : List.of("reload_empty_2", "reload_empty_3", "reload_empty_easter",
                        "reload_tactical_2", "reload_tactical_3")) {
                    addOptionalClip(animations, clips, name);
                }
            }
        }
        float aim = external && !definition.has("aim_time") ? .16f : number(definition.get("aim_time"));
        float zoom = external && !display.has("iron_zoom") ? 1f : number(display.get("iron_zoom"));
        float modelFov = external && !display.has("model_fov") ? 65f : number(display.get("model_fov"));
        float aimFov = external && !display.has("zoom_model_fov") ? modelFov : number(display.get("zoom_model_fov"));
        float scale = external ? OptionalDisplay.thirdScale(display)
                : vector(display.getAsJsonObject("transform").getAsJsonObject("scale").get("thirdperson")).x;
        if (aim <= 0 || zoom <= 0 || modelFov <= 0 || modelFov >= 180 || aimFov <= 0 || aimFov >= 180
                || scale <= 0) {
            throw new IllegalArgumentException("Invalid gun display settings");
        }
        // Reload can turn the lower receiver independently of the positioning locator.
        int thirdHandIndex = external ? findBone(bones, "thirdperson_hand") : boneIndex(bones, "thirdperson_hand");
        int thirdGrip = external ? thirdHandIndex : boneIndex(bones, switch (gunType.kind()) {
            case GLOCK_17 -> "g17";
            case DEAGLE -> "Deagle";
            case M4A1 -> "m4";
            case HK416D -> "hk416a5";
            case B93R -> "B93R";
        });
        int foregrip = external ? findBone(bones, "grip_pos") : gunType.hasAutomaticFire() ? boneIndex(bones, "grip_pos") : -1;
        int muzzleFlash = findBone(bones, "muzzle_flash");
        var idle = locator(bones, boneIndex(bones, "idle_view"));
        int iron = external ? findBone(bones, "iron_view") : boneIndex(bones, "iron_view");
        String displayScope = displayScope(packId, definition);
        boolean scopeRequiredForMount = GunType.M16A1_ID.equals(packId) || "tacz:svd".equals(packId);
        Kar98HandPose.RifleTracks kar98Rifle = null;
        if (Kar98HandPose.HOST.equals(packId) && findBone(bones, "constraint") >= 0
                && findBone(bones, "root") >= 0 && clips.containsKey("shoot_scope") && clips.containsKey("bolt_scope")) {
            try {
                Path rifleRoot = root.getFileSystem().provider().getScheme().equals("jar") ? root.getRoot() : root;
                kar98Rifle = Kar98HandPose.RifleTracks.read(rifleRoot);
            } catch (IOException | RuntimeException unavailable) {
                com.mojang.logging.LogUtils.getLogger().debug("Kar98 scoped hand tracks unavailable in pack: {}", unavailable.toString());
            }
        }
        P90WalkPose.Tracks p90Walk = null;
        if (GunType.P90_ID.equals(packId) && new JsonPrimitive("rifle").equals(display.get("use_default_animation"))
                && findBone(bones, "constraint") >= 0 && findBone(bones, "root") >= 0) {
            try {
                Path rifleRoot = root.getFileSystem().provider().getScheme().equals("jar") ? root.getRoot() : root;
                p90Walk = P90WalkPose.Tracks.read(rifleRoot, definition);
            } catch (IOException | RuntimeException unavailable) {
                com.mojang.logging.LogUtils.getLogger().debug("P90 scoped walk tracks unavailable in pack: {}", unavailable.toString());
            }
        }
        M4A1WalkPose.Tracks m4a1Walk = null;
        int movementRoot = findBone(bones, "root");
        if (gunType == GunType.M4A1 && !external && new JsonPrimitive("rifle").equals(display.get("use_default_animation"))
                && movementRoot >= 0 && bones.get(movementRoot).parent() < 0 && findBone(bones, "constraint") >= 0) {
            try {
                Path rifleRoot = root.getFileSystem().provider().getScheme().equals("jar") ? root.getRoot() : root;
                m4a1Walk = M4A1WalkPose.Tracks.read(rifleRoot, definition);
            } catch (IOException | RuntimeException unavailable) {
                com.mojang.logging.LogUtils.getLogger().debug("M4A1 walk tracks unavailable in pack: {}", unavailable.toString());
            }
        }
        Set<Integer> gripReplacement = Set.of();
        Set<Integer> unequippedGripHidden = Set.of();
        Set<Integer> laserReplacement = Set.of();
        if (Foregrip.HOSTS.contains(packId) || supportsLaser) {
            boolean gripCover = hasOemDefault(definition, "grip", "tacz:oem_grip_cover");
            boolean laserCover = hasOemDefault(definition, "laser", "tacz:oem_side_cover");
            var replacedGrip = new HashSet<>(branch(bones, "grip_default"));
            var replacedLaser = new HashSet<>(branch(bones, "laser_default"));
            if (gripCover) {
                replacedGrip.addAll(branch(bones, "oem_grip_cover"));
            }
            if (laserCover) {
                replacedLaser.addAll(branch(bones, "oem_side_cover"));
            }
            if (!gripCover && !laserCover) {
                var handguard = branch(bones, "handguard_default");
                replacedGrip.addAll(handguard);
                replacedLaser.addAll(handguard);
                unequippedGripHidden = branch(bones, "handguard_tactical");
            }
            gripReplacement = Set.copyOf(replacedGrip);
            laserReplacement = Set.copyOf(replacedLaser);
        }
        var inspectPredecessorEnds = new LinkedHashMap<String, Float>();
        clips.forEach((name, clip) -> {
            if ((name.equals("draw") || name.startsWith("inspect")) && animations.get(name) instanceof JsonObject animation) {
                inspectPredecessorEnds.put(name, InspectPose.trackEnd(clip, animation));
            }
        });
        var adsPreset = CameraFovProfile.preset(root, display);
        return new GunPackModel(bones, Map.copyOf(clips),
                resource(root, "assets", display.get("texture").getAsString(), "textures/", ".png"),
                width, height, aim, zoom, modelFov, aimFov, CameraFovProfile.read(display, adsPreset),
                HandAimPath.read(display, adsPreset), idle,
                iron < 0 ? idle : locator(bones, iron), boneIndex(bones, "lefthand_pos"),
                boneIndex(bones, "righthand_pos"), thirdHandIndex < 0 ? null : bones.get(thirdHandIndex).pivot, scale, thirdGrip,
                foregrip, muzzleFlash, stockReplacementBones(bones, packId, selectedStockBone),
                plainStock ? branch(bones, "ar_stock_adapter") : Set.of(),
                GunType.SPAS_12_ID.equals(packId) ? branch(bones, "sight_folded") : Set.of(),
                externalDefaultStock(packId, builtinStock) ? builtinStock : null,
                magazineRig ? MagazineRig.read(bones) : null,
                external ? MuzzleDisplay.read(display, geo.getAsJsonArray("bones"), muzzleFlash, bones) : null,
                displayScope, scopeRequiredForMount || OpticPackModel.AUG_DEFAULT_SCOPE.equals(displayScope)
                        ? branch(bones, "mount") : Set.of(), scopeRequiredForMount,
                GunType.MCX_SPEAR_LT_ID.equals(packId) && hasOemDefault(definition, "muzzle", MCX_DEFAULT_MUZZLE)
                        ? MCX_DEFAULT_MUZZLE : null, kar98Rifle, p90Walk, m4a1Walk, gripReplacement, unequippedGripHidden, laserReplacement,
                supportsLaser ? branch(bones, "laser_adapter") : Set.of(),
                InspectAudio.read(root, packId, definition, display, animations, clips), Map.copyOf(inspectPredecessorEnds), putAwaySeconds);
    }

    private static float readPutAway(JsonObject definition, JsonObject animations, Map<String, PackAnimation> clips) {
        if (definition.get("put_away_time") instanceof JsonPrimitive time && time.isNumber()
                && animations.get("put_away") instanceof JsonObject animation) {
            try {
                float seconds = time.getAsFloat();
                if (Float.isFinite(seconds) && seconds > 0f) {
                    var clip = PackAnimation.read(animation, false);
                    if (Float.isFinite(clip.duration()) && clip.duration() > 0f && clip.bones().containsKey("root")) {
                        clips.put("put_away", clip);
                        return seconds;
                    }
                }
            } catch (RuntimeException unavailable) {
                com.mojang.logging.LogUtils.getLogger().debug("Optional put-away animation unavailable: {}", unavailable.toString());
            }
        }
        return 0f;
    }

    private static void loadSharedDraw(Path root, JsonObject animations, Map<String, PackAnimation> clips, String animation) {
        // Forge's shared animations live outside the embedded default pack in a full local JAR.
        var fs = root.getFileSystem();
        Path assetRoot = root.equals(fs.getPath("/assets/tacz/custom/tacz_default_gun")) ? fs.getPath("/") : root;
        try {
            var shared = json(resource(assetRoot, "assets", animation, "animations/", ".animation.json"));
            var draw = shared.getAsJsonObject("animations").getAsJsonObject("draw");
            clips.put("draw", PackAnimation.read(draw, false));
            animations.add("draw", draw);
        } catch (IOException | RuntimeException unavailable) {
            com.mojang.logging.LogUtils.getLogger().debug("Shared draw {} unavailable: {}", animation, unavailable.toString());
        }
    }

    private static void addOptionalClip(JsonObject animations, Map<String, PackAnimation> clips, String name) {
        var animation = animations.getAsJsonObject(name);
        if (animation != null) {
            clips.put(name, PackAnimation.read(animation, false));
        }
    }

    private static boolean hasOemDefault(JsonObject definition, String type, String id) {
        return definition.get("builtin_attachments") instanceof JsonObject options
                && options.get(type) instanceof JsonObject attachment
                && new JsonPrimitive(id).equals(attachment.get("default_attached"));
    }

    private static Set<String> oemStock(JsonArray geometry, JsonObject definition, String branch) {
        return hasOemDefault(definition, "stock", "tacz:" + branch)
                ? oemStock(geometry, branch) : Set.of("attachment_adapter");
    }

    private static Set<String> oemStock(JsonArray geometry, String branch) {
        boolean hasDefault = false;
        var hidden = new HashSet<String>();
        for (JsonElement element : geometry) {
            var bone = element.getAsJsonObject();
            if (!new JsonPrimitive("attachment_adapter").equals(bone.get("parent"))) {
                continue;
            }
            String name = bone.get("name").getAsString();
            if (name.equals(branch)) {
                hasDefault = true;
            } else {
                hidden.add(name);
            }
        }
        if (hasDefault) {
            hidden.add("stock_default");
            return hidden;
        }
        return Set.of("attachment_adapter");
    }

    private static String builtinStockDisplay(JsonObject definition) {
        if (!(definition.get("builtin_attachments") instanceof JsonObject options)
                || !(options.get("stock") instanceof JsonObject stock)) {
            return null;
        }
        var display = stock.has("display_attachment") ? stock.get("display_attachment") : stock.get("default_attached");
        return display instanceof JsonPrimitive id && id.isString() ? id.getAsString() : null;
    }

    static boolean externalDefaultStock(String gunId, String stockId) {
        return (GunType.HCAR_ID.equals(gunId) && RifleStock.HEAVY_CTR.id.equals(stockId))
                || (GunType.HM50B_ID.equals(gunId) && HM50B_DEFAULT_STOCK.equals(stockId));
    }

    private static Set<Integer> stockReplacementBones(List<Bone> bones, String gunId, String selectedStockBone) {
        if (GunType.M4A1_ID.equals(gunId) || GunType.MK18_ID.equals(gunId)) {
            return branch(bones, "oem_stock_tactical");
        }
        if (!RifleStock.usesPlainSlot(gunId)) {
            return Set.of();
        }
        int selected = selectedStockBone == null ? -1 : findBone(bones, selectedStockBone);
        if (selected >= 0 && !bones.get(selected).hidden()) {
            return branch(bones, selectedStockBone);
        }
        if (GunType.SPAS_12_ID.equals(gunId)) {
            // The original folding stock is split between the two sight branches.
            var replaced = new HashSet<>(branch(bones, "stock_default"));
            replaced.addAll(branch(bones, "stock_folded_spas12"));
            replaced.addAll(branch(bones, "stock_extended_spas12"));
            return Set.copyOf(replaced);
        }
        return branch(bones, "stock_default");
    }

    private static String displayScope(String gunId, JsonObject definition) {
        if ("tacz:svd".equals(gunId)) {
            return hasOemDefault(definition, "scope", OpticPackModel.SVD_DEFAULT_SCOPE)
                    ? OpticPackModel.SVD_DEFAULT_SCOPE : null;
        }
        String expected = switch (gunId) {
            case GunType.AUG_ID -> OpticPackModel.AUG_DEFAULT_SCOPE;
            case GunType.P90_ID -> OpticPackModel.P90_DEFAULT_SIGHT;
            default -> null;
        };
        if (expected != null && definition.get("builtin_attachments") instanceof JsonObject attachments) {
            var scope = attachments.get("scope");
            var display = scope instanceof JsonObject options ? options.get("display_attachment") : scope;
            if (display instanceof JsonPrimitive id && id.isString() && expected.equals(id.getAsString())) {
                return expected;
            }
        }
        return null;
    }

    record MuzzleDisplay(float scale, float seconds) {
        static MuzzleDisplay read(JsonObject display, JsonArray geometry, int anchor, List<Bone> bones) {
            if (anchor < 0 || bones.get(anchor).hidden()) {
                return null;
            }
            // Missing explicit coordinates must not fall through to a flash at the model origin.
            boolean validPivot = false;
            for (var value : geometry) {
                var bone = value.getAsJsonObject();
                if ("muzzle_flash".equals(bone.get("name").getAsString())) {
                    validPivot = bone.get("pivot") instanceof JsonArray pivot && pivot.size() == 3;
                    break;
                }
            }
            if (!validPivot) {
                return null;
            }
            if (!display.has("muzzle_flash")) {
                return new MuzzleDisplay(1.05f, .045f);
            }
            if (!(display.get("muzzle_flash") instanceof JsonObject config)
                    || (config.has("first_person_flash") && config.get("first_person_flash").isJsonNull())) {
                return null;
            }
            var declared = config.get("scale");
            if (declared != null && (!declared.isJsonPrimitive() || !declared.getAsJsonPrimitive().isNumber())) {
                return null;
            }
            float scale = declared == null ? 1f : declared.getAsFloat();
            if (!(scale > 0f && scale <= 4f)) {
                return null;
            }
            // Map the pack's relative scale onto the existing .4-scale pistol sprite.
            boolean renew = config.has("type") && config.get("type").isJsonPrimitive()
                    && "renew".equals(config.get("type").getAsString());
            return new MuzzleDisplay(scale * (1.05f / .4f), renew ? .020f : .045f);
        }
    }

    private static final class OptionalDisplay {
        static JsonObject definition(Path root, JsonObject index) throws IOException {
            return index.has("data") ? optional(root, "data", index.get("data").getAsString(), "data/guns/", ".json") : new JsonObject();
        }

        static JsonObject animations(Path root, JsonObject display) throws IOException {
            if (!display.has("animation")) {
                return new JsonObject();
            }
            var file = optional(root, "assets", display.get("animation").getAsString(), "animations/", ".animation.json");
            return file.has("animations") ? file.getAsJsonObject("animations") : new JsonObject();
        }

        static float thirdScale(JsonObject display) {
            var transform = display.getAsJsonObject("transform");
            var scale = transform == null ? null : transform.getAsJsonObject("scale");
            return scale != null && scale.has("thirdperson") ? vector(scale.get("thirdperson")).x : .6f;
        }

        private static JsonObject optional(Path root, String folder, String id, String prefix, String suffix) throws IOException {
            try {
                return json(resource(root, folder, id, prefix, suffix));
            } catch (NoSuchFileException absent) {
                return new JsonObject();
            }
        }
    }

    static Set<Integer> branch(List<Bone> bones, String name) {
        int root = findBone(bones, name);
        if (root < 0) {
            return Set.of();
        }
        var branch = new HashSet<Integer>();
        branch.add(root);
        for (int i = root + 1; i < bones.size(); i++) {
            if (branch.contains(bones.get(i).parent())) {
                branch.add(i);
            }
        }
        return Set.copyOf(branch);
    }

    InputStream openTexture() throws IOException {
        return Files.newInputStream(texture, LinkOption.NOFOLLOW_LINKS);
    }

    static Path resource(Path root, String folder, String id, String prefix, String extension) throws IOException {
        String[] parts = id.split(":", -1);
        if (parts.length != 2 || !parts[0].matches("[a-z0-9_.-]+")
                || !parts[1].matches("[a-z0-9_/.-]+") || parts[1].startsWith("/")
                || List.of(parts[1].split("/")).contains("..")) {
            throw new IllegalArgumentException("Invalid gun pack resource ID: " + id);
        }
        Path asset = root.resolve(folder).resolve(parts[0]).resolve(prefix + parts[1] + extension).toRealPath();
        if (!asset.startsWith(root) || !Files.isRegularFile(asset) || Files.size(asset) > MAX_RESOURCE_BYTES) {
            throw new IOException("Invalid gun pack resource: " + id);
        }
        return asset;
    }

    static JsonObject json(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    static int boneIndex(List<Bone> bones, String name) {
        int index = findBone(bones, name);
        if (index < 0) {
            throw new IllegalArgumentException("Missing geometry locator " + name);
        }
        return index;
    }

    static int findBone(List<Bone> bones, String name) {
        for (int i = 0; i < bones.size(); i++) {
            if (bones.get(i).name.equals(name)) {
                return i;
            }
        }
        return -1;
    }

    static Matrix4f bindTransform(List<Bone> bones, int index) {
        Matrix4f transform = new Matrix4f();
        for (int i = index; i >= 0; i = bones.get(i).parent) {
            Bone bone = bones.get(i);
            Vector3f pivot = bone.pivot;
            Matrix4f bind = new Matrix4f().translation(pivot);
            rotate(bind, bone.rotation);
            transform.mulLocal(bind.translate(-pivot.x, -pivot.y, -pivot.z));
        }
        return transform;
    }

    private static Locator locator(List<Bone> bones, int index) {
        Matrix4f anchor = bindTransform(bones, index).translate(bones.get(index).pivot);
        return new Locator(anchor.getTranslation(new Vector3f()), anchor.getNormalizedRotation(new Quaternionf()));
    }

    record Locator(Vector3f position, Quaternionf rotation) {
        Matrix4f firstPersonTransform(Locator sight, float aim, boolean ironSight) {
            return firstPersonTransform(sight, aim, ironSight, aim, aim);
        }

        Matrix4f firstPersonTransform(Locator sight, float aim, boolean ironSight, float horizontalProgress,
                                      float heightProgress) {
            Vector3f origin = new Vector3f(position).lerp(sight.position, aim);
            if (horizontalProgress != aim) {
                origin.x = Math.fma(horizontalProgress, sight.position.x - position.x, position.x);
            }
            if (heightProgress != aim) {
                origin.y = Math.fma(heightProgress, sight.position.y - position.y, position.y);
            }
            // Leave space for the target above the iron sights at full aim.
            if (ironSight) {
                origin.add(0, .22f * aim, 3.5f * aim);
            }
            Quaternionf orientation = new Quaternionf(rotation).slerp(sight.rotation, aim);
            return new Matrix4f().rotation(orientation.conjugate()).translate(-origin.x, -origin.y, -origin.z);
        }

    }

    static List<Bone> bones(JsonArray array, Set<String> hiddenParts) {
        return bones(array, hiddenParts, HIDDEN, false, false);
    }

    static List<Bone> heldBones(JsonArray array, Set<String> hiddenParts) {
        return bones(array, hiddenParts, Set.of(), false, false);
    }

    private static List<Bone> bones(JsonArray array, Set<String> hiddenParts, Set<String> permanentlyHidden,
                                    boolean plainStock, boolean supportsLaser) {
        Map<String, JsonObject> byName = new LinkedHashMap<>();
        Map<String, Integer> indices = new LinkedHashMap<>();
        List<Bone> result = new ArrayList<>();
        if (array.isEmpty() || array.size() > 512) {
            throw new IllegalArgumentException("Invalid gun bone count");
        }
        for (JsonElement value : array) {
            JsonObject bone = value.getAsJsonObject();
            if (byName.putIfAbsent(bone.get("name").getAsString(), bone) != null) {
                throw new IllegalArgumentException("Duplicate gun bone");
            }
        }
        while (result.size() < byName.size()) {
            int size = result.size();
            for (var entry : byName.entrySet()) {
                JsonObject object = entry.getValue();
                Integer parent = object.has("parent") ? indices.get(object.get("parent").getAsString()) : Integer.valueOf(-1);
                if (parent == null || indices.containsKey(entry.getKey())) {
                    continue;
                }
                String name = entry.getKey();
                boolean arm = name.equals("lefthand_pos") || name.equals("righthand_pos");
                // Keep selectable mounts available under the otherwise hidden adapter group.
                boolean selectableAdapter = (plainStock && "ar_stock_adapter".equals(name))
                        || (supportsLaser && "laser_adapter".equals(name));
                boolean hidden = permanentlyHidden.contains(name) || (!selectableAdapter
                        && (hiddenParts.contains(name) || (parent >= 0 && result.get(parent).hidden)));
                boolean ironSight = name.equals("sight") || name.equals("sight_illuminated")
                        || (parent >= 0 && result.get(parent).ironSight);
                List<Quad> quads = new ArrayList<>();
                if (!arm && !hidden && object.has("cubes")) {
                    var cubes = object.getAsJsonArray("cubes");
                    if (cubes.size() > 2048) {
                        throw new IllegalArgumentException("Too many gun cuboids in " + name);
                    }
                    for (JsonElement value : cubes) {
                        cube(value.getAsJsonObject(), quads);
                    }
                }
                indices.put(name, result.size());
                result.add(new Bone(name, parent, optionalVector(object, "pivot"), optionalVector(object, "rotation"),
                        hidden, ironSight, List.copyOf(quads)));
            }
            if (size == result.size()) {
                throw new IllegalArgumentException("Gun geometry has a missing or cyclic parent");
            }
        }
        return List.copyOf(result);
    }

    private static void cube(JsonObject cube, List<Quad> quads) {
        float inflate = cube.has("inflate") ? number(cube.get("inflate")) : 0;
        Vector3f from = vector(cube.get("origin"));
        Vector3f to = new Vector3f(from).add(vector(cube.get("size"))).add(inflate, inflate, inflate);
        from.sub(inflate, inflate, inflate);
        Vector3f[] vertices = {
                new Vector3f(from.x, from.y, from.z), new Vector3f(to.x, from.y, from.z),
                new Vector3f(to.x, to.y, from.z), new Vector3f(from.x, to.y, from.z),
                new Vector3f(from.x, from.y, to.z), new Vector3f(to.x, from.y, to.z),
                new Vector3f(to.x, to.y, to.z), new Vector3f(from.x, to.y, to.z)
        };
        Vector3f pivot = optionalVector(cube, "pivot");
        Matrix4f matrix = new Matrix4f().translate(pivot);
        rotate(matrix, optionalVector(cube, "rotation"));
        matrix.translate(-pivot.x, -pivot.y, -pivot.z);
        for (Vector3f vertex : vertices) {
            matrix.transformPosition(vertex);
        }
        for (var face : cube.getAsJsonObject("uv").entrySet()) {
            Side side = switch (face.getKey()) {
                case "east" -> Side.WEST;
                case "west" -> Side.EAST;
                default -> Side.valueOf(face.getKey().toUpperCase(Locale.ROOT));
            };
            var coordinates = face.getValue().getAsJsonObject();
            JsonArray uv = coordinates.getAsJsonArray("uv");
            JsonArray uvSize = coordinates.getAsJsonArray("uv_size");
            float u = number(uv.get(0));
            float v = number(uv.get(1));
            float u2 = u + number(uvSize.get(0));
            float v2 = v + number(uvSize.get(1));
            int[] c = side.corners;
            Vector3f normal = matrix.transformDirection(new Vector3f(side.normal));
            quads.add(new Quad(vertices[c[0]], vertices[c[1]], vertices[c[2]], vertices[c[3]], normal, u, v, u2, v2));
        }
    }

    static void rotate(Matrix4f matrix, Vector3f euler) {
        float radians = (float) (Math.PI / 180);
        // TaCZ's renderer interprets Euler angles in a coordinate system with Y pointing down.
        matrix.rotateZYX(-euler.z * radians, euler.y * radians, -euler.x * radians);
    }

    static Vector3f vector(JsonElement value) {
        JsonArray elements = value.getAsJsonArray();
        if (elements.size() != 3) {
            throw new IllegalArgumentException("Expected a three-dimensional vector");
        }
        return new Vector3f(number(elements.get(0)), number(elements.get(1)), number(elements.get(2)));
    }

    private static Vector3f optionalVector(JsonObject object, String name) {
        return object.has(name) ? vector(object.get(name)) : new Vector3f();
    }

    static float number(JsonElement value) {
        float number = value.getAsFloat();
        if (!Float.isFinite(number) || Math.abs(number) > 100_000f) {
            throw new IllegalArgumentException("Invalid numeric value in gun pack");
        }
        return number;
    }

    record Bone(String name, int parent, Vector3f pivot, Vector3f rotation, boolean hidden, boolean ironSight,
                List<Quad> quads) {
    }

    record Part(List<Quad> quads, Matrix4f transform) {
    }

    record Quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d, Vector3f normal, float u, float v, float u2, float v2) {
    }

    private enum Side {
        NORTH(0, 0, -1, 0, 3, 2, 1),
        SOUTH(0, 0, 1, 5, 6, 7, 4),
        WEST(-1, 0, 0, 4, 7, 3, 0),
        EAST(1, 0, 0, 1, 2, 6, 5),
        UP(0, 1, 0, 3, 7, 6, 2),
        DOWN(0, -1, 0, 4, 0, 1, 5);

        private final Vector3f normal;
        private final int[] corners;

        Side(int x, int y, int z, int... corners) {
            normal = new Vector3f(x, y, z);
            this.corners = corners;
        }
    }
}
