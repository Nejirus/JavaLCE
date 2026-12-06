"""Original NetherLevelSource base/surface/caves on synthetic chunk services."""
import sys,struct,ctypes as C,hashlib,json
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent))
from native_surfaces import SurfaceOracle,P,U,I,D
class Nether(SurfaceOracle):
 def __init__(self,executable,library):
  assert hashlib.sha256(Path(executable).read_bytes()).hexdigest()=="c6089834fe1372854eed8f9acf2cb307f7009aaeb32ee303ce5bf6a1160786c8"
  super().__init__(executable,library)
  self.patch(0x3df280,I,[P],lambda w:63)
  # Native globals referenced by NetherLevelSource fill/surface routines.
  self.patch(0x180080,None,[P,I,I,I,P],lambda p,x,y,z,state:self.w(self.buffer+2*((x*16+z)*128+y),'H',0 if not state else self.read(state+8,'I')))
  self.patch(0x180130,None,[P,I,P],lambda p,index,state:self.w(self.buffer+2*index,'H',0 if not state else self.read(state+8,'I')))
  self.game.w(0x1409f50,'Q',self.blocks[0])
  for addr,id in [(0x140b480,87),(0x140b260,7),(0x140ab40,13),(0x140b488,88),(0x140b578,115)]:self.game.w(addr,'Q',self.blocks[id])
 def generator(self,seed,width):
  g=self.alloc(512);self.w(g+0xc,'i',width);self.w(g+0x10,'Q',self.world)
  self.call(0x596c70,None,[P,U],[g+0x20,seed&0xffffffffffffffff])
  for off,count in [(0x50,16),(0x58,16),(0x60,8),(0x68,4),(0x70,4),(0x78,10),(0x80,16)]:
   n=self.alloc(24);self.call(0x52a0f0,None,[P,P,I],[n,g+0x20,count]);self.w(g+off,'Q',n)
  v=self.alloc(96);self.w(g,'Q',v);self.w(v+0x50,'Q',self.game.base+0x4b7630)
  return g
 def capture(self,seed,width,cx,cz):
  self.worldSeed=seed;g=self.generator(seed,width)
  density=self.call(0x4b7630,P,[P,P,I,I,I,I,I,I,I],[g,None,0,cx*4,0,cz*4,5,17,5])
  self.host.memset(self.buffer,0,65536)
  self.call(0x4b5e60,None,[P,I,I,P],[g,cx,cz,self.container]);base=bytes(self.output())
  self.call(0x596c70,None,[P,U],[g+0x20,(cx*341873128712+cz*132897987541)&0xffffffffffffffff])
  self.call(0x4b6c40,None,[P,I,I,P],[g,cx,cz,self.container]);surface=bytes(self.output())
  info=self.alloc(64);vt=self.alloc(64);self.w(info,'Q',vt);self.w(vt+0x28,'Q',self.callback(U,[P],lambda p:seed&0xffffffffffffffff));self.w(self.world+0x218,'Q',info)
  self.w(self.feature,'Q',self.game.base+0x127d748)
  self.call(0x3df5b0,None,[P,P,I,I,P],[self.feature,self.world,cx,cz,self.container]);carved=bytes(self.output())
  return {'caves':hashlib.sha256(carved).hexdigest(),'seed':seed,'width':width,'x':cx,'z':cz,'base':hashlib.sha256(base).hexdigest(),'surface':hashlib.sha256(surface).hexdigest()},base,surface,C.string_at(density,425*8)
if __name__=='__main__':
 import argparse,gzip
 parser=argparse.ArgumentParser(description='Run isolated PS4 1.95 Nether kernels; no module startup.')
 parser.add_argument('executable',type=Path);parser.add_argument('library',type=Path);parser.add_argument('output',type=Path);args=parser.parse_args()
 n=Nether(args.executable,args.library);cases=[]
 for seed in [0,1,-1,12345,-23456,82944867,110791,-9223372036854775808]:
  for width in [18,22,32,40]:
   for x,z in [(0,0),(1,-1),(-width//2,3),(width//2-1,width//2-1),(-width//2,-width//2),(2,width//2-1)]:
    case,*_=n.capture(seed,width,x,z);cases.append(case)
 args.output.write_bytes(gzip.compress(json.dumps(cases,separators=(',',':')).encode(),mtime=0));print('Native Nether chunks:',len(cases))
