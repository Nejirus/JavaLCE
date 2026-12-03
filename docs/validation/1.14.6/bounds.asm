00210ff0 lea      rdx, [rip + 0x1030b51] @0x1241b48
00210ff7 mov      rcx, qword ptr [rdi + 0x10]
00210ffb mov      eax, 4
00211000 cmp      rcx, qword ptr [rdx]
00211003 je       0x21100a
00211005 mov      eax, 0x40
0021100a ret      
0021100b nop      dword ptr [rax + rax]

002110e0 push     rbp
002110e1 mov      rbp, rsp
002110e4 mov      rax, qword ptr [rdi]
002110e7 call     qword ptr [rax + 0xc8]
002110ed vcvtsi2sd xmm0, xmm0, eax
002110f1 vmulsd   xmm3, xmm0, qword ptr [rip + 0xcc2727] @0xed3820 [0000000000002040]
002110f9 vmovsd   xmm4, qword ptr [rip + 0xcc2727] @0xed3828 [0000000000008040]
00211101 vxorps   xmm1, xmm1, xmm1
00211105 vxorpd   xmm0, xmm3, xmmword ptr [rip + 0xcc2723] @0xed3830 [0000000000000080]
0021110d vmovapd  xmm5, xmm3
00211111 vmovapd  xmm2, xmm0
00211115 pop      rbp
00211116 jmp      0x450
0021111b nop      dword ptr [rax + rax]

002103a0 lea      edi, [rip + 0x101fbe2] @0x122ff88
002103a6 mov      word ptr [rip + 0x101fbe1], 0 @0x122ff90
002103af mov      rdi, rbx
002103b2 call     0xe8ca40
002103b7 mov      rdi, r15
002103ba mov      rsi, rbx
002103bd mov      rdx, rax
002103c0 call     0xc17540
002103c5 lea      rbx, [rip + 0xcc3388] @0xed3754 [50006f0077006500]
002103cc mov      qword ptr [rip + 0x101fbf9], 7 @0x122ffd0
002103d7 mov      qword ptr [rip + 0x101fbe6], 0 @0x122ffc8
002103e2 lea      r15, [rip + 0x101fbc7] @0x122ffb0
002103e9 mov      word ptr [rip + 0x101fbc6], 0 @0x122ffb8
002103f2 mov      rdi, rbx
002103f5 call     0xe8ca40
002103fa mov      rdi, r15
002103fd mov      rsi, rbx
00210400 mov      rdx, rax
00210403 call     0xc17540
00210408 lea      rbx, [rip + 0xcc3363] @0xed3772 [45006e0061006200]
0021040f mov      qword ptr [rip + 0x101fbde], 7 @0x122fff8
0021041a mov      qword ptr [rip + 0x101fbcb], 0 @0x122fff0
00210425 lea      r15, [rip + 0x101fbac] @0x122ffd8
0021042c mov      word ptr [rip + 0x101fbab], 0 @0x122ffe0
00210435 mov      rdi, rbx
00210438 call     0xe8ca40
0021043d mov      rdi, r15
00210440 mov      rsi, rbx
00210443 mov      rdx, rax
00210446 call     0xc17540
0021044b lea      rbx, [rip + 0xcc333a] @0xed378c [4900730054006500]
00210452 mov      qword ptr [rip + 0x101fbc3], 7 @0x1230020
0021045d mov      qword ptr [rip + 0x101fbb0], 0 @0x1230018
00210468 lea      r15, [rip + 0x101fb91] @0x1230000
0021046f mov      word ptr [rip + 0x101fb90], 0 @0x1230008
00210478 mov      rdi, rbx
0021047b call     0xe8ca40
00210480 mov      rdi, r15
00210483 mov      rsi, rbx
00210486 mov      rdx, rax
00210489 call     0xc17540
0021048e lea      rdi, [rip - 0x615] @0x20fe80 [5548833d97010201]
00210495 xor      esi, esi
00210497 mov      rdx, r14
0021049a add      rsp, 8
0021049e pop      rbx
0021049f pop      r14
002104a1 pop      r15
002104a3 pop      rbp
002104a4 jmp      0xe8c9d0
002104a9 nop      
002104aa nop      
002104ab nop      
002104ac nop      
002104ad nop      
002104ae nop      
002104af nop      
002104b0 push     rbp
002104b1 cmp      qword ptr [rip + 0x101fce7], 8 @0x12301a0
002104b9 mov      rbp, rsp
002104bc jb       0x2104ca
002104be mov      rdi, qword ptr [rip + 0x101fcc3] @0x1230188
002104c5 call     0xe8c9b0
002104ca mov      qword ptr [rip + 0x101fccb], 7 @0x12301a0
002104d5 mov      qword ptr [rip + 0x101fcb8], 0 @0x1230198
002104e0 mov      word ptr [rip + 0x101fc9f], 0 @0x1230188
002104e9 cmp      qword ptr [rip + 0x101fc87], 8 @0x1230178
002104f1 jb       0x2104ff
002104f3 mov      rdi, qword ptr [rip + 0x101fc66] @0x1230160
002104fa call     0xe8c9b0
002104ff mov      qword ptr [rip + 0x101fc6e], 7 @0x1230178
0021050a mov      qword ptr [rip + 0x101fc5b], 0 @0x1230170
00210515 mov      word ptr [rip + 0x101fc42], 0 @0x1230160
0021051e cmp      qword ptr [rip + 0x101fc2a], 8 @0x1230150
00210526 jb       0x210534
00210528 mov      rdi, qword ptr [rip + 0x101fc09] @0x1230138
0021052f call     0xe8c9b0
00210534 mov      qword ptr [rip + 0x101fc11], 7 @0x1230150
0021053f mov      qword ptr [rip + 0x101fbfe], 0 @0x1230148
0021054a mov      word ptr [rip + 0x101fbe5], 0 @0x1230138
00210553 cmp      qword ptr [rip + 0x101fbcd], 8 @0x1230128
0021055b jb       0x210569
0021055d mov      rdi, qword ptr [rip + 0x101fbac] @0x1230110
00210564 call     0xe8c9b0
00210569 mov      qword ptr [rip + 0x101fbb4], 7 @0x1230128
00210574 mov      qword ptr [rip + 0x101fba1], 0 @0x1230120
0021057f mov      word ptr [rip + 0x101fb88], 0 @0x1230110
00210588 cmp      qword ptr [rip + 0x101fb70], 8 @0x1230100
00210590 jb       0x21059e
00210592 mov      rdi, qword ptr [rip + 0x101fb4f] @0x12300e8
00210599 call     0xe8c9b0
0021059e mov      qword ptr [rip + 0x101fb57], 7 @0x1230100
002105a9 mov      qword ptr [rip + 0x101fb44], 0 @0x12300f8
002105b4 mov      word ptr [rip + 0x101fb2b], 0 @0x12300e8
002105bd cmp      qword ptr [rip + 0x101fb13], 8 @0x12300d8
002105c5 jb       0x2105d3
002105c7 mov      rdi, qword ptr [rip + 0x101faf2] @0x12300c0
002105ce call     0xe8c9b0
002105d3 mov      qword ptr [rip + 0x101fafa], 7 @0x12300d8
002105de mov      qword ptr [rip + 0x101fae7], 0 @0x12300d0
002105e9 mov      word ptr [rip + 0x101face], 0 @0x12300c0
002105f2 cmp      qword ptr [rip + 0x101fab6], 8 @0x12300b0
002105fa jb       0x210608
002105fc mov      rdi, qword ptr [rip + 0x101fa95] @0x1230098
00210603 call     0xe8c9b0
00210608 mov      qword ptr [rip + 0x101fa9d], 7 @0x12300b0
00210613 mov      qword ptr [rip + 0x101fa8a], 0 @0x12300a8
0021061e mov      word ptr [rip + 0x101fa71], 0 @0x1230098
00210627 cmp      qword ptr [rip + 0x101fa59], 8 @0x1230088
0021062f jb       0x21063d
00210631 mov      rdi, qword ptr [rip + 0x101fa38] @0x1230070
00210638 call     0xe8c9b0
0021063d mov      qword ptr [rip + 0x101fa40], 7 @0x1230088
00210648 mov      qword ptr [rip + 0x101fa2d], 0 @0x1230080
00210653 mov      word ptr [rip + 0x101fa14], 0 @0x1230070
0021065c cmp      qword ptr [rip + 0x101f9fc], 8 @0x1230060
00210664 jb       0x210672
00210666 mov      rdi, qword ptr [rip + 0x101f9db] @0x1230048
0021066d call     0xe8c9b0
00210672 mov      qword ptr [rip + 0x101f9e3], 7 @0x1230060
0021067d mov      qword ptr [rip + 0x101f9d0], 0 @0x1230058
00210688 mov      word ptr [rip + 0x101f9b7], 0 @0x1230048
00210691 pop      rbp
00210692 ret      
00210693 nop      word ptr cs:[rax + rax]

