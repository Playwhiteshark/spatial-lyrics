package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LyricLightingTest {
    @Test void disabledIsStrictIdentity() {
        for (int value : new int[]{-10, 0, 5, 30, 65, 100, 400})
            assertEquals(value, LyricLighting.gainInput(value, false));
    }
    @Test void enabledBoostsExistingGlowGainInputOnly() {
        assertEquals(65, LyricLighting.gainInput(0, true));
        assertEquals(65, LyricLighting.gainInput(30, true));
        assertEquals(65, LyricLighting.gainInput(65, true));
        assertEquals(80, LyricLighting.gainInput(80, true));
    }
    @Test void upstreamAlreadyPassesFullbright() {
        assertEquals(15728880, LyricLighting.UPSTREAM_FULL_BRIGHT);
    }
}
