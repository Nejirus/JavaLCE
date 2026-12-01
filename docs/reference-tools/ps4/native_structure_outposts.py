"""Original outpost ground decisions with controlled height/fluid/template services."""
import ctypes as C
from native_module import P,I,U
from native_structure_graphs import Graphs
class Outposts(Graphs):
 def outpost_ground(self,heights,accessory,wet):
  m=self.m;piece=self.buf(0xe8);box=self.buf(24);vt=self.buf(0x100);world=self.buf(0x300);worldvt=self.buf(0x200);gen=self.buf(0x100);gvt=self.buf(16);settings=self.buf(0x300);svt=self.buf(0x300);template=self.buf(0xb0)
  self.put(piece,0,vt);self.put(piece,8,box);self.put(piece,0x30,template);self.put(piece,0xe0,gen);self.put(piece,0xd8,accessory,C.c_bool)
  for i,n in enumerate([0,90,0,14,110,14]):self.put(box,4*i,n,I)
  self.put(world,0,worldvt);self.put(gen,0,gvt);self.put(settings,0,svt)
  self.put(vt,0x50,C.cast(self.cb(P,[P],lambda p:box),P).value)
  self.put(gvt,0,C.cast(self.cb(None,[P,I,I,P],lambda *a:None),P).value)
  samples=[(7,7),(14,7),(7,14),(0,7),(7,0)]
  count=[0];fluid_count=[0]
  def height(*args):
   at=count[0];count[0]+=1;return heights[at]
  m.patch(0x180290,self.cb(I,[P,I,I],height));m.patch(0x180010,self.cb(None,[P,I,P,I],lambda *a:None));m.patch(0x180050,self.cb(None,[P],lambda p:None))
  m.patch(0x1fe2d0,self.cb(I,[P],lambda p:63));m.patch(0x3ed370,self.cb(P,[P],lambda p:settings));self.put(svt,0x1c8,C.cast(self.cb(P,[P],lambda p:1),P).value)
  fluid=self.buf(8);fvt=self.buf(0x30);state=self.buf(8);statevt=self.buf(8);self.put(fluid,0,fvt);self.put(state,0,statevt)
  self.put(statevt,0,C.cast(self.cb(P,[P],lambda p:fluid),P).value)
  def is_wet(p):
   i=fluid_count[0];fluid_count[0]+=1;return bool(wet&(1<<i))
  fluid_probes=[]
  def state_at(world,pos):
   fluid_probes.append(tuple((I*3).from_address(pos)));return state
  self.put(fvt,0x10,C.cast(self.cb(C.c_bool,[P],is_wet),P).value);self.put(worldvt,0x108,C.cast(self.cb(P,[P,P],state_at),P).value)
  m.patch(0x6c2f50,self.cb(None,[I,P],lambda *a:None));m.patch(0x6d6d50,self.cb(I,[P,P,P,P],lambda *a:1));m.patch(0x6c3730,self.cb(U,[P],lambda p:20<<32|15))
  accepted=bool(m.function(0x532d70,I,[P,P,P,P,P])(piece,world,self.rng,0,0)&255)
  assert fluid_probes==[(x,89,z) for x,z in samples[:len(fluid_probes)]]
  return dict(heights=heights,accessory=accessory,wet=wet,accepted=accepted,y=self.get(box,4,I),height_calls=count[0],fluid_calls=fluid_count[0])
