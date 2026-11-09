"""Redirect five author-created legacy renderer mixin calls to current wrappers.

This temporary bytecode repair touches only our own original 0.1.0 add-on.
It does not patch, repackage or redistribute the original Show the Lyrics mod.
The original three line-lock redirects are preserved alongside cave/depth fixes.
"""
from __future__ import annotations
import struct

BASE = "dev/lyricstelescope/TelescopeLogic"
LINE = "dev/lyricstelescope/TelescopeLineGate"
CAVE = "dev/lyricstelescope/TelescopeCavePolicy"
DEPTH = "dev/lyricstelescope/TelescopeDepthPolicy"
HOOKS = {
    (BASE,"newLine","()V"): LINE,
    (BASE,"forceScopedLine","()Z"): LINE,
    (BASE,"spyglass","(Lnet/minecraft/world/phys/Vec3;Lorg/joml/Quaternionf;Lnet/minecraft/world/phys/Vec3;F)Ldev/lyricstelescope/TelescopeLogic$SpyglassResult;"): LINE,
    (BASE,"enforceDepth","()Z"): DEPTH,
    (BASE,"caveRescue","(Lnet/minecraft/world/phys/Vec3;Lorg/joml/Quaternionf;Lnet/minecraft/world/phys/Vec3;)Ldev/lyricstelescope/TelescopeLogic$CaveResult;"): CAVE,
}

def patch_class(blob: bytes) -> bytes:
    dat=bytearray(blob)
    assert dat[:4]==b'\xca\xfe\xba\xbe'
    count=struct.unpack_from('>H',dat,8)[0]
    entries={}; i=1; pos=10
    while i<count:
        tag=dat[pos]
        if tag==1:
            size=struct.unpack_from('>H',dat,pos+1)[0]
            entries[i]=(tag,pos,bytes(dat[pos+3:pos+3+size]));pos+=3+size
        elif tag in (3,4,9,10,11,12,17,18):
            entries[i]=(tag,pos,struct.unpack_from('>HH',dat,pos+1) if tag not in (3,4) else None);pos+=5
        elif tag in (5,6):
            entries[i]=(tag,pos,None);pos+=9;i+=1
        elif tag in (7,8,16,19,20):
            entries[i]=(tag,pos,struct.unpack_from('>H',dat,pos+1)[0]);pos+=3
        elif tag==15:
            entries[i]=(tag,pos,None);pos+=4
        else: raise ValueError(f'Unsupported CP tag {tag} at {i}')
        i+=1
    def utf(idx):
        assert entries[idx][0]==1
        return entries[idx][2].decode('utf-8')
    def classname(idx):
        assert entries[idx][0]==7
        return utf(entries[idx][2])
    refs=[]
    for ix,(tag,p,v) in entries.items():
        if tag != 10: continue
        cls_index, nt_index=v
        nt=entries[nt_index]; assert nt[0]==12
        name_index, desc_index=nt[2]
        candidate=(classname(cls_index),utf(name_index),utf(desc_index))
        if candidate in HOOKS: refs.append((p, HOOKS[candidate]))
    assert len(refs)==len(HOOKS), f'Expected {len(HOOKS)} hooks, found {len(refs)}'
    owners=sorted(set(owner for _,owner in refs))
    next_index=count
    extra=bytearray()
    owner_indices={}
    for owner in owners:
        data=owner.encode('utf-8')
        owner_indices[owner]=next_index+1
        extra.extend(b'\x01'+struct.pack('>H',len(data))+data)
        extra.extend(b'\x07'+struct.pack('>H',next_index))
        next_index+=2
    assert next_index < 65535
    for p,owner in refs:
        struct.pack_into('>H',dat,p+1,owner_indices[owner])
    struct.pack_into('>H',dat,8,next_index)
    return bytes(dat[:pos])+bytes(extra)+bytes(dat[pos:])
