import T.check
import T.eq
import T.ri
import T.rl

object StringTests {
    fun kmpZ() = repeat(500) {
        val s = T.rstr(ri(0, 40), ri(1, 3))
        val pi = KMP.prefix(s); val z = ZFunction.z(s)
        for (i in s.indices) {
            var best = 0; for (l in 1..i) if (String(s, 0, l) == String(s, i - l + 1, l)) best = l
            eq(pi[i], best, "prefix fn")
            var zz = 0; while (i + zz < s.size && s[zz] == s[i + zz]) zz++
            eq(z[i], if (i == 0) s.size else zz, "z fn")
        }
        T.eqI(KMP.prefix(IntArray(s.size) { s[it].code }), pi, "prefix int")
        T.eqI(ZFunction.z(IntArray(s.size) { s[it].code }), z, "z int")
        val p = T.rstr(ri(1, 4), 2); val t = T.rstr(ri(0, 40), 2)
        val exp = (0..t.size - p.size).filter { String(t, it, p.size) == String(p) }.toIntArray()
        T.eqI(KMP.find(t, p), exp, "kmp find")
        val aut = KMP.automaton(p, 2); var st = 0; val got = ArrayList<Int>()
        for (i in t.indices) { st = aut[st][t[i] - 'a']; if (st == p.size) got.add(i - p.size + 1) }
        T.eqI(got.toIntArray(), exp, "kmp automaton")
    }

    fun manacher() = repeat(500) {
        val s = T.rstr(ri(0, 30), ri(1, 3)); val m = Manacher(s)
        var bl = 0
        for (l in 0..s.size) for (r in l..s.size) {
            val pal = String(s, l, r - l) == String(s, l, r - l).reversed()
            eq(m.isPal(l, r), pal, "manacher isPal"); if (pal) bl = maxOf(bl, r - l)
        }
        val (st, len) = m.longest(); eq(len, bl, "manacher longest"); check(m.isPal(st, st + len)) { "longest is pal" }
    }

    fun hashing() = repeat(300) {
        val s = T.rstr(ri(1, 40), 2); val h = StringHash(s); val n = s.size
        repeat(100) {
            val l1 = ri(0, n); val r1 = ri(l1, n); val l2 = ri(0, n); val r2 = ri(l2, n)
            eq(h.get(l1, r1) == h.get(l2, r2), String(s, l1, r1 - l1) == String(s, l2, r2 - l2), "hash eq")
        }
        val i = ri(0, n - 1); val j = ri(0, n - 1); var lc = 0; while (i + lc < n && j + lc < n && s[i + lc] == s[j + lc]) lc++
        eq(h.lcp(i, j), lc, "hash lcp")
        val cut = ri(0, n); eq(StringHash.concat(h.get(0, cut), h.get(cut, n), n - cut), h.get(0, n), "hash concat")
        val other = StringHash(String(s)); eq(other.get(0, n), h.get(0, n), "hash shared base")
    }

    fun suffixArray() = repeat(300) {
        val s = T.rstr(ri(0, 40), ri(1, 3)); val n = s.size; val sa = SuffixArray(s)
        val exp = (0 until n).sortedBy { String(s, it, n - it) }.toIntArray()
        T.eqI(sa.sa, exp, "suffix array")
        for (k in 0 until n - 1) { val a = exp[k]; val b = exp[k + 1]; var l = 0; while (a + l < n && b + l < n && s[a + l] == s[b + l]) l++; eq(sa.lcp[k], l, "lcp") }
        val set = HashSet<String>(); for (i in 0 until n) for (j in i + 1..n) set.add(String(s, i, j - i))
        eq(sa.distinctSubstrings(), set.size.toLong(), "distinct substrings sa")
        if (n > 0) repeat(20) { val i = ri(0, n - 1); val j = ri(0, n - 1); var l = 0; while (i + l < n && j + l < n && s[i + l] == s[j + l]) l++; eq(sa.lcpOf(i, j), l, "lcpOf") }
        val big = IntArray(ri(1, 30)) { ri(-1_000_000_000, 1_000_000_000) }
        val e2 = big.indices.sortedWith { x, y -> var k = 0; while (x + k < big.size && y + k < big.size && big[x + k] == big[y + k]) k++; if (x + k == big.size) -1 else if (y + k == big.size) 1 else big[x + k].compareTo(big[y + k]) }
        T.eqI(SuffixArray(big).sa, e2.toIntArray(), "sa int values")
    }

    fun suffixAutomaton() = repeat(300) {
        val s = T.rstr(ri(0, 40), ri(1, 3)); val n = s.size; val sam = SuffixAutomaton(s)
        val set = HashSet<String>(); for (i in 0 until n) for (j in i + 1..n) set.add(String(s, i, j - i))
        eq(sam.distinctSubstrings(), set.size.toLong(), "sam distinct")
        repeat(20) {
            val t = T.rstr(ri(1, 4), 3); val ts = String(t)
            val occ = (0..n - t.size).count { String(s, it, t.size) == ts }
            eq(sam.countOccurrences(t), occ, "sam occ"); eq(sam.contains(t), occ > 0, "sam contains")
        }
        val t = T.rstr(ri(0, 30), 3); var best = 0
        for (i in t.indices) for (j in i + 1..t.size) if (String(t, i, j - i) in set) best = maxOf(best, j - i)
        eq(sam.lcs(t).first, best, "sam lcs")
    }

    fun ahoCorasick() = repeat(300) {
        val pats = List(ri(1, 6)) { T.rstr(ri(1, 4), 2) }; val text = T.rstr(ri(0, 50), 2)
        val ac = AhoCorasick(pats); val cnt = ac.countMatches(text)
        for (i in pats.indices) eq(cnt[i], (0..text.size - pats[i].size).count { String(text, it, pats[i].size) == String(pats[i]) }, "aho count")
    }

    fun eertree() = repeat(300) {
        val s = T.rstr(ri(0, 40), ri(1, 3)); val n = s.size; val et = Eertree(s); et.computeCounts()
        val pals = HashMap<String, Long>()
        for (i in 0 until n) for (j in i + 1..n) { val x = String(s, i, j - i); if (x == x.reversed()) pals[x] = (pals[x] ?: 0L) + 1 }
        eq(et.distinct(), pals.size, "eertree distinct")
        val got = HashMap<Int, Long>(); for (v in 2 until et.size) got[et.len[v]] = (got[et.len[v]] ?: 0L) + et.cnt[v]
        val exp = HashMap<Int, Long>(); for ((k, c) in pals) exp[k.length] = (exp[k.length] ?: 0L) + c
        eq(got, exp, "eertree counts by length")
    }

    fun binaryTrie() = repeat(100) {
        val t = BinaryTrie(6, 2); val ref = ArrayList<Long>()
        repeat(200) {
            val x = rl(0, 63)
            when (ri(0, 3)) {
                0 -> { t.insert(x); ref.add(x) }
                1 -> eq(t.remove(x), ref.remove(x), "trie remove")
                2 -> if (ref.isNotEmpty()) { eq(t.maxXor(x), ref.maxOf { it xor x }, "trie max"); eq(t.minXor(x), ref.minOf { it xor x }, "trie min") }
                else -> { val k = rl(0, 64); eq(t.countXorLess(x, k), ref.count { (it xor x) < k }, "trie countXorLess") }
            }
            eq(t.size, ref.size, "trie size")
        }
    }

    fun minRotation() = repeat(500) {
        val s = T.rstr(ri(1, 20), ri(1, 3)); val n = s.size
        val rots = (0 until n).map { String(s, it, n - it) + String(s, 0, it) }
        val best = rots.minOrNull()!!
        eq(rots[MinRotation.minRotation(s)], best, "min rotation")
        val f = MinRotation.duval(s); val parts = f.indices.map { String(s, f[it], (if (it + 1 < f.size) f[it + 1] else n) - f[it]) }
        for (p in parts) check((1 until p.length).all { p < p.substring(it) + p.substring(0, it) || p.substring(it) + p.substring(0, it) == p } && (1 until p.length).all { p < p.substring(it) }) { "lyndon $p" }
        for (i in 0 until parts.size - 1) check(parts[i] >= parts[i + 1]) { "lyndon order" }
        eq(parts.joinToString(""), String(s), "lyndon concat")
    }
}

object GeoTests {
    fun hull() = repeat(300) {
        val n = ri(1, 25); val pts = List(n) { Pt(rl(-6, 6), rl(-6, 6)) }
        val h = ConvexHull.hull(pts)
        if (h.size >= 3) {
            for (i in h.indices) check(Pt.cross(h[i], h[(i + 1) % h.size], h[(i + 2) % h.size]) > 0) { "hull strictly convex ccw" }
            for (p in pts) check(Polygon.pointInConvex(h, p) >= 0) { "hull contains all" }
            // every input point strictly outside the hull of the others is a vertex: compare area with brute
            var bestArea = 0L
            for (p in pts) for (q in pts) for (r in pts) bestArea = maxOf(bestArea, Math.abs(Pt.cross(p, q, r)))
            check(Polygon.area2(h) >= bestArea) { "hull area" }
        }
        var d = 0L; for (p in pts) for (q in pts) d = maxOf(d, (p - q).norm2())
        eq(ConvexHull.diameter2(h), d, "diameter")
        val hc = ConvexHull.hull(pts, keepCollinear = true)
        for (p in pts.distinct()) { val onB = h.size >= 3 && Polygon.pointInPolygon(h, p) == 0; if (onB) check(p in hc) { "collinear kept" } }
    }

    fun polygon() = repeat(300) {
        // star-shaped polygon around origin: sort random points by angle
        val n = ri(3, 12)
        val pts = List(n) { Pt(rl(-10, 10), rl(-10, 10)) }.filter { it != Pt(0, 0) }.distinctBy { Math.atan2(it.y.toDouble(), it.x.toDouble()) }.sortedWith(Pt.angleCmp)
        if (pts.size < 3) return@repeat
        if (Polygon.area2(pts) <= 0) return@repeat
        repeat(60) {
            val q = Pt(rl(-11, 11), rl(-11, 11))
            var onB = false
            for (i in pts.indices) if (Polygon.onSegment(pts[i], pts[(i + 1) % pts.size], q)) onB = true
            // winding number with angles (independent method)
            var ang = 0.0
            for (i in pts.indices) {
                val a = pts[i] - q; val b = pts[(i + 1) % pts.size] - q
                ang += Math.atan2((a cross b).toDouble(), (a dot b).toDouble())
            }
            val exp = if (onB) 0 else if (Math.abs(ang) > 1) 1 else -1
            eq(Polygon.pointInPolygon(pts, q), exp, "pointInPolygon")
        }
        val sq = listOf(Pt(0, 0), Pt(4, 0), Pt(4, 4), Pt(0, 4))
        eq(Polygon.boundaryPoints(sq), 16L, "boundary"); eq(Polygon.interiorPoints(sq), 9L, "interior")
    }

    fun segments() = repeat(5000) {
        val a = Pt(rl(-4, 4), rl(-4, 4)); val b = Pt(rl(-4, 4), rl(-4, 4)); val c = Pt(rl(-4, 4), rl(-4, 4)); val d = Pt(rl(-4, 4), rl(-4, 4))
        // independent exact check with parameters as fractions
        val r = b - a; val s = d - c; val den = r cross s; val qp = c - a
        val exp = if (den != 0L) {
            val tn = qp cross s; val un = qp cross r
            fun inside(num: Long) = if (den > 0) num in 0..den else num in den..0
            inside(tn) && inside(un)
        } else if ((qp cross r) != 0L) false
        else {
            // collinear: check bounding overlap along the dominant axis (handles points too)
            fun proj(p: Pt) = if (r.x != 0L || r.y != 0L) (p - a) dot r else (p - c) dot (if (s.x != 0L || s.y != 0L) s else Pt(1, 0))
            if (r.x == 0L && r.y == 0L && s.x == 0L && s.y == 0L) a == c
            else if (r.x == 0L && r.y == 0L) Polygon.onSegment(c, d, a)
            else { val t0 = 0L; val t1 = r dot r; val p0 = proj(c); val p1 = proj(d); maxOf(t0, minOf(p0, p1)) <= minOf(t1, maxOf(p0, p1)) }
        }
        eq(Segments.intersects(a, b, c, d), exp, "segments $a $b $c $d")
        val ip = Segments.intersection(a, b, c, d)
        eq(ip != null, exp, "intersection exists")
        if (ip != null) {
            check(PtD.distToSegment(ip, PtD(a.x.toDouble(), a.y.toDouble()), PtD(b.x.toDouble(), b.y.toDouble())) < 1e-9) { "ip on ab" }
            check(PtD.distToSegment(ip, PtD(c.x.toDouble(), c.y.toDouble()), PtD(d.x.toDouble(), d.y.toDouble())) < 1e-9) { "ip on cd" }
        }
    }

    fun closestPair() = repeat(300) {
        val n = ri(2, 60); val xs = T.rarr(n, -1000, 1000); val ys = T.rarr(n, -1000, 1000)
        var best = Long.MAX_VALUE; for (i in 0 until n) for (j in i + 1 until n) { val dx = xs[i] - xs[j]; val dy = ys[i] - ys[j]; best = minOf(best, dx * dx + dy * dy) }
        val r = ClosestPair.find(xs, ys)
        eq(r[0], best, "closest pair"); val i = r[1].toInt(); val j = r[2].toInt()
        check(i != j && (xs[i] - xs[j]) * (xs[i] - xs[j]) + (ys[i] - ys[j]) * (ys[i] - ys[j]) == best) { "closest pair indices" }
    }

    fun mec() = repeat(300) {
        val n = ri(1, 8); val pts = List(n) { PtD(T.rnd.nextInt(21) - 10.0, T.rnd.nextInt(21) - 10.0) }
        val (c, r) = MinEnclosingCircle.find(pts)
        for (p in pts) check((p - c).len() <= r + 1e-6) { "mec contains" }
        var best = Double.MAX_VALUE
        fun tryC(cc: PtD, rr: Double) { if (pts.all { (it - cc).len() <= rr + 1e-7 }) best = minOf(best, rr) }
        if (n == 1) best = 0.0
        for (i in 0 until n) for (j in i until n) { val cc = (pts[i] + pts[j]) / 2.0; tryC(cc, (pts[i] - cc).len()) }
        for (i in 0 until n) for (j in i + 1 until n) for (k in j + 1 until n) {
            val a = pts[i]; val b = pts[j]; val cc = pts[k]
            val d = 2 * ((b - a) cross (cc - a)); if (Math.abs(d) < 1e-12) continue
            val bb = b - a; val c2 = cc - a
            val ux = (c2.y * (bb dot bb) - bb.y * (c2 dot c2)) / d; val uy = (bb.x * (c2 dot c2) - c2.x * (bb dot bb)) / d
            tryC(PtD(a.x + ux, a.y + uy), Math.hypot(ux, uy))
        }
        check(Math.abs(r - best) < 1e-6) { "mec optimal r=$r best=$best" }
    }
}

object MiscTests {
    fun lists() = repeat(100) {
        val v = IntList(1); val w = LongList(1); val ref = ArrayList<Int>()
        repeat(200) {
            if (ref.isEmpty() || T.rnd.nextInt(3) != 0) { val x = ri(-99, 99); v.add(x); w.add(x.toLong()); ref.add(x) }
            else { eq(v.pop(), ref.removeAt(ref.size - 1), "intlist pop"); w.pop() }
            if (ref.isNotEmpty()) { eq(v.last(), ref.last(), "last"); eq(w.last(), ref.last().toLong(), "long last") }
        }
        v.sort(); T.eqI(v.toArray(), ref.sorted().toIntArray(), "intlist sort")
    }

    fun compress() = repeat(200) {
        val a = T.rarr(ri(1, 40), -20, 20); val c = Compress(a); val d = a.distinct().sorted()
        eq(c.size, d.size, "compress size"); for (x in a) eq(c[c.id(x)], x, "compress id")
        repeat(10) { val x = rl(-25, 25); eq(c.lower(x), d.count { it < x }, "compress lower") }
    }

    fun lis() = repeat(300) {
        val a = T.rarr(ri(0, 30), 0, 10)
        for (strict in listOf(true, false)) {
            val n = a.size; val dp = IntArray(n) { 1 }
            for (i in 0 until n) for (j in 0 until i) if (if (strict) a[j] < a[i] else a[j] <= a[i]) dp[i] = maxOf(dp[i], dp[j] + 1)
            val res = LIS.find(a, strict)
            eq(res.size, dp.maxOrNull() ?: 0, "lis length")
            for (k in 1 until res.size) check(res[k - 1] < res[k] && (if (strict) a[res[k - 1]] < a[res[k]] else a[res[k - 1]] <= a[res[k]])) { "lis valid" }
        }
    }

    fun sliding() = repeat(300) {
        val n = ri(1, 30); val a = T.rarr(n, -20, 20); val k = ri(1, n)
        T.eqL(SlidingWindow.min(a, k), LongArray(n - k + 1) { i -> (i until i + k).minOf { a[it] } }, "window min")
        T.eqL(SlidingWindow.max(a, k), LongArray(n - k + 1) { i -> (i until i + k).maxOf { a[it] } }, "window max")
        val q = SlidingWindow.MinQueue(200); val ref = ArrayDeque<Long>()
        repeat(100) {
            if (ref.isEmpty() || T.rnd.nextBoolean()) { val x = rl(-50, 50); q.push(x); ref.addLast(x) } else eq(q.pop(), ref.removeFirst(), "minqueue pop")
            if (ref.isNotEmpty()) eq(q.min(), ref.minOrNull(), "minqueue min")
        }
    }

    fun dpOpt() = repeat(100) {
        val n = ri(1, 25); val a = T.rarr(n, 0, 20); val pre = LongArray(n + 1); for (i in 0 until n) pre[i + 1] = pre[i] + a[i]
        fun cost(l: Int, r: Int): Long { val s = pre[r + 1] - pre[l]; return s * s }     // segment [l, r]
        val groups = ri(1, n); val INF = Long.MAX_VALUE / 4
        var dp = LongArray(n) { cost(0, it) }
        var naive = dp.copyOf()
        repeat(groups - 1) {
            val p = dp; dp = DnC.layer(n) { k, i -> if (k == 0) INF else if (p[k - 1] >= INF) INF else p[k - 1] + cost(k, i) }
            val np = naive; naive = LongArray(n) { i -> var b = INF; for (k in 1..i) if (np[k - 1] < INF) b = minOf(b, np[k - 1] + cost(k, i)); b }
        }
        T.eqL(dp, naive, "dnc dp")
        // Knuth vs O(n^3)
        val m = ri(1, 20); val b = T.rarr(m, 1, 30); val pb = LongArray(m + 1); for (i in 0 until m) pb[i + 1] = pb[i] + b[i]
        val f = Array(m + 1) { LongArray(m + 1) }
        for (len in 2..m) for (l in 0..m - len) { val r = l + len; var best = Long.MAX_VALUE; for (k in l + 1 until r) best = minOf(best, f[l][k] + f[k][r]); f[l][r] = best + pb[r] - pb[l] }
        eq(Knuth.solve(m) { l, r -> pb[r] - pb[l] }, f[0][m], "knuth")
    }
}
