package dev.lyricstelescope;

import java.util.Map;

/** The upstream menu translates labels via its custom Lang.tr() function. */
public final class TelescopeTranslations {
    private TelescopeTranslations() {}
    private static final Map<String,String> ENGLISH = Map.ofEntries(
      Map.entry("showlyrics_telescope.header", "SPATIAL LYRICS — SPYGLASS"),
      Map.entry("showlyrics_telescope.option.spyglass", "Spyglass world lyrics"),
      Map.entry("showlyrics_telescope.option.spyglass.desc", "Anchor distant lyrics in world space while scoping. The line remains stationary until it changes or scoping ends."),
      Map.entry("showlyrics_telescope.option.lineLock", "Finish the current lyric before switching mode"),
      Map.entry("showlyrics_telescope.option.lineLock.desc", "Keep an existing lyric in its original normal or spyglass presentation until the next lyric begins."),
      Map.entry("showlyrics_telescope.option.variety", "Spyglass position variety"),
      Map.entry("showlyrics_telescope.option.variety.desc", "Vary where successive complete lyric lines appear around the spyglass view. 0% restores centred placement. Each line stays anchored once created."),
      Map.entry("showlyrics_telescope.option.sky", "Sky anchor distance"),
      Map.entry("showlyrics_telescope.option.sky.desc", "Maximum distance in blocks for a newly anchored spyglass lyric. This is its apparent world position, not the proxy rendering distance."),
      Map.entry("showlyrics_telescope.option.proxy", "Rendering proxy distance"),
      Map.entry("showlyrics_telescope.option.proxy.desc", "Bring very far text closer while correcting its apparent size. Larger values preserve more of the true distance but cost more depth precision."),
      Map.entry("showlyrics_telescope.option.apparent", "Apparent text size/distance"),
      Map.entry("showlyrics_telescope.option.apparent.desc", "Reference distance for the perceived scale of spyglass text. Smaller numbers make it appear bigger."),
      Map.entry("showlyrics_telescope.option.offset", "Surface clearance"),
      Map.entry("showlyrics_telescope.option.offset.desc", "Pull the world anchor slightly away from a raycast-hit block surface, to reduce clipping."),
      Map.entry("showlyrics_telescope.flight.header", "SPYGLASS — ELYTRA FLIGHT"),
      Map.entry("showlyrics_telescope.option.flightMode", "Flight stabilization"),
      Map.entry("showlyrics_telescope.option.flightMode.desc", "Click to compare Adaptive hybrid (world-fixed until translation exceeds the allowed drift), Strong follow (v0.1.13), and World-fixed (true world-position geometry and natural perspective, grows on approach). Turning the camera alone never moves the world anchor. Applies to the next lyric."),
      Map.entry("showlyrics_telescope.option.drift", "Hybrid allowed angular drift"),
      Map.entry("showlyrics_telescope.option.drift.desc", "How far a line may drift from its initial angle due to flying before adaptive stabilization moves it. Higher values feel more world-anchored. Only affects Adaptive hybrid."),
      Map.entry("showlyrics_telescope.reset", "Reset Spatial Lyrics settings"),
      Map.entry("showlyrics_telescope.reset.desc", "Restores only this extension's spyglass options; leaves Show the Lyrics untouched."),
      Map.entry("showlyrics_telescope.testlab.header", "SPATIAL LYRICS — TEST LAB"),
      Map.entry("showlyrics_telescope.testlab.interval", "Sample interval"),
      Map.entry("showlyrics_telescope.testlab.startstop", "Placement stream")
    );
    public static String translate(String key) { return ENGLISH.get(key); }
}
