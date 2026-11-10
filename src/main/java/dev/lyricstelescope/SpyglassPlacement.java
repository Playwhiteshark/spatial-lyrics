package dev.lyricstelescope;

/**
 * Chooses where the centre of a NEW scoped lyric is anchored, independently
 * from the upstream LINES/SCATTER text layout.
 *
 * Coordinates are small CAMERA-LOCAL yaw/pitch angles in degrees, NOT pixel
 * positions. Existing TelescopeLineGate and TelescopeLogic handle projecting
 * this into a persistent world-space lyric anchor.
 *
 * Each 8-line Test Lab cycle visits eight angular sectors of a disk. Over
 * 64 lines the sectors rotate and radial slots are evenly covered. This
 * avoids the previous hardcoded eight-point rectangle and keeps comparisons
 * with the real world renderer reproducible.
 */
public final class SpyglassPlacement {
    public static final int PREVIEW_SAMPLES = 64;
    public static final float MAX_ANGLE_DEGREES = 4.0f;
    private static final int SECTORS = 8;
    private static final double TWO_PI = 2 * Math.PI;
    private static final double GOLDEN_ANGLE = Math.PI * (3 - Math.sqrt(5));

    public record Offset(float yawDegrees, float pitchDegrees) {
        public boolean centered() {
            return yawDegrees == 0f && pitchDegrees == 0f;
        }
    }

    private SpyglassPlacement() {}

    public static Offset choose(long scopedLyricIndex, double varietyPercent) {
        if (!Double.isFinite(varietyPercent) || varietyPercent <= 0) {
            return new Offset(0f, 0f);
        }
        double strength = Math.min(100, varietyPercent) / 100.0;
        int index = Math.floorMod(scopedLyricIndex, PREVIEW_SAMPLES);
        int sector = index % SECTORS;
        int cycle = index / SECTORS;

        // A shuffle by 3 visits all eight octants once per Test Lab cycle.
        // Half-octant phase keeps the initial eight choices off the axes.
        double angle = ((sector * 3) % SECTORS + 0.5) * TWO_PI / SECTORS
                + cycle * GOLDEN_ANGLE / SECTORS;

        // Multiply by 23 (coprime to 64) to spread near and far radii
        // through each cycle instead of moving progressively outwards.
        int radialSlot = (index * 23 + 11) % PREVIEW_SAMPLES;
        double uniformArea = (radialSlot + 0.5) / PREVIEW_SAMPLES;
        double radius = Math.sqrt(0.14 + 0.66 * uniformArea);
        double angularDistance = MAX_ANGLE_DEGREES * strength * radius;
        return new Offset((float) (angularDistance * Math.cos(angle)),
                          (float) (angularDistance * Math.sin(angle)));
    }
}
