/**
 * Name: Ordered Multiset (order statistics)
 * Category: Data Structures
 * Tags: ordered set, pbds, order_of_key, find_by_order, kth, treap, rank, multiset
 * Complexity: O(log n) expected per operation
 * Description: The missing `tree<..., tree_order_statistics_node_update>` of C++ pb_ds.
 * Multiset of Long with rank queries. TreeMap/TreeSet have floor/ceiling but no k-th / rank.
 * `countLess(x)` = order_of_key, `kth(k)` = find_by_order (0-indexed). For a *set*, check `contains` before insert.
 * If all values are known offline, a Fenwick over compressed values (Fenwick.lowerBound) is faster.
 * Usage:
 *   val s = OrderedSet()
 *   s.add(x); s.remove(x); s.contains(x); s.countLess(x); s.countLessEq(x); s.kth(k); s.size
 *   s.lower(x) / s.floor(x) / s.ceiling(x) / s.higher(x)   // null if none
 */
class OrderedSet(cap0: Int = 16) {
    private var cap = maxOf(cap0, 2)
    private var L = IntArray(cap); private var R = IntArray(cap); private var pri = IntArray(cap)
    private var sz = IntArray(cap); private var key = LongArray(cap)
    private var cnt = 1
    private var root = 0
    private var seed = System.nanoTime().toInt() or 1
    val size get() = sz[root]
    private fun rnd(): Int { seed = seed xor (seed shl 13); seed = seed xor (seed ushr 17); seed = seed xor (seed shl 5); return seed }
    private fun node(x: Long): Int {
        if (cnt == cap) {
            cap *= 2
            L = L.copyOf(cap); R = R.copyOf(cap); pri = pri.copyOf(cap); sz = sz.copyOf(cap); key = key.copyOf(cap)
        }
        val k = cnt++
        L[k] = 0; R[k] = 0; pri[k] = rnd(); sz[k] = 1; key[k] = x
        return k
    }
    private fun pull(k: Int) { sz[k] = 1 + sz[L[k]] + sz[R[k]] }
    private var sa = 0; private var sb = 0
    /** sa = keys < x (or <= x if inclusive), sb = rest */
    private fun split(t: Int, x: Long, inclusive: Boolean) {
        if (t == 0) { sa = 0; sb = 0; return }
        if (key[t] < x || (inclusive && key[t] == x)) { split(R[t], x, inclusive); R[t] = sa; pull(t); sa = t }
        else { split(L[t], x, inclusive); L[t] = sb; pull(t); sb = t }
    }
    private fun merge(a: Int, b: Int): Int {
        if (a == 0) return b
        if (b == 0) return a
        return if (pri[a] > pri[b]) { R[a] = merge(R[a], b); pull(a); a } else { L[b] = merge(a, L[b]); pull(b); b }
    }
    fun add(x: Long) { split(root, x, false); val a = sa; val b = sb; root = merge(merge(a, node(x)), b) }
    /** removes one occurrence; returns false if absent */
    fun remove(x: Long): Boolean {
        split(root, x, false); val a = sa
        split(sb, x, true); val mid = sa; val c = sb
        if (mid == 0) { root = merge(a, c); return false }
        root = merge(merge(a, merge(L[mid], R[mid])), c)
        return true
    }
    fun countLess(x: Long): Int {
        var t = root; var res = 0
        while (t != 0) { if (key[t] < x) { res += sz[L[t]] + 1; t = R[t] } else t = L[t] }
        return res
    }
    fun countLessEq(x: Long): Int {
        var t = root; var res = 0
        while (t != 0) { if (key[t] <= x) { res += sz[L[t]] + 1; t = R[t] } else t = L[t] }
        return res
    }
    fun count(x: Long): Int = countLessEq(x) - countLess(x)
    operator fun contains(x: Long): Boolean {
        var t = root
        while (t != 0) { if (key[t] == x) return true; t = if (x < key[t]) L[t] else R[t] }
        return false
    }
    /** k-th smallest, 0-indexed; requires 0 <= k < size */
    fun kth(k0: Int): Long {
        var t = root; var k = k0
        while (true) {
            val ls = sz[L[t]]
            if (k < ls) t = L[t] else if (k == ls) return key[t] else { k -= ls + 1; t = R[t] }
        }
    }
    fun lower(x: Long): Long? { val c = countLess(x); return if (c == 0) null else kth(c - 1) }
    fun floor(x: Long): Long? { val c = countLessEq(x); return if (c == 0) null else kth(c - 1) }
    fun ceiling(x: Long): Long? { val c = countLess(x); return if (c == size) null else kth(c) }
    fun higher(x: Long): Long? { val c = countLessEq(x); return if (c == size) null else kth(c) }
}
