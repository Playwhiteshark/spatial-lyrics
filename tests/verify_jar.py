#!/usr/bin/env python3
"""Release integration guard for the legacy 26.3 add-on Mixin.

The add-on's original renderer bytecode is not in source yet. This catches
silent rebuilds from stale repair-kit scripts that accidentally leave some
legacy cave/depth hooks active. No Minecraft or external network required.
"""
from __future__ import annotations

import json
from pathlib import Path
import subprocess
import sys
import zipfile

root = Path(__file__).resolve().parents[1]
jar = root / "release/showlyrics-telescope-0.1.6-26.3.jar"
if not jar.exists():
    raise SystemExit(f"Missing build artifact: {jar}")
with zipfile.ZipFile(jar) as z:
    if z.testzip() is not None:
        raise SystemExit("Invalid JAR ZIP contents")
    names = set(z.namelist())
    meta = json.loads(z.read("fabric.mod.json"))
    assert meta["version"] == "0.1.6"
    assert meta["id"] == "showlyrics_telescope"
    assert all(n in names for n in (
        "dev/lyricstelescope/SpyglassPlacement.class",
        "dev/lyricstelescope/SpyglassPlacement$Offset.class",
        "dev/lyricstelescope/TelescopeLineGate.class",
        "dev/lyricstelescope/TelescopeLogic.class",
        "dev/lyricstelescope/mixin/LyricsRendererMixin.class",
    ))
    assert not any(n.startswith(("org/joml/", "org/spongepowered/", "net/minecraft/",
                                  "com/showthelyrics/")) for n in names), "compile stubs / upstream mod bundled"
details = subprocess.check_output(
    ["javap", "-v", "-p", "-classpath", str(jar),
     "dev.lyricstelescope.mixin.LyricsRendererMixin"], text=True
)
for hook in ("newLine", "forceScopedLine", "spyglass", "caveRescue", "enforceDepth"):
    assert f"TelescopeLineGate.{hook}" in details, f"stale renderer hook: {hook}"
for hook in ("caveRescue", "enforceDepth"):
    assert f"Method dev/lyricstelescope/TelescopeLogic.{hook}" not in details, (
        f"experimental renderer hook not redirected: {hook}"
    )
assert "RuntimeInvisibleAnnotations:" in details
assert "org.spongepowered.asm.mixin.Mixin(" in details
assert "targets=[\"com.showthelyrics.render.Lyrics3DRenderer\"]" in details
gate = subprocess.check_output(
    ["javap", "-c", "-p", "-classpath", str(jar),
     "dev.lyricstelescope.TelescopeLineGate"], text=True
)
assert "SpyglassPlacement.choose" in gate
assert "org/joml/Quaternionf.rotateY:(F)Lorg/joml/Quaternionf;" in gate
assert "org/joml/Quaternionf.rotateX:(F)Lorg/joml/Quaternionf;" in gate
print("PASS: v0.1.6 ZIP, five active mixin hooks, no upstream/stub classes, bounded placement policy")
