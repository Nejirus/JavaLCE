0044ffb0 push     rbp
0044ffb1 mov      rbp, rsp
0044ffb4 push     r15
0044ffb6 push     r14
0044ffb8 push     r13
0044ffba push     r12
0044ffbc push     rbx
0044ffbd sub      rsp, 0x38
0044ffc1 mov      r13, qword ptr [rip + 0xefbb20] @0x134bae8 [0000000000000000]
0044ffc8 mov      rbx, rsi
0044ffcb mov      r14, rdi
0044ffce test     rbx, rbx
0044ffd1 mov      rax, qword ptr [r13]
0044ffd5 mov      qword ptr [rbp - 0x30], rax
0044ffd9 je       0x450272
0044ffdf lea      rsi, [rip + 0xde8fda] @0x1238fc0 [0000000000000000]
0044ffe6 lea      rdx, [rip + 0xe43b43] @0x1293b30 [0000000000000000]
0044ffed xor      ecx, ecx
0044ffef mov      rdi, rbx
0044fff2 call     0xe6d020
0044fff7 test     rax, rax
0044fffa je       0x450163
00450000 lea      rdi, [rip + 0xfeef51] @0x143ef58 [0000000000000000]
00450007 call     0xafa490
0045000c test     al, al
0045000e je       0x45013f
00450014 mov      rdi, qword ptr [r14 + 0x1a0]
0045001b mov      esi, 1
00450020 mov      rax, qword ptr [rdi]
00450023 call     qword ptr [rax + 0x80]
00450029 mov      r15, rax
0045002c test     r15, r15
0045002f je       0x45008c
00450031 mov      dword ptr [rbp - 0x58], 0
00450038 mov      rbx, qword ptr [r15 + 8]
0045003c cmp      rbx, qword ptr [r15 + 0x10]
00450040 je       0x450077
00450042 lea      r12, [rbp - 0x58]
00450046 nop      word ptr cs:[rax + rax]
00450050 mov      rdi, qword ptr [r14 + 0x1a0]
00450057 mov      rsi, qword ptr [rbx]
0045005a mov      rcx, r12
0045005d mov      rax, qword ptr [rdi]
00450060 mov      edx, dword ptr [rsi + 0x80]
00450066 call     qword ptr [rax + 0x30]
00450069 add      rbx, 8
0045006d cmp      rbx, qword ptr [r15 + 0x10]
00450071 jne      0x450050
00450073 mov      rbx, qword ptr [r15 + 8]
00450077 test     rbx, rbx
0045007a je       0x450084
0045007c mov      rdi, rbx
0045007f call     0xe6cfb0
00450084 mov      rdi, r15
00450087 call     0xe6cfb0
0045008c mov      rbx, qword ptr [r14 + 0x1a0]
00450093 lea      r15, [rbp - 0x58]
00450097 lea      rsi, [rip + 0xa49b16] @0xe99bb4 [6400610074006100]
0045009e mov      edx, 0xd
004500a3 mov      rdi, r15
004500a6 mov      rax, qword ptr [rbx]
004500a9 mov      r12, qword ptr [rax + 0x78]
004500ad mov      eax, 7
004500b2 vmovq    xmm0, rax
004500b7 vpslldq  xmm0, xmm0, 8
004500bc vmovdqu  xmmword ptr [rbp - 0x40], xmm0
004500c1 mov      word ptr [rbp - 0x50], 0
004500c7 call     0x67840
004500cc mov      rdi, rbx
004500cf mov      rsi, r15
004500d2 call     r12
004500d5 cmp      qword ptr [rbp - 0x38], 8
004500da mov      r15, rax
004500dd jb       0x4500e8
004500df mov      rdi, qword ptr [rbp - 0x50]
004500e3 call     0xe6cfb0
004500e8 test     r15, r15
004500eb je       0x450133
004500ed mov      rbx, qword ptr [r15 + 8]
004500f1 cmp      rbx, qword ptr [r15 + 0x10]
004500f5 je       0x45011e
004500f7 nop      word ptr [rax + rax]
00450100 mov      rdi, qword ptr [r14 + 0x1a0]
00450107 mov      rsi, qword ptr [rbx]
0045010a mov      rax, qword ptr [rdi]
0045010d call     qword ptr [rax + 0x18]
00450110 add      rbx, 8
00450114 cmp      rbx, qword ptr [r15 + 0x10]
00450118 jne      0x450100
0045011a mov      rbx, qword ptr [r15 + 8]
0045011e test     rbx, rbx
00450121 je       0x45012b
00450123 mov      rdi, rbx
00450126 call     0xe6cfb0
0045012b mov      rdi, r15
0045012e call     0xe6cfb0
00450133 mov      rax, qword ptr [r14]
00450136 mov      rdi, r14
00450139 call     qword ptr [rax + 0xc0]
0045013f mov      edi, 0x90
00450144 call     0xe6cfd0
00450149 mov      rcx, qword ptr [r14 + 0xc0]
00450150 mov      rsi, qword ptr [r14 + 0x1a0]
00450157 lea      rdx, [rip + 0xfc87da] @0x1418938 [0000000000000000]
0045015e jmp      0x450257
00450163 lea      rsi, [rip + 0xde8e56] @0x1238fc0 [0000000000000000]
0045016a lea      rdx, [rip + 0xe9718f] @0x12e7300 [0000000000000000]
00450171 xor      ecx, ecx
00450173 mov      rdi, rbx
00450176 call     0xe6d020
0045017b test     rax, rax
0045017e je       0x450272
00450184 lea      rdi, [rip + 0xfeedcd] @0x143ef58 [0000000000000000]
0045018b call     0xafa4b0
00450190 test     al, al
00450192 jne      0x4501b5
00450194 mov      rdi, qword ptr [r14 + 0x1a0]
0045019b mov      rax, qword ptr [rdi]
0045019e call     qword ptr [rax + 0xa0]
004501a4 test     eax, eax
004501a6 je       0x450238
004501ac cmp      eax, 3
004501af jg       0x450238
004501b5 mov      rdi, qword ptr [r14 + 0x1a0]
004501bc mov      esi, 2
004501c1 mov      rax, qword ptr [rdi]
004501c4 call     qword ptr [rax + 0x80]
004501ca mov      r15, rax
004501cd test     r15, r15
004501d0 je       0x45022c
004501d2 mov      dword ptr [rbp - 0x58], 0
004501d9 mov      rbx, qword ptr [r15 + 8]
004501dd cmp      rbx, qword ptr [r15 + 0x10]
004501e1 je       0x450217
004501e3 lea      r12, [rbp - 0x58]
004501e7 nop      word ptr [rax + rax]
004501f0 mov      rdi, qword ptr [r14 + 0x1a0]
004501f7 mov      rsi, qword ptr [rbx]
004501fa mov      rcx, r12
004501fd mov      rax, qword ptr [rdi]
00450200 mov      edx, dword ptr [rsi + 0x80]
00450206 call     qword ptr [rax + 0x30]
00450209 add      rbx, 8
0045020d cmp      rbx, qword ptr [r15 + 0x10]
00450211 jne      0x4501f0
00450213 mov      rbx, qword ptr [r15 + 8]
00450217 test     rbx, rbx
0045021a je       0x450224
0045021c mov      rdi, rbx
0045021f call     0xe6cfb0
00450224 mov      rdi, r15
00450227 call     0xe6cfb0
0045022c mov      rax, qword ptr [r14]
0045022f mov      rdi, r14
00450232 call     qword ptr [rax + 0xc8]
00450238 mov      edi, 0x90
0045023d call     0xe6cfd0
00450242 mov      rcx, qword ptr [r14 + 0xc0]
00450249 mov      rsi, qword ptr [r14 + 0x1a0]
00450250 lea      rdx, [rip + 0xfc8709] @0x1418960 [0000000000000000]
00450257 mov      rbx, rax
0045025a mov      rdi, rbx
0045025d call     0x44d8e0
00450262 mov      rax, qword ptr [r13]
00450266 cmp      rax, qword ptr [rbp - 0x30]
0045026a je       0x4502e4
0045026c call     0xe6d030
00450271 nop
00450272 mov      edi, 0x90
00450277 call     0xe6cfd0
0045027c mov      r15, qword ptr [r14 + 0x1a0]
00450283 mov      rbx, rax
00450286 mov      eax, 7
0045028b lea      r12, [rbp - 0x58]
0045028f lea      rsi, [rip + 0xa48966] @0xe98bfc [00006c0061006e00]
00450296 xor      edx, edx
00450298 vmovq    xmm0, rax
0045029d mov      rdi, r12
004502a0 vpslldq  xmm0, xmm0, 8
004502a5 vmovdqu  xmmword ptr [rbp - 0x40], xmm0
004502aa mov      word ptr [rbp - 0x50], 0
004502b0 call     0x67840
004502b5 mov      rcx, qword ptr [r14 + 0xc0]
004502bc mov      rdi, rbx
004502bf mov      rsi, r15
004502c2 mov      rdx, r12
004502c5 call     0x44d8e0
004502ca cmp      qword ptr [rbp - 0x38], 8
004502cf jb       0x4502da
004502d1 mov      rdi, qword ptr [rbp - 0x50]
004502d5 call     0xe6cfb0
004502da mov      rax, qword ptr [r13]
004502de cmp      rax, qword ptr [rbp - 0x30]
004502e2 jne      0x45026c
004502e4 mov      rax, rbx
004502e7 add      rsp, 0x38
004502eb pop      rbx
004502ec pop      r12
004502ee pop      r13
004502f0 pop      r14
004502f2 pop      r15
004502f4 pop      rbp
004502f5 ret
004502f6 nop
004502f7 nop
004502f8 nop
004502f9 nop
004502fa nop
004502fb nop
004502fc nop
004502fd nop
004502fe nop
004502ff nop

00afa480 mov      byte ptr [rdi + 0x8a0], sil
00afa487 ret
00afa488 nop
00afa489 nop
00afa48a nop
00afa48b nop
00afa48c nop
00afa48d nop
00afa48e nop
00afa48f nop

00afa490 mov      al, byte ptr [rdi + 0x8a0]
00afa496 ret
00afa497 nop
00afa498 nop
00afa499 nop
00afa49a nop
00afa49b nop
00afa49c nop
00afa49d nop
00afa49e nop
00afa49f nop

002054a0 push     rbp
002054a1 mov      rbp, rsp
002054a4 push     rbx
002054a5 push     rax
002054a6 mov      rbx, rdi
002054a9 lea      rdi, [rip + 0x1239aa8] @0x143ef58 [0000000000000000]
002054b0 call     0xafa490
002054b5 test     al, al
002054b7 je       0x2054cc
002054b9 mov      esi, 0xffffffff
002054be mov      rdi, rbx
002054c1 add      rsp, 8
002054c5 pop      rbx
002054c6 pop      rbp
002054c7 jmp      0x2051b0
002054cc add      rsp, 8
002054d0 pop      rbx
002054d1 pop      rbp
002054d2 ret
002054d3 nop
002054d4 nop
002054d5 nop
002054d6 nop
002054d7 nop
002054d8 nop
002054d9 nop
002054da nop
002054db nop
002054dc nop
002054dd nop
002054de nop
002054df nop
