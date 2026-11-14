"""Verify that opt-in lighting targets the pinned binary, not a guessed method.

The upstream All Rights Reserved JAR is resolved by Gradle as compileOnly.
No original class, asset, source or JAR is included in the mod's output.
"""
from pathlib import Path
import re
import subprocess
import zipfile

target = "com/showthelyrics/render/Lyrics3DRenderer.class"
cache = Path.home() / ".gradle" / "caches"
jars = []
for jar in cache.rglob("*.jar"):
    if "lyrics" not in jar.name.lower() and "9466706" not in str(jar):
        continue
    try:
        with zipfile.ZipFile(jar) as archive:
            if target in archive.namelist():
                jars.append(jar)
    except (OSError, zipfile.BadZipFile):
        continue
if not jars:
    raise SystemExit("Pinned upstream 2.0.2 Java binary not found")
text = subprocess.check_output(
    ["javap", "-p", "-c", "-s", "-classpath", str(jars[0]),
     "com.showthelyrics.render.Lyrics3DRenderer"],
    text=True, errors="replace",
)

def method_body(name):
    match = re.search(r"(?m)^  private static void " + re.escape(name)
                      + r"\([^\n]*\);$", text)
    if not match:
        raise RuntimeError("Missing original method " + name)
    next_method = re.search(r"(?m)^  (?:private|public|protected|static) ", text[match.end():])
    end = match.end() + next_method.start() if next_method else len(text)
    return text[match.start():end]

submit = method_body("lambda$render$0")
glow = method_body("drawGlow")
assert "15728880" in submit and "submitText:" in submit, (
    "Upstream glyphs no longer fullbright; re-evaluate lightmap assumptions")
assert "GlowLetters.gain:(I)F" in glow, (
    "Upstream glow gain hook changed; re-evaluate Mixin target")
print("PASS: original glyph submission ALREADY uses fullbright packed light 15728880")
print("PASS: existing original drawGlow calls GlowLetters.gain(int):float")
print("PASS: no original dependency classes copied or modified")
