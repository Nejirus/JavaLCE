"""Reuse lossless-source-verified native DLC Vorbis conversions; do not transcode twice."""
import sys,json,zipfile,hashlib
from pathlib import Path
import argparse
parser=argparse.ArgumentParser();parser.add_argument('--project',type=Path,required=True);parser.add_argument('--decoded-resources',type=Path,required=True);parser.add_argument('--conversion-audit',type=Path,required=True);parser.add_argument('--blob-evidence',type=Path,required=True);args=parser.parse_args()
root=args.project;src=args.decoded_resources;audit=json.loads(args.conversion_audit.read_text());verified=json.loads(args.blob_evidence.read_text())
byresource={t['resource']:t for t in verified}
for slug in ['littlebigplanet','festive','halloween2015']:
 path=root/'src/main/resources/assets/legacyconsole/packs'/(slug+'-1.17.1-v1.zip')
 events={}
 with zipfile.ZipFile(path)as original:files={n:original.read(n)for n in original.namelist()}
 with zipfile.ZipFile(path,'w',zipfile.ZIP_DEFLATED)as z:
  for name,data in sorted(files.items()):
   if not name.startswith('assets/legacyconsole/sounds/') and name!='assets/legacyconsole/sounds.json':z.writestr(zipfile.ZipInfo(name,(1980,1,1,0,0,0)),data,compress_type=zipfile.ZIP_DEFLATED)
  for track in audit['tracks']:
   if track['pack']!=slug:continue
   evidence=byresource[track['resource']];assert evidence['git_sha']==evidence['old_git_sha']
   data=(src/track['resource']).read_bytes();assert hashlib.sha256(data).hexdigest()==track['sha256']
   z.writestr(zipfile.ZipInfo(track['resource'],(1980,1,1,0,0,0)),data,compress_type=zipfile.ZIP_DEFLATED);name='packmusic.'+slug+'.'+str(track['pool'])+'_'+str(track['index']);events[name]={'sounds':[{'name':'legacyconsole:packmusic/'+slug+'/'+str(track['pool'])+'_'+str(track['index']),'stream':True}]}
  z.writestr('assets/legacyconsole/sounds.json',json.dumps(events,sort_keys=True))
 print(slug,path.stat().st_size,flush=True)
audit.update(repository='Nejirus/mcps4',revision='37e258085773f11599cf0ffe29119926769554b7',module_sha256='c6089834fe1372854eed8f9acf2cb307f7009aaeb32ee303ce5bf6a1160786c8',verification='All 28 original Binka Git blob IDs agree with the already decoded 1.55 source. Vorbis bytes and stream properties verified against the earlier conversion; no transcoding.')
for t in audit['tracks']:t['git_blob']=byresource[t['resource']]['git_sha']
(root/'PS4-195-PACK-AUDIO.json').write_text(json.dumps(audit,indent=2)+'\n')
