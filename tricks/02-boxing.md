---
title: Avoid boxing (the #1 Kotlin TLE cause)
tags: boxing, performance, IntArray, List<Int>, generics, fun interface, inline, pair, packing, tle
---
On the JVM a generic container holds **objects**. `List<Int>`, `Array<Int>`, `MutableMap<Int, Int>`,
`PriorityQueue<Long>`, `Pair<Int, Int>` and `Int?` all store each number as a separate heap object (16+ bytes,
pointer chasing, GC pressure). Primitive arrays (`IntArray`, `LongArray`, `DoubleArray`, `BooleanArray`,
`CharArray`) do not.

| Instead of | Use |
|---|---|
| `MutableList<Int>` / `ArrayList<Int>` | `IntList` / `LongList` snippet, or a sized `IntArray` |
| `Array<MutableList<Int>>` adjacency | `CSRGraph` snippet |
| `PriorityQueue<Pair<Long, Int>>` | `PrimHeap` snippet |
| `HashMap<Long, Long>` | `LongLongMap` snippet |
| `(Long, Long) -> Long` field / parameter | a `fun interface Op { fun apply(a: Long, b: Long): Long }` |
| `a.map { ... }` on `IntArray` (returns `List<Int>`) | `IntArray(n) { ... }` |
| `Pair<Int, Int>` to sort pairs | pack into one `Long` (below) |

**Why `fun interface`?** A Kotlin function type `(Long, Long) -> Long` compiles to the generic
`Function2<Long, Long, Long>`, whose `invoke(Object, Object): Object` boxes both arguments and the result on every
call. A `fun interface` with primitive parameters compiles to a real `apply(JJ)J` method — the lambda syntax stays
the same:

```kotlin
class SegTree(..., val op: Op) { fun interface Op { fun apply(a: Long, b: Long): Long } }
val st = SegTree(n, 0L) { a, b -> a + b }        // no boxing
```

**`inline` higher-order functions** (`repeat`, `forEach` on arrays/ranges, `firstTrue`, `HLD.path`, `Mo.run`) are
copied into the call site, so their lambdas cost nothing.

**Pack pairs into a Long** to sort them as primitives (lexicographic order on (a, b) for non-negative b < 2³²):

```kotlin
val p = LongArray(n) { (a[it].toLong() shl 32) or b[it].toLong() }   // or template pack(a, b)
p.safeSort()
val first = (p[i] shr 32).toInt(); val second = p[i].toInt()          // or hi(p) / lo(p)
// sort indices by key: (key.toLong() shl 20) or idx  (n < 2^20)
```
If `b` can be negative, add an offset first (e.g. `b + 2_000_000_000L` stored in the low 32 bits).
