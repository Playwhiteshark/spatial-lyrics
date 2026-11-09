"""Redirect only the 5 static hooks in OUR v0.1.0 add-on renderer Mixin.

Keep original upstream Show the Lyrics classes and the author-written renderer
unchanged. The focused gate retains world-space spyglass placement, latches the
per-lyric mode, and hard-disables the legacy forced LINES/depth/cave experiments.
"""
from __future__ import annotations
import struct

HOOKS = {
    ("dev/lyricstelescope/TelescopeLogic", "newLine", "()V"),
    ("dev/lyricstelescope/TelescopeLogic", "forceScopedLine", "()Z"),
    ("dev/lyricstelescope/TelescopeLogic", "enforceDepth", "()Z"),
    ("dev/lyricstelescope/TelescopeLogic", "caveRescue", "(Lnet/minecraft/world/phys/Vec3;Lorg/joml/Quaternionf;Lnet/minecraft/world/phys/Vec3;)Ldev/lyricstelescope/TelescopeLogic$CaveResult;"),
    ("dev/lyricstelescope/TelescopeLogic", "spyglass", "(Lnet/minecraft/world/phys/Vec3;Lorg/joml/Quaternionf;Lnet/minecraft/world/phys/Vec3;F)Ldev/lyricstelescope/TelescopeLogic$SpyglassResult;"),
}
NEW = b"dev/lyricstelescope/TelescopeLineGate"

def patch_class(blob: bytes) -> bytes:
    dat = bytearray(blob)
    assert dat[:4] == b"\xca\xfe\xba\xbe"
    count = struct.unpack_from(">H",dat,8)[0]
    entries = {}; i=1; pos=10
    while i<count:
        tag=dat[pos]
        if tag == 1:
            size=struct.unpack_from(">H",dat,pos+1)[0]
            entries[i]=(tag,pos,bytes(dat[pos+3:pos+3+size]))
            pos+=3+size
        elif tag in (3,4,9,10,11,12,17,18):
            entries[i]=(tag,pos,struct.unpack_from(">HH",dat,pos+1) if tag not in (3,4) else None);pos+=5
        elif tag in (5,6):
            entries[i]=(tag,pos,None);pos+=9;i+=1
        elif tag in (7,8,16,19,20):
            entries[i]=(tag,pos,struct.unpack_from(">H",dat,pos+1)[0]);pos+=3
        elif tag == 15:
            entries[i]=(tag,pos,None);pos+=4
        else: raise ValueError(f"CP tag {tag} at {i}")
        i+=1
    def utf(index):
        assert entries[index][0] == 1
        return entries[index][2].decode("utf-8")
    def classname(index):
        assert entries[index][0] == 7
        return utf(entries[index][2])
    new_utf_index = count
    new_cls_index = count+1
    patched = 0
    for ix,(tag,p,v) in entries.items():
        if tag!=10:continue
        cls_index,nt_index=v
        nt=entries[nt_index]
        assert nt[0]==12
        name_id,desc_id=nt[2]
        candidate=(classname(cls_index),utf(name_id),utf(desc_id))
        if candidate in HOOKS:
            struct.pack_into(">H",dat,p+1,new_cls_index)
            patched+=1
    assert patched==len(HOOKS), f"Expected {len(HOOKS)} hooks, got {patched}"
    extra=b"\x01"+struct.pack(">H",len(NEW))+NEW+b"\x07"+struct.pack(">H",new_utf_index)
    struct.pack_into(">H",dat,8,count+2)
    return bytes(dat[:pos])+extra+bytes(dat[pos:])
