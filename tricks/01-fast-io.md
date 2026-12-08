---
title: Fast input / output
tags: io, input, output, readLine, readln, scanner, bufferedreader, println, flush, stringbuilder
---
**Input.** In rough order of speed for 10⁶ integers:

| Method | Verdict |
|---|---|
| `Scanner(System.in).nextInt()` | regex based — **never** use it, easily 1-2 s |
| `readln().split(" ").map { it.toInt() }` | fine up to ~2·10⁵ tokens, allocates a String + List per line |
| `BufferedReader` + `StringTokenizer` | decent (~150 ms) |
| template `FastReader` (raw bytes) | fastest (~30 ms), no allocation per token |

The template's reader is exposed as top-level helpers: `int()`, `long()`, `double()`, `str()`, `chars()`, `line()`,
`ints(n)`, `longs(n)`, `ints1(n)` (1-indexed → 0-indexed), `grid(n)` and `edges(m)`.

**Output.** `println(x)` writes through `System.out`, which flushes eagerly — thousands of lines become thousands
of system calls. Always print through the template's `out` (a byte buffer flushed once at the end):

```kotlin
out.println(ans)                 // Int / Long / String / Char / Boolean / CharArray / Double
out.line(a, b, c)                // "a b c\n"
arr.print()                      // IntArray / LongArray / Iterable on one line, space separated
yn(cond)                         // YES / NO
```

If you ever bypass the template, build a `StringBuilder` and `print` it once.

**Interactive problems** are the exception: every query must be flushed. Use `template/Interactive.kt`
(see the *Interactive problems* trick).
