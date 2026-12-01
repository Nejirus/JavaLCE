"""PS4 1.55 geometry-only harness; game initialization and block placement are not run."""
import ctypes as C
import hashlib,json,os,collections
from pathlib import Path
import sys
from native_module import Module,I,U,P

class Geometry:
 def __init__(self,binary):
  assert hashlib.sha256(Path(binary).read_bytes()).hexdigest()=='4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224'
  self.m=Module(binary);self.keep=[];self.width=54;self.world_seed=0;self.biome=2;self.case=None
  m=self.m;libc=C.CDLL(None)
  for addr,name in [(0xe8c980,'malloc'),(0xe8c9b0,'free'),(0xe8caf0,'memmove'),(0xe8cb20,'memset')]:m.patch(addr,getattr(libc,name))
  canary=U(0x155);self.keep.append(canary);m.w(0x11f8080,'Q',C.addressof(canary))
  axes=[self.buf(16) for _ in range(3)];m.w(0x1230438,'Q',axes[2])
  directions=[self.buf(0x60) for _ in range(6)]
  for i,p in enumerate(directions):
   self.put(p,8,i,I);self.put(p,0x40,axes[1 if i<2 else 2 if i<4 else 0]);m.w(0x1230330+8*i,'Q',p)
  m.w(0x12304b8,'Q',self.buf(8))
  for i,d in enumerate([2,5,3,4]):m.w(0x1230500+8*i,'Q',directions[d])
  m.w(0x1230520,'B',1)
  for address in [0x12234b0,0x12234b8,0x1227a00,0x1227a08,0x1227a10,0x1227a18]:m.w(address,'Q',self.buf(0x40))
  self.world=self.buf(0x300);data=self.buf(0x300);source=self.buf(0x80)
  self.vtable(self.world,{0x58:self.cb(P,[P],lambda self_:source)})
  self.vtable(source,{0x18:self.cb(P,[P,P,P],lambda *args:None),0x48:self.cb(C.c_bool,[P,I,I,I,P],self.viable),0x10:self.cb(P,[P,P],lambda *args:0x1000+self.biome)})
  self.vtable(data,{0x260:self.cb(I,[P],lambda *args:self.width),0x28:self.cb(U,[P],lambda *args:self.world_seed),0xc8:self.cb(I,[P],lambda *args:self.width)})
  self.put(self.world,0x218,data);self.put(self.world,0x1c8,data);self.put(self.world,0x1b8,self.buf(128))
  m.patch(0x33e950,self.cb(P,[P],lambda *args:data));m.patch(0x7eabc0,self.cb(P,[P],lambda *args:None))
  # Geometry construction only uses RTTI to count roads. Palette lookup above is uniform plains.
  road=m.base+0x118e3c8
  m.patch(0xe8cb00,self.cb(P,[P,P,P,I],lambda obj,*args:obj if obj and self.get(obj)==road else None))
  allowed=self.buf(56)
  for i,id in enumerate([2,17,21,22,6,12,30]):self.put(allowed,8*i,0x1000+id)
  m.w(0x1267748,'Q',allowed);m.w(0x1267750,'Q',allowed+56)
  m.trap_unbound()
  self.rng=self.buf(128)
  self.set_seed=m.function(0x49a5d0,None,[P,U]);self.next_long=m.function(0x49a8f0,U,[P]);self.next_int=m.function(0x49a800,I,[P])
  self.types={0x118e250:'Start',0x118e3c8:'Path',0x118e540:'House4Garden',0x118e6b8:'Church',0x118e830:'House1',0x118e9a8:'WoodHut',0x118eb20:'Hall',0x118ec98:'House3',0x118ee10:'House2',0x118ef88:'Field2',0x118f100:'Field1',0x118f278:'Torch'}
 def buf(self,size):
  b=C.create_string_buffer(size);self.keep.append(b);return C.addressof(b)
 @staticmethod
 def put(p,off,value,typ=U):typ.from_address(p+off).value=value
 @staticmethod
 def get(p,off=0,typ=U):return typ.from_address(p+off).value
 def cb(self,ret,args,fn):
  f=C.CFUNCTYPE(ret,*args)(fn);self.keep.append(f);return f
 def vtable(self,p,entries):
  v=self.buf(0x300);self.put(p,0,v)
  for offset,f in entries.items():self.put(v,offset,C.cast(f,P).value)
 def viable(self,source,x,z,radius,allowed):
  if self.case is None:return True
  c=self.case;qx,qz,qw=c['qx'],c['qz'],c['qw']
  x0,x1=((x-radius)>>2)-qx,((x+radius)>>2)-qx
  z0,z1=((z-radius)>>2)-qz,((z+radius)>>2)-qz
  if not (0<=x0<=x1<qw and 0<=z0<=z1<qw):
   print('Biome query outside supplied fixture',x,z,radius,flush=True);os._exit(93)
  return all(c['quarts'][qj*qw+qi] in [1,2,35,5] for qj in range(z0,z1+1) for qi in range(x0,x1+1))
 def seed_for_chunk(self,c):
  if 'rawSeed' in c:self.set_seed(self.rng,c['rawSeed']);return
  self.set_seed(self.rng,c['worldSeed']);a=self.next_long(self.rng);b=self.next_long(self.rng)
  self.set_seed(self.rng,(a*c['x'])^(b*c['z'])^c['worldSeed']);self.next_int(self.rng)
 def piece(self,p):
  box=self.get(p,8);direction=self.get(p,0x10)
  return dict(type=self.types.get(self.get(p)-self.m.base,'temple'),box=list((I*6).from_address(box)),direction=self.get(direction,8,I) if direction else -1,depth=self.get(p,0x28,I))
 def village(self,c):
  self.width=c['width'];self.case=c if 'quarts' in c else None;self.seed_for_chunk(c);start=self.buf(0x80)
  self.m.function(0x59f240,None,[P,P,P,I,I,I,I])(start,self.world,self.rng,c['x'],c['z'],0,self.width*16)
  return [self.piece(self.get(address)) for address in range(self.get(start,0x10),self.get(start,0x18),8)]
 def temple(self,c,kind):
  self.seed_for_chunk(c);piece=self.buf(0x140)
  self.m.function({'desert':0x4c4ef0,'jungle':0x4c8690,'swamp':0x4cbb90}[kind],None,[P,P,I,I])(piece,self.rng,c['x']*16,c['z']*16)
  return self.piece(piece)
 def candidates(self,seed,width,kind):
  self.world_seed=seed;self.width=width;self.case=None;feature=self.buf(0xc0);self.put(feature,0x28,self.world)
  distance,gap=(0x9c,0xa0) if kind=='village' else (0xb8,0xbc)
  self.put(feature,distance,32,I);self.put(feature,gap,8,I)
  test=self.m.function(0x59efe0 if kind=='village' else 0x49c740,C.c_bool,[P,I,I,C.c_bool]);half=width//2
  return [[x,z] for x in range(-half,half) for z in range(-half,half) if test(feature,x,z,False)]

if __name__=='__main__':
 geometry=Geometry(sys.argv[1]);inputs=Path(sys.argv[2]);cases=json.loads(inputs.read_text())
 failures=[];pieces=0
 for c in cases:
  native=geometry.village(c);pieces+=len(native)
  if native!=c['java']:
   failure={k:c[k] for k in ['worldSeed','width','scale','x','z']}
   failure.update(native=native,java=c['java']);failures.append(failure)
 temples_path=inputs.with_name('temples.json')
 temples=json.loads(temples_path.read_text()) if temples_path.exists() else []
 temple_failures=[]
 for c in temples:
  native=geometry.temple(c,c['kind'])
  if native!=c['java']:temple_failures.append(dict(case=c,native=native))
 output=dict(village_cases=len(cases),village_pieces=pieces,village_failures=failures,
             temple_cases=len(temples),temple_types=dict(collections.Counter(c['kind'] for c in temples)),
             temple_directions=dict(collections.Counter(c['java']['direction'] for c in temples)),
             temple_failures=temple_failures,inputs_sha256=hashlib.sha256(inputs.read_bytes()).hexdigest(),
             temples_sha256=hashlib.sha256(temples_path.read_bytes()).hexdigest() if temples else None)
 if len(sys.argv)>4:
  grids=[]
  for width in [54,64,192,320]:
   for seed in [0,12345,-23456,82944867]:
    for kind in ['village','temple']:
     grids.append(dict(seed=seed,width=width,kind=kind,hits=geometry.candidates(seed,width,kind)))
  Path(sys.argv[4]).write_text(json.dumps(dict(executable_sha256='4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224',biomes='uniform eligible biomes; before village piece validity checks',cases=grids),separators=(',',':'))+'\n')
  output['candidate_grids']=len(grids)
 Path(sys.argv[3]).write_text(json.dumps(output,indent=2)+'\n')
 print(json.dumps({k:v for k,v in output.items() if k not in ['village_failures','temple_failures']}))
 if failures or temple_failures:
  print('Differences recorded in',sys.argv[3]);sys.exit(1)
