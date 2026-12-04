"""Native 1.95 animation/armor/villager completion plus supplied netherite UV aliases."""
from pathlib import Path
from io import BytesIO
import json,zipfile,hashlib,re,argparse
from PIL import Image
from common import pck

def sha(b):return hashlib.sha256(b).hexdigest()
def png(im):
 out=BytesIO();im.save(out,format='PNG',optimize=True);return out.getvalue()
ANIMATION_NAMES={'flower_rose':'poppy','flower_dandelion':'dandelion','magma':'magma_block','portal':'nether_portal','prismarine_rough':'prismarine','water':'water_still','lava':'lava_still','log_jungle':'jungle_log','redstoneLight_lit':'redstone_lamp_on','kelp_a':'kelp_plant','kelp_top_a':'kelp','seagrass_doubletall_bottom':'tall_seagrass_bottom','seagrass_doubletall_bottom_a':'tall_seagrass_bottom','seagrass_doubletall_top':'tall_seagrass_top','seagrass_doubletall_top_a':'tall_seagrass_top','campfire':'campfire_fire'}
ARMOR_NAMES={'cloth':'leather','chain':'chainmail'}
def patch(root,slug,native,supplied,vanilla):
 old=root/'packs'/f'{slug}-1.17.1-v3.zip';new=root/'packs'/f'{slug}-1.17.1-v4.zip'
 with zipfile.ZipFile(old)as z:files={n:z.read(n)for n in z.namelist()}
 source=pck(native.read_bytes());proof={};v=zipfile.ZipFile(vanilla);valid=set(v.namelist())
 audits={p:json.loads(p.read_text())for p in [root/f'{slug}_pack.json',root/f'{slug}_entities.json',root/f'{slug}_supplement.json',root/f'{slug}_entity_supplement.json']if p.exists()}
 def put(path,data,entry,adapter=None,provider='mcps4'):
  files[path]=data;row={'source':entry,'sha256':sha(data),'provider':provider}
  if adapter:row['adapter']=adapter
  proof[path]=row
  for name,audit in audits.items():
   if path in audit.get('textures',{}):
    if provider=='mcps4'and name.name.endswith(('_supplement.json','_entity_supplement.json')):audit['textures'].pop(path);audit.get('archive_entries',{}).pop(path,None)
    else:audit['textures'][path]=row
 for name,(data,attrs,_)in source.items():
  if name.startswith('res/textures/blocks/')and name.endswith('.png')and 'ANIM'in attrs:
   stem=Path(name).stem;target=ANIMATION_NAMES.get(stem,stem)
   if stem.startswith('wool_colored_'):target=stem[13:].replace('silver','light_gray')+'_wool'
   path='assets/minecraft/textures/block/'+target+'.png'
   if path not in valid:continue
   image=Image.open(BytesIO(data));assert image.height%image.width==0
   seq=attrs['ANIM'];frames=[]
   for index,duration in re.findall(r'(\d+)\*(\d*)',seq):
    # Native malformed lava token "10*" advances on the next update.
    assert int(index)<image.height//image.width,(name,index)
    frames.append({'index':int(index),'time':max(1,int(duration or 1))})
   animation={}if not seq else {'frames':frames,'interpolate':seq.startswith('#')}
   put(path,data,native.name+':'+name,'Native named animation replaces static atlas cell')
   put(path+'.mcmeta',json.dumps({'animation':animation}).encode(),native.name+':'+name+':ANIM')
  if name.startswith('res/armor/')and name.endswith('.png'):
   stem=Path(name).stem;overlay=stem.endswith('_b')
   if overlay:stem=stem[:-2]
   material,layer=stem.rsplit('_',1);target=ARMOR_NAMES.get(material,material)+'_layer_'+layer+('_overlay'if overlay else'')
   path='assets/minecraft/textures/models/armor/'+target+'.png'
   if path in valid:put(path,data,native.name+':'+name)
  if name.startswith('res/mob/villager/professions/')or name.startswith('res/mob/zombie_villager/professions/'):
   stem=Path(name).stem;kind='zombie_villager'if '/zombie_villager/'in name else'villager'
   stem={'stonemason':'mason','unskilled':'none'}.get(stem,stem);path='assets/minecraft/textures/entity/'+kind+'/profession/'+stem+'.png'
   if path in valid:put(path,png(Image.open(BytesIO(data)).convert('RGBA')),native.name+':'+name,'Lossless TGA-to-PNG container conversion')
 for index in range(6):
  name=f'res/mob/villager/villagerBase{index+1}.png';put(f'assets/legacyconsole/textures/ps4/villager/base_{index}.png',source[name][0],native.name+':'+name)
 with zipfile.ZipFile(supplied)as z:
  for material in ['netherite']:
   for folder,layer in [('humanoid',1),('humanoid_leggings',2)]:
    entry=f'assets/minecraft/textures/entity/equipment/{folder}/{material}.png';path=f'assets/minecraft/textures/models/armor/{material}_layer_{layer}.png'
    assert entry in z.namelist(),entry;data=z.read(entry);im=Image.open(BytesIO(data));reference=Image.open(BytesIO(v.read(path)));assert im.width*reference.height==im.height*reference.width
    put(path,data,supplied.name+':'+entry,'Equipment namespace alias for the unchanged 1.17 armor UV chart','user upload')
  for entry in z.namelist():
   if '/villager/'in entry or '/zombie_villager/'in entry:
    if entry.endswith('.png.mcmeta')and entry[:-7]in files:
     metadata=json.loads(z.read(entry))
     if 'villager'in metadata:put(entry,json.dumps({'villager':metadata['villager']}).encode(),supplied.name+':'+entry,provider='user upload')
 with zipfile.ZipFile(new,'w',zipfile.ZIP_DEFLATED)as z:
  for name,data in sorted(files.items()):
   info=zipfile.ZipInfo(name,(1980,1,1,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED;z.writestr(info,data)
 old.unlink()
 for path,j in audits.items():path.write_text(json.dumps(j,indent=2)+'\n')
 audit={'native_archive':native.name,'native_sha256':sha(native.read_bytes()),'supplied_archive':supplied.name,'supplied_sha256':sha(supplied.read_bytes()),'patches':proof,'villager_skin_source':{'spawn':'0x76196b nextInt(6)','save':'SkinId at 0x756146','layers':'0x761310 base / biome / profession / level','java_adapter':'UUID-seeded six-way draw because Java lacks the PS4 SkinId'}}
 provenance=supplied.with_suffix('.provenance.json')
 if provenance.exists():
  original=json.loads(provenance.read_text());audit['uploaded_archive']=original['source'];audit['uploaded_sha256']=original['source_sha256']
 (root/f'{slug}_completion23.json').write_text(json.dumps(audit,indent=2)+'\n');print(slug,len(proof),'patches',new.stat().st_size,flush=True)

if __name__=='__main__':
 parser=argparse.ArgumentParser();parser.add_argument('--root',type=Path,required=True);parser.add_argument('--slug',required=True);parser.add_argument('--native',type=Path,required=True);parser.add_argument('--supplied',type=Path,required=True);parser.add_argument('--vanilla',type=Path,required=True);args=parser.parse_args();patch(args.root,args.slug,args.native,args.supplied,args.vanilla)
