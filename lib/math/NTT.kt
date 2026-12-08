/**
 * Name: NTT Convolution (+ any modulus)
 * Category: Math
 * Tags: ntt, fft, convolution, polynomial multiplication, 998244353, arbitrary mod, garner, crt
 * Complexity: O(n log n)
 * Description: `convolution(a, b, mod)` for NTT-friendly primes (998244353, 167772161, 469762049, 754974721, ...).
 * `convolutionAnyMod(a, b, m)` works for ANY modulus m < 2^31 (e.g. 1e9+7) using three NTT primes + Garner.
 * Inputs may be any Long (they are reduced). Small inputs fall back to the naive O(n·m) product.
 * Usage:
 *   val c = NTT.convolution(a, b)                      // mod 998244353
 *   val d = NTT.convolutionAnyMod(a, b, 1_000_000_007L)
 */
object NTT {
    const val MOD = 998_244_353L
    fun pw(b0: Long, e0: Long, m: Long): Long { var r = 1L; var b = b0 % m; var e = e0; while (e > 0) { if (e and 1L == 1L) r = r * b % m; b = b * b % m; e = e shr 1 }; return r }
    private val rootCache = HashMap<Long, Long>()
    fun primitiveRoot(m: Long): Long = rootCache.getOrPut(m) {
        if (m == 2L) return@getOrPut 1L
        val fs = ArrayList<Long>(); var x = m - 1; var p = 2L
        while (p * p <= x) { if (x % p == 0L) { fs.add(p); while (x % p == 0L) x /= p }; p++ }
        if (x > 1) fs.add(x)
        var g = 2L
        while (fs.any { pw(g, (m - 1) / it, m) == 1L }) g++
        g
    }
    /** In-place NTT; a.size must be a power of two dividing (mod - 1). */
    fun ntt(a: LongArray, invert: Boolean, mod: Long) {
        val n = a.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) { j = j xor bit; bit = bit shr 1 }
            j = j xor bit
            if (i < j) { val t = a[i]; a[i] = a[j]; a[j] = t }
        }
        val g = primitiveRoot(mod)
        val base = pw(if (invert) pw(g, mod - 2, mod) else g, (mod - 1) / n, mod)
        val rt = LongArray(maxOf(1, n / 2))
        rt[0] = 1
        for (i in 1 until n / 2) rt[i] = rt[i - 1] * base % mod
        var len = 2
        while (len <= n) {
            val half = len shr 1; val step = n / len
            var i = 0
            while (i < n) {
                var k = 0
                for (q in i until i + half) {
                    val u = a[q]; val v = a[q + half] * rt[k] % mod
                    a[q] = if (u + v >= mod) u + v - mod else u + v
                    a[q + half] = if (u - v < 0) u - v + mod else u - v
                    k += step
                }
                i += len
            }
            len = len shl 1
        }
        if (invert) { val ni = pw(n.toLong(), mod - 2, mod); for (i in 0 until n) a[i] = a[i] * ni % mod }
    }
    fun convolution(a: LongArray, b: LongArray, mod: Long = MOD): LongArray {
        if (a.isEmpty() || b.isEmpty()) return LongArray(0)
        val rs = a.size + b.size - 1
        if (minOf(a.size, b.size) <= 40) {
            val r = LongArray(rs)
            for (i in a.indices) { val x = Math.floorMod(a[i], mod); if (x == 0L) continue; for (j in b.indices) r[i + j] = (r[i + j] + x * Math.floorMod(b[j], mod)) % mod }
            return r
        }
        var n = 1
        while (n < rs) n = n shl 1
        val fa = LongArray(n); val fb = LongArray(n)
        for (i in a.indices) fa[i] = Math.floorMod(a[i], mod)
        for (i in b.indices) fb[i] = Math.floorMod(b[i], mod)
        ntt(fa, false, mod); ntt(fb, false, mod)
        for (i in 0 until n) fa[i] = fa[i] * fb[i] % mod
        ntt(fa, true, mod)
        return fa.copyOf(rs)
    }
    fun convolutionAnyMod(a: LongArray, b: LongArray, m: Long): LongArray {
        if (a.isEmpty() || b.isEmpty()) return LongArray(0)
        val m1 = 754_974_721L; val m2 = 167_772_161L; val m3 = 469_762_049L
        val aa = LongArray(a.size) { Math.floorMod(a[it], m) }
        val bb = LongArray(b.size) { Math.floorMod(b[it], m) }
        val c1 = convolution(aa, bb, m1); val c2 = convolution(aa, bb, m2); val c3 = convolution(aa, bb, m3)
        val inv12 = pw(m1 % m2, m2 - 2, m2)
        val inv123 = pw(m1 % m3 * (m2 % m3) % m3, m3 - 2, m3)
        val m12m = m1 % m * (m2 % m) % m
        return LongArray(c1.size) { i ->
            val r1 = c1[i]; val r2 = c2[i]; val r3 = c3[i]
            val k1 = Math.floorMod(r2 - r1, m2) * inv12 % m2
            val x12 = r1 + m1 * k1                         // < m1*m2 ~ 1.3e17, exact
            val k2 = Math.floorMod(r3 - x12 % m3, m3) * inv123 % m3
            ((x12 % m) + m12m * k2) % m
        }
    }
}
