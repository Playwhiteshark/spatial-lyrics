package dev.lyricstelescope;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Original See Through Walls wins over the optional add-on depth override. */
public final class TelescopeDepthPolicy {
    private TelescopeDepthPolicy() { }

    public static boolean shouldForceDepth(boolean addonDepth, boolean upstreamSeeThroughWalls) {
        return addonDepth && !upstreamSeeThroughWalls;
    }

    /** Called by the patched legacy LyricsRendererMixin before original seeThrough(). */
    public static boolean enforceDepth() {
        if (!TelescopeLogic.enforceDepth()) return false;
        try {
            Class<?> cls = Class.forName("com.showthelyrics.config.LyricsConfig");
            Method getter = cls.getMethod("getInstance");
            Object cfg = getter.invoke(null);
            if (cfg == null) return false;
            Field original = cls.getField("seeThroughWalls3D");
            return shouldForceDepth(true, original.getBoolean(cfg));
        } catch (ReflectiveOperationException | LinkageError | SecurityException e) {
            return false;
        }
    }
}
