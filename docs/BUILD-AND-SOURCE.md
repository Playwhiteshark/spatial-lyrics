# Current build and source completeness

This repository was migrated after v0.1.3 from small local author-created repair kits, **not** from a proper Fabric Loom project. Source written for versions 0.1.1–0.1.3 is available as Java; the initial 0.1.0 renderer exists only as an **independent add-on compiled JAR** (`legacy-0.1.0.jar`), not complete Java source. That is a known architectural limitation, not a small missing configuration.

The historical `build.py` does the following:

1. Compile source in `src/` plus compile-only API stubs with `javac --release 21`.
2. Read `buildtools/legacy-0.1.0.jar` (our experimental add-on JAR, not upstream Show the Lyrics).
3. Correct class-retention metadata on the legacy `LyricsRendererMixin` class.
4. Redirect three original authored Mixin method references to the new presentation-state logic.
5. Overlay compiled Java source and regenerate `fabric.mod.json` and Mixin config for **v0.1.3**.
6. Write `release/showlyrics-telescope-0.1.3-26.3.jar`.

The original 0.1.0 bytecode is needed to rerun this repair builder. If that bytecode hasn't been imported to the repository, the source here is a **partial snapshot only** and `build.py` cannot build a working JAR from the GitHub checkout on its own. Use the separately retained 7 Nov 2026 repair kit for exact recovery, verify its SHA and avoid claiming reproducibility.

A **full source conversion** is outstanding: reconstruct/reimplement independently authored `TelescopeLogic` and `LyricsRendererMixin` in real Java; avoid raw classfile rewriting; use official Fabric Loom/Gradle and **JDK 25** for Minecraft 26.3. All configuration/toggle tests should remain valid. Do not ship compile-time stub classes in the JAR.

## Minimum runtime tests

- Load with original Show the Lyrics 2.0.2+26.3, Fabric 0.19.5 and existing mods.
- Normal lyric → raise spyglass → original line stays normal; scope line → lower spyglass → same line retains representation until end.
- Next line begins → uses selected mode; don't introduce offscreen anomalies at song boundaries or old-line overlays.
- Running strength test at 0, 20 and 50%; verify no unintended change to original high-speed follow.
- Telescope parallax remains world-anchored when running and while fast transport.
- Validate controls present in original Advanced menu without Mod Menu; save, restart and reset settings.
- Check depth/mobs with Iris, Complementary Unbound and Distant Horizons; check cave-safe only when explicitly enabled.
- Separate gaze prediction prototype and planning do *not* count as Minecraft gameplay tests.

Use `.minecraft/logs/latest.log` and the deepest `Caused by` for faults. Restore v0.1.1 if v0.1.2 or 0.1.3 fails.
