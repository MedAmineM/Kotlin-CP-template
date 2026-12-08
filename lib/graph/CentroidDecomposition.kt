/**
 * Name: Centroid Decomposition
 * Category: Graphs
 * Tags: centroid, divide and conquer on trees, paths through centroid, distance queries
 * Requires: CSRGraph
 * Complexity: O(n log n), iterative (no recursion)
 * Description: Builds the centroid tree: `cpar[v]` = parent centroid (-1 for the top), `level[v]` = depth in the
 * centroid tree (≤ log2 n), `order` = centroids in processing order (each before its sub-centroids).
 * Typical use: for each centroid c in `order`, BFS over vertices u with level[u] > level[c] reachable from c
 * (i.e. not crossing `removed` centroids) — see `forEachInComponent`.
 * Usage:
 *   val cd = CentroidDecomposition(CSRGraph(n, us, vs))
 *   for (c in cd.order) cd.forEachInComponent(c) { u, dist -> ... }   // u ranges over c's component
 *   // "closest marked vertex" queries: walk v, cpar[v], cpar[cpar[v]], ... with dist from LCA/BFS
 */
class CentroidDecomposition(val g: CSRGraph) {
    val n = g.n
    val cpar = IntArray(n) { -1 }
    val level = IntArray(n)
    val order = IntArray(n)
    private val removedAt = IntArray(n) { Int.MAX_VALUE }   // level at which vertex became a centroid
    private val q = IntArray(n); private val bp = IntArray(n); private val sub = IntArray(n)
    init {
        var oc = 0
        val stack = IntArray(n); val stackPar = IntArray(n); val stackLvl = IntArray(n); var sp = 0
        if (n > 0) { stack[sp] = 0; stackPar[sp] = -1; stackLvl[sp] = 0; sp++ }
        while (sp > 0) {
            sp--
            val s = stack[sp]; val pc = stackPar[sp]; val lv = stackLvl[sp]
            // BFS component of s among non-removed vertices
            var h = 0; var t = 0; q[t++] = s; bp[s] = -1
            while (h < t) {
                val u = q[h++]
                for (k in g.start[u] until g.start[u + 1]) {
                    val v = g.adj[k]
                    if (v != bp[u] && removedAt[v] == Int.MAX_VALUE) { bp[v] = u; q[t++] = v }
                }
            }
            for (i in t - 1 downTo 0) { val u = q[i]; sub[u] = 1 }
            for (i in t - 1 downTo 1) { val u = q[i]; sub[bp[u]] += sub[u] }
            val total = t
            var c = s
            for (i in 0 until t) {
                val u = q[i]
                var mx = total - sub[u]
                for (k in g.start[u] until g.start[u + 1]) {
                    val v = g.adj[k]
                    if (v != bp[u] && removedAt[v] == Int.MAX_VALUE) mx = maxOf(mx, sub[v])
                }
                if (mx * 2 <= total) { c = u; break }
            }
            removedAt[c] = lv; cpar[c] = pc; level[c] = lv; order[oc++] = c
            for (k in g.start[c] until g.start[c + 1]) {
                val v = g.adj[k]
                if (removedAt[v] == Int.MAX_VALUE) { stack[sp] = v; stackPar[sp] = c; stackLvl[sp] = lv + 1; sp++ }
            }
        }
    }
    /** BFS over c's component in the centroid tree (vertices of deeper level), giving (vertex, edge distance). */
    @PublishedApi internal val bq = IntArray(n)
    @PublishedApi internal val bd = IntArray(n)
    @PublishedApi internal val bf = IntArray(n)
    inline fun forEachInComponent(c: Int, f: (u: Int, dist: Int) -> Unit) {
        val lv = level[c]
        var h = 0; var t = 0
        bq[t++] = c; bd[c] = 0; bf[c] = -1
        while (h < t) {
            val u = bq[h++]
            f(u, bd[u])
            for (k in g.start[u] until g.start[u + 1]) {
                val v = g.adj[k]
                if (v != bf[u] && level[v] > lv) { bf[v] = u; bd[v] = bd[u] + 1; bq[t++] = v }
            }
        }
    }
}
