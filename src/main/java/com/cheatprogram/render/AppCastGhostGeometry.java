package com.cheatprogram.render;

import net.minecraft.world.phys.Vec3;

/** Geometry and light transfer for the direct rear-projection film. */
record AppCastGhostGeometry(double width, double height) {
    private static final double DIAGONAL = Math.sqrt(.5);
    private static final Vec3 UP = new Vec3(0, DIAGONAL, DIAGONAL);
    private static final Vec3 FRONT = new Vec3(0, -DIAGONAL, DIAGONAL);

    Vec3 film(double u, double v) {
        return UP.scale((.5 - v) * height).add((u - .5) * width, 0, 0);
    }

    Vec3 defaultProjector() {
        return FRONT.scale(-idealDistance());
    }

    boolean validProjector(Vec3 projector) {
        double distance = projector.length();
        double clearance = -projector.dot(FRONT);
        return distance >= .2 && clearance >= .12 && clearance / distance >= .14;
    }

    double exposure(Vec3 projector, Vec3 filmPoint) {
        Vec3 incident = projector.subtract(filmPoint);
        double distanceSquared = incident.lengthSqr();
        double cosine = -incident.dot(FRONT) / Math.sqrt(distanceSquared);
        double ideal = idealDistance();
        return Math.clamp(cosine * ideal * ideal / distanceSquared, 0, 1);
    }

    double visibility(Vec3 camera) {
        double cosine = Math.abs(camera.dot(FRONT)) / Math.max(.01, camera.length());
        return Math.clamp(cosine / .28, 0, 1);
    }

    static boolean rearView(Vec3 eye) {
        return eye.dot(FRONT) < 0;
    }

    AppCastPlane.Hit pick(Vec3 origin, Vec3 ray, boolean bounded) {
        double side = origin.dot(FRONT);
        double denominator = ray.dot(FRONT);
        if (Math.abs(denominator) < 1e-8) return null;
        double distance = -side / denominator;
        if (distance <= 0) return null;
        Vec3 point = origin.add(ray.scale(distance));
        double u = .5 + point.x / width;
        double v = .5 - point.dot(UP) / height;
        if (bounded && (u < 0 || u > 1 || v < 0 || v > 1)) return null;
        return new AppCastPlane.Hit(u, v, distance);
    }

    private double idealDistance() {
        return Math.max(2, width * 1.25);
    }
}
