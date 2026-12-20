package io.github.minsuho.taczport.fabric.gunpack;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.PathIterator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

/** Clips sight reticles to the front-facing surfaces of their authored ocular mesh. */
final class SightApertureClip {
    private static final ThreadLocal<Scratch> SCRATCH = ThreadLocal.withInitial(Scratch::new);

    private final Quaternionf toWindow;
    private final float planeZ;
    private final List<Window> windows;
    private final OffsetWindow secondary;
    private final List<Mark> marks;
    private final List<PlaneWindow> ocularPlanes;
    private final List<PlaneWindow> texturedPlanes;
    private final boolean clipNearPlane;
    private final boolean keepMarkAheadOfWindow;
    private final boolean projectOntoOcular;

    SightApertureClip(GunPackModel.Part ocular, List<GunPackModel.Part> reticle, int width, int height) {
        this(ocular, reticle, width, height, null);
    }

    SightApertureClip(GunPackModel.Part ocular, List<GunPackModel.Part> reticle, int width, int height, NativeImage secondaryAtlas) {
        this(ocular, reticle, width, height, secondaryAtlas, false, false, false, false);
    }

    static SightApertureClip onOcular(GunPackModel.Part ocular, List<GunPackModel.Part> reticle, int width, int height) {
        return new SightApertureClip(ocular, reticle, width, height, null, true, false, false, false);
    }

    static SightApertureClip magnified(GunPackModel.Part ocular, List<GunPackModel.Part> reticle,
                                       int width, int height, NativeImage atlas, boolean keepMarkAheadOfWindow) {
        return new SightApertureClip(ocular, reticle, width, height, atlas, false, keepMarkAheadOfWindow, false, false);
    }

    static SightApertureClip texturedFront(GunPackModel.Part ocular, List<GunPackModel.Part> reticle,
                                           int width, int height, NativeImage atlas) {
        return new SightApertureClip(ocular, reticle, width, height, atlas, false, false, true, false);
    }

    static SightApertureClip offsetTexturedFront(GunPackModel.Part ocular, List<GunPackModel.Part> reticle,
                                                int width, int height, NativeImage atlas, boolean projectOntoOcular) {
        return new SightApertureClip(ocular, reticle, width, height, atlas, false, false, true, true, projectOntoOcular);
    }

    static SightApertureClip augOcular(GunPackModel.Part ocular, List<GunPackModel.Part> reticle,
                                      int width, int height, NativeImage atlas) {
        // The fixed 1 x 1.5 tile spans 16 x 24 texels at the 1024px pack limit.
        return new SightApertureClip(ocular, reticle, width, height, atlas, false, false, true, true, true, 16 * 24);
    }

    private SightApertureClip(GunPackModel.Part ocular, List<GunPackModel.Part> reticle, int width, int height,
                              NativeImage atlas, boolean onOcular, boolean keepMarkAheadOfWindow,
                              boolean texturedFront, boolean offsetTexturedFront) {
        this(ocular, reticle, width, height, atlas, onOcular, keepMarkAheadOfWindow, texturedFront, offsetTexturedFront, false);
    }

    private SightApertureClip(GunPackModel.Part ocular, List<GunPackModel.Part> reticle, int width, int height,
                              NativeImage atlas, boolean onOcular, boolean keepMarkAheadOfWindow,
                              boolean texturedFront, boolean offsetTexturedFront, boolean projectOntoOcular) {
        this(ocular, reticle, width, height, atlas, onOcular, keepMarkAheadOfWindow, texturedFront,
                offsetTexturedFront, projectOntoOcular, OffsetWindow.SIGHT_MAX_TEXELS);
    }

    private SightApertureClip(GunPackModel.Part ocular, List<GunPackModel.Part> reticle, int width, int height,
                              NativeImage atlas, boolean onOcular, boolean keepMarkAheadOfWindow,
                              boolean texturedFront, boolean offsetTexturedFront, boolean projectOntoOcular,
                              int offsetTexelLimit) {
        clipNearPlane = onOcular || atlas != null;
        this.keepMarkAheadOfWindow = keepMarkAheadOfWindow;
        this.projectOntoOcular = projectOntoOcular;
        var area = new Area();
        var planes = new ArrayList<PlaneWindow>();
        var textured = new ArrayList<PlaneWindow>();
        var faces = ocular.quads();
        if (faces.isEmpty() || faces.size() > (atlas == null ? 16 : 17)) {
            throw new IllegalArgumentException("Invalid pistol sight ocular faces");
        }
        // Forge's first-person ocular stencil culls back faces. ACRO and DeltaPoint have
        // a second, opposite-facing surface. The front surface can also be pitched.
        var front = faces.stream().filter(face -> ocular.transform().transformDirection(new Vector3f(face.normal())).z > 0f)
                .toList();
        if (front.isEmpty()) {
            throw new IllegalArgumentException("Missing front-facing pistol sight ocular");
        }
        var firstFace = front.getFirst();
        var windowNormal = ocular.transform().transformDirection(new Vector3f(firstFace.normal())).normalize();
        toWindow = new Quaternionf().rotationTo(windowNormal, new Vector3f(0f, 0f, 1f));
        planeZ = toWindow.transform(ocular.transform().transformPosition(new Vector3f(firstFace.a()))).z;
        OffsetWindow offset = null;
        for (var face : front) {
            var corners = List.of(face.a(), face.b(), face.c(), face.d()).stream()
                    .map(corner -> toWindow.transform(ocular.transform().transformPosition(new Vector3f(corner))))
                    .toList();
            float z = corners.getFirst().z;
            if (corners.stream().anyMatch(point -> Math.abs(point.z - z) > 1e-5f)) {
                throw new IllegalArgumentException("Sight ocular face is not parallel to its front plane");
            }
            if (onOcular) {
                planes.add(new PlaneWindow(Window.fromQuad(corners), z));
            } else if (offsetTexturedFront) {
                // APM4s has slightly different authored inflate values on overlapping faces.
                for (var window : OffsetWindow.read(corners, z, face, atlas, width, height, offsetTexelLimit).solid) {
                    textured.add(new PlaneWindow(window, z));
                }
            } else if (Math.abs(z - planeZ) > 1e-5f) {
                if (atlas == null || texturedFront || offset != null) {
                    throw new IllegalArgumentException("Unexpected secondary sight ocular face");
                }
                offset = OffsetWindow.read(corners, z, face, atlas, width, height, OffsetWindow.MAX_TEXELS);
            } else if (texturedFront) {
                // Apply the stencil's alpha test at load time and union overlapping faces.
                int maxTexels = width <= 32 && height <= 32 ? OffsetWindow.SMALL_ATLAS_SIGHT_MAX_TEXELS
                        : OffsetWindow.SIGHT_MAX_TEXELS;
                for (var window : OffsetWindow.read(corners, z, face, atlas, width, height, maxTexels).solid) {
                    addWindow(area, window);
                }
            } else {
                var path = new Path2D.Double();
                path.moveTo(corners.getFirst().x, corners.getFirst().y);
                for (int i = 1; i < corners.size(); i++) {
                    path.lineTo(corners.get(i).x, corners.get(i).y);
                }
                path.closePath();
                area.add(new Area(path));
            }
        }
        ocularPlanes = List.copyOf(planes);
        if (textured.size() > 32) {
            throw new IllegalArgumentException("Excessive textured ocular geometry");
        }
        if (projectOntoOcular) {
            // Match the depth test on the nearest opaque ocular face when the faces overlap.
            textured.sort(Comparator.comparingDouble(PlaneWindow::z).reversed());
        }
        texturedPlanes = List.copyOf(textured);
        secondary = offset;
        // The SRO has overlapping faces. Split their union once so a shared texel can't blend twice.
        windows = tessellate(area);
        if (windows.isEmpty() && ocularPlanes.isEmpty() && texturedPlanes.isEmpty()) {
            throw new IllegalArgumentException("Missing pistol sight ocular area");
        }
        var prepared = new ArrayList<Mark>();
        for (var part : reticle) {
            for (var quad : part.quads()) {
                var a = part.transform().transformPosition(new Vector3f(quad.a()));
                var ab = part.transform().transformPosition(new Vector3f(quad.b())).sub(a);
                var ad = part.transform().transformPosition(new Vector3f(quad.d())).sub(a);
                var normal = part.transform().transformDirection(new Vector3f(quad.normal()));
                var original = texturedFront ? new OriginalMark(List.of(new GunPackModel.Part(List.of(quad),
                        part.transform())), width, height) : null;
                prepared.add(new Mark(a, ab, ad, normal,
                        toWindow.transform(new Vector3f(a)), toWindow.transform(new Vector3f(ab)),
                        toWindow.transform(new Vector3f(ad)), quad.u() / width, quad.v2() / height,
                        quad.u2() / width, quad.v() / height, original));
            }
        }
        marks = List.copyOf(prepared);
    }

    private static void addWindow(Area area, Window window) {
        var path = new Path2D.Double();
        path.moveTo(window.x[0], window.y[0]);
        for (int i = 1; i < 4; i++) {
            path.lineTo(window.x[i], window.y[i]);
        }
        path.closePath();
        area.add(new Area(path));
    }

    private static List<Window> tessellate(Area area) {
        var vertices = new TreeSet<Double>();
        var edges = new ArrayList<Edge>();
        var coords = new double[6];
        double x = 0, y = 0, startX = 0, startY = 0;
        for (var path = area.getPathIterator(null); !path.isDone(); path.next()) {
            int step = path.currentSegment(coords);
            if (step == PathIterator.SEG_MOVETO) {
                startX = x = coords[0];
                startY = y = coords[1];
                vertices.add(y);
                continue;
            }
            double nextX = step == PathIterator.SEG_CLOSE ? startX : coords[0];
            double nextY = step == PathIterator.SEG_CLOSE ? startY : coords[1];
            if (nextY != y) {
                edges.add(new Edge(x, y, nextX, nextY));
            }
            vertices.add(nextY);
            x = nextX;
            y = nextY;
        }
        var windows = new ArrayList<Window>();
        var bands = new ArrayList<>(vertices);
        for (int i = 1; i < bands.size(); i++) {
            double lo = bands.get(i - 1);
            double hi = bands.get(i);
            double middle = (lo + hi) * .5;
            if ((float) lo == (float) hi) {
                continue;
            }
            var crossings = edges.stream().filter(edge -> edge.crosses(middle))
                    .sorted(Comparator.comparingDouble(edge -> edge.xAt(middle))).toList();
            if (crossings.size() % 2 != 0) {
                throw new IllegalArgumentException("Unclosed pistol sight ocular area");
            }
            for (int j = 0; j < crossings.size(); j += 2) {
                var left = crossings.get(j);
                var right = crossings.get(j + 1);
                windows.add(new Window(new float[]{(float) left.xAt(lo), (float) right.xAt(lo),
                        (float) right.xAt(hi), (float) left.xAt(hi)}, new float[]{(float) lo, (float) lo, (float) hi, (float) hi}));
            }
        }
        return List.copyOf(windows);
    }

    boolean clipsNearPlane() {
        return clipNearPlane;
    }

    boolean usesOcularDepth() {
        return !ocularPlanes.isEmpty();
    }

    void render(PoseStack.Pose pose, VertexConsumer out, int overlay, boolean mirrored, float eyeRelativeScale,
                float cameraZx, float cameraZy, float cameraZz) {
        var scratch = SCRATCH.get();
        scratch.light = 0xF000F0;
        // The hand pass's model-view is a camera rotation; the eye is still the origin.
        pose.pose().invertAffine(scratch.inversePose).getTranslation(scratch.modelEye);
        var eye = toWindow.transform(scratch.eye.set(scratch.modelEye));
        float height = eye.z - planeZ;
        float secondaryHeight = secondary == null ? 0f : eye.z - secondary.z;
        if (ocularPlanes.isEmpty() && texturedPlanes.isEmpty() && !(height > 0f || secondaryHeight > 0f)) {
            return;
        }
        // The 26.4 hand projection uses a 0.05-block near plane. The mark pose has already
        // been scaled toward the eye, while the reference ocular stays at its authored depth.
        float near = clipsNearPlane() ? .05f * eyeRelativeScale : 0f;
        if (near > 0f) {
            scratch.cameraZ.set(cameraZx, cameraZy, cameraZz).mulTransposeDirection(pose.pose());
            toWindow.transform(scratch.cameraZ);
        }
        scratch.maximumMarkDepth = Float.POSITIVE_INFINITY;
        if (!ocularPlanes.isEmpty()) {
            // Contender has four slightly offset, opaque faces and an opaque division tile.
            // Matching each face retains its depth and avoids flattening their projected edges.
            for (var plane : ocularPlanes) {
                float distance = eye.z - plane.z;
                if (distance > .0001f) {
                    scratch.markDepth = distance - .0001f;
                    for (var mark : marks) {
                        clip(mark, plane.window, eye, distance, near, scratch, pose, out, overlay, mirrored, null, 0);
                    }
                }
            }
            return;
        }
        scratch.markDepth = 0f;
        if (!texturedPlanes.isEmpty()) {
            if (scratch.textured == null) {
                scratch.textured = new TexturedScratch();
            }
            for (var mark : marks) {
                renderTexturedPlanes(mark, eye, near, eyeRelativeScale, scratch, pose, out, overlay, mirrored);
            }
            return;
        }
        for (var mark : marks) {
            float[] subtract = null;
            if (secondaryHeight > 0f) {
                if (keepMarkAheadOfWindow) {
                    scratch.maximumMarkDepth = Math.max(.0001f, secondaryHeight - .0001f) / eyeRelativeScale;
                }
                for (var solid : secondary.solid) {
                    clip(mark, solid, eye, secondaryHeight, near, scratch, pose, out, overlay, mirrored, null, 0);
                }
                if (height > 0f) {
                    subtract = scratch.secondaryPlanes;
                    planes(mark, secondary.bounds, eye, secondaryHeight, subtract, 0);
                    nearPlane(mark, eye, secondaryHeight, near, scratch.cameraZ, subtract, 12);
                    for (int i = 0; i < secondary.holes.size(); i++) {
                        planes(mark, secondary.holes.get(i), eye, secondaryHeight, scratch.holePlanes, i * 12);
                    }
                }
            }
            if (height > 0f) {
                if (keepMarkAheadOfWindow) {
                    scratch.maximumMarkDepth = Math.max(.0001f, height - .0001f) / eyeRelativeScale;
                }
                for (var window : windows) {
                    clip(mark, window, eye, height, near, scratch, pose, out, overlay, mirrored, subtract,
                            subtract == null ? 0 : secondary.holes.size());
                }
            }
        }
    }

    void renderOutside(PoseStack.Pose pose, VertexConsumer out, int light, int overlay, boolean mirrored,
                       float cameraZx, float cameraZy, float cameraZz) {
        var scratch = SCRATCH.get();
        scratch.light = light;
        pose.pose().invertAffine(scratch.inversePose).getTranslation(scratch.modelEye);
        var eye = toWindow.transform(scratch.eye.set(scratch.modelEye));
        scratch.markDepth = 0f;
        scratch.maximumMarkDepth = Float.POSITIVE_INFINITY;
        if (scratch.textured == null) {
            scratch.textured = new TexturedScratch();
        }
        var bounds = scratch.textured.bounds;
        scratch.cameraZ.set(cameraZx, cameraZy, cameraZz).mulTransposeDirection(pose.pose());
        toWindow.transform(scratch.cameraZ);
        for (var mark : marks) {
            // The closed C79 stencil rejects housing on the ocular rays, at its authored near plane.
            int count = 0;
            for (var face : texturedPlanes) {
                float height = eye.z - face.z;
                if (height > 0f) {
                    planes(mark, face.window, eye, height, bounds[count], 0);
                    nearPlane(mark, eye, height, .05f, scratch.cameraZ, bounds[count++], 12);
                }
            }
            startMark(scratch.first, mirrored);
            emitUncovered(mark, scratch.first, 4, count, 0, scratch, pose, out, overlay, mirrored);
        }
    }

    private void renderTexturedPlanes(Mark mark, Vector3f eye, float near, float eyeRelativeScale, Scratch scratch, PoseStack.Pose pose,
                                       VertexConsumer out, int overlay, boolean mirrored) {
        var clips = scratch.textured;
        if (projectOntoOcular) {
            // Moving the mark in depth must not reveal parts clipped by its old hand near plane.
            var cameraZ = scratch.cameraZ;
            scratch.plane[0] = cameraZ.dot(eye) - cameraZ.dot(mark.windowOrigin) - near / eyeRelativeScale;
            scratch.plane[1] = -cameraZ.dot(mark.windowAb);
            scratch.plane[2] = -cameraZ.dot(mark.windowAd);
        }
        int used = 0;
        for (var face : texturedPlanes) {
            float height = eye.z - face.z;
            if (height <= 0f) {
                continue;
            }
            var bounds = clips.bounds[used];
            planes(mark, face.window, eye, height, bounds, 0);
            nearPlane(mark, eye, height, near, scratch.cameraZ, bounds, 12);
            var src = scratch.first;
            var dst = scratch.second;
            startMark(src, mirrored);
            int count = 4;
            for (int edge = 0; edge < 15 && count >= 3; edge += 3) {
                count = clipPolygon(src, dst, count, bounds[edge], bounds[edge + 1], bounds[edge + 2]);
                var swap = src;
                src = dst;
                dst = swap;
            }
            if (projectOntoOcular && count >= 3) {
                count = clipPolygon(src, dst, count, scratch.plane[0], scratch.plane[1], scratch.plane[2]);
                src = dst;
            }
            if (count >= 3) {
                if (projectOntoOcular) {
                    // The ring precedes the ocular stencil in Forge. Let it also occlude these marks
                    // at the ocular plane. Leave marks already behind that plane at their old depth.
                    float ocularDepth = (height - .000005f) / eyeRelativeScale;
                    scratch.markDepth = ocularDepth > eye.z - mark.windowOrigin.z ? ocularDepth : 0f;
                }
                // Subtract already drawn stencil regions so translucent marks never blend twice.
                emitUncovered(mark, src, count, used, 0, scratch, pose, out, overlay, mirrored);
                used++;
            }
        }
    }

    private static void emitUncovered(Mark mark, float[] input, int count, int previous, int index,
                                      Scratch scratch, PoseStack.Pose pose, VertexConsumer out, int overlay,
                                      boolean mirrored) {
        var clips = scratch.textured;
        for (int i = index; i < previous; i++) {
            var window = clips.bounds[i];
            if (separated(input, count, window)) {
                continue;
            }
            var remainder = input;
            var clipped = clips.first[i];
            var outside = clips.outside[i];
            for (int edge = 0; edge < 15 && count >= 3; edge += 3) {
                float origin = window[edge], ds = window[edge + 1], dt = window[edge + 2];
                int size = clipPolygon(remainder, outside, count, -origin, -ds, -dt);
                if (size >= 3) {
                    emitUncovered(mark, outside, size, previous, i + 1, scratch, pose, out, overlay, mirrored);
                }
                count = clipPolygon(remainder, clipped, count, origin, ds, dt);
                remainder = clipped;
                clipped = clipped == clips.first[i] ? clips.second[i] : clips.first[i];
            }
            return;
        }
        emitClipped(mark, input, count, scratch, pose, out, overlay, mirrored);
    }

    private static boolean separated(float[] vertices, int count, float[] window) {
        for (int edge = 0; edge < 15; edge += 3) {
            int i = 0;
            while (i < 2 * count && window[edge] + window[edge + 1] * vertices[i]
                    + window[edge + 2] * vertices[i + 1] <= 0f) {
                i += 2;
            }
            if (i == 2 * count) {
                return true;
            }
        }
        return false;
    }

    private record PlaneWindow(Window window, float z) {
    }

    private static void clip(Mark mark, Window window, Vector3f eye, float height, float near, Scratch scratch,
                             PoseStack.Pose pose, VertexConsumer out, int overlay, boolean mirrored, float[] subtract, int holes) {
        // Clip the original quad by its s,t coordinates against planes from the eye
        // through each window edge. This interpolates geometry and UVs together.
        float[] src = scratch.first;
        float[] dst = scratch.second;
        startMark(src, mirrored);
        int count = 4;
        for (int edge = 0; edge < 4; edge++) {
            plane(mark, window, eye, height, edge, scratch.plane, 0);
            count = clipPolygon(src, dst, count, scratch.plane[0], scratch.plane[1], scratch.plane[2]);
            if (count < 3) {
                return;
            }
            float[] swap = src;
            src = dst;
            dst = swap;
        }
        if (near > 0f) {
            nearPlane(mark, eye, height, near, scratch.cameraZ, scratch.plane, 0);
            count = clipPolygon(src, dst, count, scratch.plane[0], scratch.plane[1], scratch.plane[2]);
            if (count < 3) {
                return;
            }
            float[] swap = src;
            src = dst;
            dst = swap;
        }
        if (subtract == null) {
            emitClipped(mark, src, count, scratch, pose, out, overlay, mirrored);
            return;
        }
        // The transparent texels of the secondary face can still show the main window.
        for (int hole = 0; hole < holes; hole++) {
            float[] in = src;
            float[] clipped = scratch.holeFirst;
            int size = count;
            int end = (hole + 1) * 12;
            for (int edge = end - 12; edge < end && size >= 3; edge += 3) {
                var plane = scratch.holePlanes;
                size = clipPolygon(in, clipped, size, plane[edge], plane[edge + 1], plane[edge + 2]);
                in = clipped;
                clipped = clipped == scratch.holeFirst ? scratch.holeSecond : scratch.holeFirst;
            }
            if (size >= 3) {
                size = clipPolygon(in, clipped, size, subtract[12], subtract[13], subtract[14]);
                emit(mark, clipped, size, scratch, pose, out, overlay);
            }
        }
        // The offset face already emitted its portion. Split the remaining mark into disjoint pieces
        // outside that face, using its actual eye-relative depth to preserve the two-plane silhouette.
        for (int edge = 0; edge < subtract.length && count >= 3; edge += 3) {
            float origin = subtract[edge], ds = subtract[edge + 1], dt = subtract[edge + 2];
            int outside = clipPolygon(src, scratch.outside, count, -origin, -ds, -dt);
            emit(mark, scratch.outside, outside, scratch, pose, out, overlay);
            count = clipPolygon(src, dst, count, origin, ds, dt);
            float[] swap = src;
            src = dst;
            dst = swap;
        }
    }

    private static void planes(Mark mark, Window window, Vector3f eye, float height, float[] result, int offset) {
        for (int edge = 0; edge < 4; edge++) {
            plane(mark, window, eye, height, edge, result, offset + edge * 3);
        }
    }

    private static void nearPlane(Mark mark, Vector3f eye, float height, float near, Vector3f cameraZ,
                                  float[] result, int offset) {
        // Extend the ocular's intersection with the camera near plane back through the eye.
        float nx = -height * cameraZ.x, ny = -height * cameraZ.y, nz = near - height * cameraZ.z;
        var a = mark.windowOrigin;
        result[offset] = nx * (a.x - eye.x) + ny * (a.y - eye.y) + nz * (a.z - eye.z);
        result[offset + 1] = nx * mark.windowAb.x + ny * mark.windowAb.y + nz * mark.windowAb.z;
        result[offset + 2] = nx * mark.windowAd.x + ny * mark.windowAd.y + nz * mark.windowAd.z;
    }

    private static void plane(Mark mark, Window window, Vector3f eye, float height, int edge, float[] result, int offset) {
        int next = (edge + 1) % 4;
        float dx = window.x[next] - window.x[edge];
        float dy = window.y[next] - window.y[edge];
        float nx = -dy * height;
        float ny = dx * height;
        float nz = dy * (eye.x - window.x[edge]) - dx * (eye.y - window.y[edge]);
        var a = mark.windowOrigin;
        float origin = nx * (a.x - eye.x) + ny * (a.y - eye.y) + nz * (a.z - eye.z);
        float ds = nx * mark.windowAb.x + ny * mark.windowAb.y + nz * mark.windowAb.z;
        float dt = nx * mark.windowAd.x + ny * mark.windowAd.y + nz * mark.windowAd.z;
        result[offset] = origin;
        result[offset + 1] = ds;
        result[offset + 2] = dt;
    }

    private static void startMark(float[] src, boolean mirrored) {
        src[0] = src[1] = 0f;
        src[2] = mirrored ? 0f : 1f;
        src[3] = mirrored ? 1f : 0f;
        src[4] = src[5] = 1f;
        src[6] = src[3];
        src[7] = src[2];
    }

    private static void emitClipped(Mark mark, float[] src, int count, Scratch scratch,
                                    PoseStack.Pose pose, VertexConsumer out, int overlay, boolean mirrored) {
        if (scratch.markDepth == 0f && mark.original != null && count == 4 && src[0] == 0f && src[1] == 0f
                && src[2] == (mirrored ? 0f : 1f) && src[3] == (mirrored ? 1f : 0f)
                && src[4] == 1f && src[5] == 1f && src[6] == src[3] && src[7] == src[2]) {
            // Preserve the original vertex positions and interpolation when nothing was clipped.
            var original = mark.original;
            GlockPackRender.attachmentMesh(original.parts, original.width, original.height, pose, out,
                    scratch.light, overlay, mirrored);
            return;
        }
        emit(mark, src, count, scratch, pose, out, overlay);
    }

    private static int clipPolygon(float[] src, float[] dst, int count, float origin, float ds, float dt) {
        int written = 0;
        int prev = (count - 1) * 2;
        float from = origin + ds * src[prev] + dt * src[prev + 1];
        for (int i = 0; i < count * 2; i += 2) {
            float s = src[i];
            float t = src[i + 1];
            float to = origin + ds * s + dt * t;
            if ((from < 0f && to > 0f) || (from > 0f && to < 0f)) {
                float ratio = from / (from - to);
                dst[written++] = Math.fma(ratio, s - src[prev], src[prev]);
                dst[written++] = Math.fma(ratio, t - src[prev + 1], src[prev + 1]);
            }
            if (to >= 0f) {
                dst[written++] = s;
                dst[written++] = t;
            }
            prev = i;
            from = to;
        }
        return written / 2;
    }

    private static void emit(Mark mark, float[] src, int count, Scratch scratch, PoseStack.Pose pose,
                             VertexConsumer out, int overlay) {
        scratch.markScale = 1f;
        if (count >= 3 && scratch.maximumMarkDepth < Float.POSITIVE_INFINITY) {
            // The colorless hand depth window substitutes for Forge's separate lens pass.
            // Move a mark only if it falls behind that window. One scale for the whole
            // polygon preserves the reticle's rays and perspective-correct texture coordinates.
            float farthest = scratch.maximumMarkDepth;
            for (int i = 0; i < count * 2; i += 2) {
                farthest = Math.max(farthest, scratch.eye.z - (mark.windowOrigin.z
                        + src[i] * mark.windowAb.z + src[i + 1] * mark.windowAd.z));
            }
            scratch.markScale = scratch.maximumMarkDepth / farthest;
        }
        if (count == 4) {
            for (int i = 0; i < 4; i++) {
                mark.emit(src, i, scratch, pose, out, overlay);
            }
        } else {
            // The existing pipeline consumes quads. Pad each triangle with a degenerate half.
            for (int i = 1; i + 1 < count; i++) {
                mark.emit(src, 0, scratch, pose, out, overlay);
                mark.emit(src, i, scratch, pose, out, overlay);
                mark.emit(src, i + 1, scratch, pose, out, overlay);
                mark.emit(src, i + 1, scratch, pose, out, overlay);
            }
        }
    }

    private record Edge(double x, double y, double endX, double endY) {
        boolean crosses(double atY) {
            return atY > Math.min(y, endY) && atY < Math.max(y, endY);
        }

        double xAt(double atY) {
            return x + (atY - y) / (endY - y) * (endX - x);
        }
    }

    private record OffsetWindow(Window bounds, List<Window> solid, List<Window> holes, float z) {
        // The pinned MK4ERT tile covers 10 by 10 texels at the 1024px pack limit.
        static final int MAX_TEXELS = 100;
        // The legacy EXP3 uses a 16 by 16 swatch at its 4096px atlas limit.
        static final int SIGHT_MAX_TEXELS = 256;
        // SRS-02 uses a 48 by 32 swatch at the 1024px limit for its 32px model atlas.
        static final int SMALL_ATLAS_SIGHT_MAX_TEXELS = 1536;

        static OffsetWindow read(List<Vector3f> corners, float z, GunPackModel.Quad quad,
                                 NativeImage atlas, int width, int height, int maxTexels) {
            float u0 = quad.u() * atlas.getWidth() / width;
            float u1 = quad.u2() * atlas.getWidth() / width;
            float v0 = quad.v() * atlas.getHeight() / height;
            float v1 = quad.v2() * atlas.getHeight() / height;
            int x0 = (int) Math.floor(Math.min(u0, u1)), x1 = (int) Math.ceil(Math.max(u0, u1));
            int y0 = (int) Math.floor(Math.min(v0, v1)), y1 = (int) Math.ceil(Math.max(v0, v1));
            if (x0 < 0 || y0 < 0 || x1 > atlas.getWidth() || y1 > atlas.getHeight() || x0 >= x1 || y0 >= y1
                    || (long) (x1 - x0) * (y1 - y0) > maxTexels) {
                throw new IllegalArgumentException("Unexpected secondary sight ocular UV");
            }
            var solid = new ArrayList<Window>();
            var holes = new ArrayList<Window>();
            // Resolve the small stencil tile once. Group equal rows and contiguous columns.
            for (int y = y0; y < y1;) {
                int endY = y + 1;
                while (endY < y1 && sameRow(atlas, x0, x1, y, endY)) {
                    endY++;
                }
                for (int x = x0; x < x1;) {
                    boolean opaque = included(atlas, x, y);
                    int endX = x + 1;
                    while (endX < x1 && included(atlas, endX, y) == opaque) {
                        endX++;
                    }
                    float t0 = Math.clamp((x - u0) / (u1 - u0), 0f, 1f);
                    float t1 = Math.clamp((endX - u0) / (u1 - u0), 0f, 1f);
                    float s0 = Math.clamp((y - v1) / (v0 - v1), 0f, 1f);
                    float s1 = Math.clamp((endY - v1) / (v0 - v1), 0f, 1f);
                    (opaque ? solid : holes).add(Window.fromQuad(List.of(
                            point(corners, s0, t0), point(corners, s1, t0),
                            point(corners, s1, t1), point(corners, s0, t1))));
                    x = endX;
                }
                y = endY;
            }
            return new OffsetWindow(Window.fromQuad(corners), List.copyOf(solid), List.copyOf(holes), z);
        }

        private static boolean sameRow(NativeImage atlas, int x0, int x1, int a, int b) {
            for (int x = x0; x < x1; x++) {
                if (included(atlas, x, a) != included(atlas, x, b)) {
                    return false;
                }
            }
            return true;
        }

        private static boolean included(NativeImage atlas, int x, int y) {
            return (atlas.getPixel(x, y) >>> 24) >= 26;
        }

        private static Vector3f point(List<Vector3f> corners, float s, float t) {
            var a = corners.getFirst();
            return new Vector3f(a).fma(s, new Vector3f(corners.get(1)).sub(a))
                    .fma(t, new Vector3f(corners.get(3)).sub(a));
        }
    }

    private record Window(float[] x, float[] y) {
        static Window fromQuad(List<Vector3f> corners) {
            var a = corners.getFirst();
            var b = corners.get(1);
            var c = corners.get(2);
            float cross = (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
            if (cross == 0f) {
                throw new IllegalArgumentException("Empty secondary sight ocular face");
            }
            var x = new float[4];
            var y = new float[4];
            for (int i = 0; i < 4; i++) {
                var corner = corners.get(cross > 0f ? i : 3 - i);
                x[i] = corner.x;
                y[i] = corner.y;
            }
            return new Window(x, y);
        }
    }

    private record OriginalMark(List<GunPackModel.Part> parts, int width, int height) {
    }

    private record Mark(Vector3f origin, Vector3f ab, Vector3f ad, Vector3f normal,
                        Vector3f windowOrigin, Vector3f windowAb, Vector3f windowAd, float u0, float v0, float u1, float v1,
                        OriginalMark original) {
        void emit(float[] coordinates, int i, Scratch scratch, PoseStack.Pose pose, VertexConsumer out, int overlay) {
            float s = coordinates[i * 2];
            float t = coordinates[i * 2 + 1];
            var point = scratch.point.set(origin).fma(s, ab).fma(t, ad);
            if (scratch.markDepth > 0f) {
                // Intersect the original sight ray with the lens plane. Keep its screen position and UV.
                float depth = scratch.eye.z - (windowOrigin.z + s * windowAb.z + t * windowAd.z);
                point.sub(scratch.modelEye).mul(scratch.markDepth / depth).add(scratch.modelEye);
            } else if (scratch.markScale < 1f) {
                point.sub(scratch.modelEye).mul(scratch.markScale).add(scratch.modelEye);
            }
            out.addVertex(pose, point).setColor(-1).setUv(Math.fma(t, u1 - u0, u0), Math.fma(s, v1 - v0, v0))
                    .setOverlay(overlay).setLight(scratch.light).setNormal(pose, normal);
        }
    }

    private static final class Scratch {
        final Matrix4f inversePose = new Matrix4f();
        final Vector3f cameraZ = new Vector3f();
        final Vector3f eye = new Vector3f();
        final Vector3f modelEye = new Vector3f();
        final Vector3f point = new Vector3f();
        int light;
        float markDepth;
        float maximumMarkDepth;
        float markScale;
        // Each window can contribute four edges and its near-plane cut.
        final float[] first = new float[28];
        final float[] second = new float[28];
        final float[] outside = new float[28];
        final float[] holeFirst = new float[28];
        final float[] holeSecond = new float[28];
        final float[] holePlanes = new float[OffsetWindow.MAX_TEXELS * 12];
        final float[] plane = new float[3];
        final float[] secondaryPlanes = new float[15];
        TexturedScratch textured;
    }

    private static final class TexturedScratch {
        final float[][] bounds = new float[32][15];
        final float[][] first = new float[32][];
        final float[][] second = new float[32][];
        final float[][] outside = new float[32][];

        TexturedScratch() {
            for (int i = 0; i < bounds.length; i++) {
                // Four mark vertices, five planes per earlier polygon and five for this one.
                int coordinates = 2 * (4 + 5 * (i + 2));
                first[i] = new float[coordinates];
                second[i] = new float[coordinates];
                outside[i] = new float[coordinates];
            }
        }
    }
}
