/**
 * Name: Berlekamp-Massey + k-th term of a linear recurrence
 * Category: Math
 * Tags: berlekamp massey, linear recurrence, kitamasa, kth term, guess recurrence, matrix power alternative
 * Complexity: BM O(n²); kthTerm O(d² log k) for recurrence length d
 * Description: Give BM at least 2d terms of a sequence satisfying a linear recurrence of order d (mod prime) and it
 * returns coefficients c with s[i] = c[0]·s[i-1] + c[1]·s[i-2] + ... + c[d-1]·s[i-d].
 * `kthTerm(s, c, k)` evaluates s[k] (0-indexed) for k up to 1e18 by polynomial exponentiation.
 * `guess(s, k)` = both in one call — great for "compute first 1000 terms by brute force, then extrapolate".
 * Usage:
 *   val c = BM.find(firstTerms, MOD); val x = BM.kthTerm(firstTerms, c, k, MOD)
 *   BM.guess(firstTerms, k)
 */
object BM {
    private fun pw(b0: Long, e0: Long, m: Long): Long { var r = 1L; var b = b0 % m; var e = e0; while (e > 0) { if (e and 1L == 1L) r = r * b % m; b = b * b % m; e = e shr 1 }; return r }
    fun find(s0: LongArray, mod: Long = 998_244_353L): LongArray {
        val n = s0.size
        val s = LongArray(n) { Math.floorMod(s0[it], mod) }
        var L = 0; var m = 0
        var C = LongArray(n + 1); var B = LongArray(n + 1)
        C[0] = 1; B[0] = 1
        var b = 1L
        for (i in 0 until n) {
            m++
            var d = s[i]
            for (j in 1..L) d = (d + C[j] * s[i - j]) % mod
            if (d == 0L) continue
            val T = C.copyOf()
            val coef = d * pw(b, mod - 2, mod) % mod
            for (j in m..n) C[j] = Math.floorMod(C[j] - coef * B[j - m], mod)
            if (2 * L > i) continue
            L = i + 1 - L; B = T; b = d; m = 0
        }
        return LongArray(L) { (mod - C[it + 1]) % mod }
    }
    fun kthTerm(s: LongArray, c: LongArray, k: Long, mod: Long = 998_244_353L): Long {
        val n = c.size
        if (n == 0) return 0
        if (k < s.size && k < n) return Math.floorMod(s[k.toInt()], mod)
        fun combine(a: LongArray, b: LongArray): LongArray {
            val res = LongArray(2 * n + 1)
            for (i in 0..n) { if (a[i] == 0L) continue; for (j in 0..n) res[i + j] = (res[i + j] + a[i] * b[j]) % mod }
            for (i in 2 * n downTo n + 1) { if (res[i] == 0L) continue; for (j in 0 until n) res[i - 1 - j] = (res[i - 1 - j] + res[i] * c[j]) % mod }
            return res.copyOf(n + 1)
        }
        var pol = LongArray(n + 1); var e = LongArray(n + 1)
        pol[0] = 1; e[1] = 1
        var kk = k + 1
        while (kk > 0) { if (kk and 1L == 1L) pol = combine(pol, e); e = combine(e, e); kk = kk shr 1 }
        var res = 0L
        for (i in 0 until n) res = (res + pol[i + 1] * Math.floorMod(s[i], mod)) % mod
        return res
    }
    fun guess(s: LongArray, k: Long, mod: Long = 998_244_353L): Long = kthTerm(s, find(s, mod), k, mod)
}
