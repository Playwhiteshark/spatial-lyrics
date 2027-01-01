## v0.1.24 (1 January 2027) — Minecraft 26.4.1

- Requires Minecraft 26.4.1, Fabric Loader 0.20.1 and Show the Lyrics 2.2.4+26.4.1. It no longer loads on 26.3.
- Updated the two renderer hooks whose signatures changed. New lines are now also detected when Show the Lyrics places lyrics on the sky.
- Settings moved from **Advanced**, which Show the Lyrics removed, to **Position**.
- Strong flight mode ignores the part of an anchor step that comes from "keep on screen" turning the lyrics with your view.
- Motion recording: camera position and field of view are recorded again. Both hooks had silently stopped matching on 26.3.
- New automated check that applies every hook to the real game and Show the Lyrics classes, without opening the game.
- **Not yet confirmed in-game.**

## v0.1.23 (15 Nov 2026) — one-switch automatic shader compatibility

- Removed user-managed second-pack workflow. Existing Advanced → Lighting now offers **single ON/OFF** action with first-time review/confirm, internally creates/reuses matching managed ZIP, uses Iris 26.3's selector/reload implementation to activate and verify the actual loaded pack, enables glyph tagging only after matching verification, and **automatically restores original** on OFF.
- Iris stores shader options in `<pack>.zip.txt` sidecars; on explicit switches mirror current pack preferences to the inactive one. A fingerprint check refuses overwriting original options independently changed while managed was active; backups are retained for edited inactive sidecars. The original shaderpack ZIP itself stays untouched. No ongoing background watcher.
- Iris pack selection is a version-pinned **internal** API (public Iris API does not provide named shaderpack selection) with immediate loaded-pack verification + rollback. Fail-closed on exceptions, fallback renderer, missing files or unsupported Iris.
- **Experimental** until actual Minecraft 26.3/Complementary Unbound visuals and undo are tested; issue #7 remains open. Other shaderpacks deferred #11.

## v0.1.22 (15 November 2026) — in-game, reversible Complementary Unbound setup (experimental)

- Converted the external Python-only v0.1.21 developer prototype to an **in-game guided compatibility manager** with existing Advanced controls, a review/confirm local-copy action, Iris shader selection, status, safe-enable gating and **Restore original now** button.
- New locally generated ZIP built from the user's original **only on explicit confirmation**, in a bounded Java worker; the original ZIP is never modified or deleted. Minimal config records generated filename and SHA-256 source. No bundling, download or redistribution of Complementary code.
- Safety: tagged glyph lightmap UV2=248/248 is emitted **only** while the switch is enabled and Iris is actively using the exact locally verified generated pack. Unknown packs, shader-off, missing archives and unsupported Iris APIs automatically use original fullbright UV2=240/240. Legacy toggle resets to OFF once on upgrade.
- No runtime proof of shadow removal yet; in-game Iris/Complementary shader compile and screenshot acceptance required. User-visible normal playback unaffected when disabled. Native all-shader backend tracked separately in #11.

## v0.1.21 (15 November 2026) — Complementary-specific lyric shadow bypass (EXPERIMENTAL)

- Corrected the earlier implementation mistake: remove v0.1.20 **Enhanced lyric glow** option, which never prevented shader-cast shadows on the letters. New explicit opt-in `lighting.complementaryUnlitEnabled`, default OFF.
- When enabled, tag only original Show the Lyrics text through a UV2 lightmap marker at its original glyph submission; an optional, separately generated local shaderpack copy detects that marker and skips Complementary `DoLighting` on glyphs only.
- Safe local generator `scripts/make_complementary_lyrics_unlit.py` modifies exactly three shader programs in a NEW ZIP copy, never alters the input pack or distributes licensed shader code. Restore original pack+toggle OFF to return to normal.
- CI/JUnit/synthetic-pack tests and actual in-game UV2 transport/Composite acceptance needed. Underwater distortion, depth/occlusion and placement must remain as v0.1.19. Issue #7 remains open pending screenshot validation.

## v0.1.20 (experimental, 15 November 2026)

- Added a default-off **Enhanced lyric glow** toggle in the original Advanced page. This reuses the pinned original world-space glow pass and adjusts only its input gain when enabled. Off = byte-identical original argument; no second renderer or text copy. Preserves 0.1.19 recorder.
- Important finding: original Show the Lyrics 2.0.2 already submits text at packed fullbright (15728880). This cannot solve shaderpack directional sunlight/shadows; no fake fullbright override implemented. A *true* unlit material fix remains issue #7, awaiting in-game and shader pipeline validation.
- Test using Complementary Unbound day/night/caves/shader-off/underwater/walls; inspect whether the original glow path is active under shaders.

## v0.1.12 — scoped elytra approach-size guard (candidate, 10 November 2026)

Only scoped **gliding** lines gain a factor `min(1, currentDistance / creationDistance)` in their existing apparent scale. The previous `referenceDistance/currentDistance` term made an approaching anchored word grow ever larger even though the sky/surface anchor itself was stationary. For a glide-marked line the guard stabilizes projected angular size as the player approaches and remains active for that line if the glide ends mid-lyric. Grounded scoped rendering and upstream normal lyrics use the original exact calculation.

Source change is limited to `TelescopeLogic`, the small pure-Java `ElytraScaleGuard`, focused JUnit math/latch tests and version/documentation. All `SpyglassPlacement`, `TelescopeLineGate`, Test Lab, menu, rendered text, original mod, user settings and v0.1.11's restored layout are unchanged. This does **not** implement flight-path positioning, upstream elytra follow or a different shader pipeline.

The mechanism is proven algebraically by our own renderer code; **full gameplay improvement awaits the user's scoped-elytra approach test**. No new JAR binary or hash should be claimed until the clean GitHub Actions build passes.

---

## v0.1.11 — rollback of v0.1.10 experiment (10 November 2026)

**At user request, revert the circular 64-position generator and read-only generator preview.** The user decided to leave the remaining centre/frame-space concern for later predictive positioning rather than keep iterating fixed offsets. Restore all affected runtime Java files and JUnit generator tests **exactly to the v0.1.9 commit** `9daf4c0c2eb27febe82da9b3d4b8c1df3346ab25`; remove the v0.1.10-only `DistributionPreviewScreen` and its menu button. The **normal Show the Lyrics placement was never changed** by v0.1.10, and the world-space Test Lab stays in place.

The original v0.1.10 implementation remains fully recoverable as PR show-the-lyrics-upgrade#18 and source commit `ed7d348b395e35b0d940e3aa77ce6e1cc8cec11e`. This rollback is a **forward commit** that preserves history, not a reset. v0.1.11's version number prevents accidental reuse of the earlier v0.1.9 artifact.

No new gameplay features, elytra corrections, new GUI diagnostics or predictive placement are included. Clean full-source Gradle/Java25 CI is required; no user testing of unrelated already-working features. If visual distribution remains centre-biased, that is understood and deliberately **deferred to the predictive placement issue** rather than marked fixed.

---

# Version history and provenance

**Reconstructed history:** The project existed as local experimental add-on JARs and repair kits *before this repository was made accessible*. These are the original version labels, actual SHA-256 hashes and observed states. Git commits generated by migration are **not retroactively original development commits**. No historical release tag is claimed.

## v0.1.10 — circular placement and read-only distribution preview (candidate)

**User observation:** v0.1.9 remained centred within a visually wider-than-tall rectangular region, despite the pitch-only rebalance. This was not chance: the generator still emitted the same eight fixed yaw/pitch pairs indefinitely. At the saved 70% variety the points spanned only about **2.66° × 2.77°** of CAMERA ANGLES. The text itself has a width, and actual Minecraft spyglass projection/FOV may alter perceived shape; generator coordinates are not literal pixels.

**Two related user-requested changes:**
1. Replace the eight hardcoded camera-local offsets in `SpyglassPlacement` with a deterministic 64-point disk: an eight-sector angular sequence across each existing synthetic Test Lab cycle, rotated for subsequent cycles, with stratified radii. At 70%, simulated raw point bounds are approximately **4.78° × 4.57°**. World anchors remain stationary after creation and the exact 0% centred fallback is preserved.
2. Add a **Distribution preview** button to the existing Test Lab section of the original Advanced page. The new nonpersistent `DistributionPreviewScreen` plots **all 64 actual generator outputs at once**, highlights the next eight actual scoped positions with switchable sample labels, and explains that its circular reference boundary is the 100% camera-angle envelope **not the real spyglass viewport**. Returning to Advanced and running the existing in-world 1s Test Lab gives an independent rendering comparison.

The original Show the Lyrics renderer, `TelescopeLogic`, `TelescopeLineGate`, player configs, current scaling/sky/proxy settings, real music, original LINES layout, shaders and per-line lock are unchanged. No elytra-scale or prediction feature. The new Screen compiles against Minecraft 26.3's `GuiGraphicsExtractor` API and uses no additional Fabric library dependency or background process.

**Acceptance:** clean source-only Java25/Gradle build, focussed 64-point/0% JUnit tests, then one live Minecraft preview-and-Test-Lab visual comparison. If the angular map looks round but real lyrics don't, investigate render projection/zoom/glyph width instead of blindly changing another table. Do not mark this version as user-tested until that comparison.

## v0.1.9 — vertical positioning rebalance (user found still clustered)

The user confirmed **v0.1.8's full-source Minecraft build works**, including the in-world Test Lab, normal and spyglass presentation, and stopping the stream. The old compiled JAR dependency is therefore retired not only in source but also in gameplay acceptance.

**v0.1.9 changes only the eight vertical pitch coordinates in `SpyglassPlacement.DIRECTIONS`**. At 70% variety, absolute vertical offset increases from a range of approximately 0.14°–0.735° to approximately **0.77°–1.435°**, with **four above and four below centre**, alternating per new scoped lyric. All eight existing horizontal positions remain unchanged; 0% still chooses exactly zero angle. This is a bounded distribution refinement, not gaze/travel prediction, new anchoring logic or an elytra change.

JUnit checks constrain the eight-line cycle to balanced upper/lower positions, no near-centre pitch, 0% fallback, and identical prior horizontal yaw settings. The source-built candidate needs one focused Minecraft Test Lab acceptance for visible placement and clipping. **Do not mark v0.1.9 gameplay-tested yet.** The GitHub Actions artifact is a test build until accepted.

## Full-source migration candidate — NOT a historical release

On **9 November 2026**, PR show-the-lyrics-upgrade#16 replaced the missing original renderer and binary-patched Mixin with independent Java sources, and migrated all current v0.1.7 code to Fabric Loom 1.19.4 / Gradle 9.9.0 / Java25. The new candidate version is **`0.1.8-source-candidate`** solely to distinguish its build from user-tested v0.1.7. No lyric-placement or Test Lab feature change is intended.

The source build no longer requires `buildtools/legacy-0.1.0.jar`, repair-kit source stubs, a local Minecraft checkout or any other private compiled add-on. The public original Show the Lyrics 2.0.2 Fabric dependency is resolved externally through CurseMaven `1707626:9466706` and is not bundled. CI enforces source-only inputs and absence of upstream/stub classes in the final artifact.

The user subsequently **confirmed v0.1.8 works in Minecraft**, including the Test Lab, spyglass presentation and stopping the stream. It is the accepted full-source baseline. Later v0.1.9 changes vertical position distribution only. Do not fabricate a historical JAR hash or call the old bytecode builder active.

| Version | Date (2026) | Actual release JAR SHA-256 | Size | User gameplay |
|---|---|---|---:|---|
| 0.1.0 | 7 Nov | `bd5e33088552e1c88ee493b1b46f802403305056daa044a19a2f96f2067c2444` | 11,108 bytes | **Startup crash confirmed**: missing `@Mixin` as seen by Mixin |
| 0.1.1 | 7 Nov | `3f54f2d590cecdb923efdef12e7bebd53d43fbd8e935f4c005b30930c110b383` | 20,637 bytes | **Confirmed working well by user** |
| 0.1.2 | 7 Nov | `7de522f6d34e353dad29ad60eb4ff9f19d6279659f53df5f528b91b51bdb71b4` | 23,475 bytes | **Not tested by user** as of next request |
| 0.1.3 | 7 Nov | `84e7fb2e5a33e6d88fd5fb353cfd0e6e98bd6f1b8f4a60289983688a31d37362` | 26,040 bytes | **User tested on 9 Nov; regressions reported** |
| 0.1.4 | 9 Nov | `5dc8fdcef74b1c0311c8bb3e36a29328fed2e455259c7966381c805e759646cd` | 32,302 bytes | **User tested; broad failure reported. Rejected as development baseline.** |
| 0.1.5 | 9 Nov | `718ba30fc5ab68209d6d82228edc7ac28aa63634e78c80b8002362939cd5b958` | 22,988 bytes | **Focused spyglass candidate; isolated tests only, awaiting Minecraft test** |
| 0.1.6 | 9 Nov | `59c875fbbdb8fbd48d4d78a4dcbedbb15294e9aac85f467b7f43cc9f5f241781` | 25,385 bytes | **User-tested: 70% improved, 0% restored centre; remaining vertical-centre bias** |
| 0.1.7 | 9 Nov | `3ce2d21a850fa8522423b655f735998146644a29f376253a06acebd358e218b2` | 30,053 bytes | **User-tested: Test Lab working in Minecraft** |
| 0.1.8 | 9 Nov | `a8736c8e1b69389160d4e8eb7f3ed20f1827ce6589dc296945eeba2b82bf421b` | 30,878 bytes | **User-tested: full-source migration parity accepted** |

The v0.1.0–v0.1.3 hashes came from retained original JARs on 7 November; v0.1.4–v0.1.5 hashes were calculated from their respective 9 November test builds. Historical JARs have the naming pattern `showlyrics-telescope-<version>-26.3.jar`.

### v0.1.7 — synthetic in-world Test Lab (9 November 2026)

- **Single addition**: original Advanced page has a `Spatial Lyrics — Test Lab` subsection with **Sample interval** (1s / 2s / 4s, default 1s) and **Start test / Stop test**. Test runs only in a loaded world. No settings file or user-owned music data written.
- Reuses original Show the Lyrics `PreviewState.setDemo(true)` and the existing `Lyrics3DRenderer` path. A new narrowly scoped Mixin intercepts original `PreviewState.track()`, `lyrics()` while session active, supplying a deterministic eight-line synthetic timeline (e.g. `Test 01` to `Test 08`), with a small world-change cleanup check on `standsIn(...)`. No new text rendering path, no Spotify control, no server packets, no real track modification.
- Restores the previous original preview/demo flag on Stop; self-disables when player changes/leaves world. Interval selection stays session-only. The original Show the Lyrics config and all v0.1.6 user settings stay untouched.
- The final JAR adds only `TestLab.class` and `TestLabPreviewMixin.class`, and updates menu, translations and metadata/mixin config. Original independent `TelescopeLogic`, `TelescopeLineGate`, `SpyglassPlacement`, `LinePresentationState`, and five-hook `LyricsRendererMixin` are **byte-for-byte identical** to v0.1.6.
- Isolated unit tests for 8 unique lines and clock looping (1s/2s/4s), current-world checks, start/stop, restoration of previous demo flag, no-world refusal and menu controls pass. Original upstream class names/method signatures were checked from the user's separately provided original 2.0.2+26.3 JAR. JAR archive integrity / no upstream or stub classes verified. **No live Minecraft runtime test performed.**
- Built test artifact `Spatial-Lyrics-v0.1.7-Fabric-26.3.jar`, **30,053 bytes**, SHA-256 `3ce2d21a850fa8522423b655f735998146644a29f376253a06acebd358e218b2`. Compiled files are not committed to Git.
- **Not implemented:** vertical distribution rebalance (show-the-lyrics-upgrade#5), scoped elytra text growth (#3), future predictor (#1), a separate debug overlay, step-through test UI, or changes to existing rendering settings.

### v0.1.6 — varied spyglass world-anchor positions (9 November 2026)

- First **independent gameplay feature** after v0.1.5: for each newly scoped lyric, select one of eight bounded camera-local angular directions using `SpyglassPlacement.choose`. This offsets the entire upstream LINES lyric (not the upstream SCATTER layout). Offsets are up to **1.9° horizontal** and **1.05° vertical** at 100% and are not continuously re-selected while a lyric is in view.
- Adds **Spyglass position variety** slider (0–100% in steps of 10; **70% default**, and **0% restores legacy centred direction**). Existing `config/showlyrics-telescope.properties` keys remain intact, including the user's saved 102-block apparent-distance slider.
- Preserves **byte-for-byte** the independent original `TelescopeLogic`, original five-hook `LyricsRendererMixin` and v0.1.5 `LinePresentationState`; the upstream Show the Lyrics mod still owns lyric timing, formatting, animations and GPU rendering. No extra Mixin, second renderer, terrain scan, flight-detection hook, or future predictor added.
- **Isolated tests passed**: `MenuTest` (2 switches, 5 sliders, reset), `SpyglassPlacementTest` (0% fallback, bounded deterministic varied choice), `LinePresentationStateTest` (unchanged lock), `SettingsUpgradeTest` (old config preserved), and `SpyglassOnlyGateTest` (disabled experiments). Current five-hook repair script was rebuilt and compared against packaged add-on; a stale v0.1.2 three-hook script was explicitly detected as unsafe. `tests/verify_jar.py` now rejects stale/unpatched Mixin JARs.
- Final source-build artifact **25,385 bytes**, SHA-256 `59c875fbbdb8fbd48d4d78a4dcbedbb15294e9aac85f467b7f43cc9f5f241781`. Compiled JAR not committed to Git. **No Minecraft gameplay testing has been confirmed.**
- **User gameplay report (9 November evening):** World anchoring was already good and is still good. 70% variety gives visibly better whole-line positions; 0% correctly restores centred appearance; the earlier per-lyric transition lock still works. The user observes a vertical centre bias, which is consistent with the deterministic eight-point pattern (three of eight pitch offsets at 70% are within ±0.3°). This is a **partial success requiring placement distribution refinement**, not an untested build or a full closure. Avoid repeatedly asking to test unrelated accepted behaviour.
- **Next separate testing utility:** original upstream `PreviewState.setDemo(true)` can inject synthetic lyrics into the real 3D renderer without music (four lines at 4s spacing). Plan a client-only Test Lab with optional 1s/2s/4s intervals and explicit Start/Stop; see issue show-the-lyrics-upgrade#13. No Test Lab code is in v0.1.6.
- **NOT included**: the scoped elytra text-growth issue (#3), normal flight HUD-like appearance, gaze/travel prediction, offscreen retry, cave rescue, on-foot follow or depth-test changes. Keep those separate and do not label them resolved by this JAR.

### v0.1.5 — Spatial Lyrics focused baseline (9 November 2026)

- A new purpose-built **spyglass-only** development candidate from v0.1.2, retaining v0.1.1's world-anchor/proxy geometry and v0.1.2's per-lyric presentation lock.
- The original Minecraft **SCATTER/LINES layout is always respected** (forced single-line hook hard-disabled). Original Show the Lyrics **See Through Walls** and text rendering are untouched (depth override hard-disabled). Cave rescue is also hard-disabled, including when old add-on config contains legacy enabled flags.
- Exactly two new in-menu controls: Spyglass World Lyrics and Finish Current Lyric Before Switching Mode, plus four sky/proxy/apparent/clearance sliders and Reset. Underlying old Fabric mod ID/config path retained for compatibility; display name is **Spatial Lyrics**.
- No running-follow, elytra adaptation, second-try relocation, gaze prediction or per-world learning.
- `TelescopeLogic` original compiled author-created renderer remains unchanged; five Mixin Methodref calls redirected into a tiny focused gate. Initial Java/menu + annotation + packaging tests passed in an isolated environment. **Not launched/tested in Minecraft by the user.**
- New version built in the original conversation as `showlyrics-telescope-0.1.5-26.3.jar`, SHA-256 `718ba30fc5ab68209d6d82228edc7ac28aa63634e78c80b8002362939cd5b958`. Distribution files are not stored in the Git repo.
- The failure mode from v0.1.1 (instant transition) is expected to be addressed by the carried-over v0.1.2 lock, but must be validated in-game. SCATTER geometry and elytra remain explicit tests, not assumed corrected.

## Detailed progression

### v0.1.0 — initial experimental add-on

- World-anchored sky/surface spyglass lyrics, distance/proxy projection, depth-test integration, single-line scope layout and optional cave rescue. Initially configured via `config/showlyrics-telescope.properties`.
- Compiled, **not tested in gameplay**; crashed during Fabric startup: `InvalidMixinException: ... LyricsRendererMixin is missing an @Mixin annotation`. The class file annotation was compiled with incorrect retention/visibility. Not a proven Sodium bug.
- Its independent add-on binary was retained as `buildtools/legacy-0.1.0.jar` inside the following source repair kits. **This is not FireStund's original Show the Lyrics JAR.**

### v0.1.1 — annotation correction and integrated menu

- Repaired Mixin annotation retention and introduced Show the Lyrics **Advanced** controls: spyglass on/off, one-line scope, depth-tested lyrics, cave rescue, sky distance, proxy distance, apparent distance, surface clearance and reset.
- Source-repair kit created; the early inherited renderer was still bytecode.
- **User confirmed gameplay works very well** (the strongest known release status).

### v0.1.2 — lock lyric presentation per-line

- New `Finish the current lyric before switching mode` default-on setting.
- Scope state is selected on `placeAnchor()` and held through that lyric. Entering the spyglass does not suddenly change an existing normal lyric, and leaving the spyglass should preserve a telescope lyric's last proxy transform until the next anchor.
- Added `LinePresentationState`, `TelescopeLineGate` and hook redirection tooling.
- Isolated tests/bytecode packaging passed; **never user-confirmed in-game** in available history.

### v0.1.3 — gently follow while running

- Default-on low-speed follow ramp, 0–50% slider (20% default), plus default-on `Keep telescope lyrics stationary`.
- Uses upstream `followStrength()` injection; does not introduce a renderer or terrain scanning.
- Gaze-estimation prototype tested separately and **not shipped as gameplay code**; comprehensive future-context-learning design created.
- Java compile/static tests passed. **On 9 Nov the user ran v0.1.3 and reported weak running follow, conflicts with See Through Walls, forced single-line, poor elytra-scope coordination, and oversized cave-rescued text.**

### v0.1.4 — targeted compatibility repairs (9 Nov, unverified in-game)

- Running-follow slider extends to 0–100%, initially 20%; low-speed follow no longer gets suppressed by the upstream Anchor Follow master gate. Restores upstream config value after rendering, leaving high-speed original behaviour intact.
- An optional **elytra-aware anchor-follow mode** moves the telescope's *own* distant anchor and its reference/creation camera together during actual fall-flying, instead of assuming adjusting the upstream renderer alone would change telescope geometry.
- Optional single-line override now defaults OFF. Existing settings migrate once to preserve the upstream SCATTER layout.
- Depth-tested option now defaults OFF; upstream See Through Walls takes precedence if explicitly enabled, including when the old depth property was true. Existing configs migrate once.
- Separate experimental cave rescue rejects too-near candidates (6-block default, slider 2–12 blocks) and restores the correct render distance after the original renderer overwrites it, repairing the observed scale mismatch.
- **Not implemented:** gaze prediction, per-world context learning, and the off-screen second-try mechanic. The user requested a lower exposure threshold and same-song-timestamp relocation, captured in the prediction design.
- Six independent test suites passed: settings/menu, presentation lock, running-follow math, depth/cave/elytra policies, old config migration, and a source-only gaze-estimator prototype. Minecraft startup and shader compatibility remain **unverified**.

### Development direction following v0.1.4 user test (9 November)

The user described v0.1.4 as broadly unsuccessful, without an individually isolated failure report. **Do not promote v0.1.4 or treat its experiments as accepted**. The user's preferred earlier reference is **v0.1.3's spyglass world-placement behaviour**, not all its experimental features; the remaining focused scope issues are the forced central LINES presentation (wanted: original SCATTER layout) and elytra interaction. **v0.1.1** remains the last release explicitly praised as working well overall.

Future work is **one narrowly scoped feature or defect at a time, with Minecraft testing after each change**. No code revert, compiled artifact or repair was produced by this decision. Working name **Spatial Lyrics**, user-facing feature **Spyglass Mode**; no runtime identifiers have been renamed.

## Development source reset (9 November 2026 — no new JAR version)

After the multi-feature v0.1.4 user test failed, v0.1.1 was selected as the **source reference** because the compiled `TelescopeLogic` geometry and its two result classes are byte-identical across v0.1.1–v0.1.4, whereas the later builds introduced additional experimental hooks.

The v0.1.1 author-written Java menu/settings/translation source, original 3-mixin config and Python build script were restored exactly (verified by their Git blob SHA values), and the v0.1.2–v0.1.4 helper classes removed from active source. Old commits and version records preserve every removed experiment. The rebuilt historic 0.1.1 artifact passed its isolated menu test and had the same **12 ZIP members with identical entry bytes** as the original release. This reset **is not v0.1.5**, does not claim a new Minecraft runtime test, and does not fix scope SCATTER or elytra by itself.

See [DEVELOPMENT-BASELINE.md](DEVELOPMENT-BASELINE.md). The development branch now builds the newly assembled v0.1.5 spyglass-only test candidate; the known-good renderer geometry still originates from v0.1.1, while later experiments remain in Git history.

## Documentation-only version history

The user prefers preserving *what each version did*, *what broke*, *what changed*, and *whether gameplay was actually tested*, not keeping every old compiled JAR in Git. The hashes below are optional provenance and identity evidence, **not an instruction to publish compiled binaries**. The last known-working user build is 0.1.1; newer builds require a Minecraft test.

## Artifact integrity and recovery

The migration source bundle supplied in the original ChatGPT exchange is `showlyrics-telescope-source-repair-kit-0.1.3.zip`. It includes the authored Java source, `build.py`, patch scripts, original 0.1.0 **add-on** binary, a v0.1.3 JAR, tests and the predictive design; it does *not* contain the upstream original Show the Lyrics JAR. The v0.1.1 and v0.1.2 repair kits and their JARs were also retained as local conversation artifacts.

The original repair-kit archive is optional local recovery material, **not part of the required repository migration**. No historical compiled JAR or ZIP upload is planned. These hashes document the original build identities; they are **not claims of GitHub release assets**. Future distributable builds should come from fully authored source.

No historical tag, release or source snapshot should be invented to represent tests or source completeness that never happened. The long-term goal is independently authored full Java source and a proper Fabric Loom rebuild.
