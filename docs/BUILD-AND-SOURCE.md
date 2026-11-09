# Current build and source completeness

This repository was migrated after v0.1.3 from small local author-created repair kits, **not** from a proper Fabric Loom project. Source written for versions 0.1.1–0.1.3 is available as Java; the initial 0.1.0 renderer exists only as an **independent add-on compiled JAR** (`legacy-0.1.0.jar`), not complete Java source. That is a known architectural limitation, not a small missing configuration.

The historical `build.py` does the following:

1. Compile source in `src/` plus compile-only API stubs with `javac --release 21`.
2. Read `buildtools/legacy-0.1.0.jar` (our experimental add-on JAR, not upstream Show the Lyrics).
3. Correct class-retention metadata on the legacy `LyricsRendererMixin` class.
4. Redirect five original authored Mixin method references (three line-presentation, one depth precedence, one cave-rescue) to the new presentation-state logic.
5. Overlay compiled Java source and regenerate `fabric.mod.json` and Mixin config for **v0.1.4**.
6. Write `release/showlyrics-telescope-0.1.4-26.3.jar`.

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

Use `.minecraft/logs/latest.log` and the deepest `Caused by` for faults. Restore v0.1.1 if v0.1.4 crashes or misbehaves. v0.1.3 has now been tested by the user and has known defects.

## v0.1.4 compatibility hooks

- Depth precedence: the old mixin's `TelescopeLogic.enforceDepth()` call is redirected to `TelescopeDepthPolicy.enforceDepth()`. The original See Through Walls setting wins.
- Cave scale: `TelescopeCavePolicy` filters too-near rescue anchors and remembers their actual distance; `CaveScaleMixin` restores that value **after the upstream render overwrites anchorPlacedDistance and before it computes anchorScale**. This targets the identified oversized-text cause.
- Running-follow: `OnFootFollowMixin` modifies the upstream strength result, and at walking/sprint speed `TelescopeFollowRuntime` temporarily lifts the upstream Anchor Follow multiplier/gate to 1.0, restoring its value on each normal RETURN.
- Elytra: `TelescopeElytraPolicy` translates the separate telescope anchor and creation camera together when the player is actually fall-flying. No gaze prediction is involved.
- Defaults: `TelescopeSettings` performs a one-time `migration.v014` update that turns forced single-line mode and depth override OFF, without resetting unrelated settings. Both remain re-enableable from the original Advanced tab.

**All five new/modified behaviours require a real Fabric/Minecraft acceptance test**. The build process still uses legacy author-created bytecode; its incomplete source reconstruction is the main remaining build debt.
