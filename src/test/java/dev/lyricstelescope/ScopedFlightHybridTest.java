package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Isolated math tests: no Minecraft game state or renderer dependencies. */
public final class ScopedFlightHybridTest {
    @Test void allThreeModesRemainSelectableAndStableInConfig() {
        assertEquals(ScopedFlightMode.HYBRID, ScopedFlightMode.fromProperty(null));
        assertEquals(ScopedFlightMode.HYBRID, ScopedFlightMode.fromProperty("bad value"));
        assertEquals(ScopedFlightMode.STRONG, ScopedFlightMode.fromProperty("strong"));
        assertEquals(ScopedFlightMode.WORLD_FIXED, ScopedFlightMode.fromProperty("world_fixed"));
        assertEquals(ScopedFlightMode.STRONG, ScopedFlightMode.HYBRID.next());
        assertEquals(ScopedFlightMode.WORLD_FIXED, ScopedFlightMode.STRONG.next());
        assertEquals(ScopedFlightMode.HYBRID, ScopedFlightMode.WORLD_FIXED.next());
    }

    @Test void worldPositionRemainsUnchangedWhileTranslationIsInsideTolerance() {
        assertEquals(ScopedFlightHybrid.Correction.ZERO,
                ScopedFlightHybrid.correction(0, 0, 100, 1, 1, 100, 1.0));
        assertEquals(ScopedFlightHybrid.Correction.ZERO,
                ScopedFlightHybrid.correction(0, 0, 192, 0, 0, 150, 1.0),
                "Pure forward motion should not shift a comfortably distant anchor");
    }

    @Test void onlyMinimumTransverseCorrectionHappensWhenDriftExceedsTolerance() {
        var correction = ScopedFlightHybrid.correction(
                0, 0, 100, -4, 0, 100, 1.0);
        assertTrue(correction.right() > 0);
        assertEquals(0, correction.up(), 1e-12);
        assertEquals(0, correction.forward(), 1e-12);
        double visibleTan = Math.abs((-4 + correction.right()) / 100);
        assertEquals(Math.tan(Math.toRadians(1)), visibleTan, 1e-12);
        assertTrue(Math.abs(correction.right()) < 4, "Hybrid must follow less than strong mode");
    }

    @Test void nearGroundRaycastTriggersEarlierAndPreservesMinimalDepth() {
        assertEquals(ScopedFlightHybrid.Correction.ZERO,
                ScopedFlightHybrid.correction(0, 0, 12, 0.1, 0, 12, 1.0));
        var crossing = ScopedFlightHybrid.correction(0, 0, 12, -1, 0, 2, 1.0);
        assertEquals(1, crossing.forward(), 1e-12,
                "Maintain a quarter of the original 12-block depth when approaching");
        assertEquals(Math.tan(Math.toRadians(1)), Math.abs(
                (-1 + crossing.right()) / (2 + crossing.forward())), 1e-12);
    }

    @Test void sliderChangesAllowedDriftButNeverHardcodesAnApparentDistance() {
        var tight = ScopedFlightHybrid.correction(0, 0, 192, 5, 0, 192, 0.25);
        var loose = ScopedFlightHybrid.correction(0, 0, 192, 5, 0, 192, 3.0);
        assertFalse(tight.unchanged());
        assertTrue(loose.unchanged());
        // Solver works on actual world-anchor geometry, not the rendering proxy
        // or the user-selected 102-block apparent-distance variable.
    }

    @Test void independentCameraRotationCannotCauseWorldAnchorMovement() {
        // A camera rotation leaves the camera position and the saved anchor
        // unchanged. Hybrid takes only the SAVED frame's local coordinates.
        var unchangedRelativePosition = ScopedFlightHybrid.correction(
                0, 0, 100, 0, 0, 100, 1.0);
        assertEquals(ScopedFlightHybrid.Correction.ZERO, unchangedRelativePosition);
        assertFalse(ScopedFlightTranslation.safeToFollow(false, 5, 5),
                "Hybrid must not activate outside actual elytra gliding");
        assertFalse(ScopedFlightTranslation.safeToFollow(true, 40, 40),
                "Teleport-size jumps are rejected");
    }

    @Test void safeFailureWithInvalidPositions() {
        assertEquals(ScopedFlightHybrid.Correction.ZERO,
                ScopedFlightHybrid.correction(0, 0, Double.NaN, 1, 1, 2, 1));
        assertEquals(ScopedFlightHybrid.Correction.ZERO,
                ScopedFlightHybrid.correction(0, 0, 0, 1, 1, 2, 1));
        assertEquals(ScopedFlightHybrid.Correction.ZERO,
                ScopedFlightHybrid.correction(0, 0, 100, 1, 1, 100, Double.NaN));
    }
}
