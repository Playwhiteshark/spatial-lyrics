# Development baseline — Spatial Lyrics

> **Current update, 9 November 2026:** The earlier source reset to v0.1.1 was a useful comparison but omitted the needed per-line transition fix. [Issue #8](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/8) authorizes a deliberately constructed **v0.1.5** middle-ground release: original v0.1.1 spyglass geometry + v0.1.2 per-lyric lock, hard-disable the forced LINES/depth/cave hooks, and exclude running/elytra/prediction experiments. v0.1.5 is an **unverified Minecraft candidate**; do not mistake isolated tests for gameplay acceptance. The prior 0.1.1 source snapshot remains recoverable from Git history.


**Decision: 9 November 2026.** The purpose of rollback is an **engineering test baseline**, not merely to improve the user's current play experience.

## User-driven test infrastructure — v0.1.7

v0.1.6 was user-tested: 70% improved world-anchor variation and 0% correctly restored centred placement. Both world anchoring and per-lyric presentation lock remained good. The same eight-point pattern tends toward the vertical middle. To avoid wasting time on repeated songs, v0.1.7 implements **only** the Test Lab: Start/Stop and 1/2/4-second synthetic lyric intervals via the original Show the Lyrics `PreviewState` and `Lyrics3DRenderer` path. Eight original-text fixtures in-world; it uses the current LINES/spyglass mode and user settings rather than a new mock renderer. The test stream is session-only, changes no Spotify or config files and auto-stops on world change.

The new Mixin targets were verified against original 2.0.2+26.3 bytecode, and isolated tests validate timing, menu and cleanup. The v0.1.7 JAR still needs a Minecraft test. **Do not** simultaneously rebalance pitch or touch elytra scaling; those are future independent changes.

## First isolated placement implementation — v0.1.6

After the initial v0.1.5 focused baseline and user config analysis, a **separate 0.1.6 test candidate** implements **only** varied whole-line sky/surface anchor directions during spyglass use. It preserves upstream LINES text layout, the v0.1.5 presentation latch, unchanged original `TelescopeLogic`, its original raycast/proxy scaling, and the user's saved sky/proxy/apparent/clearance values. Add-on slider **Spyglass position variety** 0–100% (default 70, 0 = old centred behaviour) is the only new control.

The design provides a minimal `SpyglassPlacement.choose(index, variety)` seam for later gaze prediction without building prediction now. The implementation and settings migration passed isolated tests; **the user has not yet provided a Minecraft runtime result**. Do not couple the later elytra scale fix to this release. Read [current acceptance tests](../tests/TEST_PLAN.md).

## Current observed profile and compatibility strategy — clarification 9 November

**Known:** user mostly selects **LINES** in the original mod; lines normally originate in different view/world locations, but spyglass lyrics generally appear immediately under the crosshair. Original `SCATTER` is a *separate layout mode*. The v0.1.5 forced-LINES no-op preserves original layout choice but does **not** remedy the centre-biased placement. The user sometimes flies with an elytra and reports spyglass words becoming very large as the anchored position is approached. In ordinary flight some lyrics look too much like a screen overlay. These symptoms and an upstream-speed/spatial-proxy interaction are **not yet root-cause verified**.

**Observed from the actual two config files supplied 9 November:** original `LINES`, `textDistance3D=15`, `sideSpread3D=50`, `speedLead3D=2`, `anchorFollow3D=1`, `keepOnScreen3D=true`, `facePlayer3D=true`, `seeThroughWalls3D=true`, `textHeightOffset3D=2.5`, font scale `1.25`, Typewriter animation; add-on `skyAnchorDistanceBlocks=192`, `proxyRenderDistanceBlocks=64`, **`apparentDistanceBlocks=102`**, `surfaceOffsetBlocks=0.35`, spyglass and presentation lock ON. Older `follow.elytraAware`, `follow.spyglass.stationary` and running-follow options remain in the properties file as **legacy saved keys** but do not run in the v0.1.5 code. The raw files are not stored in product Git; the concise personal snapshot is in the private customization record. **Still unknown:** current installed JAR version, actual v0.1.5 gameplay results, exact gliding conditions and shader-related differences. Do not mistake configuration evidence for a Minecraft runtime test.

**Feature contract approach (based on earlier project retrospective, not over-engineering):**
- Separate `TextLayout` (LINES, SCATTER or other upstream formats) from **world-anchor choice**, **proxy placement/scaling**, **player-motion interpretation**, and **render timing/animation state**. Pass small read-only context (scope mode, motion mode, camera/FOV, velocity, selected upstream options) to a single chosen placement policy; preserve an explicit fallback to upstream placement when data is missing. This is an interface design for a future change, not a request to implement generic adapters now.
- First prove one complete in-game sequence for **LINES + stationary/on-foot spyglass** with per-lyric transition lock, using the actual user settings. Then introduce **varied line anchor positions** in one isolated candidate; do not mix prediction in.
- Flight diagnosis is separate: test same song and settings on foot, gliding unscoped, gliding scoped, and while transitioning scope in air. Identify if close anchored text naturally grows or proxy/scale rules amplify it. Correct only size/near-anchor safety before developing any predicted flight-corridor design.
- Light, representative compatibility smoke checks: original SCATTER arrangement, original See Through Walls on/off where appropriate, shaders ON/OFF if a visibility discrepancy appears, and one alternative movement state. No exhaustive combinatorial testing or new framework at this stage.
- A future gaze/travel predictor can supply candidate anchor offsets through the same narrow seam. Flight-path world placement is a **future independent feature**, not a hidden part of the immediate elytra fix.

This applies the earlier project retrospective lessons on avoiding a one-scenario prototype, keeping one canonical runnable path, small feature contracts and real end-to-end acceptance beyond isolated tests. Preserve the old source/test history but do not merge failed multi-feature experiments into a new JAR.

## Verified reference

Use the source and authored renderer behaviour of **Show the Lyrics Telescope v0.1.1**, which the user explicitly confirmed worked well in-game. The user also liked the spyglass view in v0.1.3, but that is **not evidence that v0.1.3's additional movement hooks worked**.

Direct byte comparison of the retained JARs confirmed the following classes have the **same SHA-256 in all four v0.1.1–v0.1.4 builds**:

| Class | SHA-256 |
|---|---|
| `TelescopeLogic.class` | `5e215e679d2ac76761f2889e8c83bf4a95f6ebd6ce16c773c7e228888918626f` |
| `TelescopeLogic$CaveResult.class` | `9c908a788fc518e1294a3c258245b8df530bf60b8c25c332622c225101207535` |
| `TelescopeLogic$SpyglassResult.class` | `b2db28ffdc211a6d99a2dffc27dcd3405d039a11bceadccfdde8e24adfd9fc05` |

The **v0.1.1 JAR** has SHA-256 `3f54f2d590cecdb923efdef12e7bebd53d43fbd8e935f4c005b30930c110b383`. The original v0.1.1 source kit's `build.py` was executed in the development environment on 9 November: it compiled, its test passed, and the rebuilt JAR had the **same 12 ZIP entries and identical bytes in every entry** as the original known-working JAR (whole ZIP timestamps may differ).

The active source tree was restored from v0.1.4 to the **exact v0.1.1 Java source** of `TelescopeSettings`, `TelescopeMenu`, `TelescopeTranslations`, and `build.py`, plus the original menu mixins/stubs. Subsequent experimental source files were removed from the active build. **Prior commits, documentation, issues and version history remain intact.** This is a source reset, **not** a new runtime release.

## What belongs in the lean baseline

- **In scope:** original-world-space spyglass anchor/proxy placement, original Show the Lyrics text rendering, scale/perspective, its existing Advanced-tab controls and song timing.
- **Configuration only, disabled during smoke tests:** forced one-line-on-scope (`spyglass.forceLineLayout=false`), depth override (`mobs.depthOcclusionEnabled=false`), cave rescue (`caves.enabled=false`). These legacy options still exist in the exact v0.1.1 binary, but should not influence the baseline test.
- **Not in the active build:** per-line presentation lock (v0.1.2), running follow / extra stationarity (v0.1.3), elytra anchor compensation, new cave-scale correction, depth-precedence patch, extra menu sliders (v0.1.4).
- **Outside active runtime:** source-only mathematical gaze estimator, contextual per-world learning and unseen-line rescue proposals. No predictor changes lyric placement now.
- **Known baseline limitations:** v0.1.1 may change the appearance of an existing line immediately on entering/leaving scope; SCATTER and elytra interactions are unverified and must be tested separately. Do not call them fixed.

## Testing the exact reference in Minecraft

1. Keep only `showlyrics-telescope-0.1.1-26.3.jar` directly in `mods`, alongside the separately installed original `showthelyrics-2.0.2-26.3.jar`. Move other add-on JAR versions to `mods\unused`.
2. In Show the Lyrics **Advanced** menu, enable **Spyglass world lyrics**; turn **Single line while scoping**, **Depth-tested lyrics**, and **Cave-safe placement** OFF. **Do not press Reset**: v0.1.1's historical defaults re-enable single-line and depth.
3. Test normal stationary spyglass view and unscoped normal lyrics, observing appearance/scale/anchor stability. Compare SCATTER with and without spyglass **without code changes**. Keep videos/screenshot notes for the baseline.
4. Test elytra+spyglass separately with no new fixes; record exactly how it differs from stationary spyglass. Do not conflate with flight speed/predictive placement.
5. Only after the above is established, select **one** change (e.g. preserving SCATTER when scope changes) for the **next** candidate JAR. Keep v0.1.1 intact as the reference. Separate the elytra issue into its own later build and gameplay test.

## Naming and version control

**Working product name:** Spatial Lyrics. **Minecraft feature:** Spyglass Mode. Keep the old `showlyrics_telescope` Fabric mod ID, filename and config keys unchanged during this baseline reset; a display-name/metadata rename is an independent later change.

**Version:** the source baseline is the *historical v0.1.1 implementation*, not an invented `v0.1.5` or `v0.2.0` release. Use a new version **only when the first individual behaviour actually changes** and then require an in-game acceptance test. Do not tag a historical reconstruction as if it were a contemporaneous release.

**Canonical branch:** `main`. The temporary restoration branch should return to main after validation. The full history of v0.1.2–v0.1.4 remains available via Git commits, [VERSION-HISTORY.md](VERSION-HISTORY.md) and issues.

## Build limitation

The initial authored `TelescopeLogic` / `LyricsRendererMixin` are still compiled add-on bytecode inside the locally retained original v0.1.0 **add-on** JAR, not complete authored Java source. The documented legacy repair build temporarily depends on that ignored file; it does **not** package the original upstream All Rights Reserved Show the Lyrics mod. Full-source Fabric Loom / JDK25 migration remains separate architectural debt under [issue #1](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/1). Do not perform a rewrite at the same time as a gameplay feature.
