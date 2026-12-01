"""Seed-driven mcps4 biome layers, base terrain and both original preview height scans."""
import ctypes as C
from functools import lru_cache
from native_biome_settings import BiomeSettingsOracle
from native_terrain import TerrainOracle
from native_module import P, I, U


class Array(C.Structure):
    _fields_ = [('data', P), ('length', U)]


class StructurePreview:
    def __init__(self, executable, library, services, seed, chunks, scale=0):
        self.width = chunks
        self.seed = seed
        self.services = services
        self.biomes = n = BiomeSettingsOracle(executable, library)
        for name in ['iPBqs+YUUFw', '2HnmKiLmV6s', 'JrwFIMzKNr0', 'hMAe+TWS9mQ', 'byV+FWlAnB4', 'pZ9WXcClPO8', '9ByRMdo7ywg', 'aeHxLWwq0gQ']:
            n.game.bind(name, P(n.lib.base + n.lib.exports[name]))
        n.game.patch(0x376860, services.preview_ints)
        settings, table = n.alloc(8), n.alloc(0x300)
        n.w(settings, 'Q', table)
        for slot, value in [(0x260, chunks), (0x298, scale), (0x2a0, 0), (0x2a8, 0)]:
            n.w(table + slot, 'Q', n.callback(I, [P], lambda p, value=value: value))
        roots = n.call(0x3e0d20, Array, [U, P, P, P, P],
                       [seed, n.alloc(0x100), None, settings, None])
        assert roots.length == 3
        self.layers = {kind: n.read(roots.data + offset, 'Q')
                       for kind, offset in [('quart', 0), ('biome', 24)]}
        biomes = {i: p for i in range(256) if (p := n.game.read(0x1409fc0 + 8*i, 'Q'))}
        properties = {'values': {str(i): [n.read(p+0x10, 'f'), n.read(p+0x14, 'f')]
                                 for i, p in biomes.items()}}
        self.terrain = t = TerrainOracle(executable, library, properties)
        self.generator = t.generator(seed)
        t.w(self.generator + 0xc, 'I', chunks)
        # 0x558a70 allocates 65,536 packed shorts for a 128-high base chunk.
        t.buffer = t.alloc(0x20000)
        t.game.w(0x1409f50, 'Q', t.blocks[0])
        t.call(0x180010, None, [P, I, P, I], [t.container, 1, t.buffer, 65536])
        t.game.patch(0x91c30, services.preview_light_state)
        # Native MaterialColor and Material constructors. Bind the three base
        # terrain block identities to their captured registered material aliases.
        t.call(0x44cd50, None, [], [])
        t.call(0x44c270, None, [], [])
        for tile, alias in [(0, 0x14188d0), (1, 0x1418ec0), (9, 0x1418330)]:
            t.w(t.blocks[tile] + 0x170, 'Q', t.game.read(alias, 'Q'))
        t.game.w(0x1409f50, 'Q', t.blocks[0])
        self.tile = lru_cache(maxsize=512)(self._tile)
        self.heights = lru_cache(maxsize=256)(self._heights)

    def _area(self, kind, x, z, width, depth):
        n = self.biomes
        layer = self.layers[kind]
        fn = n.read(n.read(layer, 'Q') + 0x20, 'Q') - n.game.base
        array = n.call(fn, Array, [P, I, I, I, I], [layer, x, z, width, depth])
        assert array.length >= width * depth
        result = bytes((I * (width * depth)).from_address(array.data))
        # IDs fit in one byte; read the low byte of each little-endian int.
        self.services.release_preview_ints()
        return result[::4]

    def _tile(self, kind, tx, tz):
        return self._area(kind, tx*32, tz*32, 32, 32)

    def _heights(self, cx, cz):
        t = self.terrain
        t.region_ids = self._area('quart', cx*4-2, cz*4-2, 10, 10)
        C.memset(t.buffer, 0, 0x20000)
        t.call(0x506dd0, None, [P, I, I, P], [self.generator, cx, cz, t.container])
        return tuple(bytes(t.call(pc, I, [P, I, I], [t.container, x, z])
                           for x in range(16) for z in range(16))
                     for pc in (0x180290, 0x1801c0))

    def query(self, kind, x, z):
        if kind in ('height', 'surface'):
            return self.heights(x >> 4, z >> 4)[kind == 'surface'][(x & 15)*16 + (z & 15)]
        return self.tile(kind, x >> 5, z >> 5)[(z & 31)*32 + (x & 31)]
