#!/usr/bin/env python3
"""Compatibility shim for the current full-source JAR verification."""
from pathlib import Path
import subprocess
import sys

root = Path(__file__).resolve().parents[1]
subprocess.run([sys.executable, str(root / "scripts/verify_source_only.py"), "--jar"], cwd=root, check=True)
