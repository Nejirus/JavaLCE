"""Capture the original PS4 creative cursor placement and colored map types.

Map projection executes unchanged at 0x44a610; dictionary/profiler operations
are host callbacks. The PS4 game and renderer are not started.
"""
import argparse,ctypes as C,hashlib,json
from pathlib import Path
from native_module import Module
from read_fui import Fui

def capture(eboot,creative,skin,additional):
    assert hashlib.sha256(eboot.read_bytes()).hexdigest()=='c6089834fe1372854eed8f9acf2cb307f7009aaeb32ee303ce5bf6a1160786c8'
    m=Module(eboot);keep=[]
    def alloc(n):
        b=C.create_string_buffer(n);keep.append(b);return C.addressof(b)
    def put(p,fmt,*v):
        import struct
        C.memmove(p,struct.pack('<'+fmt,*v),struct.calcsize('<'+fmt))
    guard=alloc(8);m.w(0x134bae8,'Q',guard);record=alloc(32);removed=False
    @C.CFUNCTYPE(None,C.c_int)
    def profiler(_):pass
    @C.CFUNCTYPE(C.c_void_p,C.c_void_p,C.c_void_p)
    def lookup(_a,_b):return record
    @C.CFUNCTYPE(None,C.c_void_p,C.c_void_p)
    def remove(_a,_b):
        nonlocal removed
        removed=True
    m.patch(0xaff530,profiler);m.patch(0x44b230,lookup);m.patch(0x44b090,remove)
    project=m.function(0x44a610,None,[C.c_void_p,C.c_void_p,C.c_void_p,C.c_int,C.c_double,C.c_double,C.c_double,C.c_double,C.c_int])
    table=m.base+0x1418ed0;rows=[]
    for image in [0,1,2,3,8,9,10,11]:
        kind=table+image*8;put(kind,'BBB',image,0,1)
        for distance in [0,63,64,65,319,320,321,10000]:
            for unlimited in [False,True]:
                data=alloc(0x200);put(data+0x44,'ii',0,0);put(data+0x4e,'BB',unlimited,0)
                C.memset(record,0,32);removed=False;project(data,kind,None,1,distance,64,0,0,1)
                selected=C.c_uint64.from_address(record).value
                native_image=-1 if removed else (selected-table)//8
                java_type='REMOVED' if removed else 'PLAYER_OFF_MAP' if native_image>=16 else 'PLAYER_OFF_LIMITS' if distance>63 else 'PLAYER'
                rows.append(dict(player_image=image,distance=distance,unlimited=unlimited,java_type=java_type,native_image=native_image))
    f=Fui(creative);nodes={n['name']:n for n in f.geometry if n['name']}
    assert f.imports[nodes['cursor']['header'][3]]=='fourj.Cursor.FJ_Cursor_Normal'
    s=Fui(skin);definition=s.defs[s.exports['fourj.Cursor.FJ_Cursor_Normal'][1]];frame=s.frames[definition[1]]
    pointer=next(n for n in s.geometry[frame['start']:frame['start']+frame['count']] if n['name']=='iggy_pointerIcon')
    import struct
    d=s.defs[pointer['header'][3]];shape=s.geometry[s.frames[d[1]]['start']]
    nd,_,np,*_=s.counts;bounds=struct.unpack_from('<4f',s.b,0x98+nd*28+np*132+shape['header'][3]*28+12)
    return dict(repository='Nejirus/mcps4',revision='37e258085773f11599cf0ffe29119926769554b7',
        inputs={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in [eboot,creative,skin,additional]},
        map_projection='0x44a610',map_type_table='0x1418ed0',map_draw='0xc6fba0',map_cases=rows,
        creative=dict(columns=10,rows=5,container_matrix=nodes['containerList']['matrix'],cursor_import='fourj.Cursor.FJ_Cursor_Normal',pointer_matrix=pointer['matrix'],pointer_bounds=bounds))

if __name__=='__main__':
    p=argparse.ArgumentParser()
    for name in ['eboot','creative','skin','additional','output']:p.add_argument('--'+name,type=Path,required=True)
    a=p.parse_args();d=capture(a.eboot,a.creative,a.skin,a.additional);a.output.write_text(json.dumps(d,indent=2)+'\n')
    print('Captured',len(d['map_cases']),'original map decisions and the creative cursor display list.')
