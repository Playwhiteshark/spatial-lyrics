# Agent instructions — Show the Lyrics Upgrade

**Project owner:** this standalone repository is the only canonical home for the independently authored Show the Lyrics Telescope & World Depth Fabric add-on. `main` is the only long-lived branch. Do not move its code, releases or design back into `desktop-tools` or private notes. private notes keeps only a thin installation/recovery pointer and Projects Index identity.

Before changing code, read `README.md`, `docs/BUILD-AND-SOURCE.md`, `docs/VERSION-HISTORY.md`, `docs/ARCHITECTURE.md`, `docs/PREDICTIVE-PLACEMENT-DESIGN.md`, relevant source/tests and open issues. Check upstream mod's actual compiled APIs *locally*; never guess mapped/mangled Minecraft class signatures or Mixin targets.

## Non-negotiable compatibility and UX

- User's original setup: Minecraft 26.3, Fabric 0.19.5, Show the Lyrics 2.0.2, Sodium, Iris/Complementary Unbound, Distant Horizons. Original upstream mod JAR is required **separately**; do not modify, embed or redistribute it.
- All user-toggleable behaviours and sliders must be accessible in Show the Lyrics' original **Advanced** menu. No Mod Menu dependency or hidden properties-only option.
- Keep existing lyric timing, Spotify integration, animation and renderer owned by upstream. Prediction must target next lyric's original timestamp and **never** delay, freeze, repeat or reveal lyrics early.
- Separate switches: per-line presentation lock, low-speed follow, telescope stationarity, gaze prediction, unseen-line relocation, cave rescue, per-world learning and experimental visibility scoring. Preserve off-by-default experimental modes until tests.
- Telescope text remains world-space anchored once genuinely observed, to preserve parallax. Do not recreate renderer or run expensive terrain mapping/SLAM.
- Limit motion sampling and collision checks; no resident service, telemetry, background watcher or network requirement.
- The original mod is All Rights Reserved. Respect author rights and host licensing; never commit its JAR, copied assets, decompiled implementation or private music/session data.

## Release and source rules

- **v0.1.1** is the most recent build actually verified in the user's Minecraft installation. **v0.1.2** and **v0.1.3** are isolated-test candidates. **v0.1.0** is a known startup crash. Do not promote a release without user confirmation and inspection of `latest.log` and gameplay.
- Retain the exact historical build hashes and incremental repair kit lineage in `docs/VERSION-HISTORY.md`. Historical logs do not become fabricated release tags or commits.
- Current source is incomplete: `build.py` depends on the independent 0.1.0 **addon** bytecode. Complete migration to a standard Fabric Loom + Java 25 build from independently written sources is a tracked priority before public release.
- Test Mixin annotation retention/method signatures, menu injection, config persistence, camera-state transitions, walking/sprint/mounted/flying follow and shader interop. Never assert runtime validation from compilation alone.
- Store generated build objects in ignored `build/`. **Do not archive old compiled version JARs or ZIP repair kits in the repository**; preserve their features, bugs, fixes, version numbers and validation history in documentation. The user explicitly chose documentation-only history. Retain the legacy add-on binary only as a locally ignored temporary development dependency until a fully source-built Loom project replaces it. Do not commit the original upstream JAR.
- Keep source code, test code, stable docs and unfinished-issue tracking in this repo; update docs when behaviour changes. Prefer additive compatibility and a straightforward rollback.
- Never commit secrets, Spotify access tokens, personal camera traces, server addresses, world seeds, lyrics or user identifiers.
