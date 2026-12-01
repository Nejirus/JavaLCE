import ctypes as C,json
from pathlib import Path
from native_structure_scattered import Scattered
from native_module import P,I,U
class Igloos(Scattered):
 def __init__(self,eboot,libc):
  super().__init__(eboot,libc);m=self.m
  m.patch(0xe6cfa0,self.cb(None,[P],lambda p:None));m.patch(0xe6cfb0,self.cb(None,[P],lambda p:None))
  for i,a in enumerate([0x14194d0,0x14194d8,0x14194e0]):
   p=self.buf(64);self.put(p,0x28,i,I);m.w(a,'Q',p)
  worldgen=self.buf(16);vt=self.buf(0x100);self.put(worldgen,0,vt);self.put(vt,0x90,C.cast(self.cb(I,[P],lambda p:63),P).value);self.put(self.world,0x1c8,worldgen)
  self.height=70;m.patch(0x3f7ca0,self.cb(U,[P,P],lambda world,pos:self.height<<32))
  m.patch(0xc34710,self.cb(P,[],lambda:1));m.patch(0xc80600,self.cb(P,[P],lambda p:1));m.patch(0x6bd1e0,self.cb(P,[P,I],lambda p,id:id+1))
  self.placements=[]
  def place(asset,world,pos,settings):
   self.placements.append(dict(template=asset-1,position=list((I*3).from_address(pos)),rotation=self.get(self.get(settings,0x10),0x28,I),mirror=self.get(self.get(settings,8),0x28,I)));return True
  m.patch(0x6c5060,self.cb(C.c_bool,[P,P,P,P],place))
  def markers(out,*args):
   sentinel=self.alloc(80);self.put(sentinel,0,sentinel);self.put(sentinel,8,sentinel);self.put(out,8,sentinel);self.put(out,0x10,0);return out
  m.patch(0x6c50e0,self.cb(P,[P,P,P,P],markers))
 def capture_igloo(self,seed,height):
  self.height=height;self.placements=[];m=self.m;p=self.buf(0x400);m.function(0x596c70,None,[P,U])(self.rng,seed&((1<<64)-1));m.function(0x5efc20,None,[P,P,P,I,I])(p,self.world,self.rng,-160,992)
  basement=bool(self.get(p,0x190,C.c_ubyte));self.put(p,0x190,1,C.c_ubyte);clip=self.buf(24)
  for i,n in enumerate([-10000,0,-10000,10000,255,10000]):self.put(clip,4*i,n,I)
  ok=m.function(0x5efe40,I,[P,P,P,P])(p,self.world,self.rng,clip)
  return dict(seed=seed,height=height,basement=basement,sections=self.get(p,0x194,I),placements=self.placements,ok=bool(ok&255))
