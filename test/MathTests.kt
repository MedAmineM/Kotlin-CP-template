import java.math.BigInteger
import T.check
import T.eq
import T.ri
import T.rl

object MathTests {
    private const val P = 998244353L

    fun modInt() = repeat(20000) {
        val x = rl(-2_000_000_000_000L, 2_000_000_000_000L); val y = rl(1, 2_000_000_000L)
        val a = ModInt.of(x); val b = ModInt.of(y)
        val xm = Math.floorMod(x, P); val ym = Math.floorMod(y, P)
        eq((a + b).v.toLong(), (xm + ym) % P, "mi +"); eq((a - b).v.toLong(), Math.floorMod(xm - ym, P), "mi -")
        eq((a * b).v.toLong(), xm * ym % P, "mi *"); eq(((a / b) * b).v, a.v, "mi /")
        eq((-a).v.toLong(), (P - xm) % P, "mi neg"); eq(a.pow(13).v.toLong(), T.pw(xm, 13, P), "mi pow")
        eq((a * 3).v.toLong(), xm * 3 % P, "mi *int"); eq(5.mi.v, 5, "mi ext")
    }

    fun comb() {
        val c = Comb(60)
        val pas = Array(61) { LongArray(61) }
        for (i in 0..60) { pas[i][0] = 1; for (j in 1..i) pas[i][j] = (pas[i - 1][j - 1] + pas[i - 1][j]) % P }
        for (i in 0..60) for (j in -2..62) eq(c.C(i, j), if (j in 0..i) pas[i][j] else 0L, "C($i,$j)")
        eq(c.catalan(10), 16796L, "catalan"); eq(c.starsBars(5, 3), 21L, "stars"); eq(c.multinomial(2, 3, 1), 60L, "multinomial")
        for (i in 1..60) eq(c.inv(i) * i % P, 1L, "inv")
        val small = Comb(6, 7)
        repeat(500) {
            val n = rl(0, 3000); val k = rl(0, n)
            eq(small.lucas(n, k), BigInteger.valueOf(n).let { nn -> var r = BigInteger.ONE; for (i in 0 until k) r = r.multiply(nn.subtract(BigInteger.valueOf(i))).divide(BigInteger.valueOf(i + 1)); r }.mod(BigInteger.valueOf(7)).toLong(), "lucas")
        }
    }

    private fun naiveConv(a: LongArray, b: LongArray, m: Long): LongArray {
        if (a.isEmpty() || b.isEmpty()) return LongArray(0)
        val r = Array(a.size + b.size - 1) { BigInteger.ZERO }
        for (i in a.indices) for (j in b.indices) r[i + j] = r[i + j].add(BigInteger.valueOf(a[i]).multiply(BigInteger.valueOf(b[j])))
        return LongArray(r.size) { if (m == 0L) r[it].toLong() else r[it].mod(BigInteger.valueOf(m)).toLong() }
    }

    fun ntt() = repeat(150) {
        val n = ri(0, if (it % 10 == 0) 600 else 80); val m = ri(0, if (it % 10 == 0) 600 else 80)
        val a = T.rarr(n, -2_000_000_000L, 2_000_000_000L); val b = T.rarr(m, -2_000_000_000L, 2_000_000_000L)
        T.eqL(NTT.convolution(a, b), naiveConv(a, b, P), "ntt 998")
        T.eqL(NTT.convolution(a, b, 167772161L), naiveConv(a, b, 167772161L), "ntt other prime")
        T.eqL(NTT.convolutionAnyMod(a, b, 1_000_000_007L), naiveConv(a, b, 1_000_000_007L), "ntt anymod")
        T.eqL(NTT.convolutionAnyMod(a, b, 2_147_483_647L), naiveConv(a, b, 2_147_483_647L), "ntt anymod 2^31-1")
    }

    fun fft() = repeat(100) {
        val n = ri(0, 500); val m = ri(0, 500)
        val a = T.rarr(n, -100000, 100000); val b = T.rarr(m, -100000, 100000)
        T.eqL(FFT.multiply(a, b), naiveConv(a, b, 0), "fft")
    }

    fun poly() = repeat(60) {
        val n = ri(1, 70)
        val f = T.rarr(n, 0, P - 1).also { it[0] = rl(1, P - 1) }
        val inv = Poly.inv(f, n)
        val prod = Poly.mul(f, inv); for (i in 0 until n) eq(prod[i], if (i == 0) 1L else 0L, "poly inv")
        // exp vs naive: g = exp(h), g' = h' g  =>  i g_i = Σ_{j=1}^{i} j h_j g_{i-j}
        val h = T.rarr(n, 0, P - 1).also { it[0] = 0 }
        val e = Poly.exp(h, n)
        val g = LongArray(n); g[0] = 1
        val iv = LongArray(n + 1) { if (it == 0) 0 else T.pw(it.toLong(), P - 2, P) }
        for (i in 1 until n) { var s = 0L; for (j in 1..i) s = (s + j * h[j] % P * g[i - j]) % P; g[i] = s * iv[i] % P }
        T.eqL(e, g, "poly exp")
        val one = f.copyOf().also { it[0] = 1 }
        T.eqL(Poly.exp(Poly.log(one, n), n), one, "poly exp(log)")
        // pow vs repeated multiplication (with leading zeros sometimes)
        val q = T.rarr(ri(1, 8), 0, 5).also { if (T.rnd.nextBoolean()) it[0] = 0 }
        val k = rl(0, 6)
        var naive = LongArray(n).also { it[0] = 1 }
        repeat(k.toInt()) { naive = naiveConv(naive, q, P).copyOf(n) }
        T.eqL(Poly.pow(q, k, n), naive, "poly pow k=$k")
    }

    fun factor() {
        for (x in 0L..20000L) eq(Factor.isPrime(x), BigInteger.valueOf(x).isProbablePrime(50), "isPrime small $x")
        val specials = longArrayOf(561, 1105, 1729, 2465, 3215031751L, 1_000_000_007L * 998_244_353L, 4_611_686_014_132_420_609L /* (2^31-1)^2 */,
            999_999_999_999_999_989L, 1_000_000_000_000_000_003L, 4_611_686_018_427_387_847L, 3_825_123_056_546_413_051L)
        for (x in specials) eq(Factor.isPrime(x), BigInteger.valueOf(x).isProbablePrime(60), "isPrime special $x")
        repeat(3000) {
            val x = when (it % 3) { 0 -> rl(2, (1L shl 62) - 1); 1 -> rl(2, 1_000_000_000_000L); else -> { var p: Long; do { p = rl(2, 3_000_000_000L) } while (!BigInteger.valueOf(p).isProbablePrime(40)); var q: Long; do { q = rl(2, 1_500_000_000L) } while (!BigInteger.valueOf(q).isProbablePrime(40)); p * q } }
            eq(Factor.isPrime(x), BigInteger.valueOf(x).isProbablePrime(60), "isPrime random $x")
            if (it % 3 != 0 || it % 30 == 0) {
                val f = Factor.factor(x)
                var prod = BigInteger.ONE; for (p in f) { prod = prod.multiply(BigInteger.valueOf(p)); check(BigInteger.valueOf(p).isProbablePrime(60)) { "factor prime $p of $x" } }
                eq(prod, BigInteger.valueOf(x), "factor product")
            }
        }
        T.eqL(Factor.divisors(360), NT.divisors(360), "divisors")
        T.eqL(Factor.divisors(1), longArrayOf(1), "divisors 1")
    }

    fun sieve() {
        val n = 5000; val s = Sieve(n, withPhi = true, withMu = true)
        for (x in 2..n) {
            var sp = 2; while (x % sp != 0) sp++
            eq(s.spf[x], sp, "spf"); eq(s.isPrime(x), sp == x, "sieve prime")
            eq(s.phi[x].toLong(), NT.phi(x.toLong()), "phi")
            val fs = s.factor(x); eq(fs.fold(1) { a, b -> a * b }, x, "sieve factor")
            eq(s.mu[x], if (fs.distinct().size != fs.size) 0 else if (fs.size % 2 == 0) 1 else -1, "mu")
            T.eqI(s.distinct(x), fs.distinct().toIntArray(), "distinct")
        }
        eq(s.primes.size, 669, "pi(5000)")
        eq(Sieve(1).primes.size, 0, "sieve(1)")
    }

    fun numberTheory() {
        repeat(5000) {
            val a = rl(-1_000_000_000_000L, 1_000_000_000_000L); val b = rl(-1_000_000_000_000L, 1_000_000_000_000L)
            val (g, x, y) = NT.extGcd(a, b)
            eq(g, T.gcd(a, b), "extgcd g"); eq(BigInteger.valueOf(a).multiply(BigInteger.valueOf(x)).add(BigInteger.valueOf(b).multiply(BigInteger.valueOf(y))), BigInteger.valueOf(g), "extgcd bezout")
            val m = rl(1, 1_000_000_000L); val iv = NT.inv(a, m)
            if (T.gcd(Math.floorMod(a, m), m) == 1L) eq(BigInteger.valueOf(a).multiply(BigInteger.valueOf(iv)).mod(BigInteger.valueOf(m)), BigInteger.ONE.mod(BigInteger.valueOf(m)), "inv") else eq(iv, -1L, "inv none")
        }
        repeat(3000) {
            val m1 = rl(1, 30); val m2 = rl(1, 30); val r1 = rl(0, m1 - 1); val r2 = rl(0, m2 - 1)
            val l = m1 / T.gcd(m1, m2) * m2
            val exp = (0 until l).firstOrNull { it % m1 == r1 && it % m2 == r2 }
            val got = NT.crt(r1, m1, r2, m2)
            if (exp == null) eq(got, null, "crt none") else { eq(got!![0], exp, "crt x"); eq(got[1], l, "crt lcm") }
        }
        val big = NT.crt(longArrayOf(3, 5), longArrayOf(1_000_000_007L, 998_244_353L))!!
        eq(big[0] % 1_000_000_007L, 3L, "crt big 1"); eq(big[0] % 998_244_353L, 5L, "crt big 2")
        repeat(3000) {
            val m = rl(1, 60); val a = rl(0, 80); val b = rl(0, 80)
            var exp = -1L; var cur = 1L % m
            for (x in 0L..200L) { if (cur == Math.floorMod(b, m)) { exp = x; break }; cur = cur * (a % m) % m }
            eq(NT.discreteLog(a, b, m), exp, "dlog a=$a b=$b m=$m")
        }
        for (p in listOf(2L, 3L, 5L, 7L, 13L, 17L, 97L, 998244353L, 1_000_000_007L)) repeat(200) {
            val a = rl(0, p - 1); val r = NT.sqrtMod(a, p)
            val isQR = a == 0L || p == 2L || T.pw(a, (p - 1) / 2, p) == 1L
            if (isQR) eq(r * r % p, a, "sqrtMod") else eq(r, -1L, "sqrtMod none")
        }
        for (p in listOf(2L, 3L, 7L, 998244353L, 1_000_000_007L)) {
            val g = NT.primitiveRoot(p)
            val fs = NT.divisors(p - 1).filter { it != p - 1 }
            check(fs.all { T.pw(g, it, p) != 1L } && T.pw(g, p - 1, p) == 1L) { "primitive root $p" }
        }
        repeat(3000) {
            val n = rl(0, 40); val m = rl(1, 20); val a = rl(-30, 30); val b = rl(-30, 30)
            var s = 0L; for (i in 0 until n) s += Math.floorDiv(a * i + b, m)
            eq(NT.floorSum(n, m, a, b), s, "floorSum")
        }
    }

    fun matrix() = repeat(100) {
        val n = ri(1, 5); val mod = if (T.rnd.nextBoolean()) P else 1_000_000_007L
        val a = Matrix(n, n, mod); for (i in 0 until n) for (j in 0 until n) a[i, j] = rl(0, mod - 1)
        val k = rl(0, 20)
        var naive = Matrix.identity(n, mod)
        repeat(k.toInt()) {
            val r = Matrix(n, n, mod)
            for (i in 0 until n) for (j in 0 until n) { var s = BigInteger.ZERO; for (t in 0 until n) s = s.add(BigInteger.valueOf(naive[i, t]).multiply(BigInteger.valueOf(a[t, j]))); r[i, j] = s.mod(BigInteger.valueOf(mod)).toLong() }
            naive = r
        }
        val p = a.pow(k)
        for (i in 0 until n) for (j in 0 until n) eq(p[i, j], naive[i, j], "matrix pow")
        val fib = Matrix(2, 2, P); fib[0, 0] = 1; fib[0, 1] = 1; fib[1, 0] = 1
        eq(fib.pow(90)[0, 1], 2880067194370816120L % P, "fib")
    }

    fun gauss() = repeat(300) {
        val p = 7L; val n = ri(1, 4); val m = ri(1, 4)
        val a = Array(n) { T.rarr(m, 0, p - 1) }; val b = T.rarr(n, 0, p - 1)
        val x = Gauss.solveMod(a, b, p)
        // brute over all p^m assignments
        var exists = false; val cur = LongArray(m)
        fun go(i: Int) { if (exists) return; if (i == m) { exists = (0 until n).all { r -> (0 until m).sumOf { c -> a[r][c] * cur[c] } % p == b[r] }; return }; for (v in 0 until p) { cur[i] = v.toLong(); go(i + 1) } }
        go(0)
        eq(x != null, exists, "gauss exists")
        if (x != null) for (r in 0 until n) eq((0 until m).sumOf { c -> a[r][c] * x[c] } % p, b[r], "gauss solution")
        val sq = Array(n) { T.rarr(n, 0, p - 1) }
        // brute determinant via permutations
        // Leibniz formula with explicit inversion counting
        var det = 0L
        val pm = IntArray(n) { it }
        fun permute(k: Int) {
            if (k == n) { var invc = 0; for (i in 0 until n) for (j in i + 1 until n) if (pm[i] > pm[j]) invc++; var pr = 1L; for (i in 0 until n) pr = pr * sq[i][pm[i]] % p; det = Math.floorMod(det + (if (invc % 2 == 0) pr else -pr), p); return }
            for (i in k until n) { var t = pm[k]; pm[k] = pm[i]; pm[i] = t; permute(k + 1); t = pm[k]; pm[k] = pm[i]; pm[i] = t }
        }
        permute(0)
        eq(Gauss.detMod(sq, p), det, "det")
        val iv = Gauss.inverseMod(sq, p)
        eq(iv != null, det != 0L, "inverse exists")
        if (iv != null) for (i in 0 until n) for (j in 0 until n) eq((0 until n).sumOf { sq[i][it] * iv[it][j] } % p, if (i == j) 1L else 0L, "inverse")
        eq(Gauss.rankMod(sq, p) == n, det != 0L, "rank")
        val ad = Array(n) { DoubleArray(n) { T.rnd.nextDouble() * 10 - 5 } }; val bd = DoubleArray(n) { T.rnd.nextDouble() * 10 }
        val xd = Gauss.solveDouble(ad, bd)
        if (xd != null) for (r in 0 until n) check(Math.abs((0 until n).sumOf { ad[r][it] * xd[it] } - bd[r]) < 1e-6) { "gauss double" }
    }

    fun xorBasis() = repeat(300) {
        val xb = XorBasis(10); val span = HashSet<Long>(); span.add(0)
        repeat(ri(0, 12)) {
            val x = rl(0, 1023); val added = xb.insert(x)
            eq(added, x !in span, "xb insert")
            val nw = span.map { it xor x }; span.addAll(nw)
        }
        eq(xb.count(), span.size.toLong(), "xb count")
        val sorted = span.sorted()
        for (k in sorted.indices) eq(xb.kth(k.toLong()), sorted[k], "xb kth")
        eq(xb.kth(sorted.size.toLong()), -1L, "xb kth oob")
        repeat(20) { val q = rl(0, 1023); eq(xb.contains(q), q in span, "xb contains"); eq(xb.max(q), span.maxOf { it xor q }, "xb max") }
    }

    fun berlekampMassey() = repeat(200) {
        val d = ri(1, 8); val c = T.rarr(d, 0, P - 1); val init = T.rarr(d, 0, P - 1)
        val s = LongArray(200); for (i in 0 until 200) s[i] = if (i < d) init[i] else { var v = 0L; for (j in 0 until d) v = (v + c[j] * s[i - 1 - j]) % P; v }
        val found = BM.find(s.copyOf(2 * d + 4))
        check(found.size <= d) { "bm order" }
        for (k in listOf(0L, 5L, 50L, 199L)) eq(BM.kthTerm(s, found, k), s[k.toInt()], "bm kth $k")
        eq(BM.guess(longArrayOf(0, 1, 1, 2, 3, 5, 8, 13), 90), 2880067194370816120L % P, "bm fib")
    }

    fun lagrange() = repeat(300) {
        val deg = ri(0, 8); val coef = T.rarr(deg + 1, 0, P - 1)
        fun ev(x: Long): Long { var r = 0L; val xm = Math.floorMod(x, P); for (i in deg downTo 0) r = (r * xm + coef[i]) % P; return r }
        val ys = LongArray(deg + 1 + ri(0, 3)) { ev(it.toLong()) }
        repeat(10) { val x = rl(-1_000_000_000_000_000L, 1_000_000_000_000_000L); eq(Lagrange.eval(ys, x), ev(x), "lagrange") }
        eq(Lagrange.eval(ys, 2), ev(2), "lagrange inside")
    }

    fun fwht() = repeat(200) {
        val k = ri(0, 6); val n = 1 shl k
        val a = T.rarr(n, 0, 1000); val b = T.rarr(n, 0, 1000)
        val xr = LongArray(n); val an = LongArray(n); val orr = LongArray(n)
        for (i in 0 until n) for (j in 0 until n) { xr[i xor j] += a[i] * b[j]; an[i and j] += a[i] * b[j]; orr[i or j] += a[i] * b[j] }
        T.eqL(FWHT.xorConv(a, b), LongArray(n) { xr[it] % P }, "xor conv"); T.eqL(FWHT.andConv(a, b), LongArray(n) { an[it] % P }, "and conv")
        T.eqL(FWHT.orConv(a, b), LongArray(n) { orr[it] % P }, "or conv"); T.eqL(FWHT.xorConv(a, b, 0), xr, "xor conv nomod")
        val s = a.copyOf(); FWHT.subsetSum(s)
        for (mask in 0 until n) { var e = 0L; for (sub in 0 until n) if (sub and mask == sub) e += a[sub]; eq(s[mask], e, "sos") }
        FWHT.subsetMobius(s); T.eqL(s, a, "mobius")
        val t = a.copyOf(); FWHT.supersetSum(t)
        for (mask in 0 until n) { var e = 0L; for (sup in 0 until n) if (sup and mask == mask) e += a[sup]; eq(t[mask], e, "superset") }
    }
}
