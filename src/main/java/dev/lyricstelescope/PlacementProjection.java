package dev.lyricstelescope;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Read-only geometric proxy. The anchor's center is not the glyph bounding box. */
public final class PlacementProjection {
    private PlacementProjection() {}

    public record Result(boolean valid, boolean inFront, boolean centerInFrustum,
                         double screenX, double screenY, double depth,
                         double distance, double yawDegrees, double pitchDegrees) {}

    /**
     * The Minecraft camera looks along local -Z. A quaternion rotates from
     * camera-local to world; conjugating puts a world-space point into camera coordinates.
     * screenX/screenY use [-1,+1] as approximate viewport bounds.
     * They do NOT account for spyglass mask, glyph width or shader effects.
     */
    public static Result project(Vec3 camera, Quaternionf orientation,
                                 Vec3 anchor, double verticalFovDegrees, double aspect) {
        if (camera == null || anchor == null || orientation == null
                || !Double.isFinite(aspect) || aspect <= 0) return invalid();
        Vec3 relative = anchor.subtract(camera);
        double distance = relative.length();
        if (!Double.isFinite(distance) || distance < 1e-6) return invalid();
        Vector3f transformed = new Quaternionf(orientation).conjugate()
                .transform(new Vector3f((float) relative.x, (float) relative.y, (float) relative.z));
        double depth = -transformed.z();
        double yaw = Math.toDegrees(Math.atan2(transformed.x(), depth));
        double pitch = Math.toDegrees(Math.atan2(transformed.y(),
                Math.hypot(transformed.x(), depth)));
        if (!Double.isFinite(verticalFovDegrees) || verticalFovDegrees <= 0
                || verticalFovDegrees >= 179) {
            return new Result(false, depth > 0, false, Double.NaN, Double.NaN,
                    depth, distance, yaw, pitch);
        }
        double halfHeight = depth * Math.tan(Math.toRadians(verticalFovDegrees / 2));
        if (depth <= 1e-5 || halfHeight <= 0) {
            return new Result(true, false, false, Double.NaN, Double.NaN,
                    depth, distance, yaw, pitch);
        }
        double x = transformed.x() / (halfHeight * aspect);
        double y = transformed.y() / halfHeight;
        return new Result(true, true, Math.abs(x) <= 1 && Math.abs(y) <= 1,
                x, y, depth, distance, yaw, pitch);
    }

    public static Vec3 candidate(Vec3 camera, Quaternionf orientation,
                                 double distance, double yawDegrees, double pitchDegrees) {
        Vector3f forward = new Quaternionf(orientation)
                .rotateY((float) Math.toRadians(yawDegrees))
                .rotateX((float) Math.toRadians(pitchDegrees))
                .transform(new Vector3f(0, 0, -1)).normalize();
        return camera.add(new Vec3(forward.x(), forward.y(), forward.z()).scale(distance));
    }

    private static Result invalid() {
        return new Result(false, false, false, Double.NaN, Double.NaN,
                Double.NaN, Double.NaN, Double.NaN, Double.NaN);
    }
}
