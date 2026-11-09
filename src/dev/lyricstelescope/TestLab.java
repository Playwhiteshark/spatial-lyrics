package dev.lyricstelescope;

import com.showthelyrics.lyrics.LyricLine;
import com.showthelyrics.lyrics.Lyrics;
import com.showthelyrics.media.TrackInfo;
import com.showthelyrics.render.PreviewState;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * User-invoked, client-only synthetic lyric stream. Does not touch Spotify,
 * LyricsService, the original mod's config, or the 3D renderer.
 * PreviewState's existing real-renderer demo switch controls source selection.
 */
public final class TestLab {
    private static final String ARTIST = "Spatial Lyrics Test Lab";
    private static final String TITLE = "Placement stream";
    private static final int LINES = 8;
    private static final int[] INTERVALS = {1, 2, 4};

    private static volatile boolean active;
    private static volatile int intervalIndex;
    private static volatile long startedNanos;
    private static volatile Object world;
    private static boolean previousDemo;
    private static volatile Lyrics fixture;
    private static volatile String status = "Ready";

    private TestLab() {}

    public static synchronized boolean start() {
        if (active) return true;
        Object currentWorld = currentWorld();
        if (currentWorld == null) {
            status = "Open a world first";
            return false;
        }
        try {
            previousDemo = readDemoFlag();
            world = currentWorld;
            fixture = makeLyrics(intervalMs());
            startedNanos = System.nanoTime();
            PreviewState.setDemo(true);
            active = true;
            status = "Running";
            return true;
        } catch (RuntimeException | LinkageError ex) {
            active = false;
            fixture = null;
            world = null;
            status = "Unable to start: " + ex.getClass().getSimpleName();
            System.err.println("[Spatial Lyrics] Test Lab could not start: " + ex);
            return false;
        }
    }

    public static synchronized void stop() {
        if (!active) return;
        active = false;
        fixture = null;
        world = null;
        try {
            PreviewState.setDemo(previousDemo);
        } catch (RuntimeException | LinkageError ex) {
            System.err.println("[Spatial Lyrics] Test Lab cleanup: " + ex);
            try { PreviewState.setDemo(false); } catch (LinkageError ignored) { }
        }
        status = "Stopped";
    }

    public static void toggle() {
        if (isActive()) stop();
        else start();
    }

    /** Auto-stop on unload or world change, checked on the PreviewState path. */
    public static boolean isActive() {
        if (!active) return false;
        if (world == null || currentWorld() != world) {
            stop();
            return false;
        }
        return true;
    }

    public static synchronized void nextInterval() {
        if (active) stop();
        intervalIndex = (intervalIndex + 1) % INTERVALS.length;
        status = "Ready";
    }

    public static int intervalSeconds() { return INTERVALS[intervalIndex]; }
    private static int intervalMs() { return intervalSeconds() * 1000; }
    public static String intervalLabel() { return "Every " + intervalSeconds() + "s"; }
    public static String toggleLabel() { return isActive() ? "Stop test" : "Start test"; }
    public static String statusText() { return isActive() ? "Placement stream active" : status; }

    /** Only called by cancellable PreviewState.track HEAD injection. */
    public static TrackInfo syntheticTrack() {
        long now = System.currentTimeMillis();
        long position = elapsedMillis(startedNanos, System.nanoTime(), intervalMs());
        long duration = (long) LINES * intervalMs();
        return new TrackInfo(TITLE, ARTIST, "", duration, position, true, null, null, now);
    }

    /** Only called by cancellable PreviewState.lyrics HEAD injection. */
    public static Lyrics syntheticLyrics() { return fixture; }

    static long elapsedMillis(long startNanos, long nowNanos, int stepMs) {
        if (stepMs <= 0) throw new IllegalArgumentException("invalid test interval");
        long elapsed = Math.max(0, (nowNanos - startNanos) / 1_000_000L);
        return Math.floorMod(elapsed, (long) LINES * stepMs);
    }

    static Lyrics makeLyrics(int stepMs) {
        List<LyricLine> lines = new ArrayList<>();
        for (int i = 0; i < LINES; i++) {
            long start = (long) i * stepMs;
            lines.add(new LyricLine(start, start + stepMs, String.format("Test %02d", i + 1)));
        }
        return Lyrics.of(TrackInfo.keyOf(ARTIST, TITLE), lines);
    }

    private static Object currentWorld() {
        try {
            Class<?> minecraft = Class.forName("net.minecraft.client.Minecraft");
            Object client = minecraft.getMethod("getInstance").invoke(null);
            Field field = minecraft.getField("level");
            return field.get(client);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            return null;
        }
    }

    private static boolean readDemoFlag() {
        try {
            Field demo = PreviewState.class.getDeclaredField("demo");
            demo.setAccessible(true);
            return demo.getBoolean(null);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            // Fail closed rather than clobber another preview user's state.
            throw new IllegalStateException("Cannot capture original preview state", ex);
        }
    }
}
