# Build and source status

**Active source: focused v0.1.5 candidate**, combining original v0.1.1 spyglass geometry, v0.1.2 per-lyric lock, and hard-disabled extra forced-LINES, depth and cave hooks. The earlier 0.1.1-only source reset remains a historical milestone. See [DEVELOPMENT-BASELINE.md](DEVELOPMENT-BASELINE.md). The experiment history, including the 0.1.2 presentation lock, 0.1.3 running follow and 0.1.4 elytra/cave/depth interventions, remains in Git history and [VERSION-HISTORY.md](VERSION-HISTORY.md), not in the active build.

The initial independently authored 0.1.0 renderer survives only as **our add-on's compiled JAR**, not full Java source. The upstream original All-Rights-Reserved Show the Lyrics mod is *never bundled or patched*. The legacy repair build still requires the retained, ignored add-on-only `buildtools/legacy-0.1.0.jar`; there is not yet a completely self-contained Loom source build.

**Earlier v0.1.1 `build.py` steps (historical; see v0.1.5 section below for active build):**

1. Compile exactly the v0.1.1 menu, settings, translation classes and the two integration mixins, using isolated compile-only Mixin stubs and Java 21.
2. Take the authored 0.1.0 add-on classes (including its original spyglass geometry logic). Correct only the original mixin's annotation retention from runtime-visible to class-retained.
3. Add the compiled menu integration classes and metadata for **v0.1.1**, with **three** mixins (renderer/menu/translations).
4. Write `release/showlyrics-telescope-0.1.1-26.3.jar`. It is a **rebuild of the historic version**, not a newly numbered release or a new feature.

**Evidence:** The archived v0.1.1 source kit was rebuilt locally on 9 November 2026. It passed `MenuTest` (4 toggles, 4 sliders, persistence, reset and original options preserved). Comparing the rebuilt ZIP to the original user-confirmed v0.1.1 JAR found **12 matching paths and byte-for-byte identical contents for every entry**; ZIP metadata timestamps can still change the outer SHA-256. Git blob SHA values for the seven principal Java/build/test files on the restoration branch were checked against the exact original source kit and matched.

The source-migration priority remains separately tracked: rewrite the authored spyglass renderer in Java, compile against official Fabric Loom / Gradle **JDK 25**, remove old bytecode patching and then verify in Minecraft. **Do not combine that architectural migration with a SCATTER, elytra, depth, cave, running-follow or prediction feature.**

## Active v0.1.5 test build

Focused source built from the v0.1.2 author-created repair kit. The original experimental `TelescopeLogic` renderer bytecode remains unchanged and packaged as our own add-on code, **not** the original All Rights Reserved Show the Lyrics mod. The independent `TelescopeLineGate` redirects five old Mixin calls (newLine, forceScopedLine, spyglass, enforceDepth and caveRescue): maintain the per-lyric lock, return false for forced LINES/depth and null for cave rescue. Stale old config flags cannot activate these dropped experiments. The renderer source migration into Fabric Loom/JDK25 is still outstanding under #1.

The v0.1.5 isolated checks cover all five hook callsite owners, `@Mixin` annotation retention, translated menu, 2 toggles / 4 sliders, config save/reset, per-lyric transition state and hard-disabled legacy experiments. In-game compatibility with Iris/Complementary Unbound/Distant Horizons is **not validated**.

## Minimum runtime tests

- Load with original Show the Lyrics 2.0.2+26.3, Fabric 0.19.5 and existing mods.
- Normal lyric → raise spyglass → original line stays normal; scope line → lower spyglass → same line retains representation until end.
- Next line begins → uses selected mode; don't introduce offscreen anomalies at song boundaries or old-line overlays.
- Running strength test at 0, 20 and 50%; verify no unintended change to original high-speed follow.
- Telescope parallax remains world-anchored when running and while fast transport.
- Validate controls present in original Advanced menu without Mod Menu; save, restart and reset settings.
- Check depth/mobs with Iris, Complementary Unbound and Distant Horizons; check cave-safe only when explicitly enabled.
- Separate gaze prediction prototype and planning do *not* count as Minecraft gameplay tests.

Use `.minecraft/logs/latest.log` and the deepest `Caused by` for faults. Treat v0.1.1 as the experimental reference. Do not treat v0.1.3's additional hooks or v0.1.4's combined fixes as the baseline.

## Historical v0.1.4 intervention

v0.1.4 introduced extra depth, cave-scale, elytra and running-follow hooks. The user reported that the combined build did not work well; **none of those hooks is in the active v0.1.1 source**. Their details remain in Git history and [VERSION-HISTORY.md](VERSION-HISTORY.md), not in the current build instructions.
