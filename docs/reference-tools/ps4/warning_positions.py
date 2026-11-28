"""Execute only PS4's isolated red-slot UI routine with synthetic scene callbacks.

No entrypoint, module startup, platform services or game-world routines run.
The original x/y arithmetic and rounding instructions are left intact.
"""
import ctypes as C
import hashlib
import mmap
import platform
import struct
from pathlib import Path


def capture(executable):
    assert platform.machine().lower() in ('x86_64','amd64'), 'Native reference capture requires an x86-64 host'
    raw = Path(executable).read_bytes()
    assert hashlib.sha256(raw).hexdigest() == '1bc106605c15cd23a02bc28c03c36060bf5e4f6a185e709e28c7e5ba45eb3cdb'
    h = struct.unpack_from('<16sHHIQQQIHHHHHH', raw)
    segments = [struct.unpack_from('<IIQQQQQQ', raw, h[5]+i*h[9]) for i in range(h[10])]
    segments = [s for s in segments if s[0] in (1, 0x61000010)]
    length = (max(s[3]+s[6] for s in segments)+4095) & ~4095
    memory = mmap.mmap(-1, length, prot=mmap.PROT_READ | mmap.PROT_WRITE | mmap.PROT_EXEC)
    base = C.addressof(C.c_char.from_buffer(memory))
    for s in segments:
        C.memmove(base+s[3], raw[s[2]:s[2]+s[5]], s[5])
    keep = []
    def alloc(size):
        b = C.create_string_buffer(size); keep.append(b)
        return C.addressof(b)
    def write(address, fmt, value):
        C.memmove(address, struct.pack('<'+fmt, value), struct.calcsize('<'+fmt))
    def callback(result, args, fn):
        cb = C.CFUNCTYPE(result, *args)(fn); keep.append(cb)
        return C.cast(cb, C.c_void_p).value
    def patch(pc, result, args, fn):
        target = callback(result, args, fn)
        C.memmove(base+pc, b'\x48\xb8'+struct.pack('<Q',target)+b'\xff\xe0', 12)
    P, I, F = C.c_void_p, C.c_int, C.c_float
    guard, slot, warning, cross, vtable = (alloc(n) for n in (8, 128, 128, 128, 128))
    write(base+0x134bae8, 'Q', guard)
    write(slot+0x48, 'Q', warning); write(slot+0x50, 'Q', cross)
    write(slot, 'Q', vtable); write(warning, 'Q', vtable); write(cross, 'Q', vtable)
    observed = {}
    write(vtable+0x18, 'Q', callback(None, [P,F], lambda _,v: observed.update(x=v)))
    write(vtable+0x20, 'Q', callback(None, [P,F], lambda _,v: observed.update(y=v)))
    write(vtable+0x30, 'Q', callback(None, [P,I], lambda *_: None))
    patch(0x83bdc0, None, [P,I], lambda *_: None)  # Unrelated dark-state clearing.
    patch(0x7d5b20, P, [P], lambda _: None)       # Scene parent lookup.
    patch(0x7d0710, None, [P,P,I], lambda *_: None)
    patch(0x7d99d0, None, [P,P], lambda *_: None)
    patch(0x676a0, I, [P,P,P], lambda *_: 0)    # No string allocation.
    patch(0x7d4210, None, [P,P], lambda *_: None)
    x, y, sx, sy = 0., 0., 1., 1.
    patch(0x7cffe0, F, [P], lambda _: x)
    patch(0x7d0700, F, [P], lambda _: y)
    patch(0x7d18d0, F, [P], lambda _: sx)
    patch(0x7d18e0, F, [P], lambda _: sy)
    routine = C.CFUNCTYPE(None,P,I)(base+0x83bb90)
    cases = []
    for width,height in [(20.,20.),(31.5,31.5),(42.,42.),(63.,62.98),(70.,70.),(82.,82.),(88.,88.),(108.,108.)]:
        x,y,sx,sy = 10.25,20.75,width/20,height/20
        observed.clear(); routine(slot,1)
        cases.append(dict(x=x,y=y,width=width,height=height,warning_x=observed['x'],warning_y=observed['y']))
    return dict(routine='0x83bb90',rounding='0x3c0ea0',size=[24,24],cases=cases)
