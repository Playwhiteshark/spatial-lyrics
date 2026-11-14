package dev.lyricstelescope;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LyricLightingTest {
    @Test void offPreservesActualUpstreamArgument() {
        for (int value : new int[]{0,1,200,15728880,Integer.MAX_VALUE})
            assertEquals(value, LyricLighting.mark(value,false));
    }
    @Test void onUsesDistinguishableOutOfRangeUv2() {
        assertEquals(0x00F800F8, LyricLighting.mark(0x00F000F0,true));
        int value=LyricLighting.UNLIT_SENTINEL_LIGHT;
        assertTrue((value & 0xffff) > 240);
        assertTrue(((value >> 16) & 0xffff) > 240);
        assertEquals(15728880,LyricLighting.ORIGINAL_FULLBRIGHT);
    }
}
