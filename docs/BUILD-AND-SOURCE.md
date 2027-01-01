# Spatial Lyrics — full-source build

## Architecture, 9 November 2026

The former Python repair script merged source classes with an **ignored compiled \`legacy-0.1.0.jar\`** and rewrote Mixin method references. That architecture was inadequate and is **RETIRED**. The complete active add-on source is now version-controlled under \`src/main/java\`, including a first-party reconstruction of our own spyglass renderer logic and the Mixin previously available only in bytecode. No old JAR or classfile patcher participates in the build.

The original proprietary **Show the Lyrics** mod remains a separate, unmodified compile-time/runtime dependency; it is **not included in the output JAR**.

### Requirements

- JDK **25**, Gradle **9.9.0**. CI provisions both on a clean GitHub runner.
- Gradle plugin **Fabric Loom 1.20.2**.
- Minecraft **26.4.1**, Fabric Loader **0.20.1**.
- Original Show the Lyrics **2.2.4+26.4.1 Fabric**, declared via CurseMaven \`curse.maven:show-the-lyrics-1707626:10529162\` with Gradle \`compileOnly\` (and \`testRuntimeOnly\`, for the startup check), from the official publicly available distribution.
- Internet access for Gradle to resolve pinned dependencies. No local Minecraft instance, legacy binaries, credentials, source kit or manual JAR copy is needed.

### Build

\`\`\`bash
gradle --no-daemon clean build
python3 scripts/verify_source_only.py --jar
\`\`\`

Or use **GitHub Actions → Full-source Fabric build** to create a tested JAR as a temporary workflow artifact. The old \`python build.py\` command is retained only as a Desktop Tools compatibility wrapper around Gradle, not as a second build system.

The original renderer has a **private nested CameraView record**. \`src/compileOnlyStubs/java\` holds a minimal source-only public signature bridge so our Mixin compiles against its existing binary ABI. The isolated bridge is never packaged. This is not a recovered compiled JAR or a second renderer.

### Validation gates

- Clean GitHub Actions \`gradle clean build\` must succeed without \`buildtools/legacy-0.1.0.jar\` or any other untracked local input.
- Source \`TelescopeLogic\` and \`LyricsRendererMixin\` exist, and neither the Gradle build nor build.py references legacy patchers.
- JAR contains ONLY independent \`dev/lyricstelescope\` add-on code, metadata and mixin configuration; no \`com/showthelyrics\`, \`net/minecraft\`, \`org/joml\`, \`com/mojang\` or \`org/spongepowered\` compiled classes.
- Java source and test compilation pass. The source migration must be verified **in Minecraft** before replacing user-tested v0.1.7; CI alone cannot establish shader/Fabric runtime parity.

### What stays unchanged

Current user-tested gameplay **v0.1.7** remains the reference: LINES original layout, world-stationary spyglass anchors, current position variety and 0% fallback, per-lyric presentation lock, and synthetic in-world Test Lab. The source migration intentionally does not change elytra scaling, vertical distribution, cave rescue, on-foot follow, or predictive placement.

The compiled original v0.1.0–v0.1.7 binary history is retained as **version/hash/provenance documentation and Git history**, not current build inputs. Do not use historical source repair kits to build new releases. This isolated architectural migration is tracked in issue show-the-lyrics-upgrade#1 and PR show-the-lyrics-upgrade#16.
