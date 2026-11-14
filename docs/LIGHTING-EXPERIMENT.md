## v0.1.23 — player setup supersedes v0.1.22 manual Iris selection

**One control:** **Show the Lyrics → Advanced → Lighting → Turn ON/OFF shadow-free lyrics**. First-time creation requires two taps (review third-party license/local copy, then confirm); afterward activation and restoration are automatic. No command line or manual second-pack selection. A dedicated **Restore original now** action always disables glyph tagging first, then attempts to reload the original Complementary Unbound shaderpack.

**Compatibility strategy:** Iris 26.3's public API exposes `IrisApiConfig.setShadersEnabledAndApply` (save and reload), but **does not offer a public named-pack setter**. The mod uses read-only loaded-pack detection with `Iris.getCurrentPackName` and a version-specific reflected call to Iris's existing `IrisConfig.setShaderPackName` within an explicit user action, followed by public apply/reload. Validate actual loaded pack and rollback if mismatch or compilation failure. Never edit `iris.properties` directly.

**Settings:** Iris source confirms each shaderpack has an adjacent `ZIP_NAME.zip.txt` options sidecar. The active pack is source-of-truth: original→generated immediately before enabling, generated→original on disable. Existing destination options are backed up first in `config/spatial-lyrics/shader-options-backup`; verify original sidecar unchanged since activation before copying back, and decline clobbering independent edits. Settings are synchronized **at switching boundaries**, not continuously while modes are unchanged. No shaderpack `.zip` is overwritten, moved or deleted.

**Runtime status still experimental:** no live GPU verification that 248/248 UV2 reaches the intended Complementary shader path; no proof of shadow-free glyph pixels, correct underwater distortion or depth occlusion. Keep #30 open. The local user-generated derivative remains subject to the installed Complementary license. The default OFF remains original rendering.

---

# v0.1.22 — in-game guided compatibility manager (current)

This supersedes the earlier developer CLI instructions below. **Do not tell players to run Python or to edit third-party shader files manually.** In Show the Lyrics → Advanced → Lighting there is a guided **Open Iris → Prepare (review + confirm) → Open Iris/choose generated ZIP → Enable** sequence with a dedicated always-available **Restore original now** control.

### Implementation
- `LightingCompatibility`: optional Iris presence, public API shader-active check and Iris shader-selector UI. Read-only reflection of the current Iris selected shaderpack name (no internal config writes); if absent, fail closed. Per-instance shaderpacks directory via Iris path reflection/fallback `FabricLoader.getGameDir()/shaderpacks`, not global Windows assumptions. Stores only a minimal generated-file/source record in `config/spatial-lyrics-lighting.properties`.
- `LocalShaderpackCopy`: bounded ZIP validation, three exact program modifications in a **new uniquely named** ZIP from the user's original, Java-only, async worker to avoid blocking gameplay, atomic temp output, no deletes or overwrites of original archives. `ComplementaryShaderPatch` is the independently tested GLSL transformer.
- **Safety invariant**: `LyricsRendererMixin` calls `LightingCompatibility.shouldTag()`. It only sends UV2=248/248 if the mod switch is ON, Iris confirms shaders are active, selected pack matches the locally recorded generated name, and the verified file retains the intended marker. All other circumstances return exact upstream UV2=240/240. The legacy v0.1.21 setting is reset OFF once on upgrade. The reader can always press Restore original now without touching a ZIP.
- **License**: Complementary license 1.7 distinguishes normal use and code modifications. The in-game review discloses modifications and explicitly requires user confirmation; do not redistribute derived shaderpack files and verify the installed pack's terms. No shaderpack sources are committed here.

### Real acceptance (still mandatory)
- In actual Minecraft 26.3 with Iris and Complementary Unbound: 1) verify matching original ZIP recognised and setup controls work without commands; 2) confirm generated ZIP compiles; 3) compare text in daylight/wall/tree shadows and rotating up/down; 4) confirm terrain remains normally shadowed; 5) verify regular wall-depth occlusion, outline, glow, spyglass/elytra, Test Lab and underwater final distortion; 6) change pack or disable shaders while mode is ON and confirm it returns **immediately to untagged original text**; 7) Restore and reselect original; 8) check performance and logs.
- If Iris 26.3 doesn't preserve the UV2=248 sentinel, or text runs through an unexpected pass, this won't fix shadows. **No claim of completed visual fix until real gameplay.**
- A truly shaderpack-independent solution remains [issue #37](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/37). The Iris public API `assignPipeline` is *not* a shortcut: standard glyph vertices and emissive entity vertices use different formats. Don't globally modify text or silently bridge incompatible formats.

---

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

### Retired developer CLI prototype (v0.1.21 only; NOT the player path)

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
