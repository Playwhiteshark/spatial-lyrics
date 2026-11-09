package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SpyglassPlacementSourceTest {
    @Test void remainsBoundedAndHasExactZeroFallback() {
        for (long i = 0; i < 32; i++) {
            assertTrue(SpyglassPlacement.choose(i, 0).centered());
            var offset = SpyglassPlacement.choose(i, 70);
            assertFalse(offset.centered());
            assertEquals(offset, SpyglassPlacement.choose(i, 70));
            assertTrue(Math.abs(offset.yawDegrees()) <= 1.9);
            assertTrue(Math.abs(offset.pitchDegrees()) <= 1.05);
        }
    }
}
