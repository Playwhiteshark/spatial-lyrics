# Architecture and ownership

## v0.1.18 — proportional on-foot intensity with upstream cap retained

Original Show the Lyrics 2.0.2 `Lyrics3DRenderer.render` translates the existing `worldAnchor` by `cameraDelta * min(1, config.anchorFollow3D) * followStrength()`. In v0.1.18, only the existing `@Inject(method="followStrength", at=@At("RETURN"), cancellable=true)` Mixin changes the numeric `followStrength()` return in normal, unscoped, on-foot state.

`NormalMovementFollow.effectiveFollow(speed, startSpeed, intensityPercent)` returns a speed activation `smoothstep(clamp((speed-start)/1blockPerSecond,0,1)) * clamp(intensityPercent/100,0,1)`. The original code then applies its **unchanged** `config.anchorFollow3D` multiplier. Thus with original master 80% and on-foot intensity 100% the actual follow is at most 80%, not 100%. The 1-block/s smooth activation allows 100% of the selected maximum at sprint speeds; adjusting start to 3 allows full selected maximum at ordinary walking speeds. A saved disabled toggle falls through to the untouched original return. No alternate controller, original-config mutation, rendering or anchor placement change is present.

**Elytra isolation:** the predicate rejects `player.isFallFlying()` before any change, independent of its movement speed, and also rejects scoped and passenger states. The only live Mixin is the follow-return injection; **no `@Redirect` on `LyricsConfig.anchorFollow3D` is included**.

The briefly prototyped but **not shipped** independent on-foot-cap override would intercept both original field reads in `render` to allow an optional separate master. That exact technique, the temporary branch commit, and safety conditions are preserved only in [deferred implementation notes](DEFERRED-INDEPENDENT-ON-FOOT-FOLLOW.md). It requires new explicit user approval and must never affect elytra or spyglass.


## v0.1.17 — extend only the upstream follow-strength activation for on-foot movement

Original pinned Show the Lyrics **2.0.2** bytecode has a single private static `followStrength():double` function on `Lyrics3DRenderer`. It returns 1 for passengers; otherwise it computes `0` for horizontal speeds <=7 blocks/s and `min(1, (horizontalSpeed()-7)/13)` above. Its return is multiplied by `Math.min(1, config.anchorFollow3D)` within the **upstream worldAnchor camera-delta movement** code.

A targeted `@Inject(method="followStrength",at=@At("RETURN"),cancellable=true,remap=false)` in our existing `LyricsRendererMixin` replaces that **numeric return only when** the original client player is **on foot, unscoped, not `isFallFlying()`, not `isPassenger()`**, with `normal.earlyFollowEnabled=true`. It calls the original upstream `horizontalSpeed()` via Mixin `@Shadow` and computes `max(original, t*(2-t))` for `t=(speed-start)/(20-start)` when `start<speed<20` and finite. Default start 4 blocks/s, slider 2–7. It leaves original return unchanged at speeds below start or >=20, invalid inputs and any disabled/excluded player state. It never changes the user's original `anchorFollow3D` slider, original placement/distance/scale, the original camera delta, or lyrics' animation state.

**Elytra preservation is a hard requirement:** the new hook **returns immediately when `player.isFallFlying()`**, so scoped and unscoped gliding retain the exact previous original follow result regardless of speed, and the existing sky/Automatic/Strong/World-fixed subsystem is untouched. No separate follow/re-anchor/render algorithm, no player velocity smoothing or asynchronous state.

The earlier v0.1.3–0.1.4 experimental running-follow controller is *not restored*. Its undesirable re-anchoring/jumping user experience motivates this minimal upstream formula-only extension. CI numerical regressions cover 5.6 blocks/s sprinting, sprint-jumping, unchanged 20+ speeds, monotonicity, toggle and invalid metadata; scoped/flight isolation requires an actual Minecraft acceptance check.


## v0.1.16 — simple one-time automatic flight presentation

The previous **mid-line `ScopedFlightHybrid` world-anchor clamp** was rejected because lyrics visibly slid until they hit an angular viewport boundary. That helper, its tests, its setting slider and the per-frame correction path are removed from active source. No old Hybrid code is called in any mode.

At the existing `TelescopeLogic.spyglass()` **new-anchor event**, perform the original sky/surface raycast just once, then call the new pure `ScopedFlightAutoSelector.choose(preference, anchorRelativeXYZ, velocityXYZ)`. Its velocity is current Minecraft client entity displacement in blocks/tick multiplied by 20 (three axes), with a fallback to the original renderer's position-minus-previous-tick fields. No time-series sampling or future lyric timing is involved. When the menu preference is AUTO, choose exactly one **STRONG** or **WORLD_FIXED** result; manual preferences return unchanged. Fail safely to Strong when velocity is unavailable. Store the concrete result in the pre-existing `flightModeForLine` field, and **never recompute** for that lyric. Strong retains v0.1.13 camera-translation-only follow and the proxy/approach guard; World-fixed retains v0.1.15 actual world geometry, constant world-size natural perspective and no follow. Changing gaze yaw/pitch is not an input to either translation controller. No mixed mode, drift clamp, viewport edge or interpolation between policies.

The selector is an independent **replaceable policy seam**: a future predictive placement service may supply a richer choice once at creation, without modifying the two established renderers or the upstream original LINES/SCATTER renderer. At present its lightweight rules are near anchors (<24 blocks), transverse angular motion (>4°/second), and closing movement (>0.35 of current distance per second) -> Strong, otherwise World-fixed; low/no velocity -> World-fixed, invalid geometry -> Strong.

Sky fallback world-anchor distance changed from 192 to **384 blocks** as the new default, using the existing `spyglass.skyAnchorDistanceBlocks` slider (32–512), not another setting. Existing persisted old-default exactly 192 is migrated once to 384; other non-default user values remain untouched. A migration marker makes later manual choices of 192 stable; obsolete `HYBRID` preference migrates to AUTO, obsolete drift slider property is ignored. User's independently configured 102-block apparent distance and 64-block rendering proxy remain intact. Surface raycast hits still win over the sky fallback. Physically far World-fixed geometry may be culled/clipped differently from proxy-rendered Strong; runtime acceptance required.


## v0.1.15 — true-world geometry for World-fixed only

Previous World-fixed prevented translation in `TelescopeLogic.currentLyricAnchor`, but still drew through the camera-relative rendering proxy (`min(distanceNow,proxyLimit)`) and retained `ElytraScaleGuard.approachFactor`. Consequently its size was artificially flat when approaching, even though anchor XYZ was stationary.

New World-fixed, only for a scoped lyric marked as elytra-gliding, now branches after speed-lead-normalized `originalScale` and constant creation-distance ratio have been computed. It returns a `SpyglassResult` with `proxy=currentLyricAnchor + (0,-0.5,0)` and `scale=WorldFixedPerspective.worldScale(flightNormalizedOriginalScale,referenceDistance,apparent)` **with no camera-relative proxy shrink and no approach-size suppression**. The `-0.5` exactly balances the original upstream `pushAnchor` Y translation. For one lyric, creation reference distance and its true world anchor remain constant, so actual glyph XYZ and physical size remain constant. Projected angular size grows as `1/distanceNow` and can become large near the camera. The separate configurable `spyglass.apparentDistanceBlocks` sets initial visual scale; the v0.1.13 upstream speed-lead factor is still cancelled.

**Hybrid and Strong take the exact pre-existing proxy-and-approach path.** The hybrid has two distinct *position* safeguards within its one solver: maintaining minimum forward depth when near/past an anchor, and clamping angular drift in the frozen creation frame. These may both move XYZ during translational flight; do not alter before user reports observed anomalies. The 0.1.12 size guard is not a separate position-follow algorithm. Upstream original `anchorFollow3D` updates the *upstream* anchor; the independent scoped `currentLyricAnchor` does not inherit that movement in Hybrid or World-fixed. Only Strong explicitly reads and reuses upstream per-frame delta.

True-world rendering may have different depth/occlusion/culling than the former 64-block proxy. `facePlayer3D` still selects upstream original text-facing policy; only location and world-space scale are fixed. The normal-mode verticality issue #23 is separate.


## v0.1.14 — scoped elytra translation policy choices

One scoped lyric selects its flight presentation policy at creation via `TelescopeSettings.flightStabilizationMode()`. Stored string `spyglass.flightStabilizationMode`: `HYBRID` (default), `STRONG` (exact previous v0.1.13 compensation), `WORLD_FIXED` (no compensation). The mode is changed from the **existing original Advanced page** via a button; choice is latched per line so changing the menu cannot teleport an existing lyric. `spyglass.hybridAngularDriftDegrees` (default 1°, range 0.25–3°) is the adjustable hybrid centre-drift tolerance.

`ScopedFlightHybrid` is a pure mathematical constraint solver, completely separate from font/glyphs and anchor selection. At creation, `TelescopeLogic` snapshots the **placement quaternion** and relative world-anchor vector. For each safe, nonzero gliding camera translation, Hybrid transforms the current relative world-anchor vector into the **inverse of this saved quaternion** (never into the current camera's rotation). Its forward/right/up components are converted to tangent-plane viewing angles. Inside the threshold it applies **exactly zero** correction. Outside, it clamps the displacement relative to initial angles to a circle of radius `tan(allowedDegrees)`, and maps the smallest correction back to world space using the frozen quaternion. A minimum forward depth of `min(12 blocks, 25% of creation-forward distance)` prevents immediate passing of a nearby terrain anchor; it activates only after actual translation changes depth. Anchor and `creationCamera` are translated together to preserve size reference. This is an angular drift heuristic, not glyph-width/FOV-perfect visibility prediction.

**Rotation invariant:** `orientation` is captured only when a new lyric is generated. The hybrid solver never receives per-frame camera orientation and never runs unless `camera.pos` changed by more than a tiny epsilon, while actively gliding. Therefore pure yaw/pitch changes cannot move its world anchor. The existing original renderer continues to rotate the drawn text to face the camera through `facePlayer3D`; that visual billboard rotation is separate from anchor translation.

Neither modes nor helper touch upstream normal (unscoped) placement, original LINES layout, font scale, configurable apparent-distance variable, sky/surface raycast or spyglass positioning offsets. The later full-3D normal placement belongs to deferred #23 at the original `placeAnchor` seam, not in these flight policy helpers.


## Scoped elytra presentation v0.1.13 — scale and translation policies

Original Show the Lyrics **2.0.2** was disassembled from its pinned Gradle compile-only JAR. In normal `render` it computes `baseDistance=max(1,textDistance3D)`, `placedDistance=baseDistance+min(40,horizontalSpeed*speedLead3D)`, and sets `anchorScale=placedDistance/baseDistance` (or 1 if no placed distance). Its `pushAnchor` renders with `0.025*effectiveScale(config)*anchorScale`. This explains why the user's fast flight enlarged lyrics at *initial generation* despite the separate 102-block apparent-distance setting.

Two narrow policies operate after the original renderer's distance/follow calculations, inside the existing `pushAnchor` temporary transform:

1. **`ScopedFlightScale`** divides the original `anchorScale` by `anchorPlacedDistance/anchorConfiguredDistance` only when a scoped line has been marked as gliding. The Mixin shadows the two exact upstream fields rather than duplicating speed calculations. `effectiveScale(config)` (user font size), live `spyglass.apparentDistanceBlocks` (102 in user's config), proxy distance and the accepted `ElytraScaleGuard` approach safety remain unchanged. Invalid metadata fails to the original scale.
2. **`ScopedFlightTranslation`** reads the *actual* original `worldAnchor` delta and camera delta between render passes. While actively `isFallFlying`, it translates the scoped world anchor by `upstreamDelta + .96*(cameraDelta - upstreamDelta)`. The original `anchorFollow3D` movement is therefore reused exactly, never applied twice. At lower speed or when original follow is absent, 96% of residual motion is compensated; camera rotation is intentionally not tracked. The creation-camera scale reference translates by the same offset; no abrupt step is applied at transition. Large per-frame movement (>32 blocks) or nonfinite input skips compensation to avoid teleport jumps. On-foot lines retain fixed anchors.

The new code is intentionally **not a general placement rewrite**: no normal unscoped geometry, pitch interpretation, screen-constraint algorithm or camera roll changes. A future full-3D normal-gaze placement policy can hook the existing `placeAnchor` output separately; it must not be coupled to these helpers, which concern only scoped flight presentation. No original code or assets shipped.


## Current scoped-elytra scale safeguard (v0.1.12)

`TelescopeLogic.spyglass` places the lyrics at a persistent world anchor while rendering at a limited-distance proxy. Before v0.1.12, its unmodified scale formula was `originalScale * (referenceDistance/apparentDistance) * min(1, proxyLimit/currentDistance)`. Dividing by proxy render distance shows its apparent angular size is proportional to **`originalScale * referenceDistance / (apparentDistance * currentDistance)`**. Hence flying toward a stationary point increases the word size approximately inversely with current distance, independently of the original mod's separate speed-lead effect.

v0.1.12 adds `ElytraScaleGuard`: when the local player is `isFallFlying()` during scoped rendering, latch a single-line flag and multiply **unclamped** scale by `min(1, currentDistance/referenceDistance)`. For approaching flight this simplifies angular size to approximately `originalScale/apparentDistance`; moving away keeps normal perspective shrinking. Normal grounded scoped lines get multiplier **1**. The flight latch survives landing until the next new line, preventing a large instant size return; no world anchor, proxy, raycast, original LINES/SCATTER renderer, real music state, saved config or Test Lab changes.

The exact upstream `anchorScale` speed-lead amplification is not isolated in this patch. In-game acceptance is required before claiming the experienced large-text symptom is completely resolved. Elytra HUD-attached unscoped lyrics and future flight-path prediction remain independent tasks. The original Show the Lyrics mod is external and unchanged.

## Upstream contract

Original Show the Lyrics 2.0.2+26.3 is distributed by its author under **All Rights Reserved**, required separately. Its compiled renderer exposes `Lyrics3DRenderer`, `worldAnchor`, `placeAnchor()`, `pushAnchor()`, `anchorFollow3D`, `seeThroughWalls3D`, `followStrength()` and `horizontalSpeed()`. The add-on uses SpongePowered Mixin and the original GUI's controls in the existing Advanced page. No copies of original class files or renderer assets should appear here.

Existing upstream speed handling (confirmed from the uploaded original JAR, **not a flight detector**):

```text
speed = 20 * hypot(player.x - player.xo, player.z - player.zo)
if speed > 200: speed = 0
speedLead = min(40 blocks, speed * speedLead3D)
distance = max(1, textDistance3D) + speedLead
followStrength = isPassenger ? 1 : clamp((speed - 7) / 13, 0, 1)
actualAnchorFollowing = min(1, anchorFollow3D) * followStrength
```

Normal sprinting commonly falls below 7 blocks/s and so upstream followStrength is zero at those speeds. v0.1.4 extends the original follow-strength result with a smooth low-speed ramp of 0–100% (default 20%). While walking/sprinting, it temporarily sets the upstream Anchor Follow multiplier to 1.0 *within the current render only* and restores it on return, so the extra follow works even if the original setting is 0 or low. At high speeds, the original setting and algorithm are preserved. Telescope words remain stationary on foot, with an independent opt-in **fall-flying elytra exception**.

## Rendering

- Anchor selection: upstream `placeAnchor()` is used. The experimental add-on chooses adjusted anchor/proxy geometry only where enabled.
- Text: upstream timings, layouts, glyph renderer and animations reused. Proxy transforms keep distant apparent scale while avoiding oversized glyphs hundreds of blocks away.
- Depth: the current depth-tested mode can allow both mobs **and nearer blocks/foliage** to obscure lyrics. It is **not** a guarantee every mob draws in front with all shaders.
- Cave-safe rescue: independent, experimental and off by default; no detailed Distant Horizons integration. The previous implementation selected a nearby cave anchor but upstream render overwrote the selected distance, making text oversized. v0.1.4 uses a one-time per-anchor scale-distance correction just before anchorScale is computed, rejecting rescue points closer than a separately adjustable six-block minimum.
- Depth precedence: original See Through Walls wins over optional add-on depth testing; the depth experiment defaults OFF. True depth-tested text may be hidden behind walls, leaves and some entities.
- Elytra: the telescope keeps an independent distant anchor, so the upstream anchor-follow mechanism alone is insufficient. v0.1.4 optionally translates the telescope anchor and its creation-camera reference together when actually fall-flying. This is an experimental fast-motion compromise, not gaze prediction; normal scoping keeps parallax stationary.
- v0.1.2 presentation lock changes scope mode only when new lyric anchor begins, and caches the previous telescope proxy transform on scope exit. Its exact lifecycle with multiple simultaneous lyrics requires in-game testing.
- v0.1.4 on-foot following reuses the upstream renderer, changes no draw passes and restores the original configuration at render exit. Legacy per-line state remains experimental with complex overlapping prior-line effects.

## v0.1.6 minimal spyglass anchor-choice seam (current)

This release changes **only the world-anchor direction selected for a new scoped lyric**; it does not change the original Show the Lyrics text-layout engine. `SpyglassPlacement.choose(scopedLyricIndex, varietyPercent)` chooses one of eight bounded deterministic camera-local angular offsets. The baseline 70% corresponds to a small portion of the narrow spyglass field of view. `TelescopeLineGate.newLine()` snapshots that choice **once** for each new scoped lyric. `TelescopeLineGate.spyglass()` rotates a **copy** of the incoming JOML camera quaternion before calling the byte-identical original author-created `TelescopeLogic.spyglass(...)`. That logic still performs its usual single raycast (surface or sky), caches the world anchor, preserves creation-camera reference, proxy render distance, and apparent scale, while the original upstream renderer owns timing/glyphs and LINES/SCATTER layout. No additional renderer pass, screen-space overlay, travel sampling or prediction.

**0% = 0°/0° offset**, which returns the original quaternion unchanged and reproduces legacy centred direction. Each separate lyric receives a different initial orientation but never jumps during its current line; preserving the v0.1.5 `LinePresentationState` is intentional. No elytra special rules or flight-size correction, deferred to #6.

**Verification contract:** Source-only `SpyglassPlacementTest`, `MenuTest`, `LinePresentationStateTest`, `SettingsUpgradeTest` and `SpyglassOnlyGateTest`, plus `tests/verify_jar.py` for all **five** redirect callsites. The former five-hook bytecode patcher has been **removed**. Source code directly owns the active injection points, with legacy cave/depth interventions excluded. Generated JAR must package only add-on classes, never original Show the Lyrics or compile-time JOML/Mixin/Minecraft stubs. The 0.1.6 JAR has not been run in-game.

## In-world Test Lab integration (implemented in v0.1.7; gameplay validation pending)

The upstream **Show the Lyrics 2.0.2+26.3 JAR** has an existing synthetic preview source: `com.showthelyrics.render.PreviewState.setDemo(boolean)`. Its `standsIn(...)` selects the preview when enabled and `Lyrics3DRenderer.render` invokes `PreviewState.track()/lyrics()` to get fake timeline data **through the actual 3D renderer and placement logic**. Its native sample is a four-line 16-second loop, with each line ~4 seconds apart. This can be enabled/disabled without modifying original Spotify/media session state.

Implemented in v0.1.7 under [Test Lab issue #13](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/13): **Start/Stop** in original Advanced page. The client-only session uses `PreviewState.setDemo(true)`, holds original demo flag, and injects only preview `track()/lyrics()` when active. The synthetic timeline has eight unique lines of length 1, 2 or 4 seconds, repeated. Rendering remains entirely within the original 3D renderer; a second renderer was not added. The small `TestLab` implementation supplies `TrackInfo`, `Lyrics.of` and eight `LyricLine` objects from a monotonic session clock. Its new `TestLabPreviewMixin` injects into the exact original descriptors for static `PreviewState.track()`, `lyrics()` and `standsIn(...)`, all with `remap=false`. It does not patch `LyricsService`, media providers or actual music playback, does not write original config, and does not render an overlay. Stop restores the prior preview demo flag; leaving/changing world auto-stops when PreviewState next runs. The selected interval is session-only; interval button is disabled while active. This is **one independent feature before** subsequent #5 placement distribution tuning or #6 scoped elytra scaling. Its Java+hook checks pass; the in-world loop is not yet user-verified. The existing upstream `gui.PreviewBox` is a **2D styling preview**, not an adequate world-placement fixture.

Do not blindly modify any Mojang renderer; only hook the concrete signatures verified from the original 26.3 JAR. Do not include the original JAR or decompiled code in source. The user-selected `LINES`, spread 50 and apparent spyglass distance 102 remain baseline profile inputs.

## Runtime-owned data

| Type | Location | Recovery/cleanup |
|---|---|---|
| Upstream mod JAR | user's `%APPDATA%\.minecraft\mods` (separately installed) | **User-owned, never bundle or delete** |
| Add-on JAR | user's `%APPDATA%\.minecraft\mods` | Remove/move to `unused` for rollback |
| Add-on config | `%APPDATA%\.minecraft\config\showlyrics-telescope.properties` | User configuration, preserve across upgrades |
| Original Show the Lyrics config | upstream-owned path | Never write/overwrite |
| Optional future learned gains | local Minecraft instance, separate per-world data (TBD) | User-owned, opt-in; reset from menu |
| Build outputs/cache | repository-local `build/` | Disposable |
| Historical authored release artifacts | `artifacts/` if actually imported | Retain precise hash/status |

No service, watcher, telemetry, background scheduler, external network connection or Windows global security change.

## Full-source architecture (9 November 2026)

The active add-on `TelescopeLogic` and `LyricsRendererMixin` have now been reconstructed as independently authored Java source. The missing renderer is **not supplied by a compiled JAR** anymore. All other active v0.1.7 classes live in `src/main/java` under one Fabric Loom/Gradle/Java25 project. `build.py` delegates to Gradle; no binary patching is part of production compilation.

The original Show the Lyrics 2.0.2 Fabric is a **pinned external compile-only dependency** from its published CurseMaven file. It is never copied, patched, stored or redistributed. Its private nested `Lyrics3DRenderer.CameraView` requires a **source-only, non-packaged ABI bridge** to compile the Mixin with the original exact method descriptor. This does not create a renderer, introduce a runtime dependency, or bundle an upstream class.

The new `LyricsRendererMixin` retains three active world-anchor hooks: `placeAnchor TAIL`, `pushAnchor HEAD` and `pushAnchor RETURN`. It does not inject historical forced-LINES, cave-rescue or depth experiments. The original renderer continues to own texture/glyph rendering, layout, timing and shaders. `TestLabPreviewMixin` still supplies the original PreviewState timeline.

**CI evidence:** clean-runner source compilation, JUnit test and JAR class-isolation check must pass before this migration is considered structurally complete. Real game testing remains necessary before claiming runtime parity with user-tested v0.1.7. See `docs/BUILD-AND-SOURCE.md` and issue #1.

## Upstream/legal

Original author retains copyright. Free download is not a redistribution grant. Separate independently authored extension is less risky than distributing a modified original; distribution still needs compliance with original license/host rules and ideally author clarification if copying any substantial implementation. Do not use this repository's MIT license metadata from the experimental JAR to claim that the original mod is MIT. See original mod download's license, Minecraft Usage Guidelines and applicable interoperability law.
