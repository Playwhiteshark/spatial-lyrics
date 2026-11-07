package dev.lyricstelescope;

import java.util.Map;

/** The upstream menu translates labels via its custom Lang.tr() function. */
public final class TelescopeTranslations {
    private TelescopeTranslations() {}
    private static final Map<String,String> ENGLISH = Map.ofEntries(
      Map.entry("showlyrics_telescope.header", "TELESCOPE & WORLD DEPTH"),
      Map.entry("showlyrics_telescope.option.spyglass", "Spyglass world lyrics"),
      Map.entry("showlyrics_telescope.option.spyglass.desc", "Anchor distant lyrics in world space while scoping. The line remains stationary until it changes or scoping ends."),
      Map.entry("showlyrics_telescope.option.lineLock", "Finish the current lyric before switching mode"),
      Map.entry("showlyrics_telescope.option.lineLock.desc", "Choose normal or telescope presentation when each lyric first appears. Changing spyglass state cannot turn an existing line into the other style; its original look stays until the next lyric."),
      Map.entry("showlyrics_telescope.option.oneLine", "Single line while scoping"),
      Map.entry("showlyrics_telescope.option.oneLine.desc", "Temporarily replace scattered lyrics with the normal line layout while looking through the spyglass. Restores your selected layout afterwards."),
      Map.entry("showlyrics_telescope.option.mobs", "Depth-tested lyrics"),
      Map.entry("showlyrics_telescope.option.mobs.desc", "Let nearer geometry, including rendered mobs, obscure the text. This ALSO permits walls and terrain to occlude it; the effect depends on the rendering pipeline and is not guaranteed with shaders."),
      Map.entry("showlyrics_telescope.option.runningFollow", "Gentle following while running"),
      Map.entry("showlyrics_telescope.option.runningFollow.desc", "Allow normal lyrics to follow your movement gently at walking/sprinting speed, without changing their timing or the original follow setting."),
      Map.entry("showlyrics_telescope.option.runningStrength", "Running follow amount"),
      Map.entry("showlyrics_telescope.option.runningStrength.desc", "Percent of your movement followed at full sprint; the original Anchor Follow setting is still a multiplier. Defaults to 20%."),
      Map.entry("showlyrics_telescope.option.stationarySpyglass", "Keep telescope lyrics stationary"),
      Map.entry("showlyrics_telescope.option.stationarySpyglass.desc", "Prevent camera-follow motion from moving a telescope-anchored lyric when you travel. Preserves parallax; switch off to use the original speed following."),
      Map.entry("showlyrics_telescope.option.caves", "Cave-safe placement (experimental)"),
      Map.entry("showlyrics_telescope.option.caves.desc", "Try nearby alternate positions when a newly placed line is obstructed. Independent from spyglass. OFF by default."),
      Map.entry("showlyrics_telescope.option.sky", "Sky anchor distance"),
      Map.entry("showlyrics_telescope.option.sky.desc", "Maximum distance in blocks for a newly anchored spyglass lyric. This is its apparent world position, not the proxy rendering distance."),
      Map.entry("showlyrics_telescope.option.proxy", "Rendering proxy distance"),
      Map.entry("showlyrics_telescope.option.proxy.desc", "Bring very far text closer while correcting its apparent size. Larger values preserve more of the true distance but cost more depth precision."),
      Map.entry("showlyrics_telescope.option.apparent", "Apparent text size/distance"),
      Map.entry("showlyrics_telescope.option.apparent.desc", "Reference distance for the perceived scale of spyglass text. Smaller numbers make it appear bigger."),
      Map.entry("showlyrics_telescope.option.offset", "Surface clearance"),
      Map.entry("showlyrics_telescope.option.offset.desc", "Pull the world anchor slightly away from a raycast-hit block surface, to reduce clipping."),
      Map.entry("showlyrics_telescope.reset", "Reset Telescope settings"),
      Map.entry("showlyrics_telescope.reset.desc", "Restores only this extension's settings; leaves Show the Lyrics untouched.")
    );
    public static String translate(String key) { return ENGLISH.get(key); }
}
