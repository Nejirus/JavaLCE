"""Execute the original NetherDimension size getter; never starts the PS4 game."""
import ctypes as C,struct,json,sys
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[2]/'reference-tools/ps4'))
from native_module import Module
import hashlib
source=Path(sys.argv[1]);assert hashlib.sha256(source.read_bytes()).hexdigest()=='4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224'
m=Module(source);P=C.c_void_p;I=C.c_int
info=C.create_string_buffer(0x180);dim=C.create_string_buffer(0x90);vt=(P*82)();vt[0x260//8]=m.base+0x3639b0;vt[0x280//8]=m.base+0x363cb0
C.c_void_p.from_address(C.addressof(info)).value=C.addressof(vt)
m.patch(0x33e950,C.CFUNCTYPE(P,P)(lambda _:C.addressof(info)))
chunks=[m.read(0xe9ee04+i*4,'i')for i in range(4)];scales=[m.read(0xe9ede4+i*4,'i')for i in range(4)];cases=[]
for label,n,scale,expected in zip(['Classic','Small','Medium','Large'],chunks,scales,[288,352,512,640]):
 C.c_int.from_address(C.addressof(info)+0x110).value=n;C.c_int.from_address(C.addressof(info)+0x120).value=scale
 actual=m.function(0x2d4370,I,[P])(C.addressof(dim));assert actual*16==expected
 cases.append(dict(size=label,overworld_chunks=n,portal_scale=scale,nether_chunks=actual,nether_blocks=actual*16,min_block=-actual*8,max_block=actual*8-1))
report=dict(status='passed',repository='Nejirus/mcps4155',revision='95264b474a87a9eff55b2e0674a07c307a95f4d2',size_table='0xe9ee00 (indexed 1–4)',scale_table='0xe9ede0 (indexed 1–4)',ui_routine='0x88ecc0',size_getter='0x2d4370',method='Original machine code; synthetic LevelData getters; no game startup',cases=cases)
print(json.dumps(report,indent=2))
