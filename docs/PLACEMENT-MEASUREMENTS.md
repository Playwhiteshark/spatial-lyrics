# Spatial Lyrics dataset — lyric outcomes and terrain (schema 3)

**Why:** future prediction should optimize **where a lyric appears**, not just forecast camera movement. This is an **observational dataset**, with no gameplay changes, no new renderer and no automatic relocation. The accepted Classic v0.1.18 placement remains unchanged.

## What is actually measured

- Each original `placeAnchor()` invocation starts a session-local `line_id`. The current original lyric timeline remains authoritative; the recorder does **not** store copyrighted text, song metadata, lyric lines or audio.
- Each `pushAnchor()` callback permits up to 20 Hz observation of the **actual temporary rendering proxy (accounting for the original glyph origin's +0.5 Y transform)** (especially important in scoped mode) and the **actual physical chosen world anchor**. The latter may be hundreds of blocks away while the proxy is rendered within ~64 blocks.
- Project anchors through the original camera **position and quaternion** using actual sampled effective vertical FOV when available. The result is an *approximate anchor-center screen coordinate* `screen_x,screen_y` in the [-1,1] viewport.
- This tracks **anchor-center in camera frustum**, **not text box fully visible**, not the spyglass circular mask, not what the shader finally wrote, and certainly not human eye gaze/reading. Record `fov_valid`; if effective FOV is unavailable or older than 500ms, no positive on-screen claim is made.
- `lyrics.csv` contains begin/end observations, last render callback, reason, estimated cumulative anchor-center in-frustum milliseconds, accumulated frustum + known-clear **block-collision ray** milliseconds, first estimated encounter and count of frames with a valid measured FOV. When FOV is unavailable, cumulative visibility fields are **NaN**, not misleading zero. The source does not know the exact *song line end* if a last render callback disappears; `render_callback_stopped` means the callback ceased for >650ms and its end time is the last callback. Scope/GUIs or renderer state might explain that disappearance.

### The critical counterfactual: alternative placements

At the first callback for a new line, freeze four **unrendered** candidate world anchors, +/-18° yaw and +/-12° pitch relative to the **selected physical anchor direction**, at that anchor's distance from the camera. They remain fixed during the line, regardless of the camera motion. They are *not* new lyrics and do not change the render.

`visibility.csv` samples the original rendering proxy (`actual_rendered`), original world anchor (`actual_physical`, never treat as the rendered pixel location) and four `shadow_N` hypothetical points, after the player has actually moved. This lets offline code ask how much camera/frustum exposure **might** have occurred at different initial locations.

This is observational hindsight, **not randomized causal evidence** and not a guarantee that a hypothetical point would have been legible if text were really rendered there. Unrendered candidates do not replicate font width, glyph scale, shadows, scope overlay or user reaction to the text. We should eventually compare actively presented candidates in controlled test sessions, without disrupting ordinary gameplay.

`analysis/placement_report.py` provides two functions: `score_placements(session)` and `compare_to_alternatives(session)`, producing approximate center-frustum time, time with a recent clear collider ray and closest camera distance. The labels are explicitly **estimates** and **retrospective**. No future scores may enter a model's real-time input features. The comparator declines to rank lines without a valid FOV measurement and at least one informative collision-ray test.

## Terrain: exact current approach

**Already in the motion recorder (schema 2):** every ~500ms, cast 5 `ClipContext.Block.COLLIDER` rays 32 blocks from the player's eye: forward, yaw ±30°, pitch ±25°. Store hit block ID and distance, plus underfoot block, biome, sky exposure, ambient light and weather. This is **not SLAM, a terrain map, a chunk mesh or a Distant Horizons query**.

**Now added for lyric quality (schema 3):** every ~250ms while an active line is being sampled, cast **at most five** additional collision rays: one from actual camera to the currently *rendered* text proxy, and one to each of the four frozen alternatives. For destinations beyond **128 blocks**, a bounded 128-block prefix is checked: near obstructions are reported as `blocked_in_near_prefix`, otherwise `unknown_far_clear_prefix` (never a claim of full sightline clearance). Unloaded chunks are explicitly **unknown**. Raycast results include `clear`, `blocked_collision`, `unknown_far`, `unknown_unloaded`, `unknown_world` and `not_sampled`, with first hit block ID and distance. `unknown_far_clear_prefix` and `blocked_in_near_prefix` are distinct from fully tested `clear`/`blocked_collision`. Frustum projection continues at ≤20 Hz between ray tests.

- **Collision ray != graphical occlusion**. Leaf collision shape, glass, water, translucency, occluding entities, shaders, text see-through settings and glyph glow may cause observed pixels to differ. `see_through_walls` is recorded if the original config exposes it, but `blocked_collision` is never taken to mean "not actually visible".
- Near-surface lyric candidates may terminate slightly before a wall. Endpoint tolerance and unloaded/far flags are approximations requiring in-world testing.
- Nothing is built from the world save, and no chunks are explicitly fetched or force-loaded. A small raycast budget avoids sweeping dense forests or caves. Future richer visibility checks should test vanilla **visual** shapes, leaf-specific penalties and several glyph-box corner rays, but not assume those are accurate shader pixels either.
- Far 384-block sky anchors are intentionally marked unknown for the bounded raycast, not mislabeled "unobstructed".

## Data layout

`metadata.json`: schema=3 and capture provenance. Existing `samples.csv`, `mouse.csv`, `context.csv`, `events.csv` remain, plus:

- `placements.csv`: line ID; chosen physical world anchor and four frozen unrendered candidate anchors, relative to session origin; candidate yaw/pitch offsets, original layout/scale/speed-lead/follow/see-through settings when introspectable, scope transform status, and selected spyglass distance controls.
- `visibility.csv`: session timestamp and per-line elapsed time; candidate; session-relative world position; projected center X/Y; camera-local yaw/pitch/distance/depth; `fov_valid`; center in frustum; real-vs-hypothetical flag; original See Through Walls flag when accessible; bounded collision-ray status and blocker type.
- `lyrics.csv`: begin/end and frame statistics for each line; *not* actual lyric text, and *not* guaranteed human-visibility duration.

**Seven CSV streams** total (samples, mouse, context, events, placements, visibility, lyrics) plus metadata. The writer's bounded queue and asynchronous durability flushing apply to all, and the Python loader supports both schema 2 and schema 3.

## Acceptance before real data collection

1. Java25 clean compile, all JUnit tests, source-only JAR verification and Python loader syntax.
2. In-game normal, spyglass, zoom at lyric onset, unscoped elytra, scoped elytra, and ordinary running must **look identical** to accepted v0.1.18.
3. Verify `placeAnchor` and `pushAnchor` lifecycle; no phantom line IDs, no missed final line, IDs reset each session, and elapsed values monotonic.
4. Verify effective FOV (normal and spyglass) and screen coordinate orientation with fixed Test Lab lyrics; missing FOV is honestly unknown.
5. Compare actual real/proxy anchors and shadow points; verify target chunks not forcibly loaded, block rays differ when a wall or leaves enter sightline; measure 4Hz ray and 20Hz projection budgets, dropped rows, FPS impact and disk bytes in a dense forest.
6. Confirm no lyric text, audio, world/server identity or private payloads were saved. Only after in-game verification should this draft recorder be treated as an acceptable dataset tool.
