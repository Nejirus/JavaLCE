00117c60 mov      esi, dword ptr [rdi]
00117c62 mov      ecx, dword ptr [rdi + 4]
00117c65 movabs   rax, 0xcbf29ce484222325
00117c6f mov      edx, esi
00117c71 mov      edi, esi
00117c73 mov      r11d, esi
00117c76 movzx    esi, sil
00117c7a mov      r10d, ecx
00117c7d mov      r9d, ecx
00117c80 mov      r8d, ecx
00117c83 movzx    ecx, cl
00117c86 xor      rax, rsi
00117c89 movabs   rsi, 0x100000001b3
00117c93 shr      edx, 8
00117c96 shr      edi, 0x10
00117c99 shr      r11d, 0x18
00117c9d shr      r10d, 8
00117ca1 shr      r9d, 0x10
00117ca5 shr      r8d, 0x18
00117ca9 imul     rax, rsi
00117cad movzx    edx, dl
00117cb0 xor      rdx, rax
00117cb3 movzx    eax, dil
00117cb7 imul     rdx, rsi
00117cbb xor      rax, rdx
00117cbe imul     rax, rsi
00117cc2 xor      rax, r11
00117cc5 imul     rax, rsi
00117cc9 xor      rcx, rax
00117ccc movzx    eax, r10b
00117cd0 imul     rcx, rsi
00117cd4 xor      rax, rcx
00117cd7 movzx    ecx, r9b
00117cdb imul     rax, rsi
00117cdf xor      rcx, rax
00117ce2 imul     rcx, rsi
00117ce6 xor      rcx, r8
00117ce9 imul     rcx, rsi
00117ced mov      rax, rcx
00117cf0 shr      rax, 0x20
00117cf4 xor      rax, rcx
00117cf7 ret      
00117cf8 nop      dword ptr [rax + rax]
00117d00 jrcxz    0x117d7b
00117d02 add      eax, 0xf3c501c8
00117d07 pop      rax
00117d08 rol      bl, 0x66
00117d0b nop      dword ptr [rax + rax]

00117e80 mov      eax, dword ptr [rdi]
00117e82 cmp      eax, dword ptr [rsi]
00117e84 jne      0x117e90
00117e86 mov      eax, dword ptr [rdi + 4]
00117e89 cmp      eax, dword ptr [rsi + 4]
00117e8c sete     al
00117e8f ret      
00117e90 xor      eax, eax
00117e92 ret      
00117e93 nop      word ptr cs:[rax + rax]
00117ea0 pop      rbp
00117ea1 jmp      0x117ea6
00117ea6 nop      word ptr cs:[rax + rax]
00117eb0 add      byte ptr [rsi + 0x66], ah
00117eb3 nop      word ptr cs:[rax + rax]

00c39a90 push     rbp
00c39a91 mov      rbp, rsp
00c39a94 push     r15
00c39a96 push     r14
00c39a98 push     r13
00c39a9a push     r12
00c39a9c push     rbx
00c39a9d sub      rsp, 0x98
00c39aa4 mov      r10, qword ptr [rip + 0x5be5d5] @0x11f8080
00c39aab mov      rbx, rsi
00c39aae lea      r8, [rbp + 0x28]
00c39ab2 mov      rax, qword ptr [r10]
00c39ab5 mov      qword ptr [rbp - 0x30], rax
00c39ab9 mov      r13, qword ptr [rbp + 0x38]
00c39abd mov      rax, qword ptr [rbp + 0x20]
00c39ac1 mov      rsi, qword ptr [r13]
00c39ac5 cmp      rax, rsi
00c39ac8 je       0xc39af7
00c39aca mov      rcx, qword ptr [r13 + 8]
00c39ace mov      qword ptr [rcx], rsi
00c39ad1 mov      rcx, qword ptr [rsi + 8]
00c39ad5 mov      qword ptr [rcx], rax
00c39ad8 mov      rcx, qword ptr [rax + 8]
00c39adc mov      qword ptr [rcx], r13
00c39adf mov      rcx, qword ptr [rsi + 8]
00c39ae3 mov      r9, qword ptr [rax + 8]
00c39ae7 mov      qword ptr [rax + 8], rcx
00c39aeb mov      rcx, qword ptr [r13 + 8]
00c39aef mov      qword ptr [rsi + 8], rcx
00c39af3 mov      qword ptr [r13 + 8], r9
00c39af7 vmovups  xmm0, xmmword ptr [r8]
00c39afc lea      rsi, [rdx + rdx*2]
00c39b00 lea      rdx, [rdx + rdx]
00c39b04 shl      rsi, 4
00c39b08 vmovaps  xmmword ptr [rbp - 0x50], xmm0
00c39b0d mov      rcx, qword ptr [rbx + 0x20]
00c39b11 lea      r9, [rcx + rsi]
00c39b15 lea      r8, [rcx + rsi + 0x10]
00c39b1a mov      rsi, qword ptr [rcx + rsi + 0x10]
00c39b1f cmp      rsi, qword ptr [rbx + 8]
00c39b23 je       0xc39b52
00c39b25 cmp      rsi, rax
00c39b28 je       0xc39b7c
00c39b2a or       rdx, 1
00c39b2e lea      rax, [rdx + rdx*2]
00c39b32 mov      rdx, qword ptr [rcx + rax*8 + 0x10]
00c39b37 mov      rdx, qword ptr [rdx]
00c39b3a mov      qword ptr [rcx + rax*8 + 0x10], rdx
00c39b3f cmp      rdx, r13
00c39b42 je       0xc39b89
00c39b44 mov      rdx, qword ptr [rdx + 8]
00c39b48 lea      rax, [rcx + rax*8 + 0x10]
00c39b4d mov      qword ptr [rax], rdx
00c39b50 jmp      0xc39b89
00c39b52 vmovaps  xmm0, xmmword ptr [rbp - 0x50]
00c39b57 or       rdx, 1
00c39b5b lea      rcx, [rdx + rdx*2]
00c39b5f vmovups  xmmword ptr [r9], xmm0
00c39b64 mov      qword ptr [r8], r13
00c39b67 mov      rax, qword ptr [rbx + 0x20]
00c39b6b vmovaps  xmm0, xmmword ptr [rbp - 0x50]
00c39b70 vmovups  xmmword ptr [rax + rcx*8], xmm0
00c39b75 mov      qword ptr [rax + rcx*8 + 0x10], r13
00c39b7a jmp      0xc39b89
00c39b7c vmovaps  xmm0, xmmword ptr [rbp - 0x50]
00c39b81 vmovups  xmmword ptr [r9], xmm0
00c39b86 mov      qword ptr [r8], r13
00c39b89 mov      rax, qword ptr [rbx + 0x10]
00c39b8d mov      r15, qword ptr [rbx + 0x40]
00c39b91 test     rax, rax
00c39b94 js       0xc39ba1
00c39b96 vxorps   xmm0, xmm0, xmm0
00c39b9a vcvtsi2ss xmm0, xmm0, rax
00c39b9f jmp      0xc39bbb
00c39ba1 mov      rcx, rax
00c39ba4 and      rax, 1
00c39ba8 shr      rcx, 1
00c39bab or       rax, rcx
00c39bae vxorps   xmm0, xmm0, xmm0
00c39bb2 vcvtsi2ss xmm0, xmm0, rax
00c39bb7 vaddss   xmm0, xmm0, xmm0
00c39bbb test     r15, r15
00c39bbe js       0xc39bc7
00c39bc0 vcvtsi2ss xmm1, xmm0, r15
00c39bc5 jmp      0xc39be0
00c39bc7 mov      rax, r15
00c39bca mov      rcx, r15
00c39bcd shr      rax, 1
00c39bd0 and      rcx, 1
00c39bd4 or       rcx, rax
00c39bd7 vcvtsi2ss xmm1, xmm0, rcx
00c39bdc vaddss   xmm1, xmm1, xmm1
00c39be0 vdivss   xmm0, xmm0, xmm1
00c39be4 vucomiss xmm0, dword ptr [rbx + 0x48]
00c39be9 jbe      0xc39ccd
00c39bef cmp      r15, 0x1ff
00c39bf6 ja       0xc39c05
00c39bf8 mov      qword ptr [rbp - 0xa0], rdi
00c39bff shl      r15, 3
00c39c03 jmp      0xc39c1f
00c39c05 movabs   rax, 0x555555555555555
00c39c0f mov      qword ptr [rbp - 0xa0], rdi
00c39c16 cmp      r15, rax
00c39c19 setb     cl
00c39c1c shl      r15, cl
00c39c1f mov      rax, qword ptr [rbx + 8]
00c39c23 lea      rsi, [rbx + 0x18]
00c39c27 lea      rdx, [r15 + r15]
00c39c2b lea      rdi, [rbp - 0x88]
00c39c32 lea      rcx, [rbp - 0x70]
00c39c36 mov      qword ptr [rbp - 0x60], rax
00c39c3a mov      rax, qword ptr [rbx + 0x20]
00c39c3e mov      qword ptr [rbx + 0x28], rax
00c39c42 mov      qword ptr [rbp - 0x40], rax
00c39c46 mov      rax, qword ptr [rbp - 0x40]
00c39c4a mov      qword ptr [rsp + 0x10], rax
00c39c4f vmovups  xmm0, xmmword ptr [rbp - 0x50]
00c39c54 vmovups  xmmword ptr [rsp], xmm0
00c39c59 call     0xc39d10
00c39c5e lea      rax, [r15 - 1]
00c39c62 mov      qword ptr [rbx + 0x38], rax
00c39c66 mov      qword ptr [rbx + 0x40], r15
00c39c6a mov      rax, qword ptr [rbx + 8]
00c39c6e mov      r14, qword ptr [rax]
00c39c71 cmp      r14, rax
00c39c74 je       0xc39cbf
00c39c76 mov      r12, qword ptr [rax + 8]
00c39c7a lea      r15, [rbp - 0x50]
00c39c7e jmp      0xc39c87
00c39c80 mov      rax, qword ptr [rbx + 8]
00c39c84 mov      r14, qword ptr [rax]
00c39c87 vmovups  xmm0, xmmword ptr [rbp - 0x88]
00c39c8f lea      rdx, [r14 + 0x10]
00c39c93 mov      rdi, r15
00c39c96 mov      rsi, rbx
00c39c99 vmovaps  xmmword ptr [rbp - 0x70], xmm0
00c39c9e mov      qword ptr [rbp - 0x60], r14
00c39ca2 mov      rax, qword ptr [rbp - 0x60]
00c39ca6 mov      qword ptr [rsp + 0x10], rax
00c39cab vmovaps  xmm0, xmmword ptr [rbp - 0x70]
00c39cb0 vmovups  xmmword ptr [rsp], xmm0
00c39cb5 call     0xc398b0
00c39cba cmp      r14, r12
00c39cbd jne      0xc39c80
00c39cbf mov      rdi, qword ptr [rbp - 0xa0]
00c39cc6 mov      r10, qword ptr [rip + 0x5be3b3] @0x11f8080
00c39ccd vmovups  xmm0, xmmword ptr [rbp - 0x98]
00c39cd5 vmovups  xmmword ptr [rdi], xmm0
00c39cd9 mov      qword ptr [rdi + 0x10], r13
00c39cdd mov      byte ptr [rdi + 0x18], 1
00c39ce1 mov      rax, qword ptr [r10]
00c39ce4 cmp      rax, qword ptr [rbp - 0x30]
00c39ce8 jne      0xc39cff
00c39cea mov      rax, rdi
00c39ced add      rsp, 0x98
00c39cf4 pop      rbx
00c39cf5 pop      r12
00c39cf7 pop      r13
00c39cf9 pop      r14
00c39cfb pop      r15
00c39cfd pop      rbp
00c39cfe ret      
00c39cff call     0xe8ca50
00c39d04 nop      
00c39d05 nop      
00c39d06 nop      
00c39d07 nop      
00c39d08 nop      
00c39d09 nop      
00c39d0a nop      
00c39d0b nop      
00c39d0c nop      
00c39d0d nop      
00c39d0e nop      
00c39d0f nop      

