"""Check the exact pinned original 2.0.2 glyph packed-light call site.

We only compile against the original external binary; we never redistribute it.
Fails CI if the upstream private lambda or submitText signature changes.
"""
from pathlib import Path
import re
import subprocess
import zipfile

target_class = "com/showthelyrics/render/Lyrics3DRenderer.class"
jars = []
for jar in (Path.home() / ".gradle" / "caches").rglob("*.jar"):
    if "lyrics" not in jar.name.lower() and "9466706" not in str(jar):
        continue
    try:
        with zipfile.ZipFile(jar) as z:
            if target_class in z.namelist():
                jars.append(jar)
    except (OSError, zipfile.BadZipFile):
        pass
if not jars:
    raise SystemExit("Pinned original Show the Lyrics 2.0.2 JAR missing")

out = subprocess.check_output(
    ["javap", "-p", "-c", "-s", "-classpath", str(jars[0]),
     "com.showthelyrics.render.Lyrics3DRenderer"],
    text=True, errors="replace"
)
m = re.search(r"(?m)^  private static void lambda\$render\$0\("
              r"net.minecraft.client.renderer.SubmitNodeCollector,.*?\);$", out)
if not m:
    raise SystemExit("Original submit lambda changed; Mixin signature unverified")
section = out[m.start():]
n = re.search(r"(?m)^  (?:private|public|protected|static) ", section[4:])
if n:
    section = section[:n.start()+4]
assert "15728880" in section, "Expected original fullbright 15728880 missing"
assert "OrderedSubmitNodeCollector.submitText:" in section, "Original text invocation missing"
assert ("Lcom/mojang/blaze3d/vertex/PoseStack;FFLnet/minecraft/util/"
        "FormattedCharSequence;ZLnet/minecraft/client/gui/Font$DisplayMode;IIII)V"
        in section), "Original submitText descriptor changed"
print("PASS: original renderer already fullbright 0x00F000F0")
print("PASS: original private lambda and submitText lightmap parameter match our Mixin")
print("Reminder: Mixin runtime application and Iris UV2 sentinel require in-game testing")
