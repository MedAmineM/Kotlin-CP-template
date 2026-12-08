/**
 * Name: Dijkstra
 * Category: Graphs
 * Tags: shortest path, sssp, dijkstra, non-negative weights, multi-source
 * Requires: CSRGraph, PrimHeap
 * Complexity: O((n + m) log m)
 * Description: Single/multi-source shortest paths with non-negative weights indexed by edge id (`w[e]`).
 * Returns dist (Long.MAX_VALUE = unreachable). Pass `parEdge` to recover paths: parEdge[v] = edge used to reach v.
 * Usage:
 *   val g = CSRGraph(n, us, vs, directed)
 *   val dist = Dijkstra.run(g, w, intArrayOf(src))
 *   val pe = IntArray(n); Dijkstra.run(g, w, intArrayOf(src), pe)   // path: walk pe back from target
 */
object Dijkstra {
    fun run(g: CSRGraph, w: LongArray, sources: IntArray, parEdge: IntArray? = null): LongArray {
        val dist = LongArray(g.n) { Long.MAX_VALUE }
        parEdge?.fill(-1)
        val pq = PrimHeap(g.n + 1)
        for (s in sources) { dist[s] = 0; pq.push(0, s) }
        while (pq.isNotEmpty()) {
            val d = pq.topKey(); val u = pq.topVal(); pq.pop()
            if (d != dist[u]) continue
            for (k in g.start[u] until g.start[u + 1]) {
                val v = g.adj[k]; val e = g.eid[k]; val nd = d + w[e]
                if (nd < dist[v]) { dist[v] = nd; parEdge?.set(v, e); pq.push(nd, v) }
            }
        }
        return dist
    }
}
