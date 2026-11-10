package dev.lyricstelescope;

/**
 * Only adjusts the activation curve used by the ORIGINAL lyric renderer's
 * followStrength() method. The renderer itself remains responsible for
 * translating its existing worldAnchor by the real camera displacement.
 *
 * Normal on-foot movement only: scoped, gliding, riding and high-speed
 * following retain upstream behaviour and settings.
 */
public final class NormalMovementFollow {
    // Original upstream: clamp((horizontalSpeed - 7) / 13, 0, 1).
    // It reaches full effectiveness at the same 20 blocks/second.
    private static final double ORIGINAL_FULL_SPEED = 20.0;

    private NormalMovementFollow() {}

    public static double widenActivation(double speed, double originalStrength,
                                         double startSpeed) {
        if (!Double.isFinite(speed) || !Double.isFinite(originalStrength)
                || !Double.isFinite(startSpeed) || startSpeed < 0
                || startSpeed >= ORIGINAL_FULL_SPEED || speed <= startSpeed
                || speed >= ORIGINAL_FULL_SPEED) {
            return originalStrength;
        }
        double fraction = (speed - startSpeed) / (ORIGINAL_FULL_SPEED - startSpeed);
        // A smooth, monotonic early activation with no jump at the threshold.
        // At 20 blocks/sec upstream 100% is restored exactly.
        double earlyStrength = fraction * (2.0 - fraction);
        return Math.max(originalStrength, earlyStrength);
    }
}
