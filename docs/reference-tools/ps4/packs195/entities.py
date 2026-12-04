"""Complete explicit PS4 1.95 entity registrations, independent of default pixel matches.

DLC art need not resemble Programmer Art. Keep native pixels; adapt only proven
legacy biped and pre-1.15 chest UV layouts. Unknown layouts stay unmodified.
"""
import argparse, hashlib, json, zipfile
from pathlib import Path
from io import BytesIO
from PIL import Image
from common import pck

PREFIX='assets/minecraft/textures/entity/'
ALIASES={
 'cavespider':'spider/cave_spider','cow':'cow/cow','creeper':'creeper/creeper',
 'enderman':'enderman/enderman','enderman_eyes':'enderman/enderman_eyes',
 'fire':'blaze','ghast':'ghast/ghast','ghast_fire':'ghast/ghast_shooting',
 'guardian_elder':'guardian_elder','lava':'slime/magmacube','ozelot':'cat/ocelot',
 'pig':'pig/pig','redcow':'cow/red_mooshroom','saddle':'pig/pig_saddle',
 'sheep':'sheep/sheep','sheep_fur':'sheep/sheep_fur',
 'skeleton':'skeleton/skeleton','skeleton_wither':'skeleton/wither_skeleton',
 'squid':'squid/squid','slime':'slime/slime','snowman':'snow_golem','spider':'spider/spider',
 'villager_golem':'iron_golem/iron_golem','wolf':'wolf/wolf',
 'wolf_angry':'wolf/wolf_angry','wolf_collar':'wolf/wolf_collar','wolf_tame':'wolf/wolf_tame',
 'zombie':'zombie/zombie','sea_turtle':'turtle/big_sea_turtle',
 'pillager':'illager/pillager','wandering_trader':'wandering_trader',
 'enderdragon/ender':'enderdragon/dragon','enderdragon/ender_eyes':'enderdragon/dragon_eyes',
 'enderdragon/crystal':'end_crystal/end_crystal','bear/polarbear':'bear/polarbear',
 'shulker/spark':'shulker/spark',
 'parrot/parrot_grey':'parrot/parrot_gray',
 'cat/tuxedo':'cat/black','cat/redtabby':'cat/red','cat/siamesecat':'cat/siamese',
 'llama/llama_brown':'llama/brown','llama/llama_creamy':'llama/creamy',
 'llama/llama_gray':'llama/gray','llama/llama_white':'llama/white',
 'llama/decor/trader_llama_decor':'llama/decor/trader_llama',
 'zombie_villager/zombie-villager':'zombie_villager/zombie_villager',
 **{'llama/decor/decor_'+c:'llama/decor/'+('light_gray' if c=='silver' else c)
    for c in ['black','blue','brown','cyan','gray','green','light_blue','lime','magenta','orange','pink','purple','red','silver','white','yellow']},
 **{'panda/panda_'+c:'panda/'+c+'_panda' for c in ['aggressive','brown','lazy','playful','sneezy','worried']},
 **{'villager/biomes/biome_'+c:'villager/type/'+('snow' if c=='snow' else c)
    for c in ['desert','jungle','plains','savanna','snow','swamp','taiga']},
 **{'zombie_villager/biomes/biome-'+c+'-zombie':'zombie_villager/type/'+c
    for c in ['desert','jungle','plains','savanna','snow','swamp','taiga']},
 **{'villager/levels/level_'+c:'villager/profession_level/'+c for c in ['diamond','gold','iron']},
}
ITEMS={'arrows':'projectiles/arrow','tipped_arrow':'projectiles/tipped_arrow',
 'book':'enchanting_table_book','cart':'minecart','elytra':'elytra','lead_knot':'lead_knot',
 'armorstand/wood':'armorstand/wood','banner/banner_base':'banner_base','trident':'trident',
 'sign':'signs/oak',**{'sign_'+c:'signs/'+('dark_oak' if c=='darkoak' else c) for c in ['acacia','birch','darkoak','jungle','spruce']},
 **{'boat/boat_'+c:'boat/'+('dark_oak' if c=='darkoak' else c) for c in ['acacia','birch','darkoak','jungle','oak','spruce']}}
LIMBS=[((20,48,24,52),(4,16,8,20)),((24,48,28,52),(8,16,12,20)),((16,52,20,64),(8,20,12,32)),((20,52,24,64),(4,20,8,32)),((24,52,28,64),(0,20,4,32)),((28,52,32,64),(12,20,16,32)),((36,48,40,52),(44,16,48,20)),((40,48,44,52),(48,16,52,20)),((32,52,36,64),(48,20,52,32)),((36,52,40,64),(44,20,48,32)),((40,52,44,64),(40,20,44,32)),((44,52,48,64),(52,20,56,32))]
def biped(image):
 scale=image.width//64;out=Image.new('RGBA',(image.width,image.width));out.paste(image,(0,0))
 for dst,src in LIMBS:out.paste(image.crop(tuple(n*scale for n in src)).transpose(Image.Transpose.FLIP_LEFT_RIGHT),tuple(n*scale for n in dst[:2]))
 return out

def chest(image,kind):
 """Exact offline equivalent of the game's PackResourcesAdapterV4 chest adapters."""
 rules=json.loads(Path(__file__).with_name('chest_uv.json').read_text())['rectangles'][kind]
 scale=image.height//64;out=Image.new('RGBA',(image.width if kind=='single' else image.width//2,image.height))
 for sx,sy,dx,dy,w,h,mx,my in rules:
  tile=image.crop((sx*scale,sy*scale,(sx+w)*scale,(sy+h)*scale))
  if mx:tile=tile.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
  if my:tile=tile.transpose(Image.Transpose.FLIP_TOP_BOTTOM)
  out.paste(tile,(dx*scale,dy*scale))
 return out

def png(image):
 buf=BytesIO();image.save(buf,format='PNG',optimize=True);return buf.getvalue()
def sha(data):return hashlib.sha256(data).hexdigest()
def export(pack,native,vanilla,audit):
 payload=pck(native.read_bytes())
 with zipfile.ZipFile(pack)as z:files={n:z.read(n)for n in z.namelist()}
 proof=json.loads(audit.read_text())['textures'] if audit.exists() else {};rejected=[]
 def emit(path,data,source,adapter=None):
  if path in files:return
  files[path]=data;proof[path]={'source':source,'source_sha256':sha(payload[source][0]),'sha256':sha(data)}
  if adapter:proof[path]['adapter']=adapter
 with zipfile.ZipFile(vanilla)as v:
  valid=set(v.namelist())
  for name,(data,attrs,_) in sorted(payload.items()):
   if not name.endswith('.png')or 'MipMap'in name:continue
   if name.startswith('res/mob/'):
    tail=name[8:-4];target=PREFIX+ALIASES.get(tail,tail)+'.png'
    if tail in ['char','steve','pigzombie','shulker/endergolem']:continue
   elif name.startswith('res/item/'):
    tail=name[9:-4]
    if tail not in ITEMS:continue
    target=PREFIX+ITEMS[tail]+'.png'
   else:continue
   if target not in valid:continue
   image=Image.open(BytesIO(data)).convert('RGBA');reference=Image.open(BytesIO(v.read(target)));adapter=None
   if tail in ['zombie','zombie/husk']and image.width==image.height*2 and reference.width==reference.height:
    image=biped(image);data=png(image);adapter='Java legacy biped UV extension, mirrored left arm/leg';
   if image.width*reference.height!=image.height*reference.width:
    rejected.append({'source':name,'target':target,'source_size':image.size,'target_size':reference.size});continue
   emit(target,data,name,adapter)
  for source,target,double in [('chest','normal',True),('trapped','trapped',True),('enderchest','ender',False)]:
   name='res/item/'+source+'.png'
   if name not in payload:continue
   image=Image.open(BytesIO(payload[name][0])).convert('RGBA')
   emit(PREFIX+'chest/'+target+'.png',png(chest(image,'single')),name,'PackResourcesAdapterV4.fixSingleChest')
   if double:
    name='res/item/'+('largechest'if source=='chest'else'trapped_double')+'.png';image=Image.open(BytesIO(payload[name][0])).convert('RGBA')
    for half in ['left','right']:emit(PREFIX+'chest/'+target+'_'+half+'.png',png(chest(image,half)),name,'PackResourcesAdapterV4.fix'+half.title()+'Chest')
 temp=pack.with_suffix('.tmp')
 with zipfile.ZipFile(temp,'w',zipfile.ZIP_DEFLATED)as z:
  for name,data in sorted(files.items()):
   info=zipfile.ZipInfo(name,(1980,1,1,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED;z.writestr(info,data)
 temp.replace(pack)
 audit.write_text(json.dumps({'native_archive':native.name,'native_archive_sha256':sha(native.read_bytes()),'textures':proof,'unmapped_layouts':rejected},indent=2)+'\n')
 print(pack.name,'native entities',len(proof),'incompatible layouts',len(rejected),flush=True)
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--pack',type=Path,required=True);p.add_argument('--native',type=Path,required=True);p.add_argument('--vanilla',type=Path,required=True);p.add_argument('--audit',type=Path,required=True);a=p.parse_args();export(a.pack,a.native,a.vanilla,a.audit)
