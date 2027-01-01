package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class ScopedFlightPresentationTest {
    private static final double BASE = 15.0;
    private static final double SPEED_LEAD = 40.0;

    @Test void flightRemovesOnlyUpstreamSpeedLeadEnlargement() {
        double placed = BASE + SPEED_LEAD;
        float inflated = (float) (placed / BASE);
        float corrected = ScopedFlightScale.upstreamScaleWithoutSpeedLead(
                inflated, true, BASE, placed);
        assertEquals(1.0f, corrected, 1e-6);
        assertEquals(inflated, ScopedFlightScale.upstreamScaleWithoutSpeedLead(
                inflated, false, BASE, placed), 0f,
                "Regular scoped/grounded original placement must remain untouched");
        assertEquals(1f, ScopedFlightScale.upstreamScaleWithoutSpeedLead(
                1f, true, BASE, BASE), 0f);
        assertEquals(1.5f, ScopedFlightScale.upstreamScaleWithoutSpeedLead(
                (float) (1.5 * placed / BASE), true, BASE, placed), 1e-6,
                "A non-speed scale contribution should be preserved");
    }

    @Test void originalFontScaleAndAnyConfiguredApparentDistanceAreRespected() {
        float originalScale = (float) ((BASE + SPEED_LEAD) / BASE);
        float normalized = ScopedFlightScale.upstreamScaleWithoutSpeedLead(
                originalScale, true, BASE, BASE + SPEED_LEAD);
        final double creationDistance = 192, proxy = 64;
        final double fontScale = 1.25;
        for (double apparent : new double[]{45, 102, 150, 250}) {
            double proxyRatio = Math.min(1.0, proxy / creationDistance);
            double rendered = 0.025 * fontScale * normalized
                    * (creationDistance / apparent) * proxyRatio;
            double angleSize = rendered / proxy;
            assertEquals(0.025 * fontScale / apparent, angleSize, 1e-12);
        }
    }

    @Test void invalidMetadataAndGroundModeNeverDisturbTheCurrentScale() {
        for (double placed : new double[]{0, -1, Double.NaN,
                Double.POSITIVE_INFINITY, BASE - 1}) {
            assertEquals(3.0f,
                    ScopedFlightScale.upstreamScaleWithoutSpeedLead(
                            3.0f, true, BASE, placed), 0f);
        }
        assertEquals(3.0f, ScopedFlightScale.upstreamScaleWithoutSpeedLead(
                3.0f, true, 0, BASE + 30), 0f);
        assertEquals(3.0f, ScopedFlightScale.upstreamScaleWithoutSpeedLead(
                3.0f, true, Double.NaN, BASE + 30), 0f);
        assertEquals(3.0f, ScopedFlightScale.upstreamScaleWithoutSpeedLead(
                3.0f, false, BASE, BASE + 30), 0f);
    }

    @Test void upstreamMovementFollowIsReusedNotDuplicated() {
        assertTrue(ScopedFlightTranslation.safeToFollow(true, 12, 12));
        assertEquals(12, ScopedFlightTranslation.axisShift(12, 12), 1e-12,
                "Full original follow must move the anchor exactly once");
        assertEquals(9.6, ScopedFlightTranslation.axisShift(10, 0), 1e-12,
                "With no upstream follow the narrow-FOV view still stays almost stationary");
        assertEquals(9.76, ScopedFlightTranslation.axisShift(10, 4), 1e-12,
                "Partial original follow is complemented, never double counted");
        assertEquals(0, ScopedFlightTranslation.axisShift(0, 0), 0);
    }

    @Test void movementTranslationOnlyAppliesToValidGlidingFrames() {
        assertFalse(ScopedFlightTranslation.safeToFollow(false, 12, 12));
        assertFalse(ScopedFlightTranslation.safeToFollow(true, 40, 40),
                "A large teleport must not drag the anchor far across the world");
        assertFalse(ScopedFlightTranslation.safeToFollow(true, Double.NaN, 1));
        assertFalse(ScopedFlightTranslation.safeToFollow(true, 2, Double.POSITIVE_INFINITY));
        assertFalse(ScopedFlightTranslation.safeToFollow(true, -1, 1));
        assertTrue(ScopedFlightTranslation.safeToFollow(true, 0, 0));
        assertTrue(ScopedFlightTranslation.safeToFollow(true, 24, 24),
                "Fast elytra flight within a rendered frame should work");
    }

    @Test void keepOnScreenTurnsAreNotTreatedAsTravel() {
        assertEquals(1.0, ScopedFlightTranslation.followShare(2.0, 1.5), 0.0);
        assertEquals(1.0, ScopedFlightTranslation.followShare(0.0, 0.0), 0.0);
        assertEquals(0.25, ScopedFlightTranslation.followShare(2.0, 8.0), 1e-12);
    }
}
