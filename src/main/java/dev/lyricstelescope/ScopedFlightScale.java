package dev.lyricstelescope;

/**
 * Undo the ORIGINAL renderer's high-speed placement-distance enlargement for
 * a scoped elytra lyric, without changing font scale or apparent distance.
 *
 * Show the Lyrics 2.0.2 sets anchorScale = anchorPlacedDistance /
 * anchorConfiguredDistance. Its speed lead can grow placedDistance by up to
 * 40 blocks even though our spyglass has an independent 3D world anchor.
 */
public final class ScopedFlightScale {
    private ScopedFlightScale() {}

    public static float upstreamScaleWithoutSpeedLead(
            float upstreamScale, boolean flightLine,
            double configuredDistance, double placedDistance) {
        if (!flightLine || !Float.isFinite(upstreamScale)
                || !Double.isFinite(configuredDistance)
                || !Double.isFinite(placedDistance)
                || configuredDistance <= 0 || placedDistance <= configuredDistance) {
            return upstreamScale;
        }
        double speedEnlargement = placedDistance / configuredDistance;
        double corrected = upstreamScale / speedEnlargement;
        // Unexpected metadata must not make visible lyrics vanish.
        return Double.isFinite(corrected) && corrected > 0
                ? (float) corrected : upstreamScale;
    }
}
