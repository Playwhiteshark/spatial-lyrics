package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

public class SpyglassPlacementSourceTest {
    // 0.1.9 changes pitch only. These established 0.1.8 yaw offsets are
    // deliberately pinned so horizontal placement cannot regress unnoticed.
    private static final float[] EXISTING_YAW = {
        -1.65f, 1.75f, -0.95f, 1.90f, 0.85f, -1.90f, 1.40f, -0.65f
    };

    @Test void zeroIsExactLegacyCentreAndInputsAreClamped() {
        for (long i = 0; i < 32; i++) {
            assertTrue(SpyglassPlacement.choose(i, 0).centered());
            assertTrue(SpyglassPlacement.choose(i, -10).centered());
            assertTrue(SpyglassPlacement.choose(i, Double.NaN).centered());
            assertTrue(SpyglassPlacement.choose(i, Double.POSITIVE_INFINITY).centered());
            assertEquals(SpyglassPlacement.choose(i, 100),
                         SpyglassPlacement.choose(i, 1000));
        }
    }

    @Test void oneEightLineTestLabCycleCoversBothVerticalBands() {
        int upper = 0;
        int lower = 0;
        Set<Float> distinctPitches = new HashSet<>();
        for (int i = 0; i < 8; i++) {
            var position = SpyglassPlacement.choose(i, 70);
            assertEquals(EXISTING_YAW[i] * 0.70, position.yawDegrees(), 0.0001,
                         "Horizontal positions must stay identical to v0.1.8");
            assertTrue(Math.abs(position.pitchDegrees()) >= 0.76f,
                       "No lyric should start in the previous near-centre vertical band");
            assertTrue(Math.abs(position.pitchDegrees()) <= 1.44f,
                       "Variety at the usual 70% remains inside a conservative spyglass offset");
            assertFalse(position.centered());
            if (position.pitchDegrees() < 0) lower++; else upper++;
            if (i > 0) {
                assertTrue(position.pitchDegrees() * SpyglassPlacement.choose(i - 1, 70).pitchDegrees() < 0,
                           "The fast eight-line test stream should alternate upper/lower");
            }
            distinctPitches.add(position.pitchDegrees());
        }
        assertEquals(4, upper);
        assertEquals(4, lower);
        assertEquals(8, distinctPitches.size(), "Each sample lyric gets a distinct vertical offset");
    }

    @Test void choiceRemainsOneStableBoundedOffsetPerLyric() {
        for (long i = 0; i < 32; i++) {
            var position = SpyglassPlacement.choose(i, 70);
            assertEquals(position, SpyglassPlacement.choose(i, 70));
            assertEquals(position, SpyglassPlacement.choose(i + 8, 70));
            assertTrue(Math.abs(position.yawDegrees()) <= 1.90f);
            assertTrue(Math.abs(SpyglassPlacement.choose(i, 100).pitchDegrees()) <= 2.05f);
        }
    }
}
