import sys,ctypes as C,json
from pathlib import Path
from native_structure_villages import Villages
from native_module import P,I,U
class Scattered(Villages):
 def __init__(self,eboot,libc):
  super().__init__(eboot,libc);m=self.m
  m.patch(0xaf4a20,self.cb(P,[P],lambda p:0))
 def constructor(self,kind,seed,x,z):
  m=self.m;p=self.buf(0x400);m.function(0x596c70,None,[P,U])(self.rng,seed&((1<<64)-1))
  m.function({'desert':0x5e7dd0,'jungle':0x5eb7f0,'hut':0x5ee770,'igloo':0x5efc20}[kind],None,[P,P,P,I,I])(p,self.world,self.rng,x,z)
  self.last=p;b=self.get(p,8);d=self.get(p,0x10)
  return dict(kind=kind,seed=seed,x=x,z=z,box=list((I*6).from_address(b)),direction=self.get(d,8,I),basement=bool(self.get(p,0x190,C.c_ubyte)) if kind=='igloo' else False,sections=self.get(p,0x194,I) if kind=='igloo' else 0,after=C.c_int64(m.function(0x5970e0,U,[P])(self.rng)).value)
 def ground(self,kind,seed,profile,partial):
  self.constructor(kind,seed,-160,992);m=self.m;p=self.last;box=self.get(p,8);bounds=list((I*6).from_address(box));clip=self.buf(24)
  clipped=[bounds[0],0,bounds[2],bounds[0]+(3 if partial else bounds[3]-bounds[0]),255,bounds[5]]
  for i,n in enumerate(clipped):self.put(clip,4*i,n,I)
  worldgen=self.buf(16);vt=self.buf(0x100);self.put(worldgen,0,vt);self.put(vt,0x90,C.cast(self.cb(I,[P],lambda p:63),P).value);self.put(self.world,0x1c8,worldgen)
  calls=[0]
  def height(world,pos):
   calls[0]+=1;x=self.get(pos,0,I);z=self.get(pos,8,I);value=50 if profile==0 else 70 if profile==1 else 58+(x*13+z*7)%19
   return value<<32
  m.patch(0x3f7ca0,self.cb(U,[P,P],height))
  accepted=bool(m.function(0x5e7b80,I,[P,P,P,I,I])(p,self.world,clip,0,1)&255)
  return dict(kind=kind,seed=seed,profile=profile,clip=clipped,accepted=accepted,height=self.get(p,0xec,I),box=list((I*6).from_address(box)),queries=calls[0])
