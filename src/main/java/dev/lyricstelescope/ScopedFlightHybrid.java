package dev.lyricstelescope;

/**
 * Translation-only correction within the frozen camera-local frame recorded
 * when a lyric is created. No current-frame camera quaternion is used.
 *
 * The line remains at its world anchor until camera translation causes a
 * larger-than-allowed angular displacement. We then change only the position
 * necessary to keep it within that displacement limit. In particular, a pure
 * yaw/pitch camera rotation cannot trigger a correction.
 *
 * This is a *bounded drift* heuristic, not a full glyph-width / aperture
 * clipping test, and remains independent of future placement/prediction.
 */
public final class ScopedFlightHybrid {
    public record Correction(double right, double up, double forward) {
        public static final Correction ZERO = new Correction(0, 0, 0);
        public boolean unchanged() {
            return right == 0 && up == 0 && forward == 0;
        }
    }

    private ScopedFlightHybrid() {}

    public static Correction correction(
            double initialRight, double initialUp, double initialForward,
            double currentRight, double currentUp, double currentForward,
            double allowedAngularDriftDegrees) {

        if (!valid(initialRight, initialUp, initialForward,
                   currentRight, currentUp, currentForward,
                   allowedAngularDriftDegrees)
                || initialForward <= 0.1) return Correction.ZERO;

        // Only after camera translation carries us dangerously near/past the
        // original anchor do we translate the lyric forward. This safeguards
        // very close ground raycasts without shifting text at creation.
        double minimumForward = Math.min(12.0, initialForward * 0.25);
        double targetForward = Math.max(currentForward, minimumForward);
        if (targetForward <= 0) return Correction.ZERO;

        double targetRight = currentRight;
        double targetUp = currentUp;

        // Tangents of horizontal/vertical sight angles in the *creation*
        // view frame. This frame never rotates with the player's camera.
        double baseX = initialRight / initialForward;
        double baseY = initialUp / initialForward;
        double nowX = currentRight / targetForward;
        double nowY = currentUp / targetForward;
        double dx = nowX - baseX, dy = nowY - baseY;
        double drift = Math.hypot(dx, dy);
        double allowed = Math.tan(Math.toRadians(
                Math.max(0.05, Math.min(5, allowedAngularDriftDegrees))));

        if (drift > allowed) {
            double ratio = allowed / drift;
            targetRight = (baseX + dx * ratio) * targetForward;
            targetUp = (baseY + dy * ratio) * targetForward;
        }

        double shiftRight = targetRight - currentRight;
        double shiftUp = targetUp - currentUp;
        double shiftForward = targetForward - currentForward;
        if (!valid(shiftRight, shiftUp, shiftForward)) return Correction.ZERO;
        return new Correction(shiftRight, shiftUp, shiftForward);
    }

    private static boolean valid(double... values) {
        for (double d : values) {
            if (!Double.isFinite(d)) return false;
        }
        return true;
    }
}
