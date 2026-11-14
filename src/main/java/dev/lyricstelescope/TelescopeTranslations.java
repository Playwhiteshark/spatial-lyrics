package dev.lyricstelescope;

import java.util.Map;

/** The upstream menu translates labels via its custom Lang.tr() function. */
public final class TelescopeTranslations {
    private TelescopeTranslations() {}
    private static final Map<String,String> ENGLISH = Map.ofEntries(
      Map.entry("showlyrics_telescope.normal.header", "SPATIAL LYRICS — NORMAL MOVEMENT"),
      Map.entry("showlyrics_telescope.option.earlyFollow", "Earlier follow while running"),
      Map.entry("showlyrics_telescope.option.earlyFollow.desc", "Apply earlier on-foot follow using the original renderer and its Anchor Follow maximum. Disabled = exact original behaviour. Elytra and spyglass are unchanged."),
      Map.entry("showlyrics_telescope.option.followStart", "On-foot follow starts at"),
      Map.entry("showlyrics_telescope.option.followStart.desc", "Horizontal speed where following begins (default 4 blocks/s). Full selected intensity is reached one block/s later. Set to 3 to reach full intensity while walking at about 4.3 blocks/s."),
      Map.entry("showlyrics_telescope.option.followIntensity", "On-foot follow intensity"),
      Map.entry("showlyrics_telescope.option.followIntensity.desc", "0–100% of your existing original Anchor Follow setting at walking/sprinting speed. With original Anchor Follow 80%, intensity 100% gives at most 80% camera-translation following; 50% gives at most 40%. Elytra and spyglass remain unchanged."),
      Map.entry("showlyrics_telescope.header", "SPATIAL LYRICS — SPYGLASS"),
      Map.entry("showlyrics_telescope.option.spyglass", "Spyglass world lyrics"),
      Map.entry("showlyrics_telescope.option.spyglass.desc", "Place lyrics at a distant sky position or near raycast-hit terrain while scoping. Flight stabilization is configurable below."),
      Map.entry("showlyrics_telescope.option.lineLock", "Finish the current lyric before switching mode"),
      Map.entry("showlyrics_telescope.option.lineLock.desc", "Keep an existing lyric in its original normal or spyglass presentation until the next lyric begins."),
      Map.entry("showlyrics_telescope.option.variety", "Spyglass position variety"),
      Map.entry("showlyrics_telescope.option.variety.desc", "Vary where successive complete lyric lines appear around the spyglass view. 0% restores centred placement. Each line stays anchored once created."),
      Map.entry("showlyrics_telescope.option.sky", "Sky anchor distance"),
      Map.entry("showlyrics_telescope.option.sky.desc", "Maximum sky raycast/world-anchor distance when the view hits no nearby surface. Default 384 blocks; adjustable 32–512. Does not alter apparent text size or proxy distance. Very distant world-fixed lyrics may be clipped by render distance."),
      Map.entry("showlyrics_telescope.option.proxy", "Rendering proxy distance"),
      Map.entry("showlyrics_telescope.option.proxy.desc", "Bring very far text closer while correcting its apparent size. Larger values preserve more of the true distance but cost more depth precision."),
      Map.entry("showlyrics_telescope.option.apparent", "Apparent text size/distance"),
      Map.entry("showlyrics_telescope.option.apparent.desc", "Reference distance for the perceived scale of spyglass text. Smaller numbers make it appear bigger."),
      Map.entry("showlyrics_telescope.option.offset", "Surface clearance"),
      Map.entry("showlyrics_telescope.option.offset.desc", "Pull the world anchor slightly away from a raycast-hit block surface, to reduce clipping."),
      Map.entry("showlyrics_telescope.flight.header", "SPYGLASS — ELYTRA FLIGHT"),
      Map.entry("showlyrics_telescope.option.flightMode", "Flight stabilization"),
      Map.entry("showlyrics_telescope.option.flightMode.desc", "Automatic chooses ONCE for each new scoped flight lyric between true World-fixed and Strong follow, using current 3D speed and actual anchor distance. No switching or drift clamping after placement. Or manually choose either mode for comparison."),
      Map.entry("showlyrics_telescope.reset", "Reset Spatial Lyrics settings"),
      Map.entry("showlyrics_telescope.reset.desc", "Restores only this extension's spyglass options; leaves Show the Lyrics untouched."),
      Map.entry("showlyrics_telescope.lighting.header", "SPATIAL LYRICS — LIGHTING"),
      Map.entry("showlyrics_telescope.option.complementaryUnlit", "Complementary: ignore shadows on lyrics (experimental)"),
      Map.entry("showlyrics_telescope.option.complementaryUnlit.desc", "Requires a separate locally generated Spatial Lyrics-compatible Complementary pack. OFF = original normal rendering. ON tags ONLY Show the Lyrics glyph submissions so the compatible shaderpack bypasses its shadow/lighting calculation on those glyphs. Without the compatible pack leave OFF."),
      Map.entry("showlyrics_telescope.testlab.header", "SPATIAL LYRICS — TEST LAB"),
      Map.entry("showlyrics_telescope.testlab.interval", "Sample interval"),
      Map.entry("showlyrics_telescope.testlab.startstop", "Placement stream")
    );
    public static String translate(String key) { return ENGLISH.get(key); }
}
