---
title: Kotlin versions on Codeforces
tags: version, compiler, codeforces, kotlin 1.7, kotlin 1.9, kotlin 2.2, jvm, java 11, compatibility
---
Codeforces currently lists **Kotlin 1.7.20, 1.9.21 and 2.2.0** (all 64-bit), compiled with plain `kotlinc` and
run with `-Xss64M -DONLINE_JUDGE=true`. 1.7.20 runs on Java 17; 1.9.21 and 2.2.0 run on Java 11. Pick the newest
unless you hit something odd — runtime speed is basically the same.

**Every file in this repo compiles and passes the test-suite on Kotlin 1.7.20, 2.1.0 and 2.2.0.** To stay
compatible with 1.7 when writing your own code, avoid:

| Feature | Since |
|---|---|
| `for (i in 0..<n)` (open-ended range operator) | 1.9 stable — use `until` |
| `Enum.entries`, `data object` | 1.9 |
| `a[i] /= n` where `a` is a `LongArray`/`DoubleArray` and `n` an `Int` | broke on 1.7 — write `a[i] = a[i] / n` |
| `[x..]` inside a KDoc comment | 1.7's KDoc parser chokes — rephrase |

Available everywhere here: `readln()` (1.6), `buildList` (1.6), `Int.mod` / `Char.code` / `lowercase()` (1.5),
`@JvmInline value class` (1.5), `fun interface` (1.4), `sumOf`, `maxOrNull` (1.4). Java APIs up to Java 11 are safe
(e.g. `Math.multiplyHigh`), but not `Math.unsignedMultiplyHigh` (Java 18).

`System.getProperty("ONLINE_JUDGE")` is non-null on Codeforces if you want judge-only behaviour; the template's
`dbg` is controlled by the `LOCAL` environment variable instead so it also stays silent on other judges.
