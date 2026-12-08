---
title: Recursion depth and stack size
tags: recursion, stackoverflow, stack size, thread, dfs, iterative dfs, tailrec, local function
---
Codeforces starts Kotlin with `-Xss64M` (enough for ~10⁶ frames of a small DFS), but other judges use the
default 512 KB–1 MB. The template therefore runs `run()` on a thread with a **512 MB** stack request (only the
pages actually touched count as memory) and re-throws any exception from `main`, so a crash shows as **RE**, not
WA:

```kotlin
val th = Thread(null, { try { run() } catch (e: Throwable) { err = e } finally { out.flush() } }, "solve", 1L shl 29)
th.start(); th.join(); err?.let { throw it }
```

**Iterative DFS** for very deep trees / when speed matters — process vertices in preorder with an explicit stack,
then do bottom-up DP in reverse order:

```kotlin
val order = IntArray(n); val par = IntArray(n) { -1 }; var cnt = 0
val st = IntArray(n); var sp = 0; st[sp++] = root; par[root] = root
while (sp > 0) {
    val u = st[--sp]; order[cnt++] = u
    for (k in g.start[u] until g.start[u + 1]) { val v = g.adj[k]; if (v != par[u]) { par[v] = u; st[sp++] = v } }
}
for (i in n - 1 downTo 1) { val v = order[i]; size[par[v]] += size[v] }   // children before parents
```
(`CSRGraph.bfsTree(root)` returns the same parent/order pair for trees.)

**Local functions** (`fun dfs()` inside `solve`) that modify captured `var`s wrap each var in a `Ref` object —
slightly slower. Fine in general; for hot recursion, make the state arrays parameters or top-level/class fields.
`tailrec fun` turns self tail-calls into a loop.
