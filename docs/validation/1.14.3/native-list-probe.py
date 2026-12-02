"""Execute only mcps4155 FJ_List layout/visibility with synthetic UI getters/setters."""
import ctypes as C,json,math,sys
from pathlib import Path
sys.path.insert(0,'/workspace/JavaLCE/docs/reference-tools/ps4')
from native_module import Module
m=Module('/workspace/scratch/structures155/eboot.bin');P=C.c_void_p;F=C.c_float;I=C.c_int
callbacks=[]
def keep(fn):callbacks.append(fn);return C.cast(fn,P).value
for address,offset in [(0x6199c0,0),(0x6199d0,4),(0x6199e0,8),(0x6199f0,12)]:
 m.patch(address,C.CFUNCTYPE(F,P)(lambda ptr,off=offset:C.c_float.from_address(ptr+0x40+off).value))
# The native helper rounds GUI positions to integral source coordinates.
m.patch(0x32a2e0,C.CFUNCTYPE(I,F)(lambda value:math.floor(value+.5)))
vtable=(P*7)();vtable[3]=keep(C.CFUNCTYPE(None,P,F)(lambda ptr,value:setattr(C.c_float.from_address(ptr+0x40),'value',value)))
vtable[4]=keep(C.CFUNCTYPE(None,P,F)(lambda ptr,value:setattr(C.c_float.from_address(ptr+0x44),'value',value)))
vtable[6]=keep(C.CFUNCTYPE(None,P,I)(lambda ptr,value:setattr(C.c_int.from_address(ptr+0x50),'value',value)))
def widget(x,y,w,h):
 obj=C.create_string_buffer(0x80);addr=C.addressof(obj);C.c_void_p.from_address(addr).value=C.addressof(vtable)
 for off,val in [(0,x),(4,y),(8,w),(12,h)]:C.c_float.from_address(addr+0x40+off).value=val
 return obj
report=[]
for count in [0,1,6,7,15]:
 for first in sorted({0,max(0,(count-6)//2),max(0,count-6)}):
  obj=C.create_string_buffer(0x300);addr=C.addressof(obj)
  for off,val in [(0,555),(4,247),(8,812),(12,620)]:C.c_float.from_address(addr+0x40+off).value=val
  up,down=widget(0,0,48,33),widget(0,0,48,33)
  C.c_void_p.from_address(addr+0x200).value=C.addressof(up);C.c_void_p.from_address(addr+0x208).value=C.addressof(down)
  C.c_void_p.from_address(addr+0x1e0).value=0x100000;C.c_void_p.from_address(addr+0x1e8).value=0x100000+count*8
  C.c_int.from_address(addr+0x218).value=6;C.c_int.from_address(addr+0x1fc).value=first
  m.function(0x61cb60,None,[P])(addr);m.function(0x61df30,None,[P,I])(addr,0)
  row={'count':count,'first':first,'rows':6}
  for name,item in [('up',up),('down',down)]:
   p=C.addressof(item);row[name]={'center':[C.c_float.from_address(p+0x40).value,C.c_float.from_address(p+0x44).value],'visible':bool(C.c_int.from_address(p+0x50).value)}
  assert row['up']['visible']==(first>0);assert row['down']['visible']==(first+6<count)
  report.append(row)
result={'source':'Nejirus/mcps4155@95264b474a87a9eff55b2e0674a07c307a95f4d2','layout_routine':'0x61cb60','visibility_routine':'0x61df30','method':'Original machine code, synthetic widget getters/setters, source-coordinate round helper; no game startup','adaptation':'Native control puts Up on the left. User explicitly requested Down on the left / Up on the right; slot order is reversed while retaining native bottom alignment and visibility tests. Java sprite bounds are kept fully inside the list.','cases':report}
Path('/workspace/scratch/menus143/native-list-vectors.json').write_text(json.dumps(result,indent=2)+'\n');print('PASS',len(report),'native list cases')
