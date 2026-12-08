/**
 * Name: LCA (binary lifting) + Euler times
 * Category: Graphs
 * Tags: lca, lowest common ancestor, binary lifting, kth ancestor, tree distance, euler tour, tin tout
 * Requires: CSRGraph
 * Complexity: O(n log n) build, O(log n) per query
 * Description: Rooted tree utilities. `tin/tout` are DFS preorder times with subtree(v) = [tin[v], tout[v]).
 * Optional edge weights `w[e]` give `distW`. Iterative build (no recursion).
 * Usage:
 *   val l = LCA(CSRGraph(n, us, vs), root = 0)            // or LCA(g, 0, w) for weighted distances
 *   l.lca(a, b); l.dist(a, b); l.kthAncestor(v, k); l.isAnc(a, b); l.jumpTowards(a, b, k); l.distW(a, b)
 */
class LCA(val g: CSRGraph, val root: Int = 0, w: LongArray? = null) {
    val n = g.n
    val LOG: Int
    val up: Array<IntArray>
    val depth = IntArray(n)
    val wdepth = LongArray(n)
    val tin = IntArray(n)
    val tout = IntArray(n)
    val order = IntArray(n)       // preorder
    init {
        var lg = 1
        while ((1 shl lg) < n) lg++
        LOG = lg
        up = Array(LOG) { IntArray(n) }
        val par = up[0]
        par[root] = root
        val st = IntArray(n); var sp = 0; var timer = 0
        val seen = BooleanArray(n)
        st[sp++] = root; seen[root] = true
        while (sp > 0) {
            val u = st[--sp]
            tin[u] = timer; order[timer++] = u
            for (k in g.start[u] until g.start[u + 1]) {
                val v = g.adj[k]
                if (!seen[v]) {
                    seen[v] = true; par[v] = u; depth[v] = depth[u] + 1
                    wdepth[v] = wdepth[u] + (w?.get(g.eid[k]) ?: 1L)
                    st[sp++] = v
                }
            }
        }
        // subtree sizes via reverse preorder
        val sz = IntArray(n) { 1 }
        for (i in timer - 1 downTo 1) { val v = order[i]; sz[par[v]] += sz[v] }
        for (v in 0 until n) tout[v] = tin[v] + sz[v]
        for (k in 1 until LOG) { val a = up[k - 1]; val b = up[k]; for (v in 0 until n) b[v] = a[a[v]] }
    }
    fun isAnc(a: Int, b: Int) = tin[a] <= tin[b] && tin[b] < tout[a]
    fun lca(a0: Int, b0: Int): Int {
        if (isAnc(a0, b0)) return a0
        if (isAnc(b0, a0)) return b0
        var a = a0
        for (k in LOG - 1 downTo 0) if (!isAnc(up[k][a], b0)) a = up[k][a]
        return up[0][a]
    }
    fun kthAncestor(v0: Int, k: Int): Int {   // returns -1 if k > depth
        if (k > depth[v0]) return -1
        var v = v0
        for (i in 0 until LOG) if ((k shr i) and 1 == 1) v = up[i][v]
        return v
    }
    fun dist(a: Int, b: Int) = depth[a] + depth[b] - 2 * depth[lca(a, b)]
    fun distW(a: Int, b: Int) = wdepth[a] + wdepth[b] - 2 * wdepth[lca(a, b)]
    /** vertex k steps from a on the path a -> b (k <= dist(a, b)) */
    fun jumpTowards(a: Int, b: Int, k: Int): Int {
        val c = lca(a, b); val da = depth[a] - depth[c]
        return if (k <= da) kthAncestor(a, k) else kthAncestor(b, dist(a, b) - k)
    }
}
