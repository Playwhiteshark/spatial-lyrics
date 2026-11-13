package dev.lyricstelescope;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * One local, opt-in recording session. Only a BOUNDED queue stays in memory:
 * all samples are streamed to files by one I/O thread, never stored as a session
 * history in the client. No network, audio, lyrics, player name or world ID.
 */
public final class TelemetryWriter implements AutoCloseable {
    public enum Stream { SAMPLES, CONTEXT, EVENTS, MOUSE, PLACEMENTS, VISIBILITY, LYRICS }
    private record Entry(Stream stream, byte[] utf8) {}
    private static final int QUEUE_LIMIT = 8192;
    private static final long FORCE_INTERVAL_NS = TimeUnit.SECONDS.toNanos(1);
    private static final Set<TelemetryWriter> LIVE = ConcurrentHashMap.newKeySet();

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            for (TelemetryWriter session : LIVE) session.close();
            for (TelemetryWriter session : LIVE) session.awaitClose(2_000);
        }, "spatial-lyrics-recorder-shutdown"));
    }

    private final ArrayBlockingQueue<Entry> queue = new ArrayBlockingQueue<>(QUEUE_LIMIT);
    private final FileChannel[] channels = new FileChannel[7];
    private final Thread worker;
    private final Path directory;
    private final AtomicLong dropped = new AtomicLong();
    private final AtomicLong writtenBytes = new AtomicLong();
    private volatile boolean closing;
    private volatile String error = "";

    private TelemetryWriter(Path root) throws IOException {
        Files.createDirectories(root);
        String prefix = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS")
                .withZone(ZoneOffset.UTC).format(Instant.now()) + "-";
        directory = Files.createTempDirectory(root, prefix);
        try {
            channels[0] = open(directory.resolve("samples.csv"),
                    "t_ns,seq,source,tick,px,py,pz,eye_x,eye_y,eye_z,cam_x,cam_y,cam_z,camera_from_renderer,vx,vy,vz,yaw,pitch,look_x,look_y,look_z,on_ground,sprint,sneak,swim,elytra,ride,scope,use_item,in_water,gamemode,movement_mode,vehicle_type,ability_flying,ability_mayfly,ability_instabuild,climbing,breaking_block,forward,back,left,right,jump,shift,sprint_key,use_key,attack_key,menu,fov_deg,configured_fov,screen_w,screen_h");
            channels[1] = open(directory.resolve("context.csv"),
                    "t_ns,seq,tick,dimension,biome,held_item,active_effects,game_time,can_see_sky,underfoot_block,sky_light,block_light,raining,forward_m,forward_block,left_m,left_block,right_m,right_block,up_m,up_block,down_m,down_block");
            channels[2] = open(directory.resolve("events.csv"),
                    "t_ns,seq,tick,event,value,scope,px,py,pz,anchor_x,anchor_y,anchor_z");
            channels[3] = open(directory.resolve("mouse.csv"),
                    "t_ns,seq,kind,dx,dy,grabbed,button,action,modifiers");
            channels[4] = open(directory.resolve("placements.csv"),
                    "t_ns,seq,tick,line_id,candidate_id,anchor_x,anchor_y,anchor_z,relative_yaw_offset,relative_pitch_offset,kind,layout_mode,original_font_scale,original_text_distance,original_speed_lead,original_anchor_follow,original_see_through,scoped_transform,spyglass_apparent_distance,spyglass_sky_distance");
            channels[5] = open(directory.resolve("visibility.csv"),
                    "t_ns,seq,tick,line_id,candidate_id,elapsed_ns,anchor_x,anchor_y,anchor_z,screen_x,screen_y,view_yaw_deg,view_pitch_deg,distance,depth,fov_valid,in_front,center_in_frustum,relative_font_scale,scoped_transform,actually_rendered,see_through_walls,ray_status,hit_block,hit_distance");
            channels[6] = open(directory.resolve("lyrics.csv"),
                    "t_ns,seq,tick,line_id,began_ns,ended_ns,last_render_ns,end_reason,frame_count,center_in_frustum_count,known_clear_count,center_in_frustum_ms,center_and_clear_ms,first_center_offset_ns,valid_fov_frame_count");
        } catch (IOException failure) {
            for (FileChannel channel : channels) if (channel != null) try { channel.close(); } catch (IOException ignored) { }
            throw failure;
        }
        worker = new Thread(this::writeLoop, "spatial-lyrics-recorder-io");
        worker.setDaemon(true);
        LIVE.add(this);
        worker.start();
    }

    public static TelemetryWriter start(Path root) throws IOException { return new TelemetryWriter(root); }
    public Path directory() { return directory; }

    /** Small, explicitly requested session metadata, forced once at startup. */
    public void writeMetadata(String json) throws IOException {
        Path path = directory.resolve("metadata.json");
        try (FileChannel channel = FileChannel.open(path,
                StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            writeAll(channel, json.getBytes(StandardCharsets.UTF_8));
            channel.force(true);
        }
    }
    public long dropped() { return dropped.get(); }
    public long bytesWritten() { return writtenBytes.get(); }
    public String error() { return error; }

    public void append(Stream stream, String csvRow) {
        if (closing || !error.isEmpty()) return;
        byte[] data = (csvRow + "\n").getBytes(StandardCharsets.UTF_8);
        if (!queue.offer(new Entry(stream, data))) dropped.incrementAndGet();
    }

    private static FileChannel open(Path path, String header) throws IOException {
        FileChannel channel = FileChannel.open(path, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        writeAll(channel, (header + "\n").getBytes(StandardCharsets.UTF_8));
        channel.force(true);
        return channel;
    }

    private static void writeAll(FileChannel channel, byte[] data) throws IOException {
        ByteBuffer buffer = ByteBuffer.wrap(data);
        while (buffer.hasRemaining()) channel.write(buffer);
    }

    private void writeLoop() {
        long lastForce = System.nanoTime();
        try {
            while (!closing || !queue.isEmpty()) {
                Entry entry = queue.poll(200, TimeUnit.MILLISECONDS);
                if (entry != null) {
                    writeAll(channels[entry.stream().ordinal()], entry.utf8());
                    writtenBytes.addAndGet(entry.utf8().length);
                }
                long now = System.nanoTime();
                if (now - lastForce >= FORCE_INTERVAL_NS) {
                    for (FileChannel channel : channels) channel.force(false);
                    lastForce = now;
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            error = "Recorder thread interrupted";
        } catch (IOException failure) {
            error = failure.toString();
            System.err.println("[Spatial Lyrics] Recorder stopped due to storage error: " + failure);
        } finally {
            // Always force and close, even after the user presses Stop.
            for (FileChannel channel : channels) {
                try { channel.force(true); } catch (IOException ignored) { }
                try { channel.close(); } catch (IOException ignored) { }
            }
            LIVE.remove(this);
        }
    }

    @Override public void close() { closing = true; }
    /** Used only from tests/shutdown, never from Minecraft's render thread. */
    public boolean awaitClose(long milliseconds) {
        try { worker.join(milliseconds); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return !worker.isAlive();
    }
}
