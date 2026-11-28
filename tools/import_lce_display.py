"""Copy LCE HUD PNGs and losslessly decode the original console skin glyphs.
Usage: python3 tools/import_lce_display.py /path/to/MinecraftLCE-7thGen
Pillow is used only to encode the decoded bitmap; artwork is not redrawn.
"""
from pathlib import Path
import hashlib,json,shutil,struct,sys,zlib
from PIL import Image
project=Path(__file__).resolve().parents[1];source=Path(sys.argv[1]);target=project/'src/main/resources/assets/legacyconsole/textures/lce';assets=[]
buttons={'ButtonA':'cross','ButtonB':'circle','ButtonX':'square','ButtonY':'triangle','ButtonLeftBumper':'left_bumper','ButtonRightBumper':'right_bumper','ButtonLeftTrigger':'left_trigger','ButtonRightTrigger':'right_trigger','ButtonLS':'left_stick_button','ButtonRS':'right_stick_button','ButtonLeftStick':'left_stick','ButtonRightStick':'right_stick','ButtonStart':'start_button','ButtonBack':'back_button','ButtonDpadU':'dpad_up','ButtonDpadD':'dpad_down','ButtonDpadL':'dpad_left','ButtonDpadR':'dpad_right'}
def record(p,original,**more):assets.append(dict(source=original,destination=p.relative_to(project).as_posix(),sha256=hashlib.sha256(p.read_bytes()).hexdigest(),**more))
for platform,original in [('ps3','Minecraft.Client/PS3Media/Media/skinPS3.swf'),('xboxone','Minecraft.Client/DurangoMedia/Media/skinDurango.swf'),('ps4_hd','Minecraft.Client/OrbisMedia/Media/skinHDOrbis.swf'),('xboxone_hd','Minecraft.Client/DurangoMedia/Media/skinHDDurango.swf')]:
 data=(source/original).read_bytes();body=zlib.decompress(data[8:]) if data[:3]==b'CWS' else data[8:];n=body[0]>>3;offset=(5+4*n+7)//8+4;bitmaps={};names={}
 while offset+2<=len(body):
  h=struct.unpack_from('<H',body,offset)[0];offset+=2;tag,length=h>>6,h&63
  if length==63:length=struct.unpack_from('<I',body,offset)[0];offset+=4
  raw=body[offset:offset+length];offset+=length
  if tag==36:
   identifier,fmt,w,height=struct.unpack_from('<HBHH',raw)
   if fmt==5:bitmaps[identifier]=(w,height,zlib.decompress(raw[7:]))
   elif fmt==3:
    count=raw[7]+1;indexed=zlib.decompress(raw[8:]);palette=indexed[:count*4];pixels=bytearray();stride=(w+3)&~3
    for y in range(height):
     for x in range(w):
      i=indexed[count*4+y*stride+x]*4;r,g,b,a=palette[i:i+4];pixels.extend([a,r,g,b])
    bitmaps[identifier]=(w,height,bytes(pixels))
  if tag in (56,76):
   count=struct.unpack_from('<H',raw)[0];i=2
   for _ in range(count):
    identifier=struct.unpack_from('<H',raw,i)[0];i+=2;end=raw.index(0,i);names[raw[i:end].decode()]=identifier;i=end+1
  if tag==0:break
 for symbol,filename in buttons.items():
  identifier=names[symbol];w,h,raw=bitmaps[identifier];rgba=bytearray()
  for i in range(0,len(raw),4):
   a,r,g,b=raw[i:i+4];rgba.extend([min(255,round(v*255/a)) if a else 0 for v in [r,g,b]]+[a])
  p=target/platform/(filename+'.png');p.parent.mkdir(parents=True,exist_ok=True);Image.frombytes('RGBA',(w,h),bytes(rgba)).save(p)
  record(p,original,source_sha256=hashlib.sha256(data).hexdigest(),symbol=symbol,bitmap_id=identifier,width=w,height=h,rgba_sha256=hashlib.sha256(rgba).hexdigest())
for symbol,filename in buttons.items():
 original='Minecraft.Client/Common/Media/Graphics/X360ControllerIcons/'+symbol+'.png';p=target/'xbox360'/(filename+'.png');p.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(source/original,p);record(p,original)
for original in sorted((source/'Minecraft.Client/Common/Media/Graphics/HUD').glob('*.png')):
 if 'DragonHealth' in original.name:continue
 p=target/'hud'/original.name.lower();p.parent.mkdir(exist_ok=True);shutil.copyfile(original,p);record(p,original.relative_to(source).as_posix())
sources=['Minecraft.Client/ScreenSizeCalculator.cpp','Minecraft.Client/Gui.cpp','Minecraft.Client/Common/UI/UIScene_HUD.cpp','Minecraft.Client/Common/UI/UIController.cpp','Minecraft.Client/Common/UI/UIController.h','Minecraft.Client/Common/UI/UIComponent_Tooltips.cpp','Minecraft.Client/Common/Media/HUD720.swf','Minecraft.Client/Common/Media/HUD1080.swf','Minecraft.Client/Common/Media/skinHud.swf','Minecraft.Client/Common/Media/skinHDHud.swf','Minecraft.Client/Common/Media/MainMenu720.swf','Minecraft.Client/Common/Media/MainMenu1080.swf','Minecraft.Client/Common/Media/ToolTips720.swf','Minecraft.Client/Common/Media/ToolTips1080.swf']
manifest=dict(repository='https://github.com/chrisGrando/MinecraftLCE-7thGen',revision='acff48c2c7e18406fd6000b56945746ca9a6eb69',assets=assets,sources=[dict(path=p,sha256=hashlib.sha256((source/p).read_bytes()).hexdigest()) for p in sources],ports=['UIController menu repeat: first repeat after 300 ms; subsequent repeats every 100 ms.','Original HUD720/HUD1080 display lists and decompiled fourj.documents.Hud layout, scale, state and safe-zone code.','640x360 menu canvas: factor 2/3/4/6 at 720/1080/1440/2160 height; manual Java GUI scale remains available.'],adaptations=['The SDL2 canonical game-controller API maps physical button positions to LCE actions; glyph choice does not remap actions.','1080p assets/layout are proportionally scaled for 1440p and 2160p. Later Java features without LCE artwork use native assets.'])
previous=project/'LCE-DISPLAY-CONTROLLERS.json'
if previous.exists():
 old=json.loads(previous.read_text())
 if 'controller_database' in old:manifest['controller_database']=old['controller_database']
(project/'LCE-DISPLAY-CONTROLLERS.json').write_text(json.dumps(manifest,indent=2)+'\n');print('Imported',len(assets),'original HUD/glyph images.')
