import dev.lyricstelescope.SpyglassPlacement;

public final class SpyglassPlacementTest {
    public static void main(String[] args) {
        for (int index = 0; index < 32; index++) {
            var centered = SpyglassPlacement.choose(index, 0);
            if (!centered.centered()) throw new AssertionError("0% must exactly match legacy centre");
            var moved = SpyglassPlacement.choose(index, 70);
            if (moved.centered()) throw new AssertionError("default must be off-centre");
            if (Math.abs(moved.yawDegrees()) > 1.9f || Math.abs(moved.pitchDegrees()) > 1.05f)
                throw new AssertionError("outside conservative spyglass angle");
            if (!moved.equals(SpyglassPlacement.choose(index, 70)))
                throw new AssertionError("choice must be stable for the line");
            if (!moved.equals(SpyglassPlacement.choose(index + 8, 70)))
                throw new AssertionError("pattern should repeat");
            if (index > 0 && moved.equals(SpyglassPlacement.choose(index - 1, 70)))
                throw new AssertionError("successive scoped lyrics should vary");
        }
        if (!SpyglassPlacement.choose(0, -100).centered()) throw new AssertionError("negative must centre");
        if (!SpyglassPlacement.choose(0, Double.NaN).centered()) throw new AssertionError("invalid must centre");
        if (!SpyglassPlacement.choose(3, 1000).equals(SpyglassPlacement.choose(3, 100)))
            throw new AssertionError("upper clamp");
        System.out.println("PASS: 0%-legacy, bounded alternating angles, stable choice, clamped input");
    }
}
