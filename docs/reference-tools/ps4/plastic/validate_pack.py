"""Check 1.11 resource compatibility, source hashes, animation bounds and required UI coverage."""
import argparse, hashlib, json, zipfile
from io import BytesIO
from pathlib import Path
from PIL import Image

def validate(project, vanilla):
    root = project / 'src/main/resources/assets/legacyconsole'
    audit = json.loads((root / 'plastic_pack.json').read_text())
    with zipfile.ZipFile(root / 'packs/plastic-1.11.2-v6.zip') as pack, zipfile.ZipFile(vanilla) as java:
        names = set(pack.namelist())
        assert len(names) == len(pack.namelist()), 'Duplicate ZIP paths'
        supported = set(java.namelist())
        required = [
            'minecraft/textures/items/bed.png', 'minecraft/textures/blocks/plastic_red_bed.png',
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
                assert name in supported or name.endswith('/plastic_red_bed.png'), name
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
        for name,color in [('largetab_4',(51,126,158)),('largetaboff_4',(39,105,138))]:
            im=Image.open(BytesIO(pack.read('assets/legacyconsole/textures/ps4/menus/skinhdgraphics/'+name+'.png'))).convert('RGBA')
            assert im.getpixel((25,25))[:3]==color,name
        bed = Image.open(BytesIO(pack.read('assets/minecraft/textures/blocks/plastic_red_bed.png'))).convert('RGBA')
        assert bed.crop((6,6,22,38)).getextrema()[3] == (255,255), 'Transparent mattress top'
        assert bed.getpixel((10,10)) == (246,244,247,255), 'Native white-overlay pillow changed'
        assert bed.getpixel((10,30)) == (142,33,27,255), 'Native Bed_Red first pass changed'
        shells = set()
        for color in ['white','orange','magenta','light_blue','yellow','lime','pink','gray','silver','cyan','purple','blue','brown','green','red','black']:
            path = 'assets/minecraft/textures/entity/shulker/shulker_' + color + '.png'
            shells.add(Image.open(BytesIO(pack.read(path))).convert('RGBA').getpixel((20,8)))
        assert len(shells) == 16, 'Shulker shell colors collapsed to the untinted material'
        for part in ['head', 'foot']:
            model = json.loads(pack.read('assets/minecraft/models/block/bed_' + part + '.json'))
            assert len(model['elements']) == 6
            for element in model['elements']:
                assert all(0 <= n <= 16 for n in element['from'] + element['to'])
                for face in element['faces'].values():
                    assert all(0 <= n <= 16 for n in face['uv'])
        assert json.loads(pack.read('pack.mcmeta'))['pack']['pack_format'] == 3
        print('PASS:', len(audit['textures']), 'provenanced textures;', len(names), 'pack entries; 1.11 paths, exceptions, UI, models, hashes and animations')

if __name__ == '__main__':
    args = argparse.ArgumentParser()
    args.add_argument('--project', type=Path, required=True)
    args.add_argument('--vanilla', type=Path, required=True)
    x = args.parse_args()
    validate(x.project, x.vanilla)
