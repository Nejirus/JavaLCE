"""PS4 DLCAudioFile v1 catalog: preserve repeated CUENAME entries and pool IDs."""
import struct

def catalog(data):
    position=0
    def uint():
        nonlocal position
        value=struct.unpack_from('<I',data,position)[0];position+=4;return value
    def text():
        nonlocal position
        count=uint();value=data[position:position+count*2].decode('utf-16le');position+=count*2;return value
    assert uint()==1
    keys={}
    for _ in range(uint()):
        index=uint();keys[index]=text();assert uint()==0
    headers=[]
    for _ in range(uint()):
        size,kind=uint(),uint();name=text();assert uint()==0;headers.append((kind,size,name))
    pools=[]
    for kind,size,name in headers:
        parameters={}
        for _ in range(uint()):
            key=uint();value=text();assert uint()==0;parameters.setdefault(keys[key],[]).append(value)
        position+=size
        pools.append(dict(pool=kind,parameters=parameters))
    assert position==len(data)
    return pools

def music(slug,metadata):
    groups=catalog(metadata['audio.pck'][0])if 'audio.pck'in metadata else []
    return dict(id=slug,pools={str(g['pool']):['packmusic.'+slug+'.'+str(g['pool'])+'_'+str(i)
        for i,cue in enumerate(g['parameters'].get('CUENAME',[]))]for g in groups if g['pool'] in (0,1,2,4)},
        source='TexturePack.pck:audio.pck'if groups else None)
