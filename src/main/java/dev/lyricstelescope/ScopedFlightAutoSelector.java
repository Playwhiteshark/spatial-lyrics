package dev.lyricstelescope;

/**
 * A cheap, one-shot elytra + spyglass presentation decision at lyric creation.
 *
 * This is intentionally NOT a live follow controller or a gaze predictor.
 * A future predictive-placement system can replace this selector without
 * changing world-anchor rendering, existing Strong follow or menu settings.
 */
public final class ScopedFlightAutoSelector {
    // Conservative, easily replaceable heuristics rather than a time-series
    // predictor. Units are blocks and blocks/second; use all three axes.
    private static final double MAX_TRANSVERSE_DEGREES_PER_SECOND = 4.0;
    private static final double MAX_CLOSING_FRACTION_PER_SECOND = 0.35;
    private static final double MIN_SAFE_DISTANCE = 24.0;

    private ScopedFlightAutoSelector() {}

    /**
     * @param preference AUTO, STRONG or WORLD_FIXED from the settings
     * @param dx world anchor relative to camera, X (blocks)
     * @param dy world anchor relative to camera, Y (blocks)
     * @param dz world anchor relative to camera, Z (blocks)
     * @param vx player velocity X (blocks/sec)
     * @param vy player velocity Y (blocks/sec)
     * @param vz player velocity Z (blocks/sec)
     * @return exactly STRONG or WORLD_FIXED for AUTO; manual modes unchanged
     */
    public static ScopedFlightMode choose(
            ScopedFlightMode preference,
            double dx, double dy, double dz,
            double vx, double vy, double vz) {
        if (preference == null) preference = ScopedFlightMode.AUTO;
        if (preference != ScopedFlightMode.AUTO) return preference;
        if (!finite(dx, dy, dz, vx, vy, vz)) return ScopedFlightMode.STRONG;

        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (!Double.isFinite(distance) || !Double.isFinite(speed) || distance < 0.25)
            return ScopedFlightMode.STRONG;
        if (speed < 1.5) return ScopedFlightMode.WORLD_FIXED;
        if (distance < MIN_SAFE_DISTANCE) return ScopedFlightMode.STRONG;

        double radialSpeed = (vx * dx + vy * dy + vz * dz) / distance;
        // Positive radial speed means approaching the anchored lyric.
        double transverseSpeed = Math.sqrt(Math.max(0,
                speed * speed - radialSpeed * radialSpeed));
        double angularRate = Math.toDegrees(Math.atan2(transverseSpeed, distance));
        double closingFraction = Math.max(0, radialSpeed) / distance;

        return angularRate <= MAX_TRANSVERSE_DEGREES_PER_SECOND
                && closingFraction <= MAX_CLOSING_FRACTION_PER_SECOND
                ? ScopedFlightMode.WORLD_FIXED : ScopedFlightMode.STRONG;
    }

    private static boolean finite(double... values) {
        for (double value : values)
            if (!Double.isFinite(value)) return false;
        return true;
    }
}
