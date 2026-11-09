# Show the Lyrics Upgrade — Telescope & World Depth

An **experimental, client-only Fabric add-on** for Minecraft Java Edition **26.3**, designed to extend **Show the Lyrics 2.0.2+26.3** without replacing its Spotify integration, song timing, GUI, animations or GPU text renderer.

> **Compatibility status (7 November 2026):** **v0.1.1 is confirmed working by the user** in their Minecraft installation with Sodium, Iris, Complementary Unbound and Distant Horizons. **v0.1.2 and v0.1.3 are builds that passed isolated/static tests but have not been verified in the game.** v0.1.0 fails at launch due to incorrect Mixin annotation retention. Do not present any untested build as stable.

This repository is the **canonical owner** of the add-on's authored code, architecture, tests, release history and outstanding issues. The earlier private notes record is an installation/recovery pointer, not a second copy of product architecture.

## Features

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

All new user-adjustable options are in **Show the Lyrics' own Advanced page** and saved separately to `config/showlyrics-telescope.properties`. **Prediction, activity learning, forest visibility scoring, and fleetingly-seen-line relocation are designed but not implemented in the 0.1.3 JAR.**

## Install and rollback

1. Install the **original upstream Show the Lyrics 2.0.2+26.3 separately** using its official distribution. Do not replace or patch it.
2. Install only one `showlyrics-telescope-<version>-26.3.jar` at the top level of `%APPDATA%\.minecraft\mods`. Keep older versions under `mods\unused`.
3. Open Show the Lyrics settings → **Advanced** for the Telescope & World Depth options.
4. If the experimental add-on crashes or misbehaves, remove *only* its JAR. The original mod and other graphics mods should remain untouched. **v0.1.1 is the latest user-confirmed good fallback.**

## Version and provenance

See [VERSION-HISTORY.md](docs/VERSION-HISTORY.md) for **exact build SHA-256s**, known defects, feature differences, test status, and links to their origin. Version history before this repository was created was reconstructed from actual retained build artifacts and source repair kits; **it is not original Git commit history**. Do not fabricate historical tags or test results.

`0.1.0` through `0.1.3` were built as **incremental bytecode-repair packages**. The partial author-written Java source is preserved, but a normal reproducible Fabric Loom build does not yet exist. See [BUILD-AND-SOURCE.md](docs/BUILD-AND-SOURCE.md) before modifying the renderer. The up-to-date canonical source should eventually become fully independent Java compiled with Fabric Loom and Java 25.

## Source and testing

**Repository policy:** preserve previous versions as a **documented changelog of features, bugs, fixes and test status**; do not check in historical compiled JARs or ZIP repair kits merely for archival purposes. See [Version history](docs/VERSION-HISTORY.md) and [history/versions.json](history/versions.json). The exact binaries are not necessary for ordinary users to install the current add-on.

**Current build limitation:** the legacy repair builder still needs the independent compiled **0.1.0 add-on** renderer, because its source has not been fully reconstructed yet. That is a temporary *development* dependency, not a reason to archive all compiled versions in Git. The priority is to replace it with full, first-party Java source and a proper Loom build ([issue #1](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/1)). See [legacy developer recovery](docs/LEGACY-ARTIFACT-IMPORT.md) only if working on that migration.

The isolated Java tests cover the menu, per-line lock, on-foot follow and a **not-deployed** gaze estimator. They do **not** launch Minecraft.

## Planned work

The [predictive placement design](docs/PREDICTIVE-PLACEMENT-DESIGN.md) covers lightweight angular-velocity forecasting, short-horizon walking trajectory, different spyglass parameters, bounded off-screen rescue and optional per-world activity-aware adaptation (creative building, survival exploration, farming, etc.). It specifically avoids SLAM, dense terrain scans and additional render passes. The mod must never delay or resync lyrics to improve placement.

Outstanding work is tracked in this repository's Issues. The original **Show the Lyrics** is All Rights Reserved; do not commit its JAR, copied assets or decompiled implementation. This repository's add-on is a separate optional extension, not an endorsement by its author.

## Repository layout

```text
src/                       Independently authored current repair Java source (partial)
buildtools/                Local repair-build tools, stubs and provenance (where available)
tests/                     Standalone Java tests and test plan
docs/                      Architecture, placement design, release and recovery history
history/                   Retained per-version snapshot manifests
artifacts/                 Optional local-only recovery material; ignored by Git
dev/                       Source-only research prototypes (not shipped)
```

Local standalone checkout is normally under `%USERPROFILE%\CODING STUFF\show-the-lyrics-upgrade`. Runtime configuration and add-on JARs remain within the user's Minecraft instance; do not place installed runtime in Local Windows Tools.
