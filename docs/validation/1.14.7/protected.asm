0009bb30 push     rbp
0009bb31 mov      rbp, rsp
0009bb34 push     r14
0009bb36 push     rbx
0009bb37 mov      rbx, rdi
0009bb3a mov      rax, qword ptr [rbx + 0x68]
0009bb3e test     rax, rax
0009bb41 je       0x9bb4c
0009bb43 cmp      byte ptr [rax + 0x248], 0
0009bb4a jne      0x9bb8e
0009bb4c vmovsd   xmm0, qword ptr [rbx + 0x88]
0009bb54 call     0x41df00
0009bb59 vmovsd   xmm0, qword ptr [rbx + 0x98]
0009bb61 mov      r14d, eax
0009bb64 call     0x41df00
0009bb69 mov      word ptr [rbx + 0x832], r14w
0009bb71 mov      word ptr [rbx + 0x834], r14w
0009bb79 mov      word ptr [rbx + 0x836], ax
0009bb80 mov      word ptr [rbx + 0x838], ax
0009bb87 mov      byte ptr [rbx + 0x830], 1
0009bb8e pop      rbx
0009bb8f pop      r14
0009bb91 pop      rbp
0009bb92 ret      
0009bb93 nop      word ptr cs:[rax + rax]

0009bb20 mov      al, byte ptr [rdi + 0x830]
0009bb26 ret      
0009bb27 nop      word ptr [rax + rax]

