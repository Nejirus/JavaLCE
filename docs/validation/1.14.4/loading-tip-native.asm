006b3ca0 push     rbp
006b3ca1 mov      rbp, rsp
006b3ca4 push     r15
006b3ca6 push     r14
006b3ca8 push     rbx
006b3ca9 push     rax
006b3caa mov      r14, rdi
006b3cad vmovss   dword ptr [rbp - 0x1c], xmm0
006b3cb2 call     0x6199d0
006b3cb7 vmovss   dword ptr [rbp - 0x20], xmm0
006b3cbc vmovss   xmm0, dword ptr [rbp - 0x1c]
006b3cc1 mov      rdi, r14
006b3cc4 call     0x61ad60
006b3cc9 mov      rbx, qword ptr [r14 + 0x1a8]
006b3cd0 test     rbx, rbx
006b3cd3 je       0x6b3d10
006b3cd5 vmovss   xmm0, dword ptr [rbp - 0x1c]
006b3cda mov      rax, qword ptr [rbx]
006b3cdd mov      rdi, rbx
006b3ce0 vsubss   xmm0, xmm0, dword ptr [rbp - 0x20]
006b3ce5 mov      r15, qword ptr [rax + 0x50]
006b3ce9 vmovss   dword ptr [rbp - 0x1c], xmm0
006b3cee call     0x6cde80
006b3cf3 vaddss   xmm0, xmm0, dword ptr [rbp - 0x1c]
006b3cf8 mov      rdi, rbx
006b3cfb call     r15
006b3cfe mov      rdi, r14
006b3d01 add      rsp, 8
006b3d05 pop      rbx
006b3d06 pop      r14
006b3d08 pop      r15
006b3d0a pop      rbp
006b3d0b jmp      0x6b3b50
006b3d10 add      rsp, 8
006b3d14 pop      rbx
006b3d15 pop      r14
006b3d17 pop      r15
006b3d19 pop      rbp
006b3d1a ret      
006b3d1b nop      dword ptr [rax + rax]

006b3dc0 push     rbp
006b3dc1 mov      rbp, rsp
006b3dc4 push     r15
006b3dc6 push     r14
006b3dc8 push     r13
006b3dca push     r12
006b3dcc push     rbx
006b3dcd sub      rsp, 0x48
006b3dd1 mov      r12, qword ptr [rip + 0xb442a8] @0x11f8080
006b3dd8 mov      rbx, rdi
006b3ddb mov      r14, rsi
006b3dde mov      rax, qword ptr [r12]
006b3de2 mov      qword ptr [rbp - 0x30], rax
006b3de6 call     0x6199e0
006b3deb mov      rdi, rbx
006b3dee vmovss   dword ptr [rbp - 0x5c], xmm0
006b3df3 call     0x6199f0
006b3df8 lea      rdi, [rbp - 0x58]
006b3dfc mov      esi, 0xe
006b3e01 xor      edx, edx
006b3e03 mov      qword ptr [rbp - 0x38], 0xf
006b3e0b mov      qword ptr [rbp - 0x40], 0
006b3e13 vmovss   dword ptr [rbp - 0x60], xmm0
006b3e18 mov      byte ptr [rbp - 0x50], 0
006b3e1c call     0xc17220
006b3e21 test     al, al
006b3e23 je       0x6b3e6c
006b3e25 cmp      qword ptr [rbp - 0x38], 0x10
006b3e2a lea      rax, [rbp - 0x50]
006b3e2e mov      rcx, rax
006b3e31 jb       0x6b3e37
006b3e33 mov      rcx, qword ptr [rbp - 0x50]
006b3e37 movabs   rdx, 0x646e756f72676b63
006b3e41 movabs   rsi, 0x6b6361426c6d7448
006b3e4b mov      qword ptr [rcx + 6], rdx
006b3e4f mov      qword ptr [rcx], rsi
006b3e52 mov      rcx, qword ptr [rbp - 0x38]
006b3e56 mov      qword ptr [rbp - 0x40], 0xe
006b3e5e cmp      rcx, 0x10
006b3e62 jb       0x6b3e68
006b3e64 mov      rax, qword ptr [rbp - 0x50]
006b3e68 mov      byte ptr [rax + 0xe], 0
006b3e6c lea      rsi, [rbp - 0x58]
006b3e70 mov      rdi, rbx
006b3e73 call     0x619ac0
006b3e78 cmp      qword ptr [rbp - 0x38], 0x10
006b3e7d mov      r15, rax
006b3e80 jb       0x6b3e8b
006b3e82 mov      rdi, qword ptr [rbp - 0x50]
006b3e86 call     0xe8c9b0
006b3e8b mov      qword ptr [rbp - 0x38], 0xf
006b3e93 mov      qword ptr [rbp - 0x40], 0
006b3e9b mov      byte ptr [rbp - 0x50], 0
006b3e9f test     r15, r15
006b3ea2 je       0x6b3efc
006b3ea4 mov      rdi, r15
006b3ea7 call     0x6199e0
006b3eac mov      rdi, rbx
006b3eaf vmovss   dword ptr [rbp - 0x64], xmm0
006b3eb4 call     0x619a20
006b3eb9 vmulss   xmm0, xmm0, dword ptr [rbp - 0x64]
006b3ebe mov      rdi, r15
006b3ec1 vcvttss2si eax, xmm0
006b3ec5 mov      dword ptr [rbx + 0x1e8], eax
006b3ecb call     0x6199f0
006b3ed0 mov      rdi, rbx
006b3ed3 vmovss   dword ptr [rbp - 0x64], xmm0
006b3ed8 call     0x619a30
006b3edd vmulss   xmm0, xmm0, dword ptr [rbp - 0x64]
006b3ee2 mov      edx, 1
006b3ee7 mov      rdi, rbx
006b3eea mov      rsi, r15
006b3eed vcvttss2si eax, xmm0
006b3ef1 mov      dword ptr [rbx + 0x1ec], eax
006b3ef7 call     0x619bb0
006b3efc cmp      byte ptr [rbx + 0x19d], 0
006b3f03 vxorps   xmm0, xmm0, xmm0
006b3f07 jne      0x6b3f21
006b3f09 mov      rdi, qword ptr [rbx + 0x1c0]
006b3f10 call     0x6199f0
006b3f15 vcvttss2si eax, xmm0
006b3f19 vxorps   xmm0, xmm0, xmm0
006b3f1d vcvtsi2ss xmm0, xmm0, eax
006b3f21 mov      rsi, qword ptr [rbx + 0x1a8]
006b3f28 xor      edx, edx
006b3f2a mov      rdi, rbx
006b3f2d vmovss   dword ptr [rbp - 0x64], xmm0
006b3f32 call     0x619be0
006b3f37 mov      rdi, rbx
006b3f3a call     0x619b90
006b3f3f mov      rsi, qword ptr [rbx + 0x1a8]
006b3f46 mov      rdi, rax
006b3f49 call     0x619cd0
006b3f4e mov      r15, qword ptr [rbx + 0x1a8]
006b3f55 mov      rdi, rbx
006b3f58 mov      rax, qword ptr [r15]
006b3f5b mov      r13, qword ptr [rax + 0x48]
006b3f5f call     0x6199c0
006b3f64 mov      rdi, r15
006b3f67 call     r13
006b3f6a mov      r15, qword ptr [rbx + 0x1a8]
006b3f71 mov      rdi, rbx
006b3f74 mov      rax, qword ptr [r15]
006b3f77 mov      r13, qword ptr [rax + 0x50]
006b3f7b call     0x6199d0
006b3f80 mov      rdi, r15
006b3f83 call     r13
006b3f86 mov      rdi, qword ptr [rbx + 0x1a8]
006b3f8d vmovss   xmm0, dword ptr [rbp - 0x5c]
006b3f92 mov      rax, qword ptr [rdi]
006b3f95 call     qword ptr [rax + 0x58]
006b3f98 vmovss   xmm0, dword ptr [rbp - 0x60]
006b3f9d mov      rdi, qword ptr [rbx + 0x1a8]
006b3fa4 vsubss   xmm0, xmm0, dword ptr [rbp - 0x64]
006b3fa9 mov      rax, qword ptr [rdi]
006b3fac vmovss   dword ptr [rbp - 0x60], xmm0
006b3fb1 call     qword ptr [rax + 0x60]
006b3fb4 mov      rdi, qword ptr [rbx + 0x1a8]
006b3fbb mov      esi, 1
006b3fc0 call     0x6d44d0
006b3fc5 mov      rax, qword ptr [rbx + 0x1a8]
006b3fcc vmovss   xmm0, dword ptr [rbp - 0x5c]
006b3fd1 vmovss   xmm1, dword ptr [rbp - 0x60]
006b3fd6 mov      byte ptr [rax + 0x138], 1
006b3fdd mov      byte ptr [rax + 0x139], 1
006b3fe4 mov      cl, byte ptr [rbx + 0x19c]
006b3fea mov      byte ptr [rbx + 0x1e4], cl
006b3ff0 mov      dword ptr [rbx + 0x1b0], 0
006b3ffa mov      dword ptr [rbx + 0x1b8], 0
006b4004 vmovss   dword ptr [rbx + 0x1b4], xmm0
006b400c vmovss   dword ptr [rbx + 0x1bc], xmm1
006b4014 test     cl, cl
006b4016 je       0x6b402b
006b4018 lea      rcx, [rbx + 0x1b0]
006b401f vmovups  xmm0, xmmword ptr [rcx]
006b4023 vmovups  xmmword ptr [rax + 0xd0], xmm0
006b402b mov      rax, qword ptr [rbx]
006b402e mov      rdi, rbx
006b4031 mov      rsi, r14
006b4034 call     qword ptr [rax + 0x50]
006b4037 mov      esi, 1
006b403c mov      rdi, rbx
006b403f call     0x6b3880
006b4044 mov      rax, qword ptr [r12]
006b4048 cmp      rax, qword ptr [rbp - 0x30]
006b404c jne      0x6b405d
006b404e add      rsp, 0x48
006b4052 pop      rbx
006b4053 pop      r12
006b4055 pop      r13
006b4057 pop      r14
006b4059 pop      r15
006b405b pop      rbp
006b405c ret      
006b405d call     0xe8ca50
006b4062 nop      
006b4063 nop      word ptr cs:[rax + rax]
006b4070 mov      qword ptr [rdi + 0x1f0], rsi
006b4077 ret      
006b4078 nop      dword ptr [rax + rax]
006b4080 mov      eax, ebx
006b4082 add      rsp, 8
006b4086 pop      rbx
006b4087 pop      rbp
006b4088 ret      
006b4089 nop      dword ptr [rax]

006b5d40 push     rbp
006b5d41 mov      rbp, rsp
006b5d44 push     r14
006b5d46 push     rbx
006b5d47 sub      rsp, 0x10
006b5d4b mov      rbx, rdi
006b5d4e vmovss   dword ptr [rbp - 0x14], xmm0
006b5d53 call     0x6199d0
006b5d58 vmovss   dword ptr [rbp - 0x18], xmm0
006b5d5d vmovss   xmm0, dword ptr [rbp - 0x14]
006b5d62 mov      rdi, rbx
006b5d65 call     0x6b3ca0
006b5d6a mov      rbx, qword ptr [rbx + 0x210]
006b5d71 test     rbx, rbx
006b5d74 je       0x6b5da9
006b5d76 vmovss   xmm0, dword ptr [rbp - 0x14]
006b5d7b mov      rax, qword ptr [rbx]
006b5d7e mov      rdi, rbx
006b5d81 vsubss   xmm0, xmm0, dword ptr [rbp - 0x18]
006b5d86 mov      r14, qword ptr [rax + 0x20]
006b5d8a vmovss   dword ptr [rbp - 0x14], xmm0
006b5d8f call     0x6199d0
006b5d94 vaddss   xmm0, xmm0, dword ptr [rbp - 0x14]
006b5d99 mov      rdi, rbx
006b5d9c mov      rax, r14
006b5d9f add      rsp, 0x10
006b5da3 pop      rbx
006b5da4 pop      r14
006b5da6 pop      rbp
006b5da7 jmp      rax
006b5da9 add      rsp, 0x10
006b5dad pop      rbx
006b5dae pop      r14
006b5db0 pop      rbp
006b5db1 ret      
006b5db2 nop      word ptr cs:[rax + rax]

006b5dc0 push     rbp
006b5dc1 mov      rbp, rsp
006b5dc4 push     r15
006b5dc6 push     r14
006b5dc8 push     r13
006b5dca push     r12
006b5dcc push     rbx
006b5dcd sub      rsp, 0x48
006b5dd1 mov      r12, qword ptr [rip + 0xb422a8] @0x11f8080
006b5dd8 mov      rbx, rdi
006b5ddb mov      r14, rsi
006b5dde mov      rax, qword ptr [r12]
006b5de2 mov      qword ptr [rbp - 0x30], rax
006b5de6 call     0x6199e0
006b5deb mov      rdi, rbx
006b5dee vmovss   dword ptr [rbp - 0x60], xmm0
006b5df3 call     0x6199f0
006b5df8 lea      rdi, [rbp - 0x58]
006b5dfc mov      esi, 0xd
006b5e01 xor      edx, edx
006b5e03 mov      qword ptr [rbp - 0x38], 0xf
006b5e0b mov      qword ptr [rbp - 0x40], 0
006b5e13 vmovss   dword ptr [rbp - 0x5c], xmm0
006b5e18 mov      byte ptr [rbp - 0x50], 0
006b5e1c call     0xc17220
006b5e21 test     al, al
006b5e23 je       0x6b5e6c
006b5e25 cmp      qword ptr [rbp - 0x38], 0x10
006b5e2a lea      rax, [rbp - 0x50]
006b5e2e mov      rcx, rax
006b5e31 jb       0x6b5e37
006b5e33 mov      rcx, qword ptr [rbp - 0x50]
006b5e37 movabs   rdx, 0x6c656e6150747865
006b5e41 movabs   rsi, 0x747865546c6d7448
006b5e4b mov      qword ptr [rcx + 5], rdx
006b5e4f mov      qword ptr [rcx], rsi
006b5e52 mov      rcx, qword ptr [rbp - 0x38]
006b5e56 mov      qword ptr [rbp - 0x40], 0xd
006b5e5e cmp      rcx, 0x10
006b5e62 jb       0x6b5e68
006b5e64 mov      rax, qword ptr [rbp - 0x50]
006b5e68 mov      byte ptr [rax + 0xd], 0
006b5e6c lea      rsi, [rbp - 0x58]
006b5e70 mov      rdi, rbx
006b5e73 call     0x619ac0
006b5e78 cmp      qword ptr [rbp - 0x38], 0x10
006b5e7d mov      r15, rax
006b5e80 jb       0x6b5e8b
006b5e82 mov      rdi, qword ptr [rbp - 0x50]
006b5e86 call     0xe8c9b0
006b5e8b xor      esi, esi
006b5e8d mov      rdi, r15
006b5e90 mov      qword ptr [rbp - 0x38], 0xf
006b5e98 mov      qword ptr [rbp - 0x40], 0
006b5ea0 mov      byte ptr [rbp - 0x50], 0
006b5ea4 call     0x619b60
006b5ea9 xor      edx, edx
006b5eab mov      rdi, r15
006b5eae mov      rsi, rax
006b5eb1 mov      qword ptr [rbx + 0x210], rax
006b5eb8 call     0x619bb0
006b5ebd mov      edx, 1
006b5ec2 mov      rdi, rbx
006b5ec5 mov      rsi, r15
006b5ec8 call     0x619bb0
006b5ecd mov      rdi, rbx
006b5ed0 call     0x619b90
006b5ed5 mov      rsi, qword ptr [rbx + 0x210]
006b5edc mov      rdi, rax
006b5edf call     0x619c70
006b5ee4 mov      r15, qword ptr [rbx + 0x210]
006b5eeb mov      rdi, rbx
006b5eee mov      rax, qword ptr [r15]
006b5ef1 mov      r13, qword ptr [rax + 0x18]
006b5ef5 call     0x6199c0
006b5efa mov      rdi, r15
006b5efd call     r13
006b5f00 mov      r15, qword ptr [rbx + 0x210]
006b5f07 mov      rdi, rbx
006b5f0a mov      rax, qword ptr [r15]
006b5f0d mov      r13, qword ptr [rax + 0x20]
006b5f11 call     0x6199d0
006b5f16 mov      rdi, r15
006b5f19 call     r13
006b5f1c mov      rdi, qword ptr [rbx + 0x210]
006b5f23 vmovss   xmm0, dword ptr [rbp - 0x60]
006b5f28 call     0x61ae80
006b5f2d mov      rdi, qword ptr [rbx + 0x210]
006b5f34 vmovss   xmm0, dword ptr [rbp - 0x5c]
006b5f39 mov      rax, qword ptr [rdi]
006b5f3c call     qword ptr [rax + 0x28]
006b5f3f mov      rdi, qword ptr [rbx + 8]
006b5f43 call     0x6ce360
006b5f48 mov      rsi, qword ptr [rbx + 0x1a8]
006b5f4f xor      edx, edx
006b5f51 mov      rdi, rax
006b5f54 call     0x6d8af0
006b5f59 mov      rdi, rbx
006b5f5c call     0x619b90
006b5f61 mov      rdi, qword ptr [rax + 8]
006b5f65 call     0x6ce360
006b5f6a mov      rsi, qword ptr [rbx + 0x1a8]
006b5f71 mov      rdi, rax
006b5f74 call     0x6d8d90
006b5f79 mov      r15, qword ptr [rbx + 0x1a8]
006b5f80 mov      rdi, rbx
006b5f83 mov      rax, qword ptr [r15]
006b5f86 mov      r13, qword ptr [rax + 0x48]
006b5f8a call     0x6199c0
006b5f8f mov      eax, dword ptr [rbx + 0x20c]
006b5f95 mov      rdi, r15
006b5f98 vcvtsi2ss xmm1, xmm0, eax
006b5f9c vaddss   xmm0, xmm1, xmm0
006b5fa0 call     r13
006b5fa3 mov      r15, qword ptr [rbx + 0x1a8]
006b5faa mov      rdi, rbx
006b5fad mov      rax, qword ptr [r15]
006b5fb0 mov      r13, qword ptr [rax + 0x50]
006b5fb4 call     0x6199d0
006b5fb9 mov      eax, dword ptr [rbx + 0x20c]
006b5fbf mov      rdi, r15
006b5fc2 vcvtsi2ss xmm1, xmm0, eax
006b5fc6 vaddss   xmm0, xmm1, xmm0
006b5fca call     r13
006b5fcd mov      ecx, dword ptr [rbx + 0x20c]
006b5fd3 mov      rdi, qword ptr [rbx + 0x1a8]
006b5fda vmovss   xmm1, dword ptr [rbp - 0x60]
006b5fdf add      ecx, ecx
006b5fe1 mov      rax, qword ptr [rdi]
006b5fe4 vxorps   xmm0, xmm0, xmm0
006b5fe8 vcvtsi2ss xmm0, xmm0, ecx
006b5fec vsubss   xmm0, xmm1, xmm0
006b5ff0 call     qword ptr [rax + 0x58]
006b5ff3 mov      r15, qword ptr [rbx + 0x1a8]
006b5ffa vxorps   xmm0, xmm0, xmm0
006b5ffe vcvtsi2ss xmm0, xmm0, dword ptr [rbx + 0x20c]
006b6006 mov      rdi, qword ptr [rbx + 0x1c0]
006b600d mov      rax, qword ptr [r15]
006b6010 vmovss   dword ptr [rbp - 0x64], xmm0
006b6015 mov      r13, qword ptr [rax + 0x60]
006b6019 call     0x6199f0
006b601e vmovss   xmm1, dword ptr [rbp - 0x5c]
006b6023 vmulss   xmm0, xmm0, dword ptr [rip + 0x86367d] @0xf196a8 [3333b33f464a5f48]
006b602b mov      rdi, r15
006b602e vsubss   xmm1, xmm1, dword ptr [rbp - 0x64]
006b6033 vsubss   xmm0, xmm1, xmm0
006b6037 call     r13
006b603a mov      rdi, qword ptr [rbx + 0x1a8]
006b6041 mov      esi, 1
006b6046 call     0x6d44d0
006b604b mov      rax, qword ptr [rbx + 0x1a8]
006b6052 vmovss   xmm1, dword ptr [rbp - 0x60]
006b6057 mov      byte ptr [rax + 0x138], 1
006b605e mov      byte ptr [rax + 0x139], 1
006b6065 mov      al, byte ptr [rbx + 0x19c]
006b606b mov      byte ptr [rbx + 0x1e4], al
006b6071 mov      dword ptr [rbx + 0x1b0], 0
006b607b vmovss   xmm0, dword ptr [rbx + 0x1bc]
006b6083 vsubss   xmm0, xmm0, dword ptr [rbx + 0x1b8]
006b608b mov      dword ptr [rbx + 0x1b8], 0
006b6095 vmovss   dword ptr [rbx + 0x1bc], xmm0
006b609d mov      eax, dword ptr [rbx + 0x20c]
006b60a3 lea      ecx, [rax + rax]
006b60a6 vxorps   xmm0, xmm0, xmm0
006b60aa vcvtsi2ss xmm0, xmm0, ecx
006b60ae vsubss   xmm0, xmm1, xmm0
006b60b2 vmovss   dword ptr [rbx + 0x1b4], xmm0
006b60ba vxorps   xmm0, xmm0, xmm0
006b60be vcvtsi2ss xmm0, xmm0, eax
006b60c2 mov      rdi, qword ptr [rbx + 0x1c0]
006b60c9 vmovss   dword ptr [rbp - 0x60], xmm0
006b60ce call     0x6199f0
006b60d3 vmovss   xmm1, dword ptr [rbp - 0x5c]
006b60d8 vmulss   xmm0, xmm0, dword ptr [rip + 0x8635c8] @0xf196a8 [3333b33f464a5f48]
006b60e0 vsubss   xmm1, xmm1, dword ptr [rbp - 0x60]
006b60e5 vsubss   xmm0, xmm1, xmm0
006b60e9 vaddss   xmm1, xmm0, dword ptr [rbx + 0x1b8]
006b60f1 vcvttss2si ecx, xmm0
006b60f5 vmovss   dword ptr [rbx + 0x1bc], xmm1
006b60fd vmovss   xmm1, dword ptr [rbx + 0x1b4]
006b6105 vsubss   xmm1, xmm1, dword ptr [rbx + 0x1b0]
006b610d vcvttss2si eax, xmm1
006b6111 mov      dword ptr [rbx + 0x1e8], eax
006b6117 mov      dword ptr [rbx + 0x1ec], ecx
006b611d cmp      byte ptr [rbx + 0x1e4], 0
006b6124 je       0x6b6140
006b6126 lea      rax, [rbx + 0x1b0]
006b612d mov      rcx, qword ptr [rbx + 0x1a8]
006b6134 vmovups  xmm0, xmmword ptr [rax]
006b6138 vmovups  xmmword ptr [rcx + 0xd0], xmm0
006b6140 mov      rax, qword ptr [rbx]
006b6143 mov      rdi, rbx
006b6146 mov      rsi, r14
006b6149 call     qword ptr [rax + 0x50]
006b614c mov      esi, 1
006b6151 mov      rdi, rbx
006b6154 call     0x6b3880
006b6159 mov      rax, qword ptr [r12]
006b615d cmp      rax, qword ptr [rbp - 0x30]
006b6161 jne      0x6b6172
006b6163 add      rsp, 0x48
006b6167 pop      rbx
006b6168 pop      r12
006b616a pop      r13
006b616c pop      r14
006b616e pop      r15
006b6170 pop      rbp
006b6171 ret      
006b6172 call     0xe8ca50
006b6177 nop      
006b6178 nop      dword ptr [rax + rax]
006b6180 push     rbp
006b6181 mov      rbp, rsp
006b6184 push     r14
006b6186 push     rbx
006b6187 lea      rbx, [rip + 0xbd0b73] @0x1286d01
006b618e mov      rdi, rbx
006b6191 call     0xe8c9c0
006b6196 lea      r14, [rip + 0xb4c5d3] @0x1202770
006b619d mov      rdi, qword ptr [rip + 0xb41ec4] @0x11f8068
006b61a4 mov      rsi, rbx
006b61a7 mov      rdx, r14
006b61aa call     0xe8c9d0
006b61af lea      rbx, [rip + 0xbd0b4c] @0x1286d02
006b61b6 mov      rdi, rbx
006b61b9 call     0xe8c9e0
006b61be mov      rdi, qword ptr [rip + 0xb41eab] @0x11f8070
006b61c5 mov      rsi, rbx
006b61c8 mov      rdx, r14
006b61cb call     0xe8c9d0
006b61d0 lea      rbx, [rip + 0xbd0b01] @0x1286cd8
006b61d7 mov      edi, 0x20
006b61dc mov      qword ptr [rbx + 0x20], 0xf
006b61e4 mov      qword ptr [rbx + 0x18], 0
006b61ec mov      byte ptr [rbx + 8], 0
006b61f0 call     0xe8c980
006b61f5 mov      r14, rax
006b61f8 test     r14, r14
006b61fb je       0x6b628a
006b6201 cmp      qword ptr [rbx + 0x20], 0x10
006b6206 jb       0x6b6211
006b6208 mov      rdi, qword ptr [rbx + 8]
006b620c call     0xe8c9b0
006b6211 mov      qword ptr [rbx + 8], r14
006b6215 mov      qword ptr [rbx + 0x20], 0x1f
006b621d mov      byte ptr [r14], 0
006b6221 cmp      qword ptr [rbx + 0x20], 0xf
006b6226 jbe      0x6b622e
006b6228 mov      rax, qword ptr [rbx + 8]
006b622c jmp      0x6b6232
006b622e lea      rax, [rbx + 8]
006b6232 vmovups  xmm0, xmmword ptr [rip + 0x863472] @0xf196ac [464a5f48746d6c54]
006b623a movabs   rcx, 0x6c656e6150687469
006b6244 mov      qword ptr [rax + 0xd], rcx
006b6248 vmovups  xmmword ptr [rax], xmm0
006b624c mov      rax, qword ptr [rbx + 0x20]
006b6250 mov      qword ptr [rbx + 0x18], 0x15
006b6258 cmp      rax, 0xf
006b625c jbe      0x6b6264
006b625e mov      rbx, qword ptr [rbx + 8]
006b6262 jmp      0x6b6268
006b6264 add      rbx, 8
006b6268 lea      rdi, [rip + 0x69eb71] @0xd54de0 [554889e553504889]
006b626f lea      rsi, [rip + 0xbd0a62] @0x1286cd8
006b6276 lea      rdx, [rip + 0xb4c4f3] @0x1202770
006b627d mov      byte ptr [rbx + 0x15], 0
006b6281 pop      rbx
006b6282 pop      r14
006b6284 pop      rbp
006b6285 jmp      0xe8c9d0
006b628a call     0xe8ca20
006b628f ud2      
006b6291 nop      
006b6292 nop      
006b6293 nop      
006b6294 nop      
006b6295 nop      
006b6296 nop      
006b6297 nop      
006b6298 nop      
006b6299 nop      
006b629a nop      
006b629b nop      
006b629c nop      
006b629d nop      
006b629e nop      
006b629f nop      
006b62a0 push     rbp
006b62a1 mov      rbp, rsp
006b62a4 push     rbx
006b62a5 push     rax
006b62a6 lea      rbx, [rip + 0xbd0a93] @0x1286d40
006b62ad cmp      qword ptr [rbx + 0xe8], 0x10
006b62b5 jb       0x6b62c3
006b62b7 mov      rdi, qword ptr [rbx + 0xd0]
006b62be call     0xe8c9b0
006b62c3 mov      qword ptr [rbx + 0xe8], 0xf
006b62ce mov      qword ptr [rbx + 0xe0], 0
006b62d9 mov      byte ptr [rbx + 0xd0], 0
006b62e0 cmp      qword ptr [rbx + 0xc0], 0x10
006b62e8 jb       0x6b62f6
006b62ea mov      rdi, qword ptr [rbx + 0xa8]
006b62f1 call     0xe8c9b0
006b62f6 mov      qword ptr [rbx + 0xc0], 0xf
006b6301 mov      qword ptr [rbx + 0xb8], 0
006b630c mov      byte ptr [rbx + 0xa8], 0
006b6313 cmp      qword ptr [rbx + 0x98], 0x10
006b631b jb       0x6b6329
006b631d mov      rdi, qword ptr [rbx + 0x80]
006b6324 call     0xe8c9b0
006b6329 mov      qword ptr [rbx + 0x98], 0xf
006b6334 mov      qword ptr [rbx + 0x90], 0
006b633f mov      byte ptr [rbx + 0x80], 0
006b6346 cmp      qword ptr [rbx + 0x70], 0x10
006b634b jb       0x6b6356
006b634d mov      rdi, qword ptr [rbx + 0x58]
006b6351 call     0xe8c9b0
006b6356 mov      qword ptr [rbx + 0x70], 0xf
006b635e mov      qword ptr [rbx + 0x68], 0
006b6366 mov      byte ptr [rbx + 0x58], 0
006b636a cmp      qword ptr [rbx + 0x48], 0x10
006b636f jb       0x6b637a
006b6371 mov      rdi, qword ptr [rbx + 0x30]
006b6375 call     0xe8c9b0
006b637a mov      qword ptr [rbx + 0x48], 0xf
006b6382 mov      qword ptr [rbx + 0x40], 0
006b638a mov      byte ptr [rbx + 0x30], 0
006b638e cmp      qword ptr [rbx + 0x20], 0x10
006b6393 jb       0x6b639e
006b6395 mov      rdi, qword ptr [rbx + 8]
006b6399 call     0xe8c9b0
006b639e mov      qword ptr [rbx + 0x20], 0xf
006b63a6 mov      qword ptr [rbx + 0x18], 0
006b63ae mov      byte ptr [rbx + 8], 0
006b63b2 add      rsp, 8
006b63b6 pop      rbx
006b63b7 pop      rbp
006b63b8 ret      
006b63b9 nop      dword ptr [rax]
006b63c0 add      byte ptr [rax], al
006b63c2 add      byte ptr [rax - 0x7d], cl

006b4f40 mov      eax, 0x6e
006b4f45 ret      
006b4f46 nop      word ptr cs:[rax + rax]

006b3760 push     rbp
006b3761 mov      rbp, rsp
006b3764 push     r15
006b3766 push     r14
006b3768 push     rbx
006b3769 push     rax
006b376a mov      r14d, esi
006b376d mov      rbx, rdi
006b3770 movzx    r15d, r14b
006b3774 mov      esi, r15d
006b3777 call     0x61aed0
006b377c mov      rdi, qword ptr [rbx + 0x1a8]
006b3783 test     rdi, rdi
006b3786 je       0x6b3790
006b3788 mov      esi, r15d
006b378b call     0x6cdd80
006b3790 mov      rax, qword ptr [rbx + 0x1c0]
006b3797 test     rax, rax
006b379a je       0x6b37b6
006b379c mov      rdi, qword ptr [rax + 8]
006b37a0 mov      esi, r15d
006b37a3 call     0x6cdd80
006b37a8 mov      rdi, qword ptr [rbx + 0x1c0]
006b37af xor      esi, esi
006b37b1 call     0x6b6420
006b37b6 mov      rax, qword ptr [rbx + 0x1c8]
006b37bd test     rax, rax
006b37c0 je       0x6b37df
006b37c2 mov      rdi, qword ptr [rax + 8]
006b37c6 mov      esi, r15d
006b37c9 call     0x6cdd80
006b37ce mov      rdi, qword ptr [rbx + 0x1c8]
006b37d5 mov      esi, 3
006b37da call     0x6b6420
006b37df test     r14b, r14b
006b37e2 je       0x6b3839
006b37e4 xor      esi, esi
006b37e6 mov      rdi, rbx
006b37e9 call     0x6b3880
006b37ee mov      rdi, rbx
006b37f1 call     0x619920
006b37f6 lea      rcx, [rip - 0x1dd] @0x6b3620 [e97b0d000066662e]
006b37fd mov      esi, 1
006b3802 xor      r8d, r8d
006b3805 mov      rdi, rax
006b3808 mov      rdx, rbx
006b380b call     0x61af50
006b3810 mov      rdi, rbx
006b3813 call     0x619920
006b3818 lea      rcx, [rip - 0x1ef] @0x6b3630 [8b4e10b00183f901]
006b381f xor      esi, esi
006b3821 xor      r8d, r8d
006b3824 mov      rdi, rax
006b3827 mov      rdx, rbx
006b382a add      rsp, 8
006b382e pop      rbx
006b382f pop      r14
006b3831 pop      r15
006b3833 pop      rbp
006b3834 jmp      0x61af50
006b3839 mov      rdi, rbx
006b383c call     0x619920
006b3841 lea      rcx, [rip - 0x228] @0x6b3620 [e97b0d000066662e]
006b3848 mov      esi, 1
006b384d mov      rdi, rax
006b3850 mov      rdx, rbx
006b3853 call     0x61b0d0
006b3858 mov      rdi, rbx
006b385b call     0x619920
006b3860 lea      rcx, [rip - 0x237] @0x6b3630 [8b4e10b00183f901]
006b3867 xor      esi, esi
006b3869 mov      rdi, rax
006b386c mov      rdx, rbx
006b386f add      rsp, 8
006b3873 pop      rbx
006b3874 pop      r14
006b3876 pop      r15
006b3878 pop      rbp
006b3879 jmp      0x61b0d0
006b387e nop      

