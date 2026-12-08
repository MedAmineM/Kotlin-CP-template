/**
 * Name: Strongly Connected Components
 * Category: Graphs
 * Tags: scc, tarjan, condensation, dag, kosaraju, topological order
 * Requires: CSRGraph
 * Complexity: O(n + m), iterative (no recursion)
 * Description: Tarjan's algorithm. `comp[v]` is numbered in TOPOLOGICAL order of the condensation:
 * every edge u -> v satisfies comp[u] <= comp[v]. `count` = number of components.
 * Usage:
 *   val scc = SCC(CSRGraph(n, us, vs, directed = true))
 *   scc.comp[v]; scc.count; val (cu, cv) = scc.dagEdges()   // may contain duplicate edges
 */
class SCC(val g: CSRGraph) {
    val comp = IntArray(g.n)
    var count = 0
        private set
    init {
        val n = g.n
        val idx = IntArray(n) { -1 }; val low = IntArray(n); val on = BooleanArray(n)
        val st = IntArray(n); var sp = 0
        val cs = IntArray(n); var cp = 0
        val it = IntArray(n)
        var timer = 0
        for (s in 0 until n) {
            if (idx[s] != -1) continue
            idx[s] = timer; low[s] = timer; timer++; st[sp++] = s; on[s] = true; it[s] = g.start[s]; cs[cp++] = s
            while (cp > 0) {
                val u = cs[cp - 1]
                if (it[u] < g.start[u + 1]) {
                    val v = g.adj[it[u]++]
                    if (idx[v] == -1) {
                        idx[v] = timer; low[v] = timer; timer++; st[sp++] = v; on[v] = true; it[v] = g.start[v]; cs[cp++] = v
                    } else if (on[v] && idx[v] < low[u]) low[u] = idx[v]
                } else {
                    cp--
                    if (cp > 0) { val p = cs[cp - 1]; if (low[u] < low[p]) low[p] = low[u] }
                    if (low[u] == idx[u]) {
                        while (true) { val w = st[--sp]; on[w] = false; comp[w] = count; if (w == u) break }
                        count++
                    }
                }
            }
        }
        for (v in 0 until n) comp[v] = count - 1 - comp[v]
    }
    /** Edges of the condensation DAG (comp[u] -> comp[v] for every original edge between different SCCs). */
    fun dagEdges(): Pair<IntArray, IntArray> {
        var k = 0
        for (i in 0 until g.m) if (comp[g.us[i]] != comp[g.vs[i]]) k++
        val a = IntArray(k); val b = IntArray(k); k = 0
        for (i in 0 until g.m) if (comp[g.us[i]] != comp[g.vs[i]]) { a[k] = comp[g.us[i]]; b[k] = comp[g.vs[i]]; k++ }
        return a to b
    }
}
