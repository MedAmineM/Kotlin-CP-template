/**
 * Name: Fenwick Range Add / Range Sum
 * Category: Data Structures
 * Tags: bit, range update, range query, lazy-free
 * Complexity: O(log n) per operation
 * Description: Two BITs: range add on [l, r) and range sum on [l, r). Much lighter than a lazy segment tree.
 * Usage:
 *   val f = FenwickRange(n); f.add(l, r, x); f.sum(l, r)
 */
class FenwickRange(val n: Int) {
    private val b1 = LongArray(n + 1)
    private val b2 = LongArray(n + 1)
    private fun upd(b: LongArray, i: Int, v: Long) { var x = i + 1; while (x <= n) { b[x] += v; x += x and -x } }
    private fun qry(b: LongArray, r: Int): Long { var x = r; var s = 0L; while (x > 0) { s += b[x]; x -= x and -x }; return s }
    /** a[i] += v for i in [l, r) */
    fun add(l: Int, r: Int, v: Long) {
        if (l >= r) return
        upd(b1, l, v); upd(b2, l, v * l)
        if (r < n) { upd(b1, r, -v); upd(b2, r, -v * r) }
    }
    /** sum of a[0, r) */
    fun sum(r: Int): Long = qry(b1, r) * r - qry(b2, r)
    fun sum(l: Int, r: Int): Long = sum(r) - sum(l)
}
