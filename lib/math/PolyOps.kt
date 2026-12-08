/**
 * Name: Formal Power Series (inv, log, exp, pow)
 * Category: Math
 * Tags: polynomial, power series, fps, inverse, logarithm, exponential, newton, generating functions
 * Requires: NTT
 * Complexity: O(n log n) each (exp has a larger constant)
 * Description: Power-series operations mod 998244353, truncated to the first n coefficients.
 * inv needs f[0] != 0; log needs f[0] == 1; exp needs f[0] == 0. `pow(f, k, n)` works for any f and k >= 0.
 * Usage:
 *   Poly.inv(f, n); Poly.log(f, n); Poly.exp(f, n); Poly.pow(f, k, n); Poly.mul(a, b)
 */
object Poly {
    const val M = 998_244_353L
    private fun pw(b: Long, e: Long) = NTT.pw(Math.floorMod(b, M), e, M)
    fun mul(a: LongArray, b: LongArray): LongArray = NTT.convolution(a, b, M)
    private fun trunc(a: LongArray, n: Int) = if (a.size == n) a else a.copyOf(n)
    fun inv(f: LongArray, n: Int): LongArray {
        var g = longArrayOf(pw(f[0], M - 2))
        var k = 1
        while (k < n) {
            k *= 2
            val fg = mul(trunc(f, minOf(k, f.size)).copyOf(k), g).copyOf(k)
            for (i in fg.indices) fg[i] = (M - fg[i]) % M
            fg[0] = (fg[0] + 2) % M
            g = mul(g, fg).copyOf(k)
        }
        return g.copyOf(n)
    }
    fun deriv(f: LongArray): LongArray = LongArray(maxOf(0, f.size - 1)) { f[it + 1] * (it + 1) % M }
    fun integ(f: LongArray): LongArray {
        val r = LongArray(f.size + 1)
        val iv = LongArray(f.size + 2); iv[1] = 1
        for (i in 2 until iv.size) iv[i] = (M - (M / i) * iv[(M % i).toInt()] % M) % M
        for (i in f.indices) r[i + 1] = f[i] * iv[i + 1] % M
        return r
    }
    fun log(f: LongArray, n: Int): LongArray {
        if (n == 1) return LongArray(1)
        val d = deriv(trunc(f, minOf(n, f.size)))
        val r = mul(d, inv(f, n)).copyOf(n - 1)
        return integ(r).copyOf(n)
    }
    fun exp(f: LongArray, n: Int): LongArray {
        var g = longArrayOf(1)
        var k = 1
        while (k < n) {
            k *= 2
            val lg = log(g, k)
            val h = LongArray(k)
            for (i in 0 until k) h[i] = Math.floorMod((if (i < f.size) f[i] else 0L) - lg[i], M)
            h[0] = (h[0] + 1) % M
            g = mul(g, h).copyOf(k)
        }
        return g.copyOf(n)
    }
    fun pow(f: LongArray, k: Long, n: Int): LongArray {
        if (k == 0L) { val r = LongArray(n); if (n > 0) r[0] = 1; return r }
        var t = 0
        while (t < f.size && t < n && f[t] % M == 0L) t++
        if (t == f.size || t >= n || (t > 0 && k >= n) || t.toLong() * k >= n) return LongArray(n)
        val shift = (t * k).toInt()
        val c = f[t] % M; val ci = pw(c, M - 2)
        val len = n - shift
        val g = LongArray(len) { if (t + it < f.size) f[t + it] % M * ci % M else 0L }
        val lg = log(g, len)
        val km = k % M
        for (i in lg.indices) lg[i] = lg[i] * km % M
        val e = exp(lg, len)
        val ck = pw(c, k % (M - 1))
        val r = LongArray(n)
        for (i in 0 until len) r[i + shift] = e[i] * ck % M
        return r
    }
}
