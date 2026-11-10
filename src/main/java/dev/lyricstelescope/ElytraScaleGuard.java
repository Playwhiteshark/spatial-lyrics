package dev.lyricstelescope;

/**
 * Protects an already world-anchored scoped lyric against angular-size
 * growth when the player glides toward its anchor. The world anchor, proxy
 * position, and upstream lyric layout are NOT changed.
 *
 * The non-elytra policy is the identity function, so existing ground
 * presentation is unchanged.
 */
public final class ElytraScaleGuard {
    private ElytraScaleGuard() {}

    /** Once enabled in flight, stay enabled until the next lyric begins. */
    public static boolean activeForLine(boolean wasActive, boolean isGlidingNow) {
        return wasActive || isGlidingNow;
    }

    /**
     * With the original proxy formula, angular size is proportional to
     * creationDistance / currentDistance. This multiplier caps enlargement
     * at the creation-distance apparent size only for a flight-marked line.
     *
     * It leaves objects moving away from the player untouched. Invalid
     * geometry fails open (factor 1) instead of hiding the lyric.
     */
    public static double approachFactor(boolean flightLine,
                                        double currentDistance,
                                        double creationDistance) {
        if (!flightLine || !Double.isFinite(currentDistance)
                || !Double.isFinite(creationDistance)
                || currentDistance <= 0 || creationDistance <= 0) {
            return 1.0;
        }
        return Math.min(1.0, currentDistance / creationDistance);
    }
}
