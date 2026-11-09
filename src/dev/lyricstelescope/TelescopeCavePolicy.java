package dev.lyricstelescope;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Keeps cave/forest rescue independent from spyglass. The original renderer
 * overwrites anchorPlacedDistance after placeAnchor() returns; CaveScaleMixin
 * restores a successful rescue's chosen distance before anchorScale is computed.
 */
public final class TelescopeCavePolicy {
    private static double pendingScaleDistance = Double.NaN;
    private TelescopeCavePolicy() { }

    public static TelescopeLogic.CaveResult caveRescue(Vec3 camera, Quaternionf orientation, Vec3 original) {
        pendingScaleDistance = Double.NaN;
        TelescopeLogic.CaveResult selected = TelescopeLogic.caveRescue(camera, orientation, original);
        if (selected == null) return null;
        if (!isSafeDistance(selected.distance(), TelescopeSettings.numberValue("caves.minimumDistanceBlocks"))) return null;
        pendingScaleDistance = selected.distance();
        return selected;
    }

    public static boolean isSafeDistance(double actual, double minimum) {
        return Double.isFinite(actual) && Double.isFinite(minimum) && actual >= Math.max(2.0, minimum);
    }

    public static double afterOriginalDistanceWrite(double oldDistance) {
        double chosen = pendingScaleDistance;
        pendingScaleDistance = Double.NaN;
        return Double.isFinite(chosen) ? chosen : oldDistance;
    }
}
