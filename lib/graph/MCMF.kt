/**
 * Name: Min Cost Max Flow
 * Category: Graphs
 * Tags: mcmf, min cost flow, assignment, successive shortest path, potentials, johnson
 * Requires: PrimHeap
 * Complexity: O(F · E log V) (F = number of augmentations); Bellman-Ford once if negative costs exist
 * Description: Successive shortest paths with Johnson potentials + Dijkstra. Negative edge costs allowed
 * (but no negative cycles). `flow(s, t, limit)` returns longArrayOf(flow, cost). `flowOn(e)` after running.
 * Usage:
 *   val mf = MCMF(n)
 *   val e = mf.addEdge(u, v, cap, cost)
 *   val (flow, cost) = mf.flow(s, t)           // or mf.flow(s, t, k) to send at most k units
 */
class MCMF(val n: Int) {
    private var to = IntArray(16); private var nxt = IntArray(16)
    private var cap = LongArray(16); private var cost = LongArray(16); private var orig = LongArray(16)
    private val head = IntArray(n) { -1 }
    private var m = 0
    private fun push(u: Int, v: Int, c: Long, w: Long) {
        if (m == to.size) { val s = m * 2; to = to.copyOf(s); nxt = nxt.copyOf(s); cap = cap.copyOf(s); cost = cost.copyOf(s); orig = orig.copyOf(s) }
        to[m] = v; cap[m] = c; orig[m] = c; cost[m] = w; nxt[m] = head[u]; head[u] = m; m++
    }
    fun addEdge(u: Int, v: Int, c: Long, w: Long): Int { val e = m; push(u, v, c, w); push(v, u, 0, -w); return e }
    fun flowOn(e: Int): Long = orig[e] - cap[e]
    fun flow(s: Int, t: Int, limit: Long = Long.MAX_VALUE): LongArray {
        val INF = Long.MAX_VALUE / 4
        val h = LongArray(n)
        val dist = LongArray(n); val pe = IntArray(n)
        // initial potentials (Bellman-Ford) only if a negative cost edge with capacity exists
        var neg = false
        for (e in 0 until m) if (cap[e] > 0 && cost[e] < 0) { neg = true; break }
        if (neg) {
            java.util.Arrays.fill(h, INF); h[s] = 0
            for (it in 0 until n) {
                var ch = false
                for (u in 0 until n) {
                    if (h[u] == INF) continue
                    var e = head[u]
                    while (e != -1) { if (cap[e] > 0 && h[u] + cost[e] < h[to[e]]) { h[to[e]] = h[u] + cost[e]; ch = true }; e = nxt[e] }
                }
                if (!ch) break
            }
            for (v in 0 until n) if (h[v] == INF) h[v] = 0
        }
        var flow = 0L; var tot = 0L
        val pq = PrimHeap(n + 1)
        while (flow < limit) {
            java.util.Arrays.fill(dist, INF); dist[s] = 0; pq.clear(); pq.push(0, s)
            while (pq.isNotEmpty()) {
                val d = pq.topKey(); val u = pq.topVal(); pq.pop()
                if (d != dist[u]) continue
                var e = head[u]
                while (e != -1) {
                    val v = to[e]
                    if (cap[e] > 0) {
                        val nd = d + cost[e] + h[u] - h[v]
                        if (nd < dist[v]) { dist[v] = nd; pe[v] = e; pq.push(nd, v) }
                    }
                    e = nxt[e]
                }
            }
            if (dist[t] >= INF) break
            for (v in 0 until n) if (dist[v] < INF) h[v] += dist[v]
            var f = limit - flow; var v = t
            while (v != s) { val e = pe[v]; f = minOf(f, cap[e]); v = to[e xor 1] }
            v = t
            while (v != s) { val e = pe[v]; cap[e] -= f; cap[e xor 1] += f; tot += f * cost[e]; v = to[e xor 1] }
            flow += f
        }
        return longArrayOf(flow, tot)
    }
}
