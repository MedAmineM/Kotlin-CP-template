/**
 * Name: Li Chao Tree
 * Category: Data Structures
 * Tags: convex hull trick, cht, lines, line container, dp optimization, min of lines, segments
 * Complexity: O(log C) add line / query, O(log² C) add segment; C = hi - lo
 * Description: Dynamic (pointer-based, lazily created) Li Chao tree for MINIMUM of lines y = a·x + b over
 * integer x in [lo, hi]. `addSegment` adds a line only on x in [l, r]. For maximum, insert (-a, -b) and negate.
 * Beware of overflow in a·x + b: keep |a·x + b| < 9e18.
 * Usage:
 *   val lc = LiChao(-1_000_000_000, 1_000_000_000)
 *   lc.addLine(a, b); lc.addSegment(a, b, l, r); lc.query(x)   // Long.MAX_VALUE if no line covers x
 */
class LiChao(val lo: Long, val hi: Long) {
    private var cap = 16
    private var A = LongArray(cap); private var B = LongArray(cap); private var has = BooleanArray(cap)
    private var lc = IntArray(cap); private var rc = IntArray(cap)
    private var cnt = 1
    private val root = newNode()
    private fun newNode(): Int {
        if (cnt == cap) {
            cap *= 2
            A = A.copyOf(cap); B = B.copyOf(cap); has = has.copyOf(cap); lc = lc.copyOf(cap); rc = rc.copyOf(cap)
        }
        lc[cnt] = 0; rc[cnt] = 0; has[cnt] = false
        return cnt++
    }
    private fun f(a: Long, b: Long, x: Long) = a * x + b
    private fun insert(k0: Int, l0: Long, r0: Long, a0: Long, b0: Long) {
        var k = k0; var l = l0; var r = r0; var a = a0; var b = b0
        while (true) {
            if (!has[k]) { A[k] = a; B[k] = b; has[k] = true; return }
            val m = Math.floorDiv(l + r, 2L)
            val lef = f(a, b, l) < f(A[k], B[k], l)
            val mid = f(a, b, m) < f(A[k], B[k], m)
            if (mid) { val ta = A[k]; val tb = B[k]; A[k] = a; B[k] = b; a = ta; b = tb }
            if (l == r) return
            if (lef != mid) {
                if (lc[k] == 0) { val c = newNode(); lc[k] = c }
                k = lc[k]; r = m
            } else {
                if (rc[k] == 0) { val c = newNode(); rc[k] = c }
                k = rc[k]; l = m + 1
            }
        }
    }
    fun addLine(a: Long, b: Long) = insert(root, lo, hi, a, b)
    fun addSegment(a: Long, b: Long, l: Long, r: Long) = seg(root, lo, hi, a, b, maxOf(l, lo), minOf(r, hi))
    private fun seg(k: Int, l: Long, r: Long, a: Long, b: Long, ql: Long, qr: Long) {
        if (qr < l || r < ql || ql > qr) return
        if (ql <= l && r <= qr) { insert(k, l, r, a, b); return }
        val m = Math.floorDiv(l + r, 2L)
        if (lc[k] == 0) { val c = newNode(); lc[k] = c }
        if (rc[k] == 0) { val c = newNode(); rc[k] = c }
        seg(lc[k], l, m, a, b, ql, qr); seg(rc[k], m + 1, r, a, b, ql, qr)
    }
    fun query(x: Long): Long {
        var k = root; var l = lo; var r = hi; var res = Long.MAX_VALUE
        while (k != 0) {
            if (has[k]) res = minOf(res, f(A[k], B[k], x))
            if (l == r) break
            val m = Math.floorDiv(l + r, 2L)
            if (x <= m) { k = lc[k]; r = m } else { k = rc[k]; l = m + 1 }
        }
        return res
    }
}
