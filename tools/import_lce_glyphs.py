"""Export original normal tooltip frames, without fitting their bitmaps to a box.
Usage: python tools/import_lce_glyphs.py /path/to/pinned/MinecraftLCE-7thGen
Requires Pillow for lossless PNG encoding. No artwork is synthesized or resampled.
"""
import hashlib,json,struct,sys,zlib
from pathlib import Path
from PIL import Image
from lce_swf import Movie,frames,swf,rect

project=Path(__file__).resolve().parents[1]
checkout=Path(sys.argv[1])
target=project/'src/main/resources/assets/legacyconsole'
revision='acff48c2c7e18406fd6000b56945746ca9a6eb69'
sha=lambda b:hashlib.sha256(b).hexdigest()
identity=[1,0,0,1,0,0]
def mul(a,b):
 return [a[0]*b[0]+a[2]*b[1],a[1]*b[0]+a[3]*b[1],a[0]*b[2]+a[2]*b[3],a[1]*b[2]+a[3]*b[3],a[0]*b[4]+a[2]*b[5]+a[4],a[1]*b[4]+a[3]*b[5]+a[5]]
def transform(r,m):
 points=[(m[0]*x+m[2]*y+m[4],m[1]*x+m[3]*y+m[5]) for x in [r[0],r[1]] for y in [r[2],r[3]]]
 return [min(x for x,y in points),max(x for x,y in points),min(y for x,y in points),max(y for x,y in points)]
def union(rects):return [min(r[0] for r in rects),max(r[1] for r in rects),min(r[2] for r in rects),max(r[3] for r in rects)]
def decode(b):
 identifier,fmt,w,h=struct.unpack_from('<HBHH',b)
 if fmt==5:raw=zlib.decompress(b[7:])
 elif fmt==3:
  count=b[7]+1;indexed=zlib.decompress(b[8:]);palette=indexed[:count*4];raw=bytearray();stride=(w+3)&~3
  for y in range(h):
   for x in range(w):
    i=indexed[count*4+y*stride+x]*4;r,g,bl,a=palette[i:i+4];raw.extend([a,r,g,bl])
 else:raise ValueError(('bitmap format',fmt))
 rgba=bytearray()
 for i in range(0,len(raw),4):
  a,r,g,bl=raw[i:i+4];rgba.extend([min(255,round(v*255/a)) if a else 0 for v in [r,g,bl]]+[a])
 return Image.frombytes('RGBA',(w,h),bytes(rgba))
buttons={'ButtonA':'cross','ButtonB':'circle','ButtonX':'square','ButtonY':'triangle','ButtonLeftBumper':'left_bumper','ButtonRightBumper':'right_bumper','ButtonLeftTrigger':'left_trigger','ButtonRightTrigger':'right_trigger','ButtonLS':'left_stick_button','ButtonRS':'right_stick_button','ButtonLeftStick':'left_stick','ButtonRightStick':'right_stick','ButtonStart':'start_button','ButtonBack':'back_button','ButtonDpadU':'dpad_up','ButtonDpadD':'dpad_down','ButtonDpadL':'dpad_left','ButtonDpadR':'dpad_right'}
states={'Button_A':'cross','Button_B':'circle','Button_X':'square','Button_Y':'triangle','Button_LeftBumper':'left_bumper','Button_RightBumper':'right_bumper','Button_LeftTrigger':'left_trigger','Button_RightTrigger':'right_trigger','Button_LeftStick':'left_stick'}
def source_space(units):
 original='Minecraft.Client/Common/Media/'+('skinHDGraphics.swf' if units==3 else 'skinGraphics.swf')
 movie_tags=swf(checkout/original)['tags'];font_height=font_id=None
 for t,b in movie_tags:
  if t==37 and struct.unpack_from('<H',b)[0]==32:
   bounds,i=rect(b,2);assert b[i:i+2]==bytes.fromhex('8d32')
   font_id,font_height=struct.unpack_from('<HH',b,i+2)
 for t,b in movie_tags:
  if t!=75 or struct.unpack_from('<H',b)[0]!=font_id:continue
  flags=b[2];name_length=b[4];i=5+name_length
  count=struct.unpack_from('<H',b,i)[0];i+=2
  stride=4 if flags&8 else 2
  code_offset=struct.unpack_from('<I' if stride==4 else '<H',b,i+count*stride)[0]
  pos=i+code_offset
  codes=struct.unpack_from('<'+('H' if flags&4 else 'B')*count,b,pos)
  pos+=count*(2 if flags&4 else 1)
  assert flags&128
  advances=struct.unpack_from('<'+'h'*count,b,pos+6)
  advance=dict(zip(codes,advances))[32]
  return font_height/20*advance/20480/units
 raise ValueError('Missing original tooltip font space advance')

assets=[];sources=[];families={}
for family,folder,filename,units in [('ps4','OrbisMedia','skinOrbis',2),('ps4_hd','OrbisMedia','skinHDOrbis',3),('ps3','PS3Media','skinPS3',2),('xboxone','DurangoMedia','skinDurango',2),('xboxone_hd','DurangoMedia','skinHDDurango',3),('xbox360','Windows64Media','skinWin',2),('xbox360_hd','Windows64Media','skinHDWin',3)]:
 original='Minecraft.Client/'+folder+'/Media/'+filename+'.swf';movie=Movie(checkout/original);source_hash=sha((checkout/original).read_bytes());sources.append(dict(path=original,sha256=source_hash));exported={}
 def bitmap(identifier):
  if identifier not in exported:
   t,b=movie.defs[identifier];assert t==36
   im=decode(b);path='lce/prompts/'+family+'/'+str(identifier);p=target/'textures'/(path+'.png');p.parent.mkdir(parents=True,exist_ok=True);im.save(p)
   assets.append(dict(source=original,source_sha256=source_hash,destination=p.relative_to(project).as_posix(),sha256=sha(p.read_bytes()),bitmap_id=identifier,width=im.width,height=im.height,rgba_sha256=sha(im.tobytes())))
   exported[identifier]=(path,im.width,im.height)
  return exported[identifier]
 def visit(identifier,mat=identity):
  t,b=movie.defs[identifier];layers=[];bounds=[]
  if t==39:
   for n in frames(b)[0]['nodes']:
    assert not n.get('color') or n['color']==[1,1,1,1],n
    ls,rs=visit(n.get('id',movie.names.get(n.get('class'))),mul(mat,n.get('matrix',identity)));layers.extend(ls);bounds.extend(rs)
  elif t in [2,22,32,83]:
   r,fs=movie.shape(identifier);bounds.append(transform(r,mat))
   for f in fs:
    if f.get('bitmap',65535)==65535:continue
    path,w,h=bitmap(f['bitmap']);m=mul(mat,f['matrix']);assert abs(m[1])+abs(m[2])<.001,m
    layers.append(dict(path=path,x=m[4],y=m[5],width=w*m[0],height=h*m[3]))
  elif t==36:
   path,w,h=bitmap(identifier);bounds.append(transform([0,w,0,h],mat));assert abs(mat[1])+abs(mat[2])<.001
   layers.append(dict(path=path,x=mat[4],y=mat[5],width=w*mat[0],height=h*mat[3]))
  else:raise ValueError((identifier,t))
  return layers,bounds
 glyphs={}
 for f in frames(movie.defs[movie.names['FJ_Tooltips']][1]):
  if f['label'] not in states:continue
  layers=[];bounds=[]
  for n in f['nodes']:
   ls,rs=visit(n.get('id',movie.names.get(n.get('class'))),n.get('matrix',identity));layers.extend(ls);bounds.extend(rs)
  glyphs[states[f['label']]]=dict(bounds=union(bounds),layers=layers,frame=f['label'])
 for symbol,name in buttons.items():
  if name in glyphs:continue
  layers,bounds=visit(movie.names[symbol]);glyphs[name]=dict(bounds=union(bounds),layers=layers,symbol=symbol)
 families[family]=dict(units=units,space=source_space(units),textY=14,textBottom=38 if units==2 else 49,textInset=2,textGutter=4,glyphs=glyphs)
for original in ['Minecraft.Client/Common/UI/UIComponent_Tooltips.cpp','Minecraft.Client/Common/UI/UIScene.cpp','Minecraft.Client/Common/UI/UIController.cpp','Minecraft.Client/Common/UI/IUIScene_CraftingMenu.cpp','Minecraft.Client/Common/Media/skin.swf','Minecraft.Client/Common/Media/skinHD.swf','Minecraft.Client/Common/Media/skinGraphics.swf','Minecraft.Client/Common/Media/skinHDGraphics.swf','Minecraft.Client/Common/Media/ToolTips720.swf','Minecraft.Client/Common/Media/ToolTips1080.swf','Minecraft.Client/Common/Media/Crafting2x2Menu720.swf','Minecraft.Client/Common/Media/Crafting2x2Menu1080.swf','Minecraft.Client/Common/Media/Crafting3x3Menu720.swf','Minecraft.Client/Common/Media/Crafting3x3Menu1080.swf']:
 sources.append(dict(path=original,sha256=sha((checkout/original).read_bytes())))
metrics=target/'glyphs.json';metrics.write_text(json.dumps(families,indent=2)+'\n')
manifest=dict(repository='https://github.com/chrisGrando/MinecraftLCE-7thGen',revision=revision,assets=assets,sources=sources,metrics=dict(destination=metrics.relative_to(project).as_posix(),sha256=sha(metrics.read_bytes())),ports=['Normal FJ_Tooltips timeline frames: original bitmap layers, source bounds and display-list transforms.','FJ_ToolTip.UpdateText: text starts at glyph right bound, with the original TextField inset/gutter.','ToolTips.UpdateLayout: common Button A height sets the baseline, 5% safe zone on both axes, sequential widths and two trailing spaces.',
'Mojangles7 DefineFont3 space advance 10240 / 20480 em: 10 source pixels at font size 20 (720p) or 15 at size 30 (1080p), both 5 GUI units.','IUIScene_CraftingMenu.UpdateTooltips: paired bumper prompts and Change Group in the bottom action strip.'],adaptations=['Java FontRenderer supplies the translated labels and their text widths; LCE font rasterization is not emulated.','PS3 keeps its original 720p skin; PS4, Xbox One and Windows Xbox symbols use the 1080 skin at 1080p and above. 1440p and 4K scale that layout.','Additional Java actions retain their existing bindings. Symbols absent from the normal tooltip timeline use the original exported Button symbols at their natural source scale.','How to Play retains its Java instruction list, resized to accommodate natural symbol dimensions.'])
(project/'LCE-GLYPHS.json').write_text(json.dumps(manifest,indent=2)+'\n');print('Exported',len(assets),'original bitmaps;',sum(len(f['glyphs']) for f in families.values()),'glyph frames/symbols')
