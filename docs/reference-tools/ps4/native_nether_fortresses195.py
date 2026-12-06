"""Original finite Nether grid and bridge piece graphs with synthetic world services."""
import sys,ctypes as C,struct,json,gzip
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent))
from native_structure_graphs import Graphs
from native_module import P,U,I
import argparse,hashlib
p=argparse.ArgumentParser(description='Run isolated PS4 1.95 fortress placement and assemblies; no module startup.')
p.add_argument('executable',type=Path);p.add_argument('output',type=Path);args=p.parse_args();args.output.mkdir(parents=True,exist_ok=True)
assert hashlib.sha256(args.executable.read_bytes()).hexdigest()=='c6089834fe1372854eed8f9acf2cb307f7009aaeb32ee303ce5bf6a1160786c8'
h=Graphs(args.executable);m=h.m
width=54;scale=3;seed=0
h.world=h.buf(0x300);source=h.buf(0x100);vt=h.buf(0x300);h.put(source,0,vt)
h.put(h.world,0x1c8,source);h.put(vt,0xc8,C.cast(h.cb(I,[P],lambda p:(width+scale-1)//scale),P).value)
m.patch(0x3df750,h.cb(U,[P],lambda p:seed&((1<<64)-1)));m.patch(0x3ed370,h.cb(P,[P],lambda p:source))
h.put(vt,0x260,C.cast(h.cb(I,[P],lambda p:width),P).value);h.put(vt,0x280,C.cast(h.cb(I,[P],lambda p:scale),P).value)
m.patch(0xaf4a20,h.cb(P,[P],lambda p:0))
# Execute only the thirteen literal weight allocations; exclude module/string initialization.
trampoline=bytes.fromhex('554889e5534883ec0848b8')+struct.pack('<Q',m.base+0x4d4636)+bytes.fromhex('ffe0')
m.mem[0x10000:0x10000+len(trampoline)]=trampoline
tail=C.string_at(m.base+0x4d47d3,8)+bytes.fromhex('4883c4085b5dc3');m.mem[0x4d47c0:0x4d47c0+len(tail)]=tail
m.function(0x10000,None,[])()
print('weights',[[list((I*4).from_address(m.read(a+8*i,'Q')))+[C.c_ubyte.from_address(m.read(a+8*i,'Q')+16).value]for i in range(n)]for a,n in [(0x14198d0,6),(0x1419900,7)]],flush=True)
can=m.function(0x4a8de0,C.c_bool,[P,I,I]);grids=[];graphs=[]
for width,scale in [(54,3),(64,3),(192,6),(320,8)]:
 half=((width+scale-1)//scale)//2
 for seed in [0,12345,-23456,82944867]:
  feature=h.buf(0xd0);h.put(feature,0x28,h.world)
  hits=[[x,z]for x in range(-half,half)for z in range(-half,half)if can(feature,x,z)]
  grids.append(dict(seed=seed,width=width,scale=scale,hits=hits))
  for x,z in [(0,0),(6,6),(-4,3)]:
   m.function(0x596c70,None,[P,U])(h.rng,seed&((1<<64)-1));a=m.function(0x5970e0,U,[P])(h.rng);b=m.function(0x5970e0,U,[P])(h.rng)
   m.function(0x596c70,None,[P,U])(h.rng,((x*a)^(z*b)^seed)&((1<<64)-1));m.function(0x596f30,I,[P])(h.rng)
   start=h.buf(0x60);m.function(0x4a9270,None,[P,P,P,I,I])(start,h.world,h.rng,x,z)
   pieces=[]
   for at in range(h.get(start,0x10),h.get(start,0x18),8):
    p=h.get(at);vtp=h.get(p);ti=h.get(vtp,-8);name=C.string_at(h.get(ti,8)).decode();box=h.get(p,8);direction=h.get(p,0x10)
    pieces.append(dict(type=name,box=list((I*6).from_address(box)),direction=h.get(direction,8,I)if direction else -1,depth=h.get(p,0x28,I)))
   graphs.append(dict(seed=seed,width=width,scale=scale,x=x,z=z,pieces=pieces))
 print('captured grids',len(grids),'graphs',len(graphs),flush=True)
base=args.output
for name,data in [('ps4-nether-grid195',grids),('ps4-nether-fortresses195',graphs)]: (base/(name+'.json.gz')).write_bytes(gzip.compress(json.dumps(data,separators=(',',':')).encode(),mtime=0))
