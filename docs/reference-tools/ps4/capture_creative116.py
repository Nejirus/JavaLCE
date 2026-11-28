"""Capture authored PS4 creative cells and execute their original slot geometry.

The PS4 slot arithmetic and rounding run unchanged. UI registration, allocation,
strings and scene getters are bounded callbacks; the game is not started.
"""
import argparse,ctypes as C,hashlib,json,struct
from pathlib import Path
from native_module import Module,P,I,F
from read_fui import Fui

def capture(eboot,creative,widgets):
    digest=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
    assert digest(eboot)=='c6089834fe1372854eed8f9acf2cb307f7009aaeb32ee303ce5bf6a1160786c8'
    assert digest(creative)=='ab9e7f72d8a7bcf70e78e48107b6bb3aaf925b83bcf201da7f05c4309c6a8234'
    m=Module(eboot);buffers=[];observed=[]
    def alloc(size):
        b=C.create_string_buffer(size);buffers.append(b);return C.addressof(b)
    def patch(pc,result,args,fn):m.patch(pc,C.CFUNCTYPE(result,*args)(fn))
    guard,scene,dummy=alloc(8),alloc(0x80),alloc(0x100)
    m.w(0x134bae8,'Q',guard);C.memmove(scene+0x60,struct.pack('<Q',dummy),8)
    width=height=scale=0.
    patch(0x7d18d0,F,[P],lambda _:scale)
    patch(0x7d0b10,F,[P],lambda _:width)
    patch(0x7d18a0,F,[P],lambda _:height)
    patch(0x676a0,I,[P,P,P],lambda *_:0)
    patch(0x7cff60,P,[P,P],lambda *_:dummy)
    patch(0x7cffa0,P,[P],lambda _:dummy)
    patch(0xe6d210,I,[P,P,I],lambda *_:0)
    patch(0xe6cfd0,P,[P],alloc)
    patch(0x7cfdc0,P,[P],lambda _:dummy)
    patch(0x86d3f0,None,[P,P,P,P],lambda _a,_b,rect,_c:observed.append(list(struct.unpack('<4f',C.string_at(rect,16)))))
    patch(0x7d0710,None,[P,P,I],lambda *_:None)
    patch(0x7d0cc0,None,[P,P],lambda *_:None)
    patch(0x7d5b20,P,[P],lambda _:dummy)
    patch(0x7d1140,I,[P],lambda _:0)
    patch(0x7d9c70,None,[P,P,I],lambda *_:None)
    routine=m.function(0x83b9b0,None,[P,I]);f=Fui(creative)
    nodes={n['name']:n for n in f.geometry if n['name']};cases=[]
    for name,columns,rows in [('containerList',10,5),('hotbarList',9,1)]:
        transform=nodes[name]['matrix'];width=50*transform[0]/columns;height=50*transform[3]/rows
        scale=width/20;routine(scene,0)
        cases.append(dict(control=name,columns=columns,rows=rows,matrix=transform,width=width,height=height,rectangle=observed[-1]))
    skin=Fui(widgets);symbol=f.imports[nodes['cursor']['header'][3]]
    d=skin.defs[skin.exports[symbol][1]];frame=skin.frames[d[1]]
    pointer=next(n for n in skin.geometry[frame['start']:frame['start']+frame['count']] if n['name']=='iggy_pointerIcon')
    d=skin.defs[pointer['header'][3]];leaf=skin.geometry[skin.frames[d[1]]['start']]
    nd,_,np,*_=skin.counts;bounds=struct.unpack_from('<4f',skin.b,0x98+nd*28+np*132+leaf['header'][3]*28+12)
    return dict(repository='Nejirus/mcps4',commit='37e258085773f11599cf0ffe29119926769554b7',
        inputs={p.name:digest(p) for p in [eboot,creative,widgets]},reference=[1920,1080],
        slot_routine='0x83b9b0',rounding_routine='0x3c0ea0',slot_cases=cases,
        cursor=dict(symbol=symbol,matrix=pointer['matrix'],bounds=bounds))

if __name__=='__main__':
    p=argparse.ArgumentParser()
    for key in ['eboot','creative','widgets','output']:p.add_argument('--'+key,type=Path,required=True)
    a=p.parse_args();data=capture(a.eboot,a.creative,a.widgets)
    a.output.write_text(json.dumps(data,indent=2)+'\n')
    print('Captured original creative catalogue/hotbar slot rectangles and cursor geometry.')
