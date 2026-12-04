"""Read root texture entries from a supplied 7z pack using system libarchive.
Version overlays and executable content are excluded; PNG bytes are preserved.
"""
import ctypes as C,ctypes.util,json,zipfile,hashlib,argparse
from pathlib import Path,PurePosixPath
parser=argparse.ArgumentParser();parser.add_argument('source',type=Path);parser.add_argument('output',type=Path);parser.add_argument('--entities-only',action='store_true');parser.add_argument('--entry',help='Explicit PNG entry for a documented compatibility adapter');args=parser.parse_args();src=args.source;out=args.output;entities_only=args.entities_only;chosen_entry=args.entry

a=C.CDLL(C.util.find_library('archive'))
for name,args,result in [('archive_read_new',[],C.c_void_p),('archive_read_support_filter_all',[C.c_void_p],C.c_int),('archive_read_support_format_7zip',[C.c_void_p],C.c_int),('archive_read_open_filename',[C.c_void_p,C.c_char_p,C.c_size_t],C.c_int),('archive_read_next_header',[C.c_void_p,C.POINTER(C.c_void_p)],C.c_int),('archive_entry_pathname_utf8',[C.c_void_p],C.c_char_p),('archive_entry_filetype',[C.c_void_p],C.c_uint),('archive_read_data',[C.c_void_p,C.c_void_p,C.c_size_t],C.c_ssize_t),('archive_read_data_skip',[C.c_void_p],C.c_int),('archive_error_string',[C.c_void_p],C.c_char_p),('archive_read_free',[C.c_void_p],C.c_int)]:
 f=getattr(a,name);f.argtypes=args;f.restype=result
handle=a.archive_read_new();a.archive_read_support_filter_all(handle);a.archive_read_support_format_7zip(handle)
def check(result):
 if result<0:raise RuntimeError(a.archive_error_string(handle).decode())
check(a.archive_read_open_filename(handle,str(src).encode(),65536));entry=C.c_void_p();buf=C.create_string_buffer(65536);proof={};all_names=[]
try:
 with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED)as z:
  while True:
   r=a.archive_read_next_header(handle,C.byref(entry))
   if r==1:break
   check(r);name=a.archive_entry_pathname_utf8(entry).decode();all_names.append(name)
   parts=list(PurePosixPath(name).parts)
   # Remove the archive's single enclosing pack directory, never version overlays.
   if parts and parts[0] in ['Plastic Texture Pack','LittleBigPlanet Mash-up','Halloween Mash-up']:parts=parts[1:]
   normalized='/'.join(parts)
   keep=normalized.startswith(('assets/minecraft/textures/','assets/legacy/textures/gui/'))and normalized.endswith(('.png','.png.mcmeta'))
   if entities_only:keep=keep and normalized.startswith('assets/minecraft/textures/entity/')
   if chosen_entry is not None:keep=normalized==chosen_entry and normalized.endswith('.png')
   if not keep or a.archive_entry_filetype(entry)!=0o100000:
    check(a.archive_read_data_skip(handle));continue
   assert '..'not in PurePosixPath(normalized).parts
   h=hashlib.sha256();size=0;info=zipfile.ZipInfo(normalized,(1980,1,1,0,0,0));info.compress_type=zipfile.ZIP_DEFLATED
   with z.open(info,'w')as target:
    while True:
     n=a.archive_read_data(handle,buf,len(buf));check(n)
     if n==0:break
     data=buf.raw[:n];target.write(data);h.update(data);size+=n
   proof[normalized]={'entry':name,'sha256':h.hexdigest(),'bytes':size}
finally:a.archive_read_free(handle)
manifest={'source':src.name,'source_sha256':hashlib.sha256(src.read_bytes()).hexdigest(),'entries':proof};out.with_suffix('.provenance.json').write_text(json.dumps(manifest,indent=2)+'\n')
print('entries',len(all_names),'selected',len(proof),'converted ZIP',out.stat().st_size);print('first',all_names[:8]);print('smithing',[n for n in proof if 'smithing'in n]);print('new_blocks',[n for n in proof if any(s in n for s in ['copper_block.png','amethyst_block.png'])])
