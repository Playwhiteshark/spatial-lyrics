# Agent instructions — Show the Lyrics Upgrade

**Project owner:** this standalone repository is the only canonical home for the independently authored Show the Lyrics Telescope & World Depth Fabric add-on. `main` is the only long-lived branch. Do not move its code, releases or design back into `desktop-tools` or private notes. private notes keeps only a thin installation/recovery pointer and Projects Index identity.

Before changing code, read `README.md`, `docs/BUILD-AND-SOURCE.md`, `docs/VERSION-HISTORY.md`, `docs/ARCHITECTURE.md`, `docs/PREDICTIVE-PLACEMENT-DESIGN.md`, relevant source/tests and open issues. Check upstream mod's actual compiled APIs *locally*; never guess mapped/mangled Minecraft class signatures or Mixin targets.

## v0.1.7 — Test Lab candidate implemented, awaiting in-world confirmation

The next *independent* feature after user-tested v0.1.6 is now **implemented** as v0.1.7: opt-in synthetic in-world placement test via original `PreviewState.setDemo(true)`, with eight short original-text lines and selectable 1/2/4-second intervals under the **existing Advanced page**. `TestLabPreviewMixin` replaces only `PreviewState.track()/lyrics()` while Test Lab is active and observes `standsIn(...)` to stop on world change. No second renderer, new song requests, Spotify control, persistent settings, telemetric storage or graphics overlays. The original `PreviewState.demo` flag is captured and restored. Test Lab cannot start without a live client world.

Source build must exclude new **compile-only** `com/showthelyrics/` stubs from packaged JAR. The renderer's five existing Mixin hooks, v0.1.6 `TelescopeLogic`, `TelescopeLineGate`, `SpyglassPlacement`, `LinePresentationState`, prior configs, and original upstream all remain untouched. A new preview mixin is the *only* new runtime injection. Isolated tests pass but live Minecraft/Fabric 26.3 startup and generated-line rendering are **not yet confirmed**. Keep [issue #13](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/13) open until actual user test. Vertical pattern refinement #5 and elytra scaling #6 remain separate.

## Real gameplay acceptance and the next Test Lab (9 November evening)

User has now tried **v0.1.6 in Minecraft**: 70% placement variety is an improvement, 0% returns to centred as designed, and original world anchoring / mid-line presentation lock remain good. Vertical pitch still clusters around middle due to the current eight deterministic offsets (three of eight within ±0.3° at 70%). **Do not repeat already-passed unrelated tests**. Keep #5 open for separate vertical-placement tuning.

**Next independent feature is a test harness, not another positioning/elytra fix.** Confirmed from the original 2.0.2+26.3 JAR: `PreviewState.setDemo(true)` feeds the **real 3D renderer** via `PreviewState.track/lyrics` with four short demo lines over 16s. Implement [issue #13](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/13) as an opt-in original Advanced-page test mode, first verify existing demo, then optionally a fast synthetic 1s/2s/4s lyric fixture using **test-only** timeline injection. No media session changes, upstream config writes, separate 3D renderers or user data persistence. Auto cleanup on stop/world leave. The 2D `PreviewBox` doesn't test anchor positions. Implement/testing this as **one distinct change**, before further vertical distribution or elytra tests. This guidance does not authorize unrelated Mojang version audits.

## Current v0.1.6 single-change test candidate (9 November 2026)

**Gameplay scope: only per-new-lyric spyglass world-anchor direction variation.** The original `LINES` setting, `TelescopeLogic` geometry, per-lyric latch, original animation, shader rendering, sky/proxy/apparent distances, cave/depth exclusions, and movement behaviour remain as v0.1.5. No elytra scaling change or prediction. The new `SpyglassPlacement` supplies a deterministic small angular offset (no extra raycast) on `newLine()`; slider `spyglass.positionVarietyPercent` defaults 70, is settable from the original Advanced page, and **0 restores the old centred direction**. Existing user config keys (notably apparent distance 102) persist.

**Do not assert gameplay success:** v0.1.6 has isolated tests and exact-member comparison only. After actual Minecraft testing of varied anchors against the 0% fallback, decide whether #5 is accepted. **Next feature, elytra size/near-anchor diagnosis (#6), must remain a separate candidate**.

Source build guard: `tests/verify_jar.py` must check the five legacy Mixin hooks still redirect to `TelescopeLineGate`; old v0.1.2 repair scripts route only three hooks, silently reintroducing discarded cave/depth paths. Use the repo's **current** five-hook helper from `buildtools/redirect_renderer_hooks.py`, not a stale repair-kit script. Independent legacy add-on renderer binary remains a temporary ignored input; do not bundle original Show the Lyrics.

## User's actual goal: separate text layout from world placement

**Clarification 9 Nov:** the user's usual upstream style is **LINES**. Their word "scattered" meant successive **line anchor positions vary in the world/on screen**, not the upstream SCATTER mode. Do **not** change a layout selection to solve centre-crosshair spawning. v0.1.5 does not yet solve central anchor distribution; issue #5 is the narrow next placement concern. Retain original layout, lyric timing, animation, proxy scaling and the transition lock.

**Elytra:** user reports fixed spyglass words seeming near, then ballooning in scale on approach, plus unscoped flying lyrics seeming HUD-like. Interaction between upstream flight-speed lead/follow and spyglass proxy/anchor is a **hypothesis to inspect**, not a proved implementation cause. Limit immediate elytra work to a separately tested size/near-anchor safety fix (#6). User wishes for flight-path-aware world-spatial positioning **later**, after predictive gaze/travel sampling (#2).

**Configuration/profile received (9 Nov 2026):** user uploaded both real config files. Original `layoutMode=LINES`, `textDistance3D=15`, `sideSpread3D=50`, `speedLead3D=2`, `anchorFollow3D=1`, `keepOnScreen3D=true`, `facePlayer3D=true`, `seeThroughWalls3D=true`, `lyricsFontScale=1.25`; add-on `skyAnchorDistanceBlocks=192`, `proxyRenderDistanceBlocks=64`, `apparentDistanceBlocks=102`, `surfaceOffsetBlocks=0.35`, `lockLinePresentation=true`. Full relevant user profile is in the **private customization pointer**; do not commit raw config files, personal music data, tokens or future session content. File content does not establish currently installed JAR. Optimise first for this LINES + spyglass + elytra profile, with only light SCATTER/unscoped/alternate-visibility smoke tests. Avoid a broad Mojang API audit when investigating Show the Lyrics integration.

**Reuse the earlier project retrospective carefully:** one known-good vertical slice; narrow placement/context contract; one independently tested feature per build; test UI/gameplay cases beyond the favourite scenario; avoid specific case assumptions that later force cross-cutting rewrites. Keep the contract extensible but **do not construct a general compatibility engine or predictor before needed**.

## Current focused candidate (9 November 2026)

The user corrected the earlier v0.1.1-only rollback: the good development middle ground must **also retain v0.1.2's per-lyric presentation lock**. Issue #8 scopes **v0.1.5** exactly: original v0.1.1 renderer/proxy + v0.1.2 transition lock, original SCATTER layout preserved, cave and add-on depth override hard-disabled even with legacy config flags. **No running follow, elytra fix, prediction, activity learning or unseen retry.** Current release candidate has only isolated Java/Mixin tests, not Minecraft acceptance.

Build metadata name **Spatial Lyrics**, gameplay feature **Spyglass Mode**, retain old Fabric mod ID and config path for compatibility. One new feature per subsequent tested iteration, tracked in the new UCL Timeline dependency checklist (issue #103). Do not mistake the old v0.1.1 snapshot guidance below as an instruction to remove the per-line lock again.

## Historical rollback and current v0.1.5

The prior source-only rollback to exactly v0.1.1 was a **comparison point**, not the final development baseline. The user's correction requires the per-lyric transition lock too. **Current version under test is v0.1.5** (see issue #8): v0.1.1 core renderer + v0.1.2 lock, with forced LINES/depth/cave behaviours hard-disabled. Do not reintroduce the v0.1.3 running-follow or v0.1.4 elytra/cave-scale/depth patches without their own isolated feature choice and in-game acceptance.

The new user-requested feature/test DAG lives in **UCL Timeline Checklist** (UCL-Timeline #103), as an implementation-independent progress view. This repo still owns all canonical mod code, bugs and version history. A node should be marked completed only after the user performs its real Minecraft acceptance test.

## Non-negotiable compatibility and UX

- User's original setup: Minecraft 26.3, Fabric 0.19.5, Show the Lyrics 2.0.2, Sodium, Iris/Complementary Unbound, Distant Horizons. Original upstream mod JAR is required **separately**; do not modify, embed or redistribute it.
- All user-toggleable behaviours and sliders must be accessible in Show the Lyrics' original **Advanced** menu. No Mod Menu dependency or hidden properties-only option.
- Keep existing lyric timing, Spotify integration, animation and renderer owned by upstream. Prediction must target next lyric's original timestamp and **never** delay, freeze, repeat or reveal lyrics early.
- Separate switches: per-line presentation lock, low-speed follow, telescope stationarity, gaze prediction, unseen-line relocation, cave rescue, per-world learning and experimental visibility scoring. Preserve off-by-default experimental modes until tests.
- Telescope text remains world-space anchored once genuinely observed, to preserve parallax. Do not recreate renderer or run expensive terrain mapping/SLAM.
- Limit motion sampling and collision checks; no resident service, telemetry, background watcher or network requirement.
- The original mod is All Rights Reserved. Respect author rights and host licensing; never commit its JAR, copied assets, decompiled implementation or private music/session data.

## Release and source rules

- **v0.1.6** is the active one-change candidate awaiting gameplay tests; v0.1.5 is the direct comparison, v0.1.1 the last user-confirmed working fallback. v0.1.3 was user-tested with problems; v0.1.4 was rejected. v0.1.0 crashed at startup. Do not promote a release without gameplay testing.
- Retain the exact historical build hashes and incremental repair kit lineage in `docs/VERSION-HISTORY.md`. Historical logs do not become fabricated release tags or commits.
- Current source is incomplete: `build.py` depends on the independent 0.1.0 **addon** bytecode. Complete migration to a standard Fabric Loom + Java 25 build from independently written sources is a tracked priority before public release.
- Test Mixin annotation retention/method signatures, menu injection, config persistence, camera-state transitions, walking/sprint/mounted/flying follow and shader interop. Never assert runtime validation from compilation alone.
- Store generated build objects in ignored `build/`. **Do not archive old compiled version JARs or ZIP repair kits in the repository**; preserve their features, bugs, fixes, version numbers and validation history in documentation. The user explicitly chose documentation-only history. Retain the legacy add-on binary only as a locally ignored temporary development dependency until a fully source-built Loom project replaces it. Do not commit the original upstream JAR.
- Keep source code, test code, stable docs and unfinished-issue tracking in this repo; update docs when behaviour changes. Prefer additive compatibility and a straightforward rollback.
- Never commit secrets, Spotify access tokens, personal camera traces, server addresses, world seeds, lyrics or user identifiers.
