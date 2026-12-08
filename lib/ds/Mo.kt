/**
 * Name: Mo's Algorithm (Hilbert order)
 * Category: Data Structures
 * Tags: mo, sqrt decomposition, offline range queries, hilbert curve
 * Complexity: O((n + q) · sqrt(n)) pointer moves; Hilbert order is usually ~1.5-2x faster than blocks
 * Description: Orders offline queries [l, r) to minimise pointer movement, then drives your add/remove callbacks.
 * Callbacks are inline lambdas, so no boxing or virtual calls in the hot loop.
 * Usage:
 *   val ans = LongArray(q); var cur = 0L
 *   Mo.run(ls, rs,
 *       add = { i -> cur += cnt[a[i]]++ }, remove = { i -> cur -= --cnt[a[i]] },
 *       answer = { qi -> ans[qi] = cur })
 */
object Mo {
    fun hilbert(x0: Int, y0: Int, pow: Int): Long {
        var x = x0; var y = y0; var d = 0L; var s = pow shr 1
        while (s > 0) {
            val rx = if (x and s > 0) 1 else 0
            val ry = if (y and s > 0) 1 else 0
            d += s.toLong() * s * ((3 * rx) xor ry)
            if (ry == 0) {
                if (rx == 1) { x = s - 1 - x; y = s - 1 - y }
                val t = x; x = y; y = t
            }
            s = s shr 1
        }
        return d
    }
    /** Query indices sorted in Hilbert order. ls/rs describe half-open ranges [l, r). */
    fun order(ls: IntArray, rs: IntArray): IntArray {
        val q = ls.size
        var mx = 1
        for (i in 0 until q) mx = maxOf(mx, rs[i] + 1)
        var pow = 1
        while (pow < mx) pow = pow shl 1
        val keys = LongArray(q) { hilbert(ls[it], rs[it], pow) }
        // sort indices by key without boxing: pack (key rank) via sorting longs of (key, index)
        val packed = LongArray(q) { i -> keys[i] * q + i }   // keys < 4^21 fits for n < 2e6 and q < ~2e6
        packed.sort()
        return IntArray(q) { (packed[it] % q).toInt() }
    }
    inline fun run(ls: IntArray, rs: IntArray, add: (Int) -> Unit, remove: (Int) -> Unit, answer: (Int) -> Unit) {
        var l = 0; var r = 0
        for (qi in order(ls, rs)) {
            val ql = ls[qi]; val qr = rs[qi]
            while (r < qr) add(r++)
            while (l > ql) add(--l)
            while (r > qr) remove(--r)
            while (l < ql) remove(l++)
            answer(qi)
        }
    }
}
