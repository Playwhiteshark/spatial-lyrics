package dev.lyricstelescope;

/**
 * Opt-in compatibility tag for specially patched Complementary shaderpack.
 *
 * The original text is ALREADY FULLBRIGHT. There is no lighting shortcut in
 * the unpatched shader. When explicitly enabled, a sentinel in the packed
 * UV2 lightmap coordinates (248/248 vs vanilla maximum 240/240) is recognised
 * by a **separate user-generated shaderpack copy** before clamp. That pack
 * then bypasses its material/solar shadow lighting ONLY for this text.
 *
 * Do not enable with normal shaderpacks or vanilla. No packet, network, world
 * or renderer state is modified; this affects a single original glyph argument.
 */
public final class LyricLighting {
    public static final int ORIGINAL_FULLBRIGHT = 0x00F000F0;
    public static final int UNLIT_SENTINEL_LIGHT = 0x00F800F8;
    private LyricLighting() {}
    public static int mark(int original, boolean enabled) {
        return enabled ? UNLIT_SENTINEL_LIGHT : original;
    }
}
