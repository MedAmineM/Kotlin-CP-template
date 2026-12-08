/**
 * Name: Sparse Table
 * Category: Data Structures
 * Tags: rmq, range minimum, idempotent, static, gcd, o(1) query
 * Complexity: O(n log n) build, O(1) query
 * Description: Static range query for idempotent ops (min, max, gcd, and, or) on [l, r), l < r.
 * Usage:
 *   val sp = SparseTable(a) { x, y -> minOf(x, y) }; sp.query(l, r)
 */
class SparseTable(a: LongArray, val op: Op) {
    fun interface Op { fun apply(a: Long, b: Long): Long }
    val n = a.size
    val t: Array<LongArray>
    init {
        var lg = 1
        while ((1 shl lg) <= n) lg++
        t = Array(lg) { LongArray(0) }
        t[0] = a.copyOf()
        for (k in 1 until lg) {
            val prev = t[k - 1]; val h = 1 shl (k - 1)
            t[k] = LongArray(maxOf(0, n - (1 shl k) + 1)) { i -> op.apply(prev[i], prev[i + h]) }
        }
    }
    /** op over a[l until r]; requires l < r */
    fun query(l: Int, r: Int): Long {
        val k = 31 - Integer.numberOfLeadingZeros(r - l)
        return op.apply(t[k][l], t[k][r - (1 shl k)])
    }
}
