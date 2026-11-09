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
      Map.entry("showlyrics_telescope.option.oneLine.desc", "Optional fallback that forces SCATTER to LINES only while scoping. OFF by default so your original layout remains unchanged."),
      Map.entry("showlyrics_telescope.option.mobs", "Depth-tested lyrics"),
      Map.entry("showlyrics_telescope.option.mobs.desc", "Explicitly opt into normal depth-tested text (walls, terrain and some mobs can obscure it). Original See Through Walls takes precedence. OFF by default."),
      Map.entry("showlyrics_telescope.option.runningFollow", "Gentle following while running"),
      Map.entry("showlyrics_telescope.option.runningFollow.desc", "Allow normal lyrics to follow your movement gently at walking/sprinting speed, without changing their timing or the original follow setting."),
      Map.entry("showlyrics_telescope.option.runningStrength", "Running follow amount"),
      Map.entry("showlyrics_telescope.option.runningStrength.desc", "Independently follows 0–100% of your movement at running speed, even when original Anchor Follow is set low. Defaults to 20%."),
      Map.entry("showlyrics_telescope.option.stationarySpyglass", "Keep telescope lyrics stationary"),
      Map.entry("showlyrics_telescope.option.stationarySpyglass.desc", "Normally keep telescope words world-fixed for parallax. Elytra-aware following can override this while gliding."),
      Map.entry("showlyrics_telescope.option.elytraAware", "Follow during elytra flight (experimental)"),
      Map.entry("showlyrics_telescope.option.elytraAware.desc", "During elytra gliding, allow original high-speed following and carry the telescope anchor with the player. OFF restores world-fixed behaviour."),
      Map.entry("showlyrics_telescope.option.caves", "Cave-safe placement (experimental)"),
      Map.entry("showlyrics_telescope.option.caves.desc", "Experimental visibility rescue in caves/forests. Corrects placement-dependent text scale. OFF by default."),
      Map.entry("showlyrics_telescope.option.caveMinimum", "Cave rescue minimum distance"),
      Map.entry("showlyrics_telescope.option.caveMinimum.desc", "Reject alternate lyric positions closer than this distance, avoiding text right in your face."),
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
