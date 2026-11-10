package dev.lyricstelescope;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public final class SpyglassPlacementSourceTest {
    @Test void zeroStillReproducesOriginalCenteredPlacement() {
        for (long i = 0; i < 130; i++) {
            assertTrue(SpyglassPlacement.choose(i, 0).centered());
            assertTrue(SpyglassPlacement.choose(i, -50).centered());
            assertTrue(SpyglassPlacement.choose(i, Double.NaN).centered());
            assertTrue(SpyglassPlacement.choose(i, Double.POSITIVE_INFINITY).centered());
        }
        assertEquals(SpyglassPlacement.choose(17, 100), SpyglassPlacement.choose(17, 999));
    }

    @Test void eachEightLineTestLabCycleCoversAllEightSectors() {
        for (int cycle = 0; cycle < 8; cycle++) {
            int above = 0;
            int below = 0;
            Set<Integer> sectors = new HashSet<>();
            for (int i = 0; i < 8; i++) {
                var p = SpyglassPlacement.choose(cycle * 8L + i, 70);
                double radians = Math.atan2(p.pitchDegrees(), p.yawDegrees());
                int sector = (int) Math.floor((radians + Math.PI * 2) % (Math.PI * 2)
                        / (Math.PI / 4));
                sectors.add(sector);
                if (p.pitchDegrees() > 0) above++;
                if (p.pitchDegrees() < 0) below++;
                double distance = Math.hypot(p.yawDegrees(), p.pitchDegrees());
                assertTrue(distance >= 1.0, "No centres stuck next to the crosshair");
                assertTrue(distance <= 3.0, "Keep within bounded default 70% angular zone");
            }
            assertEquals(8, sectors.size(), "Every Test Lab cycle should cover all octants");
            assertEquals(4, above);
            assertEquals(4, below);
        }
    }

    @Test void previewUsesSameLongRunningGeneratorWithoutRectangularRepeats() {
        Set<SpyglassPlacement.Offset> unique = new HashSet<>();
        for (int i = 0; i < SpyglassPlacement.PREVIEW_SAMPLES; i++) {
            var p = SpyglassPlacement.choose(i, 70);
            unique.add(p);
            assertEquals(p, SpyglassPlacement.choose(i, 70));
            assertTrue(Math.hypot(p.yawDegrees(), p.pitchDegrees()) <= 4 * 0.7);
        }
        assertEquals(64, unique.size());
        assertEquals(SpyglassPlacement.choose(0, 70), SpyglassPlacement.choose(64, 70));
        assertNotEquals(SpyglassPlacement.choose(0, 70), SpyglassPlacement.choose(8, 70),
                "The second eight-line cycle must not repeat the first eight fixed positions");
    }
}
