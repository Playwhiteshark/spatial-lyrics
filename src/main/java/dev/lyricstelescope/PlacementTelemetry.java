package dev.lyricstelescope;

import com.showthelyrics.config.LyricsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

/**
 * Observe existing anchors and a frozen, unrendered candidate set; NEVER
 * move/show/add a lyric. 'Visible' here is geometric, not actual reading.
 * Shadow candidates are fixed in world-space for a fair hindsight comparison.
 */
public final class PlacementTelemetry {
    private static final long FRAME_NS = TimeUnit.MILLISECONDS.toNanos(50); // <=20Hz
    private static final long RAY_NS = TimeUnit.MILLISECONDS.toNanos(250); // <=4Hz
    private static final double MAX_RAY_DISTANCE = 128;
    private static final double[][] OFFSETS = {
            {-18, 0}, {18, 0}, {0, -12}, {0, 12}
    };
    private static long nextLineId;
    private static Active active;
    private static final class Active {
        long id, beganNs, lastFrameNs, lastRayNs, lastTimeNs, firstInFrameNs = -1;
        long frames, fovValidFrames, centerFrames, knownClearFrames;
        double centerMs, clearCenterMs;
        boolean lastCenter, lastClear;
        Vec3 originCamera, selectedAnchor;
        Quaternionf originOrientation;
        Vec3[] shadow;
        Active(long id, long t, Vec3 c, Quaternionf q, Vec3 a) {
            this.id = id; beganNs = t; originCamera = c;
            originOrientation = new Quaternionf(q);
            selectedAnchor = a;
        }
    }
    private record Ray(String status, String block, double distance) {}

    private PlacementTelemetry() {}
    public static void reset() { active = null; nextLineId = 0; }

    public static void newLine(Vec3 camera, Quaternionf orientation, Vec3 upstreamAnchor) {
        if (!MotionTelemetry.isRecording() || camera == null
                || orientation == null || upstreamAnchor == null) return;
        try {
            long t = MotionTelemetry.elapsedNs();
            closeLine(t, "next_line");
            active = new Active(++nextLineId, t, camera, orientation, upstreamAnchor);
        } catch (RuntimeException | LinkageError failure) {
            System.err.println("[Spatial Lyrics] Placement observation skipped: " + failure);
        }
    }

    public static void stop() {
        if (active != null) closeLine(MotionTelemetry.elapsedNs(), "recording_stop");
        reset();
    }

    /** If the upstream glyph callback disappears (song ends or HUD hidden),
     * close at its LAST observed frame, not the later timeout.
     */
    public static void onFrameEnd() {
        Active a = active;
        if (a != null && a.lastFrameNs > 0
                && MotionTelemetry.elapsedNs() - a.lastFrameNs > TimeUnit.MILLISECONDS.toNanos(650))
            closeLine(a.lastFrameNs, "render_callback_stopped");
    }

    private static void closeLine(long now, String reason) {
        Active a = active;
        if (a == null) return;
        MotionTelemetry.writePlacement(TelemetryWriter.Stream.LYRICS,
                a.id + "," + a.beganNs + "," + Math.max(a.beganNs, now) + ","
                        + a.lastFrameNs + "," + reason + "," + a.frames
                        + "," + a.centerFrames + "," + a.knownClearFrames
                        + "," + (a.fovValidFrames == 0 ? "NaN" : Double.toString(a.centerMs))
                        + "," + (a.fovValidFrames == 0 ? "NaN" : Double.toString(a.clearCenterMs))
                        + "," + (a.firstInFrameNs < 0 ? "NaN" : a.firstInFrameNs - a.beganNs)
                        + "," + a.fovValidFrames);
        active = null;
    }

    /** Invoked from existing upstream pushAnchor HEAD after any scoped proxy
     * transform has been applied. The view is the renderer's own camera pose.
     */
    public static void observe(Vec3 camera, Quaternionf orientation, Vec3 upstreamAnchor,
                               Vec3 renderedAnchor, Vec3 physicalAnchor, float scale,
                               boolean scopedTransform, LyricsConfig config) {
        Active a = active;
        if (a == null || !MotionTelemetry.isRecording() || camera == null
                || orientation == null || renderedAnchor == null) return;
        long now = MotionTelemetry.elapsedNs();
        if (now - a.lastTimeNs < FRAME_NS) return;
        a.lastTimeNs = now;
        try {
            Vec3 physical = physicalAnchor != null ? physicalAnchor : upstreamAnchor;
            if (physical == null) physical = renderedAnchor;
            if (a.shadow == null) {
                double distance = Math.max(1.0, Math.min(512,
                        physical.subtract(a.originCamera).length()));
                a.shadow = new Vec3[OFFSETS.length];
                // Rotate around the actually selected world anchor, not around
                // a generic screen-center direction; comparisons are local.
                Vec3 rawDirection = physical.subtract(a.originCamera);
                Vec3 outward = rawDirection.lengthSqr() > 1e-8
                        ? rawDirection.normalize()
                        : PlacementProjection.candidate(new Vec3(0,0,0),
                                a.originOrientation, 1, 0, 0);
                org.joml.Vector3f targetDirection = new org.joml.Vector3f(
                        (float) outward.x, (float) outward.y, (float) outward.z);
                Quaternionf anchorBasis = new Quaternionf()
                        .rotationTo(new org.joml.Vector3f(0, 0, -1), targetDirection);
                for (int i = 0; i < OFFSETS.length; i++)
                    a.shadow[i] = PlacementProjection.candidate(a.originCamera,
                            anchorBasis, distance, OFFSETS[i][0], OFFSETS[i][1]);
                MotionTelemetry.writePlacement(TelemetryWriter.Stream.PLACEMENTS,
                        a.id + ",actual," + rel(physical.x, 0) + "," + rel(physical.y, 1)
                        + "," + rel(physical.z, 2) + ",0,0,observed_physical,"
                        + configExtras(config, scopedTransform));
                for (int i = 0; i < a.shadow.length; i++) {
                    Vec3 b = a.shadow[i];
                    MotionTelemetry.writePlacement(TelemetryWriter.Stream.PLACEMENTS,
                            a.id + ",shadow_" + i + "," + rel(b.x, 0) + "," + rel(b.y, 1)
                            + "," + rel(b.z, 2) + "," + OFFSETS[i][0] + "," + OFFSETS[i][1]
                            + ",hypothetical_unrendered,"
                            + configExtras(config, scopedTransform));
                }
            }

            Minecraft mc = Minecraft.getInstance();
            double fov = MotionTelemetry.effectiveFovDegrees();
            double aspect = mc.getWindow().getWidth() / (double) Math.max(1, mc.getWindow().getHeight());
            boolean rayDue = now - a.lastRayNs >= RAY_NS || a.lastRayNs == 0;
            if (rayDue) a.lastRayNs = now;
            String through = seeThrough(config);
            Ray actualRay = rayDue ? ray(mc, camera, renderedAnchor) :
                    new Ray("not_sampled", "none", Double.NaN);

            PlacementProjection.Result main = PlacementProjection.project(
                    camera, orientation, renderedAnchor, fov, aspect);
            writeObservation(a.id, "actual_rendered", now, main, renderedAnchor,
                    scale, scopedTransform, true, actualRay, through);
            if (rayDue) {
                a.lastClear = "clear".equals(actualRay.status);
            }
            if (a.lastFrameNs > 0) {
                // Sampled estimate; don't count a transition interval as visible.
                double dtMs = Math.min(250, (now - a.lastFrameNs) / 1_000_000.0);
                if (main.centerInFrustum() && a.lastCenter) {
                    a.centerMs += dtMs;
                    if (a.lastClear) a.clearCenterMs += dtMs;
                }
            }
            a.frames++;
            if (main.valid()) a.fovValidFrames++;
            if (main.centerInFrustum()) {
                a.centerFrames++;
                if (a.firstInFrameNs < 0) a.firstInFrameNs = now;
                if (a.lastClear) a.knownClearFrames++;
            }
            a.lastCenter = main.centerInFrustum();
            a.lastFrameNs = now;

            // Actual physical anchor is often NOT the rendered proxy.
            PlacementProjection.Result physicalResult = PlacementProjection.project(
                    camera, orientation, physical, fov, aspect);
            writeObservation(a.id, "actual_physical", now, physicalResult, physical,
                    scale, scopedTransform, false,
                    new Ray("not_sampled", "none", Double.NaN), through);
            for (int i = 0; i < a.shadow.length; i++) {
                Vec3 b = a.shadow[i];
                PlacementProjection.Result p = PlacementProjection.project(
                        camera, orientation, b, fov, aspect);
                Ray ray = rayDue ? ray(mc, camera, b) :
                        new Ray("not_sampled", "none", Double.NaN);
                writeObservation(a.id, "shadow_" + i, now, p, b,
                        Float.NaN, false, false, ray, through);
            }
        } catch (RuntimeException | LinkageError failure) {
            System.err.println("[Spatial Lyrics] Placement sample skipped: " + failure);
        }
    }

    private static void writeObservation(long id, String candidate, long time,
                                         PlacementProjection.Result p, Vec3 at,
                                         float scale, boolean scoped, boolean actuallyRendered,
                                         Ray r, String through) {
        MotionTelemetry.writePlacement(TelemetryWriter.Stream.VISIBILITY,
                id + "," + candidate + "," + (time - (active == null ? time : active.beganNs))
                        + "," + rel(at.x, 0) + "," + rel(at.y, 1) + "," + rel(at.z, 2)
                        + "," + p.screenX() + "," + p.screenY() + "," + p.yawDegrees()
                        + "," + p.pitchDegrees() + "," + p.distance() + "," + p.depth()
                        + "," + digit(p.valid()) + "," + digit(p.inFront()) + ","
                        + digit(p.centerInFrustum()) + "," + scale + "," + digit(scoped)
                        + "," + digit(actuallyRendered) + "," + through + ","
                        + r.status + "," + r.block + "," + r.distance);
    }

    private static String configExtras(LyricsConfig config, boolean scoped) {
        return configField(config, "layoutMode") + ","
                + configField(config, "lyricsFontScale") + ","
                + configField(config, "textDistance3D") + ","
                + configField(config, "speedLead3D") + ","
                + configField(config, "anchorFollow3D") + ","
                + configField(config, "seeThroughWalls3D") + ","
                + digit(scoped) + ","
                + TelescopeSettings.numberValue("spyglass.apparentDistanceBlocks") + ","
                + TelescopeSettings.numberValue("spyglass.skyAnchorDistanceBlocks");
    }

    private static String configField(LyricsConfig config, String key) {
        if (config == null) return "unknown";
        try {
            Field f = config.getClass().getDeclaredField(key);
            f.setAccessible(true);
            Object value = f.get(config);
            return value == null ? "unknown" : String.valueOf(value).replace(',', '_');
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return "unknown";
        }
    }

    private static String digit(boolean b) { return b ? "1" : "0"; }
    private static String rel(double v, int axis) { return Double.toString(v - MotionTelemetry.origin(axis)); }

    private static String seeThrough(LyricsConfig config) {
        if (config == null) return "unknown";
        try {
            Field f = config.getClass().getDeclaredField("seeThroughWalls3D");
            f.setAccessible(true);
            return f.getBoolean(config) ? "1" : "0";
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return "unknown";
        }
    }

    /** Collision-line-of-sight is not actual shader-pixel occlusion. */
    private static Ray ray(Minecraft mc, Vec3 from, Vec3 to) {
        if (mc == null || mc.level == null || mc.player == null)
            return new Ray("unknown_world", "none", Double.NaN);
        double d = from.distanceTo(to);
        if (!Double.isFinite(d) || d < 0.1)
            return new Ray("unknown_geometry", "none", Double.NaN);
        // Even a far sky lyric can be blocked by nearby terrain. Probe the
        // first 128 blocks; a clear prefix is NOT a clear 384-block sightline.
        boolean far = d > MAX_RAY_DISTANCE;
        Vec3 probe = far ? from.add(to.subtract(from).scale(MAX_RAY_DISTANCE / d)) : to;
        if (!mc.level.hasChunkAt(BlockPos.containing(probe)))
            return new Ray("unknown_unloaded", "none", d);
        BlockHitResult hit = mc.level.clip(new ClipContext(from, probe,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != HitResult.Type.BLOCK)
            return new Ray(far ? "unknown_far_clear_prefix" : "clear", "none", d);
        double hitD = from.distanceTo(hit.getLocation());
        // Tolerance is only useful near a REAL target surface, not when the
        // query stopped early because the distant anchor is >128 blocks away.
        if (!far && hitD >= d - 0.7) return new Ray("clear", "none", hitD);
        String block = BuiltInRegistries.BLOCK.getKey(
                mc.level.getBlockState(hit.getBlockPos()).getBlock()).toString();
        return new Ray(far ? "blocked_in_near_prefix" : "blocked_collision", block, hitD);
    }
}
