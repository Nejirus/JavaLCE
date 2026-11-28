"""Extract the original LCE widget bitmaps and scene measurements without redrawing artwork."""
from pathlib import Path
import hashlib, json, struct, sys, zlib, xml.etree.ElementTree as ET, subprocess, tempfile, shutil
from PIL import Image
from lce_swf import Movie, frames, place, swf

project = Path(__file__).resolve().parents[1]
reference = Path(sys.argv[1])
target = project / 'src/main/resources/assets/legacyconsole/textures/lce/widgets'
sha = lambda data: hashlib.sha256(data).hexdigest()
assets = []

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

symbols = {
    'FJ_Tickbox_Background': 'checkbox', 'Tickbox_Over': 'checkbox_selected', 'Tick': 'tick',
    'FJ_Slider_Background': 'slider', 'Slider_Graphic': 'slider_handle',
    'MainMenuButton_Outline': 'slider_outline',
    'SliderBackgroundHighlight': 'slider_highlight',
    'Slider_Track_TintActive': 'slider_tint_active',
    'Slider_Track_TintInactive': 'slider_tint_inactive',
    'TextInputBGBorder': 'text_border', 'TextInputBG': 'text_background',
    'TextInputSelectedBorder': 'text_selected',
    'TexturePackSelectorBorder': 'pack_outline', 'scrollRight':'scroll_arrow',
    'MoreOptionsTabGame': 'world_tab_game', 'MoreOptionsTabOff': 'world_tab_off',
    'MoreOptionsTabWorld': 'world_tab_world',
}
for filename, folder in [('skinGraphics.swf', 'sd'), ('skinHDGraphics.swf', 'hd')]:
    source = 'Minecraft.Client/Common/Media/' + filename
    movie = Movie(reference / source)
    for symbol, name in symbols.items():
        if symbol not in movie.names: continue
        identifier = movie.names[symbol]
        tag, data = movie.defs[identifier]
        assert tag in (20, 36)
        width, height, rgba = bitmap(tag, data)
        path = target / folder / (name + '.png')
        path.parent.mkdir(parents=True, exist_ok=True)
        Image.frombytes('RGBA', (width, height), rgba).save(path)
        assets.append(dict(source=source, source_sha256=sha((reference/source).read_bytes()),
            destination=path.relative_to(project).as_posix(), symbol=symbol, bitmap_id=identifier,
            width=width, height=height, rgba_sha256=sha(rgba), sha256=sha(path.read_bytes())))

# Rasterize the original vector panel shapes, retaining their exact source size and caps.
ffdec = Path(sys.argv[2])
for filename, folder in [('skinGraphics.swf','sd'),('skinHDGraphics.swf','hd')]:
    movie=Movie(reference/('Minecraft.Client/Common/Media/'+filename))
    shapes={name:frames(movie.defs[movie.names[symbol]][1])[0]['nodes'][0]['id']
        for name,symbol in {'pointer_panel':'FJ_PointerTextPanel','recess':'FJ_PanelRecess',
            'panel':'FJ_Panel9Grid','panel16':'FJ_panel9Grid_16',
            'square_recess':'FJ_SquareRecessedPanel'}.items()}
    source = 'Minecraft.Client/Common/Media/'+filename
    with tempfile.TemporaryDirectory() as directory:
        subprocess.run(['java','-Xmx512m','-Djava.awt.headless=true','-jar',str(ffdec),
            '-selectid',','.join(map(str,shapes.values())),'-format','shape:png','-export',
            'shape',directory,str(reference/source)],check=True,stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL)
        for name,identifier in shapes.items():
            original = Path(directory)/(str(identifier)+'.png')
            path = target/folder/(name+'.png')
            shutil.copyfile(original,path)
            with Image.open(path) as image:
                width,height=image.size;rgba=image.convert('RGBA').tobytes()
            assets.append(dict(source=source,source_sha256=sha((reference/source).read_bytes()),
                destination=path.relative_to(project).as_posix(),kind='rasterized_swf_shape',
                renderer='JPEXS 26.4.0, original-size PNG export',shape_id=identifier,
                width=width,height=height,rgba_sha256=sha(rgba),sha256=sha(path.read_bytes())))

# The actual default pack icon embedded by the original CreateWorld scene.
source = 'Minecraft.Client/Common/Media/CreateWorldMenu1080.swf'
movie = Movie(reference/source)
identifier = movie.names['MinecraftIcon']
tag, data = movie.defs[identifier]
width, height, rgba = bitmap(tag, data)
path = target/'default_pack_icon.png'
Image.frombytes('RGBA',(width,height),rgba).save(path)
assets.append(dict(source=source, source_sha256=sha((reference/source).read_bytes()),
    destination=path.relative_to(project).as_posix(), symbol='MinecraftIcon', bitmap_id=identifier,
    width=width,height=height,rgba_sha256=sha(rgba),sha256=sha(path.read_bytes())))

source = 'Minecraft.Client/OrbisMedia/Media/skinHDOrbis.swf'
movie = Movie(reference/source)
identifier = movie.names['DefaultPack_Comparison']
tag, data = movie.defs[identifier]
width, height, rgba = bitmap(tag,data)
path = target/'default_pack_comparison.png'
Image.frombytes('RGBA',(width,height),rgba).save(path)
assets.append(dict(source=source,source_sha256=sha((reference/source).read_bytes()),
    destination=path.relative_to(project).as_posix(),symbol='DefaultPack_Comparison',
    bitmap_id=identifier,width=width,height=height,rgba_sha256=sha(rgba),sha256=sha(path.read_bytes())))

measurements = {}
for name in ['HUD720.swf','HUD1080.swf','CreateWorldMenu1080.swf','LoadMenu1080.swf',
             'SettingsUIMenu1080.swf','LaunchMoreOptionsMenu1080.swf']:
    movie = Movie(reference/('Minecraft.Client/Common/Media/'+name))
    measurements[name] = dict(root=[p for t,b in swf(movie.path)['tags'] if t in (26,70)
        and (p:=place(t,b)) and 'name' in p],
        sprites={key:frames(movie.defs[value][1]) for key,value in movie.names.items()
                 if movie.defs.get(value,(0,))[0]==39})
data_path = project/'src/main/resources/assets/legacyconsole/lce_widget_layout.json'
data_path.write_text(json.dumps(measurements,indent=2)+'\n')

strings_source = 'Minecraft.Client/Common/Media/strings.resx'
labels = {node.attrib['name']:node.findtext('value')
          for node in ET.parse(reference/strings_source).getroot().findall('data')
          if node.attrib['name'].startswith(('IDS_TOOLTIPS_','IDS_GAMEOPTION_'))
          or node.attrib['name'] in ['IDS_DEFAULT_TEXTUREPACK','IDS_WORLD_NAME','IDS_WORLD_OPTIONS','IDS_GAME_OPTIONS']}
labels_path = project/'src/main/resources/assets/legacyconsole/action_prompts.json'
labels_path.write_text(json.dumps(labels,indent=2)+'\n')

sources = ['Minecraft.Client/Minecraft.cpp','Minecraft.Client/Common/UI/UIController.cpp',
    'Minecraft.Client/Common/UI/IUIScene_AbstractContainerMenu.cpp',
    'Minecraft.Client/Common/UI/UIScene_CreateWorldMenu.cpp',
    'Minecraft.Client/Common/UI/UIScene_LoadMenu.cpp',
    'Minecraft.Client/Common/UI/UIScene_LaunchMoreOptionsMenu.cpp',
    'Minecraft.Client/Common/UI/UIScene_SettingsUIMenu.cpp',
    'Minecraft.Client/Common/UI/UIScene_HUD.cpp', strings_source]
sources += ['Minecraft.Client/Common/Media/'+name for name in measurements]
sources += ['Minecraft.Client/Common/Media/'+name for name in
    ['skin.swf','skinHD.swf','skinGraphics.swf','skinHDGraphics.swf']]
sources += ['Minecraft.Client/OrbisMedia/Media/skinHDOrbis.swf']
manifest = dict(repository='https://github.com/chrisGrando/MinecraftLCE-7thGen',
    revision='acff48c2c7e18406fd6000b56945746ca9a6eb69',assets=assets,
    sources=[dict(path=p,sha256=sha((reference/p).read_bytes())) for p in sources],
    data=[dict(destination=p.relative_to(project).as_posix(),sha256=sha(p.read_bytes()))
          for p in [data_path,labels_path]],
    ports=['Minecraft.cpp context prompts use held-item fallbacks before block/entity overrides.',
        'UIController gates gameplay for ten presented frames after all menu closures.',
        'IUIScene_AbstractContainerMenu maps Square/X to standard right-click half/one actions.',
        'FJ_CheckBox toggles once per confirm press and draws its original tick bitmap.',
        'UIScene_SettingsUIMenu uses the three original HUD sizes, labelled 1 through 3.',
        'HD world setup uses the original mode button, difficulty slider, horizontal pack list, and More Options seed field.'])
(project/'LCE-WIDGETS-ACTIONS.json').write_text(json.dumps(manifest,indent=2)+'\n')
print('Extracted',len(assets),'original widget images and',len(labels),'original UI strings.')
