/**
 * Name: Implicit Treap
 * Category: Data Structures
 * Tags: treap, implicit key, split, merge, reverse, rope, insert at position, cartesian tree
 * Complexity: O(log n) expected per operation
 * Description: Array-backed sequence supporting insert/erase at position, reverse [l, r), add x on [l, r),
 * sum / min on [l, r), and point get. Indices are 0-based. Node 0 is the null node.
 * Usage:
 *   val t = ImplicitTreap(maxNodes)
 *   t.insert(pos, value); t.erase(pos); t.reverse(l, r); t.add(l, r, x); t.sum(l, r); t.min(l, r); t[i]
 *   t.toList()
 */
class ImplicitTreap(cap0: Int) {
    private var cap = maxOf(cap0, 1) + 1
    private var L = IntArray(cap); private var R = IntArray(cap); private var pri = IntArray(cap); private var sz = IntArray(cap)
    private var v = LongArray(cap); private var sm = LongArray(cap); private var mn = LongArray(cap)
    private var lzAdd = LongArray(cap); private var rev = BooleanArray(cap)
    private var cnt = 1
    private var seed = System.nanoTime().toInt() or 1
    private fun rnd(): Int { seed = seed xor (seed shl 13); seed = seed xor (seed ushr 17); seed = seed xor (seed shl 5); return seed }
    var root = 0
        private set
    init { mn[0] = Long.MAX_VALUE }
    val size get() = sz[root]
    private fun grow() {
        cap *= 2
        L = L.copyOf(cap); R = R.copyOf(cap); pri = pri.copyOf(cap); sz = sz.copyOf(cap)
        v = v.copyOf(cap); sm = sm.copyOf(cap); mn = mn.copyOf(cap); lzAdd = lzAdd.copyOf(cap); rev = rev.copyOf(cap)
    }
    private fun node(x: Long): Int {
        if (cnt == cap) grow()
        val k = cnt++
        L[k] = 0; R[k] = 0; pri[k] = rnd(); sz[k] = 1; v[k] = x; sm[k] = x; mn[k] = x; lzAdd[k] = 0; rev[k] = false
        return k
    }
    private fun pull(k: Int) {
        sz[k] = 1 + sz[L[k]] + sz[R[k]]
        sm[k] = v[k] + sm[L[k]] + sm[R[k]]
        mn[k] = minOf(v[k], minOf(mn[L[k]], mn[R[k]]))
    }
    private fun applyAdd(k: Int, x: Long) { if (k == 0) return; v[k] += x; sm[k] += x * sz[k]; mn[k] += x; lzAdd[k] += x }
    private fun applyRev(k: Int) { if (k == 0) return; val t = L[k]; L[k] = R[k]; R[k] = t; rev[k] = !rev[k] }
    private fun push(k: Int) {
        if (lzAdd[k] != 0L) { applyAdd(L[k], lzAdd[k]); applyAdd(R[k], lzAdd[k]); lzAdd[k] = 0 }
        if (rev[k]) { applyRev(L[k]); applyRev(R[k]); rev[k] = false }
    }
    private var sa = 0; private var sb = 0
    /** splits t into first c elements (sa) and the rest (sb) */
    private fun split(t: Int, c: Int) {
        if (t == 0) { sa = 0; sb = 0; return }
        push(t)
        if (sz[L[t]] >= c) { split(L[t], c); L[t] = sb; pull(t); sb = t }
        else { split(R[t], c - sz[L[t]] - 1); R[t] = sa; pull(t); sa = t }
    }
    private fun merge(a: Int, b: Int): Int {
        if (a == 0) return b
        if (b == 0) return a
        return if (pri[a] > pri[b]) { push(a); R[a] = merge(R[a], b); pull(a); a }
        else { push(b); L[b] = merge(a, L[b]); pull(b); b }
    }
    fun insert(pos: Int, x: Long) { split(root, pos); val a = sa; val b = sb; root = merge(merge(a, node(x)), b) }
    fun pushBack(x: Long) { root = merge(root, node(x)) }
    fun erase(pos: Int) {
        split(root, pos); val a = sa; split(sb, 1); val c = sb
        root = merge(a, c)
    }
    private inline fun onRange(l: Int, r: Int, f: (Int) -> Unit) {
        split(root, r); val ab = sa; val c = sb
        split(ab, l); val a = sa; val b = sb
        f(b)
        root = merge(merge(a, b), c)
    }
    fun reverse(l: Int, r: Int) { if (l < r) onRange(l, r) { applyRev(it) } }
    fun add(l: Int, r: Int, x: Long) { if (l < r) onRange(l, r) { applyAdd(it, x) } }
    fun sum(l: Int, r: Int): Long { var s = 0L; if (l < r) onRange(l, r) { s = sm[it] }; return s }
    fun min(l: Int, r: Int): Long { var s = Long.MAX_VALUE; if (l < r) onRange(l, r) { s = mn[it] }; return s }
    operator fun get(i: Int): Long {
        var t = root; var k = i
        while (true) {
            push(t)
            val ls = sz[L[t]]
            if (k < ls) t = L[t] else if (k == ls) return v[t] else { k -= ls + 1; t = R[t] }
        }
    }
    fun toList(): LongArray {
        val res = LongArray(size); var idx = 0
        fun dfs(t: Int) { if (t == 0) return; push(t); dfs(L[t]); res[idx++] = v[t]; dfs(R[t]) }
        dfs(root)
        return res
    }
}
