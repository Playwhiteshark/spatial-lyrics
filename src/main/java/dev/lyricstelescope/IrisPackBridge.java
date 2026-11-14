package dev.lyricstelescope;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Explicitly VERSION-PINNED Iris 26.3 integration. IrisApiConfig exposes
 * enable/reload, but no stable setShaderPack(name) API. We therefore only
 * invoke Iris's own config setter on a direct user action, then use IrisApi
 * to save/reload and verify the *loaded* pack. Fail-closed with rollback.
 *
 * No mutation of iris.properties on disk, no private fields, and no global
 * world/gameplay render pipeline mapping.
 */
public final class IrisPackBridge {
    private IrisPackBridge() {}

    private static boolean available() {
        return FabricLoader.getInstance().isModLoaded("iris");
    }

    private static Object irisConfig() throws Exception {
        return Class.forName("net.irisshaders.iris.Iris")
                .getMethod("getIrisConfig").invoke(null);
    }

    private static Object irisApi() throws Exception {
        return Class.forName("net.irisshaders.iris.api.v0.IrisApi")
                .getMethod("getInstance").invoke(null);
    }

    private static boolean shadersActive() {
        if (!available()) return false;
        try {
            Object api=irisApi();
            return Boolean.TRUE.equals(api.getClass().getMethod("isShaderPackInUse").invoke(api));
        } catch (Exception | LinkageError ignored) {
            return false;
        }
    }

    /** Actual loaded pack, not merely requested config name: avoids GPU-failure false positives. */
    public static String activePackName() {
        if (!shadersActive()) return "";
        try {
            Class<?> iris=Class.forName("net.irisshaders.iris.Iris");
            if (Boolean.TRUE.equals(iris.getMethod("isFallback").invoke(null))) return "";
            Object loaded=iris.getMethod("getCurrentPackName").invoke(null);
            Object configured=irisConfig().getClass().getMethod("getShaderPackName").invoke(irisConfig());
            String selected=configured instanceof Optional<?> o ? o.map(Object::toString).orElse("") : "";
            String actual=loaded instanceof String v ? v : "";
            return actual.equals(selected) ? actual : "";
        } catch (Exception | LinkageError ignored) {
            return "";
        }
    }

    public static boolean activePackIs(String name) {
        return name!=null && !name.isBlank() && name.equals(activePackName());
    }

    private static String selectedName(Object conf) throws Exception {
        Object value=conf.getClass().getMethod("getShaderPackName").invoke(conf);
        if (value instanceof Optional<?> maybe)
            return maybe.map(Object::toString).orElse("");
        throw new IOException("Iris selected pack interface changed");
    }

    /**
     * Select/reload via Iris's own internal selection path (26.3); never write
     * iris.properties directly. All calls must run on Minecraft client thread.
     * On any failure, restore original configuration and reload, and propagate
     * the error for the in-game UI; do not claim a successful switch.
     */
    public static void switchTo(String name) throws IOException {
        if (!available()) throw new IOException("Iris is not installed");
        if (name==null || name.isBlank() || name.contains("/") || name.indexOf((char)92)>=0)
            throw new IOException("Invalid shaderpack filename");
        Object conf=null;
        String before=null;
        try {
            conf=irisConfig();
            before=selectedName(conf);
            Method set=conf.getClass().getMethod("setShaderPackName",String.class);
            set.invoke(conf,name);
            applyAndReload();
            if (!activePackIs(name)) throw new IOException("Iris failed to load selected pack");
        } catch (Exception | LinkageError error) {
            if (conf!=null && before!=null) {
                try {
                    conf.getClass().getMethod("setShaderPackName",String.class).invoke(conf,before);
                    applyAndReload();
                } catch (Exception | LinkageError rollbackFailure) {
                    throw new IOException("Iris switch failed; automatic rollback also failed. Use Iris shader selection.", rollbackFailure);
                }
            }
            throw new IOException("Could not activate shaderpack: "+error.getClass().getSimpleName(),error);
        }
    }

    private static void applyAndReload() throws Exception {
        Object api=irisApi();
        Object config=api.getClass().getMethod("getConfig").invoke(api);
        // This is the public IrisApiConfig API; applies shader selection and
        // handles saving and reload, just like the Iris shader selection UI.
        config.getClass().getMethod("setShadersEnabledAndApply",boolean.class)
                .invoke(config,true);
    }
}
