import T.check
import T.eq
import T.ri
import T.rl

object DSTests {
    fun dsu() = repeat(200) {
        val n = ri(1, 30); val d = DSU(n); val lab = IntArray(n) { it }
        repeat(60) {
            val a = ri(0, n - 1); val b = ri(0, n - 1)
            if (T.rnd.nextBoolean()) {
                val merged = d.union(a, b)
                eq(merged, lab[a] != lab[b], "dsu union")
                val la = lab[a]; val lb = lab[b]; for (i in 0 until n) if (lab[i] == lb) lab[i] = la
            } else eq(d.same(a, b), lab[a] == lab[b], "dsu same")
            eq(d.size(a), lab.count { it == lab[a] }, "dsu size")
            eq(d.comps, lab.distinct().size, "dsu comps")
        }
    }

    fun rollbackDsu() = repeat(200) {
        val n = ri(1, 15); val d = RollbackDSU(n)
        val edges = ArrayList<IntArray>()
        val checkpoints = ArrayList<Pair<Int, Int>>()   // (dsu time, edges size)
        repeat(80) {
            when (ri(0, 3)) {
                0, 1 -> { val a = ri(0, n - 1); val b = ri(0, n - 1); d.union(a, b); edges.add(intArrayOf(a, b)) }
                2 -> checkpoints.add(d.time() to edges.size)
                else -> if (checkpoints.isNotEmpty()) {
                    val (t, sz) = checkpoints.removeAt(checkpoints.size - 1)
                    d.rollback(t); while (edges.size > sz) edges.removeAt(edges.size - 1)
                }
            }
            val lab = T.components(n, IntArray(edges.size) { edges[it][0] }, IntArray(edges.size) { edges[it][1] })
            for (i in 0 until n) for (j in 0 until n) check(d.same(i, j) == (lab[i] == lab[j])) { "rollback dsu" }
            eq(d.comps, lab.distinct().size, "rollback comps")
        }
    }

    fun fenwick() = repeat(200) {
        val n = ri(1, 40); val a = T.rarr(n, 0, 10)
        val f = if (T.rnd.nextBoolean()) Fenwick(a.copyOf()) else Fenwick(n).also { for (i in 0 until n) it.add(i, a[i]) }
        repeat(100) {
            when (ri(0, 2)) {
                0 -> { val i = ri(0, n - 1); val v = rl(0, 10); a[i] += v; f.add(i, v) }
                1 -> { val l = ri(0, n); val r = ri(l, n); var s = 0L; for (i in l until r) s += a[i]; eq(f.sum(l, r), s, "fenwick sum") }
                else -> {
                    val s = rl(0, a.sum() + 3)
                    var pref = 0L; var exp = n
                    for (i in 0 until n) { pref += a[i]; if (pref >= s) { exp = i; break } }
                    eq(f.lowerBound(s), exp, "fenwick lowerBound s=$s")
                }
            }
        }
    }

    fun fenwickRange() = repeat(200) {
        val n = ri(1, 40); val a = LongArray(n); val f = FenwickRange(n)
        repeat(100) {
            val l = ri(0, n); val r = ri(l, n)
            if (T.rnd.nextBoolean()) { val v = rl(-50, 50); for (i in l until r) a[i] += v; f.add(l, r, v) }
            else { var s = 0L; for (i in l until r) s += a[i]; eq(f.sum(l, r), s, "fenwickRange") }
        }
    }

    fun fenwick2D() = repeat(100) {
        val n = ri(1, 8); val m = ri(1, 8); val a = Array(n) { LongArray(m) }; val f = Fenwick2D(n, m)
        repeat(100) {
            if (T.rnd.nextBoolean()) { val i = ri(0, n - 1); val j = ri(0, m - 1); val v = rl(-9, 9); a[i][j] += v; f.add(i, j, v) }
            else {
                val r1 = ri(0, n); val r2 = ri(r1, n); val c1 = ri(0, m); val c2 = ri(c1, m)
                var s = 0L; for (i in r1 until r2) for (j in c1 until c2) s += a[i][j]
                eq(f.sum(r1, c1, r2, c2), s, "fenwick2D")
            }
        }
    }

    fun segTree() {
        repeat(150) {
            val n = ri(1, 40); val a = T.rarr(n, 0, 20)
            val sum = SegTree(a.copyOf(), 0L) { x, y -> x + y }
            val mn = SegTree(n, Long.MAX_VALUE) { x, y -> minOf(x, y) }.also { for (i in 0 until n) it[i] = a[i] }
            val first = SegTree(n, -1L) { x, y -> if (x != -1L) x else y }   // non-commutative
            val b = LongArray(n) { -1 }
            repeat(100) {
                when (ri(0, 4)) {
                    0 -> { val i = ri(0, n - 1); val v = rl(0, 20); a[i] = v; sum[i] = v; mn[i] = v }
                    1 -> {
                        val l = ri(0, n); val r = ri(l, n)
                        var s = 0L; var m = Long.MAX_VALUE; for (i in l until r) { s += a[i]; m = minOf(m, a[i]) }
                        eq(sum.prod(l, r), s, "seg sum"); eq(mn.prod(l, r), m, "seg min")
                    }
                    2 -> {
                        val l = ri(0, n); val k = rl(0, 100)
                        var r = l; var s = 0L
                        while (r < n && s + a[r] <= k) { s += a[r]; r++ }
                        eq(sum.maxRight(l) { it <= k }, r, "seg maxRight")
                        val rr = ri(0, n); var ll = rr; s = 0
                        while (ll > 0 && s + a[ll - 1] <= k) { s += a[ll - 1]; ll-- }
                        eq(sum.minLeft(rr) { it <= k }, ll, "seg minLeft")
                    }
                    3 -> { val i = ri(0, n - 1); val v = if (T.rnd.nextBoolean()) -1L else rl(0, 9); b[i] = v; first[i] = v }
                    else -> { val l = ri(0, n); val r = ri(l, n); var e = -1L; for (i in l until r) if (b[i] != -1L) { e = b[i]; break }; eq(first.prod(l, r), e, "seg noncomm") }
                }
            }
            eq(sum.all(), a.sum(), "seg all")
        }
    }

    fun lazySegTree() {
        val M = 998244353L
        repeat(100) {
            val n = ri(1, 30); val a = T.rarr(n, 0, 100)
            val st = LazySegTree<LongArray, LongArray>(n,
                op = { x, y -> longArrayOf((x[0] + y[0]) % M, x[1] + y[1]) }, e = longArrayOf(0, 0),
                mapping = { f, x -> longArrayOf((f[0] * x[0] + f[1] * x[1]) % M, x[1]) },
                composition = { f, g -> longArrayOf(f[0] * g[0] % M, (f[0] * g[1] + f[1]) % M) },
                id = longArrayOf(1, 0), init = { longArrayOf(a[it], 1) })
            repeat(100) {
                val l = ri(0, n); val r = ri(l, n)
                when (ri(0, 3)) {
                    0 -> { val b = rl(0, 5); val c = rl(0, 5); for (i in l until r) a[i] = (b * a[i] + c) % M; st.apply(l, r, longArrayOf(b, c)) }
                    1 -> { var s = 0L; for (i in l until r) s = (s + a[i]) % M; eq(st.prod(l, r)[0], s, "lazy prod") }
                    2 -> { if (n > 0) { val i = ri(0, n - 1); val v = rl(0, 100); a[i] = v; st[i] = longArrayOf(v, 1); eq(st[i][0], v, "lazy get") } }
                    else -> {
                        val k = rl(0, 400); var rr = l; var s = 0L
                        while (rr < n && s + a[rr] <= k) { s += a[rr]; rr++ }
                        if (a.all { it < M / 1000 }) eq(st.maxRight(l) { it[0] <= k }, rr, "lazy maxRight")
                        var ll = r; s = 0
                        while (ll > 0 && s + a[ll - 1] <= k) { s += a[ll - 1]; ll-- }
                        if (a.all { it < M / 1000 }) eq(st.minLeft(r) { it[0] <= k }, ll, "lazy minLeft")
                    }
                }
            }
        }
    }

    fun lazySegTreeL() {
        val M = 998244353L
        repeat(150) {
            val n = ri(1, 30); val a = T.rarr(n, 0, 1000)
            val sum = LazySegTreeL(a.copyOf(), 0L, 0L, { x, y -> x + y }, { f, s, len -> s + f * len }, { f, g -> f + g })
            val mn = LazySegTreeL(a.copyOf(), Long.MAX_VALUE, 0L, { x, y -> minOf(x, y) }, { f, s, _ -> s + f }, { f, g -> f + g })
            val af = LazySegTreeL(a.copyOf(), 0L, 1L shl 32, { x, y -> (x + y) % M },
                { f, s, len -> ((f ushr 32) * s + (f and 0xffffffffL) * len) % M },
                { f, g -> val b = (f ushr 32) * (g ushr 32) % M; val c = ((f ushr 32) * (g and 0xffffffffL) + (f and 0xffffffffL)) % M; (b shl 32) or c })
            val b = a.copyOf(); val c = a.copyOf()
            repeat(100) {
                val l = ri(0, n); val r = ri(l, n)
                when (ri(0, 4)) {
                    0 -> { val x = rl(-50, 50); for (i in l until r) b[i] += x; sum.apply(l, r, x); mn.apply(l, r, x) }
                    1 -> { val p = rl(0, 7); val q = rl(0, 7); for (i in l until r) c[i] = (p * c[i] + q) % M; af.apply(l, r, (p shl 32) or q) }
                    2 -> if (n > 0) { val i = ri(0, n - 1); val v = rl(0, 99); b[i] = v; sum[i] = v; mn[i] = v; eq(sum[i], v, "lstl get") }
                    else -> {
                        var s = 0L; var m = Long.MAX_VALUE; var t = 0L
                        for (i in l until r) { s += b[i]; m = minOf(m, b[i]); t = (t + c[i]) % M }
                        eq(sum.prod(l, r), s, "lstl sum"); eq(mn.prod(l, r), m, "lstl min"); eq(af.prod(l, r), t, "lstl affine")
                    }
                }
            }
        }
    }

    fun segAddMinSum() = repeat(200) {
        val n = ri(1, 30); val a = T.rarr(n, -50, 50); val st = SegAddMinSum(a.copyOf())
        repeat(100) {
            val l = ri(0, n); val r = ri(l, n)
            when (ri(0, 3)) {
                0 -> { val v = rl(-20, 20); for (i in l until r) a[i] += v; st.add(l, r, v) }
                1 -> { val v = rl(-20, 20); for (i in l until r) a[i] = v; st.assign(l, r, v) }
                else -> if (l < r) {
                    var s = 0L; var mn = Long.MAX_VALUE; var mx = Long.MIN_VALUE
                    for (i in l until r) { s += a[i]; mn = minOf(mn, a[i]); mx = maxOf(mx, a[i]) }
                    eq(st.sum(l, r), s, "sams sum"); eq(st.min(l, r), mn, "sams min"); eq(st.max(l, r), mx, "sams max")
                }
            }
        }
    }

    fun beats() = repeat(200) {
        val n = ri(1, 30); val a = T.rarr(n, -50, 50); val st = SegTreeBeats(a.copyOf())
        repeat(150) {
            val l = ri(0, n); val r = ri(l, n)
            when (ri(0, 3)) {
                0 -> { val x = rl(-60, 60); for (i in l until r) a[i] = minOf(a[i], x); st.chmin(l, r, x) }
                1 -> { val x = rl(-60, 60); for (i in l until r) a[i] = maxOf(a[i], x); st.chmax(l, r, x) }
                2 -> { val x = rl(-20, 20); for (i in l until r) a[i] += x; st.add(l, r, x) }
                else -> if (l < r) {
                    var s = 0L; var mn = Long.MAX_VALUE; var mx = Long.MIN_VALUE
                    for (i in l until r) { s += a[i]; mn = minOf(mn, a[i]); mx = maxOf(mx, a[i]) }
                    eq(st.sum(l, r), s, "beats sum"); eq(st.min(l, r), mn, "beats min"); eq(st.max(l, r), mx, "beats max")
                }
            }
        }
    }

    fun sparseTable() = repeat(200) {
        val n = ri(1, 50); val a = T.rarr(n, 1, 1000)
        val mn = SparseTable(a) { x, y -> minOf(x, y) }; val g = SparseTable(a) { x, y -> T.gcd(x, y) }
        repeat(50) {
            val l = ri(0, n - 1); val r = ri(l + 1, n)
            var m = Long.MAX_VALUE; var gg = 0L; for (i in l until r) { m = minOf(m, a[i]); gg = T.gcd(gg, a[i]) }
            eq(mn.query(l, r), m, "sparse min"); eq(g.query(l, r), gg, "sparse gcd")
        }
    }

    fun persistent() = repeat(100) {
        val n = ri(1, 30); val a = IntArray(n) { ri(0, 9) }
        val pst = PersistentSegTree(10, 1)        // tiny capacity to exercise growth
        val roots = IntArray(n + 1)
        for (i in 0 until n) roots[i + 1] = pst.add(roots[i], a[i], 1)
        repeat(50) {
            val l = ri(0, n - 1); val r = ri(l + 1, n)
            val sorted = a.copyOfRange(l, r).sorted()
            val k = ri(0, r - l - 1)
            eq(pst.kth(roots[l], roots[r], k.toLong()), sorted[k], "pst kth")
            val lo = ri(0, 10); val hi = ri(lo, 10)
            eq(pst.sum(roots[r], lo, hi) - pst.sum(roots[l], lo, hi), sorted.count { it in lo until hi }.toLong(), "pst sum")
        }
    }

    fun implicitTreap() = repeat(100) {
        val t = ImplicitTreap(4); val list = ArrayList<Long>()
        repeat(300) {
            val sz = list.size
            when (ri(0, 6)) {
                0, 1 -> { val p = ri(0, sz); val v = rl(-50, 50); list.add(p, v); t.insert(p, v) }
                2 -> if (sz > 0) { val p = ri(0, sz - 1); list.removeAt(p); t.erase(p) }
                3 -> { val l = ri(0, sz); val r = ri(l, sz); list.subList(l, r).reverse(); t.reverse(l, r) }
                4 -> { val l = ri(0, sz); val r = ri(l, sz); val v = rl(-5, 5); for (i in l until r) list[i] += v; t.add(l, r, v) }
                5 -> { val l = ri(0, sz); val r = ri(l, sz); eq(t.sum(l, r), list.subList(l, r).sum(), "treap sum"); if (l < r) eq(t.min(l, r), list.subList(l, r).minOrNull(), "treap min") }
                else -> if (sz > 0) { val i = ri(0, sz - 1); eq(t[i], list[i], "treap get") }
            }
            eq(t.size, list.size, "treap size")
        }
        T.eqL(t.toList(), list.toLongArray(), "treap toList")
    }

    fun orderedSet() = repeat(100) {
        val s = OrderedSet(2); val ref = ArrayList<Long>()
        repeat(300) {
            val x = rl(-20, 20)
            when (ri(0, 5)) {
                0, 1 -> { s.add(x); val p = ref.binarySearch(x).let { if (it < 0) -it - 1 else it }; ref.add(p, x) }
                2 -> { val ok = s.remove(x); eq(ok, ref.remove(x), "oset remove") }
                3 -> { eq(s.countLess(x), ref.count { it < x }, "oset countLess"); eq(s.countLessEq(x), ref.count { it <= x }, "oset countLessEq"); eq(s.contains(x), x in ref, "oset contains") }
                4 -> if (ref.isNotEmpty()) { val k = ri(0, ref.size - 1); eq(s.kth(k), ref[k], "oset kth") }
                else -> {
                    eq(s.lower(x), ref.lastOrNull { it < x }, "lower"); eq(s.floor(x), ref.lastOrNull { it <= x }, "floor")
                    eq(s.ceiling(x), ref.firstOrNull { it >= x }, "ceiling"); eq(s.higher(x), ref.firstOrNull { it > x }, "higher")
                }
            }
            eq(s.size, ref.size, "oset size")
        }
    }

    fun liChao() = repeat(100) {
        val lo = rl(-50, 0); val hi = rl(0, 50)
        val lc = LiChao(lo, hi); val lines = ArrayList<LongArray>()
        repeat(60) {
            if (T.rnd.nextBoolean()) {
                val a = rl(-10, 10); val b = rl(-100, 100)
                if (T.rnd.nextBoolean()) { lc.addLine(a, b); lines.add(longArrayOf(a, b, lo, hi)) }
                else { val l = rl(lo - 5, hi + 5); val r = rl(l, hi + 5); lc.addSegment(a, b, l, r); lines.add(longArrayOf(a, b, l, r)) }
            } else {
                val x = rl(lo, hi)
                var best = Long.MAX_VALUE
                for (ln in lines) if (x in ln[2]..ln[3]) best = minOf(best, ln[0] * x + ln[1])
                eq(lc.query(x), best, "lichao x=$x")
            }
        }
    }

    fun mo() = repeat(50) {
        val n = ri(1, 40); val a = IntArray(n) { ri(0, 6) }; val q = ri(1, 50)
        val ls = IntArray(q); val rs = IntArray(q)
        for (i in 0 until q) { ls[i] = ri(0, n); rs[i] = ri(ls[i], n) }
        val cnt = IntArray(7); var distinct = 0; val ans = IntArray(q)
        Mo.run(ls, rs, add = { i -> if (cnt[a[i]]++ == 0) distinct++ }, remove = { i -> if (--cnt[a[i]] == 0) distinct-- }, answer = { qi -> ans[qi] = distinct })
        for (i in 0 until q) eq(ans[i], a.copyOfRange(ls[i], rs[i]).distinct().size, "mo")
    }

    fun longLongMap() = repeat(50) {
        val m = LongLongMap(1); val ref = HashMap<Long, Long>()
        repeat(2000) {
            val k = rl(-40, 40) * (if (T.rnd.nextInt(10) == 0) 1_000_000_007L else 1L)
            when (ri(0, 4)) {
                0 -> { val v = rl(-9, 9); m[k] = v; ref[k] = v }
                1 -> { val v = rl(-9, 9); m.add(k, v); ref[k] = (ref[k] ?: 0L) + v }
                2 -> eq(m.remove(k), ref.remove(k) != null, "map remove")
                3 -> { eq(k in m, ref.containsKey(k), "map contains"); eq(m.get(k, -777), ref[k] ?: -777L, "map get") }
                else -> eq(m.size, ref.size, "map size")
            }
        }
        var c = 0; m.forEach { k, v -> c++; eq(v, ref[k], "map forEach") }; eq(c, ref.size, "map iter count")
    }

    fun primHeap() = repeat(50) {
        val h = PrimHeap(1); val pq = java.util.PriorityQueue<Long>()
        repeat(500) {
            if (pq.isEmpty() || T.rnd.nextInt(3) != 0) { val k = rl(-100, 100); h.push(k, k.toInt()); pq.add(k) }
            else { eq(h.topKey(), pq.peek(), "heap top"); eq(h.topVal(), pq.peek().toInt(), "heap val"); h.pop(); pq.poll() }
            eq(h.size, pq.size, "heap size")
        }
    }

    fun bitset() = repeat(200) {
        val n = ri(1, 200); val b = Bitset(n); val ref = BooleanArray(n)
        repeat(30) {
            when (ri(0, 5)) {
                0 -> { val i = ri(0, n - 1); b.set(i); ref[i] = true }
                1 -> { val i = ri(0, n - 1); b.flip(i); ref[i] = !ref[i] }
                2 -> { val s = ri(0, n + 5); b.orShl(s); val c = ref.copyOf(); for (i in 0 until n) if (i - s >= 0 && c[i - s]) ref[i] = true }
                3 -> { val s = ri(0, n + 5); b.orShr(s); val c = ref.copyOf(); for (i in 0 until n) if (i + s < n && c[i + s]) ref[i] = true }
                4 -> { val s = ri(0, n + 5); val x = b.shl(s); for (i in 0 until n) eq(x[i], i - s >= 0 && ref[i - s], "bitset shl") ; val y = b.shr(s); for (i in 0 until n) eq(y[i], i + s < n && ref[i + s], "bitset shr") }
                else -> { val i = ri(0, n); var e = -1; for (j in i until n) if (ref[j]) { e = j; break }; eq(b.nextSetBit(i), e, "nextSetBit") }
            }
            for (i in 0 until n) check(b[i] == ref[i]) { "bitset get" }
            eq(b.count(), ref.count { it }, "bitset count")
        }
    }

    fun wavelet() = repeat(100) {
        val n = ri(1, 40); val a = IntArray(n) { ri(0, if (T.rnd.nextBoolean()) 7 else 1000) }
        val wm = WaveletMatrix(a)
        repeat(60) {
            val l = ri(0, n - 1); val r = ri(l + 1, n); val s = a.copyOfRange(l, r).sorted()
            val k = ri(0, r - l - 1); eq(wm.kth(l, r, k), s[k], "wm kth")
            val x = ri(-2, 1100); eq(wm.countLess(l, r, x), s.count { it < x }, "wm countLess")
            val lo = ri(0, 1000); val hi = ri(lo, 1001); eq(wm.count(l, r, lo, hi), s.count { it in lo until hi }, "wm count")
        }
    }

    fun linkCut() = repeat(100) {
        val n = ri(1, 12); val t = LinkCutTree(n)
        val edges = HashSet<Long>(); val vals = LongArray(n)
        fun key(a: Int, b: Int) = minOf(a, b).toLong() * 100 + maxOf(a, b)
        fun lab(): IntArray { val e = edges.toList(); return T.components(n, IntArray(e.size) { (e[it] / 100).toInt() }, IntArray(e.size) { (e[it] % 100).toInt() }) }
        fun path(a: Int, b: Int): List<Int>? {
            val par = IntArray(n) { -2 }; par[a] = -1; val q = ArrayDeque<Int>(); q.add(a)
            while (q.isNotEmpty()) { val u = q.removeFirst(); for (v in 0 until n) if (par[v] == -2 && key(u, v) in edges) { par[v] = u; q.add(v) } }
            if (par[b] == -2) return null
            val res = ArrayList<Int>(); var c = b; while (c != -1) { res.add(c); c = par[c] }; return res
        }
        repeat(200) {
            val a = ri(0, n - 1); val b = ri(0, n - 1)
            when (ri(0, 4)) {
                0 -> { val l = lab(); if (l[a] != l[b]) { t.link(a, b); edges.add(key(a, b)) } }
                1 -> { val had = a != b && key(a, b) in edges; eq(t.cut(a, b), had, "lct cut"); if (had) edges.remove(key(a, b)) }
                2 -> { val l = lab(); eq(t.connected(a, b), l[a] == l[b], "lct connected") }
                3 -> { val v = rl(-10, 10); vals[a] = v; t.set(a, v) }
                else -> {
                    val p = path(a, b)
                    if (p != null) {
                        eq(t.pathSum(a, b), p.sumOf { vals[it] }, "lct pathSum")
                        val r = ri(0, n - 1); val pr = path(r, a); val pr2 = path(r, b)
                        if (pr != null && pr2 != null) {
                            val sa = pr.reversed(); val sb = pr2.reversed(); var i = 0
                            while (i + 1 < sa.size && i + 1 < sb.size && sa[i + 1] == sb[i + 1]) i++
                            eq(t.lca(r, a, b), sa[i], "lct lca")
                        }
                    }
                }
            }
        }
    }
}
