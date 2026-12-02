"""Statically translate BedModel's literal box arguments from the pinned PS4 constructor."""
import argparse, hashlib, json, struct, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from native_module import Module
from capstone import Cs, CS_ARCH_X86, CS_MODE_64
from capstone.x86 import X86_OP_REG, X86_OP_IMM, X86_OP_MEM, X86_REG_RIP, X86_REG_R14

def capture(eboot):
    assert hashlib.sha256(eboot.read_bytes()).hexdigest() == '4099f0c23df8da165cbe293cb3db635bf098f92681498974b8646129eaf7c224'
    module = Module(str(eboot)); data = bytes(module.mem)
    decoder = Cs(CS_ARCH_X86, CS_MODE_64); decoder.detail = True
    regs = {}; floats = {}; boxes = []; part = None
    for it in decoder.disasm(data[0x607340:0x607617], 0x607340):
        ops = it.operands
        if it.mnemonic == 'mov' and len(ops) == 2 and ops[0].type == X86_OP_REG:
            reg = decoder.reg_name(ops[0].reg)
            if reg == 'rdi' and ops[1].type == X86_OP_MEM and ops[1].mem.base == X86_REG_R14:
                part = hex(ops[1].mem.disp)
            if ops[1].type == X86_OP_IMM: regs[reg] = ops[1].imm
        if it.mnemonic == 'xor' and len(ops) == 2 and ops[0].type == ops[1].type == X86_OP_REG and ops[0].reg == ops[1].reg:
            regs[decoder.reg_name(ops[0].reg)] = 0
        if it.mnemonic == 'vxorps': floats[decoder.reg_name(ops[0].reg)] = 0.0
        if it.mnemonic == 'vmovss' and ops[0].type == X86_OP_REG and ops[1].type == X86_OP_MEM and ops[1].mem.base == X86_REG_RIP:
            floats[decoder.reg_name(ops[0].reg)] = struct.unpack_from('<f', data, it.address+it.size+ops[1].mem.disp)[0]
        if it.mnemonic == 'call' and ops[0].type == X86_OP_IMM:
            if ops[0].imm in [0x9fd170, 0x9fd2b0]:
                boxes.append(dict(pc=hex(it.address), part=part,
                    position=[floats['xmm'+str(i)] for i in range(3)],
                    size=[regs[r] for r in ['esi','edx','ecx']],
                    uv=[0,0] if ops[0].imm == 0x9fd170 else [regs['r8d'],regs['r9d']]))
            regs = {}; floats = {}
    assert len(boxes) == 9 and boxes[0]['size'] == [16,32,6]
    return dict(constructor='0x607340', renderer='0x607920',
        constructor_sha256=hashlib.sha256(data[0x607340:0x607617]).hexdigest(),
        texture_size=[64,128], color_pass='first 64 rows multiplied by Bed_Red',
        white_overlay='second 64 rows; renderer texture translation V +0.5 at 0x607bf6',
        boxes=boxes)

if __name__ == '__main__':
    p = argparse.ArgumentParser(); p.add_argument('--eboot', type=Path, required=True)
    p.add_argument('--output', type=Path, default=Path(__file__).with_name('bed155.json'))
    a = p.parse_args(); a.output.write_text(json.dumps(capture(a.eboot), indent=2)+'\n')
