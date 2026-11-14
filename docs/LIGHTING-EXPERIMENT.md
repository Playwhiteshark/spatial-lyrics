# Spatial Lyrics v0.1.20 — lighting investigation and experimental workaround

**The original 3D text lighting/shader issue is not yet proven fixed.** This branch adds only an opt-in visual assist while preserving the accepted 0.1.19 placement/spyglass/recorder and original rendering.

## Confirmed using actual compiled upstream Java bytecode

The original externally downloaded **Show the Lyrics 2.0.2 / Minecraft 26.3** `Lyrics3DRenderer.lambda$render$0` pushes constant `15728880` into `OrderedSubmitNodeCollector.submitText(...)`. This is Minecraft's `0x00F000F0` fullbright packed-light value.

Therefore **forcing packed light to fullbright cannot solve this reported brightness problem**. The original already does it. The exact original `drawGlow` method invokes `GlowLetters.gain(int):float` and renders through original `GlowMesh`/`GlowSink`. A CI bytecode audit checks both paths without redistributing the upstream copyrighted JAR.

Complementary's `gbuffers_textured.glsl` runs sun, normal and shadow lighting via `DoLighting`, which can darken a fully-lit textured quad. Complementary's `final.glsl` applies `UNDERWATER_DISTORTION` to the final world-scene color. Iris explicitly warns custom core shaders cannot be generically composited with all shaderpack render programs.

## Small original-renderer-only experiment

**Show the Lyrics → Advanced → Lighting → Enhanced lyric glow (experimental)** is **OFF by default**.

ON raises only the input argument of the *existing* original `GlowLetters.gain(int)` call to a minimum of 65. This uses an upstream function and geometry, not a new renderer; it preserves the original glyphs, fullbright packed light, depth mode, shadow-through-walls, camera-facing transform, lyric timing, font, actual opacity and appearance with the switch OFF.

**It does not remove or correct shader-derived directional shadows.** It can improve perceived glow/contrast only in environments where the upstream glow pass actually renders. When upstream glow amount is zero or `ShaderCompat.packLosesSoftLight()` skips glow, the switch can be ineffectual. We must not describe this workaround as a verified light fix.

The same world-space pass should continue to participate in the shaderpack's final underwater distortion. That is a reasoned expectation from the published shader structure, **not a substitute for in-game tests**.

## Acceptance tests

1. With recording OFF, switch lighting assist OFF. Compare normal, spyglass, on-foot, elytra, previous line, outlines/shadow-through-walls against 0.1.19. There must be **no differences**.
2. Use the built-in original Test Lab with an ordinary nonzero original Glow Amount. Toggle assist ON/OFF while standing still to see whether the original glow pass responds. Also test Glow Amount = 0.
3. Complementary Unbound: day in direct sunlight vs wall/tree shadows, look up/down at the same text, night, cave. Does underlying glyph shading persist? **If yes, issue #30 remains open.**
4. Walk underwater with the shaderpack option UNDERWATER_DISTORTION enabled. No independent screen overlay should appear; original waviness and occlusion should remain.
5. Test original See Through Walls ON/OFF, a second shaderpack, and no shaderpack.
6. Check frame timings and startup log: optional injection `require=0` prevents hard failure if the original method cannot be found, but can also silently leave the assist ineffective if unsupported. The bytecode-audit test only checks the JAR, not runtime Mixin application.

## What would be needed for a genuine fix

A compatible **world-space emissive/unlit glyph material**, retaining block depth/occlusion, original glyph rendering and the final screen-space underwater effect. This is not the same as a lightmap fullbright change. A generic independent core shader cannot be guaranteed under Iris (see Iris shader compatibility docs). A future opt-in shaderpack-specific renderer integration might be possible but requires separate source/visual validation.

Do **not** use `Font.DisplayMode.SEE_THROUGH` as a lighting shortcut; it changes wall occlusion. Do **not** insert a HUD overlay; that loses the 3D placement and underwater behavior.

Sources:
- https://github.com/ComplementaryDevelopment/ComplementaryReimagined/blob/main/shaders/program/gbuffers_textured.glsl
- https://github.com/ComplementaryDevelopment/ComplementaryReimagined/blob/main/shaders/program/final.glsl
- https://github.com/IrisShaders/Iris/blob/26.1/docs/development/compatibility/core-shaders.md
