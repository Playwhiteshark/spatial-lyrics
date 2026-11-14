package dev.lyricstelescope;

/**
 * Uses ONLY the existing original lyric glow path. This is an opt-in visual
 * contrast experiment, NOT an unlit text renderer or a shader shadow cure.
 * Upstream 2.0.2 already supplies max packed light 0x00F000F0 to submitText.
 */
public final class LyricLighting {
    public static final int UPSTREAM_FULL_BRIGHT = 0x00F000F0;
    public static final int GLOW_ASSIST_MIN_INPUT = 65;

    private LyricLighting() {}

    public static int gainInput(int original, boolean enabled) {
        if (!enabled) return original;
        return Math.max(original, GLOW_ASSIST_MIN_INPUT);
    }
}
