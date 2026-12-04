"""Recover 1.95 Minecraft/UI/scroll's original Binka payload from the native bank."""
import argparse,struct,hashlib
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('bank',type=Path);p.add_argument('output',type=Path);args=p.parse_args()
b=args.bank.read_bytes();assert b[:8]==b'KNAB\x08\x00\x00\x00'
count=struct.unpack_from('<I',b,76)[0];start=struct.unpack_from('<I',b,56)[0]-count*60
for i in range(count):
 at=start+i*60;v=struct.unpack_from('<15I',b,at);name=b[v[0]:b.find(b'\0',v[0])].decode()
 if name=='Minecraft/UI/scroll':
  data=b[v[2]:v[2]+v[6]];assert hashlib.sha256(data).hexdigest()=='4bc466fe43b52ad2ad17901cb941915c47b30adade1906fc8609b2f1821b5b3e';args.output.write_bytes(data);print(i,at,v[2],len(data));break
else:raise ValueError('Native selector sound not found')
