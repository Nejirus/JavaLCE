"""Original executable kernels; world services and feature callbacks are synthetic. No game startup.

Usage: python nether_fortress_grid_155.py /path/to/eboot.bin /path/to/output-directory
"""
import ctypes as C,json,sys
from pathlib import Path
import argparse
parser=argparse.ArgumentParser(description='Run isolated mcps4155 Nether reference routines, without game startup.')
parser.add_argument('binary',type=Path);parser.add_argument('output',type=Path)
args=parser.parse_args();args.output.mkdir(parents=True,exist_ok=True)
PROJECT=Path(__file__).resolve().parents[3]
assert __import__('hashlib').sha256(args.binary.read_bytes()).hexdigest()=='4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224'
from village_geometry_155 import Geometry
from native_module import P,U,I
h=Geometry(str(args.binary));m=h.m;scale=3
info=h.get(h.world,0x218);v=h.get(info);h.put(v,0xc8,C.cast(h.cb(I,[P],lambda *args:(h.width+scale-1)//scale),P).value)
can=m.function(0x426440,C.c_bool,[P,I,I]);out=[]
for width,scale in [(54,3),(64,3),(192,6),(320,8)]:
 h.width=width;half=((width+scale-1)//scale)//2
 for seed in [0,12345,-23456,82944867]:
  h.world_seed=seed;feature=h.buf(0xc8);h.put(feature,0x28,h.world)
  hits=[[x,z]for x in range(-half,half)for z in range(-half,half)if can(feature,x,z)]
  out.append(dict(width=width,scale=scale,seed=seed,hits=hits))
(args.output/'fortress-grid.json').write_text(json.dumps(out,separators=(',',':'))+'\n');print('Fortress grids',len(out),'starts',sum(len(c['hits'])for c in out))
