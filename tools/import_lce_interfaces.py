"""Copy LCE interface art and losslessly extract the PS4 skin's embedded bitmaps.

Usage: python3 tools/import_lce_interfaces.py /path/to/MinecraftLCE-7thGen
PNG assets are copied verbatim. PS4 icons come from DefineBitsLossless2, not a
redrawn or substituted controller set. Requires Pillow for PNG encoding only.
"""
from pathlib import Path
import hashlib, json, shutil, struct, sys, zlib
from PIL import Image

project = Path(__file__).resolve().parents[1]
reference = Path(sys.argv[1])
target = project / 'src/main/resources/assets/legacyconsole/textures/lce'
target.mkdir(parents=True, exist_ok=True)
assets = []

def record(path, source, **extra):
    assets.append(dict(source=source, destination=str(path.relative_to(project)),
                       sha256=hashlib.sha256(path.read_bytes()).hexdigest(), **extra))

art = {
    'PS3/Media/Graphics/SignEditBackground.png': 'sign_background.png',
    'Common/Media/Graphics/PanelsAndTabs/Crafting_Panel.png': 'crafting_panel.png',
    'Common/Media/Graphics/PanelsAndTabs/Crafting_Panel2x2.png': 'crafting_panel_personal.png',
    'Common/Media/Graphics/PanelsAndTabs/Crafting_Panel_Small.png': 'crafting_panel_small.png',
    'Common/Media/Graphics/PanelsAndTabs/Tab_Left.png': 'crafting_tab_left.png',
    'Common/Media/Graphics/PanelsAndTabs/Tab_Middle.png': 'crafting_tab_middle.png',
    'Common/Media/Graphics/PanelsAndTabs/Tab_Right.png': 'crafting_tab_right.png',
    'PS3/Media/CraftingPanels/Crafting_3SlotLargeV.png': 'crafting_selector.png',
    'PS3/Media/CraftingPanels/Crafting_2SlotLargeV.png': 'crafting_selector_two.png',
    'PS3/Media/CraftingPanels/Craft_Highlight_L.png': 'crafting_highlight.png',
    'PS3/Media/CraftingPanels/Crafting_SlotLarge.png': 'crafting_slot.png',
}
for original, filename in [('Arrow_Off.png','arrow_off.png'),('Arrow_On.png','arrow_on.png'),
                           ('Flame_Off.png','flame_off.png'),('Flame_On.png','flame_on.png'),
                           ('EnchantmentButtonEmpty.png','enchant_empty.png'),
                           ('EnchantmentButtonActive.png','enchant_active.png'),
                           ('EnchantmentButtonSelected.png','enchant_selected.png'),
                           ('AnvilPlus.png','anvil_plus.png'),('AnvilHammer.png','anvil_hammer.png'),
                           ('AnvilCross.png','anvil_cross.png')]:
    art['Common/Media/Graphics/' + original] = filename
for original,filename in [('BrewingStand.png','brewing_stand.png'),
                          ('BrewingBubbles_Off.png','brewing_bubbles_off.png'),('BrewingBubbles_On.png','brewing_bubbles_on.png'),
                          ('BrewingArrow_Off.png','brewing_arrow_off.png'),('BrewingArrow_On.png','brewing_arrow_on.png')]:
    art['Common/Media/Graphics/'+original]=filename
for y in ['Top','Mid','Bot']:
    for x in ['L','M','R']:
        art['Common/Media/Graphics/PanelsAndTabs/Panel_'+y+'_'+x+'.png']='panel_'+y.lower()+'_'+x.lower()+'.png'
for source, filename in art.items():
    source = 'Minecraft.Client/' + source
    path = target / filename
    shutil.copyfile(reference / source, path)
    record(path, source)

source = 'Minecraft.Client/Common/res/misc/mapbg.png'
path = project / 'src/main/resources/assets/minecraft/textures/map/map_background.png'
path.parent.mkdir(parents=True, exist_ok=True)
shutil.copyfile(reference / source, path)
record(path, source)

source = 'Minecraft.Client/OrbisMedia/Media/skinOrbis.swf'
data = (reference / source).read_bytes()
source_hash = hashlib.sha256(data).hexdigest()
body = zlib.decompress(data[8:]) if data[:3] == b'CWS' else data[8:]
rect_bits = body[0] >> 3
offset = (5 + rect_bits * 4 + 7) // 8 + 4
bitmaps, names = {}, {}
while offset + 2 <= len(body):
    header = struct.unpack_from('<H',body,offset)[0]; offset += 2
    tag, length = header >> 6, header & 63
    if length == 63:
        length = struct.unpack_from('<I',body,offset)[0]; offset += 4
    raw = body[offset:offset+length]; offset += length
    if tag == 36:
        identifier, fmt, width, height = struct.unpack_from('<HBHH',raw)
        if fmt == 5: bitmaps[identifier] = (width,height,zlib.decompress(raw[7:]))
    if tag in (56,76):
        count = struct.unpack_from('<H',raw)[0]; i = 2
        for _ in range(count):
            identifier = struct.unpack_from('<H',raw,i)[0]; i += 2
            end = raw.index(0,i); names[raw[i:end].decode()] = identifier; i = end+1
    if tag == 0: break

buttons = {'ButtonA':'cross','ButtonB':'circle','ButtonX':'square','ButtonY':'triangle',
           'ButtonLeftBumper':'left_bumper','ButtonRightBumper':'right_bumper',
           'ButtonLeftTrigger':'left_trigger','ButtonRightTrigger':'right_trigger',
           'ButtonLS':'left_stick_button','ButtonRS':'right_stick_button',
           'ButtonLeftStick':'left_stick','ButtonRightStick':'right_stick',
           'ButtonStart':'start_button','ButtonBack':'back_button',
           'ButtonDpadU':'dpad_up','ButtonDpadD':'dpad_down',
           'ButtonDpadL':'dpad_left','ButtonDpadR':'dpad_right'}
for symbol, filename in buttons.items():
    identifier = names[symbol]; width,height,raw = bitmaps[identifier]
    assert len(raw) == width*height*4
    rgba = bytearray()
    for i in range(0,len(raw),4):
        a,r,g,b = raw[i:i+4]
        rgba.extend((min(255,round(r*255/a)) if a else 0,
                     min(255,round(g*255/a)) if a else 0,
                     min(255,round(b*255/a)) if a else 0,a))
    path = target / 'ps4' / (filename + '.png'); path.parent.mkdir(exist_ok=True)
    Image.frombytes('RGBA',(width,height),bytes(rgba)).save(path)
    record(path,source,source_sha256=source_hash,symbol=symbol,bitmap_id=identifier,
           width=width,height=height,rgba_sha256=hashlib.sha256(rgba).hexdigest())
(project/'LCE-INTERFACES.json').write_text(json.dumps(dict(
    repository='https://github.com/chrisGrando/MinecraftLCE-7thGen',
    revision='acff48c2c7e18406fd6000b56945746ca9a6eb69',assets=assets),indent=2)+'\n')
print('Imported',len(art),'original PNGs and',len(buttons),'PS4 skin bitmaps.')
