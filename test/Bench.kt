// Performance sanity check at Codeforces-scale inputs.  Run:  ./scripts/bench.sh
object Bench {
    private val rnd = java.util.Random(7)
    private var sink = 0L
    private fun time(name: String, f: () -> Long) {
        f()   // warm-up (JIT)
        val t0 = System.nanoTime(); sink += f(); val ms = (System.nanoTime() - t0) / 1_000_000
        println("  %-46s %6d ms".format(name, ms))
    }
    @JvmStatic fun main(args: Array<String>) {
        val th = Thread(null, { run() }, "bench", 1L shl 28)
        th.start(); th.join()
        println("(checksum $sink)")
    }
    private fun run() {
        val n = 200_000; val q = 1_000_000
        val a = LongArray(n) { rnd.nextInt(1_000_000_000).toLong() }
        val qs = IntArray(2 * q) { rnd.nextInt(n) }
        time("SegTree sum: n=2e5, 1e6 updates+queries") {
            val st = SegTree(a, 0L) { x, y -> x + y }; var s = 0L
            for (i in 0 until q) { val l = minOf(qs[2 * i], qs[2 * i + 1]); val r = maxOf(qs[2 * i], qs[2 * i + 1]); if (i and 1 == 0) st[l] = r.toLong() else s += st.prod(l, r) }
            s
        }
        time("SegAddMinSum: n=2e5, 1e6 range add / min") {
            val st = SegAddMinSum(a); var s = 0L
            for (i in 0 until q) { val l = minOf(qs[2 * i], qs[2 * i + 1]); val r = maxOf(qs[2 * i], qs[2 * i + 1]) + 1; if (i and 1 == 0) st.add(l, r, 3) else s += st.min(l, r) }
            s
        }
        time("LazySegTree<generic>: n=2e5, 1e6 range add / sum") {
            val st = LazySegTree<LongArray, Long>(n, { x, y -> longArrayOf(x[0] + y[0], x[1] + y[1]) }, longArrayOf(0, 0),
                { f, x -> longArrayOf(x[0] + f * x[1], x[1]) }, { f, g -> f + g }, 0L, { longArrayOf(a[it], 1) })
            var s = 0L
            for (i in 0 until q) { val l = minOf(qs[2 * i], qs[2 * i + 1]); val r = maxOf(qs[2 * i], qs[2 * i + 1]) + 1; if (i and 1 == 0) st.apply(l, r, 3L) else s += st.prod(l, r)[0] }
            s
        }
        time("LazySegTreeL (fast generic): 1e6 range add / sum") {
            val st = LazySegTreeL(a, 0L, 0L, { x, y -> x + y }, { f, s, len -> s + f * len }, { f, g -> f + g }); var s = 0L
            for (i in 0 until q) { val l = minOf(qs[2 * i], qs[2 * i + 1]); val r = maxOf(qs[2 * i], qs[2 * i + 1]) + 1; if (i and 1 == 0) st.apply(l, r, 3L) else s += st.prod(l, r) }
            s
        }
        time("Fenwick: n=2e5, 1e6 add+sum") { val f = Fenwick(a); var s = 0L; for (i in 0 until q) { f.add(qs[2 * i], 1); s += f.sum(qs[2 * i + 1]) }; s }
        time("SegTreeBeats: n=2e5, 1e6 chmin/add/sum") {
            val st = SegTreeBeats(a); var s = 0L
            for (i in 0 until q) { val l = minOf(qs[2 * i], qs[2 * i + 1]); val r = maxOf(qs[2 * i], qs[2 * i + 1]) + 1
                when (i % 3) { 0 -> st.chmin(l, r, rnd.nextInt(1_000_000_000).toLong()); 1 -> st.add(l, r, 5); else -> s += st.sum(l, r) } }
            s
        }
        time("ImplicitTreap: 2e5 inserts + 2e5 reverses") { val t = ImplicitTreap(n); for (i in 0 until n) t.insert(rnd.nextInt(i + 1), i.toLong()); for (i in 0 until n) { val l = rnd.nextInt(n); val r = l + rnd.nextInt(n - l + 1); t.reverse(l, r) }; t.sum(0, n) }
        time("OrderedSet: 2e5 add + 2e5 kth/countLess") { val s = OrderedSet(); for (i in 0 until n) s.add(a[i]); var r = 0L; for (i in 0 until n) { r += s.kth(rnd.nextInt(n)); r += s.countLess(a[rnd.nextInt(n)]) }; r }
        time("LongLongMap: 1e6 add on random keys") { val m = LongLongMap(); for (i in 0 until q) m.add(qs[i].toLong() * 1_000_003L, 1); m.size.toLong() }
        time("HashMap<Long,Long> (for comparison): 1e6 merges") { val m = HashMap<Long, Long>(); for (i in 0 until q) m.merge(qs[i].toLong() * 1_000_003L, 1L, Long::plus); m.size.toLong() }
        val m = 400_000
        val us = IntArray(m) { rnd.nextInt(n) }; val vs = IntArray(m) { rnd.nextInt(n) }; val w = LongArray(m) { rnd.nextInt(1_000_000).toLong() }
        time("Dijkstra: n=2e5, m=4e5") { val g = CSRGraph(n, us, vs, false); Dijkstra.run(g, w, intArrayOf(0)).sum() }
        time("SCC: n=2e5, m=4e5") { SCC(CSRGraph(n, us, vs, true)).count.toLong() }
        time("Bridges/BCC: n=2e5, m=4e5") { Bridges(CSRGraph(n, us, vs)).bccCount.toLong() }
        val (tu, tv) = run { val x = IntArray(n - 1); val y = IntArray(n - 1); for (i in 1 until n) { x[i - 1] = rnd.nextInt(i); y[i - 1] = i }; x to y }
        time("HLD: n=2e5 build + 2e5 path queries") { val h = HLD(CSRGraph(n, tu, tv)); var s = 0L; for (i in 0 until n) h.path(rnd.nextInt(n), rnd.nextInt(n)) { l, r -> s += r - l }; s }
        time("LCA: n=2e5 build + 1e6 queries") { val l = LCA(CSRGraph(n, tu, tv)); var s = 0L; for (i in 0 until q) s += l.lca(qs[2 * i], qs[2 * i + 1]); s }
        time("CentroidDecomposition: n=2e5") { CentroidDecomposition(CSRGraph(n, tu, tv)).level.sum().toLong() }
        time("Dinic: bipartite 1e4+1e4, 1e5 edges") {
            val L = 10_000; val d = Dinic(2 * L + 2); val s = 2 * L; val t = s + 1
            for (i in 0 until L) { d.addEdge(s, i, 1); d.addEdge(L + i, t, 1) }
            repeat(100_000) { d.addEdge(rnd.nextInt(L), L + rnd.nextInt(L), 1) }
            d.maxFlow(s, t)
        }
        time("HopcroftKarp: 1e5+1e5, 3e5 edges") { val L = 100_000; val hk = HopcroftKarp(L, L); repeat(300_000) { hk.addEdge(rnd.nextInt(L), rnd.nextInt(L)) }; hk.maxMatching().toLong() }
        time("NTT: two polys of size 5e5") { val x = LongArray(500_000) { rnd.nextInt(998244353).toLong() }; NTT.convolution(x, x).size.toLong() }
        time("NTT any mod (1e9+7): size 2e5") { val x = LongArray(200_000) { rnd.nextInt(1_000_000_007).toLong() }; NTT.convolutionAnyMod(x, x, 1_000_000_007L)[1000] }
        time("FFT exact: size 5e5, values < 1000") { val x = LongArray(500_000) { rnd.nextInt(1000).toLong() }; FFT.multiply(x, x)[777] }
        time("Poly.exp: n=1e5") { val f = LongArray(100_000) { if (it == 0) 0 else rnd.nextInt(998244353).toLong() }; Poly.exp(f, f.size)[5] }
        time("Factor: 1000 random numbers < 2^62") { var s = 0L; repeat(1000) { s += Factor.factor(1 + Math.floorMod(rnd.nextLong(), (1L shl 62) - 1)).size }; s }
        time("Sieve: 1e7 (spf + primes)") { Sieve(10_000_000).primes.size.toLong() }
        val str = CharArray(200_000) { 'a' + rnd.nextInt(2) }
        time("SuffixArray: n=2e5 (binary alphabet) + LCP") { SuffixArray(str).distinctSubstrings() }
        time("SuffixAutomaton: n=2e5") { SuffixAutomaton(str).distinctSubstrings() }
        time("StringHash: n=2e5 build + 1e6 compares") { val h = StringHash(str); var s = 0L; for (i in 0 until q) if (h.get(qs[2 * i] / 2, qs[2 * i] / 2 + 50) == h.get(qs[2 * i + 1] / 2, qs[2 * i + 1] / 2 + 50)) s++; s }
        time("WaveletMatrix: n=2e5 build + 2e5 kth") { val wm = WaveletMatrix(IntArray(n) { rnd.nextInt(1_000_000_000) }); var s = 0L; for (i in 0 until n) { val l = rnd.nextInt(n); val r = l + 1 + rnd.nextInt(n - l); s += wm.kth(l, r, (r - l) / 2) }; s }
        time("LinkCutTree: n=2e5, 2e5 link + 2e5 pathSum") { val t = LinkCutTree(n); for (i in 1 until n) t.link(i, rnd.nextInt(i)); var s = 0L; for (i in 0 until n) s += t.pathSum(rnd.nextInt(n), rnd.nextInt(n)); s }
    }
}
