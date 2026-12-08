---
title: JVM performance notes
tags: performance, jit, memory, cache, 2d array, string concatenation, exceptions, gc, time limit
---
- **Memory**: `LongArray(10_000_000)` = 80 MB, `IntArray` = 40 MB. A boxed `Long` costs ~16 B + an 8 B
  reference. `Array<IntArray>(n) { IntArray(m) }` has one object per row; a flat `IntArray(n * m)` indexed
  `i * m + j` is smaller and faster.
- **Loop order**: iterate the last index innermost (`for (i) for (j) a[i][j]`); cache misses dominate big loops.
- **Strings**: never `s += c` in a loop (O(n²)); use `StringBuilder` / `CharArray`.
- **Exceptions are expensive** to create — don't use them for control flow.
- **JIT warm-up**: the first few ms run interpreted; tiny inputs are dominated by JVM start-up (~0.1-0.2 s),
  which is why Codeforces time limits feel tighter for Kotlin on easy problems — nothing to do about it.
- **GC**: allocating millions of small objects (Pairs, boxed numbers, lambdas capturing state) inside the main
  loop is the usual cause of "TL on test 40 with n = 2·10⁵".
- **Recursion** is fine (and fast) for depth ≤ 10⁶ with the template's big stack; iterative versions mainly
  save memory.

Measured on this repo's snippets (2-core cloud VM, after warm-up — see `./scripts/bench.sh`): SegTree 10⁶ ops
≈ 0.1 s, specialised lazy segtree ≈ 0.6 s, boxed generic lazy segtree ≈ 4-5 s (!), Dijkstra on 2·10⁵/4·10⁵
≈ 0.13 s, NTT of two 5·10⁵ polynomials ≈ 0.2 s.
