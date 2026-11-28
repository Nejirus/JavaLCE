"""Bounded mcps4 footer and message-box captures with synthetic UI callbacks.

Only 0x9ace20's normal-crafting branch and 0x8277e0's single-button layout run.
Allocation, lookup, text measurement and UI writes are stubs; native decisions,
float arithmetic and rounding are unchanged. No game/platform startup executes.
"""
import ctypes as C,hashlib,json,mmap,platform,struct
from pathlib import Path

def capture(executable):
    assert platform.machine().lower() in ('x86_64','amd64')
    raw=Path(executable).read_bytes()
    digest=hashlib.sha256(raw).hexdigest()
    assert digest=='1bc106605c15cd23a02bc28c03c36060bf5e4f6a185e709e28c7e5ba45eb3cdb'
    h=struct.unpack_from('<16sHHIQQQIHHHHHH',raw)
    seg=[struct.unpack_from('<IIQQQQQQ',raw,h[5]+i*h[9]) for i in range(h[10])]
    seg=[s for s in seg if s[0] in (1,0x61000010)]
    size=(max(s[3]+s[6] for s in seg)+4095)&~4095
    mem=mmap.mmap(-1,size,prot=7);base=C.addressof(C.c_char.from_buffer(mem));keep=[]
    for s in seg:C.memmove(base+s[3],raw[s[2]:s[2]+s[5]],s[5])
    def alloc(n):
        obj=C.create_string_buffer(n);keep.append(obj);return C.addressof(obj)
    def write(p,fmt,n):C.memmove(p,struct.pack('<'+fmt,n),struct.calcsize('<'+fmt))
    def cb(result,args,fn):
        f=C.CFUNCTYPE(result,*args)(fn);keep.append(f);return C.cast(f,C.c_void_p).value
    def patch(pc,result,args,fn):C.memmove(base+pc,b'\x48\xb8'+struct.pack('<Q',cb(result,args,fn))+b'\xff\xe0',12)
    P,I,F,Q=C.c_void_p,C.c_int,C.c_float,C.c_uint64
    write(base+0x134bae8,'Q',alloc(8))
    obj,vt,recipe=alloc(0x1400),alloc(0x100),alloc(0x100)
    write(obj,'Q',vt);write(vt+0x10,'Q',cb(I,[P],lambda *_:0))
    patch(0x5ac910,P,[Q],lambda *_:recipe)
    count=0
    patch(0x9b33e0,I,[P],lambda *_:count)
    patch(0x9b3570,I,[P,I,I],lambda *_:0)
    footer=[]
    patch(0x9a7430,None,[Q]*20,lambda *args:footer.append([f'{v&0xffffffff:08x}' for v in args[2:10]]))
    run=C.CFUNCTYPE(None,P)(base+0x9ace20);craft=[]
    for kind in (0,1,2):
        write(obj+0xbb4,'I',kind)
        for count in (0,1):
            for funded in (0,1):
                write(recipe+0x30,'B',funded)
                for show_all in (0,1):
                    write(obj+0xde0,'B',show_all);footer.clear();run(obj)
                    assert len(footer)==1
                    craft.append(dict(kind=kind,choices=count,funded=bool(funded),show_all=bool(show_all),prompts=footer[0]))
    scene=alloc(0x200);scenevt=alloc(0x100);write(scene,'Q',scenevt)
    write(scenevt+0x68,'Q',cb(None,[P],lambda *_:None));write(scene+0x6c,'I',1);write(scene+0x70,'I',37)
    objects=[alloc(128) for _ in range(7)];lookup=0;content_height=37;delta=[];half=[]
    def find(*_):
        nonlocal lookup
        v=objects[lookup];lookup+=1;return v
    patch(0x676a0,I,[P,Q,I],lambda *_:0)
    patch(0x7cff60,P,[P,P],find);patch(0x7d5f50,P,[P],lambda p:p)
    patch(0x7d0b10,F,[P],lambda _:690.)
    patch(0x7d18a0,F,[P],lambda p:content_height if p==objects[5] else 37. if p==objects[4] else 60*.9996795654296875)
    patch(0x7d0700,F,[P],lambda p:312. if p==objects[5] else 756.)
    patch(0x7d0740,None,[P,F],lambda _,v:delta.append(v))
    patch(0x7d0690,P,[P,I],lambda p,*_:p);patch(0x7cffa0,P,[P],lambda p:p)
    patch(0x7da740,None,[P],lambda *_:None);patch(0x7d1140,I,[P],lambda *_:1)
    patch(0x7d8200,None,[P,F],lambda _,v:half.append(v))
    run=C.CFUNCTYPE(None,P)(base+0x8277e0);messages=[]
    for content_height in (37.,74.,111.,222.,444.):
        lookup=0;delta.clear();half.clear();run(scene)
        assert len(delta)==len(half)==1,(delta,half)
        messages.append(dict(content_y=312.,content_height=content_height,button_y=756.,button_height=60*.9996795654296875,delta=delta[0],shift=-half[0]))
    return dict(source='Nejirus/mcps4',commit='37e258085773f11599cf0ffe29119926769554b7',elf_sha256=digest,
        routines={'crafting_footer':'0x9ace20','message_layout':'0x8277e0','round':'0x3c0ea0','trade_update':'0xad2560','trade_draw':'0xad4960'},
        crafting=craft,messages=messages,trade_opacity=[struct.unpack_from('<f',mem,0xeecad8)[0],struct.unpack_from('<f',mem,0xeecadc)[0]])

if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('--eboot',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    p.add_argument('--scene',type=Path,required=True);p.add_argument('--skin',type=Path,required=True)
    a=p.parse_args();data=capture(a.eboot)
    from read_fui import Fui
    f=Fui(a.scene)
    data['message_scene_sha256']=hashlib.sha256(f.b).hexdigest()
    data['message_controls']={n['name']:n['matrix'] for n in f.geometry if n['name']}
    g=Fui(a.skin/'skinHDGraphicsInGame.fui');d=g.defs[g.exports['FJ_TextInputInGame'][1]];frame=g.frames[d[1]]
    label=g.geometry[frame['start']];data['text_input']=dict(g.textfields[label['header'][3]],matrix=label['matrix'])
    a.output.write_text(json.dumps(data,indent=2)+'\n')
