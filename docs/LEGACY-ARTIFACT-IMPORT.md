# Legacy artifact recovery

The independently authored experimental JARs **v0.1.0, v0.1.1, v0.1.2 and v0.1.3** and all three retained source repair kits were packaged into a verified offline archive on **7 November 2026**:

`show-the-lyrics-upgrade-migration-archive-2026-11-07.zip`

**Archive SHA-256:** `0684e2ed504352d4766fe7ba9efcd0edbee70495d30c4ebc6f71fa05f39ad449`  
**Size:** 250,369 bytes

The original **Show the Lyrics** JAR is **not** included. Its All-Rights-Reserved assets/classes are excluded.

The archive was generated during the original migration conversation and is downloadable there. **It has not been uploaded into GitHub**. GitHub's connected tools available during this migration could create and update text files, trees and blobs but did not offer a direct authenticated transfer from the mounted sandbox files. The missing binary upload is explicitly tracked in [issue #3](https://github.com/Playwhiteshark/show-the-lyrics-upgrade/issues/3), rather than concealed behind misleading links.

## Import from a local archive

Run this after cloning the canonical repository and downloading the verified archive:

```powershell
python scripts/import_historical_binaries.py "$env:USERPROFILE\Downloads\show-the-lyrics-upgrade-migration-archive-2026-11-07.zip"
```

The script rejects missing or mismatched SHA-256s against [history/versions.json](../history/versions.json), copies the exact authored add-on JARs and repair kits into `artifacts/historical/`, and installs the **addon-only** legacy `buildtools/legacy-0.1.0.jar` needed by `build.py`. It never installs the mod to Minecraft or uploads anything.

An independent source-only Fabric Loom build is still an open task. Re-running the old repair builder can produce byte-for-byte identical ZIP member contents but a different **whole-JAR SHA-256** because Python's ZIP entry timestamps are not normalized. Do not confuse that archive metadata nondeterminism with modified code.

## Version status

- 0.1.0: known failing Fabric/Mixin startup.
- 0.1.1: known working in user's Minecraft installation.
- 0.1.2: transition lock passed static/isolated tests only.
- 0.1.3: low-speed follow passed isolated tests only.

User testing is the final authority for upgrading any candidate. Preserve old binaries and historical source/repair kits; don't overwrite or rename them to create false release history.
