"""Isolated PS4 1.95 friendly-spawner recovery; explicit synthetic services, no game startup."""
import sys,ctypes as C,struct,json
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent))
from native_module import Module
m=Module(sys.argv[1]);keep=[]
def alloc(n):
 b=C.create_string_buffer(max(n,1));keep.append(b);return C.addressof(b)
cb=C.CFUNCTYPE(C.c_void_p,C.c_uint64)(alloc);m.patch(0xe6cfd0,cb);keep.append(cb)
m.w(0x14195b0,'Q',alloc(19*8));m.w(0x14195b8,'Q',19)
m.function(0x47c8b0,None,[])();rows=[]
for i in range(19):
 p=C.c_void_p.from_address(m.read(0x14195b0,'Q')+i*8).value
 rows.append(dict(index=i,chunk_cap=C.c_int.from_address(p).value,caps=list(struct.unpack('<3i',C.string_at(p+4,12))),friendly=C.c_ubyte.from_address(p+24).value,animal=C.c_ubyte.from_address(p+25).value,single=C.c_ubyte.from_address(p+26).value,mask=hex(C.c_uint64.from_address(p+32).value)))
Path(sys.argv[2]).write_text(json.dumps(rows,indent=2)+'\n');print('Captured',len(rows),'category records')
