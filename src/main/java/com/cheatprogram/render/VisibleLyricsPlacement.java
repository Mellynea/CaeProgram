package com.cheatprogram.render;

import java.util.SplittableRandom;
import java.util.function.Predicate;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector4f;

/** Bounded, phrase-stable positions for captions which must remain visible within 8 blocks. */
public final class VisibleLyricsPlacement {
    public static final double MAX_RANGE = 8.0;
    private static final long CHECK_INTERVAL = 150_000_000L;
    private static final double RANGE_SQUARED = MAX_RANGE * MAX_RANGE;
    private static final double[] FALLBACK_DISTANCES = { 5.4, 4.4, 3.4, 2.5, 1.9, 1.4 };

    public record Bounds(double width, double height, double depth) { }
    public record View(Vector3d camera, Vector3d player, Vector3d look,
                       Vector3d right, Vector3d up, Vector3d normal, Matrix4f projectionView) { }

    private Vector3d position, checkedCamera;
    private String phrase = "";
    private long checkedAt, searchAt, searches;

    public void reset() {
        position = checkedCamera = null;
        phrase = "";
        checkedAt = searchAt = 0;
    }

    public Vector3d select(View view, Bounds bounds, String phrase, long now, Predicate<Vector3d> unobstructed) {
        String key = phrase == null ? "" : phrase;
        if (!this.phrase.equals(key)) {
            this.phrase = key;
            position = null;
            searchAt = 0;
        }
        if (position != null) {
            if (visible(view, bounds, position)) {
                boolean moved = checkedCamera == null || checkedCamera.distanceSquared(view.camera) > .04;
                if (!moved && now - checkedAt < CHECK_INTERVAL) return new Vector3d(position);
                if (clear(view, bounds, position, unobstructed)) {
                    checkedCamera = new Vector3d(view.camera);
                    checkedAt = now;
                    return new Vector3d(position);
                }
            }
            // Previously visible placement became occluded or left sight: relocate right away.
            position = null;
            searchAt = 0;
        }
        if (now < searchAt) return null;
        SplittableRandom random = new SplittableRandom(key.hashCode() * 31L + searches++ * 0x9e3779b97f4a7c15L);
        int totalAttempts = 10 + FALLBACK_DISTANCES.length;
        for (int attempt = 0; attempt < totalAttempts; attempt++) {
            double distance, side, height;
            if (attempt < 10) {
                distance = random.nextDouble(2.6, 6.6);
                side = random.nextDouble(-.52, .52) * distance;
                height = random.nextDouble(-.28, .34) * distance;
            } else {
                int fallback = attempt - 10;
                distance = FALLBACK_DISTANCES[fallback];
                double spread = fallback < 3 ? .14 * distance : 0;
                side = spread > 0 ? random.nextDouble(-spread, spread) : 0;
                height = spread > 0 ? random.nextDouble(-spread * .7, spread * .8) : 0;
            }
            Vector3d candidate = new Vector3d(view.camera).fma(distance, view.look)
                    .fma(side, view.right).fma(height, view.up);
            if (!visible(view, bounds, candidate) || !clear(view, bounds, candidate, unobstructed)) continue;
            position = candidate;
            checkedCamera = new Vector3d(view.camera);
            checkedAt = now;
            searchAt = 0;
            return new Vector3d(position);
        }
        // Only rate-limit repeated failed searches (e.g. player facing a solid wall).
        searchAt = now + CHECK_INTERVAL;
        return null;
    }

    /** Test the complete conservative volume, including translated text and motion. */
    public static boolean visible(View view, Bounds bounds, Vector3d center) {
        for (int corner = 0; corner < 8; corner++) {
            Vector3d point = corner(view, bounds, center, corner);
            if (point.distanceSquared(view.player) > RANGE_SQUARED) return false;
            Vector4f clip = new Vector4f((float)(point.x - view.camera.x),
                    (float)(point.y - view.camera.y), (float)(point.z - view.camera.z), 1);
            view.projectionView.transform(clip);
            if (!Float.isFinite(clip.w) || clip.w < .55f || Math.abs(clip.x) > clip.w * .9f
                    || Math.abs(clip.y) > clip.w * .9f) return false;
        }
        return true;
    }

    private static boolean clear(View view, Bounds bounds, Vector3d center, Predicate<Vector3d> unobstructed) {
        if (!unobstructed.test(center)) return false;
        for (int corner = 0; corner < 8; corner++) {
            if (!unobstructed.test(corner(view, bounds, center, corner))) return false;
        }
        return true;
    }

    private static Vector3d corner(View view, Bounds bounds, Vector3d center, int corner) {
        return new Vector3d(center).fma((corner & 1) == 0 ? -bounds.width : bounds.width, view.right)
                .fma((corner & 2) == 0 ? -bounds.height : bounds.height, view.up)
                .fma((corner & 4) == 0 ? -bounds.depth : bounds.depth, view.normal);
    }
}
