"""Capture PS4 creative destination search and tooltip overrides, without game startup.

The original 0xa36890 search and 0xa36bb0 override execute unchanged. Synthetic
slots supply item identity/count/limit callbacks; no platform or world code runs.
"""
import ctypes as C,hashlib,json,mmap,platform,struct
from pathlib import Path

def capture(executable):
    assert platform.machine().lower() in ('x86_64','amd64')
    raw=Path(executable).read_bytes();digest=hashlib.sha256(raw).hexdigest()
    assert digest=='1bc106605c15cd23a02bc28c03c36060bf5e4f6a185e709e28c7e5ba45eb3cdb'
    h=struct.unpack_from('<16sHHIQQQIHHHHHH',raw)
    seg=[struct.unpack_from('<IIQQQQQQ',raw,h[5]+i*h[9]) for i in range(h[10])]
    seg=[s for s in seg if s[0] in (1,0x61000010)]
    mem=mmap.mmap(-1,(max(s[3]+s[6] for s in seg)+4095)&~4095,prot=7)
    base=C.addressof(C.c_char.from_buffer(mem));keep=[]
    for s in seg:C.memmove(base+s[3],raw[s[2]:s[2]+s[5]],s[5])
    def alloc(n):
        obj=C.create_string_buffer(n);keep.append(obj);return C.addressof(obj)
    def write(p,fmt,n):C.memmove(p,struct.pack('<'+fmt,n),struct.calcsize('<'+fmt))
    def integer(p):return C.c_int.from_address(p).value
    def pointer(p):return C.c_uint64.from_address(p).value
    def cb(result,args,fn):
        f=C.CFUNCTYPE(result,*args)(fn);keep.append(f);return C.cast(f,C.c_void_p).value
    def patch(pc,result,args,fn):C.memmove(base+pc,b'\x48\xb8'+struct.pack('<Q',cb(result,args,fn))+b'\xff\xe0',12)
    P,I,Q,B=C.c_void_p,C.c_int,C.c_uint64,C.c_ubyte
    write(base+0x134bae8,'Q',alloc(8))
    scene,svt,menu,mvt,slotvt=alloc(128),alloc(128),alloc(128),alloc(128),alloc(128)
    write(scene,'Q',svt+24);write(scene+8,'Q',menu);write(svt,'q',0);write(menu,'Q',mvt)
    slots=[alloc(32) for _ in range(9)];items=[alloc(16) for _ in range(9)];wanted=alloc(16);shared=alloc(16)
    for slot in slots:write(slot,'Q',slotvt)
    write(shared,'Q',wanted)
    def get_item(out,slot):write(out,'Q',pointer(slot+8));write(out+8,'Q',0)
    write(mvt+0x50,'Q',cb(P,[P,I],lambda _,n:slots[n-50]))
    write(slotvt+0x38,'Q',cb(None,[P,P],get_item))
    patch(0x3560e0,I,[P],lambda p:int(not p or integer(p)==0))
    patch(0x3b9420,I,[P,P,I],lambda a,b,_:int(integer(a)==integer(pointer(b)) and integer(a+12)==integer(pointer(b)+12)))
    patch(0x3626b0,I,[P],lambda p:integer(p+4));patch(0x363470,I,[P],lambda p:integer(p+8))
    run=C.CFUNCTYPE(Q,P,P,P)(base+0xa36890);cases=[]
    def case(name,bar,taken,previous):
        for i,v in enumerate(bar):
            for k,n in enumerate(v):write(items[i]+4*k,'i',n)
            write(slots[i]+8,'Q',items[i] if v[0] else 0)
        for k,n in enumerate(taken):write(wanted+4*k,'i',n)
        out=C.c_int(previous);found=bool(run(scene,shared,C.addressof(out))&1)
        cases.append(dict(name=name,bar=bar,taken=taken,previous=previous,found=found,target=out.value))
    empty=[0,0,64,0];full=[2,64,64,0]
    for position in range(9):
        bar=[list(full) for _ in range(9)];bar[position]=list(empty)
        case('empty_'+str(position),bar,[1,1,64,0],8)
        bar=[list(full) for _ in range(9)];bar[position]=[1,63,64,0]
        case('merge_'+str(position),bar,[1,1,64,0],8)
        case('full_'+str(position),[list(full) for _ in range(9)],[1,1,64,0],position)
    bar=[list(full) for _ in range(9)];bar[0]=list(empty);bar[5]=[1,63,64,0]
    case('merge_before_earlier_empty',bar,[1,1,64,0],3)
    case('whole_stack_does_not_partially_merge',bar,[1,64,64,0],3)
    bar=[list(full) for _ in range(9)];bar[4]=[1,15,16,0]
    case('sixteen_limit',bar,[1,1,16,0],2)
    case('sixteen_full_stack',bar,[1,16,16,0],2)
    bar=[list(full) for _ in range(9)];bar[2]=[1,1,64,2]
    case('different_tag_is_not_a_merge',bar,[1,1,64,1],7)
    stackable=False
    patch(0x37b300,I,[P],lambda _:int(stackable))
    override=C.CFUNCTYPE(Q,P,I,P,B,B,B,I,P,P,P)(base+0xa36bb0);footers=[]
    for section in (-1,0x15,0x16):
        for item in (False,True):
            for stackable in (False,True):
                for carried in (False,True):
                    base_cross=11 if carried and section==-1 else 5 if carried and section==0x15 else 2 if item and section==0x15 else -1
                    a,x,y=C.c_int(base_cross),C.c_int(-1),C.c_int(-1)
                    override(scene,section,shared,carried,item,False,64,C.addressof(a),C.addressof(x),C.addressof(y))
                    footers.append(dict(section=section,item=item,stackable=stackable,carried=carried,base_cross=base_cross,cross=a.value,square=x.value,triangle=y.value))
    enum_hashes={str(i):f'{struct.unpack_from("<I",mem,0xee4b60+i*4)[0]:08x}' for i in (1,2,3,5,6,8,9,11,12,18)}
    return dict(source='Nejirus/mcps4',commit='37e258085773f11599cf0ffe29119926769554b7',elf_sha256=digest,
        routines=dict(search='0xa36890',click='0xa35ff0',tooltip='0xa36bb0',enum_table='0xee4b60'),
        sections=dict(hotbar=0x15,catalog=0x16),destinations=cases,footers=footers,enum_hashes=enum_hashes)

if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('--eboot',type=Path,required=True);p.add_argument('--english',type=Path,required=True)
    p.add_argument('--project',type=Path,required=True);a=p.parse_args();data=capture(a.eboot)
    english=json.loads(a.english.read_text());data['labels']={k:english[v] for k,v in data['enum_hashes'].items()}
    (a.project/'src/test/resources/ps4/creative114-native.json').write_text(json.dumps(data,indent=2)+'\n')
    out=a.project/'src/main/resources/assets/legacyconsole/ps4_workstations.json';d=json.loads(out.read_text())
    for k,h in data['enum_hashes'].items():d['labels'][h]=data['labels'][k]
    out.write_text(json.dumps(d,indent=2)+'\n')
