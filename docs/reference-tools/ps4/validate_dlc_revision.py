"""Validate native DLC UI corrections and music against unpacked mcps4155 input."""
from pathlib import Path
from io import BytesIO
import argparse,hashlib,json,subprocess,zipfile
from PIL import Image
from read_fui import Fui
from plastic.export_plastic import pck,pieces,rgba,pixels
from dlc_audio import music

def validate(project,source):
 root=project/'src/main/resources/assets/legacyconsole'
 record=json.loads((project/'PS4-155-PACK-AUDIO.json').read_text())
 sounds=json.loads((root/'sounds.json').read_text());events=set();native_tabs=0;panels=0;inherited_tabs=0
 bundles={p['slug']:p['bundled_resource'] for p in json.loads((project/'PS4-155-TEXTURE-PACKS.json').read_text())['packs']}
 for slug in ['littlebigplanet','festive','candy','halloween2015']:
  folder=source/slug
  with zipfile.ZipFile(root/bundles[slug])as z:
   info=json.loads(z.read('assets/legacyconsole/pack_information.json'))
   assert info['music']==music(slug,pck((folder/'TexturePack.pck').read_bytes()))
   for pool,tracks in info['music']['pools'].items():
    assert pool!='5';events.update(tracks)
   # Every player-preview recess tile, including edges/center, must be themed.
   graphics=Fui(folder/'fui/skinHDGraphicsInGame.fui')
   for i,(data,rect)in enumerate(pieces(graphics,'FJ_PanelRecess')):
    actual=Image.open(BytesIO(z.read(f'assets/legacyconsole/textures/ps4/workstations/fj_panelrecess_{i}.png')))
    assert pixels(actual)==pixels(rgba(data)),(slug,i);panels+=1
   if slug=='festive':
    graphics=Fui(folder/'fui/skinHDGraphics.fui')
    for symbol in ['MoreOptionsTabWorld','MoreOptionsTabGame','MoreOptionsTabOff']:
     kind,index=graphics.exports[symbol];assert kind==3
     actual=Image.open(BytesIO(z.read('assets/legacyconsole/textures/ps4/menus/skinhdgraphics/'+symbol.lower()+'.png')))
     assert pixels(actual)==pixels(rgba(graphics.images[index]['bytes']));native_tabs+=1
   if slug=='littlebigplanet':
    original=Fui(source/'fui/skinHDGraphics.fui')
    native=Fui(folder/'fui/skinHDGraphics.fui')
    audit=json.loads((root/(slug+'_pack.json')).read_text())['textures']
    for symbol in ['MoreOptionsTabWorld','MoreOptionsTabGame','MoreOptionsTabOff']:
     _,old=original.exports[symbol];_,current=native.exports[symbol]
     assert original.images[old]['bytes']==native.images[current]['bytes']
     path='assets/legacyconsole/textures/ps4/menus/skinhdgraphics/'+symbol.lower()+'.png'
     before=rgba(original.images[old]['bytes']);after=Image.open(BytesIO(z.read(path))).convert('RGBA')
     assert before.size==after.size and before.getchannel('A').tobytes()==after.getchannel('A').tobytes()
     assert pixels(before)!=pixels(after),symbol
     assert audit[path]['adapter']['state']==('off' if symbol.endswith('Off') else 'on')
     inherited_tabs+=1
 tracks=[]
 for track in record['tracks']:
  name='packmusic.'+track['pack']+'.'+str(track['pool'])+'_'+str(track['index'])
  assert name in events;events.remove(name)
  event=sounds[name];assert len(event['sounds'])==1 and event['sounds'][0]['stream']
  audio=project/'src/main/resources'/track['resource'];assert event['sounds'][0]['name']==track['resource'].replace('assets/legacyconsole/sounds/','legacyconsole:')[:-4]
  assert hashlib.sha256(audio.read_bytes()).hexdigest()==track['sha256']
  probe=json.loads(subprocess.check_output(['ffprobe','-v','error','-select_streams','a:0','-show_entries','stream=codec_name,channels,sample_rate,duration_ts','-of','json',str(audio)]))['streams'][0]
  assert probe['codec_name']=='vorbis' and probe['channels']==track['playback_channels']<=2
  assert int(probe['sample_rate'])==track['sample_rate'] and int(probe['duration_ts'])==track['frames']
  tracks.append(dict(event=name,channels=probe['channels'],frames=track['frames'],sha256=track['sha256']))
 assert not events,events
 return dict(status='passed',native_recess_tiles=panels,native_festive_tab_images=native_tabs,inherited_littlebigplanet_tabs=inherited_tabs,decoded_music_files=tracks)

if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--project',type=Path,required=True);p.add_argument('--source',type=Path,required=True);p.add_argument('--report',type=Path,required=True);a=p.parse_args();r=validate(a.project,a.source);a.report.parent.mkdir(parents=True,exist_ok=True);a.report.write_text(json.dumps(r,indent=2)+'\n');print('PASS: native panel tiles, native Festive tabs and',len(r['decoded_music_files']),'Vorbis streams')
