package dev.lyricstelescope;

/**
 * Physical-geometry comparison for scoped elytra flight. Unlike the camera-
 * relative proxy renderer, this returns a constant WORLD glyph scale for
 * an unchanged world anchor. Apparent angle then varies naturally as 1/d.
 *
 * Initial size still honours the user's configured apparent distance and
 * font scale (the original renderer supplies the latter separately).
 */
public final class WorldFixedPerspective {
    private WorldFixedPerspective() {}

    public static float worldScale(float flightNormalizedOriginalScale,
                                   double originalAnchorDistance,
                                   double apparentDistance) {
        double physicalScale = flightNormalizedOriginalScale
                * (originalAnchorDistance / apparentDistance);
        return (float) Math.max(0.003, Math.min(40, physicalScale));
    }
}
