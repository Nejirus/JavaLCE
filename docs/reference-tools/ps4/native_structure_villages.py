"""Run original mcps4 recursive village assembly with explicit template/terrain services."""
import ctypes as C, json
from pathlib import Path
from native_structure_graphs import Graphs
from native_module import Module,P,I,U
from nbt_input import read_nbt
ROOT=Path(__file__).resolve().parents[3]/'src/main/resources/assets/legacyconsole/worldgen/ps4'
class Villages(Graphs):
 def __init__(self,eboot,libc,query=lambda k,x,z:63 if k=='height' else 1):
  super().__init__(eboot);self.query=query;m=self.m
  self.native_lib=Module(libc)
  for nid in ["fL3O02ypZFE","Noj9PsJrsa8","QJ5xVfKkni0"]:m.bind(nid,P(self.native_lib.base+self.native_lib.exports[nid]))
  self.lib=C.CDLL(None);self.lib.calloc.argtypes=[U,U];self.lib.calloc.restype=P
  self.rotations=[]
  for i in range(4):
   p=self.buf(0x40);self.put(p,0x28,i,I);self.rotations.append(p);m.w(0x142f858+i*8,'Q',p);m.w(0x142f880+i*8,'Q',p)
  self.elements=json.loads((ROOT/'village-elements.json').read_text());self.pools=json.loads((ROOT/'village-pools.json').read_text())['pools'];self.assets={};self.ptr_elements={};self.element_ptrs={};self.pool_ptrs={}
  self.vt=self.buf(0x60);self.piece_vt=self.buf(0x60)
  self.put(self.piece_vt,0x50,C.cast(self.cb(P,[P],lambda p:self.get(p,8)),P).value)
  for off,ret,args,fn in [(8,P,[P,P,U,I,P],self.joints),(0x18,P,[P,U,I,P],self.box),(0x28,I,[P],lambda p:self.ptr_elements[p][1].get('projection',0)),(0x48,C.c_bool,[P],lambda p:bool(self.ptr_elements[p][1].get('template') or self.ptr_elements[p][1].get('kind')))]:
   self.put(self.vt,off,C.cast(self.cb(ret,args,fn),P).value)
  for key,data in self.elements.items():
   p=self.buf(0x100);self.put(p,0,self.vt);self.ptr_elements[p]=(key,data);self.element_ptrs[key]=p
   if data.get('template') and data['template'] not in self.assets:self.assets[data['template']]=read_nbt(ROOT/'templates'/(data['template']+'.nbt'))
  for data in self.pools:
   p=self.buf(0x80);values=[]
   for member in data['members']:values += [self.element_ptrs[member['element']]]*member['weight']
   a=self.alloc(max(8,len(values)*8))
   for i,value in enumerate(values):self.put(a,i*8,value)
   self.put(p,0x30,a);self.put(p,0x38,a+len(values)*8);self.put(p,0x40,a+len(values)*8)
   self.wstring(p+0x48,data['fallback']);self.pool_ptrs[data['name']]=p
  m.patch(0x3c1ff0,self.cb(P,[P,P],lambda r,s:self.pool_ptrs.get(self.string(s),0)))
  m.patch(0x6c9b80,self.cb(P,[P],lambda p:p+0x48));m.patch(0x6c9dd0,self.cb(C.c_bool,[P],lambda p:True))
  # World/preview constructor services. Original height averaging and assembly execute.
  self.gen=self.buf(16);gvt=self.buf(8);self.put(self.gen,0,gvt);self.preview=[0,0]
  def preview(g,x,z,p):self.preview[:]=[x,z]
  self.put(gvt,0,C.cast(self.cb(None,[P,I,I,P],preview),P).value)
  m.patch(0x180010,self.cb(None,[P,I,P,I],lambda *a:None));m.patch(0x180050,self.cb(None,[P],lambda p:None))
  m.patch(0x180290,self.cb(I,[P,I,I],lambda p,x,z:self.query('height',self.preview[0]*16+x,self.preview[1]*16+z)))
  self.settings=self.buf(0x20);svt=self.buf(0x300);self.put(self.settings,0,svt);self.put(svt,0x1c8,C.cast(self.cb(P,[P],lambda p:1),P).value)
  m.patch(0x3ed370,self.cb(P,[P],lambda p:self.settings));m.patch(0x3df280,self.cb(I,[P],lambda p:63))
  # Original 0x558ba0 executes against explicit biome identities/excluded vector.
  self.biomes={i:self.buf(16) for i in range(256)};self.world=self.buf(0x300);worldvt=self.buf(0x200);self.put(self.world,0,worldvt)
  self.put(worldvt,0xb8,C.cast(self.cb(P,[P,P],lambda world,pos:self.biomes[self.query('biome',self.get(pos,0,I),self.get(pos,8,I))]),P).value)
  self.excluded=self.buf(32);excluded=[3,34,131,162,48,49,0,24,44,45,42,43,46,47,13];a=self.buf(8*len(excluded))
  for i,id in enumerate(excluded):self.put(a,8*i,self.biomes[id])
  self.put(self.excluded,8,a);self.put(self.excluded,16,a+8*len(excluded))
  self.put_piece_callback=self.cb(None,[P,P,U,I,P,P,P,I],self.piece)
  m.patch(0x5567b0,self.cb(None,[P,P,U,I,P,I,P,P],lambda p,e,xy,z,r,d,settings,box:self.piece(p,e,xy,z,r,settings,box,d)));m.patch(0x754ce0,self.put_piece_callback)
  self.orient_states={}
  for d,p in enumerate(self.directions):
   state=self.buf(8);vt=self.buf(0x160);self.put(state,0,vt);prop=self.buf(0x20);pvt=self.buf(0x20);self.put(prop,0,pvt);self.put(prop,0x10,p)
   self.put(pvt,0x18,C.cast(self.cb(C.c_bool,[P,P],lambda *a:True),P).value)
   self.put(vt,0x150,C.cast(self.cb(P,[P,P],lambda a,b,prop=prop:prop),P).value);self.orient_states[d]=state
 def alloc(self,n):return self.lib.calloc(1,n)
 def wstring(self,p,s):
  raw=s.encode('utf-16le');a=self.buf(len(raw)+2);C.memmove(a,raw,len(raw));self.m.function(0x67840,P,[P,P,U])(p,a,len(raw)//2)
 def string(self,p):
  n=self.get(p,0x18);data=self.get(p,8) if self.get(p,0x20)>7 else p+8
  return C.string_at(data,n*2).decode('utf-16le')
 def rotation(self,p):return self.rotations.index(p)
 @staticmethod
 def unpack(xy,z):return [C.c_int(xy&0xffffffff).value,C.c_int(xy>>32).value,z]
 @staticmethod
 def rotate(p,r):
  x,y,z=p;return [(x,y,z),(-z,y,x),(-x,y,-z),(z,y,-x)][r]
 def box(self,element,xy,z,rotation):
  _,e=self.ptr_elements[element];pos=self.unpack(xy,z);r=self.rotation(rotation)
  size=self.assets[e['template']]['size'] if e.get('template') else [1,1,1]
  a=self.rotate((0,0,0),r);b=self.rotate([v-1 for v in size],r);out=self.alloc(24)
  for i in range(3):self.put(out,4*i,pos[i]+min(a[i],b[i]),I);self.put(out,4*(i+3),pos[i]+max(a[i],b[i]),I)
  return out
 def joints(self,out,element,xy,z,rotation):
  _,e=self.ptr_elements[element];pos=self.unpack(xy,z);r=self.rotation(rotation);joints=[]
  if e.get('kind'):joints=[([0,0,0],0,'minecraft:bottom','minecraft:empty')]
  elif e.get('template'):
   a=self.assets[e['template']]
   for block in a['blocks']:
    state=a['palette'][block['state']]
    if state['Name']!='minecraft:jigsaw':continue
    direction={'down':0,'up':1,'north':2,'south':3,'west':4,'east':5}[state['Properties'].get('orientation',state['Properties'].get('facing')).split('_')[0]]
    joints.append((block['pos'],direction,block['nbt']['attachement_type'],block['nbt']['target_pool']))
  a=self.alloc(max(8,len(joints)*0x70));self.put(out,8,a);self.put(out,0x10,a+len(joints)*0x70);self.put(out,0x18,a+len(joints)*0x70)
  for i,(p,d,attachment,pool) in enumerate(joints):
   q=a+i*0x70;p=self.rotate(p,r)
   for j in range(3):self.put(q,4*j,p[j]+pos[j],I)
   if d>1:d=[2,5,3,4][([2,5,3,4].index(d)+r)%4]
   self.put(q,0x10,self.orient_states[d]);self.wstring(q+0x20,attachment);self.wstring(q+0x48,pool)
  return out
 def piece(self,p,element,xy,z,rotation,settings,box,depth):
  self.put(p,0,self.piece_vt);copied=self.alloc(24);C.memmove(copied,box,24);self.put(p,8,copied);self.put(p,0x30,element);self.put(p,0x38,xy);self.put(p,0x40,z,I);self.put(p,0x48,rotation);self.put(p,0x88,0,I)
 def capture(self,seed,cx,cz,category=0):
  m=self.m
  # Original uniform draws feed the recovered LargeFeature seed expression.

  # The following single LCG step is its discarded unbounded integer draw.
  m.function(0x596c70,None,[P,U])(self.rng,seed&((1<<64)-1));a=m.function(0x5970e0,U,[P])(self.rng);b=m.function(0x5970e0,U,[P])(self.rng)
  m.function(0x596c70,None,[P,U])(self.rng,((cx*a)^(cz*b)^seed)&((1<<64)-1))
  state=self.get(self.rng);self.put(self.rng,0,(state*0x5deece66d+11)&((1<<48)-1))
  pieces=self.buf(32);origin=(cx*16+8)&0xffffffff
  m.function(0x754540,None,[P,P,U,I,P,P,P,I,P,I,P])(self.world,self.gen,origin,cz*16+8,pieces,self.rng,1,category,0,1,self.excluded)
  result=[]
  for at in range(self.get(pieces,8),self.get(pieces,16),8):
   p=self.get(at);element=self.get(p,0x30);xy=self.get(p,0x38);z=self.get(p,0x40,I);box=self.get(p,8)
   result.append(dict(element=self.ptr_elements[element][0],template=self.ptr_elements[element][1].get('template',''),position=self.unpack(xy,z),rotation=self.rotation(self.get(p,0x48)),box=list((I*6).from_address(box))))
  return dict(seed=seed,chunk=[cx,cz],pieces=result,after=C.c_int64(m.function(0x5970e0,U,[P])(self.rng)).value)
