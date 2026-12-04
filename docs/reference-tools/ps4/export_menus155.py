"""Export mcps4155 menu display lists and skins for Default and resource packs.

Geometry, nine-grid cuts, solid fills and bitmap pixels are read directly from
the original FUI files. The caller can emit the same paths into a pack ZIP.
"""
import argparse
import hashlib
import json
import struct
from collections import Counter, defaultdict
from pathlib import Path

from read_fui import Fui
from plastic.export_plastic import rgba, png, pieces

REVISION = '95264b474a87a9eff55b2e0674a07c307a95f4d2'
SCENES = ['MenuBackground1080', 'SettingsMenu1080', 'LoadCreateJoinMenu1080',
          'CreateWorldMenu1080', 'LoadMenu1080', 'LaunchMoreOptionsMenu1080',
          'CreativeMenu1080', 'SuperFlatMenu1080', 'SuperFlatEditLayerMenu1080',
          'SuperFlatPresets1080', 'MessageBox1080', 'FullscreenProgress1080', 'JoinMenu1080']
IDENTITY = [1, 0, 0, 1, 0, 0]


def compose(a, b):
    return [a[0]*b[0]+a[2]*b[1], a[1]*b[0]+a[3]*b[1],
            a[0]*b[2]+a[2]*b[3], a[1]*b[2]+a[3]*b[3],
            a[0]*b[4]+a[2]*b[5]+a[4], a[1]*b[4]+a[3]*b[5]+a[5]]


class Exporter:
    def __init__(self, scenes, skins, emit):
        self.scene_dir, self.skin_dir, self.emit = scenes, skins, emit
        self.movies = [Fui((skins if (skins / name).exists() else scenes) / name)
                       for name in ['skinHDGraphics.fui', 'skinHDGraphicsInGame.fui',
                                    'skinHD.fui', 'skinHDInGame.fui']]
        self.symbols = {}
        # Graphics own the visual symbols. Widget libraries own dynamic controls.
        for f in self.movies:
            for name, value in f.exports.items():
                self.symbols.setdefault(name, (f, *value))
        self.fallback_movies = [Fui(scenes / name) for name in
                                ['skinHDGraphics.fui','skinHDGraphicsInGame.fui']]
        for f in self.fallback_movies:
            for name,value in f.exports.items():
                self.symbols.setdefault(name,(f,*value))
        self.native_tab_images = {}
        self.inherited_tab_images = {}
        original = Fui(scenes/'skinHDGraphics.fui')
        installed = self.movies[0]
        for symbol in ['MoreOptionsTabWorld','MoreOptionsTabGame','MoreOptionsTabOff']:
            kind,index=original.exports[symbol]
            if symbol in installed.exports and installed.path.parent!=scenes:
                new_kind,new_index=installed.exports[symbol]
                if kind==new_kind==3 and original.images[index]['size']==installed.images[new_index]['size']:
                    digest=hashlib.sha256(original.images[index]['bytes']).digest()
                    if original.images[index]['bytes']==installed.images[new_index]['bytes']:
                        # Some DLC skins retain copies of the stock gray tabs.
                        # Use the same native-material adapter as embedded scene copies.
                        self.inherited_tab_images[digest]='off' if symbol.endswith('Off') else 'on'
                    else:
                        self.native_tab_images[digest]=(installed,new_index,symbol)
        self.tab_palettes = {}
        self.tab_bitmap_roles = {}
        if skins != scenes:
            default_graphics = self.fallback_movies[0]
            for symbol in ['MoreOptionsTabWorld','MoreOptionsTabGame','MoreOptionsTabOff']:
                _, index = default_graphics.exports[symbol]
                self.tab_bitmap_roles[hashlib.sha256(default_graphics.images[index]['bytes']).digest()] = 'off' if symbol.endswith('Off') else 'on'
            for role, filename, symbol in [('on','skinHDGraphics.fui','FJ_Panel9Grid'),('off','skinHDGraphicsInGame.fui','LargeOffTab')]:
                original = Fui(scenes / filename)
                installed = Fui(skins / filename)
                colors = defaultdict(Counter)
                for (old,_),(new,_) in zip(pieces(original,symbol),pieces(installed,symbol)):
                    for a,b in zip(rgba(old).getdata(),rgba(new).getdata()):
                        if a[3] and b[3]: colors[a[:3]][b[:3]] += 1
                self.tab_palettes[role] = {old:counts.most_common(1)[0][0] for old,counts in colors.items()}
        self.data = dict(repository='Nejirus/mcps4155', revision=REVISION,
                         sources={}, widgets={}, scenes={}, typography={},
                         native_behavior={'superflat_prompts':'0x9335f0 / 0x933750',
                                          'superflat_input':'0x934200 / 0x9343cd',
                                          'superflat_layer_selection':'0x935f60',
                                          'fixed_bottom_layer':'Add Layer only; cannot enter Move Layer',
                                          'labels':{'abda3c31':'Layer Options','984506e8':'Add Layer',
                                                    '98ed6af8':'Move Layer','4c36cd96':'Place',
                                                    '7512b413':'Presets','399b9963':'Select Tab'}})

    @staticmethod
    def nodes(movie, index):
        definition = movie.defs[index]
        frame = movie.frames[definition[1]]
        return movie.geometry[frame['start']:frame['start']+frame['count']]

    def bitmap(self, movie, index, name):
        image = movie.images[index]
        if movie.path.parent==self.scene_dir:
            native=self.native_tab_images.get(hashlib.sha256(image['bytes']).digest())
            if native:return self.bitmap(*native)
        texture = movie.path.stem.lower() + '/' + name.lower()
        bitmap = rgba(image['bytes'])
        role = None
        digest=hashlib.sha256(image['bytes']).digest()
        if self.tab_palettes and (movie.path.parent == self.scene_dir or digest in self.inherited_tab_images):
            if name.startswith(('LargeTabOff','MoreOptionsTabOff')): role = 'off'
            elif name.startswith(('LargeTab','MoreOptionsTab')): role = 'on'
            else: role = self.tab_bitmap_roles.get(digest)
        adapter = None
        if role:
            palette = self.tab_palettes[role]
            mapping = {}
            for color in {p[:3] for p in bitmap.getdata() if p[3]}:
                nearest = min(palette,key=lambda old:sum((a-b)**2 for a,b in zip(color,old)))
                # Embedded frontend copies have small quantization differences.
                assert max(abs(a-b) for a,b in zip(color,nearest)) <= 3, (movie.path,name,color)
                mapping[color] = palette[nearest]
            bitmap.putdata([(*mapping.get(p[:3],p[:3]),p[3]) for p in bitmap.getdata()])
            adapter = dict(kind='Native frontend silhouette and alpha; original skin material palette',
                           state=role,palette={','.join(map(str,k)):v for k,v in palette.items()})
        content = png(bitmap)
        path = 'assets/legacyconsole/textures/ps4/menus/' + texture + '.png'
        self.emit(path, content, dict(source=('Common/Media/MediaOrbis.arc:' if movie.path.parent==self.scene_dir else 'Data/media.arc:')+movie.path.name, bitmap=index,
                                     source_sha256=hashlib.sha256(image['bytes']).hexdigest(),adapter=adapter))
        return dict(texture=texture, size=image['size'],
                    sha256=hashlib.sha256(content).hexdigest())

    def shape(self, movie, index, name, grid=None):
        nd, _, np, ns, nb, *_ = movie.counts
        shapes = 0x98 + nd*28 + np*132
        batches, vertices = shapes+ns*28, shapes+ns*28+nb*44
        _, first, count = struct.unpack_from('<3I', movie.b, shapes+index*28)
        bounds = struct.unpack_from('<4f', movie.b, shapes+index*28+12)
        result = dict(size=[bounds[1]-bounds[0], bounds[3]-bounds[2]], pieces=[])
        from raster_fui import shape_records,tiles
        _,records=shape_records(movie,index)
        if any(row[0] not in (1,5) for row in records):
            for i,(bitmap,rect) in enumerate(tiles(movie,index,grid)):
                texture=movie.path.stem.lower()+'/'+name.lower()+'_'+str(i)
                content=png(bitmap)
                self.emit('assets/legacyconsole/textures/ps4/menus/'+texture+'.png',content,
                    dict(source='Data/media.arc:'+movie.path.name,shape=index,
                         adapter='Native FUI triangles, fill matrices, gradient pixels and scale grid; 4x coverage rasterization'))
                result['pieces'].append(dict(rect=rect,texture=texture,size=bitmap.size,
                                            sha256=hashlib.sha256(content).hexdigest()))
            if grid and len(result['pieces'])==9:result['grid']=grid
            return result
        if grid and count == 9:
            result['grid'] = grid
        for i in range(count):
            at = batches+(first+i)*44
            kind, color, image = struct.unpack_from('<3I', movie.b, at)
            start, length = struct.unpack_from('<2I', movie.b, at+36)
            points = [struct.unpack_from('<2f', movie.b, vertices+(start+j)*8)
                      for j in range(length)]
            xs, ys = zip(*points)
            piece = dict(rect=[min(xs), min(ys), max(xs)-min(xs), max(ys)-min(ys)])
            if kind == 1:
                piece['color'] = ((color & 255) << 24) | (color >> 8)
            else:
                assert kind == 5, (movie.path, name, kind)
                piece.update(self.bitmap(movie, image, name+'_'+str(i)))
            result['pieces'].append(piece)
        return result

    def widget(self, movie, kind, index, name):
        key = movie.path.stem + ':' + name
        if key in self.data['widgets']:
            return key
        if kind == 3:
            result = self.bitmap(movie, index, name)
        elif kind == 1:
            result = self.shape(movie, index, name)
        elif kind == 2:
            children = self.nodes(movie, index)
            if len(children) != 1 or children[0]['header'][1] & 255 != 1:
                return None
            d = movie.defs[index]
            grid = [struct.unpack('<f', struct.pack('<I', v))[0] for v in d[5:9]]
            child = children[0]
            result = self.shape(movie, child['header'][3], name, grid)
            result['matrix'] = child['matrix']
        else:
            return None
        self.data['widgets'][key] = result
        return key

    def expand(self, movie, node, parent=IDENTITY):
        matrix = compose(parent, node['matrix'])
        kind, index = node['header'][1] & 255, node['header'][3]
        if kind == 4:
            symbol = movie.imports[index]
            # Text and interactive widgets are rendered with their live Java values.
            if symbol not in self.symbols or symbol.startswith('fourj.'):
                return []
            owner, kind, index = self.symbols[symbol]
            key = self.widget(owner, kind, index, symbol)
            return [dict(widget=key, matrix=matrix)] if key else []
        if kind == 2:
            return [leaf for child in self.nodes(movie, index)
                    for leaf in self.expand(movie, child, matrix)]
        if kind in (1, 3):
            key = self.widget(movie, kind, index, 'local_'+str(kind)+'_'+str(index))
            return [dict(widget=key, matrix=matrix)]
        return []

    def run(self):
        for movie in self.movies:
            self.data['sources'][movie.path.name] = hashlib.sha256(movie.b).hexdigest()
        for filename in SCENES:
            f = Fui(self.scene_dir / (filename+'.fui'))
            groups, controls = {}, {}
            for n in f.geometry:
                if not n['name']:
                    continue
                kind, index = n['header'][1] & 255, n['header'][3]
                if kind == 2:
                    groups[n['name']] = self.expand(f, n)
                elif kind == 4:
                    controls[n['name']] = dict(matrix=n['matrix'], symbol=f.imports[index])
            def collect(nodes, parent=IDENTITY):
                for node in nodes:
                    if node['header'][1] & 255 != 2:
                        continue
                    if node['name']:
                        groups[node['name']] = self.expand(f,node,parent)
                    collect(self.nodes(f,node['header'][3]),compose(parent,node['matrix']))
            first_frame = f.frames[0]
            collect(f.geometry[first_frame['start']:first_frame['start']+first_frame['count']])
            root_name = {'LoadCreateJoinMenu1080': 'LoadGame', 'SuperFlatMenu1080': 'Layers', 'LaunchMoreOptionsMenu1080':'WorldOptions'}.get(filename, 'MainPanel')
            root = next((n['matrix'][4:] for n in f.geometry if n['name']==root_name), [0, 0])
            visible = {'LoadCreateJoinMenu1080':['LoadGame','NewGame','JoinGame'],
                       'LaunchMoreOptionsMenu1080':['BackTabs','TextPanelBackground','WorldOptions','GameOptions'],
                       'SuperFlatMenu1080':['Layers','Biomes','Properties'],
                       'MessageBox1080':['BackgroundPanel']}.get(filename, ['MainPanel'])
            background = [leaf for n in f.geometry[:f.frames[0]['count']]
                          if not n['name'] for leaf in self.expand(f, n)]
            # JoinMenu authors its two panels directly on the root timeline.
            leaves = [n for name in visible for n in groups.get(name, [])]
            if filename == 'JoinMenu1080':
                leaves = background
                owner = self.movies[2]
                _, index = owner.exports[controls['GamePlayers']['symbol']]
                groups['GamePlayersBackground'] = [leaf for n in self.nodes(owner,index)
                    for leaf in self.expand(owner,n,controls['GamePlayers']['matrix'])]
            bounds = [1920, 1080, 0, 0]
            for n in leaves:
                w = self.data['widgets'][n['widget']]
                m = compose(n['matrix'], w.get('matrix', IDENTITY))
                bounds[0] = min(bounds[0],m[4])
                bounds[1] = min(bounds[1],m[5])
                bounds[2] = max(bounds[2],m[4]+w['size'][0]*m[0])
                bounds[3] = max(bounds[3],m[5]+w['size'][1]*m[3])
            if not leaves: bounds = [0,0,1920,1080]
            self.data['scenes'][filename] = dict(root=root, bounds=bounds, groups=groups, controls=controls,
                background=background,
                sha256=hashlib.sha256(f.b).hexdigest())
        # The source LargeTab timeline has distinct left, middle and right joins.
        # These are actual shape frames, not translations of the left-hand shape.
        owner = self.fallback_movies[0]
        _, index = owner.exports['LargeTab']
        definition = owner.defs[index]
        grid = [struct.unpack('<f',struct.pack('<I',v))[0] for v in definition[5:9]]
        variants = {}
        for frame in owner.frames[definition[1]:definition[1]+definition[2]]:
            node = owner.geometry[frame['start']]
            assert frame['count'] == 1 and node['header'][1] & 255 == 1
            name = 'LargeTab_' + frame['label']
            key = owner.path.stem + ':' + name
            widget = self.shape(owner,node['header'][3],name,grid)
            widget['matrix'] = node['matrix']
            widget['timeline_frame'] = frame['label']
            self.data['widgets'][key] = widget
            variants[frame['label']] = key
        for scene_name, panels in [('LoadCreateJoinMenu1080',['LoadGame','NewGame','JoinGame']),
                                   ('SuperFlatMenu1080',['Layers','Biomes','Properties'])]:
            scene = self.data['scenes'][scene_name]
            for panel,tab,label in zip(panels,['TabLeft','TabMiddle','TabRight'],
                                       ['TabOnLeft','TabOnMiddle','TabOnRight']):
                for group in [panel,tab]:
                    for node in scene['groups'][group]:
                        if node['widget'].endswith(':LargeTab'):
                            node['widget'] = variants[label]
        for name in ['FJ_Panel9Grid', 'FJ_panel9Grid_16', 'FJ_PanelRecess',
                     'FJ_PointerTextPanel', 'FJ_SquareRecessedPanel', 'LargeTab', 'LargeTabOff',
                     'ListButton_Norm', 'ListButton_Over', 'ListButton_Outline',
                     'MoreOptionsTabWorld', 'MoreOptionsTabGame', 'MoreOptionsTabOff',
                     'Creative_Panel_8', 'Tab_Creative8_L', 'Tab_Creative8_M', 'Tab_Creative8_R',
                     'icon_structures', 'icon_decoration', 'icon_Redstone_and_Transport',
                     'icon_Materials', 'icon_food', 'icon_tools', 'icon_brewing', 'icon_misc',
                     'scrollUp', 'scrollDown', 'MenuBackground720', 'IconHolder_1x1border', 'SlotHighlight',
                     'ProgressbarBG', 'Progressbarfiller',
                     'FJ_Tickbox_Background', 'Tickbox_Over', 'Tick']:
            owner, kind, index = self.symbols[name]
            self.widget(owner, kind, index, name)
        for i in range(16):
            name = 'MapIcon' + str(i)
            owner,kind,index = self.symbols[name]
            self.widget(owner,kind,index,name)
        owner = self.movies[1]
        for name in ['IconHolder_1x1border','SlotHighlight']:
            self.widget(owner, *owner.exports[name], name)
        owner = self.movies[3]
        self.widget(owner, *owner.exports['FJ_SlotControl'], 'FJ_SlotControl')
        # Authored child positions of FullscreenProgress's native progress widget.
        # FUI control scaling resizes the tip panel, not the glyphs inside it.
        loading = self.data['scenes']['FullscreenProgress1080']
        loading['bounds'] = [0, 0, 1920, 1080]
        progress = loading['controls']['ProgressBar']['matrix']
        owner = self.movies[2]
        _, index = owner.exports['fourj.ProgressBars.FJ_ProgressBar_Loading']
        for node in self.nodes(owner, index):
            if node['name'] in ['ProgressBarBackground','ProgressBarFiller','FJ_TextContainer']:
                loading['controls'][node['name']] = dict(matrix=compose(progress,node['matrix']))
        tip = loading['controls']['Tip']['matrix']
        loading['controls']['TipPanel'] = dict(matrix=tip)
        _, index = owner.exports['fourj.FJ_Timer']
        definition = owner.defs[index]
        slots, timer_frames = {}, []
        for frame in owner.frames[definition[1]:definition[1]+definition[2]]:
            for node in owner.geometry[frame['start']:frame['start']+frame['count']]:
                flags, _, depth, _, _, _ = node['header']
                if flags & 2:
                    slots.pop(depth, None)
                if flags & 1:
                    slots[depth] = dict(name=node['name'],matrix=node['matrix'],alpha=1)
                if depth not in slots:
                    continue
                if flags & 4:
                    slots[depth]['matrix'] = node['matrix']
                if flags & 8:
                    slots[depth]['alpha'] = struct.unpack_from('<f',owner.b,
                        owner.geometryStart+node['index']*72+64)[0]
            squares = []
            for node in slots.values():
                if node['name'].startswith('Square') and node['alpha'] > 0:
                    m = node['matrix']
                    squares.append([m[4],m[5],28*m[0],28*m[3],node['alpha']])
            timer_frames.append(squares)
        assert len(timer_frames) == 80
        self.data['loading_timer'] = dict(fps=30,frames=timer_frames)
        for movie in self.movies[:2]:
            for name, (kind, index) in movie.exports.items():
                if kind != 2 or not name.startswith('FJ_Label'):
                    continue
                nodes = self.nodes(movie, index)
                if len(nodes) == 1 and nodes[0]['header'][1] & 255 == 5:
                    self.data['typography'].setdefault(name, movie.textfields[nodes[0]['header'][3]])
        aliases = {'menu_button':'FJ_MainMenuButton_Norm','menu_button_selected':'MainMenuButton_Over',
                   'checkbox':'FJ_Tickbox_Background','checkbox_selected':'Tickbox_Over','tick':'Tick',
                   'slider':'FJ_Slider_Background','slider_highlight':'SliderBackgroundHighlight',
                   'slider_handle':'Slider_Graphic','text_background':'TextInputBG',
                   'text_border':'TextInputBGBorder'}
        graphics = self.movies[0]
        for target,symbol in aliases.items():
            kind,index = graphics.exports[symbol]
            assert kind == 3
            image = graphics.images[index]
            content = png(rgba(image['bytes']))
            evidence = dict(source=graphics.path.name,symbol=symbol,source_sha256=hashlib.sha256(image['bytes']).hexdigest())
            for resolution in ['sd','hd']:
                self.emit('assets/legacyconsole/textures/lce/widgets/'+resolution+'/'+target+'.png',content,evidence)
        self.emit('assets/legacyconsole/ps4_menus155.json',
                  json.dumps(self.data, indent=2).encode(), dict(source='Original FUI display lists'))
        return self.data


def export(scenes, skins, emit):
    return Exporter(Path(scenes), Path(skins), emit).run()


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--scenes', type=Path, required=True)
    parser.add_argument('--skins', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    def emit(name, content, evidence):
        path = args.output/name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(content)
    data = export(args.scenes, args.skins, emit)
    print('Exported', len(data['widgets']), 'widgets and', len(data['scenes']), 'scenes')
