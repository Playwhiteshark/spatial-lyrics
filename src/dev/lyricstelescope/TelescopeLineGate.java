package dev.lyricstelescope;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * V0.1.2 experimental gate for the inherited author-created renderer mixin.
 * Binds presentation to the current upstream placeAnchor event.
 * Does not redistribute or replace Show the Lyrics code.
 */
public final class TelescopeLineGate {
    private static final LinePresentationState<TelescopeLogic.SpyglassResult> STATE =
            new LinePresentationState<>();

    private TelescopeLineGate() {}

    public static void newLine() {
        TelescopeLogic.newLine();
        STATE.begin(scoping() && TelescopeSettings.booleanValue("spyglass.enabled"), level());
    }

    public static boolean forceScopedLine() {
        if (!TelescopeSettings.booleanValue("spyglass.lockLinePresentation")) {
            return TelescopeLogic.forceScopedLine();
        }
        return STATE.telescopeLine() && TelescopeSettings.booleanValue("spyglass.enabled")
                && TelescopeSettings.booleanValue("spyglass.forceLineLayout");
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
