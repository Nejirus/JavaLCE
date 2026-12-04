"""Convert the pinned mcps4 1.95 DLCs to Minecraft 1.17.1 (pack format 7).

Atlas coordinates and Java names reuse the separately recovered 1.95 default
registration manifest. No 1.55 atlas, speculative cells, or panorama overrides.
"""
import argparse, hashlib, json, re, struct, sys, zipfile
from pathlib import Path
from io import BytesIO
from PIL import Image, ImageChops
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from packs195.common import pck, rgba, png, pieces, pixels, REV
from read_fui import Fui
from read_languages import read_languages
from dlc_audio import music
from export_pack_menus195 import export as menus

def sha(data):return hashlib.sha256(data).hexdigest()
def export(source,base,project,vanilla,slug):
 archive=next((source/'Data').glob('x*Data.pck'));payload=pck(archive.read_bytes());meta=pck((source/'TexturePack.pck').read_bytes())
 info=pck(meta[next(n for n in meta if re.fullmatch(r'x\d+/x\d+Info.pck',n))][0])
 root=project/'src/main/resources/assets/legacyconsole';mapping=json.loads((root/'ps4_default_textures.json').read_text())
 v=zipfile.ZipFile(vanilla);valid=set(v.namelist());files={};proof={};omitted=[]
 def emit(path,image,evidence):
  assert '/panorama/'not in path,path
  data=image if isinstance(image,bytes)else png(image)
  files[path]=data;proof[path]=dict(evidence,sha256=sha(data))
 atlases={n:Image.open(BytesIO(payload['res/'+n+'.png'][0])).convert('RGBA') for n in ['items','terrain']}
 for path,row in mapping['textures'].items():
  if row['provider']!='mcps4':continue
  name=row['file'];evidence={'source':archive.name+':res/'+name,'mapping':row['mapping']}
  if name in ['items.png','terrain.png']:
   atlas=atlases[name[:-4]];r=row['registration'];cell=atlas.width//16
   rect=[r['column']*cell,r['row']*cell,(r['column']+1)*cell,(r['row']+1)*cell]
   assert rect[2]<=atlas.width and rect[3]<=atlas.height,(path,r,atlas.size)
   image=atlas.crop(rect);evidence.update(registration=r,rectangle=rect)
  elif 'res/'+name in payload:
   image=Image.open(BytesIO(payload['res/'+name][0])).convert('RGBA')
   # Keep only compatible UV layouts. Colored multi-pass shells are handled below.
   reference=Image.open(BytesIO(v.read(path)))
   if image.width*reference.height!=image.height*reference.width:
    omitted.append(dict(path=path,source=name,reason='Different native model/UV layout'));continue
   if image.height>image.width and path+'.mcmeta' in valid:
    attrs=payload['res/'+name][1];animation={};seq=attrs.get('ANIM','')
    if seq:animation.update(frames=[{'index':int(i),'time':max(1,int(t))}for i,t in re.findall(r'(\d+)\*(\d+)',seq)],interpolate=seq.startswith('#'))
    files[path+'.mcmeta']=json.dumps({'animation':animation}).encode()
  else:continue
  emit(path,image,evidence)
 # Native names also cover cells deliberately replaced by the Java default's newer ores.
 from export_default_textures import BLOCK_NAMES,ITEM_NAMES
 for r in mapping['registrations']:
  if r['routine']!='0xd549d0' or r['name'] in ['clock','compass']:continue
  name='items' if r['atlas']==0 else 'terrain';kind='item' if r['atlas']==0 else 'block'
  aliases=ITEM_NAMES if r['atlas']==0 else BLOCK_NAMES
  target='assets/minecraft/textures/'+kind+'/'+aliases.get(r['name'],r['name'])+'.png'
  if target not in valid or target in files:continue
  atlas=atlases[name];cell=atlas.width//16
  rect=[r['column']*cell,r['row']*cell,(r['column']+1)*cell,(r['row']+1)*cell]
  emit(target,atlas.crop(rect),{'source':archive.name+':res/'+name+'.png','registration':r,'rectangle':rect,'mapping':'Native registered name; Java 1.17.1 texture filename'})
 # Named animations may be absent from the default compatibility manifest.
 for name,(data,attrs,kind)in payload.items():
  if not name.startswith(('res/textures/blocks/','res/textures/items/'))or not name.endswith('.png'):continue
  kind='block'if '/blocks/'in name else'item';stem=Path(name).stem
  stem={'water':'water_still','lava':'lava_still','fire_0':'fire_0','fire_1':'fire_1','redstoneLight_lit':'redstone_lamp_on'}.get(stem,stem)
  im=Image.open(BytesIO(data)).convert('RGBA');path='assets/minecraft/textures/'+kind+'/'+stem+'.png'
  if stem in ['clock','compass']:
   count=64 if stem=='clock'else 32;frames=im.height//im.width
   for i in range(count):
    frame=i*frames//count;emit('assets/minecraft/textures/item/'+stem+'_'+str(i).zfill(2)+'.png',im.crop((0,frame*im.width,im.width,(frame+1)*im.width)),{'source':archive.name+':'+name,'frame':frame})
  elif path in valid:
   emit(path,im,{'source':archive.name+':'+name})
   if im.height>im.width and 'ANIM'in attrs:
    seq=attrs['ANIM'];animation={}
    if seq:animation.update(frames=[{'index':int(i),'time':max(1,int(t))}for i,t in re.findall(r'(\d+)\*(\d+)',seq)],interpolate=seq.startswith('#'))
    files[path+'.mcmeta']=json.dumps({'animation':animation}).encode()
 # Native palette and the renderer's two passes, preserving high-resolution DLC art.
 b=payload['colours.col'][0];count=struct.unpack_from('>I',b,4)[0];cursor=8;colors={}
 for _ in range(count):
  n=struct.unpack_from('>H',b,cursor)[0];cursor+=2;name=b[cursor:cursor+n].decode();cursor+=n;colors[name]=struct.unpack_from('>I',b,cursor)[0];cursor+=4
 raw=Image.open(BytesIO(payload['res/mob/shulker/endergolem.png'][0])).convert('RGBA');tile=raw.width
 for color in ['white','orange','magenta','light_blue','yellow','lime','pink','gray','silver','cyan','purple','blue','brown','green','red','black']:
  key='Shulker_Box_'+{'lime':'Light_Green','gray':'Grey'}.get(color,color.title());rgb=colors[key]
  skin=Image.alpha_composite(ImageChops.multiply(raw.crop((0,0,tile,tile)),Image.new('RGBA',(tile,tile),((rgb>>16)&255,(rgb>>8)&255,rgb&255,255))),raw.crop((0,tile,tile,tile*2)))
  emit('assets/minecraft/textures/entity/shulker/shulker_'+color.replace('silver','light_gray')+'.png',skin,{'source':archive.name+':res/mob/shulker/endergolem.png','palette_key':key,'rgb':rgb,'adapter':'Native tinted base and white overlay'})
 # Current named console UI symbols, including the player recess and loading panels.
 remaps={};conflicts=set();movies=[]
 for f in sorted((source/'fui').glob('*.fui')):
  if not(base/f.name).exists():continue
  normal,themed=Fui(base/f.name),Fui(f);movies.append(themed)
  for symbol in sorted(set(normal.exports)&set(themed.exports)):
   old,new=pieces(normal,symbol),pieces(themed,symbol)
   if len(old)!=len(new)or not old:continue
   for i,((before,_),(after,_))in enumerate(zip(old,new)):
    key=pixels(rgba(before));mapped=rgba(after)
    if key in remaps and pixels(remaps[key][0])!=pixels(mapped):conflicts.add(key)
    remaps[key]=(mapped,{'source':'Data/media.arc:'+f.name,'symbol':symbol,'piece':i})
 for f in (root/'textures').rglob('*.png'):
  if any(p in f.parts for p in ['panorama','prompts','tutorial']):continue
  key=pixels(Image.open(f))
  if key in remaps and key not in conflicts:
   image,evidence=remaps[key];emit('assets/legacyconsole/'+f.relative_to(root).as_posix(),image,evidence)
 for movie in movies:
  for symbol,(kind,index)in movie.exports.items():
   if kind!=3:continue
   image=rgba(movie.images[index]['bytes'])
   for folder in ['ps4/workstations','ps4/crafting','ps4/riding','ps4/information','lce/hud']:
    path=root/'textures'/folder/(symbol.lower()+'.png')
    if path.exists():emit('assets/legacyconsole/'+path.relative_to(root).as_posix(),image,{'source':'Data/media.arc:'+movie.path.name,'symbol':symbol})
 graphics=Fui(source/'fui/skinHDGraphicsInGame.fui')
 for symbol in ['FJ_Panel9Grid','FJ_PanelRecess','FJ_SquareRecessedPanel','FJ_SquareRecessedPanelEnchant','FJ_PointerTextPanel']:
  for i,(data,rect)in enumerate(pieces(graphics,symbol)):
   for path in(root/'textures').rglob(symbol.lower()+'_'+str(i)+'.png'):emit('assets/legacyconsole/'+path.relative_to(root).as_posix(),rgba(data),{'source':'Data/media.arc:skinHDGraphicsInGame.fui','symbol':symbol,'piece':i})
 menus(base,source/'fui',emit)
 label_colors={}
 for movie in movies:
  for name,(kind,index)in movie.exports.items():
   if kind!=2:continue
   d=movie.defs[index];frame=movie.frames[d[1]]
   if frame['count']!=1:continue
   node=movie.geometry[frame['start']]
   if node['header'][1]&255==5:
    value=movie.textfields[node['header'][3]]['color'];label_colors[name]=((value&255)<<24)|(value>>8)
 for name in ['skinHDLabels.fui','skinHD.fui','skinHDInGame.fui']:
  movie=Fui(base/name)
  for wrapper,(kind,index)in movie.exports.items():
   if kind!=2 or not wrapper.startswith('fourj.Labels.'):continue
   d=movie.defs[index];frame=movie.frames[d[1]];nodes=movie.geometry[frame['start']:frame['start']+frame['count']]
   if len(nodes)==1 and nodes[0]['header'][1]&255==4:
    native=movie.imports[nodes[0]['header'][3]]
    if native in label_colors:label_colors[wrapper.rsplit('.',1)[1]]=label_colors[native]
 if 'FJ_Label_SmallBlack'in label_colors:label_colors['FJ_Label_Black_Small']=label_colors['FJ_Label_SmallBlack']
 for color in json.loads((root/'ps4_bed_items.json').read_text())['colors']:label_colors['Bed_'+color['name']]=colors[color['source_name']]
 files['assets/legacyconsole/plastic_ui_style.json']=json.dumps(label_colors,sort_keys=True).encode()
 for name in ['bed','bed_overlay']:
  r=next(r for r in mapping['registrations'] if r['name']==name);atlas=atlases['items'];cell=atlas.width//16;rect=[r['column']*cell,r['row']*cell,(r['column']+1)*cell,(r['row']+1)*cell]
  emit('assets/legacyconsole/textures/item/ps4_'+name+'.png',atlas.crop(rect),{'source':archive.name+':res/items.png','registration':r,'rectangle':rect,'mapping':'Native two-pass PS4 bed item renderer'})
 languages=read_languages(meta['languages.loc'][0]);files['pack.mcmeta']=json.dumps({'pack':{'pack_format':7,'description':languages['en-EN']['IDS_TP_DESCRIPTION']}},ensure_ascii=False).encode()
 files['assets/legacyconsole/pack_information.json']=json.dumps({'languages':languages,'source':'mcps4 1.95 TexturePack.pck:languages.loc','music':music(slug,meta)},ensure_ascii=False).encode()
 emit('assets/legacyconsole/textures/pack_comparison.png',info['comparison.png'][0],{'source':'TexturePack.pck:comparison.png','adapter':'Original PNG bytes'})
 files['pack.png']=info['icon.png'][0]
 if 'res/misc/grasscolor.png'in payload:
  for src,dest in [('grasscolor','grass'),('foliagecolor','foliage')]:emit('assets/minecraft/textures/colormap/'+dest+'.png',payload['res/misc/'+src+'.png'][0],{'source':archive.name+':res/misc/'+src+'.png'})
 out=root/'packs'/(slug+'-1.17.1-v'+('2' if slug in ['plastic','littlebigplanet','halloween2015'] else '1')+'.zip');out.parent.mkdir(exist_ok=True)
 with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED)as z:
  for name,data in sorted(files.items()):
   entry=zipfile.ZipInfo(name,(1980,1,1,0,0,0));entry.compress_type=zipfile.ZIP_DEFLATED;z.writestr(entry,data)
 audit={'repository':'Nejirus/mcps4','revision':REV,'pack_slug':slug,'sources':{n:sha((source/n).read_bytes())for n in [archive.relative_to(source).as_posix(),'Data/media.arc','TexturePack.pck']},'mapping_manifest_sha256':sha((root/'ps4_default_textures.json').read_bytes()),'textures':proof,'omitted':omitted,'palette':colors,'panorama':'Excluded: retain the main-branch mcps4 1.95 title panorama'}
 (root/(slug+'_pack.json')).write_text(json.dumps(audit,indent=2)+'\n');print(slug,'textures',len(proof),'omitted',len(omitted),'zip',out.stat().st_size)
if __name__=='__main__':
 a=argparse.ArgumentParser();a.add_argument('--source',type=Path,required=True);a.add_argument('--base',type=Path,required=True);a.add_argument('--project',type=Path,required=True);a.add_argument('--vanilla',type=Path,required=True);a.add_argument('--slug',required=True);x=a.parse_args();export(x.source,x.base,x.project,x.vanilla,x.slug)
