# Predictive Lyric Placement — design (7 November 2026)

## Latest refinement — 13 November 2026: selectively predict; rescue generally

**Prediction is not a default treatment for every activity.** Most ordinary play involves little sustained movement, and the user's current v0.1.18 Classic world-space placement is already satisfactory. Keep Classic unchanged for stationary play, building, farming, mining in one area and ordinary walking. Do not run a camera/trajectory prediction pipeline simply because a lyric appears.

**Use prediction only where it is expected to add measurable value:**
- **Fast/manoeuvring elytra travel:** camera + velocity/path predictor with bounded confidence and physical anchor scoring.
- **Running through dense forests:** local gaze/motion prediction plus visibility/occlusion scoring; prioritize plausible sightlines between trees. Do not mistake this for a need for an expensive general-purpose activity classifier.
- **Moving through caves/tunnels:** constrained nearby geometry and raycast visibility may be more useful than kinematic extrapolation; introduce predictive motion only where appropriate.
- **Ordinary/mostly stationary gameplay:** current Classic positioning, without activity inference or new movement prediction.

**Separate universal feature, scheduled before broad prediction:** [#31 — Second-chance lyric rescue](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/31). A lightly tracked lyric that was never meaningfully viewed may be repositioned **once** in Classic mode when it is missed/offscreen or functionally unreadable. A new line appearing *as the player enters or exits spyglass zoom* is an explicit symmetric rescue case: within a short onset grace window, if its initial presentation was not meaningfully seen and is wrong for the new view/FOV, allow a one-time re-presentation using the **current** zoom mode. This is the only narrow exception to the existing per-lyric mode lock; ordinary mid-lyric zoom changes after viewing must remain locked. A miss and a zoom-transition rescue share **one rescue allowance**. Preserve original line identity, timestamps, elapsed typewriter/animation phase, renderer and world-space text, with no duplicate glyphs or extra render pass.

The older speculative *predictive offscreen-to-offscreen relocation* sketches below are historical and **do not constrain this simpler Classic reactive rescue**: its new location should be naturally readable in the current view, not artificially forced to remain offscreen. The 0.15-second meaningful-exposure estimate remains provisional and is not a guarantee of actual reading. Default-off until in-game acceptance. Do not implement #31 as a prerequisite for a neural/IMM model, per-world learning, SLAM or a generalized activity-detection system.

**Revised practical sequence:** preserve v0.1.18; finish isolated lighting research/test (#30); develop and gameplay-test Classic second chance (#31); then read-only flight sampling and opt-in fast-elytra prediction (#2); only afterward explore terrain-aware running/forest/cave variants. These are separable milestones, not a single mandatory pipeline.

## Direction agreed 11 November 2026 — coherent prediction mode, not isolated sliders

The user is **very satisfied with v0.1.18 world-space lyric appearance**, including original normal elytra, updated on-foot/running and scoped spyglass. Keep that as the default until an optional end-to-end mode passes comparative in-game tests.

**Predictive Placement** is an alternative *mode* governing candidate world-anchor choice, camera/flight history and physical distance together, not a small independent feature that randomly shortens placements. It may legitimately reinterpret or de-emphasise some existing original Show the Lyrics slider semantics **within that mode only**; the original behaviour must be instantly restorable by selecting Classic, with no destructive changes to saved settings. UI must clearly describe mode-dependent semantics rather than silently repurpose numeric controls.

**Important existing setting:** original `speedLead3D=2` (shown as the user's **"lyrics ahead" 2 seconds**) does **not** schedule a lyric two seconds before its music timestamp. The pinned 2.0.2 renderer computes `placedDistance = max(1,textDistance3D) + min(40, horizontalSpeedBlocksPerSecond * speedLead3D)`; the multiplier has **seconds-of-travel distance** semantics, with a 40-block cap. It currently also inflates world text scale by `placedDistance/baseDistance`. Simply adding another velocity-extrapolated 2-second prediction on top would double-count visual lead and produce giant distant text. In Classic mode, do not change this formula. In Predictive mode, treat this existing user value as a **maximum travel-lookahead preference**, but choose a shorter *effective* horizon according to confidence, turn rate, relative velocity, lyric timing and physical screen projection. Override the original speed-lead placement contribution **only while Predictive mode is active**; make the actual anchor distance, physical scale and original renderer's stored `anchorPlacedDistance` mutually consistent so initial projected size remains comfortable. Never modify the stored global `speedLead3D` config or its original fallback meaning.

**Models for v1: pure local physics/statistics, no LLM or neural predictor:**
- Camera yaw/pitch (unwrap yaw at ±180°), filtered angular velocities and angular acceleration: alpha-beta / exponential smoothing on 20Hz bounded samples; reset rapidly on snap turns, dimension/camera change, GUIs, teleports.
- Player camera position, three-axis velocity and modest clamped acceleration: constant-velocity baseline with short bounded acceleration extrapolation, separate on-foot and elytra dynamics. Do not attempt to guess arbitrary 100g elytra turns; treat rapidly increasing uncertainty as a reason to reduce the horizon.
- Small **multi-hypothesis** set for the next line: continue recent motion, continue recent turn, look-constrained alternative. Compute angular screen-space candidate scores for all, and require confidence/margin before replacing Classic placement. No SLAM and no training data.
- Each new lyric: pick from ~4–8 candidate anchors with projection/FOV, parallax, text-bounding-box fit, expected visibility over lyric duration, time-to-fly-past, and physical scale. Prefer slightly nearer visually natural world geometry **only where safe**; keep distant Classic fallback in a rapid turn. One selection for the whole lyric; **do not recreate or move visible lyrics**.
- Actual lyric timestamps remain authoritative; optional prediction 200–300ms before next scheduled line is a *calculation* only, never a music delay. The existing v0.1.16 `ScopedFlightAutoSelector` may later consume the same read-only context but should not become another dynamic mid-line correction.

**Future higher-complexity models:** a tiny interacting multiple-model (IMM) filter or locally learned calibration parameters may be worth testing if there is enough measured benefit, but no default on-device neural model, no network/cloud LLM, and no GPU inference for simple trajectory prediction. Forest and cave path expectations eventually need terrain topology, bounded raycasts, collision/path visibility and likely exploration branches, not an overconfident kinematic extrapolator; they belong after the first viable elytra version. User wants eventual disablement of See Through Walls while retaining convenient lyric placement.

**Development order:** first implement shader lighting experiment in [issue #30](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/30) without changing v0.1.18 placement; then build a read-only motion/next-line timeline sampler; then a single opt-in Predictive Placement mode for **unscoped elytra**, jointly tuning physical distance and gaze/travel prediction. Expand to on-foot/forest and caves only after elytra acceptance. Existing legacy experimental 0.1.3 rescue/learning design below remains deferred, not an immediate requirement.



Status: **design and isolated mathematics prototype only**; not active in the v0.1.5 Minecraft candidate. The original Show the Lyrics **owns lyric timestamps, Spotify, animation, and GPU rendering**. Use its `placeAnchor`/`pushAnchor` transforms, not a second renderer. Minecraft 26.3 Fabric client-side add-on; no Mod Menu prerequisite.

## Later-phase user direction — 9 November 2026

The user's ordinary layout is **LINES**. "Scattered" in earlier discussion meant successive *whole lyric lines appearing at different world/screen coordinates*, **not** changing upstream text layout to SCATTER. Immediate centre-crosshair-biased spyglass placement belongs to [issue #5](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/5) and should be improved independently of prediction.

**Flight-path vision, later:** unscoped elytra lyrics currently feel too HUD-attached; the user imagines world-anchored lines in and around the predicted flight corridor rather than locked to the screen. Defer this until gaze+travel prediction is working in read-only mode and the independent spyglass-elytra **near-anchor/scale** issue [#6](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/6) is diagnosed. Prediction should propose a suitable *world anchor* near an anticipated path, while the upstream LINES layout, animation progress and original rendering remain intact. Do not glue text to the camera or teleport clearly viewed text.

Design separable lightweight context fields for upstream layout, spyglass state, flying/grounded motion, camera/FOV, player velocity and the upstream distance/follow/speed-lead settings. Use a single anchor-policy boundary, one renderer and a conservative no-prediction fallback; don't prematurely implement a general-purpose multi-mode layer. Default test profile is user's actual LINES configuration (still awaiting screenshots); only a couple of representative alternate-mode smoke tests are needed early. This follows the earlier project integration and future-proofing lessons: small contracts, one running vertical slice, and tests against realistic variation rather than retrofits after overfitting to one demonstration.

No prediction feature is active in v0.1.5. These are product requirements, not implementation claims.

## Core rules

1. Never delay or restart lyric timings, nor pre-render upcoming text ahead of its scheduled appearance.
2. Keep world anchors stationary after genuine exposure; avoid sliding words around in the user's view.
3. Estimate future camera **and** player position at the *next scheduled lyric timestamp*, while refusing inaccurate long-horizon predictions. Gather next-line timing via the original timeline; if unavailable, fall back to upstream placement.
4. Distinguish **mode** (ordinary gaze vs spyglass), **activity context** (exploring, building, farming, combat, stationary, flying, unknown), **world/dimension**, **coarse biome family**, and **held-item category**. A single item/mode must never automatically determine activity. Collect bounded recent interactions, movement and panning statistics; allow probabilistic/mixed activities with confidence.
5. Keep all prediction, unseen-rescue, environmental checks and per-world learning independent and togglable **in Show the Lyrics' own Advanced menu**. Baseline stable until gameplay tests; new prediction features default OFF.

## Architecture without SLAM

```
Vanilla player + original synced lyric timeline
          |
          v
Client tick motion sampler (20Hz nominal; scalar data only)
     |                           |
     v                           v
 Gaze predictor            Travel predictor
(yaw/pitch rates,       (pos/velocity/turn trend,
scoping mode)              short-horizon)
     |                           |
     +-------------+-------------+
                   |
          Context classifier
    world, dimension, biome category,
    game mode, item category, activity probabilities
                   |
          Per-world adaptive gains
       (bounded EMA, tiny confidence store)
                   |
         Placement policy (<=5 candidates)
       screen projection + optional sparse raycasts
                   |
        Unseen-rescue gate (separate toggle)
                   |
       Original Show the Lyrics world anchor
                  |
       Original renderer / shader pipeline
```

Gaze model: unwrap yaw +/-180, smooth angular velocity via EMA/alpha-beta, short time-bound prediction (`theta_future = theta_now + omega_filtered * min(time_to_line, horizon)`). Reset/suppress on GUI, teleport, scope changes, long-frame gaps, acceleration spikes, direction reversals. Free-look has shorter horizon and larger variance; spyglass has a separate parameter profile because its FOV is narrow and scans are often more deliberate, **but do not hardcode assumptions that every scope motion is slow**. The same estimator interface, not a duplicate renderer, supports both.

Travel model: world position + velocity and limited acceleration (no path planning), within a few hundred ms; optional heading trend for actively exploring. Predict the near-future corridor, not a full route. Early placement uses a few candidate angular offsets near an anticipated scan edge. Keep existing distance/proxy/animation math. Score expected chance of entering the player's screen and being readable within remaining lyric duration.

## Dense forest / cave handling

The user likes immersive text behind terrain, **except when it becomes unreadable inside leaves/trees**. Geometry-aware filtering is *not* a voxel scan: for each newly placed lyric, optionally evaluate <=5 candidates with <=5 short bounded raycasts. Score clear sightline/leaf penetration penalty, chance to encounter text along predicted heading, position relative to actual FOV, and scale. Don't blindly turn wall occlusion off; preserve separate depth and cave settings. Fail back to original `placeAnchor` when confidence or budget is insufficient. No Distant Horizons LOD traversal, no chunk scans, no SLAM.

## Crucial user correction: fleetingly seen lyrics

The line **may start onscreen**. Track cumulative *meaningful exposure* from the actual text projection (bounding box, legibility threshold, not only FOV center). Once it has had >=0.15 seconds meaningful exposure, a clear centered fixation, or too little time left (<~0.5s), lock it permanently. The 0.15s value should be a menu slider, not a hidden constant.

While a line has <=0.15 seconds exposure **and is now entirely OFFSCREEN**, allow **one single** optional relocation *also to an offscreen candidate* that the short-horizon gaze model predicts the player could encounter soon. It must have sufficient lyric time left; it must not restart the timing/animation or teleport visible words. A relocated line cannot be relocated again. This is an independent default-off setting; it may use prediction but should still be independently switchable. If observed under 0.15s but currently partly visible, do **not** move it.

### Exactly one render after relocation

The second-try feature is **not implemented yet**. When implemented, a relocation must **replace the existing world anchor/proxy** rather than create another lyric instance or GPU text pass. The previous representation is discarded. The original Show the Lyrics lyric timestamp and elapsed animation phase (including word highlighting and entrance/exit progress) must be preserved at the moment of relocation. The relocated text begins in the **same animation state the original would be showing now**, never at the start. If the original text is still partly visible, do not relocate it.

This should have its own independent in-game toggle and adjustable initial 0.15-second meaningful-exposure threshold. It may use gaze prediction to choose a new off-screen position, but the two features must be individually disableable.

## Per-world adaptive learning

Use online, **bounded, tiny** mathematical gains, not a neural network: learn angular-motion prediction correction, lookahead, scan-side/edge preference, and candidate visibility success from exposure outcomes. Error on predicted camera angle is a proper supervised signal; an independent reward for text readability must not incentivise endless popping/relocations. Keep separate free-look and spyglass modes.

Sparse data must back off through a hierarchy: world default -> dimension+view mode -> biome family+activity -> broad item category. Put a hard cap on active buckets and minimum samples before specialising, apply slow/clipped updates and regularise toward defaults. Record only aggregated statistics when opted in, save locally on safe world unload/infrequent debounced writes (not each tick), and provide **Reset this world** / **Reset all worlds** buttons. No raw camera traces, block coordinates, player identity, server IP, seed, lyric text or music data. Use a locally salted opaque world ID, not literal server address.

## Performance budget and build order

- Motion estimate O(1) per client tick; no dynamic scene scan, no additional draw calls, no new framebuffer.
- Anchor prediction triggered just before the **next lyric's scheduled timestamp**, ideally ~200–300ms prior, when a short-horizon estimate is meaningful; choose once per line.
- Bounded optional candidate count/raycasts and at most one rescue after leaving screen; bounded memory and sparse writes.
- Target <0.05ms per tick is **not yet benchmarked**; measure p95/p99 client-thread time, fallback under stress.
- Preserve per-line scope transition lock, upstream animations, existing speed-lead and depth/cave controls.

Stages:
1. **v0.1.3**: implemented optional low-speed movement following with 20% slider and a separate stationarity toggle. This release is statically/isolated tested, **not Minecraft-tested**.
2. Isolated `GazeEstimator` prototype for yaw wrap, smooth pans, interrupted samples and scope changes, supplied in the 0.1.3 source repair kit, **not deployed in-game**.
3. Next: integrate read-only real camera/timeline sampling, verify scheduled upcoming lyric time and profile without moving anchors.
4. Then: opt-in screen-edge placement using original renderer, free-look and spyglass parameter profiles.
5. Then: independently opt-in <=0.15s unobserved-line rescue.
6. Finally: contextual per-world online learning and optional sparse raycasts for forest/cave visibility.

Relevant APIs/references: https://wiki.fabricmc.net/tutorial:event_index ; https://github.com/FabricMC/fabric-docs/blob/main/versions/26.1.2/develop/porting/fabric-api.md ; original uploaded 2.0.2+26.3 upstream JAR bytecode inspection; Sponge Mixin https://github.com/SpongePowered/Mixin . Do not commit the All Rights Reserved upstream JAR.
