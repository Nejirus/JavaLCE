"""Statically recover mcps4155's literal recipes and item/block family fields."""
import sys,struct,json,bisect,re,hashlib
from pathlib import Path
import argparse,tempfile
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--eboot',type=Path,required=True)
parser.add_argument('--output',type=Path,required=True)
options=parser.parse_args()
if hashlib.sha256(options.eboot.read_bytes()).hexdigest()!='4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224':raise ValueError('Unexpected mcps4155 executable')
scratch=tempfile.TemporaryDirectory();scratch_path=Path(scratch.name)
from native_module import Module
from capstone import *
from capstone.x86 import *
m=Module(options.eboot);b=bytes(m.mem);header=next(p for p in m.ph if p[0]==0x6474e550);count=struct.unpack_from('<I',m.file,header[2]+8)[0];starts=sorted(header[3]+struct.unpack_from('<i',m.file,header[2]+12+i*8)[0]for i in range(count));cs=Cs(CS_ARCH_X86,CS_MODE_64);cs.detail=True
rn=lambda r: {'eax':'rax','ax':'rax','al':'rax','ebx':'rbx','bx':'rbx','bl':'rbx','ecx':'rcx','cx':'rcx','cl':'rcx','edx':'rdx','dx':'rdx','dl':'rdx','edi':'rdi','esi':'rsi','esp':'rsp','ebp':'rbp',**{f'r{i}{s}':f'r{i}'for i in range(8,16)for s in ['d','w','b']}}.get(cs.reg_name(r),cs.reg_name(r))
def ins(f):return cs.disasm(b[f:starts[bisect.bisect_right(starts,f)]],f)
def wide(p):
 if not isinstance(p,int)or p<0 or p>len(b)-2:return None
 raw=b[p:p+400];end=next((i for i in range(0,len(raw)-1,2)if raw[i:i+2]==b'\0\0'),len(raw));s=raw[:end].decode('utf-16le',errors='replace')
 return s if s and all(32<=ord(c)<127 for c in s)else None
def plus(v,d):
 if isinstance(v,int):return v+d
 if isinstance(v,tuple)and v[0]in ['stack','data','object','global']:return(v[0],v[1]+d)if len(v)==2 else(v[0],v[1],v[2]+d)
 if isinstance(v,tuple)and v[0]=='state'and d==0:return v
 if isinstance(v,tuple)and v[0]=='vtable':return('method',v[1],d)
 return None
aliases={}
for f in [0x1626f0,0x484a0]:
 current=None;ptrs={}
 for it in ins(f):
  o=it.operands
  if it.mnemonic=='lea'and len(o)==2 and o[1].type==X86_OP_MEM and o[1].mem.base==X86_REG_RIP:
   a=it.address+it.size+o[1].mem.disp;s=wide(a);ptrs[rn(o[0].reg)]=a
   if s and re.fullmatch('[a-z0-9_]+',s):current=s
  if it.mnemonic=='mov'and len(o)==2 and o[0].type==X86_OP_MEM and o[1].type==X86_OP_REG:
   a=ptrs.get(rn(o[0].mem.base))
   if a and 0x1200000<a<0x1280000 and o[0].mem.disp==0 and current:aliases[a]=current
(scratch_path/'aliases155.json').write_text(json.dumps({hex(k):v for k,v in aliases.items()},indent=2))
APIS={0x4a4e50:2,0x4a4f00:2,0x4a4fb0:3,0x4a6170:3}
CTOR={0x31ed20:(1,0),0x31ed60:(2,0),0x31ede0:(2,3),0x31ee30:(1,0),0x31ee50:(2,0),0x31ee70:(2,3)}
ENUMS={}
class Flow:
 def __init__(self):self.depth=0;self.constructor=False;self.owner=None;self.regs={'rsp':('stack',8)};self.mem={};self.strings={};self.objects={};self.rows=[];self.calls=[]
 def addr(self,it,o):
  x=o.mem
  if x.base==X86_REG_RIP:return('data',it.address+it.size+x.disp)
  ix=self.regs.get(rn(x.index))if x.index else 0
  return plus(self.regs.get(rn(x.base)),x.disp+ix*x.scale)if isinstance(ix,int)else None
 def load(self,a):
  if a in self.mem:return self.mem[a]
  if not isinstance(a,tuple):return None
  if a[0]=='data':return('global',a[1])
  if a[0]=='state'or a[0]in ['global','object']and(len(a)==2 or a[2]==0):return('vtable',a)
  if a[0]=='method':return a
  if a[0]=='vtable':return('method',a)
  return None
 def val(self,it,o):
  if o.type==X86_OP_IMM:return o.imm
  if o.type==X86_OP_REG:return self.regs.get(rn(o.reg))
  if o.type==X86_OP_MEM:return self.load(self.addr(it,o))
 def run(self,f):
  for it in ins(f):
   o=it.operands;mn=it.mnemonic
   if self.constructor and (mn=='ret'or mn.startswith('j')):break
   if mn in ['vmovups','vmovaps','movups','movaps','vmovdqa','vmovdqu']and len(o)==2:
    if o[0].type==X86_OP_REG and o[1].type==X86_OP_MEM:
     adr=self.addr(it,o[1]);self.regs[rn(o[0].reg)]=('bytes',b[adr[1]:adr[1]+o[0].size].hex())if adr and adr[0]=='data'else None
    elif o[0].type==X86_OP_MEM and o[1].type==X86_OP_REG:
     adr=self.addr(it,o[0]);val=self.regs.get(rn(o[1].reg))
     if val and val[0]=='bytes':
      raw=bytes.fromhex(val[1])
      for offset in range(0,len(raw),4):self.mem[plus(adr,offset)]=struct.unpack_from('<I',raw,offset)[0]
   elif mn=='lea':self.regs[rn(o[0].reg)]=self.addr(it,o[1])
   elif mn in ['mov','movabs','movzx','movsx','movsxd']and len(o)==2:
    v=self.val(it,o[1]);v=(v&((1<<(o[0].size*8))-1))if isinstance(v,int)else v
    if o[0].type==X86_OP_REG:self.regs[rn(o[0].reg)]=v
    elif o[0].type==X86_OP_MEM:self.mem[self.addr(it,o[0])]=v
   elif mn in ['add','sub']and o[0].type==X86_OP_REG:
    v=self.val(it,o[1]);self.regs[rn(o[0].reg)]=plus(self.val(it,o[0]),v if mn=='add'else-v)if isinstance(v,int)else None
   elif mn in ['inc','dec']and o[0].type==X86_OP_REG:
    v=self.val(it,o[0]);self.regs[rn(o[0].reg)]=v+(1 if mn=='inc'else-1)if isinstance(v,int)else None
   elif mn=='xor'and len(o)==2 and o[0].type==o[1].type==X86_OP_REG and o[0].reg==o[1].reg:self.regs[rn(o[0].reg)]=0
   elif mn=='push':self.regs['rsp']=plus(self.regs.get('rsp'),-8);self.mem[self.regs['rsp']]=self.val(it,o[0])
   elif mn=='pop':self.regs[rn(o[0].reg)]=self.mem.get(self.regs['rsp']);self.regs['rsp']=plus(self.regs.get('rsp'),8)
   elif mn=='call':
    t=self.val(it,o[0]);a=[self.regs.get(k)for k in ['rdi','rsi','rdx','rcx','r8','r9']];dst,src,ln=a[:3];ret=None;self.calls.append((hex(it.address),t,a))
    if isinstance(t,int)and 0xdc3800<=t<=0xdc44f0:self.rows.append(dict(pc=hex(it.address),builder=hex(t),vector=self.mem.get(dst),name=aliases.get(src[1])if isinstance(src,tuple)and src[0]=='global'else None,args=a[2:]))
    if t in [0xe8c980,0xe8c990]:ret=('object',it.address,0);self.objects[ret]={}
    elif t==0x5ef770 and isinstance(dst,tuple)and dst[0]=='global':ret=ENUMS.get(dst[1])
    elif t==0xe8ca40 and isinstance(dst,tuple)and dst[0]=='data':
     s=wide(dst[1]);ret=len(s)if s is not None else None
    elif t==0xc17540 and isinstance(src,tuple)and src[0]=='data':self.strings[dst]=wide(src[1]);ret=dst
    elif t in [0xa31740,0xa31410,0xc17f00]:self.strings[dst]=self.strings.get(src);ret=dst
    elif t in CTOR:
     count,aux=CTOR[t];obj=src;name=aliases.get(obj[1])if isinstance(obj,tuple)and obj[0]=='global'else None
     self.objects[dst]={'name':name,'count':a[count]if count!=1 else 1,'aux':a[aux]if aux else 0,'constructor':hex(it.address)};ret=dst
    elif t==0x55c310 and isinstance(dst,tuple)and dst[0]=='global':ret=('state',dst[1],('default_state',dst[1]))
    elif isinstance(t,tuple)and t[0]=='method':
     owner,off=t[1:]
     if off==0x158 and owner[0]=='state':ret=('global',owner[1])
     elif off==0x20 and isinstance(src,tuple)and src[0]=='state':ret=src[2]
     elif off==0x140 and owner[0]=='state':ret=('state',owner[1],None)
     elif owner[0]=='object':ret=dst
    elif t in APIS:
     fi=APIS[t];fmt=a[fi];result=self.objects.get(src);fmt=wide(fmt[1])if isinstance(fmt,tuple)and fmt[0]=='data'else None
     args=a[fi+1:]+[self.mem.get(plus(self.regs['rsp'],i*8))for i in range(32)]
     if fmt and result and result.get('name'):
      cat=args[len(fmt)-1]if fmt.endswith('g')else None
      if cat in [ord(c)for c in 'STFAMVD']:self.rows.append(dict(**result,tab='STFAMVD'.index(chr(cat)),group=chr(cat),format=fmt,pc=hex(it.address),function=hex(f),args=args[:len(fmt)]))
    elif t==0xcc7a60 and isinstance(src,tuple)and src[0]=='object':self.objects.setdefault(src,{})['id']=ln
    elif o[0].type!=X86_OP_IMM:
     if isinstance(src,int)and 0<=src<4096 and self.strings.get(ln):self.rows.append(dict(id=src,name=self.strings[ln],obj=a[3],pc=hex(it.address)))
     elif self.strings.get(src)and isinstance(ln,tuple)and ln[0]=='object':self.rows.append(dict(id=self.objects.get(ln,{}).get('id'),name=self.strings[src],obj=ln,pc=hex(it.address)))
     if isinstance(dst,tuple)and dst[0]=='object':ret=dst
    elif isinstance(dst,tuple)and dst[0]=='object':
     ret=dst
     obj=self.objects.setdefault(dst,{})
     if dst[2]==0 and isinstance(t,int)and t<0x600000 and self.depth<5 and (self.constructor and dst==self.owner or not obj.get('initialized')):
      obj['initialized']=True
      child=Flow();child.depth=self.depth+1;child.constructor=True;child.owner=dst;child.mem=self.mem;child.strings=self.strings;child.objects=self.objects;child.regs.update(zip(['rdi','rsi','rdx','rcx','r8','r9'],a));child.run(t)
    if isinstance(t,tuple)and t[0]=='method'and isinstance(src,int)and 0<=src<4096 and self.strings.get(ln):self.rows.append(dict(id=src,name=self.strings[ln],obj=a[3],pc=hex(it.address)))
    for r in ['rax','rcx','rdx','rdi','rsi','r8','r9','r10','r11']:self.regs[r]=None
    self.regs['rax']=ret
  return self
enum=Flow().run(0x5ef020)
for key,value in enum.mem.items():
 if key and key[0]=='data'and isinstance(value,tuple)and value[0]=='object':
  field=enum.mem.get(plus(value,8))
  if isinstance(field,int):ENUMS[key[1]]=field
# Candidate functions are independently verified using disassembled E8 instructions.
funcs=set()
for match in re.finditer(b'\xe8',b[:0xe80000]):
 p=match.start();t=p+5+struct.unpack_from('<i',b,p+1)[0]
 if t in APIS:funcs.add(starts[bisect.bisect_right(starts,p)-1])
flows={f:Flow().run(f)for f in sorted(funcs)};ordered=[];seen=set()
matrices={}
for ctor,register,category,base_types in [(0x587d30,0x588d60,'T',{2,3,4,5}),(0x5d0020,0x5d0620,'T',{1}),(0xb1460,0xb2180,'A',{7,8,9,10})]:
 flow=Flow().run(ctor);rows=[]
 for key,value in flow.mem.items():
  if key and key[0]=='object'and key[2]==0 and isinstance(value,tuple)and value[0]=='global':
   name=aliases.get(value[1])
   if name and (any(name.endswith(x)for x in ['_pickaxe','_shovel','_axe','_hoe'])if ctor==0x587d30 else name.endswith('_sword')if ctor==0x5d0020 else any(name.endswith(x)for x in ['_helmet','_chestplate','_leggings','_boots'])):
    rows.append(dict(name=name,aux=0,count=1,tab='STFAMVD'.index(category),group=category,pc=hex(key[1]),function=hex(register),input_kind='literal result table'))
 matrices[register]=rows
def visit(f):
 if f in seen:return
 seen.add(f)
 if f in matrices:ordered.extend(matrices[f]);return
 by_pc={int(r['pc'],16):r for r in flows[f].rows}if f in flows else{}
 for it in ins(f):
  if it.address in by_pc:ordered.append(by_pc[it.address])
  if it.mnemonic=='call'and it.operands[0].type==X86_OP_IMM and it.operands[0].imm in set(flows)|set(matrices):visit(it.operands[0].imm)
visit(0x49f610)
for f in sorted(flows):visit(f)
blocks=Flow().run(0x55ee20);items=Flow().run(0x2fc2e0)
def fields(flow,offset):
 out=[]
 for row in flow.rows:
  v=plus(row['obj'],offset);val=flow.mem.get(v)
  if isinstance(val,int):out.append(dict(name=row['name'],id=row['id'],base_type=val&0xffffffff if offset==0x28 else val>>32,material=val>>32 if offset==0x28 else val&0xffffffff,pc=row['pc']))
 return out
result=dict(repository='Nejirus/mcps4155',revision='95264b474a87a9eff55b2e0674a07c307a95f4d2',recipes=ordered,blocks=fields(blocks,0x5c),items=fields(items,0x28))
(scratch_path/'groups155.json').write_text(json.dumps(result,indent=2)+'\n')
print('Aliases',len(aliases),'recipes',len(ordered),'blocks',len(result['blocks']),'items',len(result['items']))

creative=Flow().run(0x86d550)
(scratch_path/'creative-calls155.json').write_text(json.dumps(dict(rows=creative.rows,calls=creative.calls,memory={str(k):v for k,v in creative.mem.items()}),indent=2))
from collections import Counter
print('Creative builders',Counter(hex(t)for pc,t,a in creative.calls if isinstance(t,int)and 0xdc3000<t<0xdc5000))

import json,ast,struct
from pathlib import Path
p=json.load(open(scratch_path/'groups155.json'));c=json.load(open(scratch_path/'creative-calls155.json'));mem={ast.literal_eval(k):v for k,v in c['memory'].items()};array=mem['data',0x129f380];tabs=[]
for i in range(8):
 ob=mem[array[0],array[1],i*8];count=mem[ob[0],ob[1],8]>>32;a=mem[ob[0],ob[1],16];raw={k[2]:v for k,v in mem.items()if k and k[0]==a[0]and k[1]==a[1]};groups=[]
 for j in range(count):
  v=raw.get(j*4)
  if v is None and j%2:v=raw[(j-1)*4]>>32
  groups.append(v&0xffffffff)
 tabs.append(groups)
p['creative_tabs']=tabs;p['creative']=[]
for r in c['rows']:
 if not r.get('name')or not r.get('vector')or r['vector'][0]!='data':continue
 idx=(r['vector'][1]-0x129f390)//32
 if not 0<=idx<12:continue
 v=r['args'][0];builder=int(r['builder'],16)
 if builder not in [0xdc3800,0xdc3920,0xdc3be0,0xdc3d00,0xdc3e20,0xdc43d0,0xdc44f0]:continue
 mode='exact'if isinstance(v,int)else'default'if isinstance(v,list)and v[0]=='default_state'else'variants'
 p['creative'].append(dict(name=r['name'],group=idx,mode=mode,**({'aux':v}if mode=='exact'else{}),pc=r['pc'],builder=r['builder']))
p['eboot_sha256']='4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224'
p['input_kind']='Literal 1.55 recipe calls/result matrices, explicit and constructor-prefix family fields, CreativeMenu item builders and original TabSpec group arrays. Dynamic state metadata is marked default/variants, not guessed.'
options.output.write_text(json.dumps(p,indent=2)+'\n')
print('Recipes',len(p['recipes']),'families',len(p['blocks'])+len(p['items']),'creative entries',len(p['creative']),'tabs',tabs)

scratch.cleanup()
