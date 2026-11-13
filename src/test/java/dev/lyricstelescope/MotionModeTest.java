package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MotionModeTest {
    @Test void flightRegimesAreNotConflated() {
        assertEquals("elytra_flight", MotionMode.classify("creative", true, false, true, false, false, false, false, false));
        assertEquals("creative_flight", MotionMode.classify("creative", false, false, true, false, false, false, false, false));
        assertEquals("spectator_flight", MotionMode.classify("spectator", false, false, true, false, false, false, false, false));
        assertEquals("vehicle", MotionMode.classify("survival", false, true, false, false, false, false, false, false));
        assertEquals("airborne", MotionMode.classify("survival", false, false, false, false, false, false, false, false));
    }
    @Test void statesRemainSeparateFromInputs() {
        assertEquals("grounded", MotionMode.classify("survival", false, false, false, false, false, true, false, false));
        assertEquals("sprinting", MotionMode.classify("survival", false, false, false, false, false, true, true, false));
        assertEquals("swimming", MotionMode.classify("survival", false, false, false, true, true, false, false, false));
    }
}
