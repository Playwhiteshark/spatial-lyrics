"""Reproducible repair build for the provided 0.1.0 add-on JAR.

Requires JDK 21+ (javac), Python 3.10+. Does not need network access.
Compile-time-only Mixin stubs are not included in the output JAR.
In future the renderer should be reimplemented as source under Loom/JDK25.
"""
import json
import subprocess
import zipfile
from pathlib import Path
from buildtools.patch_mixin_annotation import fix
from buildtools.redirect_renderer_hooks import patch_class

ROOT = Path(__file__).resolve().parent
legacy = ROOT / 'buildtools' / 'legacy-0.1.0.jar'
classes = ROOT / 'build' / 'classes'
output = ROOT / 'release' / 'showlyrics-telescope-0.1.7-26.3.jar'
output.parent.mkdir(exist_ok=True, parents=True)
classes.mkdir(exist_ok=True, parents=True)
sources = sorted((ROOT/'src').rglob('*.java')) + sorted((ROOT/'buildtools'/'stubs').rglob('*.java'))
subprocess.run(['javac', '--release', '21', '-encoding', 'UTF-8', '-cp', str(legacy), '-d', str(classes),
                *map(str, sources)], check=True)
new_mixins = ['LyricsRendererMixin', 'TelescopeMenuMixin', 'TelescopeLangMixin', 'TestLabPreviewMixin']
meta = {
    'schemaVersion':1, 'id':'showlyrics_telescope', 'version':'0.1.7',
    'name':'Spatial Lyrics (Show the Lyrics add-on)',
    'description':'Client-only Spatial Lyrics with session-only real-renderer lyric Test Lab, original spyglass placement and transitions.',
    'authors':['Community add-on'], 'license':'MIT', 'environment':'client',
    'mixins':['showlyrics-telescope.mixins.json'],
    'depends':{'minecraft':'26.3','fabricloader':'>=0.19.5','showthelyrics':'=2.0.2+26.3'}
}
mx = {'required':True,'package':'dev.lyricstelescope.mixin',
      'compatibilityLevel':'JAVA_25','client':new_mixins,'injectors':{'defaultRequire':1}}
with zipfile.ZipFile(legacy, 'r') as before, zipfile.ZipFile(output,'w',zipfile.ZIP_DEFLATED, compresslevel=9) as after:
    for item in before.namelist():
        if item.endswith('/') or item in ('fabric.mod.json','showlyrics-telescope.mixins.json'): continue
        blob = before.read(item)
        if item == 'dev/lyricstelescope/mixin/LyricsRendererMixin.class': blob = patch_class(fix(blob))
        after.writestr(item, blob)
    for item in sorted(classes.rglob('*.class')):
        name = item.relative_to(classes).as_posix()
        if name.startswith(('org/spongepowered/', 'org/joml/', 'net/minecraft/', 'com/showthelyrics/')): continue
        after.write(item, name)
    after.writestr('fabric.mod.json',json.dumps(meta,indent=2)+'\n')
    after.writestr('showlyrics-telescope.mixins.json',json.dumps(mx,indent=2)+'\n')
print(output)
