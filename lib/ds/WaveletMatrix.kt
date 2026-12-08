/**
 * Name: Wavelet Matrix
 * Category: Data Structures
 * Tags: wavelet, kth smallest in range, range frequency, count less than, static, merge sort tree replacement
 * Complexity: O(n log V) build, O(log V) per query; V = max value + 1
 * Description: Static array of non-negative Ints (compress first if needed). Queries on [l, r):
 * `kth(l, r, k)` k-th smallest (0-indexed), `countLess(l, r, x)` #elements < x, `count(l, r, lo, hi)` #elements in [lo, hi),
 * `rank(x, r)` #occurrences of x in [0, r).
 * Usage:
 *   val wm = WaveletMatrix(a)        // a[i] >= 0
 *   wm.kth(l, r, k); wm.countLess(l, r, x); wm.count(l, r, lo, hi)
 */
class WaveletMatrix(a: IntArray) {
    val n = a.size
    val lg: Int
    private val rk: Array<IntArray>     // rk[b][i] = number of zeros among the first i elements at level b
    private val zeros: IntArray
    init {
        var mx = 1
        for (x in a) mx = maxOf(mx, x + 1)
        var l = 0
        while ((1L shl l) < mx) l++
        lg = maxOf(l, 1)
        rk = Array(lg) { IntArray(n + 1) }
        zeros = IntArray(lg)
        var cur = a.copyOf(); var nxt = IntArray(n)
        for (b in lg - 1 downTo 0) {
            val r = rk[b]
            var z = 0
            for (i in 0 until n) { r[i + 1] = r[i] + (if ((cur[i] shr b) and 1 == 0) 1 else 0) }
            for (i in 0 until n) if ((cur[i] shr b) and 1 == 0) nxt[z++] = cur[i]
            zeros[b] = z
            var o = z
            for (i in 0 until n) if ((cur[i] shr b) and 1 == 1) nxt[o++] = cur[i]
            val t = cur; cur = nxt; nxt = t
        }
    }
    fun kth(l0: Int, r0: Int, k0: Int): Int {
        var l = l0; var r = r0; var k = k0; var res = 0
        for (b in lg - 1 downTo 0) {
            val zl = rk[b][l]; val zr = rk[b][r]; val z = zr - zl
            if (k < z) { l = zl; r = zr }
            else { k -= z; res = res or (1 shl b); l = zeros[b] + (l - zl); r = zeros[b] + (r - zr) }
        }
        return res
    }
    fun countLess(l0: Int, r0: Int, x: Int): Int {
        if (x <= 0) return 0
        if (x.toLong() >= (1L shl lg)) return r0 - l0
        var l = l0; var r = r0; var res = 0
        for (b in lg - 1 downTo 0) {
            val zl = rk[b][l]; val zr = rk[b][r]
            if ((x shr b) and 1 == 1) { res += zr - zl; l = zeros[b] + (l - zl); r = zeros[b] + (r - zr) }
            else { l = zl; r = zr }
        }
        return res
    }
    fun count(l: Int, r: Int, lo: Int, hi: Int): Int = if (lo >= hi) 0 else countLess(l, r, hi) - countLess(l, r, lo)
    fun rank(x: Int, r: Int): Int = count(0, r, x, x + 1)
}
