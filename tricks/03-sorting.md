---
title: Sorting pitfalls (anti-quicksort hacks)
tags: sort, quicksort, hack, anti-quicksort, safeSort, timsort, comparator, sortedBy, sortWith, stable
---
`IntArray.sort()` / `LongArray.sort()` call `Arrays.sort` on primitives, a dual-pivot **quicksort**. Hackers on
Codeforces submit arrays that drive it to Θ(n²). JDK 14+ added a heapsort fallback, but Codeforces runs its
Kotlin 1.9 / 2.x entries on a **Java 11** JVM, where the attack still works. Shuffle first:

```kotlin
a.safeSort()                     // template: shuffle() + sort()
```

Object sorts (`List.sorted()`, `sortWith`, `sortedBy`, `Array<T>.sort()`) use **TimSort**: guaranteed
O(n log n), stable, but boxed (slower, more memory).

```kotlin
val order = (0 until n).sortedWith(compareBy({ a[it] }, { -b[it] }))   // multi-key, stable, boxed
people.sortWith(compareBy<Person> { it.age }.thenByDescending { it.name })
a.sortDescending()               // primitive, still quicksort: safe after shuffle()
```

For 10⁶ pairs prefer packing into a `LongArray` (see *Avoid boxing*) — 5-10× faster than sorting `Pair`s.

`Arrays.binarySearch` returns *some* index of a match (not the first) and `-(insertion point) - 1` otherwise.
Use the template's `lowerBound` / `upperBound` extensions for the C++ semantics.
