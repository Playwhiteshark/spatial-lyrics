# Spatial Lyrics — add-on for Show the Lyrics

## v0.1.23 — one switch, automatic Iris selection and synchronized settings (15 November 2026)

The managed compatibility shaderpack is now an **implementation detail**. In **Show the Lyrics → Advanced → Lighting**, use **Turn ON shadow-free lyrics** and **Turn OFF (restore original)**. No manual ZIP selection, additional Python command, or user-managed settings file. First-time activation uses a two-click **Review → Confirm** because it creates a local derivative of Complementary Unbound. Future activations reuse the managed copy. **Restore original now** remains available as a separate emergency button.

On enabling: the mod prepares/reuses a distinct private copy of the original Complementary Unbound ZIP, copies the original pack's **Iris settings** from `<Original>.zip.txt` to `<Managed>.zip.txt`, asks Iris 26.3 to activate the managed copy, verifies which pack actually loaded, and only then enables the glyph-only shadow-bypass tag. On disabling: tagging stops **first**, the current managed settings are copied back to the original options sidecar if it has not been independently changed, and Iris restores the original shaderpack automatically. Existing settings files receive backups before any overwrite. Settings synchronize **at mode switches**, not by constantly writing to both options files; a conflict is reported instead of overwriting independent edits.

**Engineering caveat:** Iris provides a public active-shader query and reload API but **not** a public method for selecting a shaderpack by name. This feature uses a *version-specific* integration with Iris 26.3's own selection setter, verifies the loaded pack and attempts rollback on error. If Iris changes its implementation, enablement fails closed. The original shaderpack ZIP is never overwritten or redistributed. This is still an **experimental test candidate**, not a confirmed GPU/Complementary visual fix: test sun/tree shadows on the letters, shader compilation, underwater distortion, normal world depth and rollback in-game. The full scope of the planned lighting fix remains [issue #30](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/30).


## v0.1.22 — IN-GAME Complementary Unbound shadow bypass manager (15 Nov 2026)

**Goal:** Stop Complementary Unbound from putting its *own* directional/terrain shadows onto the **actual world lyric glyphs**, not boost a glow halo. The original Show the Lyrics glyph renderer is already Minecraft-fullbright, but shaderpack `DoLighting` can still shadow it. This experiment remains **OFF by default** and **not visually validated in Minecraft/Iris yet**.

**No command line or external Python required.** In **Show the Lyrics → Advanced → Lighting**:

1. Press **Open Iris** and select your **original Complementary Unbound ZIP** (the currently installed pack). Return to the Show the Lyrics Advanced menu.
2. Press **Prepare compatible copy**. The first click describes the third-party license limitations and what will be changed. Only a second **CONFIRM** creates a **separate local copy** in this Minecraft instance's shaderpacks folder. The original ZIP is not overwritten, deleted or redistributed.
3. Press **Open Iris** again, select the newly listed `SpatialLyrics-Unlit-<hash>.zip`, and Apply. Return to the Advanced menu.
4. Once Iris is actively using that exact generated and verified copy, press **Enable shadow-free lyrics (experimental)**. Only now are the original lyrics tagged at submission time and the compatible shaderpack allowed to bypass its `DoLighting` calculations **on those glyphs only**.
5. **Undo at any time with the always-available `Restore original now` button.** The mod immediately stops tagging glyphs, even if the modified pack remains selected, so letters use their normal lighting. You can also select the original Unbound ZIP again through Iris. Neither action deletes or modifies either pack.

**Safety:** When Iris is absent, shaders are disabled, the active pack changes, the generated pack is missing/altered, or the Iris active-pack API is incompatible, the tagged-lightmap feature **automatically falls back to ORIGINAL rendering**. v0.1.21's old toggle is reset to OFF on upgrade. The mod doesn't edit Iris configuration or switch packs through unsupported private methods. It uses Iris's official shader selector, and reads the currently selected pack name **read-only** for gating. No network downloads or ZIP changes without explicit two-step user confirmation.

**Limitations:** Complementary's license may restrict modifications to pack code. This workflow is for a user's **local personal copy only**, subject to their installed license; **do not redistribute** the derived ZIP. This is a source-tested *compatibility candidate*, not proof the pixel shadows are removed: the precise Iris UV2 tag route and shaderprogram need real in-game testing. If the effect is absent or shader compilation fails, press Restore and switch back to the original pack. See [lighting implementation and test matrix](docs/LIGHTING-EXPERIMENT.md). The original `scripts/make_complementary_lyrics_unlit.py` remains developer-only legacy tooling and is **not part of the player setup**.

Related: [actual light issue #30](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/30), [in-game UX #36](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/36), [other shaders later #37](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/37). V0.1.18 placement, v0.1.19 recorder and original lyric timing are unchanged.

An **experimental, client-only Fabric add-on** for Minecraft Java Edition **26.3**, designed to extend **Show the Lyrics 2.0.2+26.3** without replacing its Spotify integration, song timing, GUI, animations or GPU text renderer.

> **v0.1.19 (14 November 2026): local motion and lyric-visibility recorder, OFF by default** — this adds opt-in dataset collection only. It does not implement the shader lighting fix, second-chance rescue or predictive placement. The recorder passes automated builds/tests but needs a real Minecraft acceptance test. v0.1.18 lyric placement, rendering and follow remain the unchanged behaviour while recording is off.

## v0.1.19 — optional local dataset recorder (default OFF)

On the original **Show the Lyrics → Advanced → Motion data recorder** section, choose 30/60/120 Hz frame sample target and click **Start recording** only when you want to collect data. Click **Stop recording** to stop. **Recording never starts automatically on game launch, and the setting is not persisted as "on".** Recording also stops on world change/disconnect and is designed to stop after a write error.

When OFF, recorder callbacks return immediately without sampling, raycasting, writing files or allocating a recording buffer; the existing Fabric Mixin hooks are still registered with Minecraft, so an untested runtime compatibility regression cannot be ruled out until gameplay validation. The mouse event callbacks explicitly check the recorder state before querying Minecraft mouse state. No network export, original lyrics, track names, world identity or account details are captured.

When enabled, seven CSV streams plus `metadata.json` are written under `config/spatial-lyrics-motion/<session>/`: movement/input/camera/physics, relative mouse input, environmental context, lyric placements, approximate in-frustum time, bounded block-collision rays and **unrendered** alternative anchor comparisons. `analysis/load_motion.py` and `analysis/placement_report.py` provide pandas analysis helpers. Geometric exposure is **not** confirmation that lyrics were readable or noticed. See [recorder documentation](docs/MOTION-RECORDING.md) and [visibility and terrain details](docs/PLACEMENT-MEASUREMENTS.md). **Do not assume the recorder has been gameplay-tested solely because Java CI passed.**

The existing `build.py` release destination intentionally retains the legacy `0.1.8-source-candidate` filename for local Desktop Tools compatibility; the Gradle `mod_version` / Fabric mod metadata is the source of truth. Do not treat the old filename as the installed version.


## v0.1.18 — adjustable running-follow intensity, respecting the original master

The existing **Earlier follow while running** feature now has a separate **On-foot follow intensity** slider (0–100%, default 30%) on the original Show the Lyrics Advanced page. This controls **the fraction of the ORIGINAL Anchor Follow maximum**, not an independent replacement. With original Anchor Follow at 80%, intensity 100% gives 80% camera-translation following while sprinting, intensity 50% gives 40%, and intensity 0% gives none. The speed activation threshold remains adjustable 2–7 blocks/s (saved default 4) with a gentle, 1-block/s activation ramp; full selected intensity is reached at start+1. At a start of 3, even ordinary walking can attain full configured following. Disable the existing on-foot toggle to return exactly to upstream follow behaviour.

Technically, only the original private `Lyrics3DRenderer.followStrength()` return value is adjusted on foot; the original renderer continues to multiply by `Math.min(1, config.anchorFollow3D)` and update its own `worldAnchor`. No extra anchor repositioning or text replacement occurs. The Mixin **does not intercept or mutate** the original Anchor Follow setting. The new intensity feature explicitly excludes gliding with elytra, scoping and riding, leaving **all elytra follow and spyglass flight presentation identical to v0.1.17**.

The briefly explored alternative of **independent on-foot maximum following** (e.g., 100% on foot while retaining 80% elytra/global master) was **withdrawn at the user's request** and is **documented only** for future optional development: [Deferred independent follow cap](docs/DEFERRED-INDEPENDENT-ON-FOOT-FOLLOW.md). It is not active in this JAR. Normal physical-size/compact-flight and predictive-placement experiments remain separate.

## v0.1.17 — original renderer follow threshold for on-foot sprinting

This deliberately **does not restore the failed v0.1.3–v0.1.4 running-follow controller**, which looked like it was repositioning already placed text. Instead a very narrow Mixin hooks the **return value** of the original Show the Lyrics 2.0.2 `Lyrics3DRenderer.followStrength()`. Its camera-translation world-anchor movement remains the **only** motion engine for normal lyrics. The original formula `clamp((horizontalSpeed-7)/13,0,1)` remains intact when the new setting is disabled. When enabled and walking/running unscoped on foot, an earlier monotonic ease-out activation begins at **4.0 blocks/s** (configurable from 2 to 7), reaches full original strength at 20, and never falls below the upstream result.

Importantly, **elytra following is completely excluded**: `isFallFlying()` skips the Mixin, and at horizontal speeds 20+ blocks/s the underlying numeric curve also returns the original value. Passenger mode and spyglass scoping are similarly excluded. The existing **original Anchor Follow slider** (80% in the user's setup) still multiplies the resulting strength; our code never overwrites it. At ordinary sprint speed ~5.6 blocks/s, a 4.0 threshold yields a gentle ~15.2% actual follow when the original Anchor Follow is 80%. It doesn't move, respawn or re-anchor text independently; it merely lets the original renderer translate its existing anchor by the ordinary camera-motion delta.

Two controls in the *original* Show the Lyrics Advanced page under **Normal movement**: **Earlier follow while running** (on/off, default on) and **Original follow starts at** (2–7 blocks/s, default 4). Turn the first off to compare with pristine upstream follow. Does not affect normal elytra size/distance, spyglass Automatic/Strong/World-fixed, predictive placement, cave/pitch issue #23, Test Lab, shaders or original lyric timing. In-game on-foot acceptance is still required after a successful build.

## v0.1.16 — automatic per-lyric flight presentation + longer sky anchors

**Adaptive Hybrid has been removed.** The prior controller waited for a placed lyric to drift toward a 1° boundary and then slid its anchor along an invisible viewport wall. The new **Automatic (choose once)** setting instead selects exactly one of the two existing *complete* modes **when a new scoped lyric is created**, never altering that decision during the line:

- **World-fixed:** Real XYZ world anchor and constant world-space text size, with natural parallax and natural size growth/shrink as the player approaches/recedes (v0.1.15).
- **Strong follow:** Existing v0.1.13 translation-only compensation and stable-size proxy; no camera-rotation following.

The new `ScopedFlightAutoSelector` examines only the new lyric's *actual* sky/surface-raycast anchor and the player's instantaneous **3D velocity** (including flying vertically). This is a deliberately small current-motion heuristic, **not** a gaze predictor or a line-duration look-ahead: near anchors (under 24 blocks), high transverse angular speed (over 4°/s) or rapid approach (over 35% of distance per second) choose Strong; otherwise choose World-fixed. If motion data is unavailable, Automatic conservatively chooses Strong. The result is latched with the lyric. `ScopedFlightAutoSelector` is a self-contained policy seam for the future predictive-placement system, which can replace the decision logic without changing either rendering mode.

**Sky anchor distance** is now **384 blocks** by default (previously 192), adjustable using the *existing* Show the Lyrics Advanced slider over 32–512 blocks. A one-time migration upgrades a saved old-default value of exactly 192 to 384; values already customized to other distances are preserved, as are all appearance settings (including the user's independently configurable `spyglass.apparentDistanceBlocks=102`). If a raycast hits closer terrain, the anchor remains at that real hit; this is not a force-placement-through-walls rule. An explicit later selection of 192 remains respected. The old Hybrid drift slider is removed from the menu; any obsolete saved property is ignored.

**Runtime caveat:** Actual world-fixed text at 384+ blocks may be affected by the game's rendering distance, depth clipping or shader pipeline. Compare a sky/no-hit direction with a downward near-surface direction, and compare Automatic against the two manual modes. The renderer, upstream `LINES`, position variety, Test Lab, font, animations, music and deferred unscoped verticality issue [#23](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/23) are unchanged.

See [targeted v0.1.16 gameplay plan](tests/TEST_PLAN.md). Source tests and CI are not a substitute for Minecraft acceptance.

## v0.1.15 — genuine physical World-fixed comparison

**During scoped elytra flight, World-fixed now renders text geometry at its actual selected world anchor with a constant world-space glyph size.** The ordinary on-foot spyglass renderer is unchanged. It bypasses the dynamic camera-relative 64-block rendering proxy *and* the v0.1.12 approach-size suppression. As the player moves, the lyric now grows naturally as the camera approaches, shrinks as it recedes, and moves across the view through natural parallax. The existing `spyglass.apparentDistanceBlocks` (102 in the user's configuration) still determines the **initial** glyph scale, and the v0.1.13 speed-lead normalization still removes unintended flight-size inflation. The original `facePlayer3D` text-facing setting remains user-controlled: a billboard can rotate towards the camera even when its world position and size are fixed.

**Hybrid and Strong are unchanged**, including the existing proxy, stable-approach-size behaviour and translation policies. The previously observed strange Hybrid motion remains intentionally unmodified pending the user's explanation. Source audit identifies two possible Hybrid position corrections within `ScopedFlightHybrid`: a minimum-forward-depth adjustment for near ground, followed by a lateral/vertical angular drift clamp. These are distinct from the Hybrid size guard and upstream scale normalization; there is no extra World-fixed positional follow applied underneath Hybrid.

**Comparison caveat:** physically rendering at 192 blocks (or other actual anchor distances) rather than bringing geometry to the 64-block proxy could change clipping, occlusion and effective rendering visibility. This is a deliberate diagnostic mode, not a blanket replacement for the proxy. See [v0.1.15 targeted test](tests/TEST_PLAN.md).

## v0.1.14 — compare three elytra + spyglass stabilization modes

The original Show the Lyrics **Advanced** page now provides **Flight stabilization** with three modes. **Adaptive hybrid** (new default) keeps the lyric's world position unchanged while camera translation stays inside a configurable angular drift budget; when that motion threatens readability it shifts the anchor only as much as needed to stay within the budget. Its projection frame is the fixed **creation-time quaternion**: merely turning the camera never triggers movement. It also keeps a minimum fraction of its initial forward depth when the player approaches/passes a very close anchor. **Strong follow (v0.1.13)** restores the previous 96% camera-translation compensation exactly, and **World-fixed** applies no flight stabilization, retaining natural parallax.

A **Hybrid allowed angular drift** slider (0.25–3°, default 1°) makes the trade-off adjustable. Flight mode choice persists as `spyglass.flightStabilizationMode` in the existing Spatial Lyrics properties, applied when the next scoped lyric begins. No hardcoded 102: apparent distance continues to use `spyglass.apparentDistanceBlocks`. All three use the existing v0.1.13 speed-lead normalization and v0.1.12 approach-size guard. The new policy is deliberately separate from camera placement and future full-3D unscoped vertical-gaze issue [#23](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/23).

The hybrid's 1° budget estimates **centre drift from the initial viewing direction**, not complete text bounds or an exact aperture. See [v0.1.14 target test](tests/TEST_PLAN.md). Source/JUnit/CI success does not replace an in-game test.

## v0.1.13 — scoped elytra initial size and translation stability

The original Show the Lyrics 2.0.2 bytecode was inspected directly in the pinned build dependency. At high movement speeds, upstream `anchorScale` is the ratio of its speed-lead-adjusted distance to the configured base distance. With the user's `textDistance3D=15` and `speedLead3D=2`, this can make lyrics **55/15 ≈ 3.67× larger at creation**, even though Spatial Lyrics reads the configured apparent distance (102) correctly. The scoped flight-only `ScopedFlightScale` policy removes this extra factor using the *live upstream configured and placed distances*, without hardcoding 102 or changing font size.

The original renderer already shifts its world anchor with the player's camera movement through `anchorFollow3D`. `ScopedFlightTranslation` reuses that actual upstream anchor delta instead of inventing a second renderer. It adds 96% of any **remaining camera translation** during active gliding, so fast-moving lyrics stay considerably steadier in the narrow scope without following camera **rotation**. It shifts the world anchor and the distance reference together. No such translation is applied on foot; overlarge per-frame teleports are rejected.

These are two separate helpers that affect **only scoped elytra presentation** through the existing original-renderer Mixin seam. The v0.1.12 approach-size guard remains in effect. Original unscoped LINES behaviour (including the known horizontal-only vertical-gaze issue), original SCATTER, Test Lab, 70%-variety placement, shader rendering, raycasts, menu and stored settings are unchanged. Future normal-mode 3D gaze placement belongs in an independent `placeAnchor` strategy, not these policies.

**Status:** source implementation and automatic tests; Minecraft runtime acceptance required. See [targeted testing](tests/TEST_PLAN.md) and [issue #6](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/6).


## v0.1.12 — scoped elytra lyric-size safety (focused candidate)

**One correction:** When a spyglass lyric is rendered during actual elytra gliding (`isFallFlying`), its scale will no longer balloon merely because the player is approaching its stationary world anchor. In v0.1.11, apparent angular size grew roughly as **creation distance / current distance**. v0.1.12 uses a bounded multiplier **`min(1, currentDistance / creationDistance)`** for that lyric only, before the existing scale safety clamp. This keeps its projected apparent size from increasing beyond its original-distance size during the approach; flying away still shrinks naturally.

The flight decision stays latched until the **next lyric**, so landing does not instantly return the current text to its previous oversized state. **When not gliding, the multiplier is exactly 1** and the existing normal scoped rendering behaves as before. The original **unscoped** Show the Lyrics renderer never uses this helper.

No change to where lyrics appear, world anchoring, surface raycast, proxy position, LINES/SCATTER format, saved slider values (including apparent distance **102**), original upstream music logic, Test Lab, shader handling, transition lock, or the v0.1.11 rollback of v0.1.10. No flight-path prediction, new menu option or broad Minecraft changes.

**Evidence boundary:** The approach-growth mechanism follows directly from the current Java source and is covered by isolated JUnit calculations. The original mod's speed-lead effect on its input font scale is not conclusively measured, so **do not claim all elytra-size issues are fixed** until a scoped flight test confirms the improvement. See [issue #6](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/6) and [targeted test](tests/TEST_PLAN.md).

## Current policy — v0.1.11 rollback (10 November 2026)

**At the user's request, the v0.1.10 circular scattering experiment and its generator-only preview have been removed from the active build.** The placement chooser, line gate, original Advanced menu, translation map and generator tests are restored **byte-for-byte from v0.1.9**. The original upstream **normal lyric position generator was never modified**; Spatial Lyrics only chooses new angles when it sees a scoped lyric. The working in-world Test Lab, original world anchoring, original Show the Lyrics rendering, zoom perspective, transition lock and existing settings remain intact.

The user observed that the v0.1.10 menu diagram looked similar with and without spyglass, because it was an **angular-position drawing in the GUI**, not an observation of projected text in the actual world. Its circular appearance did not establish that screen-spaced text would fill the scope. **No further manual scattering or frame-fitting work is planned now.** Revisit world-space presentation as part of separately developed predictive placement, not another tweak to an arbitrary offset table.

The complete v0.1.10 implementation is preserved in [PR #18](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/pull/18) and commit `6c46a09e9c55e9b036a0744947c02f7d0b136816`; this is a new forward revert commit, **not a history rewrite**. No elytra logic has changed. The 0.1.11 number avoids reusing the older 0.1.9 build identifier.

## Current candidate — v0.1.10, actual generator distribution plus diagnostic

The user's **in-game v0.1.9 test still looks confined to a rectangle near the crosshair**. That version still repeated eight fixed yaw/pitch points; the previous pitch adjustments were not enough.

**v0.1.10 implements exactly the two requested related changes:**

1. **Circular camera-angle placement:** `SpyglassPlacement.choose` now uses 64 deterministic positions filling a **disk** instead of eight repeating points in a rectangular envelope. Each eight-line Test Lab cycle visits all eight angular sectors, and later cycles rotate through new radii. The chosen offset is still recorded ONCE per lyric; the existing 3D world anchor, proxy, perspective, shader rendering, LINES text layout, transition latch, saved variety slider (0–100%) and 0% legacy centred fallback are unchanged. At 70% the candidate angular centres span approximately **4.78° horizontally and 4.57° vertically**; this is angular data, **not guaranteed pixel position on your screen**.
2. **Distribution Preview** within original **Show the Lyrics → Advanced → Test Lab**. Click **Preview** to open a lightweight screen plotting the very same generator's 64 camera-angle positions at your current variety setting. The **next eight actual scoped positions** are highlighted, with optional short sample-text labels (toggle to dots-only); the remaining 56 are points. The circle represents the generator's 100% angular envelope, **not** the measured Minecraft lens boundary. Click **Back to Show the Lyrics** to return. It does not simulate world text rendering or change user settings, playback or the Test Lab stream.

**Why both:** Compare the new preview's circular angular map with the **real** in-world Test Lab at 1s/line. If real lyrics still appear rectangular, the next diagnosis should measure FOV, spyglass crop, line width and the world-to-proxy projection rather than keep changing offsets. No elytra scale fix or predictor was included.

**Current status:** source and isolated test implementation; **in-game acceptance pending**. See [issue #5](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/5) and [tests/TEST_PLAN.md](tests/TEST_PLAN.md).

## Current candidate — v0.1.9, vertical placement balance

**One gameplay change:** The existing eight-position Spyglass Mode generator now distributes *whole lyric lines* more evenly **above and below the crosshair**. The previous pitch offsets placed three of eight lines near the vertical centre at the user's usual 70% variety setting; the updated offsets alternate above/below, have four positions on each side, and stay roughly **0.77°–1.44°** away vertically at 70%. All eight **horizontal** offsets are unchanged.

The same **Spyglass position variety** slider remains 0–100%, with 0% restoring precisely centred placement. The original LINES text layout, world anchoring, sky/surface raycast, proxy scaling, transition lock, upstream rendering, and v0.1.7 **Test Lab** have not been changed. Elytra scaling and flight-path prediction are excluded.

The full-source v0.1.8 migration was confirmed working in Minecraft by the user (including launch, Test Lab, spyglass view, and stopping the stream). **v0.1.9 is built from that source**, but its new distribution requires a quick in-world Test Lab check before calling the change accepted. See [issue #5](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/5).

## Source rebuild — v0.1.8-source-candidate (9 November 2026)

**Foundational repair, not a new gameplay feature:** all active Spatial Lyrics Java source, including the original sky/surface/proxy renderer (`TelescopeLogic`) and its actual renderer `LyricsRendererMixin`, is now independently authored and version-controlled in `src/main/java`. The historical `legacy-0.1.0.jar` *is no longer a build dependency*. Obsolete duplicate source and patch tooling have been removed from the active repository. The old `build.py` now invokes Gradle rather than repackaging bytecode.

**Clean build:** Fabric Loom **1.19.4**, Java **25**, Gradle **9.9.0**, with the separately published original Show the Lyrics **2.0.2 Fabric** downloaded as a pinned `compileOnly` dependency via CurseMaven (`1707626:9466706`). It is never bundled. A tiny isolated Java source signature bridge is used to compile against upstream's private nested `CameraView` type and excluded from packaged JARs. [GitHub Actions](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/actions/workflows/build.yml) builds on a clean Linux runner and verifies that the output contains only independent add-on classes.

**Acceptance boundary (updated):** The user confirmed that the source-built v0.1.8 worked in Minecraft, including launch, normal/spyg​lass Test Lab, and stopping it. This migration is accepted as the baseline. The v0.1.9 *distribution change* is separate and not yet user-accepted. No vertical distribution or elytra gameplay changes are included. Full source-build instructions: [docs/BUILD-AND-SOURCE.md](docs/BUILD-AND-SOURCE.md), [issue #1](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/1).

## v0.1.7 — built-in Test Lab (single-feature candidate)

**This release adds no lyric positioning or elytra fixes.** In the original **Show the Lyrics → Advanced** tab, a **Spatial Lyrics — Test Lab** subsection now provides **Sample interval** (click to cycle 1s → 2s → 4s) and **Start test / Stop test**. Enter any Minecraft world, open Advanced, click Start test and return to the world. The Test Lab produces **eight distinct short synthetic lines** on a continuous 8-second loop at the default 1-second interval, independent of Spotify. Observe them with and without the actual spyglass. Stop by reopening Advanced and clicking Stop test; active tests also automatically stop when the world changes.

Unlike a fake HUD or a 2D menu preview, it enables the original upstream `PreviewState.setDemo(true)` and supplies a short synthetic `TrackInfo` + `Lyrics` timeline to **the original `Lyrics3DRenderer`**. Therefore the existing LINES layout, Typewriter animation, ordinary placement and Spatial Lyrics spyglass world-anchor/proxy transformation are exercised by the same rendering code as actual songs. It never pauses, seeks or updates Spotify; its mode/interval are session-only, not persisted to either configuration file. The original preview state is restored when testing stops.

**Limits:** This is a placement stream, not a fully interactive debug console. No test-menu scenario selector, on-screen technical overlay, single-step button, preview-only positioning mock, flight correction or vertical rebalancing is included. Additional scenarios should be separate small iterations only when useful. The new preview Mixin targets were checked against the exact original 2.0.2+26.3 JAR; isolated Java fixture, lifecycle and menu tests pass. **Live Minecraft compatibility and the actual 1-second in-world result remain user-test requirements.** If it fails, remove only v0.1.7 and restore v0.1.6.

## Current test candidate — v0.1.6 (9 November 2026)

**Exactly one gameplay change from v0.1.5: varied world-space placement of successive spyglass lyric lines.** [Issue #5](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/5) is implemented in a test build, **not yet validated in Minecraft**. Normal Show the Lyrics `LINES` remains the user's selected layout; v0.1.6 changes only the **direction of a newly created spyglass world's anchor**. A tiny deterministic sequence of bounded camera-local directions (within 1.9° horizontal and 1.05° vertical at 100%) alternates new lines without continuous motion, extra rendering, or prediction. The original `TelescopeLogic` raycast, surface detection, world-anchor persistence, proxy scale/perspective, and `LinePresentationState` class are **byte-identical to v0.1.5**.

The existing Show the Lyrics **Advanced** menu gains **Spyglass position variety**, a 0–100% slider in steps of 10, **70% default**. **0% restores exactly centred v0.1.5 direction selection**, so comparisons need no JAR swap. A saved prior config without this key defaults to 70%; the user's recorded apparent distance of **102 blocks** and all other existing preferences are preserved. This is an **angular placement** control, not the upstream SCATTER text layout.

No changes to elytra movement/scale, on-foot follow, cave rescue, add-on depth override, gaze prediction, second-chance relocation or learning. Elytra size diagnosis remains independently tracked in [issue #6](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/6). The full source still temporarily relies on the separately authored v0.1.0 add-on renderer bytecode until the Loom migration in #1.

The JAR passed isolated menu, placement math, transition-state, saved-config and five-hook Mixin checks. **The user has now tested v0.1.6 in Minecraft:** variation improved, 0% restored original centring, and previously working world anchoring/transition lock remain correct. Vertical distribution is still too centre-biased. See [issue #5](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/5) for remaining tuning and [Test Lab issue #13](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/13) for faster reproducible testing. For in-game acceptance, see [tests/TEST_PLAN.md](tests/TEST_PLAN.md). Roll back to v0.1.5 by swapping only the add-on JAR. All versions remain recoverable from build history; generated JARs are not committed.

## Next independent feature — in-world Test Lab (design only)

Before another placement-tuning version or the elytra-size fix, implement a **small synthetic in-world placement test** described in [issue #13](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/13). The original Show the Lyrics 2.0.2+26.3 **already supplies `PreviewState.setDemo(true)`**, and its `Lyrics3DRenderer.render` consumes the synthetic `PreviewState.track()/lyrics()` as **real 3D world lyrics**. Built-in sample timing is four lines over 16 seconds; start by exposing and verifying that hook, then add a narrowly scoped synthetic 1s/2s/4s cycle for rapid testing without Spotify.

Use the existing **Show the Lyrics → Advanced** page controls for Start/Stop and cadence (future menu options only as needed); gameplay tests must occur in the world with normal player spyglass input. Always restore actual lyric/media display when stopped or leaving the world. Do **not** duplicate the 3D renderer or show fake lyric HUD text, do not change media playback/user config, and never commit original Show the Lyrics classes/assets. The original `PreviewBox` is a 2D menu styling preview and does **not** exercise world-anchor positions. Keep test harness implementation separate from #5 vertical balancing and #6 elytra scaling.

## Placement requirement — current user setup (clarified 9 November)

**User's usual original Show the Lyrics layout is LINES**, not SCATTER. "Different spots" means **successive complete lyric lines appear in varied positions around the player's view/world**; it does NOT mean the upstream SCATTER text-layout algorithm. Current spyglass lines appear too consistently under the centre crosshair. That is an **anchor placement/distribution defect** ([issue #5](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/5)), not a force-LINES issue. v0.1.5 hard-disabling `forceScopedLine()` preserves selected formatting but does **not** implement varied anchor distribution.

When gliding with elytra while scoped, the user observes lines growing very large on approach, possibly because normal fast-flight placement interacts with fixed spyglass anchors/proxy scaling. This **cause is unverified** ([issue #6](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/6)). The user also finds unscoped elytra lyrics too HUD-like; optional positions around a **predicted flight path** are a later, separately tested [prediction feature](docs/PREDICTIVE-PLACEMENT-DESIGN.md), not part of an immediate flight-size bug fix.

**Actual settings supplied 9 November 2026:** the user uploaded `showthelyrics.json` and `showlyrics-telescope.properties` (no screenshots needed). Original `LINES`, distance **15**, side spread **50**, speed lead **2**, anchor follow **1**, keep-on-screen ON, face-player ON, See Through Walls ON, font scale **1.25** and Typewriter animation. Spatial Lyrics sky anchor **192**, render proxy **64**, apparent distance **102** (different from the baseline default 45), surface clearance **0.35**, spyglass and presentation lock ON. These are observed **saved config values, not proof of the currently installed JAR**. The obsolete `follow.*` flags persist in the user's properties file but are not implemented in the focused v0.1.5 runtime. Store the personal configuration snapshot in the private customization record; do not commit the raw files here. Optimise for this real LINES profile, with one or two lightweight alternate-mode checks. See [development baseline](docs/DEVELOPMENT-BASELINE.md) and the earlier project retrospective. **The later v0.1.6 work changes only per-lyric spyglass placement.**

## Previous focused foundation — v0.1.5 (9 November 2026)

A focused **Spatial Lyrics (Spyglass Mode)** experimental build is now the **development candidate**. It combines the unchanged v0.1.1 world-anchored spyglass renderer with the v0.1.2 per-lyric normal/spyglass presentation lock. The original Show the Lyrics SCATTER/LINES setting remains authoritative, and cave rescue and the add-on's depth override are **hard-disabled**, even when old config flags say ON. It does not include running follow, elytra adaptation, prediction or activity learning.

The original Show the Lyrics Advanced tab contains just **two toggles** (Spyglass world lyrics and Finish current lyric before switching mode), four distance/proxy sliders and Reset. Fabric mod ID `showlyrics_telescope` and existing config file are intentionally unchanged; the display name is now Spatial Lyrics. **The v0.1.5 JAR has passed isolated Java/Mixin packaging tests, but has not been launched in Minecraft.** v0.1.1 remains a working fallback, not the feature-complete foundation.

The staged development and hands-on acceptance milestones are in UCL Timeline's [Spatial Lyrics feature/test checklist](https://github.com/Playwhiteshark/UCL-Timeline/blob/main/public/checklist-spatial-lyrics.js), tracked by [UCL-Timeline #103](https://github.com/Playwhiteshark/UCL-Timeline/issues/103).

## Development approach

The [v0.1.1 baseline](docs/DEVELOPMENT-BASELINE.md) remains the rendering reference. v0.1.5 adds only the earlier per-lyric lock and disables unrelated experimental hooks. Previous versions are preserved in Git history and [version notes](docs/VERSION-HISTORY.md), not as duplicated compiled binaries.

The user's goal is a **controlled engineering starting point**, not just a comfort rollback. Keep the working spyglass perspective unchanged. Disable forced single-line, add-on depth testing and cave rescue during baseline tests **using the existing Advanced menu**; these options are still present in the old working JAR and aren't independently fixed here.

**One change per future release**: first confirm the user's LINES mode and current settings, establish centre-biased spyglass anchor behaviour, then fix varied whole-line **world placement** without changing layout; diagnose scoped elytra scale separately; later add opt-in flight-path prediction. Do not bundle unrelated features or rename the Fabric mod ID during baseline work.

This repository is the **canonical owner** of the add-on's authored code, architecture, tests, release history and outstanding issues. The earlier private notes record is an installation/recovery pointer, not a second copy of product architecture.

## Feature history (not all present in the active baseline)

| Added | Version | Default |
|---|---|---|
| Distant, world-space spyglass lyrics and proportional render proxy | 0.1.0 prototype; fixed in 0.1.1 | On |
| One-line layout while scoping | 0.1.0 | On |
| Depth-tested lyric visibility (nearer terrain/entities can obscure text) | 0.1.0 | On |
| Cave-safe rescue (experimental) | 0.1.0 | Off |
| In-game settings in Show the Lyrics → **Advanced** (no Mod Menu) | 0.1.1 | — |
| Hold existing lyric's presentation until the next lyric | 0.1.2 | On |
| Gentle camera-follow when walking/sprinting | 0.1.3 | On (20%) |
| Keep telescope lyrics world-stationary when moving | 0.1.3 | On |
| Make 0–100% running-follow slider independent of upstream master setting at on-foot speeds | 0.1.4 | 20% |
| Original layout preserved while scoping; optional single-line mode still available | 0.1.4 | Single-line OFF |
| Original See Through Walls setting takes precedence over depth-test experiment | 0.1.4 | Depth-tested OFF |
| Elytra-aware telescope anchor translation (experimental, independent switch) | 0.1.4 | On |
| Cave/forest rescue proper scale and adjustable minimum distance | 0.1.4 | 6 blocks |

In the **active v0.1.6 candidate**, the menu contains **Spyglass world lyrics**, **Finish current lyric before switching mode**, **Spyglass position variety**, four original placement sliders and Reset. The historical v0.1.1 menu also included depth/cave/forced-LINES experiments; v0.1.5 intentionally hard-disables these, regardless of old saved properties. Settings remain in `config/showlyrics-telescope.properties`. Predictive placement and activity learning are not active.

## Install and rollback

1. Install the **original upstream Show the Lyrics 2.0.2+26.3 separately** using its official distribution. Do not replace or patch it.
2. Install only one `showlyrics-telescope-<version>-26.3.jar` at the top level of `%APPDATA%\.minecraft\mods`. Keep older versions under `mods\unused`.
3. Open Show the Lyrics settings → **Advanced** for the Telescope & World Depth options.
4. If the experimental add-on crashes or misbehaves, remove *only* its JAR. The original mod and other graphics mods should remain untouched. **v0.1.6 is the one-change candidate; v0.1.5 is the closest comparison build and v0.1.1 is the user-confirmed fallback.**

## Version and provenance

See [VERSION-HISTORY.md](docs/VERSION-HISTORY.md) for **exact build SHA-256s**, known defects, feature differences, test status, and links to their origin. Version history before this repository was created was reconstructed from actual retained build artifacts and source repair kits; **it is not original Git commit history**. Do not fabricate historical tags or test results.

`0.1.0` through `0.1.3` were built as **incremental bytecode-repair packages**. The historical binary repair process is retired; new builds use the complete, version-controlled source and a standard Fabric Loom workflow. See [BUILD-AND-SOURCE.md](docs/BUILD-AND-SOURCE.md) for the current clean source-build contract.

## Source and testing

**Repository policy:** preserve previous versions as a **documented changelog of features, bugs, fixes and test status**; do not check in historical compiled JARs or ZIP repair kits merely for archival purposes. See [Version history](docs/VERSION-HISTORY.md) and [history/versions.json](history/versions.json). The exact binaries are not necessary for ordinary users to install the current add-on.

**Build migration completed in source:** the formerly missing original add-on renderer and integration Mixin have been reconstructed as Java source and are compiled by Fabric Loom, with no locally retained legacy add-on binary. The source-build candidate has clean CI evidence but still requires a Minecraft gameplay parity test ([issue #1](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/1)). See [legacy developer recovery](docs/LEGACY-ARTIFACT-IMPORT.md) only if working on that migration.

The **current full-source suite** compiles the v0.1.7 implementation from Java, checks the placement policy, builds with pinned dependencies and asserts the final JAR contains no upstream or compilation-stub classes. The older tests for experimental features are preserved in Git history, not run against the clean baseline. The maths-only gaze estimator under `dev/` is not packaged. Tests do **not** launch Minecraft.

## Planned work

The [predictive placement design](docs/PREDICTIVE-PLACEMENT-DESIGN.md) covers lightweight angular-velocity forecasting, short-horizon walking trajectory, different spyglass parameters, bounded off-screen rescue and optional per-world activity-aware adaptation (creative building, survival exploration, farming, etc.). It specifically avoids SLAM, dense terrain scans and additional render passes. The mod must never delay or resync lyrics to improve placement.

Outstanding work is tracked in this repository's Issues. The original **Show the Lyrics** is All Rights Reserved; do not commit its JAR, copied assets or decompiled implementation. This repository's add-on is a separate optional extension, not an endorsement by its author.

## Repository layout

```text
src/main/java/            Complete current first-party Java + Mixin source
src/compileOnlyStubs/     Non-packaged signature bridge for upstream private CameraView
src/test/java/            Current Java source tests (JUnit), plus tests/ for historical plans
docs/                      Architecture, placement design, release and recovery history
history/                   Retained per-version snapshot manifests
artifacts/                 Optional local-only recovery material; ignored by Git
dev/                       Source-only research prototypes (not shipped)
```

Local standalone checkout is normally under `%USERPROFILE%\CODING STUFF\show-the-lyrics-upgrade`. Runtime configuration and add-on JARs remain within the user's Minecraft instance; do not place installed runtime in Local Windows Tools.
