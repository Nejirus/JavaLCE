"""Isolated mcps4155 passive spawning routines; no game startup is executed.

World/chunk services, allocators, block skins, strings and decorators are synthetic.
Category initialization, chunk scan/hash/order, RNG candidate walks and biome
spawn-table construction run the original executable code.
"""
import argparse,ctypes as C,hashlib,json,re
from pathlib import Path
from native_module import Module
P=C.c_void_p;I=C.c_int;U=C.c_uint64

def setup(binary):
 assert hashlib.sha256(Path(binary).read_bytes()).hexdigest()=='4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224'
 m=Module(binary)
 keep=[]
 canary=U(0x155);keep.append(canary);m.w(0x11f8080,'Q',C.addressof(canary))
 libc=C.CDLL(None)
 for address,name in [(0xe8caf0,'memmove'),(0xe8cb20,'memset')]:m.patch(address,getattr(libc,name))
 m.trap_unbound()
 def alloc(n):
  obj=C.create_string_buffer(max(1,n));keep.append(obj);return C.addressof(obj)
 for address in [0xe8c980,0xe8c990]:m.patch(address,C.CFUNCTYPE(P,U)(alloc))
 for address in [0xe8c9a0,0xe8c9b0,0x9758d0,0x9758e0,0xa20930]:m.patch(address,C.CFUNCTYPE(None)(lambda:None))
 m.patch(0x53dc70,C.CFUNCTYPE(C.c_longlong)(lambda:2000))
 m.mem[0x3508d0:0x3508d0+5]=bytes.fromhex('31c031d2c3')
 # Original category initialization, without invoking game startup.
 m.w(0x124b2a8,'Q',alloc(9*8))
 m.function(0x40a070,None,[])()
 cats=[];category_pointers=[]
 for n in range(9):
  p=C.c_void_p.from_address(m.read(0x124b2a8,'Q')+n*8).value
  category_pointers.append(p);cats.append(dict(index=n,chunk_cap=I.from_address(p).value,world_cap=I.from_address(p+4).value,friendly=C.c_ubyte.from_address(p+16).value,animal=C.c_ubyte.from_address(p+17).value,single=C.c_ubyte.from_address(p+18).value,mask=hex(C.c_uint.from_address(p+20).value)))
 m.w(0x124b2b0,'I',0)
 return m,keep,alloc,cats,category_pointers

def chunk_vectors(binary):
 m,keep,alloc,cats,category_pointers=setup(binary)
 world=alloc(0x500);provider=alloc(0x10);vt=alloc(0xd00)
 C.c_void_p.from_address(provider).value=vt
 U.from_address(world).value=vt
 C.c_void_p.from_address(world+0x1c8).value=provider
 dimension=C.CFUNCTYPE(P,P)(lambda self:1);keep.append(dimension)
 C.c_void_p.from_address(vt+0xc0).value=C.cast(dimension,P).value
 haschunk=C.CFUNCTYPE(C.c_bool,P,I,I,C.c_bool)(lambda self,x,z,a:True);keep.append(haschunk)
 C.c_void_p.from_address(vt+0xb8).value=C.cast(haschunk,P).value
 spectator=C.CFUNCTYPE(C.c_bool,P)(lambda self:C.c_bool.from_address(self+0x200).value);keep.append(spectator)
 C.c_void_p.from_address(vt+0xc28).value=C.cast(spectator,P).value
 cases=[]
 for width,players in [(54,[(0,0,False)]),(54,[(0,0,False),(2,-3,False)]),(64,[(-32,-32,False)]),(192,[(3,5,False)]),(320,[(0,0,False),(5,5,True)])]:
  spawner=alloc(0xb8);m.function(0x410330,None,[P,I,P])(spawner,width,provider)
  array=alloc(len(players)*24)
  for index,(x,z,spec)in enumerate(players):
   p=alloc(0xd00);C.c_void_p.from_address(p).value=vt;C.c_double.from_address(p+0x88).value=x*16+.5;C.c_double.from_address(p+0x98).value=z*16+.5;C.c_bool.from_address(p+0x200).value=spec;C.c_void_p.from_address(array+index*24).value=p
  C.c_void_p.from_address(world+0x100).value=array;C.c_void_p.from_address(world+0x108).value=array+len(players)*24
  m.function(0x410660,I,[P,P,C.c_bool,C.c_bool,C.c_bool])(spawner,world,False,True,True)
  sentinel=C.c_void_p.from_address(spawner+8).value;p=C.c_void_p.from_address(sentinel).value;chunks=[]
  while p!=sentinel:
   chunks.append([I.from_address(p+16).value,I.from_address(p+20).value,C.c_ubyte.from_address(p+24).value]);p=C.c_void_p.from_address(p).value
  assert len(chunks)<1500
  cases.append(dict(world_chunks=width,players=players,chunks=chunks))
 # Capture the original random candidate stream with a missing biome entry.
 # World services are synthetic; scan order, budget, RNG and walk stay native.
 chunk=alloc(0x200);state=alloc(0x10);statevt=alloc(0x100)
 U.from_address(state).value=statevt
 notcube=C.CFUNCTYPE(C.c_bool,P)(lambda _:False);keep.append(notcube)
 U.from_address(statevt+0x80).value=C.cast(notcube,P).value
 getstate=C.CFUNCTYPE(P,P,P)(lambda *args:state);keep.append(getstate);U.from_address(vt+0x28).value=C.cast(getstate,P).value
 for addr in [0x3406f0,0x3517d0]:m.patch(addr,C.CFUNCTYPE(P,P,I,I)(lambda *args:chunk))
 m.patch(0x3547e0,C.CFUNCTYPE(I,P,P)(lambda *args:63))
 m.patch(0x34e630,C.CFUNCTYPE(I,P,I,I,P,P)(lambda *args:0))
 m.w(0x1219f80,'Q',1)
 rng=alloc(128);U.from_address(world+0x1b8).value=rng
 traces=[];positions=[]
 def choose(*args):
  pos=args[-1];positions.append(list((I*3).from_address(pos)));return None
 m.patch(0xa81810,C.CFUNCTYPE(P,P,P,P)(choose))
 U.from_address(m.read(0x124b2a8,'Q')).value=category_pointers[1];m.w(0x124b2b0,'I',1)
 for seed,players,width in [(0,[(0,0,False)],54),(12345,[(0,0,False),(2,-3,False)],64),(-23456,[(-26,25,False)],54)]:
  positions=[];spawner=alloc(0xb8);m.function(0x410330,None,[P,I,P])(spawner,width,provider)
  array=alloc(len(players)*24)
  for index,(x,z,spec)in enumerate(players):
   p=alloc(0xd00);U.from_address(p).value=vt;C.c_double.from_address(p+0x88).value=x*16+.5;C.c_double.from_address(p+0x98).value=z*16+.5;U.from_address(array+index*24).value=p
  U.from_address(world+0x100).value=array;U.from_address(world+0x108).value=array+len(players)*24
  m.function(0x49a5d0,None,[P,C.c_longlong])(rng,seed)
  m.function(0x410660,I,[P,P,C.c_bool,C.c_bool,C.c_bool])(spawner,world,False,True,True)
  traces.append(dict(seed=seed,players=players,world_chunks=width,positions=positions))
 return dict(categories=cats,cases=cases,traces=traces)

def biome_vectors(binary):
 m,keep,alloc,cats,category_pointers=setup(binary)
 block=alloc(0x100);vtable=alloc(0x300);C.c_void_p.from_address(block).value=vtable
 color=C.CFUNCTYPE(I,P,U)(lambda *args:0);keep.append(color);C.c_void_p.from_address(vtable+0x20).value=C.cast(color,P).value
 for addr in range(0x120b3d8,0x120c000,8):m.w(addr,'Q',block)
 for addr in [0x55c0c0,0x55c310]:m.patch(addr,C.CFUNCTYPE(I,P)(lambda _:0))
 state=C.CFUNCTYPE(P,P)(lambda _:block);keep.append(state);m.patch(0x55c310,state)
 C.c_void_p.from_address(vtable+0x140).value=C.cast(state,P).value
 m.patch(0x441c10,C.CFUNCTYPE(None)(lambda:None))
 m.patch(0xc17f00,C.CFUNCTYPE(P,P,P,U,U)(lambda out,*args:out))
 m.patch(0xdb2d0,C.CFUNCTYPE(None,P)(lambda _:None))
 rows=[]
 for name,fn,args in [('base',0xd83c0,[]),('forest',0x2b0230,[0]),('flower_forest',0x2b0230,[1]),('birch',0x2b0230,[2]),('roofed',0x2b0230,[3]),('plains',0x46dbd0,[0]),('savanna',0x1ced50,[]),('savanna_plateau',0x1ced50,[]),('jungle',0x32d210,[0]),('jungle_edge',0x32d210,[1]),('taiga',0x53e510,[0]),('mega_taiga',0x53e510,[1]),('desert',0x20b7f0,[]),('ice',0x2eabd0,[0]),('ice_spikes',0x2eabd0,[1]),('mushroom',0x421790,[]),('ocean',0x18eb60,[]),('mesa',0x1802e0,[0,0]),('beach',0xc5170,[]),('river',0x1cba20,[]),('swamp',0x538a80,[]),('hills',0x275820,[0]),('stone_beach',0x517800,[])]:
  biome=alloc(0x400);props=alloc(0x80);U.from_address(props+0x20).value=7;U.from_address(props+0x60).value=7
  if name=='savanna_plateau':C.c_float.from_address(props+0x28).value=1.5
  m.function(fn,None,[P,I]+[I]*len(args)+[P])(biome,1,*args,props)
  lists={}
  for cat,off in [('creature',0xb8),('ambient',0x178),('water',0xd8),('wolf',0x118),('chicken',0xf8),('mooshroom',0x138)]:
   begin=U.from_address(biome+off+8).value;end=U.from_address(biome+off+16).value;entries=[]
   for at in range(begin,end,8):
    p=U.from_address(at).value;entries.append(dict(type=hex(C.c_uint.from_address(p+12).value),weight=I.from_address(p+8).value,min=I.from_address(p+16).value,max=I.from_address(p+20).value))
   lists[cat]=entries
  rows.append(dict(biome=name,lists=lists))
 return rows

if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('binary',type=Path);p.add_argument('--output',type=Path,required=True);args=p.parse_args()
 result=chunk_vectors(args.binary);result['biomes']=biome_vectors(args.binary)
 result['repository']='Nejirus/mcps4155';result['revision']='95264b474a87a9eff55b2e0674a07c307a95f4d2'
 text=re.sub(r'\[\s+(-?\d+),\s+(-?\d+),\s+(-?\d+|true|false)\s+\]',lambda m:'['+', '.join(m.groups())+']',json.dumps(result,indent=2))
 args.output.write_text(text+'\n')
 print(json.dumps(dict(status='passed',chunk_cases=len(result['cases']),candidate_queries=sum(len(r['positions'])for r in result['traces']),biome_profiles=len(result['biomes']))))
