002d6fe0 push     rbp
002d6fe1 mov      rbp, rsp
002d6fe4 push     r15
002d6fe6 push     r14
002d6fe8 push     r13
002d6fea push     r12
002d6fec push     rbx
002d6fed sub      rsp, 0xd8
002d6ff4 mov      r12, rdi
002d6ff7 mov      r13d, edx
002d6ffa mov      r15d, esi
002d6ffd mov      qword ptr [rbp - 0x48], rcx
002d7001 mov      rdi, qword ptr [r12 + 0x10]
002d7006 mov      dword ptr [rbp - 0x2c], r13d
002d700a mov      dword ptr [rbp - 0x64], r15d
002d700e mov      qword ptr [rbp - 0x50], r12
002d7012 call     0x3402a0
002d7017 mov      ebx, eax
002d7019 mov      edi, 0x800
002d701e lea      eax, [rbx + 1]
002d7021 mov      qword ptr [rbp - 0xc8], rbx
002d7028 mov      dword ptr [rbp - 0xbc], eax
002d702e call     0xe8c990
002d7033 mov      r14, rax
002d7036 xor      esi, esi
002d7038 mov      edx, 0x800
002d703d mov      rdi, r14
002d7040 call     0xe8cb20
002d7045 mov      edi, 0x800
002d704a call     0xe8c990
002d704f xor      esi, esi
002d7051 mov      edx, 0x800
002d7056 mov      rdi, rax
002d7059 mov      qword ptr [rbp - 0x40], rax
002d705d call     0xe8cb20
002d7062 mov      edi, 0x800
002d7067 call     0xe8c990
002d706c xor      esi, esi
002d706e mov      edx, 0x800
002d7073 mov      rdi, rax
002d7076 mov      qword ptr [rbp - 0x38], rax
002d707a call     0xe8cb20
002d707f vmovsd   xmm0, qword ptr [rip + 0xc08af9] @0xedfb80 [000000000000a03f]
002d7087 mov      rdi, qword ptr [r12 + 0x68]
002d708c vmovsd   xmm2, qword ptr [rip + 0xc08af4] @0xedfb88 [000000000000f03f]
002d7094 shl      r15d, 4
002d7098 shl      r13d, 4
002d709c mov      edx, 0x100
002d70a1 xor      r9d, r9d
002d70a4 mov      rsi, r14
002d70a7 mov      dword ptr [rsp + 0x10], 1
002d70af mov      dword ptr [rsp + 8], 0x10
002d70b7 mov      dword ptr [rsp], 0x10
002d70be mov      ecx, r15d
002d70c1 mov      r8d, r13d
002d70c4 vmovaps  xmm1, xmm0
002d70c8 call     0x45e8b0
002d70cd vmovsd   xmm0, qword ptr [rip + 0xc08aab] @0xedfb80 [000000000000a03f]
002d70d5 mov      rdi, qword ptr [r12 + 0x68]
002d70da mov      rsi, qword ptr [rbp - 0x40]
002d70de vmovsd   xmm1, qword ptr [rip + 0xc08aa2] @0xedfb88 [000000000000f03f]
002d70e6 mov      r14, rax
002d70e9 mov      edx, 0x100
002d70ee mov      r8d, 0x6d
002d70f4 mov      ecx, r15d
002d70f7 mov      r9d, r13d
002d70fa mov      dword ptr [rsp + 0x10], 0x10
002d7102 mov      dword ptr [rsp + 8], 1
002d710a mov      dword ptr [rsp], 0x10
002d7111 mov      qword ptr [rbp - 0xb0], r14
002d7118 vmovaps  xmm2, xmm0
002d711c call     0x45e8b0
002d7121 vmovsd   xmm0, qword ptr [rip + 0xc08a67] @0xedfb90 [000000000000b03f]
002d7129 mov      rdi, qword ptr [r12 + 0x70]
002d712e mov      rsi, qword ptr [rbp - 0x38]
002d7132 mov      edx, 0x100
002d7137 xor      r9d, r9d
002d713a mov      r8d, r13d
002d713d mov      ecx, r15d
002d7140 mov      dword ptr [rsp + 0x10], 1
002d7148 mov      dword ptr [rsp + 8], 0x10
002d7150 mov      qword ptr [rbp - 0xa8], rax
002d7157 mov      dword ptr [rsp], 0x10
002d715e vmovaps  xmm1, xmm0
002d7162 vmovaps  xmm2, xmm0
002d7166 call     0x45e8b0
002d716b mov      r15, rax
002d716e lea      eax, [rbx - 3]
002d7171 lea      r12, [r12 + 0x20]
002d7176 xor      ecx, ecx
002d7178 mov      dword ptr [rbp - 0xcc], eax
002d717e lea      eax, [rbx + 2]
002d7181 mov      qword ptr [rbp - 0xb8], r15
002d7188 mov      qword ptr [rbp - 0x38], r12
002d718c mov      dword ptr [rbp - 0xd4], eax
002d7192 mov      eax, 0x7f
002d7197 nop      word ptr [rax + rax]
002d71a0 mov      rdx, rcx
002d71a3 mov      dword ptr [rbp - 0xd0], eax
002d71a9 mov      qword ptr [rbp - 0x60], rcx
002d71ad shl      rdx, 4
002d71b1 mov      qword ptr [rbp - 0x98], rdx
002d71b8 xor      edx, edx
002d71ba nop      word ptr [rax + rax]
002d71c0 mov      rbx, rdx
002d71c3 mov      rdi, r12
002d71c6 mov      qword ptr [rbp - 0x58], rdx
002d71ca mov      dword ptr [rbp - 0x68], eax
002d71cd mov      r13, rdx
002d71d0 shl      rbx, 4
002d71d4 add      rbx, rcx
002d71d7 vmovsd   xmm0, qword ptr [r14 + rbx*8]
002d71dd mov      r14d, eax
002d71e0 vmovsd   qword ptr [rbp - 0x40], xmm0
002d71e5 call     0x49a650
002d71ea vmovsd   xmm1, qword ptr [rip + 0xc089a6] @0xedfb98 [9a9999999999c93f]
002d71f2 mov      rax, qword ptr [rbp - 0xa8]
002d71f9 mov      rdi, r12
002d71fc vmulsd   xmm0, xmm0, xmm1
002d7200 vaddsd   xmm0, xmm0, qword ptr [rbp - 0x40]
002d7205 vmovsd   qword ptr [rbp - 0x88], xmm0
002d720d vmovsd   xmm0, qword ptr [rax + rbx*8]
002d7212 vmovsd   qword ptr [rbp - 0x40], xmm0
002d7217 call     0x49a650
002d721c vmulsd   xmm0, xmm0, qword ptr [rip + 0xc08974] @0xedfb98 [9a9999999999c93f]
002d7224 mov      rdi, r12
002d7227 vaddsd   xmm0, xmm0, qword ptr [rbp - 0x40]
002d722c vmovsd   qword ptr [rbp - 0x90], xmm0
002d7234 vmovsd   xmm0, qword ptr [rip + 0xc08964] @0xedfba0 [555555555555d53f]
002d723c vmulsd   xmm0, xmm0, qword ptr [r15 + rbx*8]
002d7242 vaddsd   xmm0, xmm0, qword ptr [rip + 0xc0895e] @0xedfba8 [0000000000000840]
002d724a vmovsd   qword ptr [rbp - 0x40], xmm0
002d724f call     0x49a650
002d7254 vmulsd   xmm0, xmm0, qword ptr [rip + 0xc08954] @0xedfbb0 [000000000000d03f]
002d725c lea      rcx, [rip + 0xf34485] @0x120b6e8
002d7263 vaddsd   xmm0, xmm0, qword ptr [rbp - 0x40]
002d7268 mov      rbx, rcx
002d726b mov      rdi, qword ptr [rbx]
002d726e vcvttsd2si eax, xmm0
002d7272 mov      dword ptr [rbp - 0x74], eax
002d7275 call     0x55c310
002d727a mov      rdi, qword ptr [rbx]
002d727d mov      qword ptr [rbp - 0x80], rax
002d7281 call     0x55c310
002d7286 mov      qword ptr [rbp - 0x70], rax
002d728a mov      rax, qword ptr [rbp - 0x98]
002d7291 mov      r12d, 0xffffffff
002d7297 mov      r15d, 0x80
002d729d lea      rax, [r13 + rax]
002d72a2 shl      rax, 7
002d72a6 mov      qword ptr [rbp - 0xa0], rax
002d72ad jmp      0x2d7470
002d72b2 mov      r12d, 0xffffffff
002d72b8 jmp      0x2d76fe
002d72bd mov      r12d, 0xffffffff
002d72c3 jmp      0x2d76fe
002d72c8 cmp      dword ptr [rbp - 0x74], 0
002d72cc jle      0x2d73ba
002d72d2 cmp      r15d, dword ptr [rbp - 0xcc]
002d72d9 jl       0x2d73e1
002d72df mov      r13, qword ptr [rbp - 0x80]
002d72e3 cmp      r15d, dword ptr [rbp - 0xd4]
002d72ea jg       0x2d73e5
002d72f0 mov      rdi, rax
002d72f3 call     0x55c310
002d72f8 lea      rbx, [rip + 0xf343e9] @0x120b6e8
002d72ff mov      r13, rax
002d7302 mov      rdi, qword ptr [rbx]
002d7305 call     0x55c310
002d730a vmovsd   xmm0, qword ptr [rbp - 0x90]
002d7312 vucomisd xmm0, qword ptr [rip + 0xc0889e] @0xedfbb8 [0000000000000000]
002d731a jbe      0x2d7336
002d731c lea      rax, [rip + 0xf34115] @0x120b438
002d7323 mov      rdi, qword ptr [rax]
002d7326 call     0x55c310
002d732b mov      rdi, qword ptr [rbx]
002d732e mov      r13, rax
002d7331 call     0x55c310
002d7336 vmovsd   xmm0, qword ptr [rbp - 0x88]
002d733e mov      qword ptr [rbp - 0x70], rax
002d7342 vucomisd xmm0, qword ptr [rip + 0xc0886e] @0xedfbb8 [0000000000000000]
002d734a jbe      0x2d73e5
002d7350 lea      rax, [rip + 0xf34399] @0x120b6f0
002d7357 mov      rbx, rax
002d735a mov      rdi, qword ptr [rbx]
002d735d call     0x55c310
002d7362 mov      rdi, qword ptr [rbx]
002d7365 mov      r13, rax
002d7368 call     0x55c310
002d736d mov      rdi, qword ptr [rbp - 0x38]
002d7371 mov      esi, 0x10
002d7376 mov      qword ptr [rbp - 0x70], rax
002d737a call     0x49a830
002d737f test     eax, eax
002d7381 jne      0x2d73e5
002d7383 mov      rbx, qword ptr [rbp - 0x40]
002d7387 lea      rcx, [rip + 0xf3445a] @0x120b7e8
002d738e mov      eax, 0x7f
002d7393 cmp      ebx, 0x7f
002d7396 mov      rdi, qword ptr [rcx]
002d7399 cmovg    ebx, eax
002d739c mov      rax, qword ptr [rbp - 0xa0]
002d73a3 add      ebx, eax
002d73a5 call     0x55c310
002d73aa mov      rdi, qword ptr [rbp - 0x48]
002d73ae mov      esi, ebx
002d73b0 mov      rdx, rax
002d73b3 call     0x91000
002d73b8 jmp      0x2d73e5
002d73ba lea      rax, [rip + 0xf3400f] @0x120b3d0
002d73c1 mov      rdi, qword ptr [rax]
002d73c4 call     0x55c310
002d73c9 lea      rcx, [rip + 0xf34318] @0x120b6e8
002d73d0 mov      r13, rax
002d73d3 mov      rdi, qword ptr [rcx]
002d73d6 call     0x55c310
002d73db mov      qword ptr [rbp - 0x70], rax
002d73df jmp      0x2d73e5
002d73e1 mov      r13, qword ptr [rbp - 0x80]
002d73e5 cmp      r15d, dword ptr [rbp - 0xbc]
002d73ec jge      0x2d741a
002d73ee test     r13, r13
002d73f1 je       0x2d7408
002d73f3 mov      rax, qword ptr [r13]
002d73f7 mov      rdi, r13
002d73fa call     qword ptr [rax]
002d73fc lea      rcx, [rip + 0xf7157d] @0x1248980
002d7403 cmp      rax, qword ptr [rcx]
002d7406 jne      0x2d741a
002d7408 lea      rax, [rip + 0xf34019] @0x120b428
002d740f mov      rdi, qword ptr [rax]
002d7412 call     0x55c310
002d7417 mov      r13, rax
002d741a vmovsd   xmm0, qword ptr [rbp - 0x88]
002d7422 vucomisd xmm0, qword ptr [rip + 0xc0878e] @0xedfbb8 [0000000000000000]
002d742a ja       0x2d7449
002d742c mov      rax, qword ptr [rbp - 0xc8]
002d7433 cmp      r15d, eax
002d7436 jge      0x2d7449
002d7438 mov      rdi, qword ptr [rbp - 0x48]
002d743c mov      rdx, qword ptr [rbp - 0x70]
002d7440 mov      qword ptr [rbp - 0x80], r13
002d7444 mov      esi, r14d
002d7447 jmp      0x2d7457
002d7449 mov      rdi, qword ptr [rbp - 0x48]
002d744d mov      esi, r14d
002d7450 mov      rdx, r13
002d7453 mov      qword ptr [rbp - 0x80], r13
002d7457 call     0x91000
002d745c mov      r12d, dword ptr [rbp - 0x74]
002d7460 jmp      0x2d76fe
002d7465 nop      word ptr cs:[rax + rax]
002d7470 mov      rbx, qword ptr [rbp - 0x50]
002d7474 mov      eax, r15d
002d7477 mov      r15d, dword ptr [rbp - 0x64]
002d747b mov      qword ptr [rbp - 0x40], rax
002d747f mov      eax, dword ptr [rbx + 0xc]
002d7482 mov      ecx, eax
002d7484 shr      ecx, 0x1f
002d7487 add      ecx, eax
002d7489 sar      ecx, 1
002d748b neg      ecx
002d748d cmp      ecx, r15d
002d7490 jge      0x2d74a0
002d7492 xor      r13d, r13d
002d7495 jmp      0x2d7500
002d7497 nop      word ptr [rax + rax]
002d74a0 mov      rdi, qword ptr [rbp - 0x38]
002d74a4 mov      esi, 4
002d74a9 call     0x49a830
002d74ae mov      rcx, qword ptr [rbp - 0x60]
002d74b2 cmp      ecx, eax
002d74b4 jle      0x2d74c9
002d74b6 mov      eax, dword ptr [rbx + 0xc]
002d74b9 mov      ecx, eax
002d74bb shr      ecx, 0x1f
002d74be add      ecx, eax
002d74c0 sar      ecx, 1
002d74c2 neg      ecx
002d74c4 cmp      ecx, r15d
002d74c7 jle      0x2d74ef
002d74c9 lea      rax, [rip + 0xf33f38] @0x120b408
002d74d0 mov      rdi, qword ptr [rax]
002d74d3 call     0x55c310
002d74d8 mov      rdi, qword ptr [rbp - 0x48]
002d74dc mov      esi, r14d
002d74df mov      rdx, rax
002d74e2 call     0x91000
002d74e7 mov      eax, dword ptr [rbx + 0xc]
002d74ea mov      r13b, 1
002d74ed jmp      0x2d7500
002d74ef xor      r13d, r13d
002d74f2 nop      word ptr cs:[rax + rax]
002d7500 mov      ecx, eax
002d7502 shr      ecx, 0x1f
002d7505 add      ecx, eax
002d7507 sar      ecx, 1
002d7509 neg      ecx
002d750b cmp      ecx, dword ptr [rbp - 0x2c]
002d750e jl       0x2d755d
002d7510 mov      rdi, qword ptr [rbp - 0x38]
002d7514 mov      esi, 4
002d7519 call     0x49a830
002d751e mov      rcx, qword ptr [rbp - 0x58]
002d7522 cmp      ecx, eax
002d7524 jle      0x2d7539
002d7526 mov      eax, dword ptr [rbx + 0xc]
002d7529 mov      ecx, eax
002d752b shr      ecx, 0x1f
002d752e add      ecx, eax
002d7530 sar      ecx, 1
002d7532 neg      ecx
002d7534 cmp      ecx, dword ptr [rbp - 0x2c]
002d7537 jle      0x2d755d
002d7539 lea      rax, [rip + 0xf33ec8] @0x120b408
002d7540 mov      rdi, qword ptr [rax]
002d7543 call     0x55c310
002d7548 mov      rdi, qword ptr [rbp - 0x48]
002d754c mov      esi, r14d
002d754f mov      rdx, rax
002d7552 call     0x91000
002d7557 mov      eax, dword ptr [rbx + 0xc]
002d755a mov      r13b, 1
002d755d mov      ecx, eax
002d755f shr      ecx, 0x1f
002d7562 add      ecx, eax
002d7564 sar      ecx, 1
002d7566 dec      ecx
002d7568 cmp      ecx, r15d
002d756b jg       0x2d75bb
002d756d mov      rdi, qword ptr [rbp - 0x38]
002d7571 mov      esi, 4
002d7576 call     0x49a830
002d757b mov      rcx, qword ptr [rbp - 0x60]
002d757f add      ecx, eax
002d7581 cmp      ecx, 0xe
002d7584 jg       0x2d7597
002d7586 mov      eax, dword ptr [rbx + 0xc]
002d7589 mov      ecx, eax
002d758b shr      ecx, 0x1f
002d758e add      ecx, eax
002d7590 sar      ecx, 1
002d7592 cmp      ecx, r15d
002d7595 jge      0x2d75bb
002d7597 lea      rax, [rip + 0xf33e6a] @0x120b408
002d759e mov      rdi, qword ptr [rax]
002d75a1 call     0x55c310
002d75a6 mov      rdi, qword ptr [rbp - 0x48]
002d75aa mov      esi, r14d
002d75ad mov      rdx, rax
002d75b0 call     0x91000
002d75b5 mov      eax, dword ptr [rbx + 0xc]
002d75b8 mov      r13b, 1
002d75bb mov      edx, eax
002d75bd mov      rcx, qword ptr [rbp - 0x40]
002d75c1 shr      edx, 0x1f
002d75c4 add      edx, eax
002d75c6 sar      edx, 1
002d75c8 dec      edx
002d75ca cmp      edx, dword ptr [rbp - 0x2c]
002d75cd lea      r15d, [rcx - 1]
002d75d1 jg       0x2d7610
002d75d3 mov      rdi, qword ptr [rbp - 0x38]
002d75d7 mov      esi, 4
002d75dc call     0x49a830
002d75e1 mov      rcx, qword ptr [rbp - 0x58]
002d75e5 add      ecx, eax
002d75e7 cmp      ecx, 0xe
002d75ea jg       0x2d76e0
002d75f0 mov      rax, qword ptr [rbp - 0x50]
002d75f4 mov      eax, dword ptr [rax + 0xc]
002d75f7 mov      ecx, eax
002d75f9 shr      ecx, 0x1f
002d75fc add      ecx, eax
002d75fe sar      ecx, 1
002d7600 cmp      ecx, dword ptr [rbp - 0x2c]
002d7603 jl       0x2d76e0
002d7609 nop      dword ptr [rax]
002d7610 test     r13b, r13b
002d7613 jne      0x2d76fe
002d7619 mov      rbx, qword ptr [rbp - 0x38]
002d761d mov      esi, 5
002d7622 mov      rdi, rbx
002d7625 call     0x49a830
002d762a mov      ecx, 0x7f
002d762f sub      ecx, eax
002d7631 cmp      r15d, ecx
002d7634 jge      0x2d76e0
002d763a mov      esi, 5
002d763f mov      rdi, rbx
002d7642 call     0x49a830
002d7647 cmp      r15d, eax
002d764a jle      0x2d76e0
002d7650 mov      rdi, qword ptr [rbp - 0x48]
002d7654 mov      esi, r14d
002d7657 call     0x90f30
002d765c mov      r13, rax
002d765f mov      rax, qword ptr [r13]
002d7663 mov      rdi, r13
002d7666 call     qword ptr [rax + 0x158]
002d766c test     rax, rax
002d766f je       0x2d72b2
002d7675 mov      rax, qword ptr [r13]
002d7679 mov      rdi, r13
002d767c call     qword ptr [rax + 0x158]
002d7682 lea      rcx, [rip + 0xf712f7] @0x1248980
002d7689 mov      rax, qword ptr [rax + 0x78]
002d768d cmp      rax, qword ptr [rcx]
002d7690 je       0x2d72bd
002d7696 mov      rax, qword ptr [r13]
002d769a mov      rdi, r13
002d769d call     qword ptr [rax + 0x158]
002d76a3 lea      rcx, [rip + 0xf3403e] @0x120b6e8
002d76aa cmp      rax, qword ptr [rcx]
002d76ad jne      0x2d76fe
002d76af cmp      r12d, -1
002d76b3 je       0x2d72c8
002d76b9 test     r12d, r12d
002d76bc jle      0x2d76fe
002d76be mov      rsi, qword ptr [rbp - 0x58]
002d76c2 mov      rcx, qword ptr [rbp - 0x60]
002d76c6 mov      rdi, qword ptr [rbp - 0x48]
002d76ca mov      r8, qword ptr [rbp - 0x70]
002d76ce mov      edx, r15d
002d76d1 dec      r12d
002d76d4 call     0x90f60
002d76d9 jmp      0x2d76fe
002d76db nop      dword ptr [rax + rax]
002d76e0 lea      rax, [rip + 0xf33d21] @0x120b408
002d76e7 mov      rdi, qword ptr [rax]
002d76ea call     0x55c310
002d76ef mov      rdi, qword ptr [rbp - 0x48]
002d76f3 mov      esi, r14d
002d76f6 mov      rdx, rax
002d76f9 call     0x91000
002d76fe dec      r14d
002d7701 test     r15d, r15d
002d7704 jg       0x2d7470
002d770a mov      rdx, qword ptr [rbp - 0x58]
002d770e mov      eax, dword ptr [rbp - 0x68]
002d7711 mov      rcx, qword ptr [rbp - 0x60]
002d7715 mov      r14, qword ptr [rbp - 0xb0]
002d771c mov      r15, qword ptr [rbp - 0xb8]
002d7723 mov      r12, qword ptr [rbp - 0x38]
002d7727 inc      rdx
002d772a sub      eax, -0x80
002d772d cmp      rdx, 0x10
002d7731 jne      0x2d71c0
002d7737 mov      eax, dword ptr [rbp - 0xd0]
002d773d inc      rcx
002d7740 add      eax, 0x800
002d7745 cmp      rcx, 0x10
002d7749 jne      0x2d71a0
002d774f test     r14, r14
002d7752 je       0x2d775c
002d7754 mov      rdi, r14
002d7757 call     0xe8c9a0
002d775c mov      rdi, qword ptr [rbp - 0xa8]
002d7763 test     rdi, rdi
002d7766 je       0x2d776d
002d7768 call     0xe8c9a0
002d776d test     r15, r15
002d7770 je       0x2d778b
002d7772 mov      rdi, r15
002d7775 add      rsp, 0xd8
002d777c pop      rbx
002d777d pop      r12
002d777f pop      r13
002d7781 pop      r14
002d7783 pop      r15
002d7785 pop      rbp
002d7786 jmp      0xe8c9a0
002d778b add      rsp, 0xd8
002d7792 pop      rbx
002d7793 pop      r12
002d7795 pop      r13
002d7797 pop      r14
002d7799 pop      r15
002d779b pop      rbp
002d779c ret      
002d779d nop      dword ptr [rax]

