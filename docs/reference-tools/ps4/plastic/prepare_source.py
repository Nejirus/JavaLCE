"""Download the pinned source inputs and unpack the original FUI archives. No game code runs."""
import argparse, struct, urllib.request
from pathlib import Path
from export_plastic import REV

def download(path, destination):
    if not destination.exists():
        destination.parent.mkdir(parents=True, exist_ok=True)
        with urllib.request.urlopen('https://raw.githubusercontent.com/Nejirus/mcps4155/' + REV + '/' + path.replace(' ', '%20')) as response:
            destination.write_bytes(response.read())

def arc(path, output):
    data = path.read_bytes()
    count = struct.unpack_from('>I', data)[0]
    p = 4
    output.mkdir(parents=True, exist_ok=True)
    for _ in range(count):
        n = struct.unpack_from('>H', data, p)[0]; p += 2
        name = data[p:p+n].decode(); p += n
        offset, size = struct.unpack_from('>2I', data, p); p += 8
        assert offset + size <= len(data)
        if name.endswith('.fui'):
            (output / Path(name).name).write_bytes(data[offset:offset+size])

if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--output', type=Path, required=True, help='A new working directory for Plastic inputs')
    parser.add_argument('--pack', choices=['Plastic Texture Pack','LittleBigPlanet','Festive','Candy Texture Pack','Halloween 2015'],default='Plastic Texture Pack')
    parser.add_argument('--base-media', type=Path, help='Optional existing pinned Common/Media/MediaOrbis.arc')
    args = parser.parse_args(); out = args.output
    resolution='x32' if args.pack=='LittleBigPlanet' else 'x16'
    for name in ['Data/'+resolution+'Data.pck', 'Data/media.arc', 'TexturePack.pck']:
        download('Orbis/DLC/'+args.pack+'/' + name, out / name)
    for name in ['items.png', 'terrain.png']:
        download('Common/res/TitleUpdate/res/' + name, out / 'default' / name)
    base = args.base_media or out.parent / 'MediaOrbis.arc'
    if not args.base_media: download('Common/Media/MediaOrbis.arc', base)
    arc(base, out.parent / 'fui')
    arc(out / 'Data/media.arc', out / 'fui')
    print('Prepared original pack inputs at', out)
