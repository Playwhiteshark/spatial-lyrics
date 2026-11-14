# v0.1.21 — ACTUAL SHADER-SHADOW BYPASS EXPERIMENT

**Objective:** Complementary Unbound should leave the actual world-space lyric glyphs unshadowed, while lighting other objects normally. v0.1.20's glow-only feature **did not address this** and has been removed.

## Why a shaderpack-side integration is required

The exact original Show the Lyrics 2.0.2 Minecraft 26.3 renderer submits glyphs with packed-light `15728880` (fullbright). That protects against the normal Minecraft lightmap, but Complementary's `DoLighting` independently computes sunlight, normal-dependent shading and shadow-map darkening on those pixels. Passing fullbright again is a no-op.

Iris's documentation warns that arbitrary new custom core shaders cannot reliably override shaderpack programs, especially while retaining a shaderpack's G-buffer outputs, depth and downstream effects. The proposed fix is therefore **coordinated and specifically compatible with Complementary** rather than pretending to work for all packs without modifications.

## Implementation — **two explicit opt-ins**

1. In the add-on, default OFF setting **Show the Lyrics → Advanced → Lighting → Complementary: ignore shadows on lyrics (experimental)** modifies only the existing original `Lyrics3DRenderer.lambda$render$0 -> OrderedSubmitNodeCollector.submitText` packed light argument. It replaces original UV2=240/240 with a reserved tag UV2=248/248 (`0x00F800F8`) **only when enabled**. All normal rendering, sizes, glyph colors/alpha, see-through depth modes, animations and positions are untouched. Other Minecraft text and world geometry are not tagged.
2. `scripts/make_complementary_lyrics_unlit.py` accepts a **user-owned local Complementary Unbound ZIP**, validates its expected program structure, and creates a **separate, new ZIP** suffixed `-SpatialLyricsUnlit.zip`. Original archive is byte-for-byte untouched. It copies all original shader files and locally adjusts only three programs:
    - `shaders/program/gbuffers_textured.glsl`
    - `shaders/program/gbuffers_entities.glsl`
    - `shaders/program/gbuffers_block.glsl`

   Each program adds a flat per-vertex tag read directly from `gl_MultiTexCoord1` **before** the shaderpack's normal `GetLightMapCoordinates()` clamps the UV2 to 0..1. For a tagged glyph, the fragment shader **skips the original `DoLighting` invocation**. All other fragments continue to execute the original call. Fog, alpha, gbuffer outputs, depth test, other render effects, and final underwater distortion are still in their original passes.

### How to make and select the local pack (Windows)

Close Minecraft first. From the repository folder:

```powershell
python scripts/make_complementary_lyrics_unlit.py "C:\\Users\\<your-user>\\AppData\\Roaming\\.minecraft\\shaderpacks\\ComplementaryUnbound.zip"
```

Replace the ZIP path with the exact file in your own `shaderpacks` folder. The script never assumes the install location and **never overwrites the original**. It prints the newly generated ZIP path. Start Minecraft, select the new `-SpatialLyricsUnlit.zip` in Iris, then enable the add-on's compatibility toggle. To revert, disable the add-on toggle and select the original pack.

**Do NOT enable the mod toggle with unpatched packs, vanilla or another shaderpack**: UV2=248 is deliberately above Minecraft's normal 240 maximum and may cause undefined text appearance until the patch handles it. The original mode is identity.

## Important unverified assumptions

- Minecraft 26.3's font submit and Iris preserve raw UV2 values 248/248 in shader vertex input. Java compilation can verify the Mixin reference, but not the GPU vertex attribute transport.
- The world glyph rendering pass is one of the three target `gbuffers_*` programs. Rendering into a different Iris pass would leave the shadow problem unchanged. The script patches three candidates rather than indiscriminately changing the entire world.
- Complementary pack structure and `DoLighting` call match the source currently published by ComplementaryDevelopment. The script **fails closed** if its anchors do not match, and does not create a partial output.
- Bypassing `DoLighting` may alter brightness/color management in addition to removing shadows. Visual comparison and possible color correction will be required. Other shaderpack compositing could still dim glyphs later.
- Shaderpack modifications are **local, optional and user-initiated**. Do not distribute any derivative Complementary ZIP or commit copied shaders into this repository.

## Acceptance tests (needed before calling this fixed)

1. Start with the original Complementary Unbound, mod toggle OFF. Verify 0.1.19 original text is unchanged, including spyglass, elytra and renderer alpha.
2. Select the separate patched Unbound ZIP, enable mod toggle. If shader compilation fails or lyric pixels disappear/turn black, disable immediately, record shader logs and investigate raw UV2 transport.
3. Test Test Lab lyrics stationary: direct sun, rotate view up/down, then cast a wall/tree shadow over text. **The glyph color should stay consistently unshadowed even if the environment darkens.** If only the glow changes, the patch failed.
4. Confirm normal terrain still has shadows. Confirm wall occlusion still applies when original See Through Walls is OFF and original mode remains when ON.
5. Underwater in Complementary with `UNDERWATER_DISTORTION` enabled: lyric still bends with scene, not a HUD overlay.
6. Check night/caves and foliage, different colors/outlines/previous lines, FPS.
7. Return to original pack and set toggle OFF. Original lighting must return without stale state. No original ZIP changed.

**Status:** Automated compilation, original-binary inspection and synthetic patch generation are necessary but not sufficient. Do not close #30 or promise a finished shadow fix until in-game validation succeeds.

## Sources

- Complementary: https://github.com/ComplementaryDevelopment/ComplementaryReimagined/blob/main/shaders/program/gbuffers_textured.glsl
- Complementary lightmap clamp: https://github.com/ComplementaryDevelopment/ComplementaryReimagined/blob/main/shaders/lib/util/commonFunctions.glsl
- Complementary final underwater warp: https://github.com/ComplementaryDevelopment/ComplementaryReimagined/blob/main/shaders/program/final.glsl
- Iris core-shader compatibility: https://github.com/IrisShaders/Iris/blob/26.1/docs/development/compatibility/core-shaders.md
