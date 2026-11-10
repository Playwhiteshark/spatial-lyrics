package dev.lyricstelescope;

/**
 * Normal on-foot follow uses the ORIGINAL renderer's worldAnchor camera-delta
 * translation. This class only decides its effective numeric coefficient.
 *
 * On-foot intensity sets 0–100% of the existing original Anchor Follow
 * master setting. Example: 80% master × 100% running intensity = 80% follow.
 * The original master setting also remains in full control of elytra.
 */
public final class NormalMovementFollow {
    private static final double ACTIVATION_WIDTH_BLOCKS_PER_SECOND = 1.0;

    private NormalMovementFollow() {}

    /**
     * Return the effective share of camera translation for an unscoped on-foot
     * player. Full requested intensity is reached within 1 block/s above the
     * configured activation threshold, including ordinary sprinting.
     *
     * 100% => activation factor 1 at speed >= start+1; upstream STILL
     * multiplies by the original master Anchor Follow value. No independent
     * positioning algorithm is introduced.
     */
    public static double effectiveFollow(double speed, double startSpeed,
                                         double intensityPercent) {
        if (!Double.isFinite(speed) || !Double.isFinite(startSpeed)
                || !Double.isFinite(intensityPercent) || startSpeed < 0
                || speed <= startSpeed) return 0.0;

        double intensity = Math.max(0.0, Math.min(1.0, intensityPercent / 100.0));
        double t = Math.min(1.0,
                (speed - startSpeed) / ACTIVATION_WIDTH_BLOCKS_PER_SECOND);
        // Smoothstep: continuous from 0 to the requested strength and no jump
        // at either edge. This is a speed activation, NOT an anchor controller.
        double activation = t * t * (3.0 - 2.0 * t);
        return activation * intensity;
    }
}
