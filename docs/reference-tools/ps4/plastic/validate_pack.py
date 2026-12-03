"""Check 1.11 resource compatibility, source hashes, animation bounds and required UI coverage."""
import argparse, hashlib, json, zipfile
from io import BytesIO
from pathlib import Path
from PIL import Image,ImageChops

def validate(project, vanilla,slug="plastic",version=7,source=None):
    root = project / 'src/main/resources/assets/legacyconsole'
    audit = json.loads((root / (slug+'_pack.json')).read_text())
    with zipfile.ZipFile(root / ('packs/'+slug+'-1.11.2-v'+str(version)+'.zip')) as pack, zipfile.ZipFile(vanilla) as java:
        names = set(pack.namelist())
        assert len(names) == len(pack.namelist()), 'Duplicate ZIP paths'
        supported = set(java.namelist())
        required = [
            'minecraft/textures/items/bed.png', 'minecraft/textures/blocks/'+slug+'_red_bed.png',
            'minecraft/models/block/bed_head.json', 'minecraft/models/block/bed_foot.json',
            'minecraft/textures/blocks/water_still.png.mcmeta',
            'minecraft/textures/entity/end_gateway_beam.png',
            'legacyconsole/textures/lce/hud/hud_crosshair.png',
            'legacyconsole/textures/lce/hud/hotbar_item_back.png',
            'legacyconsole/textures/lce/hud/hotbar_offhand_slot.png',
            'legacyconsole/textures/ps4/maps/mapicons.png',
            'legacyconsole/textures/ps4/maps/additionalmapicons.png',
            'legacyconsole/plastic_ui_style.json',
            'legacyconsole/textures/ps4/panorama/day.jpg',
            'legacyconsole/textures/ps4/panorama/night.jpg',
            'legacyconsole/textures/ps4/menus/skinhdgraphics/progressbarbg.png',
            'legacyconsole/textures/ps4/menus/skinhdgraphics/progressbarfiller.png']
        for name in required: assert 'assets/' + name in names, name
        for folder in ['ps4/crafting', 'ps4/workstations', 'ps4/riding', 'lce/widgets/hd', 'lce/widgets/sd']:
            assert any('/' + folder + '/' in name for name in names), folder
        for name in names:
            assert '..' not in Path(name).parts and not name.startswith('/'), name
            assert not any(word in name for word in ['concrete', 'glazed_terracotta', '/parrot/']), name
            if name.startswith('assets/minecraft/textures/') and name.endswith('.png'):
                assert name in supported or name.endswith('/'+slug+'_red_bed.png'), name
                if '/items/bed' in name: assert name.endswith('/items/bed.png'), name
            if name.endswith('.mcmeta') and name != 'pack.mcmeta':
                data = json.loads(pack.read(name))
                if 'animation' in data:
                    im = Image.open(BytesIO(pack.read(name[:-7])))
                    count = im.height // im.width
                    for frame in data['animation'].get('frames', range(count)):
                        idx = frame if isinstance(frame, int) else frame['index']
                        assert 0 <= idx < count, (name, idx, count)
                        if isinstance(frame, dict): assert frame.get('time', 1) > 0
            if name in audit['textures']:
                assert hashlib.sha256(pack.read(name)).hexdigest() == audit['textures'][name]['sha256'], name
        for name in audit['textures']: assert name in names, name
        # Missing frontend tab skins retain their original silhouettes and alpha.
        # Only the native Plastic material palette changes; whole tab images
        # must never be stretched into the frontend nine-grid slots.
        for name,evidence in audit['textures'].items():
            adapter=evidence.get('adapter')
            if isinstance(adapter,dict) and adapter.get('kind','').startswith('Native frontend silhouette'):
                original=Image.open(project/'src/main/resources'/name).convert('RGBA')
                themed=Image.open(BytesIO(pack.read(name))).convert('RGBA')
                assert original.size==themed.size,name
                assert original.getchannel('A').tobytes()==themed.getchannel('A').tobytes(),name
        if slug=='plastic':
            for name,color in [('largetab_4',(51,126,158)),('largetaboff_4',(39,105,138))]:
                im=Image.open(BytesIO(pack.read('assets/legacyconsole/textures/ps4/menus/skinhdgraphics/'+name+'.png'))).convert('RGBA')
                assert im.getpixel((25,25))[:3]==color,name
            bed = Image.open(BytesIO(pack.read('assets/minecraft/textures/blocks/plastic_red_bed.png'))).convert('RGBA')
            assert bed.crop((6,6,22,38)).getextrema()[3] == (255,255), 'Transparent mattress top'
            assert bed.getpixel((10,10)) == (246,244,247,255), 'Native white-overlay pillow changed'
            assert bed.getpixel((10,30)) == (142,33,27,255), 'Native Bed_Red first pass changed'
        for part in ['head', 'foot']:
            model = json.loads(pack.read('assets/minecraft/models/block/bed_' + part + '.json'))
            assert len(model['elements']) == 6
            for element in model['elements']:
                assert all(0 <= n <= 16 for n in element['from'] + element['to'])
                for face in element['faces'].values():
                    assert all(0 <= n <= 16 for n in face['uv'])
        assert json.loads(pack.read('pack.mcmeta'))['pack']['pack_format'] == 3
        if source:
            from export_plastic import pck,pixels
            archive=next(n for n in audit['sources']if n.endswith('Data.pck'))
            payload=pck((source/archive).read_bytes())
            for name,digest in audit['sources'].items():
                assert hashlib.sha256((source/name).read_bytes()).hexdigest()==digest,name
            exact=0
            for name,evidence in audit['textures'].items():
                if 'uv' not in evidence:continue
                native=evidence['source'].split(':',1)[1]
                im=Image.open(BytesIO(payload[native][0])).convert('RGBA')
                u,v,x,y=evidence['uv'];crop=im.crop((round(u*im.width),round(v*im.height),round(x*im.width),round(y*im.height)))
                actual=Image.open(BytesIO(pack.read(name))).convert('RGBA')
                assert pixels(crop)==pixels(actual),name
                exact+=1
            info=next(n for n in pck((source/'TexturePack.pck').read_bytes())if n.endswith('Info.pck'))
            metadata=pck(pck((source/'TexturePack.pck').read_bytes())[info][0])
            assert pack.read('pack.png')==metadata['icon.png'][0]
            assert pack.read('assets/legacyconsole/textures/pack_comparison.png')==metadata['comparison.png'][0]
            raw=Image.open(BytesIO(payload['res/mob/shulker/endergolem.png'][0])).convert('RGBA');tile=raw.width
            for color in ['white','orange','magenta','light_blue','yellow','lime','pink','gray','silver','cyan','purple','blue','brown','green','red','black']:
                key='Shulker_Box_'+{'lime':'Light_Green','gray':'Grey'}.get(color,color.title());rgb=audit['palette'][key]
                tint=Image.new('RGBA',(tile,tile),((rgb>>16)&255,(rgb>>8)&255,rgb&255,255))
                expected=Image.alpha_composite(ImageChops.multiply(raw.crop((0,0,tile,tile)),tint),raw.crop((0,tile,tile,tile*2)))
                actual=Image.open(BytesIO(pack.read('assets/minecraft/textures/entity/shulker/shulker_'+color+'.png'))).convert('RGBA')
                assert pixels(actual)==pixels(expected),color
            print('Source atlas crops verified:',exact)
        print('PASS:',slug, len(audit['textures']), 'provenanced textures;', len(names), 'pack entries; 1.11 paths, exceptions, UI, models, hashes and animations')

if __name__ == '__main__':
    args = argparse.ArgumentParser()
    args.add_argument('--project', type=Path, required=True)
    args.add_argument('--vanilla', type=Path, required=True)
    args.add_argument('--slug',default='plastic');args.add_argument('--version',type=int,default=7);args.add_argument('--source',type=Path)
    x = args.parse_args()
    validate(x.project, x.vanilla,x.slug,x.version,x.source)
