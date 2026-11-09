#!/usr/bin/env python3
"""Run isolated Java regression tests for legacy v0.1.3 (not Minecraft tests).

Requires Python3 and javac/java 21+. First import the original add-on-only
legacy-0.1.0.jar using scripts/import_historical_binaries.py.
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
cases = [ROOT / "tests/MenuTest.java", ROOT / "tests/LinePresentationStateTest.java",
         ROOT / "tests/OnFootFollowTest.java", ROOT / "tests/CompatibilityPolicyTest.java",
         ROOT / "tests/LegacyMigrationTest.java"]
subprocess.run(["javac", "--release", "21", "-cp", str(classes), "-d", str(tests),
                *map(str, fixtures + cases)], cwd=ROOT, check=True)
classpath = os.pathsep.join([str(classes), str(tests)])
for name in ("MenuTest", "LinePresentationStateTest", "OnFootFollowTest", "CompatibilityPolicyTest", "LegacyMigrationTest"):
    subprocess.run(["java", "-cp", classpath, name], cwd=ROOT, check=True)
subprocess.run(["javac", "--release", "21", "-d", str(tests),
                str(ROOT / "dev/predictor/GazeEstimator.java"),
                str(ROOT / "dev/predictor/test/GazeEstimatorTest.java")],
               cwd=ROOT, check=True)
subprocess.run(["java", "-cp", str(tests), "predictor.GazeEstimatorTest"], cwd=ROOT, check=True)
print("PASS: v0.1.4 isolated policies, legacy config, package and gaze math; Minecraft gameplay NOT tested")
