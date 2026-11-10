package dev.lyricstelescope;

/**
 * One world-anchor direction choice per new scoped lyric.
 * Future gaze prediction may replace this policy without touching the text
 * layout, original renderer, lyric timing, or per-line presentation lock.
 */
public final class SpyglassPlacement {
    // Eight camera-local directions. Preserve the established yaw offsets.
    // Vertical positions alternate above/below the crosshair, with no narrow
    // centre band. At 70% variety the pitches are 0.77°–1.44° off-centre;
    // 0% still returns exactly the legacy centred direction.
    private static final float[][] DIRECTIONS = {
        {-1.65f, -1.85f}, {1.75f,  1.35f},
        {-0.95f, -1.10f}, {1.90f,  1.90f},
        { 0.85f, -2.05f}, {-1.90f, 1.65f},
        { 1.40f, -1.50f}, {-0.65f, 1.15f}
    };

    public record Offset(float yawDegrees, float pitchDegrees) {
        public boolean centered() {
            return yawDegrees == 0.0f && pitchDegrees == 0.0f;
        }
    }

    private SpyglassPlacement() {}

    public static Offset choose(long scopedLyricIndex, double varietyPercent) {
        if (!Double.isFinite(varietyPercent) || varietyPercent <= 0) {
            return new Offset(0.0f, 0.0f);
        }
        double strength = Math.min(100, varietyPercent) / 100.0;
        float[] slot = DIRECTIONS[Math.floorMod(scopedLyricIndex, DIRECTIONS.length)];
        return new Offset((float) (slot[0] * strength),
                          (float) (slot[1] * strength));
    }
}
