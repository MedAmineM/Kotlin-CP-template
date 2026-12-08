/**
 * Name: CSR Graph (adjacency without boxing)
 * Category: Graphs
 * Tags: adjacency list, compressed sparse row, graph representation, edge id, fast
 * Complexity: O(n + m) build
 * Description: Packs adjacency into two IntArrays (neighbour + edge id). `Array<MutableList<Int>>` boxes every
 * neighbour and is 3-5x slower to build and iterate; this is the representation all graph snippets here use.
 * Undirected graphs store each edge twice with the same edge id (useful for bridges, weights, Euler tours).
 * Usage:
 *   val (us, vs) = edges(m)                       // template helper (0-indexed)
 *   val g = CSRGraph(n, us, vs, directed = false)
 *   for (k in g.start[u] until g.start[u + 1]) { val v = g.adj[k]; val e = g.eid[k] }
 *   g.forEach(u) { v, e -> ... }                  // inline, same speed
 */
class CSRGraph(val n: Int, val us: IntArray, val vs: IntArray, val directed: Boolean = false) {
    val m = us.size
    val start = IntArray(n + 1)
    val adj: IntArray
    val eid: IntArray
    init {
        for (i in 0 until m) { start[us[i] + 1]++; if (!directed) start[vs[i] + 1]++ }
        for (i in 0 until n) start[i + 1] += start[i]
        adj = IntArray(start[n]); eid = IntArray(start[n])
        val pos = start.copyOf(n)
        for (i in 0 until m) {
            adj[pos[us[i]]] = vs[i]; eid[pos[us[i]]++] = i
            if (!directed) { adj[pos[vs[i]]] = us[i]; eid[pos[vs[i]]++] = i }
        }
    }
    fun deg(u: Int) = start[u + 1] - start[u]
    inline fun forEach(u: Int, f: (v: Int, e: Int) -> Unit) { for (k in start[u] until start[u + 1]) f(adj[k], eid[k]) }
    /** For tree inputs: parent array and BFS order from root (parent[root] = -1). */
    fun bfsTree(root: Int): Pair<IntArray, IntArray> {
        val par = IntArray(n) { -1 }; val order = IntArray(n); val seen = BooleanArray(n)
        var h = 0; var t = 0
        order[t++] = root; seen[root] = true
        while (h < t) {
            val u = order[h++]
            for (k in start[u] until start[u + 1]) { val v = adj[k]; if (!seen[v]) { seen[v] = true; par[v] = u; order[t++] = v } }
        }
        return par to order.copyOf(t)
    }
}
