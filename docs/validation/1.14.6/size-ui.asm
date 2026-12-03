0088ecc0 push     rbp
0088ecc1 mov      rbp, rsp
0088ecc4 push     r15
0088ecc6 push     r14
0088ecc8 push     r13
0088ecca push     r12
0088eccc push     rbx
0088eccd sub      rsp, 0xc8
0088ecd4 mov      rax, qword ptr [rip + 0x9693a5] @0x11f8080
0088ecdb mov      rbx, rdi
0088ecde mov      rax, qword ptr [rax]
0088ece1 mov      qword ptr [rbp - 0x30], rax
0088ece5 call     0x9defb0
0088ecea mov      esi, dword ptr [rbx + 0x1314]
0088ecf0 mov      r14, rax
0088ecf3 test     esi, esi
0088ecf5 je       0x88ed0c
0088ecf7 mov      rdi, qword ptr [r14 + 0x2b0]
0088ecfe call     0xafe0b0
0088ed03 test     rax, rax
0088ed06 je       0x88ef4d
0088ed0c mov      byte ptr [rbx + 0x1448], 1
0088ed13 cmp      byte ptr [rbx + 0x1356], 0
0088ed1a jne      0x88ed29
0088ed1c cmp      byte ptr [rbx + 0x1357], 0
0088ed23 je       0x88f025
0088ed29 mov      r15d, dword ptr [rbx + 0x14c]
0088ed30 mov      r13d, dword ptr [rbx + 0x135c]
0088ed37 lea      r12, [rbp - 0x70]
0088ed3b mov      rdi, r12
0088ed3e call     0xba8610
0088ed43 lea      rax, [rip + 0xa65b8e] @0x12f48d8
0088ed4a mov      ecx, 1
0088ed4f mov      esi, r15d
0088ed52 mov      rdx, r12
0088ed55 mov      rdi, qword ptr [rax]
0088ed58 mov      rax, qword ptr [rdi]
0088ed5b call     qword ptr [rax + 0x90]
0088ed61 lea      r12, [rip + 0xa11988] @0x12a06f0
0088ed68 vmovups  xmm1, xmmword ptr [rbp - 0x64]
0088ed6d vmovups  xmm0, xmmword ptr [rbp - 0x70]
0088ed72 lea      r15, [rbp - 0x50]
0088ed76 lea      rdi, [rbp - 0xb0]
0088ed7d mov      rdx, r15
0088ed80 mov      rsi, r12
0088ed83 vmovups  xmmword ptr [rbp - 0x44], xmm1
0088ed88 vmovaps  xmmword ptr [rbp - 0x50], xmm0
0088ed8d mov      dword ptr [rbp - 0x34], r13d
0088ed91 call     0xdc6ee0
0088ed96 mov      rax, qword ptr [rbp - 0xa0]
0088ed9d cmp      rax, qword ptr [r12 + 8]
0088eda2 jne      0x88edf8
0088eda4 lea      rsi, [rip + 0xa11945] @0x12a06f0
0088edab lea      rdx, [rip + 0x610023] @0xe9edd5 [0000000000000000]
0088edb2 lea      rdi, [rbp - 0x98]
0088edb9 lea      rcx, [rbp - 0xb8]
0088edc0 lea      r8, [rbp - 0xc0]
0088edc7 mov      qword ptr [rbp - 0xb8], r15
0088edce call     0xdc7000
0088edd3 mov      rax, qword ptr [rbp - 0x88]
0088edda vmovups  xmm0, xmmword ptr [rbp - 0x98]
0088ede2 mov      qword ptr [rbp - 0xa0], rax
0088ede9 vmovaps  xmmword ptr [rbp - 0xb0], xmm0
0088edf1 mov      rax, qword ptr [rbp - 0xa0]
0088edf8 mov      ecx, dword ptr [rbx + 0x1370]
0088edfe mov      dword ptr [rax + 0x30], ecx
0088ee01 mov      esi, dword ptr [rbx + 0x14c]
0088ee07 mov      edi, 1
0088ee0c call     0x6fda90
0088ee11 cmp      byte ptr [rbx + 0x149c], 0
0088ee18 je       0x88ee35
0088ee1a movzx    edx, byte ptr [rbx + 0x14a1]
0088ee21 lea      rdi, [rip + 0xa46958] @0x12d5780
0088ee28 mov      esi, 0x17
0088ee2d xor      edx, 1
0088ee30 call     0x7d7ed0
0088ee35 lea      rdi, [rip + 0xa46944] @0x12d5780
0088ee3c movzx    edx, byte ptr [rbx + 0x1348]
0088ee43 mov      esi, 0x16
0088ee48 call     0x7d7ed0
0088ee4d lea      rax, [rip + 0xa65acc] @0x12f4920
0088ee54 movzx    esi, byte ptr [rbx + 0x1348]
0088ee5b mov      r15, qword ptr [rax]
0088ee5e mov      rax, qword ptr [r15]
0088ee61 mov      rdi, r15
0088ee64 call     qword ptr [rax + 0x50]
0088ee67 cmp      byte ptr [rbx + 0x149c], 0
0088ee6e je       0x88eed4
0088ee70 movsxd   rax, dword ptr [rbx + 0x1350]
0088ee77 xor      r12d, r12d
0088ee7a mov      esi, 0
0088ee7f cmp      rax, 4
0088ee83 ja       0x88ee9a
0088ee85 lea      rcx, [rip + 0x60ff54] @0xe9ede0 [0000000003000000]
0088ee8c lea      rdx, [rip + 0x60ff6d] @0xe9ee00 [0000000036000000]
0088ee93 mov      r12d, dword ptr [rcx + rax*4]
0088ee97 mov      esi, dword ptr [rdx + rax*4]
0088ee9a cmp      byte ptr [rbx + 0x1354], 0
0088eea1 lea      r13, [rip + 0xa468d8] @0x12d5780
0088eea8 sete     al
0088eeab movzx    edx, al
0088eeae mov      rdi, r13
0088eeb1 call     0x7effb0
0088eeb6 mov      rdi, r13
0088eeb9 mov      esi, r12d
0088eebc call     0x7effe0
0088eec1 mov      edx, dword ptr [rbx + 0x1350]
0088eec7 mov      esi, 0x14
0088eecc mov      rdi, r13
0088eecf call     0x7d7ed0
0088eed4 mov      esi, dword ptr [rbx + 0x1314]
0088eeda test     esi, esi
0088eedc je       0x88ef12
0088eede mov      rdi, qword ptr [r14 + 0x2b0]
0088eee5 call     0xafe0b0
0088eeea mov      rcx, qword ptr [rax]
0088eeed mov      rdi, rax
0088eef0 call     qword ptr [rcx + 0x150]
0088eef6 mov      qword ptr [rbx + 0x1450], rax
0088eefd test     rax, rax
0088ef00 je       0x88ef12
0088ef02 mov      rdi, rax
0088ef05 call     0x7f9410
0088ef0a test     al, al
0088ef0c je       0x88efbd
0088ef12 lea      rax, [rip + 0xa659bf] @0x12f48d8
0088ef19 mov      rdi, qword ptr [rax]
0088ef1c mov      rax, qword ptr [rdi]
0088ef1f call     qword ptr [rax + 0x128]
0088ef25 test     al, al
0088ef27 jne      0x88ef3c
0088ef29 lea      rdi, [rip + 0xa46850] @0x12d5780
0088ef30 mov      esi, 2
0088ef35 xor      edx, edx
0088ef37 call     0x7d5da0
0088ef3c mov      rax, qword ptr [rbx]
0088ef3f mov      rdi, rbx
0088ef42 call     qword ptr [rax + 0x188]
0088ef48 jmp      0x88f0ee
0088ef4d lea      rcx, [rip + 0xa65984] @0x12f48d8
0088ef54 movabs   rax, 0x4fcbc7e7eac05ed4
0088ef5e mov      qword ptr [rbp - 0xc8], rax
0088ef65 mov      rdi, qword ptr [rcx]
0088ef68 mov      rax, qword ptr [rdi]
0088ef6b call     qword ptr [rax + 0x108]
0088ef71 lea      rcx, [rip - 0x518] @0x88ea60 [554889e541574156]
0088ef78 lea      rdi, [rip + 0xa18f11] @0x12a7e90
0088ef7f mov      qword ptr [rsp + 8], rbx
0088ef84 mov      esi, 0x1e8ee39f
0088ef89 mov      edx, 0x5ab46118
0088ef8e mov      r8d, 2
0088ef94 mov      r9d, eax
0088ef97 mov      qword ptr [rsp], rcx
0088ef9b lea      rcx, [rbp - 0xc8]
0088efa2 mov      dword ptr [rsp + 0x18], 1
0088efaa mov      qword ptr [rsp + 0x10], 0
0088efb3 call     0x8e4340
0088efb8 jmp      0x88f0ee
0088efbd movabs   rax, 0x4fcbc7e7b9a1bf4d
0088efc7 mov      qword ptr [rbp - 0x78], rax
0088efcb mov      r9d, dword ptr [rbx + 0x14c]
0088efd2 cmp      byte ptr [rbx + 0x1356], 0
0088efd9 je       0x88f089
0088efdf lea      rax, [rip - 0x806] @0x88e7e0 [554889e541574156]
0088efe6 lea      rdi, [rip + 0xa18ea3] @0x12a7e90
0088efed lea      rcx, [rbp - 0x78]
0088eff1 mov      esi, 0x3bb3096e
0088eff6 mov      edx, 0xf50904c6
0088effb mov      r8d, 2
0088f001 mov      qword ptr [rsp + 8], rbx
0088f006 mov      qword ptr [rsp], rax
0088f00a mov      dword ptr [rsp + 0x18], 1
0088f012 mov      qword ptr [rsp + 0x10], 0
0088f01b call     0x8e4340
0088f020 jmp      0x88f0d8
0088f025 cmp      byte ptr [rbx + 0x130f], 0
0088f02c jne      0x88f056
0088f02e mov      edi, dword ptr [rbx + 0x14c]
0088f034 cmp      byte ptr [rbx + 0x12f8], 0
0088f03b mov      al, 1
0088f03d jne      0x88f049
0088f03f cmp      byte ptr [rbx + 0x1358], 0
0088f046 setne    al
0088f049 movzx    edx, al
0088f04c mov      esi, 0x13
0088f051 call     0x6fac80
0088f056 mov      edi, dword ptr [rbx + 0x14c]
0088f05c movzx    edx, byte ptr [rbx + 0x12f9]
0088f063 mov      esi, 0x14
0088f068 call     0x6fac80
0088f06d mov      edi, dword ptr [rbx + 0x14c]
0088f073 movzx    edx, byte ptr [rbx + 0x12fa]
0088f07a mov      esi, 0x15
0088f07f call     0x6fac80
0088f084 jmp      0x88ee01
0088f089 lea      rax, [rip - 0x6e0] @0x88e9b0 [554889e553504889]
0088f090 lea      rdi, [rip + 0xa18df9] @0x12a7e90
0088f097 lea      rcx, [rbp - 0x78]
0088f09b mov      esi, 0x3bb3096e
0088f0a0 mov      edx, 0x1cfe436f
0088f0a5 mov      r8d, 2
0088f0ab mov      qword ptr [rsp + 8], rbx
0088f0b0 mov      qword ptr [rsp], rax
0088f0b4 mov      dword ptr [rsp + 0x18], 1
0088f0bc mov      qword ptr [rsp + 0x10], 0
0088f0c5 call     0x8e4340
0088f0ca mov      rax, qword ptr [r15]
0088f0cd mov      esi, 1
0088f0d2 mov      rdi, r15
0088f0d5 call     qword ptr [rax + 0x50]
0088f0d8 lea      rdi, [rip + 0xa466a1] @0x12d5780
0088f0df mov      esi, 2
0088f0e4 mov      edx, 1
0088f0e9 call     0x7d5da0
0088f0ee mov      rax, qword ptr [rip + 0x968f8b] @0x11f8080
0088f0f5 mov      rax, qword ptr [rax]
0088f0f8 cmp      rax, qword ptr [rbp - 0x30]
0088f0fc jne      0x88f110
0088f0fe add      rsp, 0xc8
0088f105 pop      rbx
0088f106 pop      r12
0088f108 pop      r13
0088f10a pop      r14
0088f10c pop      r15
0088f10e pop      rbp
0088f10f ret      
0088f110 call     0xe8ca50
0088f115 nop      
0088f116 nop      word ptr cs:[rax + rax]

