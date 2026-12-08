/**
 * Name: Bellman-Ford (with negative cycles)
 * Category: Graphs
 * Tags: shortest path, negative weights, negative cycle, sssp
 * Complexity: O(n · m)
 * Description: Directed edges us[i] -> vs[i] with weight ws[i] (may be negative). Returns dist where
 * Long.MAX_VALUE = unreachable and Long.MIN_VALUE = arbitrarily small (reachable from a negative cycle).
 * Usage:
 *   val d = BellmanFord.run(n, us, vs, ws, src)
 */
object BellmanFord {
    fun run(n: Int, us: IntArray, vs: IntArray, ws: LongArray, src: Int): LongArray {
        val INF = Long.MAX_VALUE; val NINF = Long.MIN_VALUE
        val d = LongArray(n) { INF }
        d[src] = 0
        for (it in 0 until n) {
            var changed = false
            for (i in us.indices) {
                val u = us[i]; val v = vs[i]
                if (d[u] == INF) continue
                val nd = if (d[u] == NINF) NINF else d[u] + ws[i]
                if (nd < d[v]) { d[v] = if (it >= n - 1) NINF else nd; changed = true }
            }
            if (!changed) return d
        }
        // propagate -inf along all reachable edges
        for (it in 0 until n) {
            var changed = false
            for (i in us.indices) if (d[us[i]] == NINF && d[vs[i]] != NINF) { d[vs[i]] = NINF; changed = true }
            if (!changed) break
        }
        return d
    }
}
