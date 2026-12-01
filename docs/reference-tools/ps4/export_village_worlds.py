#!/usr/bin/env python3
"""Export whole-world natural village start sets from the pinned mcps4 executable.

Pass --world INDEX to capture one independent profile. These captures use no Java
height/biome recordings, village locations, or expected village counts as input.
"""
import argparse
import ctypes as C
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile

from native_structure_preview import StructurePreview
from native_village_world import VillageWorld

TUNG = 3571706
WORLDS = [(TUNG, 54, 0), (TUNG, 64, 0), (TUNG, 192, 0), (TUNG, 320, 0),
          (TUNG, 54, 1), (TUNG, 54, 2), (-23456, 64, 1), (0, 320, 0), (123456789, 320, 0)]
# Only these Large-world starts need full piece records for the building comparisons.
# Every candidate in every profile still runs through the full native constructor.
DETAIL = {0: {(-120,58),(-103,-58),(-98,-32),(-98,71)},
          123456789: {(-87,28),(-83,78),(-75,-103),(-74,-60)}}


def write(path, data):
    path.write_text(json.dumps(data, separators=(',', ':')))


def capture(index, eboot, libc, services, destination):
    seed, size, scale = WORLDS[index]
    preview = StructurePreview(eboot, libc, services, seed, size, scale)
    oracle = VillageWorld(eboot, libc, preview, scale)
    grid = oracle.grid()
    preview.query('quart', 0, 0)  # populate the immutable native biome cache before forking
    rows = []
    # The native harness retains bound objects. Release each bounded batch by
    # exiting the child. Reuse the initialized generator in the parent.
    with tempfile.TemporaryDirectory() as work:
        batch = Path(work) / 'batch.json'
        for first in range(0, len(grid), 8):
            child = os.fork()
            if child == 0:
                try:
                    result = []
                    for x, z in grid[first:first+8]:
                        detailed = index == 0 or (x,z) in DETAIL.get(seed, ())
                        result.append(oracle.village(x,z,detailed))
                    write(batch, result)
                    os._exit(0)
                except BaseException:
                    import traceback
                    traceback.print_exc()
                    os._exit(1)
            _, status = os.waitpid(child, 0)
            if status != 0:
                raise RuntimeError(f'Native capture failed in profile {index}, batch {first}, status {status}')
            rows.extend(json.loads(batch.read_text()))
    starts = [r['chunk'] for r in rows if r['valid']]
    eligible = [r['chunk'] for r in rows if r['eligible']]
    half = size // 2
    sample_chunks = [(0,0), (half-1,half-1), (-half-1,-half)]
    heights = [dict(chunk=[x,z], solid=list(preview.heights(x,z)[0]),
                    surface=list(preview.heights(x,z)[1])) for x,z in sample_chunks]
    write(destination, dict(seed=seed, worldChunks=size, biomeScale=scale, grid=grid,
          eligible=eligible, starts=starts, heights=heights, detail=[r for r in rows if 'pieces' in r]))
    print(f'Seed {seed}, {size} chunks, scale {scale}: {len(grid)} candidates, '
          f'{len(eligible)} eligible, {len(starts)} saved', flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--eboot', type=Path, required=True)
    parser.add_argument('--libc', type=Path, required=True)
    parser.add_argument('--output-dir', type=Path, required=True)
    parser.add_argument('--world', type=int, choices=range(len(WORLDS)))
    args = parser.parse_args()
    for path, digest in [(args.eboot, 'c6089834fe1372854eed8f9acf2cb307f7009aaeb32ee303ce5bf6a1160786c8'),
                         (args.libc, '1936f5700cc590877d9bf493c6a6bb7714e84003dfd6d74a7d77b1869f71d816')]:
        if hashlib.sha256(path.read_bytes()).hexdigest() != digest:
            parser.error(f'Unexpected mcps4 input {path}')
    args.output_dir.mkdir(parents=True, exist_ok=True)
    if args.world is not None:
        with tempfile.TemporaryDirectory() as work:
            lib = Path(work) / 'preview.so'
            subprocess.run(['cc','-O2','-std=c99','-shared','-fPIC',
                Path(__file__).with_name('structure_preview_alloc.c'),'-o',lib], check=True)
            capture(args.world, args.eboot, args.libc, C.CDLL(str(lib)),
                    args.output_dir / f'world-{args.world}.json')
        return
    with tempfile.TemporaryDirectory() as work:
        profiles = []
        for i in range(len(WORLDS)):
            subprocess.run([sys.executable, __file__, '--eboot', args.eboot, '--libc', args.libc,
                            '--output-dir', work, '--world', str(i)], check=True)
            profiles.append(json.loads((Path(work) / f'world-{i}.json').read_text()))
        combine(profiles, args.output_dir)


def combine(profiles, output):
    detailed = [p['detail'] for p in profiles]
    large = [dict(seed=r['seed'],chunk=r['chunk'],pieces=r['pieces'],after=r['after'])
             for rows in detailed[7:] for r in rows]
    assert len(large) == sum(map(len, DETAIL.values()))
    write(output / 'ps4-village-graph-vectors.json', large)
    write(output / 'ps4-tung-village-vectors.json', detailed[0])
    write(output / 'ps4-village-world-vectors.json',
          [{k:v for k,v in p.items() if k not in ('heights','detail')} for p in profiles])
    write(output / 'ps4-structure-preview-vectors.json',
          [{k:p[k] for k in ('seed','worldChunks','biomeScale','heights')} for p in profiles])


if __name__ == '__main__':
    main()
