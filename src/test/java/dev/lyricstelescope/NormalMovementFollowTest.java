package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pure numerical acceptance for the original mod's widened follow activation. */
public final class NormalMovementFollowTest {
    private static double original(double speed) {
        return Math.max(0.0, Math.min(1.0, (speed - 7.0) / 13.0));
    }

    @Test void walkingBelowFourBlocksPerSecondDoesNotShiftLyrics() {
        for (double speed : new double[]{0, 1, 3.2, 3.99, 4.0}) {
            assertEquals(original(speed),
                    NormalMovementFollow.widenActivation(speed, original(speed), 4.0), 0);
        }
    }

    @Test void sprintingAndSprintJumpingGainSomeOfOriginalCameraFollow() {
        double sprint = NormalMovementFollow.widenActivation(5.6, original(5.6), 4.0);
        double sprintJump = NormalMovementFollow.widenActivation(7.0, original(7.0), 4.0);
        assertEquals(0.19, sprint, 1e-12);
        assertTrue(sprintJump > sprint);
        assertTrue(sprintJump < 1);
        // Original 80% Anchor Follow remains a separate multiplier.
        assertEquals(0.152, sprint * 0.8, 1e-12);
        assertEquals(0.271875, sprintJump * 0.8, 1e-12);
    }

    @Test void curveIsMonotonicAndMatchesOriginalAtFastFlightSpeed() {
        double previous = 0;
        for (int i=0; i<=200; i++) {
            double speed = i / 10.0;
            double widened = NormalMovementFollow.widenActivation(speed, original(speed), 4.0);
            assertTrue(widened + 1e-12 >= original(speed));
            assertTrue(widened + 1e-12 >= previous, "Should not drop while accelerating");
            assertTrue(widened >= 0 && widened <= 1);
            previous = widened;
        }
        for (double speed : new double[]{20, 30, 55, 100}) {
            assertEquals(original(speed),
                    NormalMovementFollow.widenActivation(speed, original(speed), 4.0), 0,
                    "Original high-speed elytra strength is untouched");
        }
    }

    @Test void activationThresholdCanBeAdjustedWithoutChangingFullStrength() {
        double fasterStart = NormalMovementFollow.widenActivation(5.6, 0, 5.5);
        double earlierStart = NormalMovementFollow.widenActivation(5.6, 0, 3.0);
        assertTrue(earlierStart > fasterStart);
        for (double threshold : new double[]{2.0, 3.5, 4.0, 5.0, 7.0}) {
            assertEquals(0,
                    NormalMovementFollow.widenActivation(threshold, 0, threshold), 0);
            assertEquals(1,
                    NormalMovementFollow.widenActivation(20, 1, threshold), 0);
        }
    }

    @Test void unusualInputsFailToOriginalUnmodified() {
        assertEquals(0.3, NormalMovementFollow.widenActivation(Double.NaN, 0.3, 4), 0);
        assertEquals(0.3, NormalMovementFollow.widenActivation(6, 0.3, Double.NaN), 0);
        assertEquals(0.3, NormalMovementFollow.widenActivation(6, 0.3, -5), 0);
        assertEquals(0.3, NormalMovementFollow.widenActivation(6, 0.3, 21), 0);
        assertEquals(0.3, NormalMovementFollow.widenActivation(6, 0.3, 4 + Double.POSITIVE_INFINITY), 0);
    }
}
