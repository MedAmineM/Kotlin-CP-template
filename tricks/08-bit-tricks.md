---
title: Bit tricks & subset enumeration
tags: bitmask, submask, subset, sos, gosper, gray code, lowbit, popcount, xor
---
```kotlin
x and -x                    // lowest set bit
x and (x - 1)               // clear lowest set bit; x is a power of two iff x > 0 && x and (x - 1) == 0
(x shr i) and 1 == 1        // test bit i   (template: x.bit(i))
x or (1 shl i); x and (1 shl i).inv(); x xor (1 shl i)

// all submasks of m, descending, including 0 — total over all m is 3^n
var s = m
while (true) { /* use s */ if (s == 0) break; s = (s - 1) and m }

// next combination with the same popcount (Gosper's hack): iterate all k-subsets of n bits
var c = (1 shl k) - 1
while (c < (1 shl n)) { /* use c */ val lo = c and -c; val r = c + lo; c = (((r xor c) shr 2) / lo) or r }

i xor (i shr 1)             // i-th Gray code (consecutive codes differ in one bit)
// xor of 0..n:  when (n % 4) { 0 -> n; 1 -> 1; 2 -> n + 1; else -> 0 }
```

**Sum over subsets (SOS DP)** — f[mask] = Σ a[sub ⊆ mask] in O(n·2ⁿ):
```kotlin
for (b in 0 until n) for (mask in 0 until (1 shl n)) if (mask shr b and 1 == 1) f[mask] += f[mask xor (1 shl b)]
```
The `FWHT` snippet packages this (`subsetSum`, `supersetSum`, inverses) plus xor/and/or convolutions.

Use `Long` masks (`1L shl i`) for more than 31 bits — `1 shl 40` silently wraps to `1 shl 8`.
