package com.cheatprogram.render;

import com.cheatprogram.capture.ProjectorLightSamples;
import net.minecraft.world.phys.Vec3;

/** Soft, additive, view-facing volumetric light shafts from the projector lens to lit screen regions. */
public final class ProjectorBeam {
    public static final int MAX_VERTICES = ProjectorLightSamples.COUNT * 24;
    private ProjectorBeam() { }

    @FunctionalInterface public interface Vertex {
        void put(double x, double y, double z, int argb);
    }

    public static void emit(ProjectorLightSamples light, Vec3 lens, Vec3 eye, double width, double height,
                            boolean mirrored, float brightness, Vertex output) {
        if (light == null || !light.lit() || brightness <= 0f) return;
        AppCastGhostGeometry film = new AppCastGhostGeometry(width, height);
        double farHalfWidth = Math.min(width / ProjectorLightSamples.COLUMNS, height / ProjectorLightSamples.ROWS) * .72;
        double nearHalfWidth = .014;
        double midHalfWidth = nearHalfWidth + (farHalfWidth - nearHalfWidth) * .36;
        float crowdDamping = 1f / (1f + 2.6f * light.activeFraction());
        Vec3 toEye = eye.subtract(lens);
        double eyeDistance = toEye.length();

        for (int i = 0; i < ProjectorLightSamples.COUNT; i++) {
            float energy = light.energy(i);
            if (energy <= ProjectorLightSamples.LIT_THRESHOLD) continue;
            Vec3 target = film.film(mirrored ? 1.0 - light.u(i) : light.u(i), light.v(i));
            Vec3 ray = target.subtract(lens);
            double distance = ray.length();
            if (distance < .05) continue;
            Vec3 direction = ray.scale(1.0 / distance);
            Vec3 cross = direction.cross(toEye);
            double crossLen = cross.length();
            double sinView = eyeDistance > 1e-4 ? crossLen / eyeDistance : 1.0;
            Vec3 side;
            if (crossLen > 1e-4) {
                side = cross.scale(1.0 / crossLen);
            } else {
                Vec3 fallback = direction.cross(new Vec3(0, 1, 0));
                if (fallback.lengthSqr() < 1e-8) fallback = direction.cross(new Vec3(1, 0, 0));
                side = fallback.normalize();
            }

            float viewFactor = (float)Math.clamp(sinView / .18, .22, 1.0);
            float shapedEnergy = (float)Math.pow(energy, .85);
            float intensity = Math.min(1f, shapedEnergy * brightness
                    * (float)film.exposure(lens, target) * crowdDamping * viewFactor);
            int nearAlpha = Math.round(intensity * 92f);
            if (nearAlpha <= 0) continue;
            int midAlpha = Math.max(1, Math.round(intensity * 42f));
            int farAlpha = Math.max(1, Math.round(intensity * 16f));

            int rgb = light.color(i) & 0xffffff;
            int nearColor = nearAlpha << 24 | rgb;
            int midColor = midAlpha << 24 | rgb;
            int farColor = farAlpha << 24 | rgb;

            Vec3 start = lens.add(direction.scale(.025));
            Vec3 mid = start.lerp(target, .32);

            Vec3 nearEdge = side.scale(nearHalfWidth);
            Vec3 midEdge = side.scale(midHalfWidth);
            Vec3 farEdge = side.scale(farHalfWidth);

            emitSegment(output, start, mid, nearEdge, midEdge, nearColor, midColor, rgb);
            emitSegment(output, mid, target, midEdge, farEdge, midColor, farColor, rgb);
        }
    }

    private static void emitSegment(Vertex output, Vec3 a, Vec3 b, Vec3 edgeA, Vec3 edgeB,
                                    int centerA, int centerB, int outerZero) {
        Vec3 leftA = a.subtract(edgeA), rightA = a.add(edgeA);
        Vec3 leftB = b.subtract(edgeB), rightB = b.add(edgeB);
        vertex(output, leftA, outerZero); vertex(output, a, centerA); vertex(output, b, centerB);
        vertex(output, leftA, outerZero); vertex(output, b, centerB); vertex(output, leftB, outerZero);
        vertex(output, a, centerA); vertex(output, rightA, outerZero); vertex(output, rightB, outerZero);
        vertex(output, a, centerA); vertex(output, rightB, outerZero); vertex(output, b, centerB);
    }

    private static void vertex(Vertex output, Vec3 point, int color) {
        output.put(point.x, point.y, point.z, color);
    }
}
