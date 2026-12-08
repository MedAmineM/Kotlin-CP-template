import T.check
import T.eq
import T.ri
import T.rl

object GraphTests {
    private const val INF = Long.MAX_VALUE / 4

    private fun floyd(n: Int, us: IntArray, vs: IntArray, ws: LongArray, directed: Boolean): Array<LongArray> {
        val d = Array(n) { i -> LongArray(n) { j -> if (i == j) 0 else INF } }
        for (e in us.indices) {
            d[us[e]][vs[e]] = minOf(d[us[e]][vs[e]], ws[e])
            if (!directed) d[vs[e]][us[e]] = minOf(d[vs[e]][us[e]], ws[e])
        }
        for (k in 0 until n) for (i in 0 until n) for (j in 0 until n)
            if (d[i][k] < INF && d[k][j] < INF && d[i][k] + d[k][j] < d[i][j]) d[i][j] = maxOf(-INF, d[i][k] + d[k][j])
        return d
    }

    fun dijkstra() = repeat(200) {
        val n = ri(1, 12); val m = ri(0, 30); val directed = T.rnd.nextBoolean()
        val (us, vs) = T.randomGraph(n, m, loops = true); val w = T.rarr(m, 0, 20)
        val g = CSRGraph(n, us, vs, directed)
        val src = ri(0, n - 1)
        val pe = IntArray(n)
        val d = Dijkstra.run(g, w, intArrayOf(src), pe)
        val f = floyd(n, us, vs, w, directed)
        for (v in 0 until n) {
            eq(d[v], if (f[src][v] >= INF) Long.MAX_VALUE else f[src][v], "dijkstra")
            if (v != src && d[v] != Long.MAX_VALUE) {   // path reconstruction sums to dist
                var cur = v; var s = 0L; var steps = 0
                while (cur != src && steps <= n) { val e = pe[cur]; s += w[e]; cur = if (directed) us[e] else (if (vs[e] == cur) us[e] else vs[e]); steps++ }
                eq(s, d[v], "dijkstra path")
            }
        }
    }

    fun bellmanFord() = repeat(300) {
        val n = ri(1, 8); val m = ri(0, 14)
        val (us, vs) = T.randomGraph(n, m, loops = true); val w = T.rarr(m, -5, 10)
        val src = ri(0, n - 1)
        val d = BellmanFord.run(n, us, vs, w, src)
        val f = floyd(n, us, vs, w, true)
        for (v in 0 until n) {
            val reach = f[src][v] < INF
            var negInf = false
            for (c in 0 until n) if (f[src][c] < INF && f[c][c] < 0 && f[c][v] < INF) negInf = true
            val exp = if (!reach) Long.MAX_VALUE else if (negInf) Long.MIN_VALUE else f[src][v]
            eq(d[v], exp, "bellman v=$v")
        }
    }

    private fun reach(n: Int, us: IntArray, vs: IntArray): Array<BooleanArray> {
        val r = Array(n) { i -> BooleanArray(n).also { it[i] = true } }
        for (e in us.indices) r[us[e]][vs[e]] = true
        for (k in 0 until n) for (i in 0 until n) if (r[i][k]) for (j in 0 until n) if (r[k][j]) r[i][j] = true
        return r
    }

    fun scc() = repeat(300) {
        val n = ri(1, 12); val m = ri(0, 25)
        val (us, vs) = T.randomGraph(n, m, loops = true)
        val s = SCC(CSRGraph(n, us, vs, true)); val r = reach(n, us, vs)
        for (i in 0 until n) for (j in 0 until n) eq(s.comp[i] == s.comp[j], r[i][j] && r[j][i], "scc same")
        for (e in 0 until m) check(s.comp[us[e]] <= s.comp[vs[e]]) { "scc topo order" }
        eq(s.count, s.comp.distinct().size, "scc count")
    }

    fun twoSat() = repeat(400) {
        val n = ri(1, 8); val k = ri(0, 20)
        val cl = Array(k) { intArrayOf(ri(0, n - 1), ri(0, 1), ri(0, n - 1), ri(0, 1)) }
        val ts = TwoSat(n); for (c in cl) ts.either(c[0], c[1] == 1, c[2], c[3] == 1)
        val amo = if (T.rnd.nextInt(3) == 0) IntArray(ri(2, n.coerceAtLeast(2))) { ri(0, n - 1) }.distinct().toIntArray() else IntArray(0)
        ts.atMostOne(amo)
        fun ok(mask: Int): Boolean {
            for (c in cl) { val a = (mask shr c[0] and 1) == c[1]; val b = (mask shr c[2] and 1) == c[3]; if (!a && !b) return false }
            return amo.count { mask shr it and 1 == 1 } <= 1
        }
        val brute = (0 until (1 shl n)).any { ok(it) }
        val res = ts.solve()
        eq(res != null, brute, "2sat sat")
        if (res != null) { var mask = 0; for (i in 0 until n) if (res[i]) mask = mask or (1 shl i); check(ok(mask)) { "2sat assignment" } }
    }

    fun bridges() = repeat(300) {
        val n = ri(1, 7); val m = ri(0, 9)
        val (us, vs) = T.randomGraph(n, m, loops = true)
        val b = Bridges(CSRGraph(n, us, vs))
        val base = T.components(n, us, vs).distinct().size
        for (e in 0 until m) {
            val c = T.components(n, us, vs, edgeOk = { it != e }).distinct().size
            eq(b.isBridge[e], c > base, "bridge e=$e")
        }
        for (v in 0 until n) {
            val lab = T.components(n, us, vs)
            val before = (0 until n).filter { it != v }.map { lab[it] }.distinct().size
            val after = T.components(n, us, vs, vertexOk = { it != v }).filterIndexed { i, _ -> i != v }.distinct().size
            eq(b.isCut[v], after > before, "cut v=$v")
        }
        val ecc = T.components(n, us, vs, edgeOk = { !b.isBridge[it] })
        check(T.samePartition(ecc, b.ecc)) { "ecc partition" }
        // vertex-biconnected components: edges e ~ f iff on a common simple cycle
        val d = DSU(m)
        fun dfs(start: Int, u: Int, usedV: BooleanArray, usedE: ArrayList<Int>) {
            for (e in 0 until m) {
                if (usedE.contains(e) || us[e] == vs[e]) continue
                val v = if (us[e] == u) vs[e] else if (vs[e] == u) us[e] else continue
                if (v == start && usedE.isNotEmpty()) { for (x in usedE) d.union(x, e); continue }
                if (usedV[v]) continue
                usedV[v] = true; usedE.add(e); dfs(start, v, usedV, usedE); usedE.removeAt(usedE.size - 1); usedV[v] = false
            }
        }
        for (s in 0 until n) { val uv = BooleanArray(n); uv[s] = true; dfs(s, s, uv, ArrayList()) }
        val idx = (0 until m).filter { us[it] != vs[it] }
        check(T.samePartition(IntArray(idx.size) { d.find(idx[it]) }, IntArray(idx.size) { b.bcc[idx[it]] })) { "bcc partition" }
        for (e in 0 until m) if (us[e] == vs[e]) eq(b.bcc[e], -1, "bcc self loop")
    }

    fun lca() = repeat(200) {
        val n = ri(1, 30); val (us, vs) = T.randomTree(n); val w = T.rarr(n - 1, 1, 9)
        val root = ri(0, n - 1); val l = LCA(CSRGraph(n, us, vs), root, w)
        val par = IntArray(n) { -1 }; val dep = IntArray(n); val wd = LongArray(n)
        run { val g = CSRGraph(n, us, vs); val (p, order) = g.bfsTree(root); for (v in order) if (v != root) { par[v] = p[v]; dep[v] = dep[p[v]] + 1; var e = -1; for (k in g.start[v] until g.start[v + 1]) if (g.adj[k] == p[v]) e = g.eid[k]; wd[v] = wd[p[v]] + w[e] } }
        fun naive(a0: Int, b0: Int): Int { var a = a0; var b = b0; while (dep[a] > dep[b]) a = par[a]; while (dep[b] > dep[a]) b = par[b]; while (a != b) { a = par[a]; b = par[b] }; return a }
        repeat(50) {
            val a = ri(0, n - 1); val b = ri(0, n - 1); val c = naive(a, b)
            eq(l.lca(a, b), c, "lca"); eq(l.dist(a, b), dep[a] + dep[b] - 2 * dep[c], "lca dist")
            eq(l.distW(a, b), wd[a] + wd[b] - 2 * wd[c], "lca distW")
            val k = ri(0, n); var x = a; var kk = k; while (kk > 0 && x != -1) { x = par[x]; kk-- }
            eq(l.kthAncestor(a, k), if (k > dep[a]) -1 else x, "kthAncestor")
            val dd = l.dist(a, b); val step = ri(0, dd)
            val pathList = ArrayList<Int>(); var p = a; while (p != c) { pathList.add(p); p = par[p] }; pathList.add(c)
            val tail = ArrayList<Int>(); p = b; while (p != c) { tail.add(p); p = par[p] }; pathList.addAll(tail.reversed())
            eq(l.jumpTowards(a, b, step), pathList[step], "jumpTowards")
            eq(l.isAnc(c, a), true, "isAnc")
        }
    }

    fun hld() = repeat(200) {
        val n = ri(1, 30); val (us, vs) = T.randomTree(n); val root = ri(0, n - 1)
        val g = CSRGraph(n, us, vs); val h = HLD(g, root)
        val (par, _) = g.bfsTree(root)
        val dep = IntArray(n); run { val (_, ord) = g.bfsTree(root); for (v in ord) if (v != root) dep[v] = dep[par[v]] + 1 }
        val value = T.rarr(n, -9, 9)
        val st = SegTree(n, 0L) { a, b -> a + b }; for (v in 0 until n) st[h.pos[v]] = value[v]
        check(h.inv.sorted() == (0 until n).toList()) { "hld pos permutation" }
        repeat(50) {
            val a = ri(0, n - 1); val b = ri(0, n - 1)
            var x = a; var y = b; var s = 0L; var se = 0L
            while (x != y) { if (dep[x] >= dep[y]) { s += value[x]; se += value[x]; x = par[x] } else { s += value[y]; se += value[y]; y = par[y] } }
            s += value[x]
            eq(h.lca(a, b), x, "hld lca")
            var got = 0L; h.path(a, b) { l, r -> got += st.prod(l, r) }; eq(got, s, "hld path")
            var gotE = 0L; h.path(a, b, edges = true) { l, r -> gotE += st.prod(l, r) }; eq(gotE, se, "hld path edges")
            // subtree
            var sub = 0L; for (v in 0 until n) { var c = v; while (c != -1 && c != a) c = par[c]; if (c == a) sub += value[v] }
            eq(st.prod(h.pos[a], h.pos[a] + h.sz[a]), sub, "hld subtree")
        }
    }

    fun centroid() = repeat(100) {
        val n = ri(1, 60); val (us, vs) = T.randomTree(n); val cd = CentroidDecomposition(CSRGraph(n, us, vs))
        eq(cd.order.sorted(), (0 until n).toList(), "centroid order is permutation")
        val compSize = IntArray(n)
        for (c in cd.order) { var cnt = 0; cd.forEachInComponent(c) { _, _ -> cnt++ }; compSize[c] = cnt }
        for (v in 0 until n) {
            if (cd.cpar[v] != -1) check(compSize[v] * 2 <= compSize[cd.cpar[v]]) { "centroid halving" }
            check(cd.level[v] <= 31 - Integer.numberOfLeadingZeros(n) + 1) { "centroid depth" }
        }
        eq(cd.cpar.count { it == -1 }, 1, "single top centroid")
    }

    private fun bruteMaxFlow(n: Int, cap: Array<LongArray>, s: Int, t: Int): Long {
        val c = Array(n) { cap[it].copyOf() }; var flow = 0L
        while (true) {
            val par = IntArray(n) { -1 }; par[s] = s; val q = ArrayDeque<Int>(); q.add(s)
            while (q.isNotEmpty()) { val u = q.removeFirst(); for (v in 0 until n) if (par[v] == -1 && c[u][v] > 0) { par[v] = u; q.add(v) } }
            if (par[t] == -1) return flow
            var f = Long.MAX_VALUE; var v = t; while (v != s) { f = minOf(f, c[par[v]][v]); v = par[v] }
            v = t; while (v != s) { c[par[v]][v] -= f; c[v][par[v]] += f; v = par[v] }
            flow += f
        }
    }

    fun dinic() = repeat(300) {
        val n = ri(2, 8); val m = ri(0, 20); val s = 0; val t = n - 1
        val f = Dinic(n); val cap = Array(n) { LongArray(n) }
        val es = IntArray(m); val eu = IntArray(m); val ev = IntArray(m); val ec = LongArray(m)
        for (i in 0 until m) { eu[i] = ri(0, n - 1); ev[i] = ri(0, n - 1); ec[i] = rl(0, 10); es[i] = f.addEdge(eu[i], ev[i], ec[i]); if (eu[i] != ev[i]) cap[eu[i]][ev[i]] += ec[i] }
        val flow = f.maxFlow(s, t)
        eq(flow, bruteMaxFlow(n, cap, s, t), "dinic")
        val side = f.minCut(); check(side[s] && !side[t]) { "mincut sides" }
        var cutCap = 0L; for (i in 0 until m) if (side[eu[i]] && !side[ev[i]]) cutCap += ec[i]
        eq(cutCap, flow, "mincut capacity")
        val bal = LongArray(n); for (i in 0 until m) { val fl = f.flow(es[i]); check(fl in 0..ec[i]) { "flow bounds" }; bal[eu[i]] -= fl; bal[ev[i]] += fl }
        for (v in 1 until n - 1) eq(bal[v], 0L, "flow conservation")
    }

    private fun bruteAssign(a: Array<LongArray>): Long {
        val n = a.size; val m = a[0].size; var best = Long.MAX_VALUE
        fun go(i: Int, used: Int, cost: Long) { if (i == n) { best = minOf(best, cost); return }; for (j in 0 until m) if (used shr j and 1 == 0) go(i + 1, used or (1 shl j), cost + a[i][j]) }
        go(0, 0, 0); return best
    }

    fun hungarianAndMcmf() = repeat(200) {
        val n = ri(1, 5); val m = ri(n, 6)
        val a = Array(n) { T.rarr(m, -20, 50) }
        val (cost, asg) = Hungarian.solve(a)
        val bf = bruteAssign(a)
        eq(cost, bf, "hungarian cost"); eq(asg.distinct().size, n, "hungarian distinct"); eq(asg.indices.sumOf { a[it][asg[it]] }, bf, "hungarian asg")
        val mf = MCMF(n + m + 2); val s = n + m; val t = s + 1
        for (i in 0 until n) mf.addEdge(s, i, 1, 0)
        for (j in 0 until m) mf.addEdge(n + j, t, 1, 0)
        for (i in 0 until n) for (j in 0 until m) mf.addEdge(i, n + j, 1, a[i][j])
        val r = mf.flow(s, t)
        eq(r[0], n.toLong(), "mcmf flow"); eq(r[1], bf, "mcmf cost")
    }

    fun mcmfVsDinic() = repeat(200) {
        val n = ri(2, 7); val m = ri(0, 16)
        val d = Dinic(n); val mf = MCMF(n)
        for (i in 0 until m) { val u = ri(0, n - 1); val v = ri(0, n - 1); val c = rl(0, 6); d.addEdge(u, v, c); mf.addEdge(u, v, c, rl(0, 9)) }
        eq(mf.flow(0, n - 1)[0], d.maxFlow(0, n - 1), "mcmf maxflow value")
    }

    fun hopcroftKarp() = repeat(300) {
        val nl = ri(1, 8); val nr = ri(1, 8); val m = ri(0, 20)
        val hk = HopcroftKarp(nl, nr); val d = Dinic(nl + nr + 2); val s = nl + nr; val t = s + 1
        val eu = IntArray(m); val ev = IntArray(m)
        for (i in 0 until m) { eu[i] = ri(0, nl - 1); ev[i] = ri(0, nr - 1); hk.addEdge(eu[i], ev[i]); d.addEdge(eu[i], nl + ev[i], 1) }
        for (i in 0 until nl) d.addEdge(s, i, 1); for (j in 0 until nr) d.addEdge(nl + j, t, 1)
        val k = hk.maxMatching()
        eq(k.toLong(), d.maxFlow(s, t), "hk size")
        for (u in 0 until nl) if (hk.matchL[u] != -1) eq(hk.matchR[hk.matchL[u]], u, "hk consistent")
        val (cl, cr) = hk.minVertexCover()
        eq(cl.count { it } + cr.count { it }, k, "konig size")
        for (i in 0 until m) check(cl[eu[i]] || cr[ev[i]]) { "konig cover" }
    }

    fun generalMatching() = repeat(300) {
        val n = ri(1, 12); val m = ri(0, 25)
        val (us, vs) = T.randomGraph(n, m, loops = true)
        val gm = GeneralMatching(n); for (i in 0 until m) gm.addEdge(us[i], vs[i])
        val k = gm.solve()
        // brute: bitmask dp over vertices
        val adj = Array(n) { BooleanArray(n) }; for (i in 0 until m) if (us[i] != vs[i]) { adj[us[i]][vs[i]] = true; adj[vs[i]][us[i]] = true }
        val dp = IntArray(1 shl n)
        for (mask in 1 until (1 shl n)) {
            val i = Integer.numberOfTrailingZeros(mask); val rest = mask and (mask - 1)
            var best = dp[rest]
            for (j in 0 until n) if (rest shr j and 1 == 1 && adj[i][j]) best = maxOf(best, 1 + dp[rest and (1 shl j).inv()])
            dp[mask] = best
        }
        eq(k, dp[(1 shl n) - 1], "blossom size")
        for (v in 0 until n) if (gm.match[v] != -1) { eq(gm.match[gm.match[v]], v, "blossom sym"); check(adj[v][gm.match[v]]) { "blossom edge" } }
    }

    fun euler() = repeat(400) {
        val n = ri(1, 6); val directed = T.rnd.nextBoolean()
        val m = ri(0, 10)
        val (us, vs) = T.randomGraph(n, m, loops = true)
        val g = CSRGraph(n, us, vs, directed)
        val res = EulerPath.find(g)
        // brute: backtracking over edge orders
        var exists = false
        if (m == 0) exists = true
        else {
            val used = BooleanArray(m)
            fun go(v: Int, cnt: Int): Boolean {
                if (cnt == m) return true
                for (e in 0 until m) if (!used[e]) {
                    val nxt = if (us[e] == v) vs[e] else if (!directed && vs[e] == v) us[e] else -1
                    if (nxt >= 0) { used[e] = true; if (go(nxt, cnt + 1)) { used[e] = false; return true }; used[e] = false }
                }
                return false
            }
            for (s in 0 until n) if (go(s, 0)) { exists = true; break }
        }
        eq(res != null, exists, "euler existence")
        if (res != null && m > 0) {
            val (vv, ee) = res
            eq(ee.size, m, "euler edges"); eq(ee.distinct().size, m, "euler distinct")
            for (i in 0 until m) {
                val e = ee[i]; val a = vv[i]; val b = vv[i + 1]
                check((us[e] == a && vs[e] == b) || (!directed && us[e] == b && vs[e] == a)) { "euler edge direction" }
            }
        }
    }

    fun topo() = repeat(300) {
        val n = ri(1, 10); val m = ri(0, 15)
        val (us, vs) = T.randomGraph(n, m, loops = true)
        val g = CSRGraph(n, us, vs, true)
        val acyclic = SCC(g).count == n && (0 until m).none { us[it] == vs[it] }
        for (lex in listOf(false, true)) {
            val o = TopoSort.sort(g, lex)
            eq(o != null, acyclic, "topo cycle detection")
            if (o != null) {
                val pos = IntArray(n); for (i in 0 until n) pos[o[i]] = i
                for (e in 0 until m) check(pos[us[e]] < pos[vs[e]]) { "topo order" }
                if (lex) {   // lexicographically smallest: greedy check
                    val indeg = IntArray(n); for (e in 0 until m) indeg[vs[e]]++
                    val done = BooleanArray(n)
                    for (i in 0 until n) {
                        val best = (0 until n).first { !done[it] && indeg[it] == 0 }
                        eq(o[i], best, "topo lex"); done[best] = true
                        for (e in 0 until m) if (us[e] == best) indeg[vs[e]]--
                    }
                }
            }
        }
    }

    fun virtualTree() = repeat(200) {
        val n = ri(1, 25); val (us, vs) = T.randomTree(n); val l = LCA(CSRGraph(n, us, vs), 0)
        val k = ri(1, n); val keys = IntArray(k) { ri(0, n - 1) }
        val (nodes, par) = VirtualTree.build(l, keys)
        val set = HashSet<Int>(); for (a in keys) for (b in keys) set.add(l.lca(a, b))
        eq(nodes.toSet(), set, "vt node set")
        for (i in nodes.indices) {
            val v = nodes[i]
            // nearest proper ancestor in set
            var p = if (v == 0) -1 else l.up[0][v]; var exp = -1
            while (p != -1) { if (p in set) { exp = p; break }; p = if (p == 0) -1 else l.up[0][p] }
            eq(if (par[i] == -1) -1 else nodes[par[i]], exp, "vt parent")
        }
    }
}
