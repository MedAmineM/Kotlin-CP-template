/**
 * Name: Polynomial Hashing (mod 2^61 - 1, random base)
 * Category: Strings
 * Tags: hashing, rolling hash, rabin karp, anti-hack, substring compare, lcp by binary search
 * Complexity: O(n) build, O(1) substring hash
 * Description: Hash mod the Mersenne prime 2^61 - 1 with a base chosen at runtime — collision probability ~n/2^61
 * and unhackable (fixed-base mod 1e9+7 hashing gets hacked on Codeforces). Multiplication uses Math.multiplyHigh.
 * `get(l, r)` hashes s[l until r]. Hashes from different StringHash objects are comparable (shared base).
 * Usage:
 *   val h = StringHash(s.toCharArray()); h.get(l, r) == h.get(l2, r2)
 *   StringHash.concat(h1, h2, len2)     // hash of A + B
 *   h.lcp(i, j)                         // longest common prefix of suffixes i, j (binary search)
 */
class StringHash(s: IntArray) {
    constructor(s: CharArray) : this(IntArray(s.size) { s[it].code })
    constructor(s: String) : this(s.toCharArray())
    companion object {
        const val MOD = (1L shl 61) - 1
        val BASE: Long = (System.nanoTime() xor 0x5DEECE66DL).let { Math.floorMod(it, MOD - 1000000L) } + 500000L
        fun mul(a: Long, b: Long): Long {
            val lo = a * b; val hi = Math.multiplyHigh(a, b)
            // a*b = hi*2^64 + lo; 2^64 ≡ 2^3 (mod 2^61-1)
            var r = (lo and MOD) + (lo ushr 61) + (hi shl 3)
            r = (r and MOD) + (r ushr 61)
            if (r >= MOD) r -= MOD
            return r
        }
        private var pwCache = longArrayOf(1)
        fun pw(n: Int): Long {
            if (n >= pwCache.size) {
                val old = pwCache.size
                pwCache = pwCache.copyOf(maxOf(n + 1, old * 2))
                for (i in old until pwCache.size) pwCache[i] = mul(pwCache[i - 1], BASE)
            }
            return pwCache[n]
        }
        /** hash(A + B) given hash(A), hash(B) and |B| */
        fun concat(ha: Long, hb: Long, lenB: Int): Long { val r = mul(ha, pw(lenB)) + hb; return if (r >= MOD) r - MOD else r }
        fun of(s: CharArray): Long { var h = 0L; for (c in s) { h = mul(h, BASE) + c.code; if (h >= MOD) h -= MOD }; return h }
    }
    val n = s.size
    val h = LongArray(n + 1)
    init {
        pw(n)
        for (i in 0 until n) { var x = mul(h[i], BASE) + s[i] + 1; if (x >= MOD) x -= MOD; h[i + 1] = x }
    }
    /** hash of s[l until r] */
    fun get(l: Int, r: Int): Long { val x = h[r] - mul(h[l], pw(r - l)); return if (x < 0) x + MOD else x }
    fun lcp(i: Int, j: Int): Int {
        var lo = 0; var hi = minOf(n - i, n - j)
        while (lo < hi) { val m = (lo + hi + 1) ushr 1; if (get(i, i + m) == get(j, j + m)) lo = m else hi = m - 1 }
        return lo
    }
}
