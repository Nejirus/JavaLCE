006b5b20 call     0xe8c980
006b5b25 mov      r14, rax
006b5b28 test     r14, r14
006b5b2b je       0x6b5bba
006b5b31 cmp      qword ptr [rbx + 0x20], 0x10
006b5b36 jb       0x6b5b41
006b5b38 mov      rdi, qword ptr [rbx + 8]
006b5b3c call     0xe8c9b0
006b5b41 mov      qword ptr [rbx + 8], r14
006b5b45 mov      qword ptr [rbx + 0x20], 0x1f
006b5b4d mov      byte ptr [r14], 0
006b5b51 cmp      qword ptr [rbx + 0x20], 0xf
006b5b56 jbe      0x6b5b5e
006b5b58 mov      rax, qword ptr [rbx + 8]
006b5b5c jmp      0x6b5b62
006b5b5e lea      rax, [rbx + 8]
006b5b62 vmovups  xmm0, xmmword ptr [rip + 0x863af6] @0xf19660 [464a5f48746d6c54]
006b5b6a movabs   rcx, 0x656772614c6c656e
006b5b74 mov      qword ptr [rax + 0xd], rcx
006b5b78 vmovups  xmmword ptr [rax], xmm0
006b5b7c mov      rax, qword ptr [rbx + 0x20]
006b5b80 mov      qword ptr [rbx + 0x18], 0x15
006b5b88 cmp      rax, 0xf
006b5b8c jbe      0x6b5b94
006b5b8e mov      rbx, qword ptr [rbx + 8]
006b5b92 jmp      0x6b5b98
006b5b94 add      rbx, 8
006b5b98 lea      rdi, [rip + 0x69f241] @0xd54de0 [554889e553504889]
006b5b9f lea      rsi, [rip + 0xbd1102] @0x1286ca8
006b5ba6 lea      rdx, [rip + 0xb4cbc3] @0x1202770
006b5bad mov      byte ptr [rbx + 0x15], 0
006b5bb1 pop      rbx
006b5bb2 pop      r14
006b5bb4 pop      rbp
006b5bb5 jmp      0xe8c9d0
006b5bba call     0xe8ca20
006b5bbf ud2      
006b5bc1 nop      
006b5bc2 nop      
006b5bc3 nop      
006b5bc4 nop      
006b5bc5 nop      
006b5bc6 nop      
006b5bc7 nop      
006b5bc8 nop      
006b5bc9 nop      
006b5bca nop      
006b5bcb nop      
006b5bcc nop      
006b5bcd nop      
006b5bce nop      
006b5bcf nop      

006b5c20 push     rbp
006b5c21 mov      rbp, rsp
006b5c24 push     rbx
006b5c25 push     rax
006b5c26 lea      rax, [rip + 0xaef533] @0x11a5160
006b5c2d mov      rbx, rdi
006b5c30 add      rax, 0x10
006b5c34 mov      qword ptr [rbx], rax
006b5c37 mov      rdi, qword ptr [rbx + 0x210]
006b5c3e test     rdi, rdi
006b5c41 je       0x6b5c6d
006b5c43 call     0x619b90
006b5c48 test     rax, rax
006b5c4b je       0x6b5c6d
006b5c4d mov      rdi, qword ptr [rbx + 0x210]
006b5c54 call     0x619b90
006b5c59 mov      rsi, qword ptr [rbx + 0x210]
006b5c60 mov      edx, 1
006b5c65 mov      rdi, rax
006b5c68 call     0x619bb0
006b5c6d mov      dword ptr [rbx + 0x20c], 0x14
006b5c77 mov      rdi, rbx
006b5c7a add      rsp, 8
006b5c7e pop      rbx
006b5c7f pop      rbp
006b5c80 jmp      0x6b3680
006b5c85 nop      word ptr cs:[rax + rax]

00d5c860 push     rbp
00d5c861 mov      rbp, rsp
00d5c864 push     r15
00d5c866 push     r14
00d5c868 push     r12
00d5c86a push     rbx
00d5c86b sub      rsp, 0x60
00d5c86f mov      r12, qword ptr [rip + 0x49b80a] @0x11f8080
00d5c876 mov      rbx, rdi
00d5c879 lea      rdi, [rbp - 0x50]
00d5c87d mov      esi, 0x10
00d5c882 xor      edx, edx
00d5c884 mov      rax, qword ptr [r12]
00d5c888 mov      qword ptr [rbp - 0x28], rax
00d5c88c mov      qword ptr [rbp - 0x30], 0xf
00d5c894 mov      qword ptr [rbp - 0x38], 0
00d5c89c mov      byte ptr [rbp - 0x48], 0
00d5c8a0 call     0xc17220
00d5c8a5 test     al, al
00d5c8a7 je       0xd5c8e1
00d5c8a9 cmp      qword ptr [rbp - 0x30], 0x10
00d5c8ae lea      rax, [rbp - 0x48]
00d5c8b2 mov      rcx, rax
00d5c8b5 jb       0xd5c8bb
00d5c8b7 mov      rcx, qword ptr [rbp - 0x48]
00d5c8bb vmovups  xmm0, xmmword ptr [rip + 0x1bccd2] @0xf19595 [464a5f5465787443]
00d5c8c3 vmovups  xmmword ptr [rcx], xmm0
00d5c8c7 mov      rcx, qword ptr [rbp - 0x30]
00d5c8cb mov      qword ptr [rbp - 0x38], 0x10
00d5c8d3 cmp      rcx, 0x10
00d5c8d7 jb       0xd5c8dd
00d5c8d9 mov      rax, qword ptr [rbp - 0x48]
00d5c8dd mov      byte ptr [rax + 0x10], 0
00d5c8e1 lea      rsi, [rbp - 0x50]
00d5c8e5 mov      rdi, rbx
00d5c8e8 call     0x619ac0
00d5c8ed cmp      qword ptr [rbp - 0x30], 0x10
00d5c8f2 mov      r14, rax
00d5c8f5 jb       0xd5c900
00d5c8f7 mov      rdi, qword ptr [rbp - 0x48]
00d5c8fb call     0xe8c9b0
00d5c900 xor      esi, esi
00d5c902 mov      rdi, r14
00d5c905 mov      qword ptr [rbp - 0x30], 0xf
00d5c90d mov      qword ptr [rbp - 0x38], 0
00d5c915 mov      byte ptr [rbp - 0x48], 0
00d5c919 call     0x619b60
00d5c91e lea      rdi, [rbp - 0x78]
00d5c922 mov      esi, 0xc
00d5c927 xor      edx, edx
00d5c929 mov      qword ptr [rbp - 0x58], 0xf
00d5c931 mov      qword ptr [rbp - 0x60], 0
00d5c939 mov      r15, rax
00d5c93c mov      byte ptr [rbp - 0x70], 0
00d5c940 call     0xc17220
00d5c945 test     al, al
00d5c947 je       0xd5c989
00d5c949 cmp      qword ptr [rbp - 0x58], 0x10
00d5c94e lea      rax, [rbp - 0x70]
00d5c952 mov      rcx, rax
00d5c955 jb       0xd5c95b
00d5c957 mov      rcx, qword ptr [rbp - 0x70]
00d5c95b movabs   rdx, 0x46747865545f4a46
00d5c965 mov      qword ptr [rcx], rdx
00d5c968 mov      dword ptr [rcx + 8], 0x646c6569
00d5c96f mov      rcx, qword ptr [rbp - 0x58]
00d5c973 mov      qword ptr [rbp - 0x60], 0xc
00d5c97b cmp      rcx, 0x10
00d5c97f jb       0xd5c985
00d5c981 mov      rax, qword ptr [rbp - 0x70]
00d5c985 mov      byte ptr [rax + 0xc], 0
00d5c989 lea      rsi, [rbp - 0x78]
00d5c98d mov      rdi, r15
00d5c990 call     0x619b00
00d5c995 mov      rdi, rax
00d5c998 call     0x6ce380
00d5c99d mov      qword ptr [rbx + 0x1a8], rax
00d5c9a4 cmp      qword ptr [rbp - 0x58], 0xf
00d5c9a9 jbe      0xd5c9bb
00d5c9ab mov      rdi, qword ptr [rbp - 0x70]
00d5c9af call     0xe8c9b0
00d5c9b4 mov      rax, qword ptr [rbx + 0x1a8]
00d5c9bb mov      rdi, rbx
00d5c9be mov      rsi, rax
00d5c9c1 mov      qword ptr [rbp - 0x58], 0xf
00d5c9c9 mov      qword ptr [rbp - 0x60], 0
00d5c9d1 mov      byte ptr [rbp - 0x70], 0
00d5c9d5 call     0x619cd0
00d5c9da mov      edx, 1
00d5c9df mov      rdi, rbx
00d5c9e2 mov      rsi, r14
00d5c9e5 call     0x619bb0
00d5c9ea mov      rax, qword ptr [r12]
00d5c9ee cmp      rax, qword ptr [rbp - 0x28]
00d5c9f2 jne      0xd5ca01
00d5c9f4 add      rsp, 0x60
00d5c9f8 pop      rbx
00d5c9f9 pop      r12
00d5c9fb pop      r14
00d5c9fd pop      r15
00d5c9ff pop      rbp
00d5ca00 ret      
00d5ca01 call     0xe8ca50
00d5ca06 nop      
00d5ca07 nop      
00d5ca08 nop      
00d5ca09 nop      
00d5ca0a nop      
00d5ca0b nop      
00d5ca0c nop      
00d5ca0d nop      
00d5ca0e nop      
00d5ca0f nop      

006b3b50 push     rbp
006b3b51 mov      rbp, rsp
006b3b54 push     r15
006b3b56 push     r14
006b3b58 push     rbx
006b3b59 push     rax
006b3b5a mov      rbx, rdi
006b3b5d mov      r14, qword ptr [rbx + 0x1c0]
006b3b64 test     r14, r14
006b3b67 je       0x6b3c86
006b3b6d cmp      qword ptr [rbx + 0x1c8], 0
006b3b75 je       0x6b3c86
006b3b7b mov      rax, qword ptr [r14]
006b3b7e mov      rdi, qword ptr [rbx + 0x1a8]
006b3b85 mov      r15, qword ptr [rax + 0x18]
006b3b89 call     0x6cde70
006b3b8e vcvtsi2ss xmm1, xmm0, dword ptr [rbx + 0x1e8]
006b3b96 mov      rdi, qword ptr [rbx + 0x1c0]
006b3b9d vaddss   xmm0, xmm1, xmm0
006b3ba1 vmovss   dword ptr [rbp - 0x1c], xmm0
006b3ba6 call     0x6199e0
006b3bab vmulss   xmm0, xmm0, dword ptr [rip + 0x865a11] @0xf195c4 [0000c0bf0000003f]
006b3bb3 mov      rdi, r14
006b3bb6 vaddss   xmm0, xmm0, dword ptr [rbp - 0x1c]
006b3bbb call     r15
006b3bbe mov      r14, qword ptr [rbx + 0x1c0]
006b3bc5 mov      rdi, qword ptr [rbx + 0x1a8]
006b3bcc mov      rax, qword ptr [r14]
006b3bcf mov      r15, qword ptr [rax + 0x20]
006b3bd3 call     0x6cde80
006b3bd8 vaddss   xmm0, xmm0, dword ptr [rbx + 0x1bc]
006b3be0 mov      rdi, qword ptr [rbx + 0x1c0]
006b3be7 vsubss   xmm0, xmm0, dword ptr [rbx + 0x1b8]
006b3bef vmovss   dword ptr [rbp - 0x1c], xmm0
006b3bf4 call     0x6199f0
006b3bf9 vmulss   xmm0, xmm0, dword ptr [rip + 0x8659c7] @0xf195c8 [0000003f00008040]
006b3c01 mov      rdi, r14
006b3c04 vaddss   xmm0, xmm0, dword ptr [rbp - 0x1c]
006b3c09 call     r15
006b3c0c mov      r14, qword ptr [rbx + 0x1c8]
006b3c13 mov      rdi, qword ptr [rbx + 0x1a8]
006b3c1a mov      rax, qword ptr [r14]
006b3c1d mov      r15, qword ptr [rax + 0x18]
006b3c21 call     0x6cde70
006b3c26 vcvtsi2ss xmm1, xmm0, dword ptr [rbx + 0x1e8]
006b3c2e mov      rdi, qword ptr [rbx + 0x1c0]
006b3c35 vaddss   xmm0, xmm1, xmm0
006b3c39 vmovss   dword ptr [rbp - 0x1c], xmm0
006b3c3e call     0x6199e0
006b3c43 vmulss   xmm0, xmm0, dword ptr [rip + 0x86597d] @0xf195c8 [0000003f00008040]
006b3c4b vmovss   xmm1, dword ptr [rbp - 0x1c]
006b3c50 mov      rdi, r14
006b3c53 vsubss   xmm0, xmm1, xmm0
006b3c57 call     r15
006b3c5a mov      rdi, qword ptr [rbx + 0x1c0]
006b3c61 mov      rbx, qword ptr [rbx + 0x1c8]
006b3c68 mov      rax, qword ptr [rbx]
006b3c6b mov      r14, qword ptr [rax + 0x20]
006b3c6f call     0x6199d0
006b3c74 mov      rdi, rbx
006b3c77 mov      rax, r14
006b3c7a add      rsp, 8
006b3c7e pop      rbx
006b3c7f pop      r14
006b3c81 pop      r15
006b3c83 pop      rbp
006b3c84 jmp      rax
006b3c86 add      rsp, 8
006b3c8a pop      rbx
006b3c8b pop      r14
006b3c8d pop      r15
006b3c8f pop      rbp
006b3c90 ret      
006b3c91 nop      word ptr cs:[rax + rax]

006199c0 mov      rdi, qword ptr [rdi + 8]
006199c4 jmp      0x6cde70
006199c9 nop      dword ptr [rax]

006199d0 mov      rdi, qword ptr [rdi + 8]
006199d4 jmp      0x6cde80
006199d9 nop      dword ptr [rax]

006199e0 mov      rdi, qword ptr [rdi + 8]
006199e4 mov      rax, qword ptr [rdi]
006199e7 jmp      qword ptr [rax + 0x68]
006199ea nop      word ptr [rax + rax]

006199f0 mov      rdi, qword ptr [rdi + 8]
006199f4 mov      rax, qword ptr [rdi]
006199f7 jmp      qword ptr [rax + 0x70]
006199fa nop      word ptr [rax + rax]

00619a20 mov      rdi, qword ptr [rdi + 8]
00619a24 jmp      0x6cdf70
00619a29 nop      dword ptr [rax]

00619a30 mov      rdi, qword ptr [rdi + 8]
00619a34 jmp      0x6ce110
00619a39 nop      dword ptr [rax]

