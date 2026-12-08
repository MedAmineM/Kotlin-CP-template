/**
 * Name: Dinic Max Flow
 * Category: Graphs
 * Tags: max flow, min cut, dinic, network flow, bipartite matching
 * Complexity: O(V² E) worst, O(E sqrt V) on unit-capacity / bipartite graphs; very fast in practice
 * Description: `addEdge(u, v, cap, revCap)` returns the edge index; after `maxFlow`, `flow(e)` gives the flow on it.
 * `minCut()` returns the source side of a minimum cut (vertices reachable in the residual graph).
 * Usage:
 *   val f = Dinic(n)
 *   val e = f.addEdge(u, v, c)
 *   val total = f.maxFlow(s, t); f.flow(e); f.minCut()
 */
class Dinic(val n: Int) {
    private var cap0 = 16
    private var to = IntArray(cap0); private var nxt = IntArray(cap0)
    private var cap = LongArray(cap0); private var orig = LongArray(cap0)
    private val head = IntArray(n) { -1 }
    private var m = 0
    private val level = IntArray(n); private val it = IntArray(n); private val q = IntArray(n)
    private fun push(u: Int, v: Int, c: Long) {
        if (m == to.size) { val s = m * 2; to = to.copyOf(s); nxt = nxt.copyOf(s); cap = cap.copyOf(s); orig = orig.copyOf(s) }
        to[m] = v; cap[m] = c; orig[m] = c; nxt[m] = head[u]; head[u] = m; m++
    }
    fun addEdge(u: Int, v: Int, c: Long, rc: Long = 0): Int { val e = m; push(u, v, c); push(v, u, rc); return e }
    fun flow(e: Int): Long = orig[e] - cap[e]
    private fun bfs(s: Int, t: Int): Boolean {
        java.util.Arrays.fill(level, -1)
        var h = 0; var tl = 0
        q[tl++] = s; level[s] = 0
        while (h < tl) {
            val u = q[h++]
            var e = head[u]
            while (e != -1) { val v = to[e]; if (cap[e] > 0 && level[v] < 0) { level[v] = level[u] + 1; q[tl++] = v }; e = nxt[e] }
        }
        return level[t] >= 0
    }
    private fun dfs(u: Int, t: Int, f: Long): Long {
        if (u == t) return f
        var res = 0L
        while (it[u] != -1) {
            val e = it[u]; val v = to[e]
            if (cap[e] > 0 && level[v] == level[u] + 1) {
                val d = dfs(v, t, minOf(f - res, cap[e]))
                if (d > 0) {
                    cap[e] -= d; cap[e xor 1] += d; res += d
                    if (res == f) return res
                }
            }
            it[u] = nxt[e]
        }
        level[u] = -1   // dead end: prune
        return res
    }
    fun maxFlow(s: Int, t: Int): Long {
        var total = 0L
        while (bfs(s, t)) {
            System.arraycopy(head, 0, it, 0, n)
            while (true) { val f = dfs(s, t, Long.MAX_VALUE); if (f == 0L) break; total += f }
        }
        return total
    }
    /** After maxFlow: true for vertices on the source side of the min cut. */
    fun minCut(): BooleanArray { val r = BooleanArray(n); for (v in 0 until n) r[v] = level[v] >= 0; return r }
}
