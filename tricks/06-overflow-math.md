---
title: Overflow, division and number pitfalls
tags: overflow, long, int, floorMod, floorDiv, ceil, sqrt, isqrt, pow, multiplyHigh, unsigned, mod negative
---
- `Int * Int` overflows **before** widening: write `a.toLong() * b`, not `(a * b).toLong()`.
- Debug suspected overflow with `Math.multiplyExact(a, b)` / `Math.addExact` — they throw instead of wrapping.
- `%` keeps the sign of the dividend: `-7 % 3 == -1`. Use `Math.floorMod(a, m)`, `a.mod(m)` (Kotlin 1.5+) or the
  template's `x.md()`.
- `/` truncates toward zero: `-7 / 2 == -3`. Use `Math.floorDiv(a, b)` and the template's `ceilDiv(a, b)`.
- `Math.sqrt(x.toDouble()).toLong()` can be off by one above 2⁵² — use the template's `isqrt(x)`.
- `Math.pow` returns a `Double` and loses precision: write integer powers by hand / `powMod`.
- `INF = 0x3f3f3f3f` (Int) survives `INF + INF`; for Long use `LINF / 2` if values get added.
- 128-bit products: `Math.multiplyHigh(a, b)` (high 64 bits, signed; Java 9+), used by `Factor` and
  `StringHash`. Unsigned helpers: `ULong`, `java.lang.Long.compareUnsigned / divideUnsigned / remainderUnsigned`.
- Huge exact arithmetic: `java.math.BigInteger` (Kotlin gives it `+ - * / %` operators):

```kotlin
val x = "123456789012345678901234567890".toBigInteger()
(x * x).mod(BigInteger.valueOf(1_000_000_007)); x.pow(3); x.sqrt(); x.isProbablePrime(30); x.modPow(e, m); x.toString(2)
```

**Doubles:** compare with an epsilon, prefer exact integer geometry (`Pt` snippet), and use `Math.round`,
not `toLong()`, to round. Print with the locale-safe template `fmt(x, digits)` (see *Output formatting*).
