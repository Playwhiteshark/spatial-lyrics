#!/usr/bin/env python3
"""Rebuild and test the known-working v0.1.1 source baseline.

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
classes = ROOT / "build/classes"
tests = ROOT / "build/testclasses"
tests.mkdir(parents=True, exist_ok=True)
fixtures = sorted((ROOT / "tests/fixtures").rglob("*.java"))
cases = [ROOT / "tests/MenuTest.java"]
subprocess.run(["javac", "--release", "21", "-cp", str(classes),
                "-d", str(tests), *map(str, fixtures + cases)],
               cwd=ROOT, check=True)
classpath = os.pathsep.join([str(classes), str(tests)])
subprocess.run(["java", "-cp", classpath, "MenuTest"], cwd=ROOT, check=True)
print("PASS: verified v0.1.1 source baseline packaging and Advanced-tab menu test.")
print("Minecraft gameplay and shader runtime have not been exercised by this script.")
