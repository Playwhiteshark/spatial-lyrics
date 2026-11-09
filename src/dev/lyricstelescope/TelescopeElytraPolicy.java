package dev.lyricstelescope;

import java.lang.reflect.Field;
import net.minecraft.world.phys.Vec3;

/**
 * The telescope renderer maintains a different world anchor from the original
 * text renderer. During elytra flight, translate BOTH the telescope anchor and
 * its creation camera together. This preserves apparent scale while the player
 * moves rapidly; ordinary on-foot spyglass text remains world-stationary.
 */
public final class TelescopeElytraPolicy {
    private static Vec3 lastCamera;
    private static Object lastLevel;
    private static Field lyricAnchor;
    private static Field creationCamera;
    private TelescopeElytraPolicy() { }

    public static void reset() {
        lastCamera = null;
        lastLevel = null;
    }

    public static Vec3 safeMotion(Vec3 from, Vec3 to) {
        if (from == null || to == null) return null;
        double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
        double distSquared = dx*dx + dy*dy + dz*dz;
        if (!Double.isFinite(distSquared) || distSquared > 100.0) return null;
        return new Vec3(dx, dy, dz);
    }

    public static void beforeSpyglass(Vec3 camera, Object level, boolean active) {
        if (!active || camera == null || level == null) { reset(); return; }
        if (lastCamera == null || lastLevel != level) {
            lastCamera = camera;
            lastLevel = level;
            return;
        }
        Vec3 delta = safeMotion(lastCamera, camera);
        lastCamera = camera;
        if (delta == null) return;
        try {
            if (lyricAnchor == null || creationCamera == null) {
                lyricAnchor = TelescopeLogic.class.getDeclaredField("currentLyricAnchor");
                creationCamera = TelescopeLogic.class.getDeclaredField("creationCamera");
                lyricAnchor.setAccessible(true);
                creationCamera.setAccessible(true);
            }
            Vec3 originalAnchor = (Vec3) lyricAnchor.get(null);
            if (originalAnchor == null) return;
            lyricAnchor.set(null, originalAnchor.add(delta));
            Vec3 createdAt = (Vec3) creationCamera.get(null);
            if (createdAt != null) creationCamera.set(null, createdAt.add(delta));
        } catch (ReflectiveOperationException | LinkageError | SecurityException ignored) {
            // If Minecraft's API changes, fall back to existing telescope behaviour.
        }
    }
}
