"""Read LCE Iggy display lists; source matrices/bounds are returned in source pixels."""
import struct,zlib,json
from pathlib import Path
class Bits:
 def __init__(self,b):self.b=b;self.i=0
 def u(self,n):
  v=0
  for _ in range(n):v=(v<<1)|((self.b[self.i//8]>>(7-self.i%8))&1);self.i+=1
  return v
 def s(self,n):
  v=self.u(n);return v-(1<<n) if v>>(n-1) else v
 def aligned(self):return (self.i+7)//8

def tags(b,start=0):
 while start+2<=len(b):
  v=struct.unpack_from('<H',b,start)[0];start+=2;t=v>>6;n=v&63
  if n==63:n=struct.unpack_from('<I',b,start)[0];start+=4
  yield t,b[start:start+n];start+=n
  if t==0:break

def swf(p):
 b=Path(p).read_bytes();b=zlib.decompress(b[8:]) if b[:3]==b'CWS' else b[8:];r=Bits(b);n=r.u(5);rect=[r.s(n) for _ in range(4)];return dict(rect=rect,tags=list(tags(b,r.aligned()+4)))

def string(b,i):j=b.index(0,i);return b[i:j].decode(),j+1

def matrix(b,i):
 a=Bits(b[i:]);sx=sy=1.;r0=r1=0.
 if a.u(1):n=a.u(5);sx=a.s(n)/65536;sy=a.s(n)/65536
 if a.u(1):n=a.u(5);r0=a.s(n)/65536;r1=a.s(n)/65536
 n=a.u(5);tx=a.s(n)/20 if n else 0;ty=a.s(n)/20 if n else 0
 return [sx,r0,r1,sy,tx,ty],i+a.aligned()

def rect(b,i):
 a=Bits(b[i:]);n=a.u(5);r=[a.s(n)/20 for _ in range(4)];return r,i+a.aligned()

def place(t,b):
 if t not in (26,70):return
 f=b[0];f2=b[1] if t==70 else 0;i=4 if t==70 else 3;d={'depth':struct.unpack_from('<H',b,2 if t==70 else 1)[0]}
 # LCE's Iggy SWFs omit ClassName for image references; HasClassName still carries it.
 if f2&8:d['class'],i=string(b,i)
 if f&2:d['id']=struct.unpack_from('<H',b,i)[0];i+=2
 if f&4:d['matrix'],i=matrix(b,i)
 if f&8:
  a=Bits(b[i:]);ad=a.u(1);mu=a.u(1);n=a.u(4);m=[a.s(n)/(256 if mu else 1) for _ in range((ad+mu)*4)];i+=a.aligned();d['color']=m
 if f&16:i+=2
 if f&32:d['name'],i=string(b,i)
 return d

def frames(b):
 state={};label='';out=[]
 for t,d in tags(b,4):
  if t==43:label=d.split(b'\0')[0].decode()
  p=place(t,d)
  if p:
   prev=state.get(p['depth'],{}).copy() if d[0]&1 else {};prev.update(p);state[p['depth']]=prev
  if t==28:state.pop(struct.unpack_from('<H',d)[0],None)
  if t==5:state.pop(struct.unpack_from('<H',d,2)[0],None)
  if t==1:out.append({'label':label,'nodes':[dict(state[k]) for k in sorted(state)]});label=''
 return out

class Movie:
 def __init__(self,p):
  self.path=p;self.defs={};self.names={}
  for t,b in swf(p)['tags']:
   if t in [2,20,21,22,32,35,36,39,83,90]:self.defs[struct.unpack_from('<H',b)[0]]=(t,b)
   if t in [56,76]:
    count=struct.unpack_from('<H',b)[0];i=2
    for _ in range(count):id=struct.unpack_from('<H',b,i)[0];i+=2;n,i=string(b,i);self.names[n]=id
 def shape(self,id):
  t,b=self.defs[id];bounds,i=rect(b,2)
  if t==83:edge,i=rect(b,i);i+=1
  count=b[i];i+=1
  if count==255:count=struct.unpack_from('<H',b,i)[0];i+=2
  fills=[]
  for _ in range(count):
   typ=b[i];i+=1
   if typ in [64,65,66,67]:bid=struct.unpack_from('<H',b,i)[0];i+=2;m,i=matrix(b,i);m=[x/20 if j<4 else x for j,x in enumerate(m)];fills.append({'bitmap':bid,'matrix':m})
   elif typ==0:c=b[i:i+(4 if t in [32,83] else 3)];i+=len(c);fills.append({'solid':list(c)})
   else:raise ValueError((self.path.name,id,'fill',typ))
  return bounds,fills
 def walk(self,id,depth=0):
  t,b=self.defs[id]
  if t in [2,22,32,83]:r,f=self.shape(id);return {'id':id,'type':'shape','bounds':r,'fills':f}
  if t==39:
   fs=frames(b);return {'id':id,'type':'sprite','nodes':[{**n,'child':self.walk(n.get('id',self.names.get(n.get('class'))),depth+1)} for n in fs[0]['nodes']]}
  if t in [20,36]:return {'id':id,'type':'bitmap','size':list(struct.unpack_from('<HH',b,3))}
  raise ValueError((id,t))

