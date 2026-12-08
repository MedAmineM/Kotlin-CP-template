/**
 * Name: Topological Sort (Kahn)
 * Category: Graphs
 * Tags: topological sort, dag, kahn, cycle detection, lexicographically smallest topo order
 * Requires: CSRGraph
 * Complexity: O(n + m); O((n + m) log n) for the lexicographically smallest order
 * Description: Returns a topological order of a directed graph, or null if it has a cycle.
 * `lexSmallest = true` uses a heap to return the lexicographically smallest order.
 * Usage:
 *   val order = TopoSort.sort(CSRGraph(n, us, vs, directed = true)) ?: return println("cycle")
 */
object TopoSort {
    fun sort(g: CSRGraph, lexSmallest: Boolean = false): IntArray? {
        val n = g.n
        val indeg = IntArray(n)
        for (k in 0 until g.adj.size) indeg[g.adj[k]]++
        val res = IntArray(n); var cnt = 0
        if (!lexSmallest) {
            var h = 0
            for (v in 0 until n) if (indeg[v] == 0) res[cnt++] = v
            while (h < cnt) {
                val u = res[h++]
                for (k in g.start[u] until g.start[u + 1]) { val v = g.adj[k]; if (--indeg[v] == 0) res[cnt++] = v }
            }
        } else {
            val pq = java.util.PriorityQueue<Int>()
            for (v in 0 until n) if (indeg[v] == 0) pq.add(v)
            while (pq.isNotEmpty()) {
                val u = pq.poll(); res[cnt++] = u
                for (k in g.start[u] until g.start[u + 1]) { val v = g.adj[k]; if (--indeg[v] == 0) pq.add(v) }
            }
        }
        return if (cnt == n) res else null
    }
}
