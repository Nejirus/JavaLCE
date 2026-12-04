"""Import a supplied compatible brown-mooshroom atlas without its unused canvas.

The explicit 1_21_5 entry retains the 1.17 CowModel 64x32 UV chart. Its lower
half is transparent; the root image has a different layout and is not used.
No painting, stretching, resampling or recoloring is performed.
"""
import argparse,json,zipfile,hashlib
from pathlib import Path
from io import BytesIO
from PIL import Image

def convert(pack,supplied,audit,entry='1_21_5/assets/minecraft/textures/entity/cow/brown_mooshroom.png'):
 with zipfile.ZipFile(supplied)as z:data=z.read(entry)
 image=Image.open(BytesIO(data)).convert('RGBA');assert image.height in (image.width,image.width//2) and image.width%64==0
 height=image.width//2
 assert image.crop((0,height,image.width,image.height)).getchannel('A').getbbox()is None,'Atlas contains art outside the legacy UV chart'
 result=image.crop((0,0,image.width,height));buffer=BytesIO();result.save(buffer,format='PNG',optimize=True);converted=data if image.height==height else buffer.getvalue()
 with zipfile.ZipFile(pack)as z:files={n:z.read(n)for n in z.namelist()}
 target='assets/minecraft/textures/entity/cow/brown_mooshroom.png';assert target not in files;files[target]=converted;temp=pack.with_suffix('.tmp')
 with zipfile.ZipFile(temp,'w',zipfile.ZIP_DEFLATED)as z:
  for name,payload in sorted(files.items()):
   info=zipfile.ZipInfo(name,(1980,1,1,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED;z.writestr(info,payload)
 temp.replace(pack)
 proof=json.loads(audit.read_text());proof['textures'][target]={'entry':entry,'sha256':hashlib.sha256(converted).hexdigest(),'source_sha256':hashlib.sha256(data).hexdigest(),'source_size':image.size,'size':result.size,'adapter':('Direct compatible 64x32-scaled atlas from the explicit supplied entry; no pixel changes.' if image.height==height else 'Crop only the unused transparent lower half of the explicit compatible cow atlas; retain the 64x32 UV coordinates and native pixel scale.')};proof['rejected']=[r for r in proof['rejected']if r['path']!=target]
 provenance=supplied.with_suffix('.provenance.json')
 if provenance.exists():
  p=json.loads(provenance.read_text());proof.setdefault('archive_entries',{})[target]=p['entries'][entry]
 audit.write_text(json.dumps(proof,indent=2)+'\n');print(pack.name,'compatible cow atlas',result.size)
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--pack',type=Path,required=True);p.add_argument('--supplied',type=Path,required=True);p.add_argument('--audit',type=Path,required=True);a=p.parse_args();convert(a.pack,a.supplied,a.audit)
