---
title: Interactive problems
tags: interactive, flush, query, judge, binary search, idleness limit
---
Start from `template/Interactive.kt`. Rules:

1. **Flush after every query** — `ask(...)` / `answer(...)` call `System.out.flush()`. Forgetting it gives
   *Idleness limit exceeded*.
2. Don't use the buffered `out` writer from `Main.kt` (it only flushes at exit).
3. If the judge replies `-1` you already lost: exit immediately (`ask` does) instead of reading garbage.
4. The template's byte reader is safe for interaction — `InputStream.read` returns as soon as a line arrives.

```kotlin
fun solve() {
    val n = int()
    var lo = 1; var hi = n
    while (lo < hi) { val mid = (lo + hi) / 2; if (ask(mid) == "<") hi = mid else lo = mid + 1 }
    answer(lo)
}
```

Local testing: write a tiny judge program and connect both with a FIFO, or test the logic in-process by replacing
`ask` with a function that answers from a hidden value.
