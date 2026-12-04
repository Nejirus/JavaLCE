"""Native PCK and FUI bitmap helpers shared by the mcps4 1.95 pack exporter."""
import argparse,struct,json,hashlib,zipfile,re,sys
from pathlib import Path
from io import BytesIO
from PIL import Image,ImageChops
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from read_fui import Fui
REV='37e258085773f11599cf0ffe29119926769554b7'
def sha(b):return hashlib.sha256(b).hexdigest()
def png(im):
 out=BytesIO();im.save(out,format='PNG',compress_level=9);return out.getvalue()
def pixels(im):
 im=im.convert('RGBA');return (im.size,bytes(c for p in im.getdata() for c in (p if p[3] else(0,0,0,0))))
def pck(b):
 p=0
 def u():
  nonlocal p
  v=struct.unpack_from('<I',b,p)[0];p+=4;return v
 def text():
  nonlocal p
  n=u();s=b[p:p+n*2].decode('utf-16le');p+=n*2;return s
 assert u()==3;keys={}
 for _ in range(u()):
  idx=u();keys[idx]=text();assert u()==0
 # Festive declares XMLVERSION and stores its archive extension version here.
 if 'XMLVERSION' in keys.values():assert u()==1
 headers=[]
 for _ in range(u()):
  size,kind=u(),u();name=text();assert u()==0;headers.append((name,size,kind))
 result={}
 for name,size,kind in headers:
  attrs={}
  for _ in range(u()):
   key=u();attrs[keys[key]]=text();assert u()==0
  result[name]=(b[p:p+size],attrs,kind);p+=size
 assert p==len(b);return result
def rgba(b):
 im=Image.open(BytesIO(b)).convert('RGBA');b,g,r,a=im.split();return Image.merge('RGBA',(r,g,b,a))
def pieces(f,symbol):
 kind,idx=f.exports[symbol]
 if kind==3:return [(f.images[idx]['bytes'],None)]
 if kind!=2:return []
 d=f.defs[idx];frame=f.frames[d[1]]
 if frame['count']!=1:return []
 node=f.geometry[frame['start']]
 if node['header'][1]&255!=1:return []
 from raster_fui import shape_records,tiles
 _,records=shape_records(f,node['header'][3])
 if any(row[0] not in (1,5) for row in records):
  grid=[struct.unpack('<f',struct.pack('<I',v))[0] for v in d[5:9]]
  result=[]
  for image,rect in tiles(f,node['header'][3],grid):
   r,g,b,a=image.split();result.append((png(Image.merge('RGBA',(b,g,r,a))),rect))
  return result
 nd,nn,np,nsh,nb,nv,*_=f.counts;shapes=0x98+nd*28+np*132;batches=shapes+nsh*28;verts=batches+nb*44
 _,first,count=struct.unpack_from('<3I',f.b,shapes+node['header'][3]*28);out=[]
 for i in range(count):
  a=batches+(first+i)*44;flags,_,bitmap=struct.unpack_from('<3I',f.b,a)
  if bitmap>=len(f.images):return []
  start,n=struct.unpack_from('<2I',f.b,a+36);points=[struct.unpack_from('<2f',f.b,verts+(start+j)*8)for j in range(n)];xs,ys=zip(*points)
  out.append((f.images[bitmap]['bytes'],[min(xs),min(ys),max(xs)-min(xs),max(ys)-min(ys)]))
 return out
