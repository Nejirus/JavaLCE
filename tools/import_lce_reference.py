"""Translate the pinned LCE creative catalog and copy its original panel artwork.

Usage: python3 tools/import_lce_reference.py /path/to/MinecraftLCE-7thGen
The checkout must contain the C++ source, headers and Common/Media assets.
"""
from pathlib import Path
import hashlib, json, re, shutil, sys

revision = 'acff48c2c7e18406fd6000b56945746ca9a6eb69'
reference = Path(sys.argv[1])
project = Path(__file__).resolve().parents[1]
resource = project / 'src/main/resources/assets/legacyconsole'
source_path = 'Minecraft.Client/Common/UI/IUIScene_CreativeMenu.cpp'
source = (reference / source_path).read_text(errors='replace')
symbols = {}
for path in (reference / 'Minecraft.World').glob('*.h'):
    for name, value in re.findall(r'static\s+const\s+(?:unsigned\s+)?int\s+(\w+)\s*=\s*(-?\d+)\s*;', path.read_text(errors='replace')):
        symbols[path.stem + '::' + name] = int(value)
symbols.update({'Tile::clay': 82, 'Tile::vine': 106})
for kind, leaf in [('DEFAULT', 'NORMAL'), ('EVERGREEN', 'EVERGREEN'), ('BIRCH', 'BIRCH'), ('JUNGLE', 'JUNGLE')]:
    symbols['Sapling::TYPE_' + kind] = symbols['LeafTile::' + leaf + '_LEAF']
source = re.sub(r'/\*.*?\*/|//[^\n]*', '', source, flags=re.S)
source = source[source.index('DEF(eCreativeInventory_BuildingBlocks)'):source.index('specs = new')]
groups, group = {}, None
for match in re.finditer(r'\b(DEF|ITEM|ITEM_AUX)\(', source):
    start, end, depth = match.end(), match.end(), 1
    while depth:
        depth += (source[end] == '(') - (source[end] == ')')
        end += 1
    args = source[start:end - 1].strip()
    if match[1] == 'DEF':
        group = args.removeprefix('eCreativeInventory_')
        groups[group] = []
        continue
    item, _, aux = args.partition(',')
    entry = {'id': symbols[item.strip()], 'meta': 0}
    if aux.strip().startswith('MACRO_MAKEPOTION_AUXVAL'):
        flags = [x.strip() for x in aux.strip()[len('MACRO_MAKEPOTION_AUXVAL('):-1].split(',')]
        effect = flags[2].removeprefix('MASK_').lower()
        effect = {'speed': 'swiftness', 'instantdamage': 'harming', 'instanthealth': 'healing', 'nightvision': 'night_vision', 'type_awkward': 'awkward'}.get(effect, effect)
        entry = {'potion': effect, 'splash': flags[0] == 'MASK_SPLASH', 'strong': 'LEVEL2' in flags[1], 'long': 'EXTENDED' in flags[1]}
    elif aux:
        value = aux.strip()
        entry['meta'] = int(value) if value.isdigit() else symbols[value]
        if entry['id'] == 383:
            entry['egg'] = entry.pop('meta')
    groups[group].append(entry)

tabs = [
    ('Building Blocks', 'structures', ['BuildingBlocks']),
    ('Decorations', 'decoration', ['Decoration']),
    ('Redstone and Transport', 'redstone_and_transport', ['Transport', 'Redstone']),
    ('Materials', 'materials', ['Materials']),
    ('Food', 'food', ['Food']),
    ('Tools, Weapons and Armour', 'tools', ['ToolsArmourWeapons']),
    ('Brewing', 'brewing', ['Brewing', 'Potions_Level2_Extended', 'Potions_Extended', 'Potions_Level2', 'Potions_Basic']),
    ('Miscellaneous', 'misc', ['Misc']),
]
catalog = []
for title, icon, parts in tabs:
    items = [item for part in parts for item in groups[part]]
    if parts == ['ToolsArmourWeapons']: items.append({'enchantments': True})
    catalog.append({'title': title, 'icon': icon, 'items': items})
(resource / 'creative_lce.json').write_text(json.dumps({'revision': revision, 'tabs': catalog}, indent=2) + '\n')

assets = []
for original, filename in [('Creative_Panel_8.png', 'creative_panel.png'), ('Tab_Creative8_L.png', 'creative_tab_left.png'), ('Tab_Creative8_M.png', 'creative_tab_middle.png'), ('Tab_Creative8_R.png', 'creative_tab_right.png')]:
    source = 'Minecraft.Client/Common/Media/Graphics/PanelsAndTabs/' + original
    destination = resource / 'textures/lce' / filename
    destination.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(reference / source, destination)
    assets.append({'source': source, 'destination': str(destination.relative_to(project)), 'sha256': hashlib.sha256(destination.read_bytes()).hexdigest()})
(project / 'LCE-REFERENCE.json').write_text(json.dumps({'repository': 'https://github.com/chrisGrando/MinecraftLCE-7thGen', 'revision': revision, 'catalog_source': source_path, 'assets': assets}, indent=2) + '\n')
print('Translated', sum(len(t['items']) for t in catalog), 'catalog entries into eight LCE tabs; copied', len(assets), 'original assets.')
