---
title: HashMap, TreeMap and anti-hash tests
tags: hashmap, treemap, treeset, anti-hash, multiset, getOrDefault, merge, groupingBy, floorKey, ceilingKey
---
**HashMap.** Java 8+ `HashMap` turns a long collision chain into a red-black tree when the keys are `Comparable`
(`Int`, `Long`, `String`), so an anti-hash test degrades it to O(log n) per operation instead of O(n) — not fatal
like `unordered_map`, but slow, and every entry is boxed. Options, fastest first:

1. Sort + binary search / coordinate compression (`Compress` snippet) when keys are known in advance.
2. `LongLongMap` snippet: randomized splitmix64 hashing, open addressing, zero boxing.
3. `HashMap` with idiomatic helpers:

```kotlin
val cnt = HashMap<Long, Int>()
cnt.merge(x, 1, Int::plus)                    // cnt[x]++
cnt[x] = cnt.getOrDefault(x, 0) + 1
val freq = a.groupingBy { it }.eachCount()    // Map<Int, Int>
val adj = HashMap<Int, MutableList<Int>>(); adj.getOrPut(u) { mutableListOf() }.add(v)
```

**TreeMap / TreeSet** (red-black trees) give ordered operations C++ `set`/`map` have:

```kotlin
val ts = java.util.TreeSet<Long>()
ts.floor(x); ts.ceiling(x); ts.lower(x); ts.higher(x)      // null if none
ts.first(); ts.last(); ts.pollFirst(); ts.headSet(x, true); ts.tailSet(x, false)
val tm = java.util.TreeMap<Long, Int>()
tm.floorKey(x); tm.ceilingEntry(x); tm.firstKey(); tm.pollLastEntry(); tm.subMap(lo, true, hi, false)
```

**Multiset:** `TreeMap<Long, Int>` of counts (`merge(x, 1, Int::plus)`, and on removal decrement / `remove` at 0).
**Order statistics** (k-th element, rank — pb_ds `tree`): `OrderedSet` snippet, or a `Fenwick` over compressed
values with `lowerBound(k + 1)` when everything is offline.
