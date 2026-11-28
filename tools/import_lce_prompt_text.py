"""Import LCE's runtime tooltip font and original crafting description strings.
Usage: python tools/import_lce_prompt_text.py /path/to/pinned/MinecraftLCE-7thGen
The atlas is copied unchanged; metrics follow CFontData/UIBitmapFont rather than
Flash's embedded fallback outlines, which UIController replaces at runtime.
"""
from pathlib import Path
import hashlib,json,re,shutil,sys,xml.etree.ElementTree as ET
from PIL import Image
project=Path(__file__).resolve().parents[1];checkout=Path(sys.argv[1]);target=project/'src/main/resources/assets/legacyconsole';sha=lambda b:hashlib.sha256(b).hexdigest()
original='Minecraft.Client/Common/res/TitleUpdate/res/font/Mojangles_7.png';dst=target/'textures/lce/font/mojangles_7.png';dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(checkout/original,dst)
code=(checkout/'Minecraft.Client/Common/UI/UIFontData.cpp').read_text(encoding='utf-8-sig');code=re.sub(r'/\*.*?\*/|//[^\n]*','',code,flags=re.S)
body=re.search(r'Codepoints\[FONTSIZE\]\s*=\s*\{(.*?)\};',code,re.S)[1];codes=[int(v,16) for v in re.findall(r'0x[\da-fA-F]+',body)];assert len(codes)==460
image=Image.open(dst).convert('RGBA');assert image.size==(190,264)
glyphs={}
for i,point in enumerate(codes):
 x=i%23*8;y=i//23*13;box=image.crop((x,y,x+8,y+13)).getbbox();advance=5 if box is None or box[2]==1 else box[2]
 # CFontData starts xMax at zero, uses whitespace width if it stays zero.
 glyphs.setdefault(str(point),dict(x=x,y=y,advance=advance,ink=list(box) if box else None))
font=dict(atlas='lce/font/mojangles_7',width=190,height=264,cellWidth=8,cellHeight=13,space=5,pixel=1,glyphs=glyphs)
font_file=target/'prompt_font.json';font_file.write_text(json.dumps(font,indent=2)+'\n')
strings_path='Minecraft.Client/Common/Media/strings.resx';strings={n.attrib['name']:n.findtext('value','') for n in ET.parse(checkout/strings_path).getroot().findall('data')};descriptions={};bindings={}
for filename,add in [('Tile.cpp',0),('Item.cpp',256)]:
 path='Minecraft.World/'+filename;text=(checkout/path).read_text(encoding='utf-8-sig');text=re.sub(r'/\*.*?\*/|//[^\n]*','',text,flags=re.S)
 for statement in text.split(';'):
  desc=re.search(r'setUseDescriptionId\((IDS_DESC_\w+)\)',statement)
  constructor=re.search(r'new\s+\w+\(\s*(\d+)\s*[,)]',statement)
  if not desc or not constructor or desc[1] not in strings:continue
  ident=str(int(constructor[1])+add);bindings[ident]=desc[1];descriptions[ident]=strings[desc[1]]
# The crafting source uses the string-making description specifically for white wool.
if 'IDS_DESC_WOOLSTRING' in strings:descriptions['35:0']=strings['IDS_DESC_WOOLSTRING'];bindings['35:0']='IDS_DESC_WOOLSTRING'
assert bindings['5']=='IDS_DESC_WOODENPLANKS' and bindings['58']=='IDS_DESC_CRAFTINGTABLE' and bindings['280']=='IDS_DESC_STICK'
desc_file=target/'crafting_descriptions.json';desc_file.write_text(json.dumps(descriptions,ensure_ascii=False,indent=2)+'\n')
sources=['Minecraft.Client/Common/UI/UIController.cpp','Minecraft.Client/Common/UI/UIBitmapFont.cpp','Minecraft.Client/Common/UI/UIBitmapFont.h','Minecraft.Client/Common/UI/UIFontData.cpp','Minecraft.Client/Common/UI/UIFontData.h','Minecraft.Client/Common/UI/IUIScene_CraftingMenu.cpp','Minecraft.Client/Common/UI/UIScene_CraftingMenu.cpp',strings_path,'Minecraft.World/Tile.cpp','Minecraft.World/Item.cpp','Minecraft.Client/Common/Media/skin.swf','Minecraft.Client/Common/Media/skinHD.swf','Minecraft.Client/Common/Media/skinGraphics.swf','Minecraft.Client/Common/Media/skinHDGraphics.swf']
manifest=dict(repository='https://github.com/chrisGrando/MinecraftLCE-7thGen',revision='acff48c2c7e18406fd6000b56945746ca9a6eb69',assets=[dict(source=original,destination=dst.relative_to(project).as_posix(),sha256=sha(dst.read_bytes()))],sources=[dict(path=p,sha256=sha((checkout/p).read_bytes())) for p in sources],data=[dict(destination=f.relative_to(project).as_posix(),sha256=sha(f.read_bytes())) for f in [font_file,desc_file]],description_bindings=bindings,ports=['UIController::SetupFont installs UIBitmapFont instead of the SWF fallback outline font.','CFontData: 23x20 cells, 8x13 pixels, alpha-only masks, advance from the rightmost opaque pixel and 5px whitespace.','UIBitmapFont::GetGlyphBitmap: source scale 2 at 720p and 3 at 1080p, therefore one atlas pixel per automatic GUI unit.','IUIScene_CraftingMenu::handleKeyDown/UpdateTooltips: Square cycles Inventory, Description, Ingredients; no Craft All or Craftable controller actions.','Original Tile/Item setUseDescriptionId bindings and strings.resx texts; no replacement descriptions are written.'],adaptations=['Tooltip text is centered by its actual source bitmap ink bounds within each original controller glyph frame, instead of using a Flash TextField origin as Java ink coordinates.','The original two-source-pixel TextField inset is retained; the original font atlas adds its own one-pixel leading bearing. Existing text colours remain.','Java-specific recipes without a corresponding original LCE use-description stay blank, following the source release fallback.','Keyboard/mouse batch crafting and keyboard recipe filtering remain optional Java shortcuts; controller prompts and bindings follow LCE.'])
(project/'LCE-PROMPT-TEXT.json').write_text(json.dumps(manifest,indent=2)+'\n');print('Imported one unchanged LCE font atlas,',len(glyphs),'glyphs and',len(descriptions),'original descriptions')
