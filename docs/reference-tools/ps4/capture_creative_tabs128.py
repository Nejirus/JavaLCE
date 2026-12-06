"""Read all eight selected-tab frames from the pinned original PS4 1.95 FUI."""
import hashlib,json,sys
from pathlib import Path
from read_fui import Fui

def compose(a,b):
 return [a[0]*b[0]+a[2]*b[1],a[1]*b[0]+a[3]*b[1],a[0]*b[2]+a[2]*b[3],a[1]*b[2]+a[3]*b[3],a[0]*b[4]+a[2]*b[5]+a[4],a[1]*b[4]+a[3]*b[5]+a[5]]
f=Fui(sys.argv[1]);digest=hashlib.sha256(f.b).hexdigest()
assert digest=='ab9e7f72d8a7bcf70e78e48107b6bb3aaf925b83bcf201da7f05c4309c6a8234'
root=next(n['matrix']for n in f.geometry if n['name']=='MainPanel')
group=next(n for n in f.geometry if n['name']=='CreativeTabs');definition=f.defs[group['header'][3]];tabs=[]
while definition[2]!=8:
 frame=f.frames[definition[1]];children=f.geometry[frame['start']:frame['start']+frame['count']];assert len(children)==1
 child=children[0];group=dict(group,matrix=compose(group['matrix'],child['matrix']));definition=f.defs[child['header'][3]]
for tab in range(8):
 frame=f.frames[definition[1]+tab];nodes=f.geometry[frame['start']:frame['start']+frame['count']]
 # FUI timeline records include removal entries (kind 2); choose the added movie clip.
 added=next(n for n in nodes if n['header'][0]==5);parent=compose(root,compose(group['matrix'],added['matrix']))
 child=f.defs[added['header'][3]];inner=f.frames[child[1]];leaves=[]
 for node in f.geometry[inner['start']:inner['start']+inner['count']]:
  leaves.append({'widget':f.imports[node['header'][3]],'matrix':compose(parent,node['matrix'])})
 tabs.append({'tab':tab,'label':frame['label'],'nodes':leaves})
Path(sys.argv[2]).write_text(json.dumps({'repository':'Nejirus/mcps4','revision':'37e258085773f11599cf0ffe29119926769554b7','CreativeMenu1080.fui_sha256':digest,'selected_tabs':tabs},indent=2)+'\n');print('Captured',len(tabs),'original selected-tab frames')
