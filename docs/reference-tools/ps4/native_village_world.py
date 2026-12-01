"""Natural village starts from mcps4, including the new-world save callback.

The candidate pass visits every playable chunk with the native placement code.
For each resulting grid hit, a radius-zero LargeFeature visit then tests that
chunk exactly once against seeded PS4 terrain. The native feature cache, biome
gate, constructor, bounding-box union and validity check all execute.
"""
import ctypes as C
from native_module import P, I, U
from native_structure_grid import Grid


class VillageWorld(Grid):
    def __init__(self, executable, library, preview, scale):
        super().__init__(executable, library)
        self.query = preview.query
        self.seed = preview.seed
        self.size = preview.width
        m, n = self.m, preview.biomes
        # Use original registry IDs and both vectors built by the original
        # initialization routine. No village allow/exclude list comes from Java.
        n.call(0x753100, None, [], [])
        self.biomes = {i: n.game.read(0x1409fc0 + 8*i, 'Q') for i in range(256)}
        for i, ptr in self.biomes.items():
            m.w(0x1409fc0 + 8*i, 'Q', ptr)
        for address in (0x1434140, 0x1434160):
            C.memmove(m.base + address, n.game.base + address, 32)
        self.excluded = m.base + 0x1434160
        self.put(self.get(self.settings), 0x298, self.pointer(I, [P], lambda p: scale))
        m.patch(0xaf4a20, self.cb(P, [P], lambda p: None))  # no map editor
        C.memmove(m.base + 0x6bba10, n.game.base + 0x6bba10, 12)
        source = self.buf(0x100)
        table = self.buf(0x100)
        self.put(source, 0, table)
        self.put(self.get(self.world), 0xc0, self.pointer(P, [P], lambda p: source))
        self.put(source, 8, preview.layers['quart'])
        self.put(table, 0x10, self.pointer(P, [P, P], lambda src, pos:
                 self.biomes[self.query('biome', self.get(pos, 0, I), self.get(pos, 8, I))]))
        # Call original viability against the other module's original quart
        # layer. Release its temporary IntCache allocations after each query.
        def viable(src, x, z, radius, vector):
            if self.grid_only:
                return True
            result = m.function(0x8e050, I, [P, I, I, I, P])(src, x, z, radius, vector)
            preview.services.release_preview_ints()
            return bool(result & 255)
        self.put(table, 0x48, self.pointer(C.c_bool, [P, I, I, I, P], viable))
        m.patch(0x3796f0, self.cb(None, [], lambda: None))
        self.grid_only = False
        # Construct the actual feature to obtain its default spacings, world
        # width and empty start cache. Save I/O is replaced with observation.
        self.feature = self.buf(0x220)
        m.function(0x753c20, None, [P, P, I])(self.feature, self.gen, self.size)
        self.put(self.feature, 0x28, self.world)
        original = self.get(self.feature)
        vtable = self.buf(0x90)
        C.memmove(vtable, original, 0x70)
        self.put(self.feature, 0, vtable)
        self.put(self.feature, 8, 0, I)
        self.put(vtable, 0x50, self.pointer(None, [P, P], lambda *args: None))
        self.put(vtable, 0x58, self.pointer(None, [P, I, I, P], self.save))
        self.put(vtable, 0x68, self.pointer(P, [P, I, I], self.construct))
        m.patch(0xaf5c50, self.cb(None, [P, I, I, I], lambda *args: None))
        m.patch(0x3c20b0, self.cb(I, [P], lambda p: len(self.pool_ptrs)))
        self.start = None
        self.saved = False

    def pointer(self, restype, argtypes, fn):
        return C.cast(self.cb(restype, argtypes, fn), P).value

    def construct(self, feature, x, z):
        self.start = self.m.function(0x754370, P, [P, I, I])(feature, x, z)
        return self.start

    def save(self, feature, x, z, start):
        assert start == self.start
        self.saved = True

    def grid(self):
        self.grid_only = True
        try:
            half = self.size // 2
            return self.capture_grid(self.seed, self.size, -half, half-1)['matches']
        finally:
            self.grid_only = False

    def village(self, x, z, detailed):
        self.start = None
        self.saved = False
        self.m.function(0x3df5b0, None, [P, P, I, I, P])(self.feature, self.world, x, z, None)
        row = dict(chunk=[x,z], eligible=bool(self.start), valid=self.saved)
        if detailed:
            row['pieces'] = []
        if self.start and detailed:
            row['seed'] = self.seed
            begin, end = self.get(self.start, 0x10), self.get(self.start, 0x18)
            for at in range(begin, end, 8):
                p = self.get(at)
                element, data = self.ptr_elements[self.get(p, 0x30)]
                row['pieces'].append(dict(element=element, template=data.get('template',''),
                    position=self.unpack(self.get(p, 0x38), self.get(p, 0x40, I)),
                    rotation=self.rotation(self.get(p, 0x48)), box=list((I*6).from_address(self.get(p,8)))))
            row['after'] = C.c_int64(self.m.function(0x5970e0,U,[P])(self.feature+0x10)).value
        return row
