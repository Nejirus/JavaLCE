"""Original executable kernels; world services and feature callbacks are synthetic. No game startup.

Usage: python nether_fortress_155.py /path/to/eboot.bin /path/to/output-directory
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
# WorldInfo getHellScale, used by every piece factory's finite box check.
info=h.get(h.world,0x218);v=h.get(info);scale=3
h.put(v,0x280,C.cast(h.cb(I,[P],lambda *args:scale),P).value)
# Original static weight initializer, isolated from the surrounding string setup.
trampoline=bytes.fromhex('554889e541574156534883ec0848b8')+struct.pack('<Q',m.base+0x432b3f)+bytes.fromhex('ffe0')
m.mem[0x10000:0x10000+len(trampoline)]=trampoline;m.function(0x10000,None,[])()
h.types={0x11646e8:'Straight',0x1164830:'End',0x1164978:'Crossing3',0x1164ac0:'Crossing',0x1164c08:'Stairs',0x1164d50:'Throne',0x1164e98:'Entrance',0x1164fe0:'NetherStalkRoom',0x1165128:'Corridor5',0x1165270:'Crossing2',0x11653b8:'Corridor2',0x1165500:'Corridor',0x1165648:'Corridor3',0x1165790:'Corridor4',0x11ea978:'Start'}
cases=[]
for width,sc in [(54,3),(64,3),(192,6),(320,8)]:
 h.width=width;scale=sc
 for seed in [0,12345,-23456,82944867]:
  for x,z in [(0,0),(6,6),(-4,3)]:
   h.world_seed=seed;h.seed_for_chunk(dict(worldSeed=seed,x=x,z=z));start=h.buf(0x80)
   m.function(0x426910,None,[P,P,P,I,I])(start,h.world,h.rng,x,z)
   pieces=[h.piece(h.get(a)) for a in range(h.get(start,0x10),h.get(start,0x18),8)]
   cases.append(dict(seed=seed,width=width,scale=sc,x=x,z=z,pieces=pieces))
print(json.dumps(dict(cases=len(cases),pieces=sum(len(c['pieces']) for c in cases))))
(args.output/'fortress-cases.json').write_text(json.dumps(cases,separators=(',',':'))+'\n')
