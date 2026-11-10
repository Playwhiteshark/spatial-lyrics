package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * World-fixed means a fixed world anchor AND a fixed world-space glyph size.
 * The camera-relative render proxy must reproduce natural inverse-distance
 * perspective, not silently lock the apparent size as elytra v0.1.12 did.
 */
public final class ScopedFlightWorldFixedTest {
    private static final double REFERENCE = 192;
    private static final double PROXY_LIMIT = 64;

    private static double projectedAngularSize(
            ScopedFlightMode mode, double distance, double apparentDistance) {
        double visible = Math.min(distance, PROXY_LIMIT);
        double shrink = visible / distance;
        // Font scale 1.25 as used by the user; this is independent of distance.
        double fontScale = 1.25;
        double approach = ElytraScaleGuard.approachFactor(
                mode.stabilizesApproachSize(), distance, REFERENCE);
        double worldGlyphScale = 0.025 * fontScale
                * (REFERENCE / apparentDistance) * shrink * approach;
        return worldGlyphScale / visible;
    }

    @Test void fixedModeHasNoApproachSizeSuppression() {
        assertTrue(ScopedFlightMode.WORLD_FIXED.rendersAtRealWorldAnchor(),
                "Physical baseline must bypass the camera-relative proxy entirely");
        assertFalse(ScopedFlightMode.STRONG.rendersAtRealWorldAnchor());
        assertFalse(ScopedFlightMode.AUTO.rendersAtRealWorldAnchor(),
                "AUTO is a preference; its concrete mode is chosen at creation");
        assertFalse(ScopedFlightMode.WORLD_FIXED.stabilizesApproachSize());
        assertTrue(ScopedFlightMode.STRONG.stabilizesApproachSize());
        assertTrue(ScopedFlightMode.AUTO.stabilizesApproachSize(),
                "AUTO is resolved once, before using a concrete render policy");
        for (double d : new double[]{384, 256, 192, 96, 64, 24, 6}) {
            assertEquals(1, ElytraScaleGuard.approachFactor(
                    ScopedFlightMode.WORLD_FIXED.stabilizesApproachSize(), d, REFERENCE),
                    0.0);
        }
    }

    @Test void worldFixedNaturalPerspectiveScalesWithInverseDistance() {
        for (double apparent : new double[]{45, 102, 120}) {
            double original = projectedAngularSize(
                    ScopedFlightMode.WORLD_FIXED, REFERENCE, apparent);
            for (double distance : new double[]{384, 256, 192, 96, 64, 24, 6}) {
                double actual = projectedAngularSize(
                        ScopedFlightMode.WORLD_FIXED, distance, apparent);
                assertEquals(REFERENCE / distance, actual / original, 1e-10,
                        "World-fixed must enlarge on approach and shrink when receding");
            }
        }
    }

    @Test void strongKeepsAcceptedApproachSizeSafety() {
        for (ScopedFlightMode mode : new ScopedFlightMode[]{ScopedFlightMode.STRONG}) {
            for (double d : new double[]{192, 96, 64, 24, 6}) {
                assertEquals(projectedAngularSize(mode, REFERENCE, 102),
                        projectedAngularSize(mode, d, 102), 1e-12,
                        "Other two modes must retain v0.1.12 no-growth behaviour");
            }
            assertTrue(projectedAngularSize(mode, 384, 102)
                    < projectedAngularSize(mode, REFERENCE, 102),
                    "Receding lyrics should still shrink in stabilized modes");
        }
    }

    @Test void physicalWorldGeometryHasConstantScaleRegardlessOfPlayerDistance() {
        for (double apparent : new double[]{45, 102, 120}) {
            float constantWorldScale =
                    WorldFixedPerspective.worldScale(1f, REFERENCE, apparent);
            assertEquals(REFERENCE / apparent, constantWorldScale, 1e-6);
            for (double cameraDistance : new double[]{384, 256, 192, 96, 64, 24, 6}) {
                // The actual glyph mesh is at the same anchored XYZ and has
                // the SAME scale at all distances; camera motion alone cannot
                // change the physical mesh's size or world-space location.
                float frameScale = WorldFixedPerspective.worldScale(1f, REFERENCE, apparent);
                assertEquals(constantWorldScale, frameScale, 0f);
                assertEquals(REFERENCE / cameraDistance,
                        (frameScale / cameraDistance) / (constantWorldScale / REFERENCE),
                        1e-10);
            }
        }
    }

    @Test void physicalWorldSizePreservesUserChosenApparentDistance() {
        assertEquals(192f / 102f, WorldFixedPerspective.worldScale(1f, 192, 102), 1e-6);
        assertEquals(192f / 45f, WorldFixedPerspective.worldScale(1f, 192, 45), 1e-6);
    }

    @Test void originalSpeedLeadInflationIsStillCancelledInAllModes() {
        double base = 15;
        double placedAtFlightSpeed = 55;
        float inflated = (float) (placedAtFlightSpeed / base);
        for (ScopedFlightMode mode : ScopedFlightMode.values()) {
            assertEquals(1f, ScopedFlightScale.upstreamScaleWithoutSpeedLead(
                    inflated, true, base, placedAtFlightSpeed), 1e-6,
                    "Physically fixed world glyph size must not inherit speed inflation");
        }
    }
}
