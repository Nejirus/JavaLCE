"""Original village candidate/biome gate and complete-start validity on explicit biome queries."""
import ctypes as C
from native_module import P,I
from native_structure_grid import Grid
class Eligibility(Grid):
 def __init__(self,eboot,libc,query):
  super().__init__(eboot,libc);self.query=query;m=self.m
  source=self.buf(0x100);svt=self.buf(0x100);layer=self.buf(0x40);lvt=self.buf(0x40);self.put(source,0,svt);self.put(source,8,layer);self.put(layer,0,lvt)
  def region(p,x,z,w,h):
   result=self.buf(w*h*4)
   for dz in range(h):
    for dx in range(w):self.put(result,4*(dx+dz*w),self.query('quart',x+dx,z+dz),I)
   return result
  self.put(lvt,0x20,C.cast(self.cb(P,[P,I,I,I,I],region),P).value);self.put(svt,0x48,m.base+0x8e050);self.put(self.get(self.world),0xc0,C.cast(self.cb(P,[P],lambda p:source),P).value)
  m.patch(0x3796f0,self.cb(None,[],lambda:None))
  for i,p in self.biomes.items():m.w(0x1409fc0+8*i,'Q',p)
  allowed=self.buf(32);values=[1,129,35,12,5,19,30,31,2];a=self.buf(len(values)*8)
  for i,id in enumerate(values):self.put(a,8*i,self.biomes[id])
  self.put(allowed,8,a);self.put(allowed,16,a+8*len(values));C.memmove(m.base+0x1434140,C.string_at(allowed,32),32)
 def can_start(self,seed,size,x,z):
  self.seed=seed;self.size=size
  return bool(self.m.function(0x7541b0,I,[P,I,I,I])(self.feature,x,z,0)&255)
 def valid(self,pieces,width):
  bounds=[min(p['box'][i] for p in pieces) for i in range(3)]+[max(p['box'][i] for p in pieces) for i in range(3)];box=self.buf(24)
  for i,v in enumerate(bounds):self.put(box,4*i,v,I)
  start=self.buf(0x60);self.put(start,0x28,box);self.put(start,0x39,len(pieces)>1,C.c_ubyte);self.put(start,0x3c,width,I)
  return bool(self.m.function(0x754c40,I,[P])(start)&255)
