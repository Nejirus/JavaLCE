"""Recover PS4 1.55 atlas registrations from the pinned eboot (static analysis only)."""
import sys,struct,json,argparse,hashlib
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from native_module import Module
from capstone import *
from capstone.x86 import *
a=argparse.ArgumentParser();a.add_argument('--eboot',required=True);a.add_argument('--output',type=Path,default=Path(__file__).with_name('atlas155.json'));args=a.parse_args()
assert hashlib.sha256(Path(args.eboot).read_bytes()).hexdigest()=='4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224', 'Expected pinned mcps4155 eboot.bin'
m=Module(args.eboot);b=bytes(m.mem);cs=Cs(CS_ARCH_X86,CS_MODE_64);cs.detail=True
regs={};fp={};strings={};rows=[]
def rn(i):
 n=cs.reg_name(i);return {'eax':'rax','edi':'rdi','esi':'rsi','edx':'rdx','ecx':'rcx','r8d':'r8','r9d':'r9'}.get(n,n)
def val(it,o):
 if o.type==X86_OP_IMM:return o.imm
 if o.type==X86_OP_REG:return regs.get(rn(o.reg))
 if o.type==X86_OP_MEM and o.mem.base==X86_REG_RIP:return it.address+it.size+o.mem.disp
for it in cs.disasm(b[0xac2cc0:0xaf9c30],0xac2cc0):
 o=it.operands;mn=it.mnemonic
 if mn in ['mov','movabs','lea'] and len(o)==2 and o[0].type==X86_OP_REG:
  v=val(it,o[1])
  if mn=='lea'and o[1].type==X86_OP_MEM and o[1].mem.base==X86_REG_RBP:v=('stack',o[1].mem.disp)
  regs[rn(o[0].reg)]=v
 elif mn=='xor'and len(o)==2 and o[0].type==o[1].type==X86_OP_REG and o[0].reg==o[1].reg:regs[rn(o[0].reg)]=0
 elif mn=='vxorps':fp[rn(o[0].reg)]=0.0
 elif mn in ['vmovss','vmovaps']and o[0].type==X86_OP_REG:
  if o[1].type==X86_OP_REG:fp[rn(o[0].reg)]=fp.get(rn(o[1].reg))
  elif o[1].type==X86_OP_MEM and o[1].mem.base==X86_REG_RIP:fp[rn(o[0].reg)]=struct.unpack_from('<f',b,it.address+it.size+o[1].mem.disp)[0]
 elif mn=='call'and o[0].type==X86_OP_IMM:
  t=o[0].imm
  if t==0xc17540:
   p=regs.get('rsi');s=None
   if isinstance(p,int):s=b[p:p+256].decode('utf-16le',errors='replace').split('\0')[0]
   strings[regs.get('rdi')]=s
  if t==0xafa670:
   name=strings.get(regs.get('rsi'));uv=[fp.get('xmm'+str(i)) for i in range(4)]
   if name and all(v is not None for v in uv):rows.append(dict(pc=hex(it.address),atlas='items'if it.address<0xad72ff else'terrain',name=name,uv=uv))
  for reg in ['rax','rdi','rsi','rdx','rcx','r8','r9']:regs[reg]=None
  # SSE arguments are rewritten before each texture constructor.
args.output.write_text(json.dumps(rows,indent=2)+'\n')
print(len(rows));print(rows[:3]);print([r for r in rows if r['name'] in ['grass_top','stone_granite','bed','bed_red','planks_oak']])
