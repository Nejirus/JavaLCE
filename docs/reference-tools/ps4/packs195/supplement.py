"""Fill 1.17 blocks/items/new-mob assets from a user-supplied modern pack.

Existing 1.95 entries and every menu/panorama remain authoritative. Do not copy
modern shaders, item definitions, models, overlays, or newer-version registries.
Smithing art gets a separate namespace used only by the 1.17 smithing screen.
"""
import argparse,hashlib,json,zipfile
from pathlib import Path
from io import BytesIO
from PIL import Image

def sha(b):return hashlib.sha256(b).hexdigest()
NEW_MOBS=('bee/','piglin/','hoglin/','axolotl/','goat/','strider/','squid/glow_squid.png','banner/piglin.png','shield/piglin.png','spyglass.png')
SMITHING={
 'gui/sprites/tiles/small_panel.png':'panel.png',
 'gui/sprites/container/icon_holder.png':'slot.png',
 'gui/sprites/container/slot_highlight.png':'highlight.png',
 'gui/sprites/container/smithing_hammer.png':'smithing_hammer.png',
 'gui/sprites/container/arrow.png':'arrow.png',
 'gui/sprites/container/error_cross.png':'error_cross.png'}
def supplement(pack,supplied,vanilla,audit,entities=False):
 with zipfile.ZipFile(pack)as z:files={n:z.read(n)for n in z.namelist()}
 original={n:sha(b)for n,b in files.items()};proof=json.loads(audit.read_text())['textures'] if audit.exists() else {};rejected=[]
 with zipfile.ZipFile(supplied)as src,zipfile.ZipFile(vanilla)as v:
  valid=set(v.namelist());prefix='assets/minecraft/textures/'
  for name in src.namelist():
   if name in files or not name.startswith(prefix) or not name.endswith('.png')or name not in valid:continue
   tail=name[len(prefix):]
   if not(tail.startswith(('block/','item/','models/armor/netherite_'))or tail.startswith('entity/')and (entities or tail[7:].startswith(NEW_MOBS))):continue
   data=src.read(name);image=Image.open(BytesIO(data));reference=Image.open(BytesIO(v.read(name)))
   animated= name+'.mcmeta'in src.namelist()
   # Animation frames use square UVs. Static entity UVs must have the same aspect ratio.
   if tail.startswith('entity/')and image.width*reference.height!=image.height*reference.width:
    rejected.append({'path':name,'reason':'Different model UV aspect ratio','source_size':image.size,'target_size':reference.size});continue
   files[name]=data;proof[name]={'entry':name,'sha256':sha(data),'size':image.size}
   if animated:
    metadata=json.loads(src.read(name+'.mcmeta'))
    if 'animation'in metadata:
     animation=metadata['animation'];frame_width=animation.get('width',min(image.width,image.height));frame_height=animation.get('height',min(image.width,image.height))
     assert frame_width>0 and frame_height>0 and image.width%frame_width==0 and image.height%frame_height==0,name
     count=(image.width//frame_width)*(image.height//frame_height)
     if 'frames' in animation:
      available=[];missing=[]
      for frame in animation['frames']:
       index=frame if isinstance(frame,int) else frame['index']
       if 0<=index<count:available.append(frame)
       else:missing.append(index)
      if missing:
       proof[name]['animation_adapter']={'missing_source_frame_indices':sorted(set(missing)),'behavior':'Retain source frames present in the image; omit references to absent frames.'}
       if available:animation['frames']=available
       else:animation.pop('frames')
     files[name+'.mcmeta']=json.dumps({'animation':animation},sort_keys=True).encode()
  for relative,target in ({} if entities else SMITHING).items():
   name='assets/legacy/textures/'+relative
   if name not in src.namelist():continue
   path='assets/legacyconsole/textures/modern/smithing/'+target;files[path]=src.read(name);proof[path]={'entry':name,'sha256':sha(files[path])}
   if name+'.mcmeta'in src.namelist():files[path+'.mcmeta']=src.read(name+'.mcmeta')
 # Existing native content is byte-for-byte preserved.
 assert all(sha(files[n])==digest for n,digest in original.items())
 temporary=pack.with_suffix('.tmp')
 with zipfile.ZipFile(temporary,'w',zipfile.ZIP_DEFLATED)as out:
  for name,data in sorted(files.items()):
   entry=zipfile.ZipInfo(name,(1980,1,1,0,0,0));entry.compress_type=zipfile.ZIP_DEFLATED;out.writestr(entry,data)
 temporary.replace(pack)
 audit.write_text(json.dumps({'uploaded_archive':supplied.name,'archive_sha256':sha(supplied.read_bytes()),'target':'Minecraft 1.17.1','preserved_native_entries':len(original),'textures':proof,'rejected':rejected},indent=2)+'\n')
 print(supplied.name,'added',len(proof),'rejected',len(rejected),flush=True)
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--pack',type=Path,required=True);p.add_argument('--supplied',type=Path,required=True);p.add_argument('--vanilla',type=Path,required=True);p.add_argument('--audit',type=Path,required=True);p.add_argument('--entities',action='store_true',help='Fill remaining compatible entity paths after native export');a=p.parse_args();supplement(a.pack,a.supplied,a.vanilla,a.audit,a.entities)
