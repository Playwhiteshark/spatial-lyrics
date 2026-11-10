package dev.lyricstelescope;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** One-time flight-mode choice with no camera rotation input or live drift wall. */
public final class ScopedFlightAutoSelectorTest {
    private static ScopedFlightMode automatic(double dx,double dy,double dz,
                                              double vx,double vy,double vz) {
        return ScopedFlightAutoSelector.choose(ScopedFlightMode.AUTO,dx,dy,dz,vx,vy,vz);
    }

    @Test void manualModesPassThroughWithoutBeingReinterpreted() {
        assertEquals(ScopedFlightMode.STRONG,ScopedFlightAutoSelector.choose(
                ScopedFlightMode.STRONG,0,0,512,0,0,0));
        assertEquals(ScopedFlightMode.WORLD_FIXED,ScopedFlightAutoSelector.choose(
                ScopedFlightMode.WORLD_FIXED,0,0,8,30,0,0));
    }

    @Test void farSkyWithSlowOrLongitudinalFlightStaysWorldFixed() {
        assertEquals(ScopedFlightMode.WORLD_FIXED, automatic(0,0,384,0,0,0));
        assertEquals(ScopedFlightMode.WORLD_FIXED, automatic(0,0,384,0,0,30));
        assertEquals(ScopedFlightMode.WORLD_FIXED, automatic(0,0,512,25,0,0));
    }

    @Test void nearGroundOrFastSidewaysFlightSelectsStrongExactlyOnce() {
        assertEquals(ScopedFlightMode.STRONG, automatic(0,-12,0,0,-30,0));
        assertEquals(ScopedFlightMode.STRONG, automatic(0,0,15,25,0,0));
        assertEquals(ScopedFlightMode.STRONG, automatic(0,0,192,30,0,0));
        assertEquals(ScopedFlightMode.STRONG, automatic(0,0,384,50,0,0));
    }

    @Test void itUsesActualThreeAxisVelocityIncludingFlyingUpAndDown() {
        assertEquals(ScopedFlightMode.STRONG, automatic(0,80,0,0,55,0),
                "Rapid approach to a nearby ceiling/anchor");
        assertEquals(ScopedFlightMode.STRONG, automatic(0,-18,0,0,-12,0),
                "Descending towards nearby ground");
        assertEquals(ScopedFlightMode.WORLD_FIXED, automatic(0,-384,0,0,-20,0),
                "Far ground may safely remain physically anchored");
    }

    @Test void noRotationInputMeansTurningViewCannotSwitchAnExistingLine() {
        assertEquals(ScopedFlightMode.WORLD_FIXED,automatic(0,0,384,0,0,25));
        // The selected result is retained by TelescopeLogic for the line.
        // There are no per-frame angles in this interface, and it is only
        // called when currentLyricAnchor is created, not while it drifts.
        assertEquals(ScopedFlightMode.AUTO,ScopedFlightMode.fromProperty("HYBRID"),
                "A saved legacy Hybrid choice becomes one-shot Automatic");
        assertEquals(ScopedFlightMode.STRONG,ScopedFlightMode.AUTO.next());
        assertEquals(ScopedFlightMode.WORLD_FIXED,ScopedFlightMode.STRONG.next());
        assertEquals(ScopedFlightMode.AUTO,ScopedFlightMode.WORLD_FIXED.next());
    }

    @Test void invalidMotionFallsBackToStrongAndNeverBlendsModes() {
        assertEquals(ScopedFlightMode.STRONG, automatic(0,0,0,0,0,0));
        assertEquals(ScopedFlightMode.STRONG, automatic(0,0,300,Double.NaN,0,0));
        assertEquals(ScopedFlightMode.STRONG, automatic(0,0,300,Double.POSITIVE_INFINITY,0,0));
        assertEquals(ScopedFlightMode.STRONG, automatic(Double.NaN,0,300,0,0,0));
        assertNotEquals(ScopedFlightMode.AUTO, automatic(0,0,384,20,0,0));
    }
}
