"""Inspect the pinned upstream binary IN CI without copying or redistributing it.

Print only javap method signatures and short instruction windows around light
and SubmitNodeCollector submission. The source of truth is the externally
resolved compileOnly binary and its exact 26.3 signatures.
"""
from pathlib import Path
import os
import subprocess
import zipfile

root = Path.home() / ".gradle"
target = "com/showthelyrics/render/Lyrics3DRenderer.class"
matches = []
for folder in (root / "caches/modules-2/files-2.1", root / "caches/fabric-loom", root / "caches"):
    if folder.exists():
        for jar in folder.rglob("*.jar"):
            if not any(part in str(jar).lower() for part in ("lyric", "curse", "9466706")):
                continue
            try:
                with zipfile.ZipFile(jar) as z:
                    if target in z.namelist():
                        matches.append(jar)
            except (OSError, zipfile.BadZipFile):
                pass
    if matches:
        break
if not matches:
    raise SystemExit("Failed to locate compileOnly Show the Lyrics binary")
jar = matches[0]
print("UPSTREAM JAR:", jar.name)
with zipfile.ZipFile(jar) as z:
    names = [x[:-6].replace("/", ".") for x in z.namelist()
             if x.startswith("com/showthelyrics/render/Lyrics3DRenderer")
             and x.endswith(".class")]
print("RENDER CLASS NAMES:", names[:35])

for cls in names:
    if not any(x in cls for x in ("Lyrics3DRenderer", "TextSink")):
        continue
    output = subprocess.check_output(
        ["javap", "-p", "-c", "-s", "-classpath", str(jar), cls],
        text=True, errors="replace")
    lines = output.splitlines()
    print("\nCLASS", cls, "lines", len(lines))
    markers = [
        "lambda$render", "TextSink", "submitText", "submitText", "FULL_BRIGHT",
        "LightTexture", "light", "submit(", "submitText", "invokedynamic",
        "lambda$render", "packed", "emissive", "DisplayMode", "addText"
    ]
    picks = set()
    for i, line in enumerate(lines):
        if any(p.lower() in line.lower() for p in markers):
            for k in range(max(0, i - 16), min(len(lines), i + 12)):
                picks.add(k)
    if not picks:
        picks.update(range(min(len(lines), 200)))
    # Cap text to avoid excessively copying the original all-rights-reserved method body.
    for j in sorted(picks)[:570]:
        print(f"{j+1:04d}: {lines[j]}")

# Narrow investigation of the *real original* text-sink implementation and
# the two int arguments passed by the renderer.
main = "com.showthelyrics.render.Lyrics3DRenderer"
out = subprocess.check_output(
    ["javap", "-p", "-c", "-s", "-classpath", str(jar), main],
    text=True, errors="replace")
lines = out.splitlines()
print("\\n===== TARGETED TEXT SUBMISSION METHODS =====")
for ix, line in enumerate(lines):
    if any(needle in line for needle in
           ("lambda$render$0", "lambda$render$1", "lambda$render$2",
            "submitText", "TextSink.text", "private static final int FULL_BRIGHT")):
        lo = max(0, ix - 28)
        hi = min(len(lines), ix + 27)
        print("\\nCONTEXT", ix + 1)
        for n in range(lo, hi):
            print(f"{n+1:04d}: {lines[n]}")
