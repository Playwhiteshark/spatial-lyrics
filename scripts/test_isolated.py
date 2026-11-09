#!/usr/bin/env python3
"""Rebuild and test the current focused Spatial Lyrics source.

Requires Python 3.10+ and JDK 21+. Runtime Minecraft tests remain separate.
The authored 0.1.0 add-on binary is a temporary ignored build input, not the
copyrighted original Show the Lyrics mod. See docs/BUILD-AND-SOURCE.md.
"""
from pathlib import Path
import os
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
legacy = ROOT / "buildtools/legacy-0.1.0.jar"
if not legacy.exists():
    raise SystemExit("Missing add-on-only legacy JAR. See docs/LEGACY-ARTIFACT-IMPORT.md")

subprocess.run([sys.executable, str(ROOT / "build.py")], cwd=ROOT, check=True)
subprocess.run([sys.executable, str(ROOT / "tests/verify_jar.py")], cwd=ROOT, check=True)
classes = ROOT / "build/classes"
tests = ROOT / "build/testclasses"
tests.mkdir(parents=True, exist_ok=True)
fixtures = sorted((ROOT / "tests/fixtures").rglob("*.java"))
cases = [ROOT / "tests/MenuTest.java", ROOT / "tests/LinePresentationStateTest.java",
         ROOT / "tests/SpyglassOnlyGateTest.java", ROOT / "tests/SpyglassPlacementTest.java", ROOT / "tests/SettingsUpgradeTest.java", ROOT / "tests/TestLabTest.java"]
subprocess.run(["javac", "--release", "21", "-cp", os.pathsep.join([str(classes), str(legacy)]),
                "-d", str(tests), *map(str, fixtures + cases)],
               cwd=ROOT, check=True)
classpath = os.pathsep.join([str(classes), str(tests), str(legacy)])
for name in ("MenuTest", "LinePresentationStateTest", "SpyglassOnlyGateTest", "SpyglassPlacementTest", "SettingsUpgradeTest", "dev.lyricstelescope.TestLabTest"):
    subprocess.run(["java", "-cp", classpath, name], cwd=ROOT, check=True)
print("PASS: v0.1.7 original placement and transition checks plus Test Lab fixtures and cleanup.")
print("Minecraft gameplay and shader runtime have not been exercised by this script.")
