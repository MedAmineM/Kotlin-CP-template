# Kotlin CP template

A contest template plus a **tested** library of the data structures and algorithms Kotlin doesn't ship with —
KACTL-style and beyond — and the Kotlin/JVM tricks that decide whether a correct solution passes on Codeforces.

**Docs:** open [`docs/index.html`](docs/index.html) in a browser (works offline: one self-contained file with
search, dark mode and *copy with dependencies*). With GitHub Pages enabled on `/docs` it is also served at
`https://medaminem.github.io/Kotlin-CP-template/`.

- **73 snippets**, every one checked against a brute force (`./scripts/test.sh`, ~3.4 M assertions, several seeds).
- **Paste-safe:** snippets are namespaced classes/objects, so the template plus *all* snippets compile as one file
  (the test script checks exactly that).
- **Compiles on Kotlin 1.7.20, 2.1.0 and 2.2.0** — the Codeforces range — and only uses Java ≤ 11 APIs.
- **No boxing in hot paths:** primitive arrays and `fun interface` callbacks instead of `List<Int>` and `(Long) -> Long`.
- **In-process stress tester:** ~20 000 random tests against a brute force in a few seconds.

## Layout

```
template/Main.kt          contest template: fast IO, helpers, 512 MB-stack runner (crash => RE, not WA)
template/Interactive.kt   interactive variant (flushes every query)
lib/<category>/*.kt       snippets, each with a doc header (Name, Complexity, Description, Usage, Requires)
stress/                   Gen.kt + Brute.kt (edit) and Stress.kt (harness)
tricks/*.md               Kotlin-specific tricks and pitfalls (rendered into the docs)
test/                     brute-force tests for every snippet + Bench.kt
scripts/                  run.sh, stress.sh, stress-bb.sh, test.sh, bench.sh
tools/build_docs.py       regenerates docs/index.html
```

## During a round

1. Copy `template/Main.kt`, write `solve()` (multi-test by default; for a single test make `run()` call `solve()` once).
2. Search the docs, hit **Copy with dependencies**, paste under the `library` line at the bottom of the file.
3. Run locally: `./scripts/run.sh Main.kt tests/*.in` (compiles once, diffs against `.out`/`.ans`, `dbg()` enabled).
4. WA and no idea why? Put a brute force in `stress/Brute.kt`, a tiny generator in `stress/Gen.kt`, then
   `./scripts/stress.sh Main.kt`.

```kotlin
fun solve() {
    val n = int(); val m = int()
    val (us, vs) = edges(m)                       // 1-indexed input -> 0-indexed arrays
    val g = CSRGraph(n, us, vs)
    val w = longs(m)
    val dist = Dijkstra.run(g, w, intArrayOf(0))
    dist.print()
}
```

## Requirements

`kotlinc` and a JDK (11+) on your PATH. Docs rebuild: `pip install pygments markdown && python3 tools/build_docs.py`.

## Verifying

```bash
./scripts/test.sh            # every snippet vs brute force + template/library paste check
TEST_SEED=7 ./scripts/test.sh
./scripts/bench.sh           # timings at Codeforces scale (2e5 - 1e6)
```

Sample timings (2-core cloud VM, after JIT warm-up): segment tree 10⁶ ops ≈ 0.1 s, specialised lazy segment tree
≈ 0.6 s, Dijkstra n = 2·10⁵ / m = 4·10⁵ ≈ 0.13 s, NTT of two 5·10⁵ polynomials ≈ 0.2 s, suffix array n = 2·10⁵
≈ 0.03 s, factoring 1000 random 62-bit numbers ≈ 0.02 s.

## Contest rules

Most rule sets (including Codeforces) allow code written before the contest started. Every file here is committed
with a timestamp in git history; don't commit to this repo during a round.

## Library

### Data Structures

| Snippet | Complexity |
|---|---|
| [Bitset with shifts](lib/ds/Bitset.kt) | O(n / 64) per bulk operation |
| [DSU (Union-Find)](lib/ds/DSU.kt) | ~O(α(n)) amortized per operation |
| [Fenwick Range Add / Range Sum](lib/ds/FenwickRange.kt) | O(log n) per operation |
| [Fenwick Tree (BIT)](lib/ds/Fenwick.kt) | O(log n) add / sum / lowerBound, O(n) build |
| [Fenwick Tree 2D](lib/ds/Fenwick2D.kt) | O(log n · log m) per operation, O(n·m) memory |
| [Implicit Treap](lib/ds/ImplicitTreap.kt) | O(log n) expected per operation |
| [Lazy Segment Tree (generic)](lib/ds/LazySegTree.kt) | O(log n) per operation (boxed generics: ~3-5x slower than a specialised tree) |
| [Lazy Segment Tree — fast generic over Long](lib/ds/LazySegTreeL.kt) | O(log n) per operation, iterative, primitive arrays (~5x faster than the boxed LazySegTree) |
| [Lazy Segment Tree — range add / assign, range sum / min / max](lib/ds/SegAddMinSum.kt) | O(log n) per operation, iterative, primitive arrays only (no boxing, no recursion) |
| [Li Chao Tree](lib/ds/LiChao.kt) | O(log C) add line / query, O(log² C) add segment; C = hi - lo |
| [Link-Cut Tree](lib/ds/LinkCutTree.kt) | O(log n) amortized per operation |
| [Mo's Algorithm (Hilbert order)](lib/ds/Mo.kt) | O((n + q) · sqrt(n)) pointer moves; Hilbert order is usually ~1.5-2x faster than blocks |
| [Ordered Multiset (order statistics)](lib/ds/OrderedSet.kt) | O(log n) expected per operation |
| [Persistent Segment Tree](lib/ds/PersistentSegTree.kt) | O(log n) per update/query, O(log n) new nodes per update |
| [Primitive Binary Heap (Long key, Int value)](lib/ds/PrimHeap.kt) | O(log n) push / pop, O(1) peek |
| [Primitive Hash Map (Long -> Long)](lib/ds/LongLongMap.kt) | O(1) expected per operation |
| [Rollback DSU](lib/ds/RollbackDSU.kt) | O(log n) per find/union, O(1) per undone union |
| [Segment Tree (iterative, any monoid)](lib/ds/SegTree.kt) | O(log n) set / prod / maxRight / minLeft |
| [Segment Tree Beats (chmin / chmax / add, sum / min / max)](lib/ds/SegTreeBeats.kt) | O(log² n) amortized per operation (O(log n) without range add) |
| [Sparse Table](lib/ds/SparseTable.kt) | O(n log n) build, O(1) query |
| [Wavelet Matrix](lib/ds/WaveletMatrix.kt) | O(n log V) build, O(log V) per query; V = max value + 1 |

### Graphs

| Snippet | Complexity |
|---|---|
| [2-SAT](lib/graph/TwoSat.kt) | O(n + m) |
| [Bellman-Ford (with negative cycles)](lib/graph/BellmanFord.kt) | O(n · m) |
| [Bridges, Articulation Points, Biconnected Components](lib/graph/Bridges.kt) | O(n + m), iterative (no recursion) |
| [Centroid Decomposition](lib/graph/CentroidDecomposition.kt) | O(n log n), iterative (no recursion) |
| [CSR Graph (adjacency without boxing)](lib/graph/CSRGraph.kt) | O(n + m) build |
| [Dijkstra](lib/graph/Dijkstra.kt) | O((n + m) log m) |
| [Dinic Max Flow](lib/graph/Dinic.kt) | O(V² E) worst, O(E sqrt V) on unit-capacity / bipartite graphs; very fast in practice |
| [Euler Path / Circuit (Hierholzer)](lib/graph/EulerPath.kt) | O(n + m), iterative |
| [General Graph Matching (Edmonds' Blossom)](lib/graph/GeneralMatching.kt) | O(V³) |
| [Heavy-Light Decomposition](lib/graph/HLD.kt) | O(n) build; a path splits into O(log n) contiguous position ranges |
| [Hopcroft-Karp Bipartite Matching](lib/graph/HopcroftKarp.kt) | O(E sqrt V) |
| [Hungarian Algorithm (assignment problem)](lib/graph/Hungarian.kt) | O(n² m) |
| [LCA (binary lifting) + Euler times](lib/graph/LCA.kt) | O(n log n) build, O(log n) per query |
| [Min Cost Max Flow](lib/graph/MCMF.kt) | O(F · E log V) (F = number of augmentations); Bellman-Ford once if negative costs exist |
| [Strongly Connected Components](lib/graph/SCC.kt) | O(n + m), iterative (no recursion) |
| [Topological Sort (Kahn)](lib/graph/TopoSort.kt) | O(n + m); O((n + m) log n) for the lexicographically smallest order |
| [Virtual Tree (Auxiliary Tree)](lib/graph/VirtualTree.kt) | O(k log k) per query for k key vertices |

### Math

| Snippet | Complexity |
|---|---|
| [Berlekamp-Massey + k-th term of a linear recurrence](lib/math/BerlekampMassey.kt) | BM O(n²); kthTerm O(d² log k) for recurrence length d |
| [Combinatorics (factorials, nCr, Lucas)](lib/math/Combinatorics.kt) | O(maxN) precompute, O(1) per query; Lucas O(log_p n) |
| [FFT (complex, doubles)](lib/math/FFT.kt) | O(n log n) |
| [Formal Power Series (inv, log, exp, pow)](lib/math/PolyOps.kt) | O(n log n) each (exp has a larger constant) |
| [FWHT + SOS DP (xor / and / or convolution, subset sums)](lib/math/FWHT.kt) | O(n log n) for size n = 2^k |
| [Gaussian Elimination (mod p, doubles, determinant, inverse)](lib/math/Gauss.kt) | O(n² m) |
| [Lagrange Interpolation (consecutive points)](lib/math/Lagrange.kt) | O(n) per evaluation (O(n log mod) with inverses) |
| [Linear Sieve (spf, primes, phi, mobius)](lib/math/Sieve.kt) | O(n) build, O(log x) factorize |
| [Matrix (mod) with fast exponentiation](lib/math/Matrix.kt) | O(n³) multiply, O(n³ log k) power |
| [Miller-Rabin + Pollard Rho (64-bit)](lib/math/Factorization.kt) | isPrime O(7 · log n); factor ~O(n^(1/4)) expected |
| [ModInt (value class)](lib/math/ModInt.kt) | O(1) per op, O(log e) pow / inv |
| [NTT Convolution (+ any modulus)](lib/math/NTT.kt) | O(n log n) |
| [Number Theory toolbox](lib/math/NumberTheory.kt) | extGcd O(log), crt O(log), discreteLog O(sqrt m), sqrtMod O(log² p), floorSum O(log) |
| [XOR Basis (linear basis over GF(2))](lib/math/XorBasis.kt) | O(B) insert / query, B = number of bits (63) |

### Strings

| Snippet | Complexity |
|---|---|
| [Aho-Corasick](lib/strings/AhoCorasick.kt) | O(Σ/p/ · σ) build, O(/text/) scan (+ number of matches if enumerated) |
| [Binary Trie (XOR queries)](lib/strings/BinaryTrie.kt) | O(B) per operation, B = bits (default 30) |
| [KMP / Prefix Function](lib/strings/KMP.kt) | O(n + m) |
| [Lyndon Factorization + Minimal Rotation](lib/strings/MinRotation.kt) | O(n) |
| [Manacher (all palindromes)](lib/strings/Manacher.kt) | O(n) |
| [Palindromic Tree (Eertree)](lib/strings/Eertree.kt) | O(n · σ) memory with array transitions, O(n) amortized build |
| [Polynomial Hashing (mod 2^61 - 1, random base)](lib/strings/StringHash.kt) | O(n) build, O(1) substring hash |
| [Suffix Array + LCP (Kasai) + LCP queries](lib/strings/SuffixArray.kt) | O(n log n) build (prefix doubling with radix sort), O(n) LCP, O(1) lcp(i, j) after O(n log n) |
| [Suffix Automaton](lib/strings/SuffixAutomaton.kt) | O(n · σ) build with array transitions (σ = alphabet size), ≤ 2n states |
| [Z-Function](lib/strings/ZFunction.kt) | O(n) |

### Geometry

| Snippet | Complexity |
|---|---|
| [Closest Pair of Points](lib/geometry/ClosestPair.kt) | O(n log n) |
| [Convex Hull (monotone chain) + diameter](lib/geometry/ConvexHull.kt) | O(n log n) hull, O(h) diameter |
| [Minimum Enclosing Circle (Welzl)](lib/geometry/MinEnclosingCircle.kt) | O(n) expected (input is shuffled) |
| [Points & Vectors (Long and Double)](lib/geometry/Point.kt) | O(1) per op; angle sort O(n log n) |
| [Polygon utilities](lib/geometry/Polygon.kt) | area / pointInPolygon O(n), pointInConvex O(log n) |
| [Segment Intersection](lib/geometry/Segments.kt) | O(1) |

### Misc

| Snippet | Complexity |
|---|---|
| [Coordinate Compression](lib/misc/Compress.kt) | O(n log n) build, O(log n) per lookup |
| [DP Optimizations (Divide & Conquer, Knuth)](lib/misc/DPOpt.kt) | D&C: O(n log n) evaluations per layer; Knuth: O(n²) |
| [IntList / LongList (growable primitive vectors)](lib/misc/IntList.kt) | O(1) amortized add |
| [Longest Increasing Subsequence](lib/misc/LIS.kt) | O(n log n) |
| [Sliding Window Min / Max (monotone deque)](lib/misc/SlidingWindow.kt) | O(n) |

## Kotlin tricks

See the *Kotlin tricks* section of the docs (sources in [`tricks/`](tricks)): fast I/O, boxing, anti-quicksort and anti-hash hacks, recursion depth, overflow and division pitfalls, built-ins worth knowing, bit tricks, the locale decimal-comma trap, interactive problems, stress testing, Kotlin versions on Codeforces, round-time patterns and JVM performance notes.
