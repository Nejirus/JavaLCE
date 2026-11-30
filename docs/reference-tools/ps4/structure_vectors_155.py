"""Run PS4 1.55's feature-cell and room-order routines with controlled biome inputs.

Usage on x86-64 Linux: python structure_vectors_155.py path/to/eboot.bin
"""
import ctypes as C
import hashlib
import sys
from pathlib import Path
from native_module import Module, I, P, U

binary = Path(sys.argv[1])
assert hashlib.sha256(binary.read_bytes()).hexdigest() == '4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224'
module = Module(binary)
libc = C.CDLL(None)
for address, name in [(0xe8c980, 'malloc'), (0xe8c9b0, 'free'),
                      (0xe8caf0, 'memmove'), (0xe8cb20, 'memset')]:
    module.patch(address, getattr(libc, name))
canary = U(0x155)
module.w(0x11f8080, 'Q', C.addressof(canary))
callback = C.CFUNCTYPE(C.c_bool, P, P, I, I)
module.patch(0xe2a70, callback(lambda source, mask, x, z: (x * 7 + z * 11) % modulus == 0))
module.trap_unbound()
cell_origin = module.function(0xa4010, U, [P, I, I])
is_start = module.function(0xa4070, C.c_bool, [P, P, P, I, I, I])
set_seed = module.function(0x49a5d0, None, [P, U])
shuffle = module.function(0xc719f0, None, [P, P])
rng = C.create_string_buffer(128)

for seed, width, spacing, gap, salt, qx, qz, modulus in [
    (0, 54, 32, 5, 10387313, -1, -1, 7),
    (12345, 64, 32, 6, 10387319, 0, 0, 13),
    (-23456, 192, 80, 6, 10387319, -1, 0, 7),
    (82705198, 320, 32, 5, 10387313, -52, 78, 17),
    (19, 54, 32, 5, 10387313, 0, -1, 10007),
]:
    config = (I * 6)(60 if width < 128 else 40, spacing, gap)
    packed = cell_origin(config, qx, qz)
    ox, oz = C.c_int32(packed).value, C.c_int32(packed >> 32).value
    hits = []
    for x in range(ox, ox + spacing - gap):
        for z in range(oz, oz + spacing - gap):
            set_seed(rng, seed + ox * 341873128712 + oz * 132897987541 + salt)
            if is_start(config, rng, None, width, x, z):
                hits.append((x, z))
    print(seed, width, ox, oz, modulus, hits, flush=True)

for seed in (0, -12345):
    rooms = (U * 12)(*range(12))
    begin = C.addressof(rooms)
    vector = (U * 4)(0, begin, begin + C.sizeof(rooms), begin + C.sizeof(rooms))
    set_seed(rng, seed)
    shuffle(vector, rng)
    print('rooms', seed, list(rooms), flush=True)
