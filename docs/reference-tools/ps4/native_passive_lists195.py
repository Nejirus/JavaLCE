"""Isolated PS4 1.95 friendly-spawner recovery; explicit synthetic services, no game startup."""
import sys,json,ctypes as C
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent))
from native_biome_settings import BiomeSettingsOracle
n=BiomeSettingsOracle(sys.argv[1],sys.argv[2])
rows=[]
for id in range(256):
 b=n.game.read(0x1409fc0+id*8,'Q')
 if not b:continue
 lists={}
 for name,offset in [('ANIMAL',0x90),('AMBIENT',0x170),('WATER',0xb0),('SQUID',0x110),('WOLF',0xf0),('CHICKEN',0xd0),('MOOSHROOM',0x130)]:
  begin=n.read(b+offset+8,'Q');end=n.read(b+offset+16,'Q');entries=[]
  assert end>=begin and (end-begin)%8==0 and end-begin<4096,(id,name,begin,end)
  for at in range(begin,end,8):
   e=n.read(at,'Q');entries.append(dict(type=hex(n.read(e+0x10,'Q')),weight=n.read(e+8,'I'),min=n.read(e+0x18,'I'),max=n.read(e+0x1c,'I')))
  lists[name]=entries
 rows.append(dict(id=id,lists=lists))
Path(sys.argv[3]).write_text(json.dumps(rows,indent=2)+'\n');print('Captured',len(rows),'biomes; entries',sum(len(l)for r in rows for l in r['lists'].values()))
