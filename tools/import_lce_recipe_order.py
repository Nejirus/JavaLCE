"""Extract LCE's registration order, inlining its recipe helpers at their call sites."""
from pathlib import Path
import json,re,sys
reference=Path(sys.argv[1]);project=Path(__file__).resolve().parents[1]
symbols={}
for p in (reference/'Minecraft.World').glob('*.h'):
    for n,v in re.findall(r'static\s+const\s+(?:unsigned\s+)?int\s+(\w+)\s*=\s*(-?\d+)\s*;',p.read_text(errors='replace')):
        symbols[p.stem+'::'+n]=int(v)
        if n.endswith('_Id'):symbols[p.stem+'::'+n[:-3]]=int(v)
source=(reference/'Minecraft.World/Recipes.cpp').read_text(errors='replace')
helpers={'pToolRecipies':'ToolRecipies','pFoodRecipies':'FoodRecipies','pStructureRecipies':'StructureRecipies',
         'pArmorRecipes':'ArmorRecipes','pWeaponRecipies':'WeaponRecipies','pClothDyeRecipes':'ClothDyeRecipes','pOreRecipies':'OreRecipies'}
for variable,name in helpers.items():
    source=source.replace(variable+'->addRecipes(this);',(reference/('Minecraft.World/'+name+'.cpp')).read_text(errors='replace'))
source=re.sub(r'/\*.*?\*/|//[^\n]*','',source,flags=re.S)
entries=[]
for m in re.finditer(r'add(?:Shaped|Shapeless)Recipy\(\s*new ItemInstance\(\s*(?:\([^)]*\)\s*)?(\w+::\w+)([^)]*)\)',source):
    if m[1] not in symbols:continue
    args=m[2].split(',');meta=0
    if len(args)>2:
        v=args[2].strip();meta=int(v) if v.isdigit() else symbols.get(v,0)
    e={'id':symbols[m[1]],'meta':meta,'symbol':m[1]}
    if e not in entries:entries.append(e)
out=project/'src/main/resources/assets/legacyconsole/crafting_lce_order.json'
assert len(entries)>60,'No usable C++ recipe registration order'
out.write_text(json.dumps({'revision':'acff48c2c7e18406fd6000b56945746ca9a6eb69','source':'Minecraft.World/Recipes.cpp','order':entries},indent=2)+'\n')
print('Translated',len(entries),'LCE recipe output positions.')
