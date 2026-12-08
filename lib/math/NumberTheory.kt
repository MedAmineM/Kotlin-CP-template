/**
 * Name: Number Theory toolbox
 * Category: Math
 * Tags: extended gcd, modular inverse, crt, chinese remainder, totient, divisors, primitive root,
 *       discrete log, bsgs, tonelli shanks, sqrt mod, floor sum
 * Complexity: extGcd O(log), crt O(log), discreteLog O(sqrt m), sqrtMod O(log² p), floorSum O(log)
 * Description: `crt` handles non-coprime moduli and returns null when inconsistent (uses BigInteger for the one
 * risky product, so moduli up to ~1e18 are fine). `discreteLog(a, b, m)`: smallest x >= 0 with a^x ≡ b (mod m), any m
 * (m < ~3e9). `sqrtMod(a, p)`: some x with x² ≡ a (mod p prime), or -1. `floorSum(n, m, a, b)` = Σ_{i<n} ⌊(a·i+b)/m⌋.
 * Usage:
 *   val (g, x, y) = NT.extGcd(a, b)            // a*x + b*y = g
 *   NT.inv(a, m); NT.crt(r1, m1, r2, m2)       // longArrayOf(r, lcm) or null
 *   NT.phi(n); NT.divisors(n); NT.primitiveRoot(p); NT.discreteLog(a, b, m); NT.sqrtMod(a, p); NT.floorSum(n, m, a, b)
 */
object NT {
    fun gcd(a0: Long, b0: Long): Long { var a = Math.abs(a0); var b = Math.abs(b0); while (b != 0L) { val t = a % b; a = b; b = t }; return a }
    fun extGcd(a: Long, b: Long): LongArray {
        var oldR = a; var r = b; var oldS = 1L; var s = 0L; var oldT = 0L; var t = 1L
        while (r != 0L) {
            val q = oldR / r
            var tmp = oldR - q * r; oldR = r; r = tmp
            tmp = oldS - q * s; oldS = s; s = tmp
            tmp = oldT - q * t; oldT = t; t = tmp
        }
        if (oldR < 0) { oldR = -oldR; oldS = -oldS; oldT = -oldT }
        return longArrayOf(oldR, oldS, oldT)
    }
    /** inverse of a modulo m (any m >= 1), or -1 if gcd(a, m) != 1 */
    fun inv(a: Long, m: Long): Long {
        val r = extGcd(Math.floorMod(a, m), m)
        return if (r[0] != 1L) -1 else Math.floorMod(r[1], m)
    }
    fun pw(b0: Long, e0: Long, m: Long): Long { var r = 1L % m; var b = Math.floorMod(b0, m); var e = e0; while (e > 0) { if (e and 1L == 1L) r = r * b % m; b = b * b % m; e = e shr 1 }; return r }
    /** x ≡ r1 (mod m1), x ≡ r2 (mod m2) -> longArrayOf(x, lcm) with 0 <= x < lcm, or null */
    fun crt(r1: Long, m1: Long, r2: Long, m2: Long): LongArray? {
        val g = gcd(m1, m2)
        val diff = r2 - r1
        if (Math.floorMod(diff, g) != 0L) return null
        val m2g = m2 / g
        val l = m1 / g * m2
        val k = java.math.BigInteger.valueOf(Math.floorMod(diff / g, m2g))
            .multiply(java.math.BigInteger.valueOf(inv(m1 / g, m2g))).mod(java.math.BigInteger.valueOf(m2g)).toLong()
        val x = java.math.BigInteger.valueOf(m1).multiply(java.math.BigInteger.valueOf(k)).add(java.math.BigInteger.valueOf(r1))
            .mod(java.math.BigInteger.valueOf(l)).toLong()
        return longArrayOf(x, l)
    }
    fun crt(rs: LongArray, ms: LongArray): LongArray? {
        var cur = longArrayOf(0, 1)
        for (i in rs.indices) cur = crt(cur[0], cur[1], rs[i], ms[i]) ?: return null
        return cur
    }
    fun phi(n0: Long): Long {
        var n = n0; var r = n0; var p = 2L
        while (p * p <= n) { if (n % p == 0L) { while (n % p == 0L) n /= p; r -= r / p }; p++ }
        if (n > 1) r -= r / n
        return r
    }
    fun divisors(n: Long): LongArray {
        val small = ArrayList<Long>(); val big = ArrayList<Long>()
        var d = 1L
        while (d * d <= n) { if (n % d == 0L) { small.add(d); if (d != n / d) big.add(n / d) }; d++ }
        for (i in big.indices.reversed()) small.add(big[i])
        return small.toLongArray()
    }
    /** primitive root of prime p (trial-division factorization of p-1, fine for p up to ~1e12) */
    fun primitiveRoot(p: Long): Long {
        if (p == 2L) return 1
        val fs = ArrayList<Long>(); var x = p - 1; var q = 2L
        while (q * q <= x) { if (x % q == 0L) { fs.add(q); while (x % q == 0L) x /= q }; q++ }
        if (x > 1) fs.add(x)
        var g = 2L
        while (fs.any { pw(g, (p - 1) / it, p) == 1L }) g++
        return g
    }
    /** smallest x >= 0 with a^x ≡ b (mod m), or -1. Works for non-coprime a, m. */
    fun discreteLog(a0: Long, b0: Long, m0: Long): Long {
        var m = m0
        var a = Math.floorMod(a0, m); var b = Math.floorMod(b0, m)
        if (m == 1L) return 0
        var k = 1L % m; var add = 0L
        while (true) {
            val g = gcd(a, m)
            if (g == 1L) break
            if (b == k) return add
            if (b % g != 0L) return -1
            b /= g; m /= g; add++
            k = k * (a / g) % m
            a %= m
        }
        val n = Math.sqrt(m.toDouble()).toLong() + 1
        var an = 1L
        repeat(n.toInt()) { an = an * a % m }
        val vals = HashMap<Long, Long>()
        var cur = b
        for (q in 0..n) { vals[cur] = q; cur = cur * a % m }
        cur = k
        for (p in 1..n) {
            cur = cur * an % m
            val q = vals[cur]
            if (q != null) return n * p - q + add
        }
        return -1
    }
    /** x with x*x ≡ a (mod p), p prime (p < ~3e9), or -1 if a is a non-residue */
    fun sqrtMod(a0: Long, p: Long): Long {
        val a = Math.floorMod(a0, p)
        if (a == 0L || p == 2L) return a
        if (pw(a, (p - 1) / 2, p) != 1L) return -1
        if (p % 4 == 3L) return pw(a, (p + 1) / 4, p)
        var s = 0; var q = p - 1
        while (q % 2 == 0L) { q /= 2; s++ }
        var z = 2L
        while (pw(z, (p - 1) / 2, p) != p - 1) z++
        var mm = s; var c = pw(z, q, p); var t = pw(a, q, p); var r = pw(a, (q + 1) / 2, p)
        while (t != 1L) {
            var i = 0; var tt = t
            while (tt != 1L) { tt = tt * tt % p; i++ }
            var b = c
            repeat(mm - i - 1) { b = b * b % p }
            mm = i; c = b * b % p; t = t * c % p; r = r * b % p
        }
        return r
    }
    /** Σ_{i=0}^{n-1} floor((a*i + b) / m), m > 0 (ACL floor_sum; a, b may be negative) */
    fun floorSum(n0: Long, m0: Long, a0: Long, b0: Long): Long {
        var n = n0; var m = m0; var a = a0; var b = b0
        var ans = 0L
        if (a < 0) { val a2 = Math.floorMod(a, m); ans -= n * (n - 1) / 2 * ((a2 - a) / m); a = a2 }
        if (b < 0) { val b2 = Math.floorMod(b, m); ans -= n * ((b2 - b) / m); b = b2 }
        while (true) {
            if (a >= m) { ans += n * (n - 1) / 2 * (a / m); a %= m }
            if (b >= m) { ans += n * (b / m); b %= m }
            val yMax = a * n + b
            if (yMax < m) break
            n = yMax / m; b = yMax % m
            val t = m; m = a; a = t
        }
        return ans
    }
}
