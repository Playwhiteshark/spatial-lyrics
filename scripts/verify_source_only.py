#!/usr/bin/env python3
"""Guard against reintroducing the old repair-binary build dependency."""
from pathlib import Path
import json
import sys
import zipfile

root = Path(__file__).resolve().parents[1]
build = (root / 'build.gradle').read_text()
src = root / 'src/main/java/dev/lyricstelescope'
assert 'legacy-0.1.0.jar' not in build
assert 'redirect_renderer_hooks' not in build
for name in ('TelescopeLogic.java', 'mixin/LyricsRendererMixin.java',
             'TelescopeLineGate.java', 'SpyglassPlacement.java', 'TestLab.java'):
    assert (src / name).is_file(), name
assert 'net.fabricmc.fabric-loom' in build
assert 'compileOnly "curse.maven:show-the-lyrics-1707626:${show_the_lyrics_file}"' in build
if '--jar' in sys.argv:
    jars = [p for p in (root / 'build/libs').glob('*.jar') if '-sources' not in p.name]
    assert jars, 'no compiled JAR'
    with zipfile.ZipFile(jars[0]) as archive:
        names = set(archive.namelist())
        assert json.loads(archive.read('fabric.mod.json'))['id'] == 'showlyrics_telescope'
        for name in ('dev/lyricstelescope/TelescopeLogic.class',
                     'dev/lyricstelescope/mixin/LyricsRendererMixin.class',
                     'dev/lyricstelescope/TestLab.class'):
            assert name in names, name
        assert not any(n.startswith(('com/showthelyrics/', 'net/minecraft/',
                                     'org/joml/', 'com/mojang/', 'org/spongepowered/'))
                       for n in names), 'upstream or compile-only classes bundled'
print('PASS: full first-party Java sources, zero legacy binary inputs')
