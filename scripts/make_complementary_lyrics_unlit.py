#!/usr/bin/env python3
"""Make a separate, opt-in shaderpack ZIP for v0.1.21's lyric-only unlit tag.

Usage (run locally, on your OWN Complementary Unbound installation):
    python scripts/make_complementary_lyrics_unlit.py "C:/.../shaderpacks/ComplementaryUnbound.zip"

This script deliberately does NOT contain, download, or redistribute any
Complementary shader source. It copies the user's own shaderpack ZIP and edits
only three known program files in the COPY, with strict safety checks.

Preconditions:
  - original mod world glyph lightmap UV2=240/240
  - when opt-in ON, v0.1.21 tags only its own glyphs with UV2=248/248
  - Iris must preserve that raw UV2 value through the gbuffers vertex pass
  - Complementary pack must use one of the patched textured/entities/block passes.

Those are hypotheses needing IN-GAME validation, not guaranteed contracts.
"""
from __future__ import annotations

import argparse
from pathlib import Path
import re
import sys
import zipfile

TARGETS = ("gbuffers_textured.glsl", "gbuffers_entities.glsl", "gbuffers_block.glsl")
REL_ROOT = "shaders/program/"
VERSION_TAG = "// Spatial Lyrics v0.1.21: lyric-only raw UV2=248 shadow exemption."
TAG_NAME = "spatialLyricsUnlit"


class PatchError(ValueError):
    pass


def patch_glsl(source: str, *, filename: str) -> str:
    """Patch minimal known anchors, refuse unexpected upstream GLSL structure.

    The new tag travels separately from normal lmCoord, which Complementary's
    GetLightMapCoordinates() already CLAMPS to 0..1. Raw gl_MultiTexCoord1 is
    examined BEFORE clamping, ensuring normal 240/240 cannot be mistaken for 248.
    """
    if VERSION_TAG in source:
        raise PatchError(f"{filename}: already patched; use the original ZIP")
    if "DoLighting(" not in source:
        raise PatchError(f"{filename}: cannot find original DoLighting function call")
    if source.count("in vec2 lmCoord;") != 1 or source.count("out vec2 lmCoord;") != 1:
        raise PatchError(f"{filename}: unexpected vertex/fragment declarations")
    if source.count("lmCoord  = GetLightMapCoordinates();") != 1:
        raise PatchError(f"{filename}: cannot find expected raw lightmap UV2 seam")

    # Varying declarations in their respective FRAGMENT_SHADER/VERTEX_SHADER
    # blocks; flat prevents interpolation into nearby normal materials.
    source = source.replace("in vec2 lmCoord;",
        "in vec2 lmCoord;\nflat in float " + TAG_NAME + ";", 1)
    source = source.replace("out vec2 lmCoord;",
        "out vec2 lmCoord;\nflat out float " + TAG_NAME + ";", 1)
    source = source.replace(
        "lmCoord  = GetLightMapCoordinates();",
        "lmCoord  = GetLightMapCoordinates();\n"
        "    " + TAG_NAME + " = (gl_MultiTexCoord1.x > 240.5 && "
        "gl_MultiTexCoord1.y > 240.5) ? 1.0 : 0.0;",
        1,
    )

    # Bypass ONLY the incoming shader light/shadow computation for marked
    # glyph fragments. All existing fog, depth testing, alpha, gbuffer writes,
    # downstream compositing and final water distortion remain in their place.
    # Do not modify DoLighting globally (which would change the entire world).
    pattern = re.compile(r"(?m)^(?P<indent>[ \t]*)DoLighting\([\s\S]*?\);")
    matches = list(pattern.finditer(source))
    if len(matches) != 1:
        raise PatchError(f"{filename}: expected exactly one DoLighting call, got {len(matches)}")
    m = matches[0]
    call = m.group(0)
    indent = m.group("indent")
    wrapper = (
        indent + "if (" + TAG_NAME + " < 0.5) {\n"
        + call + "\n"
        + indent + "} // Spatial Lyrics: bypass Complementary shadows on tagged glyphs"
    )
    source = source[:m.start()] + wrapper + source[m.end():]
    return VERSION_TAG + "\n" + source


def patch_zip(source_zip: Path, output_zip: Path) -> dict[str, str]:
    source_zip = source_zip.expanduser().resolve()
    output_zip = output_zip.expanduser().resolve()
    if source_zip == output_zip:
        raise PatchError("Refusing to overwrite the original Complementary shaderpack")
    if not source_zip.is_file():
        raise PatchError(f"Not a file: {source_zip}")
    if output_zip.exists():
        raise PatchError(f"Refusing to overwrite existing file: {output_zip}")
    if source_zip.suffix.lower() != ".zip" or output_zip.suffix.lower() != ".zip":
        raise PatchError("Input and output must be ZIP files")

    with zipfile.ZipFile(source_zip, "r") as original:
        bad = original.testzip()
        if bad:
            raise PatchError(f"Original zip has invalid CRC: {bad}")
        names = original.namelist()
        selected = {}
        for base in TARGETS:
            choices = [n for n in names
                       if n.endswith(REL_ROOT + base)
                       and not n.endswith("/")]
            if len(choices) != 1:
                raise PatchError(
                    f"Expected exactly one shaders/program/{base} in ZIP; "
                    f"found {len(choices)}"
                )
            selected[base] = choices[0]
        patch_contents = {
            selected[base]: patch_glsl(
                original.read(selected[base]).decode("utf-8"), filename=base
            ).encode("utf-8")
            for base in TARGETS
        }
        output_zip.parent.mkdir(parents=True, exist_ok=True)
        try:
            with zipfile.ZipFile(output_zip, "w") as patched:
                patched.comment = original.comment
                for info in original.infolist():
                    patched.writestr(info, patch_contents.get(
                        info.filename, original.read(info.filename)
                    ))
        except BaseException:
            output_zip.unlink(missing_ok=True)
            raise
    return selected


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path, help="Original local Complementary Unbound ZIP")
    parser.add_argument("--output", type=Path,
                        help="Separate patched ZIP; defaults beside the original")
    args = parser.parse_args()
    original = args.source.expanduser()
    target = args.output or original.with_name(
        original.stem + "-SpatialLyricsUnlit.zip"
    )
    try:
        selected = patch_zip(original, target)
    except (PatchError, OSError, zipfile.BadZipFile, UnicodeDecodeError) as e:
        raise SystemExit(f"Cannot safely create shaderpack copy: {e}") from e

    print(f"Created separate shaderpack: {target}")
    print("Changed ONLY:", *selected.values(), sep="\n - ")
    print("Original untouched:", original)
    print("In Iris, select the NEW pack, THEN enable the Spatial Lyrics unlit")
    print("compatibility toggle in Show the Lyrics > Advanced > Lighting.")
    print("Switch the toggle OFF when using ANY OTHER shaderpack or no shaders.")
    print("This is experimental until validated in the real game.")


if __name__ == "__main__":
    main()
