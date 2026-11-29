from pathlib import Path
import sys,struct,bisect,json,numpy as np
sys.path.insert(0,str(Path(__file__).resolve().parent))
from native_module import Module
import argparse
p=argparse.ArgumentParser();p.add_argument('--eboot',type=Path,required=True);p.add_argument('--functions',type=Path,required=True);args=p.parse_args()
m=Module(args.eboot);b=m.mem[:];fs=json.loads(args.functions.read_text())
def refs(v):
 out=[];at=0;key=struct.pack('<I',v)
 while True:
  at=b.find(key,at)
  if at<0:break
  if at<0xe80000:out.append(hex(fs[bisect.bisect_right(fs,at)-1]))
  at+=4
 for align in range(4):
  count=(min(len(b),0xe80000)-align)//4
  vals=np.frombuffer(b,dtype='<i4',count=count,offset=align)
  indices=np.nonzero(vals.astype(np.int64)+np.arange(count,dtype=np.int64)*4+align+4==v)[0]
  for i in indices:out.append(hex(fs[bisect.bisect_right(fs,int(i)*4+align)-1]))
 at=0;key=struct.pack('<Q',m.base+v)
 while True:
  at=b.find(key,at)
  if at<0:break
  if at<0xe80000:out.append(hex(fs[bisect.bisect_right(fs,at)-1]))
  at+=1
 return sorted(set(out))
for name in ['11IslandLayer','14BiomeInitLayer','11BiomeSource','20OverworldLevelSource','20FiniteBiomeSource','12FiniteLayer','15WorldGenSettings']:
 p=b.find(name.encode()+b'\0')
 if p<0:continue
 at=b.find(struct.pack('<Q',m.base+p));ti=at-8;vt=b.find(struct.pack('<Q',m.base+ti))+8
 print(name,'string',hex(p),'vtable',hex(vt),'ctors',refs(vt)+refs(vt-16),'methods',[hex(struct.unpack_from('<Q',b,vt+i*8)[0]-m.base)for i in range(6 if name.endswith("Layer") else 10)])
