"""Lossless mcps4155 Plastic pack conversion. Names/UVs come from its native atlas constructor."""
import argparse,struct,json,hashlib,zipfile,re,sys
from pathlib import Path
from io import BytesIO
from PIL import Image,ImageChops
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from read_fui import Fui
REV='95264b474a87a9eff55b2e0674a07c307a95f4d2'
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
 nd,nn,np,nsh,nb,nv,*_=f.counts;shapes=0x98+nd*28+np*132;batches=shapes+nsh*28;verts=batches+nb*44
 _,first,count=struct.unpack_from('<3I',f.b,shapes+node['header'][3]*28);out=[]
 for i in range(count):
  a=batches+(first+i)*44;flags,_,bitmap=struct.unpack_from('<3I',f.b,a)
  if bitmap>=len(f.images):return []
  start,n=struct.unpack_from('<2I',f.b,a+36);points=[struct.unpack_from('<2f',f.b,verts+(start+j)*8)for j in range(n)];xs,ys=zip(*points)
  out.append((f.images[bitmap]['bytes'],[min(xs),min(ys),max(xs)-min(xs),max(ys)-min(ys)]))
 return out

def export(source,project,vanilla):
 payload=pck((source/'Data/x16Data.pck').read_bytes());meta=pck((source/'TexturePack.pck').read_bytes());info=pck(meta['x16/x16Info.pck'][0]);v=zipfile.ZipFile(vanilla);valid=set(v.namelist());files={};proof={};omitted=[]
 def emit(path,im,evidence):
  data=im if isinstance(im,bytes)else png(im)
  if path in files and 'native_name' in evidence and 'native_name' in proof[path]:
   assert pixels(Image.open(BytesIO(files[path])))==pixels(Image.open(BytesIO(data))), ('Conflicting native atlas mapping',path,proof[path]['native_name'],evidence['native_name'])
  files[path]=data;proof[path]=dict(evidence,sha256=sha(data))
 def material(name,kind):return 'assets/minecraft/textures/'+kind+'/'+name+'.png'
 tables=json.loads((Path(__file__).parent/'atlas155.json').read_text())
 atlases={a:Image.open(BytesIO(payload['res/'+a+'.png'][0])).convert('RGBA')for a in ['terrain','items']}
 defaults={a:Image.open(source/'default'/(a+'.png')).convert('RGBA')for a in atlases}
 catalog={}
 for name in valid:
  if name.startswith(('assets/minecraft/textures/blocks/','assets/minecraft/textures/items/'))and name.endswith('.png'):
   im=Image.open(BytesIO(v.read(name)))
   if im.size==(16,16):catalog.setdefault(pixels(im),[]).append(name)
 aliases={'porkchopCooked':'porkchop_cooked','beefCooked':'beef_cooked','netherquartz':'quartz','enchantedBook':'book_enchanted','redstone_dust_cross':'redstone_dust_dot','redstone_dust_line':'redstone_dust_line0',**{'destroy_'+str(i):'destroy_stage_'+str(i) for i in range(10)},'grass_top':'grass_top','leaves':'leaves_oak','sapling':'sapling_oak','sapling_roofed_oak':'sapling_roofed_oak','snow_side':'grass_side_snowed','mycel_side':'mycelium_side','mycel_top':'mycelium_top','stoneslab_side':'stone_slab_side','stoneslab_top':'stone_slab_top','workbench_top':'crafting_table_top','workbench_side':'crafting_table_side','workbench_front':'crafting_table_front','crops_0':'wheat_stage_0','trip_wire':'trip_wire','redstoneLight':'redstone_lamp_off','redstoneLight_lit':'redstone_lamp_on','detectorRail':'rail_detector','detectorRail_on':'rail_detector_powered','chorus_flower_plant':'chorus_plant','shulker_top':'shulker_top_purple','fishingRod_uncast':'fishing_rod_uncast','fishingRod_cast':'fishing_rod_cast','reeds':'reeds','record_where are we now':'record_wait','potion_contents':'potion_overlay','bed':'bed','monsterPlacer':'spawn_egg','monsterPlacer_overlay':'spawn_egg_overlay','gold_horse_armor':'gold_horse_armor','tipped_arrow_head':'tipped_arrow_head','totem':'totem'}
 for prefix,target in [('helmet','helmet'),('chestplate','chestplate'),('leggings','leggings'),('boots','boots'),('sword','sword'),('shovel','shovel'),('pickaxe','pickaxe'),('hatchet','axe'),('hoe','hoe')]:
  for old,new in [('Cloth','leather'),('Chain','chainmail'),('Wood','wood'),('Gold','gold'),('Iron','iron'),('Stone','stone'),('Diamond','diamond')]:
   aliases[prefix+old]=new+'_'+target;aliases[prefix+old+'_overlay']=new+'_'+target+'_overlay'
 aliases.update({'map':'map_filled','glassBottle':'potion_bottle_empty','potion':'potion_bottle_empty','redstone_dust_cross_overlay':'redstone_dust_overlay'})
 atlas_images={}
 for row in tables:
  a=row['atlas'];im=atlases[a];u,w,x,y=row['uv'];rect=[round(u*im.width),round(w*im.height),round(x*im.width),round(y*im.height)];cell=im.crop(rect);atlas_images[(a,row['name'])]=cell
  name=row['name'];kind='blocks'if a=='terrain'else'items';target=material(aliases.get(name,name),kind)
  evidence={'source':'Data/x16Data.pck:res/'+a+'.png','native_name':name,'native_pc':row['pc'],'uv':row['uv']}
  if name=='dragonFireball':
   emit('assets/minecraft/textures/entity/enderdragon/dragon_fireball.png',cell,evidence);continue
  if name in ['fire_0','fire_1','water','lava','redstone_dust_line_overlay']:continue # Named strips, or Java's shared transparent redstone overlay.
  if name.startswith(('bed_','clockP','compassP','unused'))or name in ['bed','clock','compass']or name.endswith('_opaque')or name.endswith('_fast'):continue
  matches=[]
  if target in valid:matches=[target]
  else:
   reference=defaults[a].crop(rect)
   # Empty atlas cells and a sprite in the other atlas do not establish an identity.
   matches=[n for n in catalog.get(pixels(reference),[]) if n.startswith('assets/minecraft/textures/'+kind+'/')] if reference.getbbox() else []
   if len(matches)>3:matches=[]
  if not matches:omitted.append({'atlas':a,'name':name,'reason':'No supported 1.11.2 texture path'});continue
  for target in matches:emit(target,cell,evidence)
 # Named native PNGs, with explicit old-console to Java 1.11 registry paths.
 entity_alias={'ozelot':'cat/ocelot','cat_black':'cat/black','cat_red':'cat/red','cat_siamese':'cat/siamese','cavespider':'spider/cave_spider','char':'steve','pigzombie':'zombie_pigman','redcow':'cow/mooshroom','cow':'cow/cow','creeper':'creeper/creeper','enderman':'enderman/enderman','enderman_eyes':'enderman/enderman_eyes','fire':'blaze','ghast':'ghast/ghast','ghast_fire':'ghast/ghast_shooting','lava':'slime/magmacube','pig':'pig/pig','saddle':'pig/pig_saddle','sheep':'sheep/sheep','sheep_fur':'sheep/sheep_fur','skeleton':'skeleton/skeleton','skeleton_wither':'skeleton/wither_skeleton','slime':'slime/slime','spider':'spider/spider','spider_eyes':'spider_eyes','villager_golem':'iron_golem','wolf':'wolf/wolf','wolf_angry':'wolf/wolf_angry','wolf_collar':'wolf/wolf_collar','wolf_tame':'wolf/wolf_tame','zombie':'zombie/zombie','enderdragon/ender':'enderdragon/dragon','enderdragon/ender_eyes':'enderdragon/dragon_eyes','enderdragon/crystal':'endercrystal/endercrystal','bear/polarbear':'bear/polarbear','shulker/endergolem':'shulker/shulker','shulker/spark':'shulker/spark','horse/armor/horse_armor_gold':'horse/armor/horse_armor_gold','llama/llama':'llama/llama'}
 armor={'chain':'chainmail','cloth':'leather','cloth_1_b':'leather_layer_1_overlay','cloth_2_b':'leather_layer_2_overlay'}
 for name,(data,attrs,kind)in payload.items():
  if not name.endswith('.png')or 'MipMap' in name or name in ['res/items.png','res/terrain.png','res/item/bed.png','res/misc/dial.png','res/misc/watercolor.png','res/terrain/moon.png']:continue
  tail=name.removeprefix('res/');target=None;im=Image.open(BytesIO(data)).convert('RGBA');evidence={'source':'Data/x16Data.pck:'+name}
  if tail.startswith('textures/blocks/'):
   base=Path(tail).stem;base={'water':'water_still','lava':'lava_still','redstoneLight_lit':'redstone_lamp_on','fire_0':'fire_layer_0','fire_1':'fire_layer_1'}.get(base,base);target=material(base,'blocks')
  elif tail.startswith('textures/items/'):
   base=Path(tail).stem
   if base in ['clock','compass']:
    frames=im.height//im.width;count=64 if base=='clock'else 32
    for i in range(count):emit(material(base+'_'+str(i).zfill(2),'items'),im.crop((0,i*frames//count*im.width,im.width,(i*frames//count+1)*im.width)),dict(evidence,frame=i*frames//count))
    continue
  elif tail.startswith('mob/'):
   n=tail[4:-4]
   if n.startswith('parrot/'):omitted.append({'name':name,'reason':'Parrots are absent from 1.11.2'});continue
   if n=='shulker/endergolem':continue  # Baked with its native per-color material below.
   n=entity_alias.get(n,n);target='assets/minecraft/textures/entity/'+n+'.png'
  elif tail.startswith('armor/'):
   n=Path(tail).stem
   if n in armor and n.endswith('_b'):n=armor[n]
   else:
    n=n.rsplit('_',1);n=armor.get(n[0],n[0])+'_layer_'+n[1]
   target='assets/minecraft/textures/models/armor/'+n+'.png'
  else:
   other={'art/kz.png':'painting/paintings_kristoffer_zetterstrand.png','particles.png':'particle/particles.png','terrain/moon_phases.png':'environment/moon_phases.png','terrain/sun.png':'environment/sun.png','item/arrows.png':'entity/projectiles/arrow.png','item/tipped_arrow.png':'entity/projectiles/tipped_arrow.png','item/book.png':'entity/enchanting_table_book.png','item/cart.png':'entity/minecart.png','item/chest.png':'entity/chest/normal.png','item/largechest.png':'entity/chest/normal_double.png','item/enderchest.png':'entity/chest/ender.png','item/trapped.png':'entity/chest/trapped.png','item/trapped_double.png':'entity/chest/trapped_double.png','item/sign.png':'entity/sign.png','item/elytra.png':'entity/elytra.png','item/lead_knot.png':'entity/lead_knot.png','item/armorstand/wood.png':'entity/armorstand/wood.png','item/banner/banner_base.png':'entity/banner_base.png','misc/grasscolor.png':'colormap/grass.png','misc/foliagecolor.png':'colormap/foliage.png','misc/mapbg.png':'map/map_background.png','misc/mapicons.png':'map/map_icons.png','misc/beacon_beam.png':'entity/beacon_beam.png','environment/snow.png':'environment/snow.png'}
   if tail.startswith('item/boat/'):other[tail]='entity/boat/'+Path(tail).name.replace('darkoak','darkoak')
   other['misc/end_gateway_beam.png']='entity/end_gateway_beam.png'
   if tail in ['misc/mapicons.png','misc/additionalmapicons.png']:
    emit('assets/legacyconsole/textures/ps4/maps/'+Path(tail).name,im,evidence)
    if tail.endswith('additionalmapicons.png'):continue
   if tail in other:target='assets/minecraft/textures/'+other[tail]
  if target not in valid:omitted.append({'name':name,'target':target,'reason':'No 1.11.2 resource path'});continue
  if '/entity/' in target and im.size!=(size:=Image.open(BytesIO(v.read(target))).size):
   if im.size==(64,32)and size==(64,64):
    # ImageBufferDownload's legacy biped UV extension, including mirrored left limbs.
    original=im;im=Image.new('RGBA',(64,64));im.paste(original,(0,0))
    for dst,src in [((20,48,24,52),(4,16,8,20)),((24,48,28,52),(8,16,12,20)),((16,52,20,64),(8,20,12,32)),((20,52,24,64),(4,20,8,32)),((24,52,28,64),(0,20,4,32)),((28,52,32,64),(12,20,16,32)),((36,48,40,52),(44,16,48,20)),((40,48,44,52),(48,16,52,20)),((32,52,36,64),(48,20,52,32)),((36,52,40,64),(44,20,48,32)),((40,52,44,64),(40,20,44,32)),((44,52,48,64),(52,20,56,32))]:im.paste(original.crop(src).transpose(Image.Transpose.FLIP_LEFT_RIGHT),dst[:2])
    evidence['adapter']='Java legacy 64x32 biped UV expansion'
   elif target.endswith('dragon_fireball.png'):pass # Full-UV quad; native 16px art needs no resampling.
   else:raise AssertionError((target,im.size,size))
  emit(target,im,evidence)
  if 'ANIM'in attrs:
   animation={};seq=attrs['ANIM']
   if seq:
    animation['frames']=[{'index':int(i),'time':int(t)}for i,t in re.findall(r'(\d+)\*(\d+)',seq)];animation['interpolate']=seq.startswith('#')
   files[target+'.mcmeta']=json.dumps({'animation':animation}).encode()
 # Preserve original Plastic colormaps for OptiFine's optional water-color bridge too.
 emit('assets/minecraft/mcpatcher/colormap/water.png',payload['res/misc/watercolor.png'][0],{'source':'Data/x16Data.pck:res/misc/watercolor.png'})
 # Match every currently used console bitmap to its native named Plastic equivalent.
 remaps={};conflicts=set();ui=project/'src/main/resources/assets/legacyconsole';base_dir=source.parent/'fui'
 for f in(source/'fui').glob('*.fui'):
  if not(base_dir/f.name).exists():continue
  normal,plastic=Fui(base_dir/f.name),Fui(f)
  for symbol in set(normal.exports)&set(plastic.exports):
   old,new=pieces(normal,symbol),pieces(plastic,symbol)
   if len(old)!=len(new)or not old:continue
   for i,((before,br),(after,ar))in enumerate(zip(old,new)):
    key=pixels(rgba(before));mapped=rgba(after)
    if key in remaps and pixels(remaps[key][0])!=pixels(mapped):conflicts.add(key)
    remaps[key]=(mapped,{'source':'Data/media.arc:'+f.name,'symbol':symbol,'piece':i})
 for f in(ui/'textures').rglob('*.png'):
  if any(p in f.parts for p in ['prompts','tutorial']):continue
  try:key=pixels(Image.open(f))
  except Exception:continue
  if key in remaps and key not in conflicts and f.stat().st_size>100:
   im,evidence=remaps[key];emit('assets/legacyconsole/'+str(f.relative_to(ui)),im,evidence)
 # Direct symbols are more robust than image matching for sprites changed by earlier builds.
 for f in(source/'fui').glob('*.fui'):
  movie=Fui(f)
  for name,(kind,idx)in movie.exports.items():
   if kind!=3:continue
   im=rgba(movie.images[idx]['bytes']);e={'source':'Data/media.arc:'+f.name,'symbol':name}
   for folder in ['ps4/workstations','ps4/crafting','ps4/riding','ps4/information','lce/hud']:
    path=ui/'textures'/folder/(name.lower()+'.png')
    if path.exists():emit('assets/legacyconsole/textures/'+folder+'/'+name.lower()+'.png',im,e)

 # Named panel pieces used by the console crafting and container adapters.
 graphics=Fui(source/'fui/skinHDGraphicsInGame.fui')
 for symbol in ['FJ_Panel9Grid','FJ_SquareRecessedPanel','FJ_SquareRecessedPanelEnchant','FJ_PointerTextPanel']:
  for i,(data,rect)in enumerate(pieces(graphics,symbol)):
   for path in (ui/'textures').rglob(symbol.lower()+'_'+str(i)+'.png'):
    emit('assets/legacyconsole/'+str(path.relative_to(ui)),rgba(data),{'source':'Data/media.arc:skinHDGraphicsInGame.fui','symbol':symbol,'piece':i})
 # Both Java resolution families use the original PS4 HD artwork, sampled at their UI size.
 menu=Fui(source/'fui/skinHDGraphics.fui')
 widget_symbols={'menu_button':'FJ_MainMenuButton_Norm','menu_button_selected':'MainMenuButton_Over','checkbox':'FJ_Tickbox_Background','checkbox_selected':'Tickbox_Over','tick':'Tick','slider':'FJ_Slider_Background','slider_highlight':'SliderBackgroundHighlight','slider_handle':'Slider_Graphic','slider_outline':'MainMenuButton_Outline','text_background':'TextInputBG','text_border':'TextInputBGBorder','text_selected_border':'TextInputSelectedBorder','pack_outline':'TexturePackSelectorBorder','scroll_arrow':'scrollRight'}
 for target,symbol in widget_symbols.items():
  ps=pieces(menu,symbol)
  if not ps:continue
  if len(ps)==1 and ps[0][1]is None:im=rgba(ps[0][0])
  elif all(rect is not None and tuple(round(v)for v in rect[2:])==rgba(data).size for data,rect in ps):
   x=min(r[0]for _,r in ps);y=min(r[1]for _,r in ps);w=max(r[0]+r[2]for _,r in ps)-x;h=max(r[1]+r[3]for _,r in ps)-y
   im=Image.new('RGBA',(round(w),round(h)))
   for data,r in ps:im.alpha_composite(rgba(data),(round(r[0]-x),round(r[1]-y)))
  else:continue
  for resolution in ['sd','hd']:
   path='assets/legacyconsole/textures/lce/widgets/'+resolution+'/'+target+'.png'
   if(project/'src/main/resources'/path).exists():emit(path,im,{'source':'Data/media.arc:skinHDGraphics.fui','symbol':symbol,'adapter':'Native bitmap or losslessly assembled nine-grid pieces'})

 # Menus use matching display lists and skin assets, including pack-specific solid/bitmap backgrounds.
 from export_menus155 import export as export_menus
 export_menus(base_dir,source/'fui',emit)

 # Original Orbis JPEG bytes. These use the shared Default panorama timelines.
 panorama=Fui(source/'fui/skinHDOrbis.fui')
 for name,symbol in [('day','Panorama_Background_S'),('night','Panorama_Background_N')]:
  kind,index=panorama.exports[symbol];assert kind==3
  image=panorama.images[index]
  assert image['size']==(1230,216) and image['bytes'].startswith(b'\xff\xd8')
  emit('assets/legacyconsole/textures/ps4/panorama/'+name+'.jpg',image['bytes'],
       {'source':'Data/media.arc:skinHDOrbis.fui','symbol':symbol,'adapter':'Original JPEG bytes; shared native timeline'})

 # Bed item: original two console layers, colored using the native Plastic red-bed palette.
 cb=payload['colours.col'][0];p=0;count=struct.unpack_from('>I',cb,4)[0];p=8;colors={}
 for _ in range(count):
  n=struct.unpack_from('>H',cb,p)[0];p+=2;name=cb[p:p+n].decode();p+=n;color=struct.unpack_from('>I',cb,p)[0];p+=4;colors[name]=color
 red=colors['Bed_Red'];base=atlas_images['items','bed'];mask=atlas_images['items','bed_overlay'];tint=Image.new('RGBA',mask.size,((red>>16)&255,(red>>8)&255,red&255,255));layer=ImageChops.multiply(mask,tint);base=Image.alpha_composite(base,layer)
 emit(material('bed','items'),base,{'source':'Data/x16Data.pck:res/items.png','native_name':'bed + bed_overlay','palette_key':'Bed_Red','rgb':red})

 # BedModel 0x607340: one 16x32x6 mattress, four frame rails, four legs.
 # BedRenderer 0x607920 draws tinted first-half art, then white second-half overlay.
 raw=Image.open(BytesIO(payload['res/item/bed.png'][0])).convert('RGBA')
 bed=Image.alpha_composite(ImageChops.multiply(raw.crop((0,0,64,64)),Image.new('RGBA',(64,64),((red>>16)&255,(red>>8)&255,red&255,255))),raw.crop((0,64,64,128)))
 native_bed=json.loads((Path(__file__).parent/'bed155.json').read_text())
 emit(material('plastic_red_bed','blocks'),bed,{'source':'Data/x16Data.pck:res/item/bed.png','palette_key':'Bed_Red','rgb':red,'adapter':'BedRenderer tinted first half + white V+0.5 overlay','native_renderer':native_bed['renderer']})
 for head in [True,False]:
  start,end=(0,16)if head else(16,32);offset=16 if head else 0;elements=[]
  for box in native_bed['boxes']:
   x,y,z=box['position'];dx,dy,dz=box['size'];u,v=box['uv'];lo=max(y,start);hi=min(y+dy,end)
   if hi<=lo:continue
   va=v+dz+lo-y;vb=v+dz+hi-y
   # ModelBox face UVs after the native X rotation and the canonical south-facing
   # block transform (16-X, 9-Z, 32-Y). Clip UVs with the two Java block halves.
   rects={'up':[u+dz+dx,vb,u+dz,va],
          'down':[u+2*dz+dx,va,u+2*dz+2*dx,vb],
          'east':[u+dz,vb,u,va],
          'west':[u+dz+dx,va,u+2*dz+dx,vb]}
   if lo==y:rects['south']=[u+dz+dx,v+dz,u+dz,v]
   if hi==y+dy:rects['north']=[u+dz+dx,v+dz,u+dz+2*dx,v]
   elements.append({'from':[16-x-dx,9-z-dz,32-hi-offset],
                    'to':[16-x,9-z,32-lo-offset],
                    'faces':{face:{'texture':'#bed','uv':[n/4 for n in uv],**({'rotation':90}if face in ['east','west']else{})}for face,uv in rects.items()}})
  assert len(elements)==6
  files['assets/minecraft/models/block/bed_'+('head'if head else'foot')+'.json']=json.dumps({'textures':{'bed':'blocks/plastic_red_bed','particle':'blocks/plastic_red_bed'},'elements':elements}).encode()
 # Source shulker's base and color mask provide all sixteen 1.11 shulker-box variants.
 raw=Image.open(BytesIO(payload['res/mob/shulker/endergolem.png'][0])).convert('RGBA')
 for color in ['white','orange','magenta','light_blue','yellow','lime','pink','gray','silver','cyan','purple','blue','brown','green','red','black']:
  key='Shulker_Box_'+{'lime':'Light_Green','gray':'Grey'}.get(color,color.title());rgb=colors[key]
  skin=Image.alpha_composite(ImageChops.multiply(raw.crop((0,0,64,64)),Image.new('RGBA',(64,64),((rgb>>16)&255,(rgb>>8)&255,rgb&255,255))),raw.crop((0,64,64,128)))
  emit('assets/minecraft/textures/entity/shulker/shulker_'+color+'.png',skin,{'source':'Data/x16Data.pck:res/mob/shulker/endergolem.png','palette_key':key,'rgb':rgb,'adapter':'Colored first-half shell + white second-half overlay'})
  emit(material('shulker_top_'+color,'blocks'),skin.crop((16,0,32,16)),{'source':'Data/x16Data.pck:res/mob/shulker/endergolem.png','palette_key':key,'rect':[16,0,32,16]})
 # Native FUI label colors are pack data too, rather than a recolor guessed from its panels.
 label_colors={}
 for f in (source/'fui').glob('*.fui'):
  movie=Fui(f)
  for name,(kind,idx)in movie.exports.items():
   if kind!=2:continue
   definition=movie.defs[idx];frame=movie.frames[definition[1]]
   if frame['count']!=1:continue
   node=movie.geometry[frame['start']]
   if node['header'][1]&255==5:
    value=movie.textfields[node['header'][3]]['color'];label_colors[name]=((value&255)<<24)|(value>>8)
 files['assets/legacyconsole/plastic_ui_style.json']=json.dumps(label_colors,sort_keys=True).encode()
 # OptiFine's documented color properties extend the native maps to fixed foliage/potion colors.
 props={'lilypad':colors['Tile_WaterLily']}
 for native,java in [('Foliage_Birch','birch'),('Foliage_Evergreen','pine')]:
  rgb=colors[native]
  emit('assets/minecraft/mcpatcher/colormap/'+java+'.png',Image.new('RGB',(256,256),((rgb>>16)&255,(rgb>>8)&255,rgb&255)),{'source':'Data/x16Data.pck:colours.col','palette_key':native,'rgb':rgb,'adapter':'G5 fixed-color colormap'})
 for source_key,target in [('Effect_MovementSpeed','moveSpeed'),('Effect_MovementSlowDown','moveSlowdown'),('Effect_Heal','heal'),('Effect_DigSlowdown','digSlowDown'),('Effect_DigSpeed','digSpeed'),('Effect_Invisiblity','invisibility'),('Effect_DamageBoost','damageBoost'),('Effect_Harm','harm'),('Effect_Jump','jump'),('Effect_Confusion','confusion'),('Effect_Regeneration','regeneration'),('Effect_DamageResistance','resistance'),('Effect_FireResistance','fireResistance'),('Effect_WaterBreathing','waterBreathing'),('Effect_Blindness','blindness'),('Effect_NightVision','nightVision'),('Effect_Hunger','hunger'),('Effect_Weakness','weakness'),('Effect_Poison','poison'),('Effect_Wither','wither'),('Effect_HealthBoost','healthBoost'),('Effect_Absorption','absorption'),('Effect_Saturation','saturation'),('Effect_Levitation','levitation'),('Effect_Luck','luck'),('Effect_BadLuck','unluck')]:
  if source_key in colors:props['potion.'+target]=colors[source_key]
 props.pop('potion.unluck',None) # G5 rejects this entry on 1.11.2; retain the native value in the audit palette.
 props['potion.water']=colors['Potion_BaseColour'];props['armor.default']=colors['Armour_Default_Leather_Colour'];props['fog.end']=colors['End_Fog_Colour']
 for native,java in [('None','air'),('Grass','grass'),('Sand','sand'),('Cloth','cloth'),('Fire','tnt'),('Ice','ice'),('Metal','iron'),('Plant','foliage'),('Clay','clay'),('Dirt','dirt'),('Stone','stone'),('Water','water'),('Wood','wood'),('Quartz','quartz'),('Gold','gold'),('Diamond','diamond'),('Lapis','lapis'),('Emerald','emerald'),('Podzol','podzol'),('Nether','netherrack'),('Snow','white')]:props['map.'+java]=colors['Material_'+native]
 for native,java in [('Orange','orange'),('Magenta','magenta'),('Light_Blue','light_blue'),('Yellow','yellow'),('Light_Green','lime'),('Pink','pink'),('Grey','gray'),('Silver','silver'),('Cyan','cyan'),('Purple','purple'),('Blue','blue'),('Brown','brown'),('Green','green'),('Red','red'),('Black','black')]:props['map.'+java]=colors['Material_Color_'+native]
 eggs={'Sheep':'sheep','Ocelot':'ocelot','Donkey':'donkey','Squid':'squid','Ghast':'ghast','PigZombie':'zombie_pigman','Llama':'llama','Stray':'stray','Endermite':'endermite','Shulker':'shulker','Rabbit':'rabbit','Guardian':'guardian','Blaze':'blaze','Vindication_Illager':'vindication_illager','Mule':'mule','Creeper':'creeper','Evocation_Illager':'evocation_illager','Wolf':'wolf','Zombie_Villager':'zombie_villager','Enderman':'enderman','Skeleton':'skeleton','Zombie':'zombie','Skeleton_Horse':'skeleton_horse','Pig':'pig','Slime':'slime','CaveSpider':'cave_spider','Silverfish':'silverfish','LavaSlime':'magma_cube','Wither_Skeleton':'wither_skeleton','Cow':'cow','Chicken':'chicken','MushroomCow':'mooshroom','Villager':'villager','Bat':'bat','Witch':'witch','Horse':'horse','ElderGuardian':'elder_guardian','ZombieHorse':'zombie_horse','Husk':'husk','Vex':'vex','PolarBear':'polar_bear'}
 for native,java in eggs.items():
  for i,part in [(1,'shell'),(2,'spots')]:
   for spelling in ['Colour','Color']:
    key='Mob_'+native+'_'+spelling+str(i)
    if key in colors:props['egg.'+part+'.'+java]=colors[key]
 files['assets/minecraft/mcpatcher/color.properties']=('\n'.join(k+'='+format(v,'06x')for k,v in sorted(props.items()))+'\n').encode()

 from read_languages import read_languages
 languages=read_languages(meta['languages.loc'][0])
 files['pack.mcmeta']=json.dumps({'pack':{'pack_format':3,'description':languages['en-EN']['IDS_TP_DESCRIPTION']}},ensure_ascii=False).encode()
 files['assets/legacyconsole/pack_information.json']=json.dumps({'languages':languages,'source':'TexturePack.pck:languages.loc'},ensure_ascii=False).encode()
 emit('assets/legacyconsole/textures/pack_comparison.png',info['comparison.png'][0],{'source':'TexturePack.pck:x16/x16Info.pck:comparison.png','adapter':'Original PNG bytes, no color conversion'})
 files['pack.png']=info['icon.png'][0]
 manifest={'repository':'Nejirus/mcps4155','revision':REV,'sources':{n:sha((source/n).read_bytes())for n in ['Data/x16Data.pck','Data/media.arc','TexturePack.pck']},'native_atlas':{'eboot_sha256':'4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224','capture_sha256':sha((Path(__file__).parent/'atlas155.json').read_bytes()),'registrations':len(tables)},'textures':proof,'omitted':omitted,'palette':colors}
 out=ui/'packs/plastic-1.11.2-v6.zip';out.parent.mkdir(exist_ok=True)
 with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED)as z:
  for name,data in sorted(files.items()):
   entry=zipfile.ZipInfo(name,(1980,1,1,0,0,0));entry.compress_type=zipfile.ZIP_DEFLATED;z.writestr(entry,data)
 (ui/'plastic_pack.json').write_text(json.dumps(manifest,indent=2)+'\n');print('textures',len(proof),'ui',sum(n.startswith('assets/legacyconsole')for n in proof),'omitted',len(omitted),'ZIP',out.stat().st_size)
if __name__=='__main__':
 a=argparse.ArgumentParser();a.add_argument('--source',type=Path,required=True);a.add_argument('--project',type=Path,required=True);a.add_argument('--vanilla',type=Path,required=True);x=a.parse_args();export(x.source,x.project,x.vanilla)
