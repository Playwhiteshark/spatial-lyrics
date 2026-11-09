package dev.lyricstelescope;

import com.showthelyrics.render.PreviewState;
import com.showthelyrics.lyrics.Lyrics;
import net.minecraft.client.Minecraft;
import java.lang.reflect.Field;

/** Does not launch Minecraft; verifies the synthetic source and cleanup. */
public final class TestLabTest {
    private static void check(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }
    private static boolean demo() throws Exception {
        Field field = PreviewState.class.getDeclaredField("demo");
        field.setAccessible(true);
        return field.getBoolean(null);
    }
    public static void main(String[] args) throws Exception {
        Minecraft.getInstance().level = new Object();
        check(TestLab.intervalSeconds() == 1, "first rate 1s");
        check(TestLab.elapsedMillis(2_000_000_000L, 2_999_000_000L, 1000) == 999, "first lyric");
        check(TestLab.elapsedMillis(2_000_000_000L, 3_000_000_000L, 1000) == 1000, "second lyric boundary");
        check(TestLab.elapsedMillis(2_000_000_000L, 10_000_000_000L, 1000) == 0, "eight lyric loop");
        check(TestLab.elapsedMillis(2_000_000_000L, 1_000_000_000L, 1000) == 0, "clock backwards safe");
        check(TestLab.makeLyrics(1000).lines().size() == 8, "eight lines");
        Lyrics lyrics = TestLab.makeLyrics(1000);
        for (int i = 0; i < 8; i++) {
            check(lyrics.lines().get(i).startMs() == 1000L * i, "start times");
            check(lyrics.lines().get(i).endMs() == 1000L * (i+1), "end times");
            check(lyrics.lines().get(i).text().equals(String.format("Test %02d", i+1)), "texts");
        }
        check(!demo(), "no demo before");
        check(TestLab.start(), "start world");
        check(demo(), "native demo enabled");
        check(TestLab.isActive(), "active in same world");
        check(TestLab.syntheticTrack().getDurationMs() == 8000, "duration");
        check(TestLab.syntheticLyrics().lines().size() == 8, "fixture wired");
        TestLab.stop();
        check(!demo(), "demo restored after stop");
        TestLab.nextInterval();
        check(TestLab.intervalSeconds() == 2, "2s rate");
        TestLab.nextInterval();
        check(TestLab.intervalSeconds() == 4, "4s rate");
        TestLab.nextInterval();
        check(TestLab.intervalSeconds() == 1, "rate wraps");
        check(TestLab.start(), "restarted");
        Minecraft.getInstance().level = new Object();
        check(!TestLab.isActive(), "auto stops on world change");
        check(!demo(), "demo off after world change");
        PreviewState.setDemo(true);
        check(TestLab.start(), "start with existing preview");
        TestLab.stop();
        check(demo(), "prior preview state preserved");
        PreviewState.setDemo(false);
        Minecraft.getInstance().level = null;
        check(!TestLab.start(), "no test when not in world");
        System.out.println("PASS: fixture timings, 8 unique lines, 1/2/4s selection, start/stop and world cleanup");
    }
}
