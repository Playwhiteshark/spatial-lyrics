package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

/** On-foot intensity is a fraction OF original Anchor Follow, not an override. */
public final class NormalMovementFollowTest {
    private static double strength(double speed, double start, double intensityPercent) {
        return NormalMovementFollow.effectiveFollow(speed, start, intensityPercent);
    }

    private static double effective(double speed, double start, double intensityPercent,
                                    double originalAnchorFollow) {
        return Math.min(1.0, originalAnchorFollow) * strength(speed, start, intensityPercent);
    }

    @Test void hundredPercentIntensityMeansHundredPercentOfMasterCeiling() {
        assertEquals(1.0, strength(5.6, 4, 100), 0.0);
        assertEquals(0.8, effective(5.6, 4, 100, 0.8), 1e-12);
        assertEquals(0.4, effective(5.6, 4, 50, 0.8), 1e-12);
        assertEquals(0.24, effective(5.6, 4, 30, 0.8), 1e-12);
        assertEquals(0.0, effective(5.6, 4, 0, 0.8), 1e-12);
        assertEquals(0.35, effective(5.6, 4, 100, 0.35), 1e-12);
        assertEquals(0.0, effective(5.6, 4, 100, 0.0), 1e-12);
        assertTrue(effective(5.6, 4, 100, 0.8) <= 0.8);
    }

    @Test void walkingAlsoReachesTheSameMasterCapWithLowerThreshold() {
        assertEquals(0.8, effective(4.3, 3.0, 100, 0.8), 0);
        assertEquals(0.4, effective(4.3, 3.0, 50, 0.8), 0);
        assertTrue(effective(4.3, 4.0, 100, 0.8) > 0);
        assertTrue(effective(4.3, 4.0, 100, 0.8) < 0.8);
    }

    @Test void stationaryAndBelowThresholdRemainWorldAnchored() {
        for (double speed : new double[]{0, 1, 2.5, 3.99, 4.0}) {
            assertEquals(0, effective(speed, 4, 100, 0.8), 0);
            assertEquals(0, effective(speed, 4, 30, 0.8), 0);
        }
    }

    @Test void rampIsSmoothMonotonicAndCannotExceedMaster() {
        double prev = 0;
        for (int step = 0; step <= 100; step++) {
            double speed = 4 + step * 0.01;
            double value = effective(speed, 4, 100, 0.8);
            assertTrue(value >= prev - 1e-12, "No sudden drop while accelerating");
            assertTrue(value >= 0 && value <= 0.8 + 1e-12);
            prev = value;
        }
        assertEquals(0, effective(4, 4, 100, 0.8), 0);
        assertEquals(0.8, effective(5, 4, 100, 0.8), 0);
        assertEquals(0.8, effective(20, 4, 100, 0.8), 0);
    }

    @Test void intensityBoundsAndInvalidSpeedsFailSafe() {
        assertEquals(1, strength(5.6, 4, 200), 0);
        assertEquals(0, strength(5.6, 4, -300), 0);
        assertEquals(0, strength(Double.NaN, 4, 100), 0);
        assertEquals(0, strength(5.6, Double.NaN, 100), 0);
        assertEquals(0, strength(5.6, 4, Double.POSITIVE_INFINITY), 0);
    }

    @Test void elytraAndOriginalFollowConfigAreNotPatchedByNewIntensity() throws Exception {
        String source = Files.readString(Path.of(
                "src/main/java/dev/lyricstelescope/mixin/LyricsRendererMixin.java"));
        assertTrue(source.contains("player.isFallFlying()"));
        assertTrue(source.contains("player.isScoping()"));
        assertTrue(source.contains("player.isPassenger()"));
        assertTrue(source.contains("normal.earlyFollowEnabled"));
        assertTrue(source.contains("normal.followIntensityPercent"));
        assertFalse(source.contains("@Redirect"), "Independent cap override is deferred");
        assertFalse(source.contains("spatial$effectiveOnFootFollowCap"),
                "Must not intercept upstream Anchor Follow for this release");
        assertFalse(source.contains("config.anchorFollow3D ="),
                "Do not mutate upstream config");
        assertFalse(source.contains("worldAnchor = worldAnchor.add("),
                "Do not move world anchor in a second follow system");
    }
}
