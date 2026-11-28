"""Export original PS4 bed layers, map arrows, warning art and native draw evidence."""
import argparse
import hashlib
import json
import struct
from io import BytesIO
from pathlib import Path
from PIL import Image
from read_fui import Fui
from warning_positions import capture as warning_positions


def sha(data):
    return hashlib.sha256(data).hexdigest()


def export(resources, graphics, executable, project):
    raw = executable.read_bytes()
    assert sha(raw) == '1bc106605c15cd23a02bc28c03c36060bf5e4f6a185e709e28c7e5ba45eb3cdb'
    header = struct.unpack_from('<16sHHIQQQIHHHHHH', raw)
    segments = [struct.unpack_from('<IIQQQQQQ',raw,header[5]+i*header[9]) for i in range(header[10])]
    def read(address,size):
        s=next(s for s in segments if s[0] in (1,0x61000010) and s[3]<=address and address+size<=s[3]+s[5])
        return raw[s[2]+address-s[3]:s[2]+address-s[3]+size]
    def pointer(address):
        return struct.unpack('<Q',read(address,8))[0]

    # BedItem's native item render kind is one (flat); it has two icon passes.
    assert pointer(0x1211748+0x170)==0x3af440 and read(0x3af440,6)==bytes.fromhex('b801000000c3')
    assert pointer(0x1211748+0x160)==0x63dc0 and read(0x63dc0,3)==bytes.fromhex('b001c3')
    assert pointer(0x1337998)==0xc2d230
    target=project/'src/main/resources/assets/legacyconsole'
    atlas=Image.open(resources/'items.png').convert('RGBA')
    manifest=json.loads((target/'ps4_default_textures.json').read_text())
    registrations={r['name']:r for r in manifest['registrations']}
    layers=[]
    for name,xy in [('bed_overlay',(10,10)),('bed',(13,2))]:
        source=registrations[name]
        assert (source['column'],source['row'])==xy
        image=atlas.crop((xy[0]*16,xy[1]*16,xy[0]*16+16,xy[1]*16+16))
        file=target/f'textures/item/ps4_{name}.png';file.parent.mkdir(parents=True,exist_ok=True);image.save(file)
        layers.append(dict(name=name,rectangle=[xy[0]*16,xy[1]*16,16,16],sha256=sha(file.read_bytes())))

    colours=(resources/'colours.col').read_bytes()
    version,count=struct.unpack_from('>II',colours);assert version==1
    offset=8;palette={}
    for index in range(count):
        length=struct.unpack_from('>H',colours,offset)[0];offset+=2
        name=colours[offset:offset+length].decode();offset+=length
        rgb=struct.unpack_from('>I',colours,offset)[0];offset+=4
        palette[name]=(index,rgb)
    names=['white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black']
    aliases={'gray':'Grey','light_gray':'Silver'}
    factory=read(0x21e8a0,0x21f980-0x21e8a0)
    ids=[];pos=0
    while True:
        pos=factory.find(bytes.fromhex('c7442408'),pos)
        if pos<0:break
        ids.append(struct.unpack_from('<I',factory,pos+4)[0]);pos+=8
    assert len(ids)==16
    colors=[]
    for i,name in enumerate(names):
        key='Bed_'+aliases.get(name,name.title())
        index,rgb=palette[key]
        assert ids[i]==499+i  # Native enum order; the named file entries use a different order.
        colors.append(dict(id=i,name=name,source_name=key,palette_id=ids[i],rgb=rgb))
        model=dict(parent='minecraft:item/generated',textures=dict(layer0='legacyconsole:item/ps4_bed_overlay',layer1='legacyconsole:item/ps4_bed'))
        file=project/f'src/main/resources/assets/minecraft/models/item/{name}_bed.json';file.parent.mkdir(parents=True,exist_ok=True)
        file.write_text(json.dumps(model,indent=2)+'\n')

    # Add only the missing native sprite to the existing, corrected scene manifest.
    crafting=target/'ps4_crafting.json';data=json.loads(crafting.read_text());fui=Fui(graphics)
    assert sha(fui.b)==data['graphics_sha256']
    typ,index=fui.exports['Warning'];assert typ==3
    warning=fui.images[index];image=Image.open(BytesIO(warning['bytes'])).convert('RGBA')
    r,g,b,a=image.split();image=Image.merge('RGBA',(b,g,r,a))
    file=target/'textures/lce/ps4/crafting/warning.png';image.save(file)
    data['sprites']['Warning']=dict(texture='warning',size=warning['size'],source_sha256=sha(warning['bytes']),sha256=sha(file.read_bytes()))
    crafting.write_text(json.dumps(data,indent=2)+'\n')
    maps=target/'textures/ps4/maps/mapicons.png';maps.parent.mkdir(parents=True,exist_ok=True);maps.write_bytes((resources/'misc/mapicons.png').read_bytes())
    assert struct.unpack('<f',read(0xee6648,4))[0]==31
    fixture=dict(repository=manifest['repository'],revision=manifest['revision'],
        inputs={str(p.name):sha(p.read_bytes()) for p in [resources/'items.png',resources/'colours.col',resources/'misc/mapicons.png',graphics,executable]},
        bed=dict(vtable='0x1211748',render_kind='0x3af440',layer_count='0x63dc0',layer_icon='0x63ce0',
                 color_provider='0xc2d230',dye_constructor='0x21fbe0',layers=layers,colors=colors),
        crafting=dict(update='0x9b6890',draw='0xa21bd0',available=31,unavailable=16,divisor=31,warning=data['sprites']['Warning'],warning_positions=warning_positions(executable)),
        map=dict(draw='0xc6fba0',atlas_columns=4,player_images=[0,1,2,3,8,9,10,11]))
    (target/'ps4_bed_items.json').write_text(json.dumps(fixture['bed'],indent=2)+'\n')
    (project/'src/test/resources/ps4/menu-player-native.json').write_text(json.dumps(fixture,indent=2)+'\n')


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for name in ['resources','graphics','executable','project']:
        p.add_argument('--'+name,type=Path,required=True)
    args=p.parse_args();export(args.resources,args.graphics,args.executable,args.project)
