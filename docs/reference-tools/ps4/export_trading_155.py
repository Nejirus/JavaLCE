from pathlib import Path
import sys,struct,json,hashlib
import argparse
parser=argparse.ArgumentParser();parser.add_argument("--input-dir",type=Path,required=True);parser.add_argument("--project-root",type=Path,required=True);args=parser.parse_args()
from read_fui import Fui
from io import BytesIO
from PIL import Image
def rgba(data):
 source=Image.open(BytesIO(data)).convert('RGBA');b,g,r,a=source.split();output=BytesIO();Image.merge('RGBA',(r,g,b,a)).save(output,format='PNG');return output.getvalue()
p=args.input_dir;project=args.project_root;assets=project/'src/main/resources/assets/legacyconsole';tex=assets/'textures/ps4/workstations/v155';tex.mkdir(exist_ok=True)
g=Fui(p/'skinHDGraphicsInGame.fui');f=Fui(p/'TradingMenu1080.fui');l=Fui(p/'skinHDGraphicsLabels.fui');data=json.loads((assets/'ps4_workstations.json').read_text());prefix='v155:'
sha=lambda b:hashlib.sha256(b).hexdigest()
for name,(kind,idx) in g.exports.items():
 if kind!=3:continue
 im=g.images[idx];b=rgba(im['bytes']);file=name.lower();(tex/(file+'.png')).write_bytes(b);data['sprites'][prefix+name]=dict(texture='v155/'+file,size=im['size'],source_sha256=sha(im['bytes']),sha256=sha(b))
nd,nn,np,nsh,nb,nv,*_=g.counts;shapes=0x98+nd*28+np*132;batches=shapes+nsh*28;vertices=batches+nb*44
for name in ['FJ_Panel9Grid','FJ_SquareRecessedPanel','FJ_PointerTextPanel']:
 kind,idx=g.exports[name];definition=g.defs[idx];frame=g.frames[definition[1]];node=g.geometry[frame['start']];_,first,count=struct.unpack_from('<3I',g.b,shapes+node['header'][3]*28);assert count==9
 pieces=[]
 for i in range(9):
  off=batches+(first+i)*44;flags,_,bitmap=struct.unpack_from('<3I',g.b,off);matrix=struct.unpack_from('<6f',g.b,off+12);v,n=struct.unpack_from('<2I',g.b,off+36);pts=[struct.unpack_from('<2f',g.b,vertices+(v+j)*8)for j in range(n)];xs,ys=zip(*pts);im=g.images[bitmap];b=rgba(im['bytes']);file=name.lower()+'_'+str(i);(tex/(file+'.png')).write_bytes(b);pieces.append(dict(texture='v155/'+file,rect=[min(xs),min(ys),max(xs)-min(xs),max(ys)-min(ys)],matrix=matrix,source_sha256=sha(im['bytes']),sha256=sha(b)))
 data['panels'][prefix+name]=dict(grid=[struct.unpack('<f',struct.pack('<I',x))[0]for x in definition[5:9]],pieces=pieces)
for name in ['FJ_LabelBlack','FJ_Label_SmallBlack','FJ_Label_Black_Centered']:
 definition=l.defs[l.exports[name][1]];node=l.geometry[l.frames[definition[1]]['start']];data['typography'][prefix+name]=dict(l.textfields[node['header'][3]],matrix=node['matrix'])
def nodes(definition):
 d=f.defs[definition];fr=f.frames[d[1]];return f.geometry[fr['start']:fr['start']+fr['count']]
root=next(n for n in f.geometry if n['name']=='MainPanel');controls={};bg=[];objects={}
for n in nodes(root['header'][3]):
 kind,idx=n['header'][1]&255,n['header'][3]
 if n['name']=='BackgroundPanel':continue # Empty marker follows unnamed background import.
 if n['name']:
  controls[n['name']]=dict(matrix=n['matrix'],symbol=f.imports[idx]if kind==4 else 'local:'+str(idx))
  if n['name']=='TradingSelector':
   child=nodes(idx)[0];objects[n['name']]=[dict(symbol=prefix+f.imports[child['header'][3]],matrix=child['matrix'])]
 elif kind==4:bg.append(dict(symbol=prefix+f.imports[idx],matrix=n['matrix']))
data['scenes']['TradingMenu155']=dict(root=root['matrix'][4:],controls=controls,static=bg,objects=objects,sha256=sha(f.b),repository='Nejirus/mcps4155',revision='95264b474a87a9eff55b2e0674a07c307a95f4d2',graphics_sha256=sha(g.b),labels_sha256=sha(l.b))
# The 1.55 Shulker path (0x8f5600, container type 0x15) opens the shared
# ChestMenu scene; the ShulkerBoxMenu backend supplies the 27 restricted slots.
definition=g.defs[g.exports['FJ_Label_Black_Small'][1]]
node=g.geometry[g.frames[definition[1]]['start']]
data['typography'][prefix+'FJ_Label_Black_Small']=dict(g.textfields[node['header'][3]],matrix=node['matrix'])
for name in ['ChestMenu']:
 f=Fui(p/(name+'1080.fui'))
 root=next(n for n in f.geometry if n['name']=='MainPanel');controls={};bg=[]
 for n in nodes(root['header'][3]):
  kind,idx=n['header'][1]&255,n['header'][3]
  if n['name']=='BackgroundPanel':
   for child in nodes(idx):
    assert child['header'][1]&255==4
    bg.append(dict(symbol=prefix+f.imports[child['header'][3]],matrix=child['matrix']))
  elif n['name']:controls[n['name']]=dict(matrix=n['matrix'],symbol=f.imports[idx]if kind==4 else 'local:'+str(idx))
  elif kind==4:bg.append(dict(symbol=prefix+f.imports[idx],matrix=n['matrix']))
 data['scenes'][name+'155']=dict(root=root['matrix'][4:],controls=controls,static=bg,sha256=sha(f.b),repository='Nejirus/mcps4155',revision='95264b474a87a9eff55b2e0674a07c307a95f4d2')
(assets/'ps4_workstations.json').write_text(json.dumps(data,indent=2)+'\n')
print('Exported original PS4 1.55 trading and shared chest scenes')
