## Documentation layout

- `README.md` is the short public introduction. When a feature ships, update its feature list, version and requirements; don't add release notes there.
- Release notes go in `docs/VERSION-HISTORY.md`. Longer working notes go at the top of `docs/DEVELOPMENT-LOG.md`.
- Don't call a feature working in the README until it has been confirmed in Minecraft.

## v0.1.24 — Minecraft 26.4.1 and Show the Lyrics 2.2.4

- Add-on settings live in Show the Lyrics' **Position** tab (page id `place`). Upstream removed its Advanced tab; older notes below that say "Advanced" mean this.
- `MixinApplicationTest` loads every hooked class through Fabric Loader and checks our rows in the real menu. When upgrading, run it before reading bytecode. Add each newly hooked class to it.
- It doesn't render anything. Behaviour on 26.4.1 still needs in-game confirmation.

## v0.1.23 — user must not manage a second shaderpack

- A **single ON/OFF control** in Show the Lyrics Advanced manages internal private shader copy, Iris selection, preference synchronization and restoration. Only initial preparation needs review/confirm for third-party shader code change. No Python commands, no manual Iris selection except as a fallback on compatibility failure.
- `IrisPackBridge` is deliberately version-specific because public Iris API only exposes shader-active checks, UI opening and save/apply/reload, NOT selecting a pack by filename. It calls Iris's internal config setter only upon a user's switch action, then the public apply, checks `Iris.getCurrentPackName`, and attempts rollback. Never write Iris properties directly. Never use the global font pipeline as emissive entity shader (GLYPH vs ENTITY incompatibility).
- `ShaderOptionSync` mirrors *per-pack settings sidecars* `*.zip.txt` at switching boundaries, backing up existing destination, verifying fingerprint on original to avoid clobbering independent changes; original Complementary shader ZIP remains immutable. A successful restore should select original automatically while disabling tag BEFORE any IO.
- Current support: **Complementary Unbound only**; general renderer/all-packs issue #11. No visual proof of shadow fix, underwater behavior or Iris runtime until real game testing. Keep #7 open and do not misrepresent source CI as GPU validation.

## v0.1.22 — production UX guardrails for experimental Complementary fix

- **No terminal commands** for players. In original Show the Lyrics → Advanced, `LightingCompatibility` supplies live status, official Iris selector, two-step explicit consent to prepare local shaderpack copy, verified activation and always-available **Restore original now** button.
- `LocalShaderpackCopy` uses standard Java ZIP APIs only, validates expected three Complementary shaders and source signatures, bounded sizes, separate temp/new ZIP, non-overwrite. Do not place any Complementary source, modified ZIP or copyrighted assets in this repository or release. Local personal copies may still be restricted by installed pack license; clearly disclose and require consent.
- Crucial: `LightingCompatibility.shouldTag()` must return false when any of these fail: add-on opt-in is OFF, Iris not present, Iris shader pipeline not actively using a pack, selected pack name cannot be read, selected name doesn't match this mod's generated name, or generated ZIP missing/tampered. No UV2=248 with unpatched shaders.
- The original legacy v0.1.21 `lighting.complementaryUnlitEnabled` state must reset once to OFF for safety on first v0.1.22 config read. Restore original always directly sets OFF and is available even after failed setup. Do not mutate Iris's config or original shaderpack ZIP; use Iris public `openMainIrisScreenObj` for user selection.
- **This is NOT a visually proven fix**: v0.1.22 Java tests and source binary verification don't validate GPU UV transport or Complementary GLSL under real Iris. Keep #7 open until video/screenshot proving no shadows on actual glyphs, world shadows intact, depth and underwater refraction preserved. Other shaderpacks explicitly deferred to #11.
- The 26.3 public `IrisApi.assignPipeline` only maps to existing shader keys; GLYPH and ENTITY formats differ. Don't globally reroute all font pipelines to emissive entities without a safe glyph-format conversion + runtime proof.

## v0.1.21 — target Complementary shadow removal, NOT lyric glow

- The previous v0.1.20 "Enhanced lyric glow" was explicitly rejected by the user because it did not fix shadows DARKENING THE ACTUAL LETTERS. Remove its menu option and original GlowLetters hook. **Correct objective:** make text physically unlit by Complementary's `DoLighting`, without disabling world shadows for normal geometry, moving glyphs, losing wall occlusion, or losing underwater final-pass wobble.
- Experimental default-off `lighting.complementaryUnlitEnabled` uses `@ModifyArg` at the exact pinned original glyph `lambda$render$0 -> OrderedSubmitNodeCollector.submitText` packed-light argument. When ON, it supplies UV2 sentinel 248/248 instead of original fullbright 240/240. A separately generated, user-owned Complementary pack copy intercepts the raw vertex input before `GetLightMapCoordinates()` clamps it, and bypasses `DoLighting` only for tagged fragment pixels, leaving fog, regular gbuffer writes, scene depth and final underwater refraction intact.
- **Never tag unless matching locally generated shaderpack is active.** Unpatched packs and vanilla may sample invalid lightmap coordinates. Off is identity.
- The required shaderpack compatibility variant is built only from the user's own local ZIP by `scripts/make_complementary_lyrics_unlit.py`. Never vendor, embed, redistribute or commit any Complementary shaders, ZIPs or assets. Always use a distinct output ZIP and leave original untouched.
- Unverified assumptions: Minecraft 26.3 + Iris preserves out-of-range 248 UV2 into shader; active gbuffer belongs to textured/entities/block. Runtime test in Complementary Unbound required. No claim of fixed shading until visual acceptance.
- Issue #7 stays open until in-game verification. See `docs/LIGHTING-EXPERIMENT.md`.

## v0.1.20 — existing fullbright + safe experimental lighting assist

- Exact original 2.0.2 (Minecraft 26.3) bytecode already sends `15728880` to `submitText`. Never add a placebo fullbright override. Verify this against the pinned compileOnly JAR using `scripts/validate_original_lighting.py`.
- Default OFF `lighting.glowAssistEnabled` uses only the existing original `drawGlow -> GlowLetters.gain(int)` invocation; the Mixin changes the input to at least 65 only when opted in. No new renderer, extra text submission, glyph geometry, world anchor, depth flag, font, shaderpack modification or animation. It may make glow more readable, but cannot eliminate shader-calculated shadows. If the shader pack disables the glow path it may do nothing.
- Preserve Complementary Unbound underwater distortion by remaining inside the original world-space rendering path. Real in-game validation (daylight shadow, angle changes, underwater, glow amount zero, and See Through Walls both ways) is required. Do not claim issue #7 solved or merge as a confirmed shader lighting fix before accepting screenshots.
- See `docs/LIGHTING-EXPERIMENT.md` and draft PR show-the-lyrics-upgrade#34.

## v0.1.19 — opt-in telemetry merged after clean CI (14 November 2026)

- Recorder is **OFF by default**, never auto-started or persisted as running. Start/Stop in the original Advanced tab; world changes and detected I/O failure stop it. When OFF, all telemetry callbacks bail before scanning terrain, projecting anchors, allocating queues or touching disk. Mouse handler has no mandatory @Shadow lookup and checks recording state before querying grab status.
- Recording is read-only and **must not mutate** renderer transforms, lyric timing, world state, placement policies or user settings. User requested that the experimental recorder be accessible on `main` while disabled by default; preserve this invariant. Mixin hooks are still applied at startup, so real game regression validation is outstanding and must not be described as completed.
- Schema 3 local sessions: metadata.json and 7 CSV files; opt-in movement, input, camera, terrain and lyric anchor-center geometric exposure/obstruction/counterfactual observations. It cannot prove visibility of full glyphs or player attention. No copyrighted text / track name / account or server identity, no uploading. Separate default-off v0.1.19 code from the *not yet implemented* shader light fix issue #7 and the selective prediction issue #1.
- See [docs/MOTION-RECORDING.md](docs/MOTION-RECORDING.md), [docs/PLACEMENT-MEASUREMENTS.md](docs/PLACEMENT-MEASUREMENTS.md) and [analysis/README.md](analysis/README.md) for usage, caveats and test gates.

## v0.1.19 candidate — opt-in local motion recorder (13 Nov 2026)

- Authorized new feature: record a small, bounded set of read-only motion samples for later offline mathematical modeling, including input states, frame camera data, tick physics, sparse context raycasts and lyric/scope transition events. **Not a predictor**, not a HUD/renderer change, not live training, not AI/NPU integration.
- Off by default, explicit manual Start/Stop in original Advanced menu; save locally to per-session CSV, relative spatial coordinates; never retain whole recordings in RAM or export data to network. Dedicated disk thread with bounded queue and periodic durability flush; use fast no-op hooks when off.
- Actual Minecraft game and shade/spyglass behavior must remain unchanged even if recorder fails. New hooks should fail harmlessly, disk failure stops recording, and runtime acceptance with an explicit session is mandatory before release.
- See [schema and acceptance](docs/MOTION-RECORDING.md). Earlier restrictions against adding telemetry applied to prior unrelated placement experiments; this is a separately requested opt-in measurement feature.

# Spatial Lyrics — repository development rules

## Next milestone after v0.1.18 — shader lighting first (11 Nov 2026)

- User is very happy with the current normal unscoped/running/spyglass world-space placement. Preserve v0.1.18 as baseline: **no placement, follow, speed-lead or shaderpack source changes** while developing the next fix.
- Next issue: [#7](https://github.com/Playwhiteshark/spatial-lyrics/issues/7) — attempt a shader-agnostic, default-off **Lyric lighting** mode to reduce sun-angle/terrain-shadow shading on 2D world text, while preserving underwater lyric waviness in Complementary **Unbound** and retaining existing world depth/occlusion. Inspect actual original 2.0.2 glyph packed-light argument and 26.3 text render pass before writing a mixin. Merely forcing fullbright lightmap may not remove shaderpack directional shadow maps; do not label it a guaranteed fix. No HUD overlay or separate custom renderer merely for convenience. Complementary `final.glsl` applies underwater distortion as a screen-space final effect, separate from its `DoLighting` geometry path. Do not edit or distribute Complementary shader code.
- Future [predictive placement #1](https://github.com/Playwhiteshark/spatial-lyrics/issues/1) is a **mode** that jointly governs physical compact-flight distance, likely gaze/travel, and candidate placement. It may reinterpret the original `speedLead3D=2` ("lyrics ahead" 2 seconds) **only while predictive mode is opted in**. In original mode `speedLead3D` means capped speed-dependent **spatial distance** `min(40, horizontalSpeed*2)`, NOT changing lyric timestamp. Don't double-count original speed lead and new future travel prediction; preserve original LINES layout and rendering/timing. v1 should use small local angular alpha-beta/EMA and bounded constant velocity/acceleration models with confidence and fallback, not LLM/neural inference; more advanced cave/forest path awareness deferred. Details in `docs/PREDICTIVE-PLACEMENT-DESIGN.md`.


## v0.1.18 — on-foot follow intensity is a percentage of original master

- User wanted a 0–100% running-follow *intensity* option and subsequently clarified that **100% intensity must mean 100% of the ORIGINAL Anchor Follow maximum**. E.g. if upstream Anchor Follow is 80%, normal on-foot 100% => 80% actual follow; 50% => 40%. Never silently override or edit the upstream original slider. Existing walking/sprinting start-speed control remains, new normal.followIntensityPercent slider defaults 30%.
- Implement exclusively via the original renderer's `followStrength()` return injection. Its existing `worldAnchor += cameraDelta * min(1,config.anchorFollow3D)*strength` does all movement. No additional anchor controller, lyric respawn, fake world anchor or camera-rotation-follow.
- **Hard gate:** on-foot only, excluding `isFallFlying()` (BOTH scoped and unscoped elytra), scoping and passenger states. Do not change original high-speed/elytra follow settings, physical lyric size or scoped Automatic/Strong/World-fixed behavior.
- A temporarily explored `@Redirect` for the two `LyricsConfig.anchorFollow3D` reads in upstream `render` would create an independent on-foot cap (can reach 100% while original master is 80%). The user clarified they do **not** want this as the current default. This option is **DOCUMENTED ONLY** at `docs/DEFERRED-INDEPENDENT-ON-FOOT-FOLLOW.md`; no redirect is active in v0.1.18. Only implement separately and opt-in if explicitly requested later.
- Source/JUnit regression must cover 0/30/50/100% intensity at 80% master, walking/sprinting activation, toggle-off exact upstream return, exclusion of elytra/scoping/passengers, and no intercepted master setting. Gameplay acceptance is still required after a clean build.


## v0.1.17 — earlier follow by changing the ORIGINAL calculation only

- The user **rejected the old v0.1.3/0.1.4 running-follow controller** because the lyrics looked as though they were being replaced as the player walked. Do not restore that controller, independent anchor offsets, secondary renderer or movement-based lyric relocation. Only widen the ORIGINAL `Lyrics3DRenderer.followStrength()` return curve through the existing renderer Mixin; let upstream perform 100% of anchor movement.
- **Absolutely do not affect elytra follow.** The hook must skip `player.isFallFlying()` for *both scoped and unscoped* flight; it also skips passenger and spyglass use, preserves the upstream function at speed >=20 blocks/s, and leaves the separate scoped flight `Automatic`, `Strong`, `World-fixed`, scale safeguards and 384-block sky settings unmodified.
- For unscoped on-foot walking/running, start following at 4 blocks/s by default (adjustable 2–7), smoothly reach full original follow factor by 20; retain the existing original `anchorFollow3D` master multiplier (user uses 80%) without overriding or storing it. Keep a settings toggle enabled by default so disabling returns exactly to the original 7–20 formula.
- Verify no re-anchors, screen-locked lyrics, animation resets or camera-rotation-triggered translation; test gentle sprint-jump follow plus elytra regression. All source builds and unit tests must pass before asking for Minecraft acceptance. Predictive placement and normal-mode verticality remain distinct future work.


## v0.1.16 — Automatic selection and longer sky anchors (10 November 2026)

- The user rejected Adaptive Hybrid's *mid-line* angular drift wall: never apply a dynamic viewport clamp to an already created lyric. Replace its active source, unit tests and slider with **AUTO**; choose exactly one already-established concrete rendering mode, **STRONG** or **WORLD_FIXED**, once at the new lyric anchor event. Do not mix policies or switch during the line.
- Use instantaneous 3D player velocity (including vertical gliding) and the actual new sky/surface raycast distance as cheap one-time inputs. New `ScopedFlightAutoSelector` is the isolated seam for future predictive placement (#1); do **not** build a full gaze predictor, sampling buffer, trajectory engine or new renderer now. Preserve complete manual Strong (v0.1.13) and truly physical World-fixed (v0.1.15) behaviour. Camera rotation alone must not move world anchor.
- New sky anchor default = 384 blocks, existing Advanced slider still 32–512. On first load migrate an exact saved old default 192 to 384, but preserve every other custom distance and later explicit choices of 192. Migrate legacy `HYBRID` selection to `AUTO` without changing unrelated saved settings; obsolete Hybrid drift property is ignored. Keep `spyglass.apparentDistanceBlocks` completely independent and configurable (user value 102).
- Keep original Show the Lyrics renderer, LINES/SCATTER, variety, shaders, current Test Lab and all normal/unscoped behaviour unchanged. Normal viewing verticality (#5) remains deferred. Add focused JUnit for mode selector and migration, full Java25/Fabric source and JAR checks, then focused in-game elytra scope tests for close ground versus far sky. Next major feature on the backlog is separately scoped **predictive lyric placement** (#1).


## v0.1.15 — genuine World-fixed comparison (10 November 2026)

- User confirmed existing v0.1.14 World-fixed is not a fair physical comparison because it still uses the 64-block camera-relative proxy and flight approach-size guard. **WORLD_FIXED alone, during scoped elytra flight**, now renders at the true XYZ anchor (compensating the original renderer's +0.5 Y), with a constant physical glyph scale computed from creation distance and configurable apparent-distance setting. Disable the v0.1.12 approach guard and proxy shrink only in World-fixed, so approaching makes it grow and receding makes it shrink naturally. Keep speed-lead font-size normalization to avoid unrelated initial inflation. The existing user `facePlayer3D` setting remains untouched.
- **Strong and Hybrid must remain precisely as in 0.1.14.** Do not change their size guard, anchor-follow policy or hybrid's depth/angle clamps until the user describes the strange observed Hybrid behaviour. Source audit found Hybrid can apply BOTH a depth-floor and an angular clamp; this is separate from the v0.1.12 size correction. The upstream renderer's original follow does not secretly move the independent scoped Hybrid anchor.
- Test physical constant world scale/inverse-distance perspective; compare all three modes, ensure no additional renderer/mixin and no 102 literal in production source. Build with Gradle Java25 and preserve normal-mode verticality deferral #5.


## v0.1.14 comparison build — adaptive hybrid elytra stabilization

- User explicitly approved implementing **Adaptive hybrid** as a *configurable comparison* to **Strong follow (v0.1.13)**, with optional **World-fixed** mode. Expose a mode-switch button and hybrid angular-drift slider in the **original Show the Lyrics Advanced page**, not a new menu. Default new mode HYBRID; store mode and slider in `showlyrics-telescope.properties` without overwriting saved settings.
- **Non-negotiable**: Hybrid may change a lyric's world anchor **only because the camera translated, never because yaw/pitch rotated**. Freeze the initial placement quaternion once per scoped lyric; compare current relative position in this saved orientation, not live orientation, and gate correction behind nonzero safe camera-position delta and actual elytra flight. No HUD/view-angle lock.
- Preserve native and scoped modes, v0.1.12 approach-size guard, v0.1.13 scale normalization, original shader/text renderer, original current 70% placement generator, existing Test Lab and user-selected apparent-distance variable (102 in user config, NEVER hardcoded). New modal choice is latched at the start of each lyric, so changing it cannot teleport text mid-line. The mode must not change *normal unscoped verticality*, which remains deferred in #5.
- Hybrid is a bounded centre-drift/angular tolerance, **not** a precise glyph-bound/scope FOV solver. Build source and test pure numerical invariants, then validate sky/close-ground gliding and camera-only rotation in Minecraft before calling runtime accepted.


## v0.1.13 scoped elytra corrections (10 November 2026)

- Independently fix **initial size** and **camera-translation drift** for scoped gliding; preserve accepted v0.1.12 approach-size guard. The source-backed original 2.0.2 renderer computes `anchorScale=anchorPlacedDistance/anchorConfiguredDistance`, with up to 40 blocks of speed lead. Use Mixin `@Shadow` metadata to undo the ratio in `ScopedFlightScale` *only* for a flight-marked scoped line. Never replace the configurable apparent-distance value with hardcoded 102 or mutate font scale.
- For flight translation, reuse the original renderer's **actual** per-frame anchor-follow delta, and apply 96% of any residual camera translation in `ScopedFlightTranslation`; do not follow the camera's yaw or pitch, which would turn the lyric into a HUD. Move the scale reference by the same delta. Guard teleports and stale/world resets. Ground scoped and all unscoped lines unchanged. Build JUnit mathematical regressions and demand an actual scoped-gliding Minecraft acceptance test before declaring the behaviour fully fixed.
- The **normal unscoped vertical-gaze limitation** is separate, intentionally deferred. Future pitch-aware placement belongs in a standalone normal-mode strategy injected at the `placeAnchor` seam. Preserve `LINES`, 70% spyglass scatter and original shaders/text renderer.


**Canonical project:** Playwhiteshark/spatial-lyrics. The current source-controlled, independent add-on is Minecraft 26.4.1 / Fabric with the separately installed Show the Lyrics 2.2.4+26.4.1.

## Source/build contract — supersedes all historical repair-kit notes

- **Build ONLY from \`src/main/java\` and \`src/main/resources\` using Fabric Loom / Gradle and Java 25.** Do not reinstate the deleted \`buildtools\` bytecode patchers, \`legacy-0.1.0.jar\`, or the old \`src/dev\` duplicate source tree.
- \`build.py\` and \`scripts/test_isolated.py\` are compatibility launchers for the **Gradle build**, not independent compilers. The canonical command is \`gradle --no-daemon clean build\` (Java 25, Gradle 9.9.0); the clean GitHub Actions workflow is the reference and does not need any user-local binary.
- Fabric Loom 1.20.2, Minecraft 26.4.1, Loader 0.20.1, and external **Show the Lyrics 2.2.4 Fabric** are version-pinned. Its public CurseMaven file \`1707626:10529162\` is a \`compileOnly\` dependency. **Never vendor or redistribute the original All Rights Reserved JAR, its assets or its source.**
- The upstream renderer's nested \`CameraView\` is private. A tiny **source-only compile signature bridge** resides in \`src/compileOnlyStubs\`, compiled only to enable our authored Mixin's matching descriptors. It MUST NOT ship with the mod. \`scripts/verify_source_only.py --jar\` enforces class isolation.
- Reconstructed \`TelescopeLogic.java\` contains ONLY currently enabled v0.1.7 world-space anchor/proxy logic. \`LyricsRendererMixin.java\` contains ONLY three active \`placeAnchor\`/ \`pushAnchor\` hooks. Discarded cave-rescue, forced LINES and depth override experiments are absent from the new Mixin.
- Keep \`main\` canonical, PRs small, and do not add compiled JARs or ZIPs to Git. GitHub Actions artifacts may be retained temporarily to test source-build candidates; publish a release only after full build and gameplay acceptance.

## Current v0.1.12 focused elytra fix (10 November 2026)

- **Only change scoped-lyric apparent SCALE when actually gliding with an elytra.** In `TelescopeLogic`, preserve current sky/surface world anchors and proxy position; guard `originalScale * (referenceDistance / apparentDistance) * shrink` with `ElytraScaleGuard.approachFactor(flightLine, currentDistance, referenceDistance)`, which is `min(1, currentDistance/referenceDistance)` for flying lines and exactly **1** otherwise. Apply before existing float clamps.
- Detect `isFallFlying` only when a scoped line is actively rendered, and latch the condition until a new line/world reset so landing during the same lyric doesn't re-enable its near-anchor ballooning. No general follow/elytra AI or new settings.
- **Leave exactly unchanged:** original unscoped Show the Lyrics behaviour, `SpyglassPlacement` (the user explicitly deferred further scatter tweaks), `TelescopeLineGate`, existing Test Lab, original renderer Mixin, normal on-foot spyglass position/scale, all persisted settings, animations, shaders and per-lyric transition lock.
- Test pure helper against user's `sky=192`, `proxy=64`, `apparent=102` and distances 192→64→24→5; expect no increase in projected angular glyph size for a gliding lyric. Grounded policy stays the identity. Build from clean GitHub Java25/Gradle/Fabric Loom; **do not depend on the obsolete legacy add-on JAR**.
- Runtime acceptance is one gliding+scoped approach test (using existing Test Lab). Do not ask to retest unrelated features or claim all upstream speed-lead scaling is fixed. The user might still see an initially oversized line if original `anchorScale` is high: isolate any remaining cause after this test.

## Current v0.1.11 rollback (user-requested, 10 November 2026)

- User asked to **stop the centre/rectangular scatter investigation**, undo the v0.1.10 circular generator and diagnostic preview, and retain that experiment in **Git history** for future reference.
- **Restore the EXACT v0.1.9 authored files** for `SpyglassPlacement`, `TelescopeLineGate`, `TelescopeMenu`, `TelescopeTranslations` and `SpyglassPlacementSourceTest`; remove `DistributionPreviewScreen` from the active source tree. No need to implement another scatter policy or retest unrelated established behaviours. This is a rollback, not a new feature.
- The v0.1.10 distribution code remains in merged PR show-the-lyrics-upgrade#18 and commit `ed7d348b395e35b0d940e3aa77ce6e1cc8cec11e`. Do not reset or force-push Git history.
- **Do not touch the original Show the Lyrics normal-world lyric generator.** Our position offset is applied to new **scoped** lyrics only. The v0.1.10 preview was a non-projected camera-angle GUI plot, and its similarity in normal/spyglass views was by design, not evidence of changing original unscoped placement.
- Defer further screen/frame-space distribution work until the **predictive placement** milestone (#1), or explicit new user request. Preserve existing v0.1.9 Spyglass Mode positions and 0% fallback.
- Build with full-source Gradle/Java25 and publish a verified candidate from CI. Do not bring back an untracked legacy compiled JAR.

## Confirmed baseline and current one-change candidate

- The user **confirmed v0.1.8 full-source migration works in Minecraft**, including launching, normal/spyg​lass Test Lab and stopping the stream. It is the accepted runtime/build foundation. See closed issue show-the-lyrics-upgrade#1. Do not repeat migration acceptance tests in future positioning versions.
- **v0.1.11 intentionally restores the v0.1.9 eight-position placement policy** after the user rejected further scattering changes. No new distribution tuning is authorized; work resumes on other priorities such as separately scoped predictive placement.
- The rollback's code-level acceptance is exact source restoration plus clean Gradle build. The user need not repeat any lyric positioning or Test Lab tests; no new gameplay behaviour is intended.
- Independent elytra size/near-anchor correction is issue #3, only after position distribution acceptance.

## Runtime and feature constraints

- **v0.1.8 full-source migration is user-tested. v0.1.11 is a deliberate rollback to v0.1.9 mechanics, not an attempt to solve centre clustering.**
- User's actual original settings: LINES, textDistance3D 15, sideSpread3D 50, speedLead3D 2, anchorFollow3D 1, keepOnScreen3D true, seeThroughWalls3D true, fontScale 1.25. Add-on: sky 192, proxy 64, apparent 102, clearance 0.35, per-line transition lock on.
- v0.1.6 introduced per-line bounded **Spyglass position variety** (0% = centred), and the user confirmed 70% improved positions but still clusters vertically. v0.1.7 added an in-world **Test Lab** using upstream PreviewState with synthetic 1/2/4s lines; user confirmed it works.
- Preserve upstream lyric timing, Spotify state, glyph rendering, shader pipeline, original LINES/SCATTER layout and player settings. No second renderer, telemetry, background process or world scan.
- Future changes must be isolated: vertical distribution issue show-the-lyrics-upgrade#5, elytra near/large text issue #3, predictive placement issue #1. **Do not fix them inside the source migration.** Test only changes that are actually touched; do not force repeated checks of accepted anchoring/transition behaviour.
- New user-toggleable options belong inside the ORIGINAL Show the Lyrics settings menu; no Mod Menu dependency.
- Original Show the Lyrics is All Rights Reserved. This independent add-on must not package it or imply its license is MIT.

## Build acceptance

1. Clean PR GitHub runner compiles full source with Gradle 9.9.0 / Java 25 and no legacy binary.
2. \`test\` and \`scripts/verify_source_only.py --jar\` pass; output contains no \`com/showthelyrics\`, Minecraft, JOML or Mixin library classes.
3. The source-built v0.1.8 passed user gameplay verification. For future changes, test only the new feature; keep v0.1.8 as a known-working rollback.
4. Source and docs stay aligned with actual CI and game evidence. Do not label static success as runtime acceptance.
