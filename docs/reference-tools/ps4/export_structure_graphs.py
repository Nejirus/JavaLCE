#!/usr/bin/env python3
"""Reproduce structure graph fixtures from the pinned mcps4 executable (Linux x86-64)."""
import argparse,gzip,hashlib,json,platform
from pathlib import Path
from native_structure_graphs import Graphs
from native_structure_villages import Villages
from native_structure_scattered import Scattered
from native_structure_igloo import Igloos
from native_structure_grid import Grid
from native_structure_outposts import Outposts
p=argparse.ArgumentParser(description=__doc__);p.add_argument('--eboot',type=Path,required=True);p.add_argument('--libc',type=Path,required=True);p.add_argument('--output-dir',type=Path,required=True);a=p.parse_args()
if platform.system()!='Linux' or platform.machine() not in ['x86_64','AMD64']:p.error('Linux x86-64 required')
for path,digest in [(a.eboot,'c6089834fe1372854eed8f9acf2cb307f7009aaeb32ee303ce5bf6a1160786c8'),(a.libc,'1936f5700cc590877d9bf493c6a6bb7714e84003dfd6d74a7d77b1869f71d816')]:
 if hashlib.sha256(path.read_bytes()).hexdigest()!=digest:p.error('Unexpected reference input: '+str(path))
a.output_dir.mkdir(parents=True,exist_ok=True)
def write(name,cases):
 path=a.output_dir/name;path.write_text(json.dumps(cases,separators=(',',':')));print(name,len(cases),hashlib.sha256(path.read_bytes()).hexdigest(),flush=True)
seeds=[0,9,12345,-23456,82944867];o=Graphs(a.eboot)
for name,fn in [('ps4-mansion-grid-vectors.json',o.mansion),('ps4-monument-graph-vectors.json',o.monument),('ps4-monument-room-vectors.json',o.room_graph),('ps4-outpost-offset-vectors.json',o.outpost_offsets)]:write(name,[fn(s) for s in seeds])
o=Outposts(a.eboot);write('ps4-outpost-ground-vectors.json',[o.outpost_ground(h,accessory,wet) for h in [[63]*5,[70,72,68,71,69],[68,72,68,72,68],[70,73,65,71,69],[70,74,65,71,69],[40,45,50,55,60]] for accessory in [False,True] for wet in [0,1,2,4,8,16]])
o=Scattered(a.eboot,a.libc);write('ps4-scattered-start-vectors.json',[o.constructor(k,s,-160,992) for s in seeds+[2048] for k in ['desert','jungle','hut','igloo']])
write('ps4-scattered-ground-vectors.json',[o.ground(k,s,profile,partial) for s in seeds+[2048] for k in ['jungle','hut'] for profile in [0,1,2] for partial in [False,True]])
o=Igloos(a.eboot,a.libc);write('ps4-igloo-placement-vectors.json',[o.capture_igloo(s,h) for s in seeds+[2048] for h in [50,63,70]])
o=Grid(a.eboot,a.libc);write('ps4-village-grid-vectors.json',[o.capture_grid(s,size) for s in [0,123456789,-23456,82944867] for size in [54,64,192,320]])
villages=[]
for profile in json.loads(gzip.decompress(Path(__file__).with_name('structure-village-inputs.json.gz').read_bytes())):
 lookup={(k,x,z):v for k,x,z,v in profile['queries']}
 def query(k,x,z):return lookup[k,x,z]
 o=Villages(a.eboot,a.libc,query)
 for c in profile['cases']:villages.append(o.capture(c['seed'],*c['chunk'],c['category']))
write('ps4-village-graph-vectors.json',villages)
from native_structure_eligibility import Eligibility
profile=json.loads(gzip.decompress(Path(__file__).with_name('structure-tung-inputs.json.gz').read_bytes()));lookup={(k,x,z):v for k,x,z,v in profile['queries']}
o=Eligibility(a.eboot,a.libc,lambda k,x,z:lookup[k,x,z]);categories={b['id']:b['category'] for b in json.loads(gzip.decompress((Path(__file__).resolve().parents[3]/'src/test/resources/worldgen/ps4-biome-settings.json.gz').read_bytes()))['biomes']};cases=[]
for cx,cz in profile['grid']:
 eligible=o.can_start(profile['seed'],54,cx,cz);c=dict(chunk=[cx,cz],eligible=eligible,valid=False,pieces=[])
 if eligible:
  c.update(o.capture(profile['seed'],cx,cz,categories[lookup['biome',cx*16+8,cz*16+8]]));c['valid']=o.valid(c['pieces'],864)
 cases.append(c)
write('ps4-tung-village-vectors.json',cases)
