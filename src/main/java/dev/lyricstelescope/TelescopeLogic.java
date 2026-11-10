package dev.lyricstelescope;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * First-party replacement for the 0.1.0 add-on's compiled TelescopeLogic.
 * Preserves active v0.1.7 sky/surface raycast, world anchoring, creation-camera
 * scale, render proxy and distance settings; the original Show the Lyrics
 * renderer still owns timing and glyphs.
 */
public final class TelescopeLogic {
    public record SpyglassResult(Vec3 proxy, float scale) {}
    // Inert ABI for the old gate; cave rescue remains intentionally disabled.
    public record CaveResult(Vec3 anchor, double distance) {}

    private static Vec3 currentLyricAnchor;
    private static Vec3 creationCamera;
    private static Object previousLevel;
    private static boolean previousScoping;
    private static long lineGeneration;
    private static long generatedFor = -1;
    private static boolean flightScaleLimitedLine;

    private TelescopeLogic() {}

    public static void newLine() {
        lineGeneration++;
        currentLyricAnchor = null;
        creationCamera = null;
        flightScaleLimitedLine = false;
    }

    public static boolean forceScopedLine() { return false; }
    public static boolean enforceDepth() { return false; }
    public static CaveResult caveRescue(Vec3 camera, Quaternionf rotation, Vec3 originalAnchor) {
        return null;
    }

    public static SpyglassResult spyglass(Vec3 camera, Quaternionf orientation,
                                         Vec3 originalAnchor, float originalScale) {
        if (!TelescopeSettings.booleanValue("spyglass.enabled")
                || camera == null || orientation == null || originalAnchor == null) return null;

        Object player = member(client(), "player");
        boolean scoped = isTrue(player, "isScoping");
        if (!scoped) {
            previousScoping = false;
            currentLyricAnchor = null;
            creationCamera = null;
            flightScaleLimitedLine = false;
            return null;
        }
        Object level = member(client(), "level");
        if (level != previousLevel) {
            currentLyricAnchor = null;
            creationCamera = null;
            previousLevel = level;
            flightScaleLimitedLine = false;
        }

        if (!previousScoping || currentLyricAnchor == null || generatedFor != lineGeneration) {
            Vec3 direction = look(orientation);
            double skyDistance = positive(TelescopeSettings.numberValue("spyglass.skyAnchorDistanceBlocks"), 192);
            Vec3 distant = camera.add(direction.scale(skyDistance));
            Vec3 hit = raycast(camera, distant, player, level);
            double hitDistance = hit == null ? Double.POSITIVE_INFINITY : hit.subtract(camera).length();
            double surfaceOffset = Math.max(0, TelescopeSettings.numberValue("spyglass.surfaceOffsetBlocks"));
            currentLyricAnchor = (hitDistance > 0.6 && hitDistance < skyDistance - 0.05)
                    ? hit.subtract(direction.scale(surfaceOffset)) : distant;
            generatedFor = lineGeneration;
            creationCamera = camera;
        }
        previousScoping = true;
        // Scope-only flight safety. Keep the decision for the rest of this
        // lyric, including a landing, so its apparent size cannot jump back.
        flightScaleLimitedLine = ElytraScaleGuard.activeForLine(
                flightScaleLimitedLine, isTrue(player, "isFallFlying"));

        Vec3 relative = currentLyricAnchor.subtract(camera);
        double distanceNow = relative.length();
        if (distanceNow < 0.25) return null;
        double referenceDistance = Math.max(0.25, Math.min(512,
                currentLyricAnchor.subtract(creationCamera == null ? camera : creationCamera).length()));
        double apparent = positive(TelescopeSettings.numberValue("spyglass.apparentDistanceBlocks"), 45);
        double distanceRatio = referenceDistance / apparent;
        double proxyLimit = positive(TelescopeSettings.numberValue("spyglass.proxyRenderDistanceBlocks"), 64);
        double visibleDistance = Math.min(distanceNow, proxyLimit);
        double shrink = visibleDistance / distanceNow;
        Vec3 proxy = camera.add(relative.scale(shrink)).add(0, -0.5, 0);
        double approachSafety = ElytraScaleGuard.approachFactor(
                flightScaleLimitedLine, distanceNow, referenceDistance);
        float adjustedScale = (float) Math.max(0.003, Math.min(40,
                originalScale * distanceRatio * shrink * approachSafety));
        return new SpyglassResult(proxy, adjustedScale);
    }

    private static double positive(double number, double fallback) {
        return Double.isFinite(number) && number > 0 ? number : fallback;
    }

    private static Vec3 look(Quaternionf quaternion) {
        Vector3f f = quaternion.transform(new Vector3f(0f, 0f, -1f));
        Vec3 vec = new Vec3(f.x(), f.y(), f.z());
        double len = vec.length();
        return len < 1e-8 ? new Vec3(0, 0, -1) : vec.scale(1.0 / len);
    }

    private static Object client() {
        try {
            return Class.forName("net.minecraft.client.Minecraft")
                    .getMethod("getInstance").invoke(null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            return null;
        }
    }

    private static Object member(Object obj, String name) {
        if (obj == null) return null;
        try { Field f = obj.getClass().getField(name); return f.get(obj); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { return null; }
    }

    private static boolean isTrue(Object obj, String name) {
        if (obj == null) return false;
        try { return Boolean.TRUE.equals(obj.getClass().getMethod(name).invoke(obj)); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { return false; }
    }

    /** Block-only original Collider raycast, failing safely to a distant anchor. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Vec3 raycast(Vec3 from, Vec3 to, Object player, Object level) {
        if (level == null || player == null) return null;
        try {
            Class<?> clip = Class.forName("net.minecraft.world.level.ClipContext");
            Class<?> block = Class.forName("net.minecraft.world.level.ClipContext$Block");
            Class<?> fluid = Class.forName("net.minecraft.world.level.ClipContext$Fluid");
            Class<?> entity = Class.forName("net.minecraft.world.entity.Entity");
            Object collider = Enum.valueOf((Class<? extends Enum>) block.asSubclass(Enum.class), "COLLIDER");
            Object none = Enum.valueOf((Class<? extends Enum>) fluid.asSubclass(Enum.class), "NONE");
            Constructor<?> ctor = clip.getConstructor(Vec3.class, Vec3.class, block, fluid, entity);
            Object query = ctor.newInstance(from, to, collider, none, player);
            Object hit = level.getClass().getMethod("clip", clip).invoke(level, query);
            Object type = hit.getClass().getMethod("getType").invoke(hit);
            if (!"BLOCK".equals(String.valueOf(type))) return null;
            return (Vec3) hit.getClass().getMethod("getLocation").invoke(hit);
        } catch (ReflectiveOperationException | IllegalArgumentException | LinkageError ex) {
            return null;
        }
    }
}
