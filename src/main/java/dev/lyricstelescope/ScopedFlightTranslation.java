package dev.lyricstelescope;

/**
 * Reuse Show the Lyrics' own movement-follow delta for an elytra scoped lyric.
 * Compensate most of any remaining camera translation to avoid narrow-FOV
 * parallax drift; never compensate camera rotation (not a HUD attachment).
 *
 * This is intentionally independent of anchor *selection*: future normal-mode
 * vertical-gaze/predictive policies can be developed without changing it.
 */
public final class ScopedFlightTranslation {
    private static final double RESIDUAL_FOLLOW = 0.96;
    private static final double MAX_FRAME_DISPLACEMENT = 32.0;

    private ScopedFlightTranslation() {}

    public static boolean safeToFollow(boolean gliding,
                                       double cameraDeltaLength,
                                       double upstreamDeltaLength) {
        return gliding
                && Double.isFinite(cameraDeltaLength)
                && Double.isFinite(upstreamDeltaLength)
                && cameraDeltaLength >= 0 && upstreamDeltaLength >= 0
                && cameraDeltaLength <= MAX_FRAME_DISPLACEMENT
                && upstreamDeltaLength <= MAX_FRAME_DISPLACEMENT;
    }

    /**
     * Share of the upstream anchor step that can be travel-follow. That step
     * is never longer than the camera's own; anything beyond it comes from
     * Show the Lyrics turning the anchor to keep it on screen, which must not
     * move a scoped lyric.
     */
    public static double followShare(double cameraDeltaLength, double upstreamDeltaLength) {
        return upstreamDeltaLength > cameraDeltaLength
                ? cameraDeltaLength / upstreamDeltaLength : 1.0;
    }

    /**
     * Upstream already follows at full speed when anchorFollow3D=1 and
     * horizontal speed >=20 blocks/s. Do not apply that shift twice.
     * At lower glide speeds, cover 96% of the residual translation.
     */
    public static double axisShift(double cameraDelta, double upstreamDelta) {
        return upstreamDelta + RESIDUAL_FOLLOW * (cameraDelta - upstreamDelta);
    }
}
