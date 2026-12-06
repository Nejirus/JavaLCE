from pathlib import Path
from PIL import Image,ImageDraw
import collections
root=Path('/workspace/scratch/parity127')
colors={0:(33,33,42),11:(245,92,14),87:(125,62,58),88:(91,77,55),89:(80,88,101),13:(143,143,143),7:(9,9,9),115:(180,34,42),127:(170,155,177)}
for suffix in ['base','native','before','after']:
 raw=(root/f'foo-{suffix}.raw').read_bytes();result=Image.new('RGB',(768,530),(240,240,240));d=ImageDraw.Draw(result)
 for row,y in enumerate([34,35,60]):
  im=Image.new('RGB',(128,64));im.putdata([colors[raw[(x*64+z)*128+y]] for z in range(64)for x in range(128)]);im=im.resize((640,128),Image.Resampling.NEAREST)
  result.paste(im,(55,30+row*165));d.text((5,30+row*165),f'Y={y}',fill='black')
  for x in range(0,129,16):d.line((55+x*5,30+row*165,55+x*5,158+row*165),fill=(190,190,190))
  for z in range(0,65,16):d.line((55,30+row*165+z*2,695,30+row*165+z*2),fill=(190,190,190))
  for x,z in [(53,-2),(-32,-30)]:
   px=55+(x+48)*5;py=30+row*165+(z+48)*2;d.ellipse((px-3,py-3,px+3,py+3),outline=(10,255,0),width=2)
 d.text((55,4),f'foo / Large / Large: {suffix}',fill='black');result.save(root/f'foo-{suffix}.png')
biomes=(root/'foo-biomes.raw').read_bytes();print('biome IDs',collections.Counter(biomes).most_common());
for x,y,z in [(53,35,-2),(-32,34,-30)]:print(x,y,z,'biome',biomes[((x+48)*64+z+48)*128+y])
