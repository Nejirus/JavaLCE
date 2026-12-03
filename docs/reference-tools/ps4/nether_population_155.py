"""Original executable kernels; world services and feature callbacks are synthetic. No game startup.

Usage: python nether_population_155.py /path/to/eboot.bin /path/to/output-directory
"""
import ctypes as C,json,sys,struct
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
traces=[];log=[];draws=0
biome=h.buf(0x100);h.vtable(biome,{0x58:h.cb(None,[P,P,P,P],lambda *args:log.append(['decorate']))})
worldvt=h.get(h.world);h.put(worldvt,0x50,C.cast(h.cb(P,[P,P],lambda *args:biome),P).value)
m.patch(0x3402a0,h.cb(I,[P],lambda *args:63));m.patch(0x3406f0,h.cb(P,[P,I,I],lambda *args:1));m.patch(0x7eab30,h.cb(None,[P,P],lambda *args:None))
obj=h.buf(0x200);h.put(obj,0x10,h.world)
nextint=m.function(0x49a800,I,[P])
def feature(name,rng,pos):
 log.append([name,*list((I*3).from_address(pos))])
 for _ in range(draws):nextint(rng)
 return True
for off,name in [(0x88,'fire'),(0x90,'glowstone1'),(0x98,'glowstone2'),(0xa0,'quartz'),(0xa8,'magma'),(0xb0,'trap'),(0xb8,'spring'),(0xc0,'brown'),(0xc8,'red')]:
 p=h.buf(0x20);h.vtable(p,{0x10:h.cb(C.c_bool,[P,P,P,P],lambda _,world,rng,pos,name=name:feature(name,rng,pos))});h.put(obj,off,p)
f=h.buf(0x20);h.vtable(f,{0x28:h.cb(None,[P,P,P,P],lambda *args:log.append(['fortress']))});h.put(obj,0xd0,f)
for draws in [0,1,5]:
 for seed in [0,12345,-23456,82944867]:
  h.world_seed=seed
  for x,z in [(0,0),(3,-5),(-8,7)]:
   log=[];m.function(0x2d7e20,U,[P,I,I])(obj,x,z)
   traces.append(dict(seed=seed,x=x,z=z,draws=draws,trace=log))
(args.output/'population-cases.json').write_text(json.dumps(traces,separators=(',',':'))+'\n');print('Population cases',len(traces))
