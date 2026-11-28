"""Import unchanged LCE menu/list button pixels and original FJ_Button state data."""
from pathlib import Path
from collections import Counter
import hashlib,json,struct,sys,zlib
from PIL import Image
from lce_swf import Movie,frames,swf,rect,string
root=Path(__file__).resolve().parents[1];reference=Path(sys.argv[1]);sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
assets=[];skins={}
def bitmap(tag, raw):
    identifier, fmt, width, height = struct.unpack_from('<HBHH', raw)
    pixels = bytearray()
    if fmt == 5:
        data = zlib.decompress(raw[7:])
        assert len(data) == width * height * 4
        for i in range(0, len(data), 4):
            alpha, red, green, blue = data[i:i+4]
            if tag == 20: alpha = 255
            pixels.extend([min(255, round(c * 255 / alpha)) if alpha else 0
                           for c in (red, green, blue)] + [alpha])
    elif fmt == 3:
        count = raw[7] + 1
        data = zlib.decompress(raw[8:])
        channels = 4 if tag == 36 else 3
        palette = data[:count * channels]
        stride = (width + 3) & ~3
        for y in range(height):
            for x in range(width):
                i = data[count * channels + y * stride + x] * channels
                color = list(palette[i:i+channels])
                if channels == 3: color.append(255)
                else:
                    alpha = color[3]
                    color = [min(255,round(c*255/alpha)) if alpha else 0 for c in color[:3]]+[alpha]
                pixels.extend(color)
    else:
        raise ValueError('Unsupported source bitmap format: ' + str(fmt))
    return width, height, bytes(pixels)

for file,folder in [('skinGraphics.swf','sd'),('skinHDGraphics.swf','hd')]:
 source='Minecraft.Client/Common/Media/'+file;movie=Movie(reference/source);colors={}
 for symbol,name in [('FJ_MainMenuButton_Norm','menu_button'),('MainMenuButton_Over','menu_button_selected'),('ListButton_Over','list_button_selected')]:
  identifier=movie.names[symbol];tag,raw=movie.defs[identifier];w,h,rgba=bitmap(tag,raw)
  image=Image.frombytes('RGBA',(w,h),rgba);p=root/('src/main/resources/assets/legacyconsole/textures/lce/widgets/'+folder+'/'+name+'.png');p.parent.mkdir(parents=True,exist_ok=True);image.save(p)
  assets.append(dict(source=source,source_sha256=sha(reference/source),symbol=symbol,bitmap_id=identifier,destination=p.relative_to(root).as_posix(),width=w,height=h,rgba_sha256=hashlib.sha256(rgba).hexdigest(),sha256=sha(p)))
  colors[name]=Counter(image.get_flattened_data()).most_common(1)[0][0]
 fields={struct.unpack_from('<H',b)[0]:b for t,b in swf(movie.path)['tags'] if t==37};labels={}
 for symbol in ['FJ_Label','FJ_Label_Selected','FJ_Label_Disabled','FJ_Label_Inactive']:
  node=frames(movie.defs[movie.names[symbol]][1])[0]['nodes'][0];b=fields[node['id']];bounds,i=rect(b,2);f1,f2=b[i:i+2];i+=2
  font=struct.unpack_from('<H',b,i)[0] if f1&1 else None
  if f1&1:i+=2
  if f2&128:_,i=string(b,i)
  font_size=struct.unpack_from('<H',b,i)[0]/20 if f1&1 else None
  if f1&1:i+=2
  labels[symbol]=dict(font_id=font,font_size=font_size,rgba=list(b[i:i+4]))
 source_skin='Minecraft.Client/Common/Media/'+('skinHD.swf' if folder=='hd' else 'skin.swf');m=Movie(reference/source_skin)
 states=frames(m.defs[m.names['fourj.Buttons.FJ_MenuButton_Normal']][1])
 skins[folder]=dict(modal_face_rgba=colors,labels=labels,states=[dict(frame=i,**f) for i,f in enumerate(states)])
resource=root/'src/main/resources/assets/legacyconsole/menu_buttons.json';resource.write_text(json.dumps(skins,indent=2)+'\n')
sources=['Minecraft.Client/Common/Media/'+x for x in ['skin.swf','skinHD.swf','skinGraphics.swf','skinHDGraphics.swf','MainMenu720.swf','MainMenu1080.swf']]+['Minecraft.Client/Common/UI/'+x for x in ['UIControl.cpp','UIScene_MainMenu.cpp','UIScene_HelpAndOptionsMenu.cpp','UIController.cpp','UIBitmapFont.cpp','UIFontData.cpp']]
manifest=dict(repository='https://github.com/chrisGrando/MinecraftLCE-7thGen',revision='acff48c2c7e18406fd6000b56945746ca9a6eb69',assets=assets,sources=[dict(path=p,sha256=sha(reference/p)) for p in sources],data=[dict(destination=resource.relative_to(root).as_posix(),sha256=sha(resource))],ports=['Original full-size 400x40 SD and 600x60 HD menu textures; source movie scale stretches the whole bitmap, without Java nine-slice borders.','Original list selection uses 400x60 / 600x90 list artwork.','Raw LCE RGB is retained: modal face (111,111,111), selection (126,136,191); no replacement brightness or overlay. Display Gamma still applies to the final frame when enabled.','FJ_MenuButton::Init centers labels; UIController installs the unchanged Mojangles7 bitmap font. Normal/selected/disabled/inactive-selected labels use source white/yellow/204-gray/pale-yellow.','FJ_Button focus and pressed states use the original 30 Hz timeline: fifteen-frame first-focus pulse, eleven-frame press, then selected.','The source disabled states keep the normal texture; no invented gray rectangle is drawn.'],adaptations=['Java menu sizes and navigation callbacks are retained, including the requested standard 225x20 logical buttons.','Label ink is centered within the button using the source bitmap bearings and common capital baseline. The zero-blur original black shadow uses source distance 1 at angle 0.785385.','The optional source yellow Outline is disabled by default in FJ_Button and is not added to ordinary menu buttons.'])
(root/'LCE-MENU-BUTTONS.json').write_text(json.dumps(manifest,indent=2)+'\n')
print('Imported',len(assets),'unchanged SD/HD menu and list-selection images')
