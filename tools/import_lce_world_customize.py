"""Original LCE keyboard key art/scene evidence and Legacy4J flat-editor provenance."""
from pathlib import Path
import sys,hashlib,json,struct,zlib
from PIL import Image
from lce_swf import Movie,frames,swf,place
root=Path(__file__).resolve().parents[1];lce=Path(sys.argv[1]);legacy4j=Path(sys.argv[2]);sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest();assets=[]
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

for source,kind in [('skinGraphics.swf','sd'),('skinHDGraphics.swf','hd')]:
 source='Minecraft.Client/Common/Media/'+source;movie=Movie(lce/source);identifier=movie.names['LayoutButton_Outline'];tag,raw=movie.defs[identifier];w,h,rgba=bitmap(tag,raw)
 path=root/('src/main/resources/assets/legacyconsole/textures/lce/widgets/'+kind+'/key_outline.png');Image.frombytes('RGBA',(w,h),rgba).save(path)
 assets.append(dict(source=source,source_sha256=sha(lce/source),destination=path.relative_to(root).as_posix(),symbol='LayoutButton_Outline',bitmap_id=identifier,width=w,height=h,sha256=sha(path),rgba_sha256=hashlib.sha256(rgba).hexdigest()))
source='Minecraft.Client/Common/Media/LaunchMoreOptionsMenu1080.swf';movie=Movie(lce/source)
layout={'root':[p for t,b in swf(movie.path)['tags'] if (p:=place(t,b)) and p.get('name')],'sprites':{name:frames(movie.defs[p['id']][1]) for t,b in swf(movie.path)['tags'] if (p:=place(t,b)) and (name:=p.get('name')) in ['WorldOptions','GameOptions','BackTabs']}}
path=root/'src/main/resources/assets/legacyconsole/world_customize_layout.json';path.write_text(json.dumps(layout,indent=2)+'\n')
paths=['Minecraft.Client/Common/Media/'+n for n in ['skin.swf','skinHD.swf','skinGraphics.swf','skinHDGraphics.swf','LaunchMoreOptionsMenu720.swf','LaunchMoreOptionsMenu1080.swf']]+['Minecraft.Client/Common/UI/UIScene_LaunchMoreOptionsMenu.cpp','Minecraft.Client/Common/UI/UIScene_CreateWorldMenu.cpp']
legacy=['common/src/main/java/wily/legacy/client/screen/'+n for n in ['LegacyFlatWorldScreen.java','FlatWorldLayerSelector.java','LegacyFlatPresetsScreen.java']]+['common/src/main/resources/assets/legacy/lang/en_us.json','LICENSE.md']
manifest=dict(repository='https://github.com/chrisGrando/MinecraftLCE-7thGen',revision='acff48c2c7e18406fd6000b56945746ca9a6eb69',assets=assets,sources=[dict(path=p,sha256=sha(lce/p)) for p in paths],legacy4j_repository='https://github.com/Wilyicaro/Legacy-Minecraft/tree/1.20.1',legacy4j_sources=[dict(path=p,sha256=sha(legacy4j/p)) for p in legacy],data=[dict(destination=path.relative_to(root).as_posix(),sha256=sha(path))],ports=['FJ_KeyboardButtons uses TextInputBG/TextInputBGBorder and LayoutButton_Outline, not scaled main-menu bevels. Existing text images are reused.','LaunchMoreOptionsMenuExtended centers tab labels and keeps each tab focus independent. Unsupported online/trust/PVP controls collapse before the retained game-option rows.','One original Superflat World checkbox owns flat mode. Java terrain variants use a separate non-flat cycle; customizer replaces that cycle while flat mode is active.','LegacyFlatWorldScreen supplies Layers/Biomes/Properties, top-to-bottom visual order over bottom-to-top storage, add/edit/delete/move, preset application and apply-on-close.','FlatWorldLayerSelector supplies the 10-column block grid, native item variants, height slider and OK application. Existing original panels, slots and fonts are reused.'],adaptations=['The supplied LCE source includes only a Superflat toggle, without a layer customizer. No missing C++ implementation or assets are claimed; the editor is a Legacy4J Java API port.','Hardcore is a requested Java-only fifth difficulty choice. It uses native 1.11 hardcore and fixes Hard difficulty; permanent Survival/no-privilege and Hardcore provenance locks are user-requested rules.','Java 1.11 has height 256 and native flat-generator feature names. Unsupported 1.20 structures/biomes are omitted. One layer is retained to avoid empty-preset fallback.','World types, layer selectors and live control callbacks retain native Minecraft generation and persistence. No image artwork is invented.'])
(root/'LCE-WORLD-CUSTOMIZE.json').write_text(json.dumps(manifest,indent=2)+'\n');print('Imported two unchanged source keyboard outlines; recorded LCE scenes and Legacy4J editor sources')
