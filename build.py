"""Compatibility entrypoint for Desktop Tools.

This is NOT the legacy JAR-repair builder. The only supported build is the
source-controlled Gradle/Fabric Loom project. It requires Java 25 and Gradle
locally, or the clean GitHub Actions build can be used without a local build.
"""
from pathlib import Path
import shutil
import subprocess
import sys

ROOT = Path(__file__).resolve().parent
gradle = shutil.which("gradle")
if gradle is None:
    raise SystemExit("Gradle not found. Install Gradle 9.9.0 and JDK 25, or use the GitHub Actions built artifact instead.")
subprocess.run([gradle, "--no-daemon", "clean", "build"], cwd=ROOT, check=True)
subprocess.run([sys.executable, str(ROOT / "scripts/verify_source_only.py"), "--jar"], cwd=ROOT, check=True)
candidates = sorted(p for p in (ROOT / "build/libs").glob("*.jar") if "-sources" not in p.name)
if not candidates:
    raise SystemExit("Gradle did not produce the source-built mod JAR")
destination = ROOT / "release/showlyrics-telescope-0.1.8-source-candidate-26.3.jar"
destination.parent.mkdir(parents=True, exist_ok=True)
shutil.copy2(candidates[0], destination)
print(destination)
