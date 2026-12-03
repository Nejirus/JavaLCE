"""Extract native HUD sprites and authored scale/row coordinates from mcps4155."""
import argparse, hashlib, json
from io import BytesIO
from pathlib import Path
from PIL import Image
from read_fui import Fui
parser=argparse.ArgumentParser()
parser.add_argument('--input-dir',type=Path,required=True)
parser.add_argument('--project-root',type=Path,required=True)
args=parser.parse_args()
scene=Fui(args.input_dir/'HUD1080.fui')
hud=Fui(args.input_dir/'skinHDHud.fui')
graphics=Fui(args.input_dir/'skinHDGraphicsHud.fui')
def nodes(movie, index):
    definition=movie.defs[index]
    frame=movie.frames[definition[1]]
    return movie.geometry[frame['start']:frame['start']+frame['count']]
scale_nodes=[]
for label,name in [('ScaleSmall','HudSmall'),('ScaleNormal','HudNormal'),('ScaleLarge','HudLarge')]:
    frame=next(f for f in scene.frames if f['label']==label)
    scale_nodes.append(next(n['matrix'] for n in scene.geometry[frame['start']:frame['start']+frame['count']] if n['name']==name))
rows={n['name']:n['matrix'] for n in nodes(hud,hud.exports['fourj.FJ_Hud'][1])}
assets=args.project_root/'src/main/resources/assets/legacyconsole'
manifest=dict(repository='Nejirus/mcps4155',revision='95264b474a87a9eff55b2e0674a07c307a95f4d2',
    source_height=1080,scales=scale_nodes,rows=rows,
    sources={f.path.name:hashlib.sha256(f.b).hexdigest() for f in [scene,hud,graphics]},sprites={})
for symbol,(kind,index) in graphics.exports.items():
    output=assets/'textures/lce/hud'/(symbol.lower()+'.png')
    if kind!=3 or not (output.exists() or symbol in ['Health_Full_Absorb','Health_Half_Absorb','hotbar_offhand_slot']):
        continue
    entry=graphics.images[index]
    image=Image.open(BytesIO(entry['bytes'])).convert('RGBA')
    b,g,r,a=image.split()
    converted=BytesIO()
    Image.merge('RGBA',(r,g,b,a)).save(converted,format='PNG')
    output=assets/'textures/lce/hud'/(symbol.lower()+'.png')
    output.write_bytes(converted.getvalue())
    manifest['sprites'][symbol]=dict(size=entry['size'],source_sha256=hashlib.sha256(entry['bytes']).hexdigest(),
        sha256=hashlib.sha256(converted.getvalue()).hexdigest())
(assets/'ps4_hud155.json').write_text(json.dumps(manifest,indent=2)+'\n')
print(json.dumps(dict(scales=scale_nodes,sprites=len(manifest['sprites']))))
