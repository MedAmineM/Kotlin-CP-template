/**
 * Name: Heavy-Light Decomposition
 * Category: Graphs
 * Tags: hld, heavy light, path query, subtree query, tree segment tree, lca
 * Requires: CSRGraph
 * Complexity: O(n) build; a path splits into O(log n) contiguous position ranges
 * Description: Maps vertices to positions `pos[v]` so every heavy chain and every subtree is contiguous.
 * `path(u, v, edges) { l, r -> }` calls back with half-open ranges [l, r) of positions covering the path;
 * with edges = true the value of edge (p, c) is stored at pos[c] and the LCA is excluded.
 * Callbacks come in no particular order — fine for commutative ops (sum, min, xor, assign...).
 * Usage:
 *   val h = HLD(CSRGraph(n, us, vs), root = 0)
 *   val st = SegTree(n, 0L) { a, b -> a + b }; st[h.pos[v]] = value[v]
 *   var s = 0L; h.path(u, v) { l, r -> s += st.prod(l, r) }
 *   st.prod(h.pos[v], h.pos[v] + h.sz[v])   // subtree of v
 */
class HLD(val g: CSRGraph, val root: Int = 0) {
    val n = g.n
    val par = IntArray(n) { -1 }
    val depth = IntArray(n)
    val sz = IntArray(n) { 1 }
    val heavy = IntArray(n) { -1 }
    val head = IntArray(n)
    val pos = IntArray(n)
    val inv = IntArray(n)    // inv[pos[v]] = v
    init {
        val (p, order) = g.bfsTree(root)
        for (i in 0 until n) par[i] = p[i]
        for (i in 1 until order.size) { val v = order[i]; depth[v] = depth[par[v]] + 1 }
        for (i in order.size - 1 downTo 1) { val v = order[i]; sz[par[v]] += sz[v] }
        for (i in order.size - 1 downTo 1) {
            val v = order[i]; val pv = par[v]
            if (heavy[pv] == -1 || sz[v] > sz[heavy[pv]]) heavy[pv] = v
        }
        // iterative preorder visiting the heavy child first
        val st = IntArray(n); var sp = 0; var cur = 0
        st[sp++] = root; head[root] = root
        while (sp > 0) {
            val v = st[--sp]
            pos[v] = cur; inv[cur] = v; cur++
            for (k in g.start[v] until g.start[v + 1]) {
                val c = g.adj[k]
                if (c != par[v] && c != heavy[v]) { head[c] = c; st[sp++] = c }
            }
            if (heavy[v] != -1) { head[heavy[v]] = head[v]; st[sp++] = heavy[v] }
        }
    }
    fun lca(a0: Int, b0: Int): Int {
        var a = a0; var b = b0
        while (head[a] != head[b]) { if (depth[head[a]] < depth[head[b]]) { val t = a; a = b; b = t }; a = par[head[a]] }
        return if (depth[a] < depth[b]) a else b
    }
    fun dist(a: Int, b: Int) = depth[a] + depth[b] - 2 * depth[lca(a, b)]
    inline fun path(u: Int, v: Int, edges: Boolean = false, f: (l: Int, r: Int) -> Unit) {
        var a = u; var b = v
        while (head[a] != head[b]) {
            if (depth[head[a]] < depth[head[b]]) { val t = a; a = b; b = t }
            f(pos[head[a]], pos[a] + 1)
            a = par[head[a]]
        }
        if (depth[a] > depth[b]) { val t = a; a = b; b = t }
        val l = pos[a] + (if (edges) 1 else 0)
        if (l <= pos[b]) f(l, pos[b] + 1)
    }
    fun subtree(v: Int): Pair<Int, Int> = pos[v] to pos[v] + sz[v]
}
