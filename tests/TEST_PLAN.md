# Spatial Lyrics v0.1.12 — scoped elytra approach-size only

# Spatial Lyrics v0.1.18 — configurable running-follow intensity

**Strict scope:** normal, unscoped, on-foot movement only. The original `Anchor Follow` master remains authoritative; gliding with elytra (scoped or not), riding, and scoping always retain the original v0.1.17 behaviour.

1. In Show the Lyrics → Advanced → Normal movement, enable **Earlier follow while running**, set **On-foot follow intensity = 100%**, and leave **On-foot follow starts at = 4 blocks/s**. Keep the original Anchor Follow at your actual **80%**.
2. Sprint or sprint-jump with an ordinary LINES lyric visible. The original renderer should translate the existing world anchor by **up to 80%** of your camera movement: that is 100% of your *original master*, not an override. Rotation without camera translation should not move the anchor.
3. Change intensity to 50%, 30%, and 0%. At steady sprint speeds, expect up to 40%, 24%, and 0% actual follow with your 80% master. No respawn, reanchoring or instantaneous jumps.
4. Set start speed to 3 blocks/s to reach full selected intensity at normal ~4.3-block/s walking. The original start=4 setting makes full selected intensity available by 5 blocks/s. The 1-block/s activation ramp should be smooth.
5. Turn the running-follow toggle OFF: the original 7-to-20 blocks/s activation calculation and your 80% master apply unchanged. Restore your preferred settings afterward.
6. **Mandatory flight regression:** do both ordinary elytra flight and scoped elytra flight, including slow glides, turns and fast descents. Compare with v0.1.17. The new hooks must skip `isFallFlying()`, so the original normal-flight follow and the existing scoped Automatic / Strong / World-fixed behaviours must be identical.

**Deferred independent-cap experiment:** Documented at `docs/DEFERRED-INDEPENDENT-ON-FOOT-FOLLOW.md` only, **not included**. Gameplay acceptance is pending even if Java25 Gradle/JUnit/JAR checks pass.

---


# Spatial Lyrics v0.1.17 — widened original follow threshold, on foot only

**What changed:** Only the original renderer's follow-strength numeric return while on foot, not scoping, not gliding, and not a passenger. No new text-placement system or per-frame extra anchor shift. **Elytra remains untouched.**

1. With v0.1.17 alongside original Show the Lyrics 2.0.2, leave your **original Anchor Follow at 80%**. In Show the Lyrics → Advanced → Normal movement, enable **Earlier follow while running**, and set **Original follow starts at 4.0 blocks/s**.
2. Walk slowly, below about 4 blocks/s, past a new ordinary LINES lyric. It should stay at its original world position, with no extra following or snapping.
3. Sprint and sprint-jump without scoping while a line remains visible, e.g. Test Lab at 4-second lines. Lyrics should gently follow camera **translation**, not rotation, with the ORIGINAL renderer's smooth camera-delta movement. It should not respawn, teleport or replace a lyric when you change movement direction. At sprint ~5.6 blocks/s and 80% original slider, expect about 15.2% following.
4. Turn your view without moving: no anchor translation at all. At higher speeds the original strength reaches the original level by 20 blocks/s and is not modified above it.
5. Toggle **Earlier follow while running** off and repeat. This restores the exact upstream follow curve (zero under 7 blocks/s). You may adjust the new threshold between 2.0 and 7.0 to find a comfortable start without changing your original 80% slider.
6. **Regression: test elytra both scoped and unscoped**, at different flight speeds, and compare with v0.1.16. The hook checks `isFallFlying` and skips all corrections; prior flight following, size and anchor behaviour must be visually identical. Also briefly test passenger and spyglass modes.

**Not covered:** compact physical size/distance of normal flight text, future predictive layout #1 or unscoped pitch/verticality #5. CI compile and numerical tests alone do not verify runtime appearance.

---


# Spatial Lyrics v0.1.16 — one-time Automatic mode + 384-block sky anchor

**Installation:** Minecraft 26.3, original Show the Lyrics 2.0.2 + exactly one Spatial Lyrics v0.1.16 JAR. Back up v0.1.15 in `mods/unused`. In Show the Lyrics → Advanced → SPYGLASS — ELYTRA FLIGHT select **Flight stabilization: Automatic (choose once)**. The old **Hybrid allowed angular drift** slider has been removed. **Strong follow** and **World-fixed** are still selectable for direct comparison. The chosen menu mode applies to the next new lyric.

**Sky distance:** Existing **Sky anchor distance** now defaults to 384 blocks, remains adjustable 32–512. On first run, the old saved default 192 upgrades to 384 automatically; custom values other than 192 remain as saved. The **Apparent text size/distance** remains separate; don't change your existing 102 setting.

1. Start the existing in-world Test Lab at a comfortable 2–4 seconds per line. With elytra + spyglass, aim across open sky or at distant terrain and glide. A line sufficiently far away with modest sideways motion should be World-fixed: **natural parallax and natural approach/recede size** throughout that line, with no sudden stopping at the edge.
2. Glide over close ground, aim downward with the spyglass, and generate another line. A close raycast anchor plus fast motion should choose **Strong follow**: much less parallax and no mid-lyric change of style.
3. Compare **manually** with World-fixed and Strong follow in otherwise similar positions. The Automatic line should behave consistently like one of them for its entire lifetime; it should never transition at a viewport border, gradually turn into another policy, or chase camera rotation.
4. At a stationary camera position, rotate the view: the lyrics must move naturally relative to your view in *both* chosen modes. Translation is the only input to Strong's follow motion. Switching settings mid-line must not teleport an existing lyric.
5. Look at completely open sky with World-fixed selected at 384, then 512 blocks. If a distant lyric disappears or becomes clipped by far-plane/render-distance limits or shaders, report that separately; adjust the existing sky slider down without changing text size. The distant anchor setting won't override closer raycast hits.

**Decision inputs** are deliberately simple and instantaneous: anchor distance and 3D player velocity; no predictive history, terrain scan or lyric-delay mechanism. The selector resolves `AUTO` to one concrete mode once at creation. No change to original unscoped horizontal-only vertical gaze (deferred #5), original SCATTER/LINES engine, original shader pipeline or lyrics/test lab. Build tests verify selection, migration and existing size math, but in-game acceptance remains required.

---


# Spatial Lyrics v0.1.15 — physical World-fixed comparison (10 November 2026)

**Only one mode is changed.** Select **World-fixed** in Show the Lyrics → Advanced → SPYGLASS — ELYTRA FLIGHT, and generate a *new* lyric (mode selection is latched per line). Unlike v0.1.14, this mode now renders at the true world anchor and fixed world-space scale **once a scoped lyric has been marked as elytra-gliding**; on-foot scoped behaviour remains unchanged. The camera-relative proxy is bypassed; the v0.1.12 size guard is intentionally disabled **only** for World-fixed.

1. Keep your original Show the Lyrics 2.0.2 and original settings, including sky=192, proxy=64, apparent=102 and LINES; remove v0.1.14 from mods before installing 0.1.15.
2. Fly with elytra and use the spyglass Test Lab. Choose **World-fixed**. Fly towards a newly created lyric: it should **get bigger**, not stay the same size or shrink. Fly away: it should shrink. Sideways motion should create ordinary natural parallax. Turning the camera alone must not translate the world anchor.
3. Compare with **Strong follow** and **Adaptive hybrid** from the same menu: their approach size guard and camera-relative render proxy remain identical to 0.1.14. Their initial apparent size should still reflect 102 blocks. Don't judge Hybrid's strange behaviour yet; it has deliberately not been modified.
4. Check for a new effect of physically rendering at the far anchor: distant lyrics may be clipped, occluded or culled differently from their 64-block proxy versions. Report this separately if it occurs. You can restore 0.1.14 to compare.

**Implementation boundary:** original external renderer, layout, position scattering, saved settings, 102 apparent distance, font scale, shader pipeline, normal-mode verticality #5, and test lab untouched. No new mode setting needed. Java25/Gradle build, JUnit and JAR-ownership checks are structural evidence; the World-fixed real-world rendering comparison still requires an in-game observation.

---


# Spatial Lyrics v0.1.14 — choose scoped elytra flight stabilization

This build adds an **Elytra + spyglass** setting to the original Show the Lyrics Advanced page. It does not implement the separately deferred ordinary LINES verticality change.

**Settings:** In **Show the Lyrics → Advanced → SPYGLASS — ELYTRA FLIGHT**, click **Flight stabilization** to cycle between:
- **Adaptive hybrid** (default when no saved mode exists): World-fixed until camera *translation* makes the lyric drift more than the selected **Hybrid allowed angular drift** (1.0° by default) from its initial direction. Moves the anchor only enough to limit that drift, and keeps it in front when close. It never uses a newly rotated camera frame for correction.
- **Strong follow (v0.1.13)**: Exact previous 96% residual camera-translation compensation behaviour. Use for direct comparison.
- **World-fixed**: No elytra anchor-translation correction. Closest to the original distant world-anchor behaviour.

The mode choice is stored in `config/showlyrics-telescope.properties` as `spyglass.flightStabilizationMode` and **applies to the next generated line**. Its allowed drift slider is `spyglass.hybridAngularDriftDegrees` (0.25–3.0°, default 1.0°), used only by Hybrid. Neither touches the user's independent configurable apparent distance, presently 102 blocks.

**Targeted test:** Keep your original Show the Lyrics 2.0.2 and existing `LINES`/spyglass settings. Install only Spatial Lyrics v0.1.14, start the already-working in-world Test Lab at 2s or 4s per lyric, and perform the *same* elytra glide while scoped in each mode. Compare a far sky anchor and a near downward ground raycast. The expected ranking is World-fixed (largest natural parallax, most likely to leave the view) → Hybrid (natural drift until a ~1° angular budget is exhausted, then only the necessary motion) → Strong (least drift).

**Important rotation-only check:** While gliding, pause camera translation if possible (or test from still position in an eligible flight situation), then turn camera left/right/up/down. The lyric must move *on screen* in the natural opposite direction, and the world anchor must **never follow the turn** in any mode. The hybrid policy uses a creation-time quaternion frozen for the whole lyric, and its correction is only called when the camera's *position* has changed. Changing the mode mid-line should not teleport the existing lyric: it takes effect on the next lyric.

**Not part of this change:** font size, 102 apparent-distance behavior, v0.1.12 approach-size guard, v0.1.13 initial-size normalization, original unscoped renderer, normal pitch/verticality issue #5, spyglass line-position generator, Test Lab, or shaders. No new 3D renderer. Ground/normal mode unaffected.

The hybrid is a **bounded angular-drift policy, not a complete glyph-width or exact spyglass-aperture clipping solver**. In-game judgment is needed for the default 1° threshold and the closest terrain cases.

---


# Spatial Lyrics v0.1.13 — scoped elytra initial-size and drift

**What changed:** v0.1.12 already stopped size growth while approaching a distant lyric. v0.1.13 additionally removes the original renderer's speed-lead scale inflation at *creation* for scoped elytra lines, and translates the spyglass anchor with the player's flight movement by reusing the original anchor-follow delta. The residual translation compensation is 96% only during actual gliding; camera rotation remains world-relative (not a screen/HUD lock).

**User profile / do not edit settings:** Show the Lyrics 2.0.2 + Fabric 26.3, LINES; textDistance3D=15, speedLead3D=2, anchorFollow3D=1; Spatial Lyrics sky=192, proxy=64, apparent=102, position variety=70%. The 102 value remains a configurable variable, not hardcoded.

1. Archive v0.1.12 under `mods/unused`, then install **one** v0.1.13 add-on alongside the separately installed original Show the Lyrics 2.0.2 JAR.
2. While standing and scoped, look at a lyric: confirm normal ground presentation still looks the same. No need to repeat earlier Test Lab, SCATTER or shader acceptance.
3. Start gliding with elytra and use the **existing in-world Test Lab** at a comfortable 2–4s interval. While scoped, compare the *initial* size of a new lyric with the same lyrics while grounded. They should be comparable at your unchanged 102-block apparent distance (not ~3.67× larger).
4. Keep looking at the same scoped lyric while travelling or descending: its position should now remain much steadier in the scope under **translation**, and its angular size should remain stable as you approach (the previously accepted v0.1.12 behaviour). Turning the camera deliberately must still move the text across the view, confirming it is not HUD-locked.
5. End gliding: the current lyric should not snap larger; its anchor should stop following flight translation. The next normally generated line must still use ordinary placement.
6. Optional edge case: after an abrupt teleport or dimension change, the prior line must not be dragged dozens of blocks by the stabilizer.

**What is not in this build:** normal unscoped vertical-gaze placement; cave/hill placement redesign; flight-path prediction; changes to the eight-position spyglass generator; extra settings or a new text renderer. Future verticality should enter through a separate normal-mode placement policy at the existing `placeAnchor` seam, not through the scoped elytra presentation policies.

CI compiles first-party Java sources, runs pure-math JUnit tests for speed-lead normalisation and translation reuse, and checks JAR ownership. **CI does not prove the in-game appearance**; keep runtime acceptance pending until the scoped-elytra gameplay check.

---


This version addresses **only** the growth of world-anchored lyrics as you fly toward them **while using a spyglass**. Keep your Show the Lyrics and Spatial Lyrics settings unchanged (especially `LINES`, sky distance 192, proxy 64, apparent distance 102). Normal lyrics, positioning, Test Lab and transition behaviour were not modified.

1. Install only v0.1.12 alongside `showthelyrics-2.0.2-26.3.jar`; archive v0.1.11 in `mods/unused` for rollback.
2. In a world, start the **existing** Test Lab at a comfortable line interval (e.g. 4s if 1s is too fast). Begin **elytra gliding**, look through the spyglass, and fly toward the position of an anchored line. Its apparent size should **stop growing** as you close in, instead of filling the view.
3. If a line appears too large **immediately at creation**, separately report that observation; the minimal approach guard prevents growth after creation but does not claim to undo all upstream speed-lead scale effects.
4. No other test required. We have **not** fixed unscoped flight HUD-like lyrics or introduced flight-path prediction. A normal on-foot spyglass lyric should be unchanged by construction.

CI checks a pure-math scale invariant and original ground calculation. Real in-game elytra-size behaviour is the only user acceptance gate. Do not mark solved from compilation alone.

---

# v0.1.11 — revert v0.1.10 preview/scatter experiment

**No new feature acceptance required.** User explicitly withdrew the request for full-disk scattering and a separate generator-only preview; retain the old experiment in Git history. The active code restores the existing v0.1.9 Spyglass Mode positioning, menu, line gate and tests verbatim. The original Show the Lyrics normal placement system, existing in-world Test Lab, source build, renderer and transition lock are unchanged.

- Source verification: compare restored files with commit `9daf4c0c2eb27febe82da9b3d4b8c1df3346ab25`; the distribution preview class should not be in the build.
- Build with clean Gradle/Fabric/Java25 CI and verify mod ID/version `0.1.11`.
- If the user installs the candidate, no lengthy lyric testing: simply check that the **Distribution preview button is absent** and the original in-world Test Lab remains accessible.
- Do not retest unrelated world anchoring, songs, transitions, normal lyric placement, elytra or shader details. Leave positioning as-is pending later prediction development.

---

# Spatial Lyrics v0.1.10 — diagnose generator vs actual rendering

**Only the two user-requested changes are under test:** a read-only generator distribution screen and a wider nonrectangular real placement pattern. v0.1.9's 8 fixed positions were insufficient. Use existing user settings (`LINES`, variety currently 70%, sky 192/proxy 64/apparent 102, Typewriter).

1. Install v0.1.10 as the **only** Spatial Lyrics add-on alongside original `showthelyrics-2.0.2-26.3.jar`. Keep v0.1.9 available in `mods/unused` for rollback.
2. Open **Show the Lyrics → Advanced → Test Lab → Distribution preview**. The page should show **64 plotted generator positions** with the **next eight scoped positions highlighted** and optional sample-text labels (toggle for dots-only), scattered around a circle instead of only eight repeats. This is **angular-space preview**, not the actual rendered text/projection. Use **Back** to return to original menu.
3. Start the **existing in-world Test Lab at 1s per line**, aim the actual spyglass and watch one or two eight-line cycles. Are the *real* lyric centres now visibly distributed around the zoomed view or still mostly in a rectangle? Report whether text is clipped at edges.
4. Compare with the map. If map is round but lyrics are clustered/rectangular, preserve this evidence and investigate actual camera FOV, position transformation, renderer scale, glyph width and spyglass masking next; do not automatically tweak another arbitrary angle table.
5. 0% remains an exact no-offset fallback by code test. No requirement to repeat earlier accepted transition/world-anchor, Spotify or unrelated elytra tests.

Do not label this accepted before the user observes the new in-game preview and actual Test Lab. This version includes **no elytra or predictive-placement features**.

---

# v0.1.9 — Spyglass vertical distribution only

**Test once, with the already working in-world Test Lab.** Keep original Show the Lyrics settings and the Spatial Lyrics sliders unchanged. This build only redistributes the **vertical pitch** of the eight anchor positions. Existing horizontal offsets, layout, renderer, Test Lab, world anchoring and transition lock are not being retested or modified.

1. Install only v0.1.9 with the original `showthelyrics-2.0.2-26.3.jar`; archive v0.1.8 under `mods/unused` for rollback.
2. Open a world, choose **Spyglass position variety = 70%** (or keep it if already 70%), and start Test Lab at **Every 1s**. Scope with your spyglass during one full eight-line cycle. The whole lines should now alternate visibly **above/below the centre**, with noticeably fewer near-horizon placements. Nothing should feel excessively off-screen.
3. Optionally use **100%** only if 70% is still too narrow or too subtle; the same eight positions scale within the current slider.
4. No need to test existing 0% mode, transition lock, elytra, songs or unrelated features unless one visibly regresses.

Acceptance: the vertical placement looks more spread out and natural without clipping; only the line-position distribution is under review. If any issue, restore v0.1.8 and report how the eight lines looked.

---

# Full-source migration v0.1.8 — minimal runtime parity acceptance

This is **only a build/source migration**. No new gameplay options, positioning tuning or elytra improvements are authorized. The CI source-only build and automated tests are not a substitute for actual Minecraft startup.

- Install **one** source-built candidate JAR alongside the original `showthelyrics-2.0.2-26.3.jar`; archive v0.1.7 in `mods/unused`. Keep both original and add-on settings files unchanged.
- Launch Minecraft 26.3 and enter a world. Confirm real original LINES lyrics appear and the v0.1.7 **Test Lab still generates synthetic lines** with normal view and spyglass.
- Verify that spyglass position variety still works at the **existing saved setting** (including 0% centred fallback if that's the chosen setting). The lyric world anchor and per-lyric mode should not suddenly become unstable; report only if they regress.
- Stop Test Lab and check normal lyrics resume. A single focused runtime report suffices. If failed, restore known-working v0.1.7 and provide `.minecraft/logs/latest.log`. Do **not** test elytra scaling or vertical rebalancing as part of this migration.

Code and build checks are separate: clean GitHub runner `gradle clean build`, JUnit source tests and `scripts/verify_source_only.py --jar`. No `legacy-0.1.0.jar` present on the runner.

---

# Spatial Lyrics v0.1.7 — Test Lab acceptance (only new feature)

Install only `Spatial-Lyrics-v0.1.7-Fabric-26.3.jar` alongside the original `showthelyrics-2.0.2-26.3.jar`. Leave all existing original Show the Lyrics settings and v0.1.6 spyglass sliders unchanged. User has already confirmed world anchoring, presentation lock and 0% fallback; **do not ask to retest these unrelated unchanged behaviours**.

1. Load a world, open **Show the Lyrics → Advanced → Spatial Lyrics — Test Lab**. Confirm **Sample interval: Every 1s** and **Start test**.
2. Click **Start test**, close the menu, and observe `Test 01` through `Test 08` appearing as real **world-space** lyric lines, cycling roughly once per second without a playing song. Use spyglass for some of the cycle and normal viewing for some.
3. Reopen Advanced; click **Stop test**. The stream stops and actual original lyric/music display resumes. If Spotify happens to be playing, it must not pause or change track.
4. While stopped, click **Sample interval** to cycle through **2s**, then **4s**, and verify the next started stream slows correspondingly.
5. Exit/change world while Test Lab is running; it should not remain active in the next world. No persistent toggle or config changes.
6. A single real-runtime test is enough for v0.1.7. Note bugs with Test Lab controls, missing synthetic lyrics, unwanted preview leftovers, or crashes. If Minecraft fails to launch, send `logs/latest.log` and revert to v0.1.6.

This version does **not** fix the v0.1.6 vertical middle bias or elytra ballooning. The Test Lab is intended to accelerate their *separate later* fixes.

---

# Spatial Lyrics v0.1.6 — single feature Minecraft acceptance

**Current candidate: v0.1.6; gameplay not yet verified.** Install only `Spatial-Lyrics-v0.1.6-Fabric-26.3.jar` alongside the original separately installed `showthelyrics-2.0.2-26.3.jar`. Move v0.1.5/older add-on JARs into `mods\\unused`. Keep the user's existing original Show the Lyrics configuration and four saved spyglass distance sliders unchanged (original LINES, 15/50 distance/spread, speed lead 2, follow 1, spyglass sky 192/proxy 64/apparent 102/clearance 0.35).

1. **Start/gameplay:** world loads; normal unscoped LINES lyric positions and TYPEWRITER animation remain unchanged.
2. **New in-game control:** Show the Lyrics → Advanced contains **Spyglass position variety** (0–100%, default 70%) plus the previous 2 switches and 4 original sliders. Existing `apparentDistanceBlocks=102` remains saved.
3. **One-change comparison:** with variety **70%**, scope across several **new lyrics** at open sky or horizon. The entire line should appear at noticeably different positions around the crosshair, not always perfectly centred. It remains anchored in the world after creation while you turn.
4. **0% fallback:** change variety to **0%**, wait for the *next lyric*, and repeat. New spyglass lyrics should use the original centred direction; scale, parallax and animation otherwise remain unchanged.
5. **Transition regression:** raise/lower the spyglass *during the same lyric* and verify the v0.1.5 per-lyric presentation lock still behaves as before. New scoped lines adopt the varied position.
6. **Light compatibility:** quick check of upstream SCATTER (text layout stays selected) and one See Through Walls setting, only for regressions. Do not require full multi-mode support in this change.
7. **Elytra observation only:** giant scoped text on approach may still happen; **v0.1.6 deliberately does not fix or modify elytra behaviour**.

If any runtime error, provide `.minecraft\\logs\\latest.log` and restore v0.1.5 (or known user-confirmed v0.1.1). Do not alter multiple settings while diagnosing. After accepting show-the-lyrics-upgrade#5, begin a **separate** v0.1.7 candidate for elytra near-anchor/size safety (#3) only. Flight-path-aware prediction comes later.

---

# Previous v0.1.5 acceptance (historical) — correct LINES profile (9 November clarification)

**User config supplied 9 November 2026:** the two actual config files are now available to the analysis and key values are documented in [DEVELOPMENT-BASELINE.md](../docs/DEVELOPMENT-BASELINE.md). Primary profile: upstream `LINES`, distance 15, side spread 50, speed lead 2, anchor follow 1, keep-on-screen ON, see-through ON, font scale 1.25; add-on sky 192, proxy 64, apparent 102, offset 0.35, per-line lock ON. **Do not ask for screenshots merely to recover these values**. Current installed add-on version and real v0.1.5 gameplay results remain unconfirmed. Never collect tokens or secrets from configs.

1. **Usual LINES, normal view:** play several new lyrics while standing and moving. Record whether the *whole line's screen/world anchor* varies naturally from lyric to lyric. This is **not** a SCATTER-layout test.
2. **Usual LINES, spyglass view:** play successive new lyrics while scoped in an open area. Observe whether each whole line consistently appears under the crosshair, despite upstream LINES layout being unchanged. Preserve snapshots for anchor diversity before implementing issue show-the-lyrics-upgrade#5.
3. **Current transition lock:** raise and lower spyglass mid-lyric in each direction; observe whether the current text's form/animation stays stable until the next lyric.
4. **Elytra diagnosis:** same settings and similar scene, compare grounded scoped, gliding unscoped, gliding scoped and changing scope mid-flight. Note how far away words appear, whether they are world-stationary, and whether they balloon when approaching. Do not assume normal speed-lead is the complete cause.
5. **Light non-primary compatibility:** quick check original SCATTER and one other original visibility/motion setting only for regressions. Don't redesign around these configurations before the main LINES case works.

The **first future standalone fix** is varied world-anchor placement for whole LINES lyrics; **second** is safe scoped elytra size/proximity. Attractive flight-path-aware positioning belongs to later prediction work. No new JAR was built from this clarification. The older test plan below is retained only as historical/provenance material.

---

## Earlier v0.1.5 test runbook (historical; mode wording superseded)

These are the tests for the newly constructed *middle-ground* candidate. **No in-game result is yet confirmed.** Original Show the Lyrics 2.0.2+26.3 plus one v0.1.5 JAR must be installed; all earlier add-on JARs go into mods/unused.

1. **Launch and controls** — Minecraft 26.3/Fabric starts; Show the Lyrics Advanced tab contains 2 Spatial Lyrics toggles, 4 sliders and Reset.
2. **Original lyrics** — normal unscoped lyric animations, timing and SCATTER/LINES remain unchanged.
3. **Spyglass projection** — scope at distant terrain, move/strafe, confirm the good v0.1.1 perspective and parallax.
4. **Per-lyric lock** — scope midway through a normal lyric; it remains normal. Lower scope during a spyglass lyric; it remains spyglass-style. Next lyric adopts the new mode.
5. **SCATTER** — explicitly select SCATTER, check it is not silently forced into LINES. Report any centre-screen clustering separately; preserving mode does not guarantee good placement.
6. **Rendering experiments absent** — original See Through Walls works according to upstream behaviour, and cave rescue/depth override do not unexpectedly activate even with old saved flags.
7. **Elytra observations only** — note any movement/scale/anchor oddities while gliding and scoping; **there is no elytra fix in v0.1.5**.
8. **Change song/world** — verify no stale world anchors or duplicate lyrics after normal transition boundaries; check shader+Distant Horizons context.

If startup fails, restore v0.1.1, save `.minecraft/logs/latest.log`, and leave other mods untouched. **After these tests, implement one feature/fix at a time; UCL Timeline's Spatial Lyrics Checklist graph tracks completion.**

---

## Historical 0.1.1 test runbook

The **active source** is restored to v0.1.1 (see [development baseline](../docs/DEVELOPMENT-BASELINE.md)). The later v0.1.2–v0.1.4 test notes below are **historical/for future isolated changes**, not a checklist for the current build.

1. Test the existing user-confirmed v0.1.1 JAR alone, with the original Show the Lyrics and Fabric.
2. Under the original mod's Advanced settings: **Spyglass world lyrics ON**, **Single line while scoping OFF**, **Depth-tested lyrics OFF**, **Cave rescue OFF**. Do **not** click Reset, because v0.1.1's defaults re-enable the first two experiments.
3. Confirm normal lyrics still work, spyglass text remains correctly anchored/appears proportionate, and SCATTER behaves when entering/exiting scope. **Record failures; do not fix another feature during this test.**
4. Observe elytra separately once the non-elytra baseline passes. The current baseline has no custom elytra adaptation.
5. After a single focused change, compare with the untouched v0.1.1 baseline and obtain an explicit user gameplay test before merging another change.

**No v0.1.5/0.2.0 JAR is claimed; this is a source-only reset.**

---

# In-game validation plan (not completed)

Use the exact Minecraft Java 26.3 / Fabric Loader 0.19.5 / Show the Lyrics 2.0.2+26.3 installation.

1. Back up the mod profile and remove previous v0.1.0 add-on JAR. Install 0.1.1 only.
2. Start the game with Sodium, Iris, Complementary and Distant Horizons as before. If it fails, save the complete last Caused by and latest.log.
3. Open Show the Lyrics settings, Advanced, scroll to bottom. Confirm all four switches, sliders, and Reset button are visible, accurately named, clickable, save after leaving/reentering, and do not change original options.
4. Turn **Spyglass world lyrics OFF**, verify regular Show the Lyrics functions as before.
5. Turn it ON, view an animated song line through the spyglass, rotate, strafe, move forward, change tracks, leave/reenter a world. Measure stability of anchor and actual spatial scaling.
6. In SCATTER layout, toggle single-line ON/OFF while scoping and ensure original layout restored after scoping.
7. Test depth ON/OFF with a mob walking across the words, then compare blocks and terrain. Test both shader ON and OFF. Record when entities do not occlude text.
8. Cave feature OFF baseline, then ON near a wall, tunnel and open cave. Watch FPS and text visibility. Ensure turning OFF restores baseline.
9. Test unusual sequences: world unload, dimensional travel, sprint/elytra, music pause, GUI close, change of song during scope.
10. Remove add-on and confirm Show the Lyrics returns to baseline with unchanged upstream configuration.

## Additional v0.1.2 tests

- Raise and lower spyglass during the *same normal lyric*: it stays normal.
- Lower and raise during a telescope lyric: it stays telescope-style, including cached proxy on lowering.
- Next lyric uses whichever presentation is selected at its own beginning.
- Test multiple visible lines, prior-line scatter effects and dimension changes.

## Additional v0.1.3 tests

- Normal lyric at slow walk, sprint and elytra speed with follow ON/OFF; test slider 0%, 20%, 50%.
- Upstream Anchor Follow at 0%, 50%, 100%; this remains the master multiplier.
- Telescope line with stationary setting enabled/disabled and while player runs.
- Check new settings presence without Mod Menu and restored after restarting.
- Predictor is currently a source-only prototype and should have NO in-game effect.

## v0.1.4 targeted acceptance (9 November 2026 — pending user gameplay)

**Known-good rollback remains v0.1.1.** Leave only ONE add-on JAR directly under `mods`.

1. Startup: verify the Fabric client reaches the menu and that no Mixin failures occur. This is required because only classfiles/isolated tests were available in the development environment.
2. Settings migration: original `See Through Walls = ON`, add-on Depth-tested = OFF; text should still be visible through normal walls. Switch Depth-tested ON while original See Through Walls ON: original wins. When original See Through Walls OFF, enabling depth testing should permit blocks to occlude words.
3. Original layout: with `layoutMode=SCATTER`, entering the spyglass must no longer switch to LINES. The optional `Single line while scoping` toggle can still force LINES when deliberately enabled.
4. Running: test sprint and walking with the new independent 0–100% slider at 0%, 20%, 60% and 100%, including original Anchor Follow set to 0. High speed outside on-foot running must preserve the original behaviour. Check no persistent change to the upstream config.
5. Elytra: `Follow during elytra flight` ON and OFF in the air; turn while scoping and compare to stationary scope on the ground. Confirm no sudden sky-anchor jumps after a dimension change, using/ending scope, song change or landing.
6. Cave/forest: Cave-safe rescue OFF then ON, minimum distance = 6 then 10 blocks. Rescue text must no longer be huge from a stale anchorPlacedDistance; too-close candidates should be rejected, rather than rendering giant words directly against the player's face.
7. Prior-line animation: switching scoping state should not reset the current lyric's animation (v0.1.2 regression); record any issue with overlapping previous-line effects.

**Not included:** gaze prediction, per-world learning, and the predicted second-try replacement of lyrics seen for under ~0.15 seconds. Future second-try must retain the original timestamp, animation phase, and use a single live renderer/proxy, not duplicate text.

**Provenance:** the static tests and JAR integrity passed on 9 November 2026; no in-game video or confirmed v0.1.4 runtime test is available yet.
