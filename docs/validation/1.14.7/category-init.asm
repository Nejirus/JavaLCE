0040a070 push     rbp
0040a071 mov      rbp, rsp
0040a074 push     r15
0040a076 push     r14
0040a078 push     r13
0040a07a push     r12
0040a07c push     rbx
0040a07d push     rax
0040a07e mov      edi, 0x18
0040a083 call     0xe8c980
0040a088 lea      r12, [rip + 0xe3e8f1] @0x1248980
0040a08f mov      rbx, rax
0040a092 lea      rax, [rip + 0xe411c7] @0x124b260
0040a099 mov      edi, 0x18
0040a09e mov      dword ptr [rbx], 0x46
0040a0a4 mov      dword ptr [rbx + 4], 0x32
0040a0ab mov      r14, qword ptr [r12]
0040a0af mov      qword ptr [rax], rbx
0040a0b2 mov      qword ptr [rbx + 8], r14
0040a0b6 mov      byte ptr [rbx + 0x10], 0
0040a0ba mov      byte ptr [rbx + 0x11], 0
0040a0be mov      byte ptr [rbx + 0x12], 0
0040a0c2 mov      dword ptr [rbx + 0x14], 0x4d540000
0040a0c9 call     0xe8c980
0040a0ce lea      r15, [rip + 0xe41193] @0x124b268
0040a0d5 mov      edi, 0x18
0040a0da mov      dword ptr [rax], 0xa
0040a0e0 mov      dword ptr [rax + 4], 0x32
0040a0e7 mov      qword ptr [rax + 8], r14
0040a0eb mov      byte ptr [rax + 0x10], 1
0040a0ef mov      byte ptr [rax + 0x11], 1
0040a0f3 mov      byte ptr [rax + 0x12], 0
0040a0f7 mov      dword ptr [rax + 0x14], 0x20000000
0040a0fe mov      qword ptr [r15], rax
0040a101 call     0xe8c980
0040a106 lea      r13, [rip + 0xe41163] @0x124b270
0040a10d mov      edi, 0x18
0040a112 mov      dword ptr [rax], 0xf
0040a118 mov      dword ptr [rax + 4], 0x14
0040a11f mov      qword ptr [rax + 8], r14
0040a123 mov      byte ptr [rax + 0x10], 1
0040a127 mov      byte ptr [rax + 0x11], 0
0040a12b mov      byte ptr [rax + 0x12], 0
0040a12f mov      dword ptr [rax + 0x14], 0xd004000
0040a136 mov      qword ptr [r13], rax
0040a13a call     0xe8c980
0040a13f lea      rcx, [rip + 0xe3e872] @0x12489b8
0040a146 lea      r14, [rip + 0xe4115b] @0x124b2a8
0040a14d lea      rsi, [rip + 0xe41124] @0x124b278
0040a154 mov      dword ptr [rax], 5
0040a15a mov      dword ptr [rax + 4], 0x1e
0040a161 mov      edi, 0x18
0040a166 mov      rcx, qword ptr [rcx]
0040a169 mov      rdx, qword ptr [r14]
0040a16c mov      qword ptr [rsi], rax
0040a16f mov      qword ptr [rax + 8], rcx
0040a173 mov      byte ptr [rax + 0x10], 1
0040a177 mov      byte ptr [rax + 0x11], 0
0040a17b mov      byte ptr [rax + 0x12], 0
0040a17f mov      dword ptr [rax + 0x14], 0xd102000
0040a186 mov      qword ptr [rdx], rbx
0040a189 mov      rax, qword ptr [r15]
0040a18c mov      rdx, qword ptr [r14]
0040a18f mov      qword ptr [rdx + 8], rax
0040a193 mov      rax, qword ptr [r13]
0040a197 mov      rdx, qword ptr [r14]
0040a19a mov      qword ptr [rdx + 0x10], rax
0040a19e mov      rax, qword ptr [rsi]
0040a1a1 mov      rdx, qword ptr [r14]
0040a1a4 mov      qword ptr [rdx + 0x18], rax
0040a1a8 call     0xe8c980
0040a1ad mov      rbx, rax
0040a1b0 lea      rax, [rip + 0xe410c9] @0x124b280
0040a1b7 mov      r13, qword ptr [r12]
0040a1bb mov      edi, 0x18
0040a1c0 mov      dword ptr [rbx], 3
0040a1c6 mov      dword ptr [rbx + 4], 8
0040a1cd mov      qword ptr [rbx + 8], r13
0040a1d1 mov      byte ptr [rbx + 0x10], 1
0040a1d5 mov      byte ptr [rbx + 0x11], 1
0040a1d9 mov      byte ptr [rbx + 0x12], 1
0040a1dd mov      dword ptr [rbx + 0x14], 0xd6c0002
0040a1e4 mov      qword ptr [rax], rbx
0040a1e7 call     0xe8c980
0040a1ec lea      r12, [rip + 0xe41095] @0x124b288
0040a1f3 mov      edi, 0x18
0040a1f8 mov      dword ptr [rax], 2
0040a1fe mov      dword ptr [rax + 4], 8
0040a205 mov      qword ptr [rax + 8], r13
0040a209 mov      byte ptr [rax + 0x10], 1
0040a20d mov      byte ptr [rax + 0x11], 1
0040a211 mov      byte ptr [rax + 0x12], 1
0040a215 mov      dword ptr [rax + 0x14], 0xd680004
0040a21c mov      qword ptr [r12], rax
0040a220 call     0xe8c980
0040a225 lea      r15, [rip + 0xe41064] @0x124b290
0040a22c mov      edi, 0x18
0040a231 mov      dword ptr [rax], 2
0040a237 mov      dword ptr [rax + 4], 2
0040a23e mov      qword ptr [rax + 8], r13
0040a242 mov      byte ptr [rax + 0x10], 1
0040a246 mov      byte ptr [rax + 0x11], 1
0040a24a mov      byte ptr [rax + 0x12], 1
0040a24e mov      dword ptr [rax + 0x14], 0x2d6a0001
0040a255 mov      qword ptr [r15], rax
0040a258 call     0xe8c980
0040a25d mov      dword ptr [rax], 0xf
0040a263 mov      dword ptr [rax + 4], 0x19
0040a26a mov      qword ptr [rax + 8], r13
0040a26e lea      r13, [rip + 0xe41023] @0x124b298
0040a275 mov      edi, 0x18
0040a27a mov      byte ptr [rax + 0x10], 0
0040a27e mov      byte ptr [rax + 0x11], 0
0040a282 mov      byte ptr [rax + 0x12], 1
0040a286 mov      dword ptr [rax + 0x14], 0x5d108000
0040a28d mov      qword ptr [r13], rax
0040a291 call     0xe8c980
0040a296 lea      rcx, [rip + 0xe3e71b] @0x12489b8
0040a29d lea      rsi, [rip + 0xe40ffc] @0x124b2a0
0040a2a4 mov      rdx, qword ptr [r14]
0040a2a7 mov      dword ptr [rax], 0x19
0040a2ad mov      dword ptr [rax + 4], 0x23
0040a2b4 mov      rcx, qword ptr [rcx]
0040a2b7 mov      qword ptr [rsi], rax
0040a2ba mov      qword ptr [rax + 8], rcx
0040a2be mov      byte ptr [rax + 0x10], 0
0040a2c2 mov      byte ptr [rax + 0x11], 0
0040a2c6 mov      byte ptr [rax + 0x12], 1
0040a2ca mov      dword ptr [rax + 0x14], 0x5d544000
0040a2d1 mov      qword ptr [rdx + 0x20], rbx
0040a2d5 mov      rax, qword ptr [r12]
0040a2d9 mov      rdx, qword ptr [r14]
0040a2dc mov      qword ptr [rdx + 0x28], rax
0040a2e0 mov      rax, qword ptr [r15]
0040a2e3 mov      rdx, qword ptr [r14]
0040a2e6 mov      qword ptr [rdx + 0x30], rax
0040a2ea mov      rax, qword ptr [r13]
0040a2ee mov      rdx, qword ptr [r14]
0040a2f1 mov      qword ptr [rdx + 0x38], rax
0040a2f5 mov      rax, qword ptr [rsi]
0040a2f8 mov      rdx, qword ptr [r14]
0040a2fb mov      qword ptr [rdx + 0x40], rax
0040a2ff add      rsp, 8
0040a303 pop      rbx
0040a304 pop      r12
0040a306 pop      r13
0040a308 pop      r14
0040a30a pop      r15
0040a30c pop      rbp
0040a30d ret      
0040a30e nop      
0040a310 adc      al, 0xc3
0040a312 nop      word ptr cs:[rax + rax]

