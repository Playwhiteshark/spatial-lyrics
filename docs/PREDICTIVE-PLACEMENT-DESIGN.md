# Predictive Lyric Placement — design (7 November 2026)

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
