"""Isolated original mansion/monument graphs; explicit zeroed allocator context."""
import os,ctypes as C,json,struct
from pathlib import Path
from native_module import Module,P,I,U
class Graphs:
 def __init__(self,eboot):
  self.m=Module(eboot);self.keep=[];m=self.m;lib=C.CDLL(None)
  for a,n in [(0xe6cfc0,'malloc'),(0xe6cfd0,'malloc'),(0xe6cfa0,'free'),(0xe6cfb0,'free'),(0xe6d0a0,'memmove'),(0xe6d0b0,'memset')]:m.patch(a,getattr(lib,n))
  lib.calloc.restype=P;lib.calloc.argtypes=[U,U]
  allocation=self.cb(P,[U],lambda n:lib.calloc(1,n))
  m.patch(0xe6cfc0,allocation);m.patch(0xe6cfd0,allocation)
  m.bind('Q3VBxCXhUHs',lib.memcpy);m.bind('+P6FRGH4LfA',lib.memmove)
  guard=self.buf(8);m.w(0x134bae8,'Q',guard)
  # Constructor defaults are overwritten by the original Random value-copy.
  m.patch(0x596c00,self.cb(None,[P],lambda p:None))
  self.directions=[]
  for i in range(6):
   p=self.buf(0x80);self.put(p,0x58,i,C.c_ubyte);self.put(p,8,i,I);self.put(p,0xc,[1,0,3,2,5,4][i],I);self.put(p,0x10,[-1,-1,2,0,1,3][i],I)
   for off,v in zip([0x5c,0x60,0x64],[(0,-1,0),(0,1,0),(0,0,-1),(0,0,1),(-1,0,0),(1,0,0)][i]):self.put(p,off,v,I)
   self.directions.append(p);m.w([0x1413bf0,0x1413bf8,0x1413ce0,0x1413ce8,0x1413cf0,0x1413cf8][i],'Q',p);m.w(0x1413d00+i*8,'Q',p)
  for i,d in enumerate([3,4,2,5]):m.w(0x1413d30+i*8,'Q',self.directions[d])
  m.w(0x1413c20,'Q',self.buf(8));m.w(0x1413e70,'B',1)
  for i,d in enumerate([2,5,3,4]):m.w(0x1413e50+8*i,'Q',self.directions[d])
  axes=[self.buf(64) for _ in range(3)]
  m.w(0x1413c10,'Q',axes[2])
  for i,p in enumerate(self.directions):self.put(p,0x40,axes[1 if i<2 else 2 if i<4 else 0])
  m.patch(0xe6cff0,self.cb(I,[P],lambda p:0 if self.get(p,0,C.c_ubyte) else 1))
  m.patch(0xe6d000,self.cb(None,[P],lambda p:self.put(p,0,1,C.c_ubyte)))
  for address,sign in [(0xe6ce10,1),(0xe6ce20,-1)]:
   def atomic(p,n,order,sign=sign):
    old=self.get(p,0,I);self.put(p,0,old+sign*n,I);return old
   m.patch(address,self.cb(I,[P,I,I],atomic))
  m.patch(0xe6ce30,self.cb(I,[P,I],lambda p,order:self.get(p,0,I)))
  def compare_exchange(p,expected,desired,*args):
   old=self.get(p,0,I)
   if old==self.get(expected,0,I):self.put(p,0,desired,I);return True
   self.put(expected,0,old,I);return False
  m.bind('0AgCOypbQ90',self.cb(C.c_bool,[P,P,I,I,I,I],compare_exchange))
  all_directions=self.buf(48)
  for i,p in enumerate(self.directions):self.put(all_directions,8*i,p)
  m.w(0x1413cc8,'Q',all_directions);m.w(0x1413cd0,'Q',all_directions+48)
  # Original module initializer 0x584024..0x584061: source/top/wing indices.
  for a,value in [(0x142db78,2),(0x142db7c,52),(0x142db80,25),(0x142db84,29)]:m.w(a,'i',value)
  self.rng=self.buf(24);m.trap_unbound()
 def cb(self,t,args,fn):
  def guarded(*values):
   try:return fn(*values)
   except BaseException as error:print("STRUCTURE CAPTURE SERVICE FAILED",str(error),flush=True);os._exit(92)
  f=C.CFUNCTYPE(t,*args)(guarded);self.keep.append(f);return f
 def buf(self,n):
  b=C.create_string_buffer(n);self.keep.append(b);return C.addressof(b)
 @staticmethod
 def put(p,off,v,t=U):t.from_address(p+off).value=v
 @staticmethod
 def get(p,off=0,t=U):return t.from_address(p+off).value
 def grid(self,p):
  width=self.get(p,0x10,I);height=self.get(p,0x14,I);cols=self.get(p)
  return [[self.get(self.get(self.get(cols+8*x)),4*z,I) for z in range(height)] for x in range(width)]
 def mansion(self,seed):
  m=self.m;m.function(0x596c70,None,[P,U])(self.rng,seed);grid=self.buf(0x60)
  m.function(0x79e450,None,[P,P])(grid,self.rng)
  return dict(seed=seed,base=self.grid(self.get(grid,0x18)),third=self.grid(self.get(grid,0x20)),rooms=[self.grid(self.get(self.get(grid,0x28),8*i)) for i in range(3)],source_after=m.function(0x5970e0,U,[P])(self.rng),grid_after=m.function(0x5970e0,U,[P])(grid))
 def outpost_offsets(self,seed):
  self.m.function(0x596c70,None,[P,U])(self.rng,seed);v=self.buf(40)
  self.m.function(0x532680,None,[P,P])(v,self.rng)
  return dict(seed=seed,offsets=[list((I*3).from_address(p)) for p in range(self.get(v,8),self.get(v,16),12)],after=C.c_int64(self.m.function(0x5970e0,U,[P])(self.rng)).value)
 def room_graph(self,seed):
  self.m.function(0x596c70,None,[P,U])(self.rng,seed);v=self.buf(0xb8)
  result=self.m.function(0x4dbd00,P,[P,P])(v,self.rng);rooms=[]
  for at in range(self.get(result,8),self.get(result,16),24):
   p=self.get(at);connections=[]
   for i in range(6):
    other=self.get(p,0x20+16*i);connections.append(self.get(other,0x10,I) if other else -1)
   rooms.append(dict(id=self.get(p,0x10,I),open=list(C.string_at(p+0x14,6)),connections=connections))
  return dict(seed=seed,rooms=rooms,after=C.c_int64(self.m.function(0x5970e0,U,[P])(self.rng)).value)
 def monument(self,seed):
  self.m.function(0x596c70,None,[P,U])(self.rng,seed);v=self.buf(0x200)
  self.m.function(0x4dac30,None,[P,P,I,I,P])(v,self.rng,-29,-29,self.directions[3])
  pieces=[]
  for at in range(self.get(v,0xa0),self.get(v,0xa8),8):
   piece=self.get(at);vt=self.get(piece);ti=self.get(vt,-8);name=C.string_at(self.get(ti,8)).decode();box=self.get(piece,8);direction=self.get(piece,0x10)
   pieces.append(dict(type=name,box=list((I*6).from_address(box)),direction=self.get(direction,8,I) if direction else -1))
  return dict(seed=seed,pieces=pieces,after=C.c_int64(self.m.function(0x5970e0,U,[P])(self.rng)).value)
