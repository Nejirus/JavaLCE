"""Verify the pinned 1.95 six-skin spawn and saved SkinId from native code."""
import argparse,hashlib,json,sys
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from read_block_constructors import Source
p=argparse.ArgumentParser();p.add_argument('--eboot',type=Path,required=True);p.add_argument('--output',type=Path,required=True);a=p.parse_args();source=Source(a.eboot)
spawn=list(source.instructions(0x7618f0));index=next(i for i,op in enumerate(spawn)if op.address==0x761980)
assert spawn[index].mnemonic=='mov'and spawn[index].op_str=='esi, 6'
assert spawn[index+2].address==0x761988 and spawn[index+2].op_str=='0x593950'
assert source.read(0xecb0bc,12).decode('utf-16le')=='SkinId'
result={'repository':'Nejirus/mcps4','revision':'37e258085773f11599cf0ffe29119926769554b7','executable_sha256':hashlib.sha256(a.eboot.read_bytes()).hexdigest(),'renderer_typeinfo':'0x13489b0','renderer_vtable':'0x1347148','texture_lookup':'0xd7b960','spawn':'0x7618f0','random_call':{'argument':'0x761980 mov esi, 6','instruction':'0x761988 call 0x593950'},'nbt_key':'SkinId','nbt_read':'0x756100','layer_builder':'0x761310','skin_count':6,'layer_order':['base','biome','profession','level'],'java_adaptation':'Java has no PS4 SkinId; UUID-seeded nextInt(6) retains a stable per-entity choice without new entity-data packets.'}
a.output.write_text(json.dumps(result,indent=2)+'\n');print('Verified six-way native skin draw and SkinId')
