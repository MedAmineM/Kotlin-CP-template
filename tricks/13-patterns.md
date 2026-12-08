---
title: Round-time patterns
tags: binary search, ternary search, prefix sums, difference array, multi test, two pointers, grid, reset
---
**Multi-test hygiene.** Allocate per test (`IntArray(n)`) rather than clearing huge global arrays — the sum of n is
bounded, the number of tests is not. Read the *whole* test even if you can answer early.

**Binary search on the answer** (template):
```kotlin
val ans = firstTrue(0L, 2_000_000_000_000L) { x -> feasible(x) }   // smallest x in [lo, hi) with feasible(x); hi if none
```

**Ternary search on integers** (unimodal f, minimum):
```kotlin
var lo = L; var hi = R
while (hi - lo > 2) { val m1 = lo + (hi - lo) / 3; val m2 = hi - (hi - lo) / 3; if (f(m1) < f(m2)) hi = m2 else lo = m1 }
val best = (lo..hi).minByOrNull { f(it) }!!
```

**2D prefix sums** — `p[(i+1)*(m+1) + j+1] = a[i][j] + p[i*(m+1)+j+1] + p[(i+1)*(m+1)+j] - p[i*(m+1)+j]`; a flat
`LongArray` is faster than `Array<LongArray>`.

**Difference array** — range add offline: `d[l] += x; d[r] -= x`, then prefix sums.

**Grids** — `val g = grid(n)` reads `n` lines into `Array<CharArray>`; neighbours with
`for (d in 0 until 4) { val x = i + DX[d]; val y = j + DY[d]; if (x in 0 until n && y in 0 until m) ... }`
(`DX/DY` hold 8 directions, the first 4 are orthogonal). Index cells as `i * m + j` for DSU/BFS arrays.

**Two pointers with a min/max** — `SlidingWindow.MinQueue`; fixed windows — `SlidingWindow.min/max`.

**Tree input** — `val (us, vs) = treeEdges(n); val g = CSRGraph(n, us, vs); val (par, order) = g.bfsTree(0)`.
