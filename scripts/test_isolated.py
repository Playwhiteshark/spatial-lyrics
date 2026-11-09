#!/usr/bin/env python3
"""Run modern source-only validation. Never import the legacy compiled JAR."""
from pathlib import Path
import shutil
import subprocess
import sys

root = Path(__file__).resolve().parents[1]
subprocess.run([sys.executable, str(root / "scripts/verify_source_only.py")], cwd=root, check=True)
gradle = shutil.which("gradle")
if not gradle:
    raise SystemExit("Gradle 9.9.0 + JDK 25 required; CI runs this on a clean runner.")
subprocess.run([gradle, "--no-daemon", "clean", "build"], cwd=root, check=True)
subprocess.run([sys.executable, str(root / "scripts/verify_source_only.py"), "--jar"], cwd=root, check=True)
