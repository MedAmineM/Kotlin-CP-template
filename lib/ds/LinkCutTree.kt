/**
 * Name: Link-Cut Tree
 * Category: Data Structures
 * Tags: link cut, dynamic tree, dynamic connectivity, forest, path query, splay, evert, make root
 * Complexity: O(log n) amortized per operation
 * Description: Dynamic forest on nodes 0..n-1 with link / cut / connectivity, path sums (point-set values)
 * and LCA under a chosen root. All operations are iterative-splay based (no recursion).
 * `link(u, v)` requires u, v in different trees; `cut(u, v)` returns false if (u, v) is not an edge.
 * Usage:
 *   val t = LinkCutTree(n)
 *   t.link(u, v); t.cut(u, v); t.connected(u, v); t.set(u, x); t.pathSum(u, v); t.lca(root, u, v)
 */
class LinkCutTree(val n: Int) {
    private val L = IntArray(n) { -1 }; private val R = IntArray(n) { -1 }; private val P = IntArray(n) { -1 }
    private val rev = BooleanArray(n)
    val v = LongArray(n); private val sm = LongArray(n)
    private val stk = IntArray(n)
    private fun isRoot(x: Int): Boolean { val p = P[x]; return p == -1 || (L[p] != x && R[p] != x) }
    private fun pull(x: Int) { sm[x] = v[x] + (if (L[x] >= 0) sm[L[x]] else 0L) + (if (R[x] >= 0) sm[R[x]] else 0L) }
    private fun push(x: Int) {
        if (rev[x]) {
            val t = L[x]; L[x] = R[x]; R[x] = t
            if (L[x] >= 0) rev[L[x]] = !rev[L[x]]
            if (R[x] >= 0) rev[R[x]] = !rev[R[x]]
            rev[x] = false
        }
    }
    private fun rotate(x: Int) {
        val p = P[x]; val g = P[p]
        if (!isRoot(p)) { if (L[g] == p) L[g] = x else R[g] = x }
        P[x] = g
        if (L[p] == x) { L[p] = R[x]; if (R[x] >= 0) P[R[x]] = p; R[x] = p }
        else { R[p] = L[x]; if (L[x] >= 0) P[L[x]] = p; L[x] = p }
        P[p] = x
        pull(p); pull(x)
    }
    private fun splay(x: Int) {
        var top = 0; var y = x
        stk[top++] = y
        while (!isRoot(y)) { y = P[y]; stk[top++] = y }
        while (top > 0) push(stk[--top])
        while (!isRoot(x)) {
            val p = P[x]
            if (!isRoot(p)) { val g = P[p]; if ((L[g] == p) == (L[p] == x)) rotate(p) else rotate(x) }
            rotate(x)
        }
    }
    /** makes the root-to-x path preferred; returns the last node jumped from (used for LCA) */
    private fun access(x: Int): Int {
        var last = -1; var y = x
        while (y != -1) { splay(y); R[y] = last; pull(y); last = y; y = P[y] }
        splay(x)
        return last
    }
    fun makeRoot(x: Int) { access(x); rev[x] = !rev[x]; push(x) }
    fun findRoot(x0: Int): Int {
        var x = x0
        access(x)
        while (true) { push(x); if (L[x] < 0) break; x = L[x] }
        splay(x)
        return x
    }
    fun connected(u: Int, w: Int): Boolean = u == w || findRoot(u) == findRoot(w)
    fun link(u: Int, w: Int) { makeRoot(u); P[u] = w }
    fun cut(u: Int, w: Int): Boolean {
        makeRoot(u); access(w)
        // now w is splay root and u should be its left child with no right child
        push(w)
        val c = L[w]
        if (c != u) return false
        push(u)
        if (R[u] >= 0) return false
        L[w] = -1; P[u] = -1; pull(w)
        return true
    }
    fun set(x: Int, value: Long) { access(x); v[x] = value; pull(x) }
    fun pathSum(u: Int, w: Int): Long { makeRoot(u); access(w); return sm[w] }
    /** LCA of u and w when the tree is rooted at r (all three must be connected) */
    fun lca(r: Int, u: Int, w: Int): Int { makeRoot(r); access(u); return access(w) }
}
