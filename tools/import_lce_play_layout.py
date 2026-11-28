"""Extract LoadOrJoinMenu geometry/art and original checkbox spacing without redrawing assets."""
from pathlib import Path
import hashlib, json, struct, sys, zlib, xml.etree.ElementTree as ET
from PIL import Image
from lce_swf import Movie, frames, place, swf

project = Path(__file__).resolve().parents[1]
reference = Path(sys.argv[1])
media = reference / 'Minecraft.Client/Common/Media'
sha = lambda data: hashlib.sha256(data).hexdigest()
assets = []

def bitmap(tag, raw):
    identifier, fmt, width, height = struct.unpack_from('<HBHH', raw)
    pixels = bytearray()
    if fmt == 5:
        data = zlib.decompress(raw[7:])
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
                    color = [min(255, round(c*255/alpha)) if alpha else 0 for c in color[:3]]+[alpha]
                pixels.extend(color)
    else:
        raise ValueError('Unsupported original bitmap format: '+str(fmt))
    assert len(pixels) == width*height*4
    return width, height, bytes(pixels)

def root(name):
    return [node for tag, raw in swf(media/name)['tags']
            if (node := place(tag, raw))]

measurements = {}
for suffix, units, folder in [('720', 2, 'sd'), ('1080', 3, 'hd')]:
    graphics = 'skinHDGraphics.swf' if units == 3 else 'skinGraphics.swf'
    skin = 'skinHD.swf' if units == 3 else 'skin.swf'
    movie = Movie(media/graphics)
    dimensions = {}
    for symbol, name in [('ListButton_Norm','list_button'),('scrollUp','scroll_up'),('scrollDown','scroll_down')]:
        identifier = movie.names[symbol]
        tag, raw = movie.defs[identifier]
        width, height, rgba = bitmap(tag, raw)
        destination = project/'src/main/resources/assets/legacyconsole/textures/lce/play'/folder/(name+'.png')
        destination.parent.mkdir(parents=True, exist_ok=True)
        Image.frombytes('RGBA',(width,height),rgba).save(destination)
        assets.append(dict(source='Minecraft.Client/Common/Media/'+graphics,
            source_sha256=sha((media/graphics).read_bytes()),
            destination=destination.relative_to(project).as_posix(),symbol=symbol,bitmap_id=identifier,
            width=width,height=height,rgba_sha256=sha(rgba),sha256=sha(destination.read_bytes())))
        dimensions[name] = [width, height]
    scene = root('LoadOrJoinMenu'+suffix+'.swf')
    by_name = {node['name']:node for node in scene if 'name' in node}
    # The raised backing is an unnamed root child, behind both named recesses.
    # Dropping unnamed display-list entries loses this visible scene layer.
    backing = next(node for node in scene if node.get('class') == 'FJ_Panel9Grid')
    panel_shape = frames(movie.defs[movie.names['FJ_Panel9Grid']][1])[0]['nodes'][0]['id']
    panel_bounds, _ = movie.shape(panel_shape)
    matrix = backing['matrix']
    background = [matrix[4]/units, matrix[5]/units,
                  matrix[0]*(panel_bounds[1]-panel_bounds[0])/units,
                  matrix[3]*(panel_bounds[3]-panel_bounds[2])/units]
    skin_movie = Movie(media/skin)
    row = frames(skin_movie.defs[skin_movie.names['fourj.Buttons.FJ_ListButtonIconLeft_Normal']][1])[0]['nodes']
    row_nodes = {node['name']:node for node in row if 'name' in node}
    def panel(name):
        m = by_name[name]['matrix']
        return [m[4]/units,m[5]/units,m[0]*(66 if units==3 else 44)/units,m[3]*(66 if units==3 else 44)/units]
    def listing(name):
        m = by_name[name]['matrix']
        return [m[4]/units,m[5]/units,m[0]*50/units,m[3]*50/units]
    def position(name):
        return [n/units for n in by_name[name]['matrix'][4:6]]
    recesses = [panel('SavesListPanel'), panel('JoinListPanel')]
    # HD includes SaveSizeBar for platform storage quotas (see the C++
    # _XBOX_ONE / __ORBIS__ guard). Java has no quota meter. Keep the source
    # top inset below the recesses too, without its otherwise empty footer.
    inset = min(r[1] for r in recesses) - background[1]
    fitted_background = background[:]
    fitted_background[3] = max(r[1]+r[3] for r in recesses) + inset - background[1]
    fade = frames(skin_movie.defs[skin_movie.names['fourj.Panels.FJ_PanelRecessFade']][1])
    fade_values = {'FadeIn':[], 'FadeOut':[]}
    phase = None
    for frame in fade:
        if frame['label'] in fade_values: phase = frame['label']
        if phase:
            color = frame['nodes'][0].get('color',[])
            fade_values[phase].append(color[3] if len(color)==4 else 1)
    measurements[suffix] = dict(root=scene,row_nodes=row,bitmap_sizes=dimensions,
        background=background,background_symbol='FJ_Panel9Grid',background_shape_bounds=panel_bounds,
        background_without_storage_footer=fitted_background,background_inset=inset,
        storage_meter=by_name.get('SaveSizeBar'),
        left_panel=recesses[0],right_panel=recesses[1],
        left_list=listing('SavesList'),right_list=listing('JoinList'),
        left_title=position('SavesListTitle'),right_title=position('JoinListTitle'),
        no_games=position('NoGames'),row_height=dimensions['list_button'][1]/units,
        icon_x=row_nodes['IconPlaceholder']['matrix'][4]/units,
        icon_y=row_nodes['IconPlaceholder']['matrix'][5]/units,
        icon_size=20,text_x=row_nodes['FJ_TextContainer']['matrix'][4]/units,
        fade=fade_values,settings_ui=root('SettingsUIMenu'+suffix+'.swf'),
        settings_options=root('SettingsOptionsMenu'+suffix+'.swf'))

labels = {n.attrib['name']:n.findtext('value') for n in ET.parse(media/'strings.resx').getroot().findall('data')
          if n.attrib['name'] in ['IDS_START_GAME','IDS_JOIN_GAME','IDS_NO_GAMES_FOUND','IDS_CREATE_NEW_WORLD']}
data = dict(scenes=measurements,strings=labels,max_visible=5,vertical_spacing=0,
    checkbox_height=12,checkbox_pitch=15,ui_checkbox_pitch=18)
destination = project/'src/main/resources/assets/legacyconsole/play_layout.json'
destination.write_text(json.dumps(data,indent=2)+'\n')
source_names = ['Minecraft.Client/Common/UI/'+name for name in [
    'UIScene_LoadOrJoinMenu.cpp','UIScene_LoadOrJoinMenu.h','UIControl_SaveList.cpp',
    'UIControl_SaveList.h','UIControl_ButtonList.cpp','UIControl_ButtonList.h',
    'UIScene_SettingsOptionsMenu.cpp','UIScene_SettingsUIMenu.cpp']]
source_names += ['Minecraft.Client/Common/Media/'+name for name in [
    'LoadOrJoinMenu720.swf','LoadOrJoinMenu1080.swf','SettingsOptionsMenu720.swf',
    'SettingsOptionsMenu1080.swf','SettingsUIMenu720.swf','SettingsUIMenu1080.swf',
    'skin.swf','skinHD.swf','skinGraphics.swf','skinHDGraphics.swf','strings.resx']]
manifest = dict(repository='https://github.com/chrisGrando/MinecraftLCE-7thGen',
    revision='acff48c2c7e18406fd6000b56945746ca9a6eb69',assets=assets,
    sources=[dict(path=name,sha256=sha((reference/name).read_bytes())) for name in source_names],
    data=[dict(destination=destination.relative_to(project).as_posix(),sha256=sha(destination.read_bytes()))],
    ports=['LoadOrJoinMenu: separate Start Game and Join Game panels, Create New World first, five rows per list.',
           'The unnamed depth-one FJ_Panel9Grid is the opaque raised backing behind both fading recesses.',
           'Java omits the platform storage meter/footer; its fitted frame repeats the source top inset below both recesses.',
           'ListButton_Norm is drawn with its original untinted RGB, without the normal-button 67-percent brightness multiplier.',
           'FJ_ButtonList uses zero row spacing, independent list selections, bounded scrolling and cross-list navigation.',
           'SettingsOptionsMenu checkbox rows are 30/45 source pixels apart (15 logical); SettingsUI normally uses 36/54 (18 logical).',
           'The requested existing blue highlight and native Java server/address workflows are retained.'])
(project/'LCE-PLAY-LAYOUT.json').write_text(json.dumps(manifest,indent=2)+'\n')
print('Extracted',len(assets),'original list images and both original Play Game/checkbox layouts.')
