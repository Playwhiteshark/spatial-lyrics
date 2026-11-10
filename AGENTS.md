# Spatial Lyrics — repository development rules

**Canonical project:** Playwhiteshark/show-the-lyrics-upgrade. The current source-controlled, independent add-on is Minecraft 26.3 / Fabric with the separately installed Show the Lyrics 2.0.2+26.3.

## Source/build contract — supersedes all historical repair-kit notes

- **Build ONLY from \`src/main/java\` and \`src/main/resources\` using Fabric Loom / Gradle and Java 25.** Do not reinstate the deleted \`buildtools\` bytecode patchers, \`legacy-0.1.0.jar\`, or the old \`src/dev\` duplicate source tree.
- \`build.py\` and \`scripts/test_isolated.py\` are compatibility launchers for the **Gradle build**, not independent compilers. The canonical command is \`gradle --no-daemon clean build\` (Java 25, Gradle 9.9.0); the clean GitHub Actions workflow is the reference and does not need any user-local binary.
- Fabric Loom 1.19.4, Minecraft 26.3, Loader 0.19.5, and external **Show the Lyrics 2.0.2 Fabric** are version-pinned. Its public CurseMaven file \`1707626:9466706\` is a \`compileOnly\` dependency. **Never vendor or redistribute the original All Rights Reserved JAR, its assets or its source.**
- The upstream renderer's nested \`CameraView\` is private. A tiny **source-only compile signature bridge** resides in \`src/compileOnlyStubs\`, compiled only to enable our authored Mixin's matching descriptors. It MUST NOT ship with the mod. \`scripts/verify_source_only.py --jar\` enforces class isolation.
- Reconstructed \`TelescopeLogic.java\` contains ONLY currently enabled v0.1.7 world-space anchor/proxy logic. \`LyricsRendererMixin.java\` contains ONLY three active \`placeAnchor\`/ \`pushAnchor\` hooks. Discarded cave-rescue, forced LINES and depth override experiments are absent from the new Mixin.
- Keep \`main\` canonical, PRs small, and do not add compiled JARs or ZIPs to Git. GitHub Actions artifacts may be retained temporarily to test source-build candidates; publish a release only after full build and gameplay acceptance.

## v0.1.10 user-requested diagnostic and generator correction

The user reports v0.1.9 still generates a wider-than-tall, centre-concentrated rectangle in real Minecraft. The root algorithm remained only eight repeating yaw/pitch pairs. v0.1.10 jointly adds the two requested related changes:
- `SpyglassPlacement`: 64 deterministic camera-local angular positions arranged in a disk (every eight new lines cover all angular sectors). No changes to `TelescopeLineGate`, `TelescopeLogic`, original renderer, proxy/world anchoring, settings slider, transition lock, or Test Lab's music-independent synthetic lyrics. 0% = exact centred.
- `DistributionPreviewScreen`: standalone read-only **Minecraft 26.3 GUI Screen** opened from a Test Lab button in the original Advanced page. It calls the SAME generator used by real lyrics to display 64 point positions simultaneously; highlights the next eight scoped positions using the read-only `TelescopeLineGate.nextScopedLyricIndex()` counter; short sample labels can be toggled for a dots-only anchor map; returns to the original menu. Its circle represents the configured ANGULAR envelope; do not claim this is a measured pixel projection or change screen FOV behavior to force agreement. Compare with existing in-world Test Lab.
- If the raw angular map is round but in-world lyric *centres* still form a rectangle, diagnose pixel projection, actual zoom FOV, existing glyph dimensions, crop and proxy behaviour separately. Do not bundle such speculation into this release.
- Use the **clean full-source Fabric Loom / Java25 build**; no historical JAR. Add representative targeted JUnit generator tests and Minecraft GUI source compile. No unrelated elytra or predictor modifications. Track gameplay results in issue #5; user tests only those new behaviours.

## Confirmed baseline and current one-change candidate

- The user **confirmed v0.1.8 full-source migration works in Minecraft**, including launching, normal/spyg​lass Test Lab and stopping the stream. It is the accepted runtime/build foundation. See closed issue #1. Do not repeat migration acceptance tests in future positioning versions.
- **v0.1.9 changes only `SpyglassPlacement.DIRECTIONS[*][1]` (vertical pitch)**. The existing horizontal yaw array, layout, renderer, all other Java classes, slider semantics and Test Lab remain unchanged. The new eight-point sequence alternates above/below with 4 of each, eliminating near-vertical-centre pitches at default 70%.
- The focused in-game acceptance is to run Test Lab at 1s/lyric while scoped and observe all eight line positions, comparing to the earlier centre bias. No requirement to recheck already-confirmed world anchoring, transition lock or unrelated elytra. Roll back to working v0.1.8 if this distribution is undesirable.
- Independent elytra size/near-anchor correction is issue #6, only after position distribution acceptance.

## Runtime and feature constraints

- **v0.1.8 full-source migration is user-tested and accepted as the regression reference.** v0.1.9 is a pitch-distribution-only test candidate, not yet accepted.
- User's actual original settings: LINES, textDistance3D 15, sideSpread3D 50, speedLead3D 2, anchorFollow3D 1, keepOnScreen3D true, seeThroughWalls3D true, fontScale 1.25. Add-on: sky 192, proxy 64, apparent 102, clearance 0.35, per-line transition lock on.
- v0.1.6 introduced per-line bounded **Spyglass position variety** (0% = centred), and the user confirmed 70% improved positions but still clusters vertically. v0.1.7 added an in-world **Test Lab** using upstream PreviewState with synthetic 1/2/4s lines; user confirmed it works.
- Preserve upstream lyric timing, Spotify state, glyph rendering, shader pipeline, original LINES/SCATTER layout and player settings. No second renderer, telemetry, background process or world scan.
- Future changes must be isolated: vertical distribution issue #5, elytra near/large text issue #6, predictive placement issue #2. **Do not fix them inside the source migration.** Test only changes that are actually touched; do not force repeated checks of accepted anchoring/transition behaviour.
- New user-toggleable options belong inside the ORIGINAL Show the Lyrics settings menu; no Mod Menu dependency.
- Original Show the Lyrics is All Rights Reserved. This independent add-on must not package it or imply its license is MIT.

## Build acceptance

1. Clean PR GitHub runner compiles full source with Gradle 9.9.0 / Java 25 and no legacy binary.
2. \`test\` and \`scripts/verify_source_only.py --jar\` pass; output contains no \`com/showthelyrics\`, Minecraft, JOML or Mixin library classes.
3. The source-built v0.1.8 passed user gameplay verification. For future changes, test only the new feature; keep v0.1.8 as a known-working rollback.
4. Source and docs stay aligned with actual CI and game evidence. Do not label static success as runtime acceptance.
