00187840 push     rbp
00187841 mov      rbp, rsp
00187844 push     r14
00187846 push     rbx
00187847 sub      rsp, 0x110
0018784e mov      r14, qword ptr [rip + 0x107082b] @0x11f8080
00187855 mov      rbx, rdi
00187858 mov      edi, 0x18
0018785d vxorps   xmm0, xmm0, xmm0
00187861 mov      rax, qword ptr [r14]
00187864 mov      qword ptr [rbp - 0x18], rax
00187868 vmovups  xmmword ptr [rbx + 8], xmm0
0018786d call     0xe8c980
00187872 test     rax, rax
00187875 je       0x187dca
0018787b vxorps   xmm0, xmm0, xmm0
0018787f mov      qword ptr [rax], rax
00187882 mov      qword ptr [rbx + 8], rax
00187886 mov      qword ptr [rax + 8], rax
0018788a mov      qword ptr [rbp - 0x38], rax
0018788e mov      qword ptr [rbp - 0x20], 0
00187896 lea      rsi, [rbx + 0x18]
0018789a lea      rdi, [rbp - 0x60]
0018789e lea      rcx, [rbp - 0x48]
001878a2 mov      edx, 0x10
001878a7 vmovups  xmmword ptr [rbx + 0x20], xmm0
001878ac mov      qword ptr [rbx + 0x30], 0
001878b4 mov      dword ptr [rbx + 0x48], 0x3f800000
001878bb mov      qword ptr [rbx + 0x28], 0
001878c3 mov      rax, qword ptr [rbp - 0x20]
001878c7 mov      qword ptr [rsp + 0x10], rax
001878cc vmovups  xmm0, xmmword ptr [rbp - 0x30]
001878d1 vmovups  xmmword ptr [rsp], xmm0
001878d6 call     0xc6a730
001878db lea      rsi, [rbp - 0x64]
001878df mov      rdi, rbx
001878e2 mov      qword ptr [rbx + 0x38], 7
001878ea mov      qword ptr [rbx + 0x40], 8
001878f2 mov      dword ptr [rbp - 0x64], 0x1d004001
001878f9 call     0xc69f90
001878fe lea      rsi, [rbp - 0x68]
00187902 mov      rdi, rbx
00187905 mov      dword ptr [rax], 0
0018790b mov      dword ptr [rbp - 0x68], 0xd680004
00187912 call     0xc69f90
00187917 lea      rsi, [rbp - 0x6c]
0018791b mov      rdi, rbx
0018791e mov      dword ptr [rax], 0
00187924 mov      dword ptr [rbp - 0x6c], 0x2d6a0000
0018792b call     0xc69f90
00187930 lea      rsi, [rbp - 0x70]
00187934 mov      rdi, rbx
00187937 mov      dword ptr [rax], 0
0018793d mov      dword ptr [rbp - 0x70], 0x2d690001
00187944 call     0xc69f90
00187949 lea      rsi, [rbp - 0x74]
0018794d mov      rdi, rbx
00187950 mov      dword ptr [rax], 0
00187956 mov      dword ptr [rbp - 0x74], 0x2d690002
0018795d call     0xc69f90
00187962 lea      rsi, [rbp - 0x78]
00187966 mov      rdi, rbx
00187969 mov      dword ptr [rax], 0
0018796f mov      dword ptr [rbp - 0x78], 0x2d690003
00187976 call     0xc69f90
0018797b lea      rsi, [rbp - 0x7c]
0018797f mov      rdi, rbx
00187982 mov      dword ptr [rax], 0
00187988 mov      dword ptr [rbp - 0x7c], 0x2d698001
0018798f call     0xc69f90
00187994 lea      rsi, [rbp - 0x80]
00187998 mov      rdi, rbx
0018799b mov      dword ptr [rax], 0
001879a1 mov      dword ptr [rbp - 0x80], 0x2d698002
001879a8 call     0xc69f90
001879ad lea      rsi, [rbp - 0x84]
001879b4 mov      rdi, rbx
001879b7 mov      dword ptr [rax], 0
001879bd mov      dword ptr [rbp - 0x84], 0x2d6a0001
001879c7 call     0xc69f90
001879cc lea      rsi, [rbp - 0x88]
001879d3 mov      rdi, rbx
001879d6 mov      dword ptr [rax], 0
001879dc mov      dword ptr [rbp - 0x88], 0x2d6c0001
001879e6 call     0xc69f90
001879eb lea      rsi, [rbp - 0x8c]
001879f2 mov      rdi, rbx
001879f5 mov      dword ptr [rax], 0
001879fb mov      dword ptr [rbp - 0x8c], 0x2d680003
00187a05 call     0xc69f90
00187a0a lea      rsi, [rbp - 0x90]
00187a11 mov      rdi, rbx
00187a14 mov      dword ptr [rax], 0
00187a1a mov      dword ptr [rbp - 0x90], 0x2d680005
00187a24 call     0xc69f90
00187a29 lea      rsi, [rbp - 0x94]
00187a30 mov      rdi, rbx
00187a33 mov      dword ptr [rax], 0
00187a39 mov      dword ptr [rbp - 0x94], 0x2d680002
00187a43 call     0xc69f90
00187a48 lea      rsi, [rbp - 0x98]
00187a4f mov      rdi, rbx
00187a52 mov      dword ptr [rax], 0
00187a58 mov      dword ptr [rbp - 0x98], 0x2d6c0003
00187a62 call     0xc69f90
00187a67 lea      rsi, [rbp - 0x9c]
00187a6e mov      rdi, rbx
00187a71 mov      dword ptr [rax], 0
00187a77 mov      dword ptr [rbp - 0x9c], 0x2d580001
00187a81 call     0xc69f90
00187a86 lea      rsi, [rbp - 0xa0]
00187a8d mov      rdi, rbx
00187a90 mov      dword ptr [rax], 0
00187a96 mov      dword ptr [rbp - 0xa0], 0xd102001
00187aa0 call     0xc69f90
00187aa5 lea      rsi, [rbp - 0xa4]
00187aac mov      rdi, rbx
00187aaf mov      dword ptr [rax], 3
00187ab5 mov      dword ptr [rbp - 0xa4], 0xd580002
00187abf call     0xc69f90
00187ac4 lea      rsi, [rbp - 0xa8]
00187acb mov      rdi, rbx
00187ace mov      dword ptr [rax], 0
00187ad4 mov      dword ptr [rbp - 0xa8], 0xd6c0002
00187ade call     0xc69f90
00187ae3 lea      rsi, [rbp - 0xac]
00187aea mov      rdi, rbx
00187aed mov      dword ptr [rax], 0
00187af3 mov      dword ptr [rbp - 0xac], 0xd600001
00187afd call     0xc69f90
00187b02 lea      rsi, [rbp - 0xb0]
00187b09 mov      rdi, rbx
00187b0c mov      dword ptr [rax], 0
00187b12 mov      dword ptr [rbp - 0xb0], 0xd000005
00187b1c call     0xc69f90
00187b21 lea      rsi, [rbp - 0xb4]
00187b28 mov      rdi, rbx
00187b2b mov      dword ptr [rax], 0
00187b31 mov      dword ptr [rbp - 0xb4], 0x5d540007
00187b3b call     0xc69f90
00187b40 lea      rsi, [rbp - 0xb8]
00187b47 mov      rdi, rbx
00187b4a mov      dword ptr [rax], 0
00187b50 mov      dword ptr [rbp - 0xb8], 0x5d540005
00187b5a call     0xc69f90
00187b5f lea      rsi, [rbp - 0xbc]
00187b66 mov      rdi, rbx
00187b69 mov      dword ptr [rax], 0
00187b6f mov      dword ptr [rbp - 0xbc], 0x5d560001
00187b79 call     0xc69f90
00187b7e lea      rsi, [rbp - 0xc0]
00187b85 mov      rdi, rbx
00187b88 mov      dword ptr [rax], 0
00187b8e mov      dword ptr [rbp - 0xc0], 0x5d540001
00187b98 call     0xc69f90
00187b9d lea      rsi, [rbp - 0xc4]
00187ba4 mov      rdi, rbx
00187ba7 mov      dword ptr [rax], 0
00187bad mov      dword ptr [rbp - 0xc4], 0x5d540003
00187bb7 call     0xc69f90
00187bbc lea      rsi, [rbp - 0xc8]
00187bc3 mov      rdi, rbx
00187bc6 mov      dword ptr [rax], 0
00187bcc mov      dword ptr [rbp - 0xc8], 0x4d54000b
00187bd6 call     0xc69f90
00187bdb lea      rsi, [rbp - 0xcc]
00187be2 mov      rdi, rbx
00187be5 mov      dword ptr [rax], 0
00187beb mov      dword ptr [rbp - 0xcc], 0x5d001001
00187bf5 call     0xc69f90
00187bfa lea      rsi, [rbp - 0xd0]
00187c01 mov      rdi, rbx
00187c04 mov      dword ptr [rax], 0
00187c0a mov      dword ptr [rbp - 0xd0], 0x5d540002
00187c14 call     0xc69f90
00187c19 lea      rsi, [rbp - 0xd4]
00187c20 mov      rdi, rbx
00187c23 mov      dword ptr [rax], 0
00187c29 mov      dword ptr [rbp - 0xd4], 0x5d544000
00187c33 call     0xc69f90
00187c38 lea      rsi, [rbp - 0xd8]
00187c3f mov      rdi, rbx
00187c42 mov      dword ptr [rax], 2
00187c48 mov      dword ptr [rbp - 0xd8], 0x5d108001
00187c52 call     0xc69f90
00187c57 lea      rsi, [rbp - 0xdc]
00187c5e mov      rdi, rbx
00187c61 mov      dword ptr [rax], 0
00187c67 mov      dword ptr [rbp - 0xdc], 0x5d550001
00187c71 call     0xc69f90
00187c76 lea      rsi, [rbp - 0xe0]
00187c7d mov      rdi, rbx
00187c80 mov      dword ptr [rax], 0
00187c86 mov      dword ptr [rbp - 0xe0], 0x5d540004
00187c90 call     0xc69f90
00187c95 lea      rsi, [rbp - 0xe4]
00187c9c mov      rdi, rbx
00187c9f mov      dword ptr [rax], 0
00187ca5 mov      dword ptr [rbp - 0xe4], 0x5d540401
00187caf call     0xc69f90
00187cb4 lea      rsi, [rbp - 0xe8]
00187cbb mov      rdi, rbx
00187cbe mov      dword ptr [rax], 0
00187cc4 mov      dword ptr [rbp - 0xe8], 0x5d540402
00187cce call     0xc69f90
00187cd3 lea      rsi, [rbp - 0xec]
00187cda mov      rdi, rbx
00187cdd mov      dword ptr [rax], 0
00187ce3 mov      dword ptr [rbp - 0xec], 0x5d540403
00187ced call     0xc69f90
00187cf2 lea      rsi, [rbp - 0xf0]
00187cf9 mov      rdi, rbx
00187cfc mov      dword ptr [rax], 0
00187d02 mov      dword ptr [rbp - 0xf0], 0x5d108000
00187d0c call     0xc69f90
00187d11 lea      rsi, [rbp - 0xf4]
00187d18 mov      rdi, rbx
00187d1b mov      dword ptr [rax], 0
00187d21 mov      dword ptr [rbp - 0xf4], 0x5d560000
00187d2b call     0xc69f90
00187d30 lea      rsi, [rbp - 0xf8]
00187d37 mov      rdi, rbx
00187d3a mov      dword ptr [rax], 0
00187d40 mov      dword ptr [rbp - 0xf8], 0x5d540006
00187d4a call     0xc69f90
00187d4f lea      rsi, [rbp - 0xfc]
00187d56 mov      rdi, rbx
00187d59 mov      dword ptr [rax], 0
00187d5f mov      dword ptr [rbp - 0xfc], 0x5d550000
00187d69 call     0xc69f90
00187d6e lea      rsi, [rbp - 0x100]
00187d75 mov      rdi, rbx
00187d78 mov      dword ptr [rax], 0
00187d7e mov      dword ptr [rbp - 0x100], 0x5d550002
00187d88 call     0xc69f90
00187d8d lea      rsi, [rbp - 0x104]
00187d94 mov      rdi, rbx
00187d97 mov      dword ptr [rax], 0
00187d9d mov      dword ptr [rbp - 0x104], 0x5d550003
00187da7 call     0xc69f90
00187dac mov      dword ptr [rax], 0
00187db2 mov      rax, qword ptr [r14]
00187db5 cmp      rax, qword ptr [rbp - 0x18]
00187db9 jne      0x187dd1
00187dbb mov      rax, rbx
00187dbe add      rsp, 0x110
00187dc5 pop      rbx
00187dc6 pop      r14
00187dc8 pop      rbp
00187dc9 ret      
00187dca call     0xe8ca20
00187dcf ud2      
00187dd1 call     0xe8ca50
00187dd6 nop      
00187dd7 nop      word ptr [rax + rax]

