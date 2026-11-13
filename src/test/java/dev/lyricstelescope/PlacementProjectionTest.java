package dev.lyricstelescope;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlacementProjectionTest {
    private static final Vec3 ORIGIN = new Vec3(0,0,0);
    private static final Quaternionf ID = new Quaternionf();
    @Test void forwardProjectsToCenter() {
        var p = PlacementProjection.project(ORIGIN, ID,new Vec3(0,0,-10),70,16.0/9);
        assertTrue(p.valid());
        assertTrue(p.centerInFrustum());
        assertEquals(0,p.screenX(),1e-5);
        assertEquals(0,p.screenY(),1e-5);
        assertEquals(10,p.depth(),1e-5);
    }
    @Test void behindAndOutsideAreDifferent() {
        var back = PlacementProjection.project(ORIGIN,ID,new Vec3(0,0,5),70,1);
        assertFalse(back.centerInFrustum());
        assertFalse(back.inFront());
        var right = PlacementProjection.project(ORIGIN,ID,new Vec3(50,0,-10),70,1);
        assertTrue(right.inFront());
        assertFalse(right.centerInFrustum());
    }
    @Test void noKnownActualFovNeverClaimsVisible() {
        var p=PlacementProjection.project(ORIGIN,ID,new Vec3(0,0,-10),Double.NaN,1);
        assertFalse(p.valid());
        assertFalse(p.centerInFrustum());
    }
    @Test void shadowAnchorsRemainInWorldAfterCameraMoves() {
        Vec3 candidate=PlacementProjection.candidate(ORIGIN,ID,20,18,0);
        var initial=PlacementProjection.project(ORIGIN,ID,candidate,70,1);
        var moved=PlacementProjection.project(new Vec3(10,0,0),ID,candidate,70,1);
        assertNotEquals(initial.screenX(), moved.screenX());
    }
}
