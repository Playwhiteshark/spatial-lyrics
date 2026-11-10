package dev.lyricstelescope;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Focused v0.1.6 gate for the original author-created add-on renderer Mixin.
 * Per-line spyglass transition lock is retained from v0.1.2.
 * Old forced-LINES, depth and cave effects are intentionally no-op, even if
 * user-owned legacy config files contain their old enabled flags.
 */
public final class TelescopeLineGate {
    private static final LinePresentationState<TelescopeLogic.SpyglassResult> STATE =
            new LinePresentationState<>();
    private static long scopedLyricCount;
    private static SpyglassPlacement.Offset currentOffset = new SpyglassPlacement.Offset(0f, 0f);

    private TelescopeLineGate() {}

    public static void newLine() {
        TelescopeLogic.newLine();
        boolean scoped = scoping() && TelescopeSettings.booleanValue("spyglass.enabled");
        STATE.begin(scoped, level());
        if (scoped) {
            currentOffset = SpyglassPlacement.choose(scopedLyricCount++,
                    TelescopeSettings.numberValue("spyglass.positionVarietyPercent"));
        } else {
            currentOffset = new SpyglassPlacement.Offset(0f, 0f);
        }
    }

    /** Never replace original SCATTER layout with LINES. */
    public static boolean forceScopedLine() { return false; }

    /** Original Show the Lyrics owns See Through Walls and depth behaviour. */
    public static boolean enforceDepth() { return false; }

    /** Experimental cave/forest repositioning excluded from this baseline. */
    public static TelescopeLogic.CaveResult caveRescue(Vec3 camera, Quaternionf orientation, Vec3 originalAnchor) {
        return null;
    }

    public static TelescopeLogic.SpyglassResult spyglass(Vec3 camera, Quaternionf orientation,
                                                        Vec3 originalAnchor, float originalScale,
                                                        double originalConfiguredDistance,
                                                        double originalPlacedDistance) {
        // Only the original direction of the ray changes, at newLine(). The
        // original TelescopeLogic caches the resulting WORLD anchor and retains
        // its proxy distance, surface raycast, size, and shader rendering.
        SpyglassPlacement.Offset offset = currentOffset;
        Quaternionf placementOrientation = orientation;
        if (orientation != null && !offset.centered()) {
            placementOrientation = new Quaternionf().set(orientation)
                    .rotateY((float) Math.toRadians(offset.yawDegrees()))
                    .rotateX((float) Math.toRadians(offset.pitchDegrees()));
        }
        if (!TelescopeSettings.booleanValue("spyglass.lockLinePresentation")) {
            return TelescopeLogic.spyglass(camera, placementOrientation, originalAnchor, originalScale,
                    originalConfiguredDistance, originalPlacedDistance);
        }
        if (!TelescopeSettings.booleanValue("spyglass.enabled")) return null;
        STATE.invalidateIfOtherLevel(level());
        final Quaternionf fixedOrientation = placementOrientation;
        return STATE.render(scoping(),
                () -> TelescopeLogic.spyglass(camera, fixedOrientation, originalAnchor, originalScale,
                        originalConfiguredDistance, originalPlacedDistance));
    }

    private static Object client() {
        try {
            Class<?> minecraft = Class.forName("net.minecraft.client.Minecraft");
            return minecraft.getMethod("getInstance").invoke(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }
    private static Object member(Object obj, String name) {
        if (obj == null) return null;
        try {
            Field f = obj.getClass().getField(name);
            return f.get(obj);
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }
    private static boolean scoping() {
        Object player = member(client(), "player");
        if (player == null) return false;
        try {
            Method m = player.getClass().getMethod("isScoping");
            return Boolean.TRUE.equals(m.invoke(player));
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }
    private static Object level() { return member(client(), "level"); }
}
