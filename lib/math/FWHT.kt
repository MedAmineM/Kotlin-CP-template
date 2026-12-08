/**
 * Name: FWHT + SOS DP (xor / and / or convolution, subset sums)
 * Category: Math
 * Tags: fwht, walsh hadamard, xor convolution, and convolution, or convolution, sos dp, subset sum, zeta, mobius
 * Complexity: O(n log n) for size n = 2^k
 * Description: Bitwise convolutions over arrays whose size is a power of two. `mod = 0` means plain Long arithmetic
 * (watch for overflow); otherwise everything is reduced mod a prime.
 * SOS: `subsetSum(a)` -> f[mask] = Σ_{sub ⊆ mask} a[sub]; `supersetSum`; `subsetMobius` is the inverse.
 * Usage:
 *   val c = FWHT.xorConv(a, b, MOD); FWHT.andConv(a, b, MOD); FWHT.orConv(a, b, MOD)
 *   FWHT.subsetSum(f)   // in place, no mod
 */
object FWHT {
    private fun pw(b0: Long, e0: Long, m: Long): Long { var r = 1L; var b = b0 % m; var e = e0; while (e > 0) { if (e and 1L == 1L) r = r * b % m; b = b * b % m; e = e shr 1 }; return r }
    private fun red(x: Long, mod: Long) = if (mod == 0L) x else Math.floorMod(x, mod)
    fun xorTransform(a: LongArray, invert: Boolean, mod: Long) {
        val n = a.size
        var len = 1
        while (len < n) {
            var i = 0
            while (i < n) {
                for (j in i until i + len) { val u = a[j]; val v = a[j + len]; a[j] = red(u + v, mod); a[j + len] = red(u - v, mod) }
                i += 2 * len
            }
            len = len shl 1
        }
        if (invert) {
            if (mod == 0L) for (i in 0 until n) a[i] = a[i] / n
            else { val iv = pw(n.toLong(), mod - 2, mod); for (i in 0 until n) a[i] = a[i] * iv % mod }
        }
    }
    /** subset (zeta) transform: a[mask] = Σ a[sub ⊆ mask]; with sign = -1 it is the inverse (mobius) */
    fun orTransform(a: LongArray, sign: Int, mod: Long) {
        val n = a.size; var len = 1
        while (len < n) {
            for (i in 0 until n) if (i and len != 0) a[i] = red(a[i] + sign * a[i xor len], mod)
            len = len shl 1
        }
    }
    /** superset transform: a[mask] = Σ a[sup ⊇ mask] */
    fun andTransform(a: LongArray, sign: Int, mod: Long) {
        val n = a.size; var len = 1
        while (len < n) {
            for (i in 0 until n) if (i and len == 0) a[i] = red(a[i] + sign * a[i or len], mod)
            len = len shl 1
        }
    }
    private fun prep(a: LongArray, b: LongArray): Int { var n = 1; while (n < maxOf(a.size, b.size)) n = n shl 1; return n }
    private fun mulPointwise(x: LongArray, y: LongArray, mod: Long) { for (i in x.indices) x[i] = if (mod == 0L) x[i] * y[i] else x[i] * y[i] % mod }
    fun xorConv(a: LongArray, b: LongArray, mod: Long = 998_244_353L): LongArray {
        val n = prep(a, b); val x = LongArray(n); val y = LongArray(n)
        for (i in a.indices) x[i] = red(a[i], mod); for (i in b.indices) y[i] = red(b[i], mod)
        xorTransform(x, false, mod); xorTransform(y, false, mod); mulPointwise(x, y, mod); xorTransform(x, true, mod)
        return x
    }
    fun orConv(a: LongArray, b: LongArray, mod: Long = 998_244_353L): LongArray {
        val n = prep(a, b); val x = LongArray(n); val y = LongArray(n)
        for (i in a.indices) x[i] = red(a[i], mod); for (i in b.indices) y[i] = red(b[i], mod)
        orTransform(x, 1, mod); orTransform(y, 1, mod); mulPointwise(x, y, mod); orTransform(x, -1, mod)
        return x
    }
    fun andConv(a: LongArray, b: LongArray, mod: Long = 998_244_353L): LongArray {
        val n = prep(a, b); val x = LongArray(n); val y = LongArray(n)
        for (i in a.indices) x[i] = red(a[i], mod); for (i in b.indices) y[i] = red(b[i], mod)
        andTransform(x, 1, mod); andTransform(y, 1, mod); mulPointwise(x, y, mod); andTransform(x, -1, mod)
        return x
    }
    fun subsetSum(a: LongArray) = orTransform(a, 1, 0L)
    fun subsetMobius(a: LongArray) = orTransform(a, -1, 0L)
    fun supersetSum(a: LongArray) = andTransform(a, 1, 0L)
    fun supersetMobius(a: LongArray) = andTransform(a, -1, 0L)
}
