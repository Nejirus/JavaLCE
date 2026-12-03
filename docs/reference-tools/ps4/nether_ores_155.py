"""Original executable kernels; world services and feature callbacks are synthetic. No game startup.

Usage: python nether_ores_155.py /path/to/eboot.bin /path/to/output-directory
"""
import ctypes as C,sys,json,gzip,struct,hashlib
from pathlib import Path
import argparse
parser=argparse.ArgumentParser(description='Run isolated mcps4155 Nether reference routines, without game startup.')
parser.add_argument('binary',type=Path);parser.add_argument('output',type=Path)
args=parser.parse_args();args.output.mkdir(parents=True,exist_ok=True)
PROJECT=Path(__file__).resolve().parents[3]
assert __import__('hashlib').sha256(args.binary.read_bytes()).hexdigest()=='4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224'
from village_geometry_155 import Geometry
from native_module import P,U,I
h=Geometry(str(args.binary));m=h.m
sine=gzip.decompress(Path(PROJECT/'src/main/resources/assets/legacyconsole/worldgen/ps4-sine.f32.gz').read_bytes());sp=h.buf(len(sine));C.memmove(sp,sine,len(sine));m.w(0x124c860,'Q',sp)
for a in [0x9758d0,0x9758e0]:m.patch(a,h.cb(None,[],lambda:None))
m.patch(0x3402a0,h.cb(I,[P],lambda *args:63));m.patch(0x343130,h.cb(I,[P,I,I],lambda *args:128))
world=h.world;vt=h.get(world);grid={};writes=[]
h.put(vt,0x30,C.cast(h.cb(I,[P,I,I,I],lambda _,x,y,z:grid.get((x,y,z),87)),P).value)
h.put(vt,0x38,C.cast(h.cb(I,[P,I,I,I],lambda *args:0),P).value)
def place(_,x,y,z,id,meta,flags):grid[(x,y,z)]=id;writes.append([x,y,z,id]);return True
m.patch(0x341030,h.cb(C.c_bool,[P,I,I,I,I,I,I],place))
predicate=h.buf(8);h.vtable(predicate,{0:h.cb(C.c_bool,[P,P],lambda _,s:I.from_address(s).value==87)})
obj=h.buf(0x20);h.put(obj,0x18,predicate);p=h.buf(12);out=[]
for seed in [0,1,-1,12345,-23456,82944867]:
 for size,target in [(14,153),(33,213)]:
  for x,y,z in [(3,65,-5),(0,30,0)]:
   grid={};writes=[];h.put(obj,0xc,target,I);h.put(obj,0x10,0,I);h.put(obj,0x14,size,I)
   for off,v in enumerate([x,y,z]):h.put(p,off*4,v,I)
   h.set_seed(h.rng,seed);m.function(0x441d60,C.c_bool,[P,P,P,P])(obj,world,h.rng,p)
   out.append(dict(seed=seed,size=size,target=target,x=x,y=y,z=z,writes=writes))
(args.output/'ore-cases.json').write_text(json.dumps(out,separators=(',',':'))+'\n');print('Ore cases',len(out),'writes',sum(len(c['writes'])for c in out))
