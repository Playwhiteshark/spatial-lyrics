package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class ElytraScaleGuardTest {
    private static final double CREATED_AT = 192.0;
    private static final double APPARENT = 102.0; // actual user setting
    private static final double PROXY = 64.0;      // actual user setting

    /** Reproduces the existing renderer's unclamped apparent-size formula. */
    private static double angularSizeAt(double current, boolean flight) {
        double shrink = Math.min(1.0, PROXY / current);
        double projected = Math.min(current, PROXY);
        double correction = ElytraScaleGuard.approachFactor(flight, current, CREATED_AT);
        return (CREATED_AT / APPARENT) * shrink * correction / projected;
    }

    @Test void groundScopedRenderingUsesExactlyTheOldScaleCalculation() {
        for (double d : new double[]{192, 100, 64, 25, 8, 1}) {
            assertEquals(1.0, ElytraScaleGuard.approachFactor(false, d, CREATED_AT), 0.0);
            assertEquals((CREATED_AT / APPARENT) / d, angularSizeAt(d, false), 1e-12);
        }
    }

    @Test void flightSizeNoLongerBalloonsAsAWorldAnchorApproaches() {
        double creationAngularSize = angularSizeAt(CREATED_AT, true);
        for (double d : new double[]{192, 128, 64, 40, 24, 12, 5, 1}) {
            assertEquals(creationAngularSize, angularSizeAt(d, true), 1e-12,
                    "Angular size must not balloon at distance " + d);
        }
        assertEquals(192.0 / 12.0,
                angularSizeAt(12, false) / creationAngularSize, 1e-10,
                "Original renderer shows a 16x growth when approaching 192 -> 12 blocks");
    }

    @Test void flightAwayFromAnchorRetainsTheNaturalDistanceFalloff() {
        assertEquals(1.0, ElytraScaleGuard.approachFactor(true, 256, CREATED_AT), 0.0);
        assertTrue(angularSizeAt(256, true) < angularSizeAt(CREATED_AT, true));
    }

    @Test void flightStateRemainsLatchedUntilNextLyricAndInputsFailOpen() {
        boolean current = ElytraScaleGuard.activeForLine(false, false);
        assertFalse(current);
        current = ElytraScaleGuard.activeForLine(current, true);
        assertTrue(current);
        assertTrue(ElytraScaleGuard.activeForLine(current, false),
                "Landing must not abruptly restore overlarge current-line scaling");
        assertFalse(ElytraScaleGuard.activeForLine(false, false),
                "Next line starts without flight guard");
        assertEquals(1, ElytraScaleGuard.approachFactor(true, Double.NaN, 192));
        assertEquals(1, ElytraScaleGuard.approachFactor(true, 12, 0));
        assertEquals(1, ElytraScaleGuard.approachFactor(true, Double.POSITIVE_INFINITY, 192));
        assertEquals(1, ElytraScaleGuard.approachFactor(true, -1, 192));
        assertEquals(1, ElytraScaleGuard.approachFactor(false, 12, 192));
    }
}
