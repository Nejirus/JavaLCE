"""Compare original PS4 1.55 structure ground routines with Minecraft's Java routines.

Generate native inputs/results, run the optional Gradle Java fixture, then compare.
Only allocator, direction identity and synthetic world services are supplied by the
existing geometry harness. No game startup or biome generation is executed.
"""
import ctypes as C
import hashlib
import json
from pathlib import Path
import sys


def generate(binary, directory):
    from village_geometry_155 import Geometry
    from native_module import P, I, U

    directory.mkdir(parents=True, exist_ok=True)
    geometry = Geometry(binary)
    module = geometry.m
    case = {}

    def top(world, position):
        x = geometry.get(position, 0, I)
        z = geometry.get(position, 8, I)
        relief = ((13 * x + 17 * z + case['salt']) & 31) if case['mode'] else 0
        return ((case['base'] + relief) << 32) | (x & 0xffffffff)

    module.patch(0x347ae0, geometry.cb(U, [P, P], top))
    dimension_vtable = geometry.get(geometry.get(geometry.world, 0x1c8))
    ground_level = geometry.cb(I, [P], lambda dimension: 64)
    geometry.put(dimension_vtable, 0x90, C.cast(ground_level, P).value)
    village = module.function(0x5a2530, I, [P, P, P])
    temple = module.function(0x4c4d70, C.c_bool, [P, P, P, I])
    cases, results = [], []
    for salt in [0, 9, 12345, -23456, 82944867]:
        for base in [4, 32, 53, 63, 64, 90]:
            for mode in [0, 1]:
                for width, depth in [(5, 5), (9, 6), (21, 21)]:
                    for clip_kind in range(4):
                        x, z = -23 + salt % 47, 13 - salt % 29
                        box = [x, 64, z, x + width - 1, 77, z + depth - 1]
                        clips = [
                            [-512, 0, -512, 512, 255, 512],
                            [x, 0, z, x + width // 2, 255, z + depth // 2],
                            [x + width // 2, 0, z + depth // 2, x + width, 255, z + depth],
                            [512, 0, 512, 527, 255, 527],
                        ]
                        case = dict(salt=salt, base=base, mode=mode, box=box,
                                    clip=clips[clip_kind], offset=-1 if salt % 2 else 0)
                        cases.append(case)
                        bounds, clip, piece = geometry.buf(24), geometry.buf(24), geometry.buf(0x140)
                        for i, value in enumerate(box):
                            geometry.put(bounds, 4 * i, value, I)
                        for i, value in enumerate(case['clip']):
                            geometry.put(clip, 4 * i, value, I)
                        geometry.put(piece, 8, bounds)
                        geometry.put(piece, 0x8c, -1, I)
                        average = village(piece, geometry.world, clip)
                        accepted = temple(piece, geometry.world, clip, case['offset'])
                        results.append(dict(village=average, temple=accepted,
                                            templeBox=list((I * 6).from_address(bounds))))
    (directory / 'inputs.json').write_text(json.dumps(cases) + '\n')
    (directory / 'native.json').write_text(json.dumps(results) + '\n')
    print('Native structure ground cases:', len(results))


def compare(directory):
    inputs = json.loads((directory / 'inputs.json').read_text())
    native = json.loads((directory / 'native.json').read_text())
    java = json.loads((directory / 'java.json').read_text())
    assert len(inputs) == len(native) == len(java), 'Different case counts'
    differences = [dict(input=case, native=a, java=b)
                   for case, a, b in zip(inputs, native, java) if a != b]
    report = dict(
        executable_sha256='4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224',
        cases=len(inputs),
        inputs_sha256=hashlib.sha256((directory / 'inputs.json').read_bytes()).hexdigest(),
        differences=differences,
    )
    (directory / 'comparison.json').write_text(json.dumps(report, indent=2) + '\n')
    print('Structure ground cases:', len(inputs), 'differences:', len(differences))
    return 1 if differences else 0


if __name__ == '__main__':
    if len(sys.argv) == 4 and sys.argv[1] == 'generate':
        generate(sys.argv[2], Path(sys.argv[3]))
    elif len(sys.argv) == 3 and sys.argv[1] == 'compare':
        sys.exit(compare(Path(sys.argv[2])))
    else:
        sys.exit('Usage: ground_height_155.py generate EBOOT DIRECTORY | compare DIRECTORY')
