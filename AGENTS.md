# Spatial Lyrics — repository development rules

**Canonical project:** Playwhiteshark/show-the-lyrics-upgrade. The current source-controlled, independent add-on is Minecraft 26.3 / Fabric with the separately installed Show the Lyrics 2.0.2+26.3.

## Source/build contract — supersedes all historical repair-kit notes

- **Build ONLY from \`src/main/java\` and \`src/main/resources\` using Fabric Loom / Gradle and Java 25.** Do not reinstate the deleted \`buildtools\` bytecode patchers, \`legacy-0.1.0.jar\`, or the old \`src/dev\` duplicate source tree.
- \`build.py\` and \`scripts/test_isolated.py\` are compatibility launchers for the **Gradle build**, not independent compilers. The canonical command is \`gradle --no-daemon clean build\` (Java 25, Gradle 9.9.0); the clean GitHub Actions workflow is the reference and does not need any user-local binary.
- Fabric Loom 1.19.4, Minecraft 26.3, Loader 0.19.5, and external **Show the Lyrics 2.0.2 Fabric** are version-pinned. Its public CurseMaven file \`1707626:9466706\` is a \`compileOnly\` dependency. **Never vendor or redistribute the original All Rights Reserved JAR, its assets or its source.**
- The upstream renderer's nested \`CameraView\` is private. A tiny **source-only compile signature bridge** resides in \`src/compileOnlyStubs\`, compiled only to enable our authored Mixin's matching descriptors. It MUST NOT ship with the mod. \`scripts/verify_source_only.py --jar\` enforces class isolation.
- Reconstructed \`TelescopeLogic.java\` contains ONLY currently enabled v0.1.7 world-space anchor/proxy logic. \`LyricsRendererMixin.java\` contains ONLY three active \`placeAnchor\`/ \`pushAnchor\` hooks. Discarded cave-rescue, forced LINES and depth override experiments are absent from the new Mixin.
- Keep \`main\` canonical, PRs small, and do not add compiled JARs or ZIPs to Git. GitHub Actions artifacts may be retained temporarily to test source-build candidates; publish a release only after full build and gameplay acceptance.

## Runtime and feature constraints

- **v0.1.7 user-tested gameplay is the regression reference.** v0.1.8-source-candidate is a SOURCE-BUILD MIGRATION, not an accepted gameplay release until the user launches it successfully with the original Show the Lyrics 2.0.2.
- User's actual original settings: LINES, textDistance3D 15, sideSpread3D 50, speedLead3D 2, anchorFollow3D 1, keepOnScreen3D true, seeThroughWalls3D true, fontScale 1.25. Add-on: sky 192, proxy 64, apparent 102, clearance 0.35, per-line transition lock on.
- v0.1.6 introduced per-line bounded **Spyglass position variety** (0% = centred), and the user confirmed 70% improved positions but still clusters vertically. v0.1.7 added an in-world **Test Lab** using upstream PreviewState with synthetic 1/2/4s lines; user confirmed it works.
- Preserve upstream lyric timing, Spotify state, glyph rendering, shader pipeline, original LINES/SCATTER layout and player settings. No second renderer, telemetry, background process or world scan.
- Future changes must be isolated: vertical distribution issue #5, elytra near/large text issue #6, predictive placement issue #2. **Do not fix them inside the source migration.** Test only changes that are actually touched; do not force repeated checks of accepted anchoring/transition behaviour.
- New user-toggleable options belong inside the ORIGINAL Show the Lyrics settings menu; no Mod Menu dependency.
- Original Show the Lyrics is All Rights Reserved. This independent add-on must not package it or imply its license is MIT.

## Build acceptance

1. Clean PR GitHub runner compiles full source with Gradle 9.9.0 / Java 25 and no legacy binary.
2. \`test\` and \`scripts/verify_source_only.py --jar\` pass; output contains no \`com/showthelyrics\`, Minecraft, JOML or Mixin library classes.
3. User checks the source-built candidate starts in Minecraft, Test Lab works, spyglass keeps variety/world anchoring/line lock, and original settings survive. Until then retain working v0.1.7 for rollback.
4. Source and docs stay aligned with actual CI and game evidence. Do not label static success as runtime acceptance.
