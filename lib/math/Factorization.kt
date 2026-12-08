/**
 * Name: Miller-Rabin + Pollard Rho (64-bit)
 * Category: Math
 * Tags: primality test, miller rabin, pollard rho, factorization, montgomery, divisors, big primes
 * Complexity: isPrime O(7 · log n); factor ~O(n^(1/4)) expected
 * Description: Deterministic primality test and factorization for 1 <= n < 2^62 (~4.6e18).
 * 128-bit products are done with Montgomery multiplication on Math.multiplyHigh — no BigInteger, fast.
 * Usage:
 *   Factor.isPrime(n); Factor.factor(n)  // sorted prime factors with multiplicity
 *   Factor.divisors(n)                    // sorted
 */
object Factor {
    class Mont(val n: Long) {         // odd n < 2^62
        val nInvNeg: Long
        val r2: Long
        val one: Long
        init {
            var inv = n
            repeat(5) { inv *= 2 - n * inv }
            nInvNeg = -inv
            var r = java.lang.Long.remainderUnsigned(-n, n)        // 2^64 mod n
            one = r
            repeat(64) { r = r shl 1; if (r >= n) r -= n }
            r2 = r
        }
        fun mul(a: Long, b: Long): Long {
            val lo = a * b
            val hi = Math.multiplyHigh(a, b)
            val m = lo * nInvNeg
            val mnHi = Math.multiplyHigh(m, n) + ((m shr 63) and n)
            var t = hi + mnHi + (if (lo != 0L) 1L else 0L)
            if (t >= n) t -= n
            return t
        }
        fun to(x: Long): Long = mul(x % n, r2)
        fun from(x: Long): Long = mul(x, 1)
        fun pow(b0: Long, e0: Long): Long { var r = one; var b = b0; var e = e0; while (e > 0) { if (e and 1L == 1L) r = mul(r, b); b = mul(b, b); e = e shr 1 }; return r }
    }
    private val small = longArrayOf(2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37)
    private val bases = longArrayOf(2, 325, 9375, 28178, 450775, 9780504, 1795265022)
    fun isPrime(n: Long): Boolean {
        if (n < 2) return false
        for (p in small) if (n % p == 0L) return n == p
        if (n < 37L * 37) return true
        val mt = Mont(n)
        var d = n - 1; var s = 0
        while (d and 1L == 0L) { d = d shr 1; s++ }
        val one = mt.one; val mOne = mt.to(n - 1)
        for (a in bases) {
            if (a % n == 0L) continue
            var x = mt.pow(mt.to(a), d)
            if (x == one || x == mOne) continue
            var ok = false
            for (i in 1 until s) { x = mt.mul(x, x); if (x == mOne) { ok = true; break } }
            if (!ok) return false
        }
        return true
    }
    private fun gcd(a0: Long, b0: Long): Long { var a = a0; var b = b0; while (b != 0L) { val t = a % b; a = b; b = t }; return a }
    private val rnd = java.util.Random(0x1234567L)
    /** returns a non-trivial factor of composite n */
    private fun rho(n: Long): Long {
        if (n % 2 == 0L) return 2
        val mt = Mont(n)
        while (true) {
            val c = mt.to(1 + Math.floorMod(rnd.nextLong(), n - 1))
            var y = mt.to(Math.floorMod(rnd.nextLong(), n))
            val m = 128
            var g = 1L; var r = 1; var q = mt.one
            var x = y; var ys = y
            fun f(v: Long): Long { val s = mt.mul(v, v) + c; return if (s >= n) s - n else s }
            while (g == 1L) {
                x = y
                repeat(r) { y = f(y) }
                var k = 0
                while (k < r && g == 1L) {
                    ys = y
                    val lim = minOf(m, r - k)
                    for (i in 0 until lim) { y = f(y); q = mt.mul(q, if (x > y) x - y else y - x) }
                    g = gcd(q, n)
                    k += m
                }
                r *= 2
            }
            if (g == n) {
                do { ys = f(ys); g = gcd(if (x > ys) x - ys else ys - x, n) } while (g == 1L)
            }
            if (g != n) return g
        }
    }
    fun factor(n: Long): LongArray {
        val res = ArrayList<Long>()
        fun go(x0: Long) {
            var x = x0
            if (x == 1L) return
            for (p in small) while (x % p == 0L) { res.add(p); x /= p }
            if (x == 1L) return
            if (isPrime(x)) { res.add(x); return }
            val d = rho(x)
            go(d); go(x / d)
        }
        go(n)
        res.sort()
        return res.toLongArray()
    }
    fun divisors(n: Long): LongArray {
        val f = factor(n)
        var ds = longArrayOf(1)
        var i = 0
        while (i < f.size) {
            var j = i
            while (j < f.size && f[j] == f[i]) j++
            val e = j - i
            val nd = LongArray(ds.size * (e + 1)); var c = 0
            for (d in ds) { var x = d; for (k in 0..e) { nd[c++] = x; x *= f[i] } }
            ds = nd; i = j
        }
        ds.sort()
        return ds
    }
}
