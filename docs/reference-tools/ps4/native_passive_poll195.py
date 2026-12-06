"""Isolated PS4 1.95 friendly-spawner recovery; explicit synthetic services, no game startup."""
import ctypes as C,sys,struct,json
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent))
from native_module import Module
P=C.c_void_p;I=C.c_int;U=C.c_uint64
import hashlib
assert hashlib.sha256(Path(sys.argv[1]).read_bytes()).hexdigest()=='c6089834fe1372854eed8f9acf2cb307f7009aaeb32ee303ce5bf6a1160786c8'
Path(sys.argv[2]).mkdir(parents=True,exist_ok=True)
m=Module(sys.argv[1]);keep=[]
def alloc(n):
 b=C.create_string_buffer(max(n,1));keep.append(b);return C.addressof(b)
def w(p,f,v):C.memmove(p,struct.pack('<'+f,v),struct.calcsize('<'+f))
def patch(a,r,args,fn):
 cb=C.CFUNCTYPE(r,*args)(fn);keep.append(cb);m.patch(a,cb)
def cb(r,args,fn):
 c=C.CFUNCTYPE(r,*args)(fn);keep.append(c);return C.cast(c,P).value
m.w(0x134bae8,'Q',alloc(8))
for a in [0xe6cfc0,0xe6cfd0]:patch(a,P,[U],alloc)
for a in [0xe6cfa0,0xe6cfb0,0xaff530,0xbe80b0,0xbe80c0,0xbe80a0]:patch(a,None,[],lambda:None)
patch(0x6c24e0,U,[],lambda:2000)
m.mem[0x4039f0:0x4039f5]=bytes.fromhex('31c031d2c3')
patch(0x680b0,None,[P,P,P],lambda out,entity,control:(w(out,'Q',entity),w(out+8,'Q',0))and None)
m.w(0x14195b8,'Q',0);m.trap_unbound()
world=alloc(0x500);provider=alloc(8);vt=alloc(0xf00);w(world,'Q',vt);w(provider,'Q',vt);w(world+0x1c8,'Q',provider)
w(vt+0xc0,'Q',cb(P,[P],lambda _:1))
w(vt+0x148,'Q',cb(C.c_bool,[P,I,I,C.c_bool],lambda *args:True))
w(vt+0xe58,'Q',cb(C.c_bool,[P],lambda player:C.c_bool.from_address(player+0x220).value))
cases=[]
for width,players in [(54,[(0,0,False)]),(54,[(0,0,False),(2,-3,False)]),(64,[(-32,-32,False)]),(192,[(3,5,False)]),(320,[(0,0,False),(5,5,True)])]:
 spawner=alloc(0xc0);m.function(0x4a3820,None,[P,I,P])(spawner,width,provider)
 a=alloc(len(players)*24)
 for i,(x,z,spec)in enumerate(players):
  p=alloc(0xf00);w(p,'Q',vt);w(p+0x170,'d',x*16+.5);w(p+0x180,'d',z*16+.5);w(p+0x220,'B',spec);w(a+i*24,'Q',p)
 w(world+0x100,'Q',a);w(world+0x108,'Q',a+len(players)*24)
 m.function(0x4a3ce0,I,[P,P,C.c_bool,C.c_bool,C.c_bool])(spawner,world,False,True,True)
 sentinel=C.c_void_p.from_address(spawner+8).value;p=C.c_void_p.from_address(sentinel).value;chunks=[]
 while p!=sentinel:
  chunks.append([I.from_address(p+16).value,I.from_address(p+20).value,C.c_ubyte.from_address(p+24).value]);p=C.c_void_p.from_address(p).value
 assert len(chunks)<1500
 cases.append(dict(world_chunks=width,players=players,chunks=chunks))
(Path(sys.argv[2])/'poll195.json').write_text(json.dumps(cases,indent=2)+'\n');print('Captured polling cases',len(cases))

# Replay the native candidate walk with a controlled Java-compatible RNG and no biome entry.
m.w(0x1413ca0,'Q',1);m.w(0x14195b0,'Q',alloc(19*8));m.w(0x14195b8,'Q',19);m.function(0x47c8b0,None,[])()
cats={C.c_void_p.from_address(m.read(0x14195b0,'Q')+i*8).value:i for i in range(19)}
patch(0x400fc0,I,[P,U,C.c_bool,I,P],lambda *args:0)
patch(0x404970,P,[P,I,I],lambda *args:0)
patch(0x3eeeb0,P,[P],lambda *args:provider)
patch(0x407380,I,[P,P],lambda *args:63)
stateobj=alloc(16);svt=alloc(0x100);w(stateobj,'Q',svt);w(svt+0x88,'Q',cb(C.c_bool,[P],lambda _:False));w(vt+0x38,'Q',cb(P,[P,P],lambda *args:stateobj))
state=0
positions=[]
def nextint(random,bound):
 global state
 while True:
  state=(state*25214903917+11)&((1<<48)-1);bits=state>>17
  if bound&(bound-1)==0:return bound*bits>>31
  value=bits%bound
  if bits-value+bound-1<(1<<31):return value
def choose(world,category,position):
 positions.append([cats[category],*struct.unpack('<3i',C.string_at(position,12))]);return 0
patch(0x593950,I,[P,I],nextint);patch(0xcf5e20,P,[P,P,P],choose);w(world+0x1b8,'Q',alloc(24))
traces=[]
for seed in [0,1171,-23456]:
 width=54;players=[(0,0,False)];a=alloc(24);p=alloc(0xf00);w(p,'Q',vt);w(p+0x170,'d',.5);w(p+0x180,'d',.5);w(a,'Q',p);w(world+0x100,'Q',a);w(world+0x108,'Q',a+24)
 spawner=alloc(0xc0);m.function(0x4a3820,None,[P,I,P])(spawner,width,provider);state=(seed^25214903917)&((1<<48)-1);positions=[]
 m.function(0x4a3ce0,I,[P,P,C.c_bool,C.c_bool,C.c_bool])(spawner,world,False,True,True)
 traces.append(dict(seed=seed,positions=positions.copy()))
(Path(sys.argv[2])/'candidates195.json').write_text(json.dumps(traces,separators=(',',':'))+'\n');print('Captured candidate queries',sum(len(t['positions'])for t in traces))
