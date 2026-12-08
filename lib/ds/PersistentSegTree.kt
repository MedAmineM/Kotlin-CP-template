/**
 * Name: Persistent Segment Tree
 * Category: Data Structures
 * Tags: persistent, functional, kth smallest in range, versions, path copying
 * Complexity: O(log n) per update/query, O(log n) new nodes per update
 * Description: Point add / range sum over positions [0, n), every update returns a new root (old roots stay valid).
 * Root 0 is the all-zero version. Classic use: kth smallest in a[l..r) — build versions over compressed values,
 * root[i+1] = add(root[i], a[i], 1), then kth(root[l], root[r], k).
 * Usage:
 *   val pst = PersistentSegTree(n, maxUpdates)
 *   val r1 = pst.add(0, pos, 5); pst.sum(r1, l, r); pst.kth(rootL, rootR, k)  // k is 0-indexed
 */
class PersistentSegTree(val n: Int, maxUpdates: Int) {
    private var cap = 1 + (maxUpdates + 1) * (33 - Integer.numberOfLeadingZeros(maxOf(n, 1)))
    var lc = IntArray(cap); var rc = IntArray(cap); var sm = LongArray(cap)
    private var cnt = 1  // node 0 = null node (all zeros, children point to itself)
    private fun newNode(l: Int, r: Int, s: Long): Int {
        if (cnt == cap) { cap *= 2; lc = lc.copyOf(cap); rc = rc.copyOf(cap); sm = sm.copyOf(cap) }
        lc[cnt] = l; rc[cnt] = r; sm[cnt] = s
        return cnt++
    }
    fun add(root: Int, pos: Int, v: Long): Int = addRec(root, 0, n, pos, v)
    private fun addRec(k: Int, l: Int, r: Int, pos: Int, v: Long): Int {
        if (r - l == 1) return newNode(0, 0, sm[k] + v)
        val m = (l + r) ushr 1
        return if (pos < m) {
            val c = addRec(lc[k], l, m, pos, v); newNode(c, rc[k], sm[c] + sm[rc[k]])
        } else {
            val c = addRec(rc[k], m, r, pos, v); newNode(lc[k], c, sm[lc[k]] + sm[c])
        }
    }
    fun sum(root: Int, ql: Int, qr: Int): Long = sumRec(root, 0, n, ql, qr)
    private fun sumRec(k: Int, l: Int, r: Int, ql: Int, qr: Int): Long {
        if (k == 0 || qr <= l || r <= ql) return 0
        if (ql <= l && r <= qr) return sm[k]
        val m = (l + r) ushr 1
        return sumRec(lc[k], l, m, ql, qr) + sumRec(rc[k], m, r, ql, qr)
    }
    /** Smallest position p such that sum over [0, p] of (version b − version a) > k. */
    fun kth(a: Int, b: Int, k0: Long): Int {
        var x = a; var y = b; var k = k0; var l = 0; var r = n
        while (r - l > 1) {
            val m = (l + r) ushr 1
            val left = sm[lc[y]] - sm[lc[x]]
            if (k < left) { x = lc[x]; y = lc[y]; r = m } else { k -= left; x = rc[x]; y = rc[y]; l = m }
        }
        return l
    }
}
