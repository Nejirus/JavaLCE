"""Execute mcps4155's tip layout block with synthetic text/widget accessors."""
import ctypes as C,json,mmap,struct,sys
from pathlib import Path
sys.path.insert(0,'/workspace/JavaLCE/docs/reference-tools/ps4')
from native_module import Module
m=Module('/workspace/scratch/structures155/eboot.bin');P=C.c_void_p;F=C.c_float
callbacks=[]
def keep(cb):callbacks.append(cb);return C.cast(cb,P).value
for address,offset in [(0x6199c0,0),(0x6199d0,4),(0x6199e0,8),(0x6199f0,12)]:
 m.patch(address,C.CFUNCTYPE(F,P)(lambda ptr,off=offset:C.c_float.from_address(ptr+0x40+off).value))
m.patch(0x6d44d0,C.CFUNCTYPE(None,P,C.c_int)(lambda *args:None))
# Stop before the text assignment, after the original layout calculations.
m.patch(0x6b6140,C.CFUNCTYPE(None)(lambda:None))
C.memmove(m.base+0x6b6140,b'\x48\xb8'+struct.pack('<Q',m.base+0x6b6163)+b'\xff\xe0',12)
vt=(P*16)()
for slot,offset in [(9,0),(10,4),(11,8),(12,12)]:
 vt[slot]=keep(C.CFUNCTYPE(None,P,F)(lambda ptr,value,off=offset:setattr(C.c_float.from_address(ptr+0x40+off),'value',value)))
def widget(x,y,w,h):
 obj=C.create_string_buffer(0x300);p=C.addressof(obj);C.c_void_p.from_address(p).value=C.addressof(vt)
 for off,value in [(0,x),(4,y),(8,w),(12,h)]:C.c_float.from_address(p+0x40+off).value=value
 return obj
# Same register/stack frame as the native function; enter its isolated layout block.
code=bytes.fromhex('55 48 89 e5 41 57 41 56 41 55 41 54 53 48 83 ec 48 48 89 fb c5 fa 11 45 a0 c5 fa 11 4d a4 48 b8')+struct.pack('<Q',m.base+0x6b5f79)+bytes.fromhex('ff e0')
trampoline=mmap.mmap(-1,4096,prot=7);trampoline.write(code);fn=C.CFUNCTYPE(None,P,F,F)(C.addressof(C.c_char.from_buffer(trampoline)))
obj=widget(360,765,1200,165);text=widget(0,0,0,0);arrow=widget(0,0,48,33);p=C.addressof(obj)
C.c_void_p.from_address(p+0x1a8).value=C.addressof(text);C.c_void_p.from_address(p+0x1c0).value=C.addressof(arrow)
# Native FJ_HtmlText_WithPanel default/reset stores 0x14 at +0x20c.
C.c_int.from_address(p+0x20c).value=20
fn(p,1200,165)
r=[C.c_float.from_address(C.addressof(text)+0x40+i*4).value for i in range(4)]
for a,b in zip(r,[380,785,1160,98.8]):assert abs(a-b)<.0001,(r,a,b)
result={'status':'passed','source':'Nejirus/mcps4155@95264b474a87a9eff55b2e0674a07c307a95f4d2','routine':'FJ_HtmlText_WithPanel::Init 0x6b5dc0; original layout block 0x6b5f79–0x6b6140','method':'Original machine code with synthetic GUI getters/setters; no game startup','panel':[360,765,1200,165],'margin':20,'reserved_arrow_height':33,'bottom_arrow_factor':1.4,'text_rect':r}
Path('/workspace/scratch/menus144/native-tip-vector.json').write_text(json.dumps(result,indent=2)+'\n');print(result)
