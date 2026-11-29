"""Extract mcps4155's original JPEGs and display-list timelines without resampling.

python3 export_panorama155.py /path/to/extracted/fui /path/to/assets/legacyconsole
Requires the adjacent read_fui.py parser and Pillow.
"""
import hashlib
import json
from pathlib import Path
import sys
from read_fui import Fui


def export(source, target):
    timeline = Fui(source / 'skinHD.fui')
    graphics = Fui(source / 'skinHDOrbis.fui')
    result = {'source': 'Nejirus/mcps4155@95264b474a87a9eff55b2e0674a07c307a95f4d2',
              'images': {}, 'frames': {}}
    directory = target / 'textures/ps4/panorama'
    directory.mkdir(parents=True, exist_ok=True)
    for name, symbol, background in [('day', 'Panorama', 'Panorama_Background_S'),
                                     ('night', 'Panorama_Night', 'Panorama_Background_N')]:
        kind, index = graphics.exports[background]
        assert kind == 3
        image = graphics.images[index]
        assert image['size'] == (1230, 216) and image['bytes'].startswith(b'\xff\xd8')
        filename = name + '.jpg'
        (directory / filename).write_bytes(image['bytes'])
        result['images'][name] = {'texture': filename, 'size': image['size'],
                                  'sha256': hashlib.sha256(image['bytes']).hexdigest()}
        kind, index = timeline.exports[symbol]
        assert kind == 2
        definition = timeline.defs[index]
        result['frames'][name] = [timeline.geometry[timeline.frames[i]['start']]['matrix'][4]
                                  for i in range(definition[1], definition[1] + definition[2])]
        assert len(result['frames'][name]) == 4100
        assert result['frames'][name][0] == 0 and result['frames'][name][-1] == -6150
    (target / 'ps4_panorama.json').write_text(json.dumps(result, separators=(',', ':')) + '\n')


if __name__ == '__main__':
    export(Path(sys.argv[1]), Path(sys.argv[2]))
