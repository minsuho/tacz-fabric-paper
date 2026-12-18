package io.github.minsuho.taczport.fabric.gunpack;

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

/** Clips pistol sight reticles to the front-facing surface of their authored ocular mesh. */
final class SightApertureClip {
    private static final ThreadLocal<Scratch> SCRATCH = ThreadLocal.withInitial(Scratch::new);

    private final Quaternionf toWindow;
    private final float planeZ;
    private final List<Window> windows;
    private final List<Mark> marks;

    SightApertureClip(GunPackModel.Part ocular, List<GunPackModel.Part> reticle, int width, int height) {
        var area = new Area();
        var faces = ocular.quads();
        if (faces.isEmpty() || faces.size() > 16) {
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
        for (var face : front) {
            var path = new Path2D.Double();
            boolean first = true;
            for (var corner : List.of(face.a(), face.b(), face.c(), face.d())) {
                var point = toWindow.transform(ocular.transform().transformPosition(new Vector3f(corner)));
                if (Math.abs(point.z - planeZ) > 1e-5f) {
                    throw new IllegalArgumentException("Pistol sight ocular is not planar");
                }
                if (first) {
                    path.moveTo(point.x, point.y);
                    first = false;
                } else {
                    path.lineTo(point.x, point.y);
                }
            }
            path.closePath();
            area.add(new Area(path));
        }
        // The SRO has overlapping faces. Split their union once so a shared texel can't blend twice.
        windows = tessellate(area);
        if (windows.isEmpty()) {
            throw new IllegalArgumentException("Missing pistol sight ocular area");
        }
        var prepared = new ArrayList<Mark>();
        for (var part : reticle) {
            for (var quad : part.quads()) {
                var a = part.transform().transformPosition(new Vector3f(quad.a()));
                var ab = part.transform().transformPosition(new Vector3f(quad.b())).sub(a);
                var ad = part.transform().transformPosition(new Vector3f(quad.d())).sub(a);
                var normal = part.transform().transformDirection(new Vector3f(quad.normal()));
                prepared.add(new Mark(a, ab, ad, normal,
                        toWindow.transform(new Vector3f(a)), toWindow.transform(new Vector3f(ab)),
                        toWindow.transform(new Vector3f(ad)), quad.u() / width, quad.v2() / height,
                        quad.u2() / width, quad.v() / height));
            }
        }
        marks = List.copyOf(prepared);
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

    void render(PoseStack.Pose pose, VertexConsumer out, int overlay, boolean mirrored) {
        var scratch = SCRATCH.get();
        // The hand pass's model-view is a camera rotation; the eye is still the origin.
        var eye = toWindow.transform(pose.pose().invertAffine(scratch.inversePose).getTranslation(scratch.eye));
        float height = eye.z - planeZ;
        if (!(height > 0f)) {
            return;
        }
        for (var mark : marks) {
            for (var window : windows) {
                clip(mark, window, eye, height, scratch, pose, out, overlay, mirrored);
            }
        }
    }

    private static void clip(Mark mark, Window window, Vector3f eye, float height, Scratch scratch,
                             PoseStack.Pose pose, VertexConsumer out, int overlay, boolean mirrored) {
        // Clip the original quad by its s,t coordinates against planes from the eye
        // through each window edge. This interpolates geometry and UVs together.
        float[] src = scratch.first;
        float[] dst = scratch.second;
        src[0] = src[1] = 0f;
        src[2] = mirrored ? 0f : 1f;
        src[3] = mirrored ? 1f : 0f;
        src[4] = src[5] = 1f;
        src[6] = src[3];
        src[7] = src[2];
        int count = 4;
        for (int edge = 0; edge < 4; edge++) {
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
            count = written / 2;
            if (count < 3) {
                return;
            }
            float[] swap = src;
            src = dst;
            dst = swap;
        }
        if (count == 4) {
            for (int i = 0; i < 4; i++) {
                mark.emit(src, i, scratch.point, pose, out, overlay);
            }
        } else {
            // The existing pipeline consumes quads. Pad each triangle with a degenerate half.
            for (int i = 1; i + 1 < count; i++) {
                mark.emit(src, 0, scratch.point, pose, out, overlay);
                mark.emit(src, i, scratch.point, pose, out, overlay);
                mark.emit(src, i + 1, scratch.point, pose, out, overlay);
                mark.emit(src, i + 1, scratch.point, pose, out, overlay);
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

    private record Window(float[] x, float[] y) {
    }

    private record Mark(Vector3f origin, Vector3f ab, Vector3f ad, Vector3f normal,
                        Vector3f windowOrigin, Vector3f windowAb, Vector3f windowAd, float u0, float v0, float u1, float v1) {
        void emit(float[] coordinates, int i, Vector3f point, PoseStack.Pose pose, VertexConsumer out, int overlay) {
            float s = coordinates[i * 2];
            float t = coordinates[i * 2 + 1];
            point.set(origin).fma(s, ab).fma(t, ad);
            out.addVertex(pose, point).setColor(-1).setUv(Math.fma(t, u1 - u0, u0), Math.fma(s, v1 - v0, v0))
                    .setOverlay(overlay).setLight(0xF000F0).setNormal(pose, normal);
        }
    }

    private static final class Scratch {
        final Matrix4f inversePose = new Matrix4f();
        final Vector3f eye = new Vector3f();
        final Vector3f point = new Vector3f();
        // A quad clipped to four half planes has at most eight vertices.
        final float[] first = new float[16];
        final float[] second = new float[16];
    }
}
