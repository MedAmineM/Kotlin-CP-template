/**
 * Name: Lagrange Interpolation (consecutive points)
 * Category: Math
 * Tags: lagrange, interpolation, polynomial, sum of powers, extrapolation
 * Complexity: O(n) per evaluation (O(n log mod) with inverses)
 * Description: Given y[i] = P(i) for i = 0..n-1 (deg P < n), returns P(x) mod p for any x (even 1e18).
 * Classic: Σ_{i=1}^{x} i^k is a polynomial of degree k+1 in x — compute k+2 values and interpolate.
 * Usage:
 *   Lagrange.eval(ys, x, MOD)
 */
object Lagrange {
    private fun pw(b0: Long, e0: Long, m: Long): Long { var r = 1L; var b = b0 % m; var e = e0; while (e > 0) { if (e and 1L == 1L) r = r * b % m; b = b * b % m; e = e shr 1 }; return r }
    fun eval(y: LongArray, x: Long, mod: Long = 998_244_353L): Long {
        val n = y.size
        if (x in 0 until n) return Math.floorMod(y[x.toInt()], mod)
        val pre = LongArray(n + 1); val suf = LongArray(n + 1)
        pre[0] = 1; suf[n] = 1
        for (i in 0 until n) pre[i + 1] = pre[i] * Math.floorMod(x - i, mod) % mod
        for (i in n - 1 downTo 0) suf[i] = suf[i + 1] * Math.floorMod(x - i, mod) % mod
        val fact = LongArray(n + 1); fact[0] = 1
        for (i in 1..n) fact[i] = fact[i - 1] * i % mod
        val ifn = pw(fact[n - 1], mod - 2, mod)
        val ifact = LongArray(n); if (n > 0) ifact[n - 1] = ifn
        for (i in n - 1 downTo 1) ifact[i - 1] = ifact[i] * i % mod
        var res = 0L
        for (i in 0 until n) {
            var t = Math.floorMod(y[i], mod) * pre[i] % mod * suf[i + 1] % mod * ifact[i] % mod * ifact[n - 1 - i] % mod
            if ((n - 1 - i) % 2 == 1) t = (mod - t) % mod
            res = (res + t) % mod
        }
        return res
    }
}
