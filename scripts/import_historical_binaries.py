#!/usr/bin/env python3
"""Import the local 7 Nov 2026 legacy add-on archive after verifying exact hashes.

This is an explicit local action; it does not fetch URLs, push to GitHub, modify the
Minecraft installation, or import the original All-Rights-Reserved Show the Lyrics JAR.

Usage:
  python scripts/import_historical_binaries.py path/to/show-the-lyrics-upgrade-migration-archive-2026-11-07.zip
"""
from __future__ import annotations

import hashlib
import json
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RELEASES = json.loads((ROOT / "history/versions.json").read_text(encoding="utf-8"))
EXPECTED = {
    f"historical-jars/{item['file']}": item["sha256"]
    for item in RELEASES["files"]
}
EXPECTED.update({
    f"historical-source-kits/{item['file']}": item["sha256"]
    for item in RELEASES["repairKits"]
})

def main(archive: Path) -> None:
    if not archive.is_file():
        raise SystemExit(f"Missing archive: {archive}")
    with zipfile.ZipFile(archive) as z:
        names = set(z.namelist())
        if not all(name in names for name in EXPECTED):
            raise SystemExit(f"Archive missing required paths: {sorted(set(EXPECTED)-names)}")
        data = {}
        for name, expected_hash in EXPECTED.items():
            blob = z.read(name)
            actual = hashlib.sha256(blob).hexdigest()
            if actual != expected_hash:
                raise SystemExit(f"Hash mismatch: {name}\nexpected: {expected_hash}\nactual: {actual}")
            data[name] = blob
    # Preserve exact source archive names and versioned build JARs.
    output = ROOT / "artifacts" / "historical"
    for name, blob in data.items():
        file = output / Path(name)
        file.parent.mkdir(parents=True, exist_ok=True)
        if file.exists() and file.read_bytes() != blob:
            raise SystemExit(f"Refusing to overwrite existing different bytes: {file}")
        file.write_bytes(blob)
        print(f"Verified and installed: {file.relative_to(ROOT)}")
    # Old repair builder expects an independent 0.1.0 addon binary here.
    old = ROOT / "buildtools" / "legacy-0.1.0.jar"
    binary = data["historical-jars/showlyrics-telescope-0.1.0-26.3.jar"]
    if old.exists() and old.read_bytes() != binary:
        raise SystemExit("Refusing to overwrite different legacy-0.1.0.jar")
    old.write_bytes(binary)
    print("Ready for isolated legacy repair build with python build.py")
    print("No original upstream mod content was imported.")

if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Usage: python scripts/import_historical_binaries.py <migration-archive.zip>")
    main(Path(sys.argv[1]))
