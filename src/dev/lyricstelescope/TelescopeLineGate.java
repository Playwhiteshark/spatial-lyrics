package dev.lyricstelescope;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Binds spyglass presentation to the upstream placeAnchor event, not to every
 * frame's isScoping state. Entry points are called by LyricsRendererMixin.
 * Deliberately does NOT replace the upstream lyric timing, animation or Spotify.
 */
public final class TelescopeLineGate {
    private static final LinePresentationState<TelescopeLogic.SpyglassResult> STATE =
            new LinePresentationState<>();

    private TelescopeLineGate() {}

    /** Invoked after Show the Lyrics places a new lyric anchor. */
    public static void newLine() {
        TelescopeLogic.newLine();
        TelescopeElytraPolicy.reset();
        STATE.begin(scoping() && TelescopeSettings.booleanValue("spyglass.enabled"), level());
    }

    /** Invoked before Show the Lyrics renders a frame. */
    public static boolean forceScopedLine() {
        if (!TelescopeSettings.booleanValue("spyglass.lockLinePresentation")) {
            return TelescopeLogic.forceScopedLine();
        }
        return STATE.telescopeLine() && TelescopeSettings.booleanValue("spyglass.enabled")
                && TelescopeSettings.booleanValue("spyglass.forceLineLayout");
    }

    /** Invoked before pushAnchor; keep the previous proxy after lowering spyglass. */
    public static TelescopeLogic.SpyglassResult spyglass(Vec3 camera, Quaternionf orientation,
                                                        Vec3 originalAnchor, float originalScale) {
        Object currentLevel = level();
        boolean currentScope = scoping();
        if (!TelescopeSettings.booleanValue("spyglass.lockLinePresentation")) {
            TelescopeElytraPolicy.beforeSpyglass(camera, currentLevel,
                    currentScope && isFallFlying() && TelescopeSettings.booleanValue("follow.elytraAware"));
            return TelescopeLogic.spyglass(camera, orientation, originalAnchor, originalScale);
        }
        if (!TelescopeSettings.booleanValue("spyglass.enabled")) {
            TelescopeElytraPolicy.reset();
            return null;
        }
        STATE.invalidateIfOtherLevel(currentLevel);
        TelescopeElytraPolicy.beforeSpyglass(camera, currentLevel,
                STATE.telescopeLine() && currentScope && isFallFlying()
                        && TelescopeSettings.booleanValue("follow.elytraAware"));
        return STATE.render(currentScope,
                () -> TelescopeLogic.spyglass(camera, orientation, originalAnchor, originalScale));
    }

    /** World-space telescope lines should not inherit camera follow motion. */
    public static boolean isTelescopeLine() {
        if (!TelescopeSettings.booleanValue("spyglass.enabled")) return false;
        if (TelescopeSettings.booleanValue("spyglass.lockLinePresentation")) return STATE.telescopeLine();
        return scoping();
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

    /** Elytra flight detection uses vanilla's isFallFlying(), not a speed guess. */
    public static boolean isFallFlying() {
        Object player = member(client(), "player");
        if (player == null) return false;
        try {
            Method method = player.getClass().getMethod("isFallFlying");
            return Boolean.TRUE.equals(method.invoke(player));
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }
}
