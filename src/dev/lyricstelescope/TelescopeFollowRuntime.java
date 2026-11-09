package dev.lyricstelescope;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * At walking speed the original renderer gates following on anchorFollow3D>0
 * and then multiplies by that value. Temporarily make its master value 1,
 * allowing our selected on-foot 20% to actually mean 20%. Restore on RETURN.
 * At high speeds, the original user's follow value remains untouched.
 */
public final class TelescopeFollowRuntime {
    private static Method getConfig;
    private static Field originalFollow;
    private static Object modifiedConfig;
    private static double previousFollow;
    private TelescopeFollowRuntime() { }

    public static boolean needsIndependentLowSpeed(double speed, boolean enabled, boolean telescope, boolean elytra) {
        return enabled && !telescope && !elytra && Double.isFinite(speed) && speed >= 1.8 && speed < 7.0;
    }

    public static void beginFrame(double speed, boolean elytra) {
        // Defensive restore if an earlier render was interrupted.
        endFrame();
        if (!needsIndependentLowSpeed(speed, TelescopeSettings.booleanValue("follow.onFoot.enabled"),
                TelescopeLineGate.isTelescopeLine(), elytra)) return;
        try {
            if (getConfig == null || originalFollow == null) {
                Class<?> configClass = Class.forName("com.showthelyrics.config.LyricsConfig");
                getConfig = configClass.getMethod("getInstance");
                originalFollow = configClass.getField("anchorFollow3D");
            }
            Object config = getConfig.invoke(null);
            if (config == null) return;
            double value = originalFollow.getDouble(config);
            if (!Double.isFinite(value)) return;
            if (value != 1.0) {
                previousFollow = value;
                modifiedConfig = config;
                originalFollow.setDouble(config, 1.0);
            }
        } catch (ReflectiveOperationException | LinkageError | SecurityException e) {
            modifiedConfig = null;
        }
    }

    public static void endFrame() {
        if (modifiedConfig == null) return;
        try {
            originalFollow.setDouble(modifiedConfig, previousFollow);
        } catch (ReflectiveOperationException | SecurityException ignored) { }
        finally { modifiedConfig = null; }
    }
}
