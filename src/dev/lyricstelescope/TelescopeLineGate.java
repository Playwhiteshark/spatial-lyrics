package dev.lyricstelescope;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Focused v0.1.5 gate for the original author-created add-on renderer Mixin.
 * Per-line spyglass transition lock is retained from v0.1.2.
 * Old forced-LINES, depth and cave effects are intentionally no-op, even if
 * user-owned legacy config files contain their old enabled flags.
 */
public final class TelescopeLineGate {
    private static final LinePresentationState<TelescopeLogic.SpyglassResult> STATE =
            new LinePresentationState<>();

    private TelescopeLineGate() {}

    public static void newLine() {
        TelescopeLogic.newLine();
        STATE.begin(scoping() && TelescopeSettings.booleanValue("spyglass.enabled"), level());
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
                                                        Vec3 originalAnchor, float originalScale) {
        if (!TelescopeSettings.booleanValue("spyglass.lockLinePresentation")) {
            return TelescopeLogic.spyglass(camera, orientation, originalAnchor, originalScale);
        }
        if (!TelescopeSettings.booleanValue("spyglass.enabled")) return null;
        STATE.invalidateIfOtherLevel(level());
        return STATE.render(scoping(),
                () -> TelescopeLogic.spyglass(camera, orientation, originalAnchor, originalScale));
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
