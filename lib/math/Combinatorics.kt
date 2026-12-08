/**
 * Name: Combinatorics (factorials, nCr, Lucas)
 * Category: Math
 * Tags: binomial, ncr, factorial, inverse factorial, catalan, stars and bars, lucas, combinatorics
 * Complexity: O(maxN) precompute, O(1) per query; Lucas O(log_p n)
 * Description: Factorials / inverse factorials mod a prime. `C(n, k)` returns 0 when k < 0 or k > n.
 * `lucas(n, k)` handles n up to 1e18 when the prime mod is small (needs maxN >= mod - 1).
 * Usage:
 *   val cb = Comb(2_000_000)                // mod defaults to 998244353
 *   cb.C(n, k); cb.P(n, k); cb.catalan(n); cb.starsBars(n, k); cb.fact[n]; cb.ifact[n]; cb.inv(n)
 */
class Comb(val maxN: Int, val mod: Long = 998_244_353L) {
    val fact = LongArray(maxN + 1)
    val ifact = LongArray(maxN + 1)
    init {
        fact[0] = 1
        for (i in 1..maxN) fact[i] = fact[i - 1] * i % mod
        ifact[maxN] = pw(fact[maxN], mod - 2)
        for (i in maxN downTo 1) ifact[i - 1] = ifact[i] * i % mod
    }
    private fun pw(b0: Long, e0: Long): Long { var r = 1L; var b = b0 % mod; var e = e0; while (e > 0) { if (e and 1L == 1L) r = r * b % mod; b = b * b % mod; e = e shr 1 }; return r }
    /** 1 / n mod p for 1 <= n <= maxN */
    fun inv(n: Int): Long = ifact[n] * fact[n - 1] % mod
    fun C(n: Int, k: Int): Long = if (k < 0 || k > n || n < 0) 0L else fact[n] * ifact[k] % mod * ifact[n - k] % mod
    fun P(n: Int, k: Int): Long = if (k < 0 || k > n || n < 0) 0L else fact[n] * ifact[n - k] % mod
    fun catalan(n: Int): Long = C(2 * n, n) * inv(n + 1) % mod
    /** ways to put n identical balls into k distinct boxes */
    fun starsBars(n: Int, k: Int): Long = if (k == 0) (if (n == 0) 1L else 0L) else C(n + k - 1, k - 1)
    fun multinomial(vararg ks: Int): Long { var s = 0; var r = 1L; for (k in ks) { s += k; r = r * ifact[k] % mod }; return r * fact[s] % mod }
    fun lucas(n0: Long, k0: Long): Long {
        var n = n0; var k = k0; var r = 1L
        while (k > 0 || n > 0) {
            val a = (n % mod).toInt(); val b = (k % mod).toInt()
            if (b > a) return 0
            r = r * C(a, b) % mod
            n /= mod; k /= mod
        }
        return r
    }
}
