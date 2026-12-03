002d4140 push     rbp
002d4141 mov      rbp, rsp
002d4144 push     r14
002d4146 push     rbx
002d4147 mov      r14, rdi
002d414a mov      edi, 0x98
002d414f call     0xe8c980
002d4154 lea      rcx, [rip + 0xf403b5] @0x1214510
002d415b mov      rbx, rax
002d415e vxorps   xmm0, xmm0, xmm0
002d4162 mov      rdi, rbx
002d4165 mov      rsi, qword ptr [rcx]
002d4168 call     0x297d80
002d416d mov      qword ptr [r14 + 0x20], rbx
002d4171 mov      word ptr [r14 + 0x28], 0x101
002d4178 pop      rbx
002d4179 pop      r14
002d417b pop      rbp
002d417c ret      
002d417d nop      dword ptr [rax]

002d41c0 push     rbp
002d41c1 mov      rbp, rsp
002d41c4 push     r15
002d41c6 push     r14
002d41c8 push     r12
002d41ca push     rbx
002d41cb lea      rcx, [rip + 0xf6d976] @0x1241b48
002d41d2 mov      rbx, rdi
002d41d5 mov      rax, qword ptr [rbx + 0x10]
002d41d9 cmp      rax, qword ptr [rcx]
002d41dc je       0x2d4223
002d41de mov      edi, 0xe0
002d41e3 call     0xe8c980
002d41e8 mov      r15, qword ptr [rbx + 8]
002d41ec mov      r14, rax
002d41ef mov      rdi, r15
002d41f2 call     0x33e950
002d41f7 mov      rcx, qword ptr [rax]
002d41fa mov      rdi, rax
002d41fd call     qword ptr [rcx + 0x190]
002d4203 mov      rdi, qword ptr [rbx + 8]
002d4207 mov      r12b, al
002d420a call     0x350790
002d420f movzx    edx, r12b
002d4213 mov      rdi, r14
002d4216 mov      rsi, r15
002d4219 mov      rcx, rax
002d421c call     0x2d6490
002d4221 jmp      0x2d4266
002d4223 mov      edi, 0x30
002d4228 call     0xe8c980
002d422d mov      r15, qword ptr [rbx + 8]
002d4231 mov      r14, rax
002d4234 mov      rdi, r15
002d4237 call     0x33e950
002d423c mov      rcx, qword ptr [rax]
002d423f mov      rdi, rax
002d4242 call     qword ptr [rcx + 0x190]
002d4248 mov      rdi, qword ptr [rbx + 8]
002d424c mov      r12b, al
002d424f call     0x350790
002d4254 movzx    edx, r12b
002d4258 mov      rdi, r14
002d425b mov      rsi, r15
002d425e mov      rcx, rax
002d4261 call     0x2d4f00
002d4266 mov      rax, r14
002d4269 pop      rbx
002d426a pop      r12
002d426c pop      r14
002d426e pop      r15
002d4270 pop      rbp
002d4271 ret      
002d4272 nop      word ptr cs:[rax + rax]

002d4280 xor      eax, eax
002d4282 ret      
002d4283 nop      word ptr cs:[rax + rax]

002d4290 xor      eax, eax
002d4292 ret      
002d4293 nop      word ptr cs:[rax + rax]

002d42a0 vmovss   xmm0, dword ptr [rip + 0xc0b4c8] @0xedf770 [0000003f4e006f00]
002d42a8 ret      
002d42a9 nop      dword ptr [rax]

002d42b0 xor      eax, eax
002d42b2 ret      
002d42b3 nop      word ptr cs:[rax + rax]

002d42c0 mov      al, 1
002d42c2 ret      
002d42c3 nop      word ptr cs:[rax + rax]

002d42d0 push     rbp
002d42d1 mov      rbp, rsp
002d42d4 push     r14
002d42d6 push     rbx
002d42d7 mov      edi, 0x78
002d42dc mov      r14, rsi
002d42df call     0xe8c980
002d42e4 mov      rbx, rax
002d42e7 mov      rsi, r14
002d42ea mov      rdi, rbx
002d42ed call     0x5f1840
002d42f2 lea      rax, [rip + 0xe6ccd7] @0x1140fd0
002d42f9 add      rax, 0x10
002d42fd mov      qword ptr [rbx], rax
002d4300 mov      rax, rbx
002d4303 pop      rbx
002d4304 pop      r14
002d4306 pop      rbp
002d4307 ret      
002d4308 nop      dword ptr [rax + rax]

002d4310 lea      rax, [rip + 0xf45c71] @0x1219f88
002d4317 mov      rax, qword ptr [rax]
002d431a ret      
002d431b nop      dword ptr [rax + rax]
002d4320 pop      rbx
002d4321 pop      rbp
002d4322 ret      
002d4323 nop      word ptr cs:[rax + rax]

002d4370 push     rbp
002d4371 mov      rbp, rsp
002d4374 push     rbx
002d4375 push     rax
002d4376 mov      rbx, rdi
002d4379 mov      rdi, qword ptr [rbx + 8]
002d437d call     0x33e950
002d4382 mov      rcx, qword ptr [rax]
002d4385 mov      rdi, rax
002d4388 call     qword ptr [rcx + 0x260]
002d438e mov      rdi, qword ptr [rbx + 8]
002d4392 vcvtsi2ss xmm0, xmm0, eax
002d4396 vmovss   dword ptr [rbp - 0xc], xmm0
002d439b call     0x33e950
002d43a0 mov      rcx, qword ptr [rax]
002d43a3 mov      rdi, rax
002d43a6 call     qword ptr [rcx + 0x280]
002d43ac vmovss   xmm1, dword ptr [rbp - 0xc]
002d43b1 vxorps   xmm0, xmm0, xmm0
002d43b5 vcvtsi2ss xmm0, xmm0, eax
002d43b9 vdivss   xmm0, xmm1, xmm0
002d43bd vroundss xmm0, xmm0, xmm0, 2
002d43c3 vcvttss2si eax, xmm0
002d43c7 add      rsp, 8
002d43cb pop      rbx
002d43cc pop      rbp
002d43cd ret      
002d43ce nop      

002d43d0 push     rbp
002d43d1 mov      rbp, rsp
002d43d4 call     0x2110e0
002d43d9 movabs   rcx, 0x405fc00000000000
002d43e3 mov      qword ptr [rax + 0x20], rcx
002d43e7 pop      rbp
002d43e8 ret      
002d43e9 nop      dword ptr [rax]

002d43f0 push     rbp
002d43f1 mov      rbp, rsp
002d43f4 call     0x9defb0
002d43f9 mov      rdi, rax
002d43fc call     0x9eb970
002d4401 mov      esi, 0x1a8
002d4406 mov      rdi, rax
002d4409 pop      rbp
002d440a jmp      0x7ca060
002d440f nop      
002d4410 push     rbp
002d4411 mov      rbp, rsp
002d4414 push     r15
002d4416 push     r14
002d4418 push     rbx
002d4419 push     rax
002d441a lea      rbx, [rip + 0xf68510] @0x123c931
002d4421 mov      rdi, rbx
002d4424 call     0xe8c9c0
002d4429 lea      r14, [rip + 0xf2e340] @0x1202770
002d4430 mov      rdi, qword ptr [rip + 0xf23c31] @0x11f8068
002d4437 mov      rsi, rbx
002d443a mov      rdx, r14
002d443d call     0xe8c9d0
002d4442 lea      rbx, [rip + 0xf684e9] @0x123c932
002d4449 mov      rdi, rbx
002d444c call     0xe8c9e0
002d4451 mov      rdi, qword ptr [rip + 0xf23c18] @0x11f8070
002d4458 mov      rsi, rbx
002d445b mov      rdx, r14
002d445e call     0xe8c9d0
002d4463 lea      rbx, [rip + 0xc0b30a] @0xedf774 [4e006f0053006d00]
002d446a mov      qword ptr [rip + 0xf684eb], 7 @0x123c960
002d4475 mov      qword ptr [rip + 0xf684d8], 0 @0x123c958
002d4480 lea      r15, [rip + 0xf684b9] @0x123c940
002d4487 mov      word ptr [rip + 0xf684b8], 0 @0x123c948
002d4490 mov      rdi, rbx
002d4493 call     0xe8ca40
002d4498 mov      rdi, r15
002d449b mov      rsi, rbx
002d449e mov      rdx, rax
002d44a1 call     0xc17540
002d44a6 lea      rbx, [rip + 0xc0b2e1] @0xedf78e [5300700065006300]
002d44ad mov      qword ptr [rip + 0xf684d0], 7 @0x123c988
002d44b8 mov      qword ptr [rip + 0xf684bd], 0 @0x123c980
002d44c3 lea      r15, [rip + 0xf6849e] @0x123c968
002d44ca mov      word ptr [rip + 0xf6849d], 0 @0x123c970
002d44d3 mov      rdi, rbx
002d44d6 call     0xe8ca40
002d44db mov      rdi, r15
002d44de mov      rsi, rbx
002d44e1 mov      rdx, rax
002d44e4 call     0xc17540
002d44e9 lea      rbx, [rip + 0xc0b2b8] @0xedf7a8 [52006f0075006e00]
002d44f0 mov      qword ptr [rip + 0xf684b5], 7 @0x123c9b0
002d44fb mov      qword ptr [rip + 0xf684a2], 0 @0x123c9a8
002d4506 lea      r15, [rip + 0xf68483] @0x123c990
002d450d mov      word ptr [rip + 0xf68482], 0 @0x123c998
002d4516 mov      rdi, rbx
002d4519 call     0xe8ca40
002d451e mov      rdi, r15
002d4521 mov      rsi, rbx
002d4524 mov      rdx, rax
002d4527 call     0xc17540
002d452c lea      rbx, [rip + 0xc0b28d] @0xedf7c0 [4d00610078005000]
002d4533 mov      qword ptr [rip + 0xf6849a], 7 @0x123c9d8
002d453e mov      qword ptr [rip + 0xf68487], 0 @0x123c9d0
002d4549 lea      r15, [rip + 0xf68468] @0x123c9b8
002d4550 mov      word ptr [rip + 0xf68467], 0 @0x123c9c0
002d4559 mov      rdi, rbx
002d455c call     0xe8ca40
002d4561 mov      rdi, r15
002d4564 mov      rsi, rbx
002d4567 mov      rdx, rax
002d456a call     0xc17540
002d456f lea      rbx, [rip + 0xc0b260] @0xedf7d6 [430065006e007400]
002d4576 mov      qword ptr [rip + 0xf6847f], 7 @0x123ca00
002d4581 mov      qword ptr [rip + 0xf6846c], 0 @0x123c9f8
002d458c lea      r15, [rip + 0xf6844d] @0x123c9e0
002d4593 mov      word ptr [rip + 0xf6844c], 0 @0x123c9e8
002d459c mov      rdi, rbx
002d459f call     0xe8ca40
002d45a4 mov      rdi, r15
002d45a7 mov      rsi, rbx
002d45aa mov      rdx, rax
002d45ad call     0xc17540
002d45b2 lea      rbx, [rip + 0xc0b235] @0xedf7ee [50006f0069006e00]
002d45b9 mov      qword ptr [rip + 0xf68464], 7 @0x123ca28
002d45c4 mov      qword ptr [rip + 0xf68451], 0 @0x123ca20
002d45cf lea      r15, [rip + 0xf68432] @0x123ca08
002d45d6 mov      word ptr [rip + 0xf68431], 0 @0x123ca10
002d45df mov      rdi, rbx
002d45e2 call     0xe8ca40
002d45e7 mov      rdi, r15
002d45ea mov      rsi, rbx
002d45ed mov      rdx, rax
002d45f0 call     0xc17540
002d45f5 lea      rbx, [rip + 0xc0b20c] @0xedf808 [50006f0077006500]
002d45fc mov      qword ptr [rip + 0xf68449], 7 @0x123ca50
002d4607 mov      qword ptr [rip + 0xf68436], 0 @0x123ca48
002d4612 lea      r15, [rip + 0xf68417] @0x123ca30
002d4619 mov      word ptr [rip + 0xf68416], 0 @0x123ca38
002d4622 mov      rdi, rbx
002d4625 call     0xe8ca40
002d462a mov      rdi, r15
002d462d mov      rsi, rbx
002d4630 mov      rdx, rax
002d4633 call     0xc17540
002d4638 lea      rbx, [rip + 0xc0b1e7] @0xedf826 [45006e0061006200]
002d463f mov      qword ptr [rip + 0xf6842e], 7 @0x123ca78
002d464a mov      qword ptr [rip + 0xf6841b], 0 @0x123ca70
002d4655 lea      r15, [rip + 0xf683fc] @0x123ca58
002d465c mov      word ptr [rip + 0xf683fb], 0 @0x123ca60
002d4665 mov      rdi, rbx
002d4668 call     0xe8ca40
002d466d mov      rdi, r15
002d4670 mov      rsi, rbx
002d4673 mov      rdx, rax
002d4676 call     0xc17540
002d467b lea      rbx, [rip + 0xc0b1be] @0xedf840 [4900730054006500]
002d4682 mov      qword ptr [rip + 0xf68413], 7 @0x123caa0
002d468d mov      qword ptr [rip + 0xf68400], 0 @0x123ca98
002d4698 lea      r15, [rip + 0xf683e1] @0x123ca80
002d469f mov      word ptr [rip + 0xf683e0], 0 @0x123ca88
002d46a8 mov      rdi, rbx
002d46ab call     0xe8ca40
002d46b0 mov      rdi, r15
002d46b3 mov      rsi, rbx
002d46b6 mov      rdx, rax
002d46b9 call     0xc17540
002d46be lea      rdi, [rip - 0x775] @0x2d3f50 [5548833d478bf600]
002d46c5 xor      esi, esi
002d46c7 mov      rdx, r14
002d46ca add      rsp, 8
002d46ce pop      rbx
002d46cf pop      r14
002d46d1 pop      r15
002d46d3 pop      rbp
002d46d4 jmp      0xe8c9d0
002d46d9 nop      
002d46da nop      
002d46db nop      
002d46dc nop      
002d46dd nop      
002d46de nop      
002d46df nop      
002d46e0 push     rbp
002d46e1 cmp      qword ptr [rip + 0xf68537], 8 @0x123cc20
002d46e9 mov      rbp, rsp
002d46ec jb       0x2d46fa
002d46ee mov      rdi, qword ptr [rip + 0xf68513] @0x123cc08
002d46f5 call     0xe8c9b0
002d46fa mov      qword ptr [rip + 0xf6851b], 7 @0x123cc20
002d4705 mov      qword ptr [rip + 0xf68508], 0 @0x123cc18
002d4710 mov      word ptr [rip + 0xf684ef], 0 @0x123cc08
002d4719 cmp      qword ptr [rip + 0xf684d7], 8 @0x123cbf8
002d4721 jb       0x2d472f
002d4723 mov      rdi, qword ptr [rip + 0xf684b6] @0x123cbe0
002d472a call     0xe8c9b0
002d472f mov      qword ptr [rip + 0xf684be], 7 @0x123cbf8
002d473a mov      qword ptr [rip + 0xf684ab], 0 @0x123cbf0
002d4745 mov      word ptr [rip + 0xf68492], 0 @0x123cbe0
002d474e cmp      qword ptr [rip + 0xf6847a], 8 @0x123cbd0
002d4756 jb       0x2d4764
002d4758 mov      rdi, qword ptr [rip + 0xf68459] @0x123cbb8
002d475f call     0xe8c9b0
002d4764 mov      qword ptr [rip + 0xf68461], 7 @0x123cbd0
002d476f mov      qword ptr [rip + 0xf6844e], 0 @0x123cbc8
002d477a mov      word ptr [rip + 0xf68435], 0 @0x123cbb8
002d4783 cmp      qword ptr [rip + 0xf6841d], 8 @0x123cba8
002d478b jb       0x2d4799
002d478d mov      rdi, qword ptr [rip + 0xf683fc] @0x123cb90
002d4794 call     0xe8c9b0
002d4799 mov      qword ptr [rip + 0xf68404], 7 @0x123cba8
002d47a4 mov      qword ptr [rip + 0xf683f1], 0 @0x123cba0
002d47af mov      word ptr [rip + 0xf683d8], 0 @0x123cb90
002d47b8 cmp      qword ptr [rip + 0xf683c0], 8 @0x123cb80
002d47c0 jb       0x2d47ce
002d47c2 mov      rdi, qword ptr [rip + 0xf6839f] @0x123cb68
002d47c9 call     0xe8c9b0
002d47ce mov      qword ptr [rip + 0xf683a7], 7 @0x123cb80
002d47d9 mov      qword ptr [rip + 0xf68394], 0 @0x123cb78
002d47e4 mov      word ptr [rip + 0xf6837b], 0 @0x123cb68
002d47ed cmp      qword ptr [rip + 0xf68363], 8 @0x123cb58
002d47f5 jb       0x2d4803
002d47f7 mov      rdi, qword ptr [rip + 0xf68342] @0x123cb40
002d47fe call     0xe8c9b0
002d4803 mov      qword ptr [rip + 0xf6834a], 7 @0x123cb58
002d480e mov      qword ptr [rip + 0xf68337], 0 @0x123cb50
002d4819 mov      word ptr [rip + 0xf6831e], 0 @0x123cb40
002d4822 cmp      qword ptr [rip + 0xf68306], 8 @0x123cb30
002d482a jb       0x2d4838
002d482c mov      rdi, qword ptr [rip + 0xf682e5] @0x123cb18
002d4833 call     0xe8c9b0
002d4838 mov      qword ptr [rip + 0xf682ed], 7 @0x123cb30
002d4843 mov      qword ptr [rip + 0xf682da], 0 @0x123cb28
002d484e mov      word ptr [rip + 0xf682c1], 0 @0x123cb18
002d4857 cmp      qword ptr [rip + 0xf682a9], 8 @0x123cb08
002d485f jb       0x2d486d
002d4861 mov      rdi, qword ptr [rip + 0xf68288] @0x123caf0
002d4868 call     0xe8c9b0
002d486d mov      qword ptr [rip + 0xf68290], 7 @0x123cb08
002d4878 mov      qword ptr [rip + 0xf6827d], 0 @0x123cb00
002d4883 mov      word ptr [rip + 0xf68264], 0 @0x123caf0
002d488c cmp      qword ptr [rip + 0xf6824c], 8 @0x123cae0
002d4894 jb       0x2d48a2
002d4896 mov      rdi, qword ptr [rip + 0xf6822b] @0x123cac8
002d489d call     0xe8c9b0
002d48a2 mov      qword ptr [rip + 0xf68233], 7 @0x123cae0
002d48ad mov      qword ptr [rip + 0xf68220], 0 @0x123cad8
002d48b8 mov      word ptr [rip + 0xf68207], 0 @0x123cac8
002d48c1 pop      rbp
002d48c2 ret      
002d48c3 nop      word ptr cs:[rax + rax]

00210b90 push     rbp
00210b91 mov      rbp, rsp
00210b94 push     r15
00210b96 push     r14
00210b98 push     rbx
00210b99 sub      rsp, 0x18
00210b9d mov      r15, qword ptr [rip + 0xfe74dc] @0x11f8080
00210ba4 mov      eax, edx
00210ba6 lea      r14, [rbp - 0x30]
00210baa mov      rbx, rdi
00210bad xor      edx, edx
00210baf mov      rdi, r14
00210bb2 mov      rcx, qword ptr [r15]
00210bb5 mov      qword ptr [rbp - 0x20], rcx
00210bb9 mov      ecx, eax
00210bbb call     0x5829e0
00210bc0 mov      rdi, qword ptr [rbx + 8]
00210bc4 mov      rsi, r14
00210bc7 mov      rax, qword ptr [rdi]
00210bca call     qword ptr [rax + 0x50]
00210bcd mov      rcx, qword ptr [rax]
00210bd0 mov      rdi, rax
00210bd3 call     qword ptr [rcx + 0xa0]
00210bd9 mov      cl, al
00210bdb mov      al, 1
00210bdd test     cl, cl
00210bdf jne      0x210c07
00210be1 mov      rdi, qword ptr [rbx + 8]
00210be5 lea      rsi, [rbp - 0x30]
00210be9 call     0x340180
00210bee mov      rcx, qword ptr [rax]
00210bf1 mov      rdi, rax
00210bf4 call     qword ptr [rcx + 0x158]
00210bfa lea      rcx, [rip + 0xffa7df] @0x120b3e0
00210c01 cmp      rax, qword ptr [rcx]
00210c04 sete     al
00210c07 mov      rcx, qword ptr [r15]
00210c0a cmp      rcx, qword ptr [rbp - 0x20]
00210c0e jne      0x210c1b
00210c10 add      rsp, 0x18
00210c14 pop      rbx
00210c15 pop      r14
00210c17 pop      r15
00210c19 pop      rbp
00210c1a ret      
00210c1b call     0xe8ca50
00210c20 nop      
00210c21 nop      word ptr cs:[rax + rax]

00211040 xor      eax, eax
00211042 ret      
00211043 nop      word ptr cs:[rax + rax]

002110a0 push     rbp
002110a1 mov      rbp, rsp
002110a4 push     r14
002110a6 push     rbx
002110a7 mov      edi, 0x78
002110ac mov      r14, rsi
002110af call     0xe8c980
002110b4 mov      rbx, rax
002110b7 mov      rsi, r14
002110ba mov      rdi, rbx
002110bd call     0x5f1840
002110c2 mov      rax, rbx
002110c5 pop      rbx
002110c6 pop      r14
002110c8 pop      rbp
002110c9 ret      
002110ca nop      word ptr [rax + rax]

00211120 push     rbp
00211121 mov      rbp, rsp
00211124 push     rbx
00211125 push     rax
00211126 mov      rax, qword ptr [rdi]
00211129 mov      rbx, rsi
0021112c call     qword ptr [rax + 0xd0]
00211132 vcvttsd2si edx, qword ptr [rax]
00211136 mov      ecx, dword ptr [rbx]
00211138 inc      edx
0021113a cmp      ecx, edx
0021113c jl       0x211181
0021113e vcvttsd2si edx, qword ptr [rax + 0x18]
00211143 add      edx, -2
00211146 cmp      edx, ecx
00211148 jl       0x211181
0021114a vcvttsd2si edx, qword ptr [rax + 8]
0021114f mov      ecx, dword ptr [rbx + 4]
00211152 inc      edx
00211154 cmp      ecx, edx
00211156 jl       0x211181
00211158 vcvttsd2si edx, qword ptr [rax + 0x20]
0021115d cmp      edx, ecx
0021115f jle      0x211181
00211161 vcvttsd2si ecx, qword ptr [rax + 0x10]
00211166 vcvttsd2si eax, qword ptr [rax + 0x28]
0021116b mov      edx, dword ptr [rbx + 8]
0021116e add      eax, -2
00211171 inc      ecx
00211173 cmp      eax, edx
00211175 setge    bl
00211178 cmp      edx, ecx
0021117a setge    al
0021117d and      al, bl
0021117f jmp      0x211183
00211181 xor      eax, eax
00211183 add      rsp, 8
00211187 pop      rbx
00211188 pop      rbp
00211189 ret      
0021118a nop      word ptr [rax + rax]

00211190 push     rbp
00211191 mov      rbp, rsp
00211194 push     r14
00211196 push     rbx
00211197 mov      rax, qword ptr [rdi]
0021119a mov      r14d, edx
0021119d mov      ebx, esi
0021119f call     qword ptr [rax + 0xc8]
002111a5 mov      ecx, eax
002111a7 shr      ecx, 0x1f
002111aa add      ecx, eax
002111ac sar      ecx, 1
002111ae mov      eax, ecx
002111b0 neg      eax
002111b2 cmp      eax, ebx
002111b4 setle    dl
002111b7 cmp      ecx, ebx
002111b9 setg     bl
002111bc and      bl, dl
002111be cmp      eax, r14d
002111c1 setle    al
002111c4 cmp      ecx, r14d
002111c7 setg     cl
002111ca and      al, bl
002111cc and      al, cl
002111ce pop      rbx
002111cf pop      r14
002111d1 pop      rbp
002111d2 ret      
002111d3 nop      word ptr cs:[rax + rax]

