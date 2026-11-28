"""Export MessageBox1080's original geometry; reuse already exported PS4 art."""
import argparse,hashlib,json
from pathlib import Path
from read_fui import Fui

def export(scene_path, skin, project):
    f=Fui(scene_path)
    controls={n['name']:dict(matrix=n['matrix'],symbol=f.imports[n['header'][3]])
              for n in f.geometry if n['name'] and n['header'][1]&255==4}
    panel=next(n for n in f.geometry if n['name']=='BackgroundPanel')
    d=f.defs[panel['header'][3]];frame=f.frames[d[1]]
    child=f.geometry[frame['start']]
    assert f.imports[child['header'][3]]=='FJ_Panel9Grid'
    m=list(child['matrix']);m[4]+=panel['matrix'][4];m[5]+=panel['matrix'][5]
    path=project/'src/main/resources/assets/legacyconsole/ps4_workstations.json'
    data=json.loads(path.read_text())
    data['scenes']['MessageBox']=dict(root=[0,0],controls=controls,
        static=[dict(symbol='FJ_Panel9Grid',matrix=m)],objects={},sha256=hashlib.sha256(f.b).hexdigest())
    g=Fui(skin/'skinHDGraphicsInGame.fui')
    d=g.defs[g.exports['FJ_TextInputInGame'][1]];frame=g.frames[d[1]]
    label=g.geometry[frame['start']]
    data['typography']['FJ_TextInputInGame']=dict(g.textfields[label['header'][3]],matrix=label['matrix'])
    english=json.loads((skin.parent/'english-full.json').read_text())
    for key in ['4bb9d6ae','f1c0f3d9','8d6323ed','b9a1bf4d']:data['labels'][key]=english[key]
    path.write_text(json.dumps(data,indent=2)+'\n')

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--scene',type=Path,required=True);p.add_argument('--skin',type=Path,required=True);p.add_argument('--project',type=Path,required=True)
    a=p.parse_args();export(a.scene,a.skin,a.project)
