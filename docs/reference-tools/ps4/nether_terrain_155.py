"""Original executable kernels; world services and feature callbacks are synthetic. No game startup.

Usage: python nether_terrain_155.py /path/to/eboot.bin /path/to/output-directory
"""
import ctypes as C,struct,sys,math,hashlib,json,gzip
from pathlib import Path
import argparse
parser=argparse.ArgumentParser(description='Run isolated mcps4155 Nether reference routines, without game startup.')
parser.add_argument('binary',type=Path);parser.add_argument('output',type=Path)
args=parser.parse_args();args.output.mkdir(parents=True,exist_ok=True)
PROJECT=Path(__file__).resolve().parents[3]
assert __import__('hashlib').sha256(args.binary.read_bytes()).hexdigest()=='4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224'
from native_module import Module,P,U,I,D
m=Module(str(args.binary));keep=[]
def alloc(n):
 b=C.create_string_buffer(max(1,n));keep.append(b);return C.addressof(b)
def put(p,o,v,t=U):t.from_address(p+o).value=v
def cb(addr,ret,args,f):m.patch(addr,C.CFUNCTYPE(ret,*args)(f))
libc=C.CDLL(None)
for a,n in [(0xe8caf0,'memmove'),(0xe8cb20,'memset')]:m.patch(a,getattr(libc,n))
for a in [0xe8c980,0xe8c990]:cb(a,P,[U],alloc)
for a in [0xe8c9a0,0xe8c9b0,0xa20930]:cb(a,None,[],lambda:None)
can=U(0x155);keep.append(can);m.w(0x11f8080,'Q',C.addressof(can))
cb(0xe8cdc0,D,[D],math.cos)
cb(0x3402a0,I,[P],lambda w:63)
blocks={};states={};ids={};air=alloc(8);solid=alloc(8);m.w(0x1248980,'Q',air)
vt=alloc(0x160)
f=C.CFUNCTYPE(P,P)(lambda s:U.from_address(s+8).value);keep.append(f);put(vt,0x158,C.cast(f,P).value)
f=C.CFUNCTYPE(P,P)(lambda s:U.from_address(s+16).value);keep.append(f);put(vt,0,C.cast(f,P).value)
for id,g in [(0,0x120b3d0),(2,0x120b3e0),(3,0x120b3e8),(10,0x120b420),(7,0x120b408),(11,0x120b428),(13,0x120b438),(87,0x120b6e8),(88,0x120b6f0),(115,0x120b7e8)]:
 block=alloc(0x100);put(block,0x78,air if id==0 else solid);state=alloc(24);put(state,0,vt);put(state,8,block);put(state,16,air if id==0 else solid);blocks[block]=state;states[id]=state;ids[state]=id;m.w(g,'Q',block)
cb(0x55c310,P,[P],lambda b:blocks[b])
buffer=bytearray(32768)
def setindex(_,i,s):buffer[i]=0 if not s else ids[s]
def setxyz(_,x,y,z,s):setindex(_,x*2048+z*128+y,s)
cb(0x91000,None,[P,I,P],setindex);cb(0x90f60,None,[P,I,I,I,P],setxyz)
cb(0x90f30,P,[P,I],lambda _,i:states[buffer[i]])
cb(0x90ed0,P,[P,I,I,I],lambda _,x,y,z:states[buffer[x*2048+z*128+y]])
sine=gzip.decompress(Path(PROJECT/'src/main/resources/assets/legacyconsole/worldgen/ps4-sine.f32.gz').read_bytes());sp=alloc(len(sine));C.memmove(sp,sine,len(sine));m.w(0x124c860,'Q',sp)
currentSeed=0
cb(0x350790,U,[P],lambda w:currentSeed&((1<<64)-1))
cave=alloc(0x40);put(cave,0,m.base+0x1146770);put(cave,8,8,I)
carve=m.function(0x3324e0,None,[P,P,I,I,P])
m.trap_unbound()
setseed=m.function(0x49a5d0,None,[P,U]);ctor=m.function(0x45e670,None,[P,P,I]);get=m.function(0x2d7970,P,[P,P,I,I,I,I,I,I,I]);prepare=m.function(0x2d6a10,None,[P,I,I,P]);surface=m.function(0x2d6fe0,None,[P,I,I,P])
outputs=[]
cases=[(s,w,x,z) for s in [0,1,-1,12345,-23456,82944867,110791,-9223372036854775808] for w in [18,22,32,40] for x,z in [(0,0),(1,-1),(-w//2,3),(w//2-1,w//2-1),(-w//2,-w//2),(2,w//2-1)]]
for seed,width,cx,cz in cases:
 obj=alloc(0x200);put(obj,0xc,width,I);put(obj,0x10,alloc(0x400));rng=obj+0x20;setseed(rng,seed)
 for off,n in [(0x50,16),(0x58,16),(0x60,8),(0x68,4),(0x70,4),(0x78,10),(0x80,16)]:
  noise=alloc(24);ctor(noise,rng,n);put(obj,off,noise)
 v=alloc(0x60);put(obj,0,v);put(v,0x50,m.base+0x2d7970)
 p=get(obj,None,0,cx*4,0,cz*4,5,17,5);density=C.string_at(p,425*8)
 buffer=bytearray(32768);prepare(obj,cx,cz,1);base=bytes(buffer)
 setseed(rng,(cx*341873128712+cz*132897987541)&((1<<64)-1));surface(obj,cx,cz,1)
 currentSeed=seed;surfaceBytes=bytes(buffer);carve(cave,1,cx,cz,1);carved=bytes(buffer);Path(str(args.output)+'/'+f'{seed}_{width}_{cx}_{cz}'+'.caves').write_bytes(carved);buffer=surfaceBytes
 name=f'{seed}_{width}_{cx}_{cz}';Path(str(args.output)+'/'+name+'.density').write_bytes(density);Path(str(args.output)+'/'+name+'.base').write_bytes(base);Path(str(args.output)+'/'+name+'.surface').write_bytes(buffer)
 outputs.append(dict(seed=seed,width=width,x=cx,z=cz,name=name,base=hashlib.sha256(base).hexdigest(),surface=hashlib.sha256(buffer).hexdigest(),caves=hashlib.sha256(carved).hexdigest()))
 if len(outputs)%32==0:print('Native chunks:',len(outputs),flush=True)
(args.output/'terrain-cases.json').write_text(json.dumps(outputs,indent=2)+'\n')
