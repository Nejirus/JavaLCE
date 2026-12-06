"""Isolated PS4 1.95 reset branch on synthetic storage, without game startup."""
import ctypes as C,sys,struct,hashlib,json
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent))
from native_module import Module
P=C.c_void_p;I=C.c_int;U=C.c_uint64
class ResetOracle:
 def __init__(self,executable):
  assert hashlib.sha256(Path(executable).read_bytes()).hexdigest()=='c6089834fe1372854eed8f9acf2cb307f7009aaeb32ee303ce5bf6a1160786c8'
  self.m=Module(executable);self.keep=[];self.events=[];self.strings={};self.regions=[];self.index=[]
  guard=self.alloc(8);self.w(guard,'Q',0x123456789abcdef);self.m.w(0x134bae8,'Q',guard)
  self.patch(0xe6cfd0,P,[U],lambda size:self.alloc(size))
  self.patch(0xe6cfb0,None,[P],lambda pointer:None)
  self.patch(0xe6d020,P,[P,P,P,I],lambda obj,*args:obj)
  self.patch(0x67840,None,[P,P,U],self.wstring)
  self.patch(0x2051b0,None,[P,I],lambda storage,dimension:self.events.append({'operation':'relocate_players','dimension':dimension}))
  self.patch(0x44d8e0,None,[P,P,P,P],lambda target,save,folder,metadata:self.events.append({'operation':'open_chunk_storage','metadata_unchanged':metadata==self.metadata}))
  self.m.trap_unbound()
 def alloc(self,size):
  b=C.create_string_buffer(max(size,1));self.keep.append(b);return C.addressof(b)
 def w(self,at,fmt,value):C.memmove(at,struct.pack('<'+fmt,value),struct.calcsize('<'+fmt))
 def read(self,at,fmt):return struct.unpack('<'+fmt,C.string_at(at,struct.calcsize('<'+fmt)))[0]
 def patch(self,address,result,args,fn):
  cb=C.CFUNCTYPE(result,*args)(fn);self.keep.append(cb);self.m.patch(address,cb)
 def callback(self,result,args,fn):
  cb=C.CFUNCTYPE(result,*args)(fn);self.keep.append(cb);return C.cast(cb,P).value
 def wstring(self,target,text,length):self.strings[target]=C.string_at(text,length*2).decode('utf-16-le')
 def vector(self,files):
  a=self.alloc(max(len(files)*8,8));v=self.alloc(24)
  for i,p in enumerate(files):self.w(a+i*8,'Q',p)
  self.w(v+8,'Q',a);self.w(v+16,'Q',a+len(files)*8);return v
 def region_files(self,save,dimension):
  self.events.append({'operation':'list_regions','dimension':dimension});return self.vector(self.regions)
 def zero(self,save,file,size,written):
  self.events.append({'operation':'zero_region','bytes':size});self.w(written,'I',size)
 def prefix(self,save,string):
  prefix=self.strings[string];self.events.append({'operation':'list_prefix','prefix':prefix});return self.vector(self.index)
 def delete(self,save,file):self.events.append({'operation':'delete_fortress_index'})
 def run(self,seed,enabled):
  self.events=[];self.strings={};self.metadata=self.alloc(256);self.w(self.metadata+0x50,'q',seed);before=C.string_at(self.metadata,256)
  storage=self.alloc(0x1b0);svt=self.alloc(0xd0);save=self.alloc(8);fvt=self.alloc(0x90);dimension=self.alloc(8)
  self.w(storage,'Q',svt);self.w(storage+0xc0,'Q',self.metadata);self.w(storage+0x1a0,'Q',save);self.w(save,'Q',fvt)
  self.w(svt+0xc0,'Q',self.m.base+0x2054a0)
  for off,result,args,fn in [(0x80,P,[P,I],self.region_files),(0x30,None,[P,P,U,P],self.zero),(0x78,P,[P,P],self.prefix),(0x18,None,[P,P],self.delete)]:self.w(fvt+off,'Q',self.callback(result,args,fn))
  self.regions=[self.alloc(0x88),self.alloc(0x88)];self.index=[self.alloc(0x88)]
  for p,n in zip(self.regions,[4096,8192]):self.w(p+0x80,'I',n)
  self.m.w(0x143ef58+0x8a0,'B',int(enabled))
  result=self.m.function(0x44ffb0,P,[P,P])(storage,dimension)
  assert result and C.string_at(self.metadata,256)==before
  expected=[{'operation':'open_chunk_storage','metadata_unchanged':True}]
  if enabled:expected=[{'operation':'list_regions','dimension':1},{'operation':'zero_region','bytes':4096},{'operation':'zero_region','bytes':8192},{'operation':'list_prefix','prefix':'data/Fortress'},{'operation':'delete_fortress_index'},{'operation':'relocate_players','dimension':-1}]+expected
  assert self.events==expected,(self.events,expected)
  return {'seed':seed,'reset':enabled,'level_metadata_unchanged':True,'events':self.events.copy()}
if __name__=='__main__':
 n=ResetOracle(sys.argv[1]);cases=[n.run(seed,enabled)for seed in [0,12345,-23456,82944867]for enabled in [False,True]]
 result={'status':'passed','reference':'mcps4 PS4 1.95','create_chunk_storage':'0x44ffb0','reset_flag_getter':'0xafa490','player_reset_wrapper':'0x2054a0','cases':cases,'scope':'Original reset control flow; synthetic file services, player-NBT worker and chunk-storage constructor; no game startup.'}
 Path(sys.argv[2]).write_text(json.dumps(result,indent=2)+'\n');print('Passed',len(cases),'native reset cases')
