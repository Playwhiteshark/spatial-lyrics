package dev.lyricstelescope;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.TimeUnit;

/**
 * Read-only, session-only motion capture for later offline modeling.
 * World/track identity, music, chat, raw mouse coordinates and network data
 * are deliberately never collected. Positions are relative to session start.
 */
public final class MotionTelemetry {
    private static final Path ROOT = Path.of(System.getProperty("user.dir", "."),
            "config", "spatial-lyrics-motion");
    private static final long CONTEXT_PERIOD_NS = TimeUnit.MILLISECONDS.toNanos(500);
    // Across 26.3 renderer mappings camera and screen access changed. Resolve
    // optional hooks once and fail to an explicit eye-position proxy rather
    // than coupling the entire recorder to a fragile render implementation.
    private static final Method CAMERA_ACCESSOR = optionalMethod(
            "net.minecraft.client.renderer.GameRenderer", "mainCamera", "getMainCamera", "getCamera");
    private static final Field CAMERA_FIELD = optionalField(
            "net.minecraft.client.renderer.GameRenderer", "mainCamera", "camera");
    private static final int[] FRAME_RATE_CHOICES = {30, 60, 120};
    private static volatile TelemetryWriter recorder;
    private static volatile String status = "Off";
    private static volatile double effectiveFov = Double.NaN;
    private static volatile long lastEffectiveFovNs;
    private static Object sessionWorld;
    private static volatile long sessionStartNs;
    private static long lastFrameNs;
    private static long lastContextNs;
    private static long tick;
    private static final AtomicLong seq = new AtomicLong();
    private static double originX, originY, originZ;
    private static boolean previousScope;
    private static boolean previousJumpKey;
    private static boolean previousOnGround;
    private static boolean previousAbilityFlying;
    private static String previousGameMode;
    private static String previousVehicleType;
    private static String previousMotionMode;
    private static int rateIndex = 1;

    private MotionTelemetry() {}
    private record CameraMeasurement(Vec3 position, boolean isRendererCamera) {}

    public static boolean isRecording() { return recorder != null; }
    public static long elapsedNs() { return Math.max(0, System.nanoTime() - sessionStartNs); }
    public static double origin(int axis) {
        return axis == 0 ? originX : axis == 1 ? originY : originZ;
    }
    public static double effectiveFovDegrees() {
        return lastEffectiveFovNs != 0
                && System.nanoTime() - lastEffectiveFovNs < TimeUnit.MILLISECONDS.toNanos(500)
                ? effectiveFov : Double.NaN;
    }
    public static void writePlacement(TelemetryWriter.Stream stream, String columns) {
        TelemetryWriter w = recorder;
        if (w == null) return;
        w.append(stream, elapsedNs() + "," + seq.incrementAndGet() + "," + tick + "," + columns);
    }
    public static String statusText() {
        TelemetryWriter w = recorder;
        if (w != null && System.nanoTime() - sessionStartNs > TimeUnit.SECONDS.toNanos(3)
                && seq.get() < 3) return "No sample hooks detected; check Minecraft version";
        if (w != null) return w.error().isEmpty()
                ? "Recording " + FRAME_RATE_CHOICES[rateIndex] + " Hz (dropped " + w.dropped() + ")"
                : "Disk error: " + w.error();
        return status;
    }
    public static String toggleLabel() { return isRecording() ? "Stop recording" : "Start recording"; }
    public static String rateLabel() { return FRAME_RATE_CHOICES[rateIndex] + " Hz max"; }
    public static void cycleRate() { if (!isRecording()) rateIndex = (rateIndex + 1) % FRAME_RATE_CHOICES.length; }

    public static void toggle() { if (isRecording()) stop("Stopped"); else start(); }

    public static synchronized void start() {
        if (recorder != null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.level == null) {
            status = "Enter a world first";
            return;
        }
        TelemetryWriter writer = null;
        try {
            writer = TelemetryWriter.start(ROOT);
            sessionWorld = mc.level;
            sessionStartNs = System.nanoTime();
            lastFrameNs = sessionStartNs - TimeUnit.SECONDS.toNanos(1);
            lastContextNs = sessionStartNs - CONTEXT_PERIOD_NS;
            tick = 0;
            seq.set(0);
            originX = mc.player.getX();
            originY = mc.player.getY();
            originZ = mc.player.getZ();
            previousScope = mc.player.isScoping();
            previousJumpKey = mc.options.keyJump.isDown();
            previousOnGround = mc.player.onGround();
            previousAbilityFlying = mc.player.getAbilities().flying;
            previousGameMode = gameMode(mc);
            previousVehicleType = vehicleType(mc.player);
            previousMotionMode = movementMode(mc, mc.player);
            effectiveFov = Double.NaN;
            lastEffectiveFovNs = 0;
            writer.writeMetadata(sessionMetadata(mc));
            recorder = writer;
            PlacementTelemetry.reset();
            status = "Saving to " + writer.directory();
            writer.append(TelemetryWriter.Stream.EVENTS,
                    eventRow(0, seq.incrementAndGet(), 0, "start", "schema_v3", previousScope, 0, 0, 0,
                            Double.NaN, Double.NaN, Double.NaN));
            System.out.println("[Spatial Lyrics] Local motion recording: " + writer.directory());
        } catch (IOException failure) {
            if (writer != null) writer.close();
            status = "Cannot create recording: " + failure.getClass().getSimpleName();
            System.err.println("[Spatial Lyrics] " + status + ": " + failure);
        }
    }

    public static synchronized void stop(String reason) {
        TelemetryWriter w = recorder;
        if (w == null) return;
        long t = Math.max(0, System.nanoTime() - sessionStartNs);
        PlacementTelemetry.stop();
        w.append(TelemetryWriter.Stream.EVENTS,
                eventRow(t, seq.incrementAndGet(), tick, "stop", reason, previousScope,
                        0, 0, 0, Double.NaN, Double.NaN, Double.NaN));
        status = reason + " — " + w.directory() + " (dropped " + w.dropped() + ")";
        recorder = null;
        sessionWorld = null;
        w.close();
    }

    /** Capture SDL3 relative input events before the camera sensitivity transform.
     * Runs in the input callback; never queries game world state or blocks on I/O.
     */
    public static void mouseEvent(String kind, double dx, double dy, boolean grabbed) {
        TelemetryWriter w = recorder;
        if (w == null || !Double.isFinite(dx) || !Double.isFinite(dy)) return;
        long timestamp = Math.max(0, System.nanoTime() - sessionStartNs);
        w.append(TelemetryWriter.Stream.MOUSE,
                timestamp + "," + seq.incrementAndGet() + "," + kind + "," + dx + "," + dy + ","
                        + digit(grabbed) + ",NaN,NaN,NaN");
    }

    /** Mouse press/release events are captured before tick sampling could miss
     * a short click. Integer button codes/modifiers, never typed text.
     */
    public static void mouseButtonEvent(int button, int action, int modifiers, boolean grabbed) {
        TelemetryWriter w = recorder;
        if (w == null) return;
        long timestamp = Math.max(0, System.nanoTime() - sessionStartNs);
        w.append(TelemetryWriter.Stream.MOUSE,
                timestamp + "," + seq.incrementAndGet() + ",button,NaN,NaN," + digit(grabbed)
                        + "," + button + "," + action + "," + modifiers);
    }

    public static void recordEffectiveFov(double fov) {
        if (recorder != null && Double.isFinite(fov) && fov > 0 && fov < 180) {
            effectiveFov = fov;
            lastEffectiveFovNs = System.nanoTime();
        }
    }

    /** One physics sample per client game tick (normally 20 TPS). */
    public static void onTick() {
        if (recorder == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (!validWorld(mc)) return;
        tick++;
        long now = System.nanoTime();
        try { capture(mc, now, "tick"); }
        catch (RuntimeException | LinkageError failure) { samplerFailure(failure); return; }
        LocalPlayer p = mc.player;
        boolean scoped = p.isScoping();
        if (scoped != previousScope) {
            event(now, "scope", scoped ? "enter" : "exit", null);
            previousScope = scoped;
        }
        String mode = movementMode(mc, p);
        if (!mode.equals(previousMotionMode)) {
            event(now, "movement", mode, null);
            previousMotionMode = mode;
        }
        boolean pressedJump = mc.options.keyJump.isDown();
        if (pressedJump != previousJumpKey) {
            event(now, "input_jump", pressedJump ? "press" : "release", null);
            previousJumpKey = pressedJump;
        }
        // The beginning of an airborne trajectory is NOT automatically a
        // jump; it could be a ledge, knockback, launch or creative flight.
        boolean grounded = p.onGround();
        if (previousOnGround && !grounded) event(now, "ground_departure", "observed", null);
        if (!previousOnGround && grounded) event(now, "ground_contact", "observed", null);
        previousOnGround = grounded;
        boolean flying = p.getAbilities().flying;
        if (flying != previousAbilityFlying) {
            event(now, "ability_flying", flying ? "on" : "off", null);
            previousAbilityFlying = flying;
        }
        String gm = gameMode(mc);
        if (!gm.equals(previousGameMode)) {
            event(now, "gamemode", gm, null);
            previousGameMode = gm;
        }
        String vehicle = vehicleType(p);
        if (!vehicle.equals(previousVehicleType)) {
            event(now, "vehicle", vehicle, null);
            previousVehicleType = vehicle;
        }
    }

    /** Rate-limited frame sampling to catch camera turns between physics ticks. */
    public static void onFrame() {
        if (recorder == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (!validWorld(mc)) return;
        long now = System.nanoTime();
        if (now - lastFrameNs >= TimeUnit.SECONDS.toNanos(1) / FRAME_RATE_CHOICES[rateIndex]) {
            lastFrameNs = now;
            try { capture(mc, now, "frame"); }
            catch (RuntimeException | LinkageError failure) { samplerFailure(failure); return; }
        }
        PlacementTelemetry.onFrameEnd();
        if (now - lastContextNs >= CONTEXT_PERIOD_NS) {
            lastContextNs = now;
            try { captureContext(mc, now); }
            catch (RuntimeException | LinkageError failure) { samplerFailure(failure); }
        }
    }

    /** Original renderer's placement event: anchor geometry only, never lyric text. */
    public static void onLyricAnchor(Vec3 anchor) {
        if (recorder == null || anchor == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (!validWorld(mc)) return;
        try { event(System.nanoTime(), "lyric_start", "upstream_anchor", anchor); }
        catch (RuntimeException | LinkageError failure) { samplerFailure(failure); }
    }

    private static void samplerFailure(Throwable failure) {
        System.err.println("[Spatial Lyrics] Disabling motion recorder after sampling error: " + failure);
        stop("Sampler error");
    }

    private static boolean validWorld(Minecraft mc) {
        if (mc == null || mc.level == null || mc.player == null || mc.level != sessionWorld) {
            stop("World changed or disconnected");
            return false;
        }
        TelemetryWriter w = recorder;
        if (w != null && !w.error().isEmpty()) {
            stop("Recording I/O failure");
            return false;
        }
        return true;
    }

    private static String gameMode(Minecraft mc) {
        try {
            if (mc.gameMode != null && mc.gameMode.getPlayerMode() != null)
                return mc.gameMode.getPlayerMode().getName();
        } catch (RuntimeException | LinkageError ignored) { }
        return "unknown";
    }

    private static String vehicleType(LocalPlayer p) {
        return p.getVehicle() == null ? "none"
                : BuiltInRegistries.ENTITY_TYPE.getKey(p.getVehicle().getType()).toString();
    }

    private static String movementMode(Minecraft mc, LocalPlayer p) {
        return MotionMode.classify(gameMode(mc), p.isFallFlying(), p.isPassenger(),
                p.getAbilities().flying, p.isSwimming(), p.isInWater(),
                p.onGround(), p.isSprinting(), p.isShiftKeyDown());
    }

    private static String sessionMetadata(Minecraft mc) {
        LocalPlayer p = mc.player;
        // Use controlled registry/game-state strings, never identifiers,
        // player names, world seeds, IP addresses, songs or absolute XYZ.
        return """
                {
                  "schema_version": 3,
                  "format": "spatial-lyrics-motion-csv",
                  "placement_quality": "measured geometric center and block-collider ray proxy only; no evidence of visual attention",
                  "created_utc": "%s",
                  "minecraft_version": "26.3",
                  "recorder_candidate": "0.1.19",
                  "initial_gamemode": "%s",
                  "initial_dimension": "%s",
                  "initial_movement_regime": "%s",
                  "initial_vehicle_type": "%s",
                  "initial_ability_flying": %s,
                  "initial_ability_mayfly": %s,
                  "initial_ability_instabuild": %s,
                  "frame_target_hz": %d,
                  "physics_target_hz": 20,
                  "context_target_hz": 2,
                  "mouse_event_stream": "onMove relative xrel/yrel + scroll x/y, as fired by SDL3; variable event rate",
                  "timebase": "t_ns since session start; monotonic; global seq",
                  "position_units": "blocks relative to first player XYZ",
                  "velocity_units": "blocks per Minecraft tick (not per second)",
                  "angles": "degrees; yaw wraps",
                  "input_semantics": "Minecraft key-binding down states plus SDL3 relative mouse/scroll and mouse-button events; not raw HID or text",
                  "labels": "regime inferred from separate recorded game/ability flags; takeoff is not assumed to be a jump",
                  "privacy": "local files only; no player/world/server IDs or song/lyric contents"
                }
                """.formatted(Instant.now().toString(), gameMode(mc),
                mc.level.dimension().toString(), movementMode(mc, p),
                vehicleType(p), p.getAbilities().flying, p.getAbilities().mayfly,
                p.getAbilities().instabuild, FRAME_RATE_CHOICES[rateIndex]);
    }

    private static void event(long now, String name, String value, Vec3 anchor) {
        TelemetryWriter w = recorder;
        Minecraft mc = Minecraft.getInstance();
        if (w == null || mc == null || mc.player == null) return;
        LocalPlayer p = mc.player;
        w.append(TelemetryWriter.Stream.EVENTS,
                eventRow(Math.max(0, now - sessionStartNs), seq.incrementAndGet(), tick, name, value,
                        p.isScoping(), p.getX() - originX, p.getY() - originY, p.getZ() - originZ,
                        anchor == null ? Double.NaN : anchor.x - originX,
                        anchor == null ? Double.NaN : anchor.y - originY,
                        anchor == null ? Double.NaN : anchor.z - originZ));
    }

    private static String eventRow(long t, long n, long tickId, String name, String value,
                                   boolean scoped, double x, double y, double z,
                                   double ax, double ay, double az) {
        return t + "," + n + "," + tickId + "," + name + "," + value + "," + digit(scoped)
                + "," + x + "," + y + "," + z + "," + ax + "," + ay + "," + az;
    }

    private static String digit(boolean value) { return value ? "1" : "0"; }

    private static void capture(Minecraft mc, long now, String source) {
        TelemetryWriter w = recorder;
        if (w == null) return;
        LocalPlayer p = mc.player;
        Vec3 motion = p.getDeltaMovement();
        Vec3 eye = p.getEyePosition();
        CameraMeasurement cameraMeasurement = cameraPosition(mc, eye);
        Vec3 camera = cameraMeasurement.position();
        Vec3 look = p.getLookAngle();
        StringBuilder row = new StringBuilder(400);
        row.append(now - sessionStartNs).append(',').append(seq.incrementAndGet()).append(',').append(source).append(',').append(tick);
        add(row, p.getX() - originX, p.getY() - originY, p.getZ() - originZ,
                eye.x - originX, eye.y - originY, eye.z - originZ,
                camera.x - originX, camera.y - originY, camera.z - originZ,
                digit(cameraMeasurement.isRendererCamera()), motion.x, motion.y, motion.z,
                p.getYRot(), p.getXRot(), look.x, look.y, look.z);
        add(row, digit(p.onGround()), digit(p.isSprinting()), digit(p.isShiftKeyDown()),
                digit(p.isSwimming()), digit(p.isFallFlying()), digit(p.isPassenger()),
                digit(p.isScoping()), digit(p.isUsingItem()), digit(p.isInWater()),
                gameMode(mc), movementMode(mc, p), vehicleType(p),
                digit(p.getAbilities().flying), digit(p.getAbilities().mayfly),
                digit(p.getAbilities().instabuild), digit(p.onClimbable()),
                digit(mc.gameMode != null && mc.gameMode.isDestroying()),
                digit(mc.options.keyUp.isDown()), digit(mc.options.keyDown.isDown()),
                digit(mc.options.keyLeft.isDown()), digit(mc.options.keyRight.isDown()),
                digit(mc.options.keyJump.isDown()), digit(mc.options.keyShift.isDown()),
                digit(mc.options.keySprint.isDown()), digit(mc.options.keyUse.isDown()),
                digit(mc.options.keyAttack.isDown()), digit(mc.gui.screen() != null),
                effectiveFov, mc.options.fov().get(),
                mc.getWindow().getWidth(), mc.getWindow().getHeight());
        w.append(TelemetryWriter.Stream.SAMPLES, row.toString());
    }

    private static void add(StringBuilder row, Object... values) {
        for (Object value : values) row.append(',').append(value);
    }

    private static void captureContext(Minecraft mc, long now) {
        TelemetryWriter w = recorder;
        if (w == null) return;
        LocalPlayer p = mc.player;
        BlockPos block = p.blockPosition();
        String biome = mc.level.getBiome(block).unwrapKey()
                .map(Object::toString).orElse("unknown");
        String dimension = mc.level.dimension().toString();
        String item = BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()).toString();
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        StringBuilder row = new StringBuilder(320);
        row.append(now - sessionStartNs).append(',').append(seq.incrementAndGet()).append(',').append(tick);
        add(row, dimension, biome, item, activeEffects(p),
                mc.level.getGameTime(), digit(mc.level.canSeeSky(block)),
                BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(block.below()).getBlock()),
                mc.level.getBrightness(LightLayer.SKY, block),
                mc.level.getBrightness(LightLayer.BLOCK, block), digit(mc.level.isRaining()));
        appendRay(row, mc, p, eye, look);
        appendRay(row, mc, p, eye, look.yRot((float) Math.toRadians(30)));
        appendRay(row, mc, p, eye, look.yRot((float) Math.toRadians(-30)));
        appendRay(row, mc, p, eye, look.xRot((float) Math.toRadians(25)));
        appendRay(row, mc, p, eye, look.xRot((float) Math.toRadians(-25)));
        w.append(TelemetryWriter.Stream.CONTEXT, row.toString());
    }


    private static String activeEffects(LocalPlayer p) {
        StringBuilder effects = new StringBuilder();
        for (var instance : p.getActiveEffects()) {
            if (!effects.isEmpty()) effects.append('|');
            effects.append(BuiltInRegistries.MOB_EFFECT.getKey(instance.getEffect().value()))
                    .append('~').append(instance.getAmplifier())
                    .append('~').append(instance.getDuration());
        }
        return effects.toString().isEmpty() ? "none" : effects.toString();
    }

    private static Method optionalMethod(String className, String... methodNames) {
        try {
            Class<?> type = Class.forName(className);
            for (String name : methodNames) {
                try {
                    Method method = type.getDeclaredMethod(name);
                    method.setAccessible(true);
                    return method;
                } catch (NoSuchMethodException ignored) { }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
        return null;
    }

    private static Field optionalField(String className, String... fieldNames) {
        try {
            Class<?> type = Class.forName(className);
            for (String name : fieldNames) {
                try {
                    Field field = type.getDeclaredField(name);
                    field.setAccessible(true);
                    return field;
                } catch (NoSuchFieldException ignored) { }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
        return null;
    }

    private static CameraMeasurement cameraPosition(Minecraft mc, Vec3 eye) {
        try {
            Object camera = CAMERA_ACCESSOR != null ? CAMERA_ACCESSOR.invoke(mc.gameRenderer)
                    : CAMERA_FIELD != null ? CAMERA_FIELD.get(mc.gameRenderer) : null;
            if (camera != null) {
                Object position = camera.getClass().getMethod("getPosition").invoke(camera);
                if (position instanceof Vec3 value) return new CameraMeasurement(value, true);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
        return new CameraMeasurement(eye, false);
    }

    private static void appendRay(StringBuilder row, Minecraft mc, LocalPlayer p,
                                  Vec3 origin, Vec3 direction) {
        final double reach = 32.0;
        BlockHitResult hit = mc.level.clip(new ClipContext(origin,
                origin.add(direction.normalize().scale(reach)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() == HitResult.Type.MISS) {
            add(row, reach, "none");
        } else {
            add(row, origin.distanceTo(hit.getLocation()),
                    BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(hit.getBlockPos()).getBlock()));
        }
    }
}
