package dev.lyricstelescope;

/**
 * Lightweight independent scalar movement policy; zero world scans, allocations, or I/O.
 * Upstream anchorFollow3D remains the master multiplier (default = 1.0).
 */
public final class OnFootFollow {
    private OnFootFollow() {}

    public static double strength(double upstream, double horizontalSpeed,
                                  boolean onFootEnabled, double sprintPercentage,
                                  boolean telescopeLine, boolean stationaryTelescope) {
        if (telescopeLine && stationaryTelescope) return 0.0;
        if (!onFootEnabled || !Double.isFinite(horizontalSpeed) || horizontalSpeed <= 0) {
            return upstream;
        }
        // Upstream already handles riding / high speed. Never reduce it.
        // Speed is blocks/s. A sprint approaches ~5.6, below upstream's 7-block threshold.
        double t = clamp((horizontalSpeed - 1.8) / (5.5 - 1.8), 0.0, 1.0);
        double smooth = t * t * (3.0 - 2.0 * t);
        double gentle = clamp(sprintPercentage / 100.0, 0.0, 0.5) * smooth;
        return Math.max(upstream, gentle);
    }

    private static double clamp(double x, double lo, double hi) {
        return Math.max(lo, Math.min(hi, x));
    }
}
