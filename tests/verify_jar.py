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
jar = root / "release/showlyrics-telescope-0.1.7-26.3.jar"
if not jar.exists():
    raise SystemExit(f"Missing build artifact: {jar}")
with zipfile.ZipFile(jar) as z:
    if z.testzip() is not None:
        raise SystemExit("Invalid JAR ZIP contents")
    names = set(z.namelist())
    meta = json.loads(z.read("fabric.mod.json"))
    assert meta["version"] == "0.1.7"
    assert meta["id"] == "showlyrics_telescope"
    assert all(n in names for n in (
        "dev/lyricstelescope/SpyglassPlacement.class",
        "dev/lyricstelescope/SpyglassPlacement$Offset.class",
        "dev/lyricstelescope/TelescopeLineGate.class",
        "dev/lyricstelescope/TelescopeLogic.class",
        "dev/lyricstelescope/mixin/LyricsRendererMixin.class",
        "dev/lyricstelescope/TestLab.class",
        "dev/lyricstelescope/mixin/TestLabPreviewMixin.class",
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
preview_mixin = subprocess.check_output(
    ["javap", "-v", "-p", "-classpath", str(jar),
     "dev.lyricstelescope.mixin.TestLabPreviewMixin"], text=True
)
for target in (
    "track()Lcom/showthelyrics/media/TrackInfo;",
    "lyrics()Lcom/showthelyrics/lyrics/Lyrics;",
    "standsIn(Lcom/showthelyrics/media/TrackInfo;Lcom/showthelyrics/lyrics/Lyrics;Lcom/showthelyrics/config/LyricsConfig;)Z",
):
    assert target in preview_mixin, f"Missing original PreviewState hook: {target}"
assert "com.showthelyrics.render.PreviewState" in preview_mixin
with zipfile.ZipFile(jar) as z:
    mixins = json.loads(z.read("showlyrics-telescope.mixins.json"))
    assert mixins["client"] == [
        "LyricsRendererMixin", "TelescopeMenuMixin", "TelescopeLangMixin", "TestLabPreviewMixin"
    ]
print("PASS: v0.1.7 original five renderer hooks, three preview hooks, no upstream/stub classes")
