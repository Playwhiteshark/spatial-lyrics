# Legacy artifact recovery

**ARCHIVED REFERENCE ONLY (9 November 2026).** The current Spatial Lyrics project no longer needs the historic add-on binary, historical repair ZIPs, `legacy-0.1.0.jar` or any Python bytecode patcher to compile. Use the clean Fabric Loom/Java25 build in [BUILD-AND-SOURCE.md](BUILD-AND-SOURCE.md). Do not run the historical import workflow for current development or automated builds. Historical hashes and notes remain solely for provenance.

The independently authored experimental JARs **v0.1.0, v0.1.1, v0.1.2 and v0.1.3** and all three retained source repair kits were packaged into a verified offline archive on **7 November 2026**:

`show-the-lyrics-upgrade-migration-archive-2026-11-07.zip`

**Archive SHA-256:** `0684e2ed504352d4766fe7ba9efcd0edbee70495d30c4ebc6f71fa05f39ad449`  
**Size:** 250,369 bytes

The original **Show the Lyrics** JAR is **not** included. Its All-Rights-Reserved assets/classes are excluded.

The archive was generated during the original migration conversation. **It is intentionally not uploaded into GitHub.** The user explicitly prefers keeping historical **functionality, bugs, fixes and validation history** rather than versioned compiled releases in the source repository. The exact version notes and hashes are in [VERSION-HISTORY.md](VERSION-HISTORY.md) and [history/versions.json](../history/versions.json).

This document serves only as a developer recovery path for the **old, incomplete source build**. The full-source Fabric Loom/JDK25 build now replaces this historical process; see [issue #1](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/1).

## Import from a local archive

**Optional for maintainers of the legacy bytecode repair build only.** Run after cloning and locating the separately retained, verified recovery archive:

```powershell
python scripts/import_historical_binaries.py "$env:USERPROFILE\Downloads\show-the-lyrics-upgrade-migration-archive-2026-11-07.zip"
```

The script checks SHA-256s against [history/versions.json](../history/versions.json) and places the optional files **locally, in Git-ignored paths**. It also extracts the author-created `buildtools/legacy-0.1.0.jar` needed by the old `build.py`. It does not install Minecraft mods or upload files. **You do not need this script or archive to play Minecraft with the existing installed add-on.**

The independent source-only Fabric Loom build has been implemented, with gameplay parity testing remaining. Re-running the old repair builder can produce byte-for-byte identical ZIP member contents but a different **whole-JAR SHA-256** because Python's ZIP entry timestamps are not normalized. Do not confuse that archive metadata nondeterminism with modified code.

## Version status

- 0.1.0: known failing Fabric/Mixin startup.
- 0.1.1: known working in user's Minecraft installation.
- 0.1.2: transition lock passed static/isolated tests only.
- 0.1.3: low-speed follow passed isolated tests only.

User testing is the final authority for upgrading any candidate. Preserve the **historical feature/bug/validation documentation in Git**. Keep the known-working v0.1.1 JAR locally as a rollback option if desired; archived old JARs are not required in Git.
