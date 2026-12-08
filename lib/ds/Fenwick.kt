/**
 * Name: Fenwick Tree (BIT)
 * Category: Data Structures
 * Tags: bit, binary indexed tree, prefix sum, kth, order statistics, inversions
 * Complexity: O(log n) add / sum / lowerBound, O(n) build
 * Description: 0-indexed point add, prefix sums `sum(r)` = a[0] + ... + a[r-1].
 * `lowerBound(s)`: smallest i such that a[0] + ... + a[i] >= s (needs all a[i] >= 0); returns n if none.
 * With counts as values this is an order-statistics multiset over [0, n): kth element = lowerBound(k + 1).
 * Usage:
 *   val f = Fenwick(n); f.add(i, x); f.sum(r); f.sum(l, r)   // [l, r)
 *   val g = Fenwick(longArrayOf(...))                         // O(n) build
 */
class Fenwick(val n: Int) {
    val t = LongArray(n + 1)
    constructor(a: LongArray) : this(a.size) {
        for (i in 1..n) {
            t[i] += a[i - 1]
            val j = i + (i and -i)
            if (j <= n) t[j] += t[i]
        }
    }
    fun add(i: Int, v: Long) { var x = i + 1; while (x <= n) { t[x] += v; x += x and -x } }
    fun sum(r: Int): Long { var x = r; var s = 0L; while (x > 0) { s += t[x]; x -= x and -x }; return s }
    fun sum(l: Int, r: Int): Long = sum(r) - sum(l)
    operator fun get(i: Int): Long = sum(i, i + 1)
    fun lowerBound(s0: Long): Int {
        var s = s0; var pos = 0
        var pw = Integer.highestOneBit(maxOf(n, 1))
        while (pw > 0) {
            if (pos + pw <= n && t[pos + pw] < s) { pos += pw; s -= t[pos] }
            pw = pw shr 1
        }
        return pos
    }
}
