#!/usr/bin/env python3
"""Import byte-identical UI assets from the requested Legacy4J 1.20.1 revision."""
import hashlib, json, shutil, sys
from pathlib import Path
root=Path(__file__).resolve().parents[1]
reference=Path(sys.argv[1])
source=reference/'common/src/main/resources/assets'
target=root/'src/main/resources/assets/legacyconsole'
manifest=[]
def copy(src,dst):
 dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(src,dst)
 manifest.append({'source':str(src.relative_to(reference)),'destination':str(dst.relative_to(root)),'sha256':hashlib.sha256(src.read_bytes()).hexdigest()})
for sub in ['textures/gui','textures/component/ps5']:
 for p in sorted((source/'legacy'/sub).rglob('*')):
  if p.is_file(): copy(p,target/p.relative_to(source/'legacy'))
for p in sorted((source/'minecraft/textures/gui/sprites/widget').glob('*')):
 if p.is_file(): copy(p,target/'textures/gui/sprites/widget'/p.name)
# UI audio is imported separately from LCE by import_lce_audio.py.
for src,dst in [('creative_tab_listing.json','creative_legacy4j.json'),('crafting_tab_listing.json','crafting_legacy4j.json')]:
 copy(source/'legacy'/src,target/dst)
for src,dst in [('fuel_length.png','brewing_fuel_length.png'),('brew_progress.png','brewing_progress.png'),('bubbles.png','brewing_bubbles.png')]:
 copy(source/'minecraft/textures/gui/sprites/container/brewing_stand'/src,target/'textures/gui/sprites/container'/dst)
(root/'licenses').mkdir(exist_ok=True)
shutil.copyfile(reference/'LICENSE.md',root/'licenses/Legacy4J-MIT.txt')
(root/'REFERENCE-ASSETS.json').write_text(json.dumps({'repository':'https://github.com/Wilyicaro/Legacy-Minecraft','branch':'1.20.1','revision':'80ca31049dd5ea9f7169810f3cadd0aa38114a51','files':manifest},indent=2)+'\n')
print(f'Imported {len(manifest)} original reference assets')
