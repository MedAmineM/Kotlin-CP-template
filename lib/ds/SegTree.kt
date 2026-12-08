/**
 * Name: Segment Tree (iterative, any monoid)
 * Category: Data Structures
 * Tags: segment tree, rmq, range query, point update, binary search on segtree, max right, min left, monoid
 * Complexity: O(log n) set / prod / maxRight / minLeft
 * Description: AtCoder-library style bottom-up segment tree over Long values. `op` need not be commutative.
 * `op` is a `fun interface` with primitive signature, so the lambda is NOT boxed (a plain (Long, Long) -> Long would be).
 * `prod(l, r)` is over [l, r). `maxRight(l, f)`: largest r with f(prod(l, r)) true (f monotone, f(e) true).
 * `minLeft(r, f)`: smallest l with f(prod(l, r)) true.
 * Usage:
 *   val st = SegTree(n, Long.MAX_VALUE) { a, b -> minOf(a, b) }
 *   val sum = SegTree(longArrayOf(1, 2, 3), 0L) { a, b -> a + b }
 *   st[i] = x; st.prod(l, r); st.all(); st.maxRight(l) { it >= k }
 */
class SegTree(val n: Int, val e: Long, val op: Op) {
    fun interface Op { fun apply(a: Long, b: Long): Long }
    fun interface Pred { fun test(x: Long): Boolean }
    val size: Int
    val d: LongArray
    init {
        var s = 1
        while (s < n) s = s shl 1
        size = s
        d = LongArray(2 * s) { e }
    }
    constructor(a: LongArray, e: Long, op: Op) : this(a.size, e, op) {
        for (i in a.indices) d[size + i] = a[i]
        for (i in size - 1 downTo 1) d[i] = op.apply(d[2 * i], d[2 * i + 1])
    }
    operator fun set(p: Int, x: Long) {
        var k = p + size
        d[k] = x; k = k shr 1
        while (k >= 1) { d[k] = op.apply(d[2 * k], d[2 * k + 1]); k = k shr 1 }
    }
    operator fun get(p: Int): Long = d[p + size]
    fun prod(l: Int, r: Int): Long {
        var sml = e; var smr = e
        var a = l + size; var b = r + size
        while (a < b) {
            if (a and 1 == 1) sml = op.apply(sml, d[a++])
            if (b and 1 == 1) smr = op.apply(d[--b], smr)
            a = a shr 1; b = b shr 1
        }
        return op.apply(sml, smr)
    }
    fun all(): Long = d[1]
    fun maxRight(l0: Int, f: Pred): Int {
        if (l0 == n) return n
        var l = l0 + size; var sm = e
        do {
            while (l % 2 == 0) l = l shr 1
            if (!f.test(op.apply(sm, d[l]))) {
                while (l < size) {
                    l = 2 * l
                    val t = op.apply(sm, d[l])
                    if (f.test(t)) { sm = t; l++ }
                }
                return l - size
            }
            sm = op.apply(sm, d[l]); l++
        } while ((l and -l) != l)
        return n
    }
    fun minLeft(r0: Int, f: Pred): Int {
        if (r0 == 0) return 0
        var r = r0 + size; var sm = e
        do {
            r--
            while (r > 1 && r % 2 == 1) r = r shr 1
            if (!f.test(op.apply(d[r], sm))) {
                while (r < size) {
                    r = 2 * r + 1
                    val t = op.apply(d[r], sm)
                    if (f.test(t)) { sm = t; r-- }
                }
                return r + 1 - size
            }
            sm = op.apply(d[r], sm)
        } while ((r and -r) != r)
        return 0
    }
}
