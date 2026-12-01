import ctypes as C,json
from pathlib import Path
from native_structure_villages import Villages
from native_module import P,I,U
class Grid(Villages):
 def __init__(self,eboot,libc):
  super().__init__(eboot,libc);m=self.m;worldvt=self.get(self.world);svt=self.get(self.settings)
  self.size=54;self.seed=0;source=self.buf(16);sourcetable=self.buf(0x50);self.put(source,0,sourcetable);self.put(self.world,0x218,source);self.put(self.world,0x1b8,self.rng)
  self.put(sourcetable,0x28,C.cast(self.cb(U,[P],lambda p:self.seed),P).value)
  worldgen=self.buf(16);gvt=self.buf(0x100);self.put(worldgen,0,gvt);self.put(self.world,0x1c8,worldgen);self.put(gvt,0xc8,C.cast(self.cb(I,[P],lambda p:self.size),P).value)
  self.put(svt,0x298,C.cast(self.cb(I,[P],lambda p:0),P).value)
  biomes=self.buf(16);bvt=self.buf(0x80);self.put(biomes,0,bvt);self.put(worldvt,0xc0,C.cast(self.cb(P,[P],lambda p:biomes),P).value);self.put(bvt,0x48,C.cast(self.cb(C.c_bool,[P,I,I,I,P],lambda *args:True),P).value)
  m.patch(0x6bba10,self.cb(I,[P,I,I,I,I],lambda *a:0))
  self.feature=self.buf(0x200);self.put(self.feature,0x28,self.world);self.put(self.feature,0xa4,22,I);self.put(self.feature,0xa8,7,I)
 def capture_grid(self,seed,size,lo=-45,hi=45):
  self.seed=seed;self.size=size;fn=self.m.function(0x7541b0,I,[P,I,I,I]);hits=[]
  for x in range(lo,hi+1):
   for z in range(lo,hi+1):
    if fn(self.feature,x,z,0)&255:hits.append([x,z])
  return dict(seed=seed,worldChunks=size,min=lo,max=hi,matches=hits)
