---
title: Built-ins you should not re-implement
tags: stdlib, biginteger, bitset, arraydeque, priorityqueue, treemap, collections, groupingBy, windowed, string, bits
---
**Data structures**
- `ArrayDeque` (Kotlin's `kotlin.collections.ArrayDeque` or `java.util.ArrayDeque`) — deque / queue / stack.
- `java.util.PriorityQueue(compareBy<T> { ... })` — heap (boxed; `PrimHeap` snippet for numbers).
- `java.util.TreeMap` / `TreeSet` — ordered map/set with floor/ceiling (see *HashMap, TreeMap*).
- `java.util.BitSet` — `and/or/xor/andNot`, `cardinality()`, `nextSetBit(i)`, `nextClearBit(i)`; **no shifts**
  (use the `Bitset` snippet for knapsack-style `dp |= dp << w`).
- `java.math.BigInteger` / `BigDecimal` — arbitrary precision, `modPow`, `modInverse`, `gcd`, `isProbablePrime`.

**Bits** (Kotlin names first, Java statics in parentheses)
```kotlin
x.countOneBits()            // Integer.bitCount(x)
x.countTrailingZeroBits()   // Integer.numberOfTrailingZeros(x)
x.countLeadingZeroBits()    // floor(log2 x) = 31 - x.countLeadingZeroBits()
x.takeHighestOneBit()       // Integer.highestOneBit(x);  x.takeLowestOneBit() == x and -x
Integer.reverse(x); Integer.toBinaryString(x); "1011".toInt(2); x.toString(2).padStart(8, '0')
```

**Collections** (allocate — fine outside the hot loop)
```kotlin
a.groupingBy { it }.eachCount()      a.withIndex()          a.zip(b)             l.windowed(3)
l.zipWithNext { x, y -> y - x }      l.chunked(2)           l.runningFold(0L) { s, x -> s + x }   // prefix sums
l.sumOf { it.toLong() }              l.maxByOrNull { it.x } l.partition { it > 0 }               l.distinct()
l.toSortedSet()                      buildList { add(1) }   repeat(n) { ... }                    (1..n).reversed()
```

**Strings**: `StringBuilder` (`append`, `reverse`, `setCharAt`), `String(charArray)`, `s.toCharArray()`,
`s.reversed()`, `s.substring(l, r)`, `s.indexOf(t)` (naive worst case — use `KMP`), `s.split(' ')`,
`buildString { }`, `"ab".repeat(3)`, `c.code` / `Char(x)` (Kotlin 1.5+), `c.isDigit()`, `c.lowercaseChar()`.

**Arrays**: `fill(v)`, `fill(v, from, to)`, `copyOf(n)`, `copyOfRange(l, r)`, `contentEquals`,
`contentToString`, `reverse()`, `sum()`, `maxOrNull()`, `indexOfFirst { }`, `Arrays.sort(a, from, to)`.
